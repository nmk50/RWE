package com.corrodinggames.rts.gameFramework.mission;

import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.map.MapLoadException;
import com.corrodinggames.rts.game.map.MapObject;
import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.TransportUnitInterface;
import com.corrodinggames.rts.game.units.custom.LocaleString;
import com.corrodinggames.rts.game.units.custom.UnitSpawner;
import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.mission.conditions.TriggerCondition;
import com.corrodinggames.rts.gameFramework.network.NetworkEngine;
import com.corrodinggames.rts.gameFramework.utility.FastArrayList;
import io.github.rwx.render.canvas.ArgbColor;
import io.github.rwx.render.canvas.Paint;

/**
 * 地图上的一个触发器（{@code [trigger_xxx]} 或 {@code [objective]} 等对象）。
 *
 * <p>一个触发器包含三类数据：
 * <ul>
 *   <li>基础配置：名称、id、类型、队伍、延迟、重复次数、文本和绘制样式；</li>
 *   <li>条件：{@link TriggerCondition} 列表，以及“激活我 / 停用我”的触发器组合；</li>
 *   <li>运行状态：是否已激活、激活时间、是否完成等，这些状态会写入存档。</li>
 * </ul>
 *
 * <p>配置读取方法都通过 {@link MapObject} 的属性表完成，并把读取过的键标记为已使用，
 * 这样地图加载结束时可以报告“未使用的键”。所有错误都带上触发器名称和 id，
 * 并通过 {@link NetworkEngine#reportDesync(String)} 上报，方便定位坏地图。
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.n.a */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/n/a.class */
public class MapTrigger {

    /** 地图对象里的名称（未去空格）。 */
    public String name;

    /** 配置里的 id；未配置时用地图对象名称。用于 {@code activateIds} 等引用。 */
    public String rawId;

    /** 存档使用的唯一 id；重复的 rawId 会加 {@code _1}、{@code _2} 后缀。 */
    public String uniqueId;

    /** 触发器类型，决定执行器读哪些键。 */
    public TriggerType triggerType;

    /** true = 所有条件都成立才激活；false = 任一条件成立即激活。 */
    public boolean allToActivate;

    /** 是否曾经激活过；激活后一直为 true。 */
    public boolean everActivated;

    /** 当前是否处于激活状态。 */
    public boolean isActive;

    /** 最近一次激活时的游戏时间（毫秒）。 */
    public int activationTime;

    /** 原版存档字段，读写位置固定；含义未确认，保持原名。 */
    public int l;

    /** 是否已经完成（{@code delay} 到期后置为 true）。 */
    public boolean hasCompleted;

    /** 重复激活的间隔（毫秒）。 */
    public int repeatDelay;

    /** 对应的地图对象。 */
    public MapObject mapObject;

    /** {@code event_unitAdd} 使用的单位生成配置。 */
    public UnitSpawner unitSpawner;

    /** 文本在地图坐标上的偏移。 */
    public float textOffsetX;

    /** 文本在地图坐标上的偏移。 */
    public float textOffsetY;

    /** 触发器所属队伍；null 表示不限制。 */
    public PlayerTeam team;

    /** 目标文本或地图文本。 */
    public LocaleString text;

    /** {@code globalMessage} 文本。 */
    public LocaleString globalMessage;

    /** 地图文本使用的画笔。 */
    public Paint textPaint;

    /** true = 在地图文本旁绘制箭头。 */
    public boolean drawArrow;

    /** 激活本触发器的触发器集合，来自 {@code whenActivatedIds} / {@code activatedBy}。 */
    public TriggerGroup activatorGroup = new TriggerGroup();

    /** 停用本触发器的触发器集合，来自 {@code deactivatedBy}。 */
    public TriggerGroup deactivatorGroup = new TriggerGroup();

    /** 自定义条件列表。 */
    public FastArrayList<TriggerCondition> conditions = new FastArrayList();

    /** 首次满足激活条件的时间；-1 表示当前不满足。 */
    public int firstActiveTime = -1;

    /** 最多可激活次数。 */
    public int repeatCount = Integer.MAX_VALUE;

    /** 激活后多少毫秒允许重置；-1 表示不重置。 */
    public int resetActivationAfter = -1;

    /** 延迟多少毫秒后才允许激活；-1 表示不延迟。 */
    public int delay = -1;

    /** 预热时间（毫秒）；-1 表示不预热。 */
    public int warmup = -1;

    /** true = 本 tick 已满足条件，等待执行器运行。 */
    public boolean pendingActivation = false;

    /** 加入一个自定义条件。 */
    public void addCondition(TriggerCondition triggerCondition) {
        this.conditions.add(triggerCondition);
    }

    /** 读取一个键，把它标记为已使用。 */
    public void markPropertyRead(String key) {
        this.mapObject.getDescription(key);
    }

    /** 读取字符串配置；没有配置时返回 null。 */
    public String getDescription(String key) {
        return this.mapObject.getDescription(key);
    }

    /** 读取字符串配置；没有配置时返回默认值。 */
    public String getPropertyOrDefault(String key, String defaultValue) {
        return this.mapObject.getPropertyOrDefault(key, defaultValue);
    }

    /** 配置里是否有这个键。 */
    public boolean hasDescription(String key) {
        return this.mapObject.getDescription(key) != null;
    }

    /** 读取整数配置；没有配置或解析失败时分别返回默认值和抛出地图加载异常。 */
    public int getInt(String key, int defaultValue) throws MapLoadException {
        String value = getPropertyOrDefault(key, (String) null);
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw error(key + ": Unexpected integer value:'" + value + "'");
        }
    }

    /** 读取时间配置，支持 {@code ms} 和 {@code s} 后缀，返回毫秒。 */
    public int getTimeMillis(String key, int defaultValue) throws MapLoadException {
        double scale;
        String value = getDescription(key);
        if (value == null) {
            return defaultValue;
        }
        if (value.endsWith("ms")) {
            value = value.substring(0, value.length() - 2);
            scale = 1.0d;
        } else if (value.endsWith("s")) {
            value = value.substring(0, value.length() - 1);
            scale = 1000.0d;
        } else {
            scale = 1.0d;
        }
        try {
            return (int) (Double.parseDouble(value) * scale);
        } catch (NumberFormatException e) {
            e.printStackTrace();
            throw error(key + ": Unexpected time:'" + value + "'");
        }
    }

    /** 读取浮点配置。 */
    public float getFloat(String key, float defaultValue) throws MapLoadException {
        String value = getPropertyOrDefault(key, (String) null);
        if (value == null) {
            return defaultValue;
        }
        try {
            return Float.parseFloat(value);
        } catch (NumberFormatException e) {
            throw error(key + ": Unexpected float value:'" + value + "'");
        }
    }

    /** 读取整数配置；没有配置时返回 null。 */
    public Integer getInteger(String key) throws MapLoadException {
        String value = getPropertyOrDefault(key, (String) null);
        if (value == null) {
            return null;
        }
        try {
            return Integer.valueOf(Integer.parseInt(value));
        } catch (NumberFormatException e) {
            throw error(key + ": Unexpected integer value:'" + value + "'");
        }
    }

    /** 读取布尔配置；没有配置时返回 null，非法值抛出地图加载异常。 */
    public Boolean getBoolean(String key) throws MapLoadException {
        String value = getPropertyOrDefault(key, (String) null);
        if (value == null) {
            return null;
        }
        if (value.equalsIgnoreCase("true")) {
            return true;
        }
        if (value.equalsIgnoreCase("false")) {
            return false;
        }
        throw error(key + ": Unexpected boolean value:'" + value + "'");
    }

    /** 先读主键，再读备用键，最后用默认值；用于兼容旧地图里的小写键名。 */
    public boolean getBoolean(String key, String fallbackKey, boolean defaultValue)
            throws MapLoadException {
        Boolean value = getBoolean(key);
        if (value != null) {
            return value.booleanValue();
        }
        Boolean fallback = getBoolean(fallbackKey);
        if (fallback != null) {
            return fallback.booleanValue();
        }
        return defaultValue;
    }

    /** 读取布尔配置；没有配置时返回默认值。 */
    public boolean getBoolean(String key, boolean defaultValue) throws MapLoadException {
        String value = getPropertyOrDefault(key, (String) null);
        if (value == null) {
            return defaultValue;
        }
        if (value.equalsIgnoreCase("true")) {
            return true;
        }
        if (value.equalsIgnoreCase("false")) {
            return false;
        }
        throw error(key + ": Unexpected boolean value:'" + value + "'");
    }

    /** 读取颜色配置；空值或非法颜色视为地图错误。 */
    public int getColor(String key, int defaultValue) throws MapLoadException {
        String value = getDescription(key);
        if (value == null) {
            return defaultValue;
        }
        if (value.equals(VariableScope.nullOrMissingString)) {
            throw error(key + ": Unknown color:" + value);
        }
        try {
            return ArgbColor.a(value);
        } catch (IllegalArgumentException e) {
            throw error(key + ": Unknown color:" + value);
        }
    }

    /** 读取本地化文本；没有配置时返回默认值。 */
    public LocaleString getLocaleString(String key, LocaleString defaultValue) {
        return this.mapObject.createLocaleStringFromProperty(key, defaultValue);
    }

    /** 单位是否位于触发器的地图对象范围内。 */
    public boolean containsUnit(BaseUnit baseUnit) {
        return this.mapObject.containsUnitPosition(baseUnit);
    }

    /** 构造一条带触发器名称和 id 的地图加载异常。 */
    public MapLoadException error(String message) {
        return error(message, (Exception) null);
    }

    /** 构造一条带触发器名称、id 和原因的地图加载异常，并上报 desync。 */
    public MapLoadException error(String message, Exception cause) {
        String fullMessage = "MapTrigger-Error (" + this.name + " id:" + this.rawId + "): " + message;
        NetworkEngine.reportDesync(fullMessage);
        if (cause == null) {
            return new MapLoadException(fullMessage);
        }
        return new MapLoadException(fullMessage, cause);
    }

    /** 只上报错误，不中断地图加载；用于可以跳过的问题。 */
    public void reportError(String message) {
        NetworkEngine.reportDesync("MapTrigger-Error (" + this.name + " id:" + this.rawId
                + " type:" + this.triggerType + "): " + message);
    }

    /** 输出触发器调试日志。 */
    public void debugLog(String message) {
        GameEngine.log("MapTrigger-Debug (" + this.rawId + " type:" + this.triggerType + "): " + message);
    }

    /** 触发器所属队伍。 */
    public PlayerTeam getTeam() {
        return this.team;
    }

    /** 地图对象中心的 x 坐标。 */
    public int getPositionX() {
        return (int) this.mapObject.tileRect.d();
    }

    /** 地图对象中心的 y 坐标。 */
    public int getPositionY() {
        return (int) this.mapObject.tileRect.e();
    }

    /**
     * 单位能否被本触发器影响：队伍必须匹配；配置了 {@code onlyIfEmpty} 时，
     * 已装载单位的运输单位会被排除。
     */
    /* JADX WARN: Multi-variable type inference failed */
    public boolean canAffectUnit(BaseUnit baseUnit) {
        PlayerTeam triggerTeam = getTeam();
        if (triggerTeam != null && baseUnit.team != triggerTeam) {
            return false;
        }
        if (hasDescription("onlyIfEmpty") && baseUnit.canTransportUnits()
                && (baseUnit instanceof TransportUnitInterface)
                && ((TransportUnitInterface) baseUnit).getTransportedUnitCount() > 0) {
            return false;
        }
        return true;
    }

    /**
     * 判断本 tick 是否应当激活。
     *
     * <p>把三类来源合在一起：{@code delay} 到期、激活组里已有触发器激活、
     * 自定义条件成立。{@code allToActivate} 决定这批来源要“全部成立”还是“任一成立”。
     * 成立后还要满足 {@code warmup}，才返回 true。
     */
    public boolean isTriggered() {
        boolean anySatisfied = false;
        boolean allSatisfied = true;
        int now = GameEngine.getInstance().gameTimeMillis;

        if (!this.hasCompleted && this.delay != -1) {
            if (this.delay <= now) {
                anySatisfied = true;
                this.hasCompleted = true;
            } else {
                allSatisfied = false;
            }
        }
        if (this.activatorGroup.hasTriggers()) {
            if (this.activatorGroup.anyActive()) {
                anySatisfied = true;
            } else {
                allSatisfied = false;
            }
        }
        if (this.conditions.size > 0) {
            for (TriggerCondition condition : this.conditions) {
                if (condition.a(this)) {
                    if (condition.b(this)) {
                        anySatisfied = true;
                    } else {
                        allSatisfied = false;
                    }
                }
            }
        }

        boolean triggered;
        if (this.allToActivate) {
            triggered = anySatisfied && allSatisfied;
        } else if (allSatisfied) {
            triggered = true;
        } else {
            triggered = anySatisfied;
        }

        if (triggered) {
            if (this.firstActiveTime == -1) {
                this.firstActiveTime = now;
            }
            if (this.warmup <= 0 || now >= this.firstActiveTime + this.warmup) {
                return true;
            }
            return false;
        }
        this.firstActiveTime = -1;
        return false;
    }
}
