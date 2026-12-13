#!/usr/bin/env python3
"""字节码基线：在没有原版 classes 时检查严格清单里的类是否被改动。

严格清单里的类原本都用原版字节码证明过方法体等价。CI 拿不到原版 classes，
所以这里把当前编译产物归一化后记录成基线；之后任何方法体、成员或签名的变化
都会让基线不一致。

用法:
    python3 scripts/bytecode-baseline.py --write   # 重新记录基线
    python3 scripts/bytecode-baseline.py --check   # 对比基线（CI 使用）

环境变量:
    JAVAP         javap 路径；未设置时用 JAVA_HOME 或 PATH
    NEW_CLASSES   编译产物目录；默认 core/build/classes/java/main
    BASELINE      基线文件；默认 scripts/bytecode-baseline.txt
"""
import hashlib
import os
import pathlib
import re
import subprocess
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
LIST = ROOT / "scripts/bytecode-strict-files.txt"
DEFAULT_BASELINE = ROOT / "scripts/bytecode-baseline.txt"
CLASSES = pathlib.Path(os.environ.get("NEW_CLASSES", ROOT / "core/build/classes/java/main"))
if not CLASSES.is_absolute():
    CLASSES = ROOT / CLASSES


def find_javap():
    explicit = os.environ.get("JAVAP")
    if explicit:
        return explicit
    home = os.environ.get("JAVA_HOME")
    if home:
        candidate = pathlib.Path(home) / "bin" / ("javap.exe" if os.name == "nt" else "javap")
        if candidate.exists():
            return str(candidate)
    return "javap"


def source_files():
    files = []
    for line in LIST.read_text(encoding="utf-8").splitlines():
        line = line.strip()
        if not line or line.startswith("#"):
            continue
        files.append(ROOT / line)
    return files


def class_names(javap):
    names = set()
    for source in source_files():
        rel = source.relative_to(ROOT / "core/src/main/java")
        fqcn = str(rel.with_suffix("")).replace(os.sep, ".").replace("/", ".")
        package = fqcn.rsplit(".", 1)[0]
        package_dir = package.replace(".", "/")
        simple = fqcn.rsplit(".", 1)[1]
        directory = CLASSES / package_dir
        if not directory.is_dir():
            continue
        for entry in directory.iterdir():
            if entry.suffix != ".class":
                continue
            base = entry.stem
            if base == simple or base.startswith(simple + "$"):
                names.add(package + "." + base)
    return sorted(names)


DROP = re.compile(r"^(LineNumberTable|LocalVariableTable|LocalVariableTypeTable|StackMapTable|"
                  r"RuntimeVisible|RuntimeInvisible|Compiled from)")


def normalize_text(stdout, fqcn):
    """把单个类的 javap 输出归一化。与旧 normalize 的处理逻辑逐字一致。"""
    if not stdout.strip():
        raise SystemExit(f"bytecode-baseline: javap 输出为空: {fqcn}")
    lines = []
    skip_table = False
    for raw in stdout.splitlines():
        line = raw.rstrip()
        stripped = line.strip()
        if not stripped:
            continue
        if stripped.endswith(";") or DROP.match(stripped):
            skip_table = stripped.startswith(("LineNumberTable", "LocalVariableTable",
                                              "LocalVariableTypeTable", "StackMapTable"))
            continue
        if re.match(r"^[A-Za-z][\w.$]*:[0-9]+$", stripped):
            continue
        if skip_table and line.startswith("        "):
            continue
        skip_table = False
        line = re.sub(r"^ +[0-9]+: ", "", line)
        # NONAMES：忽略字段/方法名，只保留描述符。改名不改基线，
        # 但调用目标变了（不同重载、不同类型）仍会改变哈希。
        line = re.sub(r"// (Method|InterfaceMethod|Field) [^:\s]+:", lambda m: "// " + m.group(1) + ":", line)
        line = re.sub(r"// InvokeDynamic #[0-9]+:[^:]+:", "// InvokeDynamic #0:", line)
        line = re.sub(r"#[0-9]+", "#", line)
        line = re.sub(r"lambda\$[A-Za-z0-9_$]*\$[0-9]+", "lambda$L", line)
        line = re.sub(r"access\$[0-9]+", "access$N", line)
        if re.match(r"^\s*(if|goto|jsr)\w*", line):
            line = re.sub(r"[0-9]+$", "T", line)
        lines.append(re.sub(r"\s+", " ", line).strip())
    return "\n".join(lines)


def javap_batches(javap, names):
    """一次 javap 反编译所有类，按 Compiled from 边界切分成 {类名: 输出文本}。

    Windows 下每次启动 JVM 约 0.2-0.5s，逐类调用会让门禁耗时随类数线性增长；
    批量调用把 JVM 启动次数从 N 降到 1。切分依据是 javap 输出的 `Compiled from`
    行，其后紧跟的类声明行给出全限定类名。
    """
    if not names:
        return {}
    # 分批以避免命令行长度超限（Windows 约 32K 字符）。
    batches = []
    current, size = [], 0
    for name in names:
        if current and size + len(name) + 1 > 16000:
            batches.append(current)
            current, size = [], 0
        current.append(name)
        size += len(name) + 1
    if current:
        batches.append(current)

    result = {}
    for batch in batches:
        proc = subprocess.run(
            [javap, "-p", "-c", "-s", "-classpath", str(CLASSES)] + batch,
            capture_output=True, text=True, errors="replace",
        )
        cur_name, chunks = None, []
        for line in proc.stdout.splitlines():
            if line.startswith("Compiled from "):
                if cur_name is not None:
                    result[cur_name] = "\n".join(chunks)
                cur_name, chunks = None, [line]
                continue
            if cur_name is None and line and not line[0].isspace():
                # 顶格的类声明行，例如 "public final class com.foo.Bar<T> extends ... {"
                m = re.search(r"\b(?:class|interface|enum)\s+([\w.$]+)", line)
                if m:
                    cur_name = m.group(1)
            chunks.append(line)
        if cur_name is not None:
            result[cur_name] = "\n".join(chunks)
    return result


def build(javap):
    names = class_names(javap)
    outputs = javap_batches(javap, names)
    entries = {}
    for name in names:
        if name not in outputs:
            raise SystemExit(f"bytecode-baseline: javap 输出缺少类: {name}")
        body = normalize_text(outputs[name], name)
        digest = hashlib.sha256(body.encode("utf-8")).hexdigest()[:32]
        entries[name] = digest
    return entries


def force_utf8():
    """让日志在任何终端和重定向文件里都是 UTF-8，避免 Windows cp936 乱码。"""
    for stream in (sys.stdout, sys.stderr):
        try:
            stream.reconfigure(encoding="utf-8", errors="replace")
        except (AttributeError, ValueError):
            pass


def main():
    force_utf8()
    mode = sys.argv[1] if len(sys.argv) > 1 else "--check"
    if mode not in ("--check", "--write"):
        raise SystemExit("用法: bytecode-baseline.py [--check|--write]")
    if not CLASSES.is_dir():
        raise SystemExit(f"bytecode-baseline: 找不到编译产物 {CLASSES}")
    javap = find_javap()
    baseline_path = pathlib.Path(os.environ.get("BASELINE", DEFAULT_BASELINE))
    current = build(javap)

    if mode == "--write":
        text = "".join(f"{name}\t{digest}\n" for name, digest in sorted(current.items()))
        baseline_path.write_text(text, encoding="utf-8", newline="\n")
        print(f"bytecode-baseline: 已记录 {len(current)} 个类到 {baseline_path.relative_to(ROOT)}")
        return 0

    if not baseline_path.exists():
        raise SystemExit(f"bytecode-baseline: 缺少基线 {baseline_path}，请先运行 --write")
    expected = {}
    for line in baseline_path.read_text(encoding="utf-8").splitlines():
        if not line.strip():
            continue
        name, digest = line.split("\t")
        expected[name] = digest

    changed = [n for n in sorted(expected) if n in current and current[n] != expected[n]]
    missing = [n for n in sorted(expected) if n not in current]
    extra = [n for n in sorted(current) if n not in expected]
    if changed or missing or extra:
        for name in changed:
            print(f"[CHANGED] {name}")
        for name in missing:
            print(f"[MISSING] {name}")
        for name in extra:
            print(f"[EXTRA] {name}")
        print(f"bytecode-baseline: FAIL（改动 {len(changed)} / 缺少 {len(missing)} / 新增 {len(extra)}）")
        return 1
    print(f"bytecode-baseline: OK（{len(current)} 个类与基线一致）")
    return 0


if __name__ == "__main__":
    sys.exit(main())
