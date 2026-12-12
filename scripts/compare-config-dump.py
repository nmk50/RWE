#!/usr/bin/env python3
"""比较两份配置解析转储，按单位名对齐、按共同字段名比较。

输入来自 tests/ConfigDiff.java 的输出：每个单位一行 `unit=path=value ...`。
字段名是 Java 字段名，所以原版和重写版不同的名字会被跳过，只比较两边都有的名字。

用法: python3 scripts/compare-config-dump.py <原版日志> <重写版日志>
"""
import pathlib
import sys


def load(path):
    units = {}
    order = []
    for line in pathlib.Path(path).read_text(encoding="utf-8", errors="replace").splitlines():
        if not line.startswith("unit="):
            continue
        values = {}
        for token in line[5:].split(" "):
            if "=" not in token:
                continue
            key, value = token.split("=", 1)
            values[key] = value
        name = values.get("c.name")
        if name is None:
            name = "<unnamed-%d>" % len(order)
        units.setdefault(name, values)
        order.append(name)
    return units, order


def main():
    if len(sys.argv) != 3:
        print(__doc__)
        return 2
    orig, orig_order = load(sys.argv[1])
    new, new_order = load(sys.argv[2])

    only_orig = sorted(set(orig) - set(new))
    only_new = sorted(set(new) - set(orig))
    matched = sorted(set(orig) & set(new))

    differences = []
    common_total = 0
    minimal = None
    ratios = []
    for name in matched:
        left, right = orig[name], new[name]
        common = set(left) & set(right)
        union = set(left) | set(right)
        ratios.append(len(common) / max(1, len(union)))
        common_total += len(common)
        if minimal is None or len(common) < minimal[1]:
            minimal = (name, len(common))
        for key in sorted(common):
            if left[key] != right[key]:
                differences.append((name, key, left[key], right[key]))

    print(f"单位：原版 {len(orig)} / 重写 {len(new)} / 共同 {len(matched)}")
    if minimal is not None:
        print(f"共同字段最少的单位：{minimal[0]}（{minimal[1]} 个共同字段）")
        print(f"字段名覆盖率：最低 {min(ratios):.0%}，单位中位数 {sorted(ratios)[len(ratios)//2]:.0%}")
    print(f"共同字段总数：{common_total}")

    if only_orig:
        print(f"[FAIL] 只在原版出现的单位 {len(only_orig)} 个")
        for name in only_orig[:10]:
            print("  -", name)
    if only_new:
        print(f"[FAIL] 只在重写版出现的单位 {len(only_new)} 个")
        for name in only_new[:10]:
            print("  +", name)

    if differences:
        print(f"[FAIL] 字段值差异 {len(differences)} 处")
        for name, key, left, right in differences[:30]:
            print(f"  {name}  {key}  {left} -> {right}")

    if only_orig or only_new or differences:
        return 1
    print("[PASS] 共同字段的值全部一致")
    return 0


if __name__ == "__main__":
    sys.exit(main())
