#!/usr/bin/env bash
# verify-api.sh —— 基于 javap 编译产物的 API 快照门禁
#
# 用法:
#   scripts/verify-api.sh                  # 校验 scripts/rewritten-files.txt 中的全部文件
#   scripts/verify-api.sh <file.java> ...  # 校验指定文件（可多个）
#   scripts/verify-api.sh --all            # 校验快照中的全部类
#   scripts/verify-api.sh --removals       # 只审计基线类的删除（配合 api-removals.txt）
#
# 判定规则:
#   FAIL  原有非 private 成员被删除 / 描述符变更 / 可见性降低 / static|abstract|final 变化
#   FAIL  public|protected 类被删除、可见性降低、类类型变化
#   WARN  private 成员被删/改签名/修饰符变化；新增非 private 成员或类
#
# 环境变量:
#   SEMANTIC=1  语义化重构模式：把“原有非 private 成员被删除/改名”降级为 WARN，
#               用于允许重命名的重构；默认仍按 FAIL 处理
#   INFO  新增 private 成员，或 private/包私有类（只记录，不影响退出码）
#   REMOVALS     已批准删除清单；默认 scripts/api-removals.txt。
#               清单内的类被删除时只记 INFO；--removals 模式下清单外仍按原规则判 FAIL，
#               清单内但类仍存在的条目判 FAIL（条目失效，需清理）。
#   CLASS_MAP    类迁移映射；默认 scripts/bytecode-class-map.txt。
#               旧 FQCN 在快照里消失、但其新 FQCN 存在时，按“已迁移”记 INFO，
#               不改 api-baseline 也能区分“删除”与“换包”。
#
# 前置条件: 先运行 gradle :core:compileJava 生成最新 class。
# 对照基线: scripts/api-baseline.txt（由 RWX-main 原始源码编译后生成）。
# 环境变量: JAVA_HOME 或 JAVAP 指向 JDK 25；ORIGINAL_ROOT 不参与本脚本。
set -uo pipefail

repo_root=$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)
classes_dir="$repo_root/core/build/classes/java/main"
baseline="$repo_root/scripts/api-baseline.txt"
rewritten_list="$repo_root/scripts/rewritten-files.txt"
removals="${REMOVALS:-$repo_root/scripts/api-removals.txt}"
class_map="${CLASS_MAP:-$repo_root/scripts/bytecode-class-map.txt}"

die() { echo "verify-api: $*" >&2; exit 2; }

[ -f "$baseline" ] || die "缺少基线快照 $baseline"
[ -d "$classes_dir" ] || die "缺少编译产物，请先运行 gradle :core:compileJava"

# 源码比 class 新时直接失败，避免拿过期快照给出假 OK
newest_java=$(find "$repo_root/core/src/main/java" -name '*.java' -printf '%T@\n' 2>/dev/null | sort -n | tail -1 || true)
newest_class=$(find "$classes_dir" -name '*.class' -printf '%T@\n' 2>/dev/null | sort -n | tail -1 || true)
if [ -n "$newest_java" ] && [ -n "$newest_class" ] \
   && awk -v a="$newest_java" -v b="$newest_class" 'BEGIN { exit !(a > b) }'; then
  die "源码比编译产物新，快照已过期；请先运行 gradle :core:compileJava"
fi

tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT

# ---- 参数处理 ----------------------------------------------------------

all=0
removals_only=0
targets=()
for arg in "$@"; do
  case "$arg" in
    --all) all=1 ;;
    --removals) removals_only=1 ;;
    -h|--help) sed -n '2,25p' "$0"; exit 0 ;;
    *) targets+=("$arg") ;;
  esac
done
if [ "$all" -eq 1 ] && [ "$removals_only" -eq 1 ]; then
  die "--all 不能与 --removals 同时使用"
fi
if [ "$removals_only" -eq 1 ] && [ ${#targets[@]} -gt 0 ]; then
  die "--removals 不能与具体文件同时使用"
fi
if [ "$all" -eq 0 ] && [ "$removals_only" -eq 0 ] && [ ${#targets[@]} -eq 0 ]; then
  [ -f "$rewritten_list" ] || die "缺少已重写文件清单 $rewritten_list"
  while IFS= read -r line; do
    case "$line" in ''|'#'*) continue ;; esac
    targets+=("$repo_root/$line")
  done < "$rewritten_list"
fi

# Java 文件 -> 外部类名，写入前缀清单（供快照过滤使用）
: > "$tmp/prefixes.txt"
for target in "${targets[@]}"; do
  rel=${target#"$repo_root"/}
  case "$rel" in
    core/src/main/java/*.java) ;;
    *) die "无法识别的文件路径（需位于 core/src/main/java 下）: $target" ;;
  esac
  fqcn=${rel#core/src/main/java/}
  fqcn=${fqcn%.java}
  fqcn=${fqcn//\//.}
  printf '%s\n' "$fqcn" >> "$tmp/prefixes.txt"
done
LC_ALL=C sort -u "$tmp/prefixes.txt" -o "$tmp/prefixes.txt"

# ---- 生成并过滤快照 ----------------------------------------------------

bash "$repo_root/scripts/api-snapshot.sh" "$classes_dir" "$tmp/current.txt" >/dev/null \
  || die "生成当前 API 快照失败"

# 前缀为空表示 --all；类名精确匹配或为其内部类（Outer$Inner）
filter_snapshot() {
  awk '
    FNR==NR {
      if ($0 !~ /^#/ && $0 !~ /^[ \t]*$/) p[$0]=1
      next
    }
    /^#/ { next }
    NF==0 { next }
    {
      c=$2
      for (x in p) if (c==x || index(c, x "$")==1) { print; next }
    }
  ' "$1" "$2"
}

if [ "$all" -eq 1 ] || [ "$removals_only" -eq 1 ]; then
  cp "$baseline" "$tmp/base.txt"
  cp "$tmp/current.txt" "$tmp/cur.txt"
else
  filter_snapshot "$tmp/prefixes.txt" "$baseline" > "$tmp/base.txt"
  filter_snapshot "$tmp/prefixes.txt" "$tmp/current.txt" > "$tmp/cur.txt"
fi

# 已批准删除清单：只取 `CLASS <fqcn>` 行，其余行按注释处理。
: > "$tmp/allow.txt"
removal_count=0
if [ -f "$removals" ]; then
  awk '$1=="CLASS" && NF>=2 { print $2 }' "$removals" > "$tmp/allow.txt"
  removal_count=$(wc -l < "$tmp/allow.txt")
fi

# 类迁移映射（旧 FQCN <TAB> 新 FQCN），用于把“换包”与“删除”区分开。
: > "$tmp/moved.txt"
if [ -f "$class_map" ]; then
  awk -F'\t' 'NF>=2 && $1 !~ /^[[:space:]]*#/ && $1 !~ /^[[:space:]]*$/ { print $1 "\t" $2 }' \
    "$class_map" > "$tmp/moved.txt"
fi

classes_checked=$(grep -c '^CLASS ' "$tmp/base.txt" || true)
if [ "$all" -eq 0 ] && [ "$classes_checked" -eq 0 ]; then
  die "基线中找不到这些文件对应的类（新文件？请先更新基线）"
fi

# ---- 比较 --------------------------------------------------------------

if ! awk -v semantic="${SEMANTIC:-0}" -v vmode="$([ "$removals_only" -eq 1 ] && echo removals || echo normal)" \
        -v allow_file="$tmp/allow.txt" -v moved_file="$tmp/moved.txt" '
BEGIN {
  FS=" "; OFS="\t"
  while ((getline line < allow_file) > 0) {
    gsub(/^[ \t]+|[ \t]+$/, "", line)
    if (line != "") allow[line]=1
  }
  close(allow_file)
  while ((getline line < moved_file) > 0) {
    split(line, parts, "\t")
    old = parts[1]; new = parts[2]
    gsub(/^[ \t]+|[ \t]+$/, "", old)
    gsub(/^[ \t]+|[ \t]+$/, "", new)
    if (old != "" && new != "") moved[old]=new
  }
  close(moved_file)
}
FNR==NR {
  # 基线
  if ($1=="CLASS") {
    bvis[$2]=$3+0; bkind[$2]=$4; bab[$2]=$5; bfin[$2]=$6; bcls[$2]=1
  } else if ($1=="M" || $1=="F") {
    cls=$2; kind=$1; vis=$3+0; st=$4
    # 方法: M cls vis static abstract final name desc
    # 字段: F cls vis static final volatile transient name desc
    if (kind=="M") { ab=$5; fin=$6; name=$7; desc=$8 }
    else { ab=0; fin=$5; name=$8; desc=$9 }
    k=cls SUBSEP kind SUBSEP name SUBSEP desc
    bvis_k[k]=vis; bst[k]=st; bab_k[k]=ab; bfin_k[k]=fin
    b_cls[k]=cls; b_kind[k]=kind; b_name[k]=name; b_desc[k]=desc
    nk=cls SUBSEP kind SUBSEP name
    bname[nk]=1; bnamecount[nk]++
    if (!(k in bseen)) { bseen[k]=1; bkeys[++nb]=k }
  }
  next
}
{
  # 当前
  if ($1=="CLASS") {
    cvis[$2]=$3+0; ckind[$2]=$4; cab[$2]=$5; cfin[$2]=$6; ccls[$2]=1
  } else if ($1=="M" || $1=="F") {
    cls=$2; kind=$1; vis=$3+0; st=$4
    if (kind=="M") { ab=$5; fin=$6; name=$7; desc=$8 }
    else { ab=0; fin=$5; name=$8; desc=$9 }
    k=cls SUBSEP kind SUBSEP name SUBSEP desc
    cvis_k[k]=vis; cst[k]=st; cab_k[k]=ab; cfin_k[k]=fin
    c_cls[k]=cls; c_kind[k]=kind; c_name[k]=name; c_desc[k]=desc
    nk=cls SUBSEP kind SUBSEP name
    cname[nk]=1; cnamecount[nk]++
    if (!(k in cseen)) { cseen[k]=1; ckeys[++nc]=k }
  }
  next
}
function visname(v) {
  return v==3 ? "public" : (v==2 ? "protected" : (v==0 ? "private" : "package"))
}
function emit(sev, cls, msg) { print sev, cls, msg }
END {
  # --removals：只审计基线类的删除，忽略成员改名与新增符号的噪声。
  if (vmode == "removals") {
    for (c in bcls) {
      if (!(c in cvis)) {
        if (c in allow) emit("INFO", c, "已批准删除（api-removals.txt）")
        else if ((c in moved) && (moved[c] in cvis))
          emit("INFO", c, "已迁移到 " moved[c] "（bytecode-class-map.txt）")
        else emit(bvis[c] >= 2 ? "FAIL" : "WARN", c,
                  bvis[c] >= 2 ? "非 private 类被删除" : "private/包私有类被删除")
      } else if (c in allow) {
        emit("FAIL", c, "api-removals.txt 条目失效：类仍存在，请清理")
      }
    }
    exit
  }
  # 类
  for (c in bcls) {
    if (!(c in cvis)) {
      if (c in allow) emit("INFO", c, "已批准删除（api-removals.txt）")
      else if ((c in moved) && (moved[c] in cvis))
        emit("INFO", c, "已迁移到 " moved[c] "（bytecode-class-map.txt）")
      else emit(bvis[c] >= 2 ? "FAIL" : "WARN", c,
                bvis[c] >= 2 ? "非 private 类被删除" : "private/包私有类被删除")
    } else {
      if (cvis[c] < bvis[c])
        emit("FAIL", c, "类可见性降低: " visname(bvis[c]) " -> " visname(cvis[c]))
      else if (cvis[c] > bvis[c])
        emit("INFO", c, "类可见性提高: " visname(bvis[c]) " -> " visname(cvis[c]))
      if (ckind[c] != bkind[c])
        emit("FAIL", c, "类类型变化: " bkind[c] " -> " ckind[c])
      if (cab[c] != bab[c] || cfin[c] != bfin[c])
        emit("WARN", c, "类修饰符变化（abstract/final）")
    }
  }
  for (c in ccls) if (!(c in bcls))
    emit(cvis[c] >= 2 ? "WARN" : "INFO", c,
         cvis[c] >= 2 ? "新增非 private 类" : "新增 private/包私有类")

  # 成员
  for (i=1; i<=nb; i++) {
    k=bkeys[i]; cls=b_cls[k]
    # 整个类已被报告为删除时，不再逐条报成员
    if (!(cls in cvis)) continue
    if (!(k in cvis_k)) {
      nk = cls SUBSEP b_kind[k] SUBSEP b_name[k]
      what = (nk in cname) ? ((bnamecount[nk]==1 && cnamecount[nk]==1) ? "签名变更" : "重载被删除") : "成员被删除"
      sev = (bvis_k[k] > 0 && semantic != 1) ? "FAIL" : "WARN"
      emit(sev, cls, what ": " b_kind[k] " " b_name[k] " " b_desc[k])
    } else {
      if (cvis_k[k] < bvis_k[k])
        emit((bvis_k[k] > 0 && semantic != 1) ? "FAIL" : "WARN", cls,
             "可见性降低: " b_kind[k] " " b_name[k] " " visname(bvis_k[k]) " -> " visname(cvis_k[k]))
      if (bst[k] != cst[k] || bab_k[k] != cab_k[k] || bfin_k[k] != cfin_k[k])
        emit(bvis_k[k] > 0 ? "FAIL" : "WARN", cls,
             "修饰符变化: " b_kind[k] " " b_name[k])
    }
  }
  for (i=1; i<=nc; i++) {
    k=ckeys[i]
    # 新增类已单独报告，不再逐条报它的成员
    if (!(c_cls[k] in bcls)) continue
    if (!(k in bseen)) {
      msg = (cvis_k[k] == 0 ? "新增 private 成员: " : "新增非 private 成员: ") c_kind[k] " " c_name[k]
      emit(cvis_k[k] == 0 ? "INFO" : "WARN", c_cls[k], msg)
    }
  }
}
' "$tmp/base.txt" "$tmp/cur.txt" > "$tmp/report.txt"; then
  die "API 比较失败（awk 语法或运行时错误）"
fi

fails=$(grep -c '^FAIL' "$tmp/report.txt" || true)
warns=$(grep -c '^WARN' "$tmp/report.txt" || true)
infos=$(grep -c '^INFO' "$tmp/report.txt" || true)

if [ "$fails" -gt 0 ] || [ "$warns" -gt 0 ] || [ "$infos" -gt 0 ]; then
  LC_ALL=C sort -t $'\t' -k1,1 -k2,2 "$tmp/report.txt" \
    | while IFS=$'\t' read -r sev cls msg; do
        printf '  [%-4s] %s: %s\n' "$sev" "$cls" "$msg"
      done
  echo
fi

echo "校验范围: ${#targets[@]} 个文件 / $classes_checked 个类"
if [ -f "$removals" ]; then
  echo "已批准删除清单: $removal_count 条（${removals#"$repo_root"/}）"
fi
if [ "$fails" -gt 0 ]; then
  echo "结果: 失败（FAIL $fails / WARN $warns / INFO $infos）"
  exit 1
fi
echo "结果: 通过（FAIL 0 / WARN $warns / INFO $infos）"
exit 0
