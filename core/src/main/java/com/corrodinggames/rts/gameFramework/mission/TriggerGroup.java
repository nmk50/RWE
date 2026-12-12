package com.corrodinggames.rts.gameFramework.mission;

import com.corrodinggames.rts.gameFramework.utility.FastArrayList;

/**
 * 一组触发器的组合条件。
 *
 * <p>默认是“任意一个激活即成立”；{@link #requireAll} 为 true 时改成“全部激活”。
 * 空组本身不成立（{@link #hasTriggers()} 返回 false，调用方会跳过该来源）。
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.n.b */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/n/b.class */
public class TriggerGroup {

    /** 组内触发器。 */
    FastArrayList triggers = new FastArrayList();

    /** true = 全部激活才成立；false = 任意一个激活即成立。 */
    boolean requireAll;

    /** 加入一个触发器。 */
    public void add(MapTrigger mapTrigger) {
        this.triggers.add(mapTrigger);
    }

    /** 组里是否有触发器。 */
    public boolean hasTriggers() {
        return this.triggers.size > 0;
    }

    /** 按任意/全部模式判断组是否成立。 */
    public boolean anyActive() {
        boolean anyActive = false;
        boolean allActive = true;
        for (Object item : this.triggers) {
            if (((MapTrigger) item).isActive) {
                anyActive = true;
            } else {
                allActive = false;
            }
        }
        if (this.requireAll && !allActive) {
            anyActive = false;
        }
        return anyActive;
    }
}
