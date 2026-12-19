#!/usr/bin/env python3
"""按包统计反编译重写的覆盖率。

对每个包统计：
    files        源文件数
    marked       仍含 JADX renamed 标记的文件数
    rewritten    已进入 scripts/rewritten-files.txt 的文件数
    strict       已进入 scripts/bytecode-strict-files.txt 的文件数
    short        仍存在单字母方法或字段声明的文件数

用法:
    python3 scripts/coverage-report.py            # 文本表格
    python3 scripts/coverage-report.py --markdown # Markdown 表格
    python3 scripts/coverage-report.py --top 20   # 只看剩余最多的包
"""
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
SRC = ROOT / "core/src/main/java"
MARKER = "JADX INFO: renamed from"

# 继承自原版的第三方实现，明确不列入改造对象，避免长期污染“仍有标记”指标。
EXCLUDED_PACKAGES = ("net.rudp",)
EXCLUDED_NOTE = "net.rudp.*（第三方 Reliable UDP，继承自原版，不作为改造对象）"


def is_excluded(package):
    return any(package == p or package.startswith(p + ".") for p in EXCLUDED_PACKAGES)

METHOD = re.compile(
    r"^[ \t]*(?:public |protected |private |static |final |abstract |synchronized |native |default )*"
    r"[A-Za-z_$][\w$<>\[\]., ?]*[ \t]+([a-zA-Z_$][\w$]*)[ \t]*\([^;]*\)[ \t]*(?:throws [\w., ]+)?\{",
    re.MULTILINE,
)
FIELD = re.compile(
    r"^[ \t]*(?:public |protected |private |static |final |transient |volatile )*"
    r"[A-Za-z_$][\w$<>\[\]., ?]*[ \t]+([a-zA-Z_$][\w$]*)[ \t]*(?:=[^;]*)?;",
    re.MULTILINE,
)


def read_list(name):
    path = ROOT / "scripts" / name
    if not path.exists():
        return set()
    return {line.strip() for line in path.read_text(encoding="utf-8").splitlines()
            if line.strip() and not line.strip().startswith("#")}


def package_of(path):
    rel = path.relative_to(SRC)
    package = rel.parent.as_posix().replace("/", ".")
    return package or "(default)"


def has_short_member(text):
    for match in METHOD.finditer(text):
        if len(match.group(1)) == 1:
            return True
    for match in FIELD.finditer(text):
        if len(match.group(1)) == 1:
            return True
    return False


def main():
    markdown = "--markdown" in sys.argv
    top = None
    if "--top" in sys.argv:
        index = sys.argv.index("--top")
        if index + 1 < len(sys.argv):
            top = int(sys.argv[index + 1])

    rewritten = read_list("rewritten-files.txt")
    strict = read_list("bytecode-strict-files.txt")

    stats = {}
    for path in SRC.rglob("*.java"):
        rel = path.relative_to(ROOT).as_posix()
        package = package_of(path)
        if is_excluded(package):
            continue
        row = stats.setdefault(package, {"files": 0, "marked": 0, "rewritten": 0, "strict": 0, "short": 0})
        text = path.read_text(encoding="utf-8", errors="replace")
        row["files"] += 1
        if MARKER in text:
            row["marked"] += 1
        if rel in rewritten:
            row["rewritten"] += 1
        if rel in strict:
            row["strict"] += 1
        if has_short_member(text):
            row["short"] += 1

    rows = sorted(stats.items(), key=lambda item: (-item[1]["marked"], item[0]))
    total = {key: sum(row[key] for _, row in stats.items())
             for key in ("files", "marked", "rewritten", "strict", "short")}
    if top:
        rows = [row for row in rows if row[1]["marked"] > 0][:top]
    width = max(len(name) for name, _ in rows) if rows else 10

    if markdown:
        print("| 包 | 文件 | 含标记 | 已重写 | 严格清单 | 有短名 |")
        print("| --- | ---: | ---: | ---: | ---: | ---: |")
        for name, row in rows:
            print(f"| `{name}` | {row['files']} | {row['marked']} | {row['rewritten']} | {row['strict']} | {row['short']} |")
        print(f"| **合计** | {total['files']} | {total['marked']} | {total['rewritten']} | {total['strict']} | {total['short']} |")
    else:
        header = f"{'包':<{width}}  文件  含标记  已重写  严格  短名"
        print(header)
        print("-" * len(header))
        for name, row in rows:
            print(f"{name:<{width}}  {row['files']:>4}  {row['marked']:>6}  {row['rewritten']:>6}  {row['strict']:>4}  {row['short']:>4}")
        print("-" * len(header))
        print(f"{'合计':<{width}}  {total['files']:>4}  {total['marked']:>6}  {total['rewritten']:>6}  {total['strict']:>4}  {total['short']:>4}")

    print()
    print(f"已排除: {EXCLUDED_NOTE}")
    remaining = total["marked"]
    covered = total["files"] - remaining
    ratio = (covered / total["files"] * 100) if total["files"] else 0.0
    print()
    print(f"无标记文件 {covered} / {total['files']}（{ratio:.1f}%），仍有标记 {remaining}，有短名 {total['short']}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
