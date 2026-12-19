#!/usr/bin/env bash
# check.sh —— 重写项目的统一检查入口
#
# 依次执行：
#   1. 对照源完整性校验
#   2. :core:compileJava + :core:testClasses + :desktop:compileKotlin（含 Kotlin 调用点与测试类）
#   3. 语义化 API 门禁（SEMANTIC=1）+ 已批准删除 allowlist 审计
#   4. 自动字节码门禁（NONAMES + ALLOW_RENAMES）
#   5. 原版/重写版差分冒烟
#   6. 网络层裸回环冒烟（N0.2 可行性/ N0.3 net.rudp）
#   7. 网络编解码金标（NETWORK_CODEC=1 时）
#   8. 渲染 draw call 差分 / 像素金标（RENDER_COMMAND=1 / RENDER_FRAME=1 时）
#   9. 整局差分（MATCH=1 时）
#
# 环境变量:
#   JAVA_HOME        JDK 路径；未设置时尝试 ~/.gradle/jdks/jdk-25.0.5.1+2
#   GRADLE           Gradle 可执行文件；默认 /d/gradle/bin/gradle
#   ORIG_CLASSES     原版 classes 目录；默认从 /tmp/rwx-orig-dir.txt 推导
#   SKIP_REFERENCE=1 跳过对照源校验
#   SKIP_COMPILE=1   跳过编译
#   HEADLESS=1       额外运行无头运行时差分（需要 desktop fat jar）
#   CONFIG=1         额外运行全量配置解析差分（需要原版 classes 与 desktop fat jar）
#   MATCH=1          额外运行整局差分（需要原版 classes 与 desktop fat jar）
#   MATCH_MAP        整局差分地图；默认 mission_1
#   MATCH_TICKS      整局差分 tick 数；默认 2400
#   MATCH_GOLDEN=1   额外运行多地图金标轨迹（只需重写版，CI 使用）
#   CONFIG_FUZZ=1    额外运行配置解析模糊测试（只需重写版，CI 使用）
#   SAVE_CORPUS=1    额外运行存档兼容性语料库（只需重写版，CI 使用）
#   NETWORK_CODEC=1  额外运行网络编解码金标门禁（需要运行时 classpath）
#   RENDER_COMMAND=1 额外运行渲染 draw call 差分（需要原版 classes 与运行时 classpath）
#   RENDER_FRAME=1   额外运行渲染像素金标（只需重写版与运行时 classpath）
#   AI_DECISIONS=1   额外运行 AI 决策差分金标（只需重写版与运行时 classpath，CI 使用）
#   UI_RENDER=1      额外运行 UI（HUD/菜单）渲染金标（只需重写版与运行时 classpath，CI 使用）
set -uo pipefail

root=$(cd "$(dirname "$0")/.." && pwd)
cd "$root"

if [ -z "${JAVA_HOME:-}" ] && [ -d "$HOME/.gradle/jdks/jdk-25.0.5.1+2" ]; then
  JAVA_HOME="$HOME/.gradle/jdks/jdk-25.0.5.1+2"
fi
export JAVA_HOME

gradle_bin=${GRADLE:-/d/gradle/bin/gradle}
if [ ! -x "$gradle_bin" ]; then
  gradle_bin=gradle
fi

status=0
run_step() {
  local name=$1
  shift
  echo
  echo "===== $name ====="
  if "$@"; then
    echo "[PASS] $name"
  else
    echo "[FAIL] $name"
    status=1
  fi
}

if [ "${SKIP_REFERENCE:-0}" != "1" ]; then
  run_step "对照源完整性" bash scripts/reference-sha256.sh
fi

if [ "${SKIP_COMPILE:-0}" != "1" ]; then
  run_step "编译 :core:compileJava :core:testClasses :desktop:compileKotlin" \
    "$gradle_bin" --no-daemon --console=plain \
    -Pkotlin.compiler.execution.strategy=in-process :core:compileJava :core:testClasses :desktop:compileKotlin
fi

run_step "语义化 API 门禁" env SEMANTIC=1 bash scripts/verify-api-rewritten.sh
run_step "API 删除 allowlist 审计" bash scripts/verify-api.sh --removals
run_step "自动字节码门禁" bash scripts/verify-bytecode-rewritten.sh
run_step "门禁回归快照" python3 scripts/gate-regression.py
run_step "门禁自检" bash scripts/self-test-gates.sh
run_step "原版/重写版差分冒烟" bash scripts/run-differential-smoke.sh
run_step "网络层裸回环冒烟" bash scripts/run-network-loopback.sh
if [ "${NETWORK_CODEC:-0}" = "1" ]; then
  if [ ! -f desktop/build/match-runtime-classpath.txt ]; then
    run_step "生成整局运行时 classpath" \
      "$gradle_bin" --no-daemon --console=plain \
      -Pkotlin.compiler.execution.strategy=in-process :desktop:writeMatchRuntimeClasspath
  fi
  run_step "网络编解码金标" bash scripts/run-network-codec.sh --golden
fi
if [ "${RENDER_COMMAND:-0}" = "1" ] || [ "${RENDER_FRAME:-0}" = "1" ]; then
  if [ ! -f desktop/build/match-runtime-classpath.txt ]; then
    run_step "生成整局运行时 classpath" \
      "$gradle_bin" --no-daemon --console=plain \
      -Pkotlin.compiler.execution.strategy=in-process :desktop:writeMatchRuntimeClasspath
  fi
fi
if [ "${RENDER_COMMAND:-0}" = "1" ]; then
  run_step "渲染 draw call 差分" bash scripts/run-render-diff.sh
fi
if [ "${RENDER_FRAME:-0}" = "1" ]; then
  run_step "渲染像素金标" bash scripts/run-render-diff.sh --golden
fi
if [ "${AI_DECISIONS:-0}" = "1" ] || [ "${UI_RENDER:-0}" = "1" ]; then
  if [ ! -f desktop/build/match-runtime-classpath.txt ]; then
    run_step "生成整局运行时 classpath" \
      "$gradle_bin" --no-daemon --console=plain \
      -Pkotlin.compiler.execution.strategy=in-process :desktop:writeMatchRuntimeClasspath
  fi
fi
if [ "${AI_DECISIONS:-0}" = "1" ]; then
  run_step "AI 决策差分" bash scripts/run-ai-diff.sh --golden
fi
if [ "${UI_RENDER:-0}" = "1" ]; then
  run_step "UI 渲染金标" bash scripts/run-ui-render-diff.sh --golden
fi
if [ "${HEADLESS:-0}" = "1" ]; then
  run_step "无头运行时差分" bash scripts/run-headless-differential.sh
fi
if [ "${CONFIG:-0}" = "1" ]; then
  run_step "全量配置解析差分" bash scripts/run-config-differential.sh
fi
if [ "${MATCH:-0}" = "1" ]; then
  match_map=${MATCH_MAP:-"maps/normal/l010;[demo]mission_1__-__Dividing_River.tmx"}
  match_ticks=${MATCH_TICKS:-2400}
  run_step "整局差分（$match_ticks tick）" \
    bash scripts/run-match-differential.sh "$match_map" "$match_ticks"
fi
if [ "${MATCH_GOLDEN:-0}" = "1" ]; then
  if [ ! -f desktop/build/match-runtime-classpath.txt ]; then
    run_step "生成整局运行时 classpath" \
      "$gradle_bin" --no-daemon --console=plain \
      -Pkotlin.compiler.execution.strategy=in-process :desktop:writeMatchRuntimeClasspath
  fi
  run_step "多地图金标轨迹" bash scripts/run-match-differential.sh --golden
fi
if [ "${CONFIG_FUZZ:-0}" = "1" ]; then
  if [ ! -f desktop/build/match-runtime-classpath.txt ]; then
    run_step "生成整局运行时 classpath" \
      "$gradle_bin" --no-daemon --console=plain \
      -Pkotlin.compiler.execution.strategy=in-process :desktop:writeMatchRuntimeClasspath
  fi
  run_step "配置解析模糊测试" bash scripts/run-config-fuzz.sh --golden
fi
if [ "${SAVE_CORPUS:-0}" = "1" ]; then
  if [ ! -f desktop/build/match-runtime-classpath.txt ]; then
    run_step "生成整局运行时 classpath" \
      "$gradle_bin" --no-daemon --console=plain \
      -Pkotlin.compiler.execution.strategy=in-process :desktop:writeMatchRuntimeClasspath
  fi
  run_step "存档兼容性语料库" bash scripts/run-save-corpus.sh --golden
fi

echo
if [ "$status" -eq 0 ]; then
  echo "check: 全部通过"
else
  echo "check: 有检查失败"
fi
exit "$status"
