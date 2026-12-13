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
LOG_DIR = ROOT / ".workbuddy/memory"
TSV_DIR = ROOT / "cache/rename"
SRC = ROOT / "core/src/main/java"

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

    返回 [(文件相对路径, 旧签名, 新签名, 提交 subject)]。
    """
    # 强制 UTF-8：env -i 精简环境下 git 会按系统 locale 输出 GBK 中文，
    # text=True 会乱码。显式指定编码并用 bytes 解码，保证门禁内外结果一致。
    log = subprocess.run(
        ["git", "-C", str(ROOT), "-c", "i18n.logOutputEncoding=UTF-8",
         "log", "--format=__COMMIT__%h %s", "-p", "--no-ext-diff", "--", "core/src/main"],
        capture_output=True)
    log.stdout = log.stdout.decode("utf-8", errors="replace")
    log.stderr = log.stderr.decode("utf-8", errors="replace")
    if log.returncode != 0:
        raise SystemExit(f"git log 失败: {log.stderr[:200]}")

    out = []
    cur_file = None
    subject = ""
    pending_old = None       # (行号, 签名)
    for line in log.stdout.splitlines():
        if line.startswith("__COMMIT__"):
            subject = line[len("__COMMIT__"):]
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
        body = line[1:]
        dm = DECL.match(body)
        if not dm:
            continue
        # 只关心方法/字段名本身；跳过构造器/代码块
        sig = format_sig(dm)
        if line.startswith("-"):
            pending_old = sig
        elif line.startswith("+") and pending_old:
            old_name = pending_old.split("(")[0].split(":")[0].strip()
            new_name = sig.split("(")[0].split(":")[0].strip()
            # 同类声明才算改名：方法→方法、字段→字段。
            # diff 里相邻的 `-方法` `+字段` 通常是两块独立改动，不是改名。
            if old_name != new_name and sig_kind(pending_old) == sig_kind(sig):
                out.append((cur_file, pending_old, sig, subject))
            pending_old = None
        else:
            pending_old = None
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


def parse_log_evidence():
    """(旧名,新名) → 证据文本。"""
    ev = {}
    if not LOG_DIR.is_dir():
        return ev
    for path in sorted(LOG_DIR.glob("*.md")):
        for line in path.read_text(encoding="utf-8", errors="replace").splitlines():
            for old, new in re.findall(r"([\w$]+)(?:\([^)]*\))?\s*(?:->|→)\s*([\w$]+)", line):
                if is_semantic(new, old):
                    # 只取包含该配对的短句：按中英文分隔符切分，取包含 new 的最短片段
                    parts = re.split(r"[、；;，,]|(?:——)|(?<=[a-z])(?=[A-Z][a-z])", line)
                    frag = next((p.strip() for p in parts if new in p), line.strip())
                    desc = frag[:120] + ("…" if len(frag) > 120 else "")
                    ev.setdefault((old, new), set()).add(desc)
    return ev


def parse_tsv_evidence():
    """(旧名,新名) → 语义依据。TSV 注释行给出依据，紧随的数据行给出新名。"""
    ev = {}
    if not TSV_DIR.is_dir():
        return ev
    for path in sorted(TSV_DIR.glob("*.tsv")):
        pending = []
        for line in path.read_text(encoding="utf-8", errors="replace").splitlines():
            s = line.strip()
            if not s:
                continue
            if s.startswith("#"):
                m = re.search(r"([\w$]+)(?:\([^)]*\))?\s*<-\s*(.+)", s)
                if m:
                    pending.append((m.group(1), m.group(2).strip()))
                continue
            cols = line.split("\t")
            if len(cols) >= 2 and pending:
                new_m = re.search(r"\b([\w$]+)\s*(?:\(|[:\s])", cols[1].replace("\\1", "X"))
                new = new_m.group(1) if new_m else None
                for old, desc in pending:
                    if new and is_semantic(new, old):
                        ev.setdefault((old, new), set()).add(desc)
                pending = []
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


def render(items, log_ev, tsv_ev):
    out = [
        "# 语义化 API 对照表",
        "",
        "> 由 `scripts/gen-api-map.py` 自动生成，请勿手工编辑。",
        "> 数据源：git 提交历史中的声明改名 diff；依据来自工作日志与改名 TSV。",
        "> 格式为「旧签名 → 新签名」。同一短名在不同类中是不同成员，按类分组。",
        "",
    ]
    grouped = {}
    for rel, old_sig, new_sig, subject in items:
        pkg, cls = package_class(rel)
        grouped.setdefault(pkg, {}).setdefault(cls, []).append((old_sig, new_sig, subject))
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
            for old_sig, new_sig, subject in rows:
                old_name = old_sig.split("(")[0].split(":")[0].strip()
                new_name = new_sig.split("(")[0].split(":")[0].strip()
                hints = []
                key = (old_name, new_name)
                if key in log_ev:
                    hints.append("日志: " + "；".join(sorted(log_ev[key])[:1]))
                if key in tsv_ev:
                    hints.append("TSV: " + "；".join(sorted(tsv_ev[key])[:2]))
                evidence = "；".join(hints) if hints else "—"
                subj = subject.split(" ", 1)[1] if " " in subject else subject
                out.append(f"| `{old_sig}` | `{new_sig}` | {evidence} | {subj} |")
            out.append("")
    return "\n".join(out) + "\n"


def main():
    items = parse_git_history()
    log_ev = parse_log_evidence()
    tsv_ev = parse_tsv_evidence()
    text = render(items, log_ev, tsv_ev)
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
