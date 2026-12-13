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

【token 模式】—— 推荐用于调用点，避免复杂参数导致的正则漏网：

    TOKEN<TAB>旧方法名<TAB>新方法名

token 模式只替换方法名标识符，不解析参数结构，因此天然支持字符串拼接、
this.field、强制转换、嵌套调用等任意参数形式。它利用 javac 错误信息中的
方法签名（如「对于 d(String,String), 找不到合适的方法」「符号: 方法 g(int)」）
对同一行内的多个同名调用做参数个数消歧；签名不可得时只在该行仅有一个同名
调用时替换，其余情况打印 [跳过] 交人工确认。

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

TOKEN_MARK = "TOKEN"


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
    """返回 (正则规则, token规则)。正则规则为 4 列，token 规则为 (旧名, 新名)。"""
    rows = []
    tokens = []
    # utf-8-sig 兼容带 BOM 的 TSV（Windows 工具写入时常见），
    # 否则首行 '# 注释' 的 '#' 前会多出 \ufeff，被误当作数据行。
    for line in pathlib.Path(path).read_text(encoding="utf-8-sig").splitlines():
        if not line.strip() or line.lstrip().startswith("#"):
            continue
        parts = line.split("\t")
        if parts[0].strip() == TOKEN_MARK:
            old = parts[1].strip() if len(parts) > 1 else ""
            new = parts[2].strip() if len(parts) > 2 else ""
            if old and new:
                tokens.append((old, new))
            continue
        while len(parts) < 4:
            parts.append("")
        rows.append(parts[:4])
    return rows, tokens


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


ERROR_LINE = re.compile(r"(.+?):(\d+): (?:错误|error)", re.I)
# javac 中文/英文错误里的方法签名
SIG_PATTERNS = [
    re.compile(r"对于([\w$]+)\(([^)]*)\),?\s*找不到合适的方法"),
    re.compile(r"no suitable method found for ([\w$]+)\(([^)]*)\)", re.I),
    re.compile(r"符号:\s*方法\s+([\w$]+)\(([^)]*)\)"),
    re.compile(r"symbol:\s*method\s+([\w$]+)\(([^)]*)\)", re.I),
]
# 只有方法名、参数签名不可得（如「不兼容的类型」「无法将类 X 的方法 f 应用到给定类型」）
NAME_ONLY_PATTERNS = [
    re.compile(r"无法将类\s+[\w.$]+中的方法\s+([\w$]+)\s*应用到给定类型"),
    re.compile(r"method\s+([\w$]+)\s+in\s+class\s+[\w.$]+\s+cannot be applied", re.I),
]


def arg_count(sig_args):
    """按参数签名字符串统计参数个数（忽略 < > 内的逗号）。"""
    text = sig_args.strip()
    if not text:
        return 0
    depth = 0
    count = 1
    for ch in text:
        if ch in "<(":
            depth += 1
        elif ch in ">)":
            depth -= 1
        elif ch == "," and depth == 0:
            count += 1
    return count


def error_lines(log_path):
    """兼容旧接口：返回 {文件: {行号}}。"""
    files = {}
    for path, info in error_signatures(log_path).items():
        files[path] = set(info.keys())
    return files


def error_signatures(log_path):
    """解析编译日志，返回 {文件: {行号: {方法名: {参数个数集合}}}}。

    签名不可得的方法名用空集合表示，交给调用方决定如何处理。
    """
    result = {}
    cur_file = None
    cur_line = None
    for raw in pathlib.Path(log_path).read_text(encoding="utf-8", errors="replace").splitlines():
        line = raw.strip()
        err = ERROR_LINE.match(line)
        if err:
            cur_file, cur_line = err.group(1), int(err.group(2))
            result.setdefault(cur_file, {}).setdefault(cur_line, {})
            for pattern in SIG_PATTERNS:
                m = pattern.search(line)
                if m:
                    result[cur_file][cur_line].setdefault(m.group(1), set()).add(arg_count(m.group(2)))
            for pattern in NAME_ONLY_PATTERNS:
                m = pattern.search(line)
                if m:
                    result[cur_file][cur_line].setdefault(m.group(1), set())
            continue
        if cur_file is None or cur_line is None:
            continue
        # 「符号:」/「symbol:」行归属于最近的错误行
        for pattern in SIG_PATTERNS[2:]:
            m = pattern.search(line)
            if m:
                result[cur_file][cur_line].setdefault(m.group(1), set()).add(arg_count(m.group(2)))
    return result


# 匹配「标识符 (」，前置不能是标识符字符（允许 '.'，以覆盖 receiver.name( 形式）
CALL_TOKEN = re.compile(r"(?<![\w$])([A-Za-z_$][\w$]*)(\s*\()")


def _scan_calls(text):
    """扫描一行源码里的调用 token。

    返回 [(name, name_start, name_end, argcount)]。括号与字符串感知，
    因此字符串字面量里的括号不会被误当作嵌套。
    """
    calls = []
    n = len(text)
    for m in CALL_TOKEN.finditer(text):
        name = m.group(1)
        open_idx = m.end() - 1  # '(' 的位置
        depth = 0
        i = open_idx
        str_ch = None
        escaped = False
        commas = 0
        closed = -1
        while i < n:
            ch = text[i]
            if str_ch:
                if escaped:
                    escaped = False
                elif ch == "\\":
                    escaped = True
                elif ch == str_ch:
                    str_ch = None
            else:
                if ch in ('"', "'"):
                    str_ch = ch
                elif ch == "(":
                    depth += 1
                elif ch == ")":
                    depth -= 1
                    if depth == 0:
                        closed = i
                        break
                elif ch == "," and depth == 1:
                    commas += 1
            i += 1
        if closed < 0:
            continue  # 跨行调用，本行无法处理
        inner = text[open_idx + 1:closed].strip()
        argc = 0 if not inner else commas + 1
        calls.append((name, m.start(1), m.end(1), argc))
    return calls


def replace_tokens_in_line(text, token_rules, signatures):
    """对单行做 token 替换。返回 (新文本, 替换数, 跳过说明列表)。"""
    calls = _scan_calls(text)
    edits = []
    skipped = []
    for name, start, end, argc in calls:
        new_name = None
        for old, new in token_rules:
            if name == old:
                new_name = new
                break
        if new_name is None:
            continue
        same = [c for c in calls if c[0] == name]
        expected = signatures.get(name)
        if len(same) > 1:
            # 同行多个同名调用：只有签名能消歧时才替换匹配者
            if not expected or argc not in expected:
                skipped.append(name)
                continue
        elif expected and argc not in expected:
            # 同行仅一个调用，但 javac 报的签名与源码参数个数不符。
            # 某些错误（如「无法将类 X 的方法 a 应用到给定类型」）会把参数
            # 个数解析错；此时报错行上的唯一同名调用就是要改的目标，仍替换。
            pass
        edits.append((start, end, new_name))
    for start, end, new_name in reversed(edits):
        text = text[:start] + new_name + text[end:]
    return text, len(edits), list(dict.fromkeys(skipped))


def apply_token_calls(tokens, log_path):
    """按编译错误 + token 规则替换调用点，返回替换数。"""
    sigs = error_signatures(log_path)
    changed = 0
    for path, info in sigs.items():
        p = pathlib.Path(path)
        if not p.exists():
            continue
        content = p.read_text(encoding="utf-8")
        lines = content.split("\n")
        dirty = False
        for lineno in sorted(info):
            if lineno - 1 >= len(lines):
                continue
            idx = lineno - 1
            original = lines[idx]
            replaced, n, skipped = replace_tokens_in_line(original, tokens, info[lineno])
            if skipped:
                print(f"[跳过] {p.name}:{lineno} 同名调用无法消歧: {','.join(skipped)}")
            if n:
                lines[idx] = replaced
                changed += n
                dirty = True
        if dirty:
            p.write_text("\n".join(lines), encoding="utf-8", newline="\n")
            print(f"改调用点: {path}")
    return changed


def apply_calls(rows, tokens, log_path):
    changed = 0
    if tokens:
        changed += apply_token_calls(tokens, log_path)
    files = error_lines(log_path)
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


def check(rows, tokens, files):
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
        for old, _ in tokens:
            pattern = r"(?<![\w$])" + re.escape(old) + r"\s*\("
            for match in re.finditer(pattern, text):
                line = text.count("\n", 0, match.start()) + 1
                print(f"[剩余] {path.relative_to(ROOT)}:{line}  TOKEN {old}")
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
        rows, tokens = load_map(sys.argv[2])
        return check(rows, tokens, sys.argv[3:])
    if command in ("decl", "fix"):
        if len(sys.argv) < 4:
            raise SystemExit(f"用法: rename-plan.py {command} <映射文件> <文件或编译日志>...")
        rows, tokens = load_map(sys.argv[2])
        targets = sys.argv[3:]
        if command == "decl":
            apply_decl(rows, targets)
        elif command == "fix":
            for log in targets:
                apply_calls(rows, tokens, log)
        return 0
    print(__doc__)
    return 2


if __name__ == "__main__":
    sys.exit(main())
