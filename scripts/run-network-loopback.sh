#!/usr/bin/env bash
# run-network-loopback.sh —— 网络层裸回环冒烟（N0.2 + N0.3）
#
# N0.3：直接用 net.rudp 的 ReliableServerSocket / ReliableSocket 在 127.0.0.1 上
#        建连、双向收发（不经过 NetworkEngine，也不作为重构对象）。
# N0.2：NetworkEngine loopback 冒烟可行性探针。当前结论是不可行：
#        NetworkEngine 的字段初始化就调用 GameEngine.getInstance().getVersionCode()，
#        无头引导拿不到 GameEngine 实例。脚本会打印结论并跳过，N3+ 引导就绪后应改为硬门禁。
#
# 用法: scripts/run-network-loopback.sh
set -uo pipefail

root=$(cd "$(dirname "$0")/.." && pwd)
cd "$root"

new=${NEW_CLASSES:-core/build/classes/java/main}
new_kotlin=${NEW_KOTLIN_CLASSES:-core/build/classes/kotlin/main}
[ -d "$new" ] || {
  echo "run-network-loopback: 找不到重写版 classes: $new" >&2
  exit 2
}

# N0.2 的探针要看到真实的构造失败（而不是缺类），因此带上 Kotlin 产物与运行时依赖。
runtime_cp_file=${MATCH_CLASSPATH_FILE:-desktop/build/match-runtime-classpath.txt}
runtime_cp=""
if [ -f "$runtime_cp_file" ]; then
  runtime_cp=$(tr -d '\r' < "$runtime_cp_file")
fi
kotlin_arg=""
[ -d "$new_kotlin" ] && kotlin_arg="$new_kotlin"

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

out=cache/network-loopback
rm -rf "$out"
mkdir -p "$out"

"$javac_bin" -d "$out" tests/NetworkLoopback.java || exit 2

echo "网络回环：重写=$new"
export NETWORK_RUNTIME_CLASSPATH="$runtime_cp"
"$java_bin" -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 \
  -cp "$out" NetworkLoopback loopback "$new" ${kotlin_arg:+"$kotlin_arg"}
status=$?
[ "$status" -eq 0 ] || exit "$status"

"$java_bin" -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 \
  -cp "$out" NetworkLoopback engine "$new" ${kotlin_arg:+"$kotlin_arg"} || exit $?
echo "[SKIP] N0.2 NetworkEngine loopback：需要 GameEngine 引导（N3+ 再补硬门禁）"
exit 0
