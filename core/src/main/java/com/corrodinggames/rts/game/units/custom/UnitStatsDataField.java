package com.corrodinggames.rts.game.units.custom;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.aw */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/aw.class */
public abstract class UnitStatsDataField extends CustomUnitDataField {
    public abstract double getValue(UnitStats unitStats);

    public abstract void setValue(UnitStats unitStats, double d);

    public UnitStatsDataField(int i, String str) {
        super(i, str);
    }

    @Override // com.corrodinggames.rts.game.units.custom.CustomUnitDataField
    public double getValue(CustomUnit customUnit, UnitStats unitStats) {
        return getValue(unitStats);
    }

    @Override // com.corrodinggames.rts.game.units.custom.CustomUnitDataField
    public void setValue(CustomUnit customUnit, double d) {
        customUnit.ensureOwnUnitStats();
        setValue(customUnit.y, d);
    }

    @Override // com.corrodinggames.rts.game.units.custom.CustomUnitDataField
    public boolean isInstanceField() {
        return false;
    }
}
