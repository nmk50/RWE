"""统计 AbstractUnitAction / PopupQueueAction 方法族的调用点。

做法：
1. 从源码解析继承关系，找出 AbstractUnitAction 的全部子类（含间接）。
2. 对编译产物运行 javap -c，统计 owner 属于该族、且方法名是 a/b/c/d/K 的调用指令。

用法: python3 scripts/action-family-impact.py
"""
import os
import pathlib
import re
import subprocess
from collections import Counter, defaultdict

ROOT = pathlib.Path(__file__).resolve().parent.parent
SRC = ROOT / "core/src/main/java"
CLASSES = ROOT / "core/build/classes/java/main"

EXTENDS = re.compile(r"\bclass\s+([A-Za-z0-9_$]+)\s+extends\s+([A-Za-z0-9_$.]+)")


def javap():
    home = os.environ.get("JAVA_HOME")
    if home:
        candidate = pathlib.Path(home) / "bin" / ("javap.exe" if os.name == "nt" else "javap")
        if candidate.exists():
            return str(candidate)
    return "javap"


def hierarchy():
    parents = {}
    fqcn_of = {}
    for path in SRC.rglob("*.java"):
        rel = path.relative_to(SRC).with_suffix("")
        package = ".".join(rel.parts[:-1])
        fqcn_of[rel.name if rel.name else ""] = f"{package}.{rel.name}" if package else rel.name
        text = path.read_text(encoding="utf-8", errors="replace")
        for simple, parent in EXTENDS.findall(text):
            parents[simple] = parent
    children = defaultdict(set)
    for child, parent in parents.items():
        children[parent.split(".")[-1]].add(child)
    family = set()
    stack = ["AbstractUnitAction", "PopupQueueAction"]
    while stack:
        name = stack.pop()
        if name in family:
            continue
        family.add(name)
        stack.extend(children.get(name, ()))
    full = set()
    for path in SRC.rglob("*.java"):
        rel = path.relative_to(SRC).with_suffix("")
        if rel.name in family:
            full.add(".".join(rel.parts))
    return family, full


def main():
    family, full = hierarchy()
    impl = Counter()
    calls = Counter()
    per_method = Counter()
    javap_bin = javap()
    for path in SRC.rglob("*.java"):
        text = path.read_text(encoding="utf-8", errors="replace")
        for simple in family:
            for match in re.finditer(r"^\s*public[^;{]*\b([abcdK])\s*\(", text, re.MULTILINE):
                impl[match.group(1)] += 1
    all_classes = []
    for entry in CLASSES.rglob("*.class"):
        rel = entry.relative_to(CLASSES).with_suffix("")
        all_classes.append(".".join(rel.parts))
    for cls in sorted(all_classes):
        result = subprocess.run([javap_bin, "-p", "-c", "-classpath", str(CLASSES), cls],
                                capture_output=True, text=True, errors="replace")
        for line in result.stdout.splitlines():
            match = re.search(r"// (?:Method|InterfaceMethod) ([\w./$]+)\.([abcdK]):\(([^)]*)\)", line)
            if not match:
                continue
            owner, name, args = match.groups()
            owner = owner.replace("/", ".")
            if owner in full:
                calls[name] += 1
                per_method[f"{name}({args})"] += 1
    print("Action 族的类数:", len(full))
    print("调用点总数:", sum(calls.values()))
    for name, count in sorted(calls.items()):
        print(f"  名字 {name}: {count}")
    print("按签名:")
    for sig, count in sorted(per_method.items(), key=lambda kv: -kv[1]):
        print(f"  {sig}: {count}")


if __name__ == "__main__":
    main()
