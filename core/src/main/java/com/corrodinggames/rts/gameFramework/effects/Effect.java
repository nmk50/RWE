package com.corrodinggames.rts.gameFramework.effects;

import com.corrodinggames.rts.game.units.custom.EffectTemplate;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.GameObject;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.graphics.GamePaint;
import com.corrodinggames.rts.gameFramework.graphics.GraphicsEngine;
import com.corrodinggames.rts.gameFramework.graphics.ShaderProgram;
import com.corrodinggames.rts.gameFramework.utility.GameViewUtils;
import io.github.rwx.geometry.PointF;
import io.github.rwx.geometry.Rect;
import io.github.rwx.geometry.RectF;
import io.github.rwx.mod.registry.RenderRegistry;
import io.github.rwx.render.canvas.*;

import java.io.IOException;

/**
 * 单个特效实例（爆炸、火焰、烟雾、激光、文字飘字等）。
 * <p>
 * 生命周期由 {@link EffectManager} 的对象池驱动：
 * <ul>
 *   <li>{@link #free()} —— 归还池前把全部字段复位成默认值；</li>
 *   <li>{@link #recycle(Effect)} —— 从一条"模板特效"整体复制参数，用于批量生成；</li>
 *   <li>{@link #draw(float)} —— 每帧推进计时、动画帧、物理与拖尾发射；</li>
 *   <li>{@link #update(GameEngine, boolean)} —— 计算屏幕矩形、颜色与变换后提交一次绘制。</li>
 * </ul>
 * 注意：本类大量使用公开字段，外部（自定义单位配置、Mod API）会直接读写，
 * 因此字段名保持原样，仅内部局部变量做了语义化命名。
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.d.e */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/d/e.class */
public final class Effect {

    // ------------------------------------------------------------------
    // 一、归属与管理
    // ------------------------------------------------------------------

    /** 所属特效管理器（负责对象池、图集与共享画笔）。 */
    /* JADX INFO: renamed from: ay */
    private final EffectManager effectManager;

    /** 参数模板：决定图集、拖尾、死亡发射等静态配置。 */
    /* JADX INFO: renamed from: a */
    public EffectTemplate template = EffectTemplate.defaultEffectTemplate;

    /** 品质档位，低画质下会被管理器跳过或降级。 */
    /* JADX INFO: renamed from: q */
    public EffectQuality priority = EffectQuality.verylow;

    /** 特效种类（{@code KIND_*} 常量），仅用于管理器分流。 */
    /* JADX INFO: renamed from: g */
    public int effectKind;

    /** 是否占用着池中的槽位；{@link #reset()} 会清零并回写计数。 */
    /* JADX INFO: renamed from: o */
    public boolean isActive;

    /** 是否为 UI 层特效（不参与世界坐标与迷雾判定）。 */
    /* JADX INFO: renamed from: p */
    public boolean isUiEffect;

    // ------------------------------------------------------------------
    // 二、挂接对象
    // ------------------------------------------------------------------

    /** 跟随/挂接的游戏对象；非空时坐标以该对象为基准。 */
    /* JADX INFO: renamed from: b */
    public GameObject parentObject;

    /** 为 true 时叠加父对象高度，否则只取平面坐标。 */
    /* JADX INFO: renamed from: c */
    public boolean ignoreParentZ;

    /** 是否为光照特效（参与光照合成而非直接绘制）。 */
    /* JADX INFO: renamed from: d */
    public boolean isLight;

    /** 模板要求父对象销毁后仍存活；为 false 时父对象死亡即终止。 */
    /* JADX INFO: renamed from: e */
    public boolean showInFog = true;

    /** 迷雾可见性是否已确认（判定一次后不再重复查询）。 */
    /* JADX INFO: renamed from: f */
    public boolean visibilityChecked = false;

    // ------------------------------------------------------------------
    // 三、坐标与运动
    // ------------------------------------------------------------------

    /** 相对坐标 X（挂接父对象时为偏移量）。 */
    /* JADX INFO: renamed from: I */
    public float posX;

    /** 相对坐标 Y。 */
    /* JADX INFO: renamed from: J */
    public float posY;

    /** 高度 Z，正值向上。 */
    /* JADX INFO: renamed from: K */
    public float posZ;

    /** 速度分量。 */
    /* JADX INFO: renamed from: P */
    public float velocityX;
    /* JADX INFO: renamed from: Q */
    public float velocityY;
    /* JADX INFO: renamed from: R */
    public float velocityZ;

    /** 是否受空气阻力影响（速度按比例衰减并额外产生横向漂移）。 */
    /* JADX INFO: renamed from: u */
    public boolean useGravity;

    /** 是否做地面弹跳（碎片、弹壳）。 */
    /* JADX INFO: renamed from: v */
    public boolean useBounce;

    /** 弹跳使用的重力系数。 */
    /* JADX INFO: renamed from: w */
    public float physicsGravity = 1.0f;

    /** 上下浮动（呼吸）振幅与周期。 */
    /* JADX INFO: renamed from: S */
    public float bobAmplitude;
    /* JADX INFO: renamed from: T */
    public float bobPeriod;

    /** 平面旋转角（度）。 */
    /* JADX INFO: renamed from: Y */
    public float rotation;

    /** 每帧角度增量（度/秒）。 */
    /* JADX INFO: renamed from: Z */
    public float rotationSpeed;

    // ------------------------------------------------------------------
    // 四、时间
    // ------------------------------------------------------------------

    /** 启动延迟；大于 0 时不推进寿命也不绘制。 */
    /* JADX INFO: renamed from: U */
    public float delayedStartTimer;

    /** 剩余寿命；小于 0 时回收。 */
    /* JADX INFO: renamed from: V */
    public float lifeTimer;

    /** 初始寿命，用于计算进度百分比。 */
    /* JADX INFO: renamed from: W */
    public float lifeMax;

    /** 拖尾发射计时器。 */
    /* JADX INFO: renamed from: X */
    public float trailTimer = 0.0f;

    // ------------------------------------------------------------------
    // 五、透明度与颜色
    // ------------------------------------------------------------------

    /** 整体透明度倍率。 */
    /* JADX INFO: renamed from: E */
    public float alpha;

    /** 淡入：在 {@link #fadeDuration} 之前按剩余寿命插值透明度。 */
    /* JADX INFO: renamed from: r */
    public boolean fadeIn;

    /** 淡出：末段按已过时间插值透明度。 */
    /* JADX INFO: renamed from: s */
    public boolean fadeOut;

    /** 淡入/淡出时长。 */
    /* JADX INFO: renamed from: t */
    public float fadeDuration;

    /** 起始颜色（ARGB，-1 表示不参与着色）。 */
    /* JADX INFO: renamed from: x */
    public int startColor;

    /** 结束颜色。 */
    /* JADX INFO: renamed from: y */
    public int endColor;

    /** 颜色过渡时长；负值表示不启用过渡。 */
    /* JADX INFO: renamed from: z */
    public float endColorTransitionTime = -1.0f;

    /** 光照色滤镜缓存（由起止颜色推导出的乘法滤镜）。 */
    /* JADX INFO: renamed from: B */
    public MultiplyAddColorFilter lightingColorFilter = null;

    /** 当前是否已把滤镜挂到共享画笔上。 */
    /* JADX INFO: renamed from: aw */
    public boolean hasColorFilterApplied;

    /** 上次写进画笔的 alpha，用于跳过无变化的重复设置。 */
    /* JADX INFO: renamed from: au */
    public float cachedAlpha;

    /** 上次写进画笔的 RGB 打包值，理由同上。 */
    /* JADX INFO: renamed from: av */
    public int cachedColor;

    // ------------------------------------------------------------------
    // 六、缩放与锚点
    // ------------------------------------------------------------------

    /** 统一缩放的起止值。 */
    /* JADX INFO: renamed from: G */
    public float scaleFrom;
    /* JADX INFO: renamed from: F */
    public float scaleTo;

    /** 分轴缩放起止值；NaN 表示该轴沿用统一缩放。 */
    public float scaleXFrom;
    public float scaleXTo;
    public float scaleYFrom;
    public float scaleYTo;

    /** 纹理纵向锚点（0=顶部，1=底部），默认居中。 */
    public float imageAnchorY;

    /** 为 true 时缩放随摄像机 zoom 反向补偿，保持屏幕尺寸恒定。 */
    /* JADX INFO: renamed from: H */
    public boolean scaleWithZoom;

    /** 以中心而非左上角定位。 */
    /* JADX INFO: renamed from: an */
    public boolean isCentered = false;

    /** 额外纵向锚点偏移（相对纹理高度的比例）。 */
    /* JADX INFO: renamed from: ao */
    public float verticalAnchorOffset = 0.0f;

    /** 绘制层级：1=地面贴花，2=普通，3=水面折射，4=UI/屏幕空间。 */
    /* JADX INFO: renamed from: ar */
    public short drawLayer = 2;

    /** 是否绘制配套阴影纹理。 */
    /* JADX INFO: renamed from: as */
    public boolean shadow = false;

    // ------------------------------------------------------------------
    // 七、帧动画
    // ------------------------------------------------------------------

    /** 是否启用图集帧动画。 */
    /* JADX INFO: renamed from: ae */
    public boolean animateFrames;

    /** 动画帧区间与当前帧（浮点，便于亚帧插值）。 */
    /* JADX INFO: renamed from: af */
    public int animateFrameStart;
    /* JADX INFO: renamed from: ag */
    public int animateFrameEnd;
    /* JADX INFO: renamed from: ak */
    public float currentFrame;

    /** 来回播放 / 循环播放 / 反向播放标记。 */
    /* JADX INFO: renamed from: ah */
    public boolean animateFramePingPong;
    /* JADX INFO: renamed from: ai */
    public boolean animateFrameLooping;
    /* JADX INFO: renamed from: al */
    public boolean animateFrameReversing;

    /** 播放速度（帧/秒）。 */
    /* JADX INFO: renamed from: aj */
    public float animateFrameSpeed;

    /** 未使用的历史标记位，保留以兼容旧配置。 */
    /* JADX INFO: renamed from: am */
    public boolean unusedFlag1;

    /** 当前整数帧号与图集条带索引。 */
    /* JADX INFO: renamed from: ap */
    public int frameIndex;
    /* JADX INFO: renamed from: aq */
    public int stripIndex;

    // ------------------------------------------------------------------
    // 八、激光与文字
    // ------------------------------------------------------------------

    /** 是否为激光（从自身坐标连一条线到目标点）。 */
    /* JADX INFO: renamed from: L */
    public boolean isLaser;

    /** 激光终点。 */
    /* JADX INFO: renamed from: M */
    public float laserTargetX;
    /* JADX INFO: renamed from: N */
    public float laserTargetY;
    /* JADX INFO: renamed from: O */
    public float laserTargetZ;

    /** 飘字内容及其画笔、偏移。 */
    /* JADX INFO: renamed from: aa */
    public String text;
    /* JADX INFO: renamed from: ab */
    public Paint textPaint;
    /* JADX INFO: renamed from: ac */
    public float textXOffset;
    /* JADX INFO: renamed from: ad */
    public float textYOffset;

    // ------------------------------------------------------------------
    // 九、着色与绘制资源
    // ------------------------------------------------------------------

    /** 死亡时触发的子特效链深度，超过 20 层后停止递归。 */
    /* JADX INFO: renamed from: A */
    public short emitRecursionDepth;

    /** 本特效专用画笔（需要着色/滤镜时使用）。 */
    /* JADX INFO: renamed from: at */
    public GamePaint colorPaint = getFreshTexture();

    // ------------------------------------------------------------------
    // 十、静态常量与共享缓存
    // ------------------------------------------------------------------

    /* JADX INFO: renamed from: h */
    public static int KIND_LIGHT = 1;
    /* JADX INFO: renamed from: i */
    public static int KIND_MUZZLE_FLASH = 2;
    /* JADX INFO: renamed from: j */
    public static int KIND_FLAME = 3;
    /* JADX INFO: renamed from: k */
    public static int KIND_FIRE = 4;
    /* JADX INFO: renamed from: l */
    public static int KIND_SMOKE = 5;
    /* JADX INFO: renamed from: m */
    public static int KIND_BLOOD = 6;
    /* JADX INFO: renamed from: n */
    public static int KIND_ALTERNATE_FIRE = 7;

    /** 最近一次构造的光照滤镜及其实参颜色，避免同一颜色重复 new。 */
    /* JADX INFO: renamed from: C */
    public static MultiplyAddColorFilter cachedLightingColorFilter = null;
    /* JADX INFO: renamed from: D */
    public static int cachedLightingColorFilterColor = 0;

    /** 预乘 alpha 的纹理表：索引越大越不透明，省去逐次设置 alpha。 */
    /* JADX INFO: renamed from: ax */
    public static GamePaint[] alphaTextures = new GamePaint[128];

    protected Effect(EffectManager effectManager) {
        this.effectManager = effectManager;
    }

    static {
        // 预先构造 128 张不同 alpha 的画笔：索引 0 全透明，127 全不透明
        for (int alphaIndex = 0; alphaIndex < alphaTextures.length; alphaIndex++) {
            alphaTextures[alphaIndex] = getFreshTexture();
            alphaTextures[alphaIndex].c((int) ((alphaIndex / (float) (alphaTextures.length - 1)) * 255.0f));
        }
    }

    /** 从渲染后端取一张新的空画笔（未设置颜色）。 */
    /* JADX INFO: renamed from: a */
    public static GamePaint getFreshTexture() {
        return GameViewUtils.createSimplePaint();
    }

    /**
     * 按 0..1 的透明度取预乘好的画笔。
     * 超出范围会夹取到最近端点，避免数组越界。
     */
    /* JADX INFO: renamed from: a */
    public GamePaint getTexture(float alpha01) {
        int alphaIndex = (int) (alpha01 * (alphaTextures.length - 1));
        if (alphaIndex < 0) {
            alphaIndex = 0;
        }
        if (alphaIndex > alphaTextures.length - 1) {
            alphaIndex = alphaTextures.length - 1;
        }
        return alphaTextures[alphaIndex];
    }

    /**
     * 结束本特效并归还槽位。
     * <p>
     * 若模板配置了 {@code alsoEmitEffectsOnDeath}，会在死亡位置再发射一轮子特效
     * （递归深度上限 20 层，防止连锁爆炸无限扩散）。
     */
    /* JADX INFO: renamed from: b */
    public void reset() {
        if (!this.isActive) {
            return;
        }
        this.isActive = false;
        this.effectManager.activeEffectsCount--;
        EffectManager.useStrictCounting = true;

        if (this.template.alsoEmitEffectsOnDeath == null || this.emitRecursionDepth >= 20) {
            return;
        }

        // 死亡位置：父对象存在时叠加其坐标
        float deathX = this.posX;
        float deathY = this.posY;
        float deathZ = this.posZ;
        if (this.parentObject != null) {
            deathX += this.parentObject.posX;
            deathY += this.parentObject.posY;
            deathZ += this.parentObject.posZ;
        }
        this.template.alsoEmitEffectsOnDeath.spawn(
                deathX, deathY, deathZ, this.rotation, this.parentObject, 0, this.emitRecursionDepth);
    }

    /**
     * 归还到对象池前复位所有字段。
     * 复位顺序与历史实现一致，末尾清掉画笔上挂着的滤镜/混合模式/着色器。
     */
    /* JADX INFO: renamed from: c */
    public void free() {
        // 归属与显示
        this.template = EffectTemplate.defaultEffectTemplate;
        this.priority = EffectQuality.verylow;
        this.parentObject = null;
        this.ignoreParentZ = false;
        this.isLight = false;
        this.showInFog = true;
        this.visibilityChecked = false;
        this.effectKind = 0;
        this.isUiEffect = false;

        // 坐标与运动
        this.posX = 0.0f;
        this.posY = 0.0f;
        this.isLaser = false;
        this.laserTargetX = 0.0f;
        this.laserTargetY = 0.0f;
        this.laserTargetZ = 0.0f;
        this.posZ = 0.0f;
        this.drawLayer = (short) 2;
        this.isCentered = false;
        this.verticalAnchorOffset = 0.0f;

        // 帧动画
        this.animateFrames = false;
        this.currentFrame = 0.0f;
        this.animateFrameSpeed = 0.0f;
        this.animateFrameEnd = 0;
        this.animateFramePingPong = false;
        this.animateFrameLooping = false;
        this.animateFrameReversing = false;
        this.unusedFlag1 = false;
        this.frameIndex = 0;
        this.stripIndex = 0;

        // 时间
        this.delayedStartTimer = 0.0f;
        this.lifeTimer = 15.0f;
        this.lifeMax = this.lifeTimer;
        this.trailTimer = 0.0f;

        // 淡入淡出与缩放
        this.fadeIn = false;
        this.fadeOut = false;
        this.fadeDuration = 0.0f;
        this.scaleTo = 1.0f;
        this.scaleFrom = 1.0f;
        this.scaleXFrom = Float.NaN;
        this.scaleXTo = Float.NaN;
        this.scaleYFrom = Float.NaN;
        this.scaleYTo = Float.NaN;
        this.imageAnchorY = 0.5f;
        this.scaleWithZoom = false;

        // 物理
        this.useGravity = false;
        this.useBounce = false;
        this.physicsGravity = 1.0f;

        // 透明度、旋转、速度、浮动
        this.alpha = 1.0f;
        this.rotation = 0.0f;
        this.rotationSpeed = 0.0f;
        this.velocityX = 0.0f;
        this.velocityY = 0.0f;
        this.velocityZ = 0.0f;
        this.bobAmplitude = 0.0f;
        this.bobPeriod = 0.0f;

        // 文字
        this.text = null;
        this.textPaint = null;
        this.textXOffset = 0.0f;
        this.textYOffset = 0.0f;

        // 颜色与着色
        this.emitRecursionDepth = (short) 0;
        this.startColor = -1;
        this.lightingColorFilter = null;
        this.endColor = -1;
        this.endColorTransitionTime = -1.0f;
        this.colorPaint.a((ColorFilter) null);
        this.colorPaint.a((CanvasBlendMode) null);
        this.hasColorFilterApplied = false;
        this.colorPaint.a((DisplacementEffect) null);
        this.colorPaint.a((ShaderProgram) null);
        this.shadow = false;
    }

    /**
     * 把另一个特效的全部参数复制到本实例（对象池"克隆模板"路径）。
     * 注意：{@code animateFrameReversing} 在历史实现中取自源的
     * {@code animateFramePingPong}，这里保持原样以免改变行为。
     */
    /* JADX INFO: renamed from: a */
    public void recycle(Effect effect) {
        this.template = effect.template;
        this.priority = effect.priority;
        this.effectKind = effect.effectKind;
        this.parentObject = effect.parentObject;
        this.ignoreParentZ = effect.ignoreParentZ;
        this.isLight = effect.isLight;
        this.showInFog = effect.showInFog;
        this.isUiEffect = effect.isUiEffect;
        this.posX = effect.posX;
        this.posY = effect.posY;
        this.isLaser = effect.isLaser;
        this.laserTargetX = effect.laserTargetX;
        this.laserTargetY = effect.laserTargetY;
        this.laserTargetZ = effect.laserTargetZ;
        this.posZ = effect.posZ;
        this.drawLayer = effect.drawLayer;
        this.isCentered = effect.isCentered;
        this.verticalAnchorOffset = effect.verticalAnchorOffset;
        this.animateFrames = effect.animateFrames;
        this.currentFrame = effect.currentFrame;
        this.animateFrameSpeed = effect.animateFrameSpeed;
        this.animateFrameEnd = effect.animateFrameEnd;
        this.animateFramePingPong = effect.animateFramePingPong;
        this.animateFrameLooping = effect.animateFrameLooping;
        this.animateFrameReversing = effect.animateFramePingPong;
        this.unusedFlag1 = effect.unusedFlag1;
        this.frameIndex = effect.frameIndex;
        this.stripIndex = effect.stripIndex;
        this.delayedStartTimer = effect.delayedStartTimer;
        this.lifeTimer = effect.lifeTimer;
        this.lifeMax = effect.lifeMax;
        this.trailTimer = effect.trailTimer;
        this.fadeIn = effect.fadeIn;
        this.fadeOut = effect.fadeOut;
        this.fadeDuration = effect.fadeDuration;
        this.scaleTo = effect.scaleTo;
        this.scaleFrom = effect.scaleFrom;
        this.scaleXFrom = effect.scaleXFrom;
        this.scaleXTo = effect.scaleXTo;
        this.scaleYFrom = effect.scaleYFrom;
        this.scaleYTo = effect.scaleYTo;
        this.imageAnchorY = effect.imageAnchorY;
        this.scaleWithZoom = effect.scaleWithZoom;
        this.useGravity = effect.useGravity;
        this.useBounce = effect.useBounce;
        this.physicsGravity = effect.physicsGravity;
        this.alpha = effect.alpha;
        this.rotation = effect.rotation;
        this.rotationSpeed = effect.rotationSpeed;
        this.velocityX = effect.velocityX;
        this.velocityY = effect.velocityY;
        this.velocityZ = effect.velocityZ;
        this.bobAmplitude = effect.bobAmplitude;
        this.bobPeriod = effect.bobPeriod;
        this.text = effect.text;
        this.textPaint = effect.textPaint;
        this.textXOffset = effect.textXOffset;
        this.textYOffset = effect.textYOffset;
        this.emitRecursionDepth = effect.emitRecursionDepth;
        this.startColor = effect.startColor;
        this.endColor = effect.endColor;
        this.endColorTransitionTime = effect.endColorTransitionTime;
        this.lightingColorFilter = effect.lightingColorFilter;
        this.shadow = effect.shadow;
        this.colorPaint.a(effect.colorPaint.getBlendMode());
    }

    /**
     * 每帧推进：延迟 → 寿命 → 帧动画 → 物理 → 位移 → 拖尾发射。
     * <p>
     * 时序很重要：寿命先减，若已耗尽立即回收，不再推进后续状态；
     * 帧动画的"播完即回收"也走同一出口。
     */
    /* JADX INFO: renamed from: b */
    public void draw(float delta) {
        // 阶段 1：启动延迟
        this.delayedStartTimer = Utility.moveTowardsZero(this.delayedStartTimer, delta);
        if (this.delayedStartTimer > 0.0f) {
            return;
        }

        // 阶段 2：寿命与挂接对象存活检查
        this.lifeTimer -= delta;
        if (this.parentObject != null && this.parentObject.isDestroyed && !this.template.liveAfterAttachedDies) {
            this.lifeTimer = -1.0f;
        }
        if (this.lifeTimer < 0.0f) {
            reset();
            return;
        }

        // 阶段 3：图集帧动画（正向/反向推进 + 来回 / 循环 / 停格）
        if (this.animateFrames) {
            if (this.animateFrameReversing) {
                this.currentFrame -= this.animateFrameSpeed * delta;
            } else {
                this.currentFrame += this.animateFrameSpeed * delta;
            }

            if (this.animateFramePingPong) {
                if (this.animateFrameReversing) {
                    // 倒放到起点：循环则折返，否则结束
                    if (this.currentFrame < this.animateFrameStart) {
                        if (!this.animateFrameLooping) {
                            reset();
                            return;
                        }
                        this.animateFrameReversing = false;
                        this.currentFrame = this.animateFrameStart;
                    }
                } else if (this.currentFrame >= this.animateFrameEnd + 1) {
                    // 正放到终点：折返
                    this.animateFrameReversing = true;
                    this.currentFrame = this.animateFrameEnd;
                }
            } else if (this.currentFrame >= this.animateFrameEnd + 1) {
                // 单向播放：循环则回首帧，否则结束
                if (!this.animateFrameLooping) {
                    reset();
                    return;
                }
                this.currentFrame = this.animateFrameStart;
            }

            this.frameIndex = (int) this.currentFrame;
        }

        // 阶段 4：空气阻力（纵向按速度比例衰减，横向恒定漂移）
        if (this.useGravity) {
            this.velocityZ -= (this.velocityZ * 0.002f) * delta;
            this.velocityX -= delta * 0.0015f;
        }

        // 阶段 5：地面弹跳
        if (this.useBounce) {
            if (this.posZ > 0.0f) {
                this.velocityZ -= (0.1f * this.physicsGravity) * delta;
            } else {
                // 触地：反弹并损失一半能量，随后快速收敛
                if (this.velocityZ < 0.0f) {
                    this.velocityZ = -this.velocityZ;
                    this.velocityZ *= 0.5f;
                    this.velocityZ = Utility.moveTowardsZero(this.velocityZ, 1.3f);
                }
                if (this.posZ < 0.0f) {
                    this.posZ = 0.0f;
                }
                // 基本静止后降到地面贴花层
                if (this.velocityZ < 0.2d) {
                    this.drawLayer = (short) 1;
                }
                this.velocityX = Utility.moveTowardsZero(this.velocityX, 0.15f * delta);
                this.velocityY = Utility.moveTowardsZero(this.velocityY, 0.15f * delta);
                this.rotationSpeed = Utility.moveTowardsZero(this.rotationSpeed, 1.0f * delta);
            }
        }

        // 阶段 6：位移与自转
        this.posX += this.velocityX * delta;
        this.posY += this.velocityY * delta;
        this.posZ += this.velocityZ * delta;
        this.rotation += this.rotationSpeed * delta;

        // 阶段 7：拖尾发射（按模板频率，在当前位置生成子特效）
        if (this.template.trailEffect != null) {
            this.trailTimer += delta;
            if (this.trailTimer > this.template.trailEffectRate) {
                this.trailTimer = 0.0f;
                if (this.emitRecursionDepth < 20) {
                    float trailX = this.posX;
                    float trailY = this.posY;
                    float trailZ = this.posZ;
                    if (this.parentObject != null) {
                        trailX += this.parentObject.posX;
                        trailY += this.parentObject.posY;
                        trailZ += this.parentObject.posZ;
                    }
                    this.template.trailEffect.spawn(
                            trailX, trailY, trailZ, this.rotation, this.parentObject, 0, this.emitRecursionDepth);
                }
            }
        }
    }

    /**
     * 把图集内的第 {@code frameIndex} 帧换算成纹理矩形（按行优先排布）。
     * 超过一行的帧号会自动换行计算，因此调用方无需关心行列拆分。
     */
    /* JADX INFO: renamed from: a */
    public static void computeSpriteRect(int frameIndex, SpriteSheet spriteSheet, Rect outRect) {
        int row = 0;
        if (frameIndex >= spriteSheet.framesPerRow) {
            row = 0 + (frameIndex / spriteSheet.framesPerRow);
            frameIndex %= spriteSheet.framesPerRow;
        }
        int left = spriteSheet.offsetX + (frameIndex * spriteSheet.stepX);
        int top = spriteSheet.offsetY + (row * spriteSheet.stepY);
        outRect.a = left;
        outRect.b = top;
        outRect.c = left + spriteSheet.frameWidth;
        outRect.d = top + spriteSheet.frameHeight;
    }

    /**
     * 绘制入口：完成剔除、变换、着色后提交一次绘制。
     *
     * @param gameEngine 当前引擎（提供摄像机、迷雾、着色能力）
     * @param z          阴影/反射通道标记：为 true 时压平高度、单色化并只画阴影纹理
     * @return 恒为 true（保留返回值的语义：已处理该特效）
     */
    /* JADX INFO: renamed from: a */
    public boolean update(GameEngine gameEngine, boolean z) {
        // 阶段 1：延迟未结束或阴影通道下贴地特效直接跳过
        Rect spriteRect = EffectManager.rect;
        RectF screenRect = EffectManager.rectF;
        if (this.delayedStartTimer > 0.0f) {
            return false;
        }
        if (z && this.posZ < 1.0f) {
            return false;
        }

        // 阶段 2：自定义渲染注册表可完全接管绘制
        if (RenderRegistry.drawEffect(this, gameEngine, z)) {
            return true;
        }

        // 阶段 3：确定图集并算出当前帧的纹理矩形
        SpriteSheet spriteSheet;
        if (this.template.imageStrip != null) {
            spriteSheet = this.template.imageStrip;
        } else {
            spriteSheet = EffectManager.effectTemplates[this.stripIndex];
        }
        if (!spriteSheet.singleFrame) {
            computeSpriteRect(this.frameIndex, spriteSheet, spriteRect);
        } else {
            spriteRect.a(0, 0, spriteSheet.texture.m(), spriteSheet.texture.l());
        }

        // 阶段 4：世界坐标 → 屏幕坐标（阴影通道忽略高度）
        PointF spriteOrigin;
        if (!z) {
            spriteOrigin = Utility.createPointWithOffset(this.posX, this.posY, this.posZ);
        } else {
            spriteOrigin = Utility.createPointWithOffset(this.posX, this.posY, 0.0f);
        }

        // 阶段 5：缩放（统一缩放 + 可选分轴缩放）
        boolean isScreenSpaceLayer = this.drawLayer == 4;
        float uniformScale = 1.0f;
        if (this.scaleFrom != 1.0f || this.scaleTo != 1.0f || this.scaleWithZoom) {
            uniformScale = Utility.lerp(this.scaleFrom, this.scaleTo, 1.0f - (this.lifeTimer / this.lifeMax));
            boolean isNotScreenSpace = this.drawLayer != 4;
            if (this.scaleWithZoom && isNotScreenSpace) {
                // 反向补偿摄像机缩放，使特效在屏幕上保持固定像素大小
                uniformScale = uniformScale * (1.0f / gameEngine.zoom) * gameEngine.screenScale;
            }
        }
        float lifeProgress = 1.0f - (this.lifeTimer / this.lifeMax);
        float scaleX = Float.isNaN(this.scaleXFrom)
                ? uniformScale
                : Utility.lerp(this.scaleXFrom, this.scaleXTo, lifeProgress);
        float scaleY = Float.isNaN(this.scaleYFrom)
                ? uniformScale
                : Utility.lerp(this.scaleYFrom, this.scaleYTo, lifeProgress);

        // 阶段 6：屏幕矩形 + 居中 / 纵向锚点修正
        screenRect.a(
                spriteOrigin.x,
                spriteOrigin.y,
                spriteOrigin.x + spriteRect.b(),
                spriteOrigin.y + spriteRect.c());
        if (this.isCentered) {
            screenRect.a((-screenRect.b()) / 2.0f, (-screenRect.c()) / 2.0f);
        }
        if (this.verticalAnchorOffset != 0.0f) {
            screenRect.a(0.0f, screenRect.c() * this.verticalAnchorOffset * uniformScale);
        }
        if (this.imageAnchorY != 0.5f) {
            screenRect.a(0.0f, screenRect.c() * (0.5f - this.imageAnchorY));
        }

        // 阶段 7：挂接到父对象则整体平移（阴影通道不叠加高度）
        if (this.parentObject != null) {
            if (!z && !this.ignoreParentZ) {
                screenRect.a(this.parentObject.posX, this.parentObject.posY - this.parentObject.posZ);
            } else {
                screenRect.a(this.parentObject.posX, this.parentObject.posY);
            }
        }

        // 阶段 8：视锥剔除（屏幕空间层与激光不做此检查）
        if ((!isScreenSpaceLayer || this.isLaser) && !Utility.rectanglesOverlap(gameEngine.bufferedVisibleWorldRect, screenRect)) {
            return false;
        }

        // 阶段 9：迷雾可见性（只判定一次，之后缓存结果）
        if (!this.showInFog && !isScreenSpaceLayer && !this.visibilityChecked) {
            if (!gameEngine.tileMap.isWorldPointVisibleForTeam(screenRect.d(), screenRect.e(), gameEngine.playerTeam)) {
                return false;
            }
            this.visibilityChecked = true;
        }

        // 阶段 10：摄像机偏移、上下浮动
        if (!isScreenSpaceLayer) {
            screenRect.a(-gameEngine.viewpointXSnapped, -gameEngine.viewpointYSnapped);
        }
        if (this.bobAmplitude != 0.0f) {
            screenRect.a(0.0f, Utility.fastSin(((this.lifeMax - this.lifeTimer) / this.bobPeriod) * 360.0f) * this.bobAmplitude);
        }

        // 阶段 11：颜色解算（起色 → 终色 的线性过渡，再乘整体 alpha）
        float elapsed = this.lifeMax - this.lifeTimer;
        float alpha = 1.0f;
        float red = 1.0f;
        float green = 1.0f;
        float blue = 1.0f;
        boolean needsColorFilter = this.colorPaint.getBlendMode() != null;

        if (this.startColor != -1) {
            alpha = ArgbColor.a(this.startColor) * 0.003921569f;
            int startRed = ArgbColor.b(this.startColor);
            int startGreen = ArgbColor.c(this.startColor);
            int startBlue = ArgbColor.d(this.startColor);
            if (startRed != 255 || startGreen != 255 || startBlue != 255) {
                needsColorFilter = true;
                red = startRed * 0.003921569f;
                green = startGreen * 0.003921569f;
                blue = startBlue * 0.003921569f;
            }
        }

        if (this.endColorTransitionTime >= 0.0f) {
            float endAlpha = ArgbColor.a(this.endColor) * 0.003921569f;
            float endRed = ArgbColor.b(this.endColor) * 0.003921569f;
            float endGreen = ArgbColor.c(this.endColor) * 0.003921569f;
            float endBlue = ArgbColor.d(this.endColor) * 0.003921569f;
            if (this.endColorTransitionTime <= elapsed) {
                // 过渡期已过：完全采用终色
                alpha = endAlpha;
                needsColorFilter = true;
                red = endRed;
                green = endGreen;
                blue = endBlue;
            } else {
                // 过渡中：按 elapsed / transitionTime 插值
                float transitionProgress = elapsed / this.endColorTransitionTime;
                float inverseProgress = 1.0f - transitionProgress;
                alpha = (alpha * inverseProgress) + (endAlpha * transitionProgress);
                needsColorFilter = true;
                red = (red * inverseProgress) + (endRed * transitionProgress);
                green = (green * inverseProgress) + (endGreen * transitionProgress);
                blue = (blue * inverseProgress) + (endBlue * transitionProgress);
            }
        }

        // 阶段 12：淡入 / 淡出
        float finalAlpha;
        if (this.fadeIn && elapsed >= this.fadeDuration) {
            finalAlpha = alpha * (this.lifeTimer / (this.lifeMax - this.fadeDuration)) * this.alpha;
        } else if (this.fadeOut && elapsed < this.fadeDuration) {
            finalAlpha = alpha * (elapsed / this.fadeDuration) * this.alpha;
        } else {
            finalAlpha = alpha * this.alpha;
        }
        if (finalAlpha > 1.0f) {
            finalAlpha = 1.0f;
        }
        if (finalAlpha < 0.0f) {
            finalAlpha = 0.0f;
        }

        // 阶段 13：旋转与缩放变换（首次需要时保存画布状态）
        boolean transformPushed = false;
        GraphicsEngine graphicsEngine = gameEngine.renderGraphicsEngine;
        if (this.rotation != 0.0f) {
            transformPushed = true;
            graphicsEngine.k();
            // 纹理默认朝上，故整体补偿 90 度
            graphicsEngine.a(this.rotation + 90.0f, screenRect.d(), screenRect.e());
        }
        if (scaleX != 1.0f || scaleY != 1.0f) {
            if (!transformPushed) {
                transformPushed = true;
                graphicsEngine.k();
            }
            graphicsEngine.a(scaleX, scaleY, screenRect.d(), screenRect.e());
        }

        // 阶段 14：阴影通道改成暗色剪影（1/3 透明度 + 纯黑）
        if (z) {
            finalAlpha = Utility.clampTo255(finalAlpha / 3.0f, 0.0f, 1.0f);
            red = 0.0f;
            green = 0.0f;
            blue = 0.0f;
            needsColorFilter = true;
        }

        // 阶段 15：光照色滤镜（后端要求 tint 时）；同色复用缓存实例
        if (needsColorFilter && graphicsEngine.backendCapabilities().getRequiresImageTintColorFilter() && !z && this.lightingColorFilter == null) {
            int tintColor = Utility.packArgb(255, (int) (red * 255.0f), (int) (green * 255.0f), (int) (blue * 255.0f));
            if (cachedLightingColorFilter != null && cachedLightingColorFilterColor == tintColor) {
                this.lightingColorFilter = cachedLightingColorFilter;
            } else {
                cachedLightingColorFilter = new MultiplyAddColorFilter(tintColor, 0);
                cachedLightingColorFilterColor = tintColor;
                this.lightingColorFilter = cachedLightingColorFilter;
            }
        }

        // 阶段 16：把滤镜挂到/摘离共享画笔
        MultiplyAddColorFilter lightingFilter = this.lightingColorFilter;
        if (lightingFilter != null) {
            if (!this.hasColorFilterApplied) {
                this.colorPaint.a(lightingFilter);
                this.hasColorFilterApplied = true;
            }
            needsColorFilter = true;
        } else if (this.hasColorFilterApplied) {
            this.colorPaint.a((ColorFilter) null);
            this.hasColorFilterApplied = false;
        }

        // 阶段 17：水面折射层（drawLayer == 3）配置位移着色器
        if (this.drawLayer == 3) {
            if (EffectManager.displacementEffect == null) {
                GameEngine.log("Loading displacement effect");
                EffectManager.displacementEffect = new DisplacementEffect();
            }
            if (EffectManager.shader == null) {
                try {
                    EffectManager.shader = new ShaderProgram("assets/shaders/post_displacement.frag");
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
            if (this.effectManager.texture != null) {
                DisplacementEffect displacementEffect = EffectManager.displacementEffect;
                displacementEffect.configure(this.effectManager.texture, 0.12f * gameEngine.zoom);
                this.colorPaint.a(displacementEffect);

                ShaderProgram shaderProgram = EffectManager.shader;
                shaderProgram.a("screenBase", this.effectManager.texture);
                shaderProgram.b("screenBaseSize", this.effectManager.texture);
                shaderProgram.a("u_resolution", gameEngine.screenWidth, gameEngine.screenHeight);
                shaderProgram.a("u_offsetBy", 0.12f * gameEngine.zoom);
                shaderProgram.a("u_uiScaling", 1.0f);
                this.colorPaint.a(shaderProgram);
                needsColorFilter = true;
            }
        }

        // 阶段 18：选纹理——需要着色时用专用画笔（并跳过无变化的重复设色），
        //          否则直接从预乘 alpha 表中取
        GamePaint texture;
        if (!needsColorFilter) {
            texture = getTexture(finalAlpha);
        } else {
            texture = this.colorPaint;
            int rgbColor = Utility.packArgb(255, (int) (red * 255.0f), (int) (green * 255.0f), (int) (blue * 255.0f));
            float alphaDelta = this.cachedAlpha - finalAlpha;
            if (alphaDelta < -0.01f || alphaDelta > 0.01f || this.cachedColor != rgbColor) {
                this.cachedAlpha = finalAlpha;
                this.cachedColor = rgbColor;
                this.colorPaint.b(Utility.packArgb(
                        (int) (finalAlpha * 255.0f),
                        (int) (red * 255.0f),
                        (int) (green * 255.0f),
                        (int) (blue * 255.0f)));
            }
        }

        // 阶段 19：飘字（可单独指定文字画笔）
        if (this.text != null) {
            Paint textPaint = texture;
            if (this.textPaint != null) {
                textPaint = this.textPaint;
            }
            graphicsEngine.a(this.text, screenRect.d() + this.textXOffset, screenRect.e() + this.textYOffset, textPaint);
        }

        // 阶段 20：提交绘制——激光 / 阴影通道用阴影纹理 / 普通精灵
        if (this.isLaser) {
            PointF laserEnd = Utility.createPointWithOffset(this.laserTargetX, this.laserTargetY, this.laserTargetZ);
            graphicsEngine.a(
                    screenRect.a,
                    screenRect.b,
                    laserEnd.x - gameEngine.viewpointXSnapped,
                    laserEnd.y - gameEngine.viewpointYSnapped,
                    this.effectManager.linePaint);
        } else if (z) {
            if (spriteSheet.shadowTexture != null) {
                graphicsEngine.a(spriteSheet.shadowTexture, spriteRect, screenRect, texture);
            }
        } else {
            graphicsEngine.a(spriteSheet.texture, spriteRect, screenRect, texture);
        }

        // 阶段 21：恢复画布状态
        if (transformPushed) {
            graphicsEngine.l();
        }
        return true;
    }
}
