#!/usr/bin/env python3
"""rename-plan.py token 模式的单元测试（合成数据，不依赖编译产物）。

覆盖历史上 fix 正则漏网的四类参数形式，以及签名消歧与安全网：
  1. 字符串拼接参数      d("cost " + x)
  2. this.field 参数     f(this.team)
  3. 强制转换参数        canLoadUnit((BaseUnit) u, false)
  4. 嵌套调用参数        setHealth(conn.readFloat())
  5. 同签名消歧：一行两个同名调用，只改 javac 报错参数个数的那个
  6. 安全网：签名不可得且同行多个同名调用 -> 跳过
"""
import importlib.util
import pathlib
import sys

SCRIPT = pathlib.Path(__file__).resolve().parent.parent / "scripts" / "rename-plan.py"
spec = importlib.util.spec_from_file_location("rename_plan", SCRIPT)
rp = importlib.util.module_from_spec(spec)
spec.loader.exec_module(rp)

failures = 0


def check(name, got, want):
    global failures
    if got == want:
        print(f"[PASS] {name}")
    else:
        print(f"[FAIL] {name}\n   期望: {want!r}\n   实际: {got!r}")
        failures += 1


def repl(line, rules, sigs):
    return rp.replace_tokens_in_line(line, rules, sigs)[0]


RULES = [("d", "logNetwork"), ("f", "applyUnitTeam"),
         ("canLoadUnit", "canLoadUnitRenamed"), ("setHealth", "setCurrentHealth")]

# --- 1. 字符串拼接参数 ---
check("字符串拼接参数",
      repl('this.networkEngine.d("cost " + x + " credits");', RULES, {"d": {1}}),
      'this.networkEngine.logNetwork("cost " + x + " credits");')

# --- 2. this.field 参数 ---
check("this.field 参数",
      repl('spawnedUnit.f(this.team);', RULES, {"f": {1}}),
      'spawnedUnit.applyUnitTeam(this.team);')

# --- 3. 强制转换参数（含逗号）---
check("强制转换参数",
      repl('if (biz.canLoadUnit((BaseUnit) orderableUnit, false)) {', RULES, {"canLoadUnit": {2}}),
      'if (biz.canLoadUnitRenamed((BaseUnit) orderableUnit, false)) {')

# --- 4. 嵌套调用参数 ---
check("嵌套调用参数",
      repl('networkEngine.setHealth(gameInputStream.readFloat());', RULES, {"setHealth": {1}}),
      'networkEngine.setCurrentHealth(gameInputStream.readFloat());')

# --- 4b. 字符串内含括号，不应误判嵌套 ---
check("字符串内括号不误判",
      repl('this.networkEngine.d("fast forwarding (" + tick + ")");', RULES, {"d": {1}}),
      'this.networkEngine.logNetwork("fast forwarding (" + tick + ")");')

# --- 5. 同行两个同名调用，按参数个数消歧 ---
# javac 报 d(String) 一个参数；同行另一个 d(int,String) 两个参数不属于本次改名
check("同签名消歧",
      repl('other.d(7, "x"); engine.d("map error");',
           RULES, {"d": {1}}),
      'other.d(7, "x"); engine.logNetwork("map error");')

# --- 6. 安全网：签名不可得且同行多个同名调用 -> 全部跳过 ---
line = 'a.d(x); b.d(y);'
new, n, skipped = rp.replace_tokens_in_line(line, RULES, {"d": set()})
check("无签名多调用跳过-文本", new, line)
check("无签名多调用跳过-计数", n, 0)
check("无签名多调用跳过-报告", skipped, ["d"])

# --- 7. 变量/字段名同前缀不应误伤 ---
check("标识符前缀不误伤",
      repl('this.myd(x) + d(y);', RULES, {"d": {1}}),
      'this.myd(x) + logNetwork(y);')

# --- 8. error_signatures 解析中文与英文 javac 输出 ---
log = pathlib.Path("cache/test-rename-javac.log")
log.parent.mkdir(parents=True, exist_ok=True)
log.write_text("\n".join([
    "Foo.java:10: 错误: 对于d(String,String), 找不到合适的方法",
    "Bar.java:20: 错误: 找不到符号",
    "  符号:   方法 g(int)",
    "Baz.java:30: error: no suitable method found for f(PlayerTeam)",
]) + "\n", encoding="utf-8")
sigs = rp.error_signatures(log)
check("解析-中文对于式", sigs["Foo.java"][10]["d"], {2})
check("解析-中文符号式", sigs["Bar.java"][20]["g"], {1})
check("解析-英文对于式", sigs["Baz.java"][30]["f"], {1})
log.unlink(missing_ok=True)

# --- 9. 泛型参数签名内的逗号不误计数 ---
check("泛型逗号不误计数",
      rp.arg_count("Map<String,Integer>, int"), 2)

# --- 9b. 唯一调用 + javac 签名误报参数个数时仍替换 ---
# 真实案例：ReplayEngine.a() 无参，javac 报「无法将方法 a 应用到给定类型」被解析成 {1}
check("唯一调用忽略误报签名",
      repl('this.gameEngine.replayEngine.a();', [("a", "togglePause")], {"a": {1}}),
      'this.gameEngine.replayEngine.togglePause();')

# --- 10. BOM 兼容：带 BOM 的 TSV 首行注释不应被当数据行 ---
bom_tsv = pathlib.Path("cache/test-rename-bom.tsv")
bom_tsv.parent.mkdir(parents=True, exist_ok=True)
bom_tsv.write_bytes("\ufeff# 注释行\nTOKEN\tx\ty\n".encode("utf-8"))
r, t = rp.load_map(bom_tsv)
check("BOM-正则规则数", len(r), 0)
check("BOM-token 规则", t, [("x", "y")])
bom_tsv.unlink(missing_ok=True)

# --- 11. precheck / verify 辅助函数 ---
check("新名提取-方法", rp.new_name_from_text(r"\1isTeamColorIndexInUse(int \2)"), "isTeamColorIndexInUse")
check("新名提取-字段", rp.new_name_from_text(r"\1playerCount: int"), "playerCount")
check("旧名提取-方法", rp.old_name_from_regex(r"(public\s+void\s+)a\(int (\w+)\)"), "a")
check("旧名提取-字段", rp.old_name_from_regex(r"(public\s+int\s+)count\s*;"), "count")

decls = rp.parse_decls("public class Foo {\n"
                       "    public void a(int x) { }\n"
                       "    public void a(String s) { }\n"
                       "    private int count;\n"
                       "}\n")
check("parse_decls-方法数", sum(1 for d in decls if d["kind"] == "method"), 2)
check("parse_decls-参数类型", decls[0]["args"], ("int",))
check("parse_decls-字段", decls[2]["name"], "count")

# 合成预检场景
tmp_dir = pathlib.Path("cache/test-rename-precheck")
tmp_dir.mkdir(parents=True, exist_ok=True)
foo = tmp_dir / "Foo.java"
foo.write_text("public class Foo {\n"
               "    public void a(int x) { }\n"
               "    public void existingName(int x) { }\n"
               "    public void a(String s) { }\n"
               "    private int count;\n"
               "}\n", encoding="utf-8")
t_conflict = tmp_dir / "conflict.tsv"
t_conflict.write_text("(public\\s+void\\s+)a\\(int (\\w+)\\)\t\\1existingName(int \\2)\t\t\n", encoding="utf-8")
t_reserved = tmp_dir / "reserved.tsv"
t_reserved.write_text("(public\\s+void\\s+)a\\(int (\\w+)\\)\t\\1toString(int \\2)\t\t\n", encoding="utf-8")
t_ok = tmp_dir / "ok.tsv"
t_ok.write_text("(public\\s+void\\s+)a\\(int (\\w+)\\)\t\\1doSomething(int \\2)\t\t\n", encoding="utf-8")
t_token = tmp_dir / "token.tsv"
t_token.write_text("TOKEN\ta\tx\nTOKEN\ta\ty\n", encoding="utf-8")

check("预检-目标名占用报 error", rp.precheck(t_conflict, [foo], quiet=True), 1)
check("预检-保留名报 error", rp.precheck(t_reserved, [foo], quiet=True), 1)
check("预检-正常改名通过", rp.precheck(t_ok, [foo], quiet=True), 0)
check("预检-TOKEN 冲突报 error", rp.precheck(t_token, [foo], quiet=True), 1)

# 改动行核对
lines = ["line1", "foo.bar();", "public void newName() {", "other();"]
check("改动行-错误行通过", rp._unexpected_changed_lines({2}, {2}, lines, {"newName"}), [])
check("改动行-声明行通过", rp._unexpected_changed_lines({3}, set(), lines, {"newName"}), [])
check("改动行-意外改动被报", rp._unexpected_changed_lines({4}, set(), lines, {"newName"}), [4])

for f in (foo, t_conflict, t_reserved, t_ok, t_token):
    f.unlink(missing_ok=True)
try:
    tmp_dir.rmdir()
except OSError:
    pass

# --- 12. verify 的两个修复：新文本参数个数 / 残留检查不误报其它类同名方法 ---
check("新文本参数个数-2", rp.argc_from_new_text(r"\1refund(BaseUnit \2, double \3, boolean \4)"), 3)
check("新文本参数个数-0", rp.argc_from_new_text(r"\1isFree()"), 0)
check("新文本参数个数-字段无括号", rp.argc_from_new_text(r"\1count: int"), None)

d2 = pathlib.Path("cache/test-rename-residual")
d2.mkdir(parents=True, exist_ok=True)
a_java = d2 / "A.java"
b_java = d2 / "B.java"
a_java.write_text("public class A {\n    public void applyFlagChanges(BaseUnit u) { }\n}\n", encoding="utf-8")
b_java.write_text("public class B {\n    public void e(BaseUnit u) { }\n}\n", encoding="utf-8")
t_res = d2 / "res.tsv"
t_res.write_text("(public\\s+void\\s+)e\\(BaseUnit (\\w+)\\)\t\\1applyFlagChanges(BaseUnit \\2)\t\t\n", encoding="utf-8")
rows_r, tokens_r = rp.load_map(t_res)
check("残留检查-只查新声明所在文件（不误报 B 类）",
      rp._check_residual(rows_r, tokens_r, [str(a_java), str(b_java)]), 0)
# A 类若同时还有旧名声明 → 报残留
a_java.write_text("public class A {\n    public void applyFlagChanges(BaseUnit u) { }\n    public void e(BaseUnit u) { }\n}\n", encoding="utf-8")
check("残留检查-新声明所在文件有旧名残留则报错",
      rp._check_residual(rows_r, tokens_r, [str(a_java), str(b_java)]), 1)
for f in (a_java, b_java, t_res):
    f.unlink(missing_ok=True)
try:
    d2.rmdir()
except OSError:
    pass

print()
if failures:
    print(f"结果: 失败 {failures} 项")
    sys.exit(1)
print("结果: 全部通过")
