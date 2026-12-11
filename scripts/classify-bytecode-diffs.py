#!/usr/bin/env python3
"""Classify method-body differences between original and rewritten classes.

The bytecode gate reports DIFF for any method whose normalized javap text
differs. This tool compares the opcode sequence only, so it can separate:

  operand-only  same opcodes, different operands (constants, members, labels)
  near          high opcode similarity, likely a local refactor
  structural    low similarity, needs manual review

It reads scripts/rewritten-files.txt, expands nested classes, runs javap on
both class directories, and writes a Markdown report plus a TSV file.
"""

from __future__ import annotations

import argparse
import difflib
import glob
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
INSTRUCTION_RE = re.compile(r"^\s+\d+:\s+(\S+)")


def find_javap() -> str:
    java_home = os.environ.get("JAVA_HOME")
    if java_home:
        candidate = Path(java_home) / "bin" / ("javap.exe" if os.name == "nt" else "javap")
        if candidate.exists():
            return str(candidate)
    found = shutil.which("javap")
    if found:
        return found
    raise SystemExit("classify-bytecode-diffs: cannot find javap; set JAVA_HOME")


def rewritten_classes(orig: Path, new: Path) -> list[str]:
    names: set[str] = set()
    list_file = ROOT / "scripts" / "rewritten-files.txt"
    for raw in list_file.read_text(encoding="utf-8").splitlines():
        line = raw.strip()
        if not line or line.startswith("#"):
            continue
        rel = line.replace("\\", "/")
        prefix = "core/src/main/java/"
        if not rel.startswith(prefix) or not rel.endswith(".java"):
            continue
        fqcn = rel[len(prefix):-5].replace("/", ".")
        package, _, simple = fqcn.rpartition(".")
        package_path = package.replace(".", "/")
        for directory in (orig, new):
            pattern = os.path.join(str(directory), package_path, simple + "*.class")
            for path in glob.glob(pattern):
                class_name = os.path.relpath(path, str(directory))[:-6].replace(os.sep, ".")
                names.add(class_name)
    return sorted(names)


def parse_methods(text: str) -> list[dict]:
    methods: list[dict] = []
    current: dict | None = None
    for line in text.splitlines():
        if METHOD_RE.match(line):
            current = {"signature": line.strip(), "descriptor": "", "opcodes": []}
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
            opcode = match.group(1)
            if opcode not in {"Code:", "LineNumberTable", "LocalVariableTable", "StackMapTable"}:
                current["opcodes"].append(opcode)
    return methods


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


def classify(original: list[str], rewritten: list[str]) -> tuple[str, float]:
    if original == rewritten:
        return "operand-only", 1.0
    ratio = difflib.SequenceMatcher(None, original, rewritten).ratio()
    if ratio >= 0.90:
        return "near", ratio
    return "structural", ratio


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("orig", type=Path)
    parser.add_argument("new", type=Path)
    parser.add_argument("--markdown", type=Path, default=ROOT / "docs" / "bytecode-debt.md")
    parser.add_argument("--tsv", type=Path, default=ROOT / "docs" / "bytecode-debt.tsv")
    parser.add_argument("--gate-log", type=Path, default=Path(tempfile.gettempdir()) / "bcd-auto.log")
    args = parser.parse_args()

    javap = find_javap()
    gate_diffs = read_gate_diffs(args.gate_log)
    classes = sorted(gate_diffs) if gate_diffs else rewritten_classes(args.orig, args.new)
    rows: list[dict] = []
    class_stats: dict[str, dict[str, int]] = {}

    for class_name in classes:
        original = javap_methods(javap, args.orig, class_name)
        rewritten = javap_methods(javap, args.new, class_name)
        if not original or not rewritten:
            continue
        stats = class_stats.setdefault(
            class_name, {"methods": 0, "operand-only": 0, "near": 0, "structural": 0}
        )
        original_by_descriptor: dict[str, list[dict]] = {}
        rewritten_by_descriptor: dict[str, list[dict]] = {}
        for method in original:
            original_by_descriptor.setdefault(method["descriptor"] or method["signature"], []).append(method)
        for method in rewritten:
            rewritten_by_descriptor.setdefault(method["descriptor"] or method["signature"], []).append(method)

        if gate_diffs:
            for signature in gate_diffs[class_name]:
                right = next((method for method in rewritten if method["signature"] == signature), None)
                if right is None:
                    continue
                same_descriptor = rewritten_by_descriptor.get(right["descriptor"], [])
                index = same_descriptor.index(right) if right in same_descriptor else 0
                candidates = original_by_descriptor.get(right["descriptor"], [])
                left = candidates[index] if index < len(candidates) else None
                if left is None:
                    continue
                category, ratio = classify(left["opcodes"], right["opcodes"])
                stats["methods"] += 1
                stats[category] += 1
                rows.append(
                    {
                        "class": class_name,
                        "method": right["signature"],
                        "category": category,
                        "ratio": ratio,
                        "orig_ops": len(left["opcodes"]),
                        "new_ops": len(right["opcodes"]),
                    }
                )
            continue

        for descriptor in sorted(set(original_by_descriptor) | set(rewritten_by_descriptor)):
            left_methods = original_by_descriptor.get(descriptor, [])
            right_methods = rewritten_by_descriptor.get(descriptor, [])
            for index in range(max(len(left_methods), len(right_methods))):
                left = left_methods[index] if index < len(left_methods) else {"signature": "<missing>", "opcodes": []}
                right = right_methods[index] if index < len(right_methods) else {"signature": "<missing>", "opcodes": []}
                if left["signature"] == "<missing>" or right["signature"] == "<missing>":
                    continue
                if left["opcodes"] == right["opcodes"] and left["signature"] == right["signature"]:
                    continue
                category, ratio = classify(left["opcodes"], right["opcodes"])
                stats["methods"] += 1
                stats[category] += 1
                rows.append(
                    {
                        "class": class_name,
                        "method": right["signature"],
                        "category": category,
                        "ratio": ratio,
                        "orig_ops": len(left["opcodes"]),
                        "new_ops": len(right["opcodes"]),
                    }
                )

    args.tsv.parent.mkdir(parents=True, exist_ok=True)
    with args.tsv.open("w", encoding="utf-8") as handle:
        handle.write("class\tmethod\tcategory\tratio\torig_ops\tnew_ops\n")
        for row in rows:
            handle.write(
                f"{row['class']}\t{row['method']}\t{row['category']}\t{row['ratio']:.3f}\t"
                f"{row['orig_ops']}\t{row['new_ops']}\n"
            )

    totals = {"operand-only": 0, "near": 0, "structural": 0}
    for row in rows:
        totals[row["category"]] += 1
    changed_classes = {row["class"] for row in rows}

    lines = [
        "# Bytecode debt report",
        "",
        "Generated by `scripts/classify-bytecode-diffs.py`.",
        "",
        f"- Classes with differences: **{len(changed_classes)}**",
        f"- Methods with differences: **{len(rows)}**",
        f"- Operand-only: **{totals['operand-only']}**",
        f"- Near: **{totals['near']}**",
        f"- Structural: **{totals['structural']}**",
        "",
        "`operand-only` means the opcode sequence is equal; only constants, members or labels differ.",
        "`near` means high opcode similarity; review before accepting.",
        "`structural` means low similarity; review first.",
        "Low similarity can also come from delegation or extracted helpers; check the source before treating it as a logic change.",
        "",
        "## Classes",
        "",
        "| Class | Methods | Operand-only | Near | Structural |",
        "| --- | ---: | ---: | ---: | ---: |",
    ]
    for class_name in sorted(class_stats, key=lambda name: (-class_stats[name]["methods"], name)):
        stats = class_stats[class_name]
        if stats["methods"] == 0:
            continue
        lines.append(
            f"| `{class_name}` | {stats['methods']} | {stats['operand-only']} | "
            f"{stats['near']} | {stats['structural']} |"
        )

    lines += [
        "",
        "## Structural methods (review first)",
        "",
        "| Class | Method | Ratio |",
        "| --- | --- | ---: |",
    ]
    structural = sorted(
        (row for row in rows if row["category"] == "structural"),
        key=lambda row: (row["ratio"], row["class"], row["method"]),
    )
    for row in structural[:80]:
        lines.append(f"| `{row['class']}` | `{row['method']}` | {row['ratio']:.3f} |")

    review_path = ROOT / "docs" / "bytecode-structural-review.tsv"
    if review_path.exists():
        review_rows = []
        for raw in review_path.read_text(encoding="utf-8").splitlines()[1:]:
            parts = raw.split("	")
            if len(parts) >= 4:
                review_rows.append(parts)
        if review_rows:
            reviewed = len(review_rows)
            equivalent = sum(1 for row in review_rows if row[2] == "equivalent")
            fixed = sum(1 for row in review_rows if row[2] == "fixed")
            lines += [
                "",
                "## Structural review results",
                "",
                f"Reviewed: **{reviewed}** / Equivalent: **{equivalent}** / Fixed: **{fixed}**",
                "",
                "Each row was checked against the rewritten source and the original source in RWX-main.",
                "`equivalent` means the behavior is the same; the bytecode difference comes from helper extraction, "
                "control-flow rewrite, field initialization order or log-only changes.",
                "",
                "| Class | Method | Verdict | Note |",
                "| --- | --- | --- | --- |",
            ]
            for class_name, method, verdict, note in review_rows:
                lines.append(f"| `{class_name}` | `{method}` | {verdict} | {note} |")

    near_review_path = ROOT / "docs" / "bytecode-near-review.tsv"
    if near_review_path.exists():
        near_rows = []
        for raw in near_review_path.read_text(encoding="utf-8").splitlines()[1:]:
            parts = raw.split("\t")
            if len(parts) >= 4:
                near_rows.append(parts)
        if near_rows:
            reviewed = len(near_rows)
            equivalent = sum(1 for row in near_rows if row[2] == "equivalent")
            fixed = sum(1 for row in near_rows if row[2] == "fixed")
            lines += [
                "",
                "## Near review results",
                "",
                f"Reviewed: **{reviewed}** / Equivalent: **{equivalent}** / Fixed: **{fixed}**",
                "",
                "Each near row was checked from the instruction diff and the two source files.",
                "`equivalent` means the operands, branches or constant encoding differ but the observable result is the same.",
                "",
                "| Class | Method | Verdict | Note |",
                "| --- | --- | --- | --- |",
            ]
            for class_name, method, verdict, note in near_rows:
                lines.append(f"| `{class_name}` | `{method}` | {verdict} | {note} |")

    args.markdown.parent.mkdir(parents=True, exist_ok=True)
    args.markdown.write_text("\n".join(lines) + "\n", encoding="utf-8")

    print(f"classes={len(changed_classes)} methods={len(rows)} "
          f"operand-only={totals['operand-only']} near={totals['near']} structural={totals['structural']}")
    print(f"report={args.markdown}")
    print(f"tsv={args.tsv}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
