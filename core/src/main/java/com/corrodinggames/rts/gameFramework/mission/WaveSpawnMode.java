package com.corrodinggames.rts.gameFramework.mission;

/**
 * 胜利条件的检查范围，同时决定哪些单位算“还存在”。
 *
 * <ul>
 *   <li>{@code none}：不检查；</li>
 *   <li>{@code allUnitsAndBuildings}：任何单位或建筑；</li>
 *   <li>{@code allBuildings}：所有建筑；</li>
 *   <li>{@code mainBuildings}：主建筑（不含炮塔和资源点）；</li>
 *   <li>{@code commandCenter}：指挥中心或可被攻击的目标；</li>
 *   <li>{@code noConstructionOrTech}：可移动单位和高级建筑；</li>
 *   <li>{@code requiredObjectives}：只看任务目标触发器。</li>
 * </ul>
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.n.l */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/n/l.class */
enum WaveSpawnMode {
    none,
    allUnitsAndBuildings,
    allBuildings,
    mainBuildings,
    commandCenter,
    noConstructionOrTech,
    requiredObjectives
}
