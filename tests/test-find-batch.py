#!/usr/bin/env python3
"""find-batch.py 单元测试（合成数据，不依赖真实仓库）。"""
import importlib.util
import pathlib
import sys

SCRIPT = pathlib.Path(__file__).resolve().parent.parent / "scripts" / "find-batch.py"
spec = importlib.util.spec_from_file_location("find_batch", SCRIPT)
fb = importlib.util.module_from_spec(spec)
spec.loader.exec_module(fb)

failures = 0


def check(name, got, want):
    global failures
    if got == want:
        print(f"[PASS] {name}")
    else:
        print(f"[FAIL] {name}\n   期望: {want!r}\n   实际: {got!r}")
        failures += 1


def mk(name="a", args=(), ret="void", cls="pkg.X", **kw):
    base = {"cls": cls, "file": "core/X.java", "line": 10, "name": name, "args": tuple(args),
            "ret": ret, "mods": "public", "is_static": False, "is_override": False,
            "has_comment": False, "body_lines": 50, "has_string": False,
            "in_rewritten": False, "calls": 0, "keep": False, "dead": False}
    base.update(kw)
    return base


# JVM 描述符解析
check("描述符-基本+对象+数组", fb.parse_desc("ILjava/lang/String;[B"),
      ("int", "String", "byte[]"))
check("描述符-返回值对象", fb.parse_desc_ret("Ljava/util/List;"), "List")
check("描述符-返回值 void", fb.parse_desc_ret("V"), "void")

# 源码类型归一化
check("源码类型-去泛型", fb.norm_source_type("Map<String, Integer>"), "Map")
check("源码类型-可变参", fb.norm_source_type("String..."), "String[]")
check("源码类型-内部类", fb.norm_source_type("Outer.Inner"), "Inner")

# 参数拆分与类型提取
check("参数拆分-泛型逗号", len(fb.split_params("int a, Map<String, Integer> m")), 2)
check("参数类型-final", fb.param_type("final boolean z"), "boolean")
check("参数类型-普通", fb.param_type("String name"), "String")

# 方法声明解析：包私有（无修饰符）短方法也要被识别，语句不误判为声明
SAMPLE_DECLS = """
    void a() {
    final byte a(TileMap tileMap, short tileX, short tileY) {
    int a(short startX, short startY, short groupId) {
    boolean c() {
    public void b() {
    synchronized (this) {
    if (!c()) {
    new Runnable() {
"""
decls = [(m.group("name"), m.group("mods").strip()) for m in fb.METHOD_DECL.finditer(SAMPLE_DECLS)]
check("声明解析-包私有与修饰符", decls,
      [("a", ""), ("a", "final"), ("a", ""), ("c", ""), ("b", "public")])

# 证据评分
m = mk()
m["evidence"], m["reasons"] = fb.score_method(m)
check("证据-无信号仅中体", m["evidence"], 5)

m = mk(has_comment=True, has_string=True, body_lines=5, in_rewritten=True, calls=3)
m["evidence"], m["reasons"] = fb.score_method(m)
check("证据-全信号", m["evidence"], 95)
check("证据-理由", m["reasons"], ["注释", "字符串", "短体", "已重写文件", "调用3"])

m = mk(has_comment=True, has_string=True, body_lines=5, in_rewritten=True, calls=1, is_static=True)
m["evidence"], _ = fb.score_method(m)
check("证据-封顶100", m["evidence"], 100)

# 调用计数与死代码标记
ms = [mk(name="a", args=("int",), ret="void", cls="pkg.X")]
cross = {"pkg.X": {("a", ("int",), "void"): 2}}
fb.build_candidates(ms, cross, {}, {"pkg.X": ["pkg.X"]}, {})
check("调用计数-跨类", ms[0]["calls"], 2)
check("调用计数-非死代码", ms[0]["dead"], False)

ms = [mk(name="a", args=("int",), ret="void", cls="pkg.X")]
fb.build_candidates(ms, {}, {}, {"pkg.X": ["pkg.X"]}, {})
check("0 引用标为死代码", ms[0]["dead"], True)

# 保留名
ms = [mk(name="a", args=("GameInputStream",), ret="void", cls="pkg.X")]
fb.build_candidates(ms, {"pkg.X": {("a", ("GameInputStream",), "void"): 1}}, {}, {"pkg.X": ["pkg.X"]}, {})
check("序列化回调标为保留名", ms[0]["keep"], True)

# 类聚类排序：证据高/调用多者在前
m1 = mk(name="a", args=("int",), ret="void", cls="pkg.A", has_comment=True, has_string=True, body_lines=5)
m2 = mk(name="b", args=("int",), ret="void", cls="pkg.B", body_lines=5)
m1["evidence"], m1["reasons"] = fb.score_method(m1)
m2["evidence"], m2["reasons"] = fb.score_method(m2)
rows = fb.cluster_summary([m1, m2], 50)
check("聚类排序-高证据在前", [r["cls"] for r in rows], ["pkg.A"])

print()
if failures:
    print(f"结果: 失败 {failures} 项")
    sys.exit(1)
print("结果: 全部通过")
