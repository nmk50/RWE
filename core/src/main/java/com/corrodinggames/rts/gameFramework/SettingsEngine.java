package com.corrodinggames.rts.gameFramework;

import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.gameFramework.file.FileHelper;
import com.corrodinggames.rts.gameFramework.utility.Log;
import com.corrodinggames.rts.gameFramework.utility.saf.SafFileLoader;
import io.github.rwx.Preference;
import io.github.rwx.PreferenceStorage;
import io.github.rwx.SafPlatformBridge;

import java.lang.reflect.Field;
import java.util.HashMap;

import static io.github.rwx.PreferenceStorageKt.PREFERENCE_NAME;

/**
 * 全局设置（键值偏好存储 + 按键绑定）。
 * <p>
 * 所有公开字段都通过反射按名字暴露给设置界面与调试控制台
 * （{@link #getValueDynamic(String)} / {@link #setValueDynamic(String, String)}），
 * 因此<b>字段名就是存档键名，不能改名</b>。
 * <p>
 * 偏好键名与字段名基本一一对应，但读取时带有平台相关默认值
 * （PC / iOS / Android / BlueStacks 各不相同），且按 {@code settingVersion}
 * 做过若干次迁移，这些默认值逻辑集中在 {@link #loadPreferences()} 及其分节方法里。
 */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/SettingsEngine.class */
public class SettingsEngine {

    // ------------------------------------------------------------------
    // 一、音频
    // ------------------------------------------------------------------

    public boolean enableSounds;
    public boolean androidNoSoundPrioritiesDebug;
    public boolean disableDigitGrouping;

    public float masterVolume;
    public float gameVolume;
    public float interfaceVolume;
    public float musicVolume;

    /** 是否已经弹过"没有音频设备"的提示。 */
    public boolean shownAudioWarning;

    // ------------------------------------------------------------------
    // 二、版本与迁移
    // ------------------------------------------------------------------

    public int settingsGameVersion;
    public int settingsGameVersionFirst;

    public boolean upgradedToNoPublicStorage;
    public boolean upgradedToNoPublicStorageWarningShown;

    // ------------------------------------------------------------------
    // 三、画面与性能
    // ------------------------------------------------------------------

    /** 省电模式（降低刷新与更新频率）。 */
    public boolean batterySaving;

    public boolean highRefreshRate;
    public boolean slick2dFullScreen;

    public boolean renderBackground;
    public boolean renderExtraLayers;
    public boolean renderClouds;
    public boolean renderWithLineWidth;
    public boolean renderControls;
    public boolean renderDoubleScale;
    public float uiRenderScale;
    public float renderDensity = 1.0f;
    public boolean resizeFontWithUIScale = true;

    public boolean newRender;
    public boolean shaderEffects;
    public boolean teamShaders;
    public boolean renderVsync;
    public boolean renderSmoothDelta;
    public boolean renderAntiAlias = true;
    public boolean renderExtraShadows = true;
    public boolean renderFancyWater = false;

    /** 迷雾边缘是否做柔化渐变。 */
    public boolean softFogFading;

    /** 是否显示大地图上的云影。 */
    public boolean highGraphics = true;

    // ------------------------------------------------------------------
    // 四、全屏与屏幕方向
    // ------------------------------------------------------------------

    public boolean immersiveFullScreen;
    public boolean displayOverCutout;
    public boolean unlockedScreenRotation;
    public boolean landscapeOrientation;

    // ------------------------------------------------------------------
    // 五、界面与操作习惯
    // ------------------------------------------------------------------

    public boolean hasPlayedGameOrSeenHelp;

    public boolean onscreenControls;
    public boolean trackpad;
    public boolean dpad;

    public boolean showUnitGroups;
    public boolean showUnitIcons;
    public boolean showSelectedUnitsList = true;
    public boolean showUnitWaypoints;
    public boolean useMinimapAllyColors;
    public boolean showWarLogOnScreen;
    public boolean showChatAndPingShortcuts;

    public boolean showHp;
    public boolean showHpChanges;
    public boolean showFps;
    public boolean showActionInfoHoverNearMouse = true;

    public boolean showMapPingsOnBattlefield;
    public boolean showMapPingsOnMinimap;
    public boolean showPlayerChatInGame;

    public boolean showZoomButton;
    public boolean classicInterface;
    public boolean quickRally;
    public boolean doubleClickToAttackMove;
    public boolean gestureZoom;
    public boolean useCircleSelect;

    /** v2 版智能选择（优先选中同类可攻击目标）。 */
    public boolean smartSelection_v2;

    public float scrollSpeed;
    public float edgeScrollSpeed;

    // ------------------------------------------------------------------
    // 六、鼠标与键盘
    // ------------------------------------------------------------------

    public boolean enableMouseCapture;
    public boolean mouseSupport;
    public boolean keyboardSupport;

    /** 鼠标左键行为映射。 */
    public int mouseOrders;
    public int mousePlacement;

    public int locationAction;
    public int locationDpad;
    public int keyAction;
    public int keyJump;
    public int keyLeft;
    public int keyRight;
    public int keyDown;

    // ------------------------------------------------------------------
    // 七、网络
    // ------------------------------------------------------------------

    public boolean allowGameRecording;
    public boolean saveMultiplayerReplays;
    public boolean replaysShowRecordedChat;
    public boolean replayTracing;

    public boolean udpInMultiplayer;
    public int networkPort;
    public int banTimeInSecondsAfterKick;

    public String lastNetworkPlayerName;
    public String lastNetworkIP;
    public String lastP2PRoomId;
    public String lastDebugOption;

    /** 设备唯一标识（大厅与云端同步使用）。 */
    public String uuid;
    public String networkClientId;
    public String networkClientIdMachineKey;
    public String networkServerId;

    // ------------------------------------------------------------------
    // 八、存档、模组与存储权限
    // ------------------------------------------------------------------

    public boolean autosaving;
    public boolean sendReports;

    public int numIncompleteLoadAttempts;
    public int numLoadsSinceRunningGameOrNormalExit;
    public int lastSeenMessageId;
    public String lastSeenMessageIds;
    public int nextBackgroundMap;

    public int teamUnitCapSinglePlayer;
    public int teamUnitCapHostedGame;

    public String modSettings;
    public int modSettingsVersion;
    public boolean loadDisabledModData;
    public int lastModCount;
    public String modSAFlinks;
    /** 是否禁用模组的延迟加载。 */
    public boolean disableModLazyLoad = false;

    public int storageType;
    public boolean hasSelectedAStorageType;
    public boolean hadStoragePermissionInPast;

    /** Android 外部文件夹的 SAF 授权链接。 */
    public String externalSAFLink;
    public String externalSAFPathShown;
    public String externalSAFPathExtra;
    public boolean externalSAFWorking;

    // ------------------------------------------------------------------
    // 九、其他
    // ------------------------------------------------------------------

    public int aiDifficulty;
    public int numberOfWins;
    public boolean rateGameShown;

    public boolean forceEnglish;
    public String overrideLanguageCode;

    public String teamColors = "#00ff00,#d02013,#0463f3,#ffff40,#00ffff,#d0f8f7,#000000,#ff00ea,#ff7f18,#9368c4";
    public String teamColorsNames = "GREEN,RED,BLUE,YELLOW,CYAN,WHITE,BLACK,PINK,ORANGE,PURPLE";

    public boolean liveReloading;

    /** 偏好存储句柄（可能为 null，表示当前平台没有偏好存储）。 */
    Preference prefs;

    static SettingsEngine settingsEngine = null;

    /** 反射缓存：字段名 → 字段。 */
    HashMap<String, Field> settingFields = new HashMap<>();

    public static SettingsEngine getInstance() {
        if (settingsEngine == null) {
            settingsEngine = new SettingsEngine();
        }
        return settingsEngine;
    }

    /** 通过 Koin 拿到偏好存储；平台没有实现时返回 null（设置只保留在内存里）。 */
    private static Preference loadPreferenceStorage() {
        try {
            PreferenceStorage bridge = org.koin.java.KoinJavaComponent.get(PreferenceStorage.class);
            return bridge.preference(PREFERENCE_NAME);
        } catch (Throwable e) {
            GameEngine.log("SettingsEngine: preference storage unavailable: " + e.getMessage());
            return null;
        }
    }

    // ------------------------------------------------------------------
    // 十、偏好读取小工具（都带默认值，prefs 为 null 时返回默认值）
    // ------------------------------------------------------------------

    public boolean getBooleanPref(String key, boolean defaultValue) {
        return this.prefs != null ? this.prefs.getBoolean(key, defaultValue) : defaultValue;
    }

    public int getIntPref(String key, int defaultValue) {
        return this.prefs != null ? this.prefs.getInt(key, defaultValue) : defaultValue;
    }

    public float getFloatPref(String key, float defaultValue) {
        return this.prefs != null ? this.prefs.getFloat(key, defaultValue) : defaultValue;
    }

    public String getStringPref(String key, String defaultValue) {
        return this.prefs != null ? this.prefs.getString(key, defaultValue) : defaultValue;
    }

    // ------------------------------------------------------------------
    // 十一、初始化
    // ------------------------------------------------------------------

    private SettingsEngine() {
        // 先写入几个"非键值存储"的默认值，随后会被下面的加载覆盖
        this.autosaving = true;
        this.uiRenderScale = 1.0f;
        this.renderClouds = false;
        this.softFogFading = false;
        this.doubleClickToAttackMove = false;
        this.showMapPingsOnBattlefield = true;
        this.showMapPingsOnMinimap = true;
        this.showPlayerChatInGame = true;
        this.banTimeInSecondsAfterKick = 60;
        this.teamUnitCapSinglePlayer = 1000;
        this.teamUnitCapHostedGame = 250;
        this.showChatAndPingShortcuts = true;

        // 建立"字段名 → Field"索引，供设置界面/控制台按名读写
        for (Field field : getClass().getFields()) {
            String fieldName = field.getName();
            if (this.settingFields.get(fieldName) != null) {
                GameEngine.log("SettingsEngine: fields: " + fieldName + " already exists");
            }
            if (GameEngine.isIOSVersion) {
                GameEngine.log("SettingsEngine: field:" + fieldName);
            }
            this.settingFields.put(fieldName, field);
        }

        this.prefs = loadPreferenceStorage();
        loadPreferences();
    }

    /**
     * 从偏好存储加载全部设置。
     * <p>
     * 按"版本 → 音频 → 画面 → 界面 → 输入 → 网络 → 存储与模组 → 其他"的顺序分组，
     * 每组默认值都随时间做过迁移，注释里保留了迁移原因。
     */
    private void loadPreferences() {
        // 偏好格式版本（1 = 最早的键值格式，2 = 当前）
        int storedFormatVersion = getIntPref("settingVersion", 1);

        // ---- 版本与迁移 ----
        this.settingsGameVersion = getIntPref("settingsGameVersion", 0);
        this.settingsGameVersionFirst = getIntPref("settingsGameVersionFirst", 0);
        if (this.settingsGameVersionFirst == 0) {
            // 老版本没有记录"首次运行版本"，用当前版本推断；再没有就用 176（引入当前设置的版本）
            if (this.settingsGameVersion != 0) {
                this.settingsGameVersionFirst = this.settingsGameVersion;
            } else {
                this.settingsGameVersionFirst = 176;
            }
        }
        // 160 之前的数据还在公共存储目录里
        this.upgradedToNoPublicStorage = getBooleanPref("upgradedToNoPublicStorage", this.settingsGameVersionFirst <= 160);
        this.upgradedToNoPublicStorageWarningShown = getBooleanPref("upgradedToNoPublicStorageWarningShown", false);
        this.hasPlayedGameOrSeenHelp = getBooleanPref("hasPlayedGameOrSeenHelp", false);

        // ---- 音频 ----
        this.enableSounds = getBooleanPref("enableSounds", true);
        this.androidNoSoundPrioritiesDebug = getBooleanPref("androidNoSoundPrioritiesDebug", false);
        this.disableDigitGrouping = getBooleanPref("disableDigitGrouping", false);
        this.musicVolume = getFloatPref("musicVolume", 0.25f);
        this.masterVolume = getFloatPref("masterVolume", GameEngine.isPC() ? 0.5f : 1.0f);
        this.gameVolume = getFloatPref("gameVolume", 1.0f);
        this.interfaceVolume = getFloatPref("interfaceVolume", 0.8f);
        this.shownAudioWarning = getBooleanPref("shownAudioWarning", false);

        // ---- 画面 ----
        this.batterySaving = getBooleanPref("batterySaving", false);
        this.highRefreshRate = getBooleanPref("highRefreshRate", GameEngine.isPC());
        this.slick2dFullScreen = getBooleanPref("slick2dFullScreen", GameEngine.isPC());
        this.renderVsync = getBooleanPref("renderVsync", false);
        this.renderSmoothDelta = getBooleanPref("renderSmoothDelta", false);
        this.renderBackground = getBooleanPref("renderBackground", true);
        this.renderExtraLayers = getBooleanPref("renderExtraLayers", true);
        this.renderControls = getBooleanPref("renderControls", true);
        this.renderDoubleScale = getBooleanPref("renderDoubleScale", false);
        this.renderWithLineWidth = getBooleanPref("renderWithLineWidth", true);
        this.renderClouds = getBooleanPref("renderClouds", GameEngine.isIOSVersion ? true : GameEngine.isPC());
        this.softFogFading = getBooleanPref("softFogFading", GameEngine.isIOSVersion ? true : GameEngine.isPC());
        this.newRender = getBooleanPref("newRender", false);
        this.shaderEffects = getBooleanPref("shaderEffects", false);
        this.teamShaders = getBooleanPref("teamShaders", false);

        // ---- 全屏与方向 ----
        this.unlockedScreenRotation = getBooleanPref("unlockedScreenRotation", false);
        this.immersiveFullScreen = getBooleanPref("immersiveFullScreen", true);
        this.displayOverCutout = getBooleanPref("displayOverCutout", false);
        this.landscapeOrientation = getBooleanPref("landscapeOrientation", true);

        // ---- 界面 ----
        this.scrollSpeed = getFloatPref("scrollSpeed", 1.0f);
        this.edgeScrollSpeed = getFloatPref("edgeScrollSpeed", 1.0f);
        this.onscreenControls = getBooleanPref("onscreenControls", true);
        this.trackpad = getBooleanPref("trackpad", true);
        this.dpad = getBooleanPref("dpad", true);
        this.showUnitGroups = getBooleanPref("showUnitGroups", true);
        this.showUnitWaypoints = getBooleanPref("showUnitWaypoints", true);
        this.useMinimapAllyColors = getBooleanPref("useMinimapAllyColors", true);
        this.showWarLogOnScreen = getBooleanPref("showWarLogOnScreen", GameEngine.isPC());
        this.classicInterface = getBooleanPref("classicInterface", false);

        // 早期移动端没有"快速集结"按钮，格式版本 1 之前强制按 PC 默认值处理
        boolean isPc = GameEngine.isPC();
        this.quickRally = getBooleanPref("quickRally", isPc);
        if (storedFormatVersion <= 1 && !GameEngine.isPC()) {
            this.quickRally = isPc;
        }

        this.doubleClickToAttackMove = getBooleanPref("doubleClickToAttackMove", true);
        this.showMapPingsOnBattlefield = getBooleanPref("showMapPingsOnBattlefield", true);
        this.showMapPingsOnMinimap = getBooleanPref("showMapPingsOnMinimap", true);
        this.showPlayerChatInGame = getBooleanPref("showPlayerChatInGame", true);
        this.allowGameRecording = false;
        this.showHp = getBooleanPref("showHp", true);
        this.showHpChanges = getBooleanPref("showHpChanges", true);
        this.showUnitIcons = getBooleanPref("showUnitIcons", true);
        this.gestureZoom = getBooleanPref("gestureZoom", true);
        this.useCircleSelect = getBooleanPref("useCircleSelect", false);
        this.showZoomButton = getBooleanPref("showZoomButton", true);
        this.showFps = getBooleanPref("showFps", false);
        this.sendReports = getBooleanPref("sendReports", true);
        this.showChatAndPingShortcuts = getBooleanPref("showChatAndPingShortcuts", true);
        this.smartSelection_v2 = getBooleanPref("smartSelection_v2", true);

        // ---- 输入设备 ----
        this.enableMouseCapture = getBooleanPref("enableMouseCapture", false);
        this.mouseSupport = getBooleanPref("mouseSupport", !GameEngine.isBlueStacks());
        this.keyboardSupport = getBooleanPref("keyboardSupport", true);
        this.mouseOrders = getIntPref("mouseOrders", 1);
        this.mousePlacement = getIntPref("mousePlacement", 1);
        this.locationDpad = getIntPref("locationDpad", 0);
        this.locationAction = getIntPref("locationAction", 3);
        this.keyAction = getIntPref("keyAction", 23);
        this.keyJump = getIntPref("keyJump", 19);
        this.keyLeft = getIntPref("keyLeft", 21);
        this.keyRight = getIntPref("keyRight", 22);
        this.keyDown = getIntPref("keyDown", 20);

        // ---- 网络 ----
        boolean isPcForReplays = GameEngine.isPC();
        this.saveMultiplayerReplays = getBooleanPref("saveMultiplayerReplays", isPcForReplays);
        if (storedFormatVersion <= 1) {
            this.saveMultiplayerReplays = isPcForReplays;
        }
        this.replaysShowRecordedChat = getBooleanPref("replaysShowRecordedChat", true);
        this.lastNetworkPlayerName = getStringPref("lastNetworkPlayerName", null);
        this.lastNetworkIP = getStringPref("lastNetworkIP", null);
        this.lastP2PRoomId = getStringPref("lastP2PRoomId", null);
        this.lastDebugOption = getStringPref("lastDebugOption", null);
        this.networkPort = getIntPref("networkPort", 5123);
        if (this.networkPort < 1024 || this.networkPort > 65535) {
            // 端口越界（旧版本写过 0）时回落到默认值
            this.networkPort = 5123;
        }
        this.udpInMultiplayer = getBooleanPref("udpInMultiplayer", false);
        this.banTimeInSecondsAfterKick = getIntPref("banTimeInSecondsAfterKick", 60);
        this.uuid = getStringPref("uuid", null);
        this.networkClientId = getStringPref("networkClientId", null);
        this.networkServerId = getStringPref("networkServerId", null);

        // ---- 存档与统计 ----
        this.numIncompleteLoadAttempts = getIntPref("numIncompleteLoadAttempts", 0);
        this.numLoadsSinceRunningGameOrNormalExit = getIntPref("numLoadsSinceRunningGameOrNormalExit", 0);
        this.numberOfWins = getIntPref("numberOfWins", 0);
        this.rateGameShown = getBooleanPref("rateGameShown", false);
        this.lastSeenMessageId = getIntPref("lastSeenMessageId", -1);
        this.lastSeenMessageIds = getStringPref("lastSeenMessageIds", VariableScope.nullOrMissingString);
        this.nextBackgroundMap = getIntPref("nextBackgroundMap", 1);
        this.teamUnitCapSinglePlayer = getIntPref("teamUnitCapSinglePlayer", 1000);
        this.teamUnitCapHostedGame = getIntPref("teamUnitCapHostedGame", 250);

        // ---- 模组与存储 ----
        this.modSettings = getStringPref("modSettings", VariableScope.nullOrMissingString);
        this.modSettingsVersion = getIntPref("modSettingsVersion", 0);
        boolean isAndroid = GameEngine.isAndroidPlatform();
        this.storageType = getIntPref("storageType", isAndroid ? 2 : 0);
        this.hadStoragePermissionInPast = getBooleanPref("hadStoragePermissionInPast", false);
        if (isAndroid) {
            // Android 一直走 SAF，视为已经授权过
            this.hadStoragePermissionInPast = true;
        }
        this.hasSelectedAStorageType = getBooleanPref("hasSelectedAStorageType", false);
        this.loadDisabledModData = getBooleanPref("loadDisabledModData", false);
        this.lastModCount = getIntPref("lastModCount", -1);
        this.modSAFlinks = getStringPref("modSAFlinks", null);
        this.externalSAFWorking = getBooleanPref("externalSAFWorking", false);
        this.externalSAFLink = getStringPref("externalSAFLink", null);
        this.externalSAFPathShown = getStringPref("externalSAFPathShown", null);
        this.externalSAFPathExtra = getStringPref("externalSAFPathExtra", null);
        this.autosaving = getBooleanPref("autosaving", true);

        // ---- 其他 ----
        this.aiDifficulty = getIntPref("aiDifficulty", 0);
        this.forceEnglish = getBooleanPref("forceEnglish", GameEngine.isIOSVersion);

        // 174 之前的 UI 缩放实现有问题，直接重置为 1.0
        if (this.settingsGameVersion < 174) {
            this.uiRenderScale = 1.0f;
        }
    }

    // ------------------------------------------------------------------
    // 十二、反射按名读写（设置界面、控制台命令）
    // ------------------------------------------------------------------

    /** 读取某个设置的字符串形式；字段不存在或为 null 时相应报错/返回 null。 */
    public String getValueDynamic(String fieldName) {
        try {
            Field field = this.settingFields.get(fieldName);
            if (field == null) {
                throw new RuntimeException("Could not find: " + fieldName);
            }
            Object value = field.get(this);
            if (value == null) {
                return null;
            }
            return value.toString();
        } catch (IllegalAccessException | IllegalArgumentException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 按字段类型把字符串转成 boolean/float/int 后写回。
     * 注意：字段名不存在时原版会抛 NullPointerException，这里保持同样行为。
     */
    public boolean setValueDynamic(String fieldName, String value) {
        try {
            Field field = this.settingFields.get(fieldName);
            Object convertedValue = value;
            if (field.getType().equals(Boolean.TYPE)) {
                if (value == null) {
                    throw new RuntimeException("value==null");
                }
                convertedValue = Boolean.parseBoolean(value);
            }
            if (field.getType().equals(Float.TYPE)) {
                // 部分语言区域用逗号做小数点
                if (value != null && value.contains(",")) {
                    value = value.replace(",", ".");
                }
                convertedValue = Float.parseFloat(value);
            }
            if (field.getType().equals(Integer.TYPE)) {
                convertedValue = Integer.parseInt(value);
            }
            field.set(this, convertedValue);
            return true;
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    // ------------------------------------------------------------------
    // 十三、保存
    // ------------------------------------------------------------------

    /** 把全部设置写回偏好存储并 flush；没有偏好存储时什么也不做。 */
    public synchronized boolean save() {
        this.settingsGameVersion = 176;

        if (this.prefs == null) {
            this.prefs = loadPreferenceStorage();
        }
        Preference pref = this.prefs;
        if (pref == null) {
            return true;
        }

        pref.putInt("settingVersion", 2);
        pref.putInt("settingsGameVersion", this.settingsGameVersion);
        pref.putInt("settingsGameVersionFirst", this.settingsGameVersionFirst);
        pref.putBoolean("upgradedToNoPublicStorage", this.upgradedToNoPublicStorage);
        pref.putBoolean("upgradedToNoPublicStorageWarningShown", this.upgradedToNoPublicStorageWarningShown);
        pref.putBoolean("hasPlayedGameOrSeenHelp", this.hasPlayedGameOrSeenHelp);

        // ---- 音频 ----
        pref.putBoolean("enableSounds", this.enableSounds);
        pref.putBoolean("androidNoSoundPrioritiesDebug", this.androidNoSoundPrioritiesDebug);
        pref.putBoolean("disableDigitGrouping", this.disableDigitGrouping);
        Log.d("RustedWarfare", "put mv:" + this.musicVolume);
        pref.putFloat("musicVolume", this.musicVolume);
        pref.putFloat("masterVolume", this.masterVolume);
        pref.putFloat("gameVolume", this.gameVolume);
        pref.putFloat("interfaceVolume", this.interfaceVolume);
        pref.putBoolean("shownAudioWarning", this.shownAudioWarning);

        // ---- 画面 ----
        pref.putFloat("scrollSpeed", this.scrollSpeed);
        pref.putFloat("edgeScrollSpeed", this.edgeScrollSpeed);
        pref.putBoolean("batterySaving", this.batterySaving);
        pref.putBoolean("highRefreshRate", this.highRefreshRate);
        pref.putBoolean("slick2dFullScreen", this.slick2dFullScreen);
        pref.putBoolean("renderVsync", this.renderVsync);
        pref.putBoolean("renderSmoothDelta", this.renderSmoothDelta);
        pref.putBoolean("renderBackground", this.renderBackground);
        pref.putBoolean("renderExtraLayers", this.renderExtraLayers);
        pref.putBoolean("renderControls", this.renderControls);
        pref.putBoolean("renderDoubleScale", this.renderDoubleScale);
        pref.putBoolean("renderWithLineWidth", this.renderWithLineWidth);
        pref.putBoolean("renderClouds", this.renderClouds);
        pref.putBoolean("softFogFading", this.softFogFading);
        pref.putBoolean("newRender", this.newRender);
        pref.putBoolean("shaderEffects", this.shaderEffects);
        pref.putBoolean("teamShaders", this.teamShaders);

        // ---- 全屏与方向 ----
        pref.putBoolean("unlockedScreenRotation", this.unlockedScreenRotation);
        pref.putBoolean("immersiveFullScreen", this.immersiveFullScreen);
        pref.putBoolean("displayOverCutout", this.displayOverCutout);
        pref.putBoolean("landscapeOrientation", this.landscapeOrientation);

        // ---- 界面 ----
        pref.putBoolean("onscreenControls", this.onscreenControls);
        pref.putBoolean("trackpad", this.trackpad);
        pref.putBoolean("dpad", this.dpad);
        pref.putBoolean("showUnitGroups", this.showUnitGroups);
        pref.putBoolean("showUnitWaypoints", this.showUnitWaypoints);
        pref.putBoolean("useMinimapAllyColors", this.useMinimapAllyColors);
        pref.putBoolean("showWarLogOnScreen", this.showWarLogOnScreen);
        pref.putBoolean("classicInterface", this.classicInterface);
        pref.putBoolean("quickRally", this.quickRally);
        pref.putBoolean("doubleClickToAttackMove", this.doubleClickToAttackMove);
        pref.putBoolean("showMapPingsOnBattlefield", this.showMapPingsOnBattlefield);
        pref.putBoolean("showMapPingsOnMinimap", this.showMapPingsOnMinimap);
        pref.putBoolean("showPlayerChatInGame", this.showPlayerChatInGame);
        pref.putBoolean("allowGameRecording", this.allowGameRecording);
        pref.putBoolean("showHp", this.showHp);
        pref.putBoolean("showHpChanges", this.showHpChanges);
        pref.putBoolean("showUnitIcons", this.showUnitIcons);
        pref.putBoolean("gestureZoom", this.gestureZoom);
        pref.putBoolean("useCircleSelect", this.useCircleSelect);
        pref.putBoolean("showZoomButton", this.showZoomButton);
        pref.putBoolean("showFps", this.showFps);
        pref.putBoolean("sendReports", this.sendReports);
        pref.putBoolean("showChatAndPingShortcuts", this.showChatAndPingShortcuts);
        pref.putBoolean("smartSelection_v2", this.smartSelection_v2);

        // ---- 输入设备 ----
        pref.putBoolean("enableMouseCapture", this.enableMouseCapture);
        pref.putBoolean("mouseSupport", this.mouseSupport);
        pref.putBoolean("keyboardSupport", this.keyboardSupport);
        pref.putInt("mouseOrders", this.mouseOrders);
        pref.putInt("mousePlacement", this.mousePlacement);
        pref.putInt("locationDpad", this.locationDpad);
        pref.putInt("locationAction", this.locationAction);
        pref.putInt("keyAction", this.keyAction);
        pref.putInt("keyJump", this.keyJump);
        pref.putInt("keyLeft", this.keyLeft);
        pref.putInt("keyRight", this.keyRight);
        pref.putInt("keyDown", this.keyDown);

        // ---- 网络 ----
        pref.putBoolean("saveMultiplayerReplays", this.saveMultiplayerReplays);
        pref.putBoolean("replaysShowRecordedChat", this.replaysShowRecordedChat);
        pref.putString("lastNetworkPlayerName", this.lastNetworkPlayerName);
        pref.putString("lastNetworkIP", this.lastNetworkIP);
        pref.putString("lastP2PRoomId", this.lastP2PRoomId);
        pref.putString("lastDebugOption", this.lastDebugOption);
        pref.putInt("networkPort", this.networkPort);
        pref.putBoolean("udpInMultiplayer", this.udpInMultiplayer);
        pref.putInt("banTimeInSecondsAfterKick", this.banTimeInSecondsAfterKick);
        pref.putString("uuid", this.uuid);
        pref.putString("networkClientId", this.networkClientId);
        pref.putString("networkServerId", this.networkServerId);

        // ---- 存档与统计 ----
        pref.putInt("numIncompleteLoadAttempts", this.numIncompleteLoadAttempts);
        pref.putInt("numLoadsSinceRunningGameOrNormalExit", this.numLoadsSinceRunningGameOrNormalExit);
        pref.putInt("numberOfWins", this.numberOfWins);
        pref.putBoolean("rateGameShown", this.rateGameShown);
        pref.putInt("lastSeenMessageId", this.lastSeenMessageId);
        pref.putString("lastSeenMessageIds", this.lastSeenMessageIds);
        pref.putInt("nextBackgroundMap", this.nextBackgroundMap);
        pref.putInt("teamUnitCapSinglePlayer", this.teamUnitCapSinglePlayer);
        pref.putInt("teamUnitCapHostedGame", this.teamUnitCapHostedGame);
        pref.putBoolean("autosaving", this.autosaving);

        // ---- 模组与存储 ----
        pref.putString("modSettings", this.modSettings);
        pref.putInt("modSettingsVersion", this.modSettingsVersion);
        pref.putInt("storageType", this.storageType);
        pref.putBoolean("hasSelectedAStorageType", this.hasSelectedAStorageType);
        pref.putBoolean("hadStoragePermissionInPast", this.hadStoragePermissionInPast);
        pref.putBoolean("loadDisabledModData", this.loadDisabledModData);
        pref.putInt("lastModCount", this.lastModCount);
        pref.putString("modSAFlinks", this.modSAFlinks);
        pref.putBoolean("externalSAFWorking", this.externalSAFWorking);
        pref.putString("externalSAFLink", this.externalSAFLink);
        pref.putString("externalSAFPathShown", this.externalSAFPathShown);
        pref.putString("externalSAFPathExtra", this.externalSAFPathExtra);

        // ---- 其他 ----
        pref.putInt("aiDifficulty", this.aiDifficulty);
        pref.putBoolean("forceEnglish", this.forceEnglish);

        saveKeyBindingsToPreferences(pref);

        PreferenceStorage bridge = org.koin.java.KoinJavaComponent.get(PreferenceStorage.class);
        bridge.flush();
        return true;
    }

    // ------------------------------------------------------------------
    // 十四、按键绑定（键名形如 {@code key.attack}）
    // ------------------------------------------------------------------

    /** 从偏好存储加载按键绑定，覆盖当前 InputController 里的默认值。 */
    public void loadKeyBindingsFromPreferences() {
        GameEngine gameEngine = GameEngine.getInstance();
        if (gameEngine == null) {
            return;
        }
        loadKeyBindingsInto(gameEngine.inputController);
    }

    /**
     * 把自定义按键写进给定 InputController。
     * 只处理"仍是默认绑定且允许自定义"的键位，偏好里没有记录时保持不动。
     */
    public void loadKeyBindingsInto(InputController inputController) {
        if (this.prefs == null) {
            this.prefs = loadPreferenceStorage();
        }
        if (this.prefs == null) {
            return;
        }
        if (inputController == null || inputController.al == null) {
            return;
        }
        for (KeyBinding keyBinding : inputController.al) {
            if (keyBinding.isDefault && !keyBinding.d()) {
                String actionName = keyBinding.e();
                String storedBinding = this.prefs.getString(keyPreferenceName(actionName), null);
                if (storedBinding != null && !VariableScope.nullOrMissingString.equals(storedBinding)) {
                    inputController.a(actionName, storedBinding);
                }
            }
        }
    }

    /** 把当前 InputController 里的自定义按键写回偏好存储并 flush。 */
    public void saveKeyBindingsFromInputController(InputController inputController) {
        if (this.prefs == null) {
            this.prefs = loadPreferenceStorage();
        }
        if (this.prefs == null || inputController == null) {
            return;
        }
        saveKeyBindingsToPreferences(this.prefs, inputController);
        PreferenceStorage bridge = org.koin.java.KoinJavaComponent.get(PreferenceStorage.class);
        bridge.flush();
    }

    /** {@link #saveKeyBindingsToPreferences(Preference, InputController)} 的便捷版本，取全局输入控制器。 */
    private void saveKeyBindingsToPreferences(Preference pref) {
        GameEngine gameEngine = GameEngine.getInstance();
        if (gameEngine == null) {
            return;
        }
        saveKeyBindingsToPreferences(pref, gameEngine.inputController);
    }

    private void saveKeyBindingsToPreferences(Preference pref, InputController inputController) {
        if (inputController == null || inputController.al == null) {
            return;
        }
        for (KeyBinding keyBinding : inputController.al) {
            if (keyBinding.isDefault && !keyBinding.d()) {
                pref.putString(keyPreferenceName(keyBinding.e()), inputController.a(keyBinding));
            }
        }
    }

    /** 按键偏好的键名前缀。 */
    private static String keyPreferenceName(String actionName) {
        return "key." + actionName;
    }

    // ------------------------------------------------------------------
    // 十五、Android 外部存储目录
    // ------------------------------------------------------------------

    /**
     * 挂载用户通过 SAF 选择的外部文件夹，成功时把路径写进
     * {@link FileHelper#overriddenExternalPath}。
     *
     * @param checkSafeMode true 时在"额外安全模式"下跳过挂载
     */
    public boolean loadMainExternalFolder(boolean checkSafeMode) {
        if (!GameEngine.isAndroidPlatform()) {
            return false;
        }
        GameEngine.log("loadMainExternalFolder..");
        GameEngine gameEngine = GameEngine.getInstance();

        if (checkSafeMode && gameEngine.isExtraSafeModeActive()) {
            GameEngine.log("Not loading due to extra safe mode");
            return false;
        }

        String safLink = gameEngine.settingsEngine.externalSAFLink;
        String shownPath = gameEngine.settingsEngine.externalSAFPathShown;
        String extraPath = gameEngine.settingsEngine.externalSAFPathExtra;

        if (safLink == null) {
            GameEngine.log("No external folder set");
            return false;
        }
        GameEngine.log("External saf link: " + safLink);
        GameEngine.log("External saf shown path: " + shownPath);
        GameEngine.log("External saf extra: " + extraPath);

        String virtualPathBase = SafFileLoader.registerSafTree(safLink, true);
        GameEngine.log("safVirualPathBase: " + virtualPathBase);
        if (virtualPathBase == null) {
            gameEngine.settingsEngine.externalSAFWorking = false;
            return false;
        }

        String storageRoot = SafPlatformBridge.resolveStorageRoot(virtualPathBase, extraPath);
        if (storageRoot == null) {
            GameEngine.log("Unable to read external SAF folder");
            gameEngine.settingsEngine.externalSAFWorking = false;
            return false;
        }

        FileHelper.overriddenExternalPath = storageRoot;
        gameEngine.settingsEngine.externalSAFWorking = true;
        return true;
    }
}
