#!/usr/bin/env bash
# make-save-corpus.sh —— 生成存档兼容性语料库（仅本地）
#
# 用原版 1.1.4 和当前重写版各写几份不同地图、不同 tick 的存档，
# 再从第一份存档派生出截断、损坏、版本过新的文件。
# 每个合法存档记录期望状态哈希，写到 tests/saves/corpus/manifest.txt。
#
# 用法:
#   gradle :desktop:writeMatchRuntimeClasspath   # 先生成运行时 classpath
#   scripts/make-save-corpus.sh
set -uo pipefail

root=$(cd "$(dirname "$0")/.." && pwd)
cd "$root"
# shellcheck source=lib-classpath.sh
. scripts/lib-classpath.sh

orig=${ORIG_CLASSES:-}
if [ -z "$orig" ] && [ -f /tmp/rwx-orig-dir.txt ]; then
  orig="$(cat /tmp/rwx-orig-dir.txt)/core/build/classes/java/main"
fi
[ -n "$orig" ] && [ -d "$orig" ] || {
  echo "make-save-corpus: 找不到原版 classes，请设置 ORIG_CLASSES" >&2
  exit 2
}
orig_kotlin=${orig%/java/main}/kotlin/main
[ -d "$orig_kotlin" ] || {
  echo "make-save-corpus: 找不到原版 Kotlin classes: $orig_kotlin" >&2
  exit 2
}

new=core/build/classes/java/main
new_kotlin=core/build/classes/kotlin/main
runtime_cp_file=${MATCH_CLASSPATH_FILE:-desktop/build/match-runtime-classpath.txt}
[ -f "$runtime_cp_file" ] || {
  echo "make-save-corpus: 缺少 $runtime_cp_file" >&2
  echo "请先运行 gradle :desktop:writeMatchRuntimeClasspath" >&2
  exit 2
}
runtime_cp=$(tr -d '\r' < "$runtime_cp_file")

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

cp_sep=';'
[ "$OS_KIND" = windows ] || cp_sep=':'

out=cache/save-corpus-gen
rm -rf "$out"
mkdir -p "$out" tests/saves/corpus

"$javac_bin" -d "$out" tests/SaveRoundTrip.java || exit 2

orig_cp="$out$cp_sep$(win_path "$(abs_dir "$orig")")$cp_sep$(win_path "$(abs_dir "$orig_kotlin")")$cp_sep$(win_path "$(abs_dir "$new")")$cp_sep$(win_path "$(abs_dir "$new_kotlin")")$cp_sep$runtime_cp"
new_cp="$out$cp_sep$(win_path "$(abs_dir "$new")")$cp_sep$(win_path "$(abs_dir "$new_kotlin")")$cp_sep$runtime_cp"

base_tsv=cache/save-corpus-base.tsv
: > "$base_tsv"

# slug|地图|tick|写入版本
rows=(
  "mission1|maps/normal/l010;[demo]mission_1__-__Dividing_River.tmx|60|1.1.4"
  "mission3|maps/normal/l030;[demo]mission_3__-__Crossfire.tmx|120|1.1.4"
  "mission6|maps/normal/l060;mission_6__-__Snowy_Outcrop.tmx|180|1.1.4"
  "mission2|maps/normal/l020;mission_2__-__Icy_Assault.tmx|90|rewrite"
)

for row in "${rows[@]}"; do
  IFS='|' read -r slug map ticks writer <<< "$row"
  if [ "$writer" = "1.1.4" ]; then
    cp_used="$orig_cp"
    label="original-1.1.4-$slug"
  else
    cp_used="$new_cp"
    label="rewrite-current-$slug"
  fi
  temp="corpus-gen-$slug"
  log="cache/save-corpus-gen/$slug.log"
  echo "生成 $label（$ticks tick）..."
  "$java_bin" -Djava.awt.headless=true -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 \
    -cp "$cp_used" SaveRoundTrip save "$map" "$ticks" "$temp" > "$log" 2>&1
  code=$?
  if [ "$code" -ne 0 ] || ! grep -q '^SAVED=' "$log"; then
    echo "[FAIL] $label（退出码 $code）" >&2
    tail -20 "$log" >&2
    exit 1
  fi
  hash=$(grep '^STATE_HASH=' "$log" | head -1 | sed 's/^STATE_HASH=hash=//')
  saved=$(grep '^SAVED=' "$log" | head -1 | sed 's/^SAVED=//')
  dest="tests/saves/corpus/$label.rwsave"
  cp "$saved" "$dest"
  rm -f "$saved"
  printf '%s\t%s\t%s\n' "$label" "$dest" "$hash" >> "$base_tsv"
  echo "[PASS] $label hash=$hash"
done

python3 scripts/build-save-corpus.py "$base_tsv" || exit 1
echo "已写入 tests/saves/corpus/manifest.txt"
