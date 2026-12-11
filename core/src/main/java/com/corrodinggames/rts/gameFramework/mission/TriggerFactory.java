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
                MissionEngine.c("Error: no type field set for: " + rawId);
                return null;
            }
            TriggerType triggerType = TriggerType.fromConfigName(typeName);
            if (triggerType == null) {
                MissionEngine.c("Error: Unknown type:" + typeName + " found on " + rawId);
                return null;
            }

            MapTrigger trigger = new MapTrigger();
            trigger.mapObject = mapObject;
            trigger.triggerType = triggerType;
            trigger.rawId = rawId;

            int duplicateCount = 0;
            for (Object existing : missionEngine.J) {
                if (((MapTrigger) existing).rawId.equalsIgnoreCase(trigger.rawId)) {
                    duplicateCount++;
                }
            }
            trigger.uniqueId = trigger.rawId;
            if (duplicateCount != 0) {
                trigger.uniqueId += "_" + duplicateCount;
            }
            trigger.name = mapObject.name;

            Integer teamId = trigger.d("team");
            if (teamId != null) {
                trigger.team = PlayerTeam.k(teamId.intValue());
                if (trigger.team == null) {
                    trigger.g("Cannot find team:" + teamId);
                    return null;
                }
            }

            trigger.r = trigger.b("delay", trigger.r);
            trigger.repeatDelay = trigger.b("repeatDelay", trigger.repeatDelay);
            trigger.o = trigger.a("repeatCount", trigger.o);
            trigger.q = trigger.b("resetActivationAfter", trigger.q);
            trigger.allToActivate = trigger.a("allToActivate", false);
            trigger.d.requireAll = trigger.allToActivate;
            trigger.s = trigger.b("warmup", trigger.s);
            trigger.A = trigger.a("globalMessage", (LocaleString) null);
            trigger.textOffsetX = trigger.a("textOffsetX", 0.0f);
            trigger.textOffsetY = trigger.a("textOffsetY", 0.0f);

            if (trigger.triggerType == TriggerType.mapText
                    || trigger.triggerType == TriggerType.objective) {
                trigger.text = trigger.a("text", (LocaleString) null);
            }

            if (trigger.triggerType == TriggerType.mapText) {
                missionEngine.hasMapText = true;
                Paint paint = new Paint();
                paint.a(true);
                paint.a(Paint.Align.CENTER);
                paint.a(Typeface.a(Typeface.c, 1));
                paint.b(trigger.c("textColor", -1));
                gameEngine.setScaledTextSize(paint, trigger.a("textSize", 20));
                trigger.B = paint;
                if (paint.f() == 0) {
                    trigger.g("Text has an alpha of 0");
                }
                String style = trigger.b("style");
                if (style != null && !style.equals(VariableScope.nullOrMissingString)) {
                    if (style.equalsIgnoreCase("arrow")) {
                        trigger.C = true;
                    } else {
                        trigger.g("Unknown style: " + style);
                    }
                }
            }

            if (trigger.triggerType == TriggerType.event_unitAdd) {
                try {
                    trigger.v = UnitSpawner.a(trigger.b("spawnUnits"), "<unitAdd>", "spawnUnits");
                    if (trigger.a() == null) {
                        trigger.g("No team set");
                    }
                } catch (ConfigParseException e) {
                    MissionEngine.c(e.getMessage());
                    return null;
                }
            }
            if (trigger.triggerType == TriggerType.event_teamTags) {
                trigger.a("addTeamTags");
                trigger.a("removeTeamTags");
            }
            if (trigger.triggerType == TriggerType.event_changeCredits) {
                trigger.a("add");
                trigger.a("set");
            }
            if (trigger.triggerType == TriggerType.trigger_unitDetect) {
                trigger.a(UnitCountCondition.d(trigger));
            }
            if (trigger.triggerType == TriggerType.trigger_teamTagDetect) {
                trigger.a(TeamTagDetectCondition.d(trigger));
            }

            // 这些键由具体执行器读取；先标记为已消费，避免“未使用配置”警告。
            trigger.a("comment");
            trigger.a("team");
            trigger.a("globalMessage");
            trigger.a("globalMessage_delayPerChar");
            trigger.a("globalMessage_textColor");
            trigger.a("debugMessage");
            trigger.a("showOnMap");
            trigger.a("text");
            trigger.a("target");
            trigger.a("onlyIfEmpty");
            if (trigger.triggerType == TriggerType.event_move) {
                trigger.a("unload");
            }
            if (trigger.triggerType == TriggerType.event_unitRemove) {
                trigger.a("onlyIfEmpty");
            }
            return trigger;
        } catch (RuntimeException e) {
            throw new MapLoadException(
                    "Error while reading: " + mapObject.getTriggerTag(), e);
        }
    }
}
