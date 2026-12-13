#!/usr/bin/env bash
# run-save-corpus.sh —— 存档兼容性语料库
#
# 逐个加载 tests/saves/corpus/ 里的存档：
#   - 合法存档比对期望状态哈希；
#   - 截断、空文件、头部损坏、版本过新必须稳定失败，并记录错误类别。
# 原版与重写版各跑一遍并逐行比较；金标模式只跑重写版（CI 使用）。
#
# 用法:
#   scripts/run-save-corpus.sh            原版与重写版比较
#   scripts/run-save-corpus.sh --record   两者一致后记录金标 tests/saves/corpus.golden.txt
#   scripts/run-save-corpus.sh --golden   只跑重写版，与金标比较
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
    echo "用法: scripts/run-save-corpus.sh [--record|--golden]" >&2
    exit 2
    ;;
esac

manifest=tests/saves/corpus/manifest.txt
fixture=tests/saves/corpus.golden.txt
[ -f "$manifest" ] || {
  echo "run-save-corpus: 缺少 $manifest" >&2
  exit 2
}

orig=""
if [ "$mode" != "--golden" ]; then
  orig=${ORIG_CLASSES:-}
  if [ -z "$orig" ] && [ -f /tmp/rwx-orig-dir.txt ]; then
    orig="$(cat /tmp/rwx-orig-dir.txt)/core/build/classes/java/main"
  fi
  [ -n "$orig" ] && [ -d "$orig" ] || {
    echo "run-save-corpus: 找不到原版 classes，请设置 ORIG_CLASSES" >&2
    exit 2
  }
  orig_kotlin=${orig%/java/main}/kotlin/main
  [ -d "$orig_kotlin" ] || {
    echo "run-save-corpus: 找不到原版 Kotlin classes: $orig_kotlin" >&2
    exit 2
  }
fi

new=${NEW_CLASSES:-core/build/classes/java/main}
new_kotlin=${NEW_KOTLIN_CLASSES:-core/build/classes/kotlin/main}
[ -d "$new" ] || {
  echo "run-save-corpus: 找不到重写版 classes: $new" >&2
  exit 2
}
[ -d "$new_kotlin" ] || {
  echo "run-save-corpus: 找不到重写版 Kotlin classes: $new_kotlin" >&2
  exit 2
}

runtime_cp_file=${MATCH_CLASSPATH_FILE:-desktop/build/match-runtime-classpath.txt}
runtime_cp=""
if [ -f "$runtime_cp_file" ]; then
  runtime_cp=$(tr -d '\r' < "$runtime_cp_file")
fi
[ -n "$runtime_cp" ] || {
  echo "run-save-corpus: 缺少运行时 classpath。" >&2
  echo "请先运行 gradle :desktop:writeMatchRuntimeClasspath" >&2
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

new=$(win_path "$(abs_dir "$new")")
new_kotlin=$(win_path "$(abs_dir "$new_kotlin")")
if [ "$mode" != "--golden" ]; then
  orig=$(win_path "$(abs_dir "$orig")")
  orig_kotlin=$(win_path "$(abs_dir "$orig_kotlin")")
fi

out=cache/save-corpus
rm -rf "$out"
mkdir -p "$out"

"$javac_bin" -d "$out" tests/SaveRoundTrip.java || exit 2

new_cp="$out$cp_sep$new$cp_sep$new_kotlin$cp_sep$runtime_cp"
orig_cp=""
if [ "$mode" != "--golden" ]; then
  orig_cp="$out$cp_sep$orig$cp_sep$orig_kotlin$cp_sep$new$cp_sep$new_kotlin$cp_sep$runtime_cp"
fi

probe_class=com.corrodinggames.rts.gameFramework.GameSaver
assert_classpath_source "$new_cp" "$new" "$probe_class" "$java_bin" "$javac_bin" || {
  echo "run-save-corpus: 重写版 classpath 预检失败" >&2
  exit 2
}
if [ "$mode" != "--golden" ]; then
  assert_classpath_source "$orig_cp" "$orig" "$probe_class" "$java_bin" "$javac_bin" || {
    echo "run-save-corpus: 原版 classpath 预检失败" >&2
    exit 2
  }
fi
echo "[PASS] classpath 预检"

run_case() {
  local name=$1
  local classpath=$2
  local log=$3
  "$java_bin" -Djava.awt.headless=true -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 \
    -cp "$classpath" SaveRoundTrip corpus "$manifest" > "$log" 2>&1
  local code=$?
  if [ "$code" -ne 0 ] || ! grep -q 'SAVE_CORPUS_OK' "$log"; then
    echo "[FAIL] $name（退出码 $code）" >&2
    grep -E '^(case=|result=|error=|SAVE_CORPUS)' "$log" | tail -20 >&2
    return 1
  fi
  echo "[PASS] $name"
  return 0
}

normalize() {
  tr -d '\r' < "$1" | grep -E '^(case=|result=|error=|SAVE_CORPUS_OK)'
}

status=0
if [ "$mode" = "--golden" ]; then
  if [ ! -s "$fixture" ]; then
    echo "[FAIL] 缺少金标 $fixture" >&2
    exit 1
  fi
  run_case "重写版存档语料库" "$new_cp" cache/save-corpus-new.log || status=1
  if [ "$status" -eq 0 ]; then
    if diff -u <(normalize "$fixture") <(normalize cache/save-corpus-new.log) > cache/save-corpus.diff; then
      echo "[PASS] 存档语料库与金标一致"
    else
      echo "[FAIL] 存档语料库与金标有差异" >&2
      head -60 cache/save-corpus.diff >&2
      status=1
    fi
  fi
  exit "$status"
fi

run_case "重写版存档语料库" "$new_cp" cache/save-corpus-new.log || status=1
run_case "原版存档语料库" "$orig_cp" cache/save-corpus-orig.log || status=1

if [ "$status" -eq 0 ]; then
  if diff -u <(normalize cache/save-corpus-orig.log) <(normalize cache/save-corpus-new.log) \
      > cache/save-corpus.diff; then
    cases=$(grep -c '^case=' cache/save-corpus-new.log)
    failures=$(grep -cE '^result=FAIL' cache/save-corpus-new.log || true)
    if [ "$mode" = "--record" ]; then
      normalize cache/save-corpus-orig.log > "$fixture"
      echo "[PASS] 已记录金标（$cases 个用例，$failures 个预期失败）"
    else
      echo "[PASS] 存档加载结果一致（$cases 个用例，$failures 个预期失败）"
    fi
  else
    echo "[FAIL] 存档加载结果有差异（详见 cache/save-corpus.diff）" >&2
    head -60 cache/save-corpus.diff >&2
    status=1
  fi
fi

exit "$status"
