#!/usr/bin/env python3
"""Triage the `near` rows: classify changed instructions and show the risky ones.

For every near method it compares the original and rewritten instruction
streams, then labels each removed/added line:

  ref     method call, field access or class reference
  const   literal constant (ldc/bipush/sipush/iconst/fconst...)
  jump    branch or goto target only
  stack   dup/pop/swap/checkcast and similar layout-only opcodes
  other   any other opcode change

Outputs a TSV summary and a Markdown file with changed lines for rows that
have a ref or const change. Rows with only jump/stack/other changes are
counted, not printed.

Read-only: it only runs javap.
"""

from __future__ import annotations

import argparse
import collections
import os
import re
import shutil
import subprocess
import sys
import tempfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
METHOD_RE = re.compile(
    r"^  (?:public|protected|private|static|final|abstract|synchronized|native|strictfp|default|bridge|synthetic|\s)+"
    r".*\(.*\);"
)
INSTR_RE = re.compile(r"^\s+\d+:\s+(\S+)(?:\s+(.*))?$")
CONST_OPS = {
    "ldc", "ldc_w", "ldc2_w", "bipush", "sipush", "iconst_m1", "iconst_0", "iconst_1",
    "iconst_2", "iconst_3", "iconst_4", "iconst_5", "lconst_0", "lconst_1",
    "fconst_0", "fconst_1", "fconst_2", "dconst_0", "dconst_1", "aconst_null",
}
LAYOUT_OPS = {
    "dup", "dup_x1", "dup_x2", "dup2", "dup2_x1", "dup2_x2", "pop", "pop2", "swap",
    "nop", "checkcast", "goto", "goto_w", "return", "athrow", "i2l", "l2i", "i2f",
    "f2i", "i2d", "d2i", "l2f", "f2l", "l2d", "d2l", "i2b", "i2c", "i2s",
}


def find_javap() -> str:
    java_home = os.environ.get("JAVA_HOME")
    if java_home:
        candidate = Path(java_home) / "bin" / ("javap.exe" if os.name == "nt" else "javap")
        if candidate.exists():
            return str(candidate)
    found = shutil.which("javap")
    if found:
        return found
    raise SystemExit("triage-near: cannot find javap; set JAVA_HOME")


def clean(operand: str) -> str:
    operand = re.sub(r"#[0-9]+", "#", operand)
    return re.sub(r"\s+", " ", operand).strip()


def parse_methods(text: str) -> list[dict]:
    methods: list[dict] = []
    current: dict | None = None
    for line in text.splitlines():
        if METHOD_RE.match(line):
            current = {"signature": line.strip(), "descriptor": "", "raw": []}
            methods.append(current)
            continue
        if current is None:
            continue
        stripped = line.strip()
        if stripped.startswith("descriptor:"):
            current["descriptor"] = stripped.split(":", 1)[1].strip()
            continue
        match = INSTR_RE.match(line)
        if match:
            current["raw"].append((match.group(1), match.group(2) or ""))
    for method in methods:
        method["body"] = build_body(method["raw"])
        del method["raw"]
    return methods


def build_body(raw: list[tuple[str, str]]) -> list[str]:
    body: list[str] = []
    for opcode, operand in raw:
        operand = clean(operand)
        if re.match(r"^(if|goto|jsr)", opcode):
            parts = operand.split()
            if parts and parts[-1].isdigit():
                parts[-1] = "->"
                operand = " ".join(parts)
        if re.match(r"^[ailfd]load(_[0-9]+)?$", opcode):
            opcode, operand = opcode[0] + "load", "S"
        elif re.match(r"^[ailfd]store(_[0-9]+)?$", opcode):
            opcode, operand = opcode[0] + "store", "S"
        elif opcode == "iinc":
            operand = "S, " + (operand.split(",")[-1].strip())
        body.append(f"{opcode} {operand}".strip())
    return body


def javap_methods(javap: str, directory: Path, class_name: str) -> list[dict]:
    result = subprocess.run(
        [javap, "-c", "-p", "-s", "-classpath", str(directory), class_name],
        capture_output=True, text=True, encoding="utf-8", errors="replace",
    )
    if result.returncode != 0:
        return []
    return parse_methods(result.stdout)


def read_gate_diffs(path: Path) -> dict[str, list[str]]:
    diffs: dict[str, list[str]] = {}
    current: str | None = None
    if not path.exists():
        return diffs
    for raw in path.read_text(encoding="utf-8", errors="replace").splitlines():
        line = raw.strip()
        if line.startswith("class "):
            current = line[6:].strip()
            diffs.setdefault(current, [])
        elif line.startswith("DIFF ") and current:
            diffs[current].append(line[5:].strip())
    return diffs


def short(line: str) -> str:
    line = line.replace("com/corrodinggames/rts/", "").replace("io/github/rwx/", "")
    return line.replace("java/lang/", "").replace("java/util/", "util/")


def kind_of(line: str) -> str:
    opcode = line.split(" ", 1)[0]
    if "//" in line:
        return "ref"
    if opcode in CONST_OPS:
        return "const"
    if opcode.startswith(("if", "goto", "jsr")):
        return "jump"
    if opcode in LAYOUT_OPS:
        return "stack"
    return "other"


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("orig", type=Path)
    parser.add_argument("new", type=Path)
    parser.add_argument("--tsv", type=Path, default=ROOT / "docs" / "bytecode-debt.tsv")
    parser.add_argument("--gate-log", type=Path, default=Path(tempfile.gettempdir()) / "bcd-auto.log")
    parser.add_argument("--summary", type=Path, default=ROOT / "docs" / "near-triage.tsv")
    parser.add_argument("--details", type=Path, default=ROOT / "docs" / "near-changes.md")
    args = parser.parse_args()

    javap = find_javap()
    gate = read_gate_diffs(args.gate_log)
    if not gate:
        raise SystemExit("triage-near: gate log is empty; run scripts/verify-bytecode-rewritten.sh --all first")

    wanted: dict[str, list[tuple[str, float]]] = {}
    for raw in args.tsv.read_text(encoding="utf-8").splitlines()[1:]:
        parts = raw.rstrip("\n").split("\t")
        if len(parts) >= 4 and parts[2] == "near":
            wanted.setdefault(parts[0], []).append((parts[1], float(parts[3])))

    rows: list[dict] = []
    counts: collections.Counter[str] = collections.Counter()
    for class_name in sorted(wanted):
        original = javap_methods(javap, args.orig, class_name)
        rewritten = javap_methods(javap, args.new, class_name)
        if not original or not rewritten:
            continue
        by_desc_o: dict[str, list[dict]] = {}
        by_desc_n: dict[str, list[dict]] = {}
        for method in original:
            by_desc_o.setdefault(method["descriptor"] or method["signature"], []).append(method)
        for method in rewritten:
            by_desc_n.setdefault(method["descriptor"] or method["signature"], []).append(method)

        for signature, ratio in wanted[class_name]:
            right = next((m for m in rewritten if m["signature"] == signature), None)
            if right is None:
                continue
            same = by_desc_n.get(right["descriptor"], [])
            pos = same.index(right) if right in same else 0
            candidates = by_desc_o.get(right["descriptor"], [])
            left = candidates[pos] if pos < len(candidates) else None
            if left is None:
                continue
            old = [short(item) for item in left["body"]]
            new = [short(item) for item in right["body"]]

            old_counts = collections.Counter(old)
            new_counts = collections.Counter(new)
            removed = list((old_counts - new_counts).elements())
            added = list((new_counts - old_counts).elements())
            kinds = collections.Counter(kind_of(line) for line in removed + added)
            if kinds.get("ref"):
                risk = "ref"
            elif kinds.get("const"):
                risk = "const"
            elif kinds.get("other"):
                risk = "other"
            else:
                risk = "layout"
            counts[risk] += 1
            rows.append({
                "class": class_name, "method": signature, "ratio": ratio,
                "risk": risk, "kinds": kinds, "removed": removed, "added": added,
            })

    args.summary.parent.mkdir(parents=True, exist_ok=True)
    with args.summary.open("w", encoding="utf-8") as handle:
        handle.write("class\tmethod\tratio\trisk\tref\tconst\tjump\tstack\tother\n")
        for row in rows:
            kinds = row["kinds"]
            handle.write(
                f"{row['class']}\t{row['method']}\t{row['ratio']:.3f}\t{row['risk']}\t"
                f"{kinds.get('ref', 0)}\t{kinds.get('const', 0)}\t{kinds.get('jump', 0)}\t"
                f"{kinds.get('stack', 0)}\t{kinds.get('other', 0)}\n"
            )
    print(f"rows={len(rows)} " + " ".join(f"{key}={counts[key]}" for key in ("ref", "const", "other", "layout")))

    lines = ["# Near diffs that need source review", ""]
    printed = 0
    for row in rows:
        if row["risk"] == "layout":
            continue
        printed += 1
        lines += [
            f"## {row['class']} — `{row['method']}`",
            "",
            f"ratio={row['ratio']:.3f} risk={row['risk']} "
            f"(ref={row['kinds'].get('ref', 0)}, const={row['kinds'].get('const', 0)}, "
            f"other={row['kinds'].get('other', 0)})",
            "",
            "```diff",
            *[f"- {line}" for line in row["removed"]],
            *[f"+ {line}" for line in row["added"]],
            "```",
            "",
        ]
    args.details.parent.mkdir(parents=True, exist_ok=True)
    args.details.write_text("\n".join(lines) + "\n", encoding="utf-8")
    print(f"details={printed} out={args.details}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
