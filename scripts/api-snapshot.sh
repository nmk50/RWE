#!/usr/bin/env bash
# api-snapshot.sh —— 把编译产物归一化成可比对的 API 快照
#
# 用法: scripts/api-snapshot.sh <classes-dir> <output-file>
#
# 快照格式（空格分隔，按类名/成员排序）:
#   CLASS <类名> <可见性> <class|interface|enum> <abstract> <final>
#   M <类名> <可见性> <static> <abstract> <final> <方法名> <描述符>
#   F <类名> <可见性> <static> <final> <volatile> <transient> <字段名> <描述符>
# 可见性: 3=public 2=protected 1=package 0=private
#
# 只依赖 javap，不执行任何游戏代码；合成成员（lambda$/access$/$values 等）
# 不纳入快照，避免局部重写导致 lambda 序号变化时产生噪声。
#
# 基线生成（仅在确认 RWX-main 无误时执行）:
#   1. 把 RWX-main 复制到临时目录（切勿写入对照源本身）
#   2. 在副本中运行 gradle :core:compileJava
#   3. scripts/api-snapshot.sh <副本>/core/build/classes/java/main scripts/api-baseline.txt
set -euo pipefail

classes_dir=${1:?用法: $0 <classes-dir> <output-file>}
out_file=${2:?用法: $0 <classes-dir> <output-file>}

if [ -n "${JAVAP:-}" ]; then
  javap_bin=$JAVAP
elif [ -n "${JAVA_HOME:-}" ] && [ -x "$JAVA_HOME/bin/javap" ]; then
  javap_bin="$JAVA_HOME/bin/javap"
elif command -v javap >/dev/null 2>&1; then
  javap_bin=$(command -v javap)
else
  # 回退到 Gradle 下载的 JDK（本项目使用 jdk-25）
  javap_bin=$(ls -d "$HOME"/.gradle/jdks/jdk-25*/bin/javap 2>/dev/null | tail -1 || true)
fi
if [ -z "${javap_bin:-}" ] || [ ! -x "$javap_bin" ]; then
  echo "api-snapshot: 找不到 javap，请设置 JAVA_HOME 或 JAVAP" >&2
  exit 2
fi

[ -d "$classes_dir" ] || { echo "api-snapshot: 目录不存在: $classes_dir" >&2; exit 2; }

tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT

(
  cd "$classes_dir"
  find . -name '*.class' -print \
    | sed 's|^\./||; s|\.class$||' \
    | grep -vE '(^|/)(module-info|package-info)$' \
    | tr '/' '.' \
    | LC_ALL=C sort -u > "$tmp/classes.txt"
) || true

[ -s "$tmp/classes.txt" ] || { echo "api-snapshot: 没有找到 class 文件" >&2; exit 2; }

# 分批调用 javap，避免 Windows 命令行长度限制（不依赖 javap 的 @argfile 支持）
if ! xargs -n 200 "$javap_bin" -p -s -classpath "$classes_dir" \
      < "$tmp/classes.txt" > "$tmp/javap.txt" 2> "$tmp/javap.err"; then
  cat "$tmp/javap.err" >&2
  echo "api-snapshot: javap 执行失败" >&2
  exit 2
fi

awk '
BEGIN { OFS=" " }
{ sub(/\r$/, "") }
# 类声明：顶格，形如 public final class com.foo.Bar extends ... {
/^[^ \t]/ {
  if ($0 ~ /(^|[ \t])(class|interface|enum)[ \t]/) {
    line=$0
    sub(/[ \t]*\{[ \t]*$/, "", line)
    n=split(line, a, /[ \t]+/)
    ki=0
    for (i=1; i<=n; i++) if (a[i]=="class" || a[i]=="interface" || a[i]=="enum") { ki=i; break }
    if (ki) {
      cls=a[ki+1]
      sub(/<.*/, "", cls)
      # 匿名/局部类（Outer$1、Outer$1Local）是编译器命名产物，编号不稳定，不纳入 API
      if (cls ~ /\$[0-9]/) { skipped=1; next }
      skipped=0
      vis=1; ab=0; fin=0
      for (i=1; i<ki; i++) {
        if (a[i]=="public") vis=3
        else if (a[i]=="protected") vis=2
        else if (a[i]=="private") vis=0
        else if (a[i]=="abstract") ab=1
        else if (a[i]=="final") fin=1
      }
      print "CLASS", cls, vis, a[ki], ab, fin
    }
  }
  next
}
# 描述符行：跟在成员声明之后
/^    descriptor: / {
  if (skipped) { skip_member=0; pending=""; next }
  desc=$0
  sub(/^    descriptor: /, "", desc)
  if (skip_member) { skip_member=0; next }
  if (pending != "") { print pending, desc; pending="" }
  next
}
# 成员声明：2 空格缩进（4 空格是 descriptor）
/^  [^ ]/ {
  if (skipped) next
  decl=$0
  sub(/^  /, "", decl)
  sub(/;[ \t]*$/, "", decl)
  if (decl ~ /^static[ \t]*\{\}/) { skip_member=1; next }

  is_method = index(decl, "(") > 0
  head = is_method ? substr(decl, 1, index(decl, "(")-1) : decl
  n=split(head, p, /[ \t]+/)
  name=p[n]
  vis=1; st=0; ab=0; fin=0; vol=0; tr=0
  for (i=1; i<n; i++) {
    if (p[i]=="public") vis=3
    else if (p[i]=="protected") vis=2
    else if (p[i]=="private") vis=0
    else if (p[i]=="static") st=1
    else if (p[i]=="abstract") ab=1
    else if (p[i]=="final") fin=1
    else if (p[i]=="volatile") vol=1
    else if (p[i]=="transient") tr=1
  }
  if (name==cls) name="<init>"
  if (name ~ /^(lambda\$|access\$|\$values$|\$deserializeLambda\$)/) { skip_member=1; next }
  if (is_method) pending = "M " cls " " vis " " st " " ab " " fin " " name
  else pending = "F " cls " " vis " " st " " fin " " vol " " tr " " name
  next
}
' "$tmp/javap.txt" | LC_ALL=C sort > "$out_file"

echo "api-snapshot: $(grep -c '^CLASS ' "$out_file") 个类 / $(grep -cE '^[MF] ' "$out_file") 个成员 -> $out_file"
