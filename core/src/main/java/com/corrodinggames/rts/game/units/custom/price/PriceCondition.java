package com.corrodinggames.rts.game.units.custom.price;

import com.corrodinggames.rts.game.units.BaseUnit;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.d.a */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/d/a.class */
public abstract class PriceCondition {
    public abstract void pay(BaseUnit baseUnit);

    public abstract boolean canAfford(BaseUnit baseUnit);

    public abstract void pay(BaseUnit baseUnit, double d);

    public abstract boolean canAfford(BaseUnit baseUnit, double d);

    public boolean tryPay(BaseUnit baseUnit) {
        if (canAfford(baseUnit)) {
            pay(baseUnit);
            return true;
        }
        return false;
    }

    public boolean tryPay(BaseUnit baseUnit, double d) {
        if (canAfford(baseUnit, d)) {
            pay(baseUnit, d);
            return true;
        }
        return false;
    }
}
