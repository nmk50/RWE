package com.corrodinggames.rts.gameFramework.utility;

import com.corrodinggames.rts.game.units.custom.*;
import com.corrodinggames.rts.game.units.custom.condition.resources.Resource;
import com.corrodinggames.rts.game.units.custom.logicBooleans.BooleanParseException;
import com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean;
import com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBooleanLoader;
import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.local.Locale;
import io.github.rwx.geometry.PointF;
import io.github.rwx.geometry.Rect;
import io.github.rwx.render.canvas.ArgbColor;

import java.io.*;
import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * INI 配置读写器：自定义单位/地图/模组配置的统一入口。
 * <p>
 * 文件格式（在原版基础上有两点扩展）：
 * <ul>
 *   <li>以 {@code #} 开头的整行是注释；</li>
 *   <li>值可以用 {@code """} 包成多行字符串，跨行内容按原样拼接（首尾引号行会被丢弃）；</li>
 *   <li>键值分隔符可以是 {@code =} 或 {@code :}。</li>
 * </ul>
 * 读取有两个层次：
 * <ul>
 *   <li><b>宽松读取</b>（{@code getString}/{@code getInt}/{@code getFloat} 等）——
 *       缺失时返回调用方给的默认值，键值被设为 {@code IGNORE} 也视为缺失；</li>
 *   <li><b>严格读取</b>（{@code *Strict}）—— 缺失直接抛异常，用于必填项。</li>
 * </ul>
 * 所有宽松读取都会记录"已使用键"，配合 {@link #checkForUnusedKeys()} 在加载结束时
 * 报告拼错的键名——这是自定义单位调试的主要手段。
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.utility.ab */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/utility/ab.class */
public class IniFile {

    /** 不可见控制字符（隐藏的 unicode 造成解析失败时报警）。 */
    /* JADX INFO: renamed from: g */
    private static final Pattern controlCharPattern = Pattern.compile("\\p{C}");

    /** 段名：{@code [name]}。 */
    /* JADX INFO: renamed from: h */
    private static final Pattern sectionPattern = Pattern.compile("\\s*\\[([^]]*)\\]\\s*");

    /** 键值行：{@code key = value} 或 {@code key : value}。 */
    /* JADX INFO: renamed from: i */
    private static final Pattern keyValuePattern = Pattern.compile("\\s*([^=:]*)(?:=|:)(.*)");

    /** 文件名（用于错误信息）。 */
    /* JADX INFO: renamed from: a */
    String fileName;

    /** 只读模式：禁止任何写入/合并。 */
    /* JADX INFO: renamed from: k */
    private boolean strict;

    /** 文件路径（写回时使用）。 */
    /* JADX INFO: renamed from: f */
    public String path;

    /** 全部数据：段 → 键 → 原始值；保持文件中的出现顺序。 */
    /* JADX INFO: renamed from: j */
    private LinkedHashMap<String, LinkedHashMap<String, String>> sections = new LinkedHashMap();

    /** 是否记录"已使用键"（严格模式下关闭）。 */
    /* JADX INFO: renamed from: b */
    boolean trackReads = true;

    /** 已使用键集合，元素格式为 {@code section:key}。 */
    /* JADX INFO: renamed from: c */
    LinkedHashSet usedKeys = new LinkedHashSet();

    /** 重复键记录（后出现的值覆盖先出现的值）。 */
    /* JADX INFO: renamed from: d */
    public ArrayList<ConfigKeyValue> duplicateKeys = new ArrayList();

    /** 解析错误（非致命行）。 */
    /* JADX INFO: renamed from: e */
    public ArrayList errors = new ArrayList();

    // ------------------------------------------------------------------
    // 一、模式与读取追踪
    // ------------------------------------------------------------------

    /** 进入严格模式：拒绝写入，同时停止使用键追踪。 */
    /* JADX INFO: renamed from: a */
    public void enableStrict() {
        this.strict = true;
        this.trackReads = false;
    }

    /** 记录一个键被读取（来源未知）。 */
    /* JADX INFO: renamed from: a */
    public void trackRead(String section, String key) {
        trackReadWithSource(section, key, "Unknown");
    }

    /**
     * 记录一个键被读取。
     *
     * @param source 读取来源类型（string/int/float/time 等），目前仅用于可读性
     */
    /* JADX INFO: renamed from: a */
    public void trackReadWithSource(String section, String key, String source) {
        if (this.trackReads) {
            this.usedKeys.add(section + ":" + key);
        }
    }

    /**
     * 检查是否有未被读取的键，发现就抛异常。
     * <p>
     * 跳过 {@code template_} 开头的段以及 {@code @define}/{@code @global} 这类伪键；
     * 值为 {@code IGNORE} 的键不算错误（约定用于显式禁用）。
     * 若整段都没有任何键被读取，错误信息会改为"段名是否写错"。
     */
    /* JADX INFO: renamed from: b */
    public void checkForUnusedKeys() {
        if (!this.trackReads) {
            throw new RuntimeException("Not tracking reads");
        }

        for (String sectionName : this.sections.keySet()) {
            if (sectionName != null && sectionName.startsWith("template_")) {
                continue;
            }

            boolean anyKeyUsed = false;
            String firstProblem = null;
            Map<String, String> entries = this.sections.get(sectionName);

            for (String key : entries.keySet()) {
                if (key == null || key.startsWith("@define ") || key.startsWith("@global ")) {
                    continue;
                }
                if (this.usedKeys.contains(sectionName + ":" + key)) {
                    anyKeyUsed = true;
                    continue;
                }
                if ("IGNORE".equals(entries.get(key)) || firstProblem != null) {
                    continue;
                }
                if (key.trim().equals(VariableScope.nullOrMissingString)) {
                    firstProblem = this.fileName + " Found line in [" + sectionName + "] with no key name.";
                } else {
                    firstProblem = this.fileName + ": The key '[" + sectionName + "]" + key
                            + "' was not used. (hint: make sure it's valid and in the right section)";
                }
            }

            if (firstProblem == null) {
                continue;
            }
            if (anyKeyUsed || this.sections.size() == 1) {
                throw new RuntimeException(firstProblem);
            }
            throw new RuntimeException(this.fileName + ": No keys in section: [" + sectionName
                    + "] were used (is this section named correctly?)");
        }
    }

    /**
     * 内容指纹（MD5 前 32 位），用于判断两份配置是否等价。
     * 计算顺序依赖段的插入顺序，因此同样内容不同书写顺序会得到不同结果。
     */
    /* JADX INFO: renamed from: c */
    public int getHash() {
        try {
            MessageDigest digest = MessageDigest.getInstance("MD5");
            for (String sectionName : this.sections.keySet()) {
                Map<String, String> entries = this.sections.get(sectionName);
                for (String key : entries.keySet()) {
                    digest.update((sectionName + ":" + key + ":" + entries.get(key)).getBytes("UTF-8"));
                }
            }
            return new BigInteger(1, digest.digest()).intValue();
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        } catch (NoSuchAlgorithmException e2) {
            throw new RuntimeException(e2);
        }
    }

    // ------------------------------------------------------------------
    // 二、构造与加载
    // ------------------------------------------------------------------

    public IniFile(String filePath) throws IOException {
        this.fileName = "ini";
        this.fileName = filePath;
        this.path = filePath;
        loadFile(filePath);
    }

    public IniFile(InputStream inputStream, String name) throws IOException {
        this.fileName = "ini";
        this.fileName = name;
        loadStream(inputStream);
    }

    /** 从磁盘按平台默认编码读取（历史行为，保持使用 FileReader）。 */
    /* JADX INFO: renamed from: a */
    public void loadFile(String filePath) throws IOException {
        parse(new BufferedReader(new FileReader(filePath)));
    }

    /** 从流按 UTF-8 读取（模组包、压缩包内文件走这里）。 */
    /* JADX INFO: renamed from: a */
    public void loadStream(InputStream inputStream) throws IOException {
        parse(new BufferedReader(new InputStreamReader(inputStream, "UTF-8")));
    }

    /**
     * 逐行解析。
     * <p>
     * 多行字符串状态机：{@code """} 在行内可以出现任意次，奇数次出现表示进入多行模式，
     * 偶数次表示闭合。跨行内容与引号之间的内容原样拼接进缓冲区：
     * <ul>
     *   <li>整行只有开引号（行首就是 {@code """}）时，这一行不产生任何内容；</li>
     *   <li>闭合后把缓冲区当作"当前行"继续做键值解析，且此时值不做 trim；</li>
     *   <li>文件结束时仍处于多行模式 → 报缺少闭合引号。</li>
     * </ul>
     * 段声明、注释、键值三种行型在这里分流，无法识别的行记入 {@link #errors}。
     */
    /* JADX INFO: renamed from: a */
    public void parse(BufferedReader reader) throws IOException {
        try {
            int lineNumber = 0;
            String currentSection = null;
            boolean inMultiline = false;
            String multilineBuffer = "";
            boolean multilineStartedHere = false;
            String line;

            lines:
            while ((line = reader.readLine()) != null) {
                lineNumber++;

                // 去掉 UTF-8 BOM
                if (line.startsWith("\ufeff")) {
                    line = line.substring(1);
                }

                String trimmedLine = line.trim();
                boolean assembledFromMultiline = false;

                // ---- 阶段 1：多行字符串拼接 ----
                if (inMultiline || !trimmedLine.startsWith("#")) {
                    if (Utility.containsSubstring(line, "\"\"\"")) {
                        int searchFrom = 0;
                        if (!inMultiline && line.trim().startsWith("\"\"\"")) {
                            multilineStartedHere = true;
                        }

                        while (true) {
                            int quoteIndex = line.indexOf("\"\"\"", searchFrom);
                            if (quoteIndex == -1) {
                                multilineBuffer = multilineBuffer + line.substring(searchFrom, line.length());
                                // 本行没有闭合引号：继续累积
                                if (inMultiline) {
                                    continue lines;
                                }
                                // 只有开引号的一行：丢弃
                                if (multilineStartedHere) {
                                    multilineBuffer = "";
                                    multilineStartedHere = false;
                                    continue lines;
                                }
                                // 正常闭合：缓冲区成为本行内容
                                line = multilineBuffer;
                                multilineBuffer = "";
                                multilineStartedHere = false;
                                assembledFromMultiline = true;
                                break;
                            }
                            multilineBuffer = multilineBuffer + line.substring(searchFrom, quoteIndex);
                            searchFrom = quoteIndex + 3;
                            inMultiline = !inMultiline;
                        }
                    } else if (inMultiline) {
                        multilineBuffer = multilineBuffer + line;
                        continue;
                    }

                    // ---- 阶段 2：行型分流 ----
                    if (trimmedLine.length() != 0) {
                        // 段声明
                        if (Utility.containsSubstring(line, "[")) {
                            Matcher sectionMatcher = sectionPattern.matcher(line);
                            if (sectionMatcher.matches()) {
                                currentSection = sectionMatcher.group(1).trim();
                                continue;
                            }
                        }

                        // comment_ 段内的内容是自由文本，不按键值解析
                        if (currentSection == null || !currentSection.startsWith("comment_")) {
                            Matcher keyValueMatcher = keyValuePattern.matcher(line);
                            if (keyValueMatcher.matches()) {
                                if (currentSection == null) {
                                    GameEngine.logColored("IniFile: " + this.fileName + "  line " + lineNumber
                                            + " is not in a [section]:'" + line + "'");
                                    this.errors.add("Line " + lineNumber + " is not in a [section]: '" + line + "'");
                                } else {
                                    String key = keyValueMatcher.group(1).trim();
                                    String value = keyValueMatcher.group(2);
                                    // 多行字符串的值可能带换行/空格，不能 trim
                                    if (!assembledFromMultiline) {
                                        value = value.trim();
                                    }

                                    if (key.equals("")) {
                                        throw new IOException(this.fileName + ": Unexpected format on line " + lineNumber
                                                + ": Key cannot be empty for line '" + line + "'");
                                    }

                                    LinkedHashMap<String, String> entries = this.sections.get(currentSection);
                                    if (entries == null) {
                                        entries = new LinkedHashMap();
                                        this.sections.put(currentSection, entries);
                                    }
                                    if (entries.get(key) != null) {
                                        this.duplicateKeys.add(new ConfigKeyValue(currentSection, key));
                                    }
                                    entries.put(key, value);
                                }
                            } else if (controlCharPattern.matcher(line).find()) {
                                // 含不可见控制字符：单字符行容忍，其余报错（通常是复制粘贴带入的隐藏字符）
                                if (line.length() != 1) {
                                    String printableLine = line.replaceAll("\\p{C}", "?");
                                    throw new IOException(this.fileName + ": Unexpected format on line:" + lineNumber
                                            + ": '" + printableLine + "' in ini file (hint: This line might have hidden unicode)");
                                }
                            } else {
                                GameEngine.logColored(this.fileName + ": Unexpected format on line:" + lineNumber
                                        + ": '" + line + "' in ini file");
                                this.errors.add(line);
                            }
                        }
                    }
                }
            }

            if (inMultiline) {
                throw new IOException(this.fileName
                        + ": End of file while in multi-line string (hint: You are likely missing a closing \"\"\")");
            }
        } finally {
            reader.close();
        }
    }

    // ------------------------------------------------------------------
    // 三、底层取值
    // ------------------------------------------------------------------

    /** 取值并记录使用；{@code optional} 为 true 时缺失返回 null 而不是抛异常。 */
    /* JADX INFO: renamed from: a */
    private String getValueInternal(String section, String key, boolean optional, String source) {
        String value = getValueOrThrow(section, key, optional);
        if (value != null) {
            trackReadWithSource(section, key, source);
        }
        return value;
    }

    /** 不做任何校验与追踪的原始取值。 */
    /* JADX INFO: renamed from: b */
    public String getValue(String section, String key) {
        Map entries = this.sections.get(section);
        if (entries == null) {
            return null;
        }
        return (String) entries.get(key);
    }

    /**
     * 取原始值。
     *
     * @param optional true 时缺失返回 null；false 时缺失或为 IGNORE 直接抛异常
     */
    /* JADX INFO: renamed from: a */
    private String getValueOrThrow(String section, String key, boolean optional) {
        Map entries = this.sections.get(section);
        if (entries == null) {
            if (!optional) {
                throw new RuntimeException("Could not find section: [" + section + "] in configuration file");
            }
            return null;
        }
        String value = (String) entries.get(key);
        if (value == null) {
            if (!optional) {
                throw new RuntimeException("Could not find: " + key + " in configuration file under [" + section + "]");
            }
            return null;
        }
        if (value.equals("IGNORE")) {
            if (!optional) {
                throw new RuntimeException("Key: " + key + " under [" + section
                        + "], is set to IGNORE but is required and has no default");
            }
            return null;
        }
        return value;
    }

    /** 两个互斥键取其一；同时出现则报错。 */
    /* JADX INFO: renamed from: a */
    public String getValueFromTwoKeys(String section, String firstKey, String secondKey, String defaultValue) {
        String firstValue = getString(section, firstKey, null);
        String secondValue = getString(section, secondKey, null);
        if (firstValue == null || secondValue == null) {
            return firstValue != null ? firstValue : secondValue != null ? secondValue : defaultValue;
        }
        throw new RuntimeException("[" + section + "]Cannot set " + firstKey + " and " + secondKey + " at the same time");
    }

    /** 两个互斥键取布尔值。 */
    /* JADX INFO: renamed from: a */
    public Boolean getBooleanFromTwoKeys(String section, String firstKey, String secondKey, Boolean defaultValue) {
        String value = getValueFromTwoKeys(section, firstKey, secondKey, null);
        if (value == null) {
            return defaultValue;
        }
        if (value.equalsIgnoreCase("true") || value.equalsIgnoreCase("1")) {
            return true;
        }
        if (value.equalsIgnoreCase("false") || value.equalsIgnoreCase("0")) {
            return false;
        }
        throw new RuntimeException(firstKey + ": unexpected boolean value:'" + value + "' in section:" + section);
    }

    /** 布尔值：接受 true/false/1/0（忽略大小写）。 */
    /* JADX INFO: renamed from: a */
    public Boolean getBoolean(String section, String key, Boolean defaultValue) {
        String value = getString(section, key, null);
        if (value == null) {
            return defaultValue;
        }
        if (value.equalsIgnoreCase("true") || value.equalsIgnoreCase("1")) {
            return true;
        }
        if (value.equalsIgnoreCase("false") || value.equalsIgnoreCase("0")) {
            return false;
        }
        throw new RuntimeException(key + ": unexpected boolean value:'" + value + "' in section:" + section);
    }

    /** 统一的"必有值"异常。 */
    /* JADX INFO: renamed from: c */
    public void throwFailedToFind(String section, String key) {
        throw new RuntimeException("Could not find " + key + " in configuration file in section:" + section);
    }

    /** 必填布尔值。 */
    /* JADX INFO: renamed from: d */
    public boolean getBooleanStrict(String section, String key) {
        Boolean value = getBoolean(section, key, null);
        if (value == null) {
            throwFailedToFind(section, key);
        }
        return value.booleanValue();
    }

    /** 必填字符串（与原值等价，但不允许 {@code %{}} 动态引用）。 */
    /* JADX INFO: renamed from: e */
    public String getValueStrict(String section, String key) {
        String value = getString(section, key, null);
        if (value == null) {
            throwFailedToFind(section, key);
        }
        return value;
    }

    /**
     * 字符串读取：拒绝 {@code %{...}} 动态段（自定义单位不支持运行时插值），
     * 缺失时返回 defaultValue。
     */
    /* JADX INFO: renamed from: b */
    public String getString(String section, String key, String defaultValue) {
        String value = getValueInternal(section, key, true, "string");
        if (value == null) {
            return defaultValue;
        }
        if (value.contains("%{") && value.contains("}")) {
            throw new RuntimeException("[" + section + "]" + key + ": Doesn't support dynamic %{} sections");
        }
        return value;
    }

    /** 字符串读取（不对 {@code %{}} 做校验，供模板/多行文本使用）。 */
    /* JADX INFO: renamed from: c */
    public String getStringRaw(String section, String key, String defaultValue) {
        String value = getValueInternal(section, key, true, "string");
        if (value == null) {
            return defaultValue;
        }
        return value;
    }

    /** 必填的原始字符串。 */
    /* JADX INFO: renamed from: f */
    public String getStringRawStrict(String section, String key) {
        String value = getStringRaw(section, key, null);
        if (value == null) {
            throwFailedToFind(section, key);
        }
        return value;
    }

    /** 把配置里写的 {@code \n} 转成真正的换行。 */
    /* JADX INFO: renamed from: b */
    public static String unescape(String text) {
        if (text == null) {
            return null;
        }
        return Utility.replaceSubstring(text, "\\n", "\n");
    }

    // ------------------------------------------------------------------
    // 四、自定义单位专用类型
    // ------------------------------------------------------------------

    /** 读取一个（可本地化的）单位引用。 */
    /* JADX INFO: renamed from: a */
    public LocalizedText getUnitReference(CustomUnitConfig config, String section, String key, String defaultValue) throws ConfigParseException {
        LocaleString localeString = getLocaleString(section, key, defaultValue, true);
        if (localeString == null) {
            return null;
        }
        try {
            return new LocalizedText(config, localeString);
        } catch (RuntimeException e) {
            e.printStackTrace();
            throw new ConfigParseException("[" + section + "]" + key + ": " + e.getMessage());
        }
    }

    /**
     * 读取可本地化文本。
     * <p>
     * 命名约定：{@code key} 是默认文本，{@code key_<locale>} 是各语言覆盖项；
     * 以 {@code i:} 开头的值表示"这是翻译键"，直接走 {@link Locale} 查找。
     *
     * @param raw true 时跳过 {@code %{}} 校验
     */
    /* JADX INFO: renamed from: a */
    public LocaleString getLocaleString(String section, String key, String defaultValue, boolean raw) {
        String rawValue;
        if (raw) {
            rawValue = getStringRaw(section, key, null);
        } else {
            rawValue = getString(section, key, null);
        }
        if (rawValue == null) {
            if (defaultValue == null) {
                return null;
            }
            rawValue = defaultValue;
        }

        String text = unescape(rawValue);
        LocaleString localeString = new LocaleString();

        // 直接引用语言文件
        if (text != null && text.startsWith("i:")) {
            localeString.text = text.substring("i:".length());
            localeString.text = localeString.text.trim();
            Locale.get(localeString.text, new Object[0]);
            return localeString;
        }

        // 组装默认语言 + 各 locale 覆盖项
        ArrayList<LanguagePart> parts = new ArrayList();
        LanguagePart defaultPart = new LanguagePart();
        defaultPart.locale = null;
        defaultPart.text = text;
        parts.add(defaultPart);

        String localePrefix = key + "_";
        for (String localeKey : getKeysStartingWith(section, localePrefix)) {
            String localeName = localeKey.substring(localePrefix.length()).toLowerCase(java.util.Locale.ROOT);
            String localeValue = raw ? getStringRawStrict(section, localeKey) : getValueStrict(section, localeKey);

            LanguagePart part = new LanguagePart();
            part.locale = localeName;
            part.text = unescape(localeValue);
            parts.add(part);
        }

        localeString.localizedItems = parts.toArray(new LanguagePart[0]);
        localeString.resolveText();
        return localeString;
    }

    /** 必填的逻辑布尔表达式。 */
    /* JADX INFO: renamed from: a */
    public LogicBoolean getLogicBoolean(CustomUnitConfig config, String section, String key) {
        try {
            return LogicBoolean.create(config, getValueStrict(section, key), null);
        } catch (RuntimeException e) {
            throw new RuntimeException("[" + section + "]" + key + ": " + e.getMessage(), e);
        }
    }

    /** 可选的逻辑布尔表达式。 */
    /* JADX INFO: renamed from: a */
    public LogicBoolean getLogicBoolean(CustomUnitConfig config, String section, String key, LogicBoolean defaultValue) {
        try {
            return LogicBoolean.create(config, getString(section, key, null), defaultValue);
        } catch (RuntimeException e) {
            throw new RuntimeException("[" + section + "]" + key + ": " + e.getMessage(), e);
        }
    }

    /** 读取"单位"返回类型的表达式（用于 unitref）。 */
    /* JADX INFO: renamed from: b */
    public LogicBoolean getInt(CustomUnitConfig config, String section, String key, LogicBoolean defaultValue) {
        return getLogicBooleanWithReturnType(config, section, key, defaultValue, LogicBoolean.ReturnType.unit);
    }

    /** 读取"数字"返回类型的表达式。 */
    /* JADX INFO: renamed from: c */
    public LogicBoolean getLogicBooleanNumber(CustomUnitConfig config, String section, String key, LogicBoolean defaultValue) {
        return getLogicBooleanWithReturnType(config, section, key, defaultValue, LogicBoolean.ReturnType.number);
    }

    /** 带返回类型校验的表达式读取（从配置取值）。 */
    /* JADX INFO: renamed from: a */
    public LogicBoolean getLogicBooleanWithReturnType(CustomUnitConfig config, String section, String key, LogicBoolean defaultValue, LogicBoolean.ReturnType returnType) {
        return getLogicBooleanBlockWithReturnType(getString(section, key, null), config, section, key, defaultValue, returnType);
    }

    /** 带返回类型校验的表达式读取（直接给文本），默认按 unit 类型校验。 */
    /* JADX INFO: renamed from: a */
    public static LogicBoolean getLogicBooleanBlock(String text, CustomUnitConfig config, String section, String key, LogicBoolean defaultValue) {
        return getLogicBooleanBlockWithReturnType(text, config, section, key, defaultValue, LogicBoolean.ReturnType.unit);
    }

    /**
     * 解析逻辑表达式并校验返回类型。
     * <p>
     * 预处理：number 类型且文本是纯数字时直接构造常量；{@code unitref xxx} 前缀会被剥掉。
     */
    /* JADX INFO: renamed from: a */
    public static LogicBoolean getLogicBooleanBlockWithReturnType(String text, CustomUnitConfig config, String section, String key, LogicBoolean defaultValue, LogicBoolean.ReturnType returnType) {
        if (text == null) {
            return defaultValue;
        }
        try {
            if (returnType == LogicBoolean.ReturnType.number && Utility.isNumeric(text)) {
                return LogicBoolean.StaticValueBoolean.getStaticNumber(text);
            }
            if (text.toLowerCase(java.util.Locale.ROOT).startsWith("unitref ")) {
                text = text.substring("unitref ".length()).trim();
            }
            LogicBoolean expression = LogicBooleanLoader.parseBooleanBlock(config, text, false);
            if (expression == null) {
                return null;
            }
            LogicBoolean.ReturnType actualType = expression.getReturnType();
            if (actualType != returnType) {
                throw new RuntimeException("[" + section + "]" + key + ": Type mismatch. Expected type:" + returnType
                        + " got:" + actualType);
            }
            return expression;
        } catch (RuntimeException e) {
            throw new RuntimeException("[" + section + "]" + key + ": " + e.getMessage(), e);
        }
    }

    /** 读取单个动画标签（不允许逗号分隔的多个标签）。 */
    /* JADX INFO: renamed from: a */
    public AnimationTag getAnimationTag(String section, String key, AnimationTag defaultValue) throws ConfigParseException {
        String value = getString(section, key, null);
        if (value == null) {
            return defaultValue;
        }
        if (value.trim().equals(VariableScope.nullOrMissingString)) {
            return defaultValue;
        }
        if (value.contains(",")) {
            throw new ConfigParseException("[" + section + "]" + key + ": Expected single tag, got:" + value);
        }
        return AnimationTag.c(value);
    }

    /** 读取动画集合。 */
    /* JADX INFO: renamed from: a */
    public AnimationSet getAnimationSet(CustomUnitConfig config, String section, String key, AnimationSet defaultValue) {
        return AnimationTag.a(getString(section, key, null), defaultValue);
    }

    /** 读取并注册自定义动作处理器。 */
    /* JADX INFO: renamed from: a */
    public CustomUnitActionHandler getCustomUnitAction(CustomUnitConfig config, String section, String key, CustomUnitActionHandler defaultValue) {
        String value = getString(section, key, null);
        if (value == null) {
            return defaultValue;
        }
        return config.addActionHandler(value, key, section);
    }

    /** 读取资源引用：允许内置资源名或配置里声明的自定义资源。 */
    /* JADX INFO: renamed from: a */
    public Resource getAttachmentData(CustomUnitConfig config, String section, String key, Resource defaultValue, boolean allowBuiltin) {
        String value = getString(section, key, null);
        if (value == null) {
            return defaultValue;
        }
        if (allowBuiltin) {
            Resource builtin = Resource.a(value);
            if (builtin != null) {
                return builtin;
            }
        }
        Resource custom = config.findCustomResourceInList(value);
        if (custom == null) {
            throw new BooleanParseException("[" + section + "]" + key + ": Could not find custom resource type of:" + value);
        }
        return custom;
    }

    /** 读取颜色（支持十六进制/颜色名），空值视为错误。 */
    /* JADX INFO: renamed from: a */
    public Integer getColorAsInt(String section, String key, Integer defaultValue) {
        String value = getString(section, key, null);
        if (value == null) {
            return defaultValue;
        }
        if (value.equals(VariableScope.nullOrMissingString)) {
            throw new RuntimeException("[" + section + "]" + key + ": Unknown color: ''");
        }
        try {
            return Integer.valueOf(ArgbColor.a(value));
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("[" + section + "]" + key + ": Unknown color:" + value);
        }
    }

    // ------------------------------------------------------------------
    // 五、标量读取
    // ------------------------------------------------------------------

    /** 必填整数。 */
    /* JADX INFO: renamed from: g */
    public int getIntStrict(String section, String key) {
        String value = getValueInternal(section, key, false, "int");
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new RuntimeException("[" + section + "]" + key + ": Not a static integer: " + value);
        }
    }

    /** 可选 short。 */
    /* JADX INFO: renamed from: a */
    public Short getShort(String section, String key, Short defaultValue) {
        String value = getValueInternal(section, key, true, "short");
        if (value == null) {
            return defaultValue;
        }
        try {
            return Short.valueOf(Short.parseShort(value));
        } catch (NumberFormatException e) {
            throw new RuntimeException("[" + section + "]" + key + ": Not a static integer: " + value);
        }
    }

    /** 可选 int。 */
    /* JADX INFO: renamed from: b */
    public Integer getInt(String section, String key, Integer defaultValue) {
        String value = getValueInternal(section, key, true, "int");
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.valueOf(Integer.parseInt(value));
        } catch (NumberFormatException e) {
            throw new RuntimeException("[" + section + "]" + key + ": Not a static integer: " + value);
        }
    }

    /** 可选 float。 */
    /* JADX INFO: renamed from: a */
    public Float getFloat(String section, String key, Float defaultValue) {
        String value = getValueInternal(section, key, true, "float");
        if (value == null) {
            return defaultValue;
        }
        try {
            return Float.valueOf(Float.parseFloat(value));
        } catch (NumberFormatException e) {
            throw new RuntimeException("[" + section + "]" + key + ": Not a static float: " + value);
        }
    }

    /** 读取二维点：{@code x,y}；值写 {@code NONE} 表示显式置空。 */
    /* JADX INFO: renamed from: a */
    public PointF getPointF(String section, String key, PointF defaultValue) {
        String value = getValueInternal(section, key, true, "point");
        if (value == null) {
            return defaultValue;
        }
        if (value.equalsIgnoreCase("NONE")) {
            return null;
        }
        try {
            String[] parts = value.split(",");
            if (parts.length != 2) {
                throw new NumberFormatException("Got:" + parts.length + " elements expected 2");
            }
            PointF point = new PointF();
            point.x = Float.parseFloat(parts[0]);
            point.y = Float.parseFloat(parts[1]);
            return point;
        } catch (NumberFormatException e) {
            throw new RuntimeException("Failed to read point:" + value + " in key:" + key + " section:" + section
                    + " expected format: x,y");
        }
    }

    /** 读取三维点：{@code x,y} 或 {@code x,y,z}；{@code NONE} 表示显式置空。 */
    /* JADX INFO: renamed from: a */
    public Vector3D getVector3D(String section, String key, Vector3D defaultValue) {
        String value = getValueInternal(section, key, true, "point3d");
        if (value == null) {
            return defaultValue;
        }
        if (value.equalsIgnoreCase("NONE")) {
            return null;
        }
        try {
            String[] parts = value.split(",");
            if (parts.length != 2 && parts.length != 3) {
                throw new NumberFormatException("Got:" + parts.length + " elements expected 2 or 3");
            }
            Vector3D vector = new Vector3D();
            vector.x = Float.parseFloat(parts[0]);
            vector.y = Float.parseFloat(parts[1]);
            if (parts.length > 2) {
                vector.z = Float.parseFloat(parts[2]);
            }
            return vector;
        } catch (NumberFormatException e) {
            throw new RuntimeException("Failed to read point:" + value + " in key:" + key + " section:" + section
                    + " expected format: x,y,[height]");
        }
    }

    /** 必填时间值（秒）。 */
    /* JADX INFO: renamed from: h */
    public Float getFloatStrict(String section, String key) {
        Float time = getTime(section, key, null);
        if (time == null) {
            throw new RuntimeException("Could not find key:" + key + " in section:" + section);
        }
        return time;
    }

    /** 可选时间值（秒）：支持 {@code 1.5}、{@code 1.5s} 两种写法。 */
    /* JADX INFO: renamed from: b */
    public Float getTime(String section, String key, Float defaultValue) {
        return getFloatOrTime(section, key, defaultValue, false);
    }

    /** 可选时间值并换算成帧（按 60fps 的 16.67ms/帧）。 */
    /* JADX INFO: renamed from: c */
    public Float getTimeAsFrames(String section, String key, Float defaultValue) {
        Float time = getFloatOrTime(section, key, null, false);
        if (time == null) {
            return defaultValue;
        }
        return Float.valueOf(time.floatValue() * 16.666666f);
    }

    /**
     * 时间读取核心。
     *
     * @param asRate true 时把 {@code Ns} 换算成"每秒多少次"（1/N），无后缀则原样返回
     */
    /* JADX INFO: renamed from: a */
    public Float getFloatOrTime(String section, String key, Float defaultValue, boolean asRate) {
        String value = getValueInternal(section, key, true, "time");
        if (value == null) {
            return defaultValue;
        }
        try {
            return Float.valueOf(parseUnitValue(value, asRate, section, key));
        } catch (NumberFormatException e) {
            throw new RuntimeException("Failed to read time:" + value + " in key:" + key + " section:" + section
                    + " expected a float with optional 's' or 'ms' postfix");
        }
    }

    /** 时间值的倒数（用于"每 N 秒一次 → 每秒 N 次"这类配置）。 */
    /* JADX INFO: renamed from: d */
    public Float getInvertedTime(String section, String key, Float defaultValue) {
        return getFloatOrTime(section, key, defaultValue, true);
    }

    /**
     * 解析带单位后缀的数值。
     * <p>
     * 后缀 {@code s} 表示"秒"，会被换算成 60（即以 60 帧/秒为基准的内部单位），
     * 无后缀则按内部单位直读；{@code asRate} 为 true 时对带 s 的值取倒数。
     */
    /* JADX INFO: renamed from: a */
    public static float parseUnitValue(String text, boolean asRate, String section, String key) {
        boolean hasSecondSuffix = false;
        float multiplier;
        if (text.endsWith("s")) {
            text = text.substring(0, text.length() - 1);
            multiplier = 60.0f;
            hasSecondSuffix = true;
        } else {
            multiplier = 1.0f;
        }
        try {
            float value = Float.parseFloat(text) * multiplier;
            if (asRate) {
                if (hasSecondSuffix) {
                    return 1.0f / value;
                }
                return value;
            }
            return value;
        } catch (NumberFormatException e) {
            throw new RuntimeException("[" + section + "]" + key + ": Failed to read time:" + text
                    + " expected a float with optional 's' postfix");
        }
    }

    /** 必填 float（不做单位换算）。 */
    /* JADX INFO: renamed from: i */
    public float getFloatStrictRaw(String section, String key) {
        String value = getValueInternal(section, key, false, "float");
        try {
            return Float.parseFloat(value);
        } catch (NumberFormatException e) {
            throw new RuntimeException("Failed to read float:" + value + " in key:" + key + " section:" + section);
        }
    }

    /** 必填 double（不做单位换算）。 */
    /* JADX INFO: renamed from: j */
    public double getDoubleStrictRaw(String section, String key) {
        String value = getValueInternal(section, key, false, "double");
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            throw new RuntimeException("Failed to read float:" + value + " in key:" + key + " section:" + section);
        }
    }

    /** 可选 double。 */
    /* JADX INFO: renamed from: a */
    public double getDouble(String section, String key, double defaultValue) {
        String value = getValueInternal(section, key, true, "double");
        if (value == null) {
            return defaultValue;
        }
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            throw new RuntimeException("Failed to read float:" + value + " in key:" + key + " section:" + section);
        }
    }

    /** 可选 long。 */
    /* JADX INFO: renamed from: a */
    public long getLong(String section, String key, long defaultValue) {
        String value = getValueInternal(section, key, true, "long");
        if (value == null) {
            return defaultValue;
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            throw new RuntimeException("[" + section + "]" + key + ": Failed to read long:" + value
                    + " in key:" + key + " section:" + section);
        }
    }

    // ------------------------------------------------------------------
    // 六、写入与合并
    // ------------------------------------------------------------------

    /** 仅当键不存在时写入。 */
    /* JADX INFO: renamed from: d */
    public void setValueIfMissing(String section, String key, String value) {
        if (this.strict) {
            throw new RuntimeException("locked changes");
        }
        LinkedHashMap<String, String> entries = this.sections.get(section);
        if (entries == null) {
            entries = new LinkedHashMap();
            this.sections.put(section, entries);
        }
        if (entries.get(key) == null) {
            entries.put(key, value);
        }
    }

    /** 直接写入（覆盖已有值）。 */
    /* JADX INFO: renamed from: e */
    public void setValue(String section, String key, String value) {
        if (this.strict) {
            throw new RuntimeException("locked changes");
        }
        LinkedHashMap<String, String> entries = this.sections.get(section);
        if (entries == null) {
            entries = new LinkedHashMap();
            this.sections.put(section, entries);
        }
        entries.put(key, value);
    }

    /**
     * 合并另一个配置：只补齐本文件缺失的段/键，不覆盖已有值。
     * <p>
     * 源文件中标了 {@code @copyFrom_skipThisSection} 的段会被整段跳过。
     */
    /* JADX INFO: renamed from: a */
    public void merge(IniFile other) {
        if (this.strict) {
            throw new RuntimeException("locked changes");
        }
        for (String sectionName : other.sections.keySet()) {
            LinkedHashMap<String, String> otherEntries = other.sections.get(sectionName);
            if (getBoolean(sectionName, "@copyFrom_skipThisSection", Boolean.FALSE).booleanValue()) {
                continue;
            }
            LinkedHashMap<String, String> entries = this.sections.get(sectionName);
            if (entries == null) {
                entries = new LinkedHashMap();
                this.sections.put(sectionName, entries);
            }
            for (String key : otherEntries.keySet()) {
                if (entries.get(key) == null) {
                    entries.put(key, otherEntries.get(key));
                }
            }
        }
    }

    // ------------------------------------------------------------------
    // 七、复合类型
    // ------------------------------------------------------------------

    /** 读取矩形：{@code x1,y1,x2,y2} 四个整数。 */
    /* JADX INFO: renamed from: a */
    public Rect getRect(String section, String key, Rect defaultValue) {
        String value = getString(section, key, null);
        if (value == null) {
            return defaultValue;
        }
        String[] parts = value.split(",");
        if (parts.length != 4) {
            throw new RuntimeException("[" + section + "]" + key + ": getRect: expected 4 ints, not:" + parts.length);
        }
        try {
            return new Rect(
                    Integer.valueOf(parts[0].trim()).intValue(),
                    Integer.valueOf(parts[1].trim()).intValue(),
                    Integer.valueOf(parts[2].trim()).intValue(),
                    Integer.valueOf(parts[3].trim()).intValue());
        } catch (NumberFormatException e) {
            throw new RuntimeException("[" + section + "]" + key + ": getRect expected ints got: " + value);
        }
    }

    /** 读取枚举（忽略大小写）。 */
    /* JADX INFO: renamed from: a */
    public Enum getEnum(String section, String key, Enum defaultValue, Class enumClass) {
        try {
            return parseEnum(getString(section, key, null), defaultValue, enumClass);
        } catch (ConfigParseException e) {
            throw new RuntimeException("[" + section + "]" + key + ": " + e.getMessage(), e);
        }
    }

    /** 按名称匹配枚举常量；失败时把全部可选值列进异常信息。 */
    /* JADX INFO: renamed from: a */
    public static Enum parseEnum(String text, Enum defaultValue, Class enumClass) throws ConfigParseException {
        if (text == null) {
            return defaultValue;
        }
        String trimmed = text.trim();
        for (Object constant : enumClass.getEnumConstants()) {
            Enum enumValue = (Enum) constant;
            if (enumValue.name().equalsIgnoreCase(trimmed)) {
                return enumValue;
            }
        }
        throw createEnumParseException(trimmed, enumClass);
    }

    /** 构造"未知枚举值"异常，附带截断后的合法值列表。 */
    /* JADX INFO: renamed from: a */
    private static RuntimeException createEnumParseException(String text, Class enumClass) throws ConfigParseException {
        String validValues = VariableScope.nullOrMissingString;
        for (Object constant : enumClass.getEnumConstants()) {
            Enum enumValue = (Enum) constant;
            if (!validValues.equals(VariableScope.nullOrMissingString)) {
                validValues = validValues + ",";
            }
            validValues = validValues + enumValue.name();
        }
        throw new ConfigParseException("Unknown value: " + text + " (Expected: "
                + Utility.truncateWithEllipsis(validValues, 100) + ")");
    }

    // ------------------------------------------------------------------
    // 八、结构与键遍历
    // ------------------------------------------------------------------

    /** 含指定键的全部段名。 */
    /* JADX INFO: renamed from: c */
    public FastArrayList<String> getSectionsWithKey(String key) {
        FastArrayList<String> result = new FastArrayList();
        for (String sectionName : this.sections.keySet()) {
            if (this.sections.get(sectionName).get(key) != null) {
                result.add(sectionName);
            }
        }
        return result;
    }

    /** 至少有一个键以指定前缀开头的段名（忽略 IGNORE 值）。 */
    /* JADX INFO: renamed from: d */
    public FastArrayList<String> getSectionsWithKeyStartingWith(String prefix) {
        FastArrayList<String> result = new FastArrayList();
        for (String sectionName : this.sections.keySet()) {
            Map<String, String> entries = this.sections.get(sectionName);
            for (String key : entries.keySet()) {
                if (key.startsWith(prefix) && !"IGNORE".equals(entries.get(key))) {
                    result.add(sectionName);
                    break;
                }
            }
        }
        return result;
    }

    /** 全部段（段名 → 键值表），保持插入顺序。 */
    /* JADX INFO: renamed from: d */
    public LinkedHashMap getSectionsMap() {
        return this.sections;
    }

    /** 段内以指定前缀开头的键（忽略 IGNORE 值）。 */
    /* JADX INFO: renamed from: k */
    public FastArrayList<String> getKeysStartingWith(String section, String prefix) {
        FastArrayList<String> result = new FastArrayList();
        Map<String, String> entries = this.sections.get(section);
        if (entries != null) {
            for (String key : entries.keySet()) {
                if (key.startsWith(prefix) && !"IGNORE".equals(entries.get(key))) {
                    result.add(key);
                }
            }
        }
        return result;
    }

    /** 段内以两个前缀之一开头的键（不做 IGNORE 过滤）。 */
    /* JADX INFO: renamed from: f */
    public FastArrayList getKeysStartingWithTwoPrefixes(String section, String firstPrefix, String secondPrefix) {
        FastArrayList result = new FastArrayList();
        Map<String, String> entries = this.sections.get(section);
        if (entries != null) {
            for (String key : entries.keySet()) {
                if (key.startsWith(firstPrefix) || key.startsWith(secondPrefix)) {
                    result.add(key);
                }
            }
        }
        return result;
    }

    /** 段内是否存在以指定前缀开头的键。 */
    /* JADX INFO: renamed from: l */
    public boolean hasKeyStartingWith(String section, String prefix) {
        Map entries = this.sections.get(section);
        if (entries != null) {
            for (Object key : entries.keySet()) {
                if (((String) key).startsWith(prefix)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** 以指定前缀开头的非空段（"非空"指含非 {@code @} 开头的键）。 */
    /* JADX INFO: renamed from: e */
    public FastArrayList<String> getSectionsStartingWith(String prefix) {
        FastArrayList<String> result = new FastArrayList();
        for (String sectionName : this.sections.keySet()) {
            if (sectionName.startsWith(prefix) && isSectionNotEmpty(sectionName)) {
                result.add(sectionName);
            }
        }
        return result;
    }

    /** 以两个前缀之一开头的非空段。 */
    /* JADX INFO: renamed from: m */
    public FastArrayList<String> getSectionsStartingWithOr(String firstPrefix, String secondPrefix) {
        FastArrayList<String> result = new FastArrayList();
        for (String sectionName : this.sections.keySet()) {
            if ((sectionName.startsWith(firstPrefix) || sectionName.startsWith(secondPrefix))
                    && isSectionNotEmpty(sectionName)) {
                result.add(sectionName);
            }
        }
        return result;
    }

    /** 段是否存在。 */
    /* JADX INFO: renamed from: f */
    public boolean hasSection(String section) {
        return this.sections.get(section) != null;
    }

    /** 段是否含至少一个普通键（{@code @} 开头的是元数据，不算）。 */
    /* JADX INFO: renamed from: g */
    public boolean isSectionNotEmpty(String section) {
        Map<String, String> entries = this.sections.get(section);
        if (entries == null) {
            return false;
        }
        for (String key : entries.keySet()) {
            if (key != null && !key.startsWith("@")) {
                return true;
            }
        }
        return false;
    }

    /** 键存在且值不是 IGNORE。 */
    /* JADX INFO: renamed from: n */
    public boolean hasKey(String section, String key) {
        return getValueOrThrow(section, key, true) != null;
    }

    // ------------------------------------------------------------------
    // 九、静态解析工具
    // ------------------------------------------------------------------

    /** 布尔字符串解析（只接受 true/false）。 */
    /* JADX INFO: renamed from: g */
    public static boolean parseBoolean(String section, String key, String text) {
        if (text.equalsIgnoreCase("true")) {
            return true;
        }
        if (text.equalsIgnoreCase("false")) {
            return false;
        }
        throw new RuntimeException("[" + section + "]" + key + ": Unexpected boolean value:'" + text + "'");
    }

    /** float 字符串解析。 */
    /* JADX INFO: renamed from: h */
    public static float parseFloat(String section, String key, String text) {
        try {
            return Float.parseFloat(text);
        } catch (NumberFormatException e) {
            throw new RuntimeException("[" + section + "]" + key + ": Failed to read float:" + text);
        }
    }

    /** int 字符串解析。 */
    /* JADX INFO: renamed from: i */
    public static int parseInt(String section, String key, String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new RuntimeException("[" + section + "]" + key + ": Failed to read int:" + text);
        }
    }

    /** 动画标签解析：不允许逗号、引号与空格。 */
    /* JADX INFO: renamed from: j */
    public static AnimationTag parseAnimationTag(String section, String key, String text) throws ConfigParseException {
        String trimmed = text.trim();
        if (trimmed.contains(",")) {
            throw new ConfigParseException("[" + section + "]" + key + ": Unexpected single tag, got:'" + trimmed + "'");
        }
        if (trimmed.contains("\"")) {
            throw new ConfigParseException("[" + section + "]" + key + ": tag cannot contain quote, got:'" + trimmed + "'");
        }
        if (trimmed.contains("'")) {
            throw new ConfigParseException("[" + section + "]" + key + ": tag cannot contain quote, got:'" + trimmed + "'");
        }
        if (trimmed.contains(" ")) {
            throw new ConfigParseException("[" + section + "]" + key + ": tag cannot contain space, got:'" + trimmed + "'");
        }
        return AnimationTag.c(trimmed);
    }
}
