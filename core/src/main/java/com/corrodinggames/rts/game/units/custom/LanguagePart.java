package com.corrodinggames.rts.game.units.custom;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.bc */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/bc.class */
/** 本地化文本的一段：一种语言和对应文本。 */
public class LanguagePart {

    /* JADX INFO: renamed from: a */
    public String locale;

    /* JADX INFO: renamed from: b */
    public String text;

    public LanguagePart() {
    }

    public LanguagePart(String str, String str2) {
        this.locale = str;
        this.text = str2;
    }

    /** 在文本里替换所有匹配内容。 */
    public void replaceAll(String str, String str2) {
        if (this.text != null) {
            this.text = this.text.replaceAll(str, str2);
        }
    }
}
