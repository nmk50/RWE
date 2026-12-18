package com.corrodinggames.rts.gameFramework.mission;

import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.map.MapLoadException;
import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.OrderableUnit;
import com.corrodinggames.rts.game.units.custom.AnimationTag;
import com.corrodinggames.rts.gameFramework.Command;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.mission.conditions.TriggerCondition;
import com.corrodinggames.rts.gameFramework.network.NetworkEngine;
import com.corrodinggames.rts.gameFramework.ui.Message;
import com.corrodinggames.rts.gameFramework.ui.MinimapEffectType;
import com.corrodinggames.rts.gameFramework.utility.FastArrayList;
import io.github.rwx.geometry.PointF;

/**
 * 执行一次已经激活的地图触发器。
 *
 * <p>先播放通用效果（全局消息、调试消息、地图标记、条件回调），再按类型执行：
 * 刷单位、改资源、改队伍标签、删除单位、移动队伍。每种事件的日志和失败返回点
 * 与原版保持一致。
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.n.d */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/n/d.class */
public class TriggerExecutor {

    public static void a(MissionEngine missionEngine, MapTrigger trigger) throws MapLoadException {
        GameEngine engine = GameEngine.getInstance();
        boolean firstActivation = !trigger.isActive;
        missionEngine.logTriggerActivation(trigger);
        trigger.everActivated = true;
        trigger.isActive = true;
        trigger.activationTime = engine.gameTimeMillis;

        boolean handled = false;
        if (trigger.globalMessage != null) {
            showGlobalMessage(engine, trigger);
            handled = true;
        }
        String debugMessage = trigger.getDescription("debugMessage");
        if (debugMessage != null) {
            trigger.debugLog("Debug: " + debugMessage);
            if (engine.isGameStarted && engine.isDebugTempMode) {
                NetworkEngine.showMessageToAll((String) null, "Debug: " + debugMessage);
            }
            handled = true;
        }
        if (trigger.getBoolean("showOnMap", false)) {
            engine.minimap.addEffect(trigger.getPositionX(), trigger.getPositionY(), MinimapEffectType.message);
            handled = true;
        }
        if (trigger.conditions.size > 0) {
            for (TriggerCondition condition : trigger.conditions) {
                if (condition.c(trigger)) {
                    handled = true;
                }
            }
        }

        if (trigger.triggerType == TriggerType.objective) {
            if (firstActivation) {
                trigger.debugLog("objective met");
            }
            handled = true;
        }
        if (trigger.triggerType == TriggerType.trigger_basic
                || trigger.triggerType == TriggerType.trigger_unitDetect
                || trigger.triggerType == TriggerType.trigger_teamTagDetect
                || trigger.triggerType == TriggerType.mapText) {
            handled = true;
        }
        if (trigger.triggerType == TriggerType.moveCamera) {
            handled = true;
            engine.centerViewpoint((float) trigger.getPositionX(), (float) trigger.getPositionY());
        }
        if (trigger.triggerType == TriggerType.event_unitAdd) {
            spawnUnits(trigger);
            handled = true;
        }

        if (trigger.triggerType == TriggerType.event_changeCredits) {
            changeCredits(trigger);
            return;
        }
        if (trigger.triggerType == TriggerType.event_teamTags) {
            changeTeamTags(trigger);
            return;
        }
        if (trigger.triggerType == TriggerType.event_unitRemove) {
            removeUnits(engine, trigger);
            return;
        }
        if (trigger.triggerType == TriggerType.event_move) {
            moveUnits(engine, missionEngine, trigger, firstActivation);
            return;
        }

        if (!handled) {
            trigger.debugLog("Trigger activated with no effect");
        }
    }

    /** 全局消息：支持 slow / 数字延迟和自定义文字颜色。 */
    private static void showGlobalMessage(GameEngine engine, MapTrigger trigger)
            throws MapLoadException {
        Message message = engine.gameUI.messageManager.addMessage(null, trigger.globalMessage.resolveText());
        if (message == null) {
            return;
        }
        String delayMode = trigger.getDescription("globalMessage_delayPerChar");
        if (delayMode != null) {
            if (delayMode.equals("slow")) {
                message.delayPerCharMs = 18;
            } else {
                int delayMs = trigger.getTimeMillis("globalMessage_delayPerChar", -1);
                if (delayMs != -1) {
                    message.delayPerCharMs = delayMs;
                }
            }
        }
        int textColor = trigger.getColor("globalMessage_textColor", -1);
        if (textColor != -1) {
            message.textColor = textColor;
        }
    }

    /** 在触发器自己的地图位置生成单位。 */
    private static void spawnUnits(MapTrigger trigger) {
        float x = trigger.getPositionX();
        float y = trigger.getPositionY();
        PlayerTeam team = trigger.getTeam();
        if (team == null) {
            trigger.reportError("No team set, cannot spawn");
            return;
        }
        if (trigger.unitSpawner == null) {
            trigger.reportError("No valid unit list to spawn");
            return;
        }
        trigger.unitSpawner.a(x, y, 0.0f, 0.0f, team, false, null, null, false);
    }

    /** 设置或增加队伍资金；没有队伍时记录错误并停止。 */
    private static void changeCredits(MapTrigger trigger) throws MapLoadException {
        PlayerTeam team = trigger.getTeam();
        if (team == null) {
            trigger.reportError("Team not set for changeCredits");
            return;
        }
        Integer setAmount = trigger.getInteger("set");
        if (setAmount != null) {
            team.credits = setAmount;
        }
        Integer addAmount = trigger.getInteger("add");
        if (addAmount != null) {
            team.addCredits((float) addAmount);
        }
    }

    /** 增加或删除队伍标签。 */
    private static void changeTeamTags(MapTrigger trigger) {
        PlayerTeam team = trigger.getTeam();
        if (team == null) {
            trigger.reportError("Team not set for event_teamTags");
            return;
        }
        String addTags = trigger.getPropertyOrDefault("addTeamTags", (String) null);
        if (addTags != null) {
            team.addTeamAnimationSet(AnimationTag.a(addTags));
        }
        String removeTags = trigger.getPropertyOrDefault("removeTeamTags", (String) null);
        if (removeTags != null) {
            team.removeTeamAnimationSet(AnimationTag.a(removeTags));
        }
    }

    /** 删除所有匹配过滤条件的可命令单位，并清理它们的寻路状态。 */
    private static void removeUnits(GameEngine engine, MapTrigger trigger) {
        FastArrayList<BaseUnit> toRemove = new FastArrayList();
        for (BaseUnit unit : BaseUnit.bE) {
            if (unit instanceof OrderableUnit && trigger.containsUnit(unit) && trigger.canAffectUnit(unit)) {
                toRemove.add(unit);
            }
        }
        for (BaseUnit unit : toRemove) {
            unit.removeFromGame();
            if (unit instanceof OrderableUnit && unit.isBuildingInstance()) {
                engine.pathfindingEngine.updateDynamicCosts((OrderableUnit) unit);
            }
        }
    }

    /** 让队伍所有匹配单位移动到地图目标点，并可选地卸下运输单位。 */
    private static void moveUnits(GameEngine engine, MissionEngine missionEngine,
            MapTrigger trigger, boolean firstActivation) {
        String targetId = trigger.getDescription("target");
        if (targetId == null) {
            MissionEngine.reportScriptDesync("Move trigger has no target id:" + trigger.name);
            return;
        }
        PointF target = missionEngine.findPoint(targetId);
        if (target == null) {
            MissionEngine.reportScriptDesync("Move trigger: Cannot find target for:"
                    + trigger.name + " target:" + targetId);
            return;
        }
        PlayerTeam team = trigger.getTeam();
        if (team == null) {
            MissionEngine.reportScriptDesync("Team not set map trigger:" + trigger.name);
            return;
        }

        int unitCount = 0;
        Command command = engine.commandController.createCommandForTeam(team);
        for (BaseUnit unit : BaseUnit.bE) {
            if (unit.team == team && unit instanceof OrderableUnit
                    && trigger.containsUnit(unit) && trigger.canAffectUnit(unit)) {
                command.addUnitToCommand((OrderableUnit) unit);
                unitCount++;
            }
        }
        command.setMoveTarget(target.x, target.y);
        if (firstActivation) {
            missionEngine.logTrigger("firstActivation: move at:" + engine.gameTimeMillis
                    + " for teamId:" + team.teamId + " to targetId:" + targetId
                    + " (#units:" + unitCount + ")");
        }
        if (trigger.getDescription("unload") != null) {
            for (BaseUnit unit : BaseUnit.bE) {
                if (unit.team == team && unit instanceof OrderableUnit
                        && trigger.containsUnit(unit) && trigger.canAffectUnit(unit)
                        && unit.canTransportUnits()) {
                    OrderableUnit transport = (OrderableUnit) unit;
                    Command unloadCommand = engine.commandController.createCommandForTeam(team);
                    unloadCommand.isQueued = true;
                    unloadCommand.addUnitToCommand(transport);
                    unloadCommand.setActionId(transport.getUnloadActionId());
                }
            }
        }
    }
}
