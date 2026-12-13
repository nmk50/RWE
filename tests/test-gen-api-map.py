#!/usr/bin/env python3
"""gen-api-map.py 单元测试（合成 git 历史与证据，不依赖真实仓库）。"""
import importlib.util
import pathlib
import sys

SCRIPT = pathlib.Path(__file__).resolve().parent.parent / "scripts" / "gen-api-map.py"
spec = importlib.util.spec_from_file_location("gen_api_map", SCRIPT)
gm = importlib.util.module_from_spec(spec)
spec.loader.exec_module(gm)

failures = 0


def check(name, got, want):
    global failures
    if got == want:
        print(f"[PASS] {name}")
    else:
        print(f"[FAIL] {name}\n   期望: {want!r}\n   实际: {got!r}")
        failures += 1


# format_sig：方法带参数名/字段
gm_DECL = gm.DECL
m = gm_DECL.match("    public float getTurretWarmup(int turretIndex) {")
check("方法签名去参数名", gm.format_sig(m), "getTurretWarmup(int): float")
m = gm_DECL.match("    public boolean isSubmerged() {")
check("无参方法签名", gm.format_sig(m), "isSubmerged(): boolean")
m = gm_DECL.match("    private static String buildChecksum(String str, int i) {")
check("多参+static签名", gm.format_sig(m), "buildChecksum(String, int): String")
m = gm_DECL.match("    public int playerCount;")
check("字段签名", gm.format_sig(m), "playerCount: int")

# is_semantic 过滤
check("语义名-长名通过", gm.is_semantic("getTurretWarmup", "e"), True)
check("短名不通过", gm.is_semantic("bS", "e"), False)
check("同名不通过", gm.is_semantic("e", "e"), False)
check("两字母不通过", gm.is_semantic("ab", "e"), False)

# 包名/类名拆分
check("包类拆分", gm.package_class("com/foo/bar/Baz.java"), ("com.foo.bar", "Baz"))
check("包类拆分-去源码前缀",
      gm.package_class("core/src/main/java/com/corrodinggames/rts/game/Foo.java"),
      ("com.corrodinggames.rts.game", "Foo"))

# 声明种类校验：方法/字段不可互相误配
check("签名种类-方法", gm.sig_kind("d(int): float"), "method")
check("签名种类-字段", gm.sig_kind("playerCount: int"), "field")

# 证据只来自提交正文（确定性关键：不得依赖 .gitignore 中的本地文件）
body = "f(int)→isTeamColorIndexInUse（遍历敌队比较 assignedTeamColorIndex）、\n" \
       "a(int,PlayerTeam)→isPlayerColorInUse（排除自身后比较 playerColorOverride）。"
ev = gm.extract_evidence(body)
check("证据-配对1存在", ("f", "isTeamColorIndexInUse") in ev, True)
check("证据-配对2存在", ("a", "isPlayerColorInUse") in ev, True)
check("证据-片段含语义", "assignedTeamColorIndex" in " ".join(ev[("f", "isTeamColorIndexInUse")]), True)
check("证据-空正文无证据", gm.extract_evidence(""), {})
check("证据-非语义配对被过滤", gm.extract_evidence("a->b，x→y"), {})

# 确定性：证据函数不受工作目录/本地文件影响（纯函数，输入相同输出相同）
check("证据-纯函数幂等", gm.extract_evidence(body), gm.extract_evidence(body))

print()
if failures:
    print(f"结果: 失败 {failures} 项")
    sys.exit(1)
print("结果: 全部通过")
