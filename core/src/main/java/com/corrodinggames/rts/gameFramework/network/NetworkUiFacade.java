package com.corrodinggames.rts.gameFramework.network;

import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.local.Locale;
import com.corrodinggames.rts.gameFramework.ui.widgets.MenuDialog;
import com.corrodinggames.rts.gameFramework.ui.widgets.UIEvent;
import com.corrodinggames.rts.gameFramework.ui.widgets.UIEventHandler;
import io.github.rwx.platform.CoreGameView;
import io.github.rwx.ui.BattleRoomUiBridge;
import io.github.rwx.ui.ServerListUiBridge;

/**
 * 网络层与 UI 桥的唯一边界。
 *
 * <p>把原本散落在 {@link NetworkEngine} 各处的 26 处 UI 调用收敛到这里，
 * 调用顺序与原实现一一对应，未做合并或延迟。新增桥接调用应先落到本类。
 */
final class NetworkUiFacade {

    private final NetworkEngine engine;

    NetworkUiFacade(NetworkEngine engine) {
        this.engine = engine;
    }

    void updateBattleRoom() {
        BattleRoomUiBridge.updateUI();
    }

    void refreshServerList() {
        ServerListUiBridge.refreshUI();
    }

    void finishActivity(String str, String str2) {
        BattleRoomUiBridge.finishActivity(str, str2);
    }

    void setupGame() {
        BattleRoomUiBridge.setupGame();
    }

    void addChatLog(String text) {
        BattleRoomUiBridge.addMessageToChatLog(text);
    }

    void startGame() {
        BattleRoomUiBridge.startGame();
    }

    static void showPasswordDialog(PasswordHandler passwordHandler) {
        BattleRoomUiBridge.showPasswordDialog(passwordHandler);
    }

    /**
     * 替代原先“先问 activity，再看 game view 是否持续渲染”的两步判断。
     * 读取顺序与短路行为保持原样。
     */
    boolean shouldTreatActivityOpen(GameEngine gameEngine) {
        boolean activityOpen = BattleRoomUiBridge.isActivityOpen();
        CoreGameView gameView = gameEngine.activeGameView;
        if (gameView != null && !gameView.isContinuousRendering()) {
            activityOpen = true;
        }
        return activityOpen;
    }

    /** 重连对话框：按钮处理与原先一致，只把宿主从 NetworkEngine 换成这里。 */
    void showReconnectDialog() {
        final GameEngine gameEngine = GameEngine.getInstance();
        final MenuDialog menuDialogA = MenuDialog.create(Locale.get("menus.ingame.multiplayerReconnect.message", new Object[0]), false);
        menuDialogA.addButton(Locale.get("menus.ingame.resume", new Object[0]), new UIEventHandler() {
            @Override // com.corrodinggames.rts.gameFramework.ui.widgets.UIEventHandler
            public boolean handleEvent(UIEvent uIEvent) {
                menuDialogA.removeFromParent();
                return true;
            }
        });
        menuDialogA.addButton(Locale.get("menus.ingame.reconnect", new Object[0]), new UIEventHandler() {
            @Override // com.corrodinggames.rts.gameFramework.ui.widgets.UIEventHandler
            public boolean handleEvent(UIEvent uIEvent) {
                menuDialogA.removeFromParent();
                engine.reconnectToServer();
                return true;
            }
        });
        menuDialogA.addButton(Locale.get("menus.ingame.disconnect", new Object[0]), new UIEventHandler() {
            @Override // com.corrodinggames.rts.gameFramework.ui.widgets.UIEventHandler
            public boolean handleEvent(UIEvent uIEvent) {
                menuDialogA.removeFromParent();
                gameEngine.queueGameThreadTask(new Runnable() {
                    @Override // java.lang.Runnable
                    public void run() {
                        engine.disconnectNetworking("already disconnected");
                        gameEngine.gameUI.interfaceRenderer.restartMission();
                    }
                });
                return true;
            }
        });
        gameEngine.gameUI.centerAndShowDialog(menuDialogA);
    }
}
