#!/usr/bin/env python3
"""Show the changed instructions for every `near` row in the debt report.

Near means high opcode similarity, so a unified diff of the normalized
instruction lists is small. The output keeps method/field references and
constants, and replaces jump targets with `->` to avoid label noise.

Read-only: this script only runs javap.
"""

from __future__ import annotations

import argparse
import difflib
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


def find_javap() -> str:
    java_home = os.environ.get("JAVA_HOME")
    if java_home:
        candidate = Path(java_home) / "bin" / ("javap.exe" if os.name == "nt" else "javap")
        if candidate.exists():
            return str(candidate)
    found = shutil.which("javap")
    if found:
        return found
    raise SystemExit("dump-near: cannot find javap; set JAVA_HOME")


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


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("orig", type=Path)
    parser.add_argument("new", type=Path)
    parser.add_argument("--tsv", type=Path, default=ROOT / "docs" / "bytecode-debt.tsv")
    parser.add_argument("--gate-log", type=Path, default=Path(tempfile.gettempdir()) / "bcd-auto.log")
    parser.add_argument("--out", type=Path, default=ROOT / "docs" / "near-raw.md")
    args = parser.parse_args()

    javap = find_javap()
    gate = read_gate_diffs(args.gate_log)
    if not gate:
        raise SystemExit("dump-near: gate log is empty; run scripts/verify-bytecode-rewritten.sh --all first")

    wanted: dict[str, list[tuple[str, float]]] = {}
    for raw in args.tsv.read_text(encoding="utf-8").splitlines()[1:]:
        parts = raw.rstrip("\n").split("\t")
        if len(parts) >= 4 and parts[2] == "near":
            wanted.setdefault(parts[0], []).append((parts[1], float(parts[3])))

    lines = ["# Near bytecode diffs", ""]
    index = 0
    unchanged = 0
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
            index += 1
            old = [short(item) for item in left["body"]]
            new = [short(item) for item in right["body"]]
            diff = list(difflib.unified_diff(old, new, "original", "rewrite", n=2, lineterm=""))
            changed = [line for line in diff if line.startswith(("+", "-")) and not line.startswith(("+++", "---"))]
            if not changed:
                unchanged += 1
            lines += [
                f"## {index}. `{class_name}` — `{signature}`",
                "",
                f"ratio={ratio:.3f}",
                "",
                "```diff",
                *diff,
                "```",
                "",
            ]

    args.out.parent.mkdir(parents=True, exist_ok=True)
    args.out.write_text("\n".join(lines) + "\n", encoding="utf-8")
    print(f"dumped={index} unchanged_after_normalization={unchanged} out={args.out}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
