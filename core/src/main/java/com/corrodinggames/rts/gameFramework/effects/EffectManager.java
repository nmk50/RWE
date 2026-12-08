package com.corrodinggames.rts.gameFramework.effects;

import com.corrodinggames.rts.R;
import com.corrodinggames.rts.game.map.MapTile;
import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.GameObject;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.graphics.ShaderProgram;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import io.github.rwx.geometry.Rect;
import io.github.rwx.geometry.RectF;
import io.github.rwx.render.canvas.ArgbColor;
import io.github.rwx.render.canvas.DisplacementEffect;
import io.github.rwx.render.canvas.MultiplyAddColorFilter;
import io.github.rwx.render.canvas.Paint;

/**
 * 特效管理器：持有全部特效实例（定长对象池）、图集模板与共享画笔，
 * 并按照画质/FPS 预算决定是否放行新特效。
 * <p>
 * 帧循环顺序固定为三步：
 * <ol>
 *   <li>{@link #update(float)} —— 推进非 UI 特效的逻辑（{@link Effect#draw(float)}）；</li>
 *   <li>{@link #getEffectCount(float)} —— 推进 UI 特效并绘制阴影通道，返回阴影数；</li>
 *   <li>{@link #drawEffect(float, int)} —— 按绘制层（1..4）批量提交。</li>
 * </ol>
 * 每帧的"仅屏幕内""强制高画质"等一次性开关由工厂方法设置，生成一次后自动复位。
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.d.c */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/d/c.class */
public final class EffectManager {

    // ------------------------------------------------------------------
    // 一、对象池
    // ------------------------------------------------------------------

    /** 全部特效实例；长度在 {@link #loadContent()} 中按平台确定。 */
    /* JADX INFO: renamed from: f */
    public static Effect[] effects = new Effect[0];

    /**
     * 池尾游标：只有 [0, nextFreeEffect) 区间可能处于激活态。
     * 严格计数模式下每帧会把尾部已回收的槽位裁掉。
     */
    /* JADX INFO: renamed from: g */
    public static int nextFreeEffect = 0;

    /** 当前激活特效数。 */
    /* JADX INFO: renamed from: a */
    public int activeEffectsCount = 0;

    /** 为 true 时 {@link #update(float)} 会尝试收缩 {@link #nextFreeEffect}。 */
    /* JADX INFO: renamed from: h */
    public static boolean useStrictCounting;

    /** 各绘制层是否还有激活特效（索引即 drawLayer）。 */
    /* JADX INFO: renamed from: y */
    private boolean[] activeEffectLayerFlags = new boolean[5];

    // ------------------------------------------------------------------
    // 二、容量上限
    // ------------------------------------------------------------------

    /** FPS 过低时额外扣除的粒子额度（低帧率时用正值，实际是"上限 - 额度"）。 */
    /* JADX INFO: renamed from: i */
    public int maxParticlesVeryLow;

    /* JADX INFO: renamed from: j */
    public int maxParticlesLow;

    /** 各画质档位下允许的同时激活特效数。 */
    /* JADX INFO: renamed from: b */
    public int maxEffectsVeryLow = 80;
    /* JADX INFO: renamed from: c */
    public int maxEffectsLow = 100;
    /* JADX INFO: renamed from: d */
    public int maxEffectsHigh = 110;
    /* JADX INFO: renamed from: e */
    public int maxEffectsVeryHigh = 120;

    // ------------------------------------------------------------------
    // 三、资源与图集
    // ------------------------------------------------------------------

    /** 水面折射用的位移特效与着色器（drawLayer == 3 时按需创建）。 */
    public static DisplacementEffect displacementEffect;

    /* JADX INFO: renamed from: k */
    public static ShaderProgram shader;

    /** 当前画面纹理（供位移特效采样）。 */
    /* JADX INFO: renamed from: l */
    public Texture texture;

    /** 冲击波专用纹理。 */
    /* JADX INFO: renamed from: m */
    public Texture shockwaveTexture;

    /** 全部特效图集模板，下标即特效的 {@code stripIndex}。 */
    /* JADX INFO: renamed from: s */
    public static SpriteSheet[] effectTemplates;

    // ------------------------------------------------------------------
    // 四、共享临时对象（避免每帧分配）
    // ------------------------------------------------------------------

    /* JADX INFO: renamed from: n */
    public static final RectF rectF = new RectF();

    /* JADX INFO: renamed from: o */
    public static final Rect rect = new Rect();

    /* JADX INFO: renamed from: p */
    public static final Rect unusedRect = new Rect();

    /* JADX INFO: renamed from: q */
    public static final Paint paint = new Paint();

    /* JADX INFO: renamed from: r */
    public static final Paint unusedPaint = new Paint();

    /** 激光线段专用画笔（红色 2px 圆头）。 */
    /* JADX INFO: renamed from: w */
    public final Paint linePaint = new Paint();

    // ------------------------------------------------------------------
    // 五、一次性开关（工厂方法设置，生成后自动复位）
    // ------------------------------------------------------------------

    /** 覆盖下一次生成的品质档位。 */
    /* JADX INFO: renamed from: t */
    EffectQuality overrideEffectQuality = null;

    /** 下一次生成只允许出现在屏幕内。 */
    /* JADX INFO: renamed from: u */
    boolean onlyOnScreen = false;

    /** 下一次生成强制使用高画质（不因屏幕外而降级）。 */
    /* JADX INFO: renamed from: v */
    boolean forceHighQuality = false;

    /** 熔岩冒泡特效的计时器。 */
    /* JADX INFO: renamed from: x */
    float lastUpdate = 0.0f;

    // ------------------------------------------------------------------
    // 六、对象池分配
    // ------------------------------------------------------------------

    /**
     * 按品质档位取一个可用特效槽位。
     * <p>
     * 低帧率时会临时下调各档位上限：{@code fps < 13} 扣 {@code maxParticlesLow}，
     * {@code fps < 28} 扣 {@code maxParticlesVeryLow}，以保护帧率。
     *
     * @return 已标记为激活的槽位；达到上限或无空闲槽位时返回 null
     */
    /* JADX INFO: renamed from: a */
    public Effect getNewEffect(EffectQuality effectQuality) {
        int particleBudgetPenalty = 0;
        int fps = GameEngine.getInstance().getFps();
        if (fps < 13) {
            particleBudgetPenalty = -this.maxParticlesLow;
        } else if (fps < 28) {
            particleBudgetPenalty = -this.maxParticlesVeryLow;
        }

        int activeCount = this.activeEffectsCount;
        if (effectQuality == EffectQuality.verylow && activeCount > this.maxEffectsVeryLow + particleBudgetPenalty) {
            return null;
        }
        if (effectQuality == EffectQuality.low && activeCount > this.maxEffectsLow + particleBudgetPenalty) {
            return null;
        }
        if (effectQuality == EffectQuality.high && activeCount > this.maxEffectsHigh + particleBudgetPenalty) {
            return null;
        }
        if (effectQuality == EffectQuality.veryhigh && activeCount > this.maxEffectsVeryHigh + particleBudgetPenalty) {
            return null;
        }

        // 先找空闲槽位；关键级特效在池满时允许抢占低优先级槽位
        Effect freeEffect = findFreeEffect(true, null);
        if (freeEffect == null && (effectQuality == EffectQuality.critical || effectQuality == EffectQuality.veryhigh)) {
            freeEffect = findFreeEffect(false, EffectQuality.high);
        }
        if (freeEffect != null) {
            if (!freeEffect.isActive) {
                freeEffect.isActive = true;
                this.activeEffectsCount++;
            }
            return freeEffect;
        }
        return null;
    }

    /**
     * 在池中查找可用特效。
     *
     * @param requireInactive true 时只接受未激活槽位；false 时允许抢占
     * @param maxPriority     非 null 时，只接受优先级低于该值的槽位（抢占模式）
     */
    /* JADX INFO: renamed from: a */
    private Effect findFreeEffect(boolean requireInactive, EffectQuality maxPriority) {
        Effect[] pool = effects;
        int poolSize = pool.length;

        if (requireInactive && maxPriority == null) {
            // 顺序扫描；命中池尾游标时顺便前移，保持游标贴近真实使用量
            for (int index = 0; index < poolSize; index++) {
                Effect candidate = pool[index];
                if (!candidate.isActive) {
                    if (nextFreeEffect == index) {
                        nextFreeEffect++;
                    }
                    return candidate;
                }
            }
            return null;
        }

        for (Effect candidate : pool) {
            if ((!requireInactive || !candidate.isActive)
                    && (maxPriority == null || candidate.priority.isLowerThan(maxPriority))) {
                return candidate;
            }
        }
        return null;
    }

    // ------------------------------------------------------------------
    // 七、爆炸类
    // ------------------------------------------------------------------

    /** 在指定点生成一串（7 个）小爆炸，无延迟。 */
    /* JADX INFO: renamed from: a */
    public void createExplosion(float posX, float posY, float posZ) {
        createExplosionWithVelocity(posX, posY, posZ, 0.0f, 20.0f);
    }

    /**
     * 生成 7 个带随机偏移与随机启动延迟的小爆炸，形成连续爆裂感。
     *
     * @param minDelay 延迟下界（秒）
     * @param delayRange 延迟随机范围
     */
    /* JADX INFO: renamed from: a */
    public void createExplosionWithVelocity(float posX, float posY, float posZ, float minDelay, float delayRange) {
        for (int i = 0; i < 7; i++) {
            Effect explosion = createSmallExplosion(
                    posX + Utility.randomFloatInRange(-20.0f, 20.0f),
                    posY + Utility.randomFloatInRange(-20.0f, 20.0f),
                    posZ);
            if (explosion != null) {
                explosion.delayedStartTimer = minDelay + Utility.randomFloatInRange(0.0f, delayRange);
                explosion.animateFrameSpeed = Utility.randomFloatInRange(0.3f, 0.6f);
            }
        }
    }

    /** 区间随机浮点数（转发到工具类，供外部统一调用）。 */
    /* JADX INFO: renamed from: a */
    public float random(float min, float max) {
        return Utility.randomFloatInRange(min, max);
    }

    /** 小爆炸（图集 1，13 帧，随机旋转与缩放）。 */
    /* JADX INFO: renamed from: b */
    public Effect createSmallExplosion(float posX, float posY, float posZ) {
        setOnlyOnScreen();
        Effect explosion = createEffectInternal(posX, posY, posZ, EffectType.custom, false, EffectQuality.high);
        if (explosion != null) {
            explosion.stripIndex = 1;
            explosion.animateFrames = true;
            explosion.currentFrame = 0.0f;
            explosion.animateFrameSpeed = 0.5f;
            explosion.animateFrameEnd = 12;
            explosion.frameIndex = 0;
            explosion.lifeTimer = 35.0f;
            // lifeMax 比 lifeTimer 短 10，使特效跳过开头的空帧
            explosion.lifeMax = explosion.lifeTimer - 10.0f;
            explosion.fadeIn = true;
            explosion.alpha = 0.7f;
            explosion.rotation = random(-180.0f, 180.0f);
            float uniformScale = random(0.8f, 1.0f);
            explosion.scaleFrom = uniformScale;
            explosion.scaleTo = uniformScale;
        }
        return explosion;
    }

    /** 大爆炸（图集 13，5 帧，固定缩放）。 */
    /* JADX INFO: renamed from: c */
    public Effect createLargeExplosion(float posX, float posY, float posZ) {
        setOnlyOnScreen();
        Effect explosion = createEffectInternal(posX, posY, posZ, EffectType.custom, false, EffectQuality.high);
        if (explosion != null) {
            explosion.stripIndex = 13;
            explosion.animateFrames = true;
            explosion.currentFrame = 3.0f;
            explosion.animateFrameSpeed = 0.5f;
            explosion.animateFrameEnd = 7;
            explosion.frameIndex = 0;
            explosion.lifeTimer = 35.0f;
            explosion.lifeMax = explosion.lifeTimer - 10.0f;
            explosion.fadeIn = true;
            explosion.alpha = 1.0f;
            explosion.scaleFrom = 0.5f;
            explosion.scaleTo = 0.5f;
        }
        return explosion;
    }

    /** 定向爆炸：中心血雾 + 一圈（每 45 度）反向喷射的烟雾。 */
    /* JADX INFO: renamed from: a */
    public void createDirectedExplosion(float posX, float posY, float posZ, int color, float unusedFlag, float unusedValue, float direction) {
        createRedLaserEffect(posX, posY, 0.0f, 0, 0.0f, 0.0f);
        for (int angleOffset = -180; angleOffset < 180; angleOffset += 45) {
            float sprayAngle = direction + angleOffset;
            Effect smoke = createSmokeEffect(
                    posX + (Utility.fastCos(sprayAngle) * (-5.0f)),
                    posY + (Utility.fastSin(sprayAngle) * (-5.0f)),
                    0.0f,
                    sprayAngle);
            if (smoke != null) {
                smoke.drawLayer = (short) 2;
                smoke.fadeOut = true;
                smoke.fadeDuration = 7.0f;
            }
        }
    }

    /** 冲击波/碎石小爆炸（图集 11）。 */
    /* JADX INFO: renamed from: c */
    public Effect createSmallExplosion(float posX, float posY, float posZ, int color) {
        Effect explosion = createSmallExplosionInternal(posX, posY, posZ, color);
        if (explosion != null) {
            explosion.stripIndex = 11;
        }
        return explosion;
    }

    /** 小爆炸内核（图集 6，带可选颜色滤镜）。 */
    /* JADX INFO: renamed from: d */
    public Effect createSmallExplosionInternal(float posX, float posY, float posZ, int color) {
        setOnlyOnScreen();
        Effect explosion = createEffectInternal(posX, posY, posZ, EffectType.custom, false, EffectQuality.high);
        if (explosion != null) {
            explosion.stripIndex = 6;
            explosion.lifeTimer = 30.0f;
            explosion.lifeMax = explosion.lifeTimer;
            explosion.fadeIn = true;
            explosion.scaleFrom = 0.2f;
            explosion.scaleTo = 1.3f;
            explosion.drawLayer = (short) 1;
            if (color != 0) {
                explosion.lightingColorFilter = new MultiplyAddColorFilter(color, 0);
            }
        }
        return explosion;
    }

    // ------------------------------------------------------------------
    // 八、激光与烟雾
    // ------------------------------------------------------------------

    /**
     * 生成一条激光特效；起点与终点都在迷雾外时直接放弃。
     */
    /* JADX INFO: renamed from: a */
    public Effect createLaserEffect(float startX, float startY, float startZ, float endX, float endY, float endZ) {
        GameEngine gameEngine = GameEngine.getInstance();
        if (!gameEngine.tileMap.isWorldPointVisibleForTeam(startX, startY, gameEngine.playerTeam)
                && !gameEngine.tileMap.isWorldPointVisibleForTeam(endX, endY, gameEngine.playerTeam)) {
            return null;
        }
        Effect laser = createEffectInternal(startX, startY, startZ, EffectType.custom, true, EffectQuality.high);
        if (laser != null) {
            laser.isCentered = false;
            laser.lifeTimer = 5.0f;
            laser.lifeMax = laser.lifeTimer;
            laser.fadeIn = true;
            laser.alpha = 1.0f;
            laser.isLaser = true;
            laser.laserTargetX = endX;
            laser.laserTargetY = endY;
            laser.laserTargetZ = endZ;
        }
        return laser;
    }

    /** 红色激光/血雾拖尾（图集 6，可被颜色覆盖）。 */
    /* JADX INFO: renamed from: a */
    public Effect createRedLaserEffect(float posX, float posY, float posZ, int color, float velocityX, float velocityY) {
        Effect laser = createEffectInternal(posX, posY, posZ, EffectType.custom, false, EffectQuality.high);
        if (laser != null) {
            laser.effectKind = Effect.KIND_SMOKE;
            laser.stripIndex = 6;
            laser.lifeTimer = 120.0f;
            laser.lifeMax = laser.lifeTimer;
            laser.fadeIn = true;
            laser.scaleFrom = 0.2f;
            laser.scaleTo = 0.9f;
            laser.drawLayer = (short) 1;
            laser.alpha = 0.5f;
            laser.velocityX = velocityX;
            laser.velocityY = velocityY;
            if (color != 0) {
                // 历史实现：有颜色时统一替换成暗红
                color = ArgbColor.a(255, 0, 0, 200);
            }
            if (color != 0) {
                laser.lightingColorFilter = new MultiplyAddColorFilter(color, 0);
            }
        }
        return laser;
    }

    /** 烟雾（图集 0，第 13 帧，沿指定方向缓慢飘散）。 */
    /* JADX INFO: renamed from: b */
    public Effect createSmokeEffect(float posX, float posY, float posZ, float direction) {
        setOnlyOnScreen();
        Effect smoke = createEffectInternal(posX, posY, posZ, EffectType.custom, false, EffectQuality.low);
        if (smoke != null) {
            smoke.effectKind = Effect.KIND_SMOKE;
            smoke.stripIndex = 0;
            smoke.frameIndex = 13;
            smoke.drawLayer = (short) 1;
            smoke.fadeIn = true;
            smoke.alpha = 0.8f;
            smoke.lifeMax = 80.0f;
            smoke.lifeTimer = smoke.lifeMax;
            smoke.rotation = Utility.randomFloatInRange(-180.0f, 180.0f);
            smoke.scaleFrom = Utility.randomFloatInRange(0.6f, 0.8f);
            smoke.scaleTo = 1.5f;
            smoke.velocityX = (Utility.fastCos(direction) * 0.13f * Utility.randomFloatInRange(1.0f, 1.5f))
                    + Utility.randomFloatInRange(-0.01f, 0.01f);
            smoke.velocityY = (Utility.fastSin(direction) * 0.13f * Utility.randomFloatInRange(1.0f, 1.5f))
                    + Utility.randomFloatInRange(-0.01f, 0.01f);
        }
        return smoke;
    }

    // ------------------------------------------------------------------
    // 九、火焰、枪口焰与光照
    // ------------------------------------------------------------------

    /** 火焰（默认变体，无颜色覆盖）。 */
    /* JADX INFO: renamed from: a */
    public Effect createFlameEffect(float posX, float posY, float posZ, float rotation) {
        return createFlameEffect(posX, posY, posZ, rotation, 0);
    }

    /** 火焰（可指定颜色滤镜）。 */
    /* JADX INFO: renamed from: a */
    public Effect createFlameEffect(float posX, float posY, float posZ, float rotation, int color) {
        return createFlameEffectInternal(posX, posY, posZ, rotation, color, 0);
    }

    /** 火焰（第二变体，起始帧与帧数不同）。 */
    /* JADX INFO: renamed from: b */
    public Effect createFlameEffect2(float posX, float posY, float posZ, float rotation, int color) {
        return createFlameEffectInternal(posX, posY, posZ, rotation, color, 1);
    }

    /**
     * 火焰内核（图集 3）。
     *
     * @param variant 0 = 4 帧长焰；1 = 4 帧短焰（起始偏后）
     * @param color   非 0 时作为乘法色滤镜
     */
    /* JADX INFO: renamed from: a */
    public Effect createFlameEffectInternal(float posX, float posY, float posZ, float rotation, int color, int variant) {
        setOnlyOnScreen();
        Effect flame = createEffectInternal(posX, posY, posZ, EffectType.custom, false, EffectQuality.high);
        if (flame != null) {
            flame.effectKind = Effect.KIND_FLAME;
            flame.animateFrames = true;
            if (variant == 1) {
                flame.stripIndex = 3;
                flame.currentFrame = 1.0f;
                flame.animateFrameSpeed = 0.4f;
                flame.animateFrameEnd = 4;
            } else {
                flame.stripIndex = 3;
                flame.currentFrame = 0.0f;
                flame.animateFrameSpeed = 0.5f;
                flame.animateFrameEnd = 3;
            }
            flame.rotation = rotation;
            flame.frameIndex = 0;
            flame.lifeTimer = 20.0f;
            flame.lifeMax = flame.lifeTimer;
            flame.fadeIn = false;
            if (color != 0) {
                flame.lightingColorFilter = new MultiplyAddColorFilter(color, 0);
            }
        }
        return flame;
    }

    /** 枪口焰（图集 4，随机帧，沿朝向飞出并放大）。 */
    /* JADX INFO: renamed from: c */
    public Effect createMuzzleFlash(float posX, float posY, float posZ, float rotation, int color) {
        Effect flash = createEffectInternal(posX, posY, posZ, EffectType.custom, false, EffectQuality.verylow);
        if (flash != null) {
            flash.stripIndex = 4;
            flash.effectKind = Effect.KIND_MUZZLE_FLASH;
            flash.frameIndex = Utility.getRandomIntInRange(0, 2);
            flash.rotation = rotation;
            flash.isCentered = true;
            flash.velocityX = Utility.fastCos(rotation) * 0.15f;
            flash.velocityY = Utility.fastSin(rotation) * 0.15f;
            flash.lifeTimer = 30.0f;
            flash.lifeMax = flash.lifeTimer;
            flash.fadeIn = true;
            flash.drawLayer = (short) 1;
            flash.scaleFrom = 0.8f;
            flash.scaleTo = 2.3f;
            if (color != 0) {
                flash.lightingColorFilter = new MultiplyAddColorFilter(color, 0);
            }
        }
        return flash;
    }

    /**
     * 把已生成的特效挂到游戏对象上：转换成相对坐标（后续由 {@link Effect#update} 叠加父对象位置）。
     */
    /* JADX INFO: renamed from: a */
    public static void attachEffectToGameObject(Effect effect, GameObject gameObject) {
        if (effect == null) {
            return;
        }
        effect.parentObject = gameObject;
        effect.posX -= gameObject.posX;
        effect.posY -= gameObject.posY;
        effect.posZ -= gameObject.posZ;
    }

    /** 挂在对象上的光照（默认中等尺寸）。 */
    /* JADX INFO: renamed from: a */
    public Effect createLightEffect(GameObject gameObject, int color) {
        return createLightEffect(gameObject, color, 0.5f);
    }

    /** 挂在对象上的光照：坐标归零改为跟随父对象，长期存活。 */
    /* JADX INFO: renamed from: a */
    public Effect createLightEffect(GameObject gameObject, int color, float scale) {
        setForceHighQuality();
        Effect light = createLightEffectInternal(gameObject.posX, gameObject.posY, gameObject.posZ, color);
        if (light != null) {
            light.posX = 0.0f;
            light.posY = 0.0f;
            light.posZ = 0.0f;
            light.lifeTimer = 400.0f;
            light.lifeMax = light.lifeTimer;
            light.alpha = 0.3f;
            light.scaleFrom = scale;
            light.parentObject = gameObject;
        }
        return light;
    }

    /** 临时光照（不跟随对象）。 */
    /* JADX INFO: renamed from: a */
    public Effect createLightEffect(float posX, float posY, float posZ, int color) {
        if (this.overrideEffectQuality == null && !this.forceHighQuality) {
            setOnlyOnScreen();
        }
        return createLightEffectInternal(posX, posY, posZ, color);
    }

    /** 光照内核（图集 2，单帧光晕，可着色）。 */
    /* JADX INFO: renamed from: b */
    public Effect createLightEffectInternal(float posX, float posY, float posZ, int color) {
        Effect light = createEffectInternal(posX, posY, posZ, EffectType.custom, true, EffectQuality.low);
        if (light != null) {
            light.showInFog = false;
            light.effectKind = Effect.KIND_LIGHT;
            light.stripIndex = 2;
            light.lifeTimer = 10.0f;
            light.lifeMax = light.lifeTimer;
            light.fadeIn = true;
            light.alpha = 0.5f;
            light.drawLayer = (short) 2;
            light.isLight = true;
            if (color != 0) {
                light.startColor = color;
                light.lightingColorFilter = new MultiplyAddColorFilter(color, 0);
            }
        }
        return light;
    }

    // ------------------------------------------------------------------
    // 十、血液与冲击波
    // ------------------------------------------------------------------

    /** 血液（图集 14，随机帧，弹跳落地）。 */
    /* JADX INFO: renamed from: d */
    public Effect createBloodEffect(float posX, float posY, float posZ) {
        Effect blood = createBloodEffectInternal(posX, posY, posZ, 0.3f, 0.7f);
        if (blood != null) {
            blood.stripIndex = 14;
            blood.frameIndex = Utility.getRandomIntInRange(0, 5);
            blood.physicsGravity = 0.5f;
        }
        return blood;
    }

    /** 血液（第二版：水平与垂直速度均为满值）。 */
    /* JADX INFO: renamed from: e */
    public Effect createBloodEffect2(float posX, float posY, float posZ) {
        return createBloodEffectInternal(posX, posY, posZ, 1.0f, 1.0f);
    }

    /**
     * 血液内核：随机方向喷溅、带弹跳与阴影，落点略微抬高避免与地面重叠。
     *
     * @param horizontalSpeedScale 水平速度倍率
     * @param verticalSpeedScale   垂直速度倍率
     */
    /* JADX INFO: renamed from: b */
    public Effect createBloodEffectInternal(float posX, float posY, float posZ, float horizontalSpeedScale, float verticalSpeedScale) {
        setForceHighQuality();
        Effect blood = createEffectInternal(posX, posY, posZ, EffectType.custom, false, EffectQuality.high);
        if (blood != null) {
            blood.effectKind = Effect.KIND_BLOOD;
            blood.stripIndex = 12;
            blood.frameIndex = Utility.getRandomIntInRange(0, 7);
            blood.lifeTimer = Utility.randomFloatInRange(400.0f, 800.0f);
            blood.lifeMax = blood.lifeTimer - 150.0f;
            blood.fadeIn = true;
            float uniformScale = Utility.randomFloatInRange(0.6f, 1.0f);
            blood.scaleFrom = uniformScale;
            blood.scaleTo = uniformScale;
            blood.drawLayer = (short) 2;
            blood.useBounce = true;
            blood.shadow = true;

            float sprayAngle = Utility.randomFloatInRange(-180.0f, 180.0f);
            float horizontalSpeed = Utility.randomFloatInRange(0.4f, 1.2f) * horizontalSpeedScale;
            blood.velocityX = Utility.fastCos(sprayAngle) * horizontalSpeed;
            blood.velocityY = Utility.fastSin(sprayAngle) * horizontalSpeed;
            blood.velocityZ = Utility.randomFloatInRange(0.6f, 2.7f) * verticalSpeedScale;
            blood.rotation = Utility.randomFloatInRange(-180.0f, 180.0f);
            blood.posZ += 1.0f;
        }
        return blood;
    }

    /** 冲击波（图集 8，按随机档位选择帧数与是否来回播放）。 */
    /* JADX INFO: renamed from: f */
    public Effect createShockwaveEffect(float posX, float posY, float posZ) {
        Effect shockwave = createEffectInternal(posX, posY, posZ, EffectType.custom, false, EffectQuality.low);
        if (shockwave != null) {
            shockwave.stripIndex = 8;
            shockwave.lifeTimer = 480.0f;
            shockwave.lifeMax = shockwave.lifeTimer;
            shockwave.fadeIn = false;
            shockwave.drawLayer = (short) 1;
            shockwave.animateFrames = true;
            shockwave.currentFrame = 0.0f;
            shockwave.scaleFrom = 0.5f;
            // 历史实现连续赋值两次，后者生效
            shockwave.scaleFrom = 1.0f;

            int variant = Utility.getRandomIntInRange(0, 100);
            if (variant > 80) {
                shockwave.animateFrameSpeed = Utility.randomFloatInRange(0.1f, 0.15f);
                shockwave.animateFrameEnd = 15;
            } else if (variant > 60) {
                shockwave.animateFrameSpeed = Utility.randomFloatInRange(0.06f, 0.16f);
                shockwave.animateFramePingPong = true;
                shockwave.animateFrameEnd = 6;
                shockwave.fadeIn = true;
            } else {
                shockwave.animateFrameSpeed = Utility.randomFloatInRange(0.06f, 0.16f);
                shockwave.animateFramePingPong = true;
                shockwave.animateFrameEnd = 3;
                shockwave.fadeIn = true;
            }
        }
        return shockwave;
    }

    // ------------------------------------------------------------------
    // 十一、一次性开关的设置方法
    // ------------------------------------------------------------------

    /** 覆盖下一次生成的品质档位（生成一次后自动清除）。 */
    /* JADX INFO: renamed from: b */
    public void setOverrideEffectQuality(EffectQuality effectQuality) {
        this.overrideEffectQuality = effectQuality;
    }

    /** 下一次生成只允许出现在屏幕内。 */
    /* JADX INFO: renamed from: a */
    public void setOnlyOnScreen() {
        this.onlyOnScreen = true;
    }

    /** 下一次生成强制高画质。 */
    /* JADX INFO: renamed from: b */
    public void setForceHighQuality() {
        this.forceHighQuality = true;
    }

    // ------------------------------------------------------------------
    // 十二、生成入口
    // ------------------------------------------------------------------

    /** 生成 UI 层特效（不参与世界坐标变换与迷雾判定）。 */
    /* JADX INFO: renamed from: a */
    public Effect createEffect(float posX, float posY, float posZ, EffectType effectType, boolean ignoreFog, EffectQuality effectQuality) {
        Effect effect = createEffectInternal(posX, posY, posZ, effectType, ignoreFog, effectQuality);
        if (effect != null) {
            effect.isUiEffect = true;
        }
        return effect;
    }

    /**
     * 统一生成入口：处理一次性开关、可见性预检、品质自动升级，并写入 {@link EffectType} 预设。
     *
     * @param ignoreFog true 时跳过迷雾判定（UI、光照等）
     */
    /* JADX INFO: renamed from: b */
    public Effect createEffectInternal(float posX, float posY, float posZ, EffectType effectType, boolean ignoreFog, EffectQuality effectQuality) {
        GameEngine gameEngine = GameEngine.getInstance();

        // 阶段 1：消费一次性开关
        if (this.overrideEffectQuality != null) {
            effectQuality = this.overrideEffectQuality;
            this.overrideEffectQuality = null;
        }
        boolean forcedHighQuality = this.forceHighQuality;
        this.forceHighQuality = false;
        if (this.onlyOnScreen) {
            this.onlyOnScreen = false;
            if (!gameEngine.extendedVisibleWorldRect.b(posX, posY)) {
                return null;
            }
        }

        // 阶段 2：迷雾剔除（世界内且未要求忽略迷雾）
        if (!ignoreFog && gameEngine.tileMap != null
                && !gameEngine.tileMap.isWorldPointVisibleForTeam(posX, posY, gameEngine.playerTeam)) {
            return null;
        }

        // 阶段 3：可见区域内自动提升一档品质（更高的粒子预算是给屏幕内的）
        if (gameEngine.bufferedVisibleWorldRectF.b(posX, posY)) {
            if (effectQuality == EffectQuality.verylow) {
                effectQuality = EffectQuality.low;
            } else if (effectQuality == EffectQuality.low) {
                effectQuality = EffectQuality.high;
            } else if (effectQuality == EffectQuality.high) {
                effectQuality = EffectQuality.veryhigh;
            }
        }
        // 历史实现此处还有一个空的 else-if（forcedHighQuality / 扩展可视区域），无副作用

        // 阶段 4：取槽位并初始化基础字段
        Effect newEffect = getNewEffect(effectQuality);
        if (newEffect == null) {
            return null;
        }
        newEffect.free();
        newEffect.priority = effectQuality;
        newEffect.stripIndex = 0;
        newEffect.isCentered = true;
        newEffect.posX = posX;
        newEffect.posY = posY;
        newEffect.posZ = posZ;
        newEffect.alpha = 1.0f;

        // 阶段 5：按类型写入预设（图集帧、寿命、速度、透明度）
        if (effectType == EffectType.hitGround || effectType == EffectType.playerLand || effectType == EffectType.playerJump) {
            newEffect.frameIndex = 7;
            newEffect.lifeTimer = 12.0f;
            newEffect.fadeIn = true;
            newEffect.velocityY = -0.3f;
            newEffect.alpha = 0.7f;
            if (effectType == EffectType.playerJump) {
                newEffect.frameIndex = 3;
                newEffect.velocityY = -0.7f;
                newEffect.lifeTimer = 24.0f;
                newEffect.alpha = 0.7f;
            }
            if (effectType == EffectType.playerLand) {
                newEffect.frameIndex = 4;
                newEffect.lifeTimer = 15.0f;
                newEffect.alpha = 0.4f;
            }
        }
        if (effectType == EffectType.teleport) {
            newEffect.frameIndex = 1;
            newEffect.lifeTimer = 25.0f;
            newEffect.fadeIn = true;
        }
        if (effectType == EffectType.gemCollect) {
            newEffect.frameIndex = 5;
            newEffect.lifeTimer = 42.0f;
            newEffect.fadeIn = true;
            newEffect.velocityY = 0.1f;
            newEffect.alpha = 2.0f;
        }
        if (effectType == EffectType.keyDoorOpen) {
            newEffect.frameIndex = 6;
            newEffect.lifeTimer = 39.0f;
            newEffect.fadeIn = true;
            newEffect.velocityY = 0.1f;
            newEffect.alpha = 2.0f;
        }
        if (effectType == EffectType.blood) {
            newEffect.frameIndex = 14;
            newEffect.lifeTimer = 39.0f;
            newEffect.fadeIn = true;
            newEffect.velocityY = 0.1f;
            newEffect.alpha = 0.7f;
        }
        newEffect.lifeMax = newEffect.lifeTimer;
        return newEffect;
    }

    // ------------------------------------------------------------------
    // 十三、资源加载
    // ------------------------------------------------------------------

    /** 加载全部特效图集并建立对象池（PC 与移动端容量不同）。 */
    /* JADX INFO: renamed from: a */
    public void loadContent() {
        GameEngine gameEngine = GameEngine.getInstance();

        // 激光画笔：半透明红、圆头、2px（PC/iOS 加粗到 3px）
        this.linePaint.a(130, 200, 0, 0);
        this.linePaint.a(true);
        this.linePaint.a(2.0f);
        this.linePaint.a(Paint.Cap.ROUND);
        if (GameEngine.isPCOrIOSVersion) {
            this.linePaint.a(3.0f);
        }

        // 图集模板：下标即 stripIndex，必须与工厂方法中的常量对应
        effectTemplates = new SpriteSheet[20];
        effectTemplates[0] = createSheet(gameEngine, "effects", R.drawable.effects, 25, 25, 1, 1, 26, 26, true);
        effectTemplates[1] = createSheet(gameEngine, "explode_big", R.drawable.explode_big, 39, 40, 1, 1, 40, 41, false);
        effectTemplates[2] = createSingleFrameSheet(gameEngine, "light_50", R.drawable.light_50);
        effectTemplates[3] = createSheet(gameEngine, "flame", R.drawable.flame, 20, 25, 0, 0, 20, 25, false);
        effectTemplates[4] = createSheet(gameEngine, "dust", R.drawable.dust, 20, 25, 0, 0, 20, 25, false);
        effectTemplates[5] = createSheet(gameEngine, "smoke_black", R.drawable.smoke_black, 50, 40, 0, 0, 50, 40, true);
        effectTemplates[6] = createSheet(gameEngine, "shockwave", R.drawable.shockwave, 50, 50, 0, 0, 50, 50, false);
        effectTemplates[7] = createSheet(gameEngine, "fire", R.drawable.fire, 20, 20, 0, 0, 20, 20, false);
        effectTemplates[8] = createSheet(gameEngine, "lava_bubble", R.drawable.lava_bubble, 20, 30, 0, 0, 22, 30, false);
        effectTemplates[9] = createSheet(gameEngine, "effects2", R.drawable.effects2, 28, 28, 0, 0, 29, 29, false);
        effectTemplates[10] = createSheet(gameEngine, "plasma_shot", R.drawable.plasma_shot, 20, 25, 0, 0, 20, 25, false);
        effectTemplates[11] = createSheet(gameEngine, "shockwave_large", R.drawable.shockwave_large, 104, 104, 0, 0, 104, 104, false);
        effectTemplates[12] = createSheet(gameEngine, "explode_bits", R.drawable.explode_bits, 20, 20, 0, 0, 20, 20, true);
        effectTemplates[13] = createSheet(gameEngine, "explode_big2", R.drawable.explode_big2, 39, 40, 1, 1, 40, 41, false);
        effectTemplates[14] = createSheet(gameEngine, "explode_bits_bug", R.drawable.explode_bits_bug, 20, 20, 0, 0, 20, 20, true);
        effectTemplates[15] = createSheet(gameEngine, "projectiles", R.drawable.projectiles, 20, 20, 0, 0, 20, 20, true);
        effectTemplates[16] = createSheet(gameEngine, "projectiles2", R.drawable.projectiles2, 20, 20, 0, 0, 20, 20, true);
        effectTemplates[17] = createSheet(gameEngine, "effects3", R.drawable.effects3, 30, 30, 0, 0, 31, 31, false);
        effectTemplates[18] = createSheet(gameEngine, "smoke_white", R.drawable.smoke_white, 50, 40, 0, 0, 50, 40, true);
        effectTemplates[19] = createSheet(gameEngine, "shockwave2", R.drawable.shockwave2, 56, 56, 0, 0, 56, 56, true);

        // 对象池容量：PC 500，移动端 350；各档上限按池大小回退
        int poolSize;
        if (GameEngine.isPC()) {
            poolSize = 500;
            this.maxParticlesVeryLow = 90;
            this.maxParticlesLow = 210;
        } else {
            poolSize = 350;
            this.maxParticlesVeryLow = 90;
            this.maxParticlesLow = 170;
        }
        effects = new Effect[poolSize];
        this.maxEffectsVeryLow = poolSize - 60;
        this.maxEffectsLow = poolSize - 30;
        this.maxEffectsHigh = poolSize - 20;
        this.maxEffectsVeryHigh = poolSize - 10;
        for (int index = 0; index < effects.length; index++) {
            effects[index] = new Effect(this);
        }
    }

    /**
     * 构造一个按网格切分的图集模板。
     *
     * @param outline 是否需要生成描边纹理（用于选中/高亮等）
     */
    private static SpriteSheet createSheet(GameEngine gameEngine, String name, int drawableId,
                                          int frameWidth, int frameHeight,
                                          int offsetX, int offsetY,
                                          int stepX, int stepY,
                                          boolean outline) {
        SpriteSheet sheet = new SpriteSheet();
        sheet.frameWidth = frameWidth;
        sheet.frameHeight = frameHeight;
        sheet.offsetX = offsetX;
        sheet.offsetY = offsetY;
        sheet.stepX = stepX;
        sheet.stepY = stepY;
        sheet.texture = gameEngine.renderGraphicsEngine.a(drawableId, true);
        sheet.name = name;
        if (outline) {
            sheet.createOutline();
        }
        return sheet;
    }

    /** 构造单帧图集模板（整张纹理就是一帧）。 */
    private static SpriteSheet createSingleFrameSheet(GameEngine gameEngine, String name, int drawableId) {
        SpriteSheet sheet = new SpriteSheet();
        sheet.singleFrame = true;
        sheet.texture = gameEngine.renderGraphicsEngine.a(drawableId, true);
        sheet.name = name;
        return sheet;
    }

    /** 按名称或数字字符串查找图集下标，找不到返回 -1。 */
    /* JADX INFO: renamed from: a */
    public int findEffectTemplateIndex(String name) {
        for (int index = 0; index < effectTemplates.length; index++) {
            if (effectTemplates[index] != null) {
                if (effectTemplates[index].name != null && effectTemplates[index].name.equalsIgnoreCase(name)) {
                    return index;
                }
                if ((VariableScope.nullOrMissingString + index).equals(name)) {
                    return index;
                }
            }
        }
        return -1;
    }

    // ------------------------------------------------------------------
    // 十四、每帧推进与绘制
    // ------------------------------------------------------------------

    /**
     * 推进所有非 UI 特效一次，并定期在熔岩地块上生成冒泡冲击波。
     */
    /* JADX INFO: renamed from: a */
    public void update(float delta) {
        GameEngine gameEngine = GameEngine.getInstance();
        Effect[] pool = effects;

        // 阶段 1：推进非 UI 特效
        for (int index = 0; index < nextFreeEffect; index++) {
            Effect effect = pool[index];
            if (effect.isActive && !effect.isUiEffect) {
                effect.draw(delta);
            }
        }

        // 阶段 2：严格计数模式下裁掉尾部空槽，缩短下一帧的扫描长度
        if (useStrictCounting) {
            while (nextFreeEffect > 0 && !pool[nextFreeEffect - 1].isActive) {
                nextFreeEffect--;
            }
        }

        // 阶段 3：每 10 秒随机挑一个可视地块，若是熔岩则生成冒泡特效
        this.lastUpdate += delta;
        if (this.lastUpdate > 10.0f) {
            this.lastUpdate = 0.0f;
            gameEngine.tileMap.setCursorTileIndexFromWorldPoint(
                    gameEngine.viewpointXInt + Utility.getRandomIntInRange(0, (int) gameEngine.visibleWorldWidth),
                    gameEngine.viewpointYInt + Utility.getRandomIntInRange(0, (int) gameEngine.visibleWorldHeight));
            int tileX = gameEngine.tileMap.cursorTileX;
            int tileY = gameEngine.tileMap.cursorTileY;
            MapTile tile = gameEngine.tileMap.getTileAt(tileX, tileY);
            if (tile != null && tile.isLava && !tile.isCliff) {
                gameEngine.tileMap.setCursorTileIndexFromTileIndex(tileX, tileY);
                createShockwaveEffect(gameEngine.tileMap.cursorTileX + 10, (gameEngine.tileMap.cursorTileY - 10) + 10, 0.0f);
            }
        }
    }

    /**
     * 绘制前的准备阶段：刷新各层激活标记、推进 UI 特效、绘制所有带阴影的特效。
     *
     * @return 成功提交的阴影数量
     */
    /* JADX INFO: renamed from: b */
    public int getEffectCount(float delta) {
        GameEngine gameEngine = GameEngine.getInstance();
        int shadowCount = 0;

        for (int layer = 0; layer < this.activeEffectLayerFlags.length; layer++) {
            this.activeEffectLayerFlags[layer] = false;
        }

        for (int index = 0; index < nextFreeEffect; index++) {
            Effect effect = effects[index];
            if (effect.isActive) {
                if (!this.activeEffectLayerFlags[effect.drawLayer]) {
                    this.activeEffectLayerFlags[effect.drawLayer] = true;
                }
                if (effect.isUiEffect) {
                    effect.draw(delta);
                }
                if (effect.shadow && effect.update(gameEngine, true)) {
                    shadowCount++;
                }
            }
        }
        return shadowCount;
    }

    /**
     * 绘制指定层上的全部特效。
     *
     * @param drawLayer 目标绘制层（1..4）
     * @return 成功提交的数量
     */
    /* JADX INFO: renamed from: a */
    public int drawEffect(float delta, int drawLayer) {
        if (!this.activeEffectLayerFlags[drawLayer]) {
            return 0;
        }
        GameEngine gameEngine = GameEngine.getInstance();
        int drawnCount = 0;
        Effect[] pool = effects;
        for (int index = 0; index < nextFreeEffect; index++) {
            Effect effect = pool[index];
            if (effect.isActive && effect.drawLayer == drawLayer && effect.update(gameEngine, false)) {
                drawnCount++;
            }
        }
        return drawnCount;
    }

    /**
     * 清空全部特效（切换画质/读档时使用）。
     *
     * @param keep true 表示保留现有特效，直接返回
     */
    /* JADX INFO: renamed from: a */
    public void setBitmapQuality(boolean keep) {
        if (keep) {
            return;
        }
        for (int index = 0; index < effects.length; index++) {
            Effect effect = effects[index];
            if (effect.isActive) {
                effect.isActive = false;
                this.activeEffectsCount--;
            }
        }
        if (this.activeEffectsCount != 0) {
            GameEngine.logErrorColored("EffectEngine::removeAll: effectListActiveSize == " + this.activeEffectsCount);
        }
        nextFreeEffect = 0;
    }
}
