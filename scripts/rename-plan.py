#!/usr/bin/env python3
"""重命名计划工具：统计影响面、改声明、按编译错误修调用点。

配合 docs/rewrite-conventions.md 使用。一个映射文件驱动整个改名流程，
不再为每批手写一次性脚本。

映射文件格式（TSV，一行一个成员，`#` 开头是注释）：

    声明旧正则<TAB>声明新文本<TAB>调用旧正则<TAB>调用新文本

- 第 1、2 列用于 `decl` 子命令，改类里的方法/字段声明。
- 第 3、4 列用于 `fix` 子命令，只改编译错误报告的那几行，避免误改别的接收者。
- 正则里可用反斜杠分组，例如 `\\.b\\(([^(),]*)\\)` -> `.isAvailableWithoutQueue(\\1)`。
- 某一列留空表示这一步不做。

用法:

    # 1. 看影响面：短成员和调用点数量
    python3 scripts/rename-plan.py plan com.foo.Bar com.foo.Baz

    # 2. 改声明（只改指定文件）
    python3 scripts/rename-plan.py decl plan.tsv core/src/main/java/.../Bar.java

    # 3. 编译，把错误输出存成文件，然后修调用点（可重复执行）
    python3 scripts/rename-plan.py fix plan.tsv /tmp/javac.log

    # 4. 确认旧声明已清空
    python3 scripts/rename-plan.py check plan.tsv

环境变量:
    JAVAP         javap 路径；默认用 JAVA_HOME 或 PATH
    NEW_CLASSES   编译产物目录；默认 core/build/classes/java/main
"""
import os
import pathlib
import re
import subprocess
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
CLASSES = pathlib.Path(os.environ.get("NEW_CLASSES", ROOT / "core/build/classes/java/main"))
if not CLASSES.is_absolute():
    CLASSES = ROOT / CLASSES


def javap_bin():
    explicit = os.environ.get("JAVAP")
    if explicit:
        return explicit
    home = os.environ.get("JAVA_HOME")
    if home:
        candidate = pathlib.Path(home) / "bin" / ("javap.exe" if os.name == "nt" else "javap")
        if candidate.exists():
            return str(candidate)
    return "javap"


def all_class_names():
    names = []
    for entry in CLASSES.rglob("*.class"):
        rel = entry.relative_to(CLASSES).with_suffix("")
        names.append(".".join(rel.parts))
    return names


CALL = re.compile(r"// (?:Method|InterfaceMethod) ([\w./$]+)\.([\w$<>]+):\(([^)]*)\)")
SELF_CALL = re.compile(r"// (?:Method|InterfaceMethod) ([\w$<>]+):\(([^)]*)\)")


def plan(targets):
    if not CLASSES.is_dir():
        raise SystemExit(f"rename-plan: 找不到编译产物 {CLASSES}")
    targets = set(targets)
    javap = javap_bin()
    calls = {}
    for cls in sorted(all_class_names()):
        result = subprocess.run([javap, "-p", "-c", "-classpath", str(CLASSES), cls],
                                capture_output=True, text=True, errors="replace")
        for line in result.stdout.splitlines():
            match = CALL.search(line)
            if match:
                owner, name, args = match.groups()
                owner = owner.replace("/", ".")
                if owner in targets:
                    key = (owner, name, args)
                    calls[key] = calls.get(key, 0) + 1
                continue
            self_match = SELF_CALL.search(line)
            if self_match and cls in targets:
                name, args = self_match.groups()
                key = (cls, name, args)
                calls[key] = calls.get(key, 0) + 1

    for cls in sorted(targets):
        result = subprocess.run([javap, "-p", "-classpath", str(CLASSES), cls],
                                capture_output=True, text=True, errors="replace")
        if result.returncode != 0:
            print(f"[MISSING CLASS] {cls}")
            continue
        print(f"== {cls}")
        found = False
        for line in result.stdout.splitlines():
            stripped = line.strip()
            match = re.match(r"(?:[\w$<>\[\].]+ )+([\w$<>]+)\(([^)]*)\);", stripped)
            if not match:
                continue
            name, args = match.groups()
            if len(name) > 2:
                continue
            found = True
            count = calls.get((cls, name, args), 0)
            print(f"   {name}({args})   调用点 {count}")
        if not found:
            print("   （没有短方法）")

    print()
    print("短方法调用点合计:", sum(calls.values()))


def load_map(path):
    rows = []
    for line in pathlib.Path(path).read_text(encoding="utf-8").splitlines():
        if not line.strip() or line.lstrip().startswith("#"):
            continue
        parts = line.split("\t")
        while len(parts) < 4:
            parts.append("")
        rows.append(parts[:4])
    return rows


def apply_decl(rows, files):
    total = 0
    for rel in files:
        path = pathlib.Path(rel)
        text = path.read_text(encoding="utf-8")
        original = text
        for old, new, _, _ in rows:
            if not old:
                continue
            text2 = re.sub(old, new, text)
            if text2 != text:
                total += 1
                text = text2
        if text != original:
            path.write_text(text, encoding="utf-8", newline="\n")
            print(f"改声明: {rel}")
    print(f"声明替换 {total} 处")


def error_lines(log_path):
    files = {}
    for line in pathlib.Path(log_path).read_text(encoding="utf-8", errors="replace").splitlines():
        match = re.match(r"(.+?):(\d+): (?:错误|error)", line.strip())
        if match:
            files.setdefault(match.group(1), set()).add(int(match.group(2)))
    return files


def apply_calls(rows, log_path):
    files = error_lines(log_path)
    changed = 0
    for path, lines in files.items():
        p = pathlib.Path(path)
        if not p.exists():
            continue
        content = p.read_text(encoding="utf-8")
        rows_of_file = content.split("\n")
        is_java = p.suffix == ".java"
        for lineno in sorted(lines):
            if lineno - 1 >= len(rows_of_file):
                continue
            idx = lineno - 1
            text = rows_of_file[idx]
            if is_java and "@Override" in text:
                # 覆盖方法：声明在下面几行
                for offset in range(1, 6):
                    if idx + offset >= len(rows_of_file):
                        break
                    candidate = rows_of_file[idx + offset]
                    replaced = candidate
                    for old, new, _, _ in rows:
                        if old:
                            replaced = re.sub(old, new, replaced)
                    if replaced != candidate:
                        rows_of_file[idx + offset] = replaced
                        changed += 1
                        break
                continue
            replaced = text
            for _, _, call_old, call_new in rows:
                if call_old:
                    replaced = re.sub(call_old, call_new, replaced)
            if replaced != text:
                rows_of_file[idx] = replaced
                changed += 1
        new_content = "\n".join(rows_of_file)
        if new_content != content:
            p.write_text(new_content, encoding="utf-8", newline="\n")
            print(f"改调用点: {path}")
    print(f"调用点替换 {changed} 处")


def check(rows, files):
    paths = [pathlib.Path(f) for f in files]
    remaining = 0
    for path in paths:
        text = path.read_text(encoding="utf-8", errors="replace")
        for old, _, call_old, _ in rows:
            patterns = [p for p in (old, call_old) if p]
            for pattern in patterns:
                for match in re.finditer(pattern, text):
                    line = text.count("\n", 0, match.start()) + 1
                    print(f"[剩余] {path.relative_to(ROOT)}:{line}  {pattern}")
                    remaining += 1
    print("剩余命中:", remaining)
    return 1 if remaining else 0


def main():
    if len(sys.argv) < 2:
        print(__doc__)
        return 2
    command = sys.argv[1]
    if command == "plan":
        if len(sys.argv) < 3:
            raise SystemExit("用法: rename-plan.py plan <全限定类名>...")
        plan(sys.argv[2:])
        return 0
    if command == "check":
        if len(sys.argv) < 4:
            raise SystemExit("用法: rename-plan.py check <映射文件> <文件>...")
        return check(load_map(sys.argv[2]), sys.argv[3:])
    if command in ("decl", "fix"):
        if len(sys.argv) < 4:
            raise SystemExit(f"用法: rename-plan.py {command} <映射文件> <文件或编译日志>...")
        rows = load_map(sys.argv[2])
        targets = sys.argv[3:]
        if command == "decl":
            apply_decl(rows, targets)
        elif command == "fix":
            for log in targets:
                apply_calls(rows, log)
        else:
            return check(rows)
        return 0
    print(__doc__)
    return 2


if __name__ == "__main__":
    sys.exit(main())
