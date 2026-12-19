package com.corrodinggames.rts.gameFramework.ui;

import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.actions.AbstractUnitAction;
import com.corrodinggames.rts.game.units.ui.UnitUiPort;

/**
 * {@link UnitUiPort} 的 UI 层适配器。
 *
 * <p>逐个转调原有静态成员，{@code GameUI} / {@code GameInterfaceRenderer} 一行不改；
 * 注入点是 {@code GameEngine.unitUiPort} 字段（加字段不影响方法数金标）。
 */
public class GameUiPort implements UnitUiPort {

    @Override
    public boolean showModernActionIcons() {
        return GameUI.showModernActionIcons;
    }

    @Override
    public boolean showModernSidebar() {
        return GameUI.showModernSidebar;
    }

    @Override
    public void notifySelectionChanged() {
        GameUI.notifySelectionChanged();
    }

    @Override
    public String describeUnitOnScreen(AbstractUnitAction action, boolean newLine) {
        return GameInterfaceRenderer.isUnitOnScreen(action, newLine);
    }

    @Override
    public String clearMessageIfSame(BaseUnit unit, boolean includeUnitName, boolean newLine, boolean showMaxValues) {
        return GameInterfaceRenderer.clearMessageIfSame(unit, includeUnitName, newLine, showMaxValues);
    }
}
