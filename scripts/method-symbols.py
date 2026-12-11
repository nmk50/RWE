#!/usr/bin/env python3
"""List fields written/read and methods called by one or more methods.

Usage:
  python scripts/method-symbols.py <classes-dir> <class> [method-substring ...]

With no method substring, lists every method. Fields are shown as Class.name
(members are normalized to their simple name); calls as Class.method(desc).
Read-only: it only runs javap.
"""

from __future__ import annotations

import os
import re
import shutil
import subprocess
import sys
from pathlib import Path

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
    raise SystemExit("method-symbols: cannot find javap; set JAVA_HOME")


def parse(text: str) -> list[dict]:
    methods: list[dict] = []
    current: dict | None = None
    for line in text.splitlines():
        if METHOD_RE.match(line):
            current = {"sig": line.strip(), "ops": []}
            methods.append(current)
            continue
        if current is None:
            continue
        match = INSTR_RE.match(line)
        if match:
            current["ops"].append((match.group(1), (match.group(2) or "").strip()))
    return methods


def summarize(ops: list[tuple[str, str]]) -> dict[str, list[str]]:
    put: list[str] = []
    get: list[str] = []
    calls: list[str] = []
    consts: list[str] = []
    for opcode, operand in ops:
        field = re.search(r"// Field ([^:]+):", operand)
        method = re.search(r"// (?:Method|InterfaceMethod) ([^:]+):", operand)
        if field:
            name = field.group(1).replace("com/corrodinggames/rts/", "").replace("io/github/rwx/", "")
            if opcode.startswith("put"):
                put.append(name)
            elif opcode.startswith("get"):
                get.append(name)
        if method:
            calls.append(method.group(1).replace("com/corrodinggames/rts/", "").replace("io/github/rwx/", ""))
        if "//" in operand and opcode.startswith(("ldc", "bipush", "sipush", "iconst", "fconst", "dconst", "lconst")):
            consts.append(operand.split("//", 1)[1].strip())
    return {"put": put, "get": get, "calls": calls, "consts": consts}


def main() -> int:
    if len(sys.argv) < 3:
        print(__doc__)
        return 2
    classes = Path(sys.argv[1])
    class_name = sys.argv[2]
    wanted = sys.argv[3:]
    javap = find_javap()
    result = subprocess.run(
        [javap, "-c", "-p", "-classpath", str(classes), class_name],
        capture_output=True, text=True, encoding="utf-8", errors="replace",
    )
    if result.returncode != 0:
        print(result.stderr, file=sys.stderr)
        return 1
    methods = parse(result.stdout)
    for method in methods:
        if wanted and not any(item in method["sig"] for item in wanted):
            continue
        summary = summarize(method["ops"])
        print(f"### {method['sig']}")
        for key in ("put", "calls", "consts"):
            values = summary[key]
            if values:
                print(f"{key} ({len(values)}):")
                for value in values:
                    print(f"  {value}")
        print()

    if wanted:
        put_all: list[str] = []
        for method in methods:
            if any(item in method["sig"] for item in wanted):
                put_all += summarize(method["ops"])["put"]
        counts: dict[str, int] = {}
        for name in put_all:
            counts[name] = counts.get(name, 0) + 1
        print("### union of field writes")
        for name in sorted(counts):
            print(f"  {name}\t{counts[name]}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
