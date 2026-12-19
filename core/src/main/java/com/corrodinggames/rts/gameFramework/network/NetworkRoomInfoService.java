package com.corrodinggames.rts.gameFramework.network;

import com.corrodinggames.rts.game.units.custom.CustomUnitConfig;
import com.corrodinggames.rts.gameFramework.file.FileHelper;

/**
 * 房间设置在中继/战斗室界面上的展示文案。
 *
 * <p>从 {@link NetworkEngine} 拆出的结构整理，方法体与调用顺序保持原样。
 */
final class NetworkRoomInfoService {

    private final NetworkEngine engine;

    NetworkRoomInfoService(NetworkEngine engine) {
        this.engine = engine;
    }

    String getFogModeDisplayName() {
        if (this.engine.roomSettings.fogMode == 0) {
            return "No fog";
        }
        if (this.engine.roomSettings.fogMode == 1) {
            return "Basic fog";
        }
        if (this.engine.roomSettings.fogMode == 2) {
            return "Line of Sight";
        }
        return "Unknown";
    }

    String getFogModeName(int i) {
        if (i == 0) {
            return "off";
        }
        if (i == 1) {
            return "basic";
        }
        if (i == 2) {
            return "los";
        }
        return "Unknown";
    }

    String getAiDifficultyLabel(int i) {
        return getAiDifficultyName(i);
    }

    String getAiDifficultyName(int i) {
        if (i == -2) {
            return "Very Easy";
        }
        if (i == -1) {
            return "Easy";
        }
        if (i == 0) {
            return "Medium";
        }
        if (i == 1) {
            return "Hard";
        }
        if (i == 2) {
            return "Very Hard";
        }
        if (i == 3) {
            return "Impossible";
        }
        return "Unknown";
    }

    String getStartingUnitsDisplayName() {
        return getStartingUnitsName(this.engine.roomSettings.startingUnits);
    }

    String getStartingUnitsName(int i) {
        if (i == 1) {
            return "Normal (1 builder)";
        }
        if (i == 2) {
            return "Small Army";
        }
        if (i == 3) {
            return "3 Engineers";
        }
        if (i == 4) {
            return "3 Engineers (No Command Center)";
        }
        if (i == 5) {
            return "Experimental Spider";
        }
        if (i == 9) {
            return "Custom";
        }
        CustomUnitConfig customUnitConfigC = CustomUnitConfig.c(i);
        if (customUnitConfigC != null) {
            return customUnitConfigC.getUnitName();
        }
        return "Unknown";
    }

    String getStartingCreditsDisplayName() {
        if (this.engine.roomSettings.startingCredits == 0) {
            return "Default ($" + getStartingCreditsAmount() + ")";
        }
        return "$" + getStartingCreditsAmount();
    }

    int getStartingCreditsAmount() {
        return getStartingCreditsAmount(this.engine.roomSettings.startingCredits);
    }

    int getStartingCreditsAmount(int i) {
        if (i == 0) {
            return 4000;
        }
        if (i == 1) {
            return 0;
        }
        if (i == 2) {
            return 1000;
        }
        if (i == 3) {
            return 2000;
        }
        if (i == 4) {
            return 5000;
        }
        if (i == 5) {
            return 10000;
        }
        if (i == 6) {
            return 50000;
        }
        if (i == 7) {
            return 100000;
        }
        if (i == 8) {
            return 200000;
        }
        return 999;
    }

    String getSelectedMapPathDisplay() {
        return FileHelper.fixPath(this.engine.selectedMapPath);
    }
}
