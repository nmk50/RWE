package com.corrodinggames.rts.gameFramework.mission;

import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.ai.AIController;
import com.corrodinggames.rts.game.map.MapLoadException;
import com.corrodinggames.rts.game.map.MapObject;
import com.corrodinggames.rts.game.map.MapObjectLayer;
import com.corrodinggames.rts.game.units.*;
import com.corrodinggames.rts.game.units.buildings.CommandCenter;
import com.corrodinggames.rts.game.units.buildings.ResourceExtractor;
import com.corrodinggames.rts.game.units.buildings.turrets.TurretFactory;
import com.corrodinggames.rts.game.units.custom.CustomUnitConfig;
import com.corrodinggames.rts.game.units.custom.LocaleString;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.Serializable;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.effects.EffectManager;
import com.corrodinggames.rts.gameFramework.effects.SpriteSheet;
import com.corrodinggames.rts.gameFramework.network.GameInputStream;
import com.corrodinggames.rts.gameFramework.network.GameOutputStream;
import com.corrodinggames.rts.gameFramework.network.NetworkEngine;
import io.github.rwx.geometry.PointF;
import io.github.rwx.render.canvas.Paint;
import io.github.rwx.render.canvas.Typeface;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.n.f */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/n/f.class */
/**
 * 任务/地图脚本引擎：加载 map_info、触发器、波次和区域控制配置，并在每 tick 推进它们。
 *
 * <p>主要职责：
 * <ul>
 *   <li>读取地图模式（skirmish / survival / 区域控制）、队伍和胜利条件；</li>
 *   <li>创建 {@link MapTrigger} 并连接触发器的激活/停用关系；</li>
 *   <li>更新触发器、波次、区域控制和传送门；绘制任务文本与波次状态；</li>
 *   <li>把任务状态写入存档并读回。</li>
 * </ul>
 *
 * <p>字段名按用途命名。存档字段的读写顺序固定，改名不影响存档格式。
 */
public class MissionEngine extends Serializable {
    /** true = 允许输出触发器调试日志（还需开启 debug 模式）。 */
    public static boolean debugTriggersEnabled = false;
    /* JADX INFO: renamed from: b */
    int lastSaveTime;
    /* JADX INFO: renamed from: c */
    int lastAutosaveTime;
    /* JADX INFO: renamed from: d */
    PlayerTeam team3;
    /* JADX INFO: renamed from: e */
    WaveSpawnMode waveSpawnMode;
    /* JADX INFO: renamed from: h */
    public LocaleString introText;
    /* JADX INFO: renamed from: i */
    boolean hasMapText;
    /* JADX INFO: renamed from: j */
    boolean showIntro;
    /* JADX INFO: renamed from: k */
    public boolean isSurvival;
    /* JADX INFO: renamed from: l */
    public boolean survivalWavesClassic;
    /* JADX INFO: renamed from: m */
    boolean isDefeatWave;
    /* JADX INFO: renamed from: n */
    boolean isSkirmish;
    /* JADX INFO: renamed from: o */
    boolean shareFogWithAllies;
    /* JADX INFO: renamed from: p */
    boolean isTutorial;
    /* JADX INFO: renamed from: q */
    public boolean hasCameraStartMarker;
    /** 波次横幅标题画笔。 */
    public Paint waveBannerTitlePaint;
    /** 波次横幅副标题画笔。 */
    public Paint waveBannerSubtitlePaint;
    /** 波次倒计时文字画笔。 */
    public Paint waveStatusPaint;
    /** 波次倒计时副标题画笔。 */
    public Paint waveStatusSubtitlePaint;
    /** true = 使用 map_info 里的脚本波次，而不是程序生成波次。 */
    public boolean usesScriptedWaves;
    /** 本局默认的胜利条件检查模式；skirmish 时等于 waveSpawnMode。 */
    WaveSpawnMode defaultWaveSpawnMode = WaveSpawnMode.allUnitsAndBuildings;
    /** 任务目标列表（{@link TriggerWrapper}）。 */
    public ArrayList objectiveTriggers = new ArrayList();
    /** 当前波次编号。 */
    public int waveNumber = 0;
    /** 下一波的单位描述文本。 */
    String nextWaveDescription = null;
    /** 已生成的波次描述缓存。 */
    String waveDescriptionCache = null;
    /** 非经典模式下已生成的波次数。 */
    int waveCounter = 0;
    /** 经典模式下的基础单位数量。 */
    int classicWaveCounter = 2;
    /** 经典模式的波次等级，决定单位类型轮换。 */
    int classicWaveLevel = 1;
    /** 存档字段，含义未确认；读写位置固定。 */
    int savedStateExtra = 0;
    /** AI 难度，影响波次数量和倒计时。 */
    public int aiDifficulty = 0;
    /** 距离下一波的毫秒数。 */
    float waveCountdownMillis = 3000.0f;
    /** 波次横幅剩余显示时间。 */
    float waveBannerTimer = 0.0f;
    /** 波次横幅副标题剩余显示时间。 */
    float waveBannerSubTimer = 0.0f;
    /** 任务模式（当前只有 normal）。 */
    MissionMode missionMode = MissionMode.normal;
    /** 攻击点列表，波次从这里随机选出生点。 */
    ArrayList attackPoints = new ArrayList();
    final boolean I = true;
    /** 地图触发器列表。 */
    public ArrayList<MapTrigger> triggers = new ArrayList();
    /** 查找地图点时的临时结果，避免每次分配。 */
    PointF targetPointScratch = new PointF();
    /** 菜单背景地图的 camera_pan 序号。 */
    int cameraPanIndex = 0;
    /** 到达相机平移点后的等待时间。 */
    float cameraPanCooldown = 0.0f;
    /** 脚本波次列表（{@link MissionWave}）。 */
    public ArrayList waves = new ArrayList();
    /** 当前波次的出生点。 */
    PointF waveSpawnPoint = new PointF();
    /** true = 出生点已选定。 */
    boolean waveSpawnPointReady = false;
    /** true = 已经选过出生点。 */
    boolean waveSpawnPointInitialized = false;
    /** 普通波次的单位池。 */
    ArrayList survivalUnitPool = new ArrayList();
    /** Boss 波次的单位池。 */
    ArrayList bossUnitPool = new ArrayList();
    AreaControlMode areaControlMode;
    MapPortalMode mapPortalMode;
    public io.github.rwx.map.multiplayer.LinkedWorldState linkedWorldState;
    boolean areaControlEditorModified;
    boolean mapPortalEditorModified;

    public void warn(String str) {
        GameEngine.log("MissionEngine", "Map warning: " + str);
        NetworkEngine.showMessageToAll((String) null, "Map error: " + str);
    }

    @Override // com.corrodinggames.rts.gameFramework.Serializable
    public void a(GameOutputStream gameOutputStream) throws IOException {
        gameOutputStream.writeBoolean(this.showIntro);
        gameOutputStream.writeInt(this.waveNumber);
        gameOutputStream.writeInt(this.waveCounter);
        gameOutputStream.writeInt(this.classicWaveCounter);
        gameOutputStream.writeInt(this.classicWaveLevel);
        gameOutputStream.writeInt(this.savedStateExtra);
        gameOutputStream.writeFloat(this.waveCountdownMillis);
        gameOutputStream.writeFloat(this.waveBannerTimer);
        gameOutputStream.writeFloat(this.waveBannerSubTimer);
        gameOutputStream.writeBoolean(this.isDefeatWave);
        boolean hasAreaControlMode = this.areaControlMode != null && this.areaControlMode.getZoneCount() > 0;
        boolean hasMapPortalMode = this.mapPortalMode != null && this.mapPortalMode.getPortalCount() > 0;
        int missionStateVersion = this.linkedWorldState != null ? 9 : (hasAreaControlMode || hasMapPortalMode) ? 8 : 6;
        gameOutputStream.writeInt(missionStateVersion);
        gameOutputStream.writeInt(this.triggers.size());
        for (MapTrigger mapTrigger : this.triggers) {
            gameOutputStream.writeStringUTF(mapTrigger.uniqueId);
            gameOutputStream.writeBoolean(mapTrigger.isActive);
            gameOutputStream.writeInt(mapTrigger.activationTime);
            gameOutputStream.writeInt(mapTrigger.l);
            gameOutputStream.writeBoolean(mapTrigger.hasCompleted);
            gameOutputStream.writeInt(mapTrigger.firstActiveTime);
        }
        gameOutputStream.writeInt(this.aiDifficulty);
        gameOutputStream.writeBoolean(this.survivalWavesClassic);
        if (missionStateVersion >= 7) {
            gameOutputStream.writeBoolean(hasAreaControlMode);
            if (hasAreaControlMode) {
                if (missionStateVersion >= 8) {
                    this.areaControlMode.writeSnapshot(gameOutputStream);
                } else {
                    this.areaControlMode.writeState(gameOutputStream);
                }
            }
        }
        if (missionStateVersion >= 8) {
            gameOutputStream.writeBoolean(hasMapPortalMode);
            if (hasMapPortalMode) {
                this.mapPortalMode.writeSnapshot(gameOutputStream);
            }
        }
        if (missionStateVersion >= 9) gameOutputStream.writeBytesWithLength(this.linkedWorldState.snapshot());
    }

    public void a(GameInputStream gameInputStream) throws IOException {
        this.showIntro = gameInputStream.readBoolean();
        this.waveNumber = gameInputStream.readInt();
        this.waveCounter = gameInputStream.readInt();
        this.classicWaveCounter = gameInputStream.readInt();
        this.classicWaveLevel = gameInputStream.readInt();
        this.savedStateExtra = gameInputStream.readInt();
        this.waveCountdownMillis = gameInputStream.readFloat();
        this.waveBannerTimer = gameInputStream.readFloat();
        this.waveBannerSubTimer = gameInputStream.readFloat();
        this.isDefeatWave = gameInputStream.readBoolean();
        int i = gameInputStream.readInt();
        if (i >= 1) {
            int i2 = gameInputStream.readInt();
            for (int i3 = 0; i3 < i2; i3++) {
                String utf = gameInputStream.readUTF();
                boolean z = gameInputStream.readBoolean();
                int i4 = 0;
                int i5 = 0;
                boolean z2 = false;
                int i6 = 0;
                if (i >= 2) {
                    i4 = gameInputStream.readInt();
                    i5 = gameInputStream.readInt();
                }
                if (i >= 3) {
                    z2 = gameInputStream.readBoolean();
                }
                if (i >= 4) {
                    i6 = gameInputStream.readInt();
                }
                MapTrigger mapTriggerE = findTriggerByUniqueId(utf);
                if (mapTriggerE == null) {
                    GameEngine.logColored("MissionEngine:readIn: Could not find saved trigger:" + utf + " for de/activation");
                } else {
                    mapTriggerE.isActive = z;
                    mapTriggerE.activationTime = i4;
                    mapTriggerE.l = i5;
                    mapTriggerE.hasCompleted = z2;
                    mapTriggerE.firstActiveTime = i6;
                }
            }
        }
        if (i >= 5) {
            this.aiDifficulty = gameInputStream.readInt();
        }
        if (i >= 6) {
            this.survivalWavesClassic = gameInputStream.readBoolean();
        } else {
            this.survivalWavesClassic = true;
        }
        if (i >= 7) {
            boolean hasAreaControlMode = gameInputStream.readBoolean();
            if (hasAreaControlMode) {
                if (i >= 8) {
                    this.areaControlMode = AreaControlMode.readSnapshot(gameInputStream, GameEngine.getInstance().tileMap.objectsLayer);
                } else if (this.areaControlMode != null) {
                    this.areaControlMode.readState(gameInputStream);
                } else {
                    AreaControlMode.skipState(gameInputStream);
                }
            }
        }
        if (i >= 8) {
            boolean hasMapPortalMode = gameInputStream.readBoolean();
            if (hasMapPortalMode) {
                this.mapPortalMode = MapPortalMode.readSnapshot(gameInputStream, GameEngine.getInstance().tileMap.objectsLayer);
            } else {
                this.mapPortalMode = null;
            }
        }
        this.linkedWorldState = null;
        if (i >= 9) {
            int length = gameInputStream.readInt();
            if (length < 1 || length > 8 * 1024 * 1024) throw new IOException("Invalid linked world metadata");
            byte[] bytes = new byte[length];
            new java.io.DataInputStream(gameInputStream.getActiveInputStream()).readFully(bytes);
            this.linkedWorldState = io.github.rwx.map.multiplayer.LinkedWorldState.restore(bytes);
        }
    }

    public void logTrigger(String str) {
        GameEngine.log("MissionEngine:triggerLog", str);
    }

    public boolean isSkirmishMode() {
        return this.isSkirmish;
    }

    public boolean isShareFogWithAllies() {
        return this.shareFogWithAllies;
    }

    private static boolean isMapModeAllowed(GameEngine gameEngine) {
        if (!gameEngine.isNetworkGameActive()) {
            return true;
        }
        return gameEngine.networkEngine != null && gameEngine.networkEngine.p2pSession;
    }

    public void collectObjectives() {
        for (MapTrigger mapTrigger : this.triggers) {
            if (mapTrigger.triggerType == TriggerType.objective) {
                boolean z = false;
                Iterator it = this.objectiveTriggers.iterator();
                while (it.hasNext()) {
                    if (((TriggerWrapper) it.next()).trigger == mapTrigger) {
                        z = true;
                    }
                }
                if (!z) {
                    TriggerWrapper triggerWrapper = new TriggerWrapper();
                    triggerWrapper.trigger = mapTrigger;
                    this.objectiveTriggers.add(triggerWrapper);
                    GameEngine.log("Found objective: " + triggerWrapper.a());
                }
            }
        }
    }

    public static void reportScriptError(String str) {
        GameEngine.getInstance();
        GameEngine.log("MissionEngine", str);
        NetworkEngine.reportDesync(str);
    }

    public MapTrigger findTriggerByRawId(String str) {
        String strTrim = str.trim();
        for (MapTrigger mapTrigger : this.triggers) {
            if (mapTrigger.rawId != null && mapTrigger.rawId.equalsIgnoreCase(strTrim)) {
                return mapTrigger;
            }
        }
        return null;
    }

    public MapTrigger findTriggerByUniqueId(String str) {
        String strTrim = str.trim();
        for (MapTrigger mapTrigger : this.triggers) {
            if (mapTrigger.uniqueId.equalsIgnoreCase(strTrim)) {
                return mapTrigger;
            }
        }
        return null;
    }

    public PointF findPoint(String str) {
        MapObjectLayer mapObjectLayer = GameEngine.getInstance().tileMap.objectsLayer;
        if (mapObjectLayer != null) {
            for (MapObject mapObject : mapObjectLayer.mapObjects) {
                if ("point".equalsIgnoreCase(mapObject.type) && mapObject.normalizedName != null && mapObject.normalizedName.equalsIgnoreCase(str)) {
                    this.targetPointScratch.a(mapObject.x, mapObject.y);
                    return this.targetPointScratch;
                }
            }
            return null;
        }
        return null;
    }

    public AreaControlMode ensureAreaControlEditorMode() {
        if (this.areaControlMode == null) {
            this.areaControlMode = AreaControlMode.createForEditor();
        }
        return this.areaControlMode;
    }

    public MapPortalMode ensureMapPortalEditorMode() {
        if (this.mapPortalMode == null) {
            this.mapPortalMode = MapPortalMode.createForEditor();
        }
        return this.mapPortalMode;
    }

    public boolean requestMapPortalJumpAt(float x, float y) {
        return this.mapPortalMode != null && this.mapPortalMode.requestJumpAt(x, y);
    }

    public boolean hasMapPortalMode() {
        return this.mapPortalMode != null && this.mapPortalMode.getPortalCount() > 0;
    }

    public float[] getMapPortalCenter(String portalId) {
        return this.mapPortalMode == null ? null : this.mapPortalMode.getPortalCenter(portalId);
    }

    public void validateLinkedEliminationMode() {
        if (!this.isSkirmish || this.isSurvival || this.areaControlMode != null
                || this.waveSpawnMode != WaveSpawnMode.noConstructionOrTech) {
            throw new IllegalStateException("Linked multiplayer supports ordinary skirmish elimination; explicit map objectives are unsupported");
        }
    }

    public MapPortalMode getLinkedPortalMode() {
        return this.mapPortalMode;
    }

    public String[] getMapPortalTargetMapIds() {
        return this.mapPortalMode == null ? new String[0] : this.mapPortalMode.getTargetMapIds();
    }

    public int addAreaControlEditorZone(float x, float y, boolean circle) throws MapLoadException {
        return addAreaControlEditorZone(x, y, circle, circle ? 320.0f : 420.0f, circle ? 320.0f : 260.0f);
    }

    public void loadMap(final boolean boolean1) throws MapLoadException {
        final GameEngine instance = GameEngine.getInstance();
        this.areaControlMode = null;
        this.mapPortalMode = null;
        this.areaControlEditorModified = false;
        this.mapPortalEditorModified = false;
        this.hasCameraStartMarker = false;
        this.lastSaveTime = instance.gameTimeMillis - 1000;
        this.lastAutosaveTime = instance.gameTimeMillis - 1000;
        (this.waveBannerTitlePaint = new Paint()).a(255, 255, 255, 255);
        this.waveBannerTitlePaint.a(true);
        this.waveBannerTitlePaint.a(Paint.Align.CENTER);
        this.waveBannerTitlePaint.a(Typeface.a(Typeface.c, 1));
        instance.updatePaintTextSize(this.waveBannerTitlePaint, 24.0f);
        (this.waveStatusPaint = new Paint()).a(255, 255, 255, 255);
        this.waveStatusPaint.a(true);
        this.waveStatusPaint.a(Paint.Align.CENTER);
        instance.updatePaintTextSize(this.waveStatusPaint, 18.0f);
        (this.waveStatusSubtitlePaint = new Paint()).a(255, 255, 255, 255);
        this.waveStatusSubtitlePaint.a(true);
        this.waveStatusSubtitlePaint.a(Paint.Align.CENTER);
        instance.updatePaintTextSize(this.waveStatusSubtitlePaint, 14.0f);
        (this.waveBannerSubtitlePaint = new Paint()).a(this.waveStatusSubtitlePaint);
        instance.updatePaintTextSize(this.waveBannerSubtitlePaint, 18.0f);
        this.showIntro = true;
        boolean b = false;
        MapObject objectByName = null;
        if (instance.tileMap.objectsLayer == null) {
            GameEngine.log("MissionEngine", "Error: 'triggers' object layer is missing from this map");
            b = true;
        } else {
            objectByName = instance.tileMap.objectsLayer.findObjectByName("map_info");
        }
        if (objectByName == null) {
            GameEngine.log("MissionEngine", "Error: map_info is missing from this map");
            b = true;
        }
        if (objectByName != null && objectByName.getDescription("type") == null) {
            this.warn("type is missing from map_info");
            b = true;
        }
        if (b) {
            GameEngine.log("MissionEngine", "Defaulting to skirmish");
            this.isSkirmish = true;
            this.waveSpawnMode = WaveSpawnMode.noConstructionOrTech;
            return;
        }
        final String mapMode = AreaControlMode.readMode(objectByName);
        final boolean areaControlMap = AreaControlMode.isAreaControlMode(mapMode);
        if (mapMode != null && !areaControlMap) {
            throw new MapLoadException("Unsupported map mode: " + mapMode);
        }
        if (areaControlMap && !isMapModeAllowed(instance)) {
            throw new MapLoadException("Area control maps can be used in single-player or P2P multiplayer only");
        }
        this.isSurvival = "survival".equalsIgnoreCase(objectByName.getDescription("type"));
        if (this.isSurvival) {
            this.survivalWavesClassic = "true".equalsIgnoreCase(objectByName.getDescription("survivalWavesClassic"));
            if (this.survivalWavesClassic) {
                GameEngine.log("Classic survial waves selected");
            }
            this.initSurvivalUnitPools();
            this.isTutorial = false;
            this.aiDifficulty = instance.settingsEngine.aiDifficulty;
            if (!this.survivalWavesClassic) {
                this.waveCountdownMillis = 1200.0f;
                if (this.aiDifficulty < 0) {
                    this.waveCountdownMillis = 3000.0f;
                }
            } else {
                this.waveCountdownMillis = 3000.0f;
            }
        }
        final String description = objectByName.getDescription("survivalWaves");
        if (description != null) {
            this.parseSurvivalWaves(description);
        }
        final String description2 = objectByName.getDescription("startWithMusic");
        if (description2 != null) {
            instance.musicManager.playMusic(description2);
        }
        this.isSkirmish = "skirmish".equalsIgnoreCase(objectByName.getDescription("type"));
        if (this.isSkirmish) {
            this.waveSpawnMode = WaveSpawnMode.noConstructionOrTech;
        }
        this.shareFogWithAllies = "true".equalsIgnoreCase(objectByName.getDescription("shareFogWithAllies"));
        final String description3 = objectByName.getDescription("winCondition");
        if (description3 == null && !this.isSkirmish && !areaControlMap) {
            throw new MapLoadException("win condition not set");
        }
        if (description3 != null) {
            if (description3.equalsIgnoreCase("none")) {
                this.waveSpawnMode = WaveSpawnMode.none;
            } else if (description3.equalsIgnoreCase("allUnitsAndBuildings")) {
                this.waveSpawnMode = WaveSpawnMode.allUnitsAndBuildings;
            } else if (description3.equalsIgnoreCase("allBuildings")) {
                this.waveSpawnMode = WaveSpawnMode.allBuildings;
            } else if (description3.equalsIgnoreCase("mainBuilings")) {
                this.waveSpawnMode = WaveSpawnMode.mainBuildings;
            } else if (description3.equalsIgnoreCase("mainBuildings")) {
                this.waveSpawnMode = WaveSpawnMode.mainBuildings;
            } else if (description3.equalsIgnoreCase("commandCenter")) {
                this.waveSpawnMode = WaveSpawnMode.commandCenter;
            } else {
                if (!description3.equalsIgnoreCase("requiredObjectives")) {
                    throw new MapLoadException("unknown win condition:" + description3);
                }
                this.waveSpawnMode = WaveSpawnMode.requiredObjectives;
            }
        }
        if (this.isSkirmish) {
            this.defaultWaveSpawnMode = this.waveSpawnMode;
        }
        if (areaControlMap) {
            this.waveSpawnMode = WaveSpawnMode.none;
            this.defaultWaveSpawnMode = WaveSpawnMode.none;
        }
        this.introText = objectByName.createLocaleStringFromProperty("introText", null);
        if (this.introText != null) {
            this.introText.replaceAll("\\\\n", "\n");
            if (this.introText.isEmpty()) {
                this.introText = null;
            }
        }
        if (!instance.isInNetworkOrReplay() && !this.isSkirmish) {
            this.team3 = PlayerTeam.getTeamById(3);
            if (this.team3 != null) {
                this.team3.teamColorId = 0;
            }
        }
        if (instance.isInNetworkOrReplay()) {
        }
        for (final MapObject mapObject : instance.tileMap.objectsLayer.mapObjects) {
            if ("team_info".equalsIgnoreCase(mapObject.type)) {
                final int int1 = Integer.parseInt(mapObject.getPropertyOrDefault("team", "-2"));
                if (int1 == -2) {
                    throw new RuntimeException("cannot find team for:" + mapObject.name);
                }
                final PlayerTeam k = PlayerTeam.getTeamById(int1);
                if (k == null) {
                    GameEngine.logColored("No team loaded for:" + int1 + " skipping");
                    continue;
                }
                final Integer integerProperty = mapObject.getIntegerProperty("credits");
                if (integerProperty != null) {
                    k.credits = integerProperty;
                }
                if (mapObject.getDescription("basicAI") != null && instance.isSinglePlayerGame() && k instanceof AIController) {
                    GameEngine.logColored("Using basic AI:" + int1 + " by map request");
                    ((AIController) k).isAggressive = true;
                }
                final String description4 = mapObject.getDescription("lockAiDifficulty");
                if (description4 != null && k instanceof AIController) {
                    GameEngine.logColored("Locking lockAiDifficulty:" + int1 + " by map request to: " + description4);
                    final AIController aiController = (AIController) k;
                    aiController.teamPingTime = Integer.parseInt(description4);
                    aiController.isTeamLocked = true;
                    instance.networkEngine.updateAiTeamNames();
                }
                if (mapObject.getDescription("disabledAI") != null && instance.isSinglePlayerGame() && k instanceof AIController) {
                    GameEngine.logColored("Disabling AI:" + int1 + " by map request");
                    ((AIController) k).canBuild = true;
                }
                final String description5 = mapObject.getDescription("allyGroup");
                if (description5 != null && instance.isSinglePlayerGame()) {
                    k.teamColorId = Integer.parseInt(description5);
                }
                final String description6 = mapObject.getDescription("ai");
                if (description6 != null) {
                    k.isTeamObserver = description6.equalsIgnoreCase("survival");
                }
            }
            if ("camera_start".equalsIgnoreCase(mapObject.name) && !boolean1) {
                instance.centerViewpoint(mapObject.x, mapObject.y);
                this.hasCameraStartMarker = true;
                final Integer integerProperty2 = mapObject.getIntegerProperty("zoomTo");
                if (integerProperty2 != null) {
                    instance.targetZoom = integerProperty2;
                }
            }
            if ("attack_point".equalsIgnoreCase(mapObject.name)) {
                this.attackPoints.add(new PointF(mapObject.x, mapObject.y));
            }
            if ("rotate".equalsIgnoreCase(mapObject.type)) {
                final float float1 = Float.parseFloat(mapObject.getDescription("dir"));
                for (final BaseUnit am : BaseUnit.bE) {
                    if (am instanceof OrderableUnit && !am.isBuildingInstance() && mapObject.containsUnitPosition(am)) {
                        am.rotationSpeed = float1;
                    }
                }
            }
            if ("fall".equalsIgnoreCase(mapObject.type)) {
                for (final BaseUnit am2 : BaseUnit.bE) {
                    if (am2 instanceof OrderableUnit && !am2.isBuildingInstance() && mapObject.containsUnitPosition(am2)) {
                        am2.startFalling();
                    }
                }
            }
            if ("set_team".equalsIgnoreCase(mapObject.type)) {
                final int unitSelected = Integer.parseInt(mapObject.getDescription("team"));
                for (final BaseUnit am3 : BaseUnit.bE) {
                    if (am3 instanceof OrderableUnit && mapObject.containsUnitPosition(am3)) {
                        am3.setUnitSelected(unitSelected);
                    }
                }
            }
            if ("ai_allow_full_use".equalsIgnoreCase(mapObject.type)) {
                for (final BaseUnit am4 : BaseUnit.bE) {
                    if (am4 instanceof OrderableUnit && mapObject.containsUnitPosition(am4)) {
                        ((OrderableUnit) am4).isActive = false;
                    }
                }
            }
            if ("disable_unit_ai".equalsIgnoreCase(mapObject.type)) {
                for (final BaseUnit am5 : BaseUnit.bE) {
                    if (am5 instanceof OrderableUnit && mapObject.containsUnitPosition(am5)) {
                        am5.isAIUnit = true;
                    }
                }
            }
        }
        for (final BaseUnit baseUnit : BaseUnit.bE) {
            if (!baseUnit.isHelperObject() && !(baseUnit instanceof Tree) && !baseUnit.isBuildingInstance() && baseUnit.transportContainer == null && baseUnit.parentEntity == null) {
                BaseUnit baseUnit2 = null;
                float float1 = 4900.0f;
                for (final BaseUnit baseUnit3 : BaseUnit.bE) {
                    if (baseUnit3.canTransportUnits() && baseUnit != baseUnit3 && (baseUnit.team == PlayerTeam.TEAM_ALL || baseUnit3.team.isSameTeam(baseUnit.team))) {
                        final float distanceSq = Utility.distanceSq(baseUnit3.posX, baseUnit3.posY, baseUnit.posX, baseUnit.posY);
                        if (distanceSq >= float1 || !baseUnit3.canLoadUnit(baseUnit, true)) {
                            continue;
                        }
                        baseUnit2 = baseUnit3;
                        float1 = distanceSq;
                    }
                }
                if (baseUnit2 == null) {
                    continue;
                }
                baseUnit2.loadUnit(baseUnit, true);
            }
        }
        if (areaControlMap) {
            this.areaControlMode = AreaControlMode.fromMap(objectByName, instance.tileMap.objectsLayer);
            GameEngine.log("MissionEngine", "Area control mode enabled");
        }
        if (MapPortalMode.hasMapLinks(objectByName, instance.tileMap.objectsLayer)) {
            this.mapPortalMode = MapPortalMode.fromMap(objectByName, instance.tileMap.objectsLayer);
            GameEngine.log("MissionEngine", "Map links enabled with " + this.mapPortalMode.getPortalCount() + " portals");
        }
        this.triggers.clear();
        for (final MapObject a : instance.tileMap.objectsLayer.mapObjects) {
            if (!"team_info".equalsIgnoreCase(a.type) && !"point".equalsIgnoreCase(a.type) && !"camera_pan".equalsIgnoreCase(a.type) && !"camera_start".equalsIgnoreCase(a.name) && !"map_info".equalsIgnoreCase(a.name) && !"attack_point".equalsIgnoreCase(a.name) && !"rotate".equalsIgnoreCase(a.type) && !"fall".equalsIgnoreCase(a.type) && !"set_team".equalsIgnoreCase(a.type) && !"ai_allow_full_use".equalsIgnoreCase(a.type) && !"disable_unit_ai".equalsIgnoreCase(a.type) && !AreaControlMode.isControlZoneObject(a) && !MapPortalMode.isPortalObject(a)) {
                if ("info".equalsIgnoreCase(a.type)) {
                    continue;
                }
                if (a.properties == null) {
                    reportScriptError("Error: Skipping trigger:" + a.name + " - no properties found");
                } else {
                    final MapTrigger a2 = TriggerFactory.a(this, a);
                    if (a2 == null) {
                        continue;
                    }
                    this.triggers.add(a2);
                }
            }
        }
        for (final MapTrigger a3 : this.triggers) {
            String s = a3.getDescription("activateIds");
            if (s == null) {
                s = a3.getDescription("alsoActivate");
            }
            if (s != null) {
                final String[] split = s.split(",");
                for (int length = split.length, i = 0; i < length; ++i) {
                    final MapTrigger d = this.findTriggerByRawId(split[i]);
                    if (d == null) {
                        a3.reportError("linkedTo target not found: " + s);
                        GameEngine.log("Possible IDs:");
                        for (final MapTrigger mapTrigger : this.triggers) {
                            if (mapTrigger.rawId != null) {
                                GameEngine.log(mapTrigger.rawId);
                            }
                        }
                        GameEngine.log("--------");
                    } else {
                        d.activatorGroup.add(a3);
                    }
                }
            }
            String s2 = a3.getDescription("whenActivatedIds");
            if (s2 == null) {
                s2 = a3.getDescription("activatedBy");
            }
            if (s2 != null) {
                for (final String string : s2.split(",")) {
                    final MapTrigger d2 = this.findTriggerByRawId(string);
                    if (d2 == null) {
                        a3.reportError("linkedFrom target not found: " + string);
                    } else {
                        a3.activatorGroup.add(d2);
                    }
                }
            }
            final String b2 = a3.getDescription("deactivatedBy");
            if (b2 != null) {
                for (final String string2 : b2.split(",")) {
                    final MapTrigger d3 = this.findTriggerByRawId(string2);
                    if (d3 == null) {
                        a3.reportError("deactivatedBy: target not found: " + string2);
                    } else {
                        a3.deactivatorGroup.add(d3);
                    }
                }
            }
        }
        GameEngine.log("Found " + this.triggers.size() + " map triggers");
        for (final MapTrigger mapTrigger2 : this.triggers) {
            final String[] unvisitedPropertyNames = mapTrigger2.mapObject.getUnvisitedPropertyNames();
            for (int unitSelected = unvisitedPropertyNames.length, l = 0; l < unitSelected; ++l) {
                mapTrigger2.reportError("Key was not used: " + unvisitedPropertyNames[l]);
            }
        }
        this.collectObjectives();
    }

    public int addAreaControlEditorZoneBounds(float left, float top, float right, float bottom, boolean circle) throws MapLoadException {
        float width = Math.abs(right - left);
        float height = Math.abs(bottom - top);
        if (circle) {
            float diameter = Math.min(width, height);
            if (diameter <= 0.0f) {
                diameter = 320.0f;
            }
            float centerX = (left + right) * 0.5f;
            float centerY = (top + bottom) * 0.5f;
            return addAreaControlEditorZone(centerX, centerY, true, diameter, diameter);
        }
        if (width <= 0.0f) {
            width = 420.0f;
        }
        if (height <= 0.0f) {
            height = 260.0f;
        }
        float centerX = (left + right) * 0.5f;
        float centerY = (top + bottom) * 0.5f;
        return addAreaControlEditorZone(centerX, centerY, false, width, height);
    }

    public String removeAreaControlEditorZone(float x, float y) throws MapLoadException {
        GameEngine gameEngine = GameEngine.getInstance();
        if (gameEngine == null || gameEngine.tileMap == null) {
            throw new MapLoadException("No map loaded");
        }
        if (this.areaControlMode == null || this.areaControlMode.getZoneCount() == 0) {
            return null;
        }
        MapObject removed = this.areaControlMode.removeEditorZoneAt(x, y);
        if (removed == null) {
            return null;
        }
        if (gameEngine.tileMap.objectsLayer != null && gameEngine.tileMap.objectsLayer.mapObjects != null) {
            gameEngine.tileMap.objectsLayer.mapObjects.remove(removed);
        }
        this.areaControlEditorModified = true;
        if (this.areaControlMode.getZoneCount() == 0) {
            this.areaControlMode = null;
        }
        String id = removed.getDescription("id");
        if (id == null || id.trim().length() == 0) {
            id = removed.name;
        }
        if (id == null || id.trim().length() == 0) {
            id = "zone";
        }
        return id;
    }

    public AreaControlMode.EditorZoneProperties getAreaControlEditorZone(float x, float y) throws MapLoadException {
        GameEngine gameEngine = GameEngine.getInstance();
        if (gameEngine == null || gameEngine.tileMap == null) {
            throw new MapLoadException("No map loaded");
        }
        if (this.areaControlMode == null || this.areaControlMode.getZoneCount() == 0) {
            return null;
        }
        return this.areaControlMode.getEditorZonePropertiesAt(x, y);
    }

    public int addAreaControlEditorZone(float x, float y, boolean circle, float width, float height) throws MapLoadException {
        GameEngine gameEngine = GameEngine.getInstance();
        if (gameEngine == null || gameEngine.tileMap == null) {
            throw new MapLoadException("No map loaded");
        }
        if (width <= 0.0f || height <= 0.0f) {
            throw new MapLoadException("Area zone size must be greater than 0");
        }
        AreaControlMode mode = ensureAreaControlEditorMode();
        MapObjectLayer layer = ensureAreaControlEditorObjectLayer(gameEngine);
        int zoneIndex = mode.getZoneCount();
        MapObject object = createAreaControlEditorObject(gameEngine, layer, zoneIndex, x, y, circle, width, height);
        layer.mapObjects.add(object);
        int count = mode.addEditorZone(object);
        this.areaControlEditorModified = true;
        return count;
    }

    public int getAreaControlEditorScoreLimit() throws MapLoadException {
        if (this.areaControlMode == null || this.areaControlMode.getZoneCount() == 0) {
            throw new MapLoadException("No area control zones are active");
        }
        return this.areaControlMode.getScoreLimit();
    }

    public String updateAreaControlEditorZone(float x, float y, AreaControlMode.EditorZoneProperties properties) throws MapLoadException {
        GameEngine gameEngine = GameEngine.getInstance();
        if (gameEngine == null || gameEngine.tileMap == null) {
            throw new MapLoadException("No map loaded");
        }
        if (this.areaControlMode == null || this.areaControlMode.getZoneCount() == 0) {
            return null;
        }
        String id = this.areaControlMode.updateEditorZoneAt(x, y, properties);
        if (id != null) {
            this.areaControlEditorModified = true;
        }
        return id;
    }

    public void updateAreaControlEditorScoreLimit(int scoreLimit) throws MapLoadException {
        if (this.areaControlMode == null || this.areaControlMode.getZoneCount() == 0) {
            throw new MapLoadException("No area control zones are active");
        }
        this.areaControlMode.setEditorScoreLimit(scoreLimit);
        this.areaControlEditorModified = true;
    }

    public int addMapPortalEditorPortalBounds(float left, float top, float right, float bottom, boolean circle, String targetMapId, String targetPortalId) throws MapLoadException {
        float width = Math.abs(right - left);
        float height = Math.abs(bottom - top);
        if (circle) {
            float diameter = Math.min(width, height);
            if (diameter <= 0.0f) {
                diameter = 320.0f;
            }
            float centerX = (left + right) * 0.5f;
            float centerY = (top + bottom) * 0.5f;
            return addMapPortalEditorPortal(centerX, centerY, true, diameter, diameter, targetMapId, targetPortalId);
        }
        if (width <= 0.0f) {
            width = 360.0f;
        }
        if (height <= 0.0f) {
            height = 220.0f;
        }
        float centerX = (left + right) * 0.5f;
        float centerY = (top + bottom) * 0.5f;
        return addMapPortalEditorPortal(centerX, centerY, false, width, height, targetMapId, targetPortalId);
    }

    public String removeMapPortalEditorPortal(float x, float y) throws MapLoadException {
        GameEngine gameEngine = GameEngine.getInstance();
        if (gameEngine == null || gameEngine.tileMap == null) {
            throw new MapLoadException("No map loaded");
        }
        if (this.mapPortalMode == null || this.mapPortalMode.getPortalCount() == 0) {
            return null;
        }
        MapObject removed = this.mapPortalMode.removeEditorPortalAt(x, y);
        if (removed == null) {
            return null;
        }
        this.mapPortalEditorModified = true;
        if (gameEngine.tileMap.objectsLayer != null && gameEngine.tileMap.objectsLayer.mapObjects != null) {
            gameEngine.tileMap.objectsLayer.mapObjects.remove(removed);
        }
        String id = removed.getDescription("id");
        return id == null || id.trim().length() == 0 ? removed.name : id;
    }

    public MapPortalMode.EditorPortalProperties getMapPortalEditorPortal(float x, float y) throws MapLoadException {
        GameEngine gameEngine = GameEngine.getInstance();
        if (gameEngine == null || gameEngine.tileMap == null) {
            throw new MapLoadException("No map loaded");
        }
        if (this.mapPortalMode == null || this.mapPortalMode.getPortalCount() == 0) {
            return null;
        }
        return this.mapPortalMode.getEditorPortalPropertiesAt(x, y);
    }

    public String updateMapPortalEditorPortal(float x, float y, MapPortalMode.EditorPortalProperties properties) throws MapLoadException {
        GameEngine gameEngine = GameEngine.getInstance();
        if (gameEngine == null || gameEngine.tileMap == null) {
            throw new MapLoadException("No map loaded");
        }
        if (this.mapPortalMode == null || this.mapPortalMode.getPortalCount() == 0) {
            return null;
        }
        String id = this.mapPortalMode.updateEditorPortalAt(x, y, properties);
        if (id != null) {
            this.mapPortalEditorModified = true;
        }
        return id;
    }

    public int addMapPortalEditorPortal(float x, float y, boolean circle, float width, float height, String targetMapId, String targetPortalId) throws MapLoadException {
        GameEngine gameEngine = GameEngine.getInstance();
        if (gameEngine == null || gameEngine.tileMap == null) {
            throw new MapLoadException("No map loaded");
        }
        if (circle) {
            float diameter = Math.min(width, height);
            width = diameter;
            height = diameter;
        }
        if (width <= 0.0f || height <= 0.0f) {
            throw new MapLoadException("Map portal size must be greater than 0");
        }
        MapPortalMode mode = ensureMapPortalEditorMode();
        MapObjectLayer layer = ensureAreaControlEditorObjectLayer(gameEngine);
        int portalIndex = mode.getPortalCount();
        MapObject object = createMapPortalEditorObject(gameEngine, layer, portalIndex, x, y, circle, width, height, targetMapId, targetPortalId);
        layer.mapObjects.add(object);
        int count = mode.addEditorPortal(object);
        this.mapPortalEditorModified = true;
        return count;
    }

    public void exportEditorMap(String targetPath) throws MapLoadException, IOException {
        GameEngine gameEngine = GameEngine.getInstance();
        if (gameEngine == null || gameEngine.tileMap == null || gameEngine.currentMapPath == null || gameEngine.currentMapPath.length() == 0) {
            throw new IOException("No source map loaded");
        }
        AreaControlMode areaMode = this.areaControlMode;
        MapPortalMode portalMode = this.mapPortalMode;
        boolean hasAreaZones = areaMode != null && areaMode.getZoneCount() > 0;
        boolean hasMapPortals = portalMode != null && portalMode.getPortalCount() > 0;
        boolean mapPortalsChanged = this.mapPortalEditorModified;
        if (!hasAreaZones && !hasMapPortals && !this.areaControlEditorModified && !mapPortalsChanged) {
            throw new MapLoadException("Add at least one area zone or map portal before saving");
        }
        gameEngine.tileMap.exportMapToPath(gameEngine.currentMapPath, targetPath);
        if (hasAreaZones) {
            areaMode.writeEditorZonesToPath(targetPath);
        } else if (this.areaControlEditorModified) {
            AreaControlMode.clearEditorZonesFromPath(targetPath);
        }
        if (hasMapPortals || mapPortalsChanged) {
            portalMode.writeEditorPortalsToPath(targetPath);
        }
    }

    private MapObjectLayer ensureAreaControlEditorObjectLayer(GameEngine gameEngine) throws MapLoadException {
        if (gameEngine.tileMap.objectsLayer != null) {
            return gameEngine.tileMap.objectsLayer;
        }
        try {
            Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
            Element group = document.createElement("objectgroup");
            group.setAttribute("name", "Triggers");
            gameEngine.tileMap.objectsLayer = new MapObjectLayer(group, gameEngine.tileMap);
            return gameEngine.tileMap.objectsLayer;
        } catch (Exception e) {
            throw new MapLoadException("Failed to create editor object layer", e);
        }
    }

    private MapObject createAreaControlEditorObject(GameEngine gameEngine, MapObjectLayer layer, int zoneIndex, float centerX, float centerY, boolean circle, float width, float height) throws MapLoadException {
        try {
            Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
            Element object = document.createElement("object");
            String id = editorZoneId(zoneIndex);
            object.setAttribute("id", String.valueOf(10000 + zoneIndex));
            object.setAttribute("name", id);
            object.setAttribute("type", AreaControlMode.CONTROL_ZONE_TYPE);
            object.setAttribute("x", String.valueOf(centerX - (width * 0.5f)));
            object.setAttribute("y", String.valueOf(centerY - (height * 0.5f)));
            object.setAttribute("width", String.valueOf(width));
            object.setAttribute("height", String.valueOf(height));

            Element properties = document.createElement("properties");
            addEditorProperty(document, properties, "id", id);
            if (circle) {
                addEditorProperty(document, properties, "shape", "circle");
            }
            addEditorProperty(document, properties, "captureTime", "8");
            addEditorProperty(document, properties, "neutralizeTime", "4");
            addEditorProperty(document, properties, "scoreRate", "1");
            addEditorProperty(document, properties, "scoreInterval", "3");
            addEditorProperty(document, properties, "groundOnly", "true");
            object.appendChild(properties);
            return new MapObject(object, gameEngine.tileMap, layer);
        } catch (MapLoadException e) {
            throw e;
        } catch (Exception e) {
            throw new MapLoadException("Failed to create area control zone", e);
        }
    }

    private static void addEditorProperty(Document document, Element properties, String name, String value) {
        Element property = document.createElement("property");
        property.setAttribute("name", name);
        property.setAttribute("value", value);
        properties.appendChild(property);
    }

    private static String editorZoneId(int index) {
        if (index >= 0 && index < 26) {
            return String.valueOf((char) ('A' + index));
        }
        return "Z" + (index + 1);
    }

    public void updateNoop(float f) {
        GameEngine.getInstance();
    }

    public void b(final float float1) {
        final GameEngine instance = GameEngine.getInstance();
        if (this.hasMapText) {
            for (final MapTrigger mapTrigger : this.triggers) {
                if (mapTrigger.triggerType == TriggerType.mapText && mapTrigger.isActive) {
                    float n = mapTrigger.getPositionX() - instance.viewpointXSnapped;
                    float n2 = mapTrigger.getPositionY() - instance.viewpointYSnapped;
                    n *= instance.zoom;
                    n2 *= instance.zoom;
                    n += mapTrigger.textOffsetX;
                    n2 += mapTrigger.textOffsetY;
                    if (mapTrigger.drawArrow) {
                        final SpriteSheet spriteSheet = EffectManager.effectTemplates[9];
                        spriteSheet.drawSprite(2, n, n2, mapTrigger.textPaint);
                        n2 -= spriteSheet.frameHeight - 2;
                    }
                    if (mapTrigger.text == null) {
                        continue;
                    }
                    final String resolveText = mapTrigger.text.resolveText();
                    if (resolveText == null) {
                        continue;
                    }
                    if (resolveText.equals("")) {
                        continue;
                    }
                    instance.renderGraphicsEngine.a(resolveText, n, n2, mapTrigger.textPaint);
                }
            }
        }
        if (this.areaControlMode != null) {
            this.areaControlMode.draw(this.waveStatusPaint, this.waveStatusSubtitlePaint);
        }
        if (this.mapPortalMode != null) {
            this.mapPortalMode.draw(this.waveStatusSubtitlePaint);
        }
        if (this.isSurvival && !this.usesScriptedWaves) {
            final boolean b = true;
            boolean b2 = false;
            this.waveBannerSubTimer = Utility.moveTowardsZero(this.waveBannerSubTimer, float1);
            if (this.waveBannerSubTimer == 0.0f && this.waveBannerTimer != 0.0f) {
                this.waveBannerTimer = Utility.moveTowardsZero(this.waveBannerTimer, float1);
                b2 = true;
            }
            if (b) {
                if (b2) {
                    final int n3 = (int) (23.0f + this.waveBannerTitlePaint.k() / 2.0f);
                    instance.renderGraphicsEngine.a("- Wave " + this.waveNumber + " -", instance.currentScreenWidthPixels / 2.0f, (float) n3, this.waveBannerTitlePaint);
                    if (this.nextWaveDescription != null) {
                        instance.renderGraphicsEngine.a(this.nextWaveDescription, instance.currentScreenWidthPixels / 2.0f, n3 + this.waveBannerTitlePaint.k() + 2.0f, this.waveBannerSubtitlePaint);
                    }
                } else {
                    final int n3 = (int) (23.0f + this.waveStatusPaint.k() / 2.0f);
                    String string = "Wave " + (this.waveNumber + 1) + " in " + Utility.padRight(String.valueOf((int) (this.waveCountdownMillis / 60.0)), 3);
                    if (this.isDefeatWave) {
                        string = "Defeat - Wave " + this.waveNumber;
                    }
                    instance.renderGraphicsEngine.a(string, instance.currentScreenWidthPixels / 2.0f, (float) n3, this.waveStatusPaint);
                    if (this.waveDescriptionCache == null) {
                        WaveUnitGroup waveunits;
                        if (!this.survivalWavesClassic) {
                            waveunits = this.b(false);
                        } else {
                            waveunits = this.c(false);
                        }
                        this.waveDescriptionCache = waveunits.toString();
                    }
                    instance.renderGraphicsEngine.a(this.waveDescriptionCache, instance.currentScreenWidthPixels / 2.0f, n3 + this.waveStatusPaint.k() + 2.0f, this.waveStatusSubtitlePaint);
                }
            }
        }
        if (this.isSurvival && this.usesScriptedWaves) {
            final MissionWave d = this.getActiveWave();
            if (d != null) {
                final int n4 = d.scheduledTimeSeconds - instance.gameTimeMillis / 1000;
                final int n3 = (int) (23.0f + this.waveStatusPaint.k() / 2.0f);
                String string2 = "Wave " + (this.waveNumber + 1) + " in " + Utility.padRight(String.valueOf(n4), 3);
                if (this.isDefeatWave) {
                    string2 = "Defeat - Wave " + this.waveNumber;
                }
                instance.renderGraphicsEngine.a(string2, instance.currentScreenWidthPixels / 2.0f, (float) n3, this.waveStatusPaint);
                final String f = d.messageText;
                if (f != null) {
                    instance.renderGraphicsEngine.a(f, instance.currentScreenWidthPixels / 2.0f, n3 + this.waveStatusPaint.k() + 2.0f, this.waveStatusSubtitlePaint);
                }
            }
        }
    }

    public void parseSurvivalWaves(String str) throws MapLoadException {
        GameEngine.log("Loading survival waves");
        this.usesScriptedWaves = true;
        int i = 0;
        int i2 = 0;
        for (String str2 : str.split("\n")) {
            i2++;
            MissionWave waveVar = new MissionWave(this);
            if (waveVar.parseWaveLine(str2)) {
                waveVar.scheduledTimeSeconds = i + ((int) waveVar.timeSeconds);
                i = waveVar.scheduledTimeSeconds;
                GameEngine.log("Adding wave " + i2 + " at " + waveVar.scheduledTimeSeconds);
                this.waves.add(waveVar);
            }
        }
    }

    public MissionWave getActiveWave() {
        if (this.waveNumber < this.waves.size()) {
            return (MissionWave) this.waves.get(this.waveNumber);
        }
        return null;
    }

    public void refreshWaveSpawnPoint() {
        this.waveSpawnPointInitialized = true;
        this.waveSpawnPoint.a((PointF) this.attackPoints.get(Utility.getDeterministicRandomIntInRange(0, this.attackPoints.size() - 1, this.waveNumber)));
    }

    public void initSurvivalUnitPools() {
        this.survivalUnitPool.clear();
        a(this.survivalUnitPool, "scout", 0.7f);
        a(this.survivalUnitPool, UnitTypeEnum.tank, 2.1f);
        a(this.survivalUnitPool, "mechGun", 1.0f);
        a(this.survivalUnitPool, "lightGunship", 2.8f);
        a(this.survivalUnitPool, UnitTypeEnum.hoverTank, 1.9f);
        a(this.survivalUnitPool, UnitTypeEnum.helicopter, 0.8f);
        a(this.survivalUnitPool, UnitTypeEnum.heavyTank, 1.0f);
        a(this.survivalUnitPool, UnitTypeEnum.heavyHoverTank, 0.8f);
        a(this.survivalUnitPool, UnitTypeEnum.gunShip, 0.7f);
        a(this.survivalUnitPool, "plasmaTank", 0.6f);
        a(this.survivalUnitPool, "missileAirship", 0.4f);
        this.bossUnitPool.clear();
        a(this.bossUnitPool, UnitTypeEnum.experimentalTank, 1.0f);
        a(this.bossUnitPool, UnitTypeEnum.experimentalHoverTank, 0.5f);
    }

    public void a(ArrayList arrayList, String str, float f) {
        a(arrayList, CustomUnitConfig.getUnitTypeByName(str), f);
    }

    public void a(ArrayList arrayList, UnitType unitType, float f) {
        if (unitType == null) {
            unitType = UnitTypeEnum.tank;
        }
        UnitType unitTypeC = CustomUnitConfig.c(unitType);
        if (unitTypeC != null) {
            unitType = unitTypeC;
        }
        WaveUnitSpawner waveUnitSpawner = new WaveUnitSpawner(this);
        waveUnitSpawner.unitType = unitType;
        waveUnitSpawner.difficultyMultiplier = f;
        arrayList.add(waveUnitSpawner);
    }

    public void a(WaveUnitGroup waveunitsVar, int i, float f) {
        if (i < 0) {
            i = 0;
        }
        int size = this.survivalUnitPool.size();
        if (size == 0) {
            GameEngine.logColored("error maxTypeNum: " + size);
            return;
        }
        WaveUnitSpawner waveUnitSpawner = (WaveUnitSpawner) this.survivalUnitPool.get(i % size);
        int waveUnitCount = (int) Utility.pow((int) (((double) (i + 3)) * 0.5d * ((double) waveUnitSpawner.difficultyMultiplier) * ((double) f)), 0.8f);
        if (waveUnitCount < 1) {
            waveUnitCount = 1;
        }
        waveunitsVar.mergeUnit(waveUnitSpawner.unitType, waveUnitCount);
    }

    public WaveUnitGroup b(boolean z) {
        WaveUnitGroup waveunitsVar = new WaveUnitGroup(this);
        boolean z2 = false;
        if (this.waveCounter > 50 && (this.waveCounter + 1) % 100 == 0) {
            int size = this.bossUnitPool.size();
            int i = this.waveCounter / 100;
            if (size == 0) {
                GameEngine.logColored("error maxTypeNum: " + size);
            } else {
                WaveUnitSpawner waveUnitSpawner = (WaveUnitSpawner) this.bossUnitPool.get(i % size);
                int i2 = (int) (i * waveUnitSpawner.difficultyMultiplier);
                if (i2 < 1) {
                    i2 = 1;
                }
                waveunitsVar.mergeUnit(waveUnitSpawner.unitType, i2);
            }
            z2 = true;
        }
        int i3 = 0;
        if (this.aiDifficulty > 0) {
            i3 = this.aiDifficulty;
        }
        a(waveunitsVar, this.waveCounter + i3, 1.0f);
        if (this.waveCounter > 15 && !z2) {
            a(waveunitsVar, ((int) ((this.waveCounter + i3) * 1.1f)) - 11, 0.5f);
        }
        if (z) {
            this.waveCounter++;
            this.classicWaveCounter++;
        }
        return waveunitsVar;
    }

    public WaveUnitGroup c(boolean z) {
        WaveUnitGroup waveunitsVar = new WaveUnitGroup(this);
        waveunitsVar.isBossWave = false;
        int i = this.classicWaveCounter;
        UnitTypeEnum unitTypeEnum = null;
        if (this.isTutorial) {
            unitTypeEnum = UnitTypeEnum.ladybug;
        } else {
            if (this.waveCounter == 0) {
                i++;
                unitTypeEnum = UnitTypeEnum.tank;
            }
            if (this.waveCounter == 1) {
                unitTypeEnum = UnitTypeEnum.hoverTank;
            }
            if (this.waveCounter == 2) {
                unitTypeEnum = UnitTypeEnum.helicopter;
            }
            if (this.waveCounter == 3) {
                i = this.classicWaveLevel;
                unitTypeEnum = UnitTypeEnum.heavyTank;
            }
            if (this.waveCounter == 4) {
                i = this.classicWaveLevel;
                unitTypeEnum = UnitTypeEnum.heavyHoverTank;
                if (this.classicWaveLevel % 2 == 0) {
                    unitTypeEnum = UnitTypeEnum.gunShip;
                }
            }
            if (this.waveCounter == 5) {
                waveunitsVar.isBossWave = true;
                i = 1;
                unitTypeEnum = UnitTypeEnum.experimentalTank;
            }
            if (z) {
                this.waveCounter++;
                boolean z2 = false;
                if (this.classicWaveLevel == 1) {
                    if (this.waveCounter > 2) {
                        z2 = true;
                    }
                } else if (this.classicWaveLevel < 5) {
                    if (this.waveCounter > 4) {
                        z2 = true;
                    }
                } else {
                    if (this.waveCounter > 5) {
                        z2 = true;
                    }
                    if (this.waveCounter > 4 && this.classicWaveLevel % 2 == 0) {
                        z2 = true;
                    }
                }
                if (z2) {
                    this.waveCounter = 0;
                    this.classicWaveCounter += 2;
                    this.classicWaveLevel++;
                }
            }
        }
        waveunitsVar.addUnit(unitTypeEnum, i);
        return waveunitsVar;
    }

    public void c(float f) {
        WaveUnitGroup waveunitsVarC;
        GameEngine gameEngine = GameEngine.getInstance();
        int i = gameEngine.gameTimeMillis;
        this.cameraPanCooldown = Utility.moveTowardsZero(this.cameraPanCooldown, f);
        if (gameEngine.isStopped && gameEngine.isMenuBackgroundMap) {
            MapObject mapObject = null;
            if (gameEngine.tileMap.objectsLayer != null) {
                for (MapObject mapObject2 : gameEngine.tileMap.objectsLayer.mapObjects) {
                    if ("camera_pan".equalsIgnoreCase(mapObject2.type) && this.cameraPanIndex == Integer.parseInt(mapObject2.getPropertyOrDefault("index", "-1"))) {
                        mapObject = mapObject2;
                    }
                }
            }
            if (mapObject == null) {
                this.cameraPanIndex = 0;
            } else {
                float worldWidth = mapObject.x;
                float worldHeight = mapObject.y;
                if (worldWidth < gameEngine.halfVisibleWorldWidth + 2.0f) {
                    worldWidth = gameEngine.halfVisibleWorldWidth + 2.0f;
                }
                if (worldHeight < gameEngine.halfVisibleWorldHeight + 2.0f) {
                    worldHeight = gameEngine.halfVisibleWorldHeight + 2.0f;
                }
                if (worldWidth > (gameEngine.tileMap.getWorldWidth() - gameEngine.halfVisibleWorldWidth) - 2.0f) {
                    worldWidth = (gameEngine.tileMap.getWorldWidth() - gameEngine.halfVisibleWorldWidth) - 2.0f;
                }
                if (worldHeight > (gameEngine.tileMap.getWorldHeight() - gameEngine.halfVisibleWorldHeight) - 2.0f) {
                    worldHeight = (gameEngine.tileMap.getWorldHeight() - gameEngine.halfVisibleWorldHeight) - 2.0f;
                }
                float angleBetweenPoints = Utility.getAngleBetweenPoints(gameEngine.viewpointX + gameEngine.halfVisibleWorldWidth, gameEngine.viewpointY + gameEngine.halfVisibleWorldHeight, worldWidth, worldHeight);
                float fDistanceSq = Utility.distanceSq(gameEngine.viewpointX + gameEngine.halfVisibleWorldWidth, gameEngine.viewpointY + gameEngine.halfVisibleWorldHeight, worldWidth, worldHeight);
                if (this.cameraPanCooldown == 0.0f && (fDistanceSq < 225.0f || gameEngine.wasCameraClamped)) {
                    this.cameraPanIndex++;
                    this.cameraPanCooldown = 50.0f;
                }
                float f2 = 0.45f * f;
                gameEngine.viewpointX += Utility.fastCos(angleBetweenPoints) * f2;
                gameEngine.viewpointY += Utility.fastSin(angleBetweenPoints) * f2;
                gameEngine.setViewpoint(gameEngine.viewpointX, gameEngine.viewpointY);
                gameEngine.clampCameraPosition();
            }
        }
        if (this.isSurvival) {
            if (!this.usesScriptedWaves) {
                if (!this.isDefeatWave) {
                    this.waveCountdownMillis = Utility.moveTowardsZero(this.waveCountdownMillis, f);
                }
                if (this.waveCountdownMillis == 0.0f && !this.isDefeatWave) {
                    this.waveNumber++;
                    this.waveBannerTimer = 180.0f;
                    PointF pointF = (PointF) this.attackPoints.get(Utility.getDeterministicRandomIntInRange(0, this.attackPoints.size() - 1, this.waveNumber));
                    if (!this.survivalWavesClassic) {
                        this.nextWaveDescription = b(false).toString();
                        waveunitsVarC = b(true);
                    } else {
                        this.nextWaveDescription = c(false).toString();
                        waveunitsVarC = c(true);
                    }
                    this.waveCountdownMillis = 1800.0f;
                    if (!this.survivalWavesClassic) {
                        if (this.aiDifficulty > 0) {
                            this.waveCountdownMillis -= (this.aiDifficulty * 3) * 60;
                        } else {
                            this.waveCountdownMillis -= (this.aiDifficulty * 9) * 60;
                        }
                    }
                    waveunitsVarC.spawnAt(pointF.x, pointF.y);
                    this.waveDescriptionCache = null;
                }
            } else if (!this.isDefeatWave) {
                MissionWave waveVarD = getActiveWave();
                if (waveVarD != null) {
                    if (waveVarD.scheduledTimeSeconds * 1000 < gameEngine.gameTimeMillis) {
                        waveVarD.spawn();
                        this.waveNumber++;
                    }
                } else if (!gameEngine.hasWonGame && !gameEngine.replayEngine.isReplaying()) {
                    gameEngine.gameUI.startGameEndSequence();
                }
            }
        }
        if (this.showIntro) {
            this.showIntro = false;
            if (this.introText != null) {
                gameEngine.showMessageBox("Briefing", this.introText);
            }
        }
        if (this.areaControlMode != null) {
            this.areaControlMode.update(f);
        }
        if (this.mapPortalMode != null) {
            this.mapPortalMode.update(f);
        }
        if (i > this.lastSaveTime + 250) {
            this.lastSaveTime = i;
            updateTriggers(i);
        }
        if (i > this.lastAutosaveTime + 1000) {
            this.lastAutosaveTime = i;
            if (captureNeutralUnits()) {
                captureNeutralUnits();
                captureNeutralUnits();
            }
            boolean z = false;
            if (gameEngine.playerTeam != null) {
                if (gameEngine.playerTeam.hasTeamVictory()) {
                }
                if (gameEngine.playerTeam.isSpectatorTeamColor()) {
                    z = true;
                }
            }
            if (this.linkedWorldState == null && !gameEngine.hasWonGame && !gameEngine.hasLostGame && !gameEngine.replayEngine.isReplaying() && !z && this.areaControlMode == null) {
                boolean z2 = true;
                boolean z3 = true;
                if (this.waveSpawnMode == WaveSpawnMode.none) {
                    z2 = false;
                } else if (this.waveSpawnMode == WaveSpawnMode.requiredObjectives) {
                    Iterator it = this.objectiveTriggers.iterator();
                    while (it.hasNext()) {
                        if (!((TriggerWrapper) it.next()).b()) {
                            z2 = false;
                        }
                    }
                } else if (gameEngine.playerTeam != null) {
                    Iterator it2 = BaseUnit.bE.iterator();
                    while (true) {
                        if (!it2.hasNext()) {
                            break;
                        }
                        BaseUnit baseUnit = (BaseUnit) it2.next();
                        if (gameEngine.playerTeam.isEnemyTeam(baseUnit.team) && a(this.waveSpawnMode, baseUnit)) {
                            z2 = false;
                            break;
                        }
                    }
                }
                if (this.defaultWaveSpawnMode == WaveSpawnMode.none || this.defaultWaveSpawnMode == WaveSpawnMode.requiredObjectives) {
                    z3 = false;
                } else if (gameEngine.playerTeam != null) {
                    Iterator it3 = BaseUnit.bE.iterator();
                    while (true) {
                        if (!it3.hasNext()) {
                            break;
                        }
                        BaseUnit baseUnit2 = (BaseUnit) it3.next();
                        if (gameEngine.playerTeam.isSameTeam(baseUnit2.team) && a(this.defaultWaveSpawnMode, baseUnit2)) {
                            z3 = false;
                            break;
                        }
                    }
                }
                if (z3 && !z2) {
                    gameEngine.gameUI.endGameSequence();
                }
                if (z2) {
                    gameEngine.gameUI.startGameEndSequence();
                    if (gameEngine.gameTimeMillis > 1500) {
                        gameEngine.settingsEngine.numberOfWins++;
                        gameEngine.settingsEngine.save();
                    }
                }
            }
            if (this.linkedWorldState == null && this.areaControlMode == null && this.isSurvival && !this.isDefeatWave) {
                boolean z4 = true;
                for (BaseUnit baseUnit3 : BaseUnit.bE) {
                    if ((baseUnit3 instanceof CommandCenter) || baseUnit3.isTargetable) {
                        if (!baseUnit3.isDead && !baseUnit3.isHelperObject() && baseUnit3.team == gameEngine.playerTeam) {
                            z4 = false;
                        }
                    }
                }
                if (z4) {
                    this.isDefeatWave = true;
                    gameEngine.gameUI.endGameSequence();
                }
            }
        }
    }

    public boolean a(WaveSpawnMode waveSpawnMode, BaseUnit baseUnit) {
        if (!(baseUnit instanceof OrderableUnit) || baseUnit.isDead || baseUnit.isExcludedFromDefeatCheck() || waveSpawnMode == WaveSpawnMode.none) {
            return false;
        }
        if (waveSpawnMode == WaveSpawnMode.allUnitsAndBuildings) {
            return true;
        }
        if (waveSpawnMode == WaveSpawnMode.allBuildings) {
            return baseUnit.isBuildingInstance();
        }
        if (waveSpawnMode == WaveSpawnMode.commandCenter) {
            return (baseUnit instanceof CommandCenter) || baseUnit.isTargetable;
        }
        if (waveSpawnMode == WaveSpawnMode.mainBuildings) {
            return baseUnit.isBuildingInstance() && baseUnit.canBuildUnits() && !(baseUnit instanceof TurretFactory) && !(baseUnit instanceof ResourceExtractor);
        }
        if (waveSpawnMode == WaveSpawnMode.noConstructionOrTech) {
            if (baseUnit.canBuildUnits() || baseUnit.canMove()) {
                return true;
            }
            return false;
        }
        if (waveSpawnMode == WaveSpawnMode.requiredObjectives) {
            return false;
        }
        return false;
    }

    public void logMapScript(String str) {
        GameEngine.log("Map Script: " + str);
    }

    public void logTriggerActivation(MapTrigger mapTrigger) {
        if (isDebugTriggers()) {
            logMapScript("Activiated trigger:" + mapTrigger.name + " (id:" + mapTrigger.rawId + ")");
        }
    }

    public boolean isDebugTriggers() {
        return debugTriggersEnabled && GameEngine.getInstance().isDebugTempMode;
    }

    private MapObject createMapPortalEditorObject(GameEngine gameEngine, MapObjectLayer layer, int portalIndex, float centerX, float centerY, boolean circle, float width, float height, String targetMapId, String targetPortalId) throws MapLoadException {
        try {
            Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
            Element object = document.createElement("object");
            String id = "portal" + (portalIndex + 1);
            object.setAttribute("id", String.valueOf(11000 + portalIndex));
            object.setAttribute("name", id);
            object.setAttribute("type", MapPortalMode.PORTAL_OBJECT_TYPE);
            object.setAttribute("x", String.valueOf(centerX - (width * 0.5f)));
            object.setAttribute("y", String.valueOf(centerY - (height * 0.5f)));
            object.setAttribute("width", String.valueOf(width));
            object.setAttribute("height", String.valueOf(height));
            Element properties = document.createElement("properties");
            addEditorProperty(document, properties, "id", id);
            addEditorProperty(document, properties, "targetMapId", targetMapId == null ? "" : targetMapId.trim());
            addEditorProperty(document, properties, "targetPortalId", targetPortalId == null ? "" : targetPortalId.trim());
            if (circle) {
                addEditorProperty(document, properties, "shape", "circle");
            }
            object.appendChild(properties);
            return new MapObject(object, gameEngine.tileMap, layer);
        } catch (MapLoadException e) {
            throw e;
        } catch (Exception e) {
            throw new MapLoadException("Failed to create map portal", e);
        }
    }

    public static void reportScriptDesync(String str) {
        NetworkEngine.reportDesync("Map ScriptError: " + str);
    }

    /** 每 tick 推进所有触发器：重置、检测、重复激活和执行。 */
    public void updateTriggers(int i) {
        for (MapTrigger mapTrigger : this.triggers) {
            if (mapTrigger.isActive && mapTrigger.resetActivationAfter != -1
                    && i >= mapTrigger.activationTime + mapTrigger.resetActivationAfter) {
                mapTrigger.isActive = false;
                mapTrigger.pendingActivation = false;
            }
            if (!mapTrigger.isActive && !mapTrigger.pendingActivation && mapTrigger.isTriggered()) {
                mapTrigger.pendingActivation = true;
            }
            if ((mapTrigger.isActive || mapTrigger.pendingActivation)
                    && mapTrigger.deactivatorGroup.anyActive()) {
                mapTrigger.isActive = false;
                mapTrigger.pendingActivation = false;
                mapTrigger.hasCompleted = true;
            }
            if (mapTrigger.isActive && mapTrigger.repeatDelay > 0
                    && i >= mapTrigger.activationTime + mapTrigger.repeatDelay) {
                mapTrigger.pendingActivation = true;
            }
            if (mapTrigger.pendingActivation) {
                mapTrigger.pendingActivation = false;
                try {
                    TriggerExecutor.a(this, mapTrigger);
                } catch (MapLoadException e) {
                    e.printStackTrace();
                    mapTrigger.reportError("Error activating trigger: " + e.getMessage());
                }
            }
        }
    }


    public boolean captureNeutralUnits() {
        boolean var1 = false;
        GameEngine var2 = GameEngine.getInstance();
        BaseUnit[] var3 = BaseUnit.bE.a();
        int var4 = 0;

        for (int var5 = BaseUnit.bE.size(); var4 < var5; var4++) {
            BaseUnit var6 = var3[var4];
            if (var6.team == PlayerTeam.TEAM_ALL && var6 instanceof OrderableUnit && var6.isAlive() && !var6.isStayNeutral()) {
                int var7 = 0;

                for (int var8 = BaseUnit.bE.size(); var7 < var8; var7++) {
                    BaseUnit var9 = var3[var7];
                    boolean var10;
                    if (!var2.isInNetworkOrReplay()) {
                        var10 = var9.team == var2.playerTeam;
                    } else {
                        var10 = !var9.team.isTeamSpectator;
                        if (var6.canBeCapturedByAI()) {
                            var10 = true;
                        }
                    }

                    if (var9.team != null && var9.team.teamId < 0) {
                        var10 = false;
                    }

                    if (var10
                            && var9.team != var6.team
                            && var9 instanceof OrderableUnit
                            && !var9.isFlying()
                            && var9.isAlive()
                            && Utility.distanceSq(var9.posX, var9.posY, var6.posX, var6.posY) < 28900.0F) {
                        var6.changeTeam(var9.team);
                        var6.selectionFlashTimer = 60.0F;
                        var1 = true;
                        break;
                    }
                }
            }
        }

        return var1;
    }
}
