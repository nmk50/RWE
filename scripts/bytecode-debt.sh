#!/usr/bin/env bash
# bytecode-debt.sh —— 生成字节码债务报告
#
# 先对全部已重写文件跑 NONAMES 门禁，再用分类器把 DIFF 方法分成
# operand-only / near / structural，输出 docs/bytecode-debt.md 和 .tsv。
set -uo pipefail

root=$(cd "$(dirname "$0")/.." && pwd)
cd "$root"

orig=${ORIG_CLASSES:-}
if [ -z "$orig" ] && [ -f /tmp/rwx-orig-dir.txt ]; then
  orig="$(cat /tmp/rwx-orig-dir.txt)/core/build/classes/java/main"
fi
new=${NEW_CLASSES:-core/build/classes/java/main}
python_bin=${PYTHON:-python}

[ -n "$orig" ] && [ -d "$orig" ] || {
  echo "bytecode-debt: 找不到原版 classes，请设置 ORIG_CLASSES" >&2
  exit 2
}
[ -d "$new" ] || {
  echo "bytecode-debt: 找不到重写版 classes: $new" >&2
  exit 2
}

if [ -z "${JAVA_HOME:-}" ] && [ -d "$HOME/.gradle/jdks/jdk-25.0.5.1+2" ]; then
  JAVA_HOME="$HOME/.gradle/jdks/jdk-25.0.5.1+2"
fi
export JAVA_HOME

# 全量门禁会因历史 DIFF 返回 1；这里只把它当作报告输入。
# 用仓库内相对路径，避免 Git Bash 的 /tmp 与 Windows Python 的临时目录不一致。
gate_log=cache/bytecode-gate.log
mkdir -p cache
bash scripts/verify-bytecode-rewritten.sh --all > "$gate_log" 2>&1 || true

"$python_bin" scripts/classify-bytecode-diffs.py --gate-log "$gate_log" "$orig" "$new"
