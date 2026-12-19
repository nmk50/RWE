#!/usr/bin/env bash
# run-network-codec.sh —— 网络编解码差分门禁（N0.1 / N0.4）
#
# 用 tests/NetworkCodecDiff.java 在隔离的类加载器中分别加载两份 classes，
# 对同一组编解码操作记录轨迹并逐行比较：
#   - GameOutputStream / GameInputStream 原语与流块
#   - GameRoomSettings 写读往返与历史版本分支
#   - 聊天包 140 / 141、分片包 175 / 176 的字节布局
#   - NetworkEngine 静态纯函数（n / formatChatMessage / sanitizeText）
#   - P2P 信令与 JSON 编解码纯函数
#
# 用法:
#   scripts/run-network-codec.sh            原版与重写版比较
#   scripts/run-network-codec.sh --record   重写版记录金标 tests/network-codec.golden.txt
#   scripts/run-network-codec.sh --golden   只跑重写版，与金标比较（CI 使用）
#
# 金标模式不需要原版 classes。默认原版目录从 /tmp/rwx-orig-dir.txt 读取。
# 运行时依赖（Kotlin stdlib、kotlinx.serialization 等）来自
#   gradle :desktop:writeMatchRuntimeClasspath
# 写出的 desktop/build/match-runtime-classpath.txt；也可用 MATCH_CLASSPATH_FILE 指定。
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
    echo "用法: scripts/run-network-codec.sh [--record|--golden]" >&2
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
    echo "run-network-codec: 找不到原版 classes，请设置 ORIG_CLASSES" >&2
    exit 2
  }
  orig_kotlin=${orig%/java/main}/kotlin/main
  [ -d "$orig_kotlin" ] || {
    echo "run-network-codec: 找不到原版 Kotlin classes: $orig_kotlin" >&2
    exit 2
  }
fi

new=${NEW_CLASSES:-core/build/classes/java/main}
new_kotlin=${NEW_KOTLIN_CLASSES:-core/build/classes/kotlin/main}
[ -d "$new" ] || {
  echo "run-network-codec: 找不到重写版 classes: $new" >&2
  exit 2
}
[ -d "$new_kotlin" ] || {
  echo "run-network-codec: 找不到重写版 Kotlin classes: $new_kotlin" >&2
  exit 2
}

runtime_cp_file=${MATCH_CLASSPATH_FILE:-desktop/build/match-runtime-classpath.txt}
runtime_cp=""
if [ -f "$runtime_cp_file" ]; then
  runtime_cp=$(tr -d '\r' < "$runtime_cp_file")
fi
[ -n "$runtime_cp" ] || {
  echo "run-network-codec: 缺少运行时 classpath。" >&2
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

new_run=$(win_path "$(abs_dir "$new")")
new_kotlin_run=$(win_path "$(abs_dir "$new_kotlin")")
orig_run=""
orig_kotlin_run=""
if [ "$mode" != "--golden" ]; then
  orig_run=$(win_path "$(abs_dir "$orig")")
  orig_kotlin_run=$(win_path "$(abs_dir "$orig_kotlin")")
  if [ "$(norm_dir "$orig_run")" = "$(norm_dir "$new_run")" ]; then
    echo "run-network-codec: 原版和重写版指向同一目录，拒绝自比自: $new_run" >&2
    exit 2
  fi
fi

out=cache/network-codec
rm -rf "$out"
mkdir -p "$out"

"$javac_bin" -d "$out" tests/NetworkCodecDiff.java || exit 2

export NETWORK_RUNTIME_CLASSPATH="$runtime_cp"
if [ "$mode" = "--golden" ] || [ "$mode" = "--record" ]; then
  echo "网络编解码：重写=$new（金标模式 $mode）"
  "$java_bin" -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 \
    -cp "$out" NetworkCodecDiff "$mode" "$new_run" "$new_kotlin_run"
else
  echo "网络编解码：原版=$orig"
  echo "网络编解码：重写=$new"
  "$java_bin" -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 \
    -cp "$out" NetworkCodecDiff "$orig_run" "$orig_kotlin_run" "$new_run" "$new_kotlin_run"
fi
exit $?
