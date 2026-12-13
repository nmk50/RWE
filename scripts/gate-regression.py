#!/usr/bin/env python3
"""门禁回归快照：固定类集合 + 期望统计，用来发现门禁自身的漂移。

做两件事：

1. 自比：用同一个 class 目录当原版和重写版，跑完整的 bytecode-diff.sh
   （javap 批量、NONAMES 归一化、分段、比较）。统计类数、方法数、
   差异/缺失/新增/字段差异，必须与金标一致。
2. 固定夹具：对 tests/gate-fixtures 里两份小 .norm 文件跑比较核心，
   期望 1 处差异、1 个缺失、1 个新增、1 个字段差异。

用法:
    python3 scripts/gate-regression.py --write   # 重记金标
    python3 scripts/gate-regression.py           # 比对（CI 使用）
"""
import os
import pathlib
import re
import subprocess
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
GOLDEN = ROOT / "scripts/gate-regression-golden.txt"
CLASSES = ROOT / "scripts/gate-regression-classes.txt"
FIXTURES = ROOT / "tests/gate-fixtures"
TOTAL = re.compile(
    r"方法 (\d+) / 字节码差异 (\d+) / 允许 (\d+) / 缺失 (\d+) / 新增 (\d+) / 字段差异 (\d+)"
)


def force_utf8():
    for stream in (sys.stdout, sys.stderr):
        try:
            stream.reconfigure(encoding="utf-8", errors="replace")
        except (AttributeError, ValueError):
            pass


def class_list():
    names = []
    for line in CLASSES.read_text(encoding="utf-8").splitlines():
        line = line.strip()
        if line and not line.startswith("#"):
            names.append(line)
    return names


def parse(output):
    match = TOTAL.search(output)
    if not match:
        raise SystemExit("gate-regression: 找不到合计行\n" + output[-2000:])
    methods, diff, allowed, missing, extra, fields = (int(x) for x in match.groups())
    return {
        "classes": len(re.findall(r"^class ", output, re.MULTILINE)),
        "methods": methods,
        "diff": diff,
        "missing": missing,
        "extra": extra,
        "fields": fields,
    }


def self_diff():
    classes = class_list()
    env = dict(os.environ)
    env.pop("NONAMES", None)
    env.pop("SYMBOLS", None)
    env.pop("SLOTS", None)
    env.pop("ALLOW_RENAMES", None)
    result = subprocess.run(
        ["bash", str(ROOT / "scripts/bytecode-diff.sh"),
         str(ROOT / "core/build/classes/java/main"),
         str(ROOT / "core/build/classes/java/main")] + classes,
        capture_output=True, text=True, encoding="utf-8", errors="replace",
        cwd=ROOT, env=env,
    )
    return parse(result.stdout + result.stderr)


def fixture_diff():
    result = subprocess.run(
        [sys.executable, str(ROOT / "scripts/bytecode-diff-core.py"),
         str(FIXTURES / "orig.norm"), str(FIXTURES / "new.norm"),
         "--classes", str(FIXTURES / "classes.txt")],
        capture_output=True, text=True, encoding="utf-8", errors="replace",
        cwd=ROOT,
    )
    return parse(result.stdout)


def render(stats):
    lines = []
    for prefix, values in stats.items():
        for key in ("classes", "methods", "diff", "missing", "extra", "fields"):
            lines.append(f"{prefix}.{key}={values[key]}")
    return "\n".join(lines) + "\n"


def main():
    force_utf8()
    stats = {"self": self_diff(), "fixture": fixture_diff()}
    text = render(stats)
    if "--write" in sys.argv[1:]:
        GOLDEN.write_text(text, encoding="utf-8", newline="\n")
        print(f"gate-regression: 已记录金标到 {GOLDEN}")
        print(text, end="")
        return 0
    if not GOLDEN.is_file():
        print("gate-regression: 缺少金标，请先运行 --write", file=sys.stderr)
        return 2
    expected = GOLDEN.read_text(encoding="utf-8")
    if text == expected:
        print("gate-regression: 门禁统计与金标一致")
        for line in text.splitlines():
            print("  " + line)
        return 0
    import difflib
    print("gate-regression: 门禁统计与金标不一致", file=sys.stderr)
    for line in difflib.unified_diff(expected.splitlines(), text.splitlines(),
                                      "golden", "current", lineterm=""):
        print(line, file=sys.stderr)
    return 1


if __name__ == "__main__":
    sys.exit(main())
