#!/usr/bin/env bash
# run-render-diff.sh —— 渲染层差分门禁（R0.1 / R0.2 / R0.3）
#
# 用 tests/RenderDiff.java 在隔离的类加载器中分别加载两份 core classes，
# 对同一组渲染操作记录轨迹并逐行比较：
#   - R0.1 假 GameFontMetricsProvider 下的 Paint 测量与断行
#   - R0.2 动态代理记录的 GraphicsEngine draw call 顺序 / 参数 / 状态栈 / 裁剪 / 文本 / 纹理
#   - R0.3 Skia 软件光栅输出的像素 SHA-256
#
# Skia 与 Kotlin 运行时放在父加载器（系统类路径），core classes 只出现在
# 各版本的子加载器里，避免原生库被重复加载。
#
# 用法:
#   scripts/run-render-diff.sh            原版与重写版比较
#   scripts/run-render-diff.sh --record   重写版记录金标
#                                         tests/render-command.golden.txt / tests/render-frame.golden.txt
#   scripts/run-render-diff.sh --golden   只跑重写版，与金标比较（CI 使用）
#
# 金标模式不需要原版 classes，只比较与运行环境无关的行；依赖系统字体的测量值
# 与文本像素只在版本间比较。默认原版目录从 /tmp/rwx-orig-dir.txt 读取。
# 运行时依赖来自 gradle :desktop:writeMatchRuntimeClasspath 写出的
# desktop/build/match-runtime-classpath.txt；可用 MATCH_CLASSPATH_FILE 指定。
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
    echo "用法: scripts/run-render-diff.sh [--record|--golden]" >&2
    exit 2
    ;;
esac

orig=""
if [ "$mode" != "--golden" ]; then
  orig=${ORIG_CLASSES:-}
  if [ -z "$orig" ] && [ -f /tmp/rwx-orig-dir.txt ]; then
    orig="$(cat /tmp/rwx-orig-dir.txt)/core/build/classes/java/main"
  fi
  [ -n "$orig" ] && [ -d "$orig" ] || {
    echo "run-render-diff: 找不到原版 classes，请设置 ORIG_CLASSES" >&2
    exit 2
  }
  orig_kotlin=${orig%/java/main}/kotlin/main
  [ -d "$orig_kotlin" ] || {
    echo "run-render-diff: 找不到原版 Kotlin classes: $orig_kotlin" >&2
    exit 2
  }
fi

new=${NEW_CLASSES:-core/build/classes/java/main}
new_kotlin=${NEW_KOTLIN_CLASSES:-core/build/classes/kotlin/main}
[ -d "$new" ] || {
  echo "run-render-diff: 找不到重写版 classes: $new" >&2
  exit 2
}
[ -d "$new_kotlin" ] || {
  echo "run-render-diff: 找不到重写版 Kotlin classes: $new_kotlin" >&2
  exit 2
}

runtime_cp_file=${MATCH_CLASSPATH_FILE:-desktop/build/match-runtime-classpath.txt}
[ -f "$runtime_cp_file" ] || {
  echo "run-render-diff: 缺少运行时 classpath。" >&2
  echo "请先运行 gradle :desktop:writeMatchRuntimeClasspath" >&2
  exit 2
}

# 去掉 core 工程自身的 jar：core 类必须来自各版本的子加载器，否则两个版本
# 会同时加载同一份实现，差分失去意义。
parent_cp=""
IFS=':' read -r -a runtime_entries <<< "$(tr -d '\r' < "$runtime_cp_file")"
for entry in "${runtime_entries[@]}"; do
  [ -n "$entry" ] || continue
  base=${entry##*/}
  case "$base" in
    core-[0-9]*) continue ;;
  esac
  [ -e "$entry" ] || continue
  if [ -z "$parent_cp" ]; then
    parent_cp=$entry
  else
    parent_cp="$parent_cp:$entry"
  fi
done
[ -n "$parent_cp" ] || {
  echo "run-render-diff: 运行时 classpath 过滤后为空" >&2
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

new_run=$(win_path "$(abs_dir "$new")")
new_kotlin_run=$(win_path "$(abs_dir "$new_kotlin")")
orig_run=""
orig_kotlin_run=""
if [ "$mode" != "--golden" ]; then
  orig_run=$(win_path "$(abs_dir "$orig")")
  orig_kotlin_run=$(win_path "$(abs_dir "$orig_kotlin")")
  if [ "$(norm_dir "$orig_run")" = "$(norm_dir "$new_run")" ]; then
    echo "run-render-diff: 原版和重写版指向同一目录，拒绝自比自: $new_run" >&2
    exit 2
  fi
fi

out=cache/render-diff
rm -rf "$out"
mkdir -p "$out"

"$javac_bin" -d "$out" tests/RenderDiff.java || exit 2

# 父加载器只带第三方依赖：core 类由子加载器提供。
run_cp="$out:$parent_cp"
if [ "$mode" = "--golden" ] || [ "$mode" = "--record" ]; then
  echo "渲染差分：重写=$new（金标模式 $mode）"
  "$java_bin" -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 \
    -cp "$run_cp" RenderDiff "$mode" "$new_run" "$new_kotlin_run"
else
  echo "渲染差分：原版=$orig"
  echo "渲染差分：重写=$new"
  "$java_bin" -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 \
    -cp "$run_cp" RenderDiff "$orig_run" "$orig_kotlin_run" "$new_run" "$new_kotlin_run"
fi
exit $?
