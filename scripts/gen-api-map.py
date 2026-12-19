#!/usr/bin/env python3
"""生成语义化 API 对照文档 docs/API-MAP.md。

主数据源是 **git 历史**：每批改名的 diff 里 `-旧声明` / `+新声明` 成对出现，
且带完整签名。源码的 `renamed from` 注释只记录 JADX 中间态，不覆盖我们
后续做的语义改名（如 getTurretWarmup 已无注释），因此仅作补充。

证据来源：
  - 工作日志 .workbuddy/memory/*.md 中的 `旧名→新名` 记录
  - cache/rename/*.tsv 注释中的 `旧名 <- 语义依据`
  证据严格按 (旧名, 新名) 配对，避免所有 `e` 都挂上 warmup 的噪声。

用法:
    python3 scripts/gen-api-map.py            # 生成 docs/API-MAP.md
    python3 scripts/gen-api-map.py --check    # 校验文档是否最新（CI 可用）
"""
import pathlib
import re
import subprocess
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
OUTPUT = ROOT / "docs/API-MAP.md"

# 声明行：修饰符 + 返回类型 + 名字 + (参数) 或 字段
DECL = re.compile(
    r"^\s*(?:(?:public|protected|private|static|final|abstract|synchronized|native|transient|volatile)\s+)+"
    r"(?P<ret>[\w$<>\[\],.?]+)\s+(?P<name>[\w$]+)\s*(?:\((?P<args>[^)]*)\)|(?P<field>=|;))"
)


def sig_kind(sig):
    """判断签名是方法还是字段，避免 diff 里相邻无关行误配成改名。"""
    return "method" if "(" in sig else "field"


def parse_git_history():
    """从每批提交的 diff 提取声明级改名。

    返回 [(文件相对路径, 旧签名, 新签名, 提交 subject, 提交正文)]。

    证据只取自 git 历史：工作日志与 cache/rename 都在 .gitignore 中，
    若作为证据源会导致同一 commit 在不同机器/时间点生成不同文档，
    使 --check 门禁失去确定性（本地追加日志就会让文档"过期"）。
    提交正文本身写明了语义依据（如 `f(int)→isTeamColorIndexInUse（…）`），
    随历史版本化，因此用它替代本地文件证据。
    """
    # 第一次调用：只取提交元数据（不含 diff），按 hash 建正文表。
    # 单独取而非塞进 -p 输出，是因为 --format 里的 %b 含换行，会与
    # diff 行混在一起，无法用 splitlines 干净切分。
    meta = subprocess.run(
        ["git", "-C", str(ROOT), "-c", "i18n.logOutputEncoding=UTF-8",
         "log", "--format=%h\x1f%s\x1f%b\x1e", "--", "core/src/main"],
        capture_output=True)
    meta_out = meta.stdout.decode("utf-8", errors="replace")
    commits = {}
    for record in meta_out.split("\x1e"):
        record = record.strip("\n")
        if not record:
            continue
        parts = record.split("\x1f")
        if len(parts) < 3:
            continue
        short, subject, body = parts[0].strip(), parts[1].strip(), parts[2]
        commits[short] = (subject, re.sub(r"\s+", " ", body).strip())

    # 第二次调用：取带 diff 的完整日志（强制 UTF-8，见下方说明）。
    log = subprocess.run(
        ["git", "-C", str(ROOT), "-c", "i18n.logOutputEncoding=UTF-8",
         "log", "--format=__COMMIT__%h", "-p", "--no-ext-diff", "--", "core/src/main"],
        capture_output=True)
    log.stdout = log.stdout.decode("utf-8", errors="replace")
    log.stderr = log.stderr.decode("utf-8", errors="replace")
    if log.returncode != 0:
        raise SystemExit(f"git log 失败: {log.stderr[:200]}")

    out = []
    cur_file = None
    commit_hash = ""
    pending_old = None       # (行号, 签名)
    deleted = {}             # commit -> [(file, 旧签名)]
    visible_decls = {}       # commit -> {file: {方法名: [签名]}}
    for line in log.stdout.splitlines():
        if line.startswith("__COMMIT__"):
            commit_hash = line[len("__COMMIT__"):].strip()
            subject, body_text = commits.get(commit_hash, (commit_hash, ""))
            pending_old = None
            continue
        m = re.match(r"diff --git a/(.+?) b/(.+)", line)
        if m:
            cur_file = m.group(2)
            pending_old = None
            continue
        if not line or line[0] not in "+- ":
            continue
        if line.startswith("---") or line.startswith("+++"):
            continue
        decl_line = line[1:]
        dm = DECL.match(decl_line)
        if not dm:
            continue
        # 只关心方法/字段名本身；跳过构造器/代码块
        sig = format_sig(dm)
        name = sig.split("(")[0].split(":")[0].strip()
        if line.startswith("-"):
            deleted.setdefault(commit_hash, []).append((cur_file, sig))
            pending_old = sig
        elif line.startswith("+"):
            visible_decls.setdefault(commit_hash, {}).setdefault(cur_file, {}).setdefault(name, []).append(sig)
            if pending_old:
                old_name = pending_old.split("(")[0].split(":")[0].strip()
                # 同类声明才算改名：方法→方法、字段→字段。
                # diff 里相邻的 `-方法` `+字段` 通常是两块独立改动，不是改名。
                if old_name != name and sig_kind(pending_old) == sig_kind(sig):
                    out.append((cur_file, pending_old, sig, subject, body_text))
                pending_old = None
        else:
            visible_decls.setdefault(commit_hash, {}).setdefault(cur_file, {}).setdefault(name, []).append(sig)
            pending_old = None

    # 旧方法被删除、语义别名在改名前已存在的批次：diff 里没有 `-旧/+新` 成对声明。
    # 用提交正文里的 `旧名→新名` 配对，再在同一提交的可见声明中按参数签名找新名。
    for ch, items in deleted.items():
        if ch not in commits:
            continue
        subject, body_text = commits[ch]
        new_names = {}
        for old_name, new_name, old_argc in body_pairs(body_text):
            new_names.setdefault(old_name, []).append((new_name, old_argc))
        decl_map = visible_decls.get(ch, {})
        for file, old_sig in items:
            old_name = old_sig.split("(")[0].split(":")[0].strip()
            old_args = sig_args(old_sig)
            old_argc = 0 if not old_args.strip() else old_args.count(",") + 1
            for new_name, body_argc in new_names.get(old_name, []):
                if body_argc is not None and body_argc != old_argc:
                    continue
                for new_sig in decl_map.get(file, {}).get(new_name, []):
                    if sig_kind(old_sig) != sig_kind(new_sig) or sig_args(new_sig) != old_args:
                        continue
                    out.append((file, old_sig, new_sig, subject, body_text))
                    break
    # 去重（同一改名可能在多分支/多提交重复）
    seen = set()
    uniq = []
    for item in out:
        key = item[:3]
        if key in seen:
            continue
        seen.add(key)
        uniq.append(item)
    return uniq


def body_pairs(body):
    """提取提交正文里的 `旧名(参数)→新名` 配对，返回 [(旧名, 新名, 旧参数个数)]。"""
    pairs = []
    if not body:
        return pairs
    for m in re.finditer(r"([\w$]+)(?:\(([^)]*)\))?\s*(?:->|→)\s*([\w$]+)", body):
        old_name, old_args, new_name = m.group(1), m.group(2), m.group(3)
        if not is_semantic(new_name, old_name):
            continue
        argc = None if old_args is None else (0 if not old_args.strip() else old_args.count(",") + 1)
        pairs.append((old_name, new_name, argc))
    return pairs


def sig_args(sig):
    """取签名括号里的参数类型串，用于区分同名重载（如 a() 与 a(int)）。"""
    start = sig.find("(")
    end = sig.find(")", start + 1)
    return sig[start + 1:end] if start >= 0 and end >= 0 else ""


def format_sig(dm):
    name = dm.group("name")
    ret = dm.group("ret")
    if dm.group("field"):
        return f"{name}: {ret}"
    args = dm.group("args") or ""
    types = []
    for a in args.split(","):
        a = a.strip()
        if not a:
            continue
        # 形参形如 `int i` / `final BaseUnit u` / `String str`。
        # Java 类型要么大写开头（类），要么是基本类型/泛型；参数名通常小写开头。
        # 规则：若有两个词且首词是「已知基本类型」或「大写开头的类/含泛型」，首词是类型。
        words = a.split()
        PRIMITIVES = {"int", "long", "float", "double", "boolean", "byte", "char", "short", "void"}
        if len(words) >= 2 and (words[0] in PRIMITIVES
                                or words[0][0].isupper() or "<" in words[0] or "[" in words[0]):
            t = words[0]
        else:
            t = words[-1]
        t = re.sub(r"\s+", "", t)
        types.append(t)
    return f"{name}({', '.join(types)}): {ret}"


def extract_evidence(body):
    """从提交正文提取 (旧名,新名) → 语义依据。

    提交正文形如 `f(int)→isTeamColorIndexInUse（遍历敌队比较 assignedTeamColorIndex）`。
    只取 git 历史内容，保证文档可复现。
    """
    ev = {}
    if not body:
        return ev
    for m in re.finditer(r"([\w$]+)(?:\([^)]*\))?\s*(?:->|→)\s*([\w$]+)", body):
        old, new = m.group(1), m.group(2)
        if not is_semantic(new, old):
            continue
        # 从配对起点截到下一个顿号/句号/分号/换行，得到该条改名自己的片段
        tail = body[m.start():]
        cut = re.search(r"[、。；\n]", tail)
        frag = (tail[:cut.start()] if cut else tail).strip()
        desc = frag[:130] + ("…" if len(frag) > 130 else "")
        ev.setdefault((old, new), set()).add(desc)
    return ev


def is_semantic(name, old):
    if name == old or len(name) <= 2:
        return False
    return bool(re.match(r"^[A-Za-z_$][\w$]*$", name))


def package_class(rel):
    parts = pathlib.Path(rel).parts
    pkg = ".".join(parts[:-1])
    # 去掉 core/src/main/java 前缀，只保留真正的 Java 包名
    marker = "com.corrodinggames"
    if marker in pkg:
        pkg = pkg[pkg.index(marker):]
    elif "io.github" in pkg:
        pkg = pkg[pkg.index("io.github"):]
    cls = pathlib.Path(rel).stem
    return pkg, cls


def render(items):
    out = [
        "# 语义化 API 对照表",
        "",
        "> 由 `scripts/gen-api-map.py` 自动生成，请勿手工编辑。",
        "> 数据源：git 提交历史中的声明改名 diff 与提交正文（全部版本化，可复现）。",
        "> 格式为「旧签名 → 新签名」。同一短名在不同类中是不同成员，按类分组。",
        "",
    ]
    notes = [
        "> 「依据」列从提交正文中的 `旧名→新名（语义）` 配对提取；"
        "早期批次只写「A/B/C 改名 X/Y/Z」而未逐条配对，故部分行显示 `—`。",
        "> 此时以「批次」列追溯：每个批次名都可在 `git log` 中检得完整 diff。",
        "",
    ]
    grouped = {}
    for rel, old_sig, new_sig, subject, body in items:
        pkg, cls = package_class(rel)
        grouped.setdefault(pkg, {}).setdefault(cls, []).append((old_sig, new_sig, subject, body))
    out.extend(notes)
    out.append(f"共 {len(items)} 条映射，覆盖 {len(grouped)} 个包。")
    out.append("")
    for pkg in sorted(grouped):
        out.append(f"## `{pkg}`")
        out.append("")
        for cls in sorted(grouped[pkg]):
            rows = sorted(set(grouped[pkg][cls]))
            out.append(f"### {cls}")
            out.append("")
            out.append("| 旧签名 | 新签名 | 依据 | 批次 |")
            out.append("|---|---|---|---|")
            for old_sig, new_sig, subject, body in rows:
                old_name = old_sig.split("(")[0].split(":")[0].strip()
                new_name = new_sig.split("(")[0].split(":")[0].strip()
                hints = extract_evidence(body).get((old_name, new_name))
                evidence = "；".join(sorted(hints)[:2]) if hints else "—"
                subj = subject.split(" ", 1)[1] if " " in subject else subject
                out.append(f"| `{old_sig}` | `{new_sig}` | {evidence} | {subj} |")
            out.append("")
    return "\n".join(out) + "\n"


def main():
    items = parse_git_history()
    text = render(items)
    if "--check" in sys.argv:
        if not OUTPUT.exists() or OUTPUT.read_text(encoding="utf-8") != text:
            print(f"[FAIL] {OUTPUT.relative_to(ROOT)} 不是最新，请运行 gen-api-map.py")
            return 1
        print(f"[PASS] {OUTPUT.relative_to(ROOT)} 已是最新（{len(items)} 条映射）")
        return 0
    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    OUTPUT.write_text(text, encoding="utf-8", newline="\n")
    print(f"已生成 {OUTPUT.relative_to(ROOT)}：{len(items)} 条映射")
    return 0


if __name__ == "__main__":
    sys.exit(main())
