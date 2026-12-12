package com.corrodinggames.rts.game.units.custom;

import com.corrodinggames.rts.game.units.UnitType;
import com.corrodinggames.rts.gameFramework.GameEngine;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.v */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/v.class */
/** 单位类型的延迟引用：解析一次后缓存结果。 */
public class UnitTypeReference {

    /* JADX INFO: renamed from: a */
    String configKey;

    /* JADX INFO: renamed from: b */
    String sectionName;

    /* JADX INFO: renamed from: c */
    String unitTypeName;

    /* JADX INFO: renamed from: d */
    UnitType unitType;
    /** true = 已经解析过单位类型。 */
    boolean resolved;
    /** true = 找不到类型时报错并提示 unitref 前缀。 */
    public boolean required;

    /** 解析单位类型名；失败时按 required 决定错误信息。 */
    public void resolve() throws ConfigParseException {
        if (!this.resolved) {
            this.unitType = CustomUnitConfig.getUnitTypeByName(this.unitTypeName);
            if (this.unitType == null) {
                GameEngine.log("AllUnitTypes: " + CustomUnitConfig.getAllUnitAndTriggerNames());
                if (this.required) {
                    throw new ConfigParseException("Could not find unit type:" + this.unitTypeName + " used on:" + this.configKey + " in section:" + this.sectionName + " (Note: Prefix with 'unitref' if not using a unit type here)");
                }
                throw new ConfigParseException("Could not find unit type:" + this.unitTypeName + " used on:" + this.configKey + " in section:" + this.sectionName);
            }
        }
    }

    /** 解析依赖项；基类没有依赖。 */
    public void resolveDependencies() throws ConfigParseException {
    }

    /** 已解析的单位类型。 */
    public UnitType getUnitType() {
        return this.unitType;
    }

    /** 显示名：已解析时用类型短描述，否则用配置里的名字。 */
    public String getDisplayName() {
        if (this.resolved) {
            if (this.unitType != null) {
                return this.unitType.getUnitTypeDescriptionShort();
            }
            return "(Error: known type is null)";
        }
        return this.unitTypeName;
    }
}
