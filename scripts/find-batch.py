#!/usr/bin/env python3
"""批次候选发现（find-batch.py）。

扫描剩余短名方法（长度 <= 2），结合调用图（跨类 + self-call）与源码证据，
按类聚类排序，输出下一批改名候选清单。替代人工逐类侦察。

证据分（0-100）：
    +30 声明上方有注释/javadoc
    +25 方法体含字符串字面量（日志/异常消息，语义线索强）
    +20 方法体 <= 12 行（短体，容易读懂）
    +15 @Override 注解
    +10 所在文件已在 rewritten-files.txt（已有命名语境）
    +10 有调用点（活代码；0 引用单独标为疑似死代码）
    +5  静态方法
类排序：高证据候选（>=50）的证据分之和 + 候选调用合计（封顶 60）。

用法:
    python3 scripts/find-batch.py                # 推荐候选类 top 8
    python3 scripts/find-batch.py --top 15
    python3 scripts/find-batch.py --class NetworkEngine
    python3 scripts/find-batch.py --min-evidence 50
    python3 scripts/find-batch.py --json
    python3 scripts/find-batch.py --no-calls     # 只用源码，不跑 javap
"""
import argparse
import collections
import json
import os
import pathlib
import re
import subprocess
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
SRC = ROOT / "core/src/main/java"
CLASSES = pathlib.Path(os.environ.get("NEW_CLASSES", ROOT / "core/build/classes/java/main"))
if not CLASSES.is_absolute():
    CLASSES = ROOT / CLASSES
REWRITTEN = ROOT / "scripts/rewritten-files.txt"

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
    sys.stderr.reconfigure(encoding="utf-8", errors="replace")
except Exception:
    pass

# 不能改的名字（Object/Comparable 覆盖方法）
RESERVED_NAMES = {"equals", "hashCode", "toString", "compareTo", "finalize"}

# 方法声明：可选修饰符 + 返回类型 + 名字 + 参数 + {（允许跨行参数；包私有方法没有修饰符也要匹配）
# 行首排除语句关键字，避免把 `return new Foo() {`、`if (x) {` 之类误判成方法声明
METHOD_DECL = re.compile(
    r"(?m)^[ \t]*(?!(?:return|throw|new|if|for|while|switch|else|do|try|catch|finally|case|default|yield|assert|break|continue|package|import)\b)"
    r"(?P<mods>(?:(?:public|protected|private|static|final|synchronized|abstract|native|strictfp)\s+)*)"
    r"(?P<ret>[\w$<>\[\],.?][\w$<>\[\],.? \t]*?)\s+(?P<name>[A-Za-z_$][\w$]*)\s*\((?P<args>[^;{}]*?)\)\s*"
    r"(?:throws\s+[^;{}]+)?\{"
)

CLASS_HEADER = re.compile(
    r"^(?:public |protected |private )?(?:final |abstract |static )*(?:class|interface|enum) ([\w.$]+)")
CALL = re.compile(r"// (?:Method|InterfaceMethod) ([\w./$]+)\.([\w$<>]+):\(([^)]*)\)(\S+)")
SELF_CALL = re.compile(r"// (?:Method|InterfaceMethod) ([\w$<>]+):\(([^)]*)\)(\S+)")

PRIMITIVES = {"I": "int", "J": "long", "F": "float", "D": "double", "Z": "boolean",
              "B": "byte", "C": "char", "S": "short", "V": "void"}


def rewritten_set():
    if not REWRITTEN.exists():
        return set()
    return {l.strip() for l in REWRITTEN.read_text(encoding="utf-8").splitlines()
            if l.strip() and not l.startswith("#")}


def javap_bin():
    explicit = os.environ.get("JAVAP")
    if explicit:
        return explicit
    home = os.environ.get("JAVA_HOME")
    if home:
        cand = pathlib.Path(home) / "bin" / ("javap.exe" if os.name == "nt" else "javap")
        if cand.exists():
            return str(cand)
    return "javap"


def all_class_names():
    if not CLASSES.is_dir():
        return []
    return sorted(".".join(p.relative_to(CLASSES).with_suffix("").parts)
                  for p in CLASSES.rglob("*.class"))


def _parse_desc_type(desc, i):
    if i >= len(desc):
        return "?", i
    if desc[i] == "[":
        t, j = _parse_desc_type(desc, i + 1)
        return t + "[]", j
    if desc[i] == "L":
        j = desc.find(";", i)
        if j < 0:
            return "?", len(desc)
        name = desc[i + 1:j].rsplit("/", 1)[-1].rsplit("$", 1)[-1]
        return name, j + 1
    return PRIMITIVES.get(desc[i], desc[i]), i + 1


def parse_desc(desc):
    """JVM 描述符参数串 → 简单类型列表（String/int/Bar[] ...）。"""
    out = []
    i = 0
    while i < len(desc):
        t, i = _parse_desc_type(desc, i)
        out.append(t)
    return tuple(out)


def parse_desc_ret(desc):
    t, _ = _parse_desc_type(desc, 0)
    return t


def norm_source_type(t):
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


def load_call_graph():
    """返回 (cross, self, families, caller_classes, children)。"""
    names = all_class_names()
    if not names:
        return {}, {}, {}, {}, {}
    javap = javap_bin()
    env = {"PATH": os.environ.get("PATH", ""), "HOME": os.environ.get("HOME", ""),
           "JAVA_HOME": os.environ.get("JAVA_HOME", ""),
           "SystemRoot": os.environ.get("SystemRoot", ""),
           "TEMP": os.environ.get("TEMP", ""), "TMP": os.environ.get("TMP", "")}
    cross = collections.defaultdict(lambda: collections.defaultdict(int))
    self_calls = collections.defaultdict(lambda: collections.defaultdict(int))
    callers = collections.defaultdict(set)
    children = collections.defaultdict(set)
    cur = None
    for i in range(0, len(names), 60):
        r = subprocess.run([javap, "-p", "-c", "-classpath", str(CLASSES)] + names[i:i + 60],
                           capture_output=True, env=env)
        text = r.stdout.decode("utf-8", errors="replace")
        for line in text.splitlines():
            m = CLASS_HEADER.match(line)
            if m:
                cur = m.group(1)
                # 解析 extends / implements，建子类索引（虚方法调用会记在子类上）
                rest = line[m.end():]
                for pm in re.finditer(r"(?:extends|implements)\s+([\w.$]+(?:\s*,\s*[\w.$]+)*)", rest):
                    for par in pm.group(1).split(","):
                        par = par.strip()
                        if par:
                            children[par].add(cur)
                continue
            m = CALL.search(line)
            if m:
                owner, name, args, ret = m.groups()
                owner = owner.replace("/", ".")
                key = (name, parse_desc(args), parse_desc_ret(ret))
                cross[owner][key] += 1
                if cur:
                    callers[(owner, key)].add(cur)
                continue
            m = SELF_CALL.search(line)
            if m and cur:
                name, args, ret = m.groups()
                key = (name, parse_desc(args), parse_desc_ret(ret))
                self_calls[cur][key] += 1
                callers[(cur, key)].add(cur)
    families = collections.defaultdict(list)
    for n in names:
        families[n.split("$")[0]].append(n)
    return cross, self_calls, families, callers, children


def descendants(cls, children, memo=None):
    """cls 的所有（传递）子类。"""
    if memo is None:
        memo = {}
    if cls in memo:
        return memo[cls]
    out = set()
    for c in children.get(cls, ()):
        out.add(c)
        out |= descendants(c, children, memo)
    memo[cls] = out
    return out


def _preceding_context(lines, line_idx):
    """返回 (has_comment, is_override)。"""
    has_comment = False
    is_override = False
    i = line_idx - 1
    while i >= 0 and i >= line_idx - 12:
        s = lines[i].strip()
        if not s:
            i -= 1
            continue
        if s.startswith("@"):
            if "@Override" in s:
                is_override = True
            i -= 1
            continue
        if s.endswith("*/") or s.startswith("//"):
            if "JADX INFO" in s:
                # JADX 的 renamed-from 注释不是语义证据，跳过继续向上找 @Override / 真实注释
                i -= 1
                continue
            has_comment = True
        break
    return has_comment, is_override


def _find_matching_brace(text, open_pos):
    depth = 0
    i = open_pos
    n = len(text)
    while i < n:
        c = text[i]
        if c in ('"', "'"):
            q = c
            i += 1
            while i < n:
                if text[i] == "\\":
                    i += 2
                    continue
                if text[i] == q:
                    i += 1
                    break
                i += 1
            continue
        if c == "/" and i + 1 < n and text[i + 1] == "/":
            j = text.find("\n", i)
            i = n if j < 0 else j
            continue
        if c == "/" and i + 1 < n and text[i + 1] == "*":
            j = text.find("*/", i + 2)
            i = n if j < 0 else j + 2
            continue
        if c == "{":
            depth += 1
        elif c == "}":
            depth -= 1
            if depth == 0:
                return i
        i += 1
    return n - 1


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
    part = part.strip()
    part = re.sub(r"^(?:final\s+)+", "", part)  # 去掉 final 修饰符
    m = re.match(r"^(.*?)\s*([A-Za-z_$][\w$]*)$", part)
    return norm_source_type(m.group(1)) if m else norm_source_type(part)


def scan_source_methods(rewritten):
    """扫描所有 .java 中的短名方法（长度 <= 2）。"""
    out = []
    for path in sorted(SRC.rglob("*.java")):
        rel = str(path.relative_to(ROOT)).replace("\\", "/")
        src = path.read_text(encoding="utf-8", errors="replace")
        lines = src.split("\n")
        pkg = ".".join(path.relative_to(SRC).parts[:-1])
        cls = (pkg + "." + path.stem) if pkg else path.stem
        for m in METHOD_DECL.finditer(src):
            name = m.group("name")
            if len(name) > 2:
                continue
            line_idx = src.count("\n", 0, m.start())
            args_raw = m.group("args").strip()
            args = tuple(param_type(p) for p in split_params(args_raw)) if args_raw else ()
            ret = norm_source_type(m.group("ret"))
            open_pos = m.end() - 1
            close_pos = _find_matching_brace(src, open_pos)
            body = src[open_pos:close_pos + 1]
            has_comment, is_override = _preceding_context(lines, line_idx)
            out.append({
                "cls": cls, "file": rel, "line": line_idx + 1,
                "name": name, "args": args, "ret": ret,
                "mods": m.group("mods").strip(),
                "is_static": "static" in m.group("mods"),
                "is_override": is_override, "has_comment": has_comment,
                "body_lines": body.count("\n") + 1,
                "has_string": bool(re.search(r'"[^"\n]{2,}"', body)),
                "in_rewritten": rel in rewritten,
            })
    return out


def score_method(m):
    s = 0
    reasons = []
    if m["has_comment"]:
        s += 30
        reasons.append("注释")
    if m["has_string"]:
        s += 25
        reasons.append("字符串")
    if m["body_lines"] <= 12:
        s += 20
        reasons.append("短体")
    elif m["body_lines"] <= 30:
        s += 12
        reasons.append("中体")
    elif m["body_lines"] <= 60:
        s += 5
    if m["is_override"]:
        s += 15
        reasons.append("@Override")
    if m["in_rewritten"]:
        s += 10
        reasons.append("已重写文件")
    if m.get("calls"):
        s += 10
        reasons.append(f"调用{m['calls']}")
    if m["is_static"]:
        s += 5
    return min(s, 100), reasons


def build_candidates(methods, cross, self_calls, families, caller_classes,
                     children=None, method_keys=None):
    have_calls = cross is not None
    children = children or {}
    method_keys = method_keys or set()
    memo = {}
    for m in methods:
        key = (m["name"], m["args"], m["ret"])
        if have_calls:
            desc = descendants(m["cls"], children, memo)
            owners = set(families.get(m["cls"], [m["cls"]])) | desc | {m["cls"]}
            total = 0
            for owner in owners:
                total += cross.get(owner, {}).get(key, 0)
                total += self_calls.get(owner, {}).get(key, 0)
            m["calls"] = total
            m["caller_classes"] = len({c for owner in owners
                                       for c in caller_classes.get((owner, key), set())})
            # 子类同签名方法 = 覆盖；调用可能记在子类上，不能据此判死代码
            m["overridden"] = any((d, m["name"], m["args"], m["ret"]) in method_keys for d in desc)
            m["dead"] = total == 0 and not m["overridden"]
        else:
            m["calls"] = None
            m["caller_classes"] = 0
            m["dead"] = False
            m["overridden"] = False
        m["evidence"], m["reasons"] = score_method(m)
        if m.get("overridden") and "子类覆盖" not in m["reasons"]:
            m["reasons"].append("子类覆盖")
        m["keep"] = m["name"] in RESERVED_NAMES or (m["name"] == "a" and m["args"] in (("GameInputStream",), ("GameOutputStream",)))
        if m["keep"]:
            m["reasons"] = ["保留名"]
    return methods


def fmt_sig(m):
    return f"{m['name']}({', '.join(m['args'])}): {m['ret']}"


def cluster_summary(methods, min_evidence, include_all=False):
    by_cls = collections.defaultdict(list)
    for m in methods:
        by_cls[m["cls"]].append(m)
    rows = []
    for cls, ms in by_cls.items():
        alive = [m for m in ms if not m["dead"] and not m["keep"]]
        good = [m for m in alive if m["evidence"] >= min_evidence]
        if not good and not include_all:
            continue
        rows.append({
            "cls": cls,
            "pkg": cls.rsplit(".", 1)[0] if "." in cls else "",
            "file": ms[0]["file"],
            "in_rewritten": any(m["in_rewritten"] for m in ms),
            "total": len(ms),
            "dead": sum(1 for m in ms if m.get("dead")),
            "good": good,
            "all_alive": alive,
            "all_methods": ms,
            "score": sum(m["evidence"] for m in good) + min(sum(m["calls"] or 0 for m in good), 60),
            "calls": sum(m["calls"] or 0 for m in good),
        })
    rows.sort(key=lambda r: (-r["score"], -len(r["good"]), r["cls"]))
    return rows


def render(rows, methods, top, min_evidence, class_detail=None):
    out = []
    out.append(f"批次候选发现（剩余短名方法 {len(methods)} 个 / "
               f"{len({m['cls'] for m in methods})} 个类）")
    out.append(f"证据阈值 >= {min_evidence}；类排序 = 高证据候选证据分之和 + 调用合计（封顶 60）")
    out.append("")
    if class_detail:
        rows = [r for r in rows if r["cls"].endswith("." + class_detail) or r["cls"] == class_detail]
        if not rows:
            out.append(f"未找到类 {class_detail}（或该类没有短名方法）")
            return "\n".join(out)
        top = len(rows)
    for i, r in enumerate(rows[:top], 1):
        flag = " [已重写文件]" if r["in_rewritten"] else ""
        out.append(f"== {i}. {r['cls'].rsplit('.', 1)[-1]}  ({r['pkg']}){flag}")
        out.append(f"   剩余短方法 {r['total']}：高证据候选 {len(r['good'])} / 0 引用 {r['dead']}；"
                   f"候选调用合计 {r['calls']}；得分 {r['score']}")
        def _calls(m):
            return "-" if m["calls"] is None else str(m["calls"])

        if class_detail:
            show = sorted(r["all_methods"],
                          key=lambda m: (-m["evidence"], -(m["calls"] or 0), m["line"]))
            for m in show:
                marks = []
                if m.get("keep"):
                    marks.append("保留名")
                elif m.get("dead"):
                    marks.append("0 引用/疑似死代码")
                tail = ("  [" + "，".join(marks) + "]") if marks else ""
                out.append(f"   - {fmt_sig(m):46s} 行 {m['line']:<5d} 调用 {_calls(m):<4s} "
                           f"证据 {m['evidence']:<3d} {'/'.join(m['reasons'])}{tail}")
        else:
            cand = sorted(r["good"], key=lambda m: (-m["evidence"], -(m["calls"] or 0), m["line"]))
            for m in cand[:8]:
                out.append(f"   - {fmt_sig(m):46s} 行 {m['line']:<5d} 调用 {_calls(m):<4s} "
                           f"证据 {m['evidence']:<3d} {'/'.join(m['reasons'])}")
            if len(cand) > 8:
                out.append(f"   ... 另有 {len(cand) - 8} 个高证据候选")
        out.append("")
    return "\n".join(out)


def main():
    ap = argparse.ArgumentParser(description="批次候选发现")
    ap.add_argument("--top", type=int, default=8)
    ap.add_argument("--min-evidence", type=int, default=50)
    ap.add_argument("--class", dest="cls", default=None)
    ap.add_argument("--json", action="store_true")
    ap.add_argument("--no-calls", action="store_true")
    args = ap.parse_args()

    rewritten = rewritten_set()
    methods = scan_source_methods(rewritten)
    if args.no_calls:
        cross = self_calls = families = caller_classes = children = None
    else:
        if not CLASSES.is_dir():
            print(f"找不到编译产物 {CLASSES}，请先编译 :core:compileJava（或用 --no-calls）", file=sys.stderr)
            return 2
        cross, self_calls, families, caller_classes, children = load_call_graph()
    method_keys = {(m["cls"], m["name"], m["args"], m["ret"]) for m in methods}
    build_candidates(methods, cross, self_calls, families, caller_classes,
                     children=children, method_keys=method_keys)
    rows = cluster_summary(methods, args.min_evidence, include_all=bool(args.cls))

    if args.json:
        payload = []
        for r in rows[:args.top]:
            payload.append({
                "class": r["cls"], "package": r["pkg"], "file": r["file"],
                "in_rewritten": r["in_rewritten"], "remaining": r["total"],
                "score": r["score"], "calls": r["calls"],
                "candidates": [
                    {"name": m["name"], "args": list(m["args"]), "ret": m["ret"],
                     "line": m["line"], "calls": m["calls"], "evidence": m["evidence"],
                     "reasons": m["reasons"]}
                    for m in sorted(r["good"], key=lambda m: (-m["evidence"], -(m["calls"] or 0), m["line"]))
                ],
            })
        print(json.dumps(payload, ensure_ascii=False, indent=2))
        return 0

    print(render(rows, methods, args.top, args.min_evidence, class_detail=args.cls))
    return 0


if __name__ == "__main__":
    sys.exit(main())
