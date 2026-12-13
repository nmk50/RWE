#!/usr/bin/env bash
# compare-logs.sh —— 比较两份运行日志，可先筛选行
#
# 用法: compare-logs.sh <左侧日志> <右侧日志>
# 环境变量:
#   KEEP_REGEX  只保留匹配的行（扩展正则）
#   DROP_REGEX  去掉匹配的行（扩展正则）
# 一致返回 0，有差异返回 1 并把 diff 送到 stdout。
set -uo pipefail

if [ "$#" -lt 2 ]; then
  echo "用法: compare-logs.sh <左侧日志> <右侧日志>" >&2
  exit 2
fi

left=$1
right=$2

normalize() {
  local text
  text=$(tr -d '\r' < "$1")
  if [ -n "${KEEP_REGEX:-}" ]; then
    text=$(printf '%s\n' "$text" | grep -E "$KEEP_REGEX" || true)
  fi
  if [ -n "${DROP_REGEX:-}" ]; then
    text=$(printf '%s\n' "$text" | grep -Ev "$DROP_REGEX" || true)
  fi
  printf '%s\n' "$text"
}

diff -u <(normalize "$left") <(normalize "$right")
