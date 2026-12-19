#!/usr/bin/env bash
# gates-all.sh —— 重写项目门禁的统一入口
#
# 把零散的 check.sh / bytecode-baseline / verify-api / self-test /
# save-corpus / match-differential 收敛为一个命令，统一环境变量处理，
# 避免漏跑。各子脚本的行为不变，这里只负责编排。
#
# 用法:
#   scripts/gates-all.sh              # full：全套（含原版对照、整局差分、存档语料）
#   scripts/gates-all.sh quick        # quick：跳过耗时的原版对照/金标，适合开发迭代
#   scripts/gates-all.sh push         # push：pre-push 钩子用（quick + 文档最新检查）
#   scripts/gates-all.sh --help
#
# 环境变量:
#   JAVA_HOME       JDK 路径；未设置时自动探测
#   GRADLE          Gradle 可执行文件；默认 /d/gradle/bin/gradle
#   GATES_VERBOSE=1 打印每个阶段的耗时
set -uo pipefail

root=$(cd "$(dirname "$0")/.." && pwd)
cd "$root"

if [ -z "${JAVA_HOME:-}" ] && [ -d "$HOME/.gradle/jdks/jdk-25.0.5.1+2" ]; then
  JAVA_HOME="$HOME/.gradle/jdks/jdk-25.0.5.1+2"
fi
export JAVA_HOME

mode=${1:-full}
case "$mode" in
  full|quick|push) ;;
  -h|--help) sed -n '1,20p' "$0"; exit 0 ;;
  *) echo "未知模式: $mode（可用 full/quick/push）" >&2; exit 2 ;;
esac

failures=0
step() {
  local name=$1
  shift
  echo
  echo "===== [gates-all:$mode] $name ====="
  local start=${SECONDS:-0}
  if "$@"; then
    echo "[PASS] $name"
  else
    echo "[FAIL] $name" >&2
    failures=$((failures + 1))
  fi
  if [ "${GATES_VERBOSE:-0}" = "1" ]; then
    echo "  耗时 $(( ${SECONDS:-0} - start ))s"
  fi
}

echo "gates-all 模式=$mode  根=$root"

# 1) 字节码基线（独立于 check.sh，需单独跑）
step "字节码基线（282 类）" python3 scripts/bytecode-baseline.py --check

# 2) 文档最新检查（push 模式强制；full 也检查）
if [ "$mode" != "quick" ]; then
  step "语义化 API 对照文档最新" python3 scripts/gen-api-map.py --check
fi

# 3) check.sh —— 用环境变量开关控制范围，不复制其内部步骤
#    env -i 的精简环境由各子脚本自己处理；这里用干净环境避免宿主污染。
# env -i 下 TMPDIR 需显式给，否则 verify-api-rewritten 的临时文件落点不定
base_env=(PATH="$PATH" HOME="$HOME" JAVA_HOME="$JAVA_HOME" TMPDIR="$root/cache/tmp")
if [ -n "${GRADLE:-}" ]; then
  base_env+=(GRADLE="$GRADLE")
fi
mkdir -p "$root/cache/tmp"

if [ "$mode" = "full" ]; then
  step "check.sh 全套" env -i "${base_env[@]}" \
    MATCH=1 SAVE_CORPUS=1 CONFIG=1 HEADLESS=1 \
    MATCH_GOLDEN=1 CONFIG_FUZZ=1 NETWORK_CODEC=1 RENDER_COMMAND=1 RENDER_FRAME=1 \
    AI_DECISIONS=1 UI_RENDER=1 \
    bash scripts/check.sh
else
  # quick/push：基础门禁 + 差分冒烟，跳过原版对照、金标、整局、存档语料。
  # SKIP_REFERENCE=1 跳过对照源 SHA 校验（需要 /tmp/rwx-orig-dir.txt）；
  # 保留编译，确保改动真的能构建。
  step "check.sh 快速" env -i "${base_env[@]}" \
    SKIP_REFERENCE=1 \
    bash scripts/check.sh
fi

echo
if [ "$failures" -eq 0 ]; then
  echo "gates-all: 全部通过（模式 $mode）"
  exit 0
fi
echo "gates-all: 失败 $failures 项（模式 $mode）" >&2
exit 1
