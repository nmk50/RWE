package com.corrodinggames.rts.gameFramework.mission;

import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.map.MapLoadException;
import com.corrodinggames.rts.game.map.MapObject;
import com.corrodinggames.rts.game.units.custom.ConfigParseException;
import com.corrodinggames.rts.game.units.custom.LocaleString;
import com.corrodinggames.rts.game.units.custom.UnitSpawner;
import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.mission.conditions.TeamTagDetectCondition;
import com.corrodinggames.rts.gameFramework.mission.conditions.UnitCountCondition;
import io.github.rwx.render.canvas.Paint;
import io.github.rwx.render.canvas.Typeface;

/**
 * 把一个地图对象（{@code [trigger_xxx]} 段）解析成 {@link MapTrigger}。
 *
 * <p>公共字段先按类型读取基础配置（队伍、延迟、重复次数、文本），再按触发器类型
 * 读取专属字段。未知类型、找不到队伍或单位生成配置错误会返回 null，并记录日志。
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.n.c */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/n/c.class */
public class TriggerFactory {

    public static MapTrigger a(MissionEngine missionEngine, MapObject mapObject)
            throws MapLoadException {
        try {
            GameEngine gameEngine = GameEngine.getInstance();
            String rawId = mapObject.name;
            if (rawId == null) {
                rawId = "NULL";
            }
            String configuredId = mapObject.getDescription("id");
            if (configuredId != null && !configuredId.equals(VariableScope.nullOrMissingString)) {
                rawId = configuredId;
            }
            rawId = rawId.trim();

            String typeName = mapObject.type;
            if (typeName == null) {
                MissionEngine.reportScriptError("Error: no type field set for: " + rawId);
                return null;
            }
            TriggerType triggerType = TriggerType.fromConfigName(typeName);
            if (triggerType == null) {
                MissionEngine.reportScriptError("Error: Unknown type:" + typeName + " found on " + rawId);
                return null;
            }

            MapTrigger trigger = new MapTrigger();
            trigger.mapObject = mapObject;
            trigger.triggerType = triggerType;
            trigger.rawId = rawId;

            int duplicateCount = 0;
            for (Object existing : missionEngine.triggers) {
                if (((MapTrigger) existing).rawId.equalsIgnoreCase(trigger.rawId)) {
                    duplicateCount++;
                }
            }
            trigger.uniqueId = trigger.rawId;
            if (duplicateCount != 0) {
                trigger.uniqueId += "_" + duplicateCount;
            }
            trigger.name = mapObject.name;

            Integer teamId = trigger.getInteger("team");
            if (teamId != null) {
                trigger.team = PlayerTeam.getTeamById(teamId.intValue());
                if (trigger.team == null) {
                    trigger.reportError("Cannot find team:" + teamId);
                    return null;
                }
            }

            trigger.delay = trigger.getTimeMillis("delay", trigger.delay);
            trigger.repeatDelay = trigger.getTimeMillis("repeatDelay", trigger.repeatDelay);
            trigger.repeatCount = trigger.getInt("repeatCount", trigger.repeatCount);
            trigger.resetActivationAfter = trigger.getTimeMillis("resetActivationAfter", trigger.resetActivationAfter);
            trigger.allToActivate = trigger.getBoolean("allToActivate", false);
            trigger.activatorGroup.requireAll = trigger.allToActivate;
            trigger.warmup = trigger.getTimeMillis("warmup", trigger.warmup);
            trigger.globalMessage = trigger.getLocaleString("globalMessage", (LocaleString) null);
            trigger.textOffsetX = trigger.getFloat("textOffsetX", 0.0f);
            trigger.textOffsetY = trigger.getFloat("textOffsetY", 0.0f);

            if (trigger.triggerType == TriggerType.mapText
                    || trigger.triggerType == TriggerType.objective) {
                trigger.text = trigger.getLocaleString("text", (LocaleString) null);
            }

            if (trigger.triggerType == TriggerType.mapText) {
                missionEngine.hasMapText = true;
                Paint paint = new Paint();
                paint.a(true);
                paint.a(Paint.Align.CENTER);
                paint.a(Typeface.a(Typeface.c, 1));
                paint.b(trigger.getColor("textColor", -1));
                gameEngine.setScaledTextSize(paint, trigger.getInt("textSize", 20));
                trigger.textPaint = paint;
                if (paint.f() == 0) {
                    trigger.reportError("Text has an alpha of 0");
                }
                String style = trigger.getDescription("style");
                if (style != null && !style.equals(VariableScope.nullOrMissingString)) {
                    if (style.equalsIgnoreCase("arrow")) {
                        trigger.drawArrow = true;
                    } else {
                        trigger.reportError("Unknown style: " + style);
                    }
                }
            }

            if (trigger.triggerType == TriggerType.event_unitAdd) {
                try {
                    trigger.unitSpawner = UnitSpawner.a(trigger.getDescription("spawnUnits"), "<unitAdd>", "spawnUnits");
                    if (trigger.getTeam() == null) {
                        trigger.reportError("No team set");
                    }
                } catch (ConfigParseException e) {
                    MissionEngine.reportScriptError(e.getMessage());
                    return null;
                }
            }
            if (trigger.triggerType == TriggerType.event_teamTags) {
                trigger.markPropertyRead("addTeamTags");
                trigger.markPropertyRead("removeTeamTags");
            }
            if (trigger.triggerType == TriggerType.event_changeCredits) {
                trigger.markPropertyRead("add");
                trigger.markPropertyRead("set");
            }
            if (trigger.triggerType == TriggerType.trigger_unitDetect) {
                trigger.addCondition(UnitCountCondition.d(trigger));
            }
            if (trigger.triggerType == TriggerType.trigger_teamTagDetect) {
                trigger.addCondition(TeamTagDetectCondition.d(trigger));
            }

            // 这些键由具体执行器读取；先标记为已消费，避免“未使用配置”警告。
            trigger.markPropertyRead("comment");
            trigger.markPropertyRead("team");
            trigger.markPropertyRead("globalMessage");
            trigger.markPropertyRead("globalMessage_delayPerChar");
            trigger.markPropertyRead("globalMessage_textColor");
            trigger.markPropertyRead("debugMessage");
            trigger.markPropertyRead("showOnMap");
            trigger.markPropertyRead("text");
            trigger.markPropertyRead("target");
            trigger.markPropertyRead("onlyIfEmpty");
            if (trigger.triggerType == TriggerType.event_move) {
                trigger.markPropertyRead("unload");
            }
            if (trigger.triggerType == TriggerType.event_unitRemove) {
                trigger.markPropertyRead("onlyIfEmpty");
            }
            return trigger;
        } catch (RuntimeException e) {
            throw new MapLoadException(
                    "Error while reading: " + mapObject.getTriggerTag(), e);
        }
    }
}
