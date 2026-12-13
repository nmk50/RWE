package com.corrodinggames.rts.gameFramework;

import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.gameFramework.mod.ModInfo;
import com.corrodinggames.rts.gameFramework.network.NetworkEngine;
import com.corrodinggames.rts.gameFramework.ui.GameUI;
import com.corrodinggames.rts.gameFramework.utility.Log;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;

/**
 * 背景音乐管理：选曲 → 载入 → 交叉淡入淡出 → 暂停/恢复。
 * <p>
 * 两条执行路径由 {@link MusicFactory#isThreaded()} 决定：
 * <ul>
 *   <li>线程化后端：{@link MusicUpdateThread} 在自己的线程里调用 {@link #updateMusicInner(float)}，
 *       主线程只负责投递 {@link #delta} 并唤醒（见 {@link #update(float)}）；</li>
 *   <li>非线程化后端：{@link #update(float)} 直接在主线程调用。</li>
 * </ul>
 * 选曲优先级：显式请求的曲目 &gt; 当前选中单位所属模组的专属音乐 &gt; buildup/starting 随机曲目。
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.am */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/am.class */
public class MusicManager {

    // ------------------------------------------------------------------
    // 一、播放状态
    // ------------------------------------------------------------------

    /** 线程化后端的更新线程（非线程化后端为 null）。 */
    /* JADX INFO: renamed from: e */
    MusicUpdateThread musicUpdateThread;

    /** 当前正在播的轨道。 */
    /* JADX INFO: renamed from: k */
    MusicTrack currentTrack;

    /** 预载的下一首轨道，切换时与 {@link #currentTrack} 交换。 */
    /* JADX INFO: renamed from: A */
    MusicTrack nextTrack;

    /* JADX INFO: renamed from: l */
    boolean isPlaying;

    /* JADX INFO: renamed from: m */
    String currentTrackPath;

    /** 当前曲目不循环（模组音乐或文件名带 {@code [noloop]}）。 */
    /* JADX INFO: renamed from: n */
    boolean noLoop;

    /* JADX INFO: renamed from: x */
    boolean firstPlay;

    /** 下一帧需要重新判断是否换曲（例如新开一局）。 */
    /* JADX INFO: renamed from: y */
    boolean checkNextTrack;

    // ------------------------------------------------------------------
    // 二、音量与淡入淡出
    // ------------------------------------------------------------------

    /* JADX INFO: renamed from: o */
    boolean volumeChanged;

    /* JADX INFO: renamed from: p */
    float currentVolume;

    /* JADX INFO: renamed from: D */
    float fadeLevel;

    /* JADX INFO: renamed from: H */
    float fadeTimer;

    /** 新曲正在淡入。 */
    /* JADX INFO: renamed from: B */
    boolean fadingIn;

    /** 旧曲正在淡出。 */
    /* JADX INFO: renamed from: C */
    boolean fadingOut;

    /* JADX INFO: renamed from: G */
    boolean fadedOut;

    /** 新旧曲目重叠播放（交叉淡变）。 */
    /* JADX INFO: renamed from: E */
    boolean crossfade = false;

    /* JADX INFO: renamed from: F */
    public boolean quickFade = false;

    // ------------------------------------------------------------------
    // 三、计时与选曲
    // ------------------------------------------------------------------

    /** 当前曲目的播放计时（毫秒级的逻辑时间，单位由调用方 delta 决定）。 */
    /* JADX INFO: renamed from: q */
    float trackTimeout;

    /** noloop 曲目结束后等待重试的计时。 */
    /* JADX INFO: renamed from: r */
    float trackTimeoutRetry;

    /** 最近播放过的 4 首，用来避免短时间内重复。 */
    /* JADX INFO: renamed from: I */
    ArrayList recentTracks = new ArrayList();

    /** 请求切歌（{@code nextTrackPath} 为空表示随便换一首）。 */
    /* JADX INFO: renamed from: s */
    public boolean nextTrackRequested;

    /* JADX INFO: renamed from: t */
    public String nextTrackPath;

    /** 完全关闭音乐（例如专用服务器或出错后）。 */
    /* JADX INFO: renamed from: u */
    public boolean disabled;

    /** 待发送给玩家的提示（"Now playing: ..."）。 */
    /* JADX INFO: renamed from: v */
    String lastMessage;

    /* JADX INFO: renamed from: z */
    int errorCount;

    // ------------------------------------------------------------------
    // 四、故障保护
    // ------------------------------------------------------------------

    /** 音乐子系统抛过异常，已停用。 */
    /* JADX INFO: renamed from: L */
    boolean crashed;

    /** 崩溃提示已经报过一次。 */
    /* JADX INFO: renamed from: M */
    boolean crashedMessageShown;

    /** 更新线程长时间未运行，判定为卡死。 */
    /* JADX INFO: renamed from: j */
    boolean lockupDetected = false;

    /* JADX INFO: renamed from: h */
    float updateCoreTime = 0.0f;

    /* JADX INFO: renamed from: i */
    int updateCoreCount = 0;

    /* JADX INFO: renamed from: N */
    long lastUpdate = -1;

    // ------------------------------------------------------------------
    // 五、全局与线程
    // ------------------------------------------------------------------

    /* JADX INFO: renamed from: a */
    public static MusicFactory musicFactory = new AndroidMusicFactory();

    /** 已载入曲目缓存（路径 → Music）。 */
    /* JADX INFO: renamed from: J */
    static HashMap musicCache = new HashMap();

    /* JADX INFO: renamed from: K */
    static int loadErrorCount = 0;

    /* JADX INFO: renamed from: b */
    Object pauseLock = new Object();

    /* JADX INFO: renamed from: c */
    Object updateLock = new Object();

    /** 主线程交给更新线程的时间步长。 */
    /* JADX INFO: renamed from: d */
    volatile float delta = 1.0f;

    /* JADX INFO: renamed from: f */
    volatile boolean updateRunning = false;

    /* JADX INFO: renamed from: g */
    volatile boolean updateCoreRunning = true;

    /** 音乐音量 = 音乐音量 × 主音量。 */
    /* JADX INFO: renamed from: a */
    public float getMusicVolume() {
        GameEngine gameEngine = GameEngine.getInstance();
        return gameEngine.settingsEngine.musicVolume * gameEngine.settingsEngine.masterVolume;
    }

    /* JADX INFO: renamed from: b */
    public boolean isMusicEnabled() {
        return (GameEngine.isDedicatedServer() || this.disabled || getMusicVolume() <= 0.01f) ? false : true;
    }

    /** 初始化：创建轨道对象、载入曲库、按需启动更新线程。 */
    /* JADX INFO: renamed from: a */
    public void init() {
        if (GameEngine.isDedicatedServer()) {
            return;
        }
        musicFactory.a(this);
        this.currentTrack = musicFactory.a();
        this.nextTrack = musicFactory.a();
        MusicCategory.loadAll();
        if (musicFactory.isThreaded()) {
            this.musicUpdateThread = new MusicUpdateThread(this);
            this.musicUpdateThread.start();
        }
    }

    /**
     * 新开一局：桌面端保留当前音乐继续播，移动端重置播放状态从头开始。
     */
    /* JADX INFO: renamed from: c */
    public void onNewGame() {
        if (!GameEngine.isPC()) {
            this.isPlaying = false;
            this.currentTrackPath = null;
            this.firstPlay = true;
            this.fadingIn = false;
        }
        this.checkNextTrack = true;
        this.disabled = false;
    }

    /**
     * 载入曲目（带缓存）。
     *
     * @param cacheResult false 表示失败时抛异常而不是返回 null —— 用于"必须播放"的场景
     */
    /* JADX INFO: renamed from: a */
    static Music loadMusic(String path, boolean cacheResult) {
        Music cached = (Music) musicCache.get(path);
        if (cached != null) {
            return cached;
        }
        try {
            Music music = musicFactory.a(path);
            if (cacheResult) {
                musicCache.put(path, music);
            }
            return music;
        } catch (ArithmeticException e) {
            loadErrorCount++;
            GameEngine.log("Error loading:" + path, (Throwable) e);
            // 前几次失败才提示玩家，避免刷屏
            if (loadErrorCount > 2 && loadErrorCount <= 4) {
                GameEngine.getInstance().alert("Failed to load music track:" + path + ". Music track skipped.");
            }
            if (!cacheResult) {
                throw new RuntimeException(e);
            }
            return null;
        } catch (Exception e2) {
            loadErrorCount++;
            GameEngine.log("Exception loading:" + path, (Throwable) e2);
            if (loadErrorCount > 2 && loadErrorCount <= 4) {
                GameEngine.getInstance().alert("Unknown error loading music track:" + path + ". Music track skipped.");
            }
            if (!cacheResult) {
                throw new RuntimeException(e2);
            }
            return null;
        } catch (OutOfMemoryError e3) {
            loadErrorCount++;
            GameEngine.log("OutOfMemoryError loading:" + path, e3);
            // 先尝试回收内存再报错
            GameEngine.printMemoryInfo();
            System.gc();
            GameEngine.printMemoryInfo();
            if (loadErrorCount < 3) {
                GameEngine.getInstance().alert("Ran out of memory loading music track:" + path + ". Music track skipped.");
            }
            if (!cacheResult) {
                throw new RuntimeException(e3);
            }
            return null;
        }
    }

    /** 全部内置曲目路径（starting 收集了两次，这是原版行为）。 */
    /* JADX INFO: renamed from: d */
    public ArrayList getAllMusicPaths() {
        ArrayList allPaths = new ArrayList();
        for (String path : MusicCategory.starting.getTrackPaths()) {
            allPaths.add(path);
        }
        for (String path : MusicCategory.buildup.getTrackPaths()) {
            allPaths.add(path);
        }
        for (String path : MusicCategory.starting.getTrackPaths()) {
            allPaths.add(path);
        }
        return allPaths;
    }

    /** 从单个分类随机取一首。 */
    /* JADX INFO: renamed from: a */
    public String getRandomMusicPathFromCategories(MusicCategory musicCategory) {
        return getRandomMusicPath(musicCategory, musicCategory);
    }

    /** 按曲目数量比例在两个分类之间加权随机。 */
    /* JADX INFO: renamed from: a */
    public String getRandomMusicPath(MusicCategory firstCategory, MusicCategory secondCategory) {
        MusicCategory chosenCategory;
        GameEngine.getInstance();
        if (Utility.getRandomInt(firstCategory.getTrackPaths().length + secondCategory.getTrackPaths().length)
                < firstCategory.getTrackPaths().length) {
            chosenCategory = firstCategory;
        } else {
            chosenCategory = secondCategory;
        }
        String[] trackPaths = chosenCategory.getTrackPaths();
        return chosenCategory.getFullPath(trackPaths[Utility.getRandomInt(trackPaths.length)]);
    }

    /** 请求切换到随机下一首。 */
    /* JADX INFO: renamed from: e */
    public synchronized void skipToNextTrack() {
        this.nextTrackRequested = true;
        this.disabled = false;
        this.nextTrackPath = null;
    }

    /** 请求播放指定曲目（按显示名匹配）。 */
    /* JADX INFO: renamed from: a */
    public synchronized void playMusic(String trackName) {
        this.nextTrackRequested = true;
        this.disabled = false;
        this.nextTrackPath = trackName;
    }

    /**
     * 设置页改音量后立即生效：线程化后端被唤醒马上重算音量，
     * 非线程化后端在下一帧的常规更新里看到 {@link #volumeChanged}。
     */
    public void onSettingsChanged() {
        this.volumeChanged = true;
        synchronized (this.updateLock) {
            this.delta = 0.0f;
            this.updateRunning = true;
            this.updateLock.notifyAll();
        }
    }

    /**
     * 主线程每帧调用：非线程化后端直接在这里推进音乐，线程化后端只投递时间步长。
     * 同时处理切歌请求、提示消息、音量变化与"更新线程卡死"检测。
     */
    /* JADX INFO: renamed from: a */
    public synchronized void update(float deltaTime) {
        if (GameEngine.isDedicatedServer()) {
            return;
        }

        if (!musicFactory.isThreaded()) {
            if (!this.crashed) {
                updateMusic(deltaTime);
            }
            this.updateCoreRunning = true;
        }

        this.lastUpdate = GameEngine.getCurrentTimeMillis();

        // 玩家按了"下一首"快捷键
        if (GameEngine.getInstance().inputController.H.a()) {
            skipToNextTrack();
        }
        if (this.lastMessage != null) {
            NetworkEngine.showMessageToAll((String) null, this.lastMessage);
            this.lastMessage = null;
        }
        if (this.currentVolume != getMusicVolume()) {
            this.currentVolume = getMusicVolume();
            this.volumeChanged = true;
        }

        synchronized (this.updateLock) {
            this.delta = deltaTime;
            if (this.crashed) {
                if (!this.crashedMessageShown) {
                    this.crashedMessageShown = true;
                    GameEngine.reportProblem(
                            "Music subsystem crashed, music has been disabled to keep your game running. Please send your logs.");
                }
                return;
            }

            // 上一帧的更新没有跑完，累计卡死时间
            if (!this.updateCoreRunning) {
                this.updateCoreTime += deltaTime;
                this.updateCoreCount++;
                if (this.updateCoreTime > 320.0f && this.updateCoreCount > 80 && !this.lockupDetected) {
                    this.lockupDetected = true;
                    GameEngine.reportProblem("Lockup detected in music subsystem");
                }
            } else {
                this.updateCoreTime = 0.0f;
                this.updateCoreCount = 0;
            }
            this.updateCoreRunning = false;
            this.updateRunning = true;
            this.updateLock.notifyAll();
        }
    }

    /** 曲目显示名：去目录、去扩展名、去 {@code [noloop]} 标记、下划线转空格。 */
    /* JADX INFO: renamed from: b */
    public String getMusicDisplayName(String path) {
        return Utility.getFileNameWithoutExtension(Utility.getFileName(path))
                .replace("[noloop]", VariableScope.nullOrMissingString)
                .replace("_", " ");
    }

    /** 带崩溃保护的推进入口：任何异常都会停用音乐而不是让游戏挂掉。 */
    /* JADX INFO: renamed from: b */
    public boolean updateMusic(float deltaTime) {
        try {
            updateMusicInner(deltaTime);
            return true;
        } catch (Exception e) {
            GameEngine.log("Music system crashed", (Throwable) e);
            this.crashed = true;
            GameEngine.log("Stopping music");
            try {
                pauseMusic();
                return false;
            } catch (Exception e2) {
                GameEngine.log("crash stopping music", (Throwable) e2);
                return false;
            }
        }
    }

    /**
     * 音乐状态机单步推进。
     * <p>
     * 阶段：1) 后端更新 → 2) 静音/关闭时暂停 → 3) 判断是否该换曲 →
     * 4) 选曲并切换 → 5) 淡入淡出与音量应用。
     */
    /* JADX INFO: renamed from: c */
    public void updateMusicInner(float deltaTime) {
        float primaryVolume;
        float secondaryVolume;

        if (GameEngine.isDedicatedServer()) {
            return;
        }

        // ---- 阶段 1：后端自身的时间推进（解码器、流状态等） ----
        musicFactory.update(deltaTime);

        // ---- 阶段 2：被关闭（音量 0 / disabled）时暂停正在播的曲目 ----
        if (!isMusicEnabled()) {
            if (this.isPlaying && this.currentTrack.c()) {
                pauseMusic();
                this.isPlaying = false;
                this.fadingIn = false;
                return;
            }
            return;
        }

        // ---- 阶段 3：判断是否需要换曲 ----
        boolean advanceTrack = false;
        if (!this.isPlaying) {
            advanceTrack = true;
        }

        if (this.noLoop) {
            // 不循环的曲目：等它自然结束（600），再给 100 的宽限期确认已停止
            if (!this.fadingOut) {
                this.trackTimeout += deltaTime;
            }
            if (this.trackTimeout > 600.0f) {
                this.trackTimeoutRetry += deltaTime;
                if (this.trackTimeoutRetry > 100.0f) {
                    this.trackTimeoutRetry = 0.0f;
                    if (!this.isPlaying || !this.currentTrack.c()) {
                        advanceTrack = true;
                        this.trackTimeout = 0.0f;
                    }
                }
            }
        } else {
            // 普通曲目：最多播 3600（即一小时刻度），到点就换
            this.trackTimeout += deltaTime;
            if (this.trackTimeout > 3600.0f) {
                GameEngine.log("Next music track, timer:" + this.trackTimeout);
                advanceTrack = true;
                this.trackTimeout = 0.0f;
            }
        }

        if (this.checkNextTrack) {
            // 新选中的单位若要求专属音乐，立刻换曲
            ModInfo selectedUnitMod = GameUI.getLastSelectedUnitModInfo();
            if (selectedUnitMod != null && selectedUnitMod.playMusicExclusively) {
                advanceTrack = true;
            }
            this.checkNextTrack = false;
        }

        // ---- 阶段 4：选曲 ----
        if (advanceTrack || this.nextTrackRequested) {
            boolean explicitRequest = this.nextTrackRequested;
            String requestedName = this.nextTrackPath;
            if (this.nextTrackRequested) {
                GameEngine.log("Next music track requested");
                this.nextTrackRequested = false;
                this.trackTimeout = 0.0f;
                this.nextTrackPath = null;
            }

            String selectedPath = null;
            boolean fromMod = false;
            ModInfo themeMod = null;

            // 4a. 显式请求：按显示名在所有内置曲目与启用模组的曲目里查找
            if (requestedName != null) {
                ArrayList allMusicPaths = GameEngine.getInstance().modManager.getAllMusicTrackPathsFromEnabledMods();
                allMusicPaths.addAll(getAllMusicPaths());

                // 直接给了文件名时先做一次显示名归一（结果不参与匹配，仅保持原逻辑）
                if (requestedName.endsWith(".ogg") || requestedName.endsWith(".wav")) {
                    getMusicDisplayName(requestedName);
                }

                Iterator pathIterator = allMusicPaths.iterator();
                while (true) {
                    if (!pathIterator.hasNext()) {
                        break;
                    }
                    String candidatePath = (String) pathIterator.next();
                    if (getMusicDisplayName(candidatePath).equalsIgnoreCase(requestedName)) {
                        fromMod = true;
                        selectedPath = candidatePath;
                        break;
                    }
                }
                if (selectedPath == null) {
                    GameEngine.log("Failed to find requested music: " + requestedName);
                }
            }

            // 4b. 选中单位的模组要求专属音乐
            ModInfo selectedUnitMod = GameUI.getLastSelectedUnitModInfo();
            if (selectedPath == null && selectedUnitMod != null && selectedUnitMod.musicErrorCount < 10
                    && selectedUnitMod.playMusicExclusively) {
                ArrayList modTracks = selectedUnitMod.getMusicTrackPaths();
                if (modTracks.size() > 0) {
                    fromMod = true;
                    themeMod = selectedUnitMod;
                    selectedPath = (String) modTracks.get(Utility.getRandomIntInRange(0, modTracks.size() - 1));

                    // 显式请求或撞上最近播放过时，重摇最多 30 次
                    if (explicitRequest || this.recentTracks.contains(selectedPath)) {
                        for (int attempt = 0; attempt < 30
                                && (selectedPath.equals(this.currentTrackPath) || this.recentTracks.contains(selectedPath)); attempt++) {
                            selectedPath = (String) modTracks.get(Utility.getRandomIntInRange(0, modTracks.size() - 1));
                            if (attempt > 20) {
                                this.recentTracks.clear();
                            }
                        }
                    }
                    GameEngine.log("Playing music from mod:" + selectedUnitMod.getDisplayTitle() + " - '" + selectedPath + "'");
                }
            }

            // 4c. 否则从内置曲库随机（首曲只从 starting 里挑）
            if (selectedPath == null) {
                if (this.firstPlay) {
                    selectedPath = getRandomMusicPathFromCategories(MusicCategory.starting);
                } else {
                    selectedPath = getRandomMusicPath(MusicCategory.buildup, MusicCategory.starting);
                }
                if (explicitRequest || this.recentTracks.contains(selectedPath)) {
                    for (int attempt = 0; attempt < 30
                            && (selectedPath.equals(this.currentTrackPath) || this.recentTracks.contains(selectedPath)); attempt++) {
                        selectedPath = getRandomMusicPath(MusicCategory.buildup, MusicCategory.starting);
                        if (attempt > 20) {
                            this.recentTracks.clear();
                        }
                    }
                }
            }

            // 4d. 切换曲目
            if (!selectedPath.equals(this.currentTrackPath)) {
                this.currentTrackPath = selectedPath;
                this.firstPlay = false;
                this.trackTimeout = 0.0f;
                this.noLoop = fromMod || selectedPath.contains("[noloop]");
                this.recentTracks.add(selectedPath);
                if (this.recentTracks.size() > 4) {
                    this.recentTracks.remove(0);
                }
                if (explicitRequest) {
                    this.lastMessage = "Now playing: " + getMusicDisplayName(selectedPath);
                }

                // 交换预载轨道：nextTrack 成为新的 currentTrack
                MusicTrack previousTrack = this.currentTrack;
                this.currentTrack = this.nextTrack;
                this.nextTrack = previousTrack;

                try {
                    try {
                        this.currentTrack.a(loadMusic(selectedPath, false));
                        this.currentTrack.a(!this.noLoop);
                        this.crossfade = false;
                        if (!explicitRequest && this.fadingIn) {
                            // 非用户点播时，从一首淡入曲切到另一首要交叉淡变，避免中间静音
                            this.crossfade = true;
                        }
                        if (this.isPlaying) {
                            this.fadingIn = true;
                        }
                        this.fadingOut = true;
                        this.fadedOut = false;
                        this.fadeLevel = 1.0f;
                        this.isPlaying = true;
                    } catch (RuntimeException e) {
                        e.printStackTrace();
                        if (this.errorCount < 3) {
                            this.lastMessage = "Failed to play music track: " + selectedPath;
                            this.errorCount++;
                        }
                        if (themeMod != null) {
                            themeMod.musicErrorCount++;
                            return;
                        }
                        return;
                    }
                } catch (RuntimeException e2) {
                    e2.printStackTrace();
                    if (this.errorCount < 3) {
                        this.lastMessage = "Failed to open music track: " + selectedPath;
                        this.errorCount++;
                    }
                    if (themeMod != null) {
                        themeMod.musicErrorCount++;
                        return;
                    }
                    return;
                }
            } else if (explicitRequest) {
                GameEngine.log("Same music found");
            }
        }

        // ---- 阶段 5：淡入淡出 ----
        if (this.fadingOut || this.volumeChanged) {
            boolean requiresSequentialFade = musicFactory.requiresSequentialFade();

            // 需要顺序淡变的后端不能两首同时响，淡出速度更慢；交叉淡变最快
            if (!requiresSequentialFade) {
                if (this.quickFade) {
                    this.fadeLevel -= deltaTime * 0.1f;
                } else {
                    this.fadeLevel -= deltaTime * 0.006f;
                }
            } else if (this.quickFade) {
                this.fadeLevel -= deltaTime * 0.1f;
            } else if (this.crossfade) {
                this.fadeLevel -= deltaTime * 0.003f;
            } else {
                this.fadeLevel -= deltaTime * 0.008f;
            }

            // fadeLevel = 1 表示仍以旧曲为主，0 表示完全切到新曲
            if (!requiresSequentialFade) {
                primaryVolume = this.fadeLevel * getMusicVolume();
                secondaryVolume = (1.0f - this.fadeLevel) * getMusicVolume();
            } else {
                primaryVolume = ((this.fadeLevel * 2.0f) - 1.0f) * getMusicVolume();
                secondaryVolume = (1.0f - (this.fadeLevel * 2.0f)) * getMusicVolume();
            }
            float clampedPrimary = Utility.clampTo255(primaryVolume, 0.0f, 1.0f);
            float clampedSecondary = Utility.clampTo255(secondaryVolume, 0.0f, 1.0f);

            if (this.fadingOut) {
                if (this.fadeLevel <= 0.0f) {
                    // 淡出完成
                    this.fadingOut = false;
                    this.crossfade = false;
                    if (this.fadingIn && !this.fadedOut) {
                        this.fadedOut = true;
                        this.nextTrack.d();
                    }
                    if (this.isPlaying) {
                        this.currentTrack.a(getMusicVolume(), getMusicVolume());
                    }
                } else {
                    // 每 10 个时间单位才真正把音量推给后端，降低调用频率
                    this.fadeTimer += deltaTime;
                    if (this.fadeTimer > 10.0f) {
                        this.fadeTimer = 0.0f;
                        if (this.fadingIn && !this.fadedOut) {
                            this.nextTrack.a(clampedPrimary, clampedPrimary);
                            if (clampedPrimary < 0.02f) {
                                this.fadedOut = true;
                                this.nextTrack.d();
                            }
                        }
                        if (this.isPlaying) {
                            this.currentTrack.a(clampedSecondary, clampedSecondary);
                        }
                    }
                }
            } else if (this.isPlaying) {
                this.currentTrack.a(clampedSecondary, clampedSecondary);
            }
        }

        this.volumeChanged = false;
    }

    /** 在后台线程暂停：更新线程卡死时跳过加锁，避免主线程一起卡住。 */
    /* JADX INFO: renamed from: f */
    public void pause() {
        Log.a("RustedWarfare", "Music:pause()");
        new Thread() { // from class: com.corrodinggames.rts.gameFramework.am.1
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() {
                if (MusicManager.this.lockupDetected) {
                    Log.a("RustedWarfare", "Music:pause() unsynchronized");
                    MusicManager.this.pauseMusic();
                } else {
                    synchronized (MusicManager.this.pauseLock) {
                        Log.a("RustedWarfare", "Music:pause() synchronized");
                        MusicManager.this.pauseMusic();
                    }
                }
            }
        }.start();
    }

    /** 暂停当前曲目；若新曲正在淡入也一并暂停。 */
    /* JADX INFO: renamed from: g */
    public void pauseMusic() {
        if (this.isPlaying) {
            this.currentTrack.a();
        }
        if (this.fadingIn) {
            this.nextTrack.a();
        }
    }

    /** 在后台线程恢复播放（不覆盖正在淡出的音量）。 */
    /* JADX INFO: renamed from: h */
    public void resume() {
        new Thread() { // from class: com.corrodinggames.rts.gameFramework.am.2
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() {
                synchronized (MusicManager.this.pauseLock) {
                    if (MusicManager.this.isPlaying) {
                        MusicManager.this.currentTrack.b();
                        if (!MusicManager.this.fadingOut) {
                            MusicManager.this.currentTrack.a(MusicManager.this.getMusicVolume(), MusicManager.this.getMusicVolume());
                        }
                    }
                    if (MusicManager.this.fadingIn) {
                        MusicManager.this.nextTrack.b();
                    }
                }
            }
        }.start();
    }

    /** 释放后端与两条轨道。 */
    /* JADX INFO: renamed from: i */
    public void release() {
        musicFactory.release();
        if (this.fadingIn) {
            this.nextTrack.d();
            this.nextTrack.e();
        }
        if (this.currentTrack != null) {
            this.currentTrack.d();
            this.currentTrack.e();
        }
        this.currentTrack = null;
        this.currentTrackPath = null;
        this.isPlaying = false;
    }

    /* JADX INFO: renamed from: j */
    public boolean isFading() {
        if (this.fadingOut) {
            return true;
        }
        return false;
    }
}
