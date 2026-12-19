package com.corrodinggames.rts.game.units.custom.condition;

import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.custom.condition.resources.Resource;
import com.corrodinggames.rts.game.units.custom.price.UnitPrice;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.network.GameInputStream;
import com.corrodinggames.rts.gameFramework.network.GameOutputStream;
import com.corrodinggames.rts.gameFramework.ui.TextRenderQueue;
import com.corrodinggames.rts.gameFramework.utility.FastArrayList;

import java.io.IOException;
import java.util.Collections;

/**
 * 一组"自定义资源 → 数量"的存储。
 *
 * <p>就是 mod 里 {@code price = "100, ore=5"}} 中 {@code ore=5} 那一半的运行时形态。
 * 用于三处：
 * <ul>
 *   <li>价格（{@link UnitPrice#k}）——要付多少；</li>
 *   <li>队伍/单位的资源池（{@code team.getCustomResources()} / {@code unit.getCustomResources()}）——现在有多少；</li>
 *   <li>条件判断与 UI 文本（表达式里读资源、价格行里画图标）。</li>
 * </ul>
 *
 * <p>约定：
 * <ul>
 *   <li>资源分两级作用域：{@link Resource#t} 为真表示"队伍级"，否则"单位级"；</li>
 *   <li>{@link #a} 是全局共享的"空包"，被 {@link #a()} 加了锁（{@link #c} = true），
 *       任何往它里面写的操作都会抛 {@code StoredResources are locked} —— 它只能被读，
 *       这样 {@code UnitPrice.k == StoredResources.a} 才能安全地当"无自定义资源"的哨兵；</li>
 *   <li>所有"往本对象写"的实例方法都先检查锁，再按资源线性查找（数量很少，不值得上 Map）；</li>
 *   <li>大量 {@code static} 重载是"对某个单位/队伍的资源池做批量收支"，参数顺序固定为
 *       {@code (要操作的资源包, 目标单位[, 比例])}。</li>
 * </ul>
 *
 * <p>字段名 {@code a}/{@code b}/{@code c} 是反编译短名，被
 * {@code UnitPrice}、{@code StoredResources} 的调用点直接访问，名字不改。
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.e.f */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/e/f.class */
public final class StoredResources {

    /** 全局共享的空资源包（已锁定，只读）；同时充当"没有自定义资源"的哨兵 */
    public static final StoredResources a = new StoredResources().lock();

    /** 资源条目表（资源 + 数量），线性结构，元素通常 < 8 个 */
    public final FastArrayList<StoredResourceEntry> b = new FastArrayList();

    /** 锁定标志：true 后禁止任何写入（只给静态空包 {@link #a} 用） */
    boolean c;

    // ==================== 一、基础查询 ====================

    /** 加锁并返回自身（只在构造静态空包时用一次链式调用） */
    public StoredResources lock() {
        this.c = true;
        return this;
    }

    /** 清空（不加锁检查：这是唯一一个不检查锁的写方法） */
    public void clear() {
        this.b.clear();
    }

    /**
     * 是否"没有实际数量"：没有条目，或所有条目数量都为 0。
     * 注意这里用 {@code size == 0} 判断而不是 {@code size()}，所以"条目存在但为 0"也算空。
     */
    public boolean isEmpty() {
        if (this.b.size == 0) {
            return true;
        }
        int size = this.b.size;
        Object[] entries = this.b.backingArray();
        for (int index = 0; index < size; index++) {
            if (((StoredResourceEntry) entries[index]).b != 0.0d) {
                return false;
            }
        }
        return true;
    }

    /** 精确查找某资源的数量（同一资源只认第一个条目） */
    public double getAmount(Resource resource) {
        int size = this.b.size;
        Object[] entries = this.b.backingArray();
        for (int index = 0; index < size; index++) {
            StoredResourceEntry entry = (StoredResourceEntry) entries[index];
            if (entry.a == resource) {
                return entry.b;
            }
        }
        return 0.0d;
    }

    /**
     * 模糊查找：把"资源本身"与"它的父资源（{@code v}）"的数量都累加，
     * 因此查父资源会连同所有子资源的数量一起算上（例如"任意矿石"合计）。
     *
     * <p><b>原版怪癖</b>：累加用的是 {@code int} 累加器，再转回 double，
     * 小数数量会被逐步截断成一个整数，亏损修正。保留原样。
     */
    public double getTotalAmount(Resource resource) {
        int size = this.b.size;
        Object[] entries = this.b.backingArray();
        int sum = 0;
        for (int index = 0; index < size; index++) {
            StoredResourceEntry entry = (StoredResourceEntry) entries[index];
            if (entry.a == resource) {
                sum = (int) (((double) sum) + entry.b);
            }
            if (entry.a.v == resource) {
                sum = (int) (((double) sum) + entry.b);
            }
        }
        return sum;
    }

    // ==================== 二、写入（全部受锁保护） ====================

    /** 用另一个资源包整体覆盖本对象 */
    public void copyFrom(StoredResources source) {
        clear();
        addAll(source);
    }

    /** 设置某资源数量（已存在则覆盖，不存在则新增条目） */
    public void setAmount(Resource resource, double amount) {
        if (this.c) {
            throw new RuntimeException("StoredResources are locked");
        }
        int size = this.b.size;
        Object[] entries = this.b.backingArray();
        for (int index = 0; index < size; index++) {
            StoredResourceEntry entry = (StoredResourceEntry) entries[index];
            if (entry.a == resource) {
                entry.b = amount;
                return;
            }
        }
        StoredResourceEntry newEntry = new StoredResourceEntry(resource);
        newEntry.b = amount;
        this.b.add(newEntry);
    }

    /** 全部数量乘以一个系数（规范化用，例如把价格按比例缩放） */
    public void scaleAll(double scale) {
        if (this.c) {
            throw new RuntimeException("StoredResources are locked");
        }
        int size = this.b.size;
        Object[] entries = this.b.backingArray();
        for (int index = 0; index < size; index++) {
            ((StoredResourceEntry) entries[index]).b *= scale;
        }
    }

    /** 累加某资源数量（增量为 0 时直接返回） */
    public void addAmount(Resource resource, double delta) {
        if (this.c) {
            throw new RuntimeException("StoredResources are locked");
        }
        if (delta == 0.0d) {
            return;
        }
        FastArrayList entriesList = this.b;
        int size = entriesList.size;
        Object[] entries = entriesList.backingArray();
        for (int index = 0; index < size; index++) {
            StoredResourceEntry entry = (StoredResourceEntry) entries[index];
            if (entry.a == resource) {
                entry.b += delta;
                return;
            }
        }
        StoredResourceEntry newEntry = new StoredResourceEntry(resource);
        newEntry.b = delta;
        entriesList.add(newEntry);
    }

    /**
     * 与 {@link #b(Resource, double)} 逐行相同（连日志与分支都一样）。
     * 原版保留了两个同义方法，调用点分别使用；合并会改变签名面，故原样保留。
     */
    public void addAmountAlias(Resource resource, double delta) {
        if (this.c) {
            throw new RuntimeException("StoredResources are locked");
        }
        if (delta == 0.0d) {
            return;
        }
        FastArrayList entriesList = this.b;
        int size = entriesList.size;
        Object[] entries = entriesList.backingArray();
        for (int index = 0; index < size; index++) {
            StoredResourceEntry entry = (StoredResourceEntry) entries[index];
            if (entry.a == resource) {
                entry.b += delta;
                return;
            }
        }
        StoredResourceEntry newEntry = new StoredResourceEntry(resource);
        newEntry.b = delta;
        entriesList.add(newEntry);
    }

    /** 扣除某资源（增量取负） */
    public void subtractAmount(Resource resource, double amount) {
        if (this.c) {
            throw new RuntimeException("StoredResources are locked");
        }
        addAmount(resource, -amount);
    }

    // ==================== 三、价格合并（含金钱那一项） ====================

    /**
     * 把一个 {@link UnitPrice} 的资源需求并入本包：金钱写成 {@code Resource.D}，
     * 且只在 {@code [min, max]} 区间内才收（用于"部分支付/按区间抽成"）。
     */
    public void mergePriceInRange(UnitPrice unitPrice, double min, double max) {
        if (unitPrice.b >= min && unitPrice.b <= max) {
            addAmountAlias(Resource.D, unitPrice.b);
        }
        addAllInRange(unitPrice.k, min, max);
    }

    /** 反向：按区间从本包扣除一个价格（金钱取负） */
    public void subtractPriceInRange(UnitPrice unitPrice, double min, double max) {
        if (unitPrice.b >= min && unitPrice.b <= max) {
            addAmountAlias(Resource.D, -unitPrice.b);
        }
        subtractAllInRange(unitPrice.k, min, max);
    }

    /** 无条件并入一个价格（金钱 + 自定义资源） */
    public void mergePrice(UnitPrice unitPrice) {
        addAmountAlias(Resource.D, unitPrice.b);
        addAll(unitPrice.k);
    }

    /** 累加另一个包（逐条目 {@link #b(Resource, double)}） */
    public void addAll(StoredResources source) {
        if (this.c) {
            throw new RuntimeException("StoredResources are locked");
        }
        int size = source.b.size;
        Object[] entries = source.b.backingArray();
        for (int index = 0; index < size; index++) {
            StoredResourceEntry entry = (StoredResourceEntry) entries[index];
            addAmount(entry.a, entry.b);
        }
    }

    /** 只并入"数量落在 [min, max]"的条目 */
    public void addAllInRange(StoredResources source, double min, double max) {
        if (this.c) {
            throw new RuntimeException("StoredResources are locked");
        }
        int size = source.b.size;
        Object[] entries = source.b.backingArray();
        for (int index = 0; index < size; index++) {
            StoredResourceEntry entry = (StoredResourceEntry) entries[index];
            if (entry.b >= min && entry.b <= max) {
                addAmount(entry.a, entry.b);
            }
        }
    }

    /** 并入另一个包，每条数量乘以系数 */
    public void addScaled(StoredResources source, double scale) {
        if (this.c) {
            throw new RuntimeException("StoredResources are locked");
        }
        int size = source.b.size;
        Object[] entries = source.b.backingArray();
        for (int index = 0; index < size; index++) {
            StoredResourceEntry entry = (StoredResourceEntry) entries[index];
            addAmount(entry.a, entry.b * scale);
        }
    }

    /** 从本包扣除另一个包 */
    public void subtractAll(StoredResources source) {
        if (this.c) {
            throw new RuntimeException("StoredResources are locked");
        }
        int size = source.b.size;
        Object[] entries = source.b.backingArray();
        for (int index = 0; index < size; index++) {
            StoredResourceEntry entry = (StoredResourceEntry) entries[index];
            subtractAmount(entry.a, entry.b);
        }
    }

    /** 只扣除"数量落在 [min, max]"的条目 */
    public void subtractAllInRange(StoredResources source, double min, double max) {
        if (this.c) {
            throw new RuntimeException("StoredResources are locked");
        }
        int size = source.b.size;
        Object[] entries = source.b.backingArray();
        for (int index = 0; index < size; index++) {
            StoredResourceEntry entry = (StoredResourceEntry) entries[index];
            if (entry.b >= min && entry.b <= max) {
                subtractAmount(entry.a, entry.b);
            }
        }
    }

    // ==================== 四、静态工厂 ====================

    /** a + b */
    public static StoredResources sum(StoredResources first, StoredResources second) {
        StoredResources sum = new StoredResources();
        sum.addAll(first);
        sum.addAll(second);
        return sum;
    }

    /** a - b */
    public static StoredResources difference(StoredResources first, StoredResources second) {
        StoredResources difference = new StoredResources();
        difference.addAll(first);
        difference.subtractAll(second);
        return difference;
    }

    /** a × scale */
    public static StoredResources scaled(StoredResources source, double scale) {
        StoredResources scaled = new StoredResources();
        scaled.addScaled(source, scale);
        return scaled;
    }

    /** 深拷贝 */
    public static StoredResources copyOf(StoredResources source) {
        StoredResources copy = new StoredResources();
        copy.addAll(source);
        return copy;
    }

    // ==================== 五、对着单位/队伍做批量收支 ====================

    /**
     * 最多能做几次（经济上限）：只统计数量 &gt; 0 的条目，
     * 队伍级资源读 {@code team.c(resource)}，单位级读 {@code unit.a(resource)}，取最小值；上限 9999。
     */
    public static int getMaxAffordableCount(StoredResources required, BaseUnit baseUnit) {
        double available;
        int maxCount = 9999;
        int size = required.b.size;
        Object[] entries = required.b.backingArray();
        for (int index = 0; index < size; index++) {
            StoredResourceEntry entry = (StoredResourceEntry) entries[index];
            if (entry.b > 0.0d) {
                if (entry.a.t) {
                    available = baseUnit.team.getCustomResourceAmount(entry.a);
                } else {
                    available = baseUnit.a(entry.a);
                }
                maxCount = Utility.min(maxCount, (int) (available / entry.b));
            }
        }
        return maxCount;
    }

    /** 单位/队伍是否有足够的这些资源 */
    public static boolean canAfford(StoredResources required, BaseUnit baseUnit) {
        double available;
        int size = required.b.size;
        Object[] entries = required.b.backingArray();
        for (int index = 0; index < size; index++) {
            StoredResourceEntry entry = (StoredResourceEntry) entries[index];
            if (entry.a.t) {
                available = baseUnit.team.getCustomResourceAmount(entry.a);
            } else {
                available = baseUnit.a(entry.a);
            }
            if (entry.b > available) {
                return false;
            }
        }
        return true;
    }

    /** 同上，但需求按 {@code scale} 放大 */
    public static boolean canAfford(StoredResources required, BaseUnit baseUnit, double scale) {
        double available;
        int size = required.b.size;
        Object[] entries = required.b.backingArray();
        for (int index = 0; index < size; index++) {
            StoredResourceEntry entry = (StoredResourceEntry) entries[index];
            if (entry.a.t) {
                available = baseUnit.team.getCustomResourceAmount(entry.a);
            } else {
                available = baseUnit.a(entry.a);
            }
            if (entry.b * scale > available) {
                return false;
            }
        }
        return true;
    }

    /**
     * 扣除（原版命名：静态 {@code c} 是"扣"、静态 {@code d} 是"加"，与实例方法的 c/d 正好相反）。
     * 队伍级资源写到 {@code team.getCustomResources()}，单位级写到 {@code unit.getCustomResources()}。
     */
    public static void deductFromUnit(StoredResources required, BaseUnit baseUnit) {
        int size = required.b.size;
        Object[] entries = required.b.backingArray();
        for (int index = 0; index < size; index++) {
            StoredResourceEntry entry = (StoredResourceEntry) entries[index];
            if (entry.a.t) {
                baseUnit.team.getCustomResources().subtractAmount(entry.a, entry.b);
            } else {
                baseUnit.getCustomResources().subtractAmount(entry.a, entry.b);
            }
        }
    }

    /** 扣除，需求按 {@code scale} 放大 */
    public static void deductFromUnit(StoredResources required, BaseUnit baseUnit, double scale) {
        int size = required.b.size;
        Object[] entries = required.b.backingArray();
        for (int index = 0; index < size; index++) {
            StoredResourceEntry entry = (StoredResourceEntry) entries[index];
            if (entry.a.t) {
                baseUnit.team.getCustomResources().subtractAmount(entry.a, entry.b * scale);
            } else {
                baseUnit.getCustomResources().subtractAmount(entry.a, entry.b * scale);
            }
        }
    }

    /** 退还/增加（见上方命名说明） */
    public static void addToUnit(StoredResources required, BaseUnit baseUnit) {
        int size = required.b.size;
        Object[] entries = required.b.backingArray();
        for (int index = 0; index < size; index++) {
            StoredResourceEntry entry = (StoredResourceEntry) entries[index];
            if (entry.a.t) {
                baseUnit.team.getCustomResources().addAmount(entry.a, entry.b);
            } else {
                baseUnit.getCustomResources().addAmount(entry.a, entry.b);
            }
        }
    }

    /** 退还/增加，按 {@code scale} 放大 */
    public static void addToUnit(StoredResources required, BaseUnit baseUnit, double scale) {
        int size = required.b.size;
        Object[] entries = required.b.backingArray();
        for (int index = 0; index < size; index++) {
            StoredResourceEntry entry = (StoredResourceEntry) entries[index];
            if (entry.a.t) {
                baseUnit.team.getCustomResources().addAmount(entry.a, entry.b * scale);
            } else {
                baseUnit.getCustomResources().addAmount(entry.a, entry.b * scale);
            }
        }
    }

    /**
     * 在两个单位之间转移资源（例如回收/补给）：
     * 需求为正 → 从 {@code from} 转给 {@code to}；需求为负 → 反向。
     * 每项都按"能转多少转多少"截断，只要有一条真的动了就返回 true。
     */
    public static boolean transfer(StoredResources transfer, BaseUnit from, BaseUnit to) {
        boolean moved = false;
        int size = transfer.b.size;
        Object[] entries = transfer.b.backingArray();
        for (int index = 0; index < size; index++) {
            StoredResourceEntry entry = (StoredResourceEntry) entries[index];
            Resource resource = entry.a;
            double amount = entry.b;
            if (amount != 0.0d) {
                double fromHas = resource.a(from);
                double toHas = resource.a(to);
                if (amount >= 0.0d) {
                    if (fromHas > 0.0d) {
                        double move = Utility.min(fromHas, amount);
                        resource.b(from, -move);
                        resource.b(to, move);
                        moved = true;
                    }
                } else if (toHas > 0.0d) {
                    double move = Utility.min(toHas, -amount);
                    resource.b(to, -move);
                    resource.b(from, move);
                    moved = true;
                }
            }
        }
        return moved;
    }

    // ==================== 六、显示 ====================

    /**
     * 资源列表转文本（价格行/提示用）。
     *
     * @param lineBreak  分隔符用换行还是 {@code " | "}
     * @param colored    是否允许按资源自己的颜色上色
     * @param maxItems   最多显示几项
     * @param hideHidden 排除标记为"隐藏"的资源（{@code resource.a()} 为真）
     * @param showZero   是否显示数量为 0 的条目
     */
    public String formatText(boolean lineBreak, boolean colored, int maxItems, boolean hideHidden, boolean showZero) {
        TextRenderQueue textRenderQueue = new TextRenderQueue();
        renderText(textRenderQueue, lineBreak, colored, maxItems, hideHidden, showZero, null, 0);
        return textRenderQueue.getText();
    }

    /**
     * 带单位上下文的版本：能判断"这项资源够不够"，不够就用 {@code missingColor} 上色；
     * 资源配了图标（{@code resource.y != null && resource.z}）时先画图标再写数量。
     */
    public void renderText(TextRenderQueue textRenderQueue, boolean lineBreak, boolean colored, int maxItems, boolean hideHidden, boolean showZero, BaseUnit baseUnit, int missingColor) {
        String separator;
        int size = this.b.size;
        if (size == 0) {
            return;
        }
        if (lineBreak) {
            separator = "\n";
        } else {
            separator = " | ";
        }
        int shown = 0;
        Object[] entries = this.b.backingArray();
        for (int index = 0; index < size; index++) {
            StoredResourceEntry entry = (StoredResourceEntry) entries[index];
            if ((entry.b > 0.0d || showZero) && shown < maxItems) {
                Resource resource = entry.a;
                if (!hideHidden || !resource.a()) {
                    boolean drewIcon = false;
                    if (resource.y != null && resource.z) {
                        drewIcon = true;
                        int iconSize = textRenderQueue.getCharWidth() - 2;
                        if (iconSize < 2) {
                            iconSize = 2;
                        }
                        // 图标按"3 个字符宽 × 1 个字符高"画，保证文字行高一致
                        textRenderQueue.addTexture(resource.y, iconSize * 3, iconSize);
                    }
                    String text = resource.a(entry.b, false, drewIcon) + separator;
                    boolean useColor = false;
                    int color = 0;
                    if (resource.m != null && resource.n) {
                        // 资源自身配置了显示颜色
                        useColor = true;
                        color = resource.m.intValue();
                    }
                    if (baseUnit != null && resource.a(baseUnit) < entry.b) {
                        // 不够：优先用提示色覆盖资源色
                        useColor = true;
                        color = missingColor;
                    }
                    if (useColor) {
                        textRenderQueue.addColoredTextWithColor(text, color);
                    } else {
                        textRenderQueue.addText(text);
                    }
                    shown++;
                }
            }
        }
    }

    // ==================== 七、序列化 ====================

    /**
     * 写出：空包只写 {@code -1}；否则写 {@code 0} + 条目数(short) + 每条(资源名, double)。
     * 资源名用 {@code resource.b} 这个稳定标识（不是显示名），保证跨语言/跨版本一致。
     */
    public void write(GameOutputStream gameOutputStream) throws IOException {
        if (this.b.size == 0) {
            gameOutputStream.writeByte(-1);
            return;
        }
        gameOutputStream.writeByte(0);
        gameOutputStream.writeShort((short) this.b.size);
        int size = this.b.size;
        Object[] entries = this.b.backingArray();
        for (int index = 0; index < size; index++) {
            StoredResourceEntry entry = (StoredResourceEntry) entries[index];
            gameOutputStream.writeStringUTF(entry.a.b);
            gameOutputStream.writeDouble(entry.b);
        }
    }

    /**
     * 读取：未知资源（mod 已被卸载）或数量为 0 的条目直接丢弃，避免污染资源池。
     */
    public void read(GameInputStream gameInputStream) throws IOException {
        if (this.c) {
            throw new RuntimeException("StoredResources are locked");
        }
        if (gameInputStream.readByte() == -1) {
            return;
        }
        short count = gameInputStream.readShortValue();
        this.b.clear();
        for (int index = 0; index < count; index++) {
            Resource resource = Resource.b(gameInputStream.readUTF());
            double amount = gameInputStream.readDouble();
            if (resource != null && amount != 0.0d) {
                this.b.add(new StoredResourceEntry(resource, amount));
            }
        }
    }

    // ==================== 八、比较与排序 ====================

    /** 非零条目的个数 */
    public int countNonZero() {
        int count = 0;
        int size = this.b.size;
        Object[] entries = this.b.backingArray();
        for (int index = 0; index < size; index++) {
            if (((StoredResourceEntry) entries[index]).b != 0.0d) {
                count++;
            }
        }
        return count;
    }

    /**
     * 内容相等：先比非零条目数，再逐条用 {@code Utility.b(double,double)}（带误差比较）对照。
     * 只遍历本对象的条目，所以"本对象有而对方没有"会被 {@code a()} 返回 0 抓到。
     */
    public boolean contentEquals(StoredResources other) {
        if (countNonZero() != other.countNonZero()) {
            return false;
        }
        int size = this.b.size;
        Object[] entries = this.b.backingArray();
        for (int index = 0; index < size; index++) {
            StoredResourceEntry entry = (StoredResourceEntry) entries[index];
            if (!Utility.b(entry.b, other.getAmount(entry.a))) {
                return false;
            }
        }
        return true;
    }

    /**
     * 是否有"重叠的资源种类"：本对象某个数量 &gt; 0 的资源，在对方那里（含子资源合计）也 &gt; 0。
     */
    public boolean hasOverlappingResources(StoredResources other) {
        int size = this.b.size;
        Object[] entries = this.b.backingArray();
        for (int index = 0; index < size; index++) {
            StoredResourceEntry entry = (StoredResourceEntry) entries[index];
            if (entry.b > 0.0d && other.getTotalAmount(entry.a) > 0.0d) {
                return true;
            }
        }
        return false;
    }

    // ==================== 九、缺口计算 ====================

    /**
     * 相对某单位还缺多少：逐条比较现有量，产出差额包。
     * 没有缺口时返回共享空包 {@link #a}（所以调用方可以放心用 {@code ==} 判断）。
     */
    public StoredResources computeMissing(BaseUnit baseUnit) {
        double available;
        StoredResources missing = new StoredResources();
        int size = this.b.size;
        Object[] entries = this.b.backingArray();
        for (int index = 0; index < size; index++) {
            StoredResourceEntry entry = (StoredResourceEntry) entries[index];
            if (entry.a.t) {
                available = baseUnit.team.getCustomResourceAmount(entry.a);
            } else {
                available = baseUnit.a(entry.a);
            }
            if (available < entry.b) {
                missing.addAmount(entry.a, entry.b - available);
            }
        }
        if (missing.isEmpty()) {
            return a;
        }
        return missing;
    }

    /**
     * 缺口文本（资源显示名的拼接）。{@code maxItems} 是最多列几项，
     * 计数从 1 开始并在超过时 break —— 也就是最多列 {@code maxItems + 1} 项（原版如此）。
     */
    public String formatMissing(BaseUnit baseUnit, String separator, int maxItems, boolean hideHidden) {
        double available;
        String result = null;
        int count = 0;
        int size = this.b.size;
        Object[] entries = this.b.backingArray();
        for (int index = 0; index < size; index++) {
            StoredResourceEntry entry = (StoredResourceEntry) entries[index];
            if (!hideHidden || !entry.a.a()) {
                if (entry.a.t) {
                    available = baseUnit.team.getCustomResourceAmount(entry.a);
                } else {
                    available = baseUnit.a(entry.a);
                }
                if (available < entry.b) {
                    String resourceName = entry.a.i();
                    if (result == null) {
                        result = resourceName;
                    } else {
                        result = result + separator + resourceName;
                    }
                    count++;
                    if (count > maxItems) {
                        break;
                    }
                }
            }
        }
        return result;
    }

    /** 用另一个包整体替换（清空 + 累加） */
    public void replaceWith(StoredResources source) {
        clear();
        addAll(source);
    }

    /** 确保某资源有条目（不存在则插入数量 0 的占位），用于 UI 稳定排序/占位显示 */
    public void ensureEntry(Resource resource) {
        FastArrayList entriesList = this.b;
        int size = entriesList.size;
        Object[] entries = entriesList.backingArray();
        for (int index = 0; index < size; index++) {
            if (((StoredResourceEntry) entries[index]).a == resource) {
                return;
            }
        }
        StoredResourceEntry newEntry = new StoredResourceEntry(resource);
        newEntry.b = 0.0d;
        entriesList.add(newEntry);
    }

    /** 按资源的显示顺序 {@code resource.x} 排序（UI 列表顺序）；资源为 null 的条目视为相等 */
    public void sortByDisplayOrder() {
        // 原版这里是匿名 Comparator 内部类，改成等价的 lambda，排序语义不变
        Collections.sort(this.b, (storedResourceEntry, storedResourceEntry2) -> {
            if (storedResourceEntry.a == null || storedResourceEntry2.a == null) {
                return 0;
            }
            return Float.compare(storedResourceEntry.a.x, storedResourceEntry2.a.x);
        });
    }
}
