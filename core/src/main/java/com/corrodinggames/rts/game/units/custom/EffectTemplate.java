package com.corrodinggames.rts.game.units.custom;

import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.Projectile;
import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.GameObject;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.effects.*;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import com.corrodinggames.rts.gameFramework.utility.GameViewUtils;
import com.corrodinggames.rts.gameFramework.utility.IniFile;
import io.github.rwx.render.canvas.ArgbColor;
import io.github.rwx.render.canvas.CanvasBlendMode;
import io.github.rwx.render.canvas.MultiplyAddColorFilter;

import java.util.ArrayList;

/**
 * 特效模板：自定义单位配置里描述"生成什么样的一次性特效"。
 * <p>
 * 与 {@link Effect} 的关系：模板是只读配置，{@link #spawnEffect(float, float, float, float, GameObject, int, short)}
 * 按它创建一个（或多个）{@link Effect} 实例，并把所有随机偏移、速度、帧、颜色一次性写进实例。
 * <p>
 * 两条生成路径：
 * <ul>
 *   <li><b>内置类型</b>（{@link BuiltInEffectType}）—— 直接调用 {@link EffectManager} 的工厂，
 *       用于 "small/medium/large/smoke/shockwave" 这类预设；</li>
 *   <li><b>自定义模板</b> —— 由 ini 的 image/stripIndex/offset/speed 等参数组合，自由度更高。</li>
 * </ul>
 * 模板之间可以链式触发：{@code alsoEmitEffects}（同帧追加）、
 * {@code alsoEmitEffectsOnDeath}（特效结束时追加）、{@code trailEffect}（拖尾）、
 * {@code ifSpawnFailsEmitEffects}（生成概率未命中时的替代）。递归深度上限 5 层。
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.ay */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/ay.class */
public class EffectTemplate {

    /** 默认模板（"什么都不配置"时使用）。 */
    public static final EffectTemplate defaultEffectTemplate = new EffectTemplate("default");

    /** 模板名。 */
    public String name;

    /** 内置类型；非 null 时忽略大部分自定义参数。 */
    private BuiltInEffectType builtInEffect;

    /** 自定义图集（配置了 image 时构建）。 */
    public SpriteSheet imageStrip;

    // ------------------------------------------------------------------
    // 一、生成条件
    // ------------------------------------------------------------------

    /** 允许在屏幕外生成。 */
    public boolean createWhenOffscreen;

    /** 允许在远视角（低细节模式）下生成。 */
    public boolean createWhenZoomedOut;

    /** 允许在水面/陆地上生成。 */
    public boolean createWhenOverLiquid;
    public boolean createWhenOverLand;

    /** 生成概率（0..1）。 */
    public float spawnChance;

    /** 概率未命中时的替代特效链。 */
    CustomUnitSpawnList ifSpawnFailsEmitEffects;

    /** 是否在迷雾中显示。 */
    public boolean showInFog;

    /** 生成失败/被剔除时是否强制高画质。 */
    public EffectQuality priority;

    // ------------------------------------------------------------------
    // 二、寿命与延迟
    // ------------------------------------------------------------------

    /** 寿命及其随机量。 */
    public float life;
    public float lifeRandom;

    /** 启动延迟及其随机量。 */
    public float delayedStartTimer;
    public float delayedStartTimerRandom;

    // ------------------------------------------------------------------
    // 三、位置与朝向
    // ------------------------------------------------------------------

    /** 相对父对象的方向坐标系偏移。 */
    public float xOffsetRelative;
    public float yOffsetRelative;
    public float hOffset;
    public float xOffsetRelativeRandom;
    public float yOffsetRelativeRandom;
    public float hOffsetRandom;

    /** 世界坐标系绝对偏移。 */
    public float xOffsetAbsolute;
    public float yOffsetAbsolute;
    public float xOffsetAbsoluteRandom;
    public float yOffsetAbsoluteRandom;

    /** 朝向控制：是否忽略传入方向、朝向偏移与随机量。 */
    public boolean alwayStartDirAtZero;
    public float pivotOffset;
    public float pivotOffsetRandom;
    public float dirOffset;
    public float dirOffsetRandom;

    // ------------------------------------------------------------------
    // 四、速度
    // ------------------------------------------------------------------

    /** 相对方向的速度（沿朝向的前向/侧向）。 */
    public float xSpeedRelative;
    public float ySpeedRelative;
    public float xSpeedRelativeRandom;
    public float ySpeedRelativeRandom;

    /** 世界坐标系绝对速度。 */
    public float xSpeedAbsolute;
    public float ySpeedAbsolute;
    public float xSpeedAbsoluteRandom;
    public float ySpeedAbsoluteRandom;

    /** 垂直速度、自转速度及其随机量。 */
    public float hSpeed;
    public float dirSpeed;
    public float hSpeedRandom;
    public float dirSpeedRandom;

    // ------------------------------------------------------------------
    // 五、外观
    // ------------------------------------------------------------------

    /** 缩放起止（统一 / 分轴）。 */
    public float scaleTo;
    public float scaleFrom;
    public float scaleXTo;
    public float scaleXFrom;
    public float scaleYTo;
    public float scaleYFrom;

    /** 整体透明度。 */
    public float alpha;

    /** 起始颜色；-1 表示不改色。 */
    public int color;

    /** 由 color 预构造的乘法滤镜（后端需要 tint 时使用）。 */
    public MultiplyAddColorFilter cachedMultiplyAddColorFilter;

    /** 队伍色混入比例（0..1）。 */
    public float teamColorRatio;

    /** 是否绘制阴影纹理。 */
    public boolean shadow;

    /** 混合模式（null = 普通 alpha）。 */
    public CanvasBlendMode blendMode;

    /** 纵向锚点（0=top，0.5=center，1=bottom）。 */
    public float imageAnchorY;

    /** 绘制层：1=地面贴花，2=普通，3=水面折射。 */
    public short drawLayer;

    /** 淡出时长（配合 fadeOut）与是否淡入。 */
    public float fadeInTime;
    public boolean fadeOut;

    // ------------------------------------------------------------------
    // 六、帧
    // ------------------------------------------------------------------

    /** 初始帧及其随机量。 */
    public int frameIndex;
    public int frameIndexRandom;

    /** 图集条带下标。 */
    public int stripIndex;

    /** 帧动画区间与随机起点、播放模式、速度。 */
    public int animateFrameStart;
    public int animateFrameEnd;
    public int animateFrameStartRandomAdd;
    public boolean animateFramePingPong;
    public boolean animateFrameLooping;
    public float animateFrameSpeed;
    public float animateFrameSpeedRandom;

    // ------------------------------------------------------------------
    // 七、挂接与物理
    // ------------------------------------------------------------------

    /** 是否跟随父对象移动（坐标转为相对量）。 */
    public boolean attachedToUnit;

    /** 父对象死亡后是否继续存活。 */
    public boolean liveAfterAttachedDies;

    /** 空气阻力 / 地面弹跳 / 弹跳重力。 */
    public boolean atmospheric;
    public boolean physics;
    public float physicsGravity;

    // ------------------------------------------------------------------
    // 八、链式特效与音效
    // ------------------------------------------------------------------

    /** 同帧追加发射 / 死亡时发射 / 拖尾。 */
    public CustomUnitSpawnList alsoEmitEffects;
    public CustomUnitSpawnList alsoEmitEffectsOnDeath;
    public CustomUnitSpawnList trailEffect;

    /** 拖尾发射间隔（帧）。 */
    public float trailEffectRate;

    /** 生成时附带播放的音效。 */
    public SoundList alsoPlaySound;

    /** 自定义渲染扩展（由模组提供）。 */
    public String renderExtensionId;
    public String renderExtensionVariant;

    /** 配置字段表（供编辑器/文档枚举，运行时未使用）。 */
    public static ArrayList fields;

    /** 以内置类型构造模板。 */
    public EffectTemplate(BuiltInEffectType builtInEffectType) {
        this.builtInEffect = null;
        this.spawnChance = 1.0f;
        this.life = 200.0f;
        this.priority = EffectQuality.high;
        this.scaleTo = 1.0f;
        this.scaleFrom = 1.0f;
        this.scaleXTo = 1.0f;
        this.scaleXFrom = 1.0f;
        this.scaleYTo = 1.0f;
        this.scaleYFrom = 1.0f;
        this.alpha = 1.0f;
        this.color = -1;
        this.teamColorRatio = 0.0f;
        this.imageAnchorY = 0.5f;
        this.drawLayer = (short) 2;
        this.physicsGravity = 1.0f;
        this.builtInEffect = builtInEffectType;
    }

    /** 以名字构造空模板（自定义配置用）。 */
    EffectTemplate(String name) {
        this.builtInEffect = null;
        this.spawnChance = 1.0f;
        this.life = 200.0f;
        this.priority = EffectQuality.high;
        this.scaleTo = 1.0f;
        this.scaleFrom = 1.0f;
        this.scaleXTo = 1.0f;
        this.scaleXFrom = 1.0f;
        this.scaleYTo = 1.0f;
        this.scaleYFrom = 1.0f;
        this.alpha = 1.0f;
        this.color = -1;
        this.teamColorRatio = 0.0f;
        this.imageAnchorY = 0.5f;
        this.drawLayer = (short) 2;
        this.physicsGravity = 1.0f;
        this.name = name;
    }

    /**
     * 按模板生成一个特效。
     *
     * @param worldX         世界坐标
     * @param worldY         世界坐标
     * @param worldZ         高度
     * @param direction      父对象朝向（度），同时作为相对偏移/相对速度的基准
     * @param parentObject   挂接对象（可为 null）
     * @param recursionDepth 当前链式发射深度（&gt;= 5 后停止递归）
     * @param parentDepth    父特效的递归深度
     * @return 新特效；被概率/可见性剔除时返回 null
     */
    public Effect spawnEffect(float worldX, float worldY, float worldZ, float direction, GameObject parentObject, int recursionDepth, short parentDepth) {
        GameEngine gameEngine = GameEngine.getInstance();

        // 阶段 1：生成概率（未命中时走替代链，深度上限同样是 5）
        if (this.spawnChance < 1.0f && Utility.randomFloatInRange(0.0f, 1.0f) > this.spawnChance) {
            if (recursionDepth < 5 && this.ifSpawnFailsEmitEffects != null) {
                this.ifSpawnFailsEmitEffects.spawn(worldX, worldY, worldZ, direction, parentObject, recursionDepth + 1, parentDepth);
            }
            return null;
        }

        // 阶段 2：内置类型走 EffectManager 预设工厂
        if (this.builtInEffect != null) {
            return spawnBuiltIn(gameEngine, worldX, worldY, worldZ, direction, parentObject);
        }

        // 阶段 3：可见性与地形前置条件
        if (!this.createWhenZoomedOut && !gameEngine.shouldDrawHighDetailEffects) {
            return null;
        }
        if (!this.createWhenOverLiquid && GameViewUtils.isOverLiquid(worldX, worldY)) {
            return null;
        }
        if (!this.createWhenOverLand && !GameViewUtils.isOverLiquid(worldX, worldY)) {
            return null;
        }
        if (this.createWhenOffscreen) {
            gameEngine.effectManager.setForceHighQuality();
        } else {
            gameEngine.effectManager.setOnlyOnScreen();
        }

        // 阶段 4：迷雾处理（挂接单位的特效总是先允许生成，之后再单独关掉 showInFog）
        boolean ignoreFog = this.showInFog;
        boolean attachedButHiddenInFog = false;
        if (!ignoreFog && this.attachedToUnit) {
            attachedButHiddenInFog = true;
            ignoreFog = true;
        }

        Effect effect = gameEngine.effectManager.createEffectInternal(
                worldX, worldY, worldZ, EffectType.custom, ignoreFog, this.priority);
        if (effect == null) {
            return null;
        }
        effect.template = this;
        effect.emitRecursionDepth = (short) (parentDepth + 1);
        if (attachedButHiddenInFog && !this.showInFog) {
            effect.showInFog = false;
        }

        // 阶段 5：寿命与帧
        effect.lifeTimer = this.life;
        effect.lifeTimer += randomSymmetric(this.lifeRandom);
        effect.lifeMax = effect.lifeTimer;
        effect.stripIndex = this.stripIndex;
        // 历史实现此处有一个空的 imageStrip 判空分支，无实际作用
        effect.frameIndex = this.frameIndex;
        if (this.frameIndexRandom != 0) {
            effect.frameIndex += Utility.getRandomIntInRange(-this.frameIndexRandom, this.frameIndexRandom);
            if (effect.frameIndex < 0) {
                effect.frameIndex = 0;
            }
        }

        // 阶段 6：朝向（pivot 先叠加到基准方向，再叠 dirOffset）
        float baseDirection = direction + this.pivotOffset + randomSymmetric(this.pivotOffsetRandom);
        if (this.alwayStartDirAtZero) {
            effect.rotation = 0.0f;
        } else {
            effect.rotation = baseDirection;
        }
        effect.rotation += this.dirOffset;
        effect.rotation += randomSymmetric(this.dirOffsetRandom);

        // 阶段 7：位置偏移（先绝对，再按朝向旋转的相对偏移）
        if (this.xOffsetAbsoluteRandom != 0.0f || this.yOffsetAbsoluteRandom != 0.0f
                || this.xOffsetAbsolute != 0.0f || this.yOffsetAbsolute != 0.0f) {
            float offsetX = this.xOffsetAbsolute + randomSymmetric(this.xOffsetAbsoluteRandom);
            float offsetY = this.yOffsetAbsolute + randomSymmetric(this.yOffsetAbsoluteRandom);
            effect.posX += offsetX;
            effect.posY += offsetY;
        }
        if (this.xOffsetRelativeRandom != 0.0f || this.yOffsetRelativeRandom != 0.0f
                || this.xOffsetRelative != 0.0f || this.yOffsetRelative != 0.0f) {
            float cos = Utility.fastCos(baseDirection);
            float sin = Utility.fastSin(baseDirection);
            float sideOffset = this.xOffsetRelative + randomSymmetric(this.xOffsetRelativeRandom);
            float forwardOffset = this.yOffsetRelative + randomSymmetric(this.yOffsetRelativeRandom);
            effect.posX += (cos * forwardOffset) - (sin * sideOffset);
            effect.posY += (sin * forwardOffset) + (cos * sideOffset);
        }
        effect.posZ += this.hOffset + randomRange(-this.hOffsetRandom, this.hOffsetRandom);

        // 阶段 8：缩放、透明度与混合模式
        effect.isCentered = true;
        effect.fadeIn = true;
        effect.drawLayer = this.drawLayer;
        effect.scaleFrom = this.scaleFrom;
        effect.scaleTo = this.scaleTo;
        effect.scaleXFrom = this.scaleXFrom;
        effect.scaleXTo = this.scaleXTo;
        effect.scaleYFrom = this.scaleYFrom;
        effect.scaleYTo = this.scaleYTo;
        effect.imageAnchorY = this.imageAnchorY;
        effect.alpha = this.alpha;
        effect.colorPaint.a(this.blendMode);
        effect.startColor = this.color;
        effect.lightingColorFilter = this.cachedMultiplyAddColorFilter;

        // 阶段 9：队伍色混入（取父对象所属队伍）
        if (this.teamColorRatio != 0.0f && parentObject != null) {
            PlayerTeam team = null;
            if (parentObject instanceof BaseUnit) {
                team = ((BaseUnit) parentObject).team;
            }
            if (parentObject instanceof Projectile) {
                BaseUnit sourceUnit = ((Projectile) parentObject).sourceUnit;
                if (sourceUnit != null) {
                    team = sourceUnit.team;
                }
            }
            if (team != null) {
                float inverseRatio = 1.0f - this.teamColorRatio;
                int alpha = ArgbColor.a(effect.startColor);
                int red = (int) (ArgbColor.b(effect.startColor) * inverseRatio);
                int green = (int) (ArgbColor.c(effect.startColor) * inverseRatio);
                int blue = (int) (ArgbColor.d(effect.startColor) * inverseRatio);
                int teamColor = team.getTeamColorArgb();
                effect.startColor = ArgbColor.a(
                        alpha,
                        Utility.distance((int) (red + (ArgbColor.b(teamColor) * this.teamColorRatio)), 0, 255),
                        Utility.distance((int) (green + (ArgbColor.c(teamColor) * this.teamColorRatio)), 0, 255),
                        Utility.distance((int) (blue + (ArgbColor.d(teamColor) * this.teamColorRatio)), 0, 255));
                if (gameEngine.renderGraphicsEngine.backendCapabilities().getRequiresImageTintColorFilter()) {
                    effect.lightingColorFilter = new MultiplyAddColorFilter(effect.startColor, 0);
                }
            }
        }

        // 阶段 10：淡出时长、阴影、延迟启动
        if (this.fadeInTime != 0.0f) {
            effect.fadeOut = true;
            effect.fadeDuration = this.fadeInTime;
        }
        effect.shadow = this.shadow;
        // 注意：这里用模板的 fadeOut 覆写前面的 fadeIn（历史行为）
        effect.fadeIn = this.fadeOut;
        effect.delayedStartTimer = this.delayedStartTimer;
        effect.delayedStartTimer += randomRange(-this.delayedStartTimerRandom, this.delayedStartTimerRandom);

        // 阶段 11：物理与速度（绝对速度 + 按朝向旋转的相对速度）
        effect.useGravity = this.atmospheric;
        effect.useBounce = this.physics;
        effect.physicsGravity = this.physicsGravity;
        effect.priority = this.priority;

        effect.velocityX = this.xSpeedAbsolute + randomSymmetric(this.xSpeedAbsoluteRandom);
        effect.velocityY = this.ySpeedAbsolute + randomSymmetric(this.ySpeedAbsoluteRandom);
        if (this.xSpeedRelative != 0.0f || this.ySpeedRelative != 0.0f
                || this.xSpeedRelativeRandom != 0.0f || this.ySpeedRelativeRandom != 0.0f) {
            float cos = Utility.fastCos(baseDirection);
            float sin = Utility.fastSin(baseDirection);
            float sideSpeed = this.xSpeedRelative + randomSymmetric(this.xSpeedRelativeRandom);
            float forwardSpeed = this.ySpeedRelative + randomSymmetric(this.ySpeedRelativeRandom);
            effect.velocityX += (cos * forwardSpeed) - (sin * sideSpeed);
            effect.velocityY += (sin * forwardSpeed) + (cos * sideSpeed);
        }
        effect.velocityZ = this.hSpeed + randomSymmetric(this.hSpeedRandom);
        effect.rotationSpeed = this.dirSpeed + randomSymmetric(this.dirSpeedRandom);

        // 阶段 12：帧动画
        if (this.animateFrameStart != this.animateFrameEnd) {
            effect.animateFrames = true;
        }
        effect.animateFrameStart = this.animateFrameStart;
        if (this.animateFrameStartRandomAdd != 0) {
            effect.animateFrameStart += Utility.getRandomIntInRange(0, this.animateFrameStartRandomAdd);
        }
        effect.animateFrameEnd = this.animateFrameEnd;
        effect.currentFrame = this.animateFrameStart;
        effect.animateFramePingPong = this.animateFramePingPong;
        effect.animateFrameLooping = this.animateFrameLooping;
        effect.animateFrameSpeed = this.animateFrameSpeed;
        effect.animateFrameSpeed += randomSymmetric(this.animateFrameSpeedRandom);

        // 阶段 13：挂接、音效与链式发射
        if (parentObject != null && this.attachedToUnit) {
            EffectManager.attachEffectToGameObject(effect, parentObject);
        }
        if (this.alsoPlaySound != null) {
            this.alsoPlaySound.play(worldX, worldY, 1.0f);
        }
        if (recursionDepth < 5 && this.alsoEmitEffects != null) {
            this.alsoEmitEffects.spawn(worldX, worldY, worldZ, baseDirection, parentObject, recursionDepth + 1, (short) 0);
        }
        return effect;
    }

    /**
     * 生成内置类型特效。
     *
     * @return 生成的特效；null 表示该类型不返回实例（例如 largeExplosion 直接生成一串爆炸、
     *         resourcePoolSmoke 只放发射器与地面斑）
     */
    private Effect spawnBuiltIn(GameEngine gameEngine, float worldX, float worldY, float worldZ, float direction, GameObject parentObject) {
        Effect effect;
        if (this.builtInEffect == BuiltInEffectType.small) {
            effect = gameEngine.effectManager.createFlameEffect(worldX, worldY, worldZ, direction);
        } else if (this.builtInEffect == BuiltInEffectType.medium) {
            effect = gameEngine.effectManager.createFlameEffect2(worldX, worldY, worldZ, direction, 0);
            if (effect != null) {
                effect.scaleFrom = 0.75f;
                effect.scaleTo = 0.75f;
            }
        } else if (this.builtInEffect == BuiltInEffectType.large) {
            effect = gameEngine.effectManager.createFlameEffect2(worldX, worldY, worldZ, direction, 0);
        } else if (this.builtInEffect == BuiltInEffectType.smoke) {
            effect = gameEngine.effectManager.createMuzzleFlash(worldX, worldY, worldZ, direction, 0);
        } else if (this.builtInEffect == BuiltInEffectType.shockwave) {
            effect = gameEngine.effectManager.createSmallExplosionInternal(worldX, worldY, worldZ, 0);
        } else if (this.builtInEffect == BuiltInEffectType.largeExplosion) {
            // 直接生成一串小爆炸，不返回单个实例
            gameEngine.effectManager.createExplosion(worldX, worldY, worldZ);
            effect = null;
        } else if (this.builtInEffect == BuiltInEffectType.smallExplosion) {
            effect = gameEngine.effectManager.createSmallExplosion(worldX, worldY, worldZ);
        } else if (this.builtInEffect == BuiltInEffectType.resourcePoolSmoke) {
            // 资源池冒烟：两个长寿命火堆发射器 + 一个贴地的暗红扩散斑
            EffectEmitter.createDefaultFireEmitter(worldX, worldY).startColorOverride = -6684775;
            EffectEmitter alternateEmitter = EffectEmitter.createAlternateFireEmitter(worldX, worldY);
            alternateEmitter.duration = 500.0f;
            alternateEmitter.startColorOverride = -6684775;

            gameEngine.effectManager.setOverrideEffectQuality(EffectQuality.critical);
            Effect poolPatch = gameEngine.effectManager.createSmallExplosion(worldX, worldY, worldZ, -1127220);
            if (poolPatch != null) {
                poolPatch.scaleFrom = 0.15f;
                poolPatch.scaleTo = 1.0f;
                poolPatch.drawLayer = (short) 2;
                poolPatch.lifeTimer = 35.0f;
                poolPatch.lifeMax = poolPatch.lifeTimer;
                poolPatch.delayedStartTimer = 0.0f;
                poolPatch.startColor = -13378253;
            }
            effect = null;
        } else if (this.builtInEffect == BuiltInEffectType.noneExplosion) {
            return null;
        } else {
            throw new RuntimeException("Unhandled built-in type:" + this.builtInEffect);
        }

        if (effect == null) {
            return null;
        }
        effect.drawLayer = (short) 2;
        if (parentObject != null) {
            EffectManager.attachEffectToGameObject(effect, parentObject);
        }
        return effect;
    }

    /** 对称随机量：半径 0 时返回 0（避免无谓的随机数调用）。 */
    public final float randomSymmetric(float radius) {
        if (radius == 0.0f) {
            return 0.0f;
        }
        return Utility.randomFloatInRange(-radius, radius);
    }

    /** 区间随机量：上下界相同时直接返回该值。 */
    public final float randomRange(float min, float max) {
        if (min == max) {
            return min;
        }
        return Utility.randomFloatInRange(min, max);
    }

    /**
     * 从 ini 段解析模板参数。
     * <p>
     * 参数分六组依次读取：生成条件 → 寿命/偏移/朝向 → 速度 → 缩放与颜色 →
     * 绘制属性（混合模式/锚点/层） → 帧与图集 → 链式特效。
     * 读取过程中会做若干交叉校验（液体/陆地不能同时禁用、teamColorRatio 范围、
     * animateFrameEnd 不得超过 total_frames、imageShadow 必需等）。
     */
    public void loadFromIni(CustomUnitConfig unitConfig, IniFile ini, String section) throws ConfigParseException {
        GameEngine gameEngine = GameEngine.getInstance();

        // ---- 生成条件 ----
        this.createWhenOffscreen = ini.getBoolean(section, "createWhenOffscreen", Boolean.FALSE).booleanValue();
        this.createWhenZoomedOut = ini.getBoolean(section, "createWhenZoomedOut", Boolean.TRUE).booleanValue();
        this.createWhenOverLiquid = ini.getBoolean(section, "createWhenOverLiquid", Boolean.TRUE).booleanValue();
        this.createWhenOverLand = ini.getBoolean(section, "createWhenOverLand", Boolean.TRUE).booleanValue();
        if (!this.createWhenOverLiquid && !this.createWhenOverLand) {
            throw new RuntimeException(section + " effect cannot have both createWhenOverLiquid and createWhenOverLand set to false, it would never be created");
        }
        this.spawnChance = ini.getFloat(section, "spawnChance", Float.valueOf(1.0f)).floatValue();

        // ---- 寿命与显示 ----
        this.life = ini.getFloat(section, "life", Float.valueOf(200.0f)).floatValue();
        this.lifeRandom = ini.getFloat(section, "lifeRandom", Float.valueOf(0.0f)).floatValue();
        this.showInFog = ini.getBoolean(section, "showInFog", Boolean.FALSE).booleanValue();

        // ---- 位置与朝向偏移 ----
        this.xOffsetRelative = ini.getFloat(section, "xOffsetRelative", Float.valueOf(0.0f)).floatValue();
        this.yOffsetRelative = ini.getFloat(section, "yOffsetRelative", Float.valueOf(0.0f)).floatValue();
        this.hOffset = ini.getFloat(section, "hOffset", Float.valueOf(0.0f)).floatValue();
        this.alwayStartDirAtZero = ini.getBooleanFromTwoKeys(section, "alwaysStartDirAtZero", "alwayStartDirAtZero", Boolean.FALSE).booleanValue();
        this.pivotOffset = ini.getFloat(section, "pivotOffset", Float.valueOf(0.0f)).floatValue();
        this.pivotOffsetRandom = ini.getFloat(section, "pivotOffsetRandom", Float.valueOf(0.0f)).floatValue();
        this.dirOffset = ini.getFloat(section, "dirOffset", Float.valueOf(0.0f)).floatValue();
        this.xOffsetRelativeRandom = ini.getFloat(section, "xOffsetRelativeRandom", Float.valueOf(0.0f)).floatValue();
        this.yOffsetRelativeRandom = ini.getFloat(section, "yOffsetRelativeRandom", Float.valueOf(0.0f)).floatValue();
        this.hOffsetRandom = ini.getFloat(section, "hOffsetRandom", Float.valueOf(0.0f)).floatValue();
        this.dirOffsetRandom = ini.getFloat(section, "dirOffsetRandom", Float.valueOf(0.0f)).floatValue();
        this.xOffsetAbsolute = ini.getFloat(section, "xOffsetAbsolute", Float.valueOf(0.0f)).floatValue();
        this.yOffsetAbsolute = ini.getFloat(section, "yOffsetAbsolute", Float.valueOf(0.0f)).floatValue();
        this.xOffsetAbsoluteRandom = ini.getFloat(section, "xOffsetAbsoluteRandom", Float.valueOf(0.0f)).floatValue();
        this.yOffsetAbsoluteRandom = ini.getFloat(section, "yOffsetAbsoluteRandom", Float.valueOf(0.0f)).floatValue();

        // ---- 速度 ----
        this.xSpeedRelative = ini.getFloat(section, "xSpeedRelative", Float.valueOf(0.0f)).floatValue();
        this.ySpeedRelative = ini.getFloat(section, "ySpeedRelative", Float.valueOf(0.0f)).floatValue();
        this.hSpeed = ini.getFloat(section, "hSpeed", Float.valueOf(0.0f)).floatValue();
        this.dirSpeed = ini.getFloat(section, "dirSpeed", Float.valueOf(0.0f)).floatValue();
        this.xSpeedRelativeRandom = ini.getFloat(section, "xSpeedRelativeRandom", Float.valueOf(0.0f)).floatValue();
        this.ySpeedRelativeRandom = ini.getFloat(section, "ySpeedRelativeRandom", Float.valueOf(0.0f)).floatValue();
        this.hSpeedRandom = ini.getFloat(section, "hSpeedRandom", Float.valueOf(0.0f)).floatValue();
        this.dirSpeedRandom = ini.getFloat(section, "dirSpeedRandom", Float.valueOf(0.0f)).floatValue();
        this.xSpeedAbsolute = ini.getFloat(section, "xSpeedAbsolute", Float.valueOf(0.0f)).floatValue();
        this.ySpeedAbsolute = ini.getFloat(section, "ySpeedAbsolute", Float.valueOf(0.0f)).floatValue();
        this.xSpeedAbsoluteRandom = ini.getFloat(section, "xSpeedAbsoluteRandom", Float.valueOf(0.0f)).floatValue();
        this.ySpeedAbsoluteRandom = ini.getFloat(section, "ySpeedAbsoluteRandom", Float.valueOf(0.0f)).floatValue();

        // ---- 缩放（分轴缺省时回落到统一缩放） ----
        this.scaleTo = ini.getFloat(section, "scaleTo", Float.valueOf(this.scaleTo)).floatValue();
        this.scaleFrom = ini.getFloat(section, "scaleFrom", Float.valueOf(this.scaleFrom)).floatValue();
        this.scaleXTo = ini.getFloat(section, "scaleXTo", Float.valueOf(this.scaleTo)).floatValue();
        this.scaleXFrom = ini.getFloat(section, "scaleXFrom", Float.valueOf(this.scaleFrom)).floatValue();
        this.scaleYTo = ini.getFloat(section, "scaleYTo", Float.valueOf(this.scaleTo)).floatValue();
        this.scaleYFrom = ini.getFloat(section, "scaleYFrom", Float.valueOf(this.scaleFrom)).floatValue();

        // ---- 透明度、颜色、队伍色 ----
        this.alpha = ini.getFloat(section, "alpha", Float.valueOf(this.alpha)).floatValue();
        this.color = ini.getColorAsInt(section, "color", Integer.valueOf(this.color)).intValue();
        if (gameEngine.renderGraphicsEngine.backendCapabilities().getRequiresImageTintColorFilter()
                && this.color != 0 && this.color != -1) {
            this.cachedMultiplyAddColorFilter = new MultiplyAddColorFilter(this.color, 0);
        }
        this.teamColorRatio = ini.getFloat(section, "teamColorRatio", Float.valueOf(this.teamColorRatio)).floatValue();
        if (this.teamColorRatio < 0.0f || this.teamColorRatio > 1.0f) {
            throw new RuntimeException(section + " teamColorRatio should be between 0-1 got:" + this.teamColorRatio);
        }
        this.shadow = ini.getBoolean(section, "shadow", Boolean.FALSE).booleanValue();

        // ---- 混合模式 ----
        String blendModeName = ini.getString(section, "blendMode", "alpha");
        if (blendModeName.equalsIgnoreCase("alpha")) {
            this.blendMode = null;
        } else if (blendModeName.equalsIgnoreCase("additive")) {
            this.blendMode = CanvasBlendMode.Add;
        } else {
            throw new ConfigParseException("Unknown blendMode: " + blendModeName);
        }

        // ---- 纵向锚点 ----
        String imageAnchorName = ini.getString(section, "imageAnchor", "center");
        if (imageAnchorName.equalsIgnoreCase("top")) {
            this.imageAnchorY = 0.0f;
        } else if (imageAnchorName.equalsIgnoreCase("center")) {
            this.imageAnchorY = 0.5f;
        } else if (imageAnchorName.equalsIgnoreCase("bottom")) {
            this.imageAnchorY = 1.0f;
        } else {
            throw new ConfigParseException("Unknown imageAnchor: " + imageAnchorName);
        }

        // ---- 绘制层（drawType 可覆盖 drawUnderUnits） ----
        this.drawLayer = (short) 2;
        if (ini.getBoolean(section, "drawUnderUnits", Boolean.FALSE).booleanValue()) {
            this.drawLayer = (short) 1;
        }
        String drawType = ini.getString(section, "drawType", null);
        if (drawType != null && !drawType.equals("normal")) {
            if (drawType.equals("displacement")) {
                this.drawLayer = (short) 3;
            } else {
                throw new ConfigParseException("Unknown drawType: " + drawType);
            }
        }

        // ---- 淡出与延迟 ----
        this.fadeInTime = ini.getFloat(section, "fadeInTime", Float.valueOf(0.0f)).floatValue();
        this.fadeOut = ini.getBoolean(section, "fadeOut", Boolean.TRUE).booleanValue();
        this.delayedStartTimer = ini.getTime(section, "delayedStartTimer", Float.valueOf(0.0f)).floatValue();
        this.delayedStartTimerRandom = ini.getFloat(section, "delayedStartTimerRandom", Float.valueOf(0.0f)).floatValue();

        // ---- 帧与图集 ----
        this.frameIndex = ini.getInt(section, "frameIndex", Integer.valueOf(0)).intValue();
        this.frameIndexRandom = ini.getInt(section, "frameIndexRandom", Integer.valueOf(0)).intValue();
        String stripName = ini.getString(section, "stripIndex", "0");
        this.stripIndex = gameEngine.effectManager.findEffectTemplateIndex(stripName);
        if (this.stripIndex == -1) {
            throw new RuntimeException("Failed to find stripIndex with name:" + stripName);
        }

        // ---- 挂接与物理 ----
        this.attachedToUnit = ini.getBoolean(section, "attachedToUnit", Boolean.TRUE).booleanValue();
        this.liveAfterAttachedDies = ini.getBoolean(section, "liveAfterAttachedDies", Boolean.TRUE).booleanValue();
        this.atmospheric = ini.getBoolean(section, "atmospheric", Boolean.FALSE).booleanValue();
        this.physics = ini.getBoolean(section, "physics", Boolean.FALSE).booleanValue();
        this.physicsGravity = ini.getFloat(section, "physicsGravity", Float.valueOf(1.0f)).floatValue();

        // ---- 品质档位 ----
        String priorityName = ini.getString(section, "priority", null);
        if (priorityName != null) {
            try {
                this.priority = EffectQuality.valueOf(priorityName);
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Unknown priority:" + priorityName);
            }
        }

        // ---- 自定义图集构建 ----
        int totalFrames = ini.getInt(section, "total_frames", Integer.valueOf(1)).intValue();
        if (totalFrames < 1) {
            throw new ConfigParseException("TOTAL_FRAMES cannot be: " + totalFrames + " (must be 1 or more)");
        }
        Texture imageTexture = unitConfig.a(ini, section, "image");
        if (imageTexture != null) {
            this.imageStrip = new SpriteSheet();
            this.imageStrip.texture = imageTexture;
            this.imageStrip.frameWidth = this.imageStrip.texture.m() / totalFrames;
            this.imageStrip.frameHeight = this.imageStrip.texture.l();
            this.imageStrip.frameWidth = ini.getInt(section, "frame_width", Integer.valueOf(this.imageStrip.frameWidth)).intValue();
            this.imageStrip.frameHeight = ini.getInt(section, "frame_height", Integer.valueOf(this.imageStrip.frameHeight)).intValue();

            if (totalFrames == 1 && this.imageStrip.frameWidth >= this.imageStrip.texture.m()) {
                // 整张图就是一帧
                this.imageStrip.singleFrame = true;
            } else if (this.imageStrip.frameHeight < this.imageStrip.texture.l()) {
                // 多行图集：按帧宽推算每行帧数
                this.imageStrip.framesPerRow = this.imageStrip.texture.m() / this.imageStrip.frameWidth;
                if (this.imageStrip.framesPerRow < 1) {
                    this.imageStrip.framesPerRow = 1;
                }
            }
            this.imageStrip.offsetX = 0;
            this.imageStrip.offsetY = 0;
            this.imageStrip.stepX = this.imageStrip.frameWidth;
            this.imageStrip.stepY = this.imageStrip.frameHeight;

            String shadowImageName = ini.getString(section, "imageShadow", null);
            if (shadowImageName != null) {
                this.imageStrip.shadowTexture = CustomUnitConfigParser.cacheTexture(
                        unitConfig.resourceLoadPath, shadowImageName, unitConfig.imageSmoothing, unitConfig, section, "imageShadow");
                this.shadow = true;
            }
            if (this.shadow && this.imageStrip.shadowTexture == null) {
                throw new ConfigParseException("imageShadow is required if image and shadow:true is used");
            }
        }

        // ---- 帧动画 ----
        this.animateFrameStart = ini.getInt(section, "animateFrameStart", Integer.valueOf(0)).intValue();
        this.animateFrameStartRandomAdd = ini.getInt(section, "animateFrameStartRandomAdd", Integer.valueOf(0)).intValue();
        this.animateFrameEnd = ini.getInt(section, "animateFrameEnd", Integer.valueOf(0)).intValue();
        this.animateFramePingPong = ini.getBoolean(section, "animateFramePingPong", Boolean.FALSE).booleanValue();
        this.animateFrameLooping = ini.getBoolean(section, "animateFrameLooping", Boolean.FALSE).booleanValue();
        this.animateFrameSpeed = ini.getTime(section, "animateFrameSpeed", Float.valueOf(0.5f)).floatValue();
        this.animateFrameSpeedRandom = ini.getTime(section, "animateFrameSpeedRandom", Float.valueOf(0.0f)).floatValue();

        if (imageTexture != null
                && ((this.imageStrip.frameWidth >= this.imageStrip.texture.m() || totalFrames != 1)
                    && this.animateFrameEnd > totalFrames)) {
            throw new ConfigParseException("animateFrameEnd:" + this.animateFrameEnd
                    + " cannot be larger than TOTAL_FRAMES: " + totalFrames + " (when using custom image)");
        }

        // ---- 链式特效与音效 ----
        this.alsoEmitEffects = unitConfig.createSpawnList(ini.getString(section, "alsoEmitEffects", null));
        this.alsoEmitEffectsOnDeath = unitConfig.createSpawnList(ini.getString(section, "alsoEmitEffectsOnDeath", null));
        this.trailEffect = unitConfig.createSpawnList(ini.getString(section, "trailEffect", null));
        this.trailEffectRate = ini.getTime(section, "trailEffectRate", Float.valueOf(6.0f)).floatValue();
        this.ifSpawnFailsEmitEffects = unitConfig.createSpawnList(ini.getString(section, "ifSpawnFailsEmitEffects", null));
        this.alsoPlaySound = SoundList.parse(unitConfig, ini.getString(section, "alsoPlaySound", null), null);
    }
}
