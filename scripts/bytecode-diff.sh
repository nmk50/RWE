#!/usr/bin/env bash
# bytecode-diff.sh —— 归一化 javap 字节码差分原型
#
# 用法: scripts/bytecode-diff.sh [--allow <清单文件>] <原版classes目录> <新版classes目录> <全限定类名>...
#
# 允许清单格式: 每行 "类名#方法名+描述符"，例如
#   com.foo.Bar#update(J)V
# 只对方法级 DIFF 生效；缺失/新增方法、字段差异永远不会被放行。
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
positional=()
while [ $# -gt 0 ]; do
  case "$1" in
    --allow)
      allow_file=${2:?--allow 需要一个清单文件}
      shift 2
      ;;
    *)
      positional+=("$1")
      shift
      ;;
  esac
done

[ ${#positional[@]} -ge 3 ] || {
  echo "用法: $0 [--allow <清单文件>] <原版classes目录> <新版classes目录> <全限定类名>..." >&2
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

tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT

normalize() {
  "$javap_bin" -p -c -s -classpath "$1" "$2" 2>/dev/null | awk -v slots="${SLOTS:-0}" -v symbols="${SYMBOLS:-0}" -v nonames="${NONAMES:-0}" '
    BEGIN { sw=0 }
    /^Compiled from/ { next }
    /^[^ \t]/ {
      if ($0 ~ /^}/) next
      cls=""
      if (match($0, /(class|interface|enum) /)) {
        cls=substr($0, RSTART+RLENGTH)
        sub(/[ <].*/, "", cls)
      }
      print "CLASS " $0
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
      if (a[1] ~ /^(if|goto|jsr)/) sub(/[0-9]+[ \t]*$/, "T", ins)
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
  '
}

status=0
overall_methods=0
overall_diff=0
overall_allowed=0
overall_missing=0
overall_extra=0
overall_fields=0

for cls in "${classes[@]}"; do
  normalize "$orig_dir" "$cls" > "$tmp/orig.txt"
  normalize "$new_dir" "$cls" > "$tmp/new.txt"

  if [ -n "${DUMP_DIR:-}" ]; then
    mkdir -p "$DUMP_DIR"
    safe=${cls//\$/_}
    cp "$tmp/orig.txt" "$DUMP_DIR/$safe.orig.txt"
    cp "$tmp/new.txt" "$DUMP_DIR/$safe.new.txt"
  fi

  if [ ! -s "$tmp/orig.txt" ]; then
    echo "class $cls"
    echo "  [错误] 原版中找不到该类"
    status=1
    continue
  fi

  awk -v cls="$cls" -v allowfile="$allow_file" '
    BEGIN {
      if (allowfile != "") {
        while ((getline line < allowfile) > 0) {
          if (line ~ /^[ \t]*#/ || line ~ /^[ \t]*$/) continue
          gsub(/[ \t\r]+$/, "", line)
          p=index(line, "#")
          if (p > 1) allowed[substr(line, 1, p-1) "#" substr(line, p+1)]=1
        }
        close(allowfile)
      }
    }
    FILENAME==ARGV[1] {
      if ($0 ~ /^MEMBER /) {
        rec=substr($0, 8)
        sep=index(rec, " :: ")
        h=substr(rec, 1, sep-1)
        disp[h]=substr(rec, sep+4)
        cur=h
        if (substr(h,1,1)=="M") { bmethod[h]=1; bmcount++ } else { bfield[h]=1 }
        next
      }
      if ($0 ~ /^  /) { bblock[cur]=bblock[cur] $0 "\n"; next }
      next
    }
    {
      if ($0 ~ /^MEMBER /) {
        rec=substr($0, 8)
        sep=index(rec, " :: ")
        h=substr(rec, 1, sep-1)
        cdisp[h]=substr(rec, sep+4)
        cur=h
        if (substr(h,1,1)=="M") { cmethod[h]=1; cmcount++ } else { cfield[h]=1 }
        next
      }
      if ($0 ~ /^  /) { cblock[cur]=cblock[cur] $0 "\n"; next }
      next
    }
    END {
      d=0; m=0; e=0; fd=0
      for (h in bmethod) {
        if (!(h in cmethod)) { m++; print "  MISSING " disp[h] }
        else if (bblock[h] != cblock[h]) {
          split(h, hp, " ")
          k2 = cls "#" hp[2] hp[3]
          if (k2 in allowed) { al++; print "  ALLOWED " disp[h] }
          else { d++; print "  DIFF " disp[h] }
        }
      }
      for (h in cmethod) if (!(h in bmethod)) { e++; print "  EXTRA " cdisp[h] }
      for (f in bfield) if (!(f in cfield)) fd++
      for (f in cfield) if (!(f in bfield)) fd++
      printf "SUMMARY %d %d %d %d %d %d\n", bmcount+0, d, m, e, fd, al
    }
  ' "$tmp/orig.txt" "$tmp/new.txt" > "$tmp/report.txt"

  summary=$(grep '^SUMMARY ' "$tmp/report.txt" | head -1)
  read -r _ tm td tmiss textra tfields tallowed <<< "$summary"
  overall_methods=$((overall_methods + tm))
  overall_diff=$((overall_diff + td))
  overall_allowed=$((overall_allowed + tallowed))
  overall_missing=$((overall_missing + tmiss))
  overall_extra=$((overall_extra + textra))
  overall_fields=$((overall_fields + tfields))

  echo "class $cls"
  grep -v '^SUMMARY ' "$tmp/report.txt" | sed 's/^/  /'
  echo "  方法总数=$tm 字节码差异=$td 允许=$tallowed 缺失=$tmiss 新增=$textra 字段差异=$tfields"
  if [ "$td" -gt 0 ]; then
    status=1
  elif [ "${ALLOW_RENAMES:-0}" != "1" ] && { [ "$tmiss" -gt 0 ] || [ "$textra" -gt 0 ] || [ "$tfields" -gt 0 ]; }; then
    status=1
  fi
done

echo
echo "合计: 方法 $overall_methods / 字节码差异 $overall_diff / 允许 $overall_allowed / 缺失 $overall_missing / 新增 $overall_extra / 字段差异 $overall_fields"
exit $status
