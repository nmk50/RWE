package com.corrodinggames.rts.game.units;

import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.Projectile;
import com.corrodinggames.rts.game.map.MapLoadException;
import com.corrodinggames.rts.game.map.TileMap;
import com.corrodinggames.rts.game.units.actions.AbstractUnitAction;
import com.corrodinggames.rts.game.units.actions.ActionId;
import com.corrodinggames.rts.game.units.air.AirUnit;
import com.corrodinggames.rts.game.units.buildings.BaseBuilding;
import com.corrodinggames.rts.game.units.buildings.LaserDefense;
import com.corrodinggames.rts.game.units.buildings.RepairBay;
import com.corrodinggames.rts.game.units.custom.AnimationSet;
import com.corrodinggames.rts.game.units.custom.AnimationTag;
import com.corrodinggames.rts.game.units.custom.CustomUnitConfig;
import com.corrodinggames.rts.game.units.custom.UnitEventType;
import com.corrodinggames.rts.game.units.custom.condition.StoredResources;
import com.corrodinggames.rts.game.units.custom.condition.resources.Resource;
import com.corrodinggames.rts.game.units.custom.hooks.AttachmentSlotDefinition;
import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.game.units.custom.price.UnitPrice;
import com.corrodinggames.rts.game.units.custom.tracking.AnimationTrackingManager;
import com.corrodinggames.rts.game.units.land.BuilderUnit;
import com.corrodinggames.rts.game.units.land.HoverLandUnit;
import com.corrodinggames.rts.game.units.land.LandUnit;
import com.corrodinggames.rts.game.units.sea.WaterUnit;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.SizedObject;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.effects.*;
import com.corrodinggames.rts.gameFramework.graphics.GamePaint;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import com.corrodinggames.rts.gameFramework.network.GameInputStream;
import com.corrodinggames.rts.gameFramework.network.GameOutputStream;
import com.corrodinggames.rts.gameFramework.utility.*;
import io.github.rwx.geometry.Point;
import io.github.rwx.geometry.PointF;
import io.github.rwx.geometry.Rect;
import io.github.rwx.geometry.RectF;
import io.github.rwx.render.canvas.ArgbColor;
import io.github.rwx.render.canvas.MultiplyAddColorFilter;
import io.github.rwx.render.canvas.Paint;

import java.io.IOException;
import java.util.*;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.am */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/am.class */
/**
 * 所有单位的抽象基类：建筑、地面/空中/水面单位、自定义单位都继承它。
 *
 * <p>核心职责：
 * <ul>
 *   <li><b>生命周期</b>：构造时登记到全局列表 {@link #bE}，死亡/移除时依次调用
 *       {@code markDeadAndCleanup()} → {@code remove()} → {@code onRemovedFromGame()}；</li>
 *   <li><b>原型缓存</b>：{@code bF/bG/bH} 分别保存炮塔、攻击、建筑占位原型，避免重复创建；</li>
 *   <li><b>传送事务</b>：{@link #pendingPortalTransfer} 非空时禁止常规更新/受伤/换队，
 *       防止跨地图传送期间状态被并发修改；</li>
 *   <li><b>战斗与移动</b>：生命/护盾/能量、目标、碰撞分组、移动层、寻路目标；</li>
 *   <li><b>可见性</b>：按队伍战争迷雾判断是否可绘制。</li>
 * </ul>
 *
 * <p>坐标使用世界像素，{@link #radius} 参与碰撞与绘制；{@link #posX}/{@link #posY}
 * 来自父类 {@link SizedObject}。字段名中的短名是反编译保留的公开 API，不要随意重命名。
 */
public abstract class BaseUnit extends SizedObject {
    public float br;
    public int bs;

    /* JADX INFO: renamed from: bt */
    public BaseUnit unitTarget1;

    /**
     * Derived from versioned linked-world snapshot metadata; never borrowed gameplay flags.
     */
    public String pendingPortalTransfer;

    public final boolean isTransferUnavailable() {
        return this.pendingPortalTransfer != null || this.isDestroyed;
    }

    public final void freezeForTransfer(String transaction) {
        if (transaction.equals(this.pendingPortalTransfer)) return;
        if (this.pendingPortalTransfer != null || this.isDestroyed)
            throw new IllegalStateException("Unit already pending transfer");
        this.pendingPortalTransfer = transaction;
        if (this.isHidden && this.team != null) {
            this.team.teamStatistics.b(this);
            this.isHidden = false;
        }
        bE.remove(this);
        a.queueRemove(this);
        GameEngine engine = GameEngine.getInstance();
        engine.unitSpatialIndex.a(this);
        if (engine.gameUI != null) engine.gameUI.deselectUnit(this);
    }

    public final void restoreAfterTransferRejection(String transaction) {
        if (!transaction.equals(this.pendingPortalTransfer)) return;
        this.pendingPortalTransfer = null;
        if (!bE.contains(this)) bE.add(this);
        a.queueAdd(this);
        if (!this.isHidden && this.team != null) {
            this.team.teamStatistics.a(this);
            this.isHidden = true;
        }
        GameEngine.getInstance().unitSpatialIndex.a(this);
    }

    public final void registerTransferredUnit() {
        registerTransferObject();
        this.isHighlighted = true;
        bE.add(this);
        a.queueAdd(this);
        PlayerTeam.hideUnit(this);
        GameEngine.getInstance().unitSpatialIndex.a(this);
    }

    /**
     * Transfer disposal is deliberately non-polymorphic: no death, unload, refund or removal event.
     */
    public final void discardForTransfer() {
        if (this.isDestroyed) return;
        if (this.isHidden && this.team != null) {
            this.team.teamStatistics.b(this);
            this.isHidden = false;
        }
        this.pendingPortalTransfer = "disposed";
        bE.remove(this);
        a.queueRemove(this);
        GameEngine engine = GameEngine.getInstance();
        engine.unitSpatialIndex.a(this);
        if (engine.gameUI != null) engine.gameUI.deselectUnit(this);
        unregisterTransferObject();
    }

    protected static int rebaseTransferStamp(int stamp, int delta) {
        return stamp == -9999 || stamp == -1 ? stamp : Math.addExact(stamp, delta);
    }

    public void rebaseTransferState(float dx, float dy, int timeDelta) {
        this.posX += dx;
        this.posY += dy;
        rebaseTransferClock(timeDelta);
    }

    /**
     * The caller shares an identity set across all members of a transferred graph.
     */
    public final void rebaseTransferPositionValues(float dx, float dy, Set<BaseUnit> translated) {
        VariableScope.rebaseTransferPlaceholder(this.unitTarget2, dx, dy, translated);
        VariableScope.rebaseTransferPlaceholder(this.unitTarget3, dx, dy, translated);
        if (this.unitVariables != null) this.unitVariables.rebaseTransferPositions(dx, dy, translated);
    }

    public void rebaseTransferClock(int timeDelta) {
        this.unitCreationTime = Math.addExact(this.unitCreationTime, timeDelta);
        this.timeAliveStamp = rebaseTransferStamp(this.timeAliveStamp, timeDelta);
        this.customTimerStamp = rebaseTransferStamp(this.customTimerStamp, timeDelta);
        this.lastConvertedStamp = rebaseTransferStamp(this.lastConvertedStamp, timeDelta);
        this.attachmentStartTimeMillis = rebaseTransferStamp(this.attachmentStartTimeMillis, timeDelta);
        this.bs = rebaseTransferStamp(this.bs, timeDelta);
    }

    /* JADX INFO: renamed from: bu */
    // ---------------------------------------------------------------------
    // 目标、计时器与自定义变量
    // ---------------------------------------------------------------------

    public BaseUnit unitTarget2;

    /* JADX INFO: renamed from: bv */
    public BaseUnit unitTarget3;

    /* JADX INFO: renamed from: bw */
    public VariableScope unitVariables;

    /* JADX INFO: renamed from: bx */
    public UnitPrice price;

    /* JADX INFO: renamed from: by */
    public UnitPrice additionalCost;

    /* JADX INFO: renamed from: bz */
    public int timeAliveStamp;

    /* JADX INFO: renamed from: bA */
    public int customTimerStamp;

    /* JADX INFO: renamed from: bB */
    public int lastConvertedStamp;

    /* JADX INFO: renamed from: bC */
    public int unitCounter;

    /* JADX INFO: renamed from: bD */
    public boolean isVisible;
    // ---------------------------------------------------------------------
    // 全局注册表与原型缓存
    // ---------------------------------------------------------------------

    public static final UnitList bE = new UnitList();
    private static final TransactionalArrayList a = new TransactionalArrayList();
    public static HashMap bF = new HashMap();
    public static HashMap bG = new HashMap();
    public static HashMap bH = new HashMap();
    public static final Paint bI = new GamePaint();
    public static final Paint bJ;
    /* JADX INFO: renamed from: bK */
    static final MultiplyAddColorFilter selectedUnitColorFilter;

    /* JADX INFO: renamed from: bL */
    // ---------------------------------------------------------------------
    // 生命周期与状态标志
    // ---------------------------------------------------------------------

    public boolean isHighlighted;

    /* JADX INFO: renamed from: bM */
    public boolean isActive;

    /* JADX INFO: renamed from: bN */
    public boolean isAIUnit;

    /* JADX INFO: renamed from: bO */
    public boolean isBuilder;

    /* JADX INFO: renamed from: bP */
    public boolean isTargetable;

    /* JADX INFO: renamed from: bQ */
    public BaseUnit targetUnit;

    /* JADX INFO: renamed from: bR */
    public BaseUnit attackTargetUnit;
    public float bS;

    /* JADX INFO: renamed from: bT */
    public boolean isAlive;

    /* JADX INFO: renamed from: bU */
    public int collisionGroup;

    /* JADX INFO: renamed from: bV */
    public boolean isDead;

    /* JADX INFO: renamed from: bW */
    public long unitCreationTime;

    /* JADX INFO: renamed from: bX */
    public PlayerTeam team;

    /* JADX INFO: renamed from: bY */
    public boolean isHidden;

    /* JADX INFO: renamed from: bZ */
    // ---------------------------------------------------------------------
    // 世界变换、移动与碰撞
    // ---------------------------------------------------------------------

    public float worldX;

    /* JADX INFO: renamed from: ca */
    public float worldY;

    /* JADX INFO: renamed from: cb */
    public boolean collisionActive;

    /* JADX INFO: renamed from: cc */
    public float velocityX;

    /* JADX INFO: renamed from: cd */
    public float velocityY;

    /* JADX INFO: renamed from: ce */
    public float direction;

    /* JADX INFO: renamed from: cf */
    public float rotation;

    /* JADX INFO: renamed from: cg */
    public float rotationSpeed;

    /* JADX INFO: renamed from: ch */
    public float targetRotation;

    /* JADX INFO: renamed from: ci */
    public boolean isRotating;

    /* JADX INFO: renamed from: cj */
    public float radius;

    /* JADX INFO: renamed from: ck */
    public float displayRadius;

    /* JADX INFO: renamed from: cl */
    public float spawnExitLockTimer;

    /* JADX INFO: renamed from: cm */
    public float buildProgress;

    /* JADX INFO: renamed from: cn */
    public float paidBuildProgress;

    /* JADX INFO: renamed from: co */
    public boolean isUnitStunned;

    /* JADX INFO: renamed from: cp */
    public boolean isUnitParalyzed;

    /* JADX INFO: renamed from: cq */
    public boolean isUnitInvulnerable;

    /* JADX INFO: renamed from: cr */
    public boolean isUnitUntargetable;

    /* JADX INFO: renamed from: cs */
    public boolean isUnitDisabled;

    /* JADX INFO: renamed from: ct */
    public boolean isUnitCapturable;

    /* JADX INFO: renamed from: cu */
    // ---------------------------------------------------------------------
    // 生命、护盾与能量
    // ---------------------------------------------------------------------

    public float currentHealth;

    /* JADX INFO: renamed from: cv */
    public float maxHealth;

    /* JADX INFO: renamed from: cw */
    public float unitArmor;

    /* JADX INFO: renamed from: cx */
    public float shield;

    /* JADX INFO: renamed from: cy */
    public float unitShieldMax;

    /* JADX INFO: renamed from: cz */
    public float energy;

    /* JADX INFO: renamed from: cA */
    public float unitEnergyMax;

    /* JADX INFO: renamed from: cB */
    public float currentEnergy;
    /* JADX INFO: renamed from: cC */
    public float accumulatedHpChange;

    /* JADX INFO: renamed from: cD */
    public float hpChangeDecayRate;

    /* JADX INFO: renamed from: cE */
    public int ammo;

    /* JADX INFO: renamed from: cF */
    public int unitFlags;

    /* JADX INFO: renamed from: cG */
    // ---------------------------------------------------------------------
    // 选择、运输与挂载
    // ---------------------------------------------------------------------

    public boolean isSelected;

    /* JADX INFO: renamed from: cH */
    public int lastSelectedTick;

    /* JADX INFO: renamed from: cI */
    public boolean wasSelectedBeforeDrag;

    /* JADX INFO: renamed from: cJ */
    public float selectionFlashTimer;

    /* JADX INFO: renamed from: cK */
    public boolean isMoving;

    /* JADX INFO: renamed from: cL */
    public UnitMovementData[] movementLevels;

    /* JADX INFO: renamed from: cM */
    public boolean isUnitTransporting;

    /* JADX INFO: renamed from: cN */
    public BaseUnit transportContainer;

    /* JADX INFO: renamed from: cO */
    public OrderableUnit parentEntity;

    /* JADX INFO: renamed from: cP */
    public AttachmentSlotDefinition attachmentData;

    /* JADX INFO: renamed from: cQ */
    public int attachmentStartTimeMillis;

    /* JADX INFO: renamed from: cR */
    public boolean hasMinimapPosition;

    /* JADX INFO: renamed from: cS */
    public int minimapScreenX;

    /* JADX INFO: renamed from: cT */
    public int minimapScreenY;

    /* JADX INFO: renamed from: cU */
    public int killCount;

    /* JADX INFO: renamed from: cV */
    public float totalDamageDealt;
    // ---------------------------------------------------------------------
    // 绘制、空间索引与特效计时
    // ---------------------------------------------------------------------

    public static final Paint cW;
    public static final Paint cX;
    public static final Paint cY;
    public static final Paint cZ;
    public static final Paint da;
    public static final Paint db;
    public static final Paint dc;
    public static final Paint dd;
    public static final Paint de;
    public static final Paint df;
    public static final Paint dg;
    public static final Paint dh;
    public static final Paint di;
    public static final Paint dj;
    public static final Paint dk;

    /* JADX INFO: renamed from: dl */
    public int spatialIndexTileX;

    /* JADX INFO: renamed from: dm */
    public int spatialIndexTileY;

    /* JADX INFO: renamed from: dn */
    public int spatialIndexTeamId;

    /* JADX INFO: renamed from: do */
    public float damageEffectTimer;

    /* JADX INFO: renamed from: dp */
    public float damageEffectDurationTimer;

    /* JADX INFO: renamed from: dq */
    public float damageEffectTimer2;
    static final RectF dr;
    static Paint ds;
    static Paint dt;
    public static final RectF du;
    public static final Rect dv;
    static final Rect dw;
    static final ArrayList dx;
    static ArrayList dy;

    /* JADX INFO: renamed from: dz */
    // ---------------------------------------------------------------------
    // 单位类型与特效数据
    // ---------------------------------------------------------------------

    public UnitType unitType;
    static final RectF dA;
    static final RectF dB;
    static final Rect dC;
    static final PointF dD;
    static final PointF dE;

    /* JADX INFO: renamed from: dF */
    UnitEffectData[] unitEffects;
    static final PointF dG;

    /* JADX INFO: renamed from: dH */
    StoredResources unitCustomEffects;

    /* JADX INFO: renamed from: dI */
    public AnimationTrackingManager unitCustomComponents;

    /* JADX INFO: renamed from: dJ */
    UnitPrice unitCustomData;

    public abstract UnitMovementType getMovementType();

    public abstract boolean isFlying();

    public abstract boolean isSubmerged();

    /* JADX INFO: renamed from: aj */
    public abstract boolean canUnitAttack();

    /* JADX INFO: renamed from: ak */
    public abstract boolean canMove();

    /* JADX INFO: renamed from: s_ */
    public abstract boolean isVisibleOnScreen();

    /* JADX INFO: renamed from: r */
    public abstract UnitType getUnitType();

    /* JADX INFO: renamed from: l */
    public abstract boolean canAttack();

    protected BaseUnit(boolean z) {
        super(z);
        this.bs = -9999;
        this.unitTarget1 = null;
        this.unitTarget2 = null;
        this.unitTarget3 = null;
        this.timeAliveStamp = -9999;
        this.customTimerStamp = -9999;
        this.lastConvertedStamp = -9999;
        this.isActive = false;
        this.isAIUnit = false;
        this.isBuilder = false;
        this.isTargetable = false;
        this.targetUnit = null;
        this.isAlive = true;
        this.collisionGroup = 1;
        this.isDead = false;
        this.unitCreationTime = 0L;
        this.worldX = 0.0f;
        this.worldY = 0.0f;
        this.collisionActive = false;
        this.velocityX = 0.0f;
        this.velocityY = 0.0f;
        this.direction = 0.0f;
        this.rotation = 0.0f;
        this.buildProgress = 1.0f;
        this.paidBuildProgress = 1.0f;
        this.isUnitStunned = false;
        this.isUnitParalyzed = false;
        this.isUnitInvulnerable = false;
        this.isUnitUntargetable = false;
        this.isUnitDisabled = false;
        this.isUnitCapturable = false;
        this.lastSelectedTick = -9999;
        this.selectionFlashTimer = 0.0f;
        this.isMoving = true;
        this.transportContainer = null;
        this.parentEntity = null;
        this.attachmentData = null;
        this.attachmentStartTimeMillis = -9999;
        this.spatialIndexTileX = -1;
        this.spatialIndexTileY = -1;
        this.spatialIndexTeamId = -99;
        this.damageEffectTimer2 = 70.0f;
        this.unitCustomEffects = new StoredResources();
        this.unitCustomComponents = new AnimationTrackingManager();
        this.unitCustomData = null;
        resetToLevelOne();
        if (!z) {
            this.isHighlighted = true;
            bE.add(this);
            a.queueAdd(this);
        }
        this.timeAliveStamp = GameEngine.getInstance().gameTimeMillis;
        this.unitType = getUnitType();
    }

    /* JADX INFO: renamed from: c */
    /**
     * 取某单位类型的原型实例；找不到时回退到 {@link CustomUnitConfig#instance} 占位原型。
     * 原型只用于读取配置/动画，不应参与实际对局。
     */
    public static BaseUnit getPrototypeForUnitType(UnitType unitType) {
        BaseUnit prototype = (BaseUnit) bG.get(unitType);
        if (prototype == null) {
            if (CustomUnitConfig.instance == null) {
                GameEngine.log("Could not find:" + unitType.getUnitTypeDescriptionShort()
                        + " and missing place holder is null");
                return null;
            }
            prototype = (BaseUnit) bG.get(CustomUnitConfig.instance);
            if (prototype == null) {
                GameEngine.log("name: " + CustomUnitConfig.instance.name);
                GameEngine.log("contains:" + bG.containsKey(CustomUnitConfig.instance));
                for (Object key : bG.keySet()) {
                    GameEngine.log("has:" + ((UnitType) key).getUnitTypeDescriptionShort());
                }
                GameEngine.log("Could not find:" + unitType.getUnitTypeDescriptionShort()
                        + " and missing place holder could not be found");
            }
        }
        return prototype;
    }

    /* JADX INFO: renamed from: a */
    public static Texture getUnitTextureSize(Texture texture) {
        return attackUnit(texture, texture.m(), texture.l());
    }

    /* JADX INFO: renamed from: a */
    public static Texture attackUnit(Texture texture, int i, int i2) {
        Texture textureA = texture.a(i, i2, false);
        texture.x();
        textureA.j();
        int iM = textureA.m();
        int iL = textureA.l();
        for (int i3 = 0; i3 < iM; i3++) {
            for (int i4 = 0; i4 < iL; i4++) {
                textureA.a(i3, i4, ArgbColor.a(ArgbColor.a(texture.a(i3, i4)), 0, 0, 0));
            }
        }
        textureA.p();
        textureA.s();
        texture.y();
        textureA.a("shadow:" + texture.a());
        textureA.n = true;
        return textureA;
    }

    static {
        bI.a(true);
        bI.a(255, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_BUTTON_8, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_BUTTON_8, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_BUTTON_8);
        bJ = new GamePaint();
        bJ.a(true);
        selectedUnitColorFilter = new MultiplyAddColorFilter(ArgbColor.a(255, 255, 255), ArgbColor.a(100, 100, 100));
        bJ.a(255, 255, 255, 255);
        bJ.a(selectedUnitColorFilter);
        cW = new Paint();
        cX = new GamePaint();
        cY = new GamePaint();
        cZ = new GamePaint();
        da = new GamePaint();
        db = new GamePaint();
        dc = new GamePaint();
        dd = new Paint();
        de = new Paint();
        df = new Paint();
        dg = new GamePaint();
        dh = new GamePaint();
        di = new GamePaint();
        dj = new GamePaint();
        dk = new Paint();
        cW.a(Paint.Style.STROKE);
        cW.a(2.0f);
        setPaintTransparent(cW);
        cX.a(SlickToAndroidKeycodes.AndroidCodes.KEYCODE_STB_INPUT, 0, 255, 0);
        cX.a(Paint.Style.STROKE);
        cX.a(2.0f);
        setPaintTransparency(cX, true);
        cY.a(SlickToAndroidKeycodes.AndroidCodes.KEYCODE_STB_INPUT, 0, 255, 0);
        cY.a(Paint.Style.STROKE);
        cY.a(2.0f);
        setPaintTransparent(cY);
        cZ.a(130, 0, 255, 0);
        cZ.a(Paint.Style.STROKE);
        cZ.a(2.0f);
        setPaintTransparent(cZ);
        dd.a(70, 0, 255, 0);
        dd.a(Paint.Style.STROKE);
        dd.a(1.0f);
        setPaintTransparent(dd);
        da.a(SlickToAndroidKeycodes.AndroidCodes.KEYCODE_STB_INPUT, 255, 0, 0);
        da.a(Paint.Style.STROKE);
        da.a(2.0f);
        setPaintTransparent(da);
        de.a(70, 255, 0, 0);
        de.a(Paint.Style.STROKE);
        de.a(1.0f);
        setPaintTransparent(de);
        dc.a(SlickToAndroidKeycodes.AndroidCodes.KEYCODE_STB_INPUT, 255, 255, 0);
        dc.a(Paint.Style.STROKE);
        dc.a(2.0f);
        setPaintTransparent(dc);
        df.a(70, 255, 255, 0);
        df.a(Paint.Style.STROKE);
        df.a(1.0f);
        setPaintTransparent(df);
        db.a(SlickToAndroidKeycodes.AndroidCodes.KEYCODE_STB_INPUT, 255, 255, 255);
        db.a(Paint.Style.STROKE);
        db.a(2.0f);
        setPaintTransparent(db);
        dg.a(90, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_TERRESTRIAL_ANALOG, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_TERRESTRIAL_ANALOG, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_TERRESTRIAL_ANALOG);
        dg.a(Paint.Style.STROKE);
        dg.a(1.0f);
        setPaintTransparent(dg);
        dh.a(100, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_TERRESTRIAL_ANALOG, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_TERRESTRIAL_ANALOG, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_TERRESTRIAL_ANALOG);
        dh.a(Paint.Style.STROKE);
        dh.a(2.0f);
        setPaintTransparent(dh);
        di.a(90, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_TERRESTRIAL_ANALOG, 0, 0);
        di.a(Paint.Style.STROKE);
        di.a(1.0f);
        setPaintTransparent(di);
        dj.a(Paint.Style.STROKE);
        dk.a(Paint.Style.STROKE);
        dr = new RectF();
        ds = new Paint();
        dt = new Paint();
        du = new RectF();
        dv = new Rect();
        dw = new Rect();
        dx = new ArrayList();
        dy = new ArrayList();
        dA = new RectF();
        dB = new RectF();
        dC = new Rect();
        dD = new PointF();
        dE = new PointF();
        dG = new PointF();
    }

    /* JADX INFO: renamed from: bF */
    public static TransactionalArrayList<BaseUnit> getGlobalUnitList() {
        a.commit();
        return a;
    }

    /** 提交全局单位列表的待处理增删（事务式列表的 flush）。 */
    /* JADX INFO: renamed from: bG */
    public static void commitUnitList() {
        a.commit();
    }

    /* JADX INFO: renamed from: bH */
    public static void loadAllUnits() {
        LandUnit.loadTextures();
        BaseBuilding.loadBuildingIcons();
        HoverLandUnit.K();
        WaterUnit.loadTextures();
        AirUnit.loadAirUnitTextures();
        if (GameEngine.getInstance().usesCoreUnitTypes()) {
            for (UnitTypeEnum unitType : EnumSet.allOf(UnitTypeEnum.class)) {
                unitType.abstractMethodB();
            }
        } else {
            BuilderUnit.loadTextures();
            LaserDefense.initializeTextures();
            RepairBay.initializeTextures();
            Tree.b();
        }
        UnitTypeEnum.loadUnitTypeSounds();
    }

    /* JADX INFO: renamed from: bI */
    public boolean isBuildingInstance() {
        return false;
    }

    /* JADX INFO: renamed from: bJ */
    public boolean canBuildUnits() {
        return false;
    }

    /**
     * 为每种核心/自定义单位创建一个冻结原型：移出全局列表、归入 TEAM_ALL、标记瘫痪，
     * 只保留类型数据供查询。
     */
    public static HashMap createUnitTypePrototypeCache() {
        HashMap cache = new HashMap();
        if (GameEngine.getInstance().usesCoreUnitTypes()) {
            for (UnitTypeEnum unitType : EnumSet.allOf(UnitTypeEnum.class)) {
                BaseUnit prototype = unitType.createUnitInstanceWithBoolean(true);
                prototype.remove();
                prototype.setUnitTeam(PlayerTeam.TEAM_ALL);
                prototype.isUnitParalyzed = true;
                cache.put(unitType, prototype);
            }
        }
        for (CustomUnitConfig config : CustomUnitConfig.activeConfigs) {
            BaseUnit prototype = config.createCustomUnit(true);
            prototype.remove();
            prototype.setUnitTeam(PlayerTeam.TEAM_ALL);
            prototype.isUnitParalyzed = true;
            cache.put(config, prototype);
        }
        return cache;
    }

    /* JADX INFO: renamed from: bL */
    public static void rebuildUnitTypePrototypeCaches() {
        bG = createUnitTypePrototypeCache();
        bH = createUnitTypePrototypeCache();
        bF = createUnitTypePrototypeCache();
    }

    /* JADX INFO: renamed from: a */
    public static BaseUnit findTurretPosition(UnitType unitType) {
        return (BaseUnit) bF.get(unitType);
    }

    /* JADX INFO: renamed from: b */
    public static BaseUnit findAttackDamageSource(UnitType unitType) {
        return getPrototypeForUnitType(unitType);
    }

    /** 核心单位类型炮塔配置的哈希，用于检测配置变化并触发缓存重建。 */
    public static int computeTypeHash() {
        int hash = 0;
        if (GameEngine.getInstance().usesCoreUnitTypes()) {
            for (UnitTypeEnum unitType : EnumSet.allOf(UnitTypeEnum.class)) {
                hash = (hash * 31) + findTurretPosition(unitType).computeMassHealthHash();
            }
        }
        return hash;
    }

    /* JADX INFO: renamed from: d */
    public static BaseUnit getBuildingBlockoutUnit(UnitType unitType) {
        BaseUnit baseUnit = (BaseUnit) bH.get(unitType);
        if (baseUnit == null) {
            baseUnit = (BaseUnit) bH.get(CustomUnitConfig.instance);
        }
        return baseUnit;
    }

    @Override
    // com.corrodinggames.rts.gameFramework.PositionedObject, com.corrodinggames.rts.gameFramework.GameObject, com.corrodinggames.rts.gameFramework.Serializable
    public void a(GameOutputStream gameOutputStream) throws IOException {
        gameOutputStream.writeBoolean(this.isActive);
        gameOutputStream.writeUnitIdOrNullBaseUnit(this.targetUnit);
        gameOutputStream.writeUnitIdOrNullBaseUnit(this.attackTargetUnit);
        gameOutputStream.writeFloat(this.bS);
        gameOutputStream.writeBoolean(this.isAlive);
        gameOutputStream.writeBoolean(this.isDead);
        gameOutputStream.writeLong(this.unitCreationTime);
        gameOutputStream.writeTeamIdByte(this.team);
        gameOutputStream.writeFloat(this.worldX);
        gameOutputStream.writeFloat(this.worldY);
        gameOutputStream.writeFloat(this.velocityX);
        gameOutputStream.writeFloat(this.velocityY);
        gameOutputStream.writeFloat(this.rotation);
        gameOutputStream.writeFloat(this.rotationSpeed);
        gameOutputStream.writeFloat(this.radius);
        gameOutputStream.writeFloat(this.displayRadius);
        gameOutputStream.writeFloat(this.spawnExitLockTimer);
        gameOutputStream.writeFloat(this.buildProgress);
        gameOutputStream.writeBoolean(this.isUnitParalyzed);
        gameOutputStream.writeBoolean(this.isUnitDisabled);
        gameOutputStream.writeFloat(this.currentHealth);
        gameOutputStream.writeFloat(this.maxHealth);
        gameOutputStream.writeBoolean(this.isMoving);
        gameOutputStream.writeFloat(this.movementLevels[0].targetX);
        gameOutputStream.writeFloat(this.movementLevels[0].velocityY);
        gameOutputStream.writeUnitIdOrNullBaseUnit(this.transportContainer);
        gameOutputStream.writeByte(26);
        gameOutputStream.writeInt(this.killCount);
        gameOutputStream.writeFloat(this.totalDamageDealt);
        gameOutputStream.writeFloat(this.direction);
        gameOutputStream.writeFloat(this.targetRotation);
        int techLevel = getTechLevel();
        gameOutputStream.writeInt(techLevel);
        for (int i = 0; i < techLevel; i++) {
            UnitMovementData unitMovementData = this.movementLevels[i];
            gameOutputStream.writeFloat(unitMovementData.targetX);
            gameOutputStream.writeFloat(unitMovementData.velocityX);
            gameOutputStream.writeFloat(unitMovementData.velocityY);
            gameOutputStream.writeFloat(unitMovementData.rotation);
            gameOutputStream.writeFloat(unitMovementData.speed);
            gameOutputStream.writeFloat(unitMovementData.shadowOffsetX);
            gameOutputStream.writeFloat(unitMovementData.shadowOffsetY);
            BaseUnit baseUnit = unitMovementData.targetUnit;
            if (baseUnit != null && baseUnit.isDead) {
                baseUnit = null;
            }
            gameOutputStream.writeUnitIdOrNullBaseUnit(baseUnit);
            gameOutputStream.writeBoolean(this.isUnitTransporting);
        }
        gameOutputStream.writeInt(this.bs);
        gameOutputStream.writeFloat(this.shield);
        gameOutputStream.writeFloat(this.unitShieldMax);
        gameOutputStream.writeFloat(this.energy);
        gameOutputStream.writeFloat(this.unitEnergyMax);
        gameOutputStream.writeBoolean(this.isUnitInvulnerable);
        gameOutputStream.writeBoolean(this.isUnitUntargetable);
        gameOutputStream.writeBoolean(this.isUnitCapturable);
        gameOutputStream.writeBoolean(this.isAIUnit);
        gameOutputStream.writeFloat(this.currentEnergy);
        gameOutputStream.writeBoolean(this.isRotating);
        gameOutputStream.writeBoolean(this.unitEffects != null);
        if (this.unitEffects != null) {
            gameOutputStream.writeInt(this.unitEffects.length);
            for (int i2 = 0; i2 < this.unitEffects.length; i2++) {
                UnitEffectData unitEffectData = this.unitEffects[i2];
                gameOutputStream.writeBoolean(unitEffectData.isActive);
                gameOutputStream.writeInt(unitEffectData.unitLevel);
            }
        }
        gameOutputStream.writeFloat(this.unitArmor);
        gameOutputStream.writeUnitIdIfAlive(this.unitTarget1);
        gameOutputStream.writeInt(this.ammo);
        gameOutputStream.writeInt(this.unitFlags);
        gameOutputStream.writeInt(this.timeAliveStamp);
        gameOutputStream.writeInt(this.customTimerStamp);
        gameOutputStream.writeInt(this.lastConvertedStamp);
        gameOutputStream.writeInt(this.unitCounter);
        gameOutputStream.writeBoolean(this.isBuilder);
        gameOutputStream.writeBoolean(this.isTargetable);
        this.unitCustomEffects.write(gameOutputStream);
        this.unitCustomComponents.a(gameOutputStream);
        gameOutputStream.writeUnitIdIfAlive((BaseUnit) this.parentEntity);
        short sA = -1;
        if (this.parentEntity != null && this.attachmentData != null) {
            sA = this.attachmentData.a();
        }
        gameOutputStream.writeShort(sA);
        gameOutputStream.writeInt(this.attachmentStartTimeMillis);
        VariableScope.writeOutUnitOrPlaceholder(gameOutputStream, this.unitTarget2);
        VariableScope.writeOutUnitOrPlaceholder(gameOutputStream, this.unitTarget3);
        VariableScope.writeOut(gameOutputStream, this.unitVariables);
        UnitPrice.writeNullablePrice(gameOutputStream, this.price);
        UnitPrice.writeNullablePrice(gameOutputStream, this.additionalCost);
        gameOutputStream.writeFloat(this.paidBuildProgress);
        super.a(gameOutputStream);
    }

    @Override // com.corrodinggames.rts.gameFramework.PositionedObject, com.corrodinggames.rts.gameFramework.GameObject
    public void a(GameInputStream gameInputStream) throws IOException {
        AttachmentSlotDefinition attachmentSlotDefinitionA;
        this.isActive = gameInputStream.readBoolean();
        this.targetUnit = gameInputStream.readBaseUnit();
        this.attackTargetUnit = gameInputStream.readBaseUnit();
        this.bS = gameInputStream.readFloat();
        this.isAlive = gameInputStream.readBoolean();
        this.isDead = gameInputStream.readBoolean();
        this.unitCreationTime = gameInputStream.readLong();
        setUnitTeam(gameInputStream.readRequiredPlayerTeam());
        this.worldX = gameInputStream.readFloat();
        this.worldY = gameInputStream.readFloat();
        this.velocityX = gameInputStream.readFloat();
        this.velocityY = gameInputStream.readFloat();
        this.rotation = gameInputStream.readFloat();
        this.rotationSpeed = gameInputStream.readFloat();
        gameInputStream.readFloat();
        gameInputStream.readFloat();
        this.spawnExitLockTimer = gameInputStream.readFloat();
        this.buildProgress = gameInputStream.readFloat();
        this.isUnitParalyzed = gameInputStream.readBoolean();
        this.isUnitDisabled = gameInputStream.readBoolean();
        setCurrentHealth(gameInputStream.readFloat());
        this.maxHealth = gameInputStream.readFloat();
        this.isMoving = gameInputStream.readBoolean();
        this.movementLevels[0].targetX = gameInputStream.readFloat();
        this.movementLevels[0].velocityY = gameInputStream.readFloat();
        this.transportContainer = gameInputStream.readBaseUnit();
        byte b = gameInputStream.readByte();
        if (b >= 1) {
            this.killCount = gameInputStream.readInt();
            this.totalDamageDealt = gameInputStream.readFloat();
        }
        if (b >= 2) {
            this.direction = gameInputStream.readFloat();
            this.targetRotation = gameInputStream.readFloat();
            int i = gameInputStream.collectionSize(gameInputStream.readInt());
            setUnitLevel(i);
            for (int i2 = 0; i2 < i; i2++) {
                UnitMovementData unitMovementData = this.movementLevels[i2];
                unitMovementData.targetX = gameInputStream.readFloat();
                unitMovementData.velocityX = gameInputStream.readFloat();
                unitMovementData.velocityY = gameInputStream.readFloat();
                unitMovementData.rotation = gameInputStream.readFloat();
                unitMovementData.speed = gameInputStream.readFloat();
                if (b >= 8) {
                    unitMovementData.shadowOffsetX = gameInputStream.readFloat();
                    unitMovementData.shadowOffsetY = gameInputStream.readFloat();
                    unitMovementData.targetUnit = gameInputStream.readBaseUnit();
                }
                if (b >= 12) {
                    this.isUnitTransporting = gameInputStream.readBoolean();
                }
            }
        }
        if (b >= 3) {
            this.bs = gameInputStream.readInt();
        }
        if (b >= 4) {
            this.shield = gameInputStream.readFloat();
            this.unitShieldMax = gameInputStream.readFloat();
            this.energy = gameInputStream.readFloat();
            this.unitEnergyMax = gameInputStream.readFloat();
        }
        if (b >= 5) {
            this.isUnitInvulnerable = gameInputStream.readBoolean();
            this.isUnitUntargetable = gameInputStream.readBoolean();
        }
        if (b >= 6) {
            this.isUnitCapturable = gameInputStream.readBoolean();
        }
        if (b >= 7) {
            this.isAIUnit = gameInputStream.readBoolean();
        }
        if (b >= 9) {
            this.currentEnergy = gameInputStream.readFloat();
        }
        if (b >= 10) {
            this.isRotating = gameInputStream.readBoolean();
        }
        if (b >= 11 && gameInputStream.readBoolean()) {
            this.unitEffects = new UnitEffectData[gameInputStream.collectionSize(gameInputStream.readInt())];
            for (int i3 = 0; i3 < this.unitEffects.length; i3++) {
                this.unitEffects[i3] = new UnitEffectData();
                UnitEffectData unitEffectData = this.unitEffects[i3];
                unitEffectData.isActive = gameInputStream.readBoolean();
                unitEffectData.unitLevel = gameInputStream.readInt();
            }
        }
        if (b >= 13) {
            this.unitArmor = gameInputStream.readFloat();
        }
        if (b >= 14) {
            this.unitTarget1 = gameInputStream.readBaseUnit();
        }
        if (b >= 15) {
            this.ammo = gameInputStream.readInt();
            this.unitFlags = gameInputStream.readInt();
        }
        if (b >= 16) {
            this.timeAliveStamp = gameInputStream.readInt();
            this.customTimerStamp = gameInputStream.readInt();
            this.lastConvertedStamp = gameInputStream.readInt();
        }
        if (b >= 17) {
            this.unitCounter = gameInputStream.readInt();
        }
        if (b >= 18) {
            this.isBuilder = gameInputStream.readBoolean();
            this.isTargetable = gameInputStream.readBoolean();
        }
        if (b >= 19) {
            this.unitCustomEffects.read(gameInputStream);
            this.unitCustomComponents.a(this, gameInputStream);
        }
        if (b >= 20) {
            OrderableUnit unitEntity = gameInputStream.readOrderableUnit();
            short shortValue = gameInputStream.readShortValue();
            if (shortValue != -1) {
                boolean z = false;
                if (unitEntity != null && (this instanceof OrderableUnit) && (attachmentSlotDefinitionA = unitEntity.a(shortValue)) != null && unitEntity.a((OrderableUnit) this, attachmentSlotDefinitionA)) {
                    z = true;
                }
                if (!z) {
                    markForDeath();
                }
            }
        }
        if (b >= 21) {
            this.attachmentStartTimeMillis = gameInputStream.readInt();
        }
        if (b >= 22) {
            if (b < 24) {
                throw new IOException("extension >=22 but <24");
            }
            this.unitTarget2 = VariableScope.readInUnitOrPlaceholder(gameInputStream);
            this.unitTarget3 = VariableScope.readInUnitOrPlaceholder(gameInputStream);
        }
        if (b >= 23) {
            this.unitVariables = VariableScope.readIn(gameInputStream);
        }
        if (b >= 25) {
            this.price = UnitPrice.a(gameInputStream);
            this.additionalCost = UnitPrice.a(gameInputStream);
        }
        if (b >= 26) {
            this.paidBuildProgress = gameInputStream.readFloat();
        }
        if (this.isDead) {
            GameEngine gameEngine = GameEngine.getInstance();
            bE.remove(this);
            gameEngine.unitSpatialIndex.a(this);
        }
        super.a(gameInputStream);
    }

    @Override // com.corrodinggames.rts.gameFramework.SizedObject, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: a */
    public void remove() {
        if (this.pendingPortalTransfer != null) return;
        PlayerTeam.revealUnit(this);
        if (this.isHighlighted) {
            bE.remove(this);
            a.queueRemove(this);
        }
        GameEngine.getInstance().gameUI.deselectUnit(this);
        super.remove();
    }

    /* JADX INFO: renamed from: bN */
    public float getPushMass() {
        return 3000.0f;
    }

    /* JADX INFO: renamed from: s */
    public int getSoftCollisionDivisor(BaseUnit baseUnit) {
        return 0;
    }

    /* JADX INFO: renamed from: bO */
    public boolean isBioUnit() {
        return false;
    }

    /* JADX INFO: renamed from: bP */
    public boolean isBugUnit() {
        return false;
    }

    /* JADX INFO: renamed from: bQ */
    public float getPushResistance() {
        return -1.0f;
    }

    /**
     * 重算碰撞分组：1=普通地面，2/3=特殊移动层，-1=不参与碰撞（在运输中或已失效）。
     */
    /* JADX INFO: renamed from: bR */
    final void recomputeCollisionGroup() {
        int group = 1;
        if (isFlying()) {
            group = 3;
        } else if (isSubmerged()) {
            group = 2;
        }
        if (this.transportContainer != null || !this.isAlive) {
            group = -1;
        }
        this.collisionGroup = group;
    }

    /** 直接设置当前生命值；传送事务期间忽略写入。 */
    public void setCurrentHealth(float health) {
        if (this.pendingPortalTransfer != null) return;
        this.currentHealth = health;
    }

    /* JADX INFO: renamed from: bS */
    public void resetToLevelOne() {
        setUnitLevel(1);
    }

    /* JADX INFO: renamed from: O */
    /**
     * 确保移动层数组至少能容纳当前科技等级（或调用方要求的最低等级）。
     * 只扩容不缩容，已有层的数据保留。
     */
    public void setUnitLevel(int minimumLevel) {
        int targetLevel = Math.max(getTechLevel(), minimumLevel);
        int existingLevels;
        if (this.movementLevels == null) {
            existingLevels = 0;
            this.movementLevels = new UnitMovementData[targetLevel];
        } else if (this.movementLevels.length < targetLevel) {
            existingLevels = this.movementLevels.length;
            this.movementLevels = Arrays.copyOf(this.movementLevels, targetLevel);
        } else {
            return;
        }
        for (int level = existingLevels; level < this.movementLevels.length; level++) {
            this.movementLevels[level] = new UnitMovementData();
        }
    }

    /* JADX INFO: renamed from: a */
    public static void setPaintTransparent(Paint paint) {
        setPaintTransparency(paint, false);
    }

    /* JADX INFO: renamed from: a */
    /** 非 PC 平台可按需把画笔设为完全透明（用于隐藏阴影/装饰）。 */
    public static void setPaintTransparency(Paint paint, boolean transparent) {
        if (!GameEngine.isPC() && transparent) {
            paint.a(0.0f);
        }
    }

    /** 绘制用旋转角；兼容旧调用保留参数，当前未使用。 */
    /* JADX INFO: renamed from: d */
    public float getRenderRotation(boolean ignoredFlag) {
        return this.rotationSpeed + 90.0f;
    }

    /** 已建成且未被运输时视为“可行动”的存活单位。 */
    /* JADX INFO: renamed from: bT */
    public final boolean isAlive() {
        return this.transportContainer == null && this.buildProgress >= 1.0f;
    }

    /** 生命比例；满血返回 -1，供血条决定是否隐藏。 */
    /* JADX INFO: renamed from: x */
    public float getHealthRatio() {
        if (this.currentHealth < this.maxHealth) {
            return this.currentHealth / this.maxHealth;
        }
        return -1.0f;
    }

    public boolean canShowHealthChange() {
        return true;
    }

    /** 建造进度；父单位尚未建成时返回 -1（不显示子单位进度条）。 */
    public float getBuildProgressBar() {
        if (this.buildProgress >= 1.0f) {
            return -1.0f;
        }
        if (this.parentEntity == null || this.parentEntity.buildProgress >= 1.0f) {
            return this.buildProgress;
        }
        return -1.0f;
    }

    /* JADX INFO: renamed from: bW */
    public float getSecondaryBarProgress() {
        return -1.0f;
    }

    /* JADX INFO: renamed from: bX */
    public boolean isSecondaryBarRecharging() {
        return false;
    }

    /* JADX INFO: renamed from: bY */
    public int getTransportedUnitsWeight() {
        return -1;
    }

    /* JADX INFO: renamed from: bZ */
    public int getMaxTransportWeight() {
        return -1;
    }

    @Override // com.corrodinggames.rts.gameFramework.GameObject
    public void a(float f, boolean z) {
        float f2;
        int iLongToIntArray;
        int iLongToIntArray2;
        int iLongToIntArray3;
        int iLongToIntArray4;
        if (this.isDead || this.transportContainer != null) {
            return;
        }
        GameEngine gameEngine = GameEngine.getInstance();
        float f3 = this.radius;
        if (z) {
            return;
        }
        boolean z2 = false;
        int transportedUnitsWeight = getTransportedUnitsWeight();
        if (getBuildProgressBar() >= 0.0f) {
            z2 = true;
        }
        if (getSecondaryBarProgress() >= 0.0f) {
            z2 = true;
        }
        if (this.isSelected || gameEngine.settingsEngine.showHp) {
            if (getHealthRatio() >= 0.0f) {
                z2 = true;
            }
            if (transportedUnitsWeight >= 0) {
                z2 = true;
            }
        }
        if (!z2) {
            return;
        }
        float f4 = this.posX - gameEngine.viewpointXSnapped;
        float f5 = (this.posY - gameEngine.viewpointYSnapped) - this.posZ;
        float f6 = f3 + 4.0f;
        int i = 4;
        float f7 = 2.0f * f3;
        if (this.isUnitStunned) {
            f2 = 1.0f;
        } else {
            f2 = gameEngine.zoom;
        }
        if (f2 < 1.0f) {
            gameEngine.renderGraphicsEngine.k();
            gameEngine.restoreZoomTransform();
            f4 *= gameEngine.zoom;
            f5 *= gameEngine.zoom;
            f6 *= gameEngine.zoom;
        }
        float f8 = 3.0f;
        if (this.isSelected || gameEngine.settingsEngine.showHp) {
            if (getHealthRatio() >= 0.0f) {
                boolean z3 = false;
                boolean z4 = false;
                AttachmentSlotDefinition attachmentSlotDefinitionDn = getAttachmentData();
                if (attachmentSlotDefinitionDn != null) {
                    z3 = attachmentSlotDefinitionDn.p;
                    z4 = attachmentSlotDefinitionDn.q;
                }
                if (!z4) {
                    if (gameEngine.playerTeam.isEnemyTeam(this.team)) {
                        iLongToIntArray = Utility.packArgb(200, 183, 44, 44);
                        iLongToIntArray2 = Utility.packArgb(120, 255, 60, 60);
                    } else {
                        iLongToIntArray = Utility.packArgb(200, 0, 150, 0);
                        iLongToIntArray2 = Utility.packArgb(120, 0, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_DATA_SERVICE, 0);
                    }
                    Paint paintA = GameViewUtils.getCachedPaint(iLongToIntArray, Paint.Style.FILL);
                    Paint paintA2 = GameViewUtils.getCachedPaint(iLongToIntArray2, Paint.Style.STROKE);
                    int i2 = 4;
                    if (z3) {
                        i2 = 1;
                    }
                    dr.a(f4 - f3, f5 + f6, (f4 - f3) + (f7 * getHealthRatio()), f5 + f6 + i2);
                    gameEngine.renderGraphicsEngine.a(dr, paintA);
                    dr.a(f4 - f3, f5 + f6, (f4 - f3) + f7, f5 + f6 + i2);
                    gameEngine.renderGraphicsEngine.a(dr, paintA2);
                    if (this.accumulatedHpChange != 0.0f && canShowHealthChange() && gameEngine.settingsEngine.showHpChanges) {
                        float fX = getHealthRatio();
                        float f9 = fX + ((-this.accumulatedHpChange) / this.maxHealth);
                        if (f9 < 0.0f) {
                            f9 = 0.0f;
                        }
                        if (f9 >= 1.0f) {
                            f9 = 1.0f;
                        }
                        Paint paintA3 = GameViewUtils.getCachedPaint(Utility.packArgb(100, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_RADIO_SERVICE, 208, 26), Paint.Style.FILL);
                        dr.a((f4 - f3) + (f7 * fX), f5 + f6, (f4 - f3) + (f7 * f9), f5 + f6 + i2);
                        gameEngine.renderGraphicsEngine.a(dr, paintA3);
                    }
                }
            }
            if (transportedUnitsWeight >= 0) {
                int maxTransportWeight = getMaxTransportWeight();
                float f10 = f7;
                if (maxTransportWeight > 10) {
                    f10 += 20.0f;
                }
                float f11 = f4 - (f10 / 2.0f);
                float f12 = (int) ((f10 / maxTransportWeight) + 0.5f);
                float f13 = f12 - 2.0f;
                for (int i3 = 1; i3 <= maxTransportWeight; i3++) {
                    float f14 = f11 + ((i3 - 1) * f12);
                    dr.a(f14, f5 + f6 + 3.0f, f14 + f13, f5 + f6 + 3.0f + 3.0f);
                    if (transportedUnitsWeight >= i3) {
                        gameEngine.renderGraphicsEngine.a(dr, GameViewUtils.getCachedPaint(SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_SATELLITE_SERVICE, 0, 0, 255, Paint.Style.FILL));
                    }
                    gameEngine.renderGraphicsEngine.a(dr, GameViewUtils.getCachedPaint(110, 0, 0, 210, Paint.Style.STROKE));
                }
                f8 = 3.0f + 5.0f;
            }
        }
        if (getSecondaryBarProgress() >= 0.0f) {
            int i4 = 2 + 1;
            boolean zIsUnitAtPositionX = isSecondaryBarRecharging();
            dr.a(f4 - f3, f5 + f6 + i4 + f8, (f4 - f3) + (f7 * getSecondaryBarProgress()), f5 + f6 + i4 + 2 + f8);
            if (zIsUnitAtPositionX) {
                iLongToIntArray3 = Utility.packArgb(SlickToAndroidKeycodes.AndroidCodes.KEYCODE_PROG_YELLOW, 103, 117, 119);
            } else {
                iLongToIntArray3 = Utility.packArgb(200, 23, 179, 207);
            }
            gameEngine.renderGraphicsEngine.a(dr, GameViewUtils.getCachedPaint(iLongToIntArray3, Paint.Style.FILL));
            dr.a(f4 - f3, f5 + f6 + i4 + f8, (f4 - f3) + f7, f5 + f6 + i4 + 2 + f8);
            if (zIsUnitAtPositionX) {
                iLongToIntArray4 = Utility.packArgb(105, 123, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_AVR_INPUT, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_BUTTON_6);
            } else {
                iLongToIntArray4 = Utility.packArgb(120, 45, 211, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_NETWORK);
            }
            gameEngine.renderGraphicsEngine.a(dr, GameViewUtils.getCachedPaint(iLongToIntArray4, Paint.Style.STROKE));
            f8 += 2;
            i = 4;
        }
        if (getBuildProgressBar() >= 0.0f) {
            int i5 = i + 1;
            dr.a(f4 - f3, f5 + f6 + i5 + f8, (f4 - f3) + (f7 * getBuildProgressBar()), f5 + f6 + i5 + i + f8);
            gameEngine.renderGraphicsEngine.a(dr, GameViewUtils.getCachedPaint(200, 0, 0, 150, Paint.Style.FILL));
            dr.a(f4 - f3, f5 + f6 + i5 + f8, (f4 - f3) + f7, f5 + f6 + i5 + i + f8);
            gameEngine.renderGraphicsEngine.a(dr, GameViewUtils.getCachedPaint(120, 0, 0, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_DATA_SERVICE, Paint.Style.STROKE));
            float f15 = f8 + i;
        }
        if (f2 < 1.0f) {
            gameEngine.renderGraphicsEngine.l();
        }
    }

    @Override // com.corrodinggames.rts.gameFramework.GameObject
    public void d(float f) {
    }

    @Override // com.corrodinggames.rts.gameFramework.GameObject
    public void p(float f) {
        if (!this.isDead && this.transportContainer == null && this.isSelected) {
            GameEngine gameEngine = GameEngine.getInstance();
            if (this.team == gameEngine.playerTeam || gameEngine.gameUI.canControlUnit(this)) {
                if (gameEngine.settingsEngine.showUnitWaypoints && gameEngine.selectedWaypointDrawCount <= 40) {
                    gameEngine.selectedWaypointDrawCount++;
                    drawWaypoints();
                }
                drawRallyPoint();
            }
            if (GameViewUtils.isSingleSelected(this)) {
                drawRangeIndicators();
            }
        }
    }

    /* JADX INFO: renamed from: ca */
    public void drawRallyPoint() {
    }

    public void drawWaypoints() {
        GameEngine gameEngine = GameEngine.getInstance();
        UnitCommand unitCommand = null;
        UnitCommand unitCommand2 = null;
        if (this instanceof OrderableUnit) {
            OrderableUnit orderableUnit = (OrderableUnit) this;
            int waypointCount = orderableUnit.getWaypointCount();
            float f = this.posX;
            float f2 = this.posY;
            for (int i = 0; i < waypointCount; i++) {
                UnitCommand waypointAt = orderableUnit.getWaypointAt(i);
                if (waypointAt != null) {
                    if (GameEngine.isPC()) {
                        ds.a(2.0f);
                    } else {
                        ds.a(0.0f);
                    }
                    if (waypointAt.getCommandType() == UnitCommandType.attack) {
                        ds.b(ArgbColor.a(160, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_STB_INPUT, 0, 0));
                    } else if (waypointAt.getCommandType() == UnitCommandType.attackMove) {
                        ds.b(ArgbColor.a(160, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_STB_INPUT, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_STB_INPUT, 0));
                    } else if (waypointAt.getCommandType() == UnitCommandType.build || waypointAt.getCommandType() == UnitCommandType.repair) {
                        ds.b(ArgbColor.a(160, 0, 0, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_STB_INPUT));
                    } else if (waypointAt.getCommandType() == UnitCommandType.loadInto || waypointAt.getCommandType() == UnitCommandType.loadUp) {
                        ds.b(ArgbColor.a(160, 0, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_STB_INPUT, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_STB_INPUT));
                    } else if (waypointAt.getCommandType() == UnitCommandType.reclaim) {
                        ds.b(ArgbColor.a(160, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_STB_INPUT, 0, 42));
                    } else if (waypointAt.getCommandType() == UnitCommandType.guard || waypointAt.getCommandType() == UnitCommandType.guardAt) {
                        ds.b(ArgbColor.a(160, 97, 20, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_LAST_CHANNEL));
                    } else if (waypointAt.getCommandType() == UnitCommandType.patrol) {
                        ds.b(ArgbColor.a(160, 0, 210, 210));
                        if (unitCommand == null) {
                            unitCommand = waypointAt;
                        } else {
                            unitCommand2 = waypointAt;
                        }
                    } else {
                        ds.b(ArgbColor.a(160, 0, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_STB_INPUT, 0));
                    }
                    float targetX = waypointAt.getTargetX();
                    float targetY = waypointAt.getTargetY();
                    BaseUnit targetUnit = waypointAt.getTargetUnit();
                    if (targetUnit != null && waypointAt.isUnitTargetCommand() && !targetUnit.isBuildingInstance() && !targetUnit.isVisibleToTeam(gameEngine.playerTeam)) {
                        float angleBetweenPoints = Utility.getAngleBetweenPoints(f, f2, targetX, targetY);
                        targetX = f + (Utility.fastCos(angleBetweenPoints) * 400.0f);
                        targetY = f2 + (Utility.fastSin(angleBetweenPoints) * 400.0f);
                    }
                    gameEngine.renderGraphicsEngine.a(f - gameEngine.viewpointXSnapped, f2 - gameEngine.viewpointYSnapped, targetX - gameEngine.viewpointXSnapped, targetY - gameEngine.viewpointYSnapped, ds);
                    if (0 != 0) {
                        float fDistance = Utility.distance(f, f2, targetX, targetY);
                        float angleBetweenPoints2 = Utility.getAngleBetweenPoints(f, f2, targetX, targetY);
                        float f3 = gameEngine.gameUI.tooltipDelay * fDistance;
                        float fFastCos = f + (Utility.fastCos(angleBetweenPoints2) * f3);
                        float fFastSin = f2 + (Utility.fastSin(angleBetweenPoints2) * f3);
                        dr.a(fFastCos - 1.0f, fFastSin - 1.0f, fFastCos + 1.0f, fFastSin + 1.0f);
                        dr.a(-gameEngine.viewpointXSnapped, -gameEngine.viewpointYSnapped);
                        gameEngine.renderGraphicsEngine.a(dr, ds);
                    }
                    f = targetX;
                    f2 = targetY;
                }
            }
        }
        if (unitCommand != null && unitCommand2 != null && unitCommand != unitCommand2) {
            ds.b(ArgbColor.a(50, 0, 210, 210));
            UnitCommand unitCommand3 = unitCommand;
            gameEngine.renderGraphicsEngine.a(unitCommand2.getTargetX() - gameEngine.viewpointXSnapped, unitCommand2.getTargetY() - gameEngine.viewpointYSnapped, unitCommand3.getTargetX() - gameEngine.viewpointXSnapped, unitCommand3.getTargetY() - gameEngine.viewpointYSnapped, ds);
        }
    }

    public void drawRangeIndicators() {
    }

    @Override // com.corrodinggames.rts.gameFramework.GameObject
    public void e(float f) {
        Paint paint;
        boolean z = false;
        if (this.selectionFlashTimer != 0.0f) {
            this.selectionFlashTimer = Utility.moveTowardsZero(this.selectionFlashTimer, f);
            if (this.selectionFlashTimer % 15.0f < 7.0f) {
                z = true;
            }
        }
        if (this.isSelected || z) {
            GameEngine gameEngine = GameEngine.getInstance();
            if (isShowSelectionIndicator()) {
                float f2 = this.posX - gameEngine.viewpointXSnapped;
                float f3 = (this.posY - gameEngine.viewpointYSnapped) - this.posZ;
                PlayerTeam playerTeam = gameEngine.playerTeam;
                if (playerTeam == this.team) {
                    if (this.displayRadius < 8.0f) {
                        paint = cX;
                    } else {
                        paint = cY;
                    }
                } else if (playerTeam.isEnemyTeam(this.team)) {
                    paint = da;
                } else if (this.team != null && gameEngine.replayEngine.isReplaying()) {
                    cW.b(PlayerTeam.getTeamColorArgbByIndex(this.team.teamColorId));
                    paint = cW;
                } else {
                    paint = dc;
                }
                if (z) {
                    paint = db;
                }
                if (isBuildingInstance()) {
                    if (paint == cY) {
                        paint = cZ;
                    }
                    Rect unitAIUpdateTime = getDisplayFootprint();
                    if (unitAIUpdateTime != null) {
                        dr.a(unitAIUpdateTime);
                        dr.b *= gameEngine.tileMap.tileWorldSizeY;
                        dr.d *= gameEngine.tileMap.tileWorldSizeY;
                        dr.a *= gameEngine.tileMap.tileWorldSizeX;
                        dr.c *= gameEngine.tileMap.tileWorldSizeX;
                        float selectionRadius = getSelectionRadius();
                        dr.a(-(getTileOffsetX() - gameEngine.tileMap.halfTileWorldSizeX), -(getTileOffsetY() - gameEngine.tileMap.halfTileWorldSizeY));
                        Utility.grow(dr, selectionRadius);
                        dr.a(f2, f3);
                        gameEngine.renderGraphicsEngine.a(dr.a - 11.0f, dr.b, dr.c + 11.0f, dr.b, paint);
                        gameEngine.renderGraphicsEngine.a(dr.a - 11.0f, dr.d, dr.c + 11.0f, dr.d, paint);
                        gameEngine.renderGraphicsEngine.a(dr.a, dr.b - 11.0f, dr.a, dr.d + 11.0f, paint);
                        gameEngine.renderGraphicsEngine.a(dr.c, dr.b - 11.0f, dr.c, dr.d + 11.0f, paint);
                        return;
                    }
                    return;
                }
                float unitSelectionFadeEffect = this.displayRadius + gameEngine.gameUI.getUnitSelectionFadeEffect(this);
                if (gameEngine.isCircleVisibleInCamera(f2, f3, unitSelectionFadeEffect)) {
                    gameEngine.renderGraphicsEngine.a(f2, f3, unitSelectionFadeEffect, paint);
                }
            }
        }
    }

    @Override // com.corrodinggames.rts.gameFramework.GameObject
    public boolean c(float f) {
        return true;
    }

    public Rect getFootprintBounds() {
        return dw;
    }

    public Rect getFootprintSize() {
        return dw;
    }

    /* JADX INFO: renamed from: ce */
    public Rect getDisplayFootprint() {
        return getFootprintBounds();
    }

    /* JADX INFO: renamed from: v */
    public Texture getBodyTexture() {
        return null;
    }

    @Override // com.corrodinggames.rts.gameFramework.GameObject
    public boolean f(float f) {
        Paint paint;
        Texture textureV = getBodyTexture();
        if (textureV == null) {
            return false;
        }
        if (this.isDead) {
            return true;
        }
        GameEngine gameEngine = GameEngine.getInstance();
        gameEngine.renderGraphicsEngine.l();
        float f2 = (int) (this.posX - gameEngine.viewpointXSnapped);
        float f3 = (int) (this.posY - gameEngine.viewpointYSnapped);
        float f4 = f2 * gameEngine.zoom;
        float f5 = f3 * gameEngine.zoom;
        if (this.isSelected) {
            paint = bJ;
        } else {
            paint = bI;
        }
        gameEngine.renderGraphicsEngine.a(textureV, f4, f5, paint);
        gameEngine.renderGraphicsEngine.k();
        gameEngine.applyZoomTransform();
        return true;
    }

    @Override // com.corrodinggames.rts.gameFramework.GameObject
    public boolean a(GameEngine gameEngine) {
        if (!gameEngine.bufferedVisibleWorldRectF.b(this.posX, this.posY) || this.transportContainer != null) {
            return false;
        }
        if ((this.attachmentData != null && (this.attachmentData.I || this.attachmentData.C)) || !isVisibleToTeam(gameEngine.playerTeam)) {
            return false;
        }
        return true;
    }

    public boolean c_() {
        return true;
    }

    /* JADX INFO: renamed from: cf */
    public final boolean isVisibleToLocalPlayer() {
        return isVisibleToTeam(GameEngine.getInstance().playerTeam);
    }

    /**
     * 该单位对指定观察队伍是否可见。
     * 自己的单位始终可见；友方挂载物/敌方单位需要检查战争迷雾，迷雾值 {@code >= 5} 为不可见。
     */
    public boolean isVisibleToTeam(PlayerTeam viewer) {
        TileMap tileMap = GameEngine.getInstance().tileMap;
        boolean needsFogCheck = this.team != viewer || this.parentEntity != null;
        if (!needsFogCheck || !tileMap.fogEnabled || viewer.fogOfWarData == null) {
            return true;
        }
        tileMap.setCursorTileIndexFromWorldPoint(this.posX, this.posY);
        int tileX = tileMap.cursorTileX;
        int tileY = tileMap.cursorTileY;
        return !tileMap.isInBounds(tileX, tileY)
                || viewer.fogOfWarData[tileX][tileY] < 5;
    }

    /* JADX INFO: renamed from: cg */
    public boolean isVisibleToEnemies() {
        return true;
    }

    /** 根据死亡标志同步“可行动”标志。 */
    public void f_() {
        this.isAlive = !this.isDead;
    }

    @Override // com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: a */
    public void update(float f) {
        if (this.pendingPortalTransfer != null) return;
        Effect effectCreateEffectInternal;
        if (this.isDead) {
            return;
        }
        if (this.unitArmor > 0.0f) {
            if (this.unitArmor > this.maxHealth * 2.0f) {
                this.unitArmor = this.maxHealth * 2.0f;
            }
            this.unitArmor = Utility.moveTowardsZero(this.unitArmor, f);
        }
        if (this.currentHealth < this.maxHealth * 0.33f && this.posZ > -1.0f) {
            GameEngine gameEngine = GameEngine.getInstance();
            this.damageEffectTimer += f;
            this.damageEffectDurationTimer += f;
            this.damageEffectTimer2 += f;
            if (this.damageEffectTimer > 10.0f && this.damageEffectDurationTimer < 300.0f && !isLowHpFireDisabled()) {
                this.damageEffectTimer = 0.0f;
                if (this.shouldDraw && gameEngine.shouldDrawMediumDetailEffects && (effectCreateEffectInternal = gameEngine.effectManager.createEffectInternal(this.posX, this.posY, this.posZ, EffectType.custom, false, EffectQuality.verylow)) != null) {
                    EffectEmitter.setupAlternateFireEffect(effectCreateEffectInternal, true);
                    effectCreateEffectInternal.posX = this.posX;
                    effectCreateEffectInternal.posY = this.posY;
                    effectCreateEffectInternal.posZ = this.posZ;
                    effectCreateEffectInternal.velocityX += Utility.randomFloatInRange(-0.1f, 0.1f) + this.velocityX;
                    effectCreateEffectInternal.velocityY += Utility.randomFloatInRange(-0.1f, 0.1f) + this.velocityY;
                    effectCreateEffectInternal.posX += Utility.randomFloatInRange(-4.0f, 4.0f);
                    effectCreateEffectInternal.posY += Utility.randomFloatInRange(-4.0f, 4.0f);
                }
            }
            if (this.damageEffectTimer2 > 30.0f && this.damageEffectDurationTimer < 600.0f && !isLowHpSmokeDisabled()) {
                this.damageEffectTimer2 = 0.0f;
                gameEngine.effectManager.setOnlyOnScreen();
                Effect effectCreateEffectInternal2 = gameEngine.effectManager.createEffectInternal(this.posX, this.posY, this.posZ, EffectType.custom, false, EffectQuality.verylow);
                if (effectCreateEffectInternal2 != null) {
                    EffectEmitter.setupFireEffect(effectCreateEffectInternal2, true);
                    effectCreateEffectInternal2.posX = this.posX;
                    effectCreateEffectInternal2.posY = this.posY;
                    effectCreateEffectInternal2.posZ = this.posZ;
                    effectCreateEffectInternal2.velocityX += Utility.randomFloatInRange(-0.1f, 0.1f);
                    effectCreateEffectInternal2.velocityY += Utility.randomFloatInRange(-0.1f, 0.1f);
                    effectCreateEffectInternal2.posX += Utility.randomFloatInRange(-4.0f, 4.0f);
                    effectCreateEffectInternal2.posY += Utility.randomFloatInRange(-4.0f, 4.0f);
                }
            }
        } else if (this.damageEffectDurationTimer != 0.0f) {
            this.damageEffectDurationTimer = 0.0f;
        }
        if (this.accumulatedHpChange != 0.0f) {
            this.accumulatedHpChange = Utility.moveTowardsZero(this.accumulatedHpChange, this.maxHealth * this.hpChangeDecayRate * 0.005f * f);
            this.hpChangeDecayRate += f + (0.2f * this.hpChangeDecayRate * f);
            if (this.accumulatedHpChange == 0.0f) {
                this.hpChangeDecayRate = 0.0f;
            }
        }
        if (this.currentHealth <= 0.0f) {
            checkDeathOnZeroHp();
        }
    }

    /* JADX INFO: renamed from: b */
    public float calculateTurnSpeed(BaseUnit baseUnit, float f, Projectile projectile) {
        if (isTransferUnavailable()) return f;
        float f2 = f;
        float f3 = 1.0f;
        float f4 = 1.0f;
        float f5 = 1.0f;
        if (projectile != null) {
            f3 = projectile.targetDamageMultiplier;
            f4 = projectile.splashDamageMultiplier;
            f5 = projectile.globalDamageMultiplier;
        }
        if (this.shield < this.unitEnergyMax) {
            float f6 = f2 * f3;
            if (this.unitEnergyMax - this.shield > f6) {
                this.shield += f6;
                f2 -= f6 * f4;
            } else {
                this.shield = this.unitEnergyMax;
                f2 -= f6 * f4;
            }
        }
        if (f2 > 0.0f && this.currentHealth < this.maxHealth) {
            float f7 = f2 * f5;
            float f8 = this.maxHealth - this.currentHealth;
            if (f8 > f7) {
                setCurrentHealth(this.currentHealth + f7);
                return 0.0f;
            }
            setCurrentHealth(this.maxHealth);
            float f9 = f2 - f8;
            return 0.0f;
        }
        return 0.0f;
    }

    /* JADX INFO: renamed from: J */
    public boolean isDamageImmune() {
        return false;
    }

    /* JADX INFO: renamed from: a */
    public float applyDamage(BaseUnit baseUnit, float f, Projectile projectile) {
        if (isTransferUnavailable()) return f;
        GameEngine gameEngine = GameEngine.getInstance();
        if (this.buildProgress < 1.0f) {
            f *= 1.75f;
        }
        float f2 = 1.0f;
        float f3 = 1.0f;
        float f4 = 1.0f;
        if (projectile != null) {
            f2 = projectile.targetDamageMultiplier;
            f3 = projectile.splashDamageMultiplier;
            f4 = projectile.globalDamageMultiplier;
        }
        float f5 = f;
        float f6 = 0.0f;
        if (this.energy == 0.0f && this.shield > 0.0f) {
            float f7 = f5 * f2;
            if (this.shield < f7) {
                f5 -= this.shield * f3;
                f6 = 0.0f + this.shield;
                this.unitShieldMax += this.shield;
                this.shield = 0.0f;
            } else {
                this.shield -= f7;
                this.unitShieldMax += f7;
                f6 = 0.0f + f7;
                f5 -= f5 * f3;
            }
        }
        if (f5 > 0.0f) {
            float f8 = f5 * f4;
            if (this.currentHealth < f8) {
                f5 -= this.currentHealth;
                float f9 = f6 + this.currentHealth;
                setCurrentHealth(0.0f);
                this.accumulatedHpChange += this.currentHealth;
            } else {
                setCurrentHealth(this.currentHealth - f8);
                float f10 = f6 + f8;
                f5 -= f8;
                this.accumulatedHpChange -= f8;
            }
        }
        this.bs = gameEngine.gameTimeMillis;
        if (baseUnit != null) {
            this.unitTarget1 = baseUnit;
        } else {
            this.unitTarget1 = null;
        }
        checkDeathOnZeroHp();
        return f5;
    }

    /**
     * 最近一次攻击者；若最后一次命中已超过 {@code seconds} 秒则返回 null。
     */
    public BaseUnit q(float seconds) {
        if (GameEngine.getInstance().gameTimeMillis - (seconds * 1000.0f) < this.bs) {
            return this.unitTarget1;
        }
        return null;
    }

    /** 生命归零时执行死亡流程（只触发一次）。 */
    /* JADX INFO: renamed from: ch */
    public void checkDeathOnZeroHp() {
        if (!this.isDead && this.currentHealth <= 0.0f) {
            runDeathFlow();
        }
    }

    public void onAddedToGame() {
    }

    public boolean onDeath() {
        GameEngine.getInstance().effectManager.createSmallExplosion(this.posX, this.posY, this.posZ);
        return false;
    }

    public void onRemovedFromGame() {
    }

    /**
     * 标记死亡并做基础清理：取消选中、退出队伍统计、移出全局列表、清空移动目标。
     * 不负责移除对象本身，后续由 {@link #remove()} / {@link #onRemovedFromGame()} 完成。
     */
    public void markDeadAndCleanup() {
        if (this.pendingPortalTransfer != null) return;
        GameEngine gameEngine = GameEngine.getInstance();
        gameEngine.gameUI.deselectUnit(this);
        PlayerTeam.revealUnit(this);
        bE.remove(this);
        this.isDead = true;
        this.unitCreationTime = gameEngine.gameTimeMillis;
        if (this.currentHealth > 0.0f) {
            this.currentHealth = 0.0f;
        }
        if (this.movementLevels != null) {
            int techLevel = getTechLevel();
            for (int level = 0; level < techLevel; level++) {
                this.movementLevels[level].targetUnit = null;
            }
        }
        gameEngine.unitSpatialIndex.a(this);
    }

    /** 完整移除：死亡清理 + 对象移除 + 子类收尾。 */
    /* JADX INFO: renamed from: ci */
    public void removeFromGame() {
        if (this.pendingPortalTransfer != null) return;
        markDeadAndCleanup();
        remove();
        onRemovedFromGame();
    }

    /** 把生命设为 -1，下一帧由 {@link #checkDeathOnZeroHp()} 统一走死亡流程。 */
    /* JADX INFO: renamed from: cj */
    public void markForDeath() {
        if (this.pendingPortalTransfer != null) return;
        this.currentHealth = -1.0f;
    }

    /** 死亡流程：清理状态，允许子类通过 {@link #e()} 接管动画/尸体，否则直接移除。 */
    public void runDeathFlow() {
        if (this.pendingPortalTransfer != null) return;
        markDeadAndCleanup();
        if (!onDeath()) {
            remove();
        }
        onRemovedFromGame();
    }

    /** 单位圆形碰撞体是否与轴对齐矩形相交。 */
    /* JADX INFO: renamed from: a */
    public boolean isWithinRect(RectF rect) {
        return this.posX + this.radius > rect.a
                && this.posX - this.radius < rect.c
                && this.posY + this.radius > rect.b
                && this.posY - this.radius < rect.d;
    }

    /** 单位（含额外半径）是否覆盖世界坐标点 {@code (worldX, worldY)}。 */
    /* JADX INFO: renamed from: c */
    public final boolean isWithinRange(float worldX, float worldY, float extraRadius) {
        float distanceSq = Utility.distanceSq(this.posX, this.posY, worldX, worldY);
        float combinedRadius = this.radius + extraRadius;
        return distanceSq < combinedRadius * combinedRadius;
    }

    /** 两个单位的圆形碰撞体是否重叠。 */
    /* JADX INFO: renamed from: t */
    public boolean isCollidingWith(BaseUnit other) {
        float distanceSq = Utility.distanceSq(this.posX, this.posY, other.posX, other.posY);
        float combinedRadius = this.radius + other.radius;
        return distanceSq < combinedRadius * combinedRadius;
    }

    /* JADX INFO: renamed from: P */
    public final void setUnitSelected(int i) throws MapLoadException {
        PlayerTeam playerTeamK = PlayerTeam.getTeamById(i);
        if (playerTeamK == null) {
            throw new MapLoadException("Could not find team with id: " + i);
        }
        changeTeam(playerTeamK);
    }

    /* JADX INFO: renamed from: e */
    public void changeTeam(PlayerTeam playerTeam) {
        if (this.pendingPortalTransfer != null) return;
        if (this.team == playerTeam) {
            return;
        }
        if (playerTeam == null) {
            throw new RuntimeException("Could not set team to null");
        }
        if (this.team != null) {
            PlayerTeam.showUnit(this);
            this.team.onUnitRemoved(this);
        }
        setUnitTeam(playerTeam);
        PlayerTeam.hideUnit(this);
        if (playerTeam != PlayerTeam.TEAM_ALL) {
            c(false);
        }
    }

    /* JADX INFO: renamed from: b */
    public void setUnitTeam(PlayerTeam playerTeam) {
        if (this.pendingPortalTransfer != null) return;
        if (playerTeam == null) {
            throw new RuntimeException("Could not set team to null");
        }
        this.team = playerTeam;
    }

    /* JADX INFO: renamed from: Q */
    public final void setTeam(int i) throws MapLoadException {
        if (this.pendingPortalTransfer != null) return;
        this.team = PlayerTeam.getTeamById(i);
        if (this.team == null) {
            throw new MapLoadException("Could not find team with id: " + i);
        }
        setUnitTeam(this.team);
    }

    /* JADX INFO: renamed from: N */
    public ArrayList<AbstractUnitAction> getAvailableActions() {
        return dx;
    }

    /* JADX INFO: renamed from: V */
    public int getUpgradeLevel() {
        return 1;
    }

    /* JADX INFO: renamed from: a */
    public void performUnitAction(AbstractUnitAction abstractUnitAction, boolean z) {
    }

    public void a(AbstractUnitAction abstractUnitAction, boolean z, PointF pointF, BaseUnit baseUnit) {
        performUnitAction(abstractUnitAction, z);
    }

    /* JADX INFO: renamed from: b */
    public void stopMoving(AbstractUnitAction abstractUnitAction, boolean z) {
    }

    public void a(AbstractUnitAction abstractUnitAction) {
    }

    /* JADX INFO: renamed from: a */
    public AbstractUnitAction validateActionId(ActionId actionId) {
        ArrayList availableActions = getAvailableActions();
        int size = availableActions.size();
        for (int i = 0; i < size; i++) {
            AbstractUnitAction abstractUnitAction = (AbstractUnitAction) availableActions.get(i);
            if (abstractUnitAction.matchesActionId(actionId)) {
                return abstractUnitAction;
            }
        }
        return null;
    }

    /* JADX INFO: renamed from: ck */
    public boolean isUpgradeable() {
        if (isBuildingInstance()) {
            return AbstractUnitAction.isActionIdSpecified(getHighPriorityActionId());
        }
        return false;
    }

    /* JADX INFO: renamed from: cl */
    public boolean hasAiHighPriorityAction() {
        return false;
    }

    public ActionId getHighPriorityActionId() {
        return AbstractUnitAction.NONE_ACTION_ID;
    }

    /* JADX INFO: renamed from: cn */
    public float getAiUpgradePriority() {
        return -1.0f;
    }

    /* JADX INFO: renamed from: co */
    public boolean getUnitAIPathfindTarget() {
        return false;
    }

    /* JADX INFO: renamed from: a */
    public void clearAndAddAction(ArrayList arrayList) {
        arrayList.clear();
    }

    /* JADX INFO: renamed from: cp */
    public ActionId getUnloadActionId() {
        return AbstractUnitAction.NONE_ACTION_ID;
    }

    /* JADX INFO: renamed from: e */
    public AbstractUnitAction getUnitAction(UnitType unitType) {
        return null;
    }

    /* JADX INFO: renamed from: cq */
    public final int getAvailableActionCount() {
        int i = 0;
        for (AbstractUnitAction abstractUnitAction : getAvailableActions()) {
            if (abstractUnitAction.isAvailableWithoutQueue(this) || abstractUnitAction.isWaitingForTarget()) {
                i++;
            }
        }
        return i;
    }

    /* JADX INFO: renamed from: c */
    public boolean isUnitArmorEffective(BaseUnit baseUnit, boolean z) {
        if (isTransferUnavailable() || baseUnit.isTransferUnavailable()) return false;
        BaseUnit baseUnit2 = baseUnit.transportContainer;
        OrderableUnit orderableUnit = baseUnit.parentEntity;
        baseUnit.transportContainer = null;
        baseUnit.parentEntity = null;
        boolean zD = canLoadUnit(baseUnit, z);
        baseUnit.transportContainer = baseUnit2;
        baseUnit.parentEntity = orderableUnit;
        return zD;
    }

    public boolean canLoadUnit(BaseUnit baseUnit, boolean z) {
        return false;
    }

    public boolean loadUnit(BaseUnit baseUnit, boolean z) {
        return false;
    }

    /* JADX INFO: renamed from: cr */
    public boolean canTransportUnits() {
        return false;
    }

    /* JADX INFO: renamed from: cs */
    public float getTransportInteractionRange() {
        return 21.0f;
    }

    /* JADX INFO: renamed from: ct */
    public boolean isAirborne() {
        return isFlying();
    }

    /* JADX INFO: renamed from: cu */
    public boolean isNotPassivelyTargetedByOtherUnits() {
        return false;
    }

    /* JADX INFO: renamed from: cv */
    public boolean isWaterUnit() {
        return false;
    }

    public boolean usesCustomRendering() {
        return false;
    }

    /* JADX INFO: renamed from: cw */
    public int getTransportSlotsNeeded() {
        return 1;
    }

    public int getBuildRange() {
        return 85;
    }

    public float f(UnitType unitType) {
        return unitType.getExtraBuildRange(this) + getBuildRange();
    }

    /* JADX INFO: renamed from: u */
    public int getRepairRange(BaseUnit baseUnit) {
        return getBuildRange() + baseUnit.getUnitType().getExtraBuildRange(this);
    }

    public int getReclaimRange(BaseUnit baseUnit) {
        return getBuildRange() + baseUnit.getUnitType().getExtraBuildRange(this);
    }

    public boolean isReclaimRangeMelee(BaseUnit baseUnit) {
        return false;
    }

    public boolean isRepairRangeMelee(BaseUnit baseUnit) {
        return false;
    }

    /* JADX INFO: renamed from: b */
    public float getDistanceToTarget(BaseUnit baseUnit) {
        return 1.0f;
    }

    public float getNanoRepairSpeed(BaseUnit baseUnit) {
        return 0.2f;
    }

    public boolean isResourceNode(BaseUnit baseUnit) {
        boolean z = false;
        if (baseUnit.getResourceRate() > 0.0f) {
            z = true;
        }
        return z;
    }

    /* JADX INFO: renamed from: z */
    public float calculateUnitSpeed(BaseUnit baseUnit) {
        float fC = getNanoRepairSpeed(baseUnit) * 5.1f;
        if (baseUnit.getResourceRate() > 0.0f) {
            fC = baseUnit.getResourceRate();
        }
        return fC;
    }

    /* JADX INFO: renamed from: cx */
    public float getNanoFactorySpeed() {
        return 1.0f;
    }

    public float getCreditIncomeRate() {
        return 0.0f;
    }

    /* JADX INFO: renamed from: cz */
    public StoredResources getResourceGenerationRates() {
        float fCy = getCreditIncomeRate();
        if (fCy == 0.0f) {
            return StoredResources.a;
        }
        StoredResources storedResources = new StoredResources();
        storedResources.addAmount(Resource.D, fCy);
        return storedResources;
    }

    /* JADX INFO: renamed from: cA */
    public StoredResources getGlobalCustomResourceGenerationRates() {
        return StoredResources.a;
    }

    /* JADX INFO: renamed from: cB */
    public String getUnitDebugName() {
        return getUnitType().getUnitTypeDescriptionShort() + "(id:" + this.objectId + ")";
    }

    public static String f(BaseUnit baseUnit, boolean z) {
        if (baseUnit != null) {
            return baseUnit.getUnitType().getUnitName();
        }
        return "No unit";
    }

    /* JADX INFO: renamed from: A */
    public static String serialize(BaseUnit baseUnit) {
        if (baseUnit != null) {
            return baseUnit.getUnitShortName();
        }
        return "<null unit>";
    }

    /* JADX INFO: renamed from: c */
    public String getUnitShortName() {
        String str = getUnitType().getUnitTypeDescriptionShort() + "(pos:" + ((int) this.posX) + "," + ((int) this.posY) + " id:" + this.objectId + VariableScope.nullOrMissingString;
        if (this.team != null) {
            str = str + " t:" + this.team.teamId;
        }
        if (this.isDead) {
            str = str + " [dead]";
        }
        if (super.isDestroyed) {
            str = str + " [deleted]";
        }
        return str + ")";
    }

    /* JADX INFO: renamed from: cC */
    public String getUnitDebugDetails() {
        String str = (getUnitType().getUnitTypeDescriptionShort() + "(pos:" + ((int) this.posX) + "," + ((int) this.posY) + " id:" + this.objectId + VariableScope.nullOrMissingString) + ", hp:" + this.currentHealth + ", dead:" + this.isDead + ", deleted:" + super.isDestroyed + " tags:" + getTags();
        if (this.team != null) {
            str = str + " t:" + this.team.teamId;
        }
        return str + ")";
    }

    /* JADX INFO: renamed from: cD */
    public float getRenderScale() {
        return 1.0f;
    }

    /* JADX INFO: renamed from: cE */
    public RectF getVisibilityBounds() {
        GameEngine gameEngine = GameEngine.getInstance();
        float maxHealth = getRenderScale();
        dA.a((this.posX - (this.eu * maxHealth)) - gameEngine.viewpointXSnapped, (this.posY - (this.ev * maxHealth)) - gameEngine.viewpointYSnapped, (this.posX + (this.eu * maxHealth)) - gameEngine.viewpointXSnapped, (this.posY + (this.ev * maxHealth)) - gameEngine.viewpointYSnapped);
        return dA;
    }

    /* JADX INFO: renamed from: cF */
    public RectF getUnitBounds() {
        GameEngine gameEngine = GameEngine.getInstance();
        RectF rectF = dA;
        float f = gameEngine.viewpointXSnapped;
        float f2 = gameEngine.viewpointYSnapped;
        float f3 = this.eu;
        float f4 = this.ev;
        rectF.a = (this.posX - f3) - f;
        rectF.c = (this.posX + f3) - f;
        rectF.b = (this.posY - f4) - f2;
        rectF.d = (this.posY + f4) - f2;
        return rectF;
    }

    /* JADX INFO: renamed from: cG */
    public boolean hasShadowFrames() {
        return false;
    }

    public Rect a_(boolean z) {
        dC.a = 0;
        dC.b = 0;
        dC.c = 0 + this.es;
        dC.d = 0 + this.et;
        return dC;
    }

    public Rect a(boolean z, int i) {
        int i2 = 0 + (i * this.es);
        dC.a(i2, 0, i2 + this.es, 0 + this.et);
        return dC;
    }

    public Rect a(boolean z, int i, int i2) {
        int i3 = this.es;
        int i4 = this.et;
        int i5 = i * i3;
        int i6 = i2 * i4;
        dC.a = i5;
        dC.b = i6;
        dC.c = i5 + i3;
        dC.d = i6 + i4;
        return dC;
    }

    public boolean a(BaseUnit baseUnit, float f) {
        return false;
    }

    public void applyTypeName(String str) {
    }

    /* JADX INFO: renamed from: cH */
    public final boolean isTouchingWater() {
        if (!isOverWater() || this.posZ > 2.0f) {
            return false;
        }
        return true;
    }

    /* JADX INFO: renamed from: cI */
    public boolean isOverCliff() {
        return GameViewUtils.isOverCliff(this.posX, this.posY);
    }

    /* JADX INFO: renamed from: cJ */
    public boolean isOverWater() {
        return GameViewUtils.isOverWater(this.posX, this.posY);
    }

    /* JADX INFO: renamed from: cK */
    public boolean isOverLiquid() {
        return GameViewUtils.isOverLiquid(this.posX, this.posY);
    }

    public int computeMassHealthHash() {
        return (((0 * 31) + ((int) getPushMass())) * 31) + ((int) this.maxHealth);
    }

    public int getUpgradeCost() {
        return getUnitType().getUnitCostAtLevel(getUpgradeLevel());
    }

    /* JADX INFO: renamed from: cM */
    public UnitPrice getBuildPrice() {
        return getUnitType().getUnitPriceAtLevel(getUpgradeLevel());
    }

    /* JADX INFO: renamed from: cN */
    public UnitPrice getReclaimPrice() {
        return null;
    }

    public PointF a(float f, float f2, float f3, float f4, float f5) {
        float fDistance = 0.0f;
        if (f3 > 0.1d && this.isMoving) {
            float f6 = 1.0f / f3;
            for (int i = 0; i < 3; i++) {
                PointF pointFCalculateMaxAttackRange = calculateMaxAttackRange(fDistance);
                fDistance = Utility.distance(f, f2, pointFCalculateMaxAttackRange.x, pointFCalculateMaxAttackRange.y) * f6;
            }
        }
        if (fDistance > f4) {
            fDistance = f4;
        }
        PointF pointFCalculateMaxAttackRange2 = calculateMaxAttackRange(fDistance);
        float fDistanceSq = Utility.distanceSq(f, f2, pointFCalculateMaxAttackRange2.x, pointFCalculateMaxAttackRange2.y);
        if (f5 >= 0.0f && f5 * f5 < fDistanceSq) {
            float angleBetweenPoints = Utility.getAngleBetweenPoints(f, f2, pointFCalculateMaxAttackRange2.x, pointFCalculateMaxAttackRange2.y);
            pointFCalculateMaxAttackRange2.x = f + (Utility.fastCos(angleBetweenPoints) * f5);
            pointFCalculateMaxAttackRange2.y = f2 + (Utility.fastSin(angleBetweenPoints) * f5);
        }
        dD.a(pointFCalculateMaxAttackRange2);
        return dD;
    }

    /* JADX INFO: renamed from: m */
    PointF calculateMaxAttackRange(float f) {
        dE.a(this.posX + (this.velocityX * f), this.posY + (this.velocityY * f));
        return dE;
    }

    /* JADX INFO: renamed from: o */
    public boolean isStayNeutral() {
        return false;
    }

    public boolean isCreateNeutral() {
        return false;
    }

    /* JADX INFO: renamed from: cO */
    public boolean canBeCapturedByAI() {
        return false;
    }

    public void applyUnitTeam(PlayerTeam playerTeam) {
        if (isCreateNeutral()) {
            setUnitTeam(PlayerTeam.TEAM_ALL);
        } else {
            setUnitTeam(playerTeam);
        }
    }

    /* JADX INFO: renamed from: B */
    public void setCommandTargetUnit(BaseUnit baseUnit) {
        if (baseUnit instanceof EditorOrBuilder) {
            baseUnit = null;
        }
        this.unitTarget2 = baseUnit;
    }

    /* JADX INFO: renamed from: cP */
    public void onUnitSpawned() {
    }

    /* JADX INFO: renamed from: g */
    public float getResourceRate() {
        return 0.0f;
    }

    /* JADX INFO: renamed from: cQ */
    public int getMaxConcurrentReclaimers() {
        return Integer.MAX_VALUE;
    }

    /* JADX INFO: renamed from: cR */
    public AnimationSet getSimilarResourcesTag() {
        return null;
    }

    public boolean g(BaseUnit baseUnit, boolean z) {
        return false;
    }

    public boolean h(BaseUnit baseUnit, boolean z) {
        return g(baseUnit, z);
    }

    /* JADX INFO: renamed from: cS */
    public int getReclaimSearchRange() {
        return 500;
    }

    public boolean c(OrderableUnit orderableUnit) {
        int unitTypeName = getMaxConcurrentReclaimers();
        if (unitTypeName < Integer.MAX_VALUE && d(orderableUnit) >= unitTypeName) {
            return true;
        }
        return false;
    }

    public int d(OrderableUnit orderableUnit) {
        UnitCommand currentWaypoint;
        int i = 0;
        PlayerTeam playerTeam = orderableUnit.team;
        BaseUnit[] baseUnitArrA = bE.a();
        int size = bE.size();
        for (int i2 = 0; i2 < size; i2++) {
            BaseUnit baseUnit = baseUnitArrA[i2];
            if (baseUnit.team == playerTeam && (baseUnit instanceof OrderableUnit) && (currentWaypoint = ((OrderableUnit) baseUnit).getCurrentWaypoint()) != null && currentWaypoint.getCommandType() == UnitCommandType.reclaim && currentWaypoint.targetUnit == this && baseUnit != orderableUnit) {
                i++;
            }
        }
        return i;
    }

    public int e(OrderableUnit orderableUnit) {
        UnitCommand currentWaypoint;
        int i = 0;
        PlayerTeam playerTeam = orderableUnit.team;
        BaseUnit[] baseUnitArrA = bE.a();
        int size = bE.size();
        for (int i2 = 0; i2 < size; i2++) {
            BaseUnit baseUnit = baseUnitArrA[i2];
            if (baseUnit.team == playerTeam && (baseUnit instanceof OrderableUnit) && (currentWaypoint = ((OrderableUnit) baseUnit).getCurrentWaypoint()) != null && currentWaypoint.getCommandType() == UnitCommandType.repair && currentWaypoint.targetUnit == this && baseUnit != orderableUnit) {
                i++;
            }
        }
        return i;
    }

    /* JADX INFO: renamed from: bl */
    public int getTechLevel() {
        return 1;
    }

    public boolean isHelperObject() {
        return false;
    }

    /* JADX INFO: renamed from: cT */
    public boolean isExcludedFromDefeatCheck() {
        return isHelperObject() || this.buildProgress < 1.0f || this.team == PlayerTeam.TEAM_UNKNOWN;
    }

    /* JADX INFO: renamed from: cU */
    public boolean isIncludedInUnitValue() {
        return !isHelperObject();
    }

    /* JADX INFO: renamed from: t */
    public boolean isUnselectable() {
        return false;
    }

    /* JADX INFO: renamed from: cV */
    public boolean isUnselectableAsTarget() {
        return isUnselectable();
    }

    /* JADX INFO: renamed from: cW */
    public boolean canNotBeGivenOrdersByPlayer() {
        return false;
    }

    public boolean d(BaseUnit baseUnit) {
        return true;
    }

    public void g(PlayerTeam playerTeam) {
        if (this.unitEffects == null || this.unitEffects.length != PlayerTeam.TEAM_NEUTRAL) {
            this.unitEffects = new UnitEffectData[PlayerTeam.TEAM_NEUTRAL];
            for (int i = 0; i < this.unitEffects.length; i++) {
                this.unitEffects[i] = new UnitEffectData();
            }
        }
        UnitEffectData unitEffectData = this.unitEffects[playerTeam.teamId];
        if (this.isDead) {
            if (unitEffectData.isActive && isVisibleToTeam(playerTeam)) {
                unitEffectData.isActive = false;
                return;
            }
            return;
        }
        if (isVisibleToTeam(playerTeam)) {
            unitEffectData.isActive = true;
            unitEffectData.unitLevel = getUpgradeLevel();
        }
    }

    /* JADX INFO: renamed from: cX */
    public void updateFogOfWarPreview() {
        GameEngine gameEngine = GameEngine.getInstance();
        if (gameEngine.playerTeam != null && this.team != gameEngine.playerTeam && gameEngine.playerTeam.teamId >= 0 && gameEngine.playerTeam.teamId < PlayerTeam.TEAM_NEUTRAL) {
            UnitEffectData unitEffectData = this.unitEffects[gameEngine.playerTeam.teamId];
            if (unitEffectData.buildPreview != null && unitEffectData.buildPreview.isDead) {
                unitEffectData.buildPreview = null;
            }
            if (unitEffectData.buildPreview == null && unitEffectData.isActive && !isVisibleToTeam(gameEngine.playerTeam)) {
                BuildPreview buildPreview = new BuildPreview();
                unitEffectData.buildPreview = buildPreview;
                buildPreview.unitType = getUnitType();
                buildPreview.worldX = this.posX;
                buildPreview.worldY = this.posY;
                buildPreview.isBuilding = false;
                buildPreview.team = this.team;
                buildPreview.previewUnitLevel = unitEffectData.unitLevel;
                buildPreview.placingTeam = gameEngine.playerTeam;
                buildPreview.isVisibleOnMinimap = c_();
                buildPreview.attachedUnit = this;
            }
        }
    }

    /* JADX INFO: renamed from: cY */
    public PointF getRenderOffset() {
        dG.a(0.0f, 0.0f);
        return dG;
    }

    /* JADX INFO: renamed from: cZ */
    public float getTileOffsetX() {
        return GameEngine.getInstance().tileMap.halfTileWorldSizeX;
    }

    /* JADX INFO: renamed from: da */
    public float getTileOffsetY() {
        return GameEngine.getInstance().tileMap.halfTileWorldSizeY;
    }

    /* JADX INFO: renamed from: db */
    public float getSelectionRadius() {
        final GameEngine instance = GameEngine.getInstance();
        return instance.tileMap.halfTileWorldSizeX + 2 + instance.gameUI.getUnitSelectionFadeEffect(this);
    }

    public Point a(TileMap tileMap, Point point) {
        point.worldX = (int) (((this.posX - getTileOffsetX()) + 1.0f) * tileMap.tileScaleX);
        point.worldY = (int) (((this.posY - getTileOffsetY()) + 1.0f) * tileMap.tileScaleY);
        return point;
    }

    public RectF a(TileMap tileMap, RectF rectF) {
        tileMap.setCursorTileIndexFromTileIndex((int) (((this.posX - getTileOffsetX()) + 1.0f) * tileMap.tileScaleX), (int) (((this.posY - getTileOffsetY()) + 1.0f) * tileMap.tileScaleY));
        float f = tileMap.cursorTileX;
        float f2 = tileMap.cursorTileY;
        Rect rectCd = getFootprintSize();
        rectF.a(f + (rectCd.a * tileMap.tileWorldSizeX), f2 + (rectCd.b * tileMap.tileWorldSizeY), f + ((rectCd.c + 1) * tileMap.tileWorldSizeX), f2 + ((rectCd.d + 1) * tileMap.tileWorldSizeY));
        return rectF;
    }

    /* JADX INFO: renamed from: dc */
    public void startFalling() {
    }

    /* JADX INFO: renamed from: dd */
    public boolean isExperimental() {
        return false;
    }

    public boolean isUnrepairable() {
        return false;
    }

    /* JADX INFO: renamed from: de */
    public AnimationSet getTags() {
        return null;
    }

    /* JADX INFO: renamed from: df */
    public StoredResources getCustomResources() {
        return this.unitCustomEffects;
    }

    public double a(Resource resource) {
        return this.unitCustomEffects.getAmount(resource);
    }

    /* JADX INFO: renamed from: dg */
    public AnimationTrackingManager getTrackingManager() {
        return this.unitCustomComponents;
    }

    /* JADX INFO: renamed from: dh */
    public AnimationSet getTrackingTags() {
        return null;
    }

    /* JADX INFO: renamed from: bd */
    public float getMaxEnergy() {
        return 0.0f;
    }

    /* JADX INFO: renamed from: di */
    public void applyBorrowedResources() {
    }

    /* JADX INFO: renamed from: dj */
    public void restoreBorrowedResources() {
    }

    public boolean isImageSmoothingWhenZoomedIn() {
        return false;
    }

    public boolean isLowHpFireDisabled() {
        return isBioUnit();
    }

    public boolean isLowHpSmokeDisabled() {
        return isBioUnit();
    }

    /* JADX INFO: renamed from: dn */
    public final AttachmentSlotDefinition getAttachmentData() {
        return this.attachmentData;
    }

    public String toString() {
        return "unit(id=" + this.objectId + ",type=" + getUnitType().getUnitTypeDescriptionShort() + ")";
    }

    public void r(float f) {
        if (f >= 1.0f) {
            if (!(this.buildProgress >= 1.0f)) {
                PlayerTeam.showUnit(this);
                this.buildProgress = 1.0f;
                PlayerTeam.hideUnit(this);
                return;
            }
            return;
        }
        if (this.buildProgress >= 1.0f) {
            PlayerTeam.showUnit(this);
            this.buildProgress = f;
            PlayerTeam.hideUnit(this);
            return;
        }
        this.buildProgress = f;
    }

    public final void a(UnitEventType unitEventType) {
        a(unitEventType, (BaseUnit) null, (AnimationSet) null, (VariableScope) null);
    }

    public final void a(UnitEventType unitEventType, BaseUnit baseUnit) {
        a(unitEventType, baseUnit, (AnimationSet) null, (VariableScope) null);
    }

    public void a(UnitEventType unitEventType, BaseUnit baseUnit, AnimationSet animationSet, VariableScope variableScope) {
    }

    public void h(float f) {
        this.rotationSpeed = f;
    }

    public int a(AnimationTag animationTag) {
        return 0;
    }

    public FastArrayList e(boolean z) {
        return null;
    }

    public boolean a(int i, int i2) {
        return false;
    }

    public void c(boolean z) {
    }

    /* JADX INFO: renamed from: do, reason: not valid java name */
    public float mo145do() {
        return this.radius;
    }

    /* JADX INFO: renamed from: dp */
    public boolean isShowSelectionIndicator() {
        return true;
    }

    /* JADX INFO: renamed from: bC */
    public void updateUnitMovement() {
    }

    /* JADX INFO: renamed from: dq */
    public final UnitPrice getCustomUnitPrice() {
        return this.unitCustomData;
    }

    /* JADX INFO: renamed from: dr */
    public final BaseUnit getParentUnit() {
        BaseUnit baseUnit = this.parentEntity;
        if (baseUnit == null && this.transportContainer != null) {
            baseUnit = this.transportContainer;
        }
        return baseUnit;
    }

    public void f(float f, float f2) {
        if (this.pendingPortalTransfer != null) return;
        this.posX = f;
        this.posY = f2;
        c(true);
    }
}
