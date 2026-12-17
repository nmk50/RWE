#!/usr/bin/env bash
# self-test-gates.sh —— 门禁的负向测试
#
# 一个永远通过的门禁比没有门禁更危险。这里故意喂给门禁错误的数据，
# 确认它真的会失败；同时确认正确数据仍然通过。
set -uo pipefail

root=$(cd "$(dirname "$0")/.." && pwd)
cd "$root"
# shellcheck source=lib-classpath.sh
. scripts/lib-classpath.sh

if [ -z "${JAVA_HOME:-}" ] && [ -d "$HOME/.gradle/jdks/jdk-25.0.5.1+2" ]; then
  JAVA_HOME="$HOME/.gradle/jdks/jdk-25.0.5.1+2"
fi
if [ -n "${JAVA_HOME:-}" ] && [ -x "$JAVA_HOME/bin/java" ]; then
  java_bin="$JAVA_HOME/bin/java"
  javac_bin="$JAVA_HOME/bin/javac"
else
  java_bin=java
  javac_bin=javac
fi
# 子进程（bytecode-baseline.py）要靠 JAVA_HOME 定位 javap，不能只设置本地变量。
export JAVA_HOME

tmp=cache/self-test
rm -rf "$tmp"
mkdir -p "$tmp"

failures=0
pass() { echo "[PASS] $1"; }
fail() { echo "[FAIL] $1" >&2; failures=$((failures + 1)); }

# 运行命令并断言退出码等于期望值。
expect() {
  local name=$1 want=$2
  shift 2
  "$@" > "$tmp/out.log" 2>&1
  local got=$?
  if [ "$got" -eq "$want" ]; then
    pass "$name（退出码 $got）"
  else
    fail "$name（预期 $want，实际 $got）"
    sed -n '1,10p' "$tmp/out.log" >&2
  fi
}

echo "== 日志比较器"
printf 'tick=1 hash=aa\n' > "$tmp/a.log"
printf 'tick=1 hash=aa\n' > "$tmp/b.log"
expect "相同日志判为一致" 0 bash scripts/compare-logs.sh "$tmp/a.log" "$tmp/b.log"

printf 'tick=1 hash=ab\n' > "$tmp/b.log"
expect "一个字符不同就判为失败" 1 bash scripts/compare-logs.sh "$tmp/a.log" "$tmp/b.log"

printf 'noise\n' > "$tmp/b.log"
expect "行数不同就判为失败" 1 bash scripts/compare-logs.sh "$tmp/a.log" "$tmp/b.log"

printf 'tick=1 hash=aa\nnoise\n' > "$tmp/c.log"
expect "忽略规则生效时判为一致" 0 env DROP_REGEX='^noise$' bash scripts/compare-logs.sh "$tmp/a.log" "$tmp/c.log"

echo "== 配置比较器"
printf 'unit=c.name="alpha" c.maxHealth=1\n' > "$tmp/orig.txt"
printf 'unit=c.name="alpha" c.maxHealth=1\n' > "$tmp/new.txt"
expect "相同配置判为一致" 0 python3 scripts/compare-config-dump.py "$tmp/orig.txt" "$tmp/new.txt"

printf 'unit=c.name="alpha" c.maxHealth=2\n' > "$tmp/new.txt"
expect "一个字段不同就判为失败" 1 python3 scripts/compare-config-dump.py "$tmp/orig.txt" "$tmp/new.txt"

printf 'unit=c.name="beta" c.maxHealth=1\n' > "$tmp/new.txt"
expect "单位名不同就判为失败" 1 python3 scripts/compare-config-dump.py "$tmp/orig.txt" "$tmp/new.txt"

echo "== 字节码差分核心"
mkdir -p "$tmp/diff"
printf '@@CLASS A
CLASS A
MEMBER M m ()V :: public void m()
  x
@@CLASS B
CLASS B
MEMBER M m ()V :: public void m()
  x
' > "$tmp/diff/orig.norm"
printf '@@CLASS A
CLASS A
MEMBER M m ()V :: public void m()
  x
@@CLASS B
CLASS B
MEMBER M m ()V :: public void m()
  x
' > "$tmp/diff/new.norm"
printf 'A
B
' > "$tmp/diff/classes.txt"
expect "相同字节码判为一致" 0 python3 scripts/bytecode-diff-core.py "$tmp/diff/orig.norm" "$tmp/diff/new.norm" --classes "$tmp/diff/classes.txt"

printf '@@CLASS A
CLASS A
MEMBER M m ()V :: public void m()
  y
@@CLASS B
CLASS B
MEMBER M m ()V :: public void m()
  x
' > "$tmp/diff/new-body.norm"
expect "方法体不同就判为失败" 1 python3 scripts/bytecode-diff-core.py "$tmp/diff/orig.norm" "$tmp/diff/new-body.norm" --classes "$tmp/diff/classes.txt"

printf '@@CLASS A
CLASS A
MEMBER M m ()V :: public void m()
  x
' > "$tmp/diff/orig-missing.norm"
expect "原版缺请求的类就判为失败" 1 python3 scripts/bytecode-diff-core.py "$tmp/diff/orig-missing.norm" "$tmp/diff/new.norm" --classes "$tmp/diff/classes.txt"

printf '@@CLASS A
CLASS A
MEMBER M m ()V :: public void m()
  x
CLASS B
MEMBER M m ()V :: public void m()
  x
' > "$tmp/diff/orig-merged.norm"
expect "分段少一个类就判为失败" 1 python3 scripts/bytecode-diff-core.py "$tmp/diff/orig-merged.norm" "$tmp/diff/new.norm" --classes "$tmp/diff/classes.txt"

echo "== 基线归一化"
cat > "$tmp/baseline-norm.py" <<'NORM'
import hashlib
import importlib.util
import sys

spec = importlib.util.spec_from_file_location("bb", sys.argv[1])
bb = importlib.util.module_from_spec(spec)
spec.loader.exec_module(bb)

base = """class com.x.A {
  public void foo();
    descriptor: ()V
  Code:
       0: return
       1: invokevirtual #4 // Method com/x/B.baz:()V
       4: getfield #6 // Field com/x/B.fieldName:I
       7: invokedynamic #8,  0 // InvokeDynamic #0:run:()Ljava/lang/Runnable;
}
"""
renamed = (
    base.replace("foo();", "bar();")
    .replace("B.baz:", "B.qux:")
    .replace("B.fieldName:", "B.renamedField:")
    .replace("#0:run:", "#0:accept:")
)
body = base.replace("0: return", "0: athrow")


def digest(text):
    return hashlib.sha256(bb.normalize_text(text, "com.x.A").encode()).hexdigest()


if digest(base) != digest(renamed):
    print("改名改变了哈希")
    sys.exit(1)
if digest(base) == digest(body):
    print("方法体改动没有改变哈希")
    sys.exit(1)
NORM
expect "改名不改哈希、方法体改动改哈希" 0 python3 "$tmp/baseline-norm.py" scripts/bytecode-baseline.py

echo "== 字节码基线"
cp scripts/bytecode-baseline.txt "$tmp/baseline.txt"
python3 - "$tmp/baseline.txt" <<'PY'
import pathlib, sys
path = pathlib.Path(sys.argv[1])
lines = path.read_text(encoding="utf-8").splitlines()
for i, line in enumerate(lines):
    if not line.strip() or line.startswith("#"):
        continue
    parts = line.split("\t")
    if len(parts) >= 2:
        parts[-1] = "0000000000000000000000000000000000000000000000000000000000000000"
        lines[i] = "\t".join(parts)
        break
path.write_text("\n".join(lines) + "\n", encoding="utf-8")
PY
expect "基线哈希被改动就判为失败" 1 env BASELINE="$tmp/baseline.txt" python3 scripts/bytecode-baseline.py --check
expect "原始基线仍然通过" 0 python3 scripts/bytecode-baseline.py --check

echo "== classpath 预检"
new_dir=$(abs_dir core/build/classes/java/main)
kotlin_dir=$(abs_dir core/build/classes/kotlin/main)
expect "加载到预期目录时通过" 0 \
  bash -c ". scripts/lib-classpath.sh; assert_classpath_source '$(win_path "$new_dir")' '$new_dir' com.corrodinggames.rts.gameFramework.GameEngine '$java_bin' '$javac_bin'"
expect "目录不符时失败" 1 \
  bash -c ". scripts/lib-classpath.sh; assert_classpath_source '$(win_path "$new_dir")' '$kotlin_dir' com.corrodinggames.rts.gameFramework.GameEngine '$java_bin' '$javac_bin'"
expect "类路径不存在时失败" 1 \
  bash -c ". scripts/lib-classpath.sh; assert_classpath_source 'cache/does-not-exist' '$new_dir' com.corrodinggames.rts.gameFramework.GameEngine '$java_bin' '$javac_bin'"

echo "== rename-plan token 模式（复杂参数调用点替换）"
expect "token 模式四类参数 + 消歧 + 安全网" 0 python3 tests/test-rename-plan.py

echo "== gen-api-map 语义对照文档"
expect "API 对照文档生成器单测" 0 python3 tests/test-gen-api-map.py
expect "API 对照文档为最新" 0 python3 scripts/gen-api-map.py --check

echo "== naming-lint 命名一致性"
expect "命名 lint 单测" 0 python3 tests/test-naming-lint.py
expect "命名 lint 通过（无 error）" 0 python3 scripts/naming-lint.py

echo "== find-batch 批次候选发现"
expect "批次候选发现单测" 0 python3 tests/test-find-batch.py
expect "批次候选发现可运行（--no-calls）" 0 python3 scripts/find-batch.py --no-calls --top 2

if [ "$failures" -eq 0 ]; then
  echo "[PASS] 门禁自检"
  exit 0
fi
echo "[FAIL] 门禁自检：$failures 项" >&2
exit 1
