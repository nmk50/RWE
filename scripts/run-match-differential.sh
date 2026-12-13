#!/usr/bin/env bash
# run-match-differential.sh —— 整局无头差分 / 多地图金标轨迹
#
# 在独立 JVM 中加载同一张地图，固定种子，关闭 AI 的随机决策，
# 给双方单位下发同一批攻击移动命令，再按 60Hz 推进固定 tick 数。
# 每 60 tick 输出单位、弹道与 tick 的状态哈希。
#
# 用法:
#   scripts/run-match-differential.sh [地图路径] [tick 数]
#       原版 / 重写版各跑一次，逐行比较。需要原版 classes。
#   scripts/run-match-differential.sh --record
#       对 tests/matches/maps.txt 里每张地图跑原版和重写版，
#       两者一致后把原版轨迹写成 tests/matches/<slug>.golden.txt。
#   scripts/run-match-differential.sh --golden
#       只跑重写版，与 tests/matches/<slug>.golden.txt 比较。CI 使用。
#
# 金标模式不需要原版 classes。重写版的运行时 classpath 由
#   gradle :desktop:writeMatchRuntimeClasspath
# 写到 desktop/build/match-runtime-classpath.txt；也可用 MATCH_CLASSPATH_FILE 指定。
# 金标目录可用 MATCH_GOLDEN_DIR 覆盖（自检用）。
set -uo pipefail

root=$(cd "$(dirname "$0")/.." && pwd)
cd "$root"
# shellcheck source=lib-classpath.sh
. scripts/lib-classpath.sh

cp_sep=';'
[ "$OS_KIND" = windows ] || cp_sep=':'

mode=""
case "${1:-}" in
  --golden|--record) mode=$1; shift ;;
esac

entries=tests/matches/maps.txt
fixture_dir=${MATCH_GOLDEN_DIR:-tests/matches}

if [ -z "$mode" ]; then
  map_path=${1:-"maps/skirmish/[p4]RWX Circle Control Test (4p).tmx"}
  ticks=${2:-600}
else
  [ -f "$entries" ] || {
    echo "run-match-differential: 找不到地图清单 $entries" >&2
    exit 2
  }
fi

orig=""
if [ "$mode" != "--golden" ]; then
  orig=${ORIG_CLASSES:-}
  if [ -z "$orig" ] && [ -f /tmp/rwx-orig-dir.txt ]; then
    orig="$(cat /tmp/rwx-orig-dir.txt)/core/build/classes/java/main"
  fi
fi
new=${NEW_CLASSES:-core/build/classes/java/main}
new_kotlin=${NEW_KOTLIN_CLASSES:-core/build/classes/kotlin/main}
orig_kotlin=""
[ -n "${orig:-}" ] && orig_kotlin=${orig%/java/main}/kotlin/main

if [ "$mode" != "--golden" ]; then
  [ -n "$orig" ] && [ -d "$orig" ] || {
    echo "run-match-differential: 找不到原版 classes，请设置 ORIG_CLASSES" >&2
    exit 2
  }
  [ -d "$orig_kotlin" ] || {
    echo "run-match-differential: 找不到原版 Kotlin classes: $orig_kotlin" >&2
    exit 2
  }
fi
[ -d "$new" ] || {
  echo "run-match-differential: 找不到重写版 classes: $new" >&2
  exit 2
}
[ -d "$new_kotlin" ] || {
  echo "run-match-differential: 找不到重写版 Kotlin classes: $new_kotlin" >&2
  exit 2
}

runtime_cp_file=${MATCH_CLASSPATH_FILE:-desktop/build/match-runtime-classpath.txt}
runtime_cp=""
if [ -f "$runtime_cp_file" ]; then
  runtime_cp=$(tr -d '\r' < "$runtime_cp_file")
fi
jar=$(ls desktop/build/compose/jars/*.jar 2>/dev/null | head -1)

if [ -z "$runtime_cp" ]; then
  if [ "$mode" = "--golden" ]; then
    echo "run-match-differential: 金标模式需要运行时 classpath。" >&2
    echo "请先运行 gradle :desktop:writeMatchRuntimeClasspath" >&2
    exit 2
  fi
  [ -n "$jar" ] && [ -f "$jar" ] || {
    echo "run-match-differential: 找不到 desktop fat jar，请先构建 desktop" >&2
    exit 2
  }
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

new=$(abs_dir "$new")
new_kotlin=$(abs_dir "$new_kotlin")
new=$(win_path "$new")
new_kotlin=$(win_path "$new_kotlin")
if [ "$mode" != "--golden" ]; then
  orig=$(abs_dir "$orig")
  orig_kotlin=$(abs_dir "$orig_kotlin")
  orig=$(win_path "$orig")
  orig_kotlin=$(win_path "$orig_kotlin")
fi

out=cache/match-diff
rm -rf "$out"
mkdir -p "$out"

"$javac_bin" -d "$out" tests/MatchDiff.java || exit 2

# 重写版 classes 放最前，保证探测到的是重写版目录；随后是 Kotlin 产物与运行时依赖。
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

probe_class=com.corrodinggames.rts.gameFramework.GameEngine
assert_classpath_source "$new_cp" "$new" "$probe_class" "$java_bin" "$javac_bin" || {
  echo "run-match-differential: 重写版 classpath 预检失败" >&2
  exit 2
}
if [ "$mode" != "--golden" ]; then
  assert_classpath_source "$orig_cp" "$orig" "$probe_class" "$java_bin" "$javac_bin" || {
    echo "run-match-differential: 原版 classpath 预检失败" >&2
    exit 2
  }
fi
echo "[PASS] classpath 预检"

run_case() {
  local name=$1
  local classpath=$2
  local log=$3
  shift 3
  "$java_bin" -Djava.awt.headless=true -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 \
    -cp "$classpath" MatchDiff "$@" > "$log" 2>&1
  local code=$?
  if [ "$code" -ne 0 ] || ! grep -q 'MATCH_OK' "$log"; then
    echo "[FAIL] $name（退出码 $code，未看到 MATCH_OK）" >&2
    tail -30 "$log" >&2
    return 1
  fi
  echo "[PASS] $name"
  return 0
}

# 引擎启动日志来自并行资源扫描，只有状态行可以比较。
normalize() {
  tr -d '\r' < "$1" | grep -E '^(map=|orders=|seed=|tick=|MATCH_OK)'
}

if [ -n "$mode" ]; then
  status=0
  maps=0
  while IFS=$'\t' read -r slug entry_map entry_ticks; do
    case "$slug" in ''|'#'*) continue ;; esac
    maps=$((maps + 1))
    fixture="$fixture_dir/$slug.golden.txt"
    orig_log="/tmp/match-$slug-orig.log"
    new_log="/tmp/match-$slug-new.log"

    if [ "$mode" = "--golden" ]; then
      if [ ! -s "$fixture" ]; then
        echo "[FAIL] $slug：缺少金标 $fixture" >&2
        status=1
        continue
      fi
      run_case "$slug 重写版" "$new_cp" "$new_log" "$entry_map" "$entry_ticks" || {
        status=1
        continue
      }
      if diff -u <(normalize "$fixture") <(normalize "$new_log") > "/tmp/match-$slug.diff"; then
        echo "[PASS] $slug 金标一致（$entry_ticks tick）"
      else
        echo "[FAIL] $slug 与金标轨迹有差异" >&2
        head -40 "/tmp/match-$slug.diff" >&2
        status=1
      fi
      continue
    fi

    # --record：先证明原版和重写版一致，再记录原版轨迹。
    run_case "$slug 重写版" "$new_cp" "$new_log" "$entry_map" "$entry_ticks" || {
      status=1
      continue
    }
    run_case "$slug 原版" "$orig_cp" "$orig_log" "$entry_map" "$entry_ticks" || {
      status=1
      continue
    }
    if diff -u <(normalize "$orig_log") <(normalize "$new_log") > "/tmp/match-$slug.diff"; then
      normalize "$orig_log" > "$fixture"
      echo "[PASS] $slug 已记录金标（$entry_ticks tick）"
    else
      echo "[FAIL] $slug 原版与重写版有差异，未记录金标" >&2
      head -40 "/tmp/match-$slug.diff" >&2
      status=1
    fi
  done < "$entries"

  if [ "$maps" -eq 0 ]; then
    echo "run-match-differential: 地图清单为空: $entries" >&2
    exit 2
  fi
  echo
  if [ "$status" -eq 0 ]; then
    echo "match-golden: $maps 张地图全部通过"
  else
    echo "match-golden: 有地图未通过" >&2
  fi
  exit "$status"
fi

status=0
run_case "重写版整局" "$new_cp" /tmp/match-new.log "$map_path" "$ticks" || status=1
run_case "原版整局" "$orig_cp" /tmp/match-orig.log "$map_path" "$ticks" || status=1

if [ "$status" -eq 0 ]; then
  if diff -u <(normalize /tmp/match-orig.log) <(normalize /tmp/match-new.log) > /tmp/match-diff.log; then
    echo "[PASS] 整局状态哈希一致（$ticks tick）"
  else
    echo "[FAIL] 整局状态哈希有差异" >&2
    head -80 /tmp/match-diff.log >&2
    status=1
  fi
fi

exit "$status"
