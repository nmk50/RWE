package com.corrodinggames.rts.gameFramework.utility;

import com.corrodinggames.rts.gameFramework.GameEngine;

import java.util.ArrayList;
import java.util.Locale;

/**
 * 字符串切分/解析工具集（脚本表达式解析器的底层支撑）。
 * <p>
 * 这里的切分函数都考虑了"分隔符不能出现在括号或引号内部"这一需求，区别在于：
 * <ul>
 *   <li>只跟踪 {@code ()} 深度；</li>
 *   <li>同时跟踪 {@code ()} 与 {@code []}；</li>
 *   <li>额外跟踪 {@code '}/{@code "} 引号与 {@code \} 转义；</li>
 *   <li>可选"词边界"模式：分隔符两侧不能是字母/数字（避免把 {@code and} 里的 {@code -} 当分隔符）。</li>
 * </ul>
 * 方法名沿用原版混淆名（{@code a}/{@code b}/{@code c} 等），调用点很多，只做注释与局部变量语义化。
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.utility.al */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/utility/al.class */
public class StringUtils {

    /**
     * 用两个分隔符之一切分，只跟踪圆括号深度。
     *
     * @param requireWordBoundary true 时分隔符两侧不能紧邻字母/数字
     */
    public static ArrayList<String> splitByTwoSeparators(String text, String separator1, String separator2, boolean requireWordBoundary) {
        int bracketDepth = 0;
        StringBuffer current = new StringBuffer();
        ArrayList<String> parts = new ArrayList();
        char firstChar1 = separator1.charAt(0);
        char firstChar2 = separator2.charAt(0);
        int separatorLength1 = separator1.length();
        int separatorLength2 = separator2.length();
        int textLength = text.length();

        for (int index = 0; index < textLength; index++) {
            char currentChar = text.charAt(index);
            if (currentChar == '(') {
                bracketDepth++;
            } else if (currentChar == ')') {
                bracketDepth--;
            }

            if (bracketDepth == 0) {
                if (firstChar1 == currentChar
                        && (separatorLength1 == 1 || text.indexOf(separator1, index) == index)
                        && (!requireWordBoundary || !isWordChar(text, index - 1) && !isWordChar(text, index + separator1.length()))) {
                    parts.add(current.toString());
                    current = new StringBuffer();
                    index += separator1.length() - 1;
                    continue;
                }

                if (firstChar2 == currentChar
                        && (separatorLength2 == 1 || text.indexOf(separator2, index) == index)
                        && (!requireWordBoundary || !isWordChar(text, index - 1) && !isWordChar(text, index + separator2.length()))) {
                    parts.add(current.toString());
                    current = new StringBuffer();
                    index += separator2.length() - 1;
                    continue;
                }
            }

            current.append(currentChar);
        }

        parts.add(current.toString());
        return parts;
    }

    /**
     * 用单个分隔符切分，跟踪圆括号深度，并跳过引号与转义内的分隔符。
     *
     * @param requireWordBoundary 分隔符两侧不能紧邻字母/数字
     * @param ignoreCase          大小写不敏感匹配
     */
    public static ArrayList<String> splitWithQuotes(String text, String separator, boolean requireWordBoundary, boolean ignoreCase) {
        int bracketDepth = 0;
        StringBuffer current = new StringBuffer();
        ArrayList<String> parts = new ArrayList();
        char separatorFirstChar = separator.charAt(0);
        int separatorLength = separator.length();
        int textLength = text.length();

        boolean escaped = false;
        boolean inSingleQuote = false;
        boolean inDoubleQuote = false;

        // 分隔符是减号时，前面紧邻 * / + 说明是一元负号而非减法
        boolean separatorIsMinus = separator.equals("-");

        char previousChar = 0;
        char previousNonSpaceChar = 0;

        String scanText = text;
        if (ignoreCase) {
            scanText = text.toLowerCase(Locale.ROOT);
        }

        for (int index = 0; index < textLength; index++) {
            char scanChar = scanText.charAt(index);
            char originalChar = text.charAt(index);

            if (previousChar != ' ') {
                previousNonSpaceChar = previousChar;
            }
            previousChar = scanChar;

            // 转义与引号状态（被转义的字符不参与状态切换）
            boolean wasEscaped = escaped;
            escaped = false;
            if (!wasEscaped) {
                if (scanChar == '\\') {
                    escaped = true;
                }
                if (!inDoubleQuote && scanChar == '\'') {
                    inSingleQuote = !inSingleQuote;
                }
                if (!inSingleQuote && scanChar == '"') {
                    inDoubleQuote = !inDoubleQuote;
                }
            }

            boolean insideQuotes = inSingleQuote || inDoubleQuote;
            if (!insideQuotes) {
                if (scanChar == '(') {
                    bracketDepth++;
                } else if (scanChar == ')') {
                    bracketDepth--;
                }

                if (bracketDepth == 0
                        && separatorFirstChar == scanChar
                        && (separatorLength == 1 || scanText.indexOf(separator, index) == index)
                        && (!requireWordBoundary || !isWordChar(text, index - 1) && !isWordChar(text, index + separator.length()))
                        && (!separatorIsMinus
                            || (previousNonSpaceChar != '*' && previousNonSpaceChar != '/' && previousNonSpaceChar != '+'))) {
                    parts.add(current.toString());
                    current.setLength(0);
                    index += separator.length() - 1;
                    continue;
                }
            }

            // 输出原始大小写的字符
            current.append(originalChar);
        }

        parts.add(current.toString());
        return parts;
    }

    /**
     * 用单个分隔符切分，同时跟踪 {@code ()} 与 {@code []} 的嵌套。
     * 不处理引号（引号内的括号也会参与计数）。
     */
    public static ArrayList<String> splitWithBrackets(String text, String separator, boolean requireWordBoundary) {
        int stackTop = 0;
        char[] bracketStack = new char[5];
        StringBuffer current = new StringBuffer();
        ArrayList<String> parts = new ArrayList();
        char separatorFirstChar = separator.charAt(0);
        int separatorLength = separator.length();
        int textLength = text.length();

        for (int index = 0; index < textLength; index++) {
            char currentChar = text.charAt(index);
            char openBracket = 0;
            char expectedClose = 0;

            if (currentChar == '(') {
                openBracket = 40;
            } else if (currentChar == ')') {
                expectedClose = '(';
            } else if (currentChar == '[') {
                openBracket = 91;
            } else if (currentChar == ']') {
                expectedClose = '[';
            }

            if (openBracket != 0) {
                // 栈满时按 5 个字符扩容
                if (++stackTop >= bracketStack.length) {
                    int oldLength = bracketStack.length;
                    char[] grownStack = new char[oldLength + 5];
                    System.arraycopy(bracketStack, 0, grownStack, 0, oldLength);
                    bracketStack = grownStack;
                }
                bracketStack[stackTop] = openBracket;
            } else if (expectedClose != 0) {
                if (bracketStack[stackTop] == expectedClose) {
                    stackTop--;
                } else {
                    GameEngine.log("Bad bracket order: '" + text + "' at index:" + index
                            + " got " + expectedClose + " type expected: " + bracketStack[stackTop]);
                }
            }

            if (stackTop == 0) {
                boolean isSeparator = false;
                if (separatorFirstChar == currentChar
                        && (separatorLength == 1 || text.indexOf(separator, index) == index)) {
                    isSeparator = true;
                }

                if (isSeparator
                        && (!requireWordBoundary || !isWordChar(text, index - 1) && !isWordChar(text, index + separator.length()))) {
                    parts.add(current.toString());
                    current = new StringBuffer();
                    index += separator.length() - 1;
                    continue;
                }
            }

            current.append(currentChar);
        }

        parts.add(current.toString());
        return parts;
    }

    /** {@link #a(String, String, boolean)} 的数组版本；不含分隔符时直接返回单元素数组。 */
    public static String[] splitWithBracketsToArray(String text, String separator, boolean requireWordBoundary) {
        if (!text.contains(separator)) {
            return new String[]{text};
        }
        return splitWithBrackets(text, separator, requireWordBoundary).toArray(new String[0]);
    }

    /** 从位置 {@code startIndex} 的左括号找到匹配的右括号下标；失败返回 -1。 */
    public static int findMatchingBracketEnd(String text, int startIndex) {
        if (text.charAt(startIndex) != '(') {
            GameEngine.logColored("getBracketEnd: Did not start on a bracket");
            return -1;
        }
        if (startIndex + 1 >= text.length()) {
            return -1;
        }
        int depth = 1;
        for (int index = startIndex + 1; index < text.length(); index++) {
            char currentChar = text.charAt(index);
            if (currentChar == '(') {
                depth++;
            } else if (currentChar == ')') {
                depth--;
            }
            if (depth == 0) {
                return index;
            }
        }
        return -1;
    }

    /** 计算净括号深度（忽略引号与转义内的括号）。 */
    public static int countParenDepth(String text) {
        int depth = 0;
        boolean escaped = false;
        boolean inSingleQuote = false;
        boolean inDoubleQuote = false;

        for (char currentChar : text.toCharArray()) {
            boolean wasEscaped = escaped;
            escaped = false;
            if (!wasEscaped) {
                if (currentChar == '\\') {
                    escaped = true;
                }
                if (!inDoubleQuote && currentChar == '\'') {
                    inSingleQuote = !inSingleQuote;
                }
                if (!inSingleQuote && currentChar == '"') {
                    inDoubleQuote = !inDoubleQuote;
                }
            }
            if (!inSingleQuote && !inDoubleQuote) {
                if (currentChar == '(') {
                    depth++;
                } else if (currentChar == ')') {
                    depth--;
                }
            }
        }
        return depth;
    }

    /** 朴素括号深度（不处理引号/转义）。 */
    public static int countParenDepthNaive(String text) {
        int depth = 0;
        for (int index = 0; index < text.length(); index++) {
            char currentChar = text.charAt(index);
            if (currentChar == '(') {
                depth++;
            } else if (currentChar == ')') {
                depth--;
            }
        }
        return depth;
    }

    /**
     * 按字符切分，跳过引号与转义内的分隔符。
     * 末尾的空段不会被加入（与 {@link #b(String, char)} 行为不同）。
     */
    public static String[] splitByCharWithQuotes(String text, char separator) {
        ArrayList<String> parts = new ArrayList();
        boolean escaped = false;
        boolean inSingleQuote = false;
        boolean inDoubleQuote = false;
        StringBuilder current = new StringBuilder();

        for (char currentChar : text.toCharArray()) {
            boolean wasEscaped = escaped;
            escaped = false;
            if (!wasEscaped) {
                if (currentChar == '\\') {
                    escaped = true;
                }
                if (!inDoubleQuote && currentChar == '\'') {
                    inSingleQuote = !inSingleQuote;
                }
                if (!inSingleQuote && currentChar == '"') {
                    inDoubleQuote = !inDoubleQuote;
                }
            }
            if (currentChar == separator && !inSingleQuote && !inDoubleQuote) {
                parts.add(current.toString());
                current.setLength(0);
            } else {
                current.append(currentChar);
            }
        }
        if (current.length() != 0) {
            parts.add(current.toString());
            current.setLength(0);
        }
        return parts.toArray(new String[0]);
    }

    /**
     * 按字符切分，只处理反斜杠转义（转义符本身不保留，被转义的字符按普通字符处理）。
     * 结果为空时返回含一个空串的数组。
     */
    public static String[] splitByCharEscaped(String text, char separator) {
        ArrayList<String> parts = new ArrayList();
        boolean escaped = false;
        StringBuilder current = new StringBuilder();

        for (char currentChar : text.toCharArray()) {
            boolean wasEscaped = escaped;
            escaped = false;
            if (!wasEscaped) {
                if (currentChar == '\\') {
                    escaped = true;
                    continue;
                }
                if (currentChar == separator) {
                    parts.add(current.toString());
                    current.setLength(0);
                    continue;
                }
            }
            current.append(currentChar);
        }

        if (current.length() != 0) {
            parts.add(current.toString());
            current.setLength(0);
        }
        if (parts.size() == 0) {
            parts.add("");
        }
        return parts.toArray(new String[0]);
    }

    /** 用逗号把数组合并成一个字符串，反斜杠与逗号会被转义。 */
    public static String joinEscaped(String[] values) {
        StringBuilder builder = new StringBuilder();
        boolean first = true;
        for (String value : values) {
            String escapedValue = value;
            if (first) {
                first = false;
            } else {
                builder.append(",");
            }
            if (escapedValue.contains("\\")) {
                escapedValue = escapedValue.replace("\\", "\\\\");
            }
            if (escapedValue.contains(",")) {
                escapedValue = escapedValue.replace(",", "\\,");
            }
            builder.append(escapedValue);
        }
        return builder.toString();
    }

    /** 在括号深度 0 处查找分隔符（从 0 开始）。 */
    public static int indexOfTopLevel(String text, String separator) {
        return indexOfTopLevel(text, separator, 0);
    }

    /**
     * 在括号深度 0 处查找分隔符下标。
     * 注意：先更新深度再判断，因此分隔符本身若是括号字符会被计入。
     */
    public static int indexOfTopLevel(String text, String separator, int startIndex) {
        int depth = 0;
        char separatorFirstChar = separator.charAt(0);
        int separatorLength = separator.length();

        for (int index = startIndex; index < text.length(); index++) {
            char currentChar = text.charAt(index);
            if (currentChar == '(') {
                depth++;
            } else if (currentChar == ')') {
                depth--;
            }
            if (depth == 0
                    && separatorFirstChar == currentChar
                    && (separatorLength == 1 || text.indexOf(separator, index) == index)) {
                return index;
            }
        }
        return -1;
    }

    /**
     * 查找分隔符下标：同时跟踪 {@code ()}/{@code []} 与引号/转义。
     * 用"进入本字符前的深度"判断是否处于顶层，因此紧邻右括号之后的分隔符也能命中。
     */
    public static int indexOfTopLevelWithQuotes(String text, String separator, int startIndex) {
        int stackTop = 0;
        char[] bracketStack = new char[5];
        boolean escaped = false;
        boolean inSingleQuote = false;
        boolean inDoubleQuote = false;
        char separatorFirstChar = separator.charAt(0);
        int separatorLength = separator.length();

        for (int index = startIndex; index < text.length(); index++) {
            char currentChar = text.charAt(index);

            boolean wasEscaped = escaped;
            if (!wasEscaped) {
                escaped = currentChar == '\\';
                if (!inDoubleQuote && currentChar == '\'') {
                    inSingleQuote = !inSingleQuote;
                }
                if (!inSingleQuote && currentChar == '"') {
                    inDoubleQuote = !inDoubleQuote;
                }
            }

            if (!(inSingleQuote || inDoubleQuote)) {
                int depthBefore = stackTop;
                char openBracket = 0;
                char expectedClose = 0;

                if (currentChar == '(') {
                    openBracket = '(';
                } else if (currentChar == ')') {
                    expectedClose = '(';
                } else if (currentChar == '[') {
                    openBracket = '[';
                } else if (currentChar == ']') {
                    expectedClose = '[';
                }

                if (openBracket != 0) {
                    stackTop++;
                    if (stackTop >= bracketStack.length) {
                        int oldLength = bracketStack.length;
                        char[] grownStack = new char[oldLength + 5];
                        System.arraycopy(bracketStack, 0, grownStack, 0, oldLength);
                        bracketStack = grownStack;
                    }
                    bracketStack[stackTop] = openBracket;
                } else if (expectedClose != 0) {
                    if (bracketStack[stackTop] == expectedClose) {
                        stackTop--;
                    } else {
                        GameEngine.log("Bad bracket order: '" + text + "' at index:" + index
                                + " got " + expectedClose + " type expected: " + bracketStack[stackTop]);
                    }
                }

                if ((depthBefore == 0 || stackTop == 0)
                        && separatorFirstChar == currentChar
                        && (separatorLength == 1 || text.indexOf(separator, index) == index)) {
                    return index;
                }
            }
        }
        return -1;
    }

    /** 指定位置是否为字母或数字（用作"词边界"判断）。 */
    public static boolean isWordChar(String text, int index) {
        if (index < 0 || index >= text.length()) {
            return false;
        }
        char currentChar = text.charAt(index);
        return Character.isLetter(currentChar) || Character.isDigit(currentChar);
    }

    /** 返回两个字符串中先出现的那个的下标（各自不存在时返回另一个）。 */
    public static int indexOfFirst(String text, String first, String second) {
        int firstIndex = text.indexOf(first);
        int secondIndex = text.indexOf(second);
        if (firstIndex == -1) {
            return secondIndex;
        }
        if (secondIndex != -1 && firstIndex >= secondIndex) {
            return secondIndex;
        }
        return firstIndex;
    }

    /** 返回多个候选字符串中最早出现的下标。 */
    public static int indexOfAny(String text, int startIndex, String[] candidates) {
        int earliestIndex = -1;
        for (String candidate : candidates) {
            int candidateIndex = indexOfTopLevel(text, candidate, startIndex);
            if (candidateIndex != -1 && (earliestIndex > candidateIndex || earliestIndex == -1)) {
                earliestIndex = candidateIndex;
            }
        }
        return earliestIndex;
    }

    /**
     * 规范化带符号的数字文本：跳过前导 +/-/空格，按负号个数决定符号。
     * 例：{@code "--3" → "3"}，{@code "- 3" → "-3"}，{@code "++3" → "3"}。
     */
    public static String normalizeSignedNumber(String text) {
        boolean negative = false;
        for (int index = 0; index < text.length(); index++) {
            char currentChar = text.charAt(index);
            if (currentChar == '-') {
                negative = !negative;
            } else if (currentChar != '+' && currentChar != ' ') {
                if (negative) {
                    return "-" + text.substring(index);
                }
                if (index == 0) {
                    return text;
                }
                return text.substring(index);
            }
        }
        return text;
    }

    /** 在首次出现的分隔符处切成两段；找不到返回 null。 */
    public static String[] splitFirst(String text, String separator) {
        int index = text.indexOf(separator);
        if (index == -1) {
            return null;
        }
        return new String[]{text.substring(0, index), text.substring(index + separator.length())};
    }

    /** 同 {@link #b(String, String)}，但跳过括号与引号内部的分隔符。 */
    public static String[] splitFirstTopLevel(String text, String separator) {
        int index = indexOfTopLevelWithQuotes(text, separator, 0);
        if (index == -1) {
            return null;
        }
        return new String[]{text.substring(0, index), text.substring(index + separator.length())};
    }

    /** 首字母大写、其余小写（null 原样返回）。 */
    public static final String capitalize(String text) {
        if (text == null) {
            return null;
        }
        if (text.isEmpty()) {
            return text.toUpperCase();
        }
        return text.substring(0, 1).toUpperCase(Locale.ROOT) + text.substring(1).toLowerCase(Locale.ROOT);
    }

    /** 按逗号切分（转义感知版本）。 */
    public static String[] splitByComma(String text) {
        return splitByCharEscaped(text, ',');
    }
}
