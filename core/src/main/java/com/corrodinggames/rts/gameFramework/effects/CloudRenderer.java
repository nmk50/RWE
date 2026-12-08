package com.corrodinggames.rts.gameFramework.effects;

import com.corrodinggames.rts.R;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.graphics.GamePaint;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import io.github.rwx.geometry.RectF;
import io.github.rwx.render.canvas.Paint;

/**
 * 云层渲染：在地图上方叠加一层缓慢漂移的噪声纹理，用极低透明度模拟云影。
 * <p>
 * 实现要点：
 * <ul>
 *   <li>以 1/3 比例平铺（先缩放 3 倍再按 1/3 取矩形），省显存且产生大块云团；</li>
 *   <li>滚动量对纹理尺寸取模，保证长期运行不丢精度；</li>
 *   <li>受设置项 {@code renderClouds} 控制，关闭时完全不参与绘制。</li>
 * </ul>
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.d.b */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/d/b.class */
public class CloudRenderer {

    /** 噪声纹理是否已加载。 */
    /* JADX INFO: renamed from: a */
    boolean isInitialized = false;

    /** 云噪声纹理。 */
    /* JADX INFO: renamed from: b */
    Texture noiseTexture = null;

    /** 绘制用画笔（黑色 + 低 alpha）。 */
    /* JADX INFO: renamed from: c */
    Paint paint = new GamePaint();

    /** 当前屏幕对应的绘制矩形。 */
    /* JADX INFO: renamed from: d */
    RectF drawRect = new RectF();

    /** 纹理滚动量。 */
    /* JADX INFO: renamed from: e */
    float scrollX = 0.0f;
    /* JADX INFO: renamed from: f */
    float scrollY = 0.0f;

    /** 设置项是否允许渲染云层。 */
    /* JADX INFO: renamed from: a */
    public boolean shouldRender() {
        return GameEngine.getInstance().settingsEngine.renderClouds;
    }

    /** 首次使用时加载噪声纹理。 */
    /* JADX INFO: renamed from: b */
    public void initialize() {
        this.noiseTexture = GameEngine.getInstance().renderGraphicsEngine.a(R.drawable.noise, false);
        this.isInitialized = true;
    }

    /** 推进云层漂移（横向快、纵向慢），并对纹理尺寸取模。 */
    /* JADX INFO: renamed from: a */
    public void update(float delta) {
        if (!shouldRender()) {
            return;
        }
        if (!this.isInitialized) {
            initialize();
        }
        this.scrollX += 0.2f * delta;
        this.scrollY += 0.07f * delta;
        this.scrollX %= this.noiseTexture.m();
        this.scrollY %= this.noiseTexture.l();
    }

    /** 绘制云层：放大到 3 倍坐标系后平铺噪声纹理。 */
    /* JADX INFO: renamed from: b */
    public void draw(float delta) {
        if (!shouldRender()) {
            return;
        }
        if (!this.isInitialized) {
            initialize();
        }
        GameEngine gameEngine = GameEngine.getInstance();

        gameEngine.renderGraphicsEngine.i();
        gameEngine.renderGraphicsEngine.a(3.0f, 3.0f);

        // 摄像机偏移换算到 1/3 坐标系（负数夹到 0）
        float originX = (int) Utility.max((-gameEngine.viewpointXSnapped) / 3.0f, 0.0f);
        float originY = (int) Utility.max((-gameEngine.viewpointYSnapped) / 3.0f, 0.0f);

        this.drawRect.a(
                originX,
                originY,
                ((int) (gameEngine.visibleWorldWidth / 3.0f)) + 1,
                ((int) (gameEngine.visibleWorldHeight / 3.0f)) + 1);

        this.paint.b(-16777216);   // 纯黑
        this.paint.c(40);          // alpha 40/255

        gameEngine.renderGraphicsEngine.a(
                this.noiseTexture,
                this.drawRect,
                this.paint,
                (gameEngine.viewpointXSnapped / 3.0f) + originX + this.scrollX,
                (gameEngine.viewpointYSnapped / 3.0f) + originY + this.scrollY,
                0,
                0);

        gameEngine.renderGraphicsEngine.j();
    }
}
