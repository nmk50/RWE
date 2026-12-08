package com.corrodinggames.rts.gameFramework.effects;

import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.GameObject;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.network.GameInputStream;
import com.corrodinggames.rts.gameFramework.network.GameOutputStream;

import java.io.IOException;

/**
 * 特效发射器：在一段时间内按固定间隔持续生成同一个"模板特效"，
 * 并为每个新特效加上随机的速度、位置与旋转扰动。
 * <p>
 * 典型用途：建筑着火、残骸冒烟、喷火口等持续性视觉效果。
 * 发射器本身是 {@link GameObject}，参与网络同步（只同步坐标与存活时长），
 * 读档后不再继续发射（{@code isEmitting} 置 false）。
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.d.f */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/d/f.class */
public class EffectEmitter extends GameObject {

    // ------------------------------------------------------------------
    // 一、时序
    // ------------------------------------------------------------------

    /** 发射器剩余存活时长（秒），归零后自我移除。 */
    /* JADX INFO: renamed from: a */
    public float duration;

    /** 距离下一次发射的累计时间。 */
    /* JADX INFO: renamed from: c */
    float emitTimer;

    /** 帧序列计时（用于需要按帧切换模板的场景，默认未启用）。 */
    /* JADX INFO: renamed from: d */
    float frameTimer;

    /** 当前帧序号（浮点，便于累加）。 */
    /* JADX INFO: renamed from: e */
    float frameIndex;

    /** 两次发射之间的间隔（秒）。 */
    /* JADX INFO: renamed from: f */
    float emitInterval;

    /** 帧切换间隔（秒）；为 0 时每次发射都会重置帧号。 */
    /* JADX INFO: renamed from: g */
    float frameInterval;

    /** 帧序号上限，超过后回绕到 0。 */
    /* JADX INFO: renamed from: h */
    float maxFrames;

    /** 启动延迟，大于 0 时完全不工作。 */
    /* JADX INFO: renamed from: t */
    public float startDelay;

    // ------------------------------------------------------------------
    // 二、模板与品质
    // ------------------------------------------------------------------

    /** 被复制的模板特效（每个新特效先 recycle 它，再叠加随机扰动）。 */
    /* JADX INFO: renamed from: i */
    Effect effectTemplate;

    /** 生成特效时请求的品质档位。 */
    /* JADX INFO: renamed from: s */
    EffectQuality effectQuality;

    /** 所属特效管理器。 */
    /* JADX INFO: renamed from: x */
    private final EffectManager effectManager;

    /** 是否继续发射；读档恢复时关闭。 */
    /* JADX INFO: renamed from: b */
    public boolean isEmitting = true;

    /** 屏幕外是否仍然发射（默认只在可见时发射以省性能）。 */
    /* JADX INFO: renamed from: u */
    public boolean emitWhenOffscreen = false;

    // ------------------------------------------------------------------
    // 三、随机扰动范围
    // ------------------------------------------------------------------

    /** 速度抖动范围（正负对称）。 */
    /* JADX INFO: renamed from: m */
    float velocityRandomRangeX;
    /* JADX INFO: renamed from: n */
    float velocityRandomRangeY;
    /* JADX INFO: renamed from: o */
    float velocityRandomRangeZ;

    /** 生成位置抖动范围（正负对称）。 */
    /* JADX INFO: renamed from: p */
    float positionRandomRangeX;
    /* JADX INFO: renamed from: q */
    float positionRandomRangeY;

    /** 初始旋转抖动范围（正负对称，度）。 */
    /* JADX INFO: renamed from: r */
    float rotationRandomRange;

    // ------------------------------------------------------------------
    // 四、颜色覆盖
    // ------------------------------------------------------------------

    /** 非 0 时覆盖子特效的起始颜色（ARGB）。 */
    /* JADX INFO: renamed from: j */
    public int startColorOverride = 0;

    /** 结束颜色覆盖值。 */
    /* JADX INFO: renamed from: k */
    public int endColorOverride = 0;

    /** 颜色过渡时长；负值表示不启用覆盖。 */
    /* JADX INFO: renamed from: l */
    public int endColorTransitionTime = -1;

    // ------------------------------------------------------------------
    // 五、共享模板
    // ------------------------------------------------------------------

    /** 默认火焰模板（图集条带 18）。 */
    /* JADX INFO: renamed from: v */
    static Effect defaultFireEffect;

    /** 备用火焰模板（图集条带 7）。 */
    /* JADX INFO: renamed from: w */
    static Effect alternateFireEffect;

    /** 初始化两套火焰模板；由引擎启动流程调用一次。 */
    /* JADX INFO: renamed from: b */
    public static void initFireEffects() {
        EffectManager effectManager = GameEngine.getInstance().effectManager;

        Effect fireEffect = new Effect(effectManager);
        setupFireEffect(fireEffect, false);
        fireEffect.stripIndex = 18;
        fireEffect.fadeDuration = 15.0f;
        defaultFireEffect = fireEffect;

        Effect alternateEffect = new Effect(effectManager);
        setupAlternateFireEffect(alternateEffect, false);
        alternateFireEffect = alternateEffect;
    }

    @Override // com.corrodinggames.rts.gameFramework.GameObject, com.corrodinggames.rts.gameFramework.Serializable
    public void a(GameOutputStream gameOutputStream) throws IOException {
        gameOutputStream.writeFloat(this.posX);
        gameOutputStream.writeFloat(this.posY);
        gameOutputStream.writeFloat(this.duration);
        super.a(gameOutputStream);
    }

    @Override // com.corrodinggames.rts.gameFramework.GameObject
    public void a(GameInputStream gameInputStream) throws IOException {
        this.posX = gameInputStream.readFloat();
        this.posY = gameInputStream.readFloat();
        this.duration = gameInputStream.readFloat();
        // 读档后只保留残余火焰，不再生成新粒子
        this.isEmitting = false;
        super.a(gameInputStream);
    }

    public EffectEmitter(EffectManager effectManager) {
        this.effectManager = effectManager;
    }

    /**
     * 把特效配置成"标准火焰"。
     *
     * @param effect         目标特效
     * @param randomizeFrame 为 true 时随机起始帧，避免多个发射器完全同步
     */
    /* JADX INFO: renamed from: a */
    public static void setupFireEffect(Effect effect, boolean randomizeFrame) {
        effect.free();
        effect.stripIndex = 5;
        if (randomizeFrame) {
            effect.frameIndex = Utility.getRandomIntInRange(0, 1);
        } else {
            effect.frameIndex = 0;
        }
        effect.rotation = 0.0f;
        effect.isCentered = true;
        effect.velocityX = 0.1f;
        effect.velocityZ = 0.5f;
        effect.useGravity = true;
        effect.lifeTimer = 300.0f;
        effect.lifeMax = effect.lifeTimer;
        effect.fadeIn = true;
        effect.fadeOut = true;
        effect.fadeDuration = 40.0f;
        effect.shadow = false;
        effect.drawLayer = (short) 2;
        effect.scaleFrom = 0.4f;
        effect.scaleTo = 1.5f;
        effect.effectKind = Effect.KIND_FIRE;
    }

    /**
     * 把特效配置成"备用火焰"（更短命、上升更慢）。
     *
     * @param effect         目标特效
     * @param randomizeFrame 为 true 时在 0..3 之间随机起始帧
     */
    /* JADX INFO: renamed from: b */
    public static void setupAlternateFireEffect(Effect effect, boolean randomizeFrame) {
        effect.free();
        effect.stripIndex = 7;
        if (randomizeFrame) {
            effect.frameIndex = Utility.getRandomIntInRange(0, 3);
        } else {
            effect.frameIndex = 0;
        }
        effect.rotation = 0.0f;
        effect.isCentered = true;
        effect.velocityX = 0.0f;
        effect.velocityZ = 0.2f;
        effect.useGravity = true;
        effect.lifeTimer = 50.0f;
        effect.lifeMax = effect.lifeTimer;
        effect.fadeIn = true;
        effect.fadeOut = true;
        effect.fadeDuration = 10.0f;
        effect.shadow = false;
        effect.drawLayer = (short) 2;
        effect.effectKind = Effect.KIND_ALTERNATE_FIRE;
    }

    /**
     * 创建默认火焰发射器（约 280 帧，带焦黑色起始与横向抖动）。
     */
    /* JADX INFO: renamed from: a */
    public static EffectEmitter createDefaultFireEmitter(float posX, float posY) {
        EffectEmitter emitter = createEmitter(posX, posY, defaultFireEffect);
        emitter.duration = 280.0f;
        emitter.emitInterval = 10.0f;
        emitter.emitTimer = 10.0f;
        emitter.velocityRandomRangeX = 0.03f;
        emitter.velocityRandomRangeY = 0.03f;
        emitter.positionRandomRangeX = 6.0f;
        emitter.positionRandomRangeY = 6.0f;
        emitter.effectQuality = EffectQuality.verylow;
        emitter.rotationRandomRange = 180.0f;
        emitter.startColorOverride = -16777216;
        return emitter;
    }

    /**
     * 创建备用火焰发射器（约 330 帧，横向扩散更大）。
     */
    /* JADX INFO: renamed from: b */
    public static EffectEmitter createAlternateFireEmitter(float posX, float posY) {
        EffectEmitter emitter = createEmitter(posX, posY, alternateFireEffect);
        emitter.duration = 330.0f;
        emitter.emitInterval = 10.0f;
        emitter.emitTimer = 10.0f;
        emitter.velocityRandomRangeX = 0.1f;
        emitter.velocityRandomRangeY = 0.03f;
        emitter.positionRandomRangeX = 4.0f;
        emitter.positionRandomRangeY = 4.0f;
        emitter.effectQuality = EffectQuality.verylow;
        return emitter;
    }

    /**
     * 通用发射器工厂：定位并绑定模板；模板为 null 时退化为空特效并打日志。
     */
    /* JADX INFO: renamed from: a */
    public static EffectEmitter createEmitter(float posX, float posY, Effect effect) {
        EffectManager effectManager = GameEngine.getInstance().effectManager;
        EffectEmitter emitter = new EffectEmitter(effectManager);
        emitter.posX = posX;
        emitter.posY = posY;
        emitter.duration = 100.0f;
        emitter.emitInterval = 10.0f;
        emitter.effectTemplate = effect;
        if (effect == null) {
            emitter.effectTemplate = new Effect(effectManager);
            GameEngine.logColored("Error: Emitter create srcEffect==null");
        }
        return emitter;
    }

    /** 是否位于扩展可视区域内（用于跳过屏幕外发射）。 */
    /* JADX INFO: renamed from: c */
    public boolean isVisible() {
        return GameEngine.getInstance().extendedVisibleWorldRect.b(this.posX, this.posY);
    }

    /**
     * 每帧推进：延迟 → 发射计时 → 帧序列 → 生成特效（含随机扰动与颜色覆盖）→ 寿命。
     */
    @Override // com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: a */
    public void update(float delta) {
        // 阶段 1：启动延迟
        this.startDelay = Utility.moveTowardsZero(this.startDelay, delta);
        if (this.startDelay > 0.0f) {
            return;
        }

        // 阶段 2：发射计时（interval 到达且帧间隔满足时生成一次）
        if (this.isEmitting) {
            this.emitTimer += delta;
            if (this.emitTimer > this.emitInterval) {
                this.frameTimer += delta;
                if (this.frameTimer > this.frameInterval) {
                    this.frameTimer = 0.0f;
                    this.frameIndex += 1.0f;
                    if (this.frameIndex > this.maxFrames) {
                        this.emitTimer = 0.0f;
                        this.frameIndex = 0.0f;
                    }

                    // 阶段 3：可见性检查后生成新特效
                    if (this.emitWhenOffscreen || isVisible()) {
                        Effect spawnedEffect = this.effectManager.createEffectInternal(
                                this.posX, this.posY, 0.0f, EffectType.custom, false, this.effectQuality);
                        if (spawnedEffect != null) {
                            spawnedEffect.recycle(this.effectTemplate);

                            // 阶段 4：速度 / 旋转 / 位置随机扰动
                            spawnedEffect.velocityX += Utility.randomFloatInRange(
                                    -this.velocityRandomRangeX, this.velocityRandomRangeX);
                            spawnedEffect.velocityY += Utility.randomFloatInRange(
                                    -this.velocityRandomRangeY, this.velocityRandomRangeY);
                            spawnedEffect.velocityZ += Utility.randomFloatInRange(
                                    -this.velocityRandomRangeZ, this.velocityRandomRangeZ);
                            spawnedEffect.rotation = Utility.randomFloatInRange(
                                    -this.rotationRandomRange, this.rotationRandomRange);
                            spawnedEffect.posX = this.posX;
                            spawnedEffect.posY = this.posY;
                            spawnedEffect.posX += Utility.randomFloatInRange(
                                    -this.positionRandomRangeX, this.positionRandomRangeX);
                            spawnedEffect.posY += Utility.randomFloatInRange(
                                    -this.positionRandomRangeY, this.positionRandomRangeY);

                            // 阶段 5：颜色覆盖
                            if (this.startColorOverride != 0) {
                                spawnedEffect.startColor = this.startColorOverride;
                            }
                            if (this.endColorTransitionTime >= 0) {
                                spawnedEffect.endColor = this.endColorOverride;
                                spawnedEffect.endColorTransitionTime = this.endColorTransitionTime;
                            }
                        }
                    }
                }
            }
        }

        // 阶段 6：寿命耗尽后移除
        this.duration -= delta;
        if (this.duration < 0.0f) {
            remove();
        }
    }

    // ------------------------------------------------------------------
    // 以下为 GameObject 空实现的绘制/更新钩子：发射器本身不可见
    // ------------------------------------------------------------------

    @Override // com.corrodinggames.rts.gameFramework.GameObject
    public boolean a(GameEngine gameEngine) {
        return false;
    }

    @Override // com.corrodinggames.rts.gameFramework.GameObject
    public boolean c(float delta) {
        return false;
    }

    @Override // com.corrodinggames.rts.gameFramework.GameObject
    public void e(float delta) {
    }

    @Override // com.corrodinggames.rts.gameFramework.GameObject
    public void a(float delta, boolean flag) {
    }

    @Override // com.corrodinggames.rts.gameFramework.GameObject
    public void d(float delta) {
    }

    @Override // com.corrodinggames.rts.gameFramework.GameObject
    public boolean f(float delta) {
        return false;
    }
}
