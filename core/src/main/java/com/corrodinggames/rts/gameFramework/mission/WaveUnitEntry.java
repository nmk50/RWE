package com.corrodinggames.rts.gameFramework.mission;

import com.corrodinggames.rts.game.units.UnitType;

/**
 * 波次中的一种单位及其数量。
 *
 * <p>同一类型在 {@link WaveUnitGroup} 里只保留一个条目，重复添加会累加 {@link #count}。
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.n.j */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/n/j.class */
class WaveUnitEntry {

    /** 单位类型。 */
    UnitType unitType;

    /** 本波生成数量。 */
    int count = 1;

    /** 所属波次组（合成外部类引用，原版字段名 {@code c}）。 */
    final WaveUnitGroup ownerGroup;

    WaveUnitEntry(WaveUnitGroup ownerGroup) {
        this.ownerGroup = ownerGroup;
    }
}
