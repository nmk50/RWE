#!/usr/bin/env python3
"""命名一致性 lint（naming-lint.py）。

检查三类命名问题，数据源均为仓库内可复现的产物：
  1. 语义化新名（来自 git 历史的改名映射，复用 gen-api-map.py）
     - error  identifier-form        非小驼峰 / 非法字符
     - error  reserved-name          与 Object/Comparable 保留方法冲突
     - warn   do-prefix              状态变更方法用了 do 前缀
     - warn   method-prefix          方法首词不是规范动词/前缀
     - warn   boolean-field-prefix   布尔字段不以 is/has/can/should 开头
     - warn   case-duplicate         同类内仅大小写不同
     - warn   plural-duplicate       同类内仅单复数不同
  2. 已重写文件的参数名（scripts/rewritten-files.txt）
     - warn   param-name             仍是 z/i/str2 等 JADX 默认名或单字母
  3. 已重写文件的局部变量名
     - info   local-name             短局部变量统计（规范允许短名，仅提示）

退出码：0 = 无 error；1 = 有 error（--strict 下 warning 也算失败）。

用法:
    python3 scripts/naming-lint.py            # 摘要
    python3 scripts/naming-lint.py --list     # 列出全部告警
    python3 scripts/naming-lint.py --strict   # warning 也视为失败
    python3 scripts/naming-lint.py --report   # 首词分布 + 同义词并存提示
    python3 scripts/naming-lint.py --json     # 机器可读
"""
import collections
import importlib.util
import json
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
GEN_API_MAP = ROOT / "scripts" / "gen-api-map.py"
REWRITTEN = ROOT / "scripts" / "rewritten-files.txt"

# 继承自原版的第三方实现，明确不列入改造对象（与 coverage-report.py 保持一致）。
EXCLUDED_PACKAGES = ("com.corrodinggames.rts.gameFramework.net.rudp",)


def is_excluded(rel):
    """rel 为仓库相对路径；用点号形式做包前缀匹配。"""
    dotted = rel.replace("\\", "/").replace("/", ".")
    return any(pkg in dotted for pkg in EXCLUDED_PACKAGES)

# env -i 精简环境（门禁自检）下 Windows 的 stdout 默认是 cp936，中文会乱码。
# 显式切到 UTF-8，保证任何环境下输出一致。
try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
    sys.stderr.reconfigure(encoding="utf-8", errors="replace")
except Exception:
    pass

# Object / Comparable 覆盖方法：改名会破坏语言语义
RESERVED = {
    "equals", "hashCode", "toString", "compareTo", "finalize",
    "clone", "getClass", "notify", "notifyAll", "wait",
}

# 规范前缀 + 已在映射中使用、视为合法的动词
VERB_PREFIXES = {
    "get", "is", "has", "can", "should", "parse", "resolve", "spawn", "create",
    "on", "format", "to", "from", "set", "add", "remove", "update", "draw",
    "render", "start", "stop", "play", "clear", "check", "refresh", "reset",
    "send", "handle", "process", "load", "save", "write", "read", "build",
    "compute", "find", "count", "collect", "convert", "encode", "decode",
    "validate", "verify", "register", "unregister", "enable", "disable",
    "begin", "end", "close", "open", "join", "leave", "push", "pop", "insert",
    "delete", "sort", "merge", "copy", "compare", "calculate", "filter",
    "select", "apply", "init", "run", "mark", "log", "show", "hide", "make",
    "bind", "attach", "detach", "move", "fire", "explode", "damage", "heal",
    "repair", "reclaim", "capture", "unload", "queue", "cancel", "abort",
    "finish", "complete", "emit", "broadcast", "sync", "flush", "drain",
    "prune", "trim", "split", "allocate", "release", "dispose", "destroy",
    "try", "require", "assert", "ensure", "extract",
    # 映射中已使用的合法动词/第三人称/be 动词
    "connect", "sanitize", "announce", "kick", "enqueue", "joins", "are",
    "prompt", "schedule", "tick", "monitor", "toggle", "cycle", "append",
    "initialize", "shutdown", "await", "peek", "recompute", "wait", "alert",
    "publish", "upload", "fade", "preload", "link", "trigger", "replace",
    "shrink", "warn", "uses", "contains", "disconnect", "report", "request",
    "commit", "scale", "needs", "of", "clamp", "refund", "deduct", "pay",
    "lock", "subtract", "sum", "difference", "scaled", "content", "transfer",
    "setup", "solve", "submit", "describe", "poll", "dispatch", "index",
    "wake", "advance", "seed", "trace", "reverse",
    "assign", "reveal", "matches",
    "eject", "drop", "change", "execute", "place", "noop", "evaluate", "passes",
    "rotate", "requires",
    "record",
    "rebuild", "spread", "flood",
}

# 同义词组：同一概念出现多种叫法时提示人工复核
SYNONYM_GROUPS = [
    ("send", "emit", "broadcast", "dispatch", "transmit"),
    ("log", "report", "print"),
    ("get", "fetch", "retrieve", "obtain", "read"),
    ("create", "make", "build", "construct", "generate"),
    ("check", "validate", "verify", "ensure"),
    ("remove", "delete", "clear", "erase"),
    ("start", "begin", "launch", "open"),
    ("stop", "end", "finish", "close", "halt"),
    ("show", "display", "render", "draw"),
    ("find", "search", "lookup", "locate"),
    ("update", "refresh", "reload", "sync"),
    ("set", "assign", "apply"),
    ("parse", "decode", "deserialize"),
    ("format", "encode", "serialize"),
]

METHOD_DECL = re.compile(
    r"(?m)^[ \t]*(?:(?:public|protected|private|static|final|synchronized|abstract|native|strictfp)\s+)+"
    r"(?:<[^>]+>\s+)?"
    r"[\w$<>\[\],.?]+\s+(\w+)\s*\(([^;{}]*?)\)\s*(?:throws\s+[\w.,\s]+)?\{"
)

# JADX 默认参数名：单字母、字母+数字、str/bArr/obj 等
DEFAULT_NAME_RE = re.compile(r"^(?:[a-z]|(?:str|bArr|obj|num|exc|th|var)[0-9]*|[a-z][0-9]+)$")

LOCAL_DECL = re.compile(
    r"\b(?:int|long|float|double|boolean|byte|char|short|String|Object|var)\s+([a-z][a-z0-9]*)\s*(?:=|;|:)")


def first_word(name):
    """取驼峰名的首词（getUnitType → get）。"""
    m = re.match(r"^([a-z]+|[A-Z]+)(?=[A-Z])", name)
    return (m.group(1) if m else name).lower()


def is_camel(name):
    return bool(re.fullmatch(r"[a-z][a-zA-Z0-9]*", name))


def is_const(name):
    return bool(re.fullmatch(r"[A-Z][A-Z0-9_]*", name))


def load_mappings():
    """从 git 历史取改名映射（复用 gen-api-map.py 的解析）。"""
    spec = importlib.util.spec_from_file_location("gen_api_map", GEN_API_MAP)
    gm = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(gm)
    out = []
    for rel, old_sig, new_sig, _subject, _body in gm.parse_git_history():
        name = new_sig.split("(")[0].split(":")[0].strip()
        is_method = "(" in new_sig
        ret = new_sig.rsplit(": ", 1)[-1].strip() if ": " in new_sig else ""
        out.append({"file": rel, "old": old_sig, "new": new_sig, "name": name,
                    "kind": "method" if is_method else "field", "ret": ret})
    return out


def check_mappings(maps):
    findings = []
    for m in maps:
        name, kind, ret = m["name"], m["kind"], m["ret"]
        if not (is_camel(name) or is_const(name)):
            findings.append({"level": "error", "rule": "identifier-form",
                             "name": name, "file": m["file"], "detail": m["new"]})
        if name in RESERVED:
            findings.append({"level": "error", "rule": "reserved-name",
                             "name": name, "file": m["file"], "detail": m["new"]})
        if kind == "method":
            if re.match(r"^do[A-Z]", name):
                findings.append({"level": "warn", "rule": "do-prefix", "name": name,
                                 "file": m["file"], "detail": "规范：动词开头，不加 do"})
            if is_camel(name) and first_word(name) not in VERB_PREFIXES:
                findings.append({"level": "warn", "rule": "method-prefix", "name": name,
                                 "file": m["file"],
                                 "detail": f"首词 '{first_word(name)}' 不在动词/前缀表"})
        if kind == "field" and ret == "boolean" and not re.match(r"^(is|has|can|should)", name):
            findings.append({"level": "warn", "rule": "boolean-field-prefix", "name": name,
                             "file": m["file"], "detail": "布尔字段应以 is/has/can/should 开头"})
    return findings


def check_duplicates(maps):
    findings = []
    by_file = {}
    for m in maps:
        if m["kind"] == "method":
            by_file.setdefault(m["file"], set()).add(m["name"])
    for rel, names in by_file.items():
        lower = collections.defaultdict(list)
        for n in names:
            lower[n.lower()].append(n)
        for _k, v in lower.items():
            if len(v) > 1:
                findings.append({"level": "warn", "rule": "case-duplicate",
                                 "name": "/".join(sorted(v)), "file": rel,
                                 "detail": "同类方法名仅大小写不同"})
        norm = collections.defaultdict(list)
        for n in names:
            key = n[:-1] if n.endswith("s") else n
            norm[key].append(n)
        for _k, v in norm.items():
            if len(v) > 1 and len({x.lower() for x in v}) > 1:
                findings.append({"level": "warn", "rule": "plural-duplicate",
                                 "name": "/".join(sorted(v)), "file": rel,
                                 "detail": "同类方法名仅单复数不同"})
    return findings


def split_params(text):
    """按顶层逗号切参数（忽略泛型尖括号内的逗号与注解）。"""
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


def param_name(part):
    ids = re.findall(r"[A-Za-z_$][\w$]*", part)
    return ids[-1] if ids else ""


def is_default_name(name):
    return bool(DEFAULT_NAME_RE.fullmatch(name))


def rewritten_files():
    if not REWRITTEN.exists():
        return []
    return [l.strip() for l in REWRITTEN.read_text(encoding="utf-8").splitlines()
            if l.strip() and not l.startswith("#") and not is_excluded(l.strip())]


def check_params():
    """统计已重写文件的方法参数名，返回 (总数, 默认名数, 计数器, 样例)。"""
    total = 0
    bad = 0
    counter = collections.Counter()
    examples = []
    for rel in rewritten_files():
        p = ROOT / rel
        if not p.exists():
            continue
        src = p.read_text(encoding="utf-8", errors="replace")
        for m in METHOD_DECL.finditer(src):
            args = m.group(2).strip()
            if not args:
                continue
            for part in split_params(args):
                name = param_name(part)
                if not name:
                    continue
                total += 1
                if is_default_name(name):
                    bad += 1
                    counter[name] += 1
                    if len(examples) < 8:
                        examples.append(f"{rel}: {m.group(1)}({name})")
    return total, bad, counter, examples


def check_locals():
    """统计已重写文件里仍是短名的局部变量（info 级）。"""
    count = 0
    counter = collections.Counter()
    for rel in rewritten_files():
        p = ROOT / rel
        if not p.exists():
            continue
        src = p.read_text(encoding="utf-8", errors="replace")
        for m in LOCAL_DECL.finditer(src):
            name = m.group(1)
            if is_default_name(name):
                count += 1
                counter[name] += 1
    return count, counter


def synonym_report(maps):
    """首词分布 + 同义词组并存提示。"""
    firsts = collections.Counter()
    for m in maps:
        if m["kind"] == "method" and is_camel(m["name"]):
            firsts[first_word(m["name"])] += 1
    notes = []
    for group in SYNONYM_GROUPS:
        used = [w for w in group if firsts.get(w)]
        if len(used) > 1:
            notes.append((group, used))
    return firsts, notes


def render_text(maps, findings, params, locals_, report=False, list_all=False):
    lines = []
    lines.append(f"命名一致性 lint（映射 {len(maps)} 条 / 已重写文件 {len(rewritten_files())} 个）")
    lines.append("  已排除: net.rudp（第三方 Reliable UDP，继承自原版，不作为改造对象）")
    errors = [f for f in findings if f["level"] == "error"]
    warns = [f for f in findings if f["level"] == "warn"]

    lines.append("  [error] 映射新名")
    for rule in ("identifier-form", "reserved-name"):
        hit = [f for f in errors if f["rule"] == rule]
        lines.append(f"    {rule:22s} {len(hit)}")
        for f in (hit if list_all else hit[:5]):
            lines.append(f"      - {f['name']}  ({f['file']}) {f['detail']}")
    lines.append("  [warn] 映射新名")
    for rule in ("do-prefix", "method-prefix", "boolean-field-prefix",
                 "case-duplicate", "plural-duplicate"):
        hit = [f for f in warns if f["rule"] == rule]
        lines.append(f"    {rule:22s} {len(hit)}")
        for f in (hit if list_all else hit[:5]):
            lines.append(f"      - {f['name']}  ({f['file']}) {f['detail']}")

    total, bad, counter, examples = params
    pct = (bad * 100.0 / total) if total else 0.0
    lines.append("  [warn] 源码参数名")
    lines.append(f"    param-name             {bad} / {total} ({pct:.1f}%)"
                 f"  top: " + ", ".join(f"{k}={v}" for k, v in counter.most_common(8)))
    if list_all:
        for ex in examples:
            lines.append(f"      - {ex}")

    lcount, lcounter = locals_
    lines.append("  [info] 源码局部变量")
    lines.append(f"    local-name             {lcount}"
                 f"  top: " + ", ".join(f"{k}={v}" for k, v in lcounter.most_common(6)))

    if report:
        firsts, notes = synonym_report(maps)
        lines.append("  首词分布 top15: " + ", ".join(f"{k}={v}" for k, v in firsts.most_common(15)))
        if notes:
            lines.append("  同义词组并存（同一概念多种叫法，建议人工复核）:")
            for group, used in notes:
                lines.append(f"    - {' / '.join(used)}")

    lines.append(f"  结果: {len(errors)} error, {len(warns)} warn")
    return "\n".join(lines)


def main():
    args = set(sys.argv[1:])
    maps = load_mappings()
    findings = [f for f in check_mappings(maps) + check_duplicates(maps)
                if not is_excluded(f["file"])]
    params = check_params()
    locals_ = check_locals()

    if "--json" in args:
        out = {
            "mappings": len(maps),
            "findings": findings,
            "params": {"total": params[0], "default_named": params[1],
                       "top": params[2].most_common(20)},
            "locals": {"total": locals_[0], "top": locals_[1].most_common(20)},
        }
        print(json.dumps(out, ensure_ascii=False, indent=2))
    else:
        print(render_text(maps, findings, params, locals_,
                          report="--report" in args, list_all="--list" in args))

    errors = [f for f in findings if f["level"] == "error"]
    warns = [f for f in findings if f["level"] == "warn"]
    if errors:
        return 1
    if "--strict" in args and warns:
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
