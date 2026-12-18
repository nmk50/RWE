package com.corrodinggames.rts.game;

import com.corrodinggames.rts.game.units.*;
import com.corrodinggames.rts.game.units.buildings.BaseBuilding;
import com.corrodinggames.rts.game.units.custom.*;
import com.corrodinggames.rts.game.units.custom.UnitSpawner;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.GameObject;
import com.corrodinggames.rts.gameFramework.PositionedObject;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.audio.SoundEngine;
import com.corrodinggames.rts.gameFramework.effects.*;
import com.corrodinggames.rts.gameFramework.graphics.GamePaint;
import com.corrodinggames.rts.gameFramework.graphics.GraphicsEngine;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import com.corrodinggames.rts.gameFramework.network.ConnectionStatus;
import com.corrodinggames.rts.gameFramework.network.GameInputStream;
import com.corrodinggames.rts.gameFramework.network.GameOutputStream;
import com.corrodinggames.rts.gameFramework.utility.*;
import io.github.rwx.geometry.Rect;
import io.github.rwx.geometry.RectF;
import io.github.rwx.mod.registry.DamageRegistry;
import io.github.rwx.mod.registry.ProjectileObserverRegistry;
import io.github.rwx.mod.registry.RenderRegistry;
import io.github.rwx.render.canvas.ArgbColor;
import io.github.rwx.render.canvas.MultiplyAddColorFilter;
import io.github.rwx.render.canvas.Paint;

import java.io.IOException;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.f */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/f.class */
/**
 * 弹体：普通子弹、炮弹、光束与核弹共用同一套运行时状态。
 *
 * <p>弹体的外观与伤害参数大多来自 {@link ProjectileTemplate}，但模板在发射时被展开成
 * 字段副本，因此飞行期间不再访问模板（网络同步也只发送展开后的字段）。</p>
 *
 * <p>{@link #a(Projectile)} 返回的共享实例用于只需要伤害倍率的场合，避免每次分配。</p>
 */
public class Projectile extends PositionedObject {

    // ---- 飞行与目标 ----
    /* JADX INFO: renamed from: g */
    public ProjectileTemplate template;
    /* JADX INFO: renamed from: h */
    public float lifeTimer;
    /* JADX INFO: renamed from: i */
    public float initialDelay;
    /* JADX INFO: renamed from: j */
    public BaseUnit sourceUnit;
    /* JADX INFO: renamed from: k */
    public short techLevel;
    /* JADX INFO: renamed from: l */
    public BaseUnit targetUnit;
    /* JADX INFO: renamed from: m */
    public boolean hasFixedTarget;
    /* JADX INFO: renamed from: n */
    public float targetX;
    /* JADX INFO: renamed from: o */
    public float targetY;
    /* JADX INFO: renamed from: p */
    public float targetZ;
    /* JADX INFO: renamed from: q */
    public Projectile parentProjectile;
    // ---- 运动与外观 ----
    /* JADX INFO: renamed from: r */
    public float targetSpeed;
    /* JADX INFO: renamed from: s */
    public float acceleration;
    /* JADX INFO: renamed from: t */
    public float speed;
    /* JADX INFO: renamed from: u */
    public float velocityX;
    /* JADX INFO: renamed from: v */
    public float velocityY;
    /* JADX INFO: renamed from: w */
    public float velocityZ;
    /* JADX INFO: renamed from: x */
    public float renderScale;
    /* JADX INFO: renamed from: y */
    public float glowScale;
    /* JADX INFO: renamed from: z */
    public boolean renderShadow;
    /* JADX INFO: renamed from: A */
    public boolean isInstantHit;
    /* JADX INFO: renamed from: B */
    public boolean persistsAfterExplosion;
    public boolean C;
    /* JADX INFO: renamed from: D */
    public boolean isNuke;
    /* JADX INFO: renamed from: E */
    public boolean isBeam;
    /* JADX INFO: renamed from: F */
    public float maxLifeTime;
    /* JADX INFO: renamed from: G */
    public boolean spawnEmitterOnHit;
    /* JADX INFO: renamed from: H */
    public float damageMultiplier;
    /* JADX INFO: renamed from: I */
    public float randomSeed;
    /* JADX INFO: renamed from: J */
    public float age;
    /* JADX INFO: renamed from: K */
    public float trackOffsetX;
    /* JADX INFO: renamed from: L */
    public float trackOffsetY;
    /* JADX INFO: renamed from: M */
    public boolean renderJitter;
    /* JADX INFO: renamed from: N */
    public float jitterTimer;
    /* JADX INFO: renamed from: O */
    public float[] jitterOffsets;
    // ---- 渲染与帧 ----
    /* JADX INFO: renamed from: P */
    public short textureFrame;
    /* JADX INFO: renamed from: Q */
    public short frameIndex;
    /* JADX INFO: renamed from: R */
    public short textureType;
    /* JADX INFO: renamed from: S */
    public boolean hasExploded;
    public boolean T;
    // ---- 伤害与爆炸 ----
    /* JADX INFO: renamed from: U */
    public float damage;
    /* JADX INFO: renamed from: V */
    public boolean removalComplete;
    /* JADX INFO: renamed from: W */
    public float explosionAnimTimer;
    /* JADX INFO: renamed from: X */
    public float explosionAnimDuration;
    /* JADX INFO: renamed from: Y */
    public float splashDamage;
    /* JADX INFO: renamed from: Z */
    public float explosionRadius;
    /* JADX INFO: renamed from: aa */
    public boolean damageEnemiesOnly;
    /* JADX INFO: renamed from: ab */
    public boolean noFriendlyFire;
    /* JADX INFO: renamed from: ac */
    public boolean canHitSubmerged;
    /* JADX INFO: renamed from: ad */
    public boolean excludesAir;
    /* JADX INFO: renamed from: ae */
    public boolean matchesTargetAltitude;
    /* JADX INFO: renamed from: af */
    public boolean explodesOnTimerEnd;
    /* JADX INFO: renamed from: ag */
    public float pushForce;
    /* JADX INFO: renamed from: ah */
    public float pushBase;
    /* JADX INFO: renamed from: ai */
    public float damageToBuildings;
    /* JADX INFO: renamed from: aj */
    public float damageToAir;
    /* JADX INFO: renamed from: ak */
    public float targetDamageMultiplier;
    /* JADX INFO: renamed from: al */
    public float splashDamageMultiplier;
    /* JADX INFO: renamed from: am */
    public float globalDamageMultiplier;
    /* JADX INFO: renamed from: an */
    public float armourIgnore;
    // ---- 命中记录与跟随 ----
    /* JADX INFO: renamed from: ao */
    public boolean trackHitUnits;
    /* JADX INFO: renamed from: ap */
    public FastArrayList hitUnits;
    /* JADX INFO: renamed from: ar */
    public int color;
    /* JADX INFO: renamed from: as */
    public boolean isAreaDamage;
    /* JADX INFO: renamed from: at */
    public boolean collidesWithTerrain;
    /* JADX INFO: renamed from: au */
    public GameObject followObject;
    /* JADX INFO: renamed from: av */
    public int followNodeIndex;
    /* JADX INFO: renamed from: aw */
    public float followLastX;
    /* JADX INFO: renamed from: ax */
    public float followLastY;
    /* JADX INFO: renamed from: ay */
    public float followLastZ;
    /* JADX INFO: renamed from: az */
    public float angle;
    /* JADX INFO: renamed from: aA */
    public float explosionSearchRadius;
    public boolean aB;
    /* JADX INFO: renamed from: aC */
    public boolean fliesToPosition;
    /* JADX INFO: renamed from: aD */
    public int depth;
    /* JADX INFO: renamed from: aE */
    public AnimationSet animationSet;
    /* JADX INFO: renamed from: aF */
    public float retargetTimer;
    /* JADX INFO: renamed from: aG */
    public boolean autoRetarget;
    /* JADX INFO: renamed from: aH */
    public boolean isBallistic;
    /* JADX INFO: renamed from: aI */
    public float minHeight;
    /* JADX INFO: renamed from: aJ */
    public float maxHeight;
    /* JADX INFO: renamed from: aK */
    public boolean reachedApex;
    /* JADX INFO: renamed from: aL */
    public float verticalVelocity;
    /* JADX INFO: renamed from: aM */
    public boolean hasTrail;
    /* JADX INFO: renamed from: aN */
    public float trailTimer;
    /* JADX INFO: renamed from: aO */
    public float explosionParticleTimer;
    public Effect aP;
    /* JADX INFO: renamed from: aQ */
    public boolean isSmallExplosion;
    /* JADX INFO: renamed from: aR */
    public boolean playsHitSound;
    // ---- 运行时状态（不进入模板配置） ----
    /* JADX INFO: renamed from: bn */
    private boolean hasHit;
    /* JADX INFO: renamed from: aS */
    public boolean removeRequested;
    /* JADX INFO: renamed from: aT */
    public float renderAngle;
    /* JADX INFO: renamed from: aU */
    public boolean angleInitialized;
    /* JADX INFO: renamed from: aV */
    float hitX;
    /* JADX INFO: renamed from: aW */
    float hitY;
    /* JADX INFO: renamed from: aX */
    float hitZ;
    /* JADX INFO: renamed from: aY */
    public boolean revealsFog;
    /* JADX INFO: renamed from: aZ */
    public boolean visibilityChecked;
    public static final UnitList bi;
    public GamePaint bj;
    public static GamePaint bk;
    public static int bl;
    public static final FastArrayList<Projectile> a = new FastArrayList();
    private static final Projectile bm = new Projectile(true);
    static Texture b = null;
    static Texture c = null;
    static Texture d = null;
    static final Rect e = new Rect();
    static final RectF f = new RectF();
    static final int aq = ArgbColor.a(255, 255, 255, 255);
    public static final GamePaint ba = new GamePaint();
    public static final Paint bb = new Paint();
    public static final Paint bd = new Paint();
    public static final Paint be = new Paint();
    public static final Paint bf = new Paint();
    public static final Paint bg = new Paint();
    public static final Paint bh = new Paint();
    public static final Paint bc = new GamePaint();

    static {
        bc.b(-16777216);
        bc.c(108);
        bd.a(80, 255, 0, 0);
        bd.a(true);
        bd.a(5.0f);
        be.a(30, 255, 0, 0);
        be.a(true);
        be.a(8.0f);
        bf.a(80, 128, 166, 255);
        bf.a(true);
        bf.a(5.0f);
        bg.a(150, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_WAKEUP, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_SATELLITE_CS, 255);
        bg.a(true);
        bg.a(3.0f);
        bh.a(110, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_WAKEUP, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_SATELLITE_CS, 255);
        bh.a(true);
        bh.a(8.0f);
        bi = new UnitList();
        bk = null;
        bl = 0;
    }

    public Projectile(boolean z) {
        // z 为 true 时是占位/模板实例，不加入全局弹体列表。
        super(z);
        this.template = ProjectileTemplate.a;
        this.techLevel = (short) -1;
        this.targetSpeed = -1.0f;
        this.acceleration = 0.1f;
        this.renderScale = 2.0f;
        this.glowScale = -1.0f;
        this.renderShadow = true;
        this.damageMultiplier = 1.0f;
        this.textureFrame = (short) -1;
        this.frameIndex = (short) -1;
        this.textureType = (short) 0;
        this.hasExploded = true;
        this.removalComplete = false;
        this.explosionAnimTimer = 0.0f;
        this.explosionAnimDuration = 0.0f;
        this.noFriendlyFire = false;
        this.canHitSubmerged = false;
        this.excludesAir = false;
        this.matchesTargetAltitude = true;
        this.damageToBuildings = 1.0f;
        this.damageToAir = 1.0f;
        this.targetDamageMultiplier = 1.0f;
        this.splashDamageMultiplier = 1.0f;
        this.globalDamageMultiplier = 1.0f;
        this.color = aq;
        this.followNodeIndex = -1;
        this.minHeight = 40.0f;
        this.maxHeight = 60.0f;
        this.reachedApex = false;
        this.verticalVelocity = 2.0f;
        this.playsHitSound = true;
        this.renderAngle = 0.0f;
        if (!z) {
            a.add(this);
        }
    }


    public static void a(BaseUnit sourceUnit, BaseUnit targetUnit, float damageAmount, Projectile projectile, boolean z) {
        // 传送门迁移中的单位不结算伤害。
        if ((targetUnit != null && targetUnit.isTransferUnavailable()) || (sourceUnit != null && sourceUnit.pendingPortalTransfer != null)) return;
        GameEngine gameEngine = GameEngine.getInstance();
        // 阶段 1：命中率修正与全局无敌模式。
        if (targetUnit != null && !targetUnit.isDead) {
            damageAmount = DamageRegistry.applyHitRate(targetUnit, damageAmount, projectile, z);
        }
        if (gameEngine.isUnitInvincibilityEnabled && damageAmount > 0.0f) {
            damageAmount = 0.0f;
        }
        if (targetUnit != null && !targetUnit.isDead) {
            // 阶段 2：模板可把命中目标转为攻击方阵营。
            if (projectile != null && projectile.template.convertHitToSourceTeam && sourceUnit != null) {
                targetUnit.changeTeam(sourceUnit.team);
            }
            // 阶段 3：对建筑/空中目标的伤害系数。
            if (projectile != null) {
                if (projectile.damageToBuildings != 1.0f && targetUnit.isBuildingInstance()) {
                    damageAmount *= projectile.damageToBuildings;
                }
                if (projectile.damageToAir != 1.0f && targetUnit.isFlying()) {
                    damageAmount *= projectile.damageToAir;
                }
            }
            if (damageAmount < 0.0f) {
                // 负伤害视为治疗/减速类效果。
                targetUnit.calculateTurnSpeed(sourceUnit, -damageAmount, projectile);
            } else {
                boolean wasAlive = !targetUnit.isDead && targetUnit.currentHealth > 0.0f;
                float armourIgnoreBefore = projectile == null ? 0.0f : projectile.armourIgnore;
                if (projectile != null) {
                    projectile.armourIgnore = DamageRegistry.armourIgnoreAmount(projectile, z, armourIgnoreBefore);
                }
                try {
                    targetUnit.applyDamage(sourceUnit, damageAmount, projectile);
                } finally {
                    if (projectile != null) {
                        projectile.armourIgnore = armourIgnoreBefore;
                    }
                }
                // 阶段 4：统计实际伤害与击杀（免疫单位不计入）。
                float appliedDamage = damageAmount;
                if (targetUnit.isDamageImmune()) {
                    appliedDamage = 0.0f;
                }
                if (appliedDamage > 0.0f) {
                    gameEngine.gameStatistics.a(sourceUnit, targetUnit, appliedDamage);
                }
                if (sourceUnit != null) {
                    sourceUnit.totalDamageDealt += appliedDamage;
                    if (wasAlive && (targetUnit.isDead || targetUnit.currentHealth < 0.0f)) {
                        sourceUnit.killCount++;
                        sourceUnit.a(UnitEventType.killedAnyUnit, targetUnit);
                    }
                }
            }
            // 阶段 5：击退（按目标抗推力换算）。
            if (projectile != null && !targetUnit.isDead) {
                float pushResistance = targetUnit.getPushResistance();
                if (pushResistance != -1.0f) {
                    float pushAngle = Utility.getAngleBetweenPoints(projectile.posX, projectile.posY, targetUnit.posX, targetUnit.posY);
                    float pushSpeed = 100.0f / pushResistance;
                    targetUnit.velocityX += Utility.fastCos(pushAngle) * pushSpeed;
                    targetUnit.velocityY += Utility.fastSin(pushAngle) * pushSpeed;
                }
            }
        }
    }


    public static Projectile a(Projectile projectile) {
        // 复用共享占位弹体，仅同步伤害倍率，避免每次分配。
        Projectile sharedProjectile = bm;
        sharedProjectile.depth = -1;
        if (projectile == null) {
            sharedProjectile.globalDamageMultiplier = 1.0f;
            sharedProjectile.targetDamageMultiplier = 1.0f;
            sharedProjectile.splashDamageMultiplier = 1.0f;
            sharedProjectile.armourIgnore = 0.0f;
        } else {
            sharedProjectile.globalDamageMultiplier = projectile.globalDamageMultiplier;
            sharedProjectile.targetDamageMultiplier = projectile.targetDamageMultiplier;
            sharedProjectile.splashDamageMultiplier = projectile.splashDamageMultiplier;
            sharedProjectile.armourIgnore = projectile.armourIgnore;
        }
        return sharedProjectile;
    }


    public void a(BaseUnit sourceUnit, float startX, float startY, float startZ) {
        // 重新初始化弹体位置与命中状态（对象池复用）。
        this.sourceUnit = sourceUnit;
        this.posX = startX;
        this.posY = startY;
        this.posZ = startZ;
        this.hasHit = false;
        this.removalComplete = false;
    }


    public void b() {
        // 核弹在移除前补一次大型爆炸与音效。
        if (this.isNuke) {
            GameEngine gameEngine = GameEngine.getInstance();
            Effect blast = gameEngine.effectManager.createSmallExplosionInternal(this.posX, this.posY, this.posZ, 0);
            if (blast != null) {
                blast.scaleFrom = 0.7f;
                blast.scaleTo = 2.1f;
                blast.drawLayer = (short) 2;
                blast.lifeTimer = 90.0f;
                blast.lifeMax = blast.lifeTimer;
            }
            gameEngine.soundEngine.playSound(SoundEngine.buildingExplodeSound, 0.8f, this.posX, this.posY);
        }
        remove();
    }


    @Override
    // com.corrodinggames.rts.gameFramework.PositionedObject, com.corrodinggames.rts.gameFramework.GameObject, com.corrodinggames.rts.gameFramework.Serializable
    public void a(GameOutputStream gameOutputStream) throws IOException {
        gameOutputStream.writeFloat(this.lifeTimer);
        gameOutputStream.writeUnitIdOrNullBaseUnit(this.sourceUnit);
        gameOutputStream.writeUnitIdOrNullBaseUnit(this.targetUnit);
        gameOutputStream.writeFloat(this.speed);
        gameOutputStream.writeInt(99);
        gameOutputStream.writeBoolean(this.isInstantHit);
        gameOutputStream.writeBoolean(this.persistsAfterExplosion);
        gameOutputStream.writeBoolean(this.hasExploded);
        gameOutputStream.writeBoolean(this.T);
        gameOutputStream.writeFloat(this.damage);
        gameOutputStream.writeFloat(this.splashDamage);
        gameOutputStream.writeFloat(this.explosionRadius);
        gameOutputStream.writeInt(this.color);
        gameOutputStream.writeBoolean(this.isBallistic);
        gameOutputStream.writeFloat(this.minHeight);
        gameOutputStream.writeFloat(this.maxHeight);
        gameOutputStream.writeBoolean(this.reachedApex);
        gameOutputStream.writeFloat(this.verticalVelocity);
        gameOutputStream.writeBoolean(this.hasTrail);
        gameOutputStream.writeFloat(this.trailTimer);
        gameOutputStream.writeBoolean(this.isSmallExplosion);
        gameOutputStream.writeBoolean(this.playsHitSound);
        gameOutputStream.writeBoolean(this.hasHit);
        gameOutputStream.writeBoolean(this.removeRequested);
        gameOutputStream.writeBoolean(this.renderJitter);
        gameOutputStream.writeShort(this.textureFrame);
        gameOutputStream.writeFloat(this.targetSpeed);
        gameOutputStream.writeFloat(this.acceleration);
        gameOutputStream.writeBoolean(this.isAreaDamage);
        gameOutputStream.writeBoolean(this.collidesWithTerrain);
        gameOutputStream.writeFloat(this.angle);
        gameOutputStream.writeFloat(this.explosionSearchRadius);
        gameOutputStream.writeBoolean(this.aB);
        gameOutputStream.writeBoolean(this.fliesToPosition);
        gameOutputStream.writeBoolean(false);
        gameOutputStream.writeFloat(0.0f);
        gameOutputStream.writeFloat(0.0f);
        gameOutputStream.writeBoolean(this.isBeam);
        gameOutputStream.writeFloat(this.maxLifeTime);
        gameOutputStream.writeFloat(this.age);
        gameOutputStream.writeFloat(this.trackOffsetX);
        gameOutputStream.writeFloat(this.trackOffsetY);
        gameOutputStream.writeBoolean(this.hasFixedTarget);
        gameOutputStream.writeFloat(this.targetX);
        gameOutputStream.writeFloat(this.targetY);
        gameOutputStream.writeBoolean(this.C);
        gameOutputStream.writeBoolean(this.isNuke);
        gameOutputStream.writeObjectId(this.parentProjectile);
        gameOutputStream.writeFloat(this.hitX);
        gameOutputStream.writeFloat(this.hitY);
        gameOutputStream.writeFloat(this.hitZ);
        gameOutputStream.writeBoolean(this.removalComplete);
        gameOutputStream.writeFloat(this.explosionAnimTimer);
        gameOutputStream.writeFloat(this.explosionAnimDuration);
        gameOutputStream.writeBoolean(this.angleInitialized);
        gameOutputStream.writeShort(this.textureType);
        gameOutputStream.writeBoolean(this.trackHitUnits);
        gameOutputStream.writeGameObjectList(this.hitUnits);
        gameOutputStream.writeShort(this.frameIndex);
        gameOutputStream.writeFloat(this.renderScale);
        gameOutputStream.writeBoolean(this.damageEnemiesOnly);
        gameOutputStream.writeBoolean(this.excludesAir);
        gameOutputStream.writeBoolean(this.spawnEmitterOnHit);
        gameOutputStream.writeFloat(this.damageMultiplier);
        gameOutputStream.writeBoolean(this.matchesTargetAltitude);
        gameOutputStream.writeBoolean(this.autoRetarget);
        gameOutputStream.writeBoolean(this.renderShadow);
        gameOutputStream.writeFloat(this.glowScale);
        gameOutputStream.writeFloat(this.explosionParticleTimer);
        gameOutputStream.writeFloat(this.initialDelay);
        gameOutputStream.writeBoolean(this.revealsFog);
        gameOutputStream.writeBoolean(this.explodesOnTimerEnd);
        gameOutputStream.writeFloat(this.pushForce);
        gameOutputStream.writeFloat(this.pushBase);
        gameOutputStream.writeFloat(this.damageToBuildings);
        gameOutputStream.writeFloat(this.damageToAir);
        gameOutputStream.writeInt(0);
        gameOutputStream.writeFloat(0.0f);
        gameOutputStream.writeFloat(0.0f);
        gameOutputStream.writeUnitTypeId((UnitType) null);
        gameOutputStream.writeInt(0);
        gameOutputStream.writeBoolean(false);
        AnimationTag.a(this.animationSet, gameOutputStream);
        gameOutputStream.writeFloat(this.targetDamageMultiplier);
        gameOutputStream.writeFloat(this.splashDamageMultiplier);
        gameOutputStream.writeBoolean(this.noFriendlyFire);
        gameOutputStream.writeBoolean(this.canHitSubmerged);
        gameOutputStream.writeFloat(this.armourIgnore);
        gameOutputStream.writeBoolean(false);
        ProjectileTemplate.a(this.template, gameOutputStream);
        boolean z = (this.followObject == null || this.followObject.isDestroyed) ? false : true;
        gameOutputStream.writeBoolean(z);
        if (z) {
            gameOutputStream.writeObjectId(this.followObject);
            gameOutputStream.writeFloat(this.followLastX);
            gameOutputStream.writeFloat(this.followLastY);
            gameOutputStream.writeFloat(this.followLastZ);
        }
        gameOutputStream.writeShort(this.techLevel);
        gameOutputStream.writeInt(this.depth);
        gameOutputStream.writeFloat(this.globalDamageMultiplier);
        gameOutputStream.writeFloat(this.targetZ);
        gameOutputStream.writeInt(this.followNodeIndex);
        super.a(gameOutputStream);
    }

    @Override // com.corrodinggames.rts.gameFramework.PositionedObject, com.corrodinggames.rts.gameFramework.GameObject
    public void a(GameInputStream gameInputStream) throws IOException {
        this.lifeTimer = gameInputStream.readFloat();
        this.sourceUnit = gameInputStream.readBaseUnit();
        this.targetUnit = gameInputStream.readBaseUnit(ConnectionStatus.EXPECTED);
        this.speed = gameInputStream.readFloat();
        this.renderScale = gameInputStream.readInt();
        this.isInstantHit = gameInputStream.readBoolean();
        this.persistsAfterExplosion = gameInputStream.readBoolean();
        this.hasExploded = gameInputStream.readBoolean();
        this.T = gameInputStream.readBoolean();
        this.damage = gameInputStream.readFloat();
        this.splashDamage = gameInputStream.readFloat();
        this.explosionRadius = gameInputStream.readFloat();
        this.color = gameInputStream.readInt();
        this.isBallistic = gameInputStream.readBoolean();
        this.minHeight = gameInputStream.readFloat();
        this.maxHeight = gameInputStream.readFloat();
        this.reachedApex = gameInputStream.readBoolean();
        this.verticalVelocity = gameInputStream.readFloat();
        this.hasTrail = gameInputStream.readBoolean();
        this.trailTimer = gameInputStream.readFloat();
        this.isSmallExplosion = gameInputStream.readBoolean();
        this.playsHitSound = gameInputStream.readBoolean();
        this.hasHit = gameInputStream.readBoolean();
        if (gameInputStream.getProtocolVersion() >= 7) {
            this.removeRequested = gameInputStream.readBoolean();
        }
        if (gameInputStream.getProtocolVersion() >= 13) {
            this.renderJitter = gameInputStream.readBoolean();
            this.textureFrame = gameInputStream.readShortValue();
        }
        if (gameInputStream.getProtocolVersion() >= 16) {
            this.targetSpeed = gameInputStream.readFloat();
            this.acceleration = gameInputStream.readFloat();
        }
        if (gameInputStream.getProtocolVersion() >= 17) {
            this.isAreaDamage = gameInputStream.readBoolean();
            this.collidesWithTerrain = gameInputStream.readBoolean();
            this.angle = gameInputStream.readFloat();
            this.explosionSearchRadius = gameInputStream.readFloat();
            this.aB = gameInputStream.readBoolean();
            this.fliesToPosition = gameInputStream.readBoolean();
        }
        if (gameInputStream.getProtocolVersion() >= 18) {
            gameInputStream.readBoolean();
            gameInputStream.readFloat();
            gameInputStream.readFloat();
        }
        if (gameInputStream.getProtocolVersion() >= 28) {
            this.isBeam = gameInputStream.readBoolean();
            this.maxLifeTime = gameInputStream.readFloat();
            this.age = gameInputStream.readFloat();
            this.trackOffsetX = gameInputStream.readFloat();
            this.trackOffsetY = gameInputStream.readFloat();
        }
        if (gameInputStream.getProtocolVersion() >= 29) {
            this.hasFixedTarget = gameInputStream.readBoolean();
            this.targetX = gameInputStream.readFloat();
            this.targetY = gameInputStream.readFloat();
            this.C = gameInputStream.readBoolean();
            this.isNuke = gameInputStream.readBoolean();
            this.parentProjectile = (Projectile) gameInputStream.readGameObject(Projectile.class);
            this.hitX = gameInputStream.readFloat();
            this.hitY = gameInputStream.readFloat();
            this.hitZ = gameInputStream.readFloat();
            this.removalComplete = gameInputStream.readBoolean();
            this.explosionAnimTimer = gameInputStream.readFloat();
            this.explosionAnimDuration = gameInputStream.readFloat();
            this.angleInitialized = gameInputStream.readBoolean();
            this.textureType = gameInputStream.readShortValue();
            this.trackHitUnits = gameInputStream.readBoolean();
            FastArrayList fastArrayList = new FastArrayList();
            gameInputStream.readGameObjectList(fastArrayList, BaseUnit.class);
            if (fastArrayList.size() > 0) {
                this.hitUnits = fastArrayList;
            }
            this.frameIndex = gameInputStream.readShortValue();
        }
        if (gameInputStream.getProtocolVersion() >= 35) {
            this.renderScale = gameInputStream.readFloat();
            this.damageEnemiesOnly = gameInputStream.readBoolean();
            this.excludesAir = gameInputStream.readBoolean();
            this.spawnEmitterOnHit = gameInputStream.readBoolean();
        }
        if (gameInputStream.getProtocolVersion() >= 38) {
            this.damageMultiplier = gameInputStream.readFloat();
        }
        if (gameInputStream.getProtocolVersion() >= 39) {
            this.matchesTargetAltitude = gameInputStream.readBoolean();
        }
        if (gameInputStream.getProtocolVersion() >= 41) {
            this.autoRetarget = gameInputStream.readBoolean();
        }
        if (gameInputStream.getProtocolVersion() >= 43) {
            this.renderShadow = gameInputStream.readBoolean();
            this.glowScale = gameInputStream.readFloat();
        }
        if (gameInputStream.getProtocolVersion() >= 44) {
            this.explosionParticleTimer = gameInputStream.readFloat();
        }
        if (gameInputStream.getProtocolVersion() >= 47) {
            this.initialDelay = gameInputStream.readFloat();
        }
        if (gameInputStream.getProtocolVersion() >= 48) {
            this.revealsFog = gameInputStream.readBoolean();
        }
        if (gameInputStream.getProtocolVersion() >= 59) {
            this.explodesOnTimerEnd = gameInputStream.readBoolean();
            this.pushForce = gameInputStream.readFloat();
            this.pushBase = gameInputStream.readFloat();
            this.damageToBuildings = gameInputStream.readFloat();
        }
        if (gameInputStream.getProtocolVersion() >= 60) {
            this.damageToAir = gameInputStream.readFloat();
            gameInputStream.readInt();
            gameInputStream.readFloat();
            gameInputStream.readFloat();
        }
        if (gameInputStream.getProtocolVersion() >= 62) {
            gameInputStream.q();
            gameInputStream.readInt();
            gameInputStream.readBoolean();
        }
        if (gameInputStream.getProtocolVersion() >= 63) {
            this.animationSet = AnimationTag.a(gameInputStream);
        }
        if (gameInputStream.getProtocolVersion() >= 64) {
            this.targetDamageMultiplier = gameInputStream.readFloat();
            this.splashDamageMultiplier = gameInputStream.readFloat();
        }
        if (gameInputStream.getProtocolVersion() >= 66) {
            this.noFriendlyFire = gameInputStream.readBoolean();
            this.canHitSubmerged = gameInputStream.readBoolean();
        }
        if (gameInputStream.getProtocolVersion() >= 67 && gameInputStream.getProtocolVersion() < 78) {
            UnitSpawner.a(gameInputStream, true);
        }
        if (gameInputStream.getProtocolVersion() >= 68) {
            this.armourIgnore = gameInputStream.readFloat();
        }
        if (gameInputStream.getProtocolVersion() >= 77) {
            gameInputStream.readBoolean();
        }
        if (gameInputStream.getProtocolVersion() >= 78) {
            this.template = ProjectileTemplate.a(gameInputStream);
        }
        if (gameInputStream.getProtocolVersion() >= 81 && gameInputStream.readBoolean()) {
            this.followObject = gameInputStream.readGameObject(GameObject.class);
            this.followLastX = gameInputStream.readFloat();
            this.followLastY = gameInputStream.readFloat();
            this.followLastZ = gameInputStream.readFloat();
        }
        if (gameInputStream.getProtocolVersion() >= 83) {
            this.techLevel = gameInputStream.readShortValue();
            this.depth = gameInputStream.readInt();
        }
        if (gameInputStream.getProtocolVersion() >= 88) {
            this.globalDamageMultiplier = gameInputStream.readFloat();
        }
        if (gameInputStream.getProtocolVersion() >= 89) {
            this.targetZ = gameInputStream.readFloat();
            this.followNodeIndex = gameInputStream.readInt();
        }
        super.a(gameInputStream);
    }

    public static void c() {
        // 预加载三张弹体图集（普通/第二套/大型）。
        GameEngine gameEngine = GameEngine.getInstance();
        b = gameEngine.renderGraphicsEngine.a(com.corrodinggames.rts.R.drawable.projectiles);
        c = gameEngine.renderGraphicsEngine.a(com.corrodinggames.rts.R.drawable.projectiles2);
        d = gameEngine.renderGraphicsEngine.a(com.corrodinggames.rts.R.drawable.projectiles_large);
    }


    public void d() {
        // 请求在本帧末移除。
        this.removeRequested = true;
    }


    public static Projectile a(BaseUnit sourceUnit, float worldX, float worldY) {
        // 创建一枚默认红色弹体，绘制层级排在发射者之上。
        Projectile projectile = new Projectile(false);
        projectile.sourceUnit = sourceUnit;
        projectile.posX = worldX;
        projectile.posY = worldY;
        projectile.color = ArgbColor.a(255, 100, 30, 30);
        projectile.drawOrder = sourceUnit.drawOrder + 1;
        projectile.drawLayer = 4;
        return projectile;
    }


    public static Projectile a(BaseUnit sourceUnit, float worldX, float worldY, float worldZ, int techLevel) {
        // 指定高度与科技等级的版本；随机种子来自单位计数器，保证同步一致。
        Projectile projectile = a(sourceUnit, worldX, worldY);
        projectile.posZ = worldZ;
        projectile.techLevel = (short) techLevel;
        projectile.randomSeed = Utility.getDeterministicRandomFloatForUnit(sourceUnit, 0.0f, 1.0f, sourceUnit.unitCounter);
        sourceUnit.unitCounter++;
        return projectile;
    }


    public void a(BaseUnit targetUnit) {
        float pushAngle;
        // 建筑不受推力影响。
        if ((this.pushForce == 0.0f && this.pushBase == 0.0f) || targetUnit.isBuildingInstance()) {
            return;
        }
        // 命中点离目标太近时沿弹体角度推，否则沿命中点→目标方向推。
        if (Utility.distanceSq(this.hitX, this.hitY, targetUnit.posX, targetUnit.posY) > 100.0f) {
            pushAngle = Utility.getAngleBetweenPoints(this.hitX, this.hitY, targetUnit.posX, targetUnit.posY);
        } else {
            pushAngle = this.angle;
        }
        float pushMass = this.pushBase + (this.pushForce / targetUnit.getPushMass());
        targetUnit.velocityX += Utility.fastCos(pushAngle) * pushMass;
        targetUnit.velocityY += Utility.fastSin(pushAngle) * pushMass;
    }


    @Override // com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: a */
    public void remove() {
        // 通知观察者并移出全局弹体列表。
        ProjectileObserverRegistry.end(this);
        a.remove(this);
        super.remove();
    }


    public float e() {
        // 生命进度 0..1（未设最大寿命时恒为 1）。
        float lifeProgress = 1.0f;
        if (this.age < this.maxLifeTime) {
            lifeProgress = this.age / this.maxLifeTime;
        }
        return lifeProgress;
    }


    @Override // com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: a */
    public void update(float delta) {
        // 阶段 1：传送门迁移期间冻结；源/目标已被销毁则直接移除。
        if ((this.sourceUnit != null && this.sourceUnit.pendingPortalTransfer != null) ||
                (this.targetUnit != null && this.targetUnit.pendingPortalTransfer != null)) {
            if ((this.sourceUnit != null && this.sourceUnit.isDestroyed) ||
                    (this.targetUnit != null && this.targetUnit.isDestroyed)) remove();
            return;
        }
        float flightAngle;
        float distanceSqToTarget;
        float targetAltitude;
        float altitudeDelta;
        Effect shieldHitPuff;
        Effect smallHitPuff;
        CustomUnitSpawnList targetSpecificHitEffect;
        Effect trailEffect;
        float verticalStep;
        float followX;
        float followY;
        float followZ;
        GameEngine gameEngine = GameEngine.getInstance();
        if (this.removeRequested) {
            remove();
        }
        // 阶段 2：目标丢失且不是飞向固定坐标时移除。
        if (this.targetUnit == null && !this.fliesToPosition) {
            remove();
            return;
        }
        // 阶段 3：初始延迟（子母弹/齐射错峰），未结束前不更新。
        if (this.initialDelay > 0.0f) {
            this.initialDelay = Utility.moveTowardsZero(this.initialDelay, delta);
            if (this.initialDelay > 0.0f) {
                return;
            }
        }
        ProjectileTemplate template = this.template;
        if (!this.isDestroyed) {
            ProjectileObserverRegistry.update(this, template);
        }
        if (this.initialDelay == 0.0f) {
            this.initialDelay = -1.0f;
            // 出生瞬间分裂出子母弹。
            if (template.spawnProjectilesOnCreate != null) {
                template.spawnProjectilesOnCreate.a(this.posX, this.posY, this.posZ, this.angle, this.sourceUnit, null, false, this.depth + 1, this, null);
            }
        }
        this.lifeTimer = Utility.moveTowardsZero(this.lifeTimer, delta);
        // 阶段 4：自动索敌与飞行中重定向。
        boolean needsAutoRetarget = false;
        if (this.autoRetarget && (this.targetUnit == null || this.targetUnit.isDead)) {
            needsAutoRetarget = true;
        }
        if (needsAutoRetarget) {
            a(template.autoTargetingOnDeadTargetRange, template.autoTargetingOnDeadTargetLead, (AnimationSet) null);
        }
        if (template.retargetingInFlight) {
            this.retargetTimer = Utility.moveTowardsZero(this.retargetTimer, delta);
            if (this.retargetTimer == 0.0f) {
                this.retargetTimer = template.retargetingInFlightSearchDelay;
                a(template.retargetingInFlightSearchRange, template.retargetingInFlightSearchLead, template.retargetingInFlightSearchOnlyTags);
            }
        }
        // 阶段 5：横向摆动偏移（R 为固定幅度，S 按目标半径缩放）。
        if (template.R != 0.0f || template.S != 0.0f) {
            float trackRadius = template.R;
            if (this.targetUnit != null) {
                trackRadius += this.targetUnit.radius * template.S;
            }
            this.trackOffsetX = Utility.fastSin(((360.0f * this.randomSeed) + (this.age * 1.0f)) % 360.0f) * trackRadius;
            this.trackOffsetY = Utility.fastSin(((360.0f * this.randomSeed) + (this.age * 1.5f)) % 360.0f) * trackRadius;
        }
        // 阶段 6：光束类弹体在目标附近抖动，并按节拍生成拖尾粒子。
        if (this.isBeam && this.targetUnit != null) {
            this.trackOffsetX = Utility.fastSin((this.age * 1.0f) % 360.0f) * this.targetUnit.radius * 0.4f;
            this.trackOffsetY = Utility.fastSin((this.age * 1.5f) % 360.0f) * this.targetUnit.radius * 0.4f;
            float beamTrailX = this.targetUnit.posX + this.trackOffsetX;
            float beamTrailY = this.targetUnit.posY + this.trackOffsetY;
            if (this.shouldDraw) {
                this.trailTimer += delta;
                this.explosionParticleTimer += delta;
                if (this.trailTimer > 11.0f) {
                    this.trailTimer = Utility.randomFloatInRange(1.0f, 4.0f);
                    Effect beamTrailEffect = gameEngine.effectManager.createEffectInternal(beamTrailX, beamTrailY, this.targetUnit.posZ, EffectType.custom, false, EffectQuality.low);
                    if (beamTrailEffect != null) {
                        beamTrailEffect.stripIndex = 0;
                        beamTrailEffect.frameIndex = 0;
                        beamTrailEffect.drawLayer = (short) 2;
                        beamTrailEffect.fadeIn = true;
                        beamTrailEffect.alpha = 0.5f;
                        beamTrailEffect.lifeMax = 60.0f;
                        beamTrailEffect.lifeTimer = 60.0f;
                        beamTrailEffect.scaleFrom = 0.7f;
                        beamTrailEffect.scaleTo = 0.3f;
                        beamTrailEffect.shadow = false;
                        beamTrailEffect.velocityX = Utility.randomFloatInRange(-0.3f, 0.3f);
                        beamTrailEffect.velocityY = (-0.9f) + Utility.randomFloatInRange(-0.3f, 0.3f);
                    }
                }
                if (this.explosionParticleTimer > 75.0f) {
                    this.explosionParticleTimer = Utility.randomFloatInRange(1.0f, 20.0f);
                    gameEngine.effectManager.createSmallExplosion(beamTrailX, beamTrailY, this.targetUnit.posZ);
                }
            }
        }
        // 阶段 7：确定本帧飞向的目标点（追踪单位 / 父弹 / 固定坐标）。
        float targetRadius = 5.0f;
        boolean targetIsBuilding = false;
        boolean targetHasStrongShield = false;
        if (!this.fliesToPosition) {
            float targetPointX = this.targetUnit.posX + this.trackOffsetX;
            float targetPointY = this.targetUnit.posY + this.trackOffsetY;
            targetAltitude = this.targetUnit.posZ;
            flightAngle = Utility.getAngleBetweenPoints(this.posX, this.posY, targetPointX, targetPointY);
            distanceSqToTarget = Utility.distanceSq(this.posX, this.posY, targetPointX, targetPointY);
            altitudeDelta = targetAltitude - this.posZ;
            targetRadius = this.targetUnit.radius;
            targetIsBuilding = this.targetUnit instanceof BaseBuilding;
            targetHasStrongShield = this.targetUnit.shield > 10.0f + this.damage;
        } else {
            if (this.parentProjectile != null) {
                float targetPointX = this.parentProjectile.posX + this.trackOffsetX;
                float targetPointY = this.parentProjectile.posY + this.trackOffsetY;
                targetAltitude = this.parentProjectile.posZ;
                flightAngle = Utility.getAngleBetweenPoints(this.posX, this.posY, targetPointX, targetPointY);
                distanceSqToTarget = Utility.distanceSq(this.posX, this.posY, targetPointX, targetPointY);
                altitudeDelta = targetAltitude - this.posZ;
            } else if (this.targetUnit != null) {
                float targetPointX = this.targetUnit.posX + this.trackOffsetX;
                float targetPointY = this.targetUnit.posY + this.trackOffsetY;
                targetAltitude = this.targetUnit.posZ;
                flightAngle = Utility.getAngleBetweenPoints(this.posX, this.posY, targetPointX, targetPointY);
                distanceSqToTarget = Utility.distanceSq(this.posX, this.posY, targetPointX, targetPointY);
                altitudeDelta = targetAltitude - this.posZ;
                targetRadius = this.targetUnit.radius;
                targetIsBuilding = this.targetUnit instanceof BaseBuilding;
                targetHasStrongShield = this.targetUnit.shield > 10.0f + this.damage;
            } else if (this.hasFixedTarget) {
                float targetPointX = this.targetX + this.trackOffsetX;
                float targetPointY = this.targetY + this.trackOffsetY;
                targetAltitude = this.targetZ;
                flightAngle = Utility.getAngleBetweenPoints(this.posX, this.posY, targetPointX, targetPointY);
                distanceSqToTarget = Utility.distanceSq(this.posX, this.posY, targetPointX, targetPointY);
                altitudeDelta = targetAltitude - this.posZ;
            } else {
                float targetPointX = this.targetX + this.trackOffsetX;
                float targetPointY = this.targetY + this.trackOffsetY;
                flightAngle = Utility.getAngleBetweenPoints(this.posX, this.posY, targetPointX, targetPointY);
                distanceSqToTarget = Utility.distanceSq(this.posX, this.posY, targetPointX, targetPointY);
                targetAltitude = 0.0f;
                altitudeDelta = 0.0f - this.posZ;
            }
        }
        // 阶段 8：转向。O 为最大转向速率，近距离改用 P；负值表示瞬时对准。
        float turnRate = template.O;
        if (distanceSqToTarget < 225.0f) {
            turnRate = template.P;
        }
        if (turnRate >= 0.0f) {
            this.angle += Utility.rotateTowardsAngle(this.angle, flightAngle, turnRate * delta);
            flightAngle = this.angle;
        } else {
            this.angle = flightAngle;
        }
        // 阶段 9：跟随对象（如吸附在单位挂点上的弹体）整体平移。
        boolean movedHorizontally = false;
        boolean ballisticDescending = false;
        float desiredRenderAngle = flightAngle;
        if (this.followObject != null && !this.followObject.isDestroyed) {
            if (this.followNodeIndex >= 0) {
                OrderableUnit followUnit = (OrderableUnit) this.followObject;
                if (this.followNodeIndex >= followUnit.getTechLevel()) {
                    this.followNodeIndex = 0;
                }
                Vector3D followNode = followUnit.D(this.followNodeIndex);
                followX = followNode.x;
                followY = followNode.y;
                followZ = this.sourceUnit.posZ + followNode.z;
            } else {
                followX = this.followObject.posX;
                followY = this.followObject.posY;
                followZ = this.followObject.posZ;
            }
            float followDeltaX = followX - this.followLastX;
            float followDeltaY = followY - this.followLastY;
            float followDeltaZ = followZ - this.followLastZ;
            this.posX += followDeltaX;
            this.posY += followDeltaY;
            this.posZ += followDeltaZ;
            this.followLastX = followX;
            this.followLastY = followY;
            this.followLastZ = followZ;
        }
        // 阶段 10：位移更新（即时命中弹体只转向不移动）。
        if (!this.isInstantHit) {
            this.posX += this.velocityX * delta;
            this.posY += this.velocityY * delta;
            if (this.velocityZ != 0.0f) {
                this.posZ += this.velocityZ * delta;
                altitudeDelta = targetAltitude - this.posZ;
            }
            if (this.posZ > 0.0f) {
                // 重力（G）与垂直阻尼（H）只在空中生效。
                if (template.G != 0.0f) {
                    this.posZ -= template.G * delta;
                    altitudeDelta = targetAltitude - this.posZ;
                }
                if (template.H != 0.0f) {
                    this.velocityZ -= template.H * delta;
                }
            }
            // 水平推进；弹道弹在升空阶段不水平移动。
            if (!this.isBallistic || this.minHeight < this.posZ || this.reachedApex) {
                float horizontalStep = this.speed * delta;
                movedHorizontally = true;
                if (distanceSqToTarget < horizontalStep * horizontalStep) {
                    horizontalStep = Utility.squareRoot(distanceSqToTarget);
                    distanceSqToTarget = 0.0f;
                }
                this.posX += Utility.fastCos(flightAngle) * horizontalStep;
                this.posY += Utility.fastSin(flightAngle) * horizontalStep;
            }
            // 垂直运动：弹道弹先升到 maxHeight 再俯冲，其他弹体按高度差限速爬升/俯冲。
            if (this.isBallistic) {
                if (this.verticalVelocity < 0.0f) {
                    verticalStep = this.speed * delta;
                    movedHorizontally = true;
                } else {
                    verticalStep = this.verticalVelocity * delta;
                }
                if (!this.reachedApex) {
                    this.posZ = Utility.distanceSq(this.posZ, this.maxHeight, verticalStep);
                    if (this.posZ < this.minHeight) {
                        desiredRenderAngle = -90.0f;
                    }
                    if (this.posZ >= this.maxHeight) {
                        this.reachedApex = true;
                    }
                } else if (distanceSqToTarget < 400.0f) {
                    this.posZ = Utility.distanceSq(this.posZ, targetAltitude, verticalStep);
                    if (Utility.abs(this.posZ - targetAltitude) > 0.5f) {
                        desiredRenderAngle = 90.0f;
                        ballisticDescending = true;
                    }
                }
            } else {
                float climbStep = this.speed * delta;
                movedHorizontally = true;
                if (altitudeDelta != 0.0f) {
                    if (distanceSqToTarget > 0.1d) {
                        climbStep = Utility.clamp((Utility.abs(altitudeDelta) / Utility.squareRoot(distanceSqToTarget)) * this.speed * delta, this.speed * delta);
                    }
                    this.posZ += Utility.clamp(altitudeDelta, climbStep);
                    altitudeDelta = targetAltitude - this.posZ;
                }
            }
        }
        // 阶段 11：速度向目标速度靠拢。
        if (movedHorizontally && this.targetSpeed > 0.0f) {
            this.speed = Utility.distanceSq(this.speed, this.targetSpeed, this.acceleration * delta);
        }
        // 阶段 12：摆动（wobble）偏移。
        if (template.wobbleAmplitude != 0.0f) {
            float wobbleOffset = Utility.fastSin((((this.age * 360.0f) / template.wobbleFrequency) + (360.0f * this.randomSeed)) % 360.0f) * template.wobbleAmplitude * delta;
            this.posX += Utility.fastCos(flightAngle + 90.0f) * wobbleOffset;
            this.posY += Utility.fastSin(flightAngle + 90.0f) * wobbleOffset;
        }
        // 阶段 13：拖尾粒子（按模板 ag 间隔生成）。
        if (this.shouldDraw && ((this.hasTrail || template.trailEffect != null) && !this.hasHit)) {
            this.trailTimer += delta;
            if (this.trailTimer > template.ag) {
                this.trailTimer = 0.0f;
                boolean alwaysVisibleTrail = false;
                if (this.isNuke) {
                    alwaysVisibleTrail = true;
                }
                if (template.trailEffect != null) {
                    template.trailEffect.spawn(this.posX, this.posY, this.posZ, this.renderAngle, this);
                }
                if (this.hasTrail && (trailEffect = gameEngine.effectManager.createEffectInternal(this.posX, this.posY, this.posZ, EffectType.custom, alwaysVisibleTrail, EffectQuality.low)) != null) {
                    if (this.posZ >= 0.0f) {
                        // 空中拖尾。
                        trailEffect.stripIndex = 0;
                        trailEffect.frameIndex = 0;
                        trailEffect.drawLayer = (short) 2;
                        trailEffect.fadeIn = true;
                        trailEffect.alpha = 0.5f;
                        trailEffect.lifeTimer = 70.0f;
                        trailEffect.lifeMax = trailEffect.lifeTimer;
                        trailEffect.shadow = true;
                        if (ballisticDescending) {
                            trailEffect.shadow = false;
                        }
                        trailEffect.velocityY = 0.1f;
                        trailEffect.fadeOut = true;
                        trailEffect.fadeDuration = 5.0f;
                        trailEffect.scaleFrom = 0.5f;
                        trailEffect.scaleTo = 1.2f;
                        trailEffect.rotation = Utility.randomFloatInRange(-180.0f, 180.0f);
                        if (this.isNuke) {
                            trailEffect.scaleFrom = 0.5f;
                            trailEffect.scaleTo = 2.1f;
                        }
                    } else {
                        // 水下拖尾。
                        trailEffect.stripIndex = 9;
                        trailEffect.frameIndex = 1;
                        trailEffect.drawLayer = (short) 1;
                        trailEffect.fadeIn = true;
                        trailEffect.alpha = 0.5f;
                        trailEffect.lifeMax = 60.0f;
                        trailEffect.lifeTimer = 60.0f;
                        trailEffect.velocityY = 0.1f;
                    }
                }
            }
        }
        // 阶段 14：命中判定。
        if (!this.hasHit) {
            boolean willHit = false;
            BaseUnit hitTarget = null;
            boolean hitTerrain = false;
            // 命中半径：建筑略小，强护盾目标略大。
            float hitRadius = 6.0f;
            if (targetIsBuilding) {
                hitRadius = targetRadius * 0.8f;
                if (hitRadius < 6.0f) {
                    hitRadius = 6.0f;
                }
            }
            if (targetHasStrongShield) {
                hitRadius = targetRadius * 1.1f;
            }
            // 垂直容差随本帧垂直位移放大。
            float hitAltitudeTolerance = 3.0f;
            if (this.velocityZ != 0.0f || template.G != 0.0f) {
                hitAltitudeTolerance = 3.0f + Utility.abs(this.velocityZ * delta) + Utility.abs(template.G * delta);
            }
            if (distanceSqToTarget < hitRadius * hitRadius && Utility.abs(altitudeDelta) < hitAltitudeTolerance) {
                willHit = true;
                hitTarget = this.targetUnit;
            }
            if (this.isInstantHit) {
                willHit = true;
                hitTarget = this.targetUnit;
            }
            if (this.explodesOnTimerEnd && this.lifeTimer == 0.0f) {
                willHit = true;
            }
            // 区域伤害弹体：搜索范围内第一个地面单位作为命中点。
            if (this.isAreaDamage) {
                float areaSearchRadius = this.explosionSearchRadius + 50.0f;
                BaseUnit[] unitsSnapshot = BaseUnit.bE.a();
                int unitCount = BaseUnit.bE.size();
                for (int index = 0; index < unitCount; index++) {
                    BaseUnit candidateUnit = unitsSnapshot[index];
                    if (candidateUnit.posX + areaSearchRadius > this.posX && candidateUnit.posX - areaSearchRadius < this.posX && candidateUnit.posY + areaSearchRadius > this.posY && candidateUnit.posY - areaSearchRadius < this.posY && candidateUnit.isAlive && !candidateUnit.isFlying() && candidateUnit.transportContainer == null) {
                        float candidateDistanceSq = Utility.distanceSq(this.posX, this.posY, candidateUnit.posX, candidateUnit.posY);
                        float candidateHitRadius = this.explosionSearchRadius + candidateUnit.radius;
                        if (candidateDistanceSq < candidateHitRadius * candidateHitRadius) {
                            willHit = true;
                            hitTarget = candidateUnit;
                        }
                    }
                }
            }
            // 地形碰撞。
            if (this.collidesWithTerrain) {
                gameEngine.tileMap.setCursorTileIndexFromWorldPoint(this.posX, this.posY);
                if (gameEngine.pathfindingEngine.isTileBlockedForMovement(UnitMovementType.HOVER, gameEngine.tileMap.cursorTileX, gameEngine.tileMap.cursorTileY)) {
                    willHit = true;
                    hitTerrain = true;
                }
            }
            // 弹道弹落地或命中时点亮视野。
            if (this.revealsFog && (((this.isBallistic && ballisticDescending && this.posZ < 30.0f) || willHit) && this.sourceUnit != null)) {
                this.revealsFog = false;
                FogRevealer fogRevealer = new FogRevealer(false);
                fogRevealer.posX = this.posX;
                fogRevealer.posY = this.posY;
                fogRevealer.setUnitTeam(this.sourceUnit.team);
                fogRevealer.sightRange = 15;
                fogRevealer.lifeTimer = 360.0f;
                PlayerTeam.hideUnit(fogRevealer);
            }
            if (willHit) {
                // 阶段 15：记录命中点；即时命中弹体直接对齐目标。
                this.hasHit = true;
                this.hitX = this.posX;
                this.hitY = this.posY;
                this.hitZ = this.posZ;
                if (this.isInstantHit) {
                    if (this.fliesToPosition) {
                        this.hitX = this.targetX;
                        this.hitY = this.targetY;
                        this.hitZ = 0.0f;
                    }
                    if (this.targetUnit != null) {
                        this.hitX = this.targetUnit.posX + this.trackOffsetX;
                        this.hitY = this.targetUnit.posY + this.trackOffsetY;
                        this.hitZ = this.targetUnit.posZ;
                    }
                }
                if (!this.persistsAfterExplosion && !this.renderJitter && !template.X) {
                    this.hasExploded = false;
                }
                // 阶段 16：命中特效（护盾专用特效优先，其次目标专属，再退回默认）。
                boolean targetHasShield = false;
                if (this.targetUnit != null) {
                    targetHasShield = this.targetUnit.shield > 10.0f;
                }
                CustomUnitSpawnList hitEffectSpawn = template.explodeEffect;
                if (targetHasShield) {
                    hitEffectSpawn = template.explodeEffectOnShield;
                }
                if (this.targetUnit != null && (targetSpecificHitEffect = template.a(this.targetUnit)) != null) {
                    hitEffectSpawn = targetSpecificHitEffect;
                }
                float rayDirectionX = Utility.fastCos(flightAngle);
                float rayDirectionY = Utility.fastSin(flightAngle);
                float hitEffectX = this.hitX;
                float hitEffectY = this.hitY;
                float hitEffectZ = this.hitZ;
                boolean emitHitEffect = true;
                if (DamageRegistry.isRayDamage(template)) {
                    float[] impact = DamageRegistry.rayDamageImpactPoint(this, this.targetUnit, rayDirectionX, rayDirectionY);
                    if (impact != null) {
                        hitEffectX = impact[0];
                        hitEffectY = impact[1];
                        hitEffectZ = impact[2];
                    } else if (DamageRegistry.suppressesPrimaryHitEffect(this, this.targetUnit, rayDirectionX, rayDirectionY)) {
                        emitHitEffect = false;
                    }
                }
                if (hitEffectSpawn != null && emitHitEffect) {
                    hitEffectSpawn.spawn(hitEffectX, hitEffectY, hitEffectZ, this.renderAngle, this.targetUnit);
                }
                // 阶段 17：爆炸时生成子弹/单位，或卸下运输单位。
                if (template.spawnProjectilesOnExplode != null) {
                    template.spawnProjectilesOnExplode.a(this.posX, this.posY, this.posZ, this.angle, this.sourceUnit, null, false, this.depth + 1, this, this.targetUnit);
                }
                if (template.spawnUnit != null && this.sourceUnit != null) {
                    template.spawnUnit.a(this.hitX, this.hitY, 0.0f, this.angle, this.sourceUnit.team, false, this.sourceUnit);
                }
                if (template.unloadUpToXUnitsFromSource > 0 && this.sourceUnit != null && (this.sourceUnit instanceof CustomUnit)) {
                    CustomUnit carrier = (CustomUnit) this.sourceUnit;
                    for (int index = 0; index < template.unloadUpToXUnitsFromSource; index++) {
                        if (carrier.transportedUnits != null && carrier.transportedUnits.size() > 0) {
                            BaseUnit unloadedUnit = (BaseUnit) carrier.transportedUnits.remove(carrier.transportedUnits.size() - 1);
                            GameViewUtils.unloadUnit(unloadedUnit, carrier);
                            unloadedUnit.posX = this.hitX;
                            unloadedUnit.posY = this.hitY;
                            unloadedUnit.rotationSpeed = this.angle;
                            unloadedUnit.velocityY = 0.0f;
                            unloadedUnit.velocityX = 0.0f;
                            unloadedUnit.worldX = 0.0f;
                            unloadedUnit.worldY = 0.0f;
                            if (unloadedUnit instanceof OrderableUnit) {
                                OrderableUnit orderableUnit = (OrderableUnit) unloadedUnit;
                                orderableUnit.clearAllWaypoints();
                                orderableUnit.setTurretBaseAngle(unloadedUnit.rotationSpeed);
                                if (unloadedUnit instanceof CustomUnit) {
                                    ((CustomUnit) unloadedUnit).refreshDrawLayer();
                                }
                            }
                            carrier.unloadTransportedUnit(unloadedUnit);
                        }
                    }
                }
                if (template.teleportSource && this.sourceUnit != null) {
                    this.sourceUnit.f(this.hitX, this.hitY);
                }
                // 阶段 18：主目标伤害（光束按每帧分摊，射线伤害对副目标传播）。
                if (!hitTerrain && hitTarget != null) {
                    DamageRegistry.applyRayDamageToSecondaryTargets(
                            this,
                            rayDirectionX,
                            rayDirectionY,
                            secondaryTarget -> a(
                                    this.sourceUnit,
                                    secondaryTarget,
                                    template.a(secondaryTarget, this.damage, false),
                                    this,
                                    false
                            ),
                            (effectTarget, effectX, effectY, effectZ) -> {
                                CustomUnitSpawnList secondaryEffect = template.a(effectTarget);
                                if (secondaryEffect == null) {
                                    secondaryEffect = template.explodeEffect;
                                }
                                if (secondaryEffect != null) {
                                    secondaryEffect.spawn(effectX, effectY, effectZ, this.renderAngle, effectTarget);
                                }
                            }
                    );
                    if (this.isBeam) {
                        this.hasHit = false;
                        float beamDamage = (this.damage / 60.0f) * delta * e();
                        if (this.explosionRadius == 0.0f) {
                            a(hitTarget);
                        }
                        a(this.sourceUnit, hitTarget, template.a(hitTarget, beamDamage, true), this, false);
                    } else {
                        if (this.explosionRadius == 0.0f) {
                            a(hitTarget);
                        }
                        a(this.sourceUnit, hitTarget, template.a(hitTarget, this.damage, false), this, false);
                    }
                }
                // 阶段 19：子母弹命中后结束父弹。
                if (this.parentProjectile != null) {
                    if (template.killParentOnHit) {
                        this.parentProjectile.lifeTimer = 0.0f;
                    } else {
                        this.parentProjectile.b();
                    }
                    remove();
                }
                // 阶段 20：爆炸视觉（默认大爆炸/小爆炸，或核弹的多层光效）。
                if (!this.isBeam) {
                    boolean playDefaultExplosion = true;
                    if (this.targetUnit != null && this.targetUnit.shield > 10.0f) {
                        playDefaultExplosion = false;
                        if (template.explodeEffectOnShield == null && (shieldHitPuff = gameEngine.effectManager.createSmallExplosionInternal(this.hitX, this.hitY, this.hitZ, -1127220)) != null) {
                            shieldHitPuff.lifeTimer = 10.0f;
                            shieldHitPuff.scaleTo = 0.5f;
                            if (this.isSmallExplosion) {
                                shieldHitPuff.lifeTimer = 25.0f;
                                shieldHitPuff.scaleTo = 1.0f;
                            }
                            shieldHitPuff.drawLayer = (short) 2;
                            shieldHitPuff.lifeMax = shieldHitPuff.lifeTimer;
                        }
                    }
                    if (this.spawnEmitterOnHit) {
                        playDefaultExplosion = false;
                        EffectEmitter.createAlternateFireEmitter(this.posX, this.posY).duration = 21.0f;
                    }
                    if (playDefaultExplosion) {
                        if (!this.isSmallExplosion) {
                            if (template.explodeEffect == null) {
                                gameEngine.effectManager.createLargeExplosion(this.hitX, this.hitY, this.hitZ);
                            }
                        } else if (template.explodeEffect == null) {
                            if (this.explosionRadius > 10.0f && (smallHitPuff = gameEngine.effectManager.createSmallExplosionInternal(this.hitX, this.hitY, this.hitZ, 0)) != null) {
                                smallHitPuff.scaleTo = this.explosionRadius / 25.0f;
                                smallHitPuff.alpha = 0.7f;
                                if (this.hitZ > 5.0f) {
                                    smallHitPuff.drawLayer = (short) 2;
                                }
                            }
                            gameEngine.effectManager.createSmallExplosion(this.hitX, this.hitY, this.hitZ);
                            if (this.playsHitSound && !this.isNuke) {
                                gameEngine.soundEngine.playSoundAt(SoundEngine.missileHitSound, 0.5f, 1.0f + Utility.randomFloatInRange(-0.06f, 0.06f), this.hitX, this.hitY);
                            }
                        }
                        if (this.isNuke && template.explodeEffect == null) {
                            // 核弹：闪光、冲击波、烟雾与火堆分段延迟生成。
                            gameEngine.soundEngine.playSoundAt(SoundEngine.nukeExplodeSound, 1.6f, 0.7f, this.hitX, this.hitY);
                            gameEngine.effectManager.setOverrideEffectQuality(EffectQuality.critical);
                            Effect lightEffect1 = gameEngine.effectManager.createLightEffect(this.hitX, this.hitY, this.posZ, ArgbColor.a(255, 255, 255, 255));
                            if (lightEffect1 != null) {
                                lightEffect1.scaleFrom = 14.0f;
                                lightEffect1.scaleTo = 8.0f;
                                lightEffect1.alpha = 0.9f;
                                lightEffect1.lifeTimer = 35.0f;
                                lightEffect1.lifeMax = lightEffect1.lifeTimer;
                                lightEffect1.fadeIn = true;
                            }
                            gameEngine.effectManager.setOverrideEffectQuality(EffectQuality.critical);
                            Effect fireball = gameEngine.effectManager.createSmallExplosion(this.hitX, this.hitY, this.hitZ, -1127220);
                            if (fireball != null) {
                                fireball.scaleFrom = 1.5f;
                                fireball.scaleTo = 3.0f;
                                fireball.drawLayer = (short) 2;
                                fireball.lifeTimer = 20.0f;
                                fireball.lifeMax = fireball.lifeTimer;
                                fireball.delayedStartTimer = 0.0f;
                            }
                            gameEngine.effectManager.setOverrideEffectQuality(EffectQuality.critical);
                            Effect expandingBlast = gameEngine.effectManager.createSmallExplosion(this.hitX, this.hitY, this.hitZ, -1127220);
                            if (expandingBlast != null) {
                                expandingBlast.scaleFrom = 0.2f;
                                expandingBlast.scaleTo = 5.0f;
                                expandingBlast.drawLayer = (short) 2;
                                expandingBlast.lifeTimer = 65.0f;
                                expandingBlast.lifeMax = expandingBlast.lifeTimer;
                                expandingBlast.delayedStartTimer = 0.0f;
                            }
                            gameEngine.effectManager.setOverrideEffectQuality(EffectQuality.critical);
                            Effect lightEffect2 = gameEngine.effectManager.createLightEffect(this.hitX, this.hitY, this.posZ, ArgbColor.a(255, 255, 255, 255));
                            if (lightEffect2 != null) {
                                lightEffect2.scaleFrom = 3.0f;
                                lightEffect2.scaleTo = 6.0f;
                                lightEffect2.alpha = 0.9f;
                                lightEffect2.lifeTimer = 290.0f;
                                lightEffect2.lifeMax = lightEffect2.lifeTimer;
                            }
                            gameEngine.effectManager.setOverrideEffectQuality(EffectQuality.critical);
                            Effect lightEffect3 = gameEngine.effectManager.createLightEffect(this.hitX, this.hitY, this.posZ, ArgbColor.a(255, 255, 244, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_DATA_SERVICE));
                            if (lightEffect3 != null) {
                                lightEffect3.scaleFrom = 2.0f;
                                lightEffect3.scaleTo = 6.0f;
                                lightEffect3.alpha = 0.5f;
                                lightEffect3.lifeTimer = 370.0f;
                                lightEffect3.lifeMax = lightEffect3.lifeTimer;
                                lightEffect3.delayedStartTimer = 10.0f;
                            }
                            for (int index = 0; index < 1; index++) {
                                gameEngine.effectManager.setOverrideEffectQuality(EffectQuality.critical);
                                Effect lightEffect4 = gameEngine.effectManager.createLightEffect(this.hitX, this.hitY, this.posZ, ArgbColor.a(255, 255, 244, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_DATA_SERVICE));
                                if (lightEffect4 != null) {
                                    lightEffect4.scaleFrom = 0.2f;
                                    lightEffect4.scaleTo = 9.0f;
                                    lightEffect4.alpha = 0.7f;
                                    lightEffect4.lifeTimer = 210.0f;
                                    lightEffect4.lifeMax = lightEffect4.lifeTimer;
                                    lightEffect4.delayedStartTimer = 20 + (index * 110);
                                }
                            }
                            gameEngine.effectManager.setOverrideEffectQuality(EffectQuality.critical);
                            Effect lightEffect5 = gameEngine.effectManager.createLightEffect(this.hitX, this.hitY, this.posZ, ArgbColor.a(255, 255, 255, 255));
                            if (lightEffect5 != null) {
                                lightEffect5.scaleFrom = 3.0f;
                                lightEffect5.scaleTo = 4.0f;
                                lightEffect5.alpha = 0.2f;
                                lightEffect5.lifeTimer = 870.0f;
                                lightEffect5.lifeMax = lightEffect5.lifeTimer;
                                lightEffect5.fadeIn = true;
                                lightEffect5.delayedStartTimer = 70.0f;
                            }
                            gameEngine.effectManager.setOverrideEffectQuality(EffectQuality.critical);
                            Effect lightEffect6 = gameEngine.effectManager.createLightEffect(this.hitX, this.hitY, this.posZ, ArgbColor.a(255, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_3D_MODE, 255, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_SATELLITE_CS));
                            if (lightEffect6 != null) {
                                lightEffect6.scaleFrom = 4.0f;
                                lightEffect6.scaleTo = 1.0f;
                                lightEffect6.alpha = 0.9f;
                                lightEffect6.lifeTimer = 320.0f;
                                lightEffect6.lifeMax = lightEffect6.lifeTimer;
                            }
                            gameEngine.effectManager.setOverrideEffectQuality(EffectQuality.critical);
                            Effect lightEffect7 = gameEngine.effectManager.createLightEffect(this.hitX, this.hitY, this.posZ, ArgbColor.a(255, 255, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_ANTENNA_CABLE, 129));
                            if (lightEffect7 != null) {
                                lightEffect7.scaleFrom = 2.0f;
                                lightEffect7.scaleTo = 1.0f;
                                lightEffect7.alpha = 1.0f;
                                lightEffect7.lifeTimer = 340.0f;
                                lightEffect7.lifeMax = lightEffect7.lifeTimer;
                                lightEffect7.fadeOut = true;
                                lightEffect7.fadeDuration = 20.0f;
                            }
                            gameEngine.effectManager.setOverrideEffectQuality(EffectQuality.critical);
                            Effect lightEffect8 = gameEngine.effectManager.createLightEffect(this.hitX, this.hitY, this.posZ, ArgbColor.a(245, 255, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_AVR_INPUT, 110));
                            if (lightEffect8 != null) {
                                lightEffect8.scaleFrom = 1.5f;
                                lightEffect8.scaleTo = 1.5f;
                                lightEffect8.alpha = 0.3f;
                                lightEffect8.lifeTimer = 1340.0f;
                                lightEffect8.lifeMax = lightEffect8.lifeTimer;
                                lightEffect8.fadeOut = true;
                                lightEffect8.fadeDuration = 40.0f;
                                lightEffect8.delayedStartTimer = 140.0f;
                            }
                            for (int index = 0; index < 4; index++) {
                                gameEngine.effectManager.setOverrideEffectQuality(EffectQuality.critical);
                                Effect lightEffect9 = gameEngine.effectManager.createLightEffect(this.hitX, this.hitY, this.posZ, ArgbColor.a(SlickToAndroidKeycodes.AndroidCodes.KEYCODE_PAIRING, 255, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_ANTENNA_CABLE, 129));
                                if (lightEffect9 != null) {
                                    lightEffect9.scaleFrom = 1.5f;
                                    lightEffect9.scaleTo = 1.4f;
                                    lightEffect9.alpha = 1.3f;
                                    lightEffect9.lifeTimer = 340.0f;
                                    lightEffect9.lifeMax = lightEffect9.lifeTimer;
                                    lightEffect9.velocityY = -0.29f;
                                    lightEffect9.fadeOut = true;
                                    lightEffect9.fadeDuration = 50.0f;
                                    lightEffect9.delayedStartTimer = 30 + (index * 40);
                                }
                            }
                            for (int index = 0; index < 2; index++) {
                                gameEngine.effectManager.setOverrideEffectQuality(EffectQuality.critical);
                                Effect lightEffect10 = gameEngine.effectManager.createLightEffect(this.hitX, this.hitY, this.posZ, ArgbColor.a(SlickToAndroidKeycodes.AndroidCodes.KEYCODE_PROG_YELLOW, 255, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_ANTENNA_CABLE, 129));
                                if (lightEffect10 != null) {
                                    lightEffect10.scaleFrom = 1.3f;
                                    lightEffect10.scaleTo = 1.0f;
                                    lightEffect10.alpha = 1.0f;
                                    lightEffect10.lifeTimer = 340.0f;
                                    lightEffect10.lifeMax = lightEffect10.lifeTimer;
                                    lightEffect10.velocityY = -0.14f;
                                    lightEffect10.fadeOut = true;
                                    lightEffect10.fadeDuration = 50.0f;
                                    lightEffect10.delayedStartTimer = 70 + (index * 70);
                                }
                            }
                            for (int index = 0; index < 4; index++) {
                                gameEngine.effectManager.setOverrideEffectQuality(EffectQuality.critical);
                                Effect lightEffect11 = gameEngine.effectManager.createLightEffect(this.hitX, this.hitY - 30.0f, this.posZ, -16711936);
                                if (lightEffect11 != null) {
                                    lightEffect11.scaleFrom = 1.5f;
                                    lightEffect11.scaleTo = 2.6f;
                                    lightEffect11.alpha = 1.3f;
                                    lightEffect11.lifeTimer = 510.0f;
                                    lightEffect11.lifeMax = lightEffect11.lifeTimer;
                                    lightEffect11.velocityY = -0.2f;
                                    lightEffect11.fadeOut = true;
                                    lightEffect11.fadeDuration = 50.0f;
                                    lightEffect11.lightingColorFilter = null;
                                    lightEffect11.startColor = ArgbColor.a(175, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_TERRESTRIAL_ANALOG, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_TERRESTRIAL_ANALOG, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_TERRESTRIAL_ANALOG);
                                    lightEffect11.delayedStartTimer = 20 + (index * 40);
                                }
                            }
                            for (int index = 0; index < 2; index++) {
                                gameEngine.effectManager.setOverrideEffectQuality(EffectQuality.critical);
                                Effect lightEffect12 = gameEngine.effectManager.createLightEffect(this.hitX, this.hitY - 30.0f, this.posZ, -16711936);
                                if (lightEffect12 != null) {
                                    lightEffect12.scaleFrom = 1.5f;
                                    lightEffect12.scaleTo = 3.8f;
                                    lightEffect12.alpha = 0.8f;
                                    lightEffect12.lifeTimer = 590.0f;
                                    lightEffect12.lifeMax = lightEffect12.lifeTimer;
                                    lightEffect12.velocityY = -0.2f;
                                    lightEffect12.fadeOut = true;
                                    lightEffect12.fadeDuration = 50.0f;
                                    lightEffect12.lightingColorFilter = null;
                                    lightEffect12.startColor = ArgbColor.a(105, 115, 115, 115);
                                    lightEffect12.delayedStartTimer = 20 + (index * 40);
                                }
                            }
                            for (int index = 0; index < 1; index++) {
                                EffectEmitter fireEmitter = EffectEmitter.createDefaultFireEmitter(this.hitX + Utility.getDeterministicRandomFloat(-10.0f, 10.0f, (int) this.objectId), this.hitY + Utility.getDeterministicRandomFloat(-10.0f, 10.0f, ((int) this.objectId) + index));
                                if (fireEmitter != null) {
                                    fireEmitter.startDelay = 200 + (index * 70);
                                    fireEmitter.duration = 980 + (index * 800);
                                }
                            }
                            if (!GameViewUtils.isOverLiquid(this.hitX, this.hitY)) {
                                ScorchMark.a(this.hitX, this.hitY, ExplosionType.nuke);
                            }
                            // 水面冲击波。
                            if (GameEngine.isFancyWaterSupported()) {
                                if (gameEngine.effectManager.shockwaveTexture == null) {
                                    gameEngine.effectManager.shockwaveTexture = gameEngine.renderGraphicsEngine.a(com.corrodinggames.rts.R.drawable.shockwave_normal_256, true);
                                }
                                gameEngine.effectManager.setOverrideEffectQuality(EffectQuality.critical);
                                Effect shockwave = gameEngine.effectManager.createLightEffect(this.hitX, this.hitY, this.posZ, -1);
                                if (shockwave != null && gameEngine.effectManager.shockwaveTexture != null) {
                                    shockwave.template = new EffectTemplate((BuiltInEffectType) null);
                                    shockwave.template.imageStrip = new SpriteSheet();
                                    shockwave.template.imageStrip.singleFrame = true;
                                    shockwave.template.imageStrip.texture = gameEngine.effectManager.shockwaveTexture;
                                    shockwave.template.imageStrip.frameWidth = shockwave.template.imageStrip.texture.m();
                                    shockwave.template.imageStrip.frameHeight = shockwave.template.imageStrip.texture.l();
                                    shockwave.drawLayer = (short) 3;
                                    shockwave.scaleFrom = 0.5f;
                                    shockwave.scaleTo = 3.5f;
                                    shockwave.alpha = 0.5f;
                                    shockwave.lifeTimer = 60.0f;
                                    shockwave.lifeMax = shockwave.lifeTimer;
                                    shockwave.velocityY = -0.2f;
                                    shockwave.fadeOut = true;
                                    shockwave.fadeDuration = 1.0f;
                                    shockwave.lightingColorFilter = null;
                                    shockwave.delayedStartTimer = 0.0f;
                                }
                            }
                        }
                    }
                }
            }
        }
        // 阶段 21：爆炸动画结束（范围伤害按动画进度逐步结算）。
        if (this.hasHit && !this.removalComplete) {
            this.explosionAnimTimer = Utility.moveTowardsZero(this.explosionAnimTimer, delta);
            if (this.trackHitUnits) {
                b(1.0f - (this.explosionAnimTimer / this.explosionAnimDuration));
            }
            if (this.explosionAnimTimer == 0.0f) {
                this.removalComplete = true;
                b(1.0f);
                if (!this.persistsAfterExplosion && !this.renderJitter && !template.X) {
                    remove();
                }
            }
        }
        // 阶段 22：寿命结束（可生成临终子弹）并推进渲染角度。
        this.age += delta;
        if (this.lifeTimer == 0.0f && (!this.hasHit || this.removalComplete)) {
            if (template.spawnProjectilesOnEndOfLife != null) {
                template.spawnProjectilesOnEndOfLife.a(this.posX, this.posY, this.posZ, this.angle, this.sourceUnit, null, false, this.depth + 1, this, null);
            }
            remove();
        }
        if (!this.angleInitialized) {
            this.renderAngle = desiredRenderAngle;
            this.angleInitialized = true;
        }
        this.renderAngle += Utility.rotateTowardsAngle(this.renderAngle, desiredRenderAngle, 12.0f * delta);
    }


    public void b(float areaScale) {
        // 阶段 1：判断是否需要范围伤害（模板声明或运行时参数具备）。
        boolean hasAreaEffect = false;
        if (this.template.noExplosion) {
            return;
        }
        if (this.template.hasSplashDamage) {
            hasAreaEffect = true;
        }
        if (!hasAreaEffect) {
            if (this.splashDamage != 0.0f && this.explosionRadius > 0.0f) {
                hasAreaEffect = true;
            }
            if ((this.pushForce != 0.0f || this.pushBase != 0.0f) && this.explosionRadius > 0.0f) {
                hasAreaEffect = true;
            }
        }
        if (!hasAreaEffect) {
            return;
        }
        // 阶段 2：按爆炸半径搜索，splashRadiusBonus 额外放宽 150。
        float blastRadius = this.explosionRadius * areaScale;
        float searchRadius = blastRadius;
        if (this.template.splashRadiusBonus) {
            searchRadius += 150.0f;
        }
        GameEngine gameEngine = GameEngine.getInstance();
        bi.clear();
        gameEngine.unitSpatialIndex.b(this.hitX, this.hitY, searchRadius, bi);
        BaseUnit[] nearbyUnits = bi.a();
        int unitCount = bi.size();
        for (int index = 0; index < unitCount; index++) {
            b(nearbyUnits[index], areaScale, blastRadius);
        }
        bi.clear();
    }


    public void b(BaseUnit candidate, float areaScale, float blastRadius) {
        // 阶段 1：模板排除、运输容器内、已命中过的单位直接跳过。
        if (DamageRegistry.excludesAreaDamage(this, candidate)) {
            return;
        }
        if (candidate.transportContainer != null) {
            return;
        }
        if (this.hitUnits != null && this.hitUnits.contains(candidate)) {
            return;
        }
        // 阶段 2：阵营过滤（盟友、仅伤敌、友伤开关）。
        if (this.sourceUnit != null) {
            PlayerTeam sourceTeam = this.sourceUnit.team;
            PlayerTeam candidateTeam = candidate.team;
            if (candidateTeam != sourceTeam && sourceTeam.isSameTeam(candidateTeam)) {
                return;
            }
            if (this.damageEnemiesOnly && !sourceTeam.isEnemyTeam(candidateTeam)) {
                return;
            }
            if (this.noFriendlyFire && sourceTeam.isEnemyTeam(candidateTeam)) {
                return;
            }
        }
        // 阶段 3：高度过滤（水下/空中）。
        if (candidate.posZ < -5.0f && this.hitZ >= -2.0f && !this.canHitSubmerged) {
            return;
        }
        if (this.matchesTargetAltitude) {
            if (candidate.isFlying() != (this.hitZ >= 5.0f)) {
                return;
            }
        } else if (!this.excludesAir && candidate.isFlying()) {
            return;
        }
        // 阶段 4：距离过滤；splashRadiusBonus 时把目标半径计入。
        float distanceSq = Utility.distanceSq(this.hitX, this.hitY, candidate.posX, candidate.posY);
        if (distanceSq > blastRadius * blastRadius && !this.template.splashRadiusBonus) {
            return;
        }
        float distance = (float) StrictMath.sqrt(distanceSq);
        if (this.template.splashRadiusBonus) {
            distance -= candidate.radius;
            if (distance < 0.0f) {
                distance = 0.0f;
            }
        }
        if (distance > blastRadius || distance < this.template.j) {
            return;
        }
        a(areaScale, candidate, distance);
    }


    public void a(float areaScale, BaseUnit candidate, float distance) {
        // 伤害按距离线性衰减，最近处约为 110%，fullSplashDamage 时全额。
        float falloff = (float) (((double) (1.0f - (distance / this.explosionRadius))) + 0.1d);
        if (falloff > 1.0f) {
            falloff = 1.0f;
        }
        if (this.template.fullSplashDamage) {
            falloff = 1.0f;
        }
        float splashDamageAmount = falloff * this.splashDamage;
        a(candidate);
        a(this.sourceUnit, candidate, this.template.a(candidate, splashDamageAmount, true), this, true);
        // 记录已命中单位，避免同一弹体重复计伤。
        if (this.trackHitUnits) {
            if (this.hitUnits == null) {
                this.hitUnits = new FastArrayList();
            }
            this.hitUnits.add(candidate);
        }
    }


    @Override // com.corrodinggames.rts.gameFramework.GameObject
    public boolean a(GameEngine gameEngine) {
        // 弹体本体或（爆炸后仍保留的）目标点可见时绘制。
        if (gameEngine.bufferedVisibleWorldRectF.b(this.posX, this.posY)) {
            return true;
        }
        if ((this.persistsAfterExplosion || this.isBeam || this.template.X) && this.targetUnit != null && gameEngine.bufferedVisibleWorldRectF.b(this.targetUnit.posX, this.targetUnit.posY)) {
            return true;
        }
        return false;
    }


    @Override // com.corrodinggames.rts.gameFramework.GameObject
    public boolean c(float delta) {
        float targetScreenX;
        float targetScreenY;
        float targetScreenZ;
        // 阶段 1：尚未爆炸或仍在初始延迟内不绘制。
        if (!this.hasExploded || this.initialDelay > 0.0f) {
            return false;
        }
        ProjectileTemplate template = this.template;
        GameEngine gameEngine = GameEngine.getInstance();
        GraphicsEngine graphicsEngine = gameEngine.renderGraphicsEngine;
        float selfScreenX = this.posX - gameEngine.viewpointXSnapped;
        float selfScreenY = this.posY - gameEngine.viewpointYSnapped;
        // 目标点优先取追踪单位，否则用固定坐标。
        if (this.targetUnit != null) {
            targetScreenX = this.targetUnit.posX;
            targetScreenY = this.targetUnit.posY;
            targetScreenZ = this.targetUnit.posZ;
        } else {
            targetScreenX = this.targetX;
            targetScreenY = this.targetY;
            targetScreenZ = this.targetZ;
        }
        // 阶段 2：首次绘制前做一次迷雾可见性检查（核弹始终可见）。
        if (!this.visibilityChecked && !this.isNuke) {
            boolean targetVisible = false;
            if (this.isInstantHit) {
                if (this.targetUnit != null) {
                    if (!gameEngine.tileMap.isWorldPointVisibleForTeam(this.targetUnit.posX, this.targetUnit.posY, gameEngine.playerTeam)) {
                        targetVisible = true;
                    }
                } else if (this.hasFixedTarget && !gameEngine.tileMap.isWorldPointVisibleForTeam(this.targetX, this.targetY, gameEngine.playerTeam)) {
                    targetVisible = true;
                }
            }
            if (!gameEngine.tileMap.isWorldPointVisibleForTeam(this.posX, this.posY, gameEngine.playerTeam) && !targetVisible) {
                return false;
            }
            this.visibilityChecked = true;
        }
        // 阶段 3：光束/射线类弹体。
        if (this.isBeam || template.X) {
            if (RenderRegistry.drawProjectile(this, template, gameEngine, targetScreenX, targetScreenY, targetScreenZ)) {
                return true;
            }
            if (template.Y != null) {
                Paint beamPaint = f();
                float scrollOffset = 0.0f;
                if (template.beamImageOffsetRate != 0.0f) {
                    scrollOffset = 0.0f + (template.beamImageOffsetRate * this.age);
                }
                float selfDrawX = this.posX - gameEngine.viewpointXSnapped;
                float selfDrawY = (this.posY - gameEngine.viewpointYSnapped) - this.posZ;
                float targetDrawX = (targetScreenX - gameEngine.viewpointXSnapped) + this.trackOffsetX;
                float targetDrawY = ((targetScreenY - targetScreenZ) - gameEngine.viewpointYSnapped) + this.trackOffsetY;
                float middleX = (targetDrawX + selfDrawX) * 0.5f;
                float middleY = (targetDrawY + selfDrawY) * 0.5f;
                float halfLength = Utility.distance(middleX, middleY, targetDrawX, targetDrawY);
                float beamAngle = Utility.getAngleBetweenPoints(middleX, middleY, targetDrawX, targetDrawY);
                graphicsEngine.k();
                f.a(middleX - template.Y.r, middleY - halfLength, middleX + template.Y.r, middleY + halfLength);
                graphicsEngine.a(beamAngle + 90.0f, middleX, middleY);
                graphicsEngine.a(template.Y, f, beamPaint, 0.0f, scrollOffset, 0, 0);
                graphicsEngine.l();
                if (template.Z != null) {
                    if (template.aa) {
                        graphicsEngine.k();
                        graphicsEngine.a(beamAngle + 90.0f, selfDrawX, selfDrawY);
                        graphicsEngine.a(template.Z, selfDrawX, selfDrawY, beamPaint);
                        graphicsEngine.l();
                    } else {
                        graphicsEngine.a(template.Z, selfDrawX, selfDrawY, beamPaint);
                    }
                }
                if (template.ab != null) {
                    if (template.ac) {
                        graphicsEngine.k();
                        graphicsEngine.a(beamAngle + 90.0f, targetDrawX, targetDrawY);
                        graphicsEngine.a(template.ab, targetDrawX, targetDrawY, beamPaint);
                        graphicsEngine.l();
                        return true;
                    }
                    graphicsEngine.a(template.ab, targetDrawX, targetDrawY, beamPaint);
                    return true;
                }
                return true;
            }
            // 无图集时用多段线模拟光束，越接近寿命末端越亮。
            bf.c((int) (60.0f + (e() * 60.0f)));
            float lineTargetX = (targetScreenX - gameEngine.viewpointXSnapped) + this.trackOffsetX;
            float lineTargetY = ((targetScreenY - targetScreenZ) - gameEngine.viewpointYSnapped) + this.trackOffsetY;
            bf.a(6.0f);
            graphicsEngine.a(this.posX - gameEngine.viewpointXSnapped, (this.posY - gameEngine.viewpointYSnapped) - this.posZ, lineTargetX, lineTargetY, bf);
            bf.a(3.0f);
            graphicsEngine.a(this.posX - gameEngine.viewpointXSnapped, (this.posY - gameEngine.viewpointYSnapped) - this.posZ, lineTargetX, lineTargetY, bf);
            graphicsEngine.a(lineTargetX, lineTargetY, 8.0f, bf);
            graphicsEngine.a(lineTargetX, lineTargetY, 5.0f, bf);
            return true;
        }
        // 阶段 4：爆炸后仍保留的拖尾。
        if (this.persistsAfterExplosion) {
            float persistTargetX = (targetScreenX - gameEngine.viewpointXSnapped) + this.trackOffsetX;
            float persistTargetY = ((targetScreenY - targetScreenZ) - gameEngine.viewpointYSnapped) + this.trackOffsetY;
            bd.b(this.color);
            be.b(this.color);
            be.c((int) (be.f() * 0.5f));
            graphicsEngine.a(this.posX - gameEngine.viewpointXSnapped, (this.posY - gameEngine.viewpointYSnapped) - this.posZ, persistTargetX, persistTargetY, be);
            graphicsEngine.a(this.posX - gameEngine.viewpointXSnapped, (this.posY - gameEngine.viewpointYSnapped) - this.posZ, persistTargetX, persistTargetY, bd);
            graphicsEngine.a(persistTargetX, persistTargetY, 5.0f, bd);
            return true;
        }
        // 阶段 5：抖动拖尾（导弹尾迹），距离越近段数越少。
        if (this.renderJitter) {
            this.jitterTimer = Utility.moveTowardsZero(this.jitterTimer, delta);
            if (this.jitterOffsets == null) {
                this.jitterOffsets = new float[20];
                this.jitterTimer = 0.0f;
            }
            if (this.jitterTimer == 0.0f) {
                this.jitterTimer = 4.0f;
                for (int index = 0; index < this.jitterOffsets.length; index++) {
                    this.jitterOffsets[index] = Utility.randomFloatInRange(-10.0f, 10.0f);
                }
            }
            float jitterStartX = this.posX - gameEngine.viewpointXSnapped;
            float jitterStartY = (this.posY - gameEngine.viewpointYSnapped) - this.posZ;
            float jitterEndX = targetScreenX - gameEngine.viewpointXSnapped;
            float jitterEndY = (targetScreenY - targetScreenZ) - gameEngine.viewpointYSnapped;
            float jitterDistance = Utility.distanceInt(jitterStartX, jitterStartY, jitterEndX, jitterEndY);
            int pointCount = this.jitterOffsets.length;
            if (jitterDistance < 200.0f) {
                pointCount = Utility.max(0, pointCount - 5);
            } else if (jitterDistance < 100.0f) {
                pointCount = Utility.max(0, pointCount - 10);
            }
            float segmentLength = jitterDistance / (pointCount - 1);
            float jitterAngle = Utility.getAngleBetweenPoints(jitterStartX, jitterStartY, jitterEndX, jitterEndY);
            float segmentStartX = jitterStartX;
            float segmentStartY = jitterStartY;
            float dirX = Utility.fastCos(jitterAngle);
            float dirY = Utility.fastSin(jitterAngle);
            for (int index = 0; index < pointCount; index++) {
                float jitterOffset = this.jitterOffsets[index];
                float segmentEndX = jitterStartX + (dirX * index * segmentLength);
                float segmentEndY = jitterStartY + (dirY * index * segmentLength);
                if (index != pointCount - 1) {
                    segmentEndX -= dirY * jitterOffset;
                    segmentEndY += dirX * jitterOffset;
                }
                graphicsEngine.a(segmentStartX, segmentStartY, segmentEndX, segmentEndY, bg);
                segmentStartX = segmentEndX;
                segmentStartY = segmentEndY;
            }
            return true;
        }
        // 阶段 6：图集帧动画弹体。
        if (this.textureFrame != -1) {
            Texture texture = b;
            int frameWidth = 20;
            int frameHeight = 20;
            if (this.textureType == 1) {
                texture = d;
                frameWidth = 60;
                frameHeight = 60;
            } else if (this.textureType == 2) {
                texture = c;
                frameWidth = 20;
                frameHeight = 20;
            }
            // 先画阴影层（模板 C 优先，其次图集帧）。
            if (template.C != null) {
                GameViewUtils.drawRotatedTexture(template.C, selfScreenX, selfScreenY, 0.0f, this.renderAngle, this.renderScale, bc, template.C.p, template.C.q, 0);
            } else if (this.frameIndex != -1 && this.renderShadow) {
                GameViewUtils.drawRotatedTexture(texture, selfScreenX, selfScreenY, 0.0f, this.renderAngle, this.renderScale, bc, frameWidth, frameHeight, this.frameIndex);
            }
            if (template.B != null) {
                texture = template.B;
                frameWidth = template.B.p;
                frameHeight = template.B.q;
            }
            GameViewUtils.drawRotatedTexture(texture, selfScreenX, selfScreenY, this.posZ, this.renderAngle, this.renderScale, f(), frameWidth, frameHeight, this.textureFrame);
            return true;
        }
        // 阶段 7：程序化小圆点弹体（可带光晕）。
        bb.b(this.color);
        if (this.posZ > 0.0f && this.renderShadow) {
            graphicsEngine.a(selfScreenX, selfScreenY, this.renderScale, bc);
        }
        graphicsEngine.a(selfScreenX, selfScreenY - this.posZ, this.renderScale, bb);
        if (this.glowScale > 0.0f) {
            bb.c(bb.f() / 3);
            graphicsEngine.a(selfScreenX, selfScreenY - this.posZ, this.glowScale, bb);
            return true;
        }
        return true;
    }


    @Override // com.corrodinggames.rts.gameFramework.GameObject
    public void a(float f2, boolean z) {
    }

    @Override // com.corrodinggames.rts.gameFramework.GameObject
    public void d(float f2) {
    }

    @Override // com.corrodinggames.rts.gameFramework.GameObject
    public void e(float f2) {
    }

    @Override // com.corrodinggames.rts.gameFramework.GameObject
    public boolean f(float f2) {
        return false;
    }

    public Paint f() {
        Paint paint;
        // 默认颜色复用共享 Paint，其他颜色走缓存或图像着色。
        if (this.color != aq) {
            if (GameEngine.getInstance().renderGraphicsEngine.backendCapabilities().getRequiresImageTintColorFilter()) {
                paint = a(this.color);
            } else {
                paint = bb;
                paint.b(this.color);
            }
        } else {
            paint = ba;
        }
        return paint;
    }


    public GamePaint a(int color) {
        // 每个弹体缓存一份着色 Paint；静态变量缓存最近一次的全局结果。
        if (this.bj != null) {
            return this.bj;
        }
        if (bk != null && bl == color) {
            this.bj = bk;
            return this.bj;
        }
        GamePaint gamePaint = new GamePaint();
        gamePaint.a(new MultiplyAddColorFilter(color, 0));
        gamePaint.b(color);
        bk = gamePaint;
        bl = color;
        this.bj = gamePaint;
        return this.bj;
    }


    public void a(float searchRadius, float forwardOffset, AnimationSet animationSet) {
        GameEngine gameEngine = GameEngine.getInstance();
        if (this.sourceUnit == null) {
            GameEngine.logColored("Projectile: cannot Retarget: source==null");
            return;
        }
        // 阶段 1：以弹体前方 forwardOffset 处为圆心搜索。
        float searchX = this.posX + (Utility.fastCos(this.angle) * forwardOffset);
        float searchY = this.posY + (Utility.fastSin(this.angle) * forwardOffset);
        float searchRadiusSq = searchRadius * searchRadius;
        float bestDistanceSq = -1.0f;
        OrderableUnit orderer = null;
        BaseUnit currentTarget = null;
        if (this.sourceUnit instanceof OrderableUnit) {
            orderer = (OrderableUnit) this.sourceUnit;
            currentTarget = orderer.getCommandOrAttackTarget();
        }
        for (BaseUnit candidate : gameEngine.unitSpatialIndex.a(searchX, searchY, searchRadius)) {
            if (this.sourceUnit.team != candidate.team) {
                // 阶段 2：敌对且可命中，满足科技层与标签过滤。
                boolean canHit = true;
                if (orderer != null) {
                    canHit = orderer.isValidPassiveTarget(candidate, true);
                }
                if (canHit && this.techLevel >= 0 && orderer != null && this.techLevel < orderer.getTechLevel() && !orderer.a((int) this.techLevel, candidate, true, false)) {
                    canHit = false;
                }
                if (animationSet != null && !AnimationTag.a(animationSet, candidate.getTags())) {
                    canHit = false;
                }
                if (canHit) {
                    // 阶段 3：取范围内最近目标；指挥官当前目标优先。
                    float distanceSq = Utility.distanceSq(searchX, searchY, candidate.posX, candidate.posY);
                    boolean isBetterCandidate = false;
                    if (bestDistanceSq == -1.0f || distanceSq < bestDistanceSq) {
                        isBetterCandidate = true;
                    }
                    if (currentTarget == candidate) {
                        isBetterCandidate = true;
                    }
                    if (isBetterCandidate && distanceSq < searchRadiusSq) {
                        bestDistanceSq = distanceSq;
                        this.targetUnit = candidate;
                    }
                }
            }
        }
    }

}
