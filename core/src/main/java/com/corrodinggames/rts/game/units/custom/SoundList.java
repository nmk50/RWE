package com.corrodinggames.rts.game.units.custom;

import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.gameFramework.GameEngine;

import java.util.ArrayList;
import java.util.Iterator;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.bl */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/bl.class */
/** 声音名字列表；按顺序轮换播放。 */
public class SoundList {

    /* JADX INFO: renamed from: a */
    ArrayList soundList = new ArrayList();

    /* JADX INFO: renamed from: b */
    int playIndex;

    /** 设置所有声音的音量。 */
    public void setVolume(float f) {
        Iterator it = this.soundList.iterator();
        while (it.hasNext()) {
            ((SoundEntry) it.next()).volume = f;
        }
    }

    /** 全局播放一个声音。 */
    public boolean play() {
        return play(0.0f, 0.0f, 1.0f, true);
    }

    /** 在位置播放一个声音。 */
    public boolean play(float f, float f2, float f3) {
        return play(f, f2, f3, false);
    }

    /** 播放下一个声音并轮换索引。 */
    public boolean play(float f, float f2, float f3, boolean z) {
        if (this.soundList.size() == 0) {
            return false;
        }
        if (this.playIndex >= this.soundList.size()) {
            this.playIndex = 0;
        }
        SoundEntry soundEntry = (SoundEntry) this.soundList.get(this.playIndex);
        GameEngine gameEngine = GameEngine.getInstance();
        if (z) {
            gameEngine.soundEngine.playGameSound(soundEntry.sound, soundEntry.volume);
        } else {
            gameEngine.soundEngine.playSound(soundEntry.sound, soundEntry.volume, f, f2);
        }
        this.playIndex++;
        return true;
    }

    /** 解析声音列表；空值时沿用 fallback。 */
    public static SoundList parse(CustomUnitConfig customUnitConfig, String str) {
        return parse(customUnitConfig, str, (SoundList) null);
    }

    /** 解析声音列表；文本为空时返回 fallback。 */
    public static SoundList parse(CustomUnitConfig customUnitConfig, String str, SoundList soundList) {
        if ((str == null || str.equals(VariableScope.nullOrMissingString)) && soundList != null) {
            return soundList;
        }
        return new SoundList(customUnitConfig, str);
    }

    public SoundList() {
    }

    public SoundList(CustomUnitConfig customUnitConfig, String str) {
        if (str == null || str.equals(VariableScope.nullOrMissingString) || str.equalsIgnoreCase("NONE")) {
            return;
        }
        for (String str2 : str.split(",")) {
            SoundEntry soundEntry = new SoundEntry(this);
            String strTrim = str2.trim();
            String str3 = VariableScope.nullOrMissingString;
            if (strTrim.startsWith("ROOT:")) {
                strTrim = strTrim.substring("ROOT:".length());
                str3 = str3 + "ROOT:";
            }
            if (strTrim.startsWith("SHARED:")) {
                strTrim = strTrim.substring("SHARED:".length());
                str3 = str3 + "SHARED:";
            }
            String[] strArrSplit = strTrim.split(":");
            String strTrim2 = null;
            String strTrim3 = strArrSplit[0].trim();
            if (strArrSplit.length != 1) {
                if (strArrSplit.length == 2) {
                    strTrim2 = strArrSplit[1].trim();
                } else {
                    throw new RuntimeException("Unknown sound format:" + strTrim);
                }
            }
            if (strTrim2 != null) {
                try {
                    soundEntry.volume = Float.parseFloat(strTrim2);
                } catch (NumberFormatException e) {
                    throw new RuntimeException("Failed to parse volume float: '" + strTrim2 + "' of sound: '" + strTrim + "'");
                }
            }
            soundEntry.sound = CustomUnitConfigParser.loadSound(customUnitConfig.resourceLoadPath, str3 + strTrim3, customUnitConfig);
            if (soundEntry.sound != null) {
                this.soundList.add(soundEntry);
            }
        }
    }
}
