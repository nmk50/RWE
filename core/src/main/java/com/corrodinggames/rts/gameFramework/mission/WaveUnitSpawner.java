package com.corrodinggames.rts.gameFramework.mission;

import com.corrodinggames.rts.game.units.UnitType;

/**
 * 波次生成器里的一项“单位类型 + 难度倍率”。
 *
 * <p>属于某个 {@link MissionEngine}；合成外部类引用保留原版结构。
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.n.k */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/n/k.class */
class WaveUnitSpawner {

    /** 要生成的单位类型。 */
    UnitType unitType;

    /** 难度对数量的放大系数，默认 1。 */
    float difficultyMultiplier = 1.0f;

    /** 所属任务引擎（合成外部类引用，原版字段名 {@code c}）。 */
    final MissionEngine missionEngine;

    WaveUnitSpawner(MissionEngine missionEngine) {
        this.missionEngine = missionEngine;
    }
}
