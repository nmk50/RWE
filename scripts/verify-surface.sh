#!/usr/bin/env bash
#
# verify-surface.sh —— 校验反编译代码重写后的偏好键接口面
#
# 注意: 方法/字段的签名比对已由 scripts/verify-api.sh 取代（基于 javap，
#       能识别字段类型、可见性与 static/final 变化）；本脚本保留偏好键检查。
#
# 用法:
#   scripts/verify-surface.sh <新文件> [<新文件> ...]
#   scripts/verify-surface.sh --orig <原文件> <新文件>   # 显式指定原文件（只支持单个新文件）
#
# 原文件默认从 ../RWX-main/<同路径> 取，可用环境变量 ORIGINAL_ROOT 覆盖：
#   ORIGINAL_ROOT=/d/orig scripts/verify-surface.sh core/src/main/java/.../Foo.java
#
# 逐项比对（每项输出 IDENTICAL 或 diff）:
#   1. 方法签名    —— 缩进 4 空格、以 public/private/protected/static/final 开头的声明
#   2. 字段名      —— 同上开头的字段声明（取字段标识符，忽略初始化表达式）
#   3. 偏好写入键  —— putBoolean/putInt/putFloat/putString("key", ...)
#   4. 偏好读取键  —— getBooleanPref/getIntPref/getFloatPref/getStringPref("key", ...)
#   5. 偏好键值配对 —— 键 -> 取值表达式（用于发现"键还在、但写的是别的字段"这类错配）
#
# 退出码: 0 = 全部 IDENTICAL；1 = 有差异或缺文件；2 = 参数错误

set -uo pipefail

repo_root=$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)
orig_root=${ORIGINAL_ROOT:-$(cd "$repo_root/.." && pwd)/RWX-main}

tmp_dir=$(mktemp -d)
trap 'rm -rf "$tmp_dir"' EXIT

die() {
    echo "verify-surface: $*" >&2
    exit 2
}

# 把绝对路径/./ 前缀路径压成相对仓库根的路径
to_rel() {
    local path=$1
    path=${path#./}
    case "$path" in
        "$repo_root"/*) path=${path#"$repo_root"/} ;;
    esac
    printf '%s\n' "$path"
}

# ---- 提取器 ------------------------------------------------------------

# 去掉 /* ... */ 与 // 注释后再提取，避免反编译留下的 JADX WARN 堆栈被当成方法
strip_comments() {
    awk '
    {
        line = $0; out = ""; i = 1; n = length(line);
        while (i <= n) {
            two = substr(line, i, 2);
            if (inblock) {
                if (two == "*/") { inblock = 0; i += 2 } else i++
            } else if (two == "/*") {
                inblock = 1; i += 2
            } else if (two == "//") {
                break
            } else {
                out = out substr(line, i, 1); i++
            }
        }
        print out
    }' "$1"
}

# 方法签名：行首 4 空格（类体层级）且停在第一个左括号，
# 这样包私有、无修饰符的方法也不会漏检
sign_methods() {
    strip_comments "$1" \
        | grep -oE '^    [A-Za-z_$][^(]*\(' \
        | grep -vE '^    (if|for|while|switch|return|new|catch|synchronized|do|else|try)\b' \
        | sed 's/^ *//; s/[[:space:]]*$//' \
        | sort
}

# 字段名：行首 4 空格、到第一个 ; 或 =（初始化表达式里可以有括号），取声明里最后的标识符
sign_fields() {
    strip_comments "$1" \
        | grep -oE '^    [A-Za-z_$][^()]*[;=]' \
        | sed -E 's/ *=.*//; s/;[[:space:]]*$//' \
        | awk '{print $NF}' \
        | sort
}

# 偏好写入键
extract_put_keys() {
    grep -oE 'put(Boolean|Int|Float|String)\("[^"]+"' "$1" | sort
}

# 偏好读取键
extract_get_keys() {
    grep -oE 'get(Boolean|Int|Float|String)Pref\("[^"]+"' "$1" | sort
}

# 键 -> 取值表达式（去掉 this. 之后比较，允许局部变量重命名时仍能对上）
extract_key_value_pairs() {
    grep -oE '(put(Boolean|Int|Float|String)|get(Boolean|Int|Float|String)Pref)\("[^"]+",[^;]*\)' "$1" \
        | sed 's/.*("//; s/")/=/; s/", */=/' \
        | sed 's/this\.//g' \
        | sort
}

# ---- 单项比对 ----------------------------------------------------------

status_all=0

check() {
    local label=$1
    local extractor=$2
    local original=$3
    local rewritten=$4
    local old_list="$tmp_dir/old.txt"
    local new_list="$tmp_dir/new.txt"

    "$extractor" "$original" > "$old_list"
    "$extractor" "$rewritten" > "$new_list"

    local count
    count=$(wc -l < "$new_list" | tr -d ' ')

    # 双方都没内容（例如非设置类文件里的偏好键）就不输出，避免噪声
    if [[ ! -s $old_list && ! -s $new_list ]]; then
        return
    fi

    if diff -q "$old_list" "$new_list" > /dev/null; then
        printf '  [%-12s] IDENTICAL (%s 项)\n' "$label" "$count"
    else
        printf '  [%-12s] 差异 (原版 %s 项 / 新版 %s 项)\n' "$label" \
            "$(wc -l < "$old_list" | tr -d ' ')" "$count"
        diff -u --label "原版:$label" --label "新版:$label" "$old_list" "$new_list" \
            | sed 's/^/      /'
        status_all=1
    fi
}

verify_one() {
    local rewritten=$1
    local rel original

    rel=$(to_rel "$rewritten")
    if [[ -n ${explicit_original:-} ]]; then
        original=$explicit_original
    else
        original="$orig_root/$rel"
    fi

    echo "文件: $rel"
    echo "  原版: $original"

    if [[ ! -f $rewritten ]]; then
        echo "  [错误] 新文件不存在"
        status_all=1
        return
    fi
    if [[ ! -f $original ]]; then
        echo "  [错误] 找不到原文件（可用 ORIGINAL_ROOT 或显式第二参数指定）"
        status_all=1
        return
    fi

    check "方法签名" sign_methods "$original" "$rewritten"
    check "字段名" sign_fields "$original" "$rewritten"
    check "偏好写入键" extract_put_keys "$original" "$rewritten"
    check "偏好读取键" extract_get_keys "$original" "$rewritten"
    check "键值配对" extract_key_value_pairs "$original" "$rewritten"
}

# ---- 主流程 ------------------------------------------------------------

explicit_original=""
targets=()

while [[ $# -gt 0 ]]; do
    case "$1" in
        --orig)
            [[ $# -ge 2 ]] || die "--orig 需要一个原文件路径"
            explicit_original=$2
            shift 2
            ;;
        *)
            targets+=("$1")
            shift
            ;;
    esac
done

[[ ${#targets[@]} -ge 1 ]] || die "用法: $0 [--orig <原文件>] <新文件> [<新文件> ...]"
if [[ -n $explicit_original && ${#targets[@]} -gt 1 ]]; then
    die "--orig 只能与单个新文件搭配"
fi

for target in "${targets[@]}"; do
    verify_one "$target"
done

if [[ $status_all -eq 0 ]]; then
    echo "结果: IDENTICAL"
else
    echo "结果: 有差异"
fi
exit $status_all
