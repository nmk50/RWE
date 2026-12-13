#!/usr/bin/env bash
# run-differential-smoke.sh —— 原版 / 重写版差分冒烟测试
#
# 用 tests/DifferentialSmoke.java 在隔离的类加载器中分别加载两份 classes，
# 运行同一组纯逻辑场景并比较结果轨迹。
#
# 用法:
#   ORIG_CLASSES=/path/to/orig/classes NEW_CLASSES=/path/to/new/classes \
#     scripts/run-differential-smoke.sh
#   scripts/run-differential-smoke.sh --golden   # 只跑重写版，与金标轨迹比对（CI 使用）
#   scripts/run-differential-smoke.sh --record   # 只跑重写版，重新记录金标轨迹
#
# 默认原版目录从 /tmp/rwx-orig-dir.txt 读取（该文件记录临时编译目录）。
# --golden / --record 不需要原版 classes。
set -uo pipefail

root=$(cd "$(dirname "$0")/.." && pwd)
cd "$root"
# shellcheck source=lib-classpath.sh
. scripts/lib-classpath.sh

mode=""
case "${1:-}" in
  --golden|--record) mode=$1 ;;
esac

orig=${ORIG_CLASSES:-}
if [ -z "$orig" ] && [ -f /tmp/rwx-orig-dir.txt ]; then
  orig="$(cat /tmp/rwx-orig-dir.txt)/core/build/classes/java/main"
fi
new=${NEW_CLASSES:-core/build/classes/java/main}

# Kotlin 编译产物（例如 io.github.rwx.geometry.PointF）与 Java classes 分目录存放。
orig_kotlin=${orig%/java/main}/kotlin/main
new_kotlin=${new%/java/main}/kotlin/main

# LogicString 的基类会触发较重的静态初始化，额外带上 Kotlin stdlib 与相邻模块。
kotlin_jar=$(find "$HOME/.gradle/caches/modules-2/files-2.1/org.jetbrains.kotlin/kotlin-stdlib" \
  -name 'kotlin-stdlib-*.jar' 2>/dev/null | sort | tail -1)
shared_extra=""
if [ -d slick2d-lwjgl3/build/classes/java/main ]; then
  shared_extra="$(win_path "$PWD/slick2d-lwjgl3/build/classes/java/main")"
fi
if [ -n "$kotlin_jar" ]; then
  if [ -n "$shared_extra" ]; then shared_extra="$shared_extra,$(win_path "$kotlin_jar")"; else shared_extra="$(win_path "$kotlin_jar")"; fi
fi

orig_extra=""
new_extra=""
[ -d "$orig_kotlin" ] && orig_extra="$(win_path "$orig_kotlin")"
[ -d "$new_kotlin" ] && new_extra="$(win_path "$new_kotlin")"
if [ -n "$shared_extra" ]; then
  orig_extra="${orig_extra:+$orig_extra,}$shared_extra"
  new_extra="${new_extra:+$new_extra,}$shared_extra"
fi
export ORIG_EXTRA_CLASSES="${ORIG_EXTRA_CLASSES:-$orig_extra}"
export NEW_EXTRA_CLASSES="${NEW_EXTRA_CLASSES:-$new_extra}"

if [ -z "$mode" ]; then
  [ -n "$orig" ] && [ -d "$orig" ] || {
    echo "run-differential-smoke: 找不到原版 classes，请设置 ORIG_CLASSES" >&2
    exit 2
  }
fi
[ -d "$new" ] || {
  echo "run-differential-smoke: 找不到重写版 classes: $new" >&2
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

out=cache/differential-smoke
rm -rf "$out"
mkdir -p "$out"

# 冒烟用独立类加载器按目录加载，不做 classpath 预检；改为确认两个目录不同，
# 且都含有入口类，避免两边指到同一个目录导致“自比自”。
new_run=$(abs_dir "$new")
marker=com/corrodinggames/rts/gameFramework/GameEngine.class
[ -f "$new_run/$marker" ] || {
  echo "差分冒烟: 重写版目录缺少 $marker: $new_run" >&2
  exit 2
}
if [ -n "$mode" ]; then
  echo "差分冒烟：重写=$new（金标模式 $mode）"
else
  orig_run=$(abs_dir "$orig")
  [ -f "$orig_run/$marker" ] || {
    echo "差分冒烟: 原版目录缺少 $marker: $orig_run" >&2
    exit 2
  }
  if [ "$(norm_dir "$orig_run")" = "$(norm_dir "$new_run")" ]; then
    echo "差分冒烟: 原版和重写版指向同一目录，拒绝自比自: $new_run" >&2
    exit 2
  fi
  echo "差分冒烟：原版=$orig"
  echo "差分冒烟：重写=$new"
fi
"$javac_bin" -d "$out" tests/DifferentialSmoke.java || exit 2
if [ -n "$mode" ]; then
  "$java_bin" -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 \
    -cp "$out" DifferentialSmoke "$mode" "$new_run"
else
  "$java_bin" -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 \
    -cp "$out" DifferentialSmoke "$orig_run" "$new_run"
fi
exit $?
