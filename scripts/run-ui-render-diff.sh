#!/usr/bin/env bash
# run-ui-render-diff.sh —— UI 层渲染门禁（HUD / 菜单控件）
#
# 与 run-render-diff.sh 的区别：RenderDiff 覆盖 GraphicsEngine 原语 draw call，
# 本脚本用 tests/UiRenderDiff.java 起一个真实无头会话，选中单位后直接调用
# GameLogic.drawUI / GameUI.handleTouchGestures / GameUI 的按钮与标题栏绘制 /
# GameInterfaceRenderer.drawUnitCommands / drawPauseOverlay，把 UI 路径的
# draw call 序列、关键参数与软件光栅像素写成金标。
#
# 文本度量使用假 GameFontMetricsProvider，布局不依赖宿主字体；含文字的像素
# 只打印、不写入金标（与 RenderDiff 的 text frame 约定一致）。
#
# 用法:
#   scripts/run-ui-render-diff.sh --record   记录金标
#                                            tests/ui/ui-command.golden.txt
#                                            tests/ui/ui-frame.golden.txt
#   scripts/run-ui-render-diff.sh --golden   与金标比较（CI 使用）
#
# 环境变量:
#   MATCH_CLASSPATH_FILE  运行时 classpath 文件（默认 desktop/build/match-runtime-classpath.txt）
#   NEW_CLASSES / NEW_KOTLIN_CLASSES  重写版 classes
set -uo pipefail

root=$(cd "$(dirname "$0")/.." && pwd)
cd "$root"
# shellcheck source=lib-classpath.sh
. scripts/lib-classpath.sh

mode=""
case "${1:-}" in
  --golden|--record) mode=$1 ;;
  "")
    echo "用法: scripts/run-ui-render-diff.sh [--record|--golden]" >&2
    exit 2
    ;;
  *)
    echo "用法: scripts/run-ui-render-diff.sh [--record|--golden]" >&2
    exit 2
    ;;
esac

new=${NEW_CLASSES:-core/build/classes/java/main}
new_kotlin=${NEW_KOTLIN_CLASSES:-core/build/classes/kotlin/main}
[ -d "$new" ] || {
  echo "run-ui-render-diff: 找不到重写版 classes: $new" >&2
  exit 2
}
[ -d "$new_kotlin" ] || {
  echo "run-ui-render-diff: 找不到重写版 Kotlin classes: $new_kotlin" >&2
  exit 2
}

runtime_cp_file=${MATCH_CLASSPATH_FILE:-desktop/build/match-runtime-classpath.txt}
[ -f "$runtime_cp_file" ] || {
  echo "run-ui-render-diff: 缺少运行时 classpath。" >&2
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

out=cache/ui-render-diff
rm -rf "$out"
mkdir -p "$out"

"$javac_bin" -encoding UTF-8 -d "$out" tests/UiRenderDiff.java || exit 2

new_run=$(win_path "$(abs_dir "$new")")
new_kotlin_run=$(win_path "$(abs_dir "$new_kotlin")")
runtime_cp=$(tr -d '\r' < "$runtime_cp_file")
run_cp="$out:$new_run:$new_kotlin_run:$runtime_cp"

echo "ui-render-diff: mode=$mode 重写=$new"
"$java_bin" -XX:+UnlockExperimentalVMOptions -XX:hashCode=2 \
  --add-opens java.base/java.lang=ALL-UNNAMED \
  --add-opens jdk.unsupported/sun.misc=ALL-UNNAMED \
  -Djava.awt.headless=true -Duser.language=en -Duser.country=US \
  -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 \
  -cp "$run_cp" UiRenderDiff "$mode" "$new_run" "$new_kotlin_run" "$runtime_cp_file"
exit $?
