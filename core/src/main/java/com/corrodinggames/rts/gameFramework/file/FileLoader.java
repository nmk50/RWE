package com.corrodinggames.rts.gameFramework.file;

import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.mod.ModInfo;
import com.corrodinggames.rts.gameFramework.utility.AssetInputStream;
import com.corrodinggames.rts.gameFramework.utility.CoreFileSystem;
import com.corrodinggames.rts.gameFramework.utility.FileLoaderFactory;
import com.corrodinggames.rts.gameFramework.utility.IFileLoader;
import com.corrodinggames.rts.gameFramework.utility.saf.SafFileLoader;
import io.github.rwx.LegacyAssetBridge;

import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;

/**
 * 全游戏唯一的"路径解析 + 文件读写"入口。
 *
 * <p>游戏里的路径永远是"虚拟路径"，本类负责把它翻译成实际位置，分四步：
 * <ol>
 *   <li>{@link #applyModPath}：把 {@code MOD|<modUuid>/…} 前缀换成该 mod 的实际目录，
 *       把 {@code NEW_PATH|maps2/…} 换成新版地图目录；</li>
 *   <li>{@link #convertAbstractPath}：把 {@code /SD/…}（Android 外部存储）、
 *       {@code /SD/rusted_warfare_maps}（旧地图目录）换成当前平台的真实路径；
 *       非 Android 平台下相对路径统一前面补 {@code assets/}；</li>
 *   <li>{@link FileLoaderFactory}：如果路径落在已挂载的 mod 包/Saf 目录里，
 *       交给对应的 {@link IFileLoader}（读写都走它）；</li>
 *   <li>否则退回普通 {@link File}。</li>
 * </ol>
 *
 * <p>三条"存在性通道"：SAF 加载器 → {@code assets/} 前缀的打包资源（LegacyAssetBridge）
 * → 抽象路径（{@code GameEngine.assetIndex}，非 Android 的索引式资源）→ 真实文件系统。
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.e.c */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/e/c.class */
public class FileLoader {

    // ==================== 一、调试开关与错误 ====================

    /** 日志前缀，所有输出都拼上它方便过滤 */
    /* JADX INFO: renamed from: a */
    public String TAG = "FileLoader: ";

    /** 详细日志（路径改写结果） */
    /* JADX INFO: renamed from: b */
    public boolean debug = false;

    /** 每次存在性检查都打日志（很吵，只在排查资源缺失时开） */
    /* JADX INFO: renamed from: c */
    public boolean trace = false;

    /** 禁用抽象资源通道（安全模式/资源索引损坏时用） */
    /* JADX INFO: renamed from: d */
    public boolean disableAssets = false;

    /** 最近一次错误的描述，读一次即清空 */
    /* JADX INFO: renamed from: e */
    String lastError;

    /** 外部存储根目录缓存（首次访问时算一次） */
    /* JADX INFO: renamed from: f */
    String externalStoragePath;

    /** 取出并清空 lastError（调用方取走后本类不再持有） */
    /* JADX INFO: renamed from: a */
    public String getLastError() {
        String error = this.lastError;
        this.lastError = null;
        return error;
    }

    /* JADX INFO: renamed from: a */
    public void setLastError(String message) {
        this.lastError = message;
    }

    // ==================== 二、路径改写 ====================

    /**
     * 在目录 {@code folder} 里找"主名等于 {@code baseName}"的文件（忽略扩展名）并返回完整路径。
     * 例如 ("mods/foo/sounds", "boom") 会匹配 "boom.ogg" 或 "boom"。
     */
    /* JADX INFO: renamed from: a */
    public String findFileExtension(String folder, String baseName) {
        File[] files = new File(folder).listFiles();
        if (files == null) {
            GameEngine.log(this.TAG + "findFileExtension('" + folder + "','" + baseName + "'): path is not a folder");
            return null;
        }
        for (File file : files) {
            String name = file.getName();
            if (name.contains(".")) {
                name = name.substring(0, name.lastIndexOf(46)); // 46 = '.'
            }
            if (name.equals(baseName)) {
                return folder + "/" + file.getName();
            }
        }
        GameEngine.log(this.TAG + "Could not find file with path: " + folder + " file:" + baseName);
        return null;
    }

    /**
     * 是否为"抽象路径"（相对资源路径，例如 {@code units/tank.shp}）。
     * 非 Android 平台一律不用抽象路径（直接走真实文件/资源包），以 {@code /} 开头的是绝对路径。
     */
    /* JADX INFO: renamed from: b */
    public boolean isAbstractPath(String path) {
        if (GameEngine.isNonAndroidVersion || path.startsWith("/") || path.startsWith("/SD/")) {
            return false;
        }
        return true;
    }

    /**
     * 是否为绝对路径：
     * <ul>
     *   <li>以 {@code /} 或 {@code \} 开头；</li>
     *   <li>非 Android 平台下以 {@code mods} 开头（桌面端 mod 目录相对路径视为绝对）；</li>
     *   <li>iOS 下以 {@code converted-sounds} 开头；</li>
     *   <li>带盘符（第一个 {@code \} 之前的部分以 {@code :} 结尾）。</li>
     * </ul>
     */
    /* JADX INFO: renamed from: c */
    public boolean isAbsolutePath(String path) {
        if (path.startsWith("/") || path.startsWith("\\")) {
            return true;
        }
        if (GameEngine.isNonAndroidVersion) {
            if (path.startsWith("mods")) {
                return true;
            }
            if (GameEngine.isIOSVersion && path.startsWith("converted-sounds")) {
                return true;
            }
        }
        if (path.split("\\\\")[0].endsWith(":")) {
            return true;
        }
        return false;
    }

    /**
     * 处理两种"地名标签"路径：
     * <ul>
     *   <li>{@code MOD|<uuid>/a/b.png}：从路径尾部往前找第一个 {@code MOD|} 段，把它替换成该 mod 的
     *       源目录，中间各段用平台分隔符重新拼起来。找不到 mod 时只打日志、路径保持原样；</li>
     *   <li>{@code NEW_PATH|maps2/…}：旧存档里的地图路径，改成 {@code /SD/rustedWarfare/maps/…}。</li>
     * </ul>
     * 替换后仍残留标签会再打一条警告（说明没匹配上，通常意味着 mod 已被卸载）。
     */
    /* JADX INFO: renamed from: d */
    public String applyModPath(String path) {
        GameEngine gameEngine = GameEngine.getInstance();

        if (path.contains("MOD|")) {
            String[] segments = path.split("/");
            if (segments.length >= 2) {
                String tail = segments[segments.length - 1];
                boolean replaced = false;
                int index = segments.length - 2;
                while (true) {
                    if (index < 0) {
                        break;
                    }
                    String segment = segments[index];
                    if (segment.startsWith("MOD|")) {
                        String modUuid = segment.substring("MOD|".length());
                        ModInfo modInfo = gameEngine.modManager.getModByUuid(modUuid);
                        if (modInfo == null) {
                            GameEngine.log(this.TAG + "Failed to find mod with hash:" + modUuid);
                        } else {
                            tail = Utility.joinPath(modInfo.getSourceFolder(), tail);
                            GameEngine.log(this.TAG + "Path changed to mod path:" + tail);
                            replaced = true;
                            break;
                        }
                    }
                    // 标签之前的段原样接到前面（用平台分隔符，兼容 Windows）
                    tail = segment + File.separator + tail;
                    index--;
                }
                if (replaced) {
                    path = tail;
                }
            }
            if (path.contains("MOD|")) {
                GameEngine.log(this.TAG + "Path still contains prefix: " + path);
            }
        }

        if (path.contains("NEW_PATH|")) {
            String[] segments = path.split("/");
            if (segments.length >= 2) {
                String tail = segments[segments.length - 1];
                boolean replaced = false;
                int index = segments.length - 2;
                while (true) {
                    if (index < 0) {
                        break;
                    }
                    String segment = segments[index];
                    if (segment.startsWith("NEW_PATH|") && segment.substring("NEW_PATH|".length()).equals("maps2")) {
                        tail = "/SD/rustedWarfare/maps" + File.separator + tail;
                        GameEngine.log(this.TAG + "Path changed to maps2 path:" + tail);
                        replaced = true;
                        break;
                    }
                    tail = segment + File.separator + tail;
                    index--;
                }
                if (replaced) {
                    path = tail;
                }
            }
        }
        return path;
    }

    /**
     * 把路径转成"可读的文件名"（日志/错误提示用）：
     * 若路径在某个 zip/mod 包内，交给该加载器生成带包名的调试路径。
     */
    /* JADX INFO: renamed from: e */
    public String getFileName(String path) {
        if (path == null) {
            return "<null>";
        }
        String convertedPath = convertAbstractPath(path);
        IFileLoader zipFileLoader = FileLoaderFactory.getZipFileLoaderForPath(convertedPath);
        if (zipFileLoader != null) {
            return zipFileLoader.convertAbstractPathForDebug(convertedPath);
        }
        return convertedPath;
    }

    /**
     * 虚拟路径 → 平台真实路径（最核心的一步）：
     * <pre>
     *   applyModPath 处理 mod / 旧地图标签
     *   非 Android：
     *     /SD/rusted_warfare_maps → /SD/mods/maps
     *     /SD/rustedWarfare/maps  → /SD/mods/maps
     *     /SD/…                   → &lt;游戏数据目录&gt;/…
     *     绝对路径                → 原样
     *     其余相对路径            → assets/…
     *   Android：
     *     /SD/…                   → &lt;游戏数据目录&gt;/…（去掉 /SD/ 与 rustedWarfare/ 前缀）
     *     其余                    → 原样
     * </pre>
     */
    /* JADX INFO: renamed from: f */
    public String convertAbstractPath(String path) {
        String converted = applyModPath(path);
        if (GameEngine.isNonAndroidVersion) {
            if (converted.startsWith("/SD/rusted_warfare_maps")) {
                converted = "/SD/mods/maps" + converted.substring("/SD/rusted_warfare_maps".length());
                GameEngine.log(this.TAG + "convertAbstractPath: Changing to:" + converted);
            }
            if (converted.startsWith("/SD/rustedWarfare/maps")) {
                converted = "/SD/mods/maps" + converted.substring("/SD/rustedWarfare/maps".length());
                GameEngine.log(this.TAG + "convertAbstractPath2: Changing to:" + converted);
            }
            if (converted.startsWith("/SD/") || converted.startsWith("\\SD\\")) {
                String relative = converted.substring("/SD/".length());
                if (relative.startsWith("rustedWarfare/")) {
                    relative = relative.substring("rustedWarfare/".length());
                }
                return getGameDataPath() + relative;
            }
            if (isAbsolutePath(converted)) {
                return converted;
            }
            return "assets/" + converted;
        }
        if (converted.startsWith("/SD/")) {
            String relative = converted.substring("/SD/".length());
            if (relative.startsWith("rustedWarfare/")) {
                relative = relative.substring("rustedWarfare/".length());
            }
            return getGameDataPath() + relative;
        }
        return converted;
    }

    /** 是否位于 {@code assets/} 打包资源区（统一成 `/` 后再判断） */
    private boolean isAssetPath(String path) {
        String normalized = path.replace('\\', '/');
        return normalized.equals("assets") || normalized.startsWith("assets/");
    }

    /** 去掉 {@code assets/} 前缀（LegacyAssetBridge 的接口不带这个前缀） */
    private String stripAssetPathPrefix(String path) {
        String normalized = path.replace('\\', '/');
        if (normalized.equals("assets")) {
            return VariableScope.nullOrMissingString;
        }
        if (normalized.startsWith("assets/")) {
            return normalized.substring("assets/".length());
        }
        return normalized;
    }

    /** 打包资源里是否存在（文件或作为目录存在任一即可） */
    private boolean assetPathExists(String path) {
        String stripped = stripAssetPathPrefix(path);
        return LegacyAssetBridge.assetExists(stripped) || LegacyAssetBridge.listAssets(stripped).length > 0;
    }

    /** 外部存储根目录（首次调用时向平台查一次并缓存） */
    /* JADX INFO: renamed from: f */
    private String getExternalStoragePath() {
        if (this.externalStoragePath == null) {
            this.externalStoragePath = CoreFileSystem.externalStorageDirectory() + VariableScope.nullOrMissingString;
        }
        return this.externalStoragePath;
    }

    // ==================== 三、存在性与目录列举 ====================

    /**
     * 是否为目录。
     * @param zipFirst true 时优先按 zip/mod 包内路径查找（写盘前的目标路径通常这样判断）
     *
     * <p>打包资源/抽象资源没有真正的目录概念，因此用"存在 + 文件名里没有点"来近似判断。
     */
    /* JADX INFO: renamed from: a */
    public boolean isDirectory(String path, boolean zipFirst) {
        IFileLoader fileLoader;
        String convertedPath = convertAbstractPath(path);
        if (zipFirst) {
            fileLoader = FileLoaderFactory.getZipFileLoaderForPath(convertedPath);
        } else {
            fileLoader = FileLoaderFactory.getFileLoaderForPath(convertedPath);
        }
        if (fileLoader != null) {
            return fileLoader.isDirectory(convertedPath);
        }
        if (isAssetPath(convertedPath)) {
            if (!assetPathExists(convertedPath)) {
                GameEngine.log(this.TAG + "isDirectory: asset file doesn't exist:" + convertedPath);
                return false;
            }
            if (Utility.getFileName(path).contains(".")) {
                return false;
            }
            return true;
        }
        if (isAbstractPath(path)) {
            if (this.disableAssets) {
                return false;
            }
            if (!GameEngine.getInstance().assetIndex.exists(convertedPath)) {
                GameEngine.log(this.TAG + "isDirectory: asset file doesn't exist:" + convertedPath);
                return false;
            }
            if (Utility.getFileName(path).contains(".")) {
                return false;
            }
            return true;
        }
        File file = new File(convertedPath);
        if (!file.exists()) {
            GameEngine.log(this.TAG + "isDirectory: file doesn't exist:" + convertedPath);
            return false;
        }
        return file.isDirectory();
    }

    /**
     * 文件/目录是否存在。同样按"SAF/zip 加载器 → assets → 抽象资源索引 → 真实文件"顺序尝试，
     * trace 打开时每一步都会打印命中通道。
     */
    /* JADX INFO: renamed from: g */
    public boolean fileExists(String path) {
        String convertedPath = convertAbstractPath(path);
        IFileLoader fileLoader = FileLoaderFactory.getFileLoaderForPath(convertedPath);
        if (fileLoader != null) {
            boolean exists = fileLoader.exists(convertedPath);
            if (this.trace) {
                GameEngine.log("fileExists: " + exists + " with reader: " + fileLoader + " convertedDir:" + convertedPath);
            }
            return exists;
        }
        if (isAssetPath(convertedPath)) {
            boolean exists = assetPathExists(convertedPath);
            if (this.trace) {
                GameEngine.log("fileExists: " + exists + " with asset path convertedDir:" + convertedPath);
            }
            return exists;
        }
        if (isAbstractPath(path)) {
            if (this.disableAssets) {
                if (this.trace) {
                    GameEngine.log("fileExists: false with disableAssets");
                    return false;
                }
                return false;
            }
            boolean exists = GameEngine.getInstance().assetIndex.exists(convertedPath);
            if (this.trace) {
                GameEngine.log("fileExists: " + exists + " with abstractPathAsset convertedDir:" + convertedPath);
            }
            return exists;
        }
        File file = new File(convertedPath);
        if (file == null || !file.exists()) {
            if (this.trace) {
                GameEngine.log("fileExists: false with normal file convertedDir:" + convertedPath);
                return false;
            }
            return false;
        }
        return true;
    }

    /**
     * 列举目录内容。{@code tmxOnly} 为真时只保留 {@code .tmx}（地图文件），
     * 结果按字典序排序，便于生成稳定的地图列表。
     *
     * <p>失败时（路径不存在、不是目录、内存不足）会把原因写进 {@link FileHelper#setLastError}。
     */
    public String[] listDir(String path, boolean tmxOnly) {
        String[] list;
        try {
            String convertedPath = convertAbstractPath(path);
            IFileLoader fileLoader = FileLoaderFactory.getFileLoaderForPath(convertedPath);
            if (fileLoader != null) {
                list = fileLoader.listDir(convertedPath);
            } else if (isAssetPath(convertedPath)) {
                list = LegacyAssetBridge.listAssets(stripAssetPathPrefix(convertedPath));
            } else if (isAbstractPath(path)) {
                if (this.disableAssets) {
                    return null;
                }
                list = GameEngine.getInstance().assetIndex.listDir(convertedPath);
            } else {
                File file = new File(convertedPath);
                if (file == null || !file.exists()) {
                    String message = "listDir: path doesn't exist:" + convertedPath;
                    GameEngine.logColored(message);
                    FileHelper.setLastError(message);
                    return null;
                }
                list = file.list();
                if (list == null) {
                    if (file != null && !file.isDirectory()) {
                        FileHelper.setLastError("path is not a directory, .rwmod or .zip");
                        return null;
                    }
                    return null;
                }
            }
            if (list == null) {
                GameEngine.log(this.TAG + "listDir baseList==null:" + path + " (non folder?)");
                return null;
            }
            ArrayList filtered = new ArrayList();
            if (tmxOnly) {
                for (String name : list) {
                    if (name.toLowerCase(Locale.ENGLISH).endsWith(".tmx")) {
                        filtered.add(name);
                    }
                }
            } else {
                for (String name : list) {
                    filtered.add(name);
                }
            }
            Collections.sort(filtered);
            return (String[]) filtered.toArray(new String[0]);
        } catch (OutOfMemoryError e) {
            FileHelper.setLastError(e.getMessage());
            return null;
        }
    }

    /**
     * 大小写不敏感地找文件：逐级把父目录也解析出来，再在父目录列表里做 equalsIgnoreCase。
     * 用于 Android/Linux 上访问用户在 Windows 下写的地图/存档（大小写常对不上）。
     * 找不到返回 null。
     */
    /* JADX INFO: renamed from: h */
    public File createFileCaseInsensitive(String path) {
        if (path.contains("\\")) {
            path = path.replace('\\', '/');
        }
        File file = new File(path);
        if (file.exists()) {
            return file;
        }
        File parentFile = file.getParentFile();
        if (parentFile == null || !parentFile.isDirectory()) {
            parentFile = createFileCaseInsensitive(parentFile.getAbsolutePath());
            if (parentFile == null || !parentFile.isDirectory()) {
                GameEngine.log(this.TAG + "createFileCaseInsensitive: did not find parent for: " + path);
                return null;
            }
        }
        File[] children = parentFile.listFiles();
        if (children == null) {
            GameEngine.log(this.TAG + "createFileCaseInsensitive: Failed to list files for: " + path + " in " + parentFile);
            return null;
        }
        for (File child : children) {
            if (child.getName().equalsIgnoreCase(file.getName())) {
                return child;
            }
        }
        return null;
    }

    // ==================== 四、打开输入/输出流 ====================

    /** 打开打包资源（{@code assets/} 里的文件）；失败打日志并返回 null */
    /* JADX INFO: renamed from: i */
    public AssetInputStream openAsset(String path) {
        if (path.startsWith("assets/") || path.startsWith("assets\\")) {
            path = path.substring("assets/".length());
        }
        String assetName = path;
        String loggedPath = "assets/" + path;
        try {
            return LegacyAssetBridge.openAsset(assetName);
        } catch (Exception e) {
            GameEngine.log(this.TAG + "Could not find asset:" + loggedPath);
            return null;
        }
    }

    /**
     * 打开输入流（mod 包内 / 外部存储 / 打包资源 三种来源）：
     * <ol>
     *   <li>路径能被 mod 加载器接管且不以 {@code .rwmod} 结尾 → 交给它；</li>
     *   <li>{@code /SD/…} → 数据目录下的真实文件，大小写不敏感查找；</li>
     *   <li>绝对路径 → 同上；</li>
     *   <li>其余 → 当作打包资源。</li>
     * </ol>
     * 返回的 {@link AssetInputStream} 带绝对路径，加载器报错时能指出具体文件。
     */
    /* JADX INFO: renamed from: j */
    public AssetInputStream openAssetSteam(String path) {
        AssetInputStream result;
        String convertedPath = convertAbstractPath(path);
        IFileLoader fileLoader = FileLoaderFactory.getFileLoaderForPath(convertedPath);
        if (fileLoader != null && !convertedPath.endsWith(".rwmod")) {
            return fileLoader.openAssetInputStream(convertedPath, true);
        }
        if (path.startsWith("/SD/") || path.startsWith("\\SD\\")) {
            String relative = path.substring("/SD/".length());
            String withoutPrefix = relative;
            if (withoutPrefix.startsWith("rustedWarfare/")) {
                withoutPrefix = withoutPrefix.substring("rustedWarfare/".length());
            }
            String realPath = getGameDataPath() + withoutPrefix;
            if (this.debug) {
                GameEngine.log(this.TAG + "openAssetSteam converted:" + relative + " to: " + realPath);
            }
            try {
                File file = createFileCaseInsensitive(realPath);
                if (file == null) {
                    return null;
                }
                result = new AssetInputStream(new FileInputStream(file), file.getAbsolutePath());
            } catch (FileNotFoundException e) {
                return null;
            }
        } else if (isAbsolutePath(path)) {
            try {
                File file = createFileCaseInsensitive(path);
                if (file == null) {
                    return null;
                }
                result = new AssetInputStream(new FileInputStream(file), file.getAbsolutePath());
            } catch (FileNotFoundException e2) {
                return null;
            }
        } else {
            result = openAsset(path);
        }
        return result;
    }

    /** 打开输出流（mod 包内优先，否则普通文件）；{@code append} 决定追加还是覆盖 */
    /* JADX INFO: renamed from: c */
    public OutputStream openOutputStream(String path, boolean append) throws FileNotFoundException {
        String convertedPath = convertAbstractPath(path);
        IFileLoader fileLoader = FileLoaderFactory.getFileLoaderForPath(convertedPath);
        if (fileLoader != null && !convertedPath.endsWith(".rwmod")) {
            return fileLoader.openOutputStream(convertedPath, append);
        }
        return new FileOutputStream(convertedPath, append);
    }

    /** 创建目录（含多级）；已存在不算失败，只有真正建不出来才报错 */
    /* JADX INFO: renamed from: k */
    public boolean createDirectory(String path) {
        String convertedPath = convertAbstractPath(path);
        IFileLoader fileLoader = FileLoaderFactory.getFileLoaderForPath(convertedPath);
        if (fileLoader != null && !convertedPath.endsWith(".rwmod")) {
            boolean created = fileLoader.createDirectory(convertedPath);
            if (!created) {
                GameEngine.log("Failed to create directory: " + convertedPath + " using reader:" + fileLoader);
            }
            return created;
        }
        boolean created = new File(convertedPath).mkdirs();
        if (!created) {
            GameEngine.log("Failed to create directory: " + convertedPath);
        }
        return created;
    }

    // ==================== 五、游戏数据目录 / 缓存目录 ====================

    /** 游戏数据根目录：非 Android 返回空串（相对当前工作目录），Android 返回外部存储下的 rustedWarfare/ */
    public String getGameDataPath() {
        if (GameEngine.isNonAndroidVersion) {
            return VariableScope.nullOrMissingString;
        }
        return getExternalStoragePath() + "/rustedWarfare/";
    }

    /** 缓存目录：Android 用平台 cacheDir，其余用数据目录下的 cache/ */
    /* JADX INFO: renamed from: c */
    public String getCachePath() {
        if (GameEngine.isAndroidPlatform()) {
            String absolutePath = LegacyAssetBridge.cacheDir().getAbsolutePath();
            if (!absolutePath.endsWith("/")) {
                absolutePath = absolutePath + "/";
            }
            return absolutePath;
        }
        String gameDataPath = getGameDataPath();
        if (gameDataPath.equals(VariableScope.nullOrMissingString)) {
            return "cache/";
        }
        return gameDataPath + "/cache/";
    }

    // ==================== 六、元信息、删除、重命名 ====================

    /** 最后修改时间（加载器优先，否则真实文件） */
    /* JADX INFO: renamed from: l */
    public long getLastModified(String path) {
        String convertedPath = convertAbstractPath(path);
        IFileLoader fileLoader = FileLoaderFactory.getFileLoaderForPath(convertedPath);
        if (fileLoader != null) {
            return fileLoader.getLastModified(convertedPath);
        }
        File file = new File(convertedPath);
        if (!file.exists()) {
            // 原版空块：不存在时仍然返回 lastModified()（通常为 0）
        }
        return file.lastModified();
    }

    /** 文件长度（加载器优先，否则真实文件；不存在时 File.length() 为 0） */
    public long getFileLength(String path) {
        String convertedPath = convertAbstractPath(path);
        IFileLoader fileLoader = FileLoaderFactory.getFileLoaderForPath(convertedPath);
        if (fileLoader != null) {
            return fileLoader.getSize(convertedPath, true);
        }
        return new File(convertedPath).length();
    }

    /** 原版占位：Android 上曾用于触发媒体扫描，当前空实现 */
    /* JADX INFO: renamed from: a */
    public void scanFile(File file) {
        if (GameEngine.isAndroidPlatform()) {
            // 空实现（历史遗留）
        }
    }

    /**
     * 拼出"可写文件"的路径（数据目录 + 子目录 + 文件名）。
     * {@code ensureParent} 为真时创建缺失的父目录 —— 保存地图/存档前都会调这个。
     */
    /* JADX INFO: renamed from: a */
    public File getRWFile(String fileName, String subDirectory, boolean ensureParent) {
        File file = new File(getGameDataPath() + subDirectory + fileName);
        if (ensureParent) {
            File parentFile = file.getParentFile();
            if (!FileHelper.fileExists(parentFile.getAbsolutePath())) {
                GameEngine.log("Making missing parent dir: " + parentFile.getAbsolutePath());
                if (!FileHelper.createDirectory(parentFile.getAbsolutePath())) {
                    GameEngine.logColored("getRWFile: Could not create parent directory");
                }
            }
            if (GameEngine.isAndroidPlatform()) {
                // 空实现（原版在 Android 上还会走 SAF 授权流程）
            }
        }
        return file;
    }

    /** 存储类型名（设置界面展示用；本类是"外部存储"实现） */
    public String getStorageTypeName() {
        return "external";
    }

    /** 某路径的存储类型（基类实现对所有路径都返回同一个名字，子类可覆写） */
    /* JADX INFO: renamed from: m */
    public String getStorageTypeForPath(String path) {
        return getStorageTypeName();
    }

    /** 本加载器支持 zip/mod 包内的路径 */
    public boolean isZip() {
        return true;
    }

    // ==================== 七、路径标签清理 ====================

    /**
     * 去掉路径里的 {@code [INTERNAL-PATH]/} 或 {@code [EXTERNAL-PATH]/} 标签（只去掉第一次出现的）。
     * 若清理后仍残留两个标签中的任意一个，说明存档路径被重复标记，打日志提醒。
     */
    /* JADX INFO: renamed from: n */
    public String fixPath(String path) {
        if (path == null) {
            return null;
        }
        int internalIndex = path.indexOf("[INTERNAL-PATH]/");
        if (internalIndex != -1) {
            String cleaned = path.substring(0, internalIndex) + path.substring(internalIndex + "[INTERNAL-PATH]/".length());
            if (cleaned.contains("[INTERNAL-PATH]/") || cleaned.contains("[EXTERNAL-PATH]/")) {
                GameEngine.log("fixPath: double tag for: " + path);
            }
            return cleaned;
        }
        int externalIndex = path.indexOf("[EXTERNAL-PATH]/");
        if (externalIndex != -1) {
            String cleaned = path.substring(0, externalIndex) + path.substring(externalIndex + "[EXTERNAL-PATH]/".length());
            if (cleaned.contains("[INTERNAL-PATH]/") || cleaned.contains("[EXTERNAL-PATH]/")) {
                GameEngine.log("fixPath: double tag for: " + path);
            }
            return cleaned;
        }
        return path;
    }

    /** 路径映射钩子（基类原样返回，SAF 实现会覆写成 content:// 形式） */
    public String mapPath(String path) {
        return path;
    }

    /** 删除文件：在 mod/zip 包内交给对应加载器，否则直接删 */
    /* JADX INFO: renamed from: b */
    public boolean deleteFile(File file) {
        GameEngine.log("deleteFile: " + file.getAbsolutePath());
        IFileLoader zipFileLoader = FileLoaderFactory.getZipFileLoaderForPath(file.getAbsolutePath());
        if (zipFileLoader != null) {
            GameEngine.log("Mapped delete");
            return zipFileLoader.delete(file.getAbsolutePath());
        }
        GameEngine.log("Native delete");
        return file.delete();
    }

    /**
     * 重命名（mod/zip 包内交给加载器）。
     * 无论成功与否都会 {@link FileLoaderFactory#closeModFile} 关掉目标路径缓存的包句柄，
     * 否则 Windows 上会因文件被占用而失败。
     */
    /* JADX INFO: renamed from: a */
    public boolean renameFile(File from, File to) {
        GameEngine.log("renameFile: " + from.getAbsolutePath() + " to:" + to.getAbsolutePath());
        IFileLoader zipFileLoader = FileLoaderFactory.getZipFileLoaderForPath(from.getAbsolutePath());
        if (zipFileLoader != null) {
            try {
                boolean renamed = zipFileLoader.rename(from.getAbsolutePath(), to.getAbsolutePath());
                FileLoaderFactory.closeModFile(to.getAbsolutePath());
                return renamed;
            } catch (Exception e) {
                e.printStackTrace();
                return false;
            }
        }
        boolean renamed = from.renameTo(to);
        FileLoaderFactory.closeModFile(to.getAbsolutePath());
        return renamed;
    }

    /** 该路径是否由 SAF（Android 存储访问框架）加载器接管 */
    /* JADX INFO: renamed from: p */
    public boolean isSaf(String path) {
        IFileLoader zipFileLoader = FileLoaderFactory.getZipFileLoaderForPath(convertAbstractPath(path));
        if (zipFileLoader != null && (zipFileLoader instanceof SafFileLoader)) {
            return true;
        }
        return false;
    }
}
