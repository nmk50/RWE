package com.corrodinggames.rts.gameFramework.mission.conditions;

import com.corrodinggames.rts.gameFramework.mission.MapTrigger;

/**
 * 地图触发器的条件基类。
 *
 * <p>子类通过 {@link #b(MapTrigger)} 判断条件是否成立；{@link #a(MapTrigger)} 是
 * “条件是否需要在本 tick 重新检查”的钩子，默认始终检查；{@link #c(MapTrigger)}
 * 是保留的扩展钩子，当前没有调用点，默认返回 false。
 *
 * <p>三个方法名保持反编译短名，因为 {@code MapTrigger} 直接按这些名字分派。
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.n.a.a */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/n/a/a.class */
public abstract class TriggerCondition {

    /** 条件是否成立。 */
    public abstract boolean b(MapTrigger mapTrigger);

    /** 是否允许本 tick 检查该条件。 */
    public boolean a(MapTrigger mapTrigger) {
        return true;
    }

    /** 条件成立后是否立即失效（一次性条件）。 */
    public boolean c(MapTrigger mapTrigger) {
        return false;
    }
}
