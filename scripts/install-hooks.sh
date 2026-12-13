#!/usr/bin/env bash
# 安装仓库内的 git hooks（当前仅 pre-push）。
#
# 为什么放在仓库里而不是直接写 .git/hooks：
#   .git/hooks 不随仓库分发，团队成员无法共享。仓库内 scripts/hooks/ 是
#   唯一真相源，安装脚本只做软链/拷贝。
#
# 用法: bash scripts/install-hooks.sh [--force]
set -euo pipefail

root=$(cd "$(dirname "$0")/.." && pwd)
cd "$root"
hooks_dir=$(git rev-parse --git-path hooks)
mkdir -p "$hooks_dir"

force=0
if [ "${1:-}" = "--force" ]; then
  force=1
fi

installed=0
for name in pre-push; do
  src="$root/scripts/hooks/$name"
  dst="$hooks_dir/$name"
  if [ -e "$dst" ] || [ -L "$dst" ]; then
    if [ "$force" -ne 1 ]; then
      echo "[跳过] $dst 已存在（用 --force 覆盖）"
      continue
    fi
    rm -f "$dst"
  fi
  # 用绝对路径软链，避免仓库移动后失效
  ln -s "$src" "$dst"
  chmod +x "$src"
  echo "[安装] $dst -> $src"
  installed=$((installed + 1))
done

echo "已安装 $installed 个钩子。"
echo "跳过门禁推送: RWE_SKIP_GATES=1 git push"
