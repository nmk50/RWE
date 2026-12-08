package com.corrodinggames.rts.gameFramework.effects;

import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import io.github.rwx.geometry.Rect;
import io.github.rwx.geometry.RectF;
import io.github.rwx.render.canvas.ArgbColor;
import io.github.rwx.render.canvas.Paint;

/**
 * 图集（精灵表）描述：记录纹理、单帧尺寸、切分步长与每行帧数，
 * 并提供两种使用方式：
 * <ul>
 *   <li>{@link #createOutline()} 生成一张"纯黑剪影"纹理，供阴影通道复用；</li>
 *   <li>{@link #drawSprite(int, float, float, Paint)} 按帧号居中绘制一帧。</li>
 * </ul>
 * 默认参数对应 25x25 帧、1px 间隔的旧版 effects 图集。
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.d.g */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/d/g.class */
public final class SpriteSheet {

    /** 图集名称（自定义单位配置里用它引用图集）。 */
    /* JADX INFO: renamed from: a */
    public String name;

    /** 单帧宽高。 */
    /* JADX INFO: renamed from: b */
    public int frameWidth = 25;
    /* JADX INFO: renamed from: c */
    public int frameHeight = 25;

    /** 纹理内左上角起点。 */
    /* JADX INFO: renamed from: d */
    public int offsetX = 1;
    /* JADX INFO: renamed from: e */
    public int offsetY = 1;

    /** 相邻帧的步长（含间隔）。 */
    /* JADX INFO: renamed from: f */
    public int stepX = 26;
    /* JADX INFO: renamed from: g */
    public int stepY = 26;

    /** 每行帧数；默认极大值表示"永不换行"。 */
    /* JADX INFO: renamed from: h */
    public int framesPerRow = Integer.MAX_VALUE;

    /** 主纹理。 */
    /* JADX INFO: renamed from: i */
    public Texture texture = null;

    /** 描边/阴影纹理（{@link #createOutline()} 生成，全黑只保留 alpha）。 */
    /* JADX INFO: renamed from: j */
    public Texture shadowTexture = null;

    /** 整张纹理即一帧（不做切分）。 */
    /* JADX INFO: renamed from: k */
    public boolean singleFrame = false;

    /** 绘制时复用的临时矩形，避免每帧分配。 */
    /* JADX INFO: renamed from: l */
    static final Rect tempRect = new Rect();
    /* JADX INFO: renamed from: m */
    static final RectF tempRectF = new RectF();

    /**
     * 生成阴影/描边纹理：复制主纹理，把所有像素改成黑色并保留原 alpha。
     * 结果用于 {@link Effect#update} 的阴影通道。
     */
    /* JADX INFO: renamed from: a */
    public void createOutline() {
        this.shadowTexture = this.texture.clone();
        // j() 开始逐像素写入，p() 提交，s() 重新上传显存
        this.shadowTexture.j();
        for (int x = 0; x < this.shadowTexture.m(); x++) {
            for (int y = 0; y < this.shadowTexture.l(); y++) {
                this.shadowTexture.a(x, y, ArgbColor.a(ArgbColor.a(this.shadowTexture.a(x, y)), 0, 0, 0));
            }
        }
        this.shadowTexture.p();
        this.shadowTexture.s();
    }

    /**
     * 在世界坐标（{@code posX}, {@code posY}）处居中绘制第 {@code frameIndex} 帧。
     * 帧号超过 {@code framesPerRow} 时自动换行。
     */
    /* JADX INFO: renamed from: a */
    public void drawSprite(int frameIndex, float posX, float posY, Paint paint) {
        Rect sourceRect = tempRect;
        RectF targetRect = tempRectF;
        GameEngine gameEngine = GameEngine.getInstance();

        int column = frameIndex;
        int row = 0;
        if (column >= this.framesPerRow) {
            row = 0 + (column / this.framesPerRow);
            column %= this.framesPerRow;
        }
        int frameLeft = this.offsetX + (column * this.stepX);
        int frameTop = this.offsetY + (row * this.stepY);
        tempRect.a(frameLeft, frameTop, frameLeft + this.frameWidth, frameTop + this.frameHeight);

        targetRect.a(posX, posY, posX + sourceRect.b(), posY + sourceRect.c());
        // 历史实现此处的条件恒为真：始终以给定点为中心
        targetRect.a((-targetRect.b()) / 2.0f, (-targetRect.c()) / 2.0f);

        gameEngine.renderGraphicsEngine.a(this.texture, sourceRect, targetRect, paint);
    }
}
