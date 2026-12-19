package com.corrodinggames.rts.game.units.custom;

import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.gameFramework.GameObject;
import com.corrodinggames.rts.gameFramework.effects.Effect;

import java.util.ArrayList;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.z */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/z.class */
/** 效果名字列表；可以重复生成同一效果。 */
public class CustomUnitSpawnList {

    /* JADX INFO: renamed from: a */
    public String rawSpawnListString;

    /* JADX INFO: renamed from: b */
    public EffectTemplate[] spawnItems;

    /* JADX INFO: renamed from: c */
    final /* synthetic */ CustomUnitConfig customUnitConfig;

    /** 是否有可生成的效果。 */
    public boolean hasItems() {
        return (this.spawnItems == null || this.spawnItems.length == 0) ? false : true;
    }

    /** 是否已解析且非空。 */
    public boolean isPresent() {
        return this.spawnItems != null && (this.spawnItems.length != 0 || this.spawnItems == CustomUnitConfig.noneSpawnItems);
    }

    CustomUnitSpawnList(CustomUnitConfig customUnitConfig, String str) {
        this.customUnitConfig = customUnitConfig;
        this.rawSpawnListString = str;
        customUnitConfig.spawnLists.add(this);
    }

    /** 解析名字列表，支持 * 数量。 */
    public void resolveItems() throws ConfigParseException {
        if (this.rawSpawnListString == null || this.rawSpawnListString.equals(VariableScope.nullOrMissingString)) {
            this.spawnItems = CustomUnitConfig.emptySpawnItems;
            return;
        }
        if (this.rawSpawnListString.equalsIgnoreCase("NONE")) {
            this.spawnItems = CustomUnitConfig.noneSpawnItems;
            return;
        }
        ArrayList arrayList = new ArrayList();
        for (String str : this.rawSpawnListString.split(",")) {
            String[] strArrSplit = str.trim().split("\\*");
            String str2 = strArrSplit[0];
            int i = 1;
            if (strArrSplit.length >= 2) {
                i = Integer.parseInt(strArrSplit[1]);
            }
            EffectTemplate effectTemplateResolveEffect = this.customUnitConfig.resolveEffect(str2);
            for (int i2 = 0; i2 < i; i2++) {
                arrayList.add(effectTemplateResolveEffect);
            }
        }
        this.spawnItems = (EffectTemplate[]) arrayList.toArray(CustomUnitConfig.emptySpawnItems);
    }

    /** 在位置生成效果。 */
    public Effect spawn(float f, float f2, float f3, float f4, GameObject gameObject) {
        return spawn(f, f2, f3, f4, gameObject, 0, (short) 0);
    }

    /** 生成效果并返回第一个非空结果。 */
    public Effect spawn(float f, float f2, float f3, float f4, GameObject gameObject, int i, short s) {
        Effect effect = null;
        for (EffectTemplate effectTemplate : this.spawnItems) {
            Effect effectA = effectTemplate.spawnEffect(f, f2, f3, f4, gameObject, i, s);
            if (effectA != null && effect == null) {
                effect = effectA;
            }
        }
        return effect;
    }
}
