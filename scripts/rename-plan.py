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

用法（预检 → 计划 → 执行 → 验证）:

    # 0. 预检（改声明前）：目标名占用 / 保留名 / 关键字 / 重载重绑定 / TOKEN 冲突
    python3 scripts/rename-plan.py precheck plan.tsv core/src/main/java/.../Bar.java

    # 1. 看影响面：短成员和调用点数量
    python3 scripts/rename-plan.py plan com.foo.Bar com.foo.Baz

    # 2. 改声明（只改指定文件；decl 会自动先跑 precheck，ERROR 时拒绝执行）
    python3 scripts/rename-plan.py decl plan.tsv core/src/main/java/.../Bar.java

    # 3. 编译，把错误输出存成文件，然后修调用点（可重复执行）
    python3 scripts/rename-plan.py fix plan.tsv /tmp/javac.log

    # 4. 验证：源码残留 + 字节码审计（旧签名引用必须为 0）+ 改动行核对
    python3 scripts/rename-plan.py verify plan.tsv core/src/main/java/.../Bar.java --log /tmp/javac.log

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


def _display_path(path):
    """相对路径（兼容传入相对路径或绝对路径；越界时退回原样）。"""
    try:
        return path.resolve().relative_to(ROOT.resolve())
    except ValueError:
        return path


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
                    print(f"[剩余] {_display_path(path)}:{line}  {pattern}")
                    remaining += 1
        for old, _ in tokens:
            pattern = r"(?<![\w$])" + re.escape(old) + r"\s*\("
            for match in re.finditer(pattern, text):
                line = text.count("\n", 0, match.start()) + 1
                print(f"[剩余] {_display_path(path)}:{line}  TOKEN {old}")
                remaining += 1
    print("剩余命中:", remaining)
    return 1 if remaining else 0


# ---------------------------------------------------------------------------
# 预检（precheck）与验证（verify）
# ---------------------------------------------------------------------------

RESERVED_NAMES = {
    "equals", "hashCode", "toString", "compareTo", "finalize",
    "clone", "getClass", "notify", "notifyAll", "wait",
}
JAVA_KEYWORDS = {
    "abstract", "assert", "boolean", "break", "byte", "case", "catch", "char", "class",
    "const", "continue", "default", "do", "double", "else", "enum", "extends", "final",
    "finally", "float", "for", "goto", "if", "implements", "import", "instanceof", "int",
    "interface", "long", "native", "new", "package", "private", "protected", "public",
    "return", "short", "static", "strictfp", "super", "switch", "synchronized", "this",
    "throw", "throws", "transient", "try", "void", "volatile", "while", "true", "false", "null",
}

METHOD_DECL = re.compile(
    r"(?m)^[ \t]*(?P<mods>(?:(?:public|protected|private|static|final|synchronized|abstract|native|strictfp)\s+)+)"
    r"(?P<ret>[\w$<>\[\],.?\s]+?)\s+(?P<name>[A-Za-z_$][\w$]*)\s*\((?P<args>[^;{}]*?)\)\s*"
    r"(?:throws\s+[^;{}]+)?\{"
)
FIELD_DECL = re.compile(
    r"(?m)^[ \t]*(?P<mods>(?:(?:public|protected|private|static|final|transient|volatile)\s+)+)"
    r"(?P<type>[\w$<>\[\],.?]+)\s+(?P<name>[A-Za-z_$][\w$]*)\s*(?:=|;)"
)

JVM_CLASS_HEADER = re.compile(
    r"^(?:public |protected |private )?(?:final |abstract |static )*(?:class|interface|enum) ([\w.$]+)")
JVM_CALL = re.compile(r"// (?:Method|InterfaceMethod) ([\w./$]+)\.([\w$<>]+):\(([^)]*)\)(\S+)")
JVM_SELF = re.compile(r"// (?:Method|InterfaceMethod) ([\w$<>]+):\(([^)]*)\)(\S+)")
PRIMITIVES = {"I": "int", "J": "long", "F": "float", "D": "double", "Z": "boolean",
              "B": "byte", "C": "char", "S": "short", "V": "void"}


def norm_type(t):
    t = re.sub(r"\s+", "", t)
    while "<" in t and ">" in t:
        nt = re.sub(r"<[^<>]*>", "", t)
        if nt == t:
            break
        t = nt
    t = t.replace("...", "[]")
    if "." in t:
        t = t.rsplit(".", 1)[-1]
    return t


def split_params(text):
    text = re.sub(r"@\w+(?:\([^)]*\))?\s*", "", text)
    parts, depth, cur = [], 0, ""
    for ch in text:
        if ch == "<":
            depth += 1
        elif ch == ">":
            depth = max(0, depth - 1)
        if ch == "," and depth == 0:
            parts.append(cur)
            cur = ""
        else:
            cur += ch
    if cur.strip():
        parts.append(cur)
    return [p.strip() for p in parts if p.strip()]


def param_type(part):
    part = re.sub(r"^(?:final\s+)+", "", part.strip())
    m = re.match(r"^(.*?)\s*([A-Za-z_$][\w$]*)$", part)
    return norm_type(m.group(1)) if m else norm_type(part)


def parse_decls(text):
    """解析源码里的方法/字段声明（名字、参数简单类型、返回类型、行号）。"""
    decls = []
    for m in METHOD_DECL.finditer(text):
        raw = m.group("args").strip()
        args = tuple(param_type(p) for p in split_params(raw)) if raw else ()
        decls.append({"kind": "method", "name": m.group("name"), "args": args,
                      "ret": norm_type(m.group("ret")),
                      "line": text.count("\n", 0, m.start()) + 1})
    for m in FIELD_DECL.finditer(text):
        decls.append({"kind": "field", "name": m.group("name"), "args": (),
                      "ret": norm_type(m.group("type")),
                      "line": text.count("\n", 0, m.start()) + 1})
    return decls


def new_name_from_text(new_text):
    """从声明新文本里提取新名（如 `\\1isFoo(int \\2)` -> isFoo）。"""
    t = re.sub(r"\\\d+", "", new_text)
    m = re.search(r"([A-Za-z_$][\w$]*)\s*\(", t)
    if m:
        return m.group(1)
    m = re.search(r"([A-Za-z_$][\w$]*)\s*(?::|;|=)", t)
    if m:
        return m.group(1)
    m = re.search(r"([A-Za-z_$][\w$]*)", t)
    return m.group(1) if m else None


def old_name_from_regex(old_regex):
    """从声明旧正则里提取旧名（如 `(public\\s+void\\s+)a\\(...` -> a）。"""
    m = re.search(r"([A-Za-z_$][\w$]*)\\\(", old_regex)
    if m:
        return m.group(1)
    m = re.search(r"([A-Za-z_$][\w$]*)\s*(?:\\s\*)?(?:;|=|:)", old_regex)
    if m:
        return m.group(1)
    return None


def _decl_from_match(text):
    """从旧正则命中的声明文本里解析出 (name, args)。"""
    m = re.search(r"([A-Za-z_$][\w$]*)\s*\(([^)]*)\)", text)
    if m:
        raw = m.group(2).strip()
        args = tuple(param_type(p) for p in split_params(raw)) if raw else ()
        return {"kind": "method", "name": m.group(1), "args": args}
    return None


def _kt_old_refs(old_names):
    """Kotlin 源码里对旧名的调用（fix 不解析 Kotlin 编译日志，需提示手工同步）。"""
    kt_dir = ROOT / "core/src/main/kotlin"
    hits = []
    if not kt_dir.is_dir() or not old_names:
        return hits
    pats = [(n, re.compile(r"(?<![\w$])" + re.escape(n) + r"\s*\(")) for n in old_names]
    for kp in sorted(kt_dir.rglob("*.kt")):
        ktext = kp.read_text(encoding="utf-8", errors="replace")
        for n, pat in pats:
            for m in pat.finditer(ktext):
                line = ktext.count("\n", 0, m.start()) + 1
                hits.append(f"{kp.relative_to(ROOT)}:{line} {n}(")
    return hits


def precheck(map_path, files, quiet=False):
    """改声明前的静态预检：目标名占用 / 保留名 / 重载重绑定 / TOKEN 冲突 / Kotlin 引用。"""
    rows, tokens = load_map(map_path)
    errors, warns, notes = [], [], []
    seen = set()

    def add(bucket, msg):
        if msg not in seen:
            seen.add(msg)
            bucket.append(msg)

    files = [str(f) for f in files if not str(f).startswith("-")]
    sources = {}
    for f in files:
        p = pathlib.Path(f)
        if not p.exists():
            add(errors, f"文件不存在: {f}")
            continue
        sources[f] = p.read_text(encoding="utf-8", errors="replace")
    decls = {f: parse_decls(src) for f, src in sources.items()}

    # TOKEN 同一旧名映射到多个不同新名（全局单映射会误改）
    token_targets = {}
    for old, new in tokens:
        token_targets.setdefault(old, set()).add(new)
    for old, news in token_targets.items():
        if len(news) > 1:
            add(errors, f"TOKEN 冲突: 旧名 {old} 映射到多个新名 {sorted(news)}（TOKEN 是全局单映射，应改用声明正则或逐行替换）")

    for old_regex, new_text, _, _ in rows:
        if not old_regex:
            continue
        old_name = old_name_from_regex(old_regex)
        new_name = new_name_from_text(new_text)
        if not new_name:
            add(warns, f"无法从新文本提取新名: {new_text!r}")
            continue
        if new_name in RESERVED_NAMES:
            add(errors, f"保留名冲突: {new_name} 是 Object/Comparable 覆盖方法名，不能作为新名")
        if new_name in JAVA_KEYWORDS:
            add(errors, f"关键字冲突: {new_name} 是 Java 关键字")
        if old_name and old_name == new_name:
            add(warns, f"新名与旧名相同: {old_name}")

        matched_any = False
        for f, src in sources.items():
            for m in re.finditer(old_regex, src):
                matched_any = True
                decl = _decl_from_match(m.group(0))
                if decl and old_name:
                    # 旧名的其他重载：改名后调用点可能静默绑定到它们
                    for d in decls.get(f, []):
                        if d["kind"] == decl["kind"] and d["name"] == old_name and d["args"] != decl["args"]:
                            add(warns, f"重绑定风险: {f} 中旧名 {old_name} 还有其他重载 {d['name']}({', '.join(d['args'])}) 行 {d['line']}，调用点可能静默绑定")
                for d in decls.get(f, []):
                    if d["name"] == new_name:
                        if decl and d["kind"] == decl["kind"] and d["args"] == decl["args"]:
                            add(errors, f"目标名占用: {f} 已有同签名声明 {new_name}({', '.join(d['args'])}) 行 {d['line']}")
                        else:
                            add(warns, f"目标名已存在同名声明: {f}:{d['line']} {new_name}")
        if not matched_any and sources:
            add(warns, f"旧正则未匹配任何声明: {old_regex[:70]}")

    for old, new in tokens:
        if new in RESERVED_NAMES:
            add(errors, f"保留名冲突: {new} 是 Object/Comparable 覆盖方法名")
        if new in JAVA_KEYWORDS:
            add(errors, f"关键字冲突: {new} 是 Java 关键字")
        for f, ds in decls.items():
            for d in ds:
                if d["name"] == new:
                    add(warns, f"目标名已存在同名声明: {f}:{d['line']} {new}（TOKEN {old}→{new}）")

    old_names = {old for old, _ in tokens} | {old_name_from_regex(r[0]) for r in rows if r[0]}
    old_names.discard(None)
    # 短旧名（<=2 字符）grep 命中太多、噪声大，只做整体提示；长名才逐条列
    long_old = {n for n in old_names if len(n) >= 3}
    short_old = old_names - long_old
    if short_old:
        add(notes, f"存在短旧名（{', '.join(sorted(short_old))}），Kotlin 侧可能有调用，fix 不解析 Kotlin 编译日志，需留意")
    kt_hits = _kt_old_refs(long_old)
    if kt_hits:
        add(notes, f"Kotlin 侧有 {len(kt_hits)} 处旧名调用（fix 不解析 Kotlin 编译日志，需手工同步）")
        for h in kt_hits[:10]:
            add(notes, "   " + h)

    if not quiet:
        print(f"预检: {map_path}  (正则规则 {len(rows)} 条 + TOKEN {len(tokens)} 条，文件 {len(files)} 个)")
        for e in errors:
            print(f"  [ERROR] {e}")
        for w in warns:
            print(f"  [WARN] {w}")
        for n in notes:
            print(f"  [NOTE] {n}")
        print(f"预检结果: {len(errors)} error, {len(warns)} warn")
    return 1 if errors else 0


def _desc_type(desc, i):
    if i >= len(desc):
        return "?", i
    if desc[i] == "[":
        t, j = _desc_type(desc, i + 1)
        return t + "[]", j
    if desc[i] == "L":
        j = desc.find(";", i)
        if j < 0:
            return "?", len(desc)
        name = desc[i + 1:j].rsplit("/", 1)[-1].rsplit("$", 1)[-1]
        return name, j + 1
    return PRIMITIVES.get(desc[i], desc[i]), i + 1


def _desc_args(desc):
    out, i = [], 0
    while i < len(desc):
        t, i = _desc_type(desc, i)
        out.append(t)
    return tuple(out)


def _desc_ret(desc):
    return _desc_type(desc, 0)[0]


def bytecode_refs():
    """全量 javap，返回 (cross, self) 两个 {owner: {(name,args,ret): count}}。"""
    if not CLASSES.is_dir():
        return {}, {}
    names = [".".join(p.relative_to(CLASSES).with_suffix("").parts) for p in sorted(CLASSES.rglob("*.class"))]
    javap = javap_bin()
    env = {"PATH": os.environ.get("PATH", ""), "HOME": os.environ.get("HOME", ""),
           "JAVA_HOME": os.environ.get("JAVA_HOME", ""),
           "SystemRoot": os.environ.get("SystemRoot", ""),
           "TEMP": os.environ.get("TEMP", ""), "TMP": os.environ.get("TMP", "")}
    cross = {}
    selfc = {}
    cur = None
    for i in range(0, len(names), 60):
        r = subprocess.run([javap, "-p", "-c", "-classpath", str(CLASSES)] + names[i:i + 60],
                           capture_output=True, env=env)
        for line in r.stdout.decode("utf-8", errors="replace").splitlines():
            m = JVM_CLASS_HEADER.match(line)
            if m:
                cur = m.group(1)
                continue
            m = JVM_CALL.search(line)
            if m:
                owner, name, args, ret = m.groups()
                owner = owner.replace("/", ".")
                key = (name, _desc_args(args), _desc_ret(ret))
                d = cross.setdefault(owner, {})
                d[key] = d.get(key, 0) + 1
                continue
            m = JVM_SELF.search(line)
            if m and cur:
                name, args, ret = m.groups()
                key = (name, _desc_args(args), _desc_ret(ret))
                d = selfc.setdefault(cur, {})
                d[key] = d.get(key, 0) + 1
    return cross, selfc


def derive_class_name(path):
    p = pathlib.Path(path)
    text = p.read_text(encoding="utf-8", errors="replace")
    m = re.search(r"(?m)^\s*package\s+([\w.]+)\s*;", text)
    return (m.group(1) + "." + p.stem) if m else p.stem


def _git_changed_lines(path):
    r = subprocess.run(["git", "-C", str(ROOT), "diff", "-U0", "--", path],
                       capture_output=True)
    out = r.stdout.decode("utf-8", errors="replace")
    lines = set()
    for m in re.finditer(r"(?m)^@@ -\d+(?:,\d+)? \+(\d+)(?:,(\d+))? @@", out):
        start = int(m.group(1))
        cnt = int(m.group(2) or 1)
        lines.update(range(start, start + cnt))
    return lines


def argc_from_new_text(new_text):
    """从声明新文本的参数列表估算参数个数（`\\1foo(int \\2, boolean \\3)` -> 2）。"""
    t = re.sub(r"\\\d+", "", new_text)
    i = t.find("(")
    if i < 0:
        return None
    depth = 0
    commas = 0
    for ch in t[i:]:
        if ch == "(":
            depth += 1
        elif ch == ")":
            depth -= 1
            if depth == 0:
                break
        elif ch == "," and depth == 1:
            commas += 1
    inner = t[i + 1:t.rfind(")")].strip() if ")" in t else ""
    return 0 if not inner else commas + 1


def _check_residual(rows, tokens, files):
    """源码残留检查（verify 用）。

    与 check() 不同：声明正则只在该规则的「新声明所在文件」上检查
    （按新名匹配），避免其它类同名短方法被误报；调用正则才全文件检查。
    """
    paths = [pathlib.Path(f) for f in files]
    texts = {p: p.read_text(encoding="utf-8", errors="replace") for p in paths}
    decls = {p: parse_decls(txt) for p, txt in texts.items()}
    remaining = 0
    for old_regex, new_text, call_old, _call_new in rows:
        if not old_regex:
            continue
        new_name = new_name_from_text(new_text)
        argc = argc_from_new_text(new_text)
        decl_files = [p for p, ds in decls.items()
                      if any(d["name"] == new_name and (argc is None or len(d["args"]) == argc) for d in ds)]
        for p in decl_files:
            for m in re.finditer(old_regex, texts[p]):
                line = texts[p].count("\n", 0, m.start()) + 1
                print(f"[剩余] {_display_path(p)}:{line}  {old_regex}")
                remaining += 1
        if call_old:
            for p in paths:
                for m in re.finditer(call_old, texts[p]):
                    line = texts[p].count("\n", 0, m.start()) + 1
                    print(f"[剩余] {_display_path(p)}:{line}  {call_old}")
                    remaining += 1
    for old, _ in tokens:
        pattern = r"(?<![\w$])" + re.escape(old) + r"\s*\("
        for p in paths:
            for m in re.finditer(pattern, texts[p]):
                line = texts[p].count("\n", 0, m.start()) + 1
                print(f"[剩余] {_display_path(p)}:{line}  TOKEN {old}")
                remaining += 1
    print("剩余命中:", remaining)
    return 1 if remaining else 0


def _unexpected_changed_lines(changed, err_lines, lines, new_names):
    """改动行中既非编译错误行、也非声明行（含新名）的行号列表。"""
    out = []
    for ln in sorted(changed):
        if ln in err_lines:
            continue
        if 1 <= ln <= len(lines) and any(n in lines[ln - 1] for n in new_names):
            continue
        out.append(ln)
    return out


def verify(map_path, files, log_path=None):
    """改声明 + fix 之后的自动验证：源码残留 / 字节码审计 / 改动行核对。"""
    rows, tokens = load_map(map_path)
    files = [str(f) for f in files if not str(f).startswith("-")]
    errors = []

    print("== 1. 源码残留检查")
    if _check_residual(rows, tokens, files):
        errors.append("源码中仍有旧名残留")

    print("== 2. 字节码审计")
    if not CLASSES.is_dir():
        print("  跳过：找不到编译产物（先编译 :core:compileJava）")
    else:
        cross, selfc = bytecode_refs()
        all_owners = set(cross) | set(selfc)
        for f in files:
            cls = derive_class_name(f)
            text = pathlib.Path(f).read_text(encoding="utf-8", errors="replace")
            decls = parse_decls(text)
            owners = [o for o in all_owners if o == cls or o.startswith(cls + "$")]
            for old_regex, new_text, _, _ in rows:
                if not old_regex:
                    continue
                old_name = old_name_from_regex(old_regex)
                new_name = new_name_from_text(new_text)
                if not new_name:
                    continue
                argc = argc_from_new_text(new_text)
                nd = [d for d in decls if d["name"] == new_name and d["kind"] == "method"
                      and (argc is None or len(d["args"]) == argc)]
                for d in nd:
                    key = (new_name, d["args"], d["ret"])
                    cnt = sum(cross.get(o, {}).get(key, 0) + selfc.get(o, {}).get(key, 0) for o in owners)
                    oldcnt = 0
                    if old_name:
                        okey = (old_name, d["args"], d["ret"])
                        oldcnt = sum(cross.get(o, {}).get(okey, 0) + selfc.get(o, {}).get(okey, 0) for o in owners)
                    print(f"  {cls.rsplit('.', 1)[-1]}.{new_name}({', '.join(d['args'])}): "
                          f"新签名引用 {cnt}，旧签名引用 {oldcnt}")
                    if oldcnt:
                        errors.append(f"字节码仍引用旧签名: {cls}.{old_name}({', '.join(d['args'])}) x{oldcnt}")
                    if cnt == 0:
                        print(f"    [WARN] 新名在字节码中无引用（0 引用方法或尚未编译）")

    if log_path:
        print("== 3. 改动行核对（git diff vs 编译错误行）")
        sigs = error_signatures(log_path)
        err_map = {str(pathlib.Path(k).resolve()): set(v.keys()) for k, v in sigs.items()}
        new_names = set()
        for row in rows:
            n = new_name_from_text(row[1])
            if n:
                new_names.add(n)
        for t in tokens:
            new_names.add(t[1])
        for f in files:
            changed = _git_changed_lines(f)
            if not changed:
                continue
            errset = err_map.get(str(pathlib.Path(f).resolve()), set())
            lines = pathlib.Path(f).read_text(encoding="utf-8", errors="replace").split("\n")
            unexpected = _unexpected_changed_lines(changed, errset, lines, new_names)
            if unexpected:
                for ln in unexpected[:10]:
                    src = lines[ln - 1].strip()[:100] if 1 <= ln <= len(lines) else ""
                    print(f"  [WARN] 意外改动行 {f}:{ln} {src}")
                errors.append(f"{f} 有 {len(unexpected)} 处改动行既非编译错误行也非声明行")
            else:
                print(f"  {f}: 改动行核对通过（{len(changed)} 行 = 错误行 + 声明行）")

    print(f"验证结果: {'通过' if not errors else '失败'}")
    for e in errors:
        print(f"  [ERROR] {e}")
    return 1 if errors else 0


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
    if command == "precheck":
        if len(sys.argv) < 4:
            raise SystemExit("用法: rename-plan.py precheck <映射文件> <文件>...")
        return precheck(sys.argv[2], sys.argv[3:])
    if command == "verify":
        args = sys.argv[2:]
        log_path = None
        if "--log" in args:
            i = args.index("--log")
            log_path = args[i + 1] if i + 1 < len(args) else None
            del args[i:i + 2]
        if len(args) < 2:
            raise SystemExit("用法: rename-plan.py verify <映射文件> <文件>... [--log <编译日志>]")
        return verify(args[0], args[1:], log_path=log_path)
    if command in ("decl", "fix"):
        if len(sys.argv) < 4:
            raise SystemExit(f"用法: rename-plan.py {command} <映射文件> <文件或编译日志>...")
        rows, tokens = load_map(sys.argv[2])
        targets = sys.argv[3:]
        if command == "decl":
            force = "--force" in targets
            tfiles = [t for t in targets if t != "--force"]
            if not force:
                if precheck(sys.argv[2], tfiles) != 0:
                    print("预检未通过，未执行 decl（--force 可强制）")
                    return 1
            apply_decl(rows, tfiles)
        elif command == "fix":
            for log in targets:
                apply_calls(rows, tokens, log)
        return 0
    print(__doc__)
    return 2


if __name__ == "__main__":
    sys.exit(main())
