package com.corrodinggames.rts.gameFramework.mission;

import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.ai.AIController;
import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.UnitType;
import com.corrodinggames.rts.game.units.custom.CustomUnitConfig;
import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.utility.FastArrayList;

/**
 * 一波敌人的单位清单与生成逻辑。
 *
 * <p>同一类型只保留一个条目（数量累加）。生成时所有单位都归到 1 号队伍，
 * 并围绕指定坐标用确定性随机数散开；每个类型的第一个单位会加进小地图追踪列表。
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.n.i */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/n/i.class */
class WaveUnitGroup {

    /** 是否为 Boss 波。 */
    boolean isBossWave;

    /** 单位条目。 */
    FastArrayList<WaveUnitEntry> entries = new FastArrayList();

    /** 所属任务引擎（合成外部类引用，原版字段名 {@code c}）。 */
    final MissionEngine missionEngine;

    WaveUnitGroup(MissionEngine missionEngine) {
        this.missionEngine = missionEngine;
    }

    /** 添加单位；自定义单位会先解析成实际使用的类型。 */
    public void addUnit(UnitType unitType, int count) {
        UnitType resolvedType = CustomUnitConfig.c(unitType);
        if (resolvedType != null) {
            unitType = resolvedType;
        }
        mergeUnit(unitType, count);
    }

    /** 按类型合并数量；类型不存在时新建条目。 */
    public void mergeUnit(UnitType unitType, int count) {
        for (WaveUnitEntry entry : this.entries) {
            if (entry.unitType == unitType) {
                entry.count += count;
                return;
            }
        }
        WaveUnitEntry entry = new WaveUnitEntry(this);
        entry.unitType = unitType;
        entry.count = count;
        this.entries.add(entry);
    }

    /** 在 {@code (centerX, centerY)} 周围生成整组单位。 */
    public void spawnAt(float centerX, float centerY) {
        GameEngine gameEngine = GameEngine.getInstance();
        int randomIndex = 0;
        PlayerTeam waveTeam = PlayerTeam.getTeamById(1);
        if (waveTeam == null) {
            GameEngine.log("Warning: Creating missing wave team AI");
            waveTeam = new AIController(1);
            waveTeam.teamColorId = 100;
            waveTeam.isTeamObserver = true;
        }
        for (WaveUnitEntry entry : this.entries) {
            for (int i = 0; i < entry.count; i++) {
                BaseUnit unit = entry.unitType.createUnitInstance();
                unit.posX = centerX + Utility.getDeterministicRandomIntInRange(-85, 85, randomIndex);
                unit.posY = centerY + Utility.getDeterministicRandomIntInRange(-85, 85, randomIndex + 1);
                unit.rotationSpeed = Utility.getDeterministicRandomIntInRange(
                        -180, 180, randomIndex + 2);
                randomIndex += 3;
                unit.setUnitTeam(waveTeam);
                clampToMap(gameEngine, unit);
                if (i == 0) {
                    gameEngine.minimap.addTrackedUnitMarker(unit);
                }
            }
        }
    }

    /** 把生成点夹在地图范围内。 */
    private static void clampToMap(GameEngine gameEngine, BaseUnit unit) {
        if (unit.posX < 0.0f) {
            unit.posX = 0.0f;
        }
        if (unit.posY < 0.0f) {
            unit.posY = 0.0f;
        }
        if (unit.posX > gameEngine.tileMap.getWorldWidth()) {
            unit.posX = gameEngine.tileMap.getWorldWidth();
        }
        if (unit.posY > gameEngine.tileMap.getWorldHeight()) {
            unit.posY = gameEngine.tileMap.getWorldHeight();
        }
    }

    @Override
    public String toString() {
        if (this.entries.size() == 0) {
            return "No units";
        }
        String result = VariableScope.nullOrMissingString;
        boolean first = true;
        for (WaveUnitEntry entry : this.entries) {
            if (!first) {
                result = result + ", ";
            }
            first = false;
            result = (result + entry.count + "x ") + entry.unitType.getUnitName();
        }
        return result;
    }
}
