package com.corrodinggames.rts.game.units.custom.price;

import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.custom.ConfigParseException;
import com.corrodinggames.rts.game.units.custom.CustomUnitConfig;
import com.corrodinggames.rts.game.units.custom.condition.StoredResourceEntry;
import com.corrodinggames.rts.game.units.custom.condition.StoredResources;
import com.corrodinggames.rts.game.units.custom.condition.resources.Resource;
import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.network.GameInputStream;
import com.corrodinggames.rts.gameFramework.network.GameOutputStream;
import com.corrodinggames.rts.gameFramework.network.LagHidingManager;
import com.corrodinggames.rts.gameFramework.ui.TextRenderQueue;
import com.corrodinggames.rts.gameFramework.utility.IniFile;
import io.github.rwx.render.canvas.ArgbColor;

import java.io.IOException;

/**
 * 一个"价格"：建造/动作/回收时要付的整套资源。
 *
 * <p>价格由五类基础资源 + 两类标记组成：
 * <table border="1">
 *   <tr><th>字段</th><th>含义</th><th>配置键</th></tr>
 *   <tr><td>{@code b}</td><td>金钱（整数）</td><td>{@code credits=}（默认）</td></tr>
 *   <tr><td>{@code c}</td><td>能量</td><td>{@code energy=}</td></tr>
 *   <tr><td>{@code d}</td><td>血量（用血建造，例如自爆兵）</td><td>{@code hp=}</td></tr>
 *   <tr><td>{@code e}</td><td>护盾</td><td>{@code shield=}</td></tr>
 *   <tr><td>{@code f}</td><td>弹药</td><td>{@code ammo=}</td></tr>
 *   <tr><td>{@code k}</td><td>mod 自定义资源包</td><td>任意自定义资源名</td></tr>
 *   <tr><td>{@code g}/{@code h}</td><td>支付时置位/清除的 unitFlags 掩码</td><td>{@code setFlag=} / {@code unsetFlag=}</td></tr>
 *   <tr><td>{@code i}/{@code j}</td><td>要求已置位/未置位的 unitFlags</td><td>{@code hasFlag=} / {@code hasMissingFlag=}</td></tr>
 * </table>
 *
 * <p>字段名 `b..k` 是反编译产物的短名，**全部是 public 且被大量调用点直接读写**，
 * 本文件只在注释里给它们建立语义映射，名字一律不改。
 *
 * <p>几个反复出现的套路：
 * <ul>
 *   <li>{@code this.k == m}：表示"没有自定义资源"，用 {@link #m} 这个静态空对象做哨兵，
 *       避免到处判 null（{@link StoredResources#c()} 表示"是空的"）；</li>
 *   <li>{@code this == a}：零价格单例，任何"没配价格"的地方都返回它；</li>
 *   <li>「LagHiding」一组方法（{@code c/d/e(BaseUnit, boolean)}）是给延迟隐藏用的快照版收支。</li>
 * </ul>
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.d.b */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/d/b.class */
public class UnitPrice extends PriceCondition implements Comparable<UnitPrice> {

    // ==================== 一、字段 ====================

    /** 金钱 */
    public int b;

    /** 能量 */
    public float c;

    /** 血量 */
    public float d;

    /** 护盾 */
    public float e;

    /** 弹药 */
    public int f;

    /** 支付时置位的 unitFlags 掩码 */
    public int g;

    /** 支付时清除的 unitFlags 掩码 */
    public int h;

    /** 要求已置位的 unitFlags（全部满足） */
    public int i;

    /** 要求未置位的 unitFlags（任一存在则不可用） */
    public int j;

    /** 自定义资源包；默认指向静态空包 {@link #m} 作为"无自定义资源"的哨兵 */
    public StoredResources k = m;

    /** 静态空资源包（哨兵；调用 {@code c()} 判空，而不是判 null） */
    private static final StoredResources m = new StoredResources().lock();

    /** 零价格单例：所有"没有价格"的场合都复用它 */
    public static final UnitPrice a = ofCredits(0);

    /** 价格文字颜色：买得起时用深绿 */
    static final int l = ArgbColor.a(255, 0, 100, 0);

    // ==================== 二、取值与算术 ====================

    /** 金钱价格（不含自定义资源折算） */
    public int getCredits() {
        return this.b;
    }

    /**
     * 金钱价格，并把自定义资源按 {@code 资源.兑换率() × 数量} 折成金钱加进去
     * （用于"这个价格大概值多少钱"的比较与排序）。
     */
    public int getTotalCreditValue() {
        if (this.k == m) {
            return this.b;
        }
        int total = this.b;
        int size = this.k.b.size;
        Object[] entries = this.k.b.backingArray();
        for (int index = 0; index < size; index++) {
            StoredResourceEntry entry = (StoredResourceEntry) entries[index];
            if (entry.b > 0.0d) {
                float rate = entry.a.b();
                if (rate != 0.0f) {
                    total += (int) (((double) rate) * entry.b);
                }
            }
        }
        return total;
    }

    /** 价格相加（标志位不相加；自定义资源两侧都空时结果仍是空哨兵） */
    public static UnitPrice add(UnitPrice first, UnitPrice second) {
        UnitPrice sum = new UnitPrice();
        sum.b = first.b + second.b;
        sum.c = first.c + second.c;
        sum.d = first.d + second.d;
        sum.e = first.e + second.e;
        sum.f = first.f + second.f;
        if (!first.k.isEmpty() || !second.k.isEmpty()) {
            sum.k = StoredResources.sum(first.k, second.k);
        }
        return sum;
    }

    /** 价格按比例缩放（金钱与弹药取整后截断，其余保留小数） */
    public static UnitPrice scale(UnitPrice price, float scale) {
        UnitPrice scaled = new UnitPrice();
        scaled.b = (int) (price.b * scale);
        scaled.c = price.c * scale;
        scaled.d = price.d * scale;
        scaled.e = price.e * scale;
        scaled.f = (int) (price.f * scale);
        if (!price.k.isEmpty()) {
            scaled.k = StoredResources.scaled(price.k, scale);
        }
        return scaled;
    }

    /** 只含金钱的价格 */
    public static UnitPrice ofCredits(int credits) {
        UnitPrice price = new UnitPrice();
        price.b = credits;
        return price;
    }

    // ==================== 三、从 ini 解析 ====================

    /**
     * 从配置读价格。
     * @param allowMissing 注意原版语义与直觉相反：该值为 <b>false</b> 时缺键会抛 RuntimeException，
     *                     为 true 时缺键返回零价单例（调用方在本仓库里都传 true 以外的语义化常量，保留原判断）
     */
    public static UnitPrice parsePriceFromIni(CustomUnitConfig customUnitConfig, IniFile iniFile, String section, String key, boolean allowMissing) throws ConfigParseException {
        String raw = iniFile.getString(section, key, (String) null);
        if (raw == null && !allowMissing) {
            throw new RuntimeException("Could not find " + key + " in configuration file under:" + section);
        }
        try {
            return parsePrice(customUnitConfig, raw);
        } catch (ConfigParseException e) {
            throw new ConfigParseException("[" + section + "]" + key + ": " + e.getMessage());
        }
    }

    /**
     * 同上，但缺失时返回调用方给的默认价格。
     * 注意：它调用的是 {@link #b(CustomUnitConfig, String)}（允许弹药），
     * 与下面 {@link #b(CustomUnitConfig, IniFile, String, String, UnitPrice)} 的"禁止弹药"版本不同。
     */
    public static UnitPrice parsePriceFromIniOrDefault(CustomUnitConfig customUnitConfig, IniFile iniFile, String section, String key, UnitPrice defaultValue) throws ConfigParseException {
        String raw = iniFile.getString(section, key, (String) null);
        if (raw == null) {
            return defaultValue;
        }
        try {
            return parsePrice(customUnitConfig, raw);
        } catch (ConfigParseException e) {
            throw new ConfigParseException("[" + section + "]" + key + ": " + e.getMessage());
        }
    }

    /** 同上，但走"不允许弹药"的 {@link #a(CustomUnitConfig, String)}（流式价格用） */
    public static UnitPrice parseStreamingPriceOrDefault(CustomUnitConfig customUnitConfig, IniFile iniFile, String section, String key, UnitPrice defaultValue) throws ConfigParseException {
        String raw = iniFile.getString(section, key, (String) null);
        if (raw == null) {
            return defaultValue;
        }
        try {
            return parseStreamingPrice(customUnitConfig, raw);
        } catch (ConfigParseException e) {
            throw new ConfigParseException("[" + section + "]" + key + ": " + e.getMessage());
        }
    }

    /** 单个标志位 id 必须在 0..31（用 int 存 32 位掩码） */
    public static void validateFlagId(int flagId) throws ConfigParseException {
        if (flagId < 0 || flagId > 31) {
            throw new ConfigParseException("Flag id must be between 0-31 (is:" + flagId + ")");
        }
    }

    /**
     * 把 {@code "3"} 或 {@code "2-5"} 解析成位掩码并叠加到 {@code currentMask}。
     * 区间两端都必须合法且 end ≥ start。
     * <p>注意 1 &lt;&lt; 31 会让掩码变成负数，原版允许（id 上界就是 31），保留。
     */
    public static int parseFlagMask(int currentMask, String spec) throws ConfigParseException {
        if (spec.contains("-")) {
            String[] parts = Utility.splitByChar(spec, '-');
            if (parts.length != 2) {
                throw new ConfigParseException("Unexpected flag id: " + spec);
            }
            int start = Integer.parseInt(parts[0]);
            int end = Integer.parseInt(parts[1]);
            validateFlagId(start);
            validateFlagId(end);
            if (end < start) {
                throw new ConfigParseException("end<start in flag id: " + spec);
            }
            for (int flagId = start; flagId <= end; flagId++) {
                currentMask |= 1 << flagId;
            }
            return currentMask;
        }
        int flagId = Integer.parseInt(spec);
        validateFlagId(flagId);
        return currentMask | (1 << flagId);
    }

    /** 解析"流式价格"（持续消耗，逐 tick 扣）：不支持弹药 */
    public static UnitPrice parseStreamingPrice(CustomUnitConfig customUnitConfig, String raw) throws ConfigParseException {
        UnitPrice price = parsePrice(customUnitConfig, raw);
        if (price != null && price.f != 0) {
            throw new ConfigParseException("Ammo not supported on streaming price:" + raw);
        }
        return price;
    }

    /**
     * 完整解析价格字符串。
     *
     * <p>格式：逗号或竖线分隔多项，每项 {@code 键=值} 或 {@code 键:值}；只写值则视为 {@code credits}。
     * 例：{@code "100, energy=20, hasFlag=3-5, ore|50"}。
     * 未知键名会当作用户自定义资源去查；仍查不到则报错。
     * 解析完会规范化资源包，并对"什么都没配"的价格返回零价单例。
     */
    public static UnitPrice parsePrice(CustomUnitConfig customUnitConfig, String raw) throws ConfigParseException {
        String priceType;
        String priceValue;
        if (raw == null) {
            return a;
        }
        UnitPrice price = new UnitPrice();
        for (String item : raw.split(",|\\|")) {
            String trimmed = item.trim();
            if (trimmed.equals(VariableScope.nullOrMissingString)) {
                continue;
            }
            String[] parts = trimmed.split("=|:");
            if (parts.length == 1) {
                // 只写了数值 → credits
                priceType = "credits";
                priceValue = parts[0];
            } else if (parts.length == 2) {
                priceType = parts[0].trim();
                priceValue = parts[1].trim();
            } else {
                throw new ConfigParseException("Unknown price format:" + raw);
            }
            try {
                if (priceType.equals("credits")) {
                    price.b = Integer.parseInt(priceValue);
                } else if (priceType.equals("energy")) {
                    price.c = Float.parseFloat(priceValue);
                } else if (priceType.equals("hp")) {
                    price.d = Float.parseFloat(priceValue);
                } else if (priceType.equals("shield")) {
                    price.e = Float.parseFloat(priceValue);
                } else if (priceType.equals("ammo")) {
                    price.f = Integer.parseInt(priceValue);
                } else if (priceType.equals("hasFlag")) {
                    price.i = parseFlagMask(price.i, priceValue);
                } else if (priceType.equals("hasMissingFlag")) {
                    price.j = parseFlagMask(price.j, priceValue);
                } else if (priceType.equals("setFlag")) {
                    price.g = parseFlagMask(price.g, priceValue);
                } else if (priceType.equals("unsetFlag")) {
                    price.h = parseFlagMask(price.h, priceValue);
                } else {
                    Resource customResource = customUnitConfig.findCustomResourceInList(priceType);
                    if (customResource != null) {
                        float amount = Float.parseFloat(priceValue);
                        if (price.k == m) {
                            price.k = new StoredResources();
                        }
                        price.k.setAmount(customResource, amount);
                    } else {
                        throw new ConfigParseException("Unknown price type:" + priceType);
                    }
                }
            } catch (NumberFormatException e) {
                e.printStackTrace();
                String message = "Bad price number:" + priceValue + " in " + raw;
                if (0 != 0) {
                    // 原版恒假分支：曾用于给"期望整数"的键补提示
                    message = message + " (Hint: A whole number was expected)";
                }
                throw new ConfigParseException(message);
            }
        }
        if (price.k != m) {
            price.k.lock(); // 锁定资源包（此后只读）
        }
        if (!price.hasAnyConfig()) {
            return a; // 全零 → 复用一个共享的零价格
        }
        return price;
    }

    // ==================== 四、可支付性判定 ====================

    /**
     * 用当前资源最多能付几次这个价格（用于"批量建造上限"）。
     * 返回 9999 表示不受限制；标志位条件不满足时返回 0。
     *
     * @param ignoreCredits true 时跳过金钱检查（例如"钱已经付过"
     */
    public int getMaxAffordableCount(BaseUnit baseUnit, boolean ignoreCredits) {
        int maxCount = 9999;
        if (!ignoreCredits && this.b > 0) {
            maxCount = Utility.min(9999, (int) (baseUnit.team.credits / ((double) this.b)));
        }
        if (this.c > 0.0f) {
            maxCount = Utility.min(maxCount, (int) (baseUnit.currentEnergy / this.c));
        }
        if (this.d > 0.0f) {
            maxCount = Utility.min(maxCount, (int) (baseUnit.currentHealth / this.d));
        }
        if (this.e > 0.0f) {
            maxCount = Utility.min(maxCount, (int) (baseUnit.shield / this.e));
        }
        if (this.f > 0) {
            maxCount = Utility.min(maxCount, baseUnit.ammo / this.f);
        }
        if (!this.k.isEmpty()) {
            maxCount = Utility.min(maxCount, StoredResources.getMaxAffordableCount(this.k, baseUnit));
        }
        if (!areFlagConditionsMet(baseUnit)) {
            maxCount = 0; // 标志位要求不满足
        }
        return maxCount;
    }

    /** 能否支付 {@code scale} 份（比例支付/持续扣费用） */
    @Override // com.corrodinggames.rts.game.units.custom.price.PriceCondition
    public boolean canAfford(BaseUnit baseUnit, double scale) {
        if (this.b > 0 && !baseUnit.team.hasCredits(((double) this.b) * scale)) {
            return false;
        }
        if (this.c > 0.0f && baseUnit.currentEnergy < ((double) this.c) * scale) {
            return false;
        }
        if (this.d > 0.0f && baseUnit.currentHealth < ((double) this.d) * scale) {
            return false;
        }
        if (this.e > 0.0f && baseUnit.shield < ((double) this.e) * scale) {
            return false;
        }
        if ((this.f > 0 && baseUnit.ammo < ((double) this.f) * scale) || !areFlagConditionsMet(baseUnit)) {
            return false;
        }
        if (!this.k.isEmpty() && !StoredResources.canAfford(this.k, baseUnit, scale)) {
            return false;
        }
        return true;
    }

    /** 能否支付一份 */
    @Override // com.corrodinggames.rts.game.units.custom.price.PriceCondition
    public boolean canAfford(BaseUnit baseUnit) {
        if (this.b > 0 && !baseUnit.team.hasCredits(this.b)) {
            return false;
        }
        if (this.c > 0.0f && baseUnit.currentEnergy < this.c) {
            return false;
        }
        if (this.d > 0.0f && baseUnit.currentHealth < this.d) {
            return false;
        }
        if (this.e > 0.0f && baseUnit.shield < this.e) {
            return false;
        }
        if ((this.f > 0 && baseUnit.ammo < this.f) || !areFlagConditionsMet(baseUnit)) {
            return false;
        }
        if (!this.k.isEmpty() && !StoredResources.canAfford(this.k, baseUnit)) {
            return false;
        }
        return true;
    }

    /** {@code payer} 的资源是否够替 {@code target} 出这份钱（只查自定义资源部分） */
    public boolean canPayFor(BaseUnit payer, BaseUnit target) {
        boolean enough = false;
        if (!this.k.isEmpty() && StoredResources.transfer(this.k, payer, target)) {
            enough = true;
        }
        return enough;
    }

    // ==================== 五、支付 / 退还 ====================

    /** 把所有资源夹到合法区间（扣费后可能出现负数）；必须在每次收支后调用 */
    public static void clampResources(BaseUnit baseUnit) {
        if (baseUnit.currentEnergy < 0.0f) {
            baseUnit.currentEnergy = 0.0f;
        }
        if (baseUnit.currentEnergy > baseUnit.getMaxEnergy()) {
            baseUnit.currentEnergy = baseUnit.getMaxEnergy();
        }
        if (baseUnit.shield < 0.0f) {
            baseUnit.shield = 0.0f;
        }
        if (baseUnit.shield > baseUnit.unitEnergyMax) {
            baseUnit.shield = baseUnit.unitEnergyMax;
        }
        if (baseUnit.currentHealth > baseUnit.maxHealth) {
            baseUnit.currentHealth = baseUnit.maxHealth;
        }
        if (baseUnit.ammo < 0) {
            baseUnit.ammo = 0;
        }
    }

    /** 把 setFlag/unsetFlag 作用到单位的 unitFlags 上 */
    public void applyFlagChanges(BaseUnit baseUnit) {
        if (this.h != 0) {
            baseUnit.unitFlags &= this.h ^ (-1); // 清位
        }
        if (this.g != 0) {
            baseUnit.unitFlags |= this.g;        // 置位
        }
    }

    /** 只计算"支付后旗帜会变成什么"（不改单位） */
    public int computeFlagsAfterPayment(int flags) {
        if (this.h != 0) {
            flags &= this.h ^ (-1);
        }
        if (this.g != 0) {
            flags |= this.g;
        }
        return flags;
    }

    /** 单个位测试（{@code i2} 是位号） */
    public static boolean isFlagSet(int flags, int bitIndex) {
        return (flags & (1 << bitIndex)) != 0;
    }

    /** 标志位条件：hasFlag 必须全有，hasMissingFlag 必须全无 */
    public boolean areFlagConditionsMet(BaseUnit baseUnit) {
        if (this.i != 0 && !hasAllFlags(baseUnit.unitFlags, this.i)) {
            return false;
        }
        if (this.j != 0 && hasAnyFlag(baseUnit.unitFlags, this.j)) {
            return false;
        }
        return true;
    }

    /** 掩码是否全部置位 */
    public static boolean hasAllFlags(int flags, int mask) {
        return (mask & flags) == mask;
    }

    /** 掩码是否任一置位 */
    public static boolean hasAnyFlag(int flags, int mask) {
        return (mask & flags) != 0;
    }

    /** 全额支付一份 */
    @Override // com.corrodinggames.rts.game.units.custom.price.PriceCondition
    public void pay(BaseUnit baseUnit) {
        baseUnit.team.credits -= (double) this.b;
        baseUnit.currentEnergy -= this.c;
        baseUnit.currentHealth -= this.d;
        baseUnit.shield -= this.e;
        baseUnit.ammo -= this.f;
        applyFlagChanges(baseUnit);
        if (!this.k.isEmpty()) {
            StoredResources.deductFromUnit(this.k, baseUnit);
        }
        clampResources(baseUnit);
    }

    /** 按比例支付（持续消耗：每 tick 扣一小份） */
    @Override // com.corrodinggames.rts.game.units.custom.price.PriceCondition
    public void pay(BaseUnit baseUnit, double scale) {
        baseUnit.team.credits -= ((double) this.b) * scale;
        baseUnit.currentEnergy = (float) (((double) baseUnit.currentEnergy) - (((double) this.c) * scale));
        baseUnit.currentHealth = (float) (((double) baseUnit.currentHealth) - (((double) this.d) * scale));
        baseUnit.shield = (float) (((double) baseUnit.shield) - (((double) this.e) * scale));
        baseUnit.ammo = (int) (((double) baseUnit.ammo) - (((double) this.f) * scale));
        applyFlagChanges(baseUnit);
        if (!this.k.isEmpty()) {
            StoredResources.deductFromUnit(this.k, baseUnit, scale);
        }
        clampResources(baseUnit);
    }

    /**
     * 退还一份（取消建造/回收时调用）。
     * 金钱部分走 {@code team.b()}（带积分/上限修正），其余直接加回。
     */
    public void refund(BaseUnit baseUnit) {
        if (this.b > 0) {
            baseUnit.team.addIncome(this.b);
        } else {
            baseUnit.team.credits += (double) this.b;
        }
        baseUnit.currentEnergy += this.c;
        baseUnit.currentHealth += this.d;
        baseUnit.shield += this.e;
        baseUnit.ammo += this.f;
        applyFlagChanges(baseUnit);
        if (!this.k.isEmpty()) {
            StoredResources.addToUnit(this.k, baseUnit);
        }
        clampResources(baseUnit);
    }

    /** 无条件退还（不经过 team.b()，用于净损失补偿） */
    public void refundUnconditional(BaseUnit baseUnit) {
        baseUnit.team.credits += (double) this.b;
        baseUnit.currentEnergy += this.c;
        baseUnit.currentHealth += this.d;
        baseUnit.shield += this.e;
        baseUnit.ammo += this.f;
        applyFlagChanges(baseUnit);
        if (!this.k.isEmpty()) {
            StoredResources.addToUnit(this.k, baseUnit);
        }
        clampResources(baseUnit);
    }

    /** 按比例退还；{@code refundCredits} 为 false 时金钱不退（只退其它资源） */
    public void refund(BaseUnit baseUnit, double scale, boolean refundCredits) {
        if (refundCredits) {
            baseUnit.team.credits += ((double) this.b) * scale;
        }
        baseUnit.currentEnergy = (float) (((double) baseUnit.currentEnergy) + (((double) this.c) * scale));
        baseUnit.currentHealth = (float) (((double) baseUnit.currentHealth) + (((double) this.d) * scale));
        baseUnit.shield = (float) (((double) baseUnit.shield) + (((double) this.e) * scale));
        baseUnit.ammo = (int) (((double) baseUnit.ammo) + (((double) this.f) * scale));
        applyFlagChanges(baseUnit);
        if (!this.k.isEmpty()) {
            StoredResources.addToUnit(this.k, baseUnit, scale);
        }
        clampResources(baseUnit);
    }

    // ==================== 六、形态判定 ====================

    /** 是否"无成本"（只含资源部分；标志位不计） */
    public boolean isFree() {
        if (this == a) {
            return true;
        }
        if (this.b != 0 || this.c != 0.0f || this.d != 0.0f || this.e != 0.0f || this.f != 0 || !this.k.isEmpty()) {
            return false;
        }
        return true;
    }

    /** 是否有任何配置（含标志位与自定义资源）；零价单例返回 false */
    public boolean hasAnyConfig() {
        if (this == a) {
            return false;
        }
        if (this.b != 0 || this.c != 0.0f || this.d != 0.0f || this.e != 0.0f || this.f != 0
                || this.g != 0 || this.h != 0 || this.i != 0 || this.j != 0 || !this.k.isEmpty()) {
            return true;
        }
        return false;
    }

    /** 是否需要实际扣除资源（不看标志位、不看自定义资源） */
    public boolean needsResourceDeduction() {
        if (this == a) {
            return false;
        }
        if (this.b != 0 || this.c != 0.0f || this.d != 0.0f || this.e != 0.0f || this.f != 0
                || this.g != 0 || this.h != 0) {
            return true;
        }
        return false;
    }

    // ==================== 七、显示 ====================

    /** 价格转文本（用于 UI 提示与调试） */
    public String formatPriceText(boolean lineBreak, boolean showSecondary, int maxItems, boolean colored) {
        TextRenderQueue textRenderQueue = new TextRenderQueue();
        renderPriceText(textRenderQueue, lineBreak, showSecondary, maxItems, colored);
        return textRenderQueue.getText();
    }

    /** 带单位上下文的版本（能判断"钱够不够"从而标红） */
    public void renderPriceTextWithUnit(TextRenderQueue textRenderQueue, boolean lineBreak, boolean showSecondary, int maxItems, boolean colored, BaseUnit baseUnit, int missingColor) {
        renderPriceTextInternal(textRenderQueue, lineBreak, showSecondary, maxItems, colored, baseUnit, missingColor);
    }

    /** 不带单位上下文：internalMissingColor 传 0（不会被用到） */
    private void renderPriceText(TextRenderQueue textRenderQueue, boolean lineBreak, boolean showSecondary, int maxItems, boolean colored) {
        renderPriceTextInternal(textRenderQueue, lineBreak, showSecondary, maxItems, colored, null, 0);
    }

    /**
     * 真正的拼装：
     * 金钱总是显示（能判断时按"够/不够"上色），能量/血量/护盾/弹药只在 {@code showSecondary} 时显示，
     * 最后交给自定义资源包补齐剩余条目，再裁掉末尾多余的分隔符。
     *
     * @param maxItems 最多显示几项（0 表示该项不显示）
     */
    private void renderPriceTextInternal(TextRenderQueue textRenderQueue, boolean lineBreak, boolean showSecondary, int maxItems, boolean colored, BaseUnit baseUnit, int missingColor) {
        String separator;
        if (lineBreak) {
            separator = "\n";
        } else {
            separator = " | ";
        }
        int shown = 0;
        if (this.b > 0 && 0 < maxItems) {
            int color = l;
            if (baseUnit != null && baseUnit.team.credits < this.b) {
                color = missingColor; // 买不起：用调用方给的警示色
            }
            textRenderQueue.addColoredTextWithColor("$" + this.b + separator, color);
            shown = 0 + 1;
        }
        if (showSecondary) {
            if (this.c > 0.0f && shown < maxItems) {
                textRenderQueue.addText(Utility.padString(this.c) + " energy" + separator);
                shown++;
            }
            if (this.d > 0.0f && shown < maxItems) {
                textRenderQueue.addText(Utility.padString(this.d) + " hp" + separator);
                shown++;
            }
            if (this.e > 0.0f && shown < maxItems) {
                textRenderQueue.addText(Utility.padString(this.e) + " shield" + separator);
                shown++;
            }
            if (this.f > 0 && shown < maxItems) {
                textRenderQueue.addText(Utility.padString(this.f) + " ammo" + separator);
                shown++;
            }
        }
        if (!this.k.isEmpty()) {
            this.k.renderText(textRenderQueue, lineBreak, showSecondary, maxItems - shown, colored, false, baseUnit, missingColor);
        }
        textRenderQueue.trimLastTextSuffix(separator);
    }

    /**
     * 计算"还差多少"的价格：把当前付不起的部分差额做成一个新价格返回
     * （金钱差额 + 自定义资源差额）。用给 AI/提示显示"缺哪些资源"。
     */
    public UnitPrice computeMissingPrice(BaseUnit baseUnit) {
        UnitPrice missing = new UnitPrice();
        if (this.b > 0 && baseUnit.team.credits < this.b) {
            missing.b = this.b - ((int) baseUnit.team.credits);
        }
        if (!this.k.isEmpty()) {
            missing.k = this.k.computeMissing(baseUnit);
        }
        return missing;
    }

    /**
     * 缺料文本（例如 {@code "credits, ore"}）；全部付得起时返回 null。
     *
     * @param maxItems 最多列几项；{@code needsSomething} 参与是否追加逗号（原版逻辑）
     */
    public String formatMissingResources(BaseUnit baseUnit, int maxItems, boolean needsSomething) {
        String missingResourceText;
        String result = null;
        if (this.b > 0 && 0 < maxItems && baseUnit.team.credits < this.b) {
            if (0 == 0) {
                result = VariableScope.nullOrMissingString; // 原版恒真分支：仅用于初始化
            }
            result = result + "credits, ";
            int count = 0 + 1;
        }
        if (!this.k.isEmpty() && (missingResourceText = this.k.formatMissing(baseUnit, ", ", maxItems, needsSomething)) != null) {
            if (result == null) {
                result = VariableScope.nullOrMissingString;
            }
            result = result + missingResourceText;
        }
        if (result != null) {
            return Utility.removeSuffix(result, ", ");
        }
        return null;
    }

    /** 排序只比较金钱（其它资源与标志位不参与） */
    @Override // java.lang.Comparable
    /* JADX INFO: renamed from: a, reason: merged with bridge method [inline-methods] */
    public int compareTo(UnitPrice unitPrice) {
        return this.b - unitPrice.b;
    }

    // ==================== 八、序列化 ====================

    /** 可空序列化：先写"是否存在" */
    public static void writeNullablePrice(GameOutputStream gameOutputStream, UnitPrice unitPrice) throws IOException {
        gameOutputStream.writeBoolean(unitPrice != null);
        if (unitPrice != null) {
            unitPrice.a(gameOutputStream);
        }
    }

    /**
     * 写出：一个标志字节 + 金钱，再按标志决定是否写附加字段。
     * <pre>
     *   bit0：有次级资源（energy/hp/shield/ammo）或标志位
     *   bit1：有自定义资源包
     * </pre>
     * 这样"只有金钱"的价格只占 5 个字节，联机时节省带宽。
     */
    public void a(GameOutputStream gameOutputStream) throws IOException {
        boolean hasExtra = false;
        boolean hasCustomResources = false;
        if (this.c != 0.0f || this.d != 0.0f || this.e != 0.0f || this.f != 0) {
            hasExtra = true;
        }
        if (this.g != 0 || this.h != 0 || this.i != 0 || this.j != 0) {
            hasExtra = true; // 注意：原版把标志位也归到 bit0 里（与上面第一个判断共享同一个标志）
        }
        if (!this.k.isEmpty()) {
            hasCustomResources = true;
        }
        byte flags = 0;
        if (hasExtra) {
            flags = (byte) (0 | 1);
        }
        if (hasCustomResources) {
            flags = (byte) (flags | 2);
        }
        gameOutputStream.writeByte(flags);
        gameOutputStream.writeInt(this.b);
        if (hasExtra) {
            gameOutputStream.writeFloat(this.c);
            gameOutputStream.writeFloat(this.d);
            gameOutputStream.writeFloat(this.e);
            gameOutputStream.writeInt(this.f);
            gameOutputStream.writeInt(this.g);
            gameOutputStream.writeInt(this.h);
            gameOutputStream.writeInt(this.i);
            gameOutputStream.writeInt(this.j);
        }
        if (hasCustomResources) {
            this.k.write(gameOutputStream);
        }
    }

    /** 可空读取：null 价格 */
    public static UnitPrice a(GameInputStream gameInputStream) throws IOException {
        if (gameInputStream.readBoolean()) {
            return readPrice(gameInputStream);
        }
        return null;
    }

    /** 读取，按标志字节还原 */
    public static UnitPrice readPrice(GameInputStream gameInputStream) throws IOException {
        UnitPrice unitPrice = new UnitPrice();
        byte flags = gameInputStream.readByte();
        boolean hasExtra = hasAllFlags(flags, 1);
        boolean hasCustomResources = hasAllFlags(flags, 2);
        unitPrice.b = gameInputStream.readInt();
        if (hasExtra) {
            unitPrice.c = gameInputStream.readFloat();
            unitPrice.d = gameInputStream.readFloat();
            unitPrice.e = gameInputStream.readFloat();
            unitPrice.f = gameInputStream.readInt();
            unitPrice.g = gameInputStream.readInt();
            unitPrice.h = gameInputStream.readInt();
            unitPrice.i = gameInputStream.readInt();
            unitPrice.j = gameInputStream.readInt();
        }
        if (hasCustomResources) {
            unitPrice.k = new StoredResources();
            unitPrice.k.read(gameInputStream);
        }
        return unitPrice;
    }

    // ==================== 九、LagHiding（延迟隐藏）版本 ====================

    /** 先从快照判断能否支付，再真正扣除（{@code useSnapshots} 决定是否走快照） */
    public boolean tryPay(BaseUnit baseUnit, boolean useSnapshots) {
        if (canAffordWithSnapshots(baseUnit, useSnapshots)) {
            deductWithSnapshots(baseUnit, useSnapshots);
            return true;
        }
        return false;
    }

    /**
     * 能否支付：先用"含防延迟信用额度的金钱"粗筛，再交给快照或普通判定。
     * 这样等待主机的玩家也能立刻下单（钱可能还在路上）。
     */
    public boolean canAffordWithSnapshots(BaseUnit baseUnit, boolean useSnapshots) {
        if (this.b > 0 && !baseUnit.team.hasCreditsIncludingAntiLagCredit(this.b)) {
            return false;
        }
        if (useSnapshots) {
            return LagHidingManager.canAffordWithSnapshots(baseUnit, this);
        }
        return canAfford(baseUnit);
    }

    /**
     * 扣款。
     * <p><b>原版怪癖</b>：这里扣的是 {@code team.energy}（而不是 {@code credits}），
     * 并把 {@code teamUnitCount} 置 0 强制重算；这是"扣钱"与"扣电"字段混用的历史遗留，
     * 与 {@link #e(BaseUnit, boolean)} 成对，改动会让经济失衡，故保留。
     */
    public void deductWithSnapshots(BaseUnit baseUnit, boolean useSnapshots) {
        baseUnit.team.energy -= (double) this.b;
        baseUnit.team.teamUnitCount = 0;
        if (useSnapshots) {
            LagHidingManager.addResourcesToSnapshot(baseUnit, this);
        }
    }

    /** 退回上面那笔"扣款"（同样操作 energy） */
    public void refundWithSnapshots(BaseUnit baseUnit, boolean useSnapshots) {
        baseUnit.team.energy += (double) this.b;
        baseUnit.team.teamUnitCount = 0;
        if (useSnapshots) {
            LagHidingManager.removeResourcesFromSnapshot(baseUnit, this);
        }
    }

    // ==================== 十、价格比较 ====================

    /** 价格相等（允许 null 语义：两边同一对象/都为 null 视为相等） */
    public static boolean arePricesEqual(UnitPrice first, UnitPrice second) {
        if (second == first) {
            return true;
        }
        if (second == null || first == null) {
            return false;
        }
        return second.isStructurallyEqual(first);
    }

    /**
     * 结构相等：比较金钱、血量、护盾、弹药与"有无自定义资源"，再比较资源内容。
     * 注意**不比能量 {@code c}** 与标志位 —— 原版如此，保留。
     */
    public boolean isStructurallyEqual(UnitPrice unitPrice) {
        if (this.b != unitPrice.b || this.d != unitPrice.d || this.e != unitPrice.e || this.f != unitPrice.f
                || this.k.isEmpty() != unitPrice.k.isEmpty()) {
            return false;
        }
        if (!this.k.isEmpty() && !unitPrice.k.isEmpty() && !this.k.contentEquals(unitPrice.k)) {
            return false;
        }
        return true;
    }

    /** 两个价格是否有"重叠的成本项"（用于合并显示/判断能否互相替代） */
    public boolean hasOverlappingCosts(UnitPrice unitPrice) {
        if (this.b > 0 && unitPrice.b > 0) {
            return true;
        }
        if (this.d > 0.0f && unitPrice.d > 0.0f) {
            return true;
        }
        if (this.e > 0.0f && unitPrice.e > 0.0f) {
            return true;
        }
        if (this.f > 0 && unitPrice.f > 0) {
            return true;
        }
        if (!this.k.isEmpty() && !unitPrice.k.isEmpty() && this.k.hasOverlappingResources(unitPrice.k)) {
            return true;
        }
        return false;
    }
}
