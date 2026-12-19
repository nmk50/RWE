#!/usr/bin/env bash
# bytecode-diff.sh —— 归一化 javap 字节码差分原型
#
# 用法: scripts/bytecode-diff.sh [--allow <清单文件>] [--class-map <旧/新FQCN对照>] \
#         <原版classes目录> <新版classes目录> <全限定类名>...
#
# 允许清单格式: 每行 "类名#方法名+描述符"，例如
#   com.foo.Bar#update(J)V
# 只对方法级 DIFF 生效；缺失/新增方法、字段差异永远不会被放行。
#
# 类映射清单格式: 每行 "旧 FQCN<TAB>新 FQCN"，# 开头为注释。用于类/包迁移后
# 到原版 classes 里按旧名字找到同一个类。映射只改“按什么名字比”，不做任何放宽：
#   - 原版侧按旧 FQCN 取类段，新版侧按新 FQCN 取类段；
#   - 原版归一化文本里对旧 FQCN 的类型引用（Lcom/x/old/Foo; 之类）改写成新 FQCN，
#     避免类换包后，引用它的严格类仅仅因为描述符写法不同就报 DIFF；
#   - 归一化其余规则、DIFF 判定和退出码都不变；映射后原版仍找不到类照样失败。
# 归一化内容:
#   - 去掉行号表、局部变量表、常量池索引、指令偏移、跳转目标偏移
#   - 归一化 invokedynamic 引导序号、lambda$/access$ 合成方法编号
#   - 跳过 tableswitch/lookupswitch 的分支表（原型阶段先不做控制流对齐）
#   - 按方法块比较，分别报告 差异 / 缺失 / 新增，字段单独比较声明集合
#
# 环境变量:
#   SLOTS=1     忽略局部变量槽位编号（用于区分“槽位重排”噪声）
#   SYMBOLS=1   只比较语义符号：字段/方法/类引用、常量、条件跳转与返回；
#               忽略 load/store/算术/栈操作，用于在大批量里快速找“换了目标”的改动
#   NONAMES=1   比较时忽略方法/字段名（只保留 Method/Field/InterfaceMethod 标记），
#               用于重命名后验证方法体是否仍然等价
#   ALLOW_RENAMES=1  只把方法体 DIFF 视为失败；缺失/新增/字段变化只报告，
#                    用于语义化重构后的门禁
#   DUMP_DIR=…  把归一化后的文本保存到该目录，便于人工看 diff
#
# 退出码: 0=无差异, 1=有差异, 2=用法/JDK 错误
set -uo pipefail

allow_file=${ALLOW_FILE:-}
class_map_file=""
positional=()
while [ $# -gt 0 ]; do
  case "$1" in
    --allow)
      allow_file=${2:?--allow 需要一个清单文件}
      shift 2
      ;;
    --class-map)
      class_map_file=${2:?--class-map 需要一份旧/新 FQCN 对照清单}
      shift 2
      ;;
    *)
      positional+=("$1")
      shift
      ;;
  esac
done

[ ${#positional[@]} -ge 3 ] || {
  echo "用法: $0 [--allow <清单文件>] [--class-map <旧/新FQCN对照>] <原版classes目录> <新版classes目录> <全限定类名>..." >&2
  exit 2
}
orig_dir=${positional[0]}
new_dir=${positional[1]}
classes=("${positional[@]:2}")

[ -z "$allow_file" ] || [ -f "$allow_file" ] || { echo "bytecode-diff: 找不到允许清单 $allow_file" >&2; exit 2; }

if [ -n "${JAVAP:-}" ]; then
  javap_bin=$JAVAP
elif [ -n "${JAVA_HOME:-}" ] && [ -x "$JAVA_HOME/bin/javap" ]; then
  javap_bin="$JAVA_HOME/bin/javap"
elif command -v javap >/dev/null 2>&1; then
  javap_bin=$(command -v javap)
else
  javap_bin=$(ls -d "$HOME"/.gradle/jdks/jdk-25*/bin/javap 2>/dev/null | tail -1 || true)
fi
[ -n "${javap_bin:-}" ] && [ -x "$javap_bin" ] || {
  echo "bytecode-diff: 找不到 javap，请设置 JAVA_HOME 或 JAVAP" >&2
  exit 2
}

# 缓存目录放在工作区内：Windows 原生 awk 无法写 /tmp/...（MSYS 路径）。
# 用 PID 命名避免并发冲突，退出时清理。
tmp="cache/.bdiff-$$"
mkdir -p "$tmp"
trap 'rm -rf "$tmp"' EXIT

# 批量 javap：一次 JVM 反编译全部类，原始输出存成大文件。
# Windows 下每次 JVM 启动约 0.2-0.5s，逐类调用会让门禁耗时随类数线性增长。
batch_javap() {
  local cp=$1 outfile=$2
  shift 2
  local batch=() count=0
  flush_batch() {
    [ ${#batch[@]} -eq 0 ] && return
    "$javap_bin" -p -c -s -classpath "$cp" "${batch[@]}" 2>/dev/null |
      tr -d '\r' >> "$outfile"
    batch=(); count=0
  }
  : > "$outfile"
  local name
  for name in "$@"; do
    batch+=("$name")
    count=$((count + ${#name} + 1))
    [ "$count" -ge 16000 ] && flush_batch
  done
  flush_batch
}

# --class-map：旧 FQCN <TAB> 新 FQCN。原版侧按旧名反编译，新版侧按新名反编译，
# 两侧仍然用同一套归一化与判定规则比对，不新增任何放行。
orig_classes=("${classes[@]}")
if [ -n "$class_map_file" ]; then
  [ -f "$class_map_file" ] || { echo "bytecode-diff: 找不到类映射清单 $class_map_file" >&2; exit 2; }
  orig_classes=()
  : > "$tmp/pairs.txt"
  for name in "${classes[@]}"; do
    old=$(awk -F'\t' -v want="$name" '
      { sub(/\r$/, "") }
      /^[[:space:]]*#/ || /^[[:space:]]*$/ { next }
      NF >= 2 {
        gsub(/^[[:space:]]+|[[:space:]]+$/, "", $1)
        gsub(/^[[:space:]]+|[[:space:]]+$/, "", $2)
        if ($2 == want) { print $1; found = 1; exit }
      }
      END { if (!found) print want }
    ' "$class_map_file")
    orig_classes+=("$old")
    printf '%s\t%s\n' "$old" "$name" >> "$tmp/pairs.txt"
  done
fi

batch_javap "$orig_dir" "$tmp/orig.raw" "${orig_classes[@]}"
batch_javap "$new_dir" "$tmp/new.raw" "${classes[@]}"

# 对原始大文件做一次归一化，输出以 "@@CLASS <fqcn>" 分段的单一文件。
# 类边界由 javap 的顶格类声明行识别；一次 awk 处理全部类，避免 N 次 awk 启动。
normalize_all() {
  local raw=$1 out=$2
  awk -v slots="${SLOTS:-0}" -v symbols="${SYMBOLS:-0}" -v nonames="${NONAMES:-0}" '
    BEGIN { sw=0 }
    /^Compiled from/ { wantname=1; next }
    /^[^ \t]/ {
      if ($0 ~ /^}/) next
      cls=""
      if (match($0, /(class|interface|enum) /)) {
        cls=substr($0, RSTART+RLENGTH)
        sub(/[ <].*/, "", cls)
      }
      print "@@CLASS " cls
      print "CLASS " $0
      wantname=0
      next
    }
    /^  [^ ]/ {
      pending=$0
      sub(/^  /, "", pending)
      next
    }
    /^    descriptor: / {
      desc=$0
      sub(/^    descriptor: /, "", desc)
      if (pending ~ /^static[ \t]*\{\}/) {
        print "MEMBER M <clinit> " desc " :: " pending
      } else if (pending != "") {
        kind = (index(pending, "(") > 0) ? "M" : "F"
        head = (kind=="M") ? substr(pending, 1, index(pending, "(")-1) : pending
        n=split(head, p, /[ \t]+/)
        name=p[n]
        if (name==cls) name="<init>"
        print "MEMBER " kind " " name " " desc " :: " pending
      }
      pending=""
      next
    }
    /^ +[0-9]+: / {
      if (sw) next
      ins=$0
      sub(/^ +[0-9]+: /, "", ins)
      gsub(/#[0-9]+/, "#", ins)
      gsub(/lambda\$[A-Za-z0-9_$]*\$[0-9]+/, "lambda$L", ins)
      gsub(/access\$[0-9]+/, "access$N", ins)
      if (nonames==1) {
        sub(/\/\/ Method [^:]+:/, "// Method:", ins)
        sub(/\/\/ InterfaceMethod [^:]+:/, "// InterfaceMethod:", ins)
        sub(/\/\/ Field [^:]+:/, "// Field:", ins)
      }
      if (ins ~ /^invokedynamic/) sub(/,[ \t]*[0-9]+[ \t]*$/, "", ins)
      split(ins, a, /[ \t]+/)
      if (a[1] ~ /^(if|goto|jsr)/) sub(/[0-9]+$/, "T", ins)
      if (slots==1) {
        if (a[1] ~ /^(i|a|l|f|d)(load|store)$/ || a[1]=="ret") ins=a[1] " S"
        else if (a[1]=="iinc") ins="iinc S, " a[3]
      }
      gsub(/[ \t]+/, " ", ins)
      if (symbols==1) {
        op=a[1]
        keep = (ins ~ /\/\//) || (op ~ /^(if|goto|jsr|return|ireturn|lreturn|freturn|dreturn|areturn|athrow|monitorenter|monitorexit|bipush|sipush|tableswitch|lookupswitch)/)
        if (!keep) next
      }
      print "  " ins
      if (a[1] ~ /^(tableswitch|lookupswitch)/) sw=1
      next
    }
    /^ +} *$/ { if (sw) { sw=0; next } }
  ' "$raw" > "$out"
}

normalize_all "$tmp/orig.raw" "$tmp/orig.norm"
normalize_all "$tmp/new.raw" "$tmp/new.norm"

# --class-map 的第二层作用：把原版归一化文本中对“已换包类”的类型引用
# （javap 里的斜杠形式，如 Lcom/x/old/Foo;）统一改写成新版 FQCN 再比对。
# 只是把同一个类的两种写法对齐，不丢任何指令、不改 DIFF 判定和退出码；
# 没有映射时本段不执行，输出与原来完全一致。
if [ -n "$class_map_file" ]; then
  python3 - "$class_map_file" "$tmp/orig.norm" <<'PY'
import re
import sys

map_path, norm_path = sys.argv[1], sys.argv[2]
pairs = []
with open(map_path, encoding="utf-8") as fh:
    for line in fh:
        line = line.rstrip("\r\n").strip()
        if not line or line.startswith("#"):
            continue
        parts = line.split("\t")
        if len(parts) < 2:
            continue
        old, new = parts[0].strip(), parts[1].strip()
        if old and new:
            pairs.append((old.replace(".", "/"), new.replace(".", "/")))
if pairs:
    text = open(norm_path, encoding="utf-8").read()
    total = 0
    for old, new in pairs:
        # 只匹配完整类名：后面必须是 ';'（类型描述符）、'.'（方法/字段所属类）、
        # 空白或行尾（javap 的 "// class ..." 注释），避免误改同前缀的其它类名。
        pattern = re.escape(old) + r"(?=[;.\s]|$)"
        text, count = re.subn(pattern, new, text)
        total += count
    if total:
        open(norm_path, "w", encoding="utf-8").write(text)
        print(f"类映射引用归一化：{total} 处（旧 FQCN → 新 FQCN）", file=sys.stderr)
PY
fi

# 从归一化大文件中提取单个类的段（保持与旧 normalize 输出一致）。
extract_class() {
  local norm=$1 cls=$2
  awk -v want="@@CLASS $cls" '
    {
      if ($0 ~ /^@@CLASS /) {
        if (on) exit
        on = ($0 == want)
        next
      }
      if (on) print
    }
  ' "$norm"
}

normalize() {
  extract_class "$1" "$2"
}

# 批量 diff：Python 一次处理所有类，复刻原 awk 判定逻辑。
allow_args=()
[ -n "$allow_file" ] && allow_args=(--allow "$allow_file")
[ "${ALLOW_RENAMES:-0}" = "1" ] && allow_args+=(--allow-renames)

if [ -n "${DUMP_DIR:-}" ]; then
  mkdir -p "$DUMP_DIR"
  cp "$tmp/orig.norm" "$DUMP_DIR/orig.norm.txt"
  cp "$tmp/new.norm" "$DUMP_DIR/new.norm.txt"
fi

if [ -n "$class_map_file" ]; then
  python3 "$(cd "$(dirname "$0")" && pwd)/bytecode-diff-core.py" "$tmp/orig.norm" "$tmp/new.norm" \
    --pairs "$tmp/pairs.txt" "${allow_args[@]}"
else
  printf '%s\n' "${classes[@]}" > "$tmp/classes.txt"
  python3 "$(cd "$(dirname "$0")" && pwd)/bytecode-diff-core.py" "$tmp/orig.norm" "$tmp/new.norm" \
    --classes "$tmp/classes.txt" "${allow_args[@]}"
fi
exit $?
