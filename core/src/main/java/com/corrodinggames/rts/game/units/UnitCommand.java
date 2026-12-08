package com.corrodinggames.rts.game.units;

import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.units.actions.ActionId;
import com.corrodinggames.rts.gameFramework.FormationGroup;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.GameObject;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.network.GameInputStream;
import com.corrodinggames.rts.gameFramework.network.GameOutputStream;

import java.io.IOException;

/**
 * 单位命令队列中的一条命令。
 *
 * <p>命令既可以是位置型（移动/攻击移动/巡逻/建造），也可以是单位型（攻击/维修/回收/
 * 装载/守卫/跟随）。对象会被命令队列反复复用，{@link #resetCommand()} 负责恢复默认值。</p>
 *
 * <p>网络同步按协议版本逐字段解码，低版本客户端只读取已存在的字段。</p>
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.au */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/au.class */
public final class UnitCommand {

    // ---- 命令内容 ----
    /* JADX INFO: renamed from: a */
    UnitCommandType commandType;

    /* JADX INFO: renamed from: e */
    float targetX = 1.0f;

    /* JADX INFO: renamed from: f */
    float targetY = 1.0f;

    /* JADX INFO: renamed from: h */
    BaseUnit targetUnit;

    // ---- 建造参数 ----
    /* JADX INFO: renamed from: b */
    UnitType buildUnitType;

    /* JADX INFO: renamed from: c */
    ActionId actionId;

    /* JADX INFO: renamed from: d */
    int buildQueueSize;

    // ---- 行为修饰 ----
    /* JADX INFO: renamed from: i */
    public FormationGroup transportTarget;

    /* JADX INFO: renamed from: j */
    public boolean isQueued;

    /* JADX INFO: renamed from: m */
    public boolean isRepeating;

    /* JADX INFO: renamed from: n */
    public boolean isForceMove;

    /* JADX INFO: renamed from: k */
    public float attackMoveRange = -1.0f;

    /* JADX INFO: renamed from: l */
    public float maxWayPointSurvivingTime = -1.0f;

    // ---- 网络目标解析 ----
    /* JADX INFO: renamed from: g */
    long targetUnitId = -1;

    /**
     * 两个命令的目标点是否基本相同（容差 3 世界单位）。
     */
    /* JADX INFO: renamed from: a */
    public boolean isApproximatelySameTarget(UnitCommand unitCommand) {
        if (Utility.abs(this.targetX - unitCommand.targetX) > 3.0f || Utility.abs(this.targetY - unitCommand.targetY) > 3.0f) {
            return false;
        }
        return true;
    }

    /**
     * 两个命令是否完全等价：类型、建筑类型、目标点（容差 1）、队列长度、目标单位都相同。
     */
    /* JADX INFO: renamed from: b */
    public boolean isSameCommand(UnitCommand unitCommand) {
        if (unitCommand == null || this.commandType != unitCommand.commandType || this.buildUnitType != unitCommand.buildUnitType || Utility.abs(this.targetX - unitCommand.targetX) > 1.0f || Utility.abs(this.targetY - unitCommand.targetY) > 1.0f || this.buildQueueSize != unitCommand.buildQueueSize || this.targetUnit != unitCommand.targetUnit) {
            return false;
        }
        return true;
    }

    /* JADX INFO: renamed from: a */
    public UnitType getBuildUnitType() {
        return this.buildUnitType;
    }

    /* JADX INFO: renamed from: b */
    public int getBuildQueueSize() {
        return this.buildQueueSize;
    }

    /**
     * 写入网络流；字段顺序即协议，不要随意调整。
     */
    /* JADX INFO: renamed from: a */
    public void serialize(GameOutputStream gameOutputStream) throws IOException {
        gameOutputStream.writeEnumOrdinal(this.commandType);
        gameOutputStream.writeUnitTypeId(this.buildUnitType);
        gameOutputStream.writeFloat(this.targetX);
        gameOutputStream.writeFloat(this.targetY);
        // 目标单位可能只剩 ID（已序列化过），否则按对象写入。
        if (this.targetUnitId != -1) {
            gameOutputStream.writeUnitId(this.targetUnitId);
        } else {
            gameOutputStream.writeUnitIdOrNullBaseUnit(this.targetUnit);
        }
        gameOutputStream.writeByte(this.buildQueueSize);
        gameOutputStream.writeFloat(this.attackMoveRange);
        gameOutputStream.writeFloat(this.maxWayPointSurvivingTime);
        gameOutputStream.writeBoolean(this.isRepeating);
        gameOutputStream.writeBoolean(this.isQueued);
        gameOutputStream.writeBoolean(this.isForceMove);
        ActionId.serialize(gameOutputStream, this.actionId);
    }

    /**
     * 按协议版本从网络流读取；旧版本缺失的字段保留默认值。
     */
    /* JADX INFO: renamed from: a */
    public void deserialize(GameInputStream gameInputStream) throws IOException {
        // 阶段 1：基础字段（所有版本）。
        this.commandType = (UnitCommandType) gameInputStream.readEnumOrdinalOrNull(UnitCommandType.class);
        this.buildUnitType = gameInputStream.q();
        this.targetX = gameInputStream.readFloat();
        this.targetY = gameInputStream.readFloat();
        this.targetUnitId = gameInputStream.readUnitId();
        this.targetUnit = null;
        // 阶段 2：按协议版本逐步补充字段。
        if (gameInputStream.getProtocolVersion() >= 40) {
            this.buildQueueSize = gameInputStream.readByte();
        }
        if (gameInputStream.getProtocolVersion() >= 46) {
            this.attackMoveRange = gameInputStream.readFloat();
            this.maxWayPointSurvivingTime = gameInputStream.readFloat();
        }
        if (gameInputStream.getProtocolVersion() >= 58) {
            this.isRepeating = gameInputStream.readBoolean();
        }
        if (gameInputStream.getProtocolVersion() >= 65) {
            this.isQueued = gameInputStream.readBoolean();
        }
        if (gameInputStream.getProtocolVersion() >= 79) {
            this.isForceMove = gameInputStream.readBoolean();
        }
        if (gameInputStream.getProtocolVersion() >= 82) {
            this.actionId = ActionId.deserialize(gameInputStream);
        }
    }

    /**
     * 用全局对象表把目标单位 ID 还原成实例；失败时输出诊断日志。
     */
    /* JADX INFO: renamed from: c */
    public void resolveTargetUnitFromId() {
        if (this.targetUnitId != -1) {
            this.targetUnit = GameObject.a(this.targetUnitId, true);
            if (this.targetUnit == null) {
                GameEngine.logColored("convertUnitIds failed");
                if (this.commandType != null) {
                    GameEngine.logColored("convertUnitIds: type:" + this.commandType.toString());
                }
                if (this.buildUnitType != null) {
                    GameEngine.logColored("convertUnitIds: build:" + this.buildUnitType.toString());
                }
                GameEngine.logColored("convertUnitIds: x:" + this.targetX + ", y:" + this.targetY);
            }
            this.targetUnitId = -1L;
        }
    }

    /**
     * 用当前网络流的对象映射表还原目标单位。
     */
    public void resolveTargetUnitFromId(GameInputStream input) throws IOException {
        if (this.targetUnitId != -1) {
            this.targetUnit = (BaseUnit) input.resolveObjectId(this.targetUnitId, BaseUnit.class, true);
            this.targetUnitId = -1;
        }
    }

    /* JADX INFO: renamed from: d */
    public UnitCommandType getCommandType() {
        return this.commandType;
    }

    /**
     * 恢复成一条可复用的空命令（默认移动命令）。
     */
    /* JADX INFO: renamed from: e */
    public void resetCommand() {
        this.commandType = UnitCommandType.move;
        this.buildUnitType = null;
        this.buildQueueSize = 1;
        this.targetX = 2.0f;
        this.targetY = 2.0f;
        this.targetUnitId = -1L;
        this.targetUnit = null;
        this.transportTarget = null;
        this.attackMoveRange = -1.0f;
        this.maxWayPointSurvivingTime = -1.0f;
        this.isRepeating = false;
        this.isQueued = false;
        this.isForceMove = false;
        this.actionId = null;
    }

    /**
     * 该命令是否以“单位”为目标（目标坐标随单位移动）。
     */
    /* JADX INFO: renamed from: f */
    public boolean isUnitTargetCommand() {
        return this.commandType == UnitCommandType.attack || this.commandType == UnitCommandType.repair || this.commandType == UnitCommandType.reclaim || this.commandType == UnitCommandType.loadInto || this.commandType == UnitCommandType.loadUp || this.commandType == UnitCommandType.guard || this.commandType == UnitCommandType.touchTarget || this.commandType == UnitCommandType.follow;
    }

    /* JADX INFO: renamed from: g */
    public float getTargetX() {
        // 单位目标命令直接跟随目标当前位置。
        if (isUnitTargetCommand() && this.targetUnit != null) {
            return this.targetUnit.posX;
        }
        return this.targetX;
    }

    /* JADX INFO: renamed from: h */
    public float getTargetY() {
        if (isUnitTargetCommand() && this.targetUnit != null) {
            return this.targetUnit.posY;
        }
        return this.targetY;
    }

    /* JADX INFO: renamed from: i */
    public BaseUnit getTargetUnit() {
        return this.targetUnit;
    }

    // ---- 命令写入入口（均先重置，避免残留上一条命令的参数） ----

    /* JADX INFO: renamed from: a */
    public void setMoveTarget(float worldX, float worldY) {
        resetCommand();
        this.commandType = UnitCommandType.move;
        this.targetX = worldX;
        this.targetY = worldY;
    }

    /* JADX INFO: renamed from: b */
    public void setAttackMoveTarget(float worldX, float worldY) {
        resetCommand();
        this.commandType = UnitCommandType.attackMove;
        this.targetX = worldX;
        this.targetY = worldY;
    }

    /* JADX INFO: renamed from: a */
    public void setAttackTarget(BaseUnit baseUnit) {
        resetCommand();
        this.commandType = UnitCommandType.attack;
        this.targetUnit = baseUnit;
    }

    /* JADX INFO: renamed from: a */
    public void setBuildCommand(float worldX, float worldY, UnitType unitType, int queueSize) {
        resetCommand();
        this.commandType = UnitCommandType.build;
        this.targetX = worldX;
        this.targetY = worldY;
        this.buildUnitType = unitType;
        // 队列长度按字节存储，与网络协议保持一致。
        this.buildQueueSize = (byte) queueSize;
    }

    /* JADX INFO: renamed from: b */
    public void setRepairCommand(BaseUnit baseUnit) {
        resetCommand();
        this.commandType = UnitCommandType.repair;
        this.targetUnit = baseUnit;
    }

    /* JADX INFO: renamed from: c */
    public void setGuardCommand(BaseUnit baseUnit) {
        resetCommand();
        this.commandType = UnitCommandType.guard;
        this.targetUnit = baseUnit;
    }

    /* JADX INFO: renamed from: d */
    public void setTouchTargetUnit(BaseUnit baseUnit) {
        resetCommand();
        this.commandType = UnitCommandType.touchTarget;
        this.targetUnit = baseUnit;
    }

    /* JADX INFO: renamed from: e */
    public void setFollowTargetUnit(BaseUnit baseUnit) {
        resetCommand();
        this.commandType = UnitCommandType.follow;
        this.targetUnit = baseUnit;
    }

    /* JADX INFO: renamed from: c */
    public void setPatrolPoint(float worldX, float worldY) {
        resetCommand();
        this.commandType = UnitCommandType.patrol;
        this.targetX = worldX;
        this.targetY = worldY;
    }

    /* JADX INFO: renamed from: f */
    public void setReclaimTargetUnit(BaseUnit baseUnit) {
        resetCommand();
        this.commandType = UnitCommandType.reclaim;
        this.targetUnit = baseUnit;
    }

    /* JADX INFO: renamed from: g */
    public void setLoadIntoTargetUnit(BaseUnit baseUnit) {
        resetCommand();
        this.commandType = UnitCommandType.loadInto;
        this.targetUnit = baseUnit;
    }

    /* JADX INFO: renamed from: h */
    public void setLoadUpTargetUnit(BaseUnit baseUnit) {
        resetCommand();
        this.commandType = UnitCommandType.loadUp;
        this.targetUnit = baseUnit;
    }

    /**
     * 复制另一条命令的内容（用于巡逻路径点回环）。
     */
    /* JADX INFO: renamed from: c */
    public void copyFrom(UnitCommand unitCommand) {
        resetCommand();
        this.commandType = unitCommand.commandType;
        this.buildUnitType = unitCommand.buildUnitType;
        this.targetX = unitCommand.targetX;
        this.targetY = unitCommand.targetY;
        this.targetUnit = unitCommand.targetUnit;
        this.transportTarget = unitCommand.transportTarget;
        this.buildQueueSize = unitCommand.buildQueueSize;
        this.isQueued = unitCommand.isQueued;
        this.actionId = unitCommand.actionId;
    }

    /* JADX INFO: renamed from: j */
    public long getCommandTypeOrdinal() {
        if (this.commandType == null) {
            return 0;
        }
        return this.commandType.ordinal();
    }

    /**
     * 序列化前把目标单位对象转成 ID，避免持有可能失效的引用。
     */
    /* JADX INFO: renamed from: k */
    public void updateTargetUnitIdFromUnit() {
        if (this.targetUnit != null) {
            this.targetUnitId = this.targetUnit.objectId;
            this.targetUnit = null;
        }
        this.transportTarget = null;
    }

    /**
     * 返回命令的目标实体：单位目标直接返回，否则复用 TEAM_ALL 的主单位作为位置占位。
     */
    /* JADX INFO: renamed from: l */
    public BaseUnit getResolvedTargetEntity() {
        if (isUnitTargetCommand()) {
            return getTargetUnit();
        }
        OrderableUnit placeholder = PlayerTeam.TEAM_ALL.teamPrimaryUnit;
        placeholder.rotationSpeed = 0.0f;
        placeholder.posX = this.targetX;
        placeholder.posY = this.targetY;
        placeholder.posZ = 0.0f;
        return placeholder;
    }
}
