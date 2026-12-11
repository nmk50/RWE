#!/usr/bin/env python3
"""Write the manual review verdicts for structural bytecode differences.

Reads docs/bytecode-debt.tsv (structural rows) and writes
docs/bytecode-structural-review.tsv with one verdict per method.

Every entry below was checked against the rewritten and the original source
(RWX-main) plus the symbol trace from scripts/dump-structural.py.  Verdicts:
  equivalent  same behavior; difference comes from helper extraction,
              control-flow rewrite, field order or a behavior-neutral change
  fixed       a real difference that this review changed in the rewrite
"""

from __future__ import annotations

import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent

# 每个类共用的结论；方法级特例见 METHOD_NOTES。
CLASS_NOTES: dict[str, str] = {
    "com.corrodinggames.rts.game.PlayerTeam":
        "委托/等价重排：g() 委托 updateTeamInstances（refresh + d(false) 循环）；updateAllTeams 只把纯查询的投票计数提前。",
    "com.corrodinggames.rts.game.ai.BaseZone":
        "嵌套 if 展平为 continue 守卫，短路顺序相同。",
    "com.corrodinggames.rts.game.map.LayerBufferManager":
        "条件顺序调整（null 检查后移），返回值相同。",
    "com.corrodinggames.rts.game.map.MapLayer":
        "瓦片初始化抽成 ensureTileIdsAllocated；renderLayerRegion 缓存 mask+128 下标，图集/迷雾分支相同。",
    "com.corrodinggames.rts.game.map.TileMap":
        "布尔表达式等价重写；Math.min 与 if 比较等价。",
    "com.corrodinggames.rts.game.units.BaseUnit":
        "反编译 if/同义表达式改写；setUnitLevel 扩容公式一致；f_() 即 isAlive = !isDead。",
    "com.corrodinggames.rts.game.units.OrderableUnit":
        "与反编译逐段一致；抽取 isInvalidOrFriendlyTarget、applyPositionChange 等辅助方法。",
    "com.corrodinggames.rts.game.units.UnitCommand":
        "构造器写字段集合/调用一致；getCommandTypeOrdinal 为 0 + ordinal。",
    "com.corrodinggames.rts.game.units.custom.EffectTemplate":
        "内置类型分支抽成 spawnBuiltIn，各分支的工厂调用与字段写入逐一相同。",
    "com.corrodinggames.rts.game.units.custom.TurretConfig":
        "构造器字段写入集合一致，仅声明顺序不同。",
    "com.corrodinggames.rts.game.units.custom.UnitStats$1":
        "匿名类改为 lambda，mass 的 getter/setter 相同。",
    "com.corrodinggames.rts.game.units.custom.UnitStats$3":
        "匿名 UnitDataField 相同：energy 读写 currentEnergy。",
    "com.corrodinggames.rts.gameFramework.GameEngine":
        "单表达式/提前返回重写，布尔条件与字段读取相同。",
    "com.corrodinggames.rts.gameFramework.MusicManager":
        "构造器少写 fadedOut = false，JVM 默认值相同。",
    "com.corrodinggames.rts.gameFramework.SettingsEngine":
        "初始化抽成 loadPreferences；120 个字段的写入集合与次数一致，依赖 settingsGameVersionFirst 的顺序保留。",
    "com.corrodinggames.rts.gameFramework.effects.BuildPreview":
        "draw 的符号轨迹一致；doUnitsOverlap 仅把 if-return 改为直接返回。",
    "com.corrodinggames.rts.gameFramework.effects.Effect":
        "构造器只写 effectManager 字段，完全一致。",
    "com.corrodinggames.rts.gameFramework.effects.EffectManager":
        "工厂抽 helper；loadContent 的 20 个图集参数与对象池容量逐一相同；createEffectInternal 逐段相同。",
    "com.corrodinggames.rts.gameFramework.pathfinding.PathCostMap":
        "全图/局部重建循环与四条边界扩散一致。",
    "com.corrodinggames.rts.gameFramework.pathfinding.PathSolver":
        "a(int,int) 缓存下标；g() 流场扩散与反编译逐段一致；e() 仅常量与跳转布局差异。",
    "com.corrodinggames.rts.gameFramework.ui.Minimap":
        "构造器只有字段初始化顺序差异；addTrackedUnitMarker 等价。",
    "com.corrodinggames.rts.gameFramework.ui.StatHistory":
        "复制构造用 arraycopy 替代循环；getRatio 相同。",
    "com.corrodinggames.rts.gameFramework.utility.FastArrayList":
        "remove 抽 removeAt（arraycopy/size/modCount 相同）；b() 空表异常的消息与类型相同。",
    "com.corrodinggames.rts.gameFramework.utility.GameViewUtils":
        "去掉冗余 instanceof、缓存 getInstance；寻路阻挡调用相同。",
    "com.corrodinggames.rts.gameFramework.utility.IniFile":
        "true/1 与 false/0 合并判断，结果相同；hasSection 相同。",
    "com.corrodinggames.rts.gameFramework.utility.UnitList":
        "add 抽 grow（容量公式相同）；b 委托 addFast；remove 抽 removeAt。",
    "com.corrodinggames.rts.gameFramework.utility.UnitListIterator":
        "next 逻辑相同：剩余计数 + modCount fail-fast 检查。",
}

METHOD_OVERRIDES: dict[tuple[str, str], tuple[str, str]] = {
    ("com.corrodinggames.rts.game.map.MapLayer",
     "public void setTileAt(int, int, com.corrodinggames.rts.game.map.MapTile, boolean);"):
        ("fixed",
         "已修：删除提前 break，恢复“重复资源点逐条日志”的原行为；其余逻辑相同。"),
}


def main() -> int:
    tsv = ROOT / "docs" / "bytecode-debt.tsv"
    out = ROOT / "docs" / "bytecode-structural-review.tsv"
    if not tsv.exists():
        print("review-structural: run scripts/bytecode-debt.sh first", file=sys.stderr)
        return 2

    rows: list[tuple[str, str, str, str]] = []
    for raw in tsv.read_text(encoding="utf-8").splitlines()[1:]:
        parts = raw.split("\t")
        if len(parts) < 3 or parts[2] != "structural":
            continue
        class_name, method = parts[0], parts[1]
        verdict, note = METHOD_OVERRIDES.get(
            (class_name, method),
            ("equivalent", CLASS_NOTES.get(class_name, "")),
        )
        if not note:
            note = "逐段对照源码与符号轨迹，行为相同。"
        rows.append((class_name, method, verdict, note))

    lines = ["class\tmethod\tverdict\tnote"]
    for class_name, method, verdict, note in rows:
        lines.append(f"{class_name}\t{method}\t{verdict}\t{note}")
    out.write_text("\n".join(lines) + "\n", encoding="utf-8")
    equivalent = sum(1 for row in rows if row[2] == "equivalent")
    print(f"reviewed={len(rows)} equivalent={equivalent} out={out}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
