#!/usr/bin/env python3
"""Dump a compact symbol trace for structural rows in the debt report.

Reads docs/bytecode-debt.tsv, matches methods the same way
classify-bytecode-diffs.py does (gate log -> descriptor -> index), and writes
one Markdown file. For each method it shows the ordered symbol trace (method
calls, field accesses, constants, branch conditions) and the multiset
difference, so a human can review behavior without reading 700 opcodes.

This script only reads class files. It does not change any source.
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
INSTRUCTION_RE = re.compile(r"^\s+(\d+):\s+(\S+)(?:\s+(.*))?$")
CONST_OPS = {
    "ldc", "ldc_w", "ldc2_w", "bipush", "sipush", "iconst_m1", "iconst_0", "iconst_1",
    "iconst_2", "iconst_3", "iconst_4", "iconst_5", "lconst_0", "lconst_1",
    "fconst_0", "fconst_1", "fconst_2", "dconst_0", "dconst_1", "aconst_null",
}
KEEP_OPS = re.compile(
    r"^(if|goto|jsr|return|ireturn|lreturn|freturn|dreturn|areturn|athrow|"
    r"new|anewarray|multianewarray|checkcast|instanceof|monitorenter|monitorexit)"
)


def find_javap() -> str:
    java_home = os.environ.get("JAVA_HOME")
    if java_home:
        candidate = Path(java_home) / "bin" / ("javap.exe" if os.name == "nt" else "javap")
        if candidate.exists():
            return str(candidate)
    found = shutil.which("javap")
    if found:
        return found
    raise SystemExit("dump-structural: cannot find javap; set JAVA_HOME")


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
        match = INSTRUCTION_RE.match(line)
        if match:
            current["raw"].append((int(match.group(1)), match.group(2), match.group(3) or ""))
    for method in methods:
        method["trace"] = symbol_trace(method["raw"])
        del method["raw"]
    return methods


def clean(text: str) -> str:
    text = re.sub(r"#[0-9]+", "#", text)
    text = re.sub(r"\s+", " ", text).strip()
    return text


def symbol_trace(raw: list[tuple[int, str, str]]) -> list[str]:
    trace: list[str] = []
    for offset, opcode, operand in raw:
        operand = clean(operand)
        if opcode.startswith(("if", "goto", "jsr")):
            parts = operand.split()
            if parts and parts[-1].isdigit():
                parts = parts[:-1]
            operand = " ".join(parts) + " ->"
        if "//" in operand or opcode in CONST_OPS or KEEP_OPS.match(opcode):
            trace.append(f"{opcode} {operand}".strip())
    return trace


def trace_key(line: str) -> str:
    # branch targets are gone; keep the condition kind only
    return line


def javap_methods(javap: str, directory: Path, class_name: str) -> list[dict]:
    result = subprocess.run(
        [javap, "-c", "-p", "-s", "-classpath", str(directory), class_name],
        capture_output=True,
        text=True,
        encoding="utf-8",
        errors="replace",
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
    line = re.sub(r"com/corrodinggames/rts/", "", line)
    line = re.sub(r"io/github/rwx/", "", line)
    line = re.sub(r"java/lang/", "", line)
    line = re.sub(r"java/util/", "util/", line)
    return line


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("orig", type=Path)
    parser.add_argument("new", type=Path)
    parser.add_argument("--tsv", type=Path, default=ROOT / "docs" / "bytecode-debt.tsv")
    parser.add_argument("--gate-log", type=Path, default=Path(tempfile.gettempdir()) / "bcd-auto.log")
    parser.add_argument("--out", type=Path, default=ROOT / "docs" / "structural-raw.md")
    args = parser.parse_args()

    javap = find_javap()
    gate = read_gate_diffs(args.gate_log)
    if not gate:
        raise SystemExit("dump-structural: gate log is empty; run scripts/verify-bytecode-rewritten.sh --all first")

    wanted: dict[str, list[str]] = {}
    for raw in args.tsv.read_text(encoding="utf-8").splitlines()[1:]:
        parts = raw.rstrip("\n").split("\t")
        if len(parts) >= 3 and parts[2] == "structural":
            wanted.setdefault(parts[0], []).append(parts[1])

    lines = ["# Structural symbol traces", ""]
    index = 0
    identical = 0
    no_missing = 0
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

        for signature in wanted[class_name]:
            right = next((m for m in rewritten if m["signature"] == signature), None)
            if right is None:
                continue
            same = by_desc_n.get(right["descriptor"], [])
            pos = same.index(right) if right in same else 0
            candidates = by_desc_o.get(right["descriptor"], [])
            left = candidates[pos] if pos < len(candidates) else None
            if left is None:
                continue
            index += 1
            old = [short(item) for item in left["trace"]]
            new = [short(item) for item in right["trace"]]
            if old == new:
                identical += 1
            old_counts = collections.Counter(old)
            new_counts = collections.Counter(new)
            missing = list((old_counts - new_counts).elements())
            extra = list((new_counts - old_counts).elements())
            if not missing:
                no_missing += 1
            lines += [
                f"## {index}. `{class_name}` — `{signature}`",
                "",
                f"trace: identical={old == new}, missing={len(missing)}, extra={len(extra)}",
                "",
                "```",
                "--- original ---",
                *old,
                "--- rewrite ---",
                *new,
                "```",
                "",
            ]
            if missing or extra:
                lines += ["```diff", "--- missing (original only) ---", *sorted(missing), "--- extra (rewrite only) ---", *sorted(extra), "```", ""]

    args.out.parent.mkdir(parents=True, exist_ok=True)
    args.out.write_text("\n".join(lines) + "\n", encoding="utf-8")
    print(f"dumped={index} identical_trace={identical} no_missing_symbol={no_missing} out={args.out}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
