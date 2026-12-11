package com.corrodinggames.rts.gameFramework.mission;

/**
 * 任务目标列表里的一条触发器包装。
 *
 * <p>只暴露“显示文本”和“是否激活”，让目标 UI 不必直接依赖 {@link MapTrigger} 的其余字段。
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.n.m */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/n/m.class */
public class TriggerWrapper {

    /** 被包装的触发器。 */
    MapTrigger trigger;

    /** 目标文本；没有文本时返回 {@code "<null>"}，保证 UI 不会拿到 null。 */
    public String a() {
        if (this.trigger.text == null) {
            return "<null>";
        }
        return this.trigger.text.resolveText();
    }

    /** 触发器当前是否激活。 */
    public boolean b() {
        return this.trigger.isActive;
    }
}
