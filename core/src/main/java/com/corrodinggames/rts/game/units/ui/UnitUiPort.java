package com.corrodinggames.rts.game.units.ui;

import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.actions.AbstractUnitAction;

/**
 * 单位侧对 UI 的最小只读端口。
 *
 * <p>单位包（{@code game.units}）原本直接读 {@code GameUI} 的静态标志、调用
 * {@code GameUI.notifySelectionChanged()} 与 {@code GameInterfaceRenderer} 的文本辅助，
 * 形成 {@code game.units → gameFramework.ui} 反向依赖。本接口把这些调用收敛成
 * 单位自己的契约，实现留在 UI 层（{@code gameFramework.ui.GameUiPort}），
 * 通过 {@code GameEngine.unitUiPort} 注入。
 *
 * <p>接口只引用单位包内的类型，不引用任何 {@code gameFramework.ui} 类型。
 */
public interface UnitUiPort {

    /** 是否使用“现代动作图标”分支，对应 {@code GameUI.showModernActionIcons}。 */
    boolean showModernActionIcons();

    /** 是否显示现代侧边栏，对应 {@code GameUI.showModernSidebar}。 */
    boolean showModernSidebar();

    /** 选中态变更通知，对应 {@code GameUI.notifySelectionChanged()}。 */
    void notifySelectionChanged();

    /**
     * 动作在屏幕上的进度提示文本，对应 {@code GameInterfaceRenderer.isUnitOnScreen}。
     *
     * @param newLine true 用换行分隔，false 用 {@code " | "}
     */
    String describeUnitOnScreen(AbstractUnitAction action, boolean newLine);

    /**
     * 单位状态摘要文本（类型名/血量/护盾/护甲/收入），对应
     * {@code GameInterfaceRenderer.clearMessageIfSame}。
     *
     * @param includeUnitName 是否带单位类型名
     * @param newLine         true 用换行分隔，false 用 {@code " | "}
     * @param showMaxValues   true 只显示上限值，false 显示“当前/上限”
     */
    String clearMessageIfSame(BaseUnit unit, boolean includeUnitName, boolean newLine, boolean showMaxValues);
}
