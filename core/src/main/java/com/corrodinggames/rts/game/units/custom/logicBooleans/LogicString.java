package com.corrodinggames.rts.game.units.custom.logicBooleans;

import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.OrderableUnit;
import com.corrodinggames.rts.game.units.custom.CustomUnitConfig;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.network.NetworkEngine;
import com.corrodinggames.rts.gameFramework.utility.StringUtils;

import java.util.ArrayList;
import java.util.Locale;

/**
 * 字符串类型的逻辑表达式。
 *
 * <p>它把 {@link LogicBoolean} 的求值结果解释为字符串：静态文本、玩家名、队伍名，
 * 以及大小写转换、子串、类型转换和三元选择等派生表达式。
 *
 * <p>所有子类都只重写 {@code readString} 或转发校验逻辑，真正的类型检查在
 * {@link LogicBooleanLoader} 解析参数时完成。
 */
public abstract class LogicString extends LogicBoolean {

    @Override // com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean
    public LogicBoolean.ReturnType getReturnType() {
        return LogicBoolean.ReturnType.string;
    }

    @Override // com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean
    public void validate(String str, String str2, String str3, LogicBooleanLoader.LogicBooleanContext logicBooleanContext, boolean z) {
        super.validate(str, str2, str3, logicBooleanContext, z);
    }

    @Override // com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean
    public String getMatchFailReasonForPlayer(OrderableUnit orderableUnit) {
        return "TEXT";
    }

    @Override // com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean
    public boolean read(OrderableUnit orderableUnit) {
        return false;
    }

    @Override // com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean
    public float readNumber(OrderableUnit orderableUnit) {
        return 0.0f;
    }

    /** 固定的字符串常量。 */
    public static class StaticString extends LogicString {

        /** 常量内容。 */
        String text;

        public StaticString(String text) {
            this.text = text;
        }

        @Override // com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean
        public String readString(OrderableUnit orderableUnit) {
            return this.text;
        }
    }

    /** 当前玩家（队伍）的显示名。 */
    public static class Playername extends LogicString {

        @Override // com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean
        public String readString(OrderableUnit orderableUnit) {
            return orderableUnit.team.teamName;
        }
    }

    /** 当前队伍的槽位标签（例如 “Team 1”）。 */
    public static class TeamName extends LogicString {

        @Override // com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean
        public String readString(OrderableUnit orderableUnit) {
            return orderableUnit.team.getTeamSlotLabel();
        }
    }

    /** 只接受一个字符串参数的包装表达式。 */
    public static class WrappingLogicString extends LogicString {

        /** 解析后的子表达式。 */
        LogicBoolean[] children;

        @Override // com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean
        public void setArgumentsRaw(String str, CustomUnitConfig customUnitConfig, String str2) {
            if (str == null || VariableScope.nullOrMissingString.equals(str)) {
                validateNumberOfArguments(0);
                return;
            }
            ArrayList arguments = StringUtils.splitWithBrackets(str, ",", false);
            validateNumberOfArguments(arguments.size());
            this.children = new LogicBoolean[arguments.size()];
            for (int index = 0; index < arguments.size(); index++) {
                this.children[index] = LogicBooleanLoader.parseBooleanBlock(customUnitConfig, (String) arguments.get(index), false);
                if (this.children == null) {
                    throw new BooleanParseException("Expected non-null argument");
                }
            }
        }

        /** 校验参数个数；派生类可覆盖。 */
        public void validateNumberOfArguments(int argumentCount) {
            if (argumentCount != 1) {
                throw new BooleanParseException("Expected 1 argument");
            }
        }
    }

    /** 返回子表达式的匹配失败原因，用于调试文本。 */
    public static class Debug extends WrappingLogicString {

        @Override // com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean
        public String readString(OrderableUnit orderableUnit) {
            return this.children[0].getMatchFailReasonForPlayer(orderableUnit);
        }
    }

    /**
     * 调试透传：在调试模式下记录一条消息，然后把读取委托给子表达式。
     *
     * <p>只在 {@link GameEngine#isDebugTempMode} 打开时输出，正常游戏不会产生日志。
     */
    public static class DebugPassthrough extends WrappingLogicString {

        public void addMessage(OrderableUnit orderableUnit) {
            GameEngine gameEngine = GameEngine.getInstance();
            if (gameEngine.isGameStarted && gameEngine.isDebugTempMode) {
                String prefix = VariableScope.nullOrMissingString;
                if (orderableUnit != null) {
                    prefix = orderableUnit.getUnitType().getUnitTypeDescriptionShort() + "(" + orderableUnit.objectId + ") ";
                }
                NetworkEngine.showMessageToAll((String) null, prefix + "DebugPassthrough: " + this.children[0].getMatchFailReasonForPlayer(orderableUnit));
            }
        }

        @Override
        // com.corrodinggames.rts.game.units.custom.logicBooleans.LogicString, com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean
        public LogicBoolean.ReturnType getReturnType() {
            return this.children[0].getReturnType();
        }

        @Override
        // com.corrodinggames.rts.game.units.custom.logicBooleans.LogicString, com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean
        public boolean read(OrderableUnit orderableUnit) {
            addMessage(orderableUnit);
            return this.children[0].read(orderableUnit);
        }

        @Override
        // com.corrodinggames.rts.game.units.custom.logicBooleans.LogicString, com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean
        public float readNumber(OrderableUnit orderableUnit) {
            addMessage(orderableUnit);
            return this.children[0].readNumber(orderableUnit);
        }

        @Override // com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean
        public String readString(OrderableUnit orderableUnit) {
            addMessage(orderableUnit);
            return this.children[0].readString(orderableUnit);
        }

        @Override // com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean
        public BaseUnit readUnit(OrderableUnit orderableUnit) {
            addMessage(orderableUnit);
            return this.children[0].readUnit(orderableUnit);
        }
    }

    /** 取子串：{@code Substring(text, start, end)}，下标越界时自动夹到合法范围。 */
    public static class Substring extends LogicString {

        @LogicBoolean.Parameter(required = true, positional = 0)
        public LogicBoolean text;

        @LogicBoolean.Parameter(type = LogicBoolean.ReturnType.number, required = true, positional = 1)
        public LogicBoolean start;

        @LogicBoolean.Parameter(type = LogicBoolean.ReturnType.number, required = true, positional = 2)
        public LogicBoolean end;

        @Override // com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean
        public LogicBoolean validateAndOptimize(String str, String str2, String str3, LogicBooleanLoader.LogicBooleanContext logicBooleanContext, boolean z) {
            if (this.text == null) {
                throw new BooleanParseException("Expected argument text");
            }
            if (this.text.getReturnType() != LogicBoolean.ReturnType.string) {
                this.text = StringCast.createStringCast(this.text);
            }
            return super.validateAndOptimize(str, str2, str3, logicBooleanContext, z);
        }

        @Override // com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean
        public String readString(OrderableUnit orderableUnit) {
            String value = this.text.readString(orderableUnit);
            int startIndex = (int) this.start.readNumber(orderableUnit);
            int endIndex = (int) this.end.readNumber(orderableUnit);
            if (startIndex < 0) {
                startIndex = 0;
            }
            if (endIndex < 0) {
                endIndex = 0;
            }
            if (startIndex > value.length()) {
                startIndex = value.length();
            }
            if (endIndex > value.length()) {
                endIndex = value.length();
            }
            if (endIndex < startIndex) {
                endIndex = startIndex;
            }
            return value.substring(startIndex, endIndex);
        }
    }

    /** 把子串转成小写。 */
    public static class LowerString extends LogicString {

        @LogicBoolean.Parameter(required = true, positional = 0)
        public LogicBoolean text;

        @Override // com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean
        public LogicBoolean validateAndOptimize(String str, String str2, String str3, LogicBooleanLoader.LogicBooleanContext logicBooleanContext, boolean z) {
            if (this.text == null) {
                throw new BooleanParseException("Expected argument text");
            }
            if (this.text.getReturnType() != LogicBoolean.ReturnType.string) {
                throw new BooleanParseException("Expected string argument");
            }
            return super.validateAndOptimize(str, str2, str3, logicBooleanContext, z);
        }

        @Override // com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean
        public String readString(OrderableUnit orderableUnit) {
            return this.text.readString(orderableUnit).toLowerCase(Locale.ROOT);
        }
    }

    /** 把子串转成大写。 */
    public static class UpperString extends LogicString {

        @LogicBoolean.Parameter(required = true, positional = 0)
        public LogicBoolean text;

        @Override // com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean
        public LogicBoolean validateAndOptimize(String str, String str2, String str3, LogicBooleanLoader.LogicBooleanContext logicBooleanContext, boolean z) {
            if (this.text == null) {
                throw new BooleanParseException("Expected argument text");
            }
            if (this.text.getReturnType() != LogicBoolean.ReturnType.string) {
                throw new BooleanParseException("Expected string argument");
            }
            return super.validateAndOptimize(str, str2, str3, logicBooleanContext, z);
        }

        @Override // com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean
        public String readString(OrderableUnit orderableUnit) {
            return this.text.readString(orderableUnit).toUpperCase(Locale.ROOT);
        }
    }

    /**
     * 把任意类型的子表达式转成字符串。
     *
     * <p>数字保留两位小数，单位用 {@link BaseUnit#serialize} 的格式，数组用
     * {@link #arrayToString} 展开；如果子表达式本身就是字符串则直接返回。
     */
    static class StringCast extends LogicString {

        /** 被转换的子表达式。 */
        LogicBoolean child;

        /** 子表达式的原始返回类型，用于选择转换方式。 */
        LogicBoolean.ReturnType sourceType;

        @Override // com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean
        public void setArgumentsRaw(String str, CustomUnitConfig customUnitConfig, String str2) {
            if (str == null || VariableScope.nullOrMissingString.equals(str)) {
                validateNumberOfArguments(0);
                return;
            }
            ArrayList arguments = StringUtils.splitWithBrackets(str, ",", false);
            validateNumberOfArguments(arguments.size());
            this.child = LogicBooleanLoader.parseBooleanBlock(customUnitConfig, (String) arguments.get(0), false);
            if (this.child == null) {
                throw new BooleanParseException("Expected non-null argument");
            }
        }

        public void validateNumberOfArguments(int argumentCount) {
            if (argumentCount != 1) {
                throw new BooleanParseException("Expected 1 argument");
            }
        }

        public static LogicBoolean createStringCast(LogicBoolean logicBoolean) {
            StringCast cast = new StringCast();
            cast.child = logicBoolean;
            return cast.validateAndOptimize("cast", VariableScope.nullOrMissingString, VariableScope.nullOrMissingString, null, false);
        }

        @Override // com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean
        public LogicBoolean validateAndOptimize(String str, String str2, String str3, LogicBooleanLoader.LogicBooleanContext logicBooleanContext, boolean z) {
            this.sourceType = this.child.getReturnType();
            if (this.child instanceof StaticString) {
                return this.child;
            }
            if (this.child instanceof LogicBoolean.StaticBoolean) {
                return new StaticString(readString(null));
            }
            if (this.child instanceof LogicBoolean.StaticValueBoolean) {
                return new StaticString(readString(null));
            }
            return super.validateAndOptimize(str, str2, str3, logicBooleanContext, z);
        }

        @Override // com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean
        public String readString(OrderableUnit orderableUnit) {
            return castToString(this.sourceType, this.child, orderableUnit);
        }

        public static String castToString(LogicBoolean.ReturnType returnType, LogicBoolean logicBoolean, OrderableUnit orderableUnit) {
            if (returnType == LogicBoolean.ReturnType.number) {
                return Utility.padString(logicBoolean.readNumber(orderableUnit), 2);
            }
            if (returnType == LogicBoolean.ReturnType.unit) {
                return BaseUnit.serialize(logicBoolean.readUnit(orderableUnit));
            }
            if (returnType == LogicBoolean.ReturnType.string) {
                return logicBoolean.readString(orderableUnit);
            }
            if (returnType == LogicBoolean.ReturnType.numberArray) {
                return arrayToString(orderableUnit, logicBoolean);
            }
            if (returnType == LogicBoolean.ReturnType.boolArray) {
                return arrayToString(orderableUnit, logicBoolean);
            }
            return logicBoolean.read(orderableUnit) ? "true" : "false";
        }

        /** 数字专用转换：固定两位小数。 */
        public class NumberToStringCast extends StringCast {

            @Override
            // com.corrodinggames.rts.game.units.custom.logicBooleans.LogicString.StringCast, com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean
            public /* bridge */ /* synthetic */ LogicBoolean validateAndOptimize(String str, String str2, String str3, LogicBooleanLoader.LogicBooleanContext logicBooleanContext, boolean z) {
                return super.validateAndOptimize(str, str2, str3, logicBooleanContext, z);
            }

            @Override // com.corrodinggames.rts.game.units.custom.logicBooleans.LogicString.StringCast
            public /* bridge */ /* synthetic */ void validateNumberOfArguments(int i) {
                super.validateNumberOfArguments(i);
            }

            @Override
            // com.corrodinggames.rts.game.units.custom.logicBooleans.LogicString.StringCast, com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean
            public /* bridge */ /* synthetic */ void setArgumentsRaw(String str, CustomUnitConfig customUnitConfig, String str2) {
                super.setArgumentsRaw(str, customUnitConfig, str2);
            }

            @Override
            // com.corrodinggames.rts.game.units.custom.logicBooleans.LogicString.StringCast, com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean
            public String readString(OrderableUnit orderableUnit) {
                return Utility.padString(this.child.readNumber(orderableUnit), 2);
            }
        }
    }

    /**
     * 三元选择：{@code Select(condition, thenValue, elseValue)}。
     *
     * <p>两个分支必须返回同一类型；条件为真时走 {@link #childA}，否则走 {@link #childB}。
     */
    public static class Select extends LogicString {

        /** 两个分支的共同返回类型。 */
        LogicBoolean.ReturnType commonType;

        /** 条件表达式。 */
        LogicBoolean selector;

        /** 条件为真时的分支。 */
        LogicBoolean childA;

        /** 条件为假时的分支。 */
        LogicBoolean childB;

        @Override // com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean
        public void setArgumentsRaw(String str, CustomUnitConfig customUnitConfig, String str2) {
            if (str == null || VariableScope.nullOrMissingString.equals(str)) {
                validateNumberOfArguments(0);
                return;
            }
            ArrayList arguments = StringUtils.splitWithBrackets(str, ",", false);
            validateNumberOfArguments(arguments.size());
            this.selector = LogicBooleanLoader.parseBooleanBlock(customUnitConfig, (String) arguments.get(0), true);
            if (this.selector == null) {
                throw new BooleanParseException("Expected non-null argument");
            }
            this.childA = LogicBooleanLoader.parseBooleanBlock(customUnitConfig, (String) arguments.get(1), false);
            if (this.childA == null) {
                throw new BooleanParseException("Expected non-null argument");
            }
            this.childB = LogicBooleanLoader.parseBooleanBlock(customUnitConfig, (String) arguments.get(2), false);
            if (this.childB == null) {
                throw new BooleanParseException("Expected non-null argument");
            }
            this.commonType = this.childA.getReturnType();
            if (this.commonType != this.childB.getReturnType()) {
                throw new BooleanParseException("Select() expected 2 and 3 argument to be the same type, got: " + this.commonType.name() + " and " + this.childB.getReturnType().name());
            }
        }

        public void validateNumberOfArguments(int argumentCount) {
            if (argumentCount != 3) {
                throw new BooleanParseException("Expected 3 arguments");
            }
        }

        @Override
        // com.corrodinggames.rts.game.units.custom.logicBooleans.LogicString, com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean
        public LogicBoolean.ReturnType getReturnType() {
            return this.commonType;
        }

        @Override
        // com.corrodinggames.rts.game.units.custom.logicBooleans.LogicString, com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean
        public String getMatchFailReasonForPlayer(OrderableUnit orderableUnit) {
            return "(selector if:(" + this.selector.getMatchFailReasonForPlayer(orderableUnit) + ") then:(" + this.childA.getMatchFailReasonForPlayer(orderableUnit) + ") ) else:(" + this.childB.getMatchFailReasonForPlayer(orderableUnit) + ") )";
        }

        @Override // com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean
        public String readString(OrderableUnit orderableUnit) {
            if (this.selector.read(orderableUnit)) {
                return this.childA.readString(orderableUnit);
            }
            return this.childB.readString(orderableUnit);
        }

        @Override
        // com.corrodinggames.rts.game.units.custom.logicBooleans.LogicString, com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean
        public boolean read(OrderableUnit orderableUnit) {
            if (this.selector.read(orderableUnit)) {
                return this.childA.read(orderableUnit);
            }
            return this.childB.read(orderableUnit);
        }

        @Override
        // com.corrodinggames.rts.game.units.custom.logicBooleans.LogicString, com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean
        public float readNumber(OrderableUnit orderableUnit) {
            if (this.selector.read(orderableUnit)) {
                return this.childA.readNumber(orderableUnit);
            }
            return this.childB.readNumber(orderableUnit);
        }

        @Override // com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean
        public BaseUnit readUnit(OrderableUnit orderableUnit) {
            if (this.selector.read(orderableUnit)) {
                return this.childA.readUnit(orderableUnit);
            }
            return this.childB.readUnit(orderableUnit);
        }
    }

    /**
     * 把数组表达式展开成 {@code [a,b,c]} 形式的调试文本。
     *
     * <p>最多展开 13 个元素，超出部分用 {@code ,...} 省略。
     */
    public static String arrayToString(OrderableUnit orderableUnit, LogicBoolean logicBoolean) {
        int arraySize = logicBoolean.getArraySize(orderableUnit);
        String result = "[";
        int index = 0;
        while (true) {
            if (index >= arraySize) {
                break;
            }
            if (index > 12) {
                result = result + ",...";
                break;
            }
            if (index != 0) {
                result = result + ",";
            }
            LogicBoolean arrayElement = logicBoolean.readArrayElement(orderableUnit, index);
            if (arrayElement != null) {
                result = result + arrayElement.valueToStringDebug(orderableUnit);
            }
            index++;
        }
        return result + "]";
    }

    /** 返回数组类型的摘要，例如 {@code number[8]}。 */
    public static String arraySummaryToString(OrderableUnit orderableUnit, LogicBoolean logicBoolean) {
        return LogicBoolean.ReturnType.toUserString(LogicBoolean.ReturnType.getArrayBaseType(logicBoolean.getReturnType())) + "[" + logicBoolean.getArraySize(orderableUnit) + "]";
    }
}
