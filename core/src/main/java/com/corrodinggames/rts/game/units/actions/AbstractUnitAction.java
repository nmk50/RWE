package com.corrodinggames.rts.game.units.actions;

import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.OrderableUnit;
import com.corrodinggames.rts.game.units.UnitAction;
import com.corrodinggames.rts.game.units.UnitType;
import com.corrodinggames.rts.game.units.custom.AnimationSet;
import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.game.units.custom.price.UnitPrice;
import com.corrodinggames.rts.game.units.effects.SpecialActionBlockEffect;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.KeyBinding;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import com.corrodinggames.rts.gameFramework.ui.GameInterfaceRenderer;
import com.corrodinggames.rts.gameFramework.ui.TextRenderQueue;
import io.github.rwx.geometry.Rect;
import io.github.rwx.render.canvas.ArgbColor;
import io.github.rwx.render.canvas.Paint;

import java.util.ArrayList;

/**
 * 单位动作基类：界面按钮、生产队列条目、AI 决策都用同一份动作对象描述。
 * <p>
 * 一个动作由三部分组成：
 * <ul>
 *   <li>{@link #actionId} —— 稳定标识，网络同步与队列序列化都依赖它；</li>
 *   <li>{@link #unitAction} —— 单位的"行为钩子"（可用性、激活态、图标、目标选择）；</li>
 *   <li>具体子类覆写的文案/花费/显示类型等。</li>
 * </ul>
 * 大量短方法名（{@code b}/{@code c}/{@code d}）是原版混淆名，调用点遍布 3000+ 处，
 * 因此保持原名只做注释与局部变量语义化。
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.a.s */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/a/s.class */
public abstract class AbstractUnitAction implements Comparable<AbstractUnitAction> {

    /** 排序权重；-999 表示"未指定，按规则推导"。 */
    /* JADX INFO: renamed from: g */
    public float sortOrder = -999.0f;

    /** 单位的动作行为钩子（默认全局实例）。 */
    /* JADX INFO: renamed from: h */
    public UnitAction unitAction = UnitAction.a;

    /** "无动作"哨兵。 */
    /* JADX INFO: renamed from: i */
    public static final ActionId NONE_ACTION_ID = ActionId.NONE;

    /** 稳定标识。 */
    /* JADX INFO: renamed from: a */
    private ActionId actionId;

    /** 花费缓存（按 getCostAmount 的结果缓存，值变化时重建）。 */
    /* JADX INFO: renamed from: b */
    private UnitPrice cost;

    // ------------------------------------------------------------------
    // 一、子类必须实现
    // ------------------------------------------------------------------

    public abstract String getDisplayName();

    public abstract String getDescription();

    public abstract int getCostAmount();

    /** 当前可执行/正在执行的数量（-1 表示不适用）。 */
    public abstract int getActiveCount(BaseUnit baseUnit, boolean includeQueue);

    /** 该动作产出的单位类型（无则 null）。 */
    public abstract UnitType getUnitType();

    /** 是否优先显示（影响排序与位置）。 */
    public abstract boolean isHighPriority();

    public abstract ActionType getActionType();

    public abstract ActionDisplayType getActionDisplayType();

    // ------------------------------------------------------------------
    // 二、排序与比较
    // ------------------------------------------------------------------

    /** 排序权重：集结点固定最前，其次显式 sortOrder，最后按单位类型默认值。 */
    public float getSortOrder() {
        if (this instanceof SetRallyAction) {
            return -100.0f;
        }
        if (this.sortOrder != -999.0f) {
            return this.sortOrder;
        }
        UnitType unitType = this.getUnitType();
        if (unitType != null && this.isHighPriority()) {
            return (float) unitType.getTechLevel();
        }
        return 1.0f;
    }

    @Override // java.lang.Comparable
    /* JADX INFO: renamed from: a, reason: merged with bridge method [inline-methods] */
    public int compareTo(AbstractUnitAction other) {
        if (other == null) {
            return 0;
        }
        float difference = getSortOrder() - other.getSortOrder();
        if (difference < 0.0f) {
            return -1;
        }
        return difference > 0.0f ? 1 : 0;
    }

    /** 同类动作且 id 相同即视为相等（用于界面去重）。 */
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || obj.getClass() != getClass() || !this.actionId.equals(((AbstractUnitAction) obj).actionId)) {
            return false;
        }
        return true;
    }

    // ------------------------------------------------------------------
    // 三、ActionId 工具
    // ------------------------------------------------------------------

    /** id 为空或等于"无动作"哨兵。 */
    /* JADX INFO: renamed from: b */
    public static final boolean isNullOrNoneActionId(ActionId actionId) {
        if (actionId == null || actionId == NONE_ACTION_ID) {
            return true;
        }
        return false;
    }

    /** id 已指定（非空且非哨兵）。 */
    /* JADX INFO: renamed from: c */
    public static final boolean isActionIdSpecified(ActionId actionId) {
        return !isNullOrNoneActionId(actionId);
    }

    /** 两个动作是否为同一个实例（队列里用实例身份判断被替换）。 */
    /* JADX INFO: renamed from: a */
    public static boolean isSameActionInstance(AbstractUnitAction first, AbstractUnitAction second) {
        return first == second;
    }

    /** id 是否匹配。 */
    /* JADX INFO: renamed from: d */
    public final boolean matchesActionId(ActionId actionId) {
        return this.actionId == actionId;
    }

    // ------------------------------------------------------------------
    // 四、构造与 id
    // ------------------------------------------------------------------

    public AbstractUnitAction(int numericId) {
        setActionId(String.valueOf(numericId));
    }

    public AbstractUnitAction(String actionId) {
        setActionId(actionId);
    }

    public AbstractUnitAction(ActionId actionId) {
        setActionId(actionId);
    }

    /* JADX INFO: renamed from: a */
    public final void setActionId(String actionId) {
        this.actionId = ActionId.intern(actionId);
    }

    /* JADX INFO: renamed from: e */
    public final void setActionId(ActionId actionId) {
        this.actionId = actionId;
    }

    /* JADX INFO: renamed from: N */
    public final ActionId getActionId() {
        return this.actionId;
    }

    /** 队列使用的 id（默认与 actionId 相同，子类可覆写）。 */
    /* JADX INFO: renamed from: z */
    public ActionId getQueueId() {
        return getActionId();
    }

    /** id 的字符串形式（用于日志/调试）。 */
    /* JADX INFO: renamed from: O */
    public final String getActionIdString() {
        if (this.actionId == null) {
            return "<null index>";
        }
        return this.actionId.getId();
    }

    /** 动作对应的动画标签集合（默认无）。 */
    /* JADX INFO: renamed from: P */
    public AnimationSet getAnimationSet() {
        return null;
    }

    // ------------------------------------------------------------------
    // 五、文案
    // ------------------------------------------------------------------

    /** 带单位上下文的显示名（默认忽略上下文）。 */
    /* JADX INFO: renamed from: d */
    public String getDisplayName(BaseUnit baseUnit) {
        return getDisplayName();
    }

    /** 带单位上下文的描述（默认忽略上下文）。 */
    /* JADX INFO: renamed from: e */
    public String getDescriptionForUnit(BaseUnit baseUnit) {
        return getDescription();
    }

    /**
     * 多选时用的显示名：取第一个可排序单位的名称，并把所有单位的激活数量求和后附在括号里。
     */
        /** 多选时显示的名称，括号里是激活数量总和。 */
public String getMultiSelectDisplayName() {
        String displayName = null;
        GameEngine gameEngine = GameEngine.getInstance();
        int totalActiveCount = 0;

        BaseUnit[] selectedUnits = gameEngine.gameUI.selectedUnitsList.a();
        int selectedCount = gameEngine.gameUI.selectedUnitsList.size();
        for (int index = 0; index < selectedCount; index++) {
            BaseUnit unit = selectedUnits[index];
            if (unit instanceof OrderableUnit) {
                OrderableUnit orderableUnit = (OrderableUnit) unit;
                if (displayName == null) {
                    displayName = getDisplayName(orderableUnit);
                }
                int activeCount = getActiveCount(orderableUnit, true);
                if (activeCount != -1 && activeCount != 0) {
                    totalActiveCount += activeCount;
                }
            }
        }
        if (displayName == null) {
            displayName = getDisplayName();
        }
        if (totalActiveCount != -1 && totalActiveCount != 0) {
            displayName = displayName + " (" + totalActiveCount + ")";
        }
        return displayName;
    }

    /* JADX INFO: renamed from: h_ */
    public boolean shouldShowDisplayText() {
        return true;
    }

    /** 带队列数量的显示文本（子类可覆写成"名称 + 队列数"）。 */
    /* JADX INFO: renamed from: w */
    public String getDisplayTextForUnitWithQueueCount(BaseUnit baseUnit) {
        return getDisplayName(baseUnit);
    }

    /**
     * 把动作按钮上的文字（名称 + 花费 + 附加花费）追加到渲染队列。
     *
     * @param textPaint 名称所用的画笔（null 表示沿用队列当前画笔）
     * @param costPaint 花费所用的画笔（用于取颜色）
     */
    /* JADX INFO: renamed from: a */
    public void renderDisplayText(BaseUnit baseUnit, TextRenderQueue textRenderQueue, Paint textPaint, Paint costPaint) {
        Paint previousPaint = textRenderQueue.currentPaint;
        if (textPaint != null) {
            textRenderQueue.setCurrentPaint(textPaint);
        }

        String displayText = getDisplayTextForUnitWithQueueCount(baseUnit);
        if (shouldShowDisplayText() && displayText != null && !displayText.equals(VariableScope.nullOrMissingString)) {
            textRenderQueue.addText(displayText);
        }
        if (textPaint != null) {
            textRenderQueue.setCurrentPaint(previousPaint);
        }

        ActionDisplayType displayType = getActionDisplayType();

        // 主花费
        UnitPrice price = getPrice();
        if (!price.isFree() && displayType != ActionDisplayType.infoOnlyStockpile) {
            textRenderQueue.addText(" (");
            BaseUnit costColorSource = null;
            int costColor = 0;
            if (costPaint != null) {
                costColorSource = baseUnit;
                costColor = costPaint.e();
            }
            price.renderPriceTextWithUnit(textRenderQueue, false, true, 5, true, costColorSource, costColor);
            textRenderQueue.addText(")");
        }

        // 附加花费（例如升级额外消耗）
        UnitPrice additionalCost = getAdditionalCost();
        if (additionalCost != null && !additionalCost.isFree() && displayType != ActionDisplayType.infoOnlyStockpile) {
            textRenderQueue.addText(" (");
            additionalCost.renderPriceTextWithUnit(textRenderQueue, false, true, 5, true, null, 0);
            textRenderQueue.addText(")");
        }
    }

    /** 购买/确认后追加说明文本（"单位在屏幕内"提示 + 描述）。 */
    /* JADX INFO: renamed from: a */
    public void onPurchase(BaseUnit baseUnit, TextRenderQueue textRenderQueue) {
        String onScreenHint = GameInterfaceRenderer.isUnitOnScreen(this, false);
        if (onScreenHint != null && !VariableScope.nullOrMissingString.equals(onScreenHint)) {
            textRenderQueue.addText("\n" + onScreenHint.trim());
        }
        String description = getDescriptionForUnit(baseUnit);
        if (description != null && !VariableScope.nullOrMissingString.equals(description)) {
            textRenderQueue.addText("\n" + description.trim());
        }
    }

    // ------------------------------------------------------------------
    // 六、花费
    // ------------------------------------------------------------------

    /** 动作花费：优先取行为钩子提供的价格，否则按 getCostAmount 缓存构造。 */
    /* JADX INFO: renamed from: B */
    public UnitPrice getPrice() {
        UnitPrice hookPrice = this.unitAction.a();
        if (hookPrice != null) {
            return hookPrice;
        }
        int amount = getCostAmount();
        if (amount == 0) {
            return UnitPrice.a;
        }
        if (this.cost == null || this.cost.getCredits() != amount) {
            this.cost = UnitPrice.ofCredits(amount);
        }
        return this.cost;
    }

    /** 附加花费（默认取行为钩子的第二价格）。 */
    /* JADX INFO: renamed from: r_ */
    public UnitPrice getAdditionalCost() {
        if (this.unitAction.b() != null) {
            return this.unitAction.b();
        }
        return null;
    }

    /** 是否可进入生产队列（默认不可）。 */
    /* JADX INFO: renamed from: n_ */
    public boolean isQueuable() {
        return false;
    }

    /** 当前是否不可用（委托给行为钩子）。 */
    /* JADX INFO: renamed from: g */
    public boolean isNotAvailable(BaseUnit baseUnit) {
        return this.unitAction.b(baseUnit);
    }

    /** 图标名（委托给行为钩子）。 */
    /* JADX INFO: renamed from: j */
    public String getIcon(BaseUnit baseUnit) {
        return this.unitAction.c(baseUnit);
    }

    /** 选中目标后回调（委托给行为钩子）。 */
    /* JADX INFO: renamed from: a */
    public void onTargetSelected(BaseUnit baseUnit, BaseUnit targetUnit) {
        this.unitAction.a(baseUnit, targetUnit);
    }

    /** 玩家能否取消该动作（默认可以）。 */
    /* JADX INFO: renamed from: d */
    public boolean canPlayerCancel(BaseUnit baseUnit, boolean includeQueue) {
        return true;
    }

    /** 是否"按一次即生效、不需要继续按住"（默认否）。 */
    /* JADX INFO: renamed from: k */
    public boolean isAlwaysSinglePress(BaseUnit baseUnit) {
        return false;
    }

    /** 是否隐藏队列界面（默认否）。 */
    /* JADX INFO: renamed from: l */
    public boolean shouldHideQueueInterface(BaseUnit baseUnit) {
        return false;
    }

    /**
     * 是否付得起。
     *
     * @param includeQueue true 时把排队中的消耗也算进去（界面显示用）
     */
    /* JADX INFO: renamed from: a */
    public boolean canAfford(BaseUnit baseUnit, boolean includeQueue) {
        if (isNotAvailable(baseUnit) || SpecialActionBlockEffect.a(baseUnit, getActionId()) > 0) {
            return false;
        }
        if (includeQueue) {
            return getPrice().canAffordWithSnapshots(baseUnit, usesExtraLagHidingInUI());
        }
        return getPrice().canAfford(baseUnit);
    }

    /** 动作当前是否可用。 */
    /* JADX INFO: renamed from: r */
    public boolean isAvailable(BaseUnit baseUnit) {
        return isAvailableWithoutQueue(baseUnit);
    }

    /** 动作是否处于激活/已选状态。 */
    /* JADX INFO: renamed from: u */
    public boolean isActivated(BaseUnit baseUnit) {
        return this.unitAction.a(baseUnit);
    }

    /** 可用性判定（委托给行为钩子，不含队列因素）。 */
        /** 可用性判定，不含队列因素。 */
public boolean isAvailableWithoutQueue(BaseUnit baseUnit) {
        return this.unitAction.a(baseUnit, false);
    }

    // ------------------------------------------------------------------
    // 七、界面提示与状态
    // ------------------------------------------------------------------

    /** 是否往 tooltip 追加内容（默认否）。 */
    /* JADX INFO: renamed from: a */
    public boolean appendTooltip(BaseUnit baseUnit, PlayerTeam playerTeam) {
        return false;
    }

    /** 按钮是否闪烁。 */
    /* JADX INFO: renamed from: u */
    public boolean isGuiBlinking() {
        return false;
    }

    /** 是否总是显示 tooltip。 */
    /* JADX INFO: renamed from: h */
    public boolean alwaysShowsTooltip() {
        return false;
    }

    /** 点击后是否选中单位。 */
    /* JADX INFO: renamed from: C */
    public boolean selectsUnitOnClick() {
        return false;
    }

    /** 是否显示单位预览。 */
    /* JADX INFO: renamed from: D */
    public boolean shouldShowUnitPreview() {
        return true;
    }

    /** 是否需要选择目标。 */
    /* JADX INFO: renamed from: A */
    public boolean usesActionTarget() {
        return false;
    }

    /** 关联的单位类型（无则 null）。 */
    /* JADX INFO: renamed from: y */
    public UnitType getAttachedUnitType() {
        return null;
    }

    /** AI 判断"等价于建造该类型"时使用的类型。 */
    /* JADX INFO: renamed from: E */
    public UnitType getAiConsiderSameAsBuildingUnitType() {
        return null;
    }

    /** 是否纯展示（点击无效果）。 */
    /* JADX INFO: renamed from: F */
    public boolean isDisplayOnly() {
        return false;
    }

    /** 一次点击放入队列的数量（默认 1）。 */
    /* JADX INFO: renamed from: t */
    public int getQueueSize() {
        return 1;
    }

    /** 是否为"取消"类动作。 */
    /* JADX INFO: renamed from: o */
    public boolean isCancel() {
        return false;
    }

    /** AI 是否忽略该动作。 */
    /* JADX INFO: renamed from: m */
    public boolean isAiDisabled(BaseUnit baseUnit) {
        return false;
    }

    /** AI 是否优先执行。 */
    /* JADX INFO: renamed from: n */
    public boolean isAiHighPriority(BaseUnit baseUnit) {
        return false;
    }

    /** 自定义逻辑动作类型（用于脚本）。 */
    /* JADX INFO: renamed from: v */
    public com.corrodinggames.rts.game.units.custom.logic.ActionType getActionTypeForUnit(BaseUnit baseUnit) {
        return null;
    }

    // ------------------------------------------------------------------
    // 八、点击与购买
    // ------------------------------------------------------------------

    /** 点击回调；返回 true 表示已处理。 */
    /* JADX INFO: renamed from: c */
    public boolean onClicked(BaseUnit baseUnit, boolean isRightClick) {
        return false;
    }

    /** 确认/购买完成回调（默认无动作）。 */
    /* JADX INFO: renamed from: f */
    public void onConfirmed(BaseUnit baseUnit) {
    }

    /** 动作按钮贴图（升级类动作使用统一图标）。 */
    /* JADX INFO: renamed from: j */
    public Texture getIconTexture() {
        if (getActionDisplayType() == ActionDisplayType.upgrade) {
            return GameEngine.getInstance().gameUI.iconUpgradeTexture;
        }
        return null;
    }

    /** 附加小图标（默认无）。 */
    /* JADX INFO: renamed from: h */
    public Texture getExtraIconTexture(BaseUnit baseUnit) {
        return null;
    }

    /** 附加小图标的着色（默认半透明白）。 */
    /* JADX INFO: renamed from: J */
    public int getExtraIconColor() {
        return ArgbColor.a(100, 255, 255, 255);
    }

    /** 图标在图集中的矩形（默认 null，表示用整张图）。 */
    /* JADX INFO: renamed from: v */
    public Rect getIconRect() {
        return null;
    }

    /** 界面里展示的单位（默认无）。 */
    /* JADX INFO: renamed from: i */
    public BaseUnit getUnitShownInUI(BaseUnit baseUnit) {
        return null;
    }

    /* JADX INFO: renamed from: s */
    public boolean shouldShowUnitHealthBar(BaseUnit baseUnit) {
        return true;
    }

    /* JADX INFO: renamed from: t */
    public boolean shouldShowUnitProgressBar(BaseUnit baseUnit) {
        return true;
    }

    /** 目标是否为地面（委托给行为钩子）。 */
    /* JADX INFO: renamed from: a */
    public boolean isTargetingGround(BaseUnit baseUnit) {
        return this.unitAction.d(baseUnit);
    }

    /** 是否在等待目标选择。 */
    /* JADX INFO: renamed from: s */
    public boolean isWaitingForTarget() {
        return false;
    }

    /** 是否可用且需要显示。 */
    /* JADX INFO: renamed from: o */
    public boolean isAvailableAndVisible(BaseUnit baseUnit) {
        return true;
    }

    /** 是否为建造选项。 */
    /* JADX INFO: renamed from: G */
    public boolean isBuildOption() {
        return false;
    }

    /** 动作被移除/取消时的回调（默认无动作）。 */
        /** 动作被移除或取消时的回调。 */
public void onRemoved(BaseUnit baseUnit) {
    }

    /** 建造速度倍率。 */
    /* JADX INFO: renamed from: l */
    public float getBuildSpeed() {
        return 1.0f;
    }

    /** 默认快捷键（-1 表示未绑定）。 */
    /* JADX INFO: renamed from: m */
    public int getKeyBinding() {
        return -1;
    }

    /** 是否高优先级队列（插队执行）。 */
    /* JADX INFO: renamed from: H */
    public boolean isHighPriorityQueue() {
        return false;
    }

    /** 是否同时只允许一个（重复点击不叠加）。 */
    /* JADX INFO: renamed from: I */
    public boolean isOnlyOneUnitAtATime() {
        return false;
    }

    /** 是否为右键动作。 */
    /* JADX INFO: renamed from: x */
    public boolean isRightClickAction() {
        return false;
    }

    /** 进度 0..1（-1 表示无进度）。 */
    /* JADX INFO: renamed from: p */
    public float getProgress(BaseUnit baseUnit) {
        return -1.0f;
    }

    /** 可选动作列表（子类可用于"再展开一层菜单"）。 */
    /* JADX INFO: renamed from: q */
    public ArrayList getCandidateActionList(BaseUnit baseUnit) {
        return null;
    }

    /** 主快捷键绑定。 */
    /* JADX INFO: renamed from: M */
    public KeyBinding getPrimaryKeyBinding() {
        return null;
    }

    /** 是否锁定且禁用。 */
    /* JADX INFO: renamed from: o_ */
    public boolean isLockedAndDisabled() {
        return false;
    }

    /** 界面是否对滞后额外隐藏（联机延迟补偿）。 */
    /* JADX INFO: renamed from: Q */
    public boolean usesExtraLagHidingInUI() {
        return false;
    }

    /** 作用于单位时的回调（默认无动作）。 */
        /** 作用于单位时的回调。 */
public void onUnitClicked(OrderableUnit orderableUnit) {
    }

    /** 目标点是否命中该动作的可用区域（默认不命中）。 */
        /** 目标点是否命中该动作的可用区域。 */
public boolean isPointInActionArea(float worldX, float worldY) {
        return false;
    }

    /** 是否瞬时完成（不占用队列时间）。 */
    /* JADX INFO: renamed from: p */
    public boolean isInstant() {
        return false;
    }
}
