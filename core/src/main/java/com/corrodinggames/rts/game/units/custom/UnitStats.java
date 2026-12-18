package com.corrodinggames.rts.game.units.custom;

import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.network.GameInputStream;
import com.corrodinggames.rts.gameFramework.network.GameOutputStream;
import com.corrodinggames.rts.gameFramework.utility.IniFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.function.ObjDoubleConsumer;
import java.util.function.ToDoubleFunction;

/**
 * 可被脚本/模组动态修改的单位数值面板。
 * <p>
 * 每个字段都通过 {@link CustomUnitDataField} 注册，注册表提供三件事：
 * <ul>
 *   <li>按名字查字段（用于 ini 的 {@code setUnitData} 等配置）；</li>
 *   <li>按 id 查字段（用于网络同步的增量序列化）；</li>
 *   <li>把"当前值"与"模板值"逐项比较，只在有差异时下发/应用。</li>
 * </ul>
 * 字段分两类：
 * <ul>
 *   <li><b>stats 字段</b>（{@link UnitStatsDataField}）—— 存在模板里，多个单位共享；</li>
 *   <li><b>实例字段</b>（{@link UnitDataField}）—— 例如 hp/shield/energy，直接读写单位实例，
 *       这类字段不参与 {@link #t} 表（该表只含 stats 字段）。</li>
 * </ul>
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.as */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/as.class */
public class UnitStats implements Cloneable {

    /** 是否已被克隆/派生（派生实例不再视为模板默认值）。 */
    public boolean a;

    // ------------------------------------------------------------------
    // 一、数值字段
    // ------------------------------------------------------------------

    /** 质量（影响碰撞与冲击）。 */
    public float mass;

    /** 最大生命与最大能量。 */
    public int maxHp;
    public float maxEnergy;

    /** 射击间隔倍率（越大越慢）。 */
    public float shootDelayMultiplier = 1.0f;

    /** 射击伤害倍率。 */
    public float shootDamageMultiplier = 1.0f;

    /** 最大护盾与护盾回复速率。 */
    public int maxShield;
    public float shieldRegen;

    /** 最大攻击射程。 */
    public float maxAttackRange;

    /** 移动速度与最大转向速度。 */
    public float moveSpeed;
    public float maxTurnSpeed;

    /** 护甲（减伤）。 */
    public float armour;

    /** 是否对敌人可见（隐匿单位设为 false）。 */
    public boolean isVisibleToEnemies;

    /** 战争迷雾视野格数。 */
    public int fogOfWarSightRange;

    /** 纳米修复/建造范围。 */
    public int nanoRange;

    /** 自我修复速率。 */
    public float selfRegenRate;

    /** 目标高度（用于瞄准空中单位）。 */
    public float targetHeight;

    /** 纳米工厂生产速度。 */
    public float nanoFactorySpeed;

    // ------------------------------------------------------------------
    // 二、字段注册表
    // ------------------------------------------------------------------

    /** 全部字段（按注册顺序，id 即注册序号）。 */
    static LinkedHashMap<String, CustomUnitDataField> s = new LinkedHashMap();

    /** 只含 stats 字段的子集（实例字段不参与模板比较与同步）。 */
    static LinkedHashMap<String, CustomUnitDataField> t;

    public UnitStats(boolean isDerived) {
        this.a = isDerived;
    }

    /** 创建一个可缓存的脚本写入器（用于 {@code setUnitData} 表达式）。 */
    public static VariableScope.CachedWriter createDataWriter(String expression, CustomUnitConfig unitConfig, String section, String key) {
        try {
            return VariableScope.CachedWriter.create(expression, new CustomDataWriterFactory(unitConfig));
        } catch (ConfigParseException e) {
            throw new RuntimeException("[" + section + "]" + key + ": " + e.getMessage(), e);
        }
    }

    /** 克隆并标记为派生实例。 */
    /* JADX INFO: renamed from: a, reason: merged with bridge method [inline-methods] */
    public UnitStats clone() {
        try {
            UnitStats copy = (UnitStats) super.clone();
            copy.a = false;
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException(e);
        }
    }

    /** 注册一个字段（键为字段名的小写形式）。 */
    static void registerField(LinkedHashMap registry, CustomUnitDataField field) {
        registry.put(field.b, field);
    }

    /**
     * 以 getter/setter 快速注册一个 stats 字段。
     * 转换统一在 setter 里完成（float/int 由 lambda 自行截断）。
     */
    private static UnitStatsDataField field(String key, ToDoubleFunction<UnitStats> getter, ObjDoubleConsumer<UnitStats> setter) {
        return new UnitStatsDataField(s.size(), key) {
            @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
            public double getValue(UnitStats unitStats) {
                return getter.applyAsDouble(unitStats);
            }

            @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
            public void setValue(UnitStats unitStats, double value) {
                setter.accept(unitStats, value);
            }
        };
    }

    static {
        // ---- 普通 stats 字段 ----
        registerField(s, field("mass", stats -> stats.mass, (stats, value) -> stats.mass = (float) value));
        registerField(s, field("maxenergy", stats -> stats.maxEnergy, (stats, value) -> stats.maxEnergy = (float) value));

        // 实例字段：能量（读写单位当前能量）
        registerField(s, new UnitDataField(s.size(), "energy") {
            @Override // com.corrodinggames.rts.game.units.custom.UnitDataField
            public double getValue(CustomUnit unit) {
                return unit.currentEnergy;
            }

            @Override // com.corrodinggames.rts.game.units.custom.UnitDataField
            public void setRawValue(CustomUnit unit, double value) {
                unit.currentEnergy = (float) value;
            }

            @Override // com.corrodinggames.rts.game.units.custom.UnitDataField, com.corrodinggames.rts.game.units.custom.CustomUnitDataField
            public void setValue(CustomUnit unit, double value) {
                super.setValue(unit, value);
                unit.currentEnergy = (float) value;
            }
        });

        // 最大生命：除了写模板，还要同步单位当前最大血量
        registerField(s, new MaxHpField(s.size(), "maxhp"));

        // 实例字段：生命（写值时走 o()，会连带处理血量夹取与死亡判定）
        registerField(s, new UnitDataField(s.size(), "hp") {
            @Override // com.corrodinggames.rts.game.units.custom.UnitDataField
            public double getValue(CustomUnit unit) {
                return unit.currentHealth;
            }

            @Override // com.corrodinggames.rts.game.units.custom.UnitDataField
            public void setRawValue(CustomUnit unit, double value) {
                unit.currentHealth = (float) value;
            }

            @Override // com.corrodinggames.rts.game.units.custom.UnitDataField, com.corrodinggames.rts.game.units.custom.CustomUnitDataField
            public void setValue(CustomUnit unit, double value) {
                super.setValue(unit, value);
                unit.setCurrentHealth((float) value);
            }
        });

        // 最大护盾：同时写入单位的能量上限字段
        registerField(s, new MaxShieldField(s.size(), "maxshield"));

        // 实例字段：当前护盾
        registerField(s, new UnitDataField(s.size(), "shield") {
            @Override // com.corrodinggames.rts.game.units.custom.UnitDataField
            public double getValue(CustomUnit unit) {
                return unit.shield;
            }

            @Override // com.corrodinggames.rts.game.units.custom.UnitDataField
            public void setRawValue(CustomUnit unit, double value) {
                unit.shield = (float) value;
            }

            @Override // com.corrodinggames.rts.game.units.custom.UnitDataField, com.corrodinggames.rts.game.units.custom.CustomUnitDataField
            public void setValue(CustomUnit unit, double value) {
                super.setValue(unit, value);
                unit.shield = (float) value;
            }
        });

        registerField(s, field("shieldregen", stats -> stats.shieldRegen, (stats, value) -> stats.shieldRegen = (float) value));
        registerField(s, field("armour", stats -> stats.armour, (stats, value) -> stats.armour = (float) value));
        registerField(s, field("maxattackrange", stats -> stats.maxAttackRange, (stats, value) -> stats.maxAttackRange = (float) value));

        // 射击间隔倍率：改完后要重新夹取各转向层的角度
        registerField(s, new ShootDelayMultiplierField(s.size(), "shootdelaymultiplier"));

        registerField(s, field("shootdamagemultiplier", stats -> stats.shootDamageMultiplier, (stats, value) -> stats.shootDamageMultiplier = (float) value));
        registerField(s, field("movespeed", stats -> stats.moveSpeed, (stats, value) -> stats.moveSpeed = (float) value));
        registerField(s, field("maxturnspeed", stats -> stats.maxTurnSpeed, (stats, value) -> stats.maxTurnSpeed = (float) value));

        // 视野：变大后需要重算迷雾覆盖
        registerField(s, new FogOfWarSightRangeField(s.size(), "fogofwarsightrange"));

        registerField(s, field("nanorange", stats -> stats.nanoRange, (stats, value) -> stats.nanoRange = (int) value));
        registerField(s, field("selfregenrate", stats -> stats.selfRegenRate, (stats, value) -> stats.selfRegenRate = (float) value));
        registerField(s, field("targetHeight", stats -> stats.targetHeight, (stats, value) -> stats.targetHeight = (float) value));
        registerField(s, field("nanoFactorySpeed", stats -> stats.nanoFactorySpeed, (stats, value) -> stats.nanoFactorySpeed = (float) value));

        // ---- 构建 stats 专用子表 ----
        t = new LinkedHashMap();
        for (String key : s.keySet()) {
            if (!key.equals(key.toLowerCase(Locale.ROOT))) {
                throw new RuntimeException(key);
            }
            CustomUnitDataField dataField = (CustomUnitDataField) s.get(key);
            if (!dataField.isInstanceField()) {
                t.put(key, dataField);
            }
        }
    }

    /** 最大生命字段：写模板值后同步单位的 maxHealth。 */
    private static class MaxHpField extends UnitStatsDataField {
        MaxHpField(int id, String key) {
            super(id, key);
        }

        @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
        public double getValue(UnitStats unitStats) {
            return unitStats.maxHp;
        }

        @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
        public void setValue(UnitStats unitStats, double value) {
            unitStats.maxHp = (int) value;
        }

        @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField, com.corrodinggames.rts.game.units.custom.CustomUnitDataField
        public void setValue(CustomUnit unit, double value) {
            super.setValue(unit, value);
            unit.maxHealth = (float) value;
        }
    }

    /** 最大护盾字段：写模板值后同步单位的 unitEnergyMax。 */
    private static class MaxShieldField extends UnitStatsDataField {
        MaxShieldField(int id, String key) {
            super(id, key);
        }

        @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
        public double getValue(UnitStats unitStats) {
            return unitStats.maxShield;
        }

        @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
        public void setValue(UnitStats unitStats, double value) {
            unitStats.maxShield = (int) value;
        }

        @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField, com.corrodinggames.rts.game.units.custom.CustomUnitDataField
        public void setValue(CustomUnit unit, double value) {
            super.setValue(unit, value);
            unit.unitEnergyMax = (float) value;
        }
    }

    /** 射击间隔倍率字段：写模板值后重新夹取转向层角度。 */
    private static class ShootDelayMultiplierField extends UnitStatsDataField {
        ShootDelayMultiplierField(int id, String key) {
            super(id, key);
        }

        @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
        public double getValue(UnitStats unitStats) {
            return unitStats.shootDelayMultiplier;
        }

        @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
        public void setValue(UnitStats unitStats, double value) {
            unitStats.shootDelayMultiplier = (float) value;
        }

        @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField, com.corrodinggames.rts.game.units.custom.CustomUnitDataField
        public void setValue(CustomUnit unit, double value) {
            super.setValue(unit, value);
            unit.clampMovementLevelRotations();
        }
    }

    /** 视野字段：视野变大且当前未在重算时，请求一次迷雾重算。 */
    private static class FogOfWarSightRangeField extends UnitStatsDataField {
        FogOfWarSightRangeField(int id, String key) {
            super(id, key);
        }

        @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
        public double getValue(UnitStats unitStats) {
            return unitStats.fogOfWarSightRange;
        }

        @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
        public void setValue(UnitStats unitStats, double value) {
            unitStats.fogOfWarSightRange = (int) value;
        }

        @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField, com.corrodinggames.rts.game.units.custom.CustomUnitDataField
        public void setValue(CustomUnit unit, double value) {
            int previousSightRange = unit.getVisionRadiusTiles();
            super.setValue(unit, value);
            if (unit.getVisionRadiusTiles() > previousSightRange && !unit.needsRecalculation) {
                unit.c(false);
            }
        }
    }

    /** 返回一份独立副本（标记为派生，不污染模板）。 */
    public UnitStats copy() {
        UnitStats copy = clone();
        copy.a = false;
        return copy;
    }

    /** 按数字 id 查字段（网络同步用）。 */
    public static CustomUnitDataField getFieldById(int id) {
        for (CustomUnitDataField dataField : s.values()) {
            if (id == dataField.a) {
                return dataField;
            }
        }
        return null;
    }

    /**
     * 把一组字段从 source 同步到 target：仅对值有变化的字段写入，并让单位标记为脏。
     */
    public static void applyFieldChanges(CustomUnit unit, UnitStats targetStats, CustomUnitDataField[] dataFields) {
        for (CustomUnitDataField dataField : dataFields) {
            double currentValue = dataField.getValue(unit, unit.y);
            double targetValue = dataField.getValue(unit, targetStats);
            if (currentValue != targetValue) {
                unit.ensureOwnUnitStats();
                dataField.setValue(unit, targetValue);
            }
        }
    }

    /**
     * 单位切换到另一份 stats（例如升级/变身）时，把所有有差异的字段应用到单位。
     * 若目标就是模板本身的 stats，则无需处理。
     */
    public static void applyNewStats(CustomUnit unit, UnitStats newStats, CustomUnitConfig unitConfig) {
        if (newStats == unitConfig.unitStats) {
            return;
        }
        Iterator keyIterator = t.keySet().iterator();
        while (keyIterator.hasNext()) {
            CustomUnitDataField dataField = (CustomUnitDataField) t.get((String) keyIterator.next());
            double oldValue = dataField.getValue(unit, unitConfig.unitStats);
            double newValue = dataField.getValue(unit, newStats);
            if (oldValue != newValue) {
                unit.ensureOwnUnitStats();
                dataField.setValue(unit, newValue);
            }
        }
    }

    /**
     * 增量序列化：先写"是否等于模板"，不等时写字段数量，再逐项写
     * (字段 id, 新值, 旧值)。旧值留给接收端做一致性校验。
     */
    public static void writeChanges(UnitStats stats, CustomUnit unit, GameOutputStream gameOutputStream) throws IOException {
        CustomUnitConfig unitConfig = unit.unitConfig;
        if (stats == unitConfig.unitStats) {
            gameOutputStream.writeBoolean(true);
            return;
        }
        gameOutputStream.writeBoolean(false);

        // 第一遍：统计差异字段数
        short changedFieldCount = 0;
        Iterator keyIterator = t.keySet().iterator();
        while (keyIterator.hasNext()) {
            CustomUnitDataField dataField = (CustomUnitDataField) t.get((String) keyIterator.next());
            if (dataField.getValue(unit, unitConfig.unitStats) != dataField.getValue(unit, stats)) {
                changedFieldCount = (short) (changedFieldCount + 1);
            }
        }
        gameOutputStream.writeShort(changedFieldCount);

        // 第二遍：写差异字段
        int writtenCount = 0;
        Iterator writeIterator = t.keySet().iterator();
        while (writeIterator.hasNext()) {
            CustomUnitDataField dataField = (CustomUnitDataField) t.get((String) writeIterator.next());
            double templateValue = dataField.getValue(unit, unitConfig.unitStats);
            double currentValue = dataField.getValue(unit, stats);
            if (templateValue != currentValue) {
                writtenCount++;
                if (changedFieldCount < writtenCount) {
                    throw new IOException("numberOfChangedFields>fieldsWritten: " + ((int) changedFieldCount) + ">" + writtenCount);
                }
                gameOutputStream.writeShort((short) dataField.a);
                gameOutputStream.writeDouble(currentValue);
                gameOutputStream.writeDouble(templateValue);
            }
        }
    }

    /** 读取增量字段并应用；第二个 double（模板旧值）只读取不校验。 */
    public static void readChanges(CustomUnit unit, GameInputStream gameInputStream, int unusedProtocol) throws IOException {
        if (gameInputStream.readBoolean()) {
            return;
        }
        short changedFieldCount = gameInputStream.readShortValue();
        for (int index = 0; index < changedFieldCount; index++) {
            short fieldId = gameInputStream.readShortValue();
            double value = gameInputStream.readDouble();
            gameInputStream.readDouble();
            CustomUnitDataField dataField = getFieldById(fieldId);
            if (dataField == null) {
                throw new IOException("Field " + ((int) fieldId) + " doesn't exist");
            }
            unit.ensureOwnUnitStats();
            dataField.setValue(unit, value);
        }
    }

    /** 从 ini 读取字段名列表（逗号分隔），错误信息带段名/键名。 */
    public static CustomUnitDataField[] parseFieldListFromIni(IniFile ini, String section, String key, CustomUnitDataField[] defaultValue) {
        try {
            return parseFieldList(ini.getString(section, key, null), defaultValue);
        } catch (RuntimeException e) {
            throw new RuntimeException("[" + section + "]" + key + ": " + e.getMessage(), e);
        }
    }

    /** 按名字解析字段列表；未知名字会列出全部合法值。 */
    public static CustomUnitDataField[] parseFieldList(String fieldNames, CustomUnitDataField[] defaultValue) {
        if (fieldNames == null) {
            return defaultValue;
        }
        ArrayList<CustomUnitDataField> parsedFields = new ArrayList();
        for (String rawName : Utility.splitByChar(fieldNames, ',')) {
            String name = rawName.trim().toLowerCase(Locale.ROOT);
            CustomUnitDataField dataField = (CustomUnitDataField) t.get(name);
            if (parsedFields.contains(dataField)) {
                throw new RuntimeException("Value: " + name + " is repeated");
            }
            if (dataField == null) {
                String validValues = VariableScope.nullOrMissingString;
                for (String validName : t.keySet()) {
                    if (!validValues.equals(VariableScope.nullOrMissingString)) {
                        validValues = validValues + ", ";
                    }
                    validValues = validValues + validName;
                }
                throw new RuntimeException("Unknown value: " + name + " (Expected: "
                        + Utility.truncateWithEllipsis(validValues, 100) + ")");
            }
            parsedFields.add(dataField);
        }
        return parsedFields.toArray(new CustomUnitDataField[0]);
    }
}
