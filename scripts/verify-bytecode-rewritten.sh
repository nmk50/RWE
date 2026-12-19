#!/usr/bin/env bash
# verify-bytecode-rewritten.sh —— 对已重写文件自动跑字节码门禁
#
# 默认检查 scripts/bytecode-strict-files.txt：只包含已证明方法体等价的文件。
# 加 --all 则检查 scripts/rewritten-files.txt 的全部已重写文件，用于查看历史差异。
#
# 从清单读取源文件路径，推导出对应的顶层类和所有嵌套类
# （包括 $1、$StaticString 等），在 NONAMES + ALLOW_RENAMES 模式下比较原版/重写版。
#
# 只把方法体 DIFF 视为失败；重命名造成的 MISSING/EXTRA 和字段改名只报告。
#
# 类/包迁移：清单里的类在新版本换了包或 FQCN 时，把“旧 FQCN<TAB>新 FQCN”
# 追加到 scripts/bytecode-class-map.txt，门禁会到原版 classes 里按旧名找对应类
# 再比对方法体；原版归一化文本里指向旧 FQCN 的类型引用也会改写成新 FQCN，
# 避免只是类型描述符换包就报 DIFF。没有映射且原版找不到类时，仍按原逻辑报错并以非零退出。
# 映射只影响“按什么名字比”，不会放宽任何比对或退出码规则。
#
# 用法:
#   ORIG_CLASSES=/path/to/orig/classes scripts/verify-bytecode-rewritten.sh [--all]
#
# 环境变量:
#   REWRITTEN_LIST  覆盖默认的严格清单
#   ALLOW_FILE      默认 scripts/bytecode-allowlist.txt
#   CLASS_MAP       默认 scripts/bytecode-class-map.txt（不存在则不做映射）
#   REMOVALS_FILE   默认 scripts/bytecode-removals.txt（已批准删除的源文件）
set -uo pipefail

root=$(cd "$(dirname "$0")/.." && pwd)
cd "$root"

orig=${ORIG_CLASSES:-}
if [ -z "$orig" ] && [ -f /tmp/rwx-orig-dir.txt ]; then
  orig="$(cat /tmp/rwx-orig-dir.txt)/core/build/classes/java/main"
fi
new=${NEW_CLASSES:-core/build/classes/java/main}
list=${REWRITTEN_LIST:-scripts/bytecode-strict-files.txt}
if [ "${1:-}" = "--all" ]; then
  list=scripts/rewritten-files.txt
fi
allow=${ALLOW_FILE:-scripts/bytecode-allowlist.txt}
class_map=${CLASS_MAP:-scripts/bytecode-class-map.txt}
removals=${REMOVALS_FILE:-scripts/bytecode-removals.txt}

[ -n "$orig" ] && [ -d "$orig" ] || {
  echo "verify-bytecode-rewritten: 找不到原版 classes，请设置 ORIG_CLASSES" >&2
  exit 2
}
[ -d "$new" ] || {
  echo "verify-bytecode-rewritten: 找不到重写版 classes: $new" >&2
  exit 2
}
[ -f "$list" ] || {
  echo "verify-bytecode-rewritten: 找不到重写清单: $list" >&2
  exit 2
}

classes_file=$(mktemp)
removed_paths=$(mktemp)
trap 'rm -f "$classes_file" "$removed_paths"' EXIT
: > "$classes_file"
: > "$removed_paths"

# 已批准删除清单：清单里的文件必须确实不存在，否则说明条目已过期。
removal_count=0
stale_removals=0
if [ -f "$removals" ]; then
  while IFS= read -r line; do
    line=${line%%#*}
    line=$(printf '%s' "$line" | tr -d '[:space:]')
    [ -n "$line" ] || continue
    removal_count=$((removal_count + 1))
    printf '%s\n' "$line" >> "$removed_paths"
    if [ -e "$line" ]; then
      echo "verify-bytecode-rewritten: 已批准删除的文件仍然存在（请清理 $removals）: $line" >&2
      stale_removals=1
    fi
  done < "$removals"
  echo "已批准删除清单：$removal_count 个文件（$removals）"
fi
[ "$stale_removals" -eq 0 ] || exit 1

file_count=0
while IFS= read -r file; do
  file=${file%$'\r'}
  [ -n "$file" ] || continue
  case "$file" in \#*) continue ;; esac
  # 已批准删除的文件不再参与比对。
  if grep -Fxq "$file" "$removed_paths"; then
    continue
  fi
  [ -f "$file" ] || {
    echo "verify-bytecode-rewritten: 清单中的文件不存在，已跳过: $file" >&2
    continue
  }
  file_count=$((file_count + 1))

  rel=${file#core/src/main/java/}
  fqcn=${rel%.java}
  fqcn=${fqcn//\//.}
  package=${fqcn%.*}
  simple=${fqcn##*.}
  package_path=${package//.//}

  for dir in "$orig" "$new"; do
    [ -d "$dir/$package_path" ] || continue
    find "$dir/$package_path" -maxdepth 1 \
      \( -name "$simple.class" -o -name "$simple\$*.class" \) -print 2>/dev/null
  done
done < "$list" |
  sed -e "s#^$orig/##" -e "s#^$new/##" -e 's#\.class$##' -e 's#/#.#g' |
  sort -u > "$classes_file"

file_count=$(grep -v '^#' "$list" | tr -d '\r' | grep -cv '^[[:space:]]*$')
class_count=$(wc -l < "$classes_file")
if [ "$class_count" -eq 0 ]; then
  echo "verify-bytecode-rewritten: 没有解析到任何类（清单为空？）" >&2
  exit 2
fi

echo "字节码门禁：$file_count 个文件 / $class_count 个类（NONAMES，允许重命名）"
map_args=()
if [ -n "$class_map" ] && [ -f "$class_map" ]; then
  map_args=(--class-map "$class_map")
  mapped=$(grep -cvE '^[[:space:]]*(#|$)' "$class_map" || true)
  echo "类映射：$class_map（$mapped 条）"
fi
NONAMES=1 ALLOW_RENAMES=1 bash scripts/bytecode-diff.sh --allow "$allow" "${map_args[@]}" "$orig" "$new" \
  $(cat "$classes_file")
exit $?
