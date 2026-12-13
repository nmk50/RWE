#!/usr/bin/env bash
# run-config-fuzz.sh —— 配置解析模糊测试
#
# 把一批“合法但奇怪”的单位配置文本直接交给解析器：缺字段、重复键、
# 极端数值、错误类型、深层逻辑布尔。原版和重写版各解析一次，
# 比较成功/失败和归一化后的错误信息。
#
# 用法:
#   scripts/run-config-fuzz.sh            原版与重写版比较（需要原版 classes）
#   scripts/run-config-fuzz.sh --record   两者一致后记录金标 tests/config-fuzz.golden.txt
#   scripts/run-config-fuzz.sh --golden   只跑重写版，与金标比较（CI 使用）
#
# 金标模式不需要原版 classes。运行时 classpath 由
#   gradle :desktop:writeMatchRuntimeClasspath
# 写到 desktop/build/match-runtime-classpath.txt；也可用 MATCH_CLASSPATH_FILE 指定。
set -uo pipefail

root=$(cd "$(dirname "$0")/.." && pwd)
cd "$root"
# shellcheck source=lib-classpath.sh
. scripts/lib-classpath.sh

cp_sep=';'
[ "$OS_KIND" = windows ] || cp_sep=':'

mode=""
case "${1:-}" in
  --golden|--record) mode=$1 ;;
  "") ;;
  *)
    echo "用法: scripts/run-config-fuzz.sh [--record|--golden]" >&2
    exit 2
    ;;
esac

fixture=tests/config-fuzz.golden.txt

orig=""
if [ "$mode" != "--golden" ]; then
  orig=${ORIG_CLASSES:-}
  if [ -z "$orig" ] && [ -f /tmp/rwx-orig-dir.txt ]; then
    orig="$(cat /tmp/rwx-orig-dir.txt)/core/build/classes/java/main"
  fi
  [ -n "$orig" ] && [ -d "$orig" ] || {
    echo "run-config-fuzz: 找不到原版 classes，请设置 ORIG_CLASSES" >&2
    exit 2
  }
  orig_kotlin=${orig%/java/main}/kotlin/main
  [ -d "$orig_kotlin" ] || {
    echo "run-config-fuzz: 找不到原版 Kotlin classes: $orig_kotlin" >&2
    exit 2
  }
fi

new=${NEW_CLASSES:-core/build/classes/java/main}
new_kotlin=${NEW_KOTLIN_CLASSES:-core/build/classes/kotlin/main}
[ -d "$new" ] || {
  echo "run-config-fuzz: 找不到重写版 classes: $new" >&2
  exit 2
}
[ -d "$new_kotlin" ] || {
  echo "run-config-fuzz: 找不到重写版 Kotlin classes: $new_kotlin" >&2
  exit 2
}

runtime_cp_file=${MATCH_CLASSPATH_FILE:-desktop/build/match-runtime-classpath.txt}
runtime_cp=""
if [ -f "$runtime_cp_file" ]; then
  runtime_cp=$(tr -d '\r' < "$runtime_cp_file")
fi
jar=$(ls desktop/build/compose/jars/*.jar 2>/dev/null | head -1)
if [ -z "$runtime_cp" ] && { [ -z "$jar" ] || [ ! -f "$jar" ]; }; then
  echo "run-config-fuzz: 需要运行时 classpath。" >&2
  echo "请先运行 gradle :desktop:writeMatchRuntimeClasspath，或构建 desktop fat jar" >&2
  exit 2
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

new=$(win_path "$(abs_dir "$new")")
new_kotlin=$(win_path "$(abs_dir "$new_kotlin")")
if [ "$mode" != "--golden" ]; then
  orig=$(win_path "$(abs_dir "$orig")")
  orig_kotlin=$(win_path "$(abs_dir "$orig_kotlin")")
fi

out=cache/config-fuzz
rm -rf "$out"
mkdir -p "$out"

"$javac_bin" -d "$out" tests/ConfigFuzz.java || exit 2

new_cp="$out$cp_sep$new$cp_sep$new_kotlin"
orig_cp=""
if [ "$mode" != "--golden" ]; then
  orig_cp="$out$cp_sep$orig$cp_sep$orig_kotlin$cp_sep$new$cp_sep$new_kotlin"
fi
if [ -n "$runtime_cp" ]; then
  new_cp="$new_cp$cp_sep$runtime_cp"
  [ -n "$orig_cp" ] && orig_cp="$orig_cp$cp_sep$runtime_cp"
else
  jar=$(win_path "$jar")
  new_cp="$new_cp$cp_sep$jar"
  [ -n "$orig_cp" ] && orig_cp="$orig_cp$cp_sep$jar"
fi

probe_class=com.corrodinggames.rts.game.units.custom.CustomUnitConfig
assert_classpath_source "$new_cp" "$new" "$probe_class" "$java_bin" "$javac_bin" || {
  echo "run-config-fuzz: 重写版 classpath 预检失败" >&2
  exit 2
}
if [ "$mode" != "--golden" ]; then
  assert_classpath_source "$orig_cp" "$orig" "$probe_class" "$java_bin" "$javac_bin" || {
    echo "run-config-fuzz: 原版 classpath 预检失败" >&2
    exit 2
  }
fi
echo "[PASS] classpath 预检"

run_case() {
  local name=$1
  local classpath=$2
  local log=$3
  "$java_bin" -Djava.awt.headless=true -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 \
    -cp "$classpath" ConfigFuzz > "$log" 2>&1
  local code=$?
  if [ "$code" -ne 0 ] || ! grep -q 'CONFIG_FUZZ_OK' "$log"; then
    echo "[FAIL] $name（退出码 $code，未看到 CONFIG_FUZZ_OK）" >&2
    tail -30 "$log" >&2
    return 1
  fi
  echo "[PASS] $name"
  return 0
}

# 只保留结果行，避免引擎启动日志与异常堆栈造成噪声。
normalize() {
  tr -d '\r' < "$1" | grep -E '^(case=|result=|error=|CONFIG_FUZZ_OK)'
}

status=0
if [ "$mode" = "--golden" ]; then
  if [ ! -s "$fixture" ]; then
    echo "[FAIL] 缺少金标 $fixture" >&2
    exit 1
  fi
  run_case "重写版配置模糊测试" "$new_cp" cache/config-fuzz-new.log || status=1
  if [ "$status" -eq 0 ]; then
    if diff -u <(normalize "$fixture") <(normalize cache/config-fuzz-new.log) > cache/config-fuzz.diff; then
      echo "[PASS] 配置模糊测试与金标一致"
    else
      echo "[FAIL] 配置模糊测试与金标有差异" >&2
      head -60 cache/config-fuzz.diff >&2
      status=1
    fi
  fi
  exit "$status"
fi

run_case "重写版配置模糊测试" "$new_cp" cache/config-fuzz-new.log || status=1
run_case "原版配置模糊测试" "$orig_cp" cache/config-fuzz-orig.log || status=1

if [ "$status" -eq 0 ]; then
  if diff -u <(normalize cache/config-fuzz-orig.log) <(normalize cache/config-fuzz-new.log) \
      > cache/config-fuzz.diff; then
    cases=$(grep -c '^case=' cache/config-fuzz-new.log)
    failures=$(grep -cE '^result=(FAIL|THROW)' cache/config-fuzz-new.log || true)
    if [ "$mode" = "--record" ]; then
      normalize cache/config-fuzz-orig.log > "$fixture"
      echo "[PASS] 已记录金标（$cases 个用例，$failures 个预期失败）"
    else
      echo "[PASS] 配置解析结果一致（$cases 个用例，$failures 个失败）"
    fi
  else
    echo "[FAIL] 配置解析结果有差异（详见 cache/config-fuzz.diff）" >&2
    head -60 cache/config-fuzz.diff >&2
    status=1
  fi
fi

exit "$status"
