package com.corrodinggames.rts.game.units.custom;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.a */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/a.class */
/** 动画关键帧：时间、数值和预计算的插值系数。 */
class CustomUnitData implements Comparable<CustomUnitData> {

    /* JADX INFO: renamed from: a */
    /** 关键帧时间。 */
    public float value;
    /** 关键帧数值。 */
    public float frameValue;
    /** 与上一帧时间差的倒数。 */
    public float inverseDuration;
    /** 与上一帧的数值差。 */
    public float valueDelta;

    public CustomUnitData(float f, float f2) {
        this.value = f;
        this.frameValue = f2;
    }

    @Override // java.lang.Comparable
    /* JADX INFO: renamed from: a, reason: merged with bridge method [inline-methods] */
    public int compareTo(CustomUnitData customUnitData) {
        if (this.value == customUnitData.value) {
            return 0;
        }
        return this.value > customUnitData.value ? 1 : -1;
    }
}
