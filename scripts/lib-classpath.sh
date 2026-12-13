#!/usr/bin/env bash
# lib-classpath.sh —— 对比脚本共用的路径与 classpath 检查
#
# Windows 上的 Java 不认 Git Bash 的 /tmp/... 路径。把这种路径拼进 -classpath
# 时不会报错，只会静默忽略，于是“原版”那次实际加载了重写版的类。这个库负责
# 把路径转成 Windows 形式，并确认每个 classpath 真的加载到了预期的目录。

win_path() {
  if command -v cygpath >/dev/null 2>&1; then
    cygpath -w "$1"
  else
    printf '%s' "$1"
  fi
}

# 规范成可比较的绝对形式：去掉 file: 前缀和开头的斜杠，反斜杠转正斜杠，
# 去掉结尾斜杠；Windows 下统一小写，避免盘符大小写造成误报。
norm_dir() {
  local value=$1
  value=${value#file:}
  if [[ $value =~ ^/[A-Za-z]: ]]; then
    value=${value#/}
  fi
  value=$(win_path "$value" | tr '\\' '/')
  value=${value%/}
  if [ "${OS_KIND:-}" = "windows" ]; then
    value=$(printf '%s' "$value" | tr 'A-Z' 'a-z')
  fi
  printf '%s' "$value"
}

abs_dir() {
  (cd "$1" && { pwd -W 2>/dev/null || pwd; })
}

OS_KIND=other
case "$(uname -s)" in
  MINGW*|MSYS*|CYGWIN*) OS_KIND=windows ;;
esac

PROBE_DIR=${PROBE_DIR:-cache/classpath-probe}

# ensure_probe <java_bin> <javac_bin> <classpath>
# 编译 tests/ClassPathProbe.java 到缓存目录；已编译则跳过。
ensure_probe() {
  local java_bin=$1 javac_bin=$2 classpath=$3
  if [ -f "$PROBE_DIR/ClassPathProbe.class" ]; then
    return 0
  fi
  mkdir -p "$PROBE_DIR" || return 1
  "$javac_bin" -cp "$classpath" -d "$PROBE_DIR" tests/ClassPathProbe.java
}

# assert_classpath_source <classpath> <预期目录> <类名> [java_bin] [javac_bin]
# 类必须来自预期目录，否则返回 1 并打印实际来源。
assert_classpath_source() {
  local classpath=$1 expected=$2 fqcn=$3
  local java_bin=${4:-java} javac_bin=${5:-javac}
  ensure_probe "$java_bin" "$javac_bin" "$classpath" || {
    echo "classpath 预检: 无法编译 ClassPathProbe" >&2
    return 1
  }
  local line source sep=';'
  [ "$OS_KIND" = windows ] || sep=':'
  line=$("$java_bin" -cp "$PROBE_DIR$sep$classpath" ClassPathProbe "$fqcn" 2>/dev/null | head -1)
  source=${line#*=}
  if [ -z "$source" ] || [ "$source" = "$line" ]; then
    echo "classpath 预检: 无法确定 $fqcn 的来源" >&2
    return 1
  fi
  case "$source" in
    '<error:'*|'<unknown>'*)
      echo "classpath 预检: 加载 $fqcn 失败（$source）" >&2
      return 1
      ;;
  esac
  local want actual
  want=$(norm_dir "$expected")
  actual=$(norm_dir "$source")
  case "$actual" in
    "$want"|"$want"/*) return 0 ;;
  esac
  echo "classpath 预检: $fqcn 来自 $source，预期 $expected" >&2
  return 1
}
