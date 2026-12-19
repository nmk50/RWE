package com.corrodinggames.rts.gameFramework.mission;

import com.corrodinggames.rts.game.map.MapLoadException;
import com.corrodinggames.rts.game.units.UnitType;
import com.corrodinggames.rts.game.units.UnitTypeEnum;
import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.gameFramework.GameEngine;
import io.github.rwx.geometry.PointF;

import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 生存模式的一波敌人。
 *
 * <p>地图里的一行格式：
 * <pre>
 * +[分钟:]秒[消息][选项] -数量 单位, ...
 * ![选项]
 * </pre>
 * 例如 {@code +0:30[敌人的第一波][noTimer] -3 tank,2 hoverTank}。
 * 每个“数量 单位”条目各自变成一个 {@link WaveUnitGroup}。
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.n.g */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/n/g.class */
public class MissionWave {

    /** 本波包含的单位组。 */
    public ArrayList<WaveUnitGroup> waveGroups = new ArrayList();

    /** 本波开始时是否锁定后续生成。 */
    public boolean lockSpawn;

    /** 本波开始时是否解锁后续生成。 */
    public boolean unlockSpawn;

    /** 相对上一波的延迟秒数。 */
    public float timeSeconds;

    /** 在整局时间轴上的绝对触发秒数；由 {@link MissionEngine} 在加载后计算。 */
    public int scheduledTimeSeconds;

    /** 波次提示文本。 */
    public String messageText;

    /** 不显示倒计时。 */
    public boolean noTimer;

    /** 是否配置了提示文本。 */
    public boolean hasMessage;

    /** 所属任务引擎（合成外部类引用，原版字段名 {@code i}）。 */
    final MissionEngine missionEngine;

    public MissionWave(MissionEngine missionEngine) {
        this.missionEngine = missionEngine;
    }

    /** 解析一行波次配置；空行返回 false。 */
    public boolean parseWaveLine(String line) throws MapLoadException {
        String trimmed = line.trim();
        GameEngine.log("Got:" + trimmed);
        if (trimmed.length() == 0) {
            return false;
        }
        GameEngine.log("..");

        String durationToken = null;
        String messageToken = null;
        String optionsToken = null;
        String unitsToken = null;
        if (trimmed.startsWith("+")) {
            Matcher matcher = Pattern.compile("\\+([^ ]*)([^\\[-]*)(\\[(.*?)\\])? *(-.*)?")
                    .matcher(trimmed);
            if (!matcher.matches()) {
                throw new MapLoadException("Unknown wave line in map: " + trimmed);
            }
            durationToken = matcher.group(1);
            messageToken = matcher.group(2);
            optionsToken = matcher.group(4);
            unitsToken = matcher.group(5);
            GameEngine.log("Got o:" + optionsToken + " d:" + durationToken
                    + " dn:" + messageToken + " units:" + unitsToken);
        } else if (trimmed.startsWith("!")) {
            Matcher matcher = Pattern.compile("\\!(.*)").matcher(trimmed);
            if (!matcher.matches()) {
                throw new MapLoadException("Unknown wave line in map: " + trimmed);
            }
            optionsToken = matcher.group(1);
        } else {
            throw new MapLoadException("Unknown wave format: " + trimmed);
        }

        if (durationToken != null) {
            parseDuration(durationToken, trimmed);
        }
        if (messageToken != null) {
            this.messageText = messageToken.trim();
            this.hasMessage = true;
        }
        if (optionsToken != null) {
            parseOptions(optionsToken, trimmed);
        }
        if (unitsToken != null) {
            parseUnits(unitsToken, trimmed);
            return true;
        }
        return true;
    }

    /** 解析 {@code [分钟:]秒}，换算成秒。 */
    private void parseDuration(String durationToken, String line) throws MapLoadException {
        String[] parts = durationToken.trim().split(":");
        String minutesToken = "0";
        String secondsToken;
        if (parts.length == 1) {
            secondsToken = parts[0];
        } else if (parts.length == 2) {
            minutesToken = parts[0];
            secondsToken = parts[1];
        } else {
            throw new MapLoadException("Unknown time format in wave: " + line);
        }
        try {
            this.timeSeconds = Integer.parseInt(secondsToken)
                    + (Integer.parseInt(minutesToken) * 60);
        } catch (NumberFormatException e) {
            throw new MapLoadException("Failed to parse time on: " + line, e);
        }
    }

    /** 解析选项：lockSpawn / unlockSpawn / noTimer / paused / win。 */
    private void parseOptions(String optionsToken, String line) throws MapLoadException {
        for (String optionEntry : optionsToken.split(",")) {
            String[] parts = optionEntry.split(":");
            String option = parts[0].trim();
            if ("lockSpawn".equalsIgnoreCase(option)) {
                this.lockSpawn = true;
            } else if ("unlockSpawn".equalsIgnoreCase(option)) {
                this.unlockSpawn = true;
            } else if ("noTimer".equalsIgnoreCase(option)) {
                this.noTimer = true;
            } else if (!"paused".equalsIgnoreCase(option)
                    && !"win".equalsIgnoreCase(option)
                    && !VariableScope.nullOrMissingString.equalsIgnoreCase(option)) {
                throw new MapLoadException("Unknown wave option '" + option + "' in: " + line);
            }
        }
    }

    /** 解析 {@code -数量 单位, ...}，每个条目建立一个单位组。 */
    private void parseUnits(String unitsToken, String line) throws MapLoadException {
        String units = unitsToken.trim();
        if (units.startsWith("-")) {
            units = units.substring(1);
        }
        for (String unitEntry : units.split(",")) {
            String entry = unitEntry.trim();
            if (!entry.contains(" ")) {
                throw new MapLoadException("Unknown wave format '" + entry + "' in: " + line);
            }
            int space = entry.indexOf(" ");
            String countToken = entry.substring(0, space).trim();
            String unitName = entry.substring(space + 1).trim();
            try {
                int count = Integer.parseInt(countToken);
                UnitType unitType = UnitTypeEnum.getUnitTypeByName(unitName);
                if (unitType == null) {
                    throw new MapLoadException(
                            "Could not find unit '" + unitName + "' in: " + line);
                }
                WaveUnitGroup group = new WaveUnitGroup(this.missionEngine);
                group.mergeUnit(unitType, count);
                this.waveGroups.add(group);
            } catch (NumberFormatException e) {
                throw new MapLoadException(
                        "Expected starting number in wave format '" + entry + "' in: " + line);
            }
        }
    }

    /** 在任务引擎的当前生成点生成整波单位，并处理生成锁。 */
    public void spawn() {
        GameEngine.log("Activating wave");
        if (!this.missionEngine.waveSpawnPointInitialized) {
            this.missionEngine.refreshWaveSpawnPoint();
        }
        PointF spawnPoint = this.missionEngine.waveSpawnPoint;
        for (WaveUnitGroup group : this.waveGroups) {
            group.spawnAt(spawnPoint.x, spawnPoint.y);
        }
        if (!this.missionEngine.waveSpawnPointReady) {
            this.missionEngine.refreshWaveSpawnPoint();
        }
        if (this.lockSpawn) {
            this.missionEngine.waveSpawnPointReady = true;
        }
        if (this.unlockSpawn) {
            this.missionEngine.waveSpawnPointReady = false;
        }
    }
}
