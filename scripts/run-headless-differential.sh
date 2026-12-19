#!/usr/bin/env bash
# run-headless-differential.sh —— 无头运行时差分
#
# 用 tests/HeadlessBoot.java 启动 GameLogic（无窗口），运行内置测试：
#   GameLogicTest / MathTest / UtilityTests / FastNodeQueueTest / LogicBooleanTest
# 然后分别用原版 core classes 和重写版 core classes 各跑一次，比较测试日志。
#
# 依赖 desktop 的 fat jar 提供 Skia、Koin、桌面存储等平台类。
set -uo pipefail

root=$(cd "$(dirname "$0")/.." && pwd)
cd "$root"
# shellcheck source=lib-classpath.sh
. scripts/lib-classpath.sh

orig=${ORIG_CLASSES:-}
if [ -z "$orig" ] && [ -f /tmp/rwx-orig-dir.txt ]; then
  orig="$(cat /tmp/rwx-orig-dir.txt)/core/build/classes/java/main"
fi
new=${NEW_CLASSES:-core/build/classes/java/main}
new_kotlin=${NEW_KOTLIN_CLASSES:-core/build/classes/kotlin/main}
new_test=${NEW_TEST_CLASSES:-core/build/classes/java/test}
orig_kotlin=${orig%/java/main}/kotlin/main

[ -n "$orig" ] && [ -d "$orig" ] || {
  echo "run-headless-differential: 找不到原版 classes，请设置 ORIG_CLASSES" >&2
  exit 2
}
[ -d "$new" ] || {
  echo "run-headless-differential: 找不到重写版 classes: $new" >&2
  exit 2
}
[ -d "$new_kotlin" ] || {
  echo "run-headless-differential: 找不到重写版 Kotlin classes: $new_kotlin" >&2
  exit 2
}

# debug/test 已在 D5 移到 core 的 test 源集，HeadlessBoot 依赖这些测试类。
[ -d "$new_test" ] || {
  echo "run-headless-differential: 找不到重写版测试 classes: $new_test（先运行 :core:testClasses）" >&2
  exit 2
}

jar=$(ls desktop/build/compose/jars/*.jar 2>/dev/null | head -1)
[ -n "$jar" ] && [ -f "$jar" ] || {
  echo "run-headless-differential: 找不到 desktop fat jar，请先构建 desktop" >&2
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

out=cache/headless
rm -rf "$out"
mkdir -p "$out"

new=$(abs_dir "$new")
new_kotlin=$(abs_dir "$new_kotlin")
new_test=$(abs_dir "$new_test")
orig=$(abs_dir "$orig")
orig_kotlin=$(abs_dir "$orig_kotlin")

# 类路径分隔符随平台：Windows 用 ';'，其余用 ':'。
cp_sep=';'
[ "$OS_KIND" = windows ] || cp_sep=':'

new_cp="$(win_path "$new")${cp_sep}$(win_path "$new_kotlin")${cp_sep}$(win_path "$new_test")${cp_sep}$(win_path "$jar")"
orig_cp="$(win_path "$orig")${cp_sep}$(win_path "$orig_kotlin")${cp_sep}$(win_path "$new_kotlin")${cp_sep}$(win_path "$jar")"

probe_class=com.corrodinggames.rts.gameFramework.GameEngine
assert_classpath_source "$new_cp" "$new" "$probe_class" "$java_bin" "$javac_bin" || {
  echo "run-headless-differential: 重写版 classpath 预检失败" >&2
  exit 2
}
assert_classpath_source "$orig_cp" "$orig" "$probe_class" "$java_bin" "$javac_bin" || {
  echo "run-headless-differential: 原版 classpath 预检失败" >&2
  exit 2
}
echo "[PASS] classpath 预检"

"$javac_bin" -cp "$new_cp" -d "$out" tests/HeadlessBoot.java || exit 2

run_case() {
  local name=$1
  local classpath=$2
  local log=$3
  "$java_bin" -Djava.awt.headless=true -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 \
    -cp "$classpath$cp_sep$out" HeadlessBoot > "$log" 2>&1
  local code=$?
  if [ "$code" -ne 0 ] || ! grep -q 'HEADLESS_OK' "$log"; then
    echo "[FAIL] $name（退出码 $code，未看到 HEADLESS_OK）" >&2
    tail -20 "$log" >&2
    return 1
  fi
  echo "[PASS] $name"
  return 0
}

status=0
run_case "重写版无头测试" "$new_cp" /tmp/headless-new.log || status=1
run_case "原版无头测试" "$orig_cp" /tmp/headless-orig.log || status=1

if [ "$status" -eq 0 ]; then
  normalize() {
    tr -d '\r' < "$1" | grep -v 'Took:' | grep -v 'took:'
  }
  if diff -u <(normalize /tmp/headless-orig.log) <(normalize /tmp/headless-new.log) > /tmp/headless-diff.log; then
    echo "[PASS] 无头日志一致"
  else
    echo "[FAIL] 无头日志有差异" >&2
    head -60 /tmp/headless-diff.log >&2
    status=1
  fi
fi

exit "$status"
