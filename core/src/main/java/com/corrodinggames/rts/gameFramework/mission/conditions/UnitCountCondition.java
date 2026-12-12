package com.corrodinggames.rts.gameFramework.mission.conditions;

import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.map.MapLoadException;
import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.OrderableUnit;
import com.corrodinggames.rts.game.units.UnitType;
import com.corrodinggames.rts.game.units.UnitTypeEnum;
import com.corrodinggames.rts.game.units.custom.AnimationTag;
import com.corrodinggames.rts.game.units.custom.ConfigParseException;
import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.gameFramework.mission.MapTrigger;

/**
 * 统计符合条件的单位数量，并判断是否落在 {@code [minUnits, maxUnits]} 内。
 *
 * <p>每种过滤选项对应一个地图 ini 键：
 * <ul>
 *   <li>{@code onlyBuildings} / {@code onlyMainBuildings}</li>
 *   <li>{@code onlyIdle} / {@code onlyBuilders} / {@code onlyEmptyQueue}</li>
 *   <li>{@code onlyAttack} / {@code onlyAttackAir} / {@code onlyOnResourcePool}</li>
 *   <li>{@code onlyTechLevel} / {@code onlyWithTag} / {@code onlyIfEmpty}</li>
 * </ul>
 *
 * <p>字段名按配置键命名，避免把 {@code includeIncomplete} 误解成“必须活着”。
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.n.a.c */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/n/a/c.class */
public class UnitCountCondition extends TriggerCondition {

    /** 上限；null 表示不限。 */
    Integer maxCount;

    /** 下限；默认 0（配置了 maxUnits 时）或 1。 */
    Integer minCount;

    /** 只统计该队伍；null 表示所有队伍。 */
    PlayerTeam teamFilter;

    /** 只统计该类型；null 表示所有类型。 */
    UnitType unitTypeFilter;

    /** {@code onlyBuildings}。 */
    boolean onlyBuildings;

    /** {@code onlyIdle}。 */
    boolean onlyIdle;

    /** {@code onlyMainBuildings}。 */
    boolean onlyMainBuildings;

    /** {@code onlyOnResourcePool}。 */
    boolean onlyOnResourcePool;

    /** {@code onlyEmptyQueue}。 */
    boolean onlyEmptyQueue;

    /** {@code onlyBuilders}。 */
    boolean onlyBuilders;

    /** {@code onlyTechLevel}；-1 表示不限。 */
    int onlyTechLevel;

    /** {@code onlyAttack}。 */
    boolean onlyAttack;

    /** {@code onlyAttackAir}。 */
    boolean onlyAttackAir;

    /** {@code onlyIfEmpty}。 */
    boolean onlyIfEmpty;

    /** {@code onlyWithTag}；null 表示不限。 */
    AnimationTag requiredTag;

    /**
     * {@code includeIncomplete}：为 true 时连未完成/已死亡单位也计入。
     * 注意它不是“必须活着”，和字段旧名 {@code requireAlive} 的含义相反。
     */
    boolean includeIncomplete;

    /** 读取条件配置；未配置 min/max 时默认至少 1 个单位。 */
    public static UnitCountCondition d(MapTrigger mapTrigger) throws MapLoadException {
        UnitCountCondition condition = new UnitCountCondition();
        condition.maxCount = mapTrigger.getInteger("maxUnits");
        int defaultMin = condition.maxCount != null ? 0 : 1;
        condition.minCount = mapTrigger.getInt("minUnits", defaultMin);
        condition.teamFilter = mapTrigger.getTeam();

        UnitType unitType = null;
        String unitTypeName = mapTrigger.getDescription("unitType");
        if (unitTypeName != null) {
            unitType = UnitTypeEnum.getUnitTypeByName(unitTypeName);
            if (unitType == null) {
                mapTrigger.reportError("Cound not find unitType:" + unitTypeName);
            }
        }
        condition.unitTypeFilter = unitType;

        condition.onlyBuildings = mapTrigger.getBoolean("onlybuildings", "onlyBuildings", false);
        condition.onlyMainBuildings = mapTrigger.getBoolean("onlyMainBuildings", false);
        condition.onlyOnResourcePool = mapTrigger.getBoolean("onlyOnResourcePool", false);
        condition.onlyIdle = mapTrigger.getBoolean("onlyidle", "onlyIdle", false);
        condition.onlyTechLevel = mapTrigger.getInt("onlyTechLevel", -1);
        condition.onlyBuilders = mapTrigger.getBoolean("onlyBuilders", false);
        condition.onlyEmptyQueue = mapTrigger.getBoolean("onlyEmptyQueue", false);
        condition.onlyAttack = mapTrigger.getBoolean("onlyAttack", false);
        condition.onlyAttackAir = mapTrigger.getBoolean("onlyAttackAir", false);
        condition.onlyIfEmpty = mapTrigger.getBoolean("onlyIfEmpty", false);

        String tagName = mapTrigger.getDescription("onlyWithTag");
        if (tagName != null && !tagName.equals(VariableScope.nullOrMissingString)) {
            try {
                condition.requiredTag = AnimationTag.b(tagName);
            } catch (ConfigParseException e) {
                throw new MapLoadException(e.getMessage());
            }
        }
        condition.includeIncomplete = mapTrigger.getBoolean("includeIncomplete", false);
        return condition;
    }

    @Override // com.corrodinggames.rts.gameFramework.mission.conditions.TriggerCondition
    public boolean b(MapTrigger mapTrigger) {
        return e(mapTrigger);
    }

    /** 统计所有通过过滤的单位，再检查数量区间。 */
    public boolean e(MapTrigger mapTrigger) {
        int count = 0;
        BaseUnit[] units = BaseUnit.bE.a();
        int size = BaseUnit.bE.size();
        for (int index = 0; index < size; index++) {
            BaseUnit unit = units[index];
            if (!isCandidate(unit, mapTrigger)) {
                continue;
            }
            OrderableUnit orderableUnit = (OrderableUnit) unit;
            if (matchesOptionalFilters(unit, orderableUnit)) {
                count++;
            }
        }
        return count >= this.minCount.intValue()
                && (this.maxCount == null || count <= this.maxCount.intValue());
    }

    /** 队伍、类型、运输状态与地图触发器自身的单位过滤。 */
    private boolean isCandidate(BaseUnit unit, MapTrigger mapTrigger) {
        if (this.teamFilter != null && unit.team != this.teamFilter) {
            return false;
        }
        if (!(unit instanceof OrderableUnit)) {
            return false;
        }
        if (unit.transportContainer != null) {
            return false;
        }
        if (!mapTrigger.containsUnit(unit)) {
            return false;
        }
        return this.unitTypeFilter == null || unit.getUnitType() == this.unitTypeFilter;
    }

    /** 逐项检查只允许某类单位的可选过滤；任一项不满足就排除。 */
    private boolean matchesOptionalFilters(BaseUnit unit, OrderableUnit orderableUnit) {
        if (!this.includeIncomplete && !unit.isAlive()) {
            return false;
        }
        if (this.onlyAttack && !unit.canAttack()) {
            return false;
        }
        if (this.onlyAttackAir && !(unit.canAttack() && orderableUnit.canAttackFlyingUnits())) {
            return false;
        }
        if (this.onlyBuildings && !unit.isBuildingInstance()) {
            return false;
        }
        if (this.onlyMainBuildings && !(unit.isBuildingInstance() && unit.canBuildUnits())) {
            return false;
        }
        if (this.onlyOnResourcePool && !unit.getUnitType().isPlaceOnlyOnResPool()) {
            return false;
        }
        if (this.onlyBuilders && !unit.canMove()) {
            return false;
        }
        if (this.onlyIdle && !orderableUnit.hasNoCurrentWaypoint()) {
            return false;
        }
        if (this.onlyEmptyQueue && orderableUnit.a((AnimationTag) null) > 0) {
            return false;
        }
        if (this.onlyTechLevel != -1 && unit.getUpgradeLevel() != this.onlyTechLevel) {
            return false;
        }
        if (this.requiredTag != null && !AnimationTag.a(this.requiredTag, unit.getTags())) {
            return false;
        }
        return !this.onlyIfEmpty || orderableUnit.getTransportedUnitCount() <= 0;
    }
}
