#!/usr/bin/env bash
# run-config-differential.sh —— 全量配置解析差分
#
# 用同一张地图分别启动原版与重写版的无头引擎，让引擎解析全部单位配置，
# 再把每个配置对象的字段值导出并逐行比较。
#
# 用法:
#   scripts/run-config-differential.sh [地图路径]
#
# 环境变量:
#   ORIG_CLASSES   原版 classes；默认从 /tmp/rwx-orig-dir.txt 推导
#   NEW_CLASSES    重写版 classes；默认 core/build/classes/java/main
set -uo pipefail

root=$(cd "$(dirname "$0")/.." && pwd)
cd "$root"

map_path=${1:-"maps/normal/l010;[demo]mission_1__-__Dividing_River.tmx"}

orig=${ORIG_CLASSES:-}
if [ -z "$orig" ] && [ -f /tmp/rwx-orig-dir.txt ]; then
  orig="$(cat /tmp/rwx-orig-dir.txt)/core/build/classes/java/main"
fi
new=${NEW_CLASSES:-core/build/classes/java/main}
new_kotlin=${NEW_KOTLIN_CLASSES:-core/build/classes/kotlin/main}
orig_kotlin=${orig%/java/main}/kotlin/main

[ -n "$orig" ] && [ -d "$orig" ] || {
  echo "run-config-differential: 找不到原版 classes，请设置 ORIG_CLASSES" >&2
  exit 2
}
[ -d "$new" ] || {
  echo "run-config-differential: 找不到重写版 classes: $new" >&2
  exit 2
}
[ -d "$new_kotlin" ] || {
  echo "run-config-differential: 找不到重写版 Kotlin classes: $new_kotlin" >&2
  exit 2
}
[ -d "$orig_kotlin" ] || {
  echo "run-config-differential: 找不到原版 Kotlin classes: $orig_kotlin" >&2
  exit 2
}

jar=$(ls desktop/build/compose/jars/*.jar 2>/dev/null | head -1)
[ -n "$jar" ] && [ -f "$jar" ] || {
  echo "run-config-differential: 找不到 desktop fat jar，请先构建 desktop" >&2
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

case "$(uname -s)" in
  MINGW*|MSYS*|CYGWIN*) sep=';' ;;
  *) sep=':' ;;
esac

win_path() {
  if command -v cygpath >/dev/null 2>&1; then cygpath -w "$1"; else printf '%s' "$1"; fi
}

orig=$(win_path "$orig")
new=$(cd "$new" && { pwd -W 2>/dev/null || pwd; })
new_kotlin=$(win_path "$new_kotlin")
orig_kotlin=$(win_path "$orig_kotlin")
jar=$(win_path "$jar")

out=cache/config-diff
rm -rf "$out"
mkdir -p "$out"

"$javac_bin" -d "$out" tests/ConfigDiff.java || exit 2

new_cp="$out${sep}$new${sep}$new_kotlin${sep}$jar"
orig_cp="$out${sep}$orig${sep}$orig_kotlin${sep}$new_kotlin${sep}$jar"

run_case() {
  local name=$1
  local classpath=$2
  local log=$3
  "$java_bin" -Djava.awt.headless=true -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 \
    -cp "$classpath" ConfigDiff "$map_path" > "$log" 2>&1
  local code=$?
  if [ "$code" -ne 0 ] || ! grep -q 'CONFIG_OK' "$log"; then
    echo "[FAIL] $name（退出码 $code，未看到 CONFIG_OK）" >&2
    tail -30 "$log" >&2
    return 1
  fi
  echo "[PASS] $name"
  return 0
}

# 预检：确认两个 classpath 确实各自加载到对应版本的 CustomUnitConfig。
source_of() {
  "$java_bin" -cp "$1" ConfigDiff --source com.corrodinggames.rts.game.units.custom.CustomUnitConfig 2>/dev/null     | sed -n 's/^source=file://p'
}
new_source=$(source_of "$new_cp")
orig_source=$(source_of "$orig_cp")
norm_path() {
  printf '%s' "$1" | sed -e 's|^file:||' -e 's|\\|/|g' -e 's|^/||' -e 's|/$||'
}
new_dir=$(norm_path "$new")
orig_dir=$(norm_path "$orig")
new_src=$(norm_path "$new_source")
orig_src=$(norm_path "$orig_source")
case "$new_src" in
  "$new_dir"|"$new_dir"/*) ;;
  *) echo "run-config-differential: 重写版加载到了意外的类：$new_source" >&2; exit 2 ;;
esac
case "$orig_src" in
  "$orig_dir"|"$orig_dir"/*) ;;
  *) echo "run-config-differential: 原版加载到了意外的类：$orig_source" >&2; exit 2 ;;
esac
echo "[PASS] classpath 预检"

status=0
run_case "重写版配置解析" "$new_cp" cache/config-new.log || status=1
run_case "原版配置解析" "$orig_cp" cache/config-orig.log || status=1

if [ "$status" -eq 0 ]; then
  count=$(grep -c '^unit=' cache/config-new.log)
  if python3 scripts/compare-config-dump.py cache/config-orig.log cache/config-new.log       > cache/config-diff.log 2>&1; then
    cat cache/config-diff.log
    echo "[PASS] 全量配置解析一致（$count 个单位配置）"
  else
    echo "[FAIL] 配置解析结果有差异（详见 cache/config-diff.log）" >&2
    head -40 cache/config-diff.log >&2
    status=1
  fi
fi

exit "$status"
