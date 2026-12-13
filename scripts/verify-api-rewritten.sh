#!/usr/bin/env bash
# verify-api-rewritten.sh —— 对所有已重写文件跑一遍 API 快照门禁
#
# 用法: scripts/verify-api-rewritten.sh
#
# 文件清单来自 scripts/rewritten-files.txt（每批重写完成后追加路径）。
# 其余参数原样传给 verify-api.sh（例如 --all 不会被使用，避免重复）。
set -euo pipefail

repo_root=$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)
list="$repo_root/scripts/rewritten-files.txt"

[ -f "$list" ] || { echo "找不到清单: $list" >&2; exit 2; }

files=()
while IFS= read -r line; do
  case "$line" in ''|'#'*) continue ;; esac
  files+=("$line")
done < "$list"

if [ ${#files[@]} -eq 0 ]; then
  echo "清单为空: $list" >&2
  exit 2
fi

echo "已重写文件: ${#files[@]} 个"
exec bash "$repo_root/scripts/verify-api.sh" "${files[@]}" "$@"
