#!/usr/bin/env bash
# run-ai-diff.sh —— AI 决策差分门禁
#
# MatchDiff 为了让整局哈希稳定，会把 AI 队伍的 canBuild/enableScouting 置真，
# 而 AIController.updateTeam 在这两个字段为真时直接 return，AI 决策其实没有执行。
# 本脚本用 tests/AiDiff.java 打开 AI，跑固定 tick 数，采样每个 AI 队伍的
# 资源/生产计数/策略节点与所属单位的 waypoint 命令，形成可逐行比较的轨迹。
#
# 确定性来源：
#   - Utility.a 与 Math.random 底层 Random 在测试内固定种子；
#   - 关闭异步寻路；
#   - JVM 身份哈希固定（-XX:hashCode=2），避免 HashMap 顺序影响 AI 决策。
#
# 用法:
#   scripts/run-ai-diff.sh --record   记录金标到 tests/ai/<slug>.golden.txt
#   scripts/run-ai-diff.sh --golden   只跑重写版，与金标比较（CI 使用）
#   scripts/run-ai-diff.sh            跑一次并打印轨迹（不比较）
#
# 环境变量:
#   AI_DIFF_CONTROL=1     对照实验：把 canBuild/enableScouting 置真，复现旧行为
#   AI_DIFF_SCENARIOS     场景清单，默认 tests/ai/scenarios.txt
#   AI_DIFF_GOLDEN_DIR    金标目录，默认 tests/ai（自检用）
#   MATCH_CLASSPATH_FILE  运行时 classpath 文件
#   NEW_CLASSES / NEW_KOTLIN_CLASSES  重写版 classes
set -uo pipefail

root=$(cd "$(dirname "$0")/.." && pwd)
cd "$root"
# shellcheck source=lib-classpath.sh
. scripts/lib-classpath.sh

mode=""
case "${1:-}" in
  --golden|--record) mode=$1 ;;
  "") ;;
  *)
    echo "用法: scripts/run-ai-diff.sh [--record|--golden]" >&2
    exit 2
    ;;
esac

new=${NEW_CLASSES:-core/build/classes/java/main}
new_kotlin=${NEW_KOTLIN_CLASSES:-core/build/classes/kotlin/main}
[ -d "$new" ] || {
  echo "run-ai-diff: 找不到重写版 classes: $new" >&2
  exit 2
}
[ -d "$new_kotlin" ] || {
  echo "run-ai-diff: 找不到重写版 Kotlin classes: $new_kotlin" >&2
  exit 2
}

runtime_cp_file=${MATCH_CLASSPATH_FILE:-desktop/build/match-runtime-classpath.txt}
if [ ! -f "$runtime_cp_file" ]; then
  jar=$(ls desktop/build/compose/jars/*.jar 2>/dev/null | head -1)
  [ -n "$jar" ] && [ -f "$jar" ] || {
    echo "run-ai-diff: 缺少运行时 classpath。" >&2
    echo "请先运行 gradle :desktop:writeMatchRuntimeClasspath" >&2
    exit 2
  }
  runtime_cp_file=$jar
fi

if [ -z "${JAVA_HOME:-}" ] && [ -d "$HOME/.gradle/jdks/jdk-25.0.5.1+2" ]; then
  JAVA_HOME="$HOME/.gradle/jdks/jdk-25.0.5.1+2"
fi
if [ -n "${JAVA_HOME:-}" ] && [ -x "$JAVA_HOME/bin/javac" ]; then
  javac_bin="$JAVA_HOME/bin/javac"
  java_bin="$JAVA_HOME/bin/java"
else
  javac_bin=javac
  java_bin=java
fi

cp_sep=';'
[ "$OS_KIND" = windows ] || cp_sep=':'

entries=${AI_DIFF_SCENARIOS:-tests/ai/scenarios.txt}
fixture_dir=${AI_DIFF_GOLDEN_DIR:-tests/ai}

out=cache/ai-diff
rm -rf "$out"
mkdir -p "$out"

"$javac_bin" -encoding UTF-8 -d "$out" tests/AiDiff.java || exit 2

new_run=$(win_path "$(abs_dir "$new")")
new_kotlin_run=$(win_path "$(abs_dir "$new_kotlin")")
runtime_cp=$(tr -d '\r' < "$runtime_cp_file")
run_cp="$out$cp_sep$new_run$cp_sep$new_kotlin_run$cp_sep$runtime_cp"

# -XX:hashCode=2 让 identityHashCode 固定，HashMap 迭代顺序才可复现；
# AI 决策依赖 Math.random 的底层 Random，需 add-opens 后用 Unsafe 替换。
jvm_flags=(
  -XX:+UnlockExperimentalVMOptions
  -XX:hashCode=2
  --add-opens java.base/java.lang=ALL-UNNAMED
  --add-opens jdk.unsupported/sun.misc=ALL-UNNAMED
  -Djava.awt.headless=true
  -Dstdout.encoding=UTF-8
  -Dstderr.encoding=UTF-8
)

normalize() {
  tr -d '\r' < "$1" | grep -E '^(map=|ticks=|seed=|credits=|mode=|identityHash=|team=|tick=|AI_OK|AI_FAIL)' || true
}

run_case() {
  local log=$1
  local entry_map=$2
  local entry_ticks=$3
  local entry_seed=$4
  local entry_credits=$5
  "$java_bin" "${jvm_flags[@]}" -cp "$run_cp" AiDiff "$entry_map" "$entry_ticks" "$entry_seed" "$entry_credits" \
    > "$log" 2>&1
  local code=$?
  if [ "$code" -ne 0 ] || ! grep -q '^AI_OK' "$log"; then
    echo "[FAIL] AiDiff（退出码 $code，未见 AI_OK）" >&2
    tail -30 "$log" >&2
    return 1
  fi
  return 0
}

if [ ! -f "$entries" ]; then
  echo "run-ai-diff: 找不到场景清单 $entries" >&2
  exit 2
fi

status=0
scenarios=0
while IFS=$'\t' read -r slug entry_map entry_ticks entry_seed entry_credits; do
  case "$slug" in ''|'#'*) continue ;; esac
  scenarios=$((scenarios + 1))
  entry_seed=${entry_seed:-24301}
  entry_credits=${entry_credits:-0}
  fixture="$fixture_dir/$slug.golden.txt"
  log="/tmp/ai-$slug.log"

  echo "ai-diff: $slug（$entry_map，$entry_ticks tick）"
  run_case "$log" "$entry_map" "$entry_ticks" "$entry_seed" "$entry_credits" || {
    status=1
    continue
  }

  if [ "$mode" = "--record" ]; then
    normalize "$log" > "$fixture"
    echo "[PASS] $slug 已记录金标 $fixture"
    continue
  fi
  if [ "$mode" = "--golden" ]; then
    if [ ! -s "$fixture" ]; then
      echo "[FAIL] $slug：缺少金标 $fixture" >&2
      status=1
      continue
    fi
    if diff -u <(normalize "$fixture") <(normalize "$log") > "/tmp/ai-$slug.diff"; then
      echo "[PASS] $slug AI 轨迹与金标一致"
    else
      echo "[FAIL] $slug AI 轨迹有差异" >&2
      head -60 "/tmp/ai-$slug.diff" >&2
      status=1
    fi
    continue
  fi
  normalize "$log"
done < "$entries"

if [ "$scenarios" -eq 0 ]; then
  echo "run-ai-diff: 场景清单为空: $entries" >&2
  exit 2
fi

echo
if [ "$status" -eq 0 ]; then
  echo "ai-diff: $scenarios 个场景通过"
else
  echo "ai-diff: 有场景未通过" >&2
fi
exit "$status"
