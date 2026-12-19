#!/usr/bin/env python3
"""bytecode-diff-core —— 对两份归一化文本按类做差分（bytecode-diff.sh 的批量核心）。

输入是两个由 normalize_all 生成的 .norm 文件（以 "@@CLASS <fqcn>" 分段），
以及一份允许清单。对每个类复刻原 awk diff 的判定逻辑，输出相同格式，
便于与旧实现对账。

用法:
    python3 bytecode-diff-core.py <orig.norm> <new.norm> [--allow <清单>] [--allow-renames]
                                  [--classes <类名清单> | --pairs <旧名/新名对照>]

--pairs 每行 "旧FQCN<TAB>新FQCN"：原版侧按旧 FQCN 取段，新版侧按新 FQCN 取段，
报告与退出码规则与 --classes 完全一致。
"""
import sys
from pathlib import Path


def parse_norm(path):
    """把 .norm 文件切成 {类名: [行...]}（行保留 CLASS/MEMBER/指令结构）。"""
    sections = {}
    current = None
    for raw in path.read_text(encoding="utf-8", errors="replace").splitlines():
        if raw.startswith("@@CLASS "):
            current = raw[len("@@CLASS "):]
            sections[current] = []
            continue
        if current is not None:
            sections[current].append(raw)
    return sections


def parse_members(lines):
    """解析归一化段，返回 (method_headers, method_blocks, field_keys, display)。"""
    headers = []          # 保序的方法 header 列表
    blocks = {}           # header -> 方法体文本
    fields = set()
    display = {}
    cur = None
    for line in lines:
        if line.startswith("MEMBER "):
            rec = line[7:]
            sep = rec.find(" :: ")
            head = rec[:sep] if sep >= 0 else rec
            disp = rec[sep + 4:] if sep >= 0 else ""
            display[head] = disp
            cur = head
            if head.startswith("M "):
                headers.append(head)
                blocks[head] = ""
            else:
                fields.add(head)
            continue
        if line.startswith("  "):
            if cur is not None and cur in blocks:
                blocks[cur] += line + "\n"
            continue
        cur = None
    return headers, blocks, fields, display


def load_allow(path):
    allowed = set()
    if not path:
        return allowed
    for line in Path(path).read_text(encoding="utf-8").splitlines():
        line = line.strip()
        if not line or line.startswith("#"):
            continue
        if "#" in line:
            key = line.replace("\r", "")
            allowed.add(key)
    return allowed


def force_utf8():
    """让日志在任何终端和重定向文件里都是 UTF-8。

    Windows 控制台默认 cp936，重定向时 Python 会按本地编码写文件，Git Bash、
    CI 和编辑器再按 UTF-8 读就成了乱码。控制台直写走 Windows 原生 Unicode
    接口，不受这里影响。
    """
    for stream in (sys.stdout, sys.stderr):
        try:
            stream.reconfigure(encoding="utf-8", errors="replace")
        except (AttributeError, ValueError):
            pass


def main():
    force_utf8()
    args = sys.argv[1:]
    allow_path = None
    allow_renames = False
    classes_file = None
    pairs_file = None
    positional = []
    i = 0
    while i < len(args):
        if args[i] == "--allow":
            allow_path = args[i + 1]
            i += 2
        elif args[i] == "--allow-renames":
            allow_renames = True
            i += 1
        elif args[i] == "--classes":
            classes_file = args[i + 1]
            i += 2
        elif args[i] == "--pairs":
            pairs_file = args[i + 1]
            i += 2
        else:
            positional.append(args[i])
            i += 1
    if len(positional) < 2:
        print("用法: bytecode-diff-core.py <orig.norm> <new.norm> [--allow f] [--allow-renames] "
              "[--classes f | --pairs f]", file=sys.stderr)
        return 2
    if classes_file and pairs_file:
        print("bytecode-diff-core: --classes 与 --pairs 不能同时使用", file=sys.stderr)
        return 2

    orig = parse_norm(Path(positional[0]))
    new = parse_norm(Path(positional[1]))
    allowed = load_allow(allow_path)

    status = 0
    totals = dict(methods=0, diff=0, missing=0, extra=0, fields=0, allowed=0)
    out = []

    # 类顺序优先用 --classes / --pairs 文件给出的顺序（与旧 shell 循环一致）。
    # pairs 记录“新版应比对的类名 -> 原版对应类名”，未映射的类两侧同名。
    pairs = {}
    if pairs_file:
        for raw in Path(pairs_file).read_text(encoding="utf-8").splitlines():
            line = raw.strip()
            if not line or line.startswith("#"):
                continue
            parts = line.split("\t") if "\t" in line else line.split()
            if len(parts) != 2:
                print(f"bytecode-diff-core: 类映射行格式错误: {raw}", file=sys.stderr)
                return 2
            pairs[parts[1].strip()] = parts[0].strip()
        classes = list(dict.fromkeys(pairs))
    elif classes_file:
        requested = [c.strip() for c in Path(classes_file).read_text(encoding="utf-8").splitlines() if c.strip()]
        # 去重但保留请求顺序。
        classes = list(dict.fromkeys(requested))
    else:
        classes = sorted(set(orig) | set(new))

    def orig_name(cls):
        return pairs.get(cls, cls)

    # 原版缺类必须失败：旧脚本会打印 [错误] 并以非零退出。
    missing_in_orig = [c for c in classes if orig_name(c) not in orig]
    for cls in missing_in_orig:
        out.append("class " + cls)
        if orig_name(cls) != cls:
            out.append("  [错误] 原版中找不到该类（映射旧名 " + orig_name(cls) + "）")
        else:
            out.append("  [错误] 原版中找不到该类")
    if missing_in_orig:
        status = 1

    # 分段完整性：原版解析出的类数必须等于请求的类数。
    # 少一个说明某段没被识别（方法会被并入上一个类，差异被漏报）。
    if classes_file or pairs_file:
        if "" in orig:
            out.append("[错误] 原版分段出现空类名，分段不可靠")
            status = 1
        if len(orig) != len(classes):
            out.append(f"[错误] 分段类数与请求数不一致: 请求 {len(classes)} / 解析 {len(orig)}")
            status = 1

    for cls in classes:
        blines = orig.get(orig_name(cls))
        if blines is None:
            continue
        bheaders, bblocks, bfields, bdisp = parse_members(blines)
        cheaders, cblocks, cfields, cdisp = parse_members(new.get(cls, []))
        cset = set(cheaders)

        cls_lines = []
        d = m = e = fd = al = 0
        for h in bheaders:
            if h not in cset:
                m += 1
                cls_lines.append("    MISSING " + bdisp[h])
            elif bblocks[h] != cblocks[h]:
                hp = h.split()
                key = cls + "#" + (hp[1] if len(hp) > 1 else "") + (hp[2] if len(hp) > 2 else "")
                if key in allowed:
                    al += 1
                    cls_lines.append("    ALLOWED " + bdisp[h])
                else:
                    d += 1
                    cls_lines.append("    DIFF " + bdisp[h])
        for h in cheaders:
            if h not in bheaders:
                e += 1
                cls_lines.append("    EXTRA " + cdisp[h])
        fd = len(bfields ^ cfields)

        totals["methods"] += len(bheaders)
        totals["diff"] += d
        totals["missing"] += m
        totals["extra"] += e
        totals["fields"] += fd
        totals["allowed"] += al

        out.append("class " + cls)
        out.extend(cls_lines)
        out.append(f"  方法总数={len(bheaders)} 字节码差异={d} 允许={al} 缺失={m} 新增={e} 字段差异={fd}")
        if d > 0:
            status = 1
        elif not allow_renames and (m > 0 or e > 0 or fd > 0):
            status = 1

    out.append("")
    out.append(f"合计: 方法 {totals['methods']} / 字节码差异 {totals['diff']} / 允许 {totals['allowed']} / "
               f"缺失 {totals['missing']} / 新增 {totals['extra']} / 字段差异 {totals['fields']}")
    sys.stdout.write("\n".join(out) + "\n")
    return status


if __name__ == "__main__":
    sys.exit(main())
