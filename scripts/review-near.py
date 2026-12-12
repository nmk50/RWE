#!/usr/bin/env python3
"""Write the near-diff review table.

Every method in docs/bytecode-debt.tsv with category=near gets one verdict.
The notes explain the inspected bytecode change; rows without a specific note
fall back to the triage class (layout / ref / const), whose diff shape was
checked against the rewrite:
  layout  only jump targets and stack layout change, opcode multiset equal
  ref     local slots, field names, method aliases or redundant checkcast
  const   same-value constant encoding or constant folding
An "other" row always needs an explicit note, so a real instruction change
cannot silently pass as equivalent.
"""

from __future__ import annotations

from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DEBT = ROOT / "docs" / "bytecode-debt.tsv"
TRIAGE = ROOT / "docs" / "near-triage.tsv"
OUT = ROOT / "docs" / "bytecode-near-review.tsv"
if not TRIAGE.exists():
    raise SystemExit(
        "review-near: docs/near-triage.tsv is generated; run scripts/triage-near.py first"
    )

SPECIAL = {
    # ---- instruction-sequence changes (risk=other) ----
    ("com.corrodinggames.rts.game.Projectile", "public void update(float);"):
        "复用局部槽位并删除 angle/posZ 的冗余拷贝；实际参与运算的值不变。",
    ("com.corrodinggames.rts.game.ai.BaseZone", "public void fixOverlaps();"):
        "只把 if_acmpeq+fcmpg 反转为 if_acmpne+fcmpl，比较对象与 400.0f 阈值不变。",
    ("com.corrodinggames.rts.game.ai.BaseZone", "public io.github.rwx.geometry.PointF findClosestResource();"):
        "dup 改为 aload 局部缓存，仍是同一对象引用。",
    ("com.corrodinggames.rts.game.map.TileMap", "public com.corrodinggames.rts.game.map.MapTile getTileVariant(com.corrodinggames.rts.game.map.MapTile, int, int);"):
        "删除恒为 0 的局部 length，仍返回 randomVariants[0]。",
    ("com.corrodinggames.rts.game.map.TileMap", "public com.corrodinggames.rts.game.map.MapTile getTileAt(int, int);"):
        "多 return 合并为单一出口，返回同一瓦片。",
    ("com.corrodinggames.rts.game.units.BaseUnit", "public final boolean isWithinRange(float, float, float);"):
        "多 return 合并为单一出口，距离比较式相同。",
    ("com.corrodinggames.rts.game.units.BaseUnit", "public static com.corrodinggames.rts.game.units.BaseUnit getPrototypeForUnitType(com.corrodinggames.rts.game.units.UnitType);"):
        "仅新增局部缓存（aload/astore），取值与返回相同。",
    ("com.corrodinggames.rts.game.units.BaseUnit", "public static void loadAllUnits();"):
        "仅新增局部缓存，注册顺序与调用相同。",
    ("com.corrodinggames.rts.game.units.BaseUnit", "public boolean isWithinRect(io.github.rwx.geometry.RectF);"):
        "多 return 合并为单一出口，矩形比较式相同。",
    ("com.corrodinggames.rts.game.units.BaseUnit", "public boolean isCollidingWith(com.corrodinggames.rts.game.units.BaseUnit);"):
        "多 return 合并为单一出口，碰撞条件相同。",
    ("com.corrodinggames.rts.game.units.OrderableUnit", "public io.github.rwx.render.canvas.Paint a(int, io.github.rwx.render.canvas.ColorFilter, boolean);"):
        "多 return 合并为单一出口，画笔分支相同。",
    ("com.corrodinggames.rts.game.units.OrderableUnit", "private void updateMoveAttackMovePatrolCommand(float, com.corrodinggames.rts.game.units.UnitCommand, com.corrodinggames.rts.game.units.UnitStateTracker, boolean);"):
        "删除未使用的局部赋值（istore），后续读取未变。",
    ("com.corrodinggames.rts.game.units.OrderableUnit", "public void requestPathToTarget(float, float, int, boolean, boolean);"):
        "删除空 if (formationGroup == null) {}，无副作用。",
    ("com.corrodinggames.rts.game.units.OrderableUnit", "private void updateLoadIntoCommand(float, com.corrodinggames.rts.game.units.UnitCommand, com.corrodinggames.rts.game.units.UnitStateTracker);"):
        "if (command != null) 包裹改为提前 return，后续字段读取相同。",
    ("com.corrodinggames.rts.game.units.actions.AbstractUnitAction", "public void renderDisplayText(com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.ui.TextRenderQueue, io.github.rwx.render.canvas.Paint, io.github.rwx.render.canvas.Paint);"):
        "dup 改为 aload 局部缓存，同一对象。",
    ("com.corrodinggames.rts.gameFramework.GameEngine", "public static final boolean hasTimeElapsed(long, long);"):
        "多 return 合并为单一出口，时间比较相同。",
    ("com.corrodinggames.rts.gameFramework.GameEngine", "public java.lang.String getPlatformName();"):
        "多 return 合并为单一出口，平台分支相同。",
    ("com.corrodinggames.rts.gameFramework.GameEngine", "public void setViewpoint(float, float);"):
        "删除未使用的局部赋值。",
    ("com.corrodinggames.rts.gameFramework.effects.EffectEmitter", "public void update(float);"):
        "dup 改为 aload 局部缓存，同一对象。",
    ("com.corrodinggames.rts.gameFramework.pathfinding.PathCostMap", "final byte a(com.corrodinggames.rts.game.map.TileMap, short, short);"):
        "邻域索引提取为局部变量，数组读写下标相同。",
    ("com.corrodinggames.rts.gameFramework.utility.GameViewUtils", "public static final boolean a(int, int);"):
        "多 return 合并为单一出口，返回值相同。",
    ("com.corrodinggames.rts.gameFramework.utility.GameViewUtils", "public static boolean a(float, float, float, float, com.corrodinggames.rts.game.units.UnitMovementType);"):
        "ifnull/ifnonnull 反转，null 分支返回值相同。",
    ("com.corrodinggames.rts.gameFramework.utility.GameViewUtils", "public static final boolean b(int, int);"):
        "多 return 合并为单一出口，返回值相同。",
    ("com.corrodinggames.rts.gameFramework.utility.IniFile", "public boolean hasKey(java.lang.String, java.lang.String);"):
        "多 return 合并为单一出口，键查找逻辑相同。",
    ("com.corrodinggames.rts.gameFramework.utility.StringUtils", "public static java.lang.String[] a(java.lang.String, char);"):
        "原版条件重复了 !inSingleQuote（&& !z2 && !z3 && !z2），删除重复项结果相同。",
    ("com.corrodinggames.rts.gameFramework.utility.StringUtils", "public static java.util.ArrayList<java.lang.String> a(java.lang.String, java.lang.String, boolean);"):
        "删除未使用的局部/i2c 中转，括号与分隔符处理相同。",
    ("com.corrodinggames.rts.gameFramework.utility.StringUtils", "public static java.lang.String a(java.lang.String[]);"):
        "删除缓存的 length 局部，遍历与转义相同。",

    # ---- constants ----
    ("com.corrodinggames.rts.game.units.BaseUnit", "final void bR();"):
        "transportContainer 与 isAlive 的两个 -1 赋值合并为一个 if，结果相同。",
    ("com.corrodinggames.rts.game.units.OrderableUnit", "private void updateGuardOrFollowCommand(float, com.corrodinggames.rts.game.units.UnitCommand, com.corrodinggames.rts.game.units.UnitStateTracker);"):
        "删除空 if 与 true/false 局部变量，布尔结果相同。",
    ("com.corrodinggames.rts.game.units.OrderableUnit", "public float rotateToward(float, float, boolean, boolean);"):
        "合并重复的 fconst_0;freturn 返回路径。",
    ("com.corrodinggames.rts.game.units.OrderableUnit", "public boolean isValidNewWaypoint(com.corrodinggames.rts.game.units.UnitCommand, boolean);"):
        "五个 return false 合并到单一 false 出口。",
    ("com.corrodinggames.rts.game.units.buildings.turrets.TurretFactory", "public boolean c(float);"):
        "合并两个 return true 分支。",
    ("com.corrodinggames.rts.gameFramework.GameEngine", "public boolean isInGameOrLobby();"):
        "null 判断反转为提前返回 false，其余条件相同。",
    ("com.corrodinggames.rts.gameFramework.effects.Effect", "public boolean update(com.corrodinggames.rts.gameFramework.GameEngine, boolean);"):
        "合并 return true 分支。",
    ("com.corrodinggames.rts.gameFramework.path.PathEngine", "public void c(float);"):
        "原版 z=true 只在 provider 非空时置 false，且 if(z){} 为空；改写 handled=false 后空块同样不执行。",
    ("com.corrodinggames.rts.gameFramework.utility.GameViewUtils", "public static boolean d(float, float);"):
        "|| 表达式合并 return true，短路顺序相同。",
    ("com.corrodinggames.rts.gameFramework.utility.IniFile", "public boolean hasKeyStartingWith(java.lang.String, java.lang.String);"):
        "合并 return false 分支。",
    ("com.corrodinggames.rts.gameFramework.utility.StringUtils", "public static java.util.ArrayList<java.lang.String> a(java.lang.String, java.lang.String, boolean, boolean);"):
        "标志初值与更新位置调整，判断链相同；词边界仍用原文检查。",

    # ---- ref: names, casts, local slots ----
    ("com.corrodinggames.rts.gameFramework.utility.IniFile", "public void merge(com.corrodinggames.rts.gameFramework.utility.IniFile);"):
        "Boolean.valueOf(false) 改为 Boolean.FALSE；put 的键值对相同。",
    ("com.corrodinggames.rts.gameFramework.SettingsEngine", "public synchronized boolean save();"):
        "enableMouseCapture/scrollSpeed/shownAudioWarning 的写入顺序变化；键与值都保留，Preference 写入顺序不影响结果。",
    ("com.corrodinggames.rts.gameFramework.effects.BuildPreview", "public com.corrodinggames.rts.gameFramework.effects.BuildPreview();"):
        "TransactionalArrayList.a() 已重命名为 commit()，构造函数仍提交一次待处理操作。",
    ("com.corrodinggames.rts.gameFramework.utility.FastArrayList", "public T get(int);"):
        "越界异常 helper 改名，改为显式 athrow，异常参数相同。",
    ("com.corrodinggames.rts.gameFramework.utility.FastArrayList", "public java.lang.Object clone();"):
        "AssertionError() 改为 AssertionError(e)；只在 Cloneable 不可能的 catch 分支，正常路径相同。",
    ("com.corrodinggames.rts.gameFramework.utility.UnitList", "public java.lang.Object clone();"):
        "字段 c->elements 重命名，AssertionError 带 cause；正常路径相同。",
    ("com.corrodinggames.rts.gameFramework.utility.UnitListIterator", "public void remove();"):
        "字段/方法重命名（a->list、d/e->incrementModCount/modCountOf），数组与 modCount 操作相同。",
    ("com.corrodinggames.rts.gameFramework.utility.IniFile", "public com.corrodinggames.rts.gameFramework.utility.FastArrayList<java.lang.String> getSectionsWithKey(java.lang.String);"):
        "sections 静态类型就是 LinkedHashMap，invokevirtual 替代 Map 接口调用，返回值相同。",
    ("com.corrodinggames.rts.game.map.LayerBufferManager", "public void updateGridParams();"):
        "删除空的 if (renderScale > 1.0f) {}；1/20 仍折叠为 0.05f，网格计算相同。",
    ("com.corrodinggames.rts.game.units.OrderableUnit", "private void updateRepairOrReclaimCommand(float, com.corrodinggames.rts.game.units.UnitCommand, com.corrodinggames.rts.game.units.UnitStateTracker);"):
        "删除冗余 unitCommand != null 与空 if (interactionRange <= 30) {}；命令状态机相同。",
    ("com.corrodinggames.rts.game.units.OrderableUnit", "public float a(float, float, int);"):
        "把 f3 临时变量改为提前 return；速度/角度积分与常量比较相同。",
    ("com.corrodinggames.rts.game.units.OrderableUnit", "public static com.corrodinggames.rts.gameFramework.graphics.GamePaint a(boolean);"):
        "三个 setter 改为直接传布尔参数，不再分 true/false 两支。",
    ("com.corrodinggames.rts.game.units.OrderableUnit", "public void bx();"):
        "删除空的 if (parentEntity.isDead) {}，无副作用。",
    ("com.corrodinggames.rts.game.units.OrderableUnit", "private void updateAttackTargetState(float, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.game.units.UnitStateTracker, boolean);"):
        "be() 在方法顶部缓存为 behavior，后续读取同一字段值。",
    ("com.corrodinggames.rts.game.units.custom.condition.StoredResources", "public java.lang.String a(com.corrodinggames.rts.game.units.BaseUnit, java.lang.String, int, boolean);"):
        "删除未使用的 double d = entry.b - available；缺口判断与拼接相同。",
    ("com.corrodinggames.rts.gameFramework.path.PathEngine", "public void a();"):
        "把 (x*heightTiles)+y 提取为 index 局部变量，数组读写下标相同。",
    ("com.corrodinggames.rts.gameFramework.pathfinding.PathCostMap", "public void c(com.corrodinggames.rts.game.units.OrderableUnit);"):
        "删除无副作用的 GameEngine.getCurrentTimeMillis() 调用。",
    ("com.corrodinggames.rts.gameFramework.pathfinding.PathCostMap", "public void e();"):
        "删除无副作用的计时调用；(byte)(cost * 0.333) 在 cost=6 时为 1，与折叠常量相同。",
    ("com.corrodinggames.rts.gameFramework.pathfinding.PathCostMap", "final void a(com.corrodinggames.rts.game.map.TileMap, short, short, byte[]);"):
        "把重复的下标表达式缓存到局部变量，数组读写下标相同。",
    ("com.corrodinggames.rts.gameFramework.utility.GameViewUtils", "public static void b(float);"):
        "ArrayList.size()!=0 改为 !isEmpty()；GameEngine 实例提取为局部变量。",
    ("com.corrodinggames.rts.gameFramework.utility.GameViewUtils", "public static void a(float);"):
        "ArrayList.size()!=0 改为 !isEmpty()，判断结果相同。",
    ("com.corrodinggames.rts.gameFramework.utility.GameViewUtils", "public static short b(float, float, com.corrodinggames.rts.game.units.UnitMovementType);"):
        "GameEngine.getInstance() 提取为局部变量，查询调用相同。",
}

DEFAULT_NOTES = {
    "layout": "仅跳转目标/栈布局差异，指令多重集相同。",
    "ref": "局部槽位、字段或方法名/checkcast 差异，调用序列相同。",
    "const": "常量编码或等值常量折叠差异，结果相同。",
}


def main() -> int:
    rows = []
    for line in DEBT.read_text(encoding="utf-8").splitlines()[1:]:
        parts = line.split("\t")
        if len(parts) >= 3 and parts[2] == "near":
            rows.append((parts[0], parts[1]))

    risk = {}
    for line in TRIAGE.read_text(encoding="utf-8").splitlines()[1:]:
        parts = line.split("\t")
        if len(parts) >= 4:
            risk[(parts[0], parts[1])] = parts[3]

    out = ["class\tmethod\tverdict\tnote"]
    missing = []
    for class_name, method in rows:
        note = SPECIAL.get((class_name, method))
        category = risk.get((class_name, method))
        if note is None:
            if category == "other":
                missing.append((class_name, method, "other without explicit note"))
                continue
            if category not in DEFAULT_NOTES:
                missing.append((class_name, method, f"unknown risk {category!r}"))
                continue
            note = DEFAULT_NOTES[category]
        out.append(f"{class_name}\t{method}\tequivalent\t{note}")

    if missing:
        for item in missing:
            print("review-near: missing", *item)
        return 1

    OUT.write_text("\n".join(out) + "\n", encoding="utf-8")
    print(f"review-near: rows={len(out) - 1} equivalent={len(out) - 1} output={OUT}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
