package com.corrodinggames.rts.game.units.custom;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.ax */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/ax.class */
public abstract class UnitDataField extends CustomUnitDataField {
    public abstract double getValue(CustomUnit customUnit);

    public abstract void setRawValue(CustomUnit customUnit, double d);

    public UnitDataField(int i, String str) {
        super(i, str);
    }

    @Override // com.corrodinggames.rts.game.units.custom.CustomUnitDataField
    public double getValue(CustomUnit customUnit, UnitStats unitStats) {
        return getValue(customUnit);
    }

    @Override // com.corrodinggames.rts.game.units.custom.CustomUnitDataField
    public void setValue(CustomUnit customUnit, double d) {
        customUnit.ensureOwnUnitStats();
        setRawValue(customUnit, d);
    }

    @Override // com.corrodinggames.rts.game.units.custom.CustomUnitDataField
    public boolean isInstanceField() {
        return true;
    }
}
