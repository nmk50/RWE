package com.corrodinggames.rts.gameFramework.ui;

import com.corrodinggames.rts.gameFramework.GameEngine;
import io.github.rwx.render.canvas.Paint;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.f.l */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/f/l.class */
/** 排行榜中的一行：左侧标签 + 右侧数值，构造时预计算文字宽度。 */
public class LeaderboardRow {

    /* JADX INFO: renamed from: a */
    Paint labelPaint;

    /* JADX INFO: renamed from: b */
    String label;

    /* JADX INFO: renamed from: d */
    float labelWidth;

    /* JADX INFO: renamed from: e */
    Paint valuePaint;

    /* JADX INFO: renamed from: f */
    String value;

    /* JADX INFO: renamed from: h */
    float valueWidth;

    /* JADX INFO: renamed from: c */
    int teamId = -1;

    /* JADX INFO: renamed from: g */
    int color = -1;

    public LeaderboardRow(String label, Paint labelPaint, String value, Paint valuePaint) {
        GameEngine gameEngine = GameEngine.getInstance();
        this.labelPaint = labelPaint;
        this.label = label;
        this.labelWidth = gameEngine.renderGraphicsEngine.b(label, labelPaint);
        this.valuePaint = valuePaint;
        this.value = value;
        this.valueWidth = gameEngine.renderGraphicsEngine.b(value, valuePaint);
    }
}
