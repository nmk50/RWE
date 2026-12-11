package com.corrodinggames.rts.gameFramework.mission;

/**
 * 地图触发器类型。
 *
 * <p>枚举常量名用于代码内部分派；{@link #configName} 是地图文件 {@code type=...}
 * 里写的名字。两者不完全相同，例如 {@code event_move} 对应配置值 {@code move}。
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.n.e */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/n/e.class */
public enum TriggerType {
    objective("objective"),
    event_move("move"),
    event_changeCredits("changeCredits"),
    event_teamTags("teamTags"),
    event_unitAdd("unitAdd"),
    event_unitRemove("unitRemove"),
    mapText("mapText"),
    moveCamera("moveCamera"),
    trigger_unitDetect("unitDetect"),
    trigger_teamTagDetect("teamTagDetect"),
    trigger_basic("basic");

    private final String configName;

    TriggerType(String configName) {
        this.configName = configName;
    }

    /** 地图配置里的类型名。 */
    public String configName() {
        return this.configName;
    }

    /** 按配置名查找类型；名字不区分大小写，找不到返回 null。 */
    public static TriggerType fromConfigName(String name) {
        for (TriggerType type : values()) {
            if (type.configName.equalsIgnoreCase(name)) {
                return type;
            }
        }
        return null;
    }
}
