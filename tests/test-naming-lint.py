#!/usr/bin/env python3
"""naming-lint.py 单元测试（合成数据，不依赖真实仓库）。"""
import importlib.util
import pathlib
import sys

SCRIPT = pathlib.Path(__file__).resolve().parent.parent / "scripts" / "naming-lint.py"
spec = importlib.util.spec_from_file_location("naming_lint", SCRIPT)
nl = importlib.util.module_from_spec(spec)
spec.loader.exec_module(nl)

failures = 0


def check(name, got, want):
    global failures
    if got == want:
        print(f"[PASS] {name}")
    else:
        print(f"[FAIL] {name}\n   期望: {want!r}\n   实际: {got!r}")
        failures += 1


def m(name, kind="method", ret="void", rel="core/X.java"):
    return {"file": rel, "old": "a()", "new": f"{name}(): {ret}",
            "name": name, "kind": kind, "ret": ret}


# 首词提取
check("首词 getUnitType", nl.first_word("getUnitType"), "get")
check("首词 isSubmerged", nl.first_word("isSubmerged"), "is")
check("首词 tickNetwork", nl.first_word("tickNetwork"), "tick")
check("首词 单词 parse", nl.first_word("parse"), "parse")
check("首词 第三人称 joinsGroupFormations", nl.first_word("joinsGroupFormations"), "joins")

# 标识符形态
check("驼峰合法", nl.is_camel("getTurretWarmup"), True)
check("大写开头非法", nl.is_camel("GetX"), False)
check("下划线非法", nl.is_camel("get_x"), False)
check("常量合法", nl.is_const("MAX_VALUE"), True)

# 映射规则
valid = [m("getUnitType", ret="int")]
check("合法映射无告警", nl.check_mappings(valid), [])

reserved = [m("toString", ret="String")]
rules = [f["rule"] for f in nl.check_mappings(reserved)]
check("保留名报 error", ("reserved-name" in rules), True)

bad_form = [m("get_x")]
rules = [f["rule"] for f in nl.check_mappings(bad_form)]
check("非法形态报 error", ("identifier-form" in rules), True)

do_pref = [m("doUpdate")]
rules = [f["rule"] for f in nl.check_mappings(do_pref)]
check("do 前缀报 warn", ("do-prefix" in rules), True)

noun_pref = [m("backingArray")]
rules = [f["rule"] for f in nl.check_mappings(noun_pref)]
check("名词首词报 warn", ("method-prefix" in rules), True)

bool_field = [m("debugTriggersEnabled", kind="field", ret="boolean")]
rules = [f["rule"] for f in nl.check_mappings(bool_field)]
check("布尔字段非标准前缀报 warn", ("boolean-field-prefix" in rules), True)

bool_field_ok = [m("isEnabled", kind="field", ret="boolean")]
check("布尔字段 is 前缀通过", nl.check_mappings(bool_field_ok), [])

# 同类大小写/单复数重复
dup = [m("getUnit", rel="A.java"), m("getUnits", rel="A.java")]
rules = [f["rule"] for f in nl.check_duplicates(dup)]
check("单复数重复报 warn", ("plural-duplicate" in rules), True)

dup_case = [m("getUnit", rel="A.java"), m("GetUnit", rel="A.java")]
rules = [f["rule"] for f in nl.check_duplicates(dup_case)]
check("大小写重复报 warn", ("case-duplicate" in rules), True)

dup_other = [m("getUnit", rel="A.java"), m("getUnits", rel="B.java")]
check("跨文件不报重复", nl.check_duplicates(dup_other), [])

# 参数拆分与默认名判定
check("参数拆分-普通", nl.split_params("int a, String b"), ["int a", "String b"])
check("参数拆分-泛型逗号", nl.split_params("Map<String, Integer> m, int i"),
      ["Map<String, Integer> m", "int i"])
check("参数名提取", nl.param_name("final String name"), "name")
check("默认名 i", nl.is_default_name("i"), True)
check("默认名 str2", nl.is_default_name("str2"), True)
check("默认名 bArr", nl.is_default_name("bArr"), True)
check("默认名 i2", nl.is_default_name("i2"), True)
check("语义名不是默认名", nl.is_default_name("targetUnit"), False)

# 同义词并存提示
syn = [m("sendPacket"), m("broadcastState"), m("logNetwork")]
_firsts, notes = nl.synonym_report(syn)
check("同义词并存被检出", len(notes) >= 1, True)

print()
if failures:
    print(f"结果: 失败 {failures} 项")
    sys.exit(1)
print("结果: 全部通过")
