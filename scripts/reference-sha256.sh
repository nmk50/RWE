#!/usr/bin/env bash
# 对照源完整性校验：确保 RWX-1.1.4（原始反编译源）没有被改写。
#
#   scripts/reference-sha256.sh            # 校验当前对照源与清单是否一致
#   scripts/reference-sha256.sh --update   # 重新生成基线清单（仅在确认原版无误时使用）
#
# 清单只覆盖源码与资源，排除构建产物、缓存与工具元数据目录。
# 可用 REF_DIR 环境变量指定其他对照目录。
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REF_DIR="${REF_DIR:-$SCRIPT_DIR/../../RWX-1.1.4}"
MANIFEST="$SCRIPT_DIR/reference-sha256.txt"

if [ ! -d "$REF_DIR" ]; then
  echo "错误：找不到对照源 $REF_DIR" >&2
  exit 2
fi

cd "$REF_DIR"

# 统一的文件枚举规则：--update 与校验必须完全一致，否则会误报。
# 排除：Gradle/Maven 构建目录、Kotlin/IDE 缓存、git 元数据、工具与运行时缓存，
# 以及游戏启动时在原版目录生成的顶层运行时文件（配置、日志、存档、回放）。
# 注意：buildSrc 里有一个源码包就叫 build（.../io/github/rwx/build），
# 所以只排除不在 src/ 路径下的 build 目录，避免漏掉源码。
list_files() {
  find . \
    \( -type d \( \
         -name build -o -name .gradle -o -name .kotlin -o -name .git \
         -o -name .idea -o -name out -o -name .freebuff -o -name .workbuddy \
         -o -name cache \
       \) ! -path '*/src/*' -prune \) \
    -o -type d \( -path './logs' -o -path './saves' -o -path './replays' \) -prune \
    -o -type f ! -path './p2p.toml' ! -path './preferences.toml' \
       ! -path './crashes.txt' -print0
}

if [ "${1:-}" = "--update" ]; then
  list_files | LC_ALL=C sort -z | xargs -0 sha256sum > "$MANIFEST"
  echo "已更新清单：$MANIFEST（$(wc -l < "$MANIFEST") 个文件）"
  exit 0
fi

if [ ! -f "$MANIFEST" ]; then
  echo "错误：缺少清单 $MANIFEST，请先运行 --update" >&2
  exit 2
fi

tmp="$(mktemp)"
trap 'rm -f "$tmp"' EXIT
list_files | LC_ALL=C sort -z | xargs -0 sha256sum > "$tmp"

if diff -q "$MANIFEST" "$tmp" >/dev/null; then
  echo "OK：$(wc -l < "$MANIFEST") 个文件与基线哈希一致"
else
  echo "对照源已变更（或新增/删除文件）：" >&2
  diff -u "$MANIFEST" "$tmp" | sed -n '1,80p' >&2
  exit 1
fi
