package com.corrodinggames.rts.gameFramework.mission.conditions;

import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.map.MapLoadException;
import com.corrodinggames.rts.game.units.custom.AnimationTag;
import com.corrodinggames.rts.game.units.custom.ConfigParseException;
import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.gameFramework.mission.MapTrigger;

/**
 * 判断指定队伍的动画标签集合里是否含有 {@code teamTag}。
 *
 * <p>地图配置必须同时给出 {@code team} 与 {@code teamTag}；缺任何一个都不能加载。
 * 该条件通常用来让任务只对“有某标签的玩家队伍”生效。
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.n.a.b */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/n/a/b.class */
public class TeamTagDetectCondition extends TriggerCondition {

    /** 要检查的队伍。 */
    PlayerTeam team;

    /** 必须存在的标签。 */
    AnimationTag teamTag;

    /** 读取 {@code team} / {@code teamTag} 配置，缺项时抛出带原因的地图加载异常。 */
    public static TeamTagDetectCondition d(MapTrigger mapTrigger) throws MapLoadException {
        TeamTagDetectCondition condition = new TeamTagDetectCondition();
        condition.team = mapTrigger.getTeam();
        if (condition.team == null) {
            throw new MapLoadException("teamTagDetect requires a team set");
        }
        String tagName = mapTrigger.getDescription("teamTag");
        if (tagName == null || tagName.equals(VariableScope.nullOrMissingString)) {
            throw new MapLoadException("teamTagDetect requires a teamTag set");
        }
        try {
            condition.teamTag = AnimationTag.b(tagName);
            return condition;
        } catch (ConfigParseException e) {
            throw new MapLoadException(e.getMessage());
        }
    }

    @Override // com.corrodinggames.rts.gameFramework.mission.conditions.TriggerCondition
    public boolean b(MapTrigger mapTrigger) {
        return AnimationTag.a(this.teamTag, this.team.getTeamAnimationSet());
    }
}
