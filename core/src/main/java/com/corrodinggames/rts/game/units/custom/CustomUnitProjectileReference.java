package com.corrodinggames.rts.game.units.custom;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.x */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/x.class */
public class CustomUnitProjectileReference extends CustomUnitTypeReference {

    /* JADX INFO: renamed from: g */
    String projectileName;

    /* JADX INFO: renamed from: h */
    CustomProjectileTemplate projectile;

    @Override
    // com.corrodinggames.rts.game.units.custom.CustomUnitTypeReference, com.corrodinggames.rts.game.units.custom.UnitTypeReference
    public void resolve() {
    }

    @Override // com.corrodinggames.rts.game.units.custom.UnitTypeReference
    public void resolveDependencies() throws ConfigParseException {
        super.resolve();
        this.projectile = getUnitType().findProjectileTemplateByName(this.projectileName);
        if (this.projectile == null) {
            throw new ConfigParseException("Could not find projectile:" + this.projectileName + " on unit target:" + getDisplayName() + " used on:" + this.configKey + " in section:" + this.sectionName);
        }
    }

    public CustomProjectileTemplate f() {
        return this.projectile;
    }
}
