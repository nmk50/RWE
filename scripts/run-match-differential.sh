#!/usr/bin/env bash
# run-match-differential.sh —— 整局无头差分
#
# 在独立 JVM 中加载同一张地图，固定种子，关闭 AI 的随机决策，
# 给双方单位下发同一批攻击移动命令，再按 60Hz 推进固定 tick 数。
# 每 60 tick 输出单位、弹道与 tick 的状态哈希，逐行比较原版/重写版日志。
#
# 用法:
#   scripts/run-match-differential.sh [地图路径] [tick 数]
set -uo pipefail

root=$(cd "$(dirname "$0")/.." && pwd)
cd "$root"
# shellcheck source=lib-classpath.sh
. scripts/lib-classpath.sh

map_path=${1:-"maps/skirmish/[p4]RWX Circle Control Test (4p).tmx"}
ticks=${2:-600}

orig=${ORIG_CLASSES:-}
if [ -z "$orig" ] && [ -f /tmp/rwx-orig-dir.txt ]; then
  orig="$(cat /tmp/rwx-orig-dir.txt)/core/build/classes/java/main"
fi
new=${NEW_CLASSES:-core/build/classes/java/main}
new_kotlin=${NEW_KOTLIN_CLASSES:-core/build/classes/kotlin/main}
orig_kotlin=${orig%/java/main}/kotlin/main

[ -n "$orig" ] && [ -d "$orig" ] || {
  echo "run-match-differential: 找不到原版 classes，请设置 ORIG_CLASSES" >&2
  exit 2
}
[ -d "$new" ] || {
  echo "run-match-differential: 找不到重写版 classes: $new" >&2
  exit 2
}
[ -d "$new_kotlin" ] || {
  echo "run-match-differential: 找不到重写版 Kotlin classes: $new_kotlin" >&2
  exit 2
}
[ -d "$orig_kotlin" ] || {
  echo "run-match-differential: 找不到原版 Kotlin classes: $orig_kotlin" >&2
  exit 2
}

jar=$(ls desktop/build/compose/jars/*.jar 2>/dev/null | head -1)
[ -n "$jar" ] && [ -f "$jar" ] || {
  echo "run-match-differential: 找不到 desktop fat jar，请先构建 desktop" >&2
  exit 2
}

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

new=$(abs_dir "$new")
new_kotlin=$(abs_dir "$new_kotlin")
orig=$(abs_dir "$orig")
orig_kotlin=$(abs_dir "$orig_kotlin")
jar=$(win_path "$jar")
new=$(win_path "$new")
new_kotlin=$(win_path "$new_kotlin")
orig=$(win_path "$orig")
orig_kotlin=$(win_path "$orig_kotlin")

out=cache/match-diff
rm -rf "$out"
mkdir -p "$out"

"$javac_bin" -d "$out" tests/MatchDiff.java || exit 2

new_cp="$out;$new;$new_kotlin;$jar"
orig_cp="$out;$orig;$orig_kotlin;$new_kotlin;$jar"

probe_class=com.corrodinggames.rts.gameFramework.GameEngine
assert_classpath_source "$new_cp" "$new" "$probe_class" "$java_bin" "$javac_bin" || {
  echo "run-match-differential: 重写版 classpath 预检失败" >&2
  exit 2
}
assert_classpath_source "$orig_cp" "$orig" "$probe_class" "$java_bin" "$javac_bin" || {
  echo "run-match-differential: 原版 classpath 预检失败" >&2
  exit 2
}
echo "[PASS] classpath 预检"

run_case() {
  local name=$1
  local classpath=$2
  local log=$3
  "$java_bin" -Djava.awt.headless=true -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 \
    -cp "$classpath" MatchDiff "$map_path" "$ticks" > "$log" 2>&1
  local code=$?
  if [ "$code" -ne 0 ] || ! grep -q 'MATCH_OK' "$log"; then
    echo "[FAIL] $name（退出码 $code，未看到 MATCH_OK）" >&2
    tail -30 "$log" >&2
    return 1
  fi
  echo "[PASS] $name"
  return 0
}

status=0
run_case "重写版整局" "$new_cp" /tmp/match-new.log || status=1
run_case "原版整局" "$orig_cp" /tmp/match-orig.log || status=1

if [ "$status" -eq 0 ]; then
  # Engine startup logs come from parallel asset scans, so only the state lines are comparable.
  normalize() {
    tr -d '\r' < "$1" | grep -E '^(map=|orders=|seed=|tick=|MATCH_OK)'
  }
  if diff -u <(normalize /tmp/match-orig.log) <(normalize /tmp/match-new.log) > /tmp/match-diff.log; then
    echo "[PASS] 整局状态哈希一致（$ticks tick）"
  else
    echo "[FAIL] 整局状态哈希有差异" >&2
    head -80 /tmp/match-diff.log >&2
    status=1
  fi
fi

exit "$status"
