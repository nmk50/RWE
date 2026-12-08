package com.corrodinggames.rts.gameFramework.mod;

import com.corrodinggames.rts.game.units.custom.ConfigParseException;
import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.file.CacheManager;
import com.corrodinggames.rts.gameFramework.file.FileHelper;
import com.corrodinggames.rts.gameFramework.utility.AssetInputStream;
import com.corrodinggames.rts.gameFramework.utility.IniFile;
import io.github.rwx.mod.LegacyModManifest;
import org.jetbrains.annotations.NotNull;

import java.io.*;
import java.util.ArrayList;

/**
 * 一个已发现的 mod 的元数据与运行期状态。
 *
 * <p>数据来源分三层：
 * <ol>
 *   <li>扫描阶段由 ModManager 填写的磁盘信息（{@link #dirName}、{@link #sourceFolder}、{@link #isArchive} 等）；</li>
 *   <li>mod-info.txt 里的 [mod]/[music] 段（{@link #refreshData()} 解析）；</li>
 *   <li>加载阶段累计的统计与错误（{@link #totalImageMemory}、{@link #errors} 等）。</li>
 * </ol>
 *
 * <p>除 {@link #getDisplayTitle()} 这类只读视图外，本类不做线程同步：全部调用都发生在主线程的
 * mod 扫描/加载流程里。
 *
 * <p>原版类名为 {@code com.corrodinggames.rts.gameFramework.i.b}，此处按可读性重命名。
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.i.b */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/i/b.class */
public class ModInfo extends LegacyModManifest implements Comparable<ModInfo> {

    // ==================================================================
    // 1. 基础标识（扫描阶段填写，之后基本只读）
    // ==================================================================

    /** 进程内自增的临时 id，用于在 UI/列表里区分同名 mod；不是持久化主键 */
    /* JADX INFO: renamed from: a */
    public int tmpId;

    /** mod 所在的目录名（不含父路径），最后由 {@link #getDisplayTitle()} 兜底显示 */
    /* JADX INFO: renamed from: c */
    public String dirName;

    /** 短名称：UI 列表里的紧凑标识，可与 title 不同 */
    /* JADX INFO: renamed from: d */
    public String shortName;

    /** 稳定唯一 id（mod-info.txt 的 uuid，或由路径生成），供 LegacyModManifest 使用 */
    /* JADX INFO: renamed from: e */
    public String uuid;

    // ==================================================================
    // 2. 选择/加载状态
    // ==================================================================

    /** 玩家在 mod 列表里关掉了它（落盘到设置，重启后仍生效） */
    /* JADX INFO: renamed from: f */
    public boolean disabled;

    /** 上一轮加载时是否处于 disabled：用来检测"本轮选择有变化、需要重载" */
    /* JADX INFO: renamed from: g */
    public boolean wasDisabled;

    /** 本帧/本轮列表操作是否改动过选择（UI 用来决定是否提示重载） */
    /* JADX INFO: renamed from: h */
    public boolean selectionChanged;

    /** 是否在保存的偏好设置里找到了这条 mod 的记录（没找到就按默认值处理） */
    /* JADX INFO: renamed from: i */
    public boolean foundInSettings;

    /** 以压缩包（.zip）形式存在，而不是解包后的目录 */
    /* JADX INFO: renamed from: j */
    public boolean isArchive;

    /** Steam 创意工坊条目 id；0 表示不是创意工坊 mod */
    /* JADX INFO: renamed from: k */
    public long steamId;

    /** 本轮扫描是否真的在磁盘上找到了它（false = 设置里残留的失效条目） */
    /* JADX INFO: renamed from: l */
    public boolean found;

    /** 内置核心 mod（游戏自带规则/单位），不可删除也不可禁用 */
    /* JADX INFO: renamed from: m */
    public boolean isCoreMod;

    /** 位于"慢速外部存储"时的原始描述路径，非 null 时在描述里给出提示 */
    /* JADX INFO: renamed from: n */
    public String slowExternalPath;

    /** 存储位置的说明文本（内部/外部/云盘等），仅用于展示 */
    /* JADX INFO: renamed from: o */
    public String storageDescription;

    /** mod 条目自身的路径（压缩包是文件路径，目录是目录路径） */
    /* JADX INFO: renamed from: p */
    public String path;

    /** 内容根目录：mod-info.txt 所在目录，可能被 {@link #fixSourceFolder()} 修正一层 */
    /* JADX INFO: renamed from: q */
    public String sourceFolder;

    /** refreshData 是否已经成功读过一次 mod-info.txt */
    /* JADX INFO: renamed from: r */
    public boolean dataRefreshed;

    // ==================================================================
    // 3. mod-info.txt 解析出的展示信息
    // ==================================================================

    /** [mod] title，优先级最高的显示名 */
    /* JADX INFO: renamed from: s */
    public String title;

    /** 备用显示名（来自清单/目录结构），title 为空时使用 */
    /* JADX INFO: renamed from: t */
    public String name;

    /** [mod] description，其中字面量 "\n" 会被转换成真实换行 */
    /* JADX INFO: renamed from: u */
    public String description;

    /** [mod] minVersion：要求的最低游戏版本，加载时用 ModManager.checkMinVersion 校验 */
    /* JADX INFO: renamed from: v */
    public String minVersion;

    /** 本 mod 定义的自定义单位数量（加载后统计，仅用于展示/诊断） */
    /* JADX INFO: renamed from: w */
    public int customUnitCount;

    /** 加载顺序索引，{@link #compareTo(ModInfo)} 的首排序键 */
    /* JADX INFO: renamed from: x */
    public int modIndex;

    /** 来自 Steam 创意工坊：路径已是真实路径，不再做抽象路径转换 */
    /* JADX INFO: renamed from: y */
    public boolean isFromSteam;

    /** 游戏内置 mod（随安装包发布） */
    /* JADX INFO: renamed from: z */
    public boolean isBuiltIn;

    /** 是否启用且未被 UI 隐藏；由 ModManager 汇总，初始化即 false */
    /* JADX INFO: renamed from: A */
    public boolean isEnabledAndNotHidden = false;

    /** 是否允许玩家在 UI 里禁用；核心/内置 mod 会被置 false */
    /* JADX INFO: renamed from: B */
    public boolean canBeDisabled = true;

    /** 处于"被禁用或本轮未加载"状态：描述与内存统计里会追加标记 */
    /* JADX INFO: renamed from: C */
    public boolean disabledOrNotLoaded;

    /** 加载过程中出现过致命错误（首个错误记在 {@link #firstError}） */
    /* JADX INFO: renamed from: D */
    public boolean hasError;

    // ==================================================================
    // 4. 资源占用统计（加载时累加，单位：字节）
    // ==================================================================

    /** 最近一次加载单个 mod 时的图片占用 */
    /* JADX INFO: renamed from: E */
    public int imageMemory;

    /** 最近一次加载单个 mod 时的音效占用 */
    /* JADX INFO: renamed from: F */
    public int soundMemory;

    /** 图片累计占用（跨多次加载累加，所以用 long） */
    /* JADX INFO: renamed from: G */
    public long totalImageMemory;

    /** 音效累计占用 */
    /* JADX INFO: renamed from: H */
    public long totalSoundMemory;

    /** 已加载图片张数 */
    /* JADX INFO: renamed from: I */
    public int imageCount;

    /** 已加载音效个数 */
    /* JADX INFO: renamed from: J */
    public int soundCount;

    /**
     * 地图数量。
     * <p>注意原版构造器是从 {@link #musicCount}（音乐计数器）取值赋给它的，
     * 与地图无关，见 {@link #ModInfo()} 里的说明。
     */
    /* JADX INFO: renamed from: L */
    public int mapsCount;

    // ==================================================================
    // 5. 音乐（[music] 段）与诊断信息
    // ==================================================================

    /** [music] sourceFolder：相对 mod 根目录的音乐目录 */
    /* JADX INFO: renamed from: M */
    public String musicFolder;

    /** 使用本 mod 的单位时，是否独占播放本 mod 的音乐 */
    /* JADX INFO: renamed from: N */
    public boolean playMusicExclusively;

    /** 是否把这些曲目也加入常规播放列表 */
    /* JADX INFO: renamed from: O */
    public boolean addToNormalPlaylist;

    /** 音乐加载失败次数（目前只累加，不参与判定） */
    /* JADX INFO: renamed from: P */
    public int musicErrorCount;

    /** 全部错误（{@link #firstError} 之外的也保留，便于日志/导出） */
    /* JADX INFO: renamed from: V */
    public ArrayList<String> errors;

    /** 第一条错误：非 null 即视为该 mod 被禁用 */
    /* JADX INFO: renamed from: R */
    public String firstError;

    /** 第一条警告：{@link #getErrorsAndWarnings()} 的展示起点 */
    /* JADX INFO: renamed from: S */
    public String firstWarning;

    /** 汇总的多条错误文本（由加载器拼接后写入） */
    /* JADX INFO: renamed from: T */
    public String otherErrors;

    /** 全部警告；{@link #addWarning(String)} 会去重 */
    /* JADX INFO: renamed from: U */
    public ArrayList<String> warnings;

    /**
     * 曲目绝对路径列表。
     * <p>字段名是反编译前就有的历史遗留（实际存的是音乐，不是单位蓝图），
     * {@link #getMusicTrackPaths()} 直接返回它。
     */
    /* JADX INFO: renamed from: Q */
    ArrayList<String> unitBlueprints;

    // ==================================================================
    // 6. 静态计数器
    // ==================================================================

    /** 下一个可分配的 {@link #tmpId} */
    /* JADX INFO: renamed from: b */
    public static int nextId = 1;

    /**
     * 音乐序号计数器。
     * <p>原版把它同时当作"mapsCount 的种子"使用（构造器里 {@code mapsCount = musicCount++}），
     * 这是反编译前的既有行为，照旧保留。
     */
    /* JADX INFO: renamed from: K */
    public static int musicCount = 1;

    /**
     * 创建一个空条目并分配临时 id。
     *
     * <p><b>原版怪癖</b>：{@code mapsCount} 取的是 {@link #musicCount} 的当前值再自增，
     * 与地图数量无关；因此每个新 ModInfo 的 mapsCount 等于"它是第几个被构造的"。
     * 这里保留原赋值顺序（先读后自增）。
     */
    public ModInfo() {
        int musicSequence = musicCount;
        musicCount = musicSequence + 1;
        this.mapsCount = musicSequence;

        this.unitBlueprints = new ArrayList();
        this.warnings = new ArrayList();
        this.errors = new ArrayList();
        this.tmpId = nextId;

        nextId++;
    }

    // ==================================================================
    // 7. 显示名与描述
    // ==================================================================

    /**
     * 展示用标题：title → name → dirName 三级兜底。
     */
    /* JADX INFO: renamed from: a */
    public String getDisplayTitle() {
        if (this.title != null) {
            return this.title;
        }
        if (this.name != null) {
            return this.name;
        }
        return this.dirName;
    }

    /** LegacyModManifest 的稳定 id：直接取 uuid（可能为 null，由调用方保证已填充） */
    @NotNull
    @Override
    public String getId() {
        return this.uuid;
    }

    /** LegacyModManifest 的显示名 */
    @NotNull
    @Override
    public String getName() {
        return getDisplayTitle();
    }

    /** 要求的最低游戏版本名，供加载器做版本门槛检查 */
    @NotNull
    @Override
    public String getMinGameVersionName() {
        return this.minVersion;
    }

    /** 截到 25 字符的标题：用于窄列表与错误提示前缀 */
    /* JADX INFO: renamed from: b */
    public String getPaddedTitle() {
        return Utility.truncateToLength(getDisplayTitle(), 25);
    }

    /** 截到 40 字符的标题：用于较宽的说明文本 */
    /* JADX INFO: renamed from: c */
    public String getPaddedTitle40() {
        return Utility.truncateToLength(getDisplayTitle(), 40);
    }

    /** 地图数量（注意构造器里被写成了音乐序号，见 {@link #mapsCount}） */
    /* JADX INFO: renamed from: d */
    public int getMapCount() {
        return this.mapsCount;
    }

    /** LegacyModManifest 的描述：与 UI 里看到的一致，附带内存/存储提示 */
    /* JADX INFO: renamed from: e */
    @NotNull
    @Override
    public String getDescription() {
        return getFullDescription();
    }

    /**
     * 完整描述：正文 + 换行 + 括号里的 RAM/存储诊断。
     *
     * <p>诊断段由三部分拼成：固定 "RAM:x mb"；慢速外部存储标记；Android 上位于托管路径
     * 且未压缩时的"slow external storage"警告。
     */
    /* JADX INFO: renamed from: f */
    public String getFullDescription() {
        String text = VariableScope.nullOrMissingString;
        if (this.description != null) {
            text = text + this.description;
        }

        String storageInfo = "RAM:" + getMemoryUsageString();
        if (this.slowExternalPath != null) {
            storageInfo = storageInfo + " Storage: slow external unpacked";
        }
        if (GameEngine.isAndroidPlatform()
                && this.sourceFolder != null
                && FileHelper.isManagedPath(this.sourceFolder)
                && !this.isArchive) {
            storageInfo = storageInfo + " Warning: slow external storage";
        }

        return text + "\n (" + storageInfo + ")";
    }

    // ==================================================================
    // 8. 路径
    // ==================================================================

    /**
     * 内容根目录。
     * <p>Steam 条目直接用原样路径；其它来源要走抽象路径转换（可能重定向到解包缓存）。
     */
    /* JADX INFO: renamed from: g */
    public String getSourceFolder() {
        if (this.isFromSteam) {
            return this.sourceFolder;
        }
        return FileHelper.convertAbstractPath(this.sourceFolder);
    }

    /** 条目自身路径（压缩包/目录），转换规则同 {@link #getSourceFolder()} */
    @NotNull
    @Override
    /* JADX INFO: renamed from: h */
    public String getPath() {
        if (this.isFromSteam) {
            return this.path;
        }
        return FileHelper.convertAbstractPath(this.path);
    }

    /** 内容根目录的绝对路径（可能触发相对路径解析） */
    /* JADX INFO: renamed from: i */
    public String getAbsolutePath() {
        return new File(getSourceFolder()).getAbsolutePath();
    }

    /** 未经转换的原始根目录：用于诊断输出，避免被抽象路径掩盖 */
    /* JADX INFO: renamed from: j */
    public String getSourceFolderRaw() {
        return this.sourceFolder;
    }

    /** 规范化后的根目录：已解析符号链接/盘符大小写，可能抛 IO 异常 */
    /* JADX INFO: renamed from: k */
    public String getCanonicalPath() throws IOException {
        return new File(getSourceFolder()).getCanonicalPath();
    }

    // ==================================================================
    // 9. 错误与警告
    // ==================================================================

    /**
     * 汇总错误/警告文本，给列表项做副标题。
     *
     * <p>拼接顺序：firstWarning → otherErrors → 最多 3 条 warnings（其余折成
     * "N more warnings..."）→ 未加载提示。
     * <p>原版最后的条件写得很绕（{@code (!disabledOrNotLoaded || text != null) && !hasError && text == null}），
     * 只有"已加载且无任何问题"时才会追加 "Not yet loaded, reload needed"，照旧保留。
     */
    /* JADX INFO: renamed from: l */
    @Override
    public String getErrorsAndWarnings() {
        String text = this.firstWarning;

        if (this.otherErrors != null) {
            if (text == null) {
                text = VariableScope.nullOrMissingString;
            }
            text = text + this.otherErrors;
        }

        // 最多展开 3 条警告（索引 0..2），剩余的数量汇总成一行
        if (text == null && this.warnings.size() > 0) {
            text = VariableScope.nullOrMissingString;
            int hiddenCount = 0;
            int warningIndex = 0;
            for (String warning : this.warnings) {
                if (warningIndex <= 2) {
                    if (text == null) {
                        text = warning;
                    } else {
                        text = text + "\n" + warning;
                    }
                } else {
                    hiddenCount++;
                }
                warningIndex++;
            }
            if (hiddenCount > 0) {
                text = text + "\n" + hiddenCount + " more warnings...";
            }
        }

        if ((!this.disabledOrNotLoaded || text != null) && !this.hasError && text == null) {
            if (text == null) {
                text = VariableScope.nullOrMissingString;
            }
            text = text + "Not yet loaded, reload needed";
        }

        return text;
    }

    /** 是否真正参与游戏：未被玩家禁用，且没有加载错误 */
    /* JADX INFO: renamed from: m */
    public boolean isEnabled() {
        return !this.disabled && this.firstError == null;
    }

    /**
     * 记录一条致命错误并禁用该 mod。
     *
     * <p>只有第一条错误会触发弹窗（alert）并把 firstError 落定；后续错误仅记日志/入列表。
     * 弹窗文本的自动加前缀规则也照原样：只有当消息里不含显示名、或含被截断的标题时才补
     * "Error loading mod '...':"，避免重复报同一标题。
     */
    /* JADX INFO: renamed from: a */
    public void addError(String message) {
        GameEngine.logColored("Adding error for mod: " + getPaddedTitle()
                + (isEnabled() ? VariableScope.nullOrMissingString : "(disabled)")
                + ": " + message);

        if (this.firstError == null) {
            if (!this.disabled) {
                GameEngine gameEngine = GameEngine.getInstance();
                String alertText = message;
                if (alertText != null
                        && (!alertText.contains(getDisplayTitle()) || alertText.contains(getPaddedTitle()))) {
                    alertText = "Error loading mod '" + getPaddedTitle() + "': " + alertText;
                }

                // 同名 mod 往往是最难排查的情况，数量 >1 时在弹窗里点名
                int sameTitleCount = gameEngine.modManager.getModCountByPaddedTitle(getPaddedTitle());
                if (sameTitleCount > 1) {
                    alertText = alertText + " (NOTE: You have " + sameTitleCount
                            + " mods with the same title: '" + getPaddedTitle()
                            + "' this might make debugging tricky)";
                }
                gameEngine.alert(alertText);
            }

            GameEngine.log("Disabling mod due to error: " + getPaddedTitle() + " path:" + getAbsolutePath());
            this.firstError = message;
        }

        this.errors.add(message);
    }

    /** 记录一条警告（完全相同的内容只记一次） */
    /* JADX INFO: renamed from: b */
    public void addWarning(String message) {
        if (this.warnings.contains(message)) {
            return;
        }
        this.warnings.add(message);
    }

    // ==================================================================
    // 10. mod-info.txt 的定位与读取
    // ==================================================================

    /**
     * 在目录树里找 mod-info.txt（最多向下 4 层）。
     *
     * <p>先看当前层（文件名大小写不敏感）；当前层文件数超过 5 个则不再往子目录找，
     * 避免在大目录里做昂贵的递归扫描。
     * <p>返回值固定拼 {@code dir/mod-info.txt}，不使用实际命中的文件名大小写。
     *
     * @param directory 起始目录
     * @param depth     当前递归深度，调用方从 1 开始
     */
    /* JADX INFO: renamed from: a */
    public String findModInfoFile(String directory, int depth) {
        String[] entries;
        String nestedResult;

        if (depth > 4 || (entries = FileHelper.listFiles(directory)) == null) {
            return null;
        }

        // 1) 当前层直接命中
        for (String entry : entries) {
            if (entry.equalsIgnoreCase("mod-info.txt")) {
                return directory + "/mod-info.txt";
            }
        }

        // 2) 当前层太"拥挤"就放弃：多半是游戏目录/资源目录，继续递归没有意义
        if (entries.length > 5) {
            return null;
        }

        // 3) 下一层继续找（只看真实目录，不钻进 zip）
        for (String entry : entries) {
            String childPath = directory + "/" + entry;
            if (FileHelper.isDirectoryNonZip(childPath)
                    && (nestedResult = findModInfoFile(childPath, depth + 1)) != null) {
                return nestedResult;
            }
        }

        return null;
    }

    /**
     * 修正 sourceFolder：有些 mod 在压缩包/目录里多套了一层文件夹，导致根目录下没有 mod-info.txt。
     *
     * <p>只在缓存里没有 mod-info.txt 时尝试；若根目录下恰好只有一个子目录且其中有
     * mod-info.txt，就把 sourceFolder 下移一层。安全模式（level 2）下完全跳过。
     */
    /* JADX INFO: renamed from: n */
    public void fixSourceFolder() throws IOException {
        if (GameEngine.getInstance().isExtraSafeModeLevel2Active()) {
            GameEngine.log("SAFE MODE: skipping setSourceFolder");
            return;
        }

        if (!CacheManager.existsInCache("mods-info", this.sourceFolder + "/mod-info.txt")) {
            String root = this.sourceFolder;
            if (root == null) {
                GameEngine.log("setSourceFolder: sourceFolder==null");
                return;
            }

            String[] children = CacheManager.listDirCached("mods-dir-search", root);
            if (children != null && children.length == 1) {
                String candidateFolder = root + "/" + children[0];
                String candidateInfo = candidateFolder + "/mod-info.txt";
                if (FileHelper.isDirectoryNonZip(candidateFolder) && FileHelper.fileExists(candidateInfo)) {
                    GameEngine.log("Changing mod sourceFolder to:" + candidateFolder);
                    this.sourceFolder = candidateFolder;
                }
            }
        }
    }

    /**
     * 读取并解析根目录下的 mod-info.txt。
     *
     * <p>压缩包走缓存流（openAssetCached），目录走普通文件流。缓存流为 null 时会尝试
     * 递归查找嵌套的 mod-info.txt：
     * <ul>
     *   <li>直接打开根路径居然成功 → 判定为缓存失效，删缓存后用新流；</li>
     *   <li>仍然打不开 → 报错，提示 mod 可能被多解压了一层。</li>
     * </ul>
     * 原版这一分支里重新打开的是 {@code root/mod-info.txt} 而不是嵌套路径，
     * 属于既有逻辑，保留。
     *
     * @return 解析好的 IniFile；无来源/无文件/解析失败都返回 null
     */
    /* JADX INFO: renamed from: o */
    public IniFile getModInfoFile() {
        InputStream inputStream;
        String nestedInfoPath;

        if (this.sourceFolder == null) {
            GameEngine.log("No source yet for mod: " + this.dirName);
            return null;
        }

        String modInfoPath = this.sourceFolder + "/mod-info.txt";
        try {
            // 1) 打开主路径
            if (this.isArchive) {
                inputStream = CacheManager.openAssetCached("mods-info", modInfoPath);
            } else {
                inputStream = FileHelper.openFileByPath(modInfoPath);
            }

            // 2) 主路径失败：看看是不是多套了一层目录
            if (inputStream == null && (nestedInfoPath = findModInfoFile(this.sourceFolder, 1)) != null) {
                AssetInputStream directStream = FileHelper.openFileByPath(modInfoPath);
                if (directStream != null) {
                    GameEngine.logErrorColored("mod-info.txt cache seems to be invalid for: " + modInfoPath);
                    CacheManager.deleteFromCache("mods-info", modInfoPath);
                    inputStream = directStream;
                } else {
                    addError("No mod info at " + FileHelper.getFileName(modInfoPath)
                            + " but found one nested at: " + FileHelper.getFileName(nestedInfoPath)
                            + " (Hint: This mod might have been extracted with an extra folder)");
                }
            }

            if (inputStream == null) {
                GameEngine.log("No mod info for: " + this.dirName + " at " + modInfoPath);
                return null;
            }

            // 3) 解析：格式错误只降级为警告，不阻断加载
            try {
                return new IniFile(inputStream, modInfoPath);
            } catch (IOException e) {
                GameEngine.log("Error loading mod info for: " + this.dirName + " at " + modInfoPath);
                e.printStackTrace();
                addWarning("Error loading mod-info.txt: " + e.getMessage());
                return null;
            }
        } catch (Exception e) {
            GameEngine.log("Error loading mod info for: " + this.dirName + " at " + modInfoPath);
            e.printStackTrace();
            addWarning("Error loading mod-info.txt: " + e.getMessage());
            return null;
        }
    }

    /** 缩略图绝对路径：[mod] thumbnail 为相对路径时拼到根目录下 */
    /* JADX INFO: renamed from: p */
    public String getThumbnail() {
        String thumbnailName = getModInfoValue("thumbnail");
        if (thumbnailName != null) {
            return getAbsolutePath() + "/" + thumbnailName;
        }
        return null;
    }

    /** 当前 mod 的曲目列表（字段名为历史遗留 unitBlueprints，内容已换成 .ogg 路径） */
    /* JADX INFO: renamed from: q */
    public ArrayList<String> getMusicTrackPaths() {
        return this.unitBlueprints;
    }

    /** 读 [mod] 段的单个键；每次调用都会重新打开/解析 mod-info.txt（无缓存，原版如此） */
    /* JADX INFO: renamed from: c */
    public String getModInfoValue(String key) {
        IniFile modInfo = getModInfoFile();
        if (modInfo == null) {
            return null;
        }
        return modInfo.getString("mod", key, (String) null);
    }

    // ==================================================================
    // 11. 数据刷新（mod-info.txt + 音乐目录 + steam.dat）
    // ==================================================================

    /**
     * 重新读取 mod-info.txt、扫描音乐目录，并尝试读取 steam.dat。
     *
     * <p>步骤：
     * <ol>
     *   <li>安全模式下只写一条说明，完全不碰磁盘；</li>
     *   <li>解析 [mod] 的 title/description/minVersion；</li>
     *   <li>解析 [music] 的 sourceFolder/独占播放/加入常规列表；</li>
     *   <li>音乐目录存在且 mod 已启用时，列出其中的 .ogg，替换曲目列表；</li>
     *   <li>标记 dataRefreshed，再读 steam.dat 里的创意工坊 id。</li>
     * </ol>
     * 注意音乐扫描只在 {@code musicFolder != null && isEnabled()} 时进行；
     * 禁用 mod 会保留旧曲目列表。
     */
    /* JADX INFO: renamed from: r */
    public void refreshData() throws IOException {
        if (GameEngine.getInstance().isExtraSafeModeLevel2Active()) {
            GameEngine.log("SAFE MODE: refreshData: Skipping mod read");
            this.description = "<< SAFE MODE ACTIVE: MOD DATA SKIPPED. RESTART IN NORMAL MODE. >>";
            return;
        }

        IniFile modInfo = getModInfoFile();
        if (modInfo != null) {
            // ---- 11.1 [mod] 段 ----
            this.title = modInfo.getString("mod", "title", (String) null);
            this.description = modInfo.getString("mod", "description", (String) null);
            if (this.description != null && this.description.contains("\\n")) {
                // 清单里写的是字面量 "\n"，转换为真实换行
                this.description = this.description.replace("\\n", "\n");
            }

            this.minVersion = modInfo.getString("mod", "minVersion", (String) null);
            if (this.minVersion != null && !this.minVersion.trim().equals(VariableScope.nullOrMissingString)) {
                try {
                    ModManager.checkMinVersion(this.minVersion);
                } catch (ConfigParseException e) {
                    addError(e.getMessage());
                }
            }

            // ---- 11.2 [music] 段 ----
            this.musicFolder = modInfo.getString("music", "sourceFolder", (String) null);
            this.playMusicExclusively = modInfo
                    .getBoolean("music", "whenUsingUnitsFromThisMod_playExclusively", (Boolean) false)
                    .booleanValue();
            this.addToNormalPlaylist = modInfo
                    .getBoolean("music", "addToNormalPlaylist", (Boolean) false)
                    .booleanValue();

            // ---- 11.3 扫描音乐目录 ----
            if (this.musicFolder != null && isEnabled()) {
                GameEngine.log("Loading music for: " + getDisplayTitle());
                String musicDirectory = Utility.joinPath(this.sourceFolder, this.musicFolder);
                String[] files = CacheManager.listDirCached("mods-dir-music", musicDirectory);

                if (files == null) {
                    addWarning("Could not read target music folder: "
                            + FileHelper.convertAbstractPath(musicDirectory));
                } else {
                    ArrayList<String> tracks = new ArrayList();
                    for (String fileName : files) {
                        if (fileName.toLowerCase().endsWith(".ogg")) {
                            String trackPath = Utility.joinPath(musicDirectory, fileName);
                            // 只有新增曲目才打日志，避免每次刷新刷屏
                            if (!this.unitBlueprints.contains(trackPath)) {
                                GameEngine.log("Found music track: " + fileName);
                            }
                            tracks.add(trackPath);
                        }
                    }
                    this.unitBlueprints = tracks;
                    if (this.unitBlueprints.size() == 0) {
                        addWarning("Could not find any .ogg files in music folder: "
                                + FileHelper.convertAbstractPath(musicDirectory));
                    }
                }
            }

            this.dataRefreshed = true;
        }

        // ---- 11.4 steam.dat（创意工坊 id） ----
        String steamDatPath = getSteamDatPath();
        File steamDatFile = new File(steamDatPath);
        if (steamDatFile.exists() && !steamDatFile.isDirectory()) {
            IniFile steamData = null;
            try {
                steamData = new IniFile(steamDatPath);
            } catch (IOException e) {
                e.printStackTrace();
                addWarning("IO error reading: " + FileHelper.convertAbstractPath(steamDatPath));
            }
            if (steamData != null) {
                this.steamId = steamData.getLong("steam", "id", 0L);
            }
        }
    }

    /** steam.dat 的固定位置：内容根目录下的 steam.dat */
    /* JADX INFO: renamed from: w */
    private String getSteamDatPath() {
        return getSourceFolder() + "/steam.dat";
    }

    /**
     * 写入创意工坊 id（覆盖写 steam.dat）并同步内存字段。
     *
     * @return 写盘成功返回 true；目录不可写等 IO 失败返回 false 并弹窗
     */
    /* JADX INFO: renamed from: a */
    public boolean setSteamId(long workshopId) {
        this.steamId = workshopId;
        String steamDatPath = getSteamDatPath();
        try {
            PrintWriter writer = new PrintWriter(steamDatPath);
            writer.println("[steam]");
            writer.println("id: " + workshopId);
            writer.close();
            return true;
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            GameEngine.getInstance().alert("IO error: Failed to save workshop id for mod at: " + steamDatPath);
            return false;
        }
    }

    // ==================================================================
    // 12. 内存统计与日志
    // ==================================================================

    /** "x.xx mb"（按字节 /1000/1000 估算），被禁用/未加载时追加 " - disabled" */
    /* JADX INFO: renamed from: s */
    public String getMemoryUsageString() {
        double megabytes = ((this.totalImageMemory + this.totalSoundMemory) / 1000.0d) / 1000.0d;
        return VariableScope.nullOrMissingString
                + String.format("%.2f", Float.valueOf((float) megabytes))
                + " mb"
                + (this.disabledOrNotLoaded ? " - disabled" : VariableScope.nullOrMissingString);
    }

    /** 往主日志打一行内存占用，格式与启动日志其它行一致 */
    /* JADX INFO: renamed from: t */
    public void logMemoryUsage() {
        GameEngine.log("Mod: '" + getDisplayTitle() + "' - Memory use:" + getMemoryUsageString() + " "
                + (isEnabled() ? VariableScope.nullOrMissingString : " (disabled)"));
    }

    // ==================================================================
    // 13. 删除
    // ==================================================================

    /**
     * 从磁盘删除 mod 条目（整个目录/压缩包）。
     *
     * <p>只允许删除可删来源（见 {@link #canBeDeleted()}）：内置 mod 一律拒绝；
     * 移动端（iOS/Android）上的压缩包 mod 才允许删除。
     *
     * @return 目录/文件确实被删除返回 true
     */
    /* JADX INFO: renamed from: u */
    public boolean delete() {
        GameEngine.log("Trying to delete mod: '" + getDisplayTitle() + "'");
        String modPath = getPath();
        GameEngine.log("sourceFolder: '" + modPath + "'");

        if (!canBeDeleted()) {
            GameEngine.log("Mod: '" + getDisplayTitle() + "' - Cannot be deleted");
            return false;
        }

        File modFile = new File(modPath);
        if (!FileHelper.fileExists(modFile.getAbsolutePath())) {
            GameEngine.log("Mod: '" + getDisplayTitle() + "' - cannot delete: Not a file");
            return false;
        }

        boolean deleted = FileHelper.deleteDirectory(modFile);
        GameEngine.log("Delete result: " + deleted);
        return deleted;
    }

    /**
     * 是否允许玩家删除：内置 mod 永远不行；移动端只允许删压缩包（解包目录由缓存管理，
     * 直接删会留下不一致状态）。
     */
    /* JADX INFO: renamed from: v */
    public boolean canBeDeleted() {
        if (this.isBuiltIn) {
            return false;
        }
        if (GameEngine.isIOSVersion && this.isArchive) {
            return true;
        }
        if (GameEngine.isAndroidPlatform() && this.isArchive) {
            return true;
        }
        return false;
    }

    // ==================================================================
    // 14. 排序
    // ==================================================================

    /**
     * 先按加载顺序 {@link #modIndex} 升序，再按显示名排序。
     * null 视为相等（原版行为，返回 0）。
     */
    @Override // java.lang.Comparable
    /* JADX INFO: renamed from: a, reason: merged with bridge method [inline-methods] */
    public int compareTo(ModInfo other) {
        if (other == null) {
            return 0;
        }

        int thisIndex = this.modIndex;
        int otherIndex = other.modIndex;
        if (thisIndex != otherIndex) {
            return thisIndex - otherIndex;
        }

        String thisTitle = getDisplayTitle();
        String otherTitle = other.getDisplayTitle();
        if (thisTitle == null) {
            thisTitle = VariableScope.nullOrMissingString;
        }
        if (otherTitle == null) {
            otherTitle = VariableScope.nullOrMissingString;
        }
        return thisTitle.compareTo(otherTitle);
    }
}
