package com.corrodinggames.rts.game.units;

import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.ScorchMark;
import com.corrodinggames.rts.game.ai.AIUnitGroupBase;
import com.corrodinggames.rts.game.ai.BaseZone;
import com.corrodinggames.rts.game.map.MapTile;
import com.corrodinggames.rts.game.map.TileMap;
import com.corrodinggames.rts.game.units.actions.AbstractUnitAction;
import com.corrodinggames.rts.game.units.actions.FilteredUnitAction;
import com.corrodinggames.rts.game.units.buildings.BaseBuilding;
import com.corrodinggames.rts.game.units.buildings.RepairBay;
import com.corrodinggames.rts.game.units.custom.AnimationSet;
import com.corrodinggames.rts.game.units.custom.CustomUnitConfigParser;
import com.corrodinggames.rts.game.units.custom.PlacementRules;
import com.corrodinggames.rts.game.units.custom.UnitEventType;
import com.corrodinggames.rts.game.units.custom.hooks.AttachmentSlotDefinition;
import com.corrodinggames.rts.game.units.custom.price.UnitPrice;
import com.corrodinggames.rts.game.units.effects.AirUnitEffectManager;
import com.corrodinggames.rts.game.units.spatial.UnitSpatialCallback;
import com.corrodinggames.rts.gameFramework.*;
import com.corrodinggames.rts.gameFramework.audio.SoundEngine;
import com.corrodinggames.rts.gameFramework.effects.*;
import com.corrodinggames.rts.gameFramework.graphics.GamePaint;
import com.corrodinggames.rts.gameFramework.graphics.GraphicsEngine;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import com.corrodinggames.rts.gameFramework.network.GameInputStream;
import com.corrodinggames.rts.gameFramework.network.GameOutputStream;
import com.corrodinggames.rts.gameFramework.pathfinding.PathEngine;
import com.corrodinggames.rts.gameFramework.pathfinding.Path;
import com.corrodinggames.rts.gameFramework.pathfinding.PathPoint;
import com.corrodinggames.rts.gameFramework.pathfinding.PathPositionProvider;
import com.corrodinggames.rts.gameFramework.utility.*;
import io.github.rwx.geometry.Point;
import io.github.rwx.geometry.PointF;
import io.github.rwx.geometry.Rect;
import io.github.rwx.geometry.RectF;
import io.github.rwx.render.canvas.*;
import io.github.rwx.render.canvas.CanvasBlendMode;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.y */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/y.class */
/**
 * 可接受命令的单位基类（战斗单位、建造单位、运输单位等）。
 *
 * <p>在 {@link BaseUnit} 的生命/碰撞基础上，本类增加：
 * <ul>
 *   <li><b>命令队列</b>：{@code waypoints} 保存移动/攻击/建造/维修等 {@link UnitCommand}，
 *       由 {@link UnitStateTracker} 逐条推进；</li>
 *   <li><b>攻击</b>：攻击模式、目标选择、炮塔旋转与开火节流；</li>
 *   <li><b>寻路</b>：目标点、重算阈值/冷却、路径点数组与卡住恢复；</li>
 *   <li><b>移动/转向</b>：按移动层维护速度与朝向，支持车体/炮塔独立旋转；</li>
 *   <li><b>运输与编队</b>：被运输单位、编队槽位、运输偏移；</li>
 *   <li><b>绘制</b>：队伍染色、选中/瘫痪覆盖、纹理缓存。</li>
 * </ul>
 *
 * <p>短名方法（{@code S/h/i/T/j} 等）是反编译保留的可覆写入口，子类会重写它们。
 * 所有状态修改都应在游戏线程进行；{@code update(float)} 只在该线程调用。
 */
public abstract class OrderableUnit extends UnitBase {

    /* JADX INFO: renamed from: M */
    // ---------------------------------------------------------------------
    // 渲染纹理与画笔缓存
    // ---------------------------------------------------------------------

    protected Texture baseTexture;

    /* JADX INFO: renamed from: N */
    protected Texture shadowTexture;

    /* JADX INFO: renamed from: a */
    // ---------------------------------------------------------------------
    // 移动恢复与节流
    // ---------------------------------------------------------------------

    private int blockedRecoveryMisses;

    /* JADX INFO: renamed from: b */
    private float blockedRecoveryTime;

    /* JADX INFO: renamed from: c */
    private float moveThrottle;

    /* JADX INFO: renamed from: d */
    private float transportRecoveryTime;

    /* JADX INFO: renamed from: e */
    private float transportRecoveryDelay;

    /* JADX INFO: renamed from: f */
    // ---------------------------------------------------------------------
    // 命令队列
    // ---------------------------------------------------------------------

    private int waypointCount;

    /* JADX INFO: renamed from: g */
    private UnitCommand[] waypoints;

    /* JADX INFO: renamed from: P */
    // ---------------------------------------------------------------------
    // 攻击与炮塔
    // ---------------------------------------------------------------------

    public AttackMode attackMode;

    /* JADX INFO: renamed from: W */
    public float pathRetryTimer;

    /* JADX INFO: renamed from: R */
    public BaseUnit attackTarget;

    /* JADX INFO: renamed from: S */
    public float turretRotation;

    /* JADX INFO: renamed from: T */
    public float targetTurretRotation;

    /* JADX INFO: renamed from: U */
    public float turretTurnSpeed;
    /* JADX INFO: renamed from: Q */
    int lastAttackTick;

    /* JADX INFO: renamed from: i */
    private int lastReclaimSearchTick;

    /* JADX INFO: renamed from: V */
    public float wayPointTimer;
    /* JADX INFO: renamed from: h */
    private boolean isActing;

    /* JADX INFO: renamed from: X */
    public float previousPathRetryTimer;

    /* JADX INFO: renamed from: Y */
    public float waypointDwellTimer;

    /* JADX INFO: renamed from: j */
    private boolean canAttack;

    /* JADX INFO: renamed from: k */
    private boolean isPathingActive;

    /* JADX INFO: renamed from: l */
    private float pathTargetX;

    /* JADX INFO: renamed from: m */
    private float pathTargetY;

    /* JADX INFO: renamed from: n */
    private int pathTargetRadius;

    /* JADX INFO: renamed from: o */
    private float lastPathTargetX;

    /* JADX INFO: renamed from: p */
    private float lastPathTargetY;

    /* JADX INFO: renamed from: q */
    private byte pathRetryCount;

    /* JADX INFO: renamed from: r */
    private int repathDistanceThreshold;
    /* JADX INFO: renamed from: s */
    private float repathCooldown;

    /* JADX INFO: renamed from: t */
    private boolean isLowPriority;

    /* JADX INFO: renamed from: Z */
    // ---------------------------------------------------------------------
    // 战斗记录
    // ---------------------------------------------------------------------

    public BaseUnit lastDamagedBy;

    /* JADX INFO: renamed from: aa */
    public int lastCollisionTick;
    /* JADX INFO: renamed from: ab */
    public float pendingCredits;

    /* JADX INFO: renamed from: ac */
    public int waypointSyncGroupId;

    /* JADX INFO: renamed from: ad */
    // ---------------------------------------------------------------------
    // 运输与编队
    // ---------------------------------------------------------------------

    public OrderableUnit transportedBy;
    /* JADX INFO: renamed from: ae */
    public boolean isTransportAttached;
    /* JADX INFO: renamed from: af */
    public boolean shouldMaintainFormation;

    /* JADX INFO: renamed from: ag */
    public int transportedUnitCount;
    /* JADX INFO: renamed from: ah */
    public short formationSlotIndex;

    /* JADX INFO: renamed from: ai */
    public float transportAttackAssistTimer;
    /* JADX INFO: renamed from: aj */
    public boolean inFormation;

    /* JADX INFO: renamed from: ak */
    public float transportOffsetX;

    /* JADX INFO: renamed from: al */
    public float transportOffsetY;
    /* JADX INFO: renamed from: am */
    public float formationSlotAngle;

    /* JADX INFO: renamed from: an */
    public int lastTransportPathUpdateTick;
    /* JADX INFO: renamed from: ao */
    public float formationSlotDistanceSq;
    /* JADX INFO: renamed from: ap */
    public boolean isFormationMember;
    /* JADX INFO: renamed from: aq */
    public float navigationAngle;
    /* JADX INFO: renamed from: ar */
    public boolean isSecondaryRecharging;
    /* JADX INFO: renamed from: as */
    public boolean isTargetSearchPending;
    /* JADX INFO: renamed from: au */
    // ---------------------------------------------------------------------
    // 路径位置与移动状态
    // ---------------------------------------------------------------------

    public PathPositionProvider pathPositionProvider;

    /* JADX INFO: renamed from: av */
    protected PositionData[] pathPositions;

    /* JADX INFO: renamed from: aw */
    protected int activePathCount;

    /* JADX INFO: renamed from: u */
    public boolean isPathIncomplete;
    /* JADX INFO: renamed from: v */
    private int totalPathPositions;
    /* JADX INFO: renamed from: w */
    private int longRangePathing;
    /* JADX INFO: renamed from: ax */
    public boolean needsRecalculation;

    /* JADX INFO: renamed from: ay */
    public boolean movementActiveThisFrame;

    /* JADX INFO: renamed from: az */
    public float bodyMovementFreezeTimer;

    /* JADX INFO: renamed from: aA */
    public float legacyMovementTimer;
    public AIUnitGroupBase aB;
    public BaseZone aC;
    public boolean aD;

    /* JADX INFO: renamed from: aF */
    public static final GamePaint selectedTeamPaint;
    public static final PointF aG;

    /* JADX INFO: renamed from: x */
    private GamePaint cachedBasePaint;

    /* JADX INFO: renamed from: y */
    private int cachedBasePaintColor;

    /* JADX INFO: renamed from: z */
    private GamePaint cachedSelectedPaint;

    /* JADX INFO: renamed from: A */
    private int cachedSelectedPaintColor;

    /* JADX INFO: renamed from: B */
    private static final Paint paralyzedOverlayPaint;
    private static int C;

    /* JADX INFO: renamed from: D */
    private static final GamePaint baseTeamTint;

    /* JADX INFO: renamed from: E */
    private static final GamePaint selectedTeamTint;
    public static UnitSpatialCallback aH;

    /* JADX INFO: renamed from: aI */
    // ---------------------------------------------------------------------
    // 附近单位空间查询
    // ---------------------------------------------------------------------

    public byte nearbyCollisionSize;

    /* JADX INFO: renamed from: aJ */
    public BaseUnit[] nearbyUnits;

    /* JADX INFO: renamed from: aK */
    public float[] nearbyUnitDistances;

    /* JADX INFO: renamed from: aL */
    public int nextCollisionQueryTick;
    public static final UnitList aM;
    public boolean aN;
    public boolean aO;
    static final UnitStateTracker aP;
    public static SingleTargetPassiveCallback aQ;
    public static SingleTargetPassiveCallback aR;
    public static MultiTurretPassiveTargetCallback aS;
    public static MultiTurretPassiveTargetCallback aT;
    Path aU;
    static FastArrayList aV;
    public static final PositionData aW;

    /* JADX INFO: renamed from: aX */
    protected static BlendColorFilter overlayFilterLightGreen;

    /* JADX INFO: renamed from: aY */
    protected static BlendColorFilter overlayFilterGreen;

    /* JADX INFO: renamed from: aZ */
    protected static BlendColorFilter overlayFilterRed;

    /* JADX INFO: renamed from: ba */
    protected static BlendColorFilter overlayFilterBlue;

    /* JADX INFO: renamed from: bb */
    protected static Paint overlayPaint1;

    /* JADX INFO: renamed from: bc */
    protected static Paint overlayPaint2;

    /* JADX INFO: renamed from: bd */
    protected static Paint overlayPaint3;

    /* JADX INFO: renamed from: be */
    static final PointF tempPointF1;
    protected static final Vector3D bf;

    /* JADX INFO: renamed from: bg */
    protected static final PointF tempPointF2;

    /* JADX INFO: renamed from: bh */
    protected static final PointF tempPointF3;
    protected static final Vector3D bi;

    /* JADX INFO: renamed from: bj */
    protected static final PointF tempPointF4;

    /* JADX INFO: renamed from: bk */
    static final Point tempPoint1;

    /* JADX INFO: renamed from: bl */
    static final Point tempPoint2;
    static final PointF bm;
    static final TriggerDebugAction bn;
    public static final NearestUnitFinder bo;

    /* JADX INFO: renamed from: bp */
    public FastArrayList activeStatusEffects;
    static FastArrayList bq;
    public static boolean L = false;
    public static final UnitCommand[] O = new UnitCommand[0];
    public static final PositionData[] at = new PositionData[0];

    /* JADX INFO: renamed from: aE */
    public static final GamePaint defaultTeamPaint = new GamePaint();

    public abstract Texture getBaseTexture();

    /* JADX INFO: renamed from: k */
    public abstract Texture getShadowTexture();

    public abstract Texture getTurretTexture(int i);

    public abstract boolean isMovable();

    /* JADX INFO: renamed from: m */
    public abstract float getAttackRange();

    /* JADX INFO: renamed from: b */
    public abstract float getAttackDelay(int i);

    /* JADX INFO: renamed from: A */
    public abstract float getMaxTurnSpeed();

    public abstract float getTurretTurnSpeed(int i);

    /* JADX INFO: renamed from: z */
    public abstract float getMoveSpeed();

    public abstract void fireProjectile(BaseUnit baseUnit, int i);

    static {
        defaultTeamPaint.a(128, 255, 255, 255);
        defaultTeamPaint.o();
        selectedTeamPaint = new GamePaint();
        selectedTeamPaint.a(defaultTeamPaint);
        selectedTeamPaint.a(true);
        selectedTeamPaint.d(true);
        selectedTeamPaint.b(true);
        selectedTeamPaint.o();
        aG = new PointF();
        paralyzedOverlayPaint = new Paint();
        baseTeamTint = createTintPaint(false);
        selectedTeamTint = createTintPaint(true);
        aH = new UnitSpatialCallback() { // from class: com.corrodinggames.rts.game.units.y.1
            @Override // com.corrodinggames.rts.game.units.spatial.UnitSpatialCallback
            public void callback(OrderableUnit orderableUnit, float f, BaseUnit baseUnit) {
                orderableUnit.resolveSoftCollisionWithUnit(baseUnit, f, true);
            }
        };
        aM = new UnitList();
        aP = new UnitStateTracker();
        aQ = new SingleTargetPassiveCallback(true);
        aR = new SingleTargetPassiveCallback(false);
        aS = new MultiTurretPassiveTargetCallback(true);
        aT = new MultiTurretPassiveTargetCallback(false);
        aV = new FastArrayList();
        aW = new PositionData();
        overlayFilterLightGreen = new BlendColorFilter(ArgbColor.a(200, 255, 200), CanvasBlendMode.Multiply);
        overlayFilterGreen = new BlendColorFilter(ArgbColor.a(70, 255, 70), CanvasBlendMode.Multiply);
        overlayFilterRed = new BlendColorFilter(ArgbColor.a(255, 40, 40), CanvasBlendMode.Multiply);
        overlayFilterBlue = new BlendColorFilter(ArgbColor.a(120, 120, 255), CanvasBlendMode.Multiply);
        overlayPaint1 = GameViewUtils.createSimplePaint();
        overlayPaint2 = GameViewUtils.createSimplePaint();
        overlayPaint3 = GameViewUtils.createSimplePaint();
        tempPointF1 = new PointF();
        bf = new Vector3D();
        tempPointF2 = new PointF();
        tempPointF3 = new PointF();
        bi = new Vector3D();
        tempPointF4 = new PointF();
        tempPoint1 = new Point();
        tempPoint2 = new Point();
        bm = new PointF();
        bn = new TriggerDebugAction();
        bo = new NearestUnitFinder();
        bq = new FastArrayList();
    }

    /* JADX INFO: renamed from: b */
    /** 延长身体冻结计时；只在更长的冻结请求时更新。 */
    public void setBodyMovementFreezeTimer(float freezeSeconds) {
        if (this.bodyMovementFreezeTimer < freezeSeconds) {
            this.bodyMovementFreezeTimer = freezeSeconds;
        }
    }

    /** 选择圈画笔：开启抗锯齿时用带队伍色的版本。 */
    /* JADX INFO: renamed from: R */
    public Paint getSelectionPaint() {
        return isRenderAntiAliasEnabled() ? selectedTeamPaint : defaultTeamPaint;
    }

    /**
     * 通过序列化复制命令队列，确保目标单位 id 等字段按联机格式一致地重建。
     * 目标单位数量受目标自身命令槽上限限制。
     */
    /* JADX INFO: renamed from: a */
    public static void copyWaypoints(OrderableUnit source, OrderableUnit target) {
        try {
            GameOutputStream output = new GameOutputStream();
            int count = source.waypointCount;
            for (int index = 0; index < count; index++) {
                source.waypoints[index].serialize(output);
            }

            GameInputStream input = new GameInputStream(output.toByteArray());
            target.waypointCount = count;
            for (int index = 0; index < count; index++) {
                int slot = index;
                target.ensureWaypointCapacityForIndex(slot);
                if (slot >= target.waypoints.length) {
                    GameEngine.logColored("Too many waypoints:" + index);
                    slot = target.waypoints.length - 1;
                }
                if (target.waypoints[slot] == null) {
                    target.waypoints[slot] = new UnitCommand();
                }
                target.waypoints[slot].deserialize(input);
                target.waypoints[slot].resolveTargetUnitFromId();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public OrderableUnit(boolean z) {
        super(z);
        this.waypointCount = 0;
        this.waypoints = O;
        this.attackMode = AttackMode.onlyInRange;
        this.lastAttackTick = -9999;
        this.lastReclaimSearchTick = -9999;
        this.pathTargetX = 3.0f;
        this.pathTargetY = 3.0f;
        this.inFormation = false;
        this.transportOffsetX = 0.0f;
        this.transportOffsetY = 0.0f;
        this.formationSlotAngle = 0.0f;
        this.lastTransportPathUpdateTick = 0;
        this.formationSlotDistanceSq = 0.0f;
        this.navigationAngle = -999.0f;
        this.isSecondaryRecharging = false;
        this.isTargetSearchPending = false;
        this.pathPositions = at;
        this.activePathCount = 0;
        this.totalPathPositions = 0;
        this.needsRecalculation = true;
        this.cachedBasePaint = null;
        this.cachedSelectedPaint = null;
        this.nearbyCollisionSize = (byte) 0;
        this.nextCollisionQueryTick = -9999;
        this.aU = null;
    }

    /* JADX INFO: renamed from: g */
    public static void updateAllUnitCollisions(float f) {
        byte b;
        float f2;
        GameEngine gameEngine = GameEngine.getInstance();
        gameEngine.performanceProfiler.a(ProfilerSection.update_do_all_collisions);
        int i = gameEngine.gameTimeMillis;
        UnitList unitList = aM;
        BaseUnit[] baseUnitArrA = BaseUnit.bE.a();
        int size = BaseUnit.bE.size();
        for (int i2 = 0; i2 < size; i2++) {
            baseUnitArrA[i2].recomputeCollisionGroup();
        }
        for (int i3 = 0; i3 < size; i3++) {
            if (baseUnitArrA[i3] instanceof OrderableUnit) {
                OrderableUnit orderableUnit = (OrderableUnit) baseUnitArrA[i3];
                if ((orderableUnit.movementActiveThisFrame || orderableUnit.collisionActive) && orderableUnit.isMovable() && orderableUnit.nextCollisionQueryTick <= i) {
                    orderableUnit.collisionActive = false;
                    orderableUnit.movementActiveThisFrame = true;
                    if (orderableUnit.isMoving) {
                        f2 = orderableUnit.radius + 7.0f;
                        if (orderableUnit.nearbyCollisionSize > 9) {
                            orderableUnit.nextCollisionQueryTick = i + 200 + (i3 % 50);
                        } else {
                            orderableUnit.nextCollisionQueryTick = i + 50 + (i3 % 50);
                        }
                    } else {
                        f2 = orderableUnit.radius + 5.0f;
                        orderableUnit.nextCollisionQueryTick = i + 250 + (i3 % 50);
                    }
                    orderableUnit.nearbyCollisionSize = (byte) 0;
                    unitList.clear();
                    gameEngine.unitSpatialIndex.b(orderableUnit.posX, orderableUnit.posY, f2, unitList);
                    BaseUnit[] baseUnitArrA2 = unitList.a();
                    int i4 = unitList.b;
                    for (int i5 = 0; i5 < i4; i5++) {
                        orderableUnit.resolveSoftCollisionWithUnit(baseUnitArrA2[i5], f, true);
                    }
                    if (orderableUnit.nearbyCollisionSize > 9 && orderableUnit.timeAliveStamp > i - 400) {
                        orderableUnit.nextCollisionQueryTick = gameEngine.gameTimeMillis + 5 + (i3 % 5);
                        orderableUnit.collisionActive = true;
                    }
                }
            }
        }
        gameEngine.performanceProfiler.b(ProfilerSection.update_do_all_collisions);
        gameEngine.performanceProfiler.a(ProfilerSection.update_do_all_collisions2);
        for (int i6 = 0; i6 < size; i6++) {
            if (baseUnitArrA[i6] instanceof OrderableUnit) {
                OrderableUnit orderableUnit2 = (OrderableUnit) baseUnitArrA[i6];
                if (orderableUnit2.movementActiveThisFrame && (b = orderableUnit2.nearbyCollisionSize) > 0 && orderableUnit2.isMovable()) {
                    if (!orderableUnit2.collisionActive) {
                        orderableUnit2.collisionActive = true;
                    }
                    for (int i7 = 0; i7 < b; i7++) {
                        orderableUnit2.resolveSoftCollisionWithUnit(orderableUnit2.nearbyUnits[i7], f, false);
                    }
                }
            }
        }
        gameEngine.performanceProfiler.b(ProfilerSection.update_do_all_collisions2);
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: b */
    public void setUnitTeam(PlayerTeam playerTeam) {
        super.setUnitTeam(playerTeam);
        refreshTextures();
    }

    /** 重新解析基础/阴影纹理（换队、升级或外观变化后调用）。 */
    public void refreshTextures() {
        this.baseTexture = getBaseTexture();
        this.shadowTexture = getShadowTexture();
    }

    /** 子类可覆写的炮塔横向偏移；默认 0。 */
    public float getTurretOffsetX(int turretIndex) {
        return 0.0f;
    }

    /** 子类可覆写的炮塔纵向偏移；默认 0。 */
    public float getTurretOffsetY(int turretIndex) {
        return 0.0f;
    }

    /** 子类可覆写的特殊炮塔纹理；默认无。 */
    public Texture getSpecialTurretTexture() {
        return null;
    }

    /**
     * 取队伍染色画笔。
     * 瘫痪单位使用固定的覆盖色；普通单位按“选中/未选中”各自缓存一支画笔，
     * 只有颜色或滤镜变化时才重新设置。
     */
    public Paint getTintPaint(int color, ColorFilter colorFilter, boolean selected) {
        Paint paint;
        int previousColor;
        if (color == -1 && colorFilter == null) {
            return selected ? selectedTeamTint : baseTeamTint;
        }
        if (this.isUnitParalyzed) {
            if (colorFilter == null) {
                paint = paralyzedOverlayPaint;
                previousColor = C;
                C = color;
            } else {
                paint = paralyzedOverlayPaint;
                previousColor = -1;
                if (colorFilter == overlayFilterRed) {
                    paint = overlayPaint2;
                }
                if (colorFilter == overlayFilterGreen) {
                    paint = overlayPaint1;
                }
                if (colorFilter == overlayFilterBlue) {
                    paint = overlayPaint3;
                }
            }
        } else if (selected) {
            if (this.cachedSelectedPaint == null) {
                this.cachedSelectedPaint = createTintPaint(true);
            }
            paint = this.cachedSelectedPaint;
            previousColor = this.cachedSelectedPaintColor;
            this.cachedSelectedPaintColor = color;
        } else {
            if (this.cachedBasePaint == null) {
                this.cachedBasePaint = createTintPaint(false);
            }
            paint = this.cachedBasePaint;
            previousColor = this.cachedBasePaintColor;
            this.cachedBasePaintColor = color;
        }
        if (previousColor != color) {
            paint.b(color);
        }
        if (paint.h() != colorFilter) {
            paint.a(colorFilter);
        }
        return paint;
    }

    /** 创建带/不带抗锯齿的染色画笔。 */
    public static GamePaint createTintPaint(boolean antiAlias) {
        GamePaint paint = new GamePaint();
        paint.a(antiAlias);
        paint.d(antiAlias);
        paint.b(antiAlias);
        return paint;
    }

    @Override
    // com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.PositionedObject, com.corrodinggames.rts.gameFramework.GameObject, com.corrodinggames.rts.gameFramework.Serializable
    public void a(GameOutputStream gameOutputStream) throws IOException {
        gameOutputStream.writeFloat(this.blockedRecoveryTime);
        gameOutputStream.writeFloat(this.moveThrottle);
        gameOutputStream.writeFloat(this.movementLevels[0].rotation);
        gameOutputStream.writeInt(this.waypointCount);
        int i = this.waypointCount;
        gameOutputStream.writeInt(i);
        for (int i2 = 0; i2 < i; i2++) {
            this.waypoints[i2].serialize(gameOutputStream);
        }
        gameOutputStream.writeEnumOrdinal(this.attackMode);
        BaseUnit baseUnit = this.attackTarget;
        if (baseUnit != null && baseUnit.isDead) {
            baseUnit = null;
        }
        gameOutputStream.writeUnitIdOrNullBaseUnit(baseUnit);
        gameOutputStream.writeFloat(this.turretRotation);
        gameOutputStream.writeFloat(this.turretTurnSpeed);
        gameOutputStream.writeFloat(this.wayPointTimer);
        gameOutputStream.writeDebugMessage("pathing_active:");
        gameOutputStream.writeBoolean(this.isPathingActive);
        gameOutputStream.writeFloat(this.pathTargetX);
        gameOutputStream.writeFloat(this.pathTargetY);
        gameOutputStream.writeFloat(this.repathCooldown);
        gameOutputStream.writeOrderableUnit(this.transportedBy);
        gameOutputStream.writeBoolean(this.isTransportAttached);
        gameOutputStream.writeBoolean(this.shouldMaintainFormation);
        gameOutputStream.writeBoolean(this.inFormation);
        gameOutputStream.writeFloat(this.transportOffsetX);
        gameOutputStream.writeFloat(this.transportOffsetY);
        gameOutputStream.writeFloat(this.formationSlotAngle);
        gameOutputStream.writeInt(this.lastTransportPathUpdateTick);
        gameOutputStream.writeInt(this.waypointSyncGroupId);
        gameOutputStream.writeDebugMessage("activePathCount:");
        gameOutputStream.writeInt(this.activePathCount);
        for (int i3 = 0; i3 < this.activePathCount; i3++) {
            this.pathPositions[i3].a(gameOutputStream);
        }
        gameOutputStream.writeInt(this.activePathCount);
        gameOutputStream.writeInt(this.totalPathPositions);
        if (gameOutputStream.isDebugStream()) {
        }
        gameOutputStream.writeByte(12);
        gameOutputStream.writeFloat(this.lastPathTargetX);
        gameOutputStream.writeFloat(this.lastPathTargetY);
        gameOutputStream.writeFloat(this.transportRecoveryTime);
        gameOutputStream.writeFloat(this.transportRecoveryDelay);
        gameOutputStream.writeBoolean(this.isPathIncomplete);
        gameOutputStream.writeFloat(this.transportAttackAssistTimer);
        gameOutputStream.writeInt(this.pathTargetRadius);
        gameOutputStream.writeFloat(this.pathRetryTimer);
        gameOutputStream.writeFloat(this.navigationAngle);
        gameOutputStream.writeBoolean(this.isSecondaryRecharging);
        gameOutputStream.writeBoolean(this.isTargetSearchPending);
        gameOutputStream.writeShort(this.formationSlotIndex);
        gameOutputStream.writeFloat(this.pendingCredits);
        gameOutputStream.writeInt(this.longRangePathing);
        gameOutputStream.writeFloat(this.previousPathRetryTimer);
        gameOutputStream.writeFloat(this.bodyMovementFreezeTimer);
        gameOutputStream.writeFloat(this.legacyMovementTimer);
        AirUnitEffectManager.a(this, gameOutputStream);
        super.a(gameOutputStream);
    }

    /** 向所有移动层广播一个参数值（例如统一转向速度）。 */
    public final void broadcastMovementLevelValue(int value) {
        int techLevel = getTechLevel();
        for (int level = 0; level < techLevel; level++) {
            this.movementLevels[level].a(value);
        }
    }

    @Override
    // com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.PositionedObject, com.corrodinggames.rts.gameFramework.GameObject
    public void a(GameInputStream gameInputStream) throws IOException {
        this.blockedRecoveryTime = gameInputStream.readFloat();
        this.moveThrottle = gameInputStream.readFloat();
        this.movementLevels[0].rotation = gameInputStream.readFloat();
        this.waypointCount = gameInputStream.collectionSize(gameInputStream.readInt());
        if (this.waypointCount > 0) {
            ensureWaypointCapacityForIndex(Utility.min(this.waypointCount - 1, 29));
        }
        int i = 30;
        if (gameInputStream.getProtocolVersion() >= 42) {
            i = gameInputStream.collectionSize(gameInputStream.readInt());
        }
        for (int i2 = 0; i2 < i; i2++) {
            int length = i2;
            ensureWaypointCapacityForIndex(length);
            if (length >= this.waypoints.length) {
                GameEngine.logColored("Too many waypoints:" + i2);
                length = this.waypoints.length - 1;
            }
            if (this.waypoints[length] == null) {
                this.waypoints[length] = new UnitCommand();
            }
            this.waypoints[length].deserialize(gameInputStream);
        }
        this.attackMode = (AttackMode) gameInputStream.readEnumOrdinalOrNull(AttackMode.class);
        if (this.attackMode == AttackMode.outOfRange) {
            if (!isMovable()) {
                this.attackMode = AttackMode.onlyInRange;
            }
            if (gameInputStream.getProtocolVersion() < 74) {
                this.attackMode = AttackMode.onlyInRange;
            }
        }
        long attackTargetUnitId = gameInputStream.readUnitId();
        this.turretRotation = gameInputStream.readFloat();
        this.turretTurnSpeed = gameInputStream.readFloat();
        this.wayPointTimer = gameInputStream.readFloat();
        this.isPathingActive = gameInputStream.readBoolean();
        this.pathTargetX = gameInputStream.readFloat();
        this.pathTargetY = gameInputStream.readFloat();
        this.repathCooldown = gameInputStream.readFloat();
        setTransportParent(gameInputStream.readOrderableUnit());
        this.isTransportAttached = gameInputStream.readBoolean();
        this.shouldMaintainFormation = gameInputStream.readBoolean();
        this.inFormation = gameInputStream.readBoolean();
        this.transportOffsetX = gameInputStream.readFloat();
        this.transportOffsetY = gameInputStream.readFloat();
        this.formationSlotAngle = gameInputStream.readFloat();
        this.lastTransportPathUpdateTick = gameInputStream.readInt();
        if (gameInputStream.getProtocolVersion() >= 18) {
            this.waypointSyncGroupId = gameInputStream.readInt();
        }
        if (gameInputStream.getProtocolVersion() >= 21) {
            int i3 = gameInputStream.collectionSize(gameInputStream.readInt());
            for (int i4 = 0; i4 < i3; i4++) {
                ensurePathPositionCapacityForIndex(i4);
                if (this.pathPositions[i4] == null) {
                    this.pathPositions[i4] = new PositionData();
                }
                this.pathPositions[i4].a(gameInputStream);
            }
        } else {
            for (int i5 = 0; i5 < 60; i5++) {
                ensurePathPositionCapacityForIndex(i5);
                if (this.pathPositions[i5] == null) {
                    this.pathPositions[i5] = new PositionData();
                }
                this.pathPositions[i5].a(gameInputStream);
            }
        }
        this.activePathCount = gameInputStream.readInt();
        this.totalPathPositions = gameInputStream.readInt();
        byte b = gameInputStream.readByte();
        if (b >= 1) {
            this.lastPathTargetX = gameInputStream.readFloat();
            this.lastPathTargetY = gameInputStream.readFloat();
        }
        if (b >= 2) {
            this.transportRecoveryTime = gameInputStream.readFloat();
            this.transportRecoveryDelay = gameInputStream.readFloat();
        }
        if (b >= 3) {
            this.isPathIncomplete = gameInputStream.readBoolean();
        }
        if (b >= 4) {
            this.transportAttackAssistTimer = gameInputStream.readFloat();
            this.pathTargetRadius = gameInputStream.readInt();
        }
        if (b >= 5) {
            this.pathRetryTimer = gameInputStream.readFloat();
        }
        if (b >= 6) {
            this.navigationAngle = gameInputStream.readFloat();
            this.isSecondaryRecharging = gameInputStream.readBoolean();
            this.isTargetSearchPending = gameInputStream.readBoolean();
        }
        if (b >= 7) {
            this.formationSlotIndex = gameInputStream.readShortValue();
        }
        if (b >= 8) {
            this.pendingCredits = gameInputStream.readFloat();
        }
        if (b >= 9) {
            this.longRangePathing = gameInputStream.readInt();
        }
        if (b >= 10) {
            this.previousPathRetryTimer = gameInputStream.readFloat();
        }
        if (b >= 11) {
            this.bodyMovementFreezeTimer = gameInputStream.readFloat();
            this.legacyMovementTimer = gameInputStream.readFloat();
        }
        if (b >= 12) {
            AirUnitEffectManager.a(this, gameInputStream);
        }
        super.a(gameInputStream);
        if (!this.isDead) {
            this.attackTarget = (BaseUnit) gameInputStream.resolveObjectId(attackTargetUnitId, BaseUnit.class, false);
            for (int i6 = 0; i6 < this.waypointCount; i6++) {
                if (this.waypoints[i6] == null) {
                    GameEngine.log("readIn: convertUnitIds is null: " + i6 + " waypointsCount:" + this.waypointCount);
                } else {
                    this.waypoints[i6].resolveTargetUnitFromId(gameInputStream);
                }
            }
        }
        refreshTextures();
        if (this.isDead) {
            this.ew = true;
        }
    }

    public void logUnit(String str) {
        String unitTypeDescriptionShort;
        if (getUnitType() != null) {
            unitTypeDescriptionShort = getUnitType().getUnitTypeDescriptionShort();
        } else {
            unitTypeDescriptionShort = "<NO UNIT TYPE>";
        }
        GameEngine.log("(Unit log:" + unitTypeDescriptionShort + " id:" + this.objectId + "): " + str);
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: a */
    public void update(float delta) {
        if (this.pendingPortalTransfer != null) return;
        super.update(delta);

        // 1) 本帧移动标记与出生出口锁定计时
        this.movementActiveThisFrame = false;
        if (this.spawnExitLockTimer != 0.0f) {
            this.spawnExitLockTimer = Utility.moveTowardsZero(this.spawnExitLockTimer, delta);
        }
        if (this.isDead || !isAlive()) {
            return;
        }

        GameEngine gameEngine = GameEngine.getInstance();

        // 2) 身体冻结、旧移动计时与持续状态效果
        if (this.bodyMovementFreezeTimer > 0.0f) {
            this.bodyMovementFreezeTimer = Utility.moveTowardsZero(this.bodyMovementFreezeTimer, delta);
        }
        if (this.legacyMovementTimer > 0.0f) {
            this.legacyMovementTimer = Utility.moveTowardsZero(this.legacyMovementTimer, delta);
        }
        if (this.activeStatusEffects != null) {
            AirUnitEffectManager.a(this, delta);
        }

        // 3) 各移动层：怠速时缓慢回正到静止角
        float nextPosX = this.posX;
        float nextPosY = this.posY;
        int techLevel = getTechLevel();
        for (int level = 0; level < techLevel; level++) {
            UnitMovementData movement = this.movementLevels[level];
            if (movement.velocityY != 0.0f) {
                movement.velocityY = Utility.moveTowardsZero(movement.velocityY, delta);
                continue;
            }
            float restAngle = getTurretRestAngle(level);
            if (updateTurretIdleBehavior(level, delta) && movement.targetX != restAngle) {
                if (Utility.abs(Utility.rotateTowardsAngle(movement.targetX, restAngle, 360.0f)) < 0.5f) {
                    movement.velocityY = 20.0f;
                    movement.velocityX = 0.0f;
                } else {
                    rotateTurretTowards(delta, restAngle, level);
                }
            }
        }

        // 4) 命令/AI 移动逻辑（被运输等情况下跳过）
        if (!shouldSkipMovementLogic()) {
            updateMovementLogic(delta);
        }

        // 5) 移动层旋转量衰减
        for (int level = 0; level < techLevel; level++) {
            UnitMovementData movement = this.movementLevels[level];
            if (movement.rotation != 0.0f) {
                movement.rotation = Utility.moveTowardsZero(movement.rotation, delta);
            }
        }

        // 6) 车体移动：普通移动直接位移，滑动移动用加速度逼近目标速度
        boolean sliding = isSlidingMovement();
        boolean hasVelocity = this.velocityX != 0.0f || this.velocityY != 0.0f;
        if ((this.rotation != 0.0f || hasVelocity) && isMovable()) {
            float moveAngle = this.rotationSpeed;
            float moveSpeed = getMoveSpeed();
            if (isIgnoreMoveOrders()) {
                moveAngle = this.targetRotation;
            }

            if (!sliding) {
                float forwardDistance = moveSpeed * this.rotation * delta;
                nextPosX += Utility.fastCos(moveAngle) * forwardDistance;
                nextPosY += Utility.fastSin(moveAngle) * forwardDistance * getMoveYAxisScaling();
                if (hasVelocity) {
                    nextPosX += this.velocityX * delta;
                    nextPosY += this.velocityY * delta * getMoveYAxisScaling();
                    if (Utility.distanceSq(0.0f, 0.0f, this.velocityX, this.velocityY) > moveSpeed * moveSpeed) {
                        this.velocityX = (float) (((double) this.velocityX) - ((((double) this.velocityX) * 0.05d) * ((double) delta)));
                        this.velocityY = (float) (((double) this.velocityY) - ((((double) this.velocityY) * 0.05d) * ((double) delta)));
                    }
                    this.velocityX = Utility.distanceSq(this.velocityX, 0.0f, 0.5f * moveSpeed * delta);
                    this.velocityY = Utility.distanceSq(this.velocityY, 0.0f, 0.5f * moveSpeed * delta);
                }
            } else {
                float acceleration;
                float targetVelocityX;
                float targetVelocityY;
                if (this.rotation != 0.0f) {
                    acceleration = getMoveAccelerationSpeed() * 1.41f;
                    targetVelocityX = Utility.fastCos(moveAngle) * moveSpeed * this.rotation;
                    targetVelocityY = Utility.fastSin(moveAngle) * moveSpeed * this.rotation;
                } else {
                    acceleration = getMoveDecelerationSpeed() * 1.41f;
                    targetVelocityX = 0.0f;
                    targetVelocityY = 0.0f;
                }
                float velocityDeltaSq = Utility.distanceSq(
                        this.velocityX, this.velocityY, targetVelocityX, targetVelocityY);
                if (velocityDeltaSq > moveSpeed * moveSpeed) {
                    this.velocityX = (float) (((double) this.velocityX) - ((((double) this.velocityX) * 0.05d) * ((double) delta)));
                    this.velocityY = (float) (((double) this.velocityY) - ((((double) this.velocityY) * 0.05d) * ((double) delta)));
                }
                float maxVelocityChange = acceleration * delta;
                if (velocityDeltaSq < maxVelocityChange * maxVelocityChange) {
                    this.velocityX = targetVelocityX;
                    this.velocityY = targetVelocityY;
                } else {
                    float velocityAngle = Utility.getAngleBetweenPoints(
                            this.velocityX, this.velocityY, targetVelocityX, targetVelocityY);
                    this.velocityX += Utility.fastCos(velocityAngle) * maxVelocityChange;
                    this.velocityY += Utility.fastSin(velocityAngle) * maxVelocityChange;
                }
                nextPosX += this.velocityX * delta;
                nextPosY += this.velocityY * delta * getMoveYAxisScaling();
            }
            this.movementActiveThisFrame = true;
        }

        // 7) 外力/传送等写入的临时世界位移
        if (this.worldX != 0.0f || this.worldY != 0.0f) {
            this.worldX = Utility.clampTo255(this.worldX, -9.0f, 9.0f);
            this.worldY = Utility.clampTo255(this.worldY, -9.0f, 9.0f);
            nextPosX += this.worldX;
            nextPosY += this.worldY;
            this.worldY = 0.0f;
            this.worldX = 0.0f;
            this.movementActiveThisFrame = true;
        }

        // 8) 统一应用位置变化（含地形阻挡/卡住恢复）
        if (this.movementActiveThisFrame && isMovable() && this.parentEntity == null) {
            applyPositionChange(delta, gameEngine, nextPosX, nextPosY);
        }

        // 9) 命令要求重新计算路径
        if (this.needsRecalculation) {
            this.needsRecalculation = false;
            c(false);
            this.movementActiveThisFrame = true;
        }
    }

    /* JADX INFO: renamed from: a */
    private void applyPositionChange(float f, GameEngine gameEngine, float f2, float f3) {
        TileMap tileMap = gameEngine.tileMap;
        float f4 = tileMap.tileScaleX;
        float f5 = tileMap.tileScaleY;
        float f6 = this.posX * f4;
        float f7 = this.posY * f5;
        float f8 = f2 * f4;
        float f9 = f3 * f5;
        PointF pointFA = null;
        boolean z = false;
        int iMax = Utility.max(f6);
        int iMax2 = Utility.max(f7);
        int iMax3 = Utility.max(f8);
        int iMax4 = Utility.max(f9);
        if ((iMax != iMax3 || iMax2 != iMax4) && this.spawnExitLockTimer == 0.0f && gameEngine.pathfindingEngine.isTileBlockedForMovement(getMovementType(), iMax3, iMax4)) {
            if (iMax != iMax3 && iMax2 != iMax4) {
                boolean zA = gameEngine.pathfindingEngine.isTileBlockedForMovement(getMovementType(), iMax, iMax4);
                boolean zA2 = gameEngine.pathfindingEngine.isTileBlockedForMovement(getMovementType(), iMax3, iMax2);
                if (zA && zA2) {
                    z = true;
                    aG.a(f6, f7);
                    pointFA = aG;
                }
                if (pointFA == null && zA) {
                    pointFA = PathfindingUtils.a(getMovementType(), f6, f7, f8, f9, iMax, iMax4, false);
                }
                if (pointFA == null && zA2) {
                    pointFA = PathfindingUtils.a(getMovementType(), f6, f7, f8, f9, iMax3, iMax2, false);
                }
            }
            if (pointFA == null) {
                pointFA = PathfindingUtils.a(getMovementType(), f6, f7, f8, f9, iMax3, iMax4, false);
            }
            if (pointFA == null) {
                z = true;
                aG.a(f6, f7);
                pointFA = aG;
            }
        }
        boolean z2 = false;
        if (pointFA != null) {
            boolean z3 = false;
            if (gameEngine.pathfindingEngine.isTileBlockedForMovement(getMovementType(), iMax, iMax2) && !gameEngine.pathfindingEngine.isTileOccupied(getMovementType(), iMax3, iMax4)) {
                z3 = true;
            }
            if (!z3) {
                f2 = pointFA.x * tileMap.tileWorldSizeX;
                f3 = pointFA.y * tileMap.tileWorldSizeY;
                z2 = true;
            } else {
                z = false;
            }
        }
        if (z2) {
            this.blockedRecoveryTime += f;
            this.blockedRecoveryMisses = 0;
        } else if (this.blockedRecoveryTime != 0.0f && f > 0.0f) {
            this.blockedRecoveryMisses++;
            if (this.blockedRecoveryMisses >= 3) {
                this.blockedRecoveryTime = 0.0f;
            }
        }
        if (!z) {
            int iMax5 = Utility.max(f2 * f4);
            int iMax6 = Utility.max(f3 * f5);
            this.posX = f2;
            this.posY = f3;
            if (iMax != iMax5 || iMax2 != iMax6) {
                c(true);
            }
        }
    }

    public void setPositionAndUpdateFog(float f, float f2) {
        TileMap tileMap = GameEngine.getInstance().tileMap;
        float f3 = tileMap.tileScaleX;
        float f4 = tileMap.tileScaleY;
        int iMax = Utility.max(this.posX * f3);
        int iMax2 = Utility.max(this.posY * f4);
        int iMax3 = Utility.max(f * f3);
        int iMax4 = Utility.max(f2 * f4);
        this.posX = f;
        this.posY = f2;
        if (iMax != iMax3 || iMax2 != iMax4) {
            c(true);
        }
    }

    /* JADX INFO: renamed from: U */
    public void logDebugInfo() {
        String unitTypeDescriptionShort;
        if (getUnitType() != null) {
            unitTypeDescriptionShort = getUnitType().getUnitTypeDescriptionShort();
        } else {
            unitTypeDescriptionShort = "<NO UNIT TYPE>";
        }
        GameEngine.log("---- Debug for:" + unitTypeDescriptionShort + " id:" + this.objectId + "---");
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: a */
    public final void resolveSoftCollisionWithUnit(BaseUnit baseUnit, float f, boolean z) {
        if (isTransferUnavailable() || baseUnit.isTransferUnavailable()) return;
        int i;
        UnitCommand currentWaypoint;
        UnitCommand currentWaypoint2;
        if (baseUnit == this || (i = super.collisionGroup) == -1 || i != baseUnit.collisionGroup || this.targetUnit == baseUnit || baseUnit.targetUnit == this) {
            return;
        }
        float f2 = this.posX + this.worldX;
        float f3 = this.posY + this.worldY;
        float f4 = baseUnit.posX + baseUnit.worldX;
        float f5 = baseUnit.posY + baseUnit.worldY;
        float fDistanceSq = Utility.distanceSq(f2, f3, f4, f5);
        float f6 = this.radius + baseUnit.radius;
        if (z) {
            float f7 = fDistanceSq;
            if (fDistanceSq < f6 * f6) {
                f7 = 0.0f;
            }
            if (baseUnit instanceof OrderableUnit) {
                OrderableUnit orderableUnit = (OrderableUnit) baseUnit;
                byte b = orderableUnit.nearbyCollisionSize;
                for (int i2 = 0; i2 < b; i2++) {
                    if (orderableUnit.nearbyUnits[i2] == this) {
                        return;
                    }
                }
            }
            if (this.nearbyUnits == null) {
                this.nearbyUnits = new BaseUnit[10];
                this.nearbyUnitDistances = new float[10];
            }
            BaseUnit[] baseUnitArr = this.nearbyUnits;
            float[] fArr = this.nearbyUnitDistances;
            int i3 = -1;
            int i4 = 0;
            while (true) {
                if (i4 >= this.nearbyCollisionSize) {
                    break;
                }
                if (f7 >= fArr[i4]) {
                    i4++;
                } else {
                    i3 = i4;
                    break;
                }
            }
            if (i3 == -1) {
                if (this.nearbyCollisionSize < baseUnitArr.length) {
                    i3 = this.nearbyCollisionSize;
                } else {
                    return;
                }
            }
            if (this.nearbyCollisionSize < baseUnitArr.length) {
                this.nearbyCollisionSize = (byte) (this.nearbyCollisionSize + 1);
            }
            for (int i5 = this.nearbyCollisionSize - 1; i5 > i3; i5--) {
                baseUnitArr[i5] = baseUnitArr[i5 - 1];
            }
            baseUnitArr[i3] = baseUnit;
            fArr[i3] = f7;
            return;
        }
        if (fDistanceSq < f6 * f6 && !baseUnit.a(this, f) && !a(baseUnit, f)) {
            float angleBetweenPoints = Utility.getAngleBetweenPoints(f2, f3, f4, f5);
            float fSqrt = (f6 - ((float) Math.sqrt(fDistanceSq))) + 0.001f;
            if (fSqrt <= 0.0f) {
                return;
            }
            int iS = getSoftCollisionDivisor(baseUnit);
            int softCollisionDivisor = baseUnit.getSoftCollisionDivisor(this);
            int i6 = iS > softCollisionDivisor ? iS : softCollisionDivisor;
            if (i6 != 0) {
                float f8 = (fSqrt / i6) * f;
                if (f8 > fSqrt) {
                    f8 = fSqrt;
                }
                fSqrt = f8;
            }
            float f9 = fSqrt * 0.95f;
            if (f9 > 1.0f) {
                f9 *= 0.7f;
            }
            if (f9 > 3.0f) {
                f9 = 3.0f + ((f9 - 3.0f) * 0.7f);
            }
            if (f9 > 6.0f) {
                f9 = 6.0f + ((f9 - 6.0f) * 0.7f);
            }
            if (f9 > 10.0f) {
                f9 = 10.0f + ((f9 - 10.0f) * 0.7f);
            }
            float f10 = 0.0f;
            float fBN = getPushMass();
            float pushMass = baseUnit.getPushMass();
            OrderableUnit orderableUnit2 = null;
            if (baseUnit instanceof OrderableUnit) {
                orderableUnit2 = (OrderableUnit) baseUnit;
            }
            if (this.team == baseUnit.team) {
                boolean z2 = false;
                float f11 = 1.7f;
                if (orderableUnit2 != null) {
                    OrderableUnit orderableUnit3 = orderableUnit2;
                    if (this.pathRetryTimer > 200.0f || orderableUnit3.pathRetryTimer > 200.0f) {
                        f11 = 5.0f;
                    }
                    if (this.transportedBy == orderableUnit3) {
                        pushMass *= f11;
                        z2 = true;
                    }
                    if (orderableUnit3.transportedBy == this) {
                        fBN *= f11;
                        z2 = true;
                    }
                    if (!z2) {
                        if (this.isTransportAttached && orderableUnit3.transportedBy != null) {
                            fBN *= f11;
                        } else if (orderableUnit3.isTransportAttached && this.transportedBy != null) {
                            pushMass *= f11;
                        } else if (this.moveThrottle == 0.0f && orderableUnit3.moveThrottle != 0.0f) {
                            fBN *= f11;
                        } else if (orderableUnit3.moveThrottle == 0.0f && this.moveThrottle != 0.0f) {
                            pushMass *= f11;
                        }
                    }
                }
            }
            if (baseUnit instanceof MovableUnit) {
                f10 = fBN / (fBN + pushMass);
            }
            float f12 = 1.0f - f10;
            float fFastCos = Utility.fastCos(angleBetweenPoints);
            float fFastSin = Utility.fastSin(angleBetweenPoints);
            if (baseUnit instanceof MovableUnit) {
                float f13 = f9 * f10;
                baseUnit.worldX += fFastCos * f13;
                baseUnit.worldY += fFastSin * f13;
            }
            float f14 = f9 * f12;
            this.worldX -= fFastCos * f14;
            this.worldY -= fFastSin * f14;
            int i7 = GameEngine.getInstance().currentTick;
            this.lastDamagedBy = baseUnit;
            this.lastCollisionTick = i7;
            if (orderableUnit2 != null) {
                OrderableUnit orderableUnit4 = orderableUnit2;
                orderableUnit4.lastDamagedBy = this;
                orderableUnit4.lastCollisionTick = i7;
                if (this.waypointSyncGroupId != 0 && this.waypointSyncGroupId == orderableUnit4.waypointSyncGroupId) {
                    if (getCurrentWaypoint() == null && (currentWaypoint2 = orderableUnit4.getCurrentWaypoint()) != null && (currentWaypoint2.commandType == UnitCommandType.move || currentWaypoint2.commandType == UnitCommandType.attackMove)) {
                        orderableUnit4.advanceWaypoint();
                    }
                    if (orderableUnit4.getCurrentWaypoint() == null && (currentWaypoint = getCurrentWaypoint()) != null) {
                        if (currentWaypoint.commandType == UnitCommandType.move || currentWaypoint.commandType == UnitCommandType.attackMove) {
                            advanceWaypoint();
                        }
                    }
                }
            }
        }
    }

    /** 升级等级；基础可命令单位固定为 1，子类可覆写。 */
    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: V */
    public int getUpgradeLevel() {
        return 1;
    }

    /** 子类的升级钩子；默认无行为。 */
    public void applyUpgradeLevel(int upgradeLevel) {
    }

    /** 记录“单位已升级”到战争日志（只对本地玩家队伍）。 */
    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX INFO: renamed from: W */
    public void logUnitUpgraded() {
        GameEngine gameEngine = GameEngine.getInstance();
        if (this.team == gameEngine.playerTeam) {
            gameEngine.gameUI.warLogDisplay.logUnitUpgraded(this);
        }
    }

    /* JADX INFO: renamed from: b */
    /**
     * 让车体或炮塔转向世界坐标点。
     * 返回尚未转完的角度（0 表示已对齐）。
     */
    public float rotateTowardWorldPoint(float turnDelta, float targetWorldX, float targetWorldY) {
        if (isFixedFiring()) {
            if (isBuildingInstance()) {
                return 0.0f;
            }
            return faceTowardPosition(turnDelta,
                    Utility.getAngleBetweenPoints(this.posX, this.posY, targetWorldX, targetWorldY));
        }
        if (getTechLevel() < 1) {
            return 0.0f;
        }
        int turretIndex = getDefaultTurretIndex();
        if (turretIndex == -1) {
            turretIndex = 0;
        }
        PointF turretPosition = getTurretMuzzlePosition(turretIndex);
        float targetAngle = Utility.getAngleBetweenPoints(
                turretPosition.x, turretPosition.y, targetWorldX, targetWorldY);
        this.movementLevels[turretIndex].a(70);
        return rotateTurretTowards(turnDelta, targetAngle, turretIndex);
    }

    /** 让车体朝向指定角度；必要时允许倒车转向。 */
    /* JADX INFO: renamed from: c */
    public float faceTowardPosition(float turnDelta, float targetAngle) {
        boolean stopWhenAligned = false;
        boolean allowReverse = false;
        if (this.isRotating && canReverse()) {
            stopWhenAligned = true;
            allowReverse = true;
        }
        return rotateToward(turnDelta, targetAngle, stopWhenAligned, allowReverse);
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    public void h(float targetAngle) {
        float deltaAngle = Utility.rotateTowardsAngle(this.rotationSpeed, targetAngle, 360.0f);
        if (Utility.abs(deltaAngle) > 0.01d) {
            addRotation(deltaAngle);
        }
    }

    /**
     * 按最大转向速度/加速度把车体转向目标角。
     *
     * @param turnDelta       本帧时间步长
     * @param stopWhenAligned 对齐后是否停止“倒车转向”状态
     * @param allowReverse    大角度差时是否允许反向转身
     * @return 尚未转完的角度
     */
    /* JADX INFO: renamed from: a */
    public float rotateToward(float turnDelta, float targetAngle, boolean stopWhenAligned, boolean allowReverse) {
        this.targetRotation = targetAngle;
        if (Utility.abs(this.rotationSpeed - targetAngle) < 0.01f) {
            if (stopWhenAligned && this.isRotating) {
                broadcastMovementLevelValue(25);
                this.isRotating = false;
            }
            return 0.0f;
        }
        float deltaAngle = Utility.rotateTowardsAngle(this.rotationSpeed, targetAngle, 360.0f);
        if (stopWhenAligned) {
            if (allowReverse && Utility.abs(deltaAngle) > 100.0f) {
                deltaAngle = Utility.rotateTowardsAngle(
                        this.rotationSpeed, targetAngle + 180.0f, 360.0f);
                if (!this.isRotating) {
                    broadcastMovementLevelValue(25);
                    this.isRotating = true;
                }
            } else if (this.isRotating) {
                broadcastMovementLevelValue(25);
                this.isRotating = false;
            }
        }
        if (Utility.abs(deltaAngle) < 0.01f) {
            return 0.0f;
        }
        if (this.bodyMovementFreezeTimer <= 0.0f) {
            float turnAcceleration = getTurnAcceleration();
            if (turnAcceleration <= 0.0f) {
                float maxStep = (deltaAngle > 0.0f ? 1.0f : -1.0f)
                        * getMaxTurnSpeed() * turnDelta;
                if (Utility.abs(maxStep) > Utility.abs(deltaAngle)) {
                    maxStep = deltaAngle;
                }
                addRotation(maxStep);
            } else {
                float directionSign = deltaAngle > 0.0f ? 1.0f : -1.0f;
                if (Utility.abs(deltaAngle) < Utility.abs(this.direction) / turnAcceleration) {
                    this.direction = Utility.distanceSq(
                            this.direction, directionSign * turnAcceleration, turnAcceleration * turnDelta);
                } else {
                    this.direction = Utility.distanceSq(
                            this.direction, directionSign * getMaxTurnSpeed(), turnAcceleration * turnDelta);
                }
                float applied = this.direction * turnDelta;
                if (Utility.abs(applied) > Utility.abs(deltaAngle)) {
                    this.direction = 0.0f;
                    applied = deltaAngle;
                }
                addRotation(applied);
            }
        }
        return deltaAngle;
    }

    /** 增加车体旋转角，并同步所有移动层的目标角到 [-180, 180]。 */
    /* JADX INFO: renamed from: i */
    public void addRotation(float deltaAngle) {
        this.rotationSpeed += deltaAngle;
        if (this.rotationSpeed > 180.0f) {
            this.rotationSpeed -= 360.0f;
        }
        if (this.rotationSpeed < -180.0f) {
            this.rotationSpeed += 360.0f;
        }
        if (isTurretRotateWithBody()) {
            int techLevel = getTechLevel();
            for (int level = 0; level < techLevel; level++) {
                UnitMovementData movement = this.movementLevels[level];
                movement.targetX += deltaAngle;
                if (movement.targetX > 180.0f) {
                    movement.targetX -= 360.0f;
                }
                if (movement.targetX < -180.0f) {
                    movement.targetX += 360.0f;
                }
            }
        }
    }

    /** 把每个移动层的目标角设为 {@code baseAngle + 该层偏移}。 */
    /* JADX INFO: renamed from: j */
    public void setTurretBaseAngle(float baseAngle) {
        int techLevel = getTechLevel();
        for (int level = 0; level < techLevel; level++) {
            this.movementLevels[level].targetX = baseAngle + getTurretIdleDirectionOffset(level);
        }
    }

    /** 直接给指定移动层的目标角叠加一个增量。 */
    public void a(int level, float deltaAngle) {
        this.movementLevels[level].targetX += deltaAngle;
    }

    /**
     * 以指定移动层的最大转向速度/加速度把炮塔转向目标角。
     *
     * @param turnDelta   本帧时间步长
     * @param targetAngle 目标角度
     * @param level       移动层（通常对应炮塔索引）
     * @return 尚未转完的角度
     */
    public float rotateTurretTowards(float turnDelta, float targetAngle, int level) {
        UnitMovementData movement = this.movementLevels[level];
        float remainingAngle = Utility.rotateTowardsAngle(movement.targetX, targetAngle, 360.0f);
        if (remainingAngle == 0.0f) {
            return remainingAngle;
        }

        float turnAcceleration = getTurretTurnSpeedAcceleration(level);
        if (turnAcceleration <= 0.0f) {
            float step = Utility.rotateTowardsAngle(movement.targetX, targetAngle, getTurretTurnSpeed(level) * turnDelta);
            a(level, step);
            return remainingAngle - step;
        }

        float velocityLimit = getTurretTurnSpeedDeceleration(level);
        float directionSign = remainingAngle > 0.0f ? 1.0f : -1.0f;
        float speedRatio = Utility.abs(movement.velocityX) / velocityLimit;
        boolean sameDirection = (remainingAngle > 0.0f) == (movement.velocityX > 0.0f);
        if (Utility.abs(remainingAngle) < speedRatio && sameDirection) {
            movement.velocityX = Utility.distanceSq(
                    movement.velocityX, directionSign * velocityLimit, velocityLimit * turnDelta);
        } else {
            movement.velocityX = Utility.distanceSq(
                    movement.velocityX, directionSign * getTurretTurnSpeed(level), turnAcceleration * turnDelta);
        }

        float applied = movement.velocityX * turnDelta;
        if (Utility.abs(applied) > Utility.abs(remainingAngle)) {
            movement.velocityX = 0.0f;
            applied = remainingAngle;
        }
        a(level, applied);
        return remainingAngle - applied;
    }

    /* JADX INFO: renamed from: X */
    public BaseUnit getCurrentRepairOrReclaimTarget() {
        UnitCommand currentWaypoint;
        if (this.isActing && (currentWaypoint = getCurrentWaypoint()) != null) {
            if ((currentWaypoint.commandType == UnitCommandType.repair || currentWaypoint.commandType == UnitCommandType.reclaim) && currentWaypoint.targetUnit != null && !currentWaypoint.targetUnit.isDead) {
                return currentWaypoint.targetUnit;
            }
            return null;
        }
        return null;
    }

    /* JADX INFO: renamed from: Y */
    public boolean isCurrentCommandReclaim() {
        UnitCommand currentWaypoint = getCurrentWaypoint();
        if (currentWaypoint != null && currentWaypoint.commandType == UnitCommandType.reclaim) {
            return true;
        }
        return false;
    }

    /* JADX INFO: renamed from: a */
    private void updateTriggerActionCommand(float f, UnitCommand unitCommand, UnitStateTracker unitStateTracker) {
        if (unitCommand.actionId == null) {
            advanceWaypoint();
            unitCommand = null;
        }
        if (unitCommand != null) {
            if (unitCommand.commandType == UnitCommandType.triggerActionWhenInRange) {
            }
            if (1 != 0) {
                AbstractUnitAction abstractUnitActionA = validateActionId(unitCommand.actionId);
                logDebugInfo();
                if (abstractUnitActionA == null) {
                    logUnit("Failed to find action:" + unitCommand.actionId.getId());
                } else {
                    a(abstractUnitActionA, false, new PointF(unitCommand.targetX, unitCommand.targetY), unitCommand.targetUnit);
                }
                advanceWaypoint();
            }
        }
    }

    /* JADX INFO: renamed from: b */
    private void updateSetPassiveTargetCommand(float f, UnitCommand unitCommand, UnitStateTracker unitStateTracker) {
        BaseUnit targetUnit = unitCommand.getTargetUnit();
        if (targetUnit != null) {
            this.attackTarget = targetUnit;
            if (this.targetTurretRotation > 5.0f) {
                this.targetTurretRotation = 5.0f;
            }
        }
        advanceWaypoint();
    }

    /* JADX INFO: renamed from: c */
    private void updateGuardOrFollowCommand(float f, UnitCommand unitCommand, UnitStateTracker unitStateTracker) {
        // 阶段 1：校验锚点单位，死亡或对敌方不可见的友方单位会直接结束命令。
        float targetX = unitCommand.getTargetX();
        float targetY = unitCommand.getTargetY();
        float distanceSqToAnchor = Utility.distanceSq(this.posX, this.posY, targetX, targetY);
        boolean isGuardOrFollow = unitCommand.commandType == UnitCommandType.guard || unitCommand.commandType == UnitCommandType.follow;
        boolean isGuard = unitCommand.commandType == UnitCommandType.guard;
        BaseUnit anchoredUnit = unitCommand.targetUnit;
        UnitCommand repairCommandForGuardedUnit;
        UnitCommand repairCommandForSelf;
        BaseUnit guardedRepairTarget;
        if (isGuardOrFollow) {
            if (anchoredUnit == null || anchoredUnit.isDead) {
                advanceWaypoint();
                unitCommand = null;
            }
            if (unitCommand != null && anchoredUnit != null && !anchoredUnit.isVisibleToEnemies() && this.team.isEnemyTeam(anchoredUnit.team)) {
                advanceWaypoint();
                unitCommand = null;
            }
        }
        if (unitCommand != null) {
            // 阶段 2：与锚点保持编队间距；跟随比守卫更贴近目标，移动中再放宽一点。
            boolean hasCombatAction = false;
            float combinedRadius = this.radius;
            if (isGuardOrFollow) {
                combinedRadius += anchoredUnit.radius;
            }
            float followDistance;
            if (unitCommand.commandType == UnitCommandType.follow) {
                followDistance = this.isMoving ? combinedRadius + 30.0f : combinedRadius + 50.0f;
            } else {
                followDistance = this.isMoving ? combinedRadius + 80.0f : combinedRadius + 100.0f;
            }
            if (distanceSqToAnchor > followDistance * followDistance) {
                this.isPathingActive = true;
                this.pathTargetX = targetX;
                this.pathTargetY = targetY;
                this.pathTargetRadius = 2;
                if (this.repathCooldown > 90.0f) {
                    this.repathCooldown = 90.0f;
                }
                this.repathDistanceThreshold = 18;
                if (this.transportedBy != null && !this.transportedBy.isAlive()) {
                    unitStateTracker.isReset = false;
                }
            } else {
                this.longRangePathing = 0;
            }
            unitStateTracker.isReset = false;
            // 阶段 3：有可交战目标时优先追击；远距离追击时改用 longRangePathing 标记。
            if (this.attackTarget != null && !this.attackTarget.isDead && isValidPassiveTarget(this.attackTarget, false)) {
                float distanceSqToAttackTarget = Utility.distanceSq(this.posX, this.posY, this.attackTarget.posX, this.attackTarget.posY);
                float engagementRange = getEngagementRange(this.attackTarget);
                boolean targetInEngagementRange = false;
                boolean needsLongRangeApproach = false;
                if (distanceSqToAttackTarget < engagementRange * engagementRange) {
                    targetInEngagementRange = true;
                }
                // 只有已有移动目标时才允许停在射程内，否则仍要继续靠近。
                if (targetInEngagementRange && !hasActiveMovementTarget()) {
                    targetInEngagementRange = false;
                }
                if (distanceSqToAnchor < 22500.0f) {
                    this.longRangePathing = 0;
                }
                if (!targetInEngagementRange && (this.longRangePathing == 1 || distanceSqToAnchor > 122500.0f)) {
                    needsLongRangeApproach = true;
                    this.longRangePathing = 1;
                }
                if (distanceSqToAnchor > 302500.0f || (this.longRangePathing == 1 && distanceSqToAnchor > 202500.0f)) {
                    needsLongRangeApproach = true;
                    this.longRangePathing = 1;
                }
                if (!needsLongRangeApproach) {
                    hasCombatAction = true;
                    this.longRangePathing = 0;
                    if (targetInEngagementRange) {
                        this.isPathingActive = false;
                    } else {
                        if (this.repathCooldown > 90.0f) {
                            this.repathCooldown = 90.0f;
                        }
                        this.isPathingActive = true;
                        this.pathTargetX = this.attackTarget.posX;
                        this.pathTargetY = this.attackTarget.posY;
                        this.pathTargetRadius = 0;
                        this.canAttack = true;
                    }
                }
            }
            // 阶段 4：守卫模式下主动反击锚点附近的敌人。
            if (isGuard && !hasCombatAction) {
                BaseUnit nearbyThreat = anchoredUnit.q(2.0f);
                if (nearbyThreat != null && !isValidPassiveTarget(nearbyThreat, true)) {
                    nearbyThreat = null;
                }
                if (nearbyThreat == null && this.longRangePathing != 1) {
                    nearbyThreat = q(2.0f);
                    if (nearbyThreat != null && !isValidPassiveTarget(nearbyThreat, true)) {
                        nearbyThreat = null;
                    }
                }
                if (nearbyThreat != null) {
                    hasCombatAction = true;
                    if (this.repathCooldown > 90.0f) {
                        this.repathCooldown = 90.0f;
                    }
                    this.isPathingActive = true;
                    this.pathTargetX = nearbyThreat.posX;
                    this.pathTargetY = nearbyThreat.posY;
                    this.pathTargetRadius = 0;
                    this.canAttack = true;
                }
            }
            // 阶段 5：守卫对象受损时排队维修；否则跟随它正在维修的单位一起维修。
            if (isGuard && !hasCombatAction && canRepairTarget(anchoredUnit) && ((anchoredUnit.currentHealth < anchoredUnit.maxHealth || anchoredUnit.buildProgress < 1.0f) && canRepairTarget(anchoredUnit) && (repairCommandForGuardedUnit = queueNextWaypoint()) != null)) {
                repairCommandForGuardedUnit.setRepairCommand(anchoredUnit);
                repairCommandForGuardedUnit.isRepeating = true;
                hasCombatAction = true;
                if (this.repathCooldown > 20.0f) {
                    this.repathCooldown = 20.0f;
                }
            }
            if (isGuard && !hasCombatAction && canMove() && (anchoredUnit instanceof OrderableUnit) && (guardedRepairTarget = ((OrderableUnit) anchoredUnit).getCurrentRepairOrReclaimTarget()) != null && canRepairTarget(guardedRepairTarget) && (repairCommandForSelf = queueNextWaypoint()) != null) {
                repairCommandForSelf.setRepairCommand(guardedRepairTarget);
                repairCommandForSelf.isRepeating = true;
                if (this.repathCooldown > 20.0f) {
                    this.repathCooldown = 20.0f;
                }
            }
        }
    }

    /* JADX INFO: renamed from: d */
    private void updateTouchTargetCommand(float f, UnitCommand unitCommand, UnitStateTracker unitStateTracker) {
        float targetX = unitCommand.getTargetX();
        float targetY = unitCommand.getTargetY();
        float fDistanceSq = Utility.distanceSq(this.posX, this.posY, targetX, targetY);
        if (unitCommand.targetUnit == null || unitCommand.targetUnit.isDead) {
            advanceWaypoint();
            unitCommand = null;
        }
        if (unitCommand != null) {
            boolean z = false;
            if (unitCommand.targetUnit.isBuildingInstance()) {
                if (fDistanceSq < 961.0f) {
                    this.waypointDwellTimer += f;
                }
                if (this.waypointDwellTimer > 240.0f) {
                    z = true;
                }
                float f2 = 21.0f;
                if (unitCommand.targetUnit.getFootprintBounds().a()) {
                    f2 = 11.0f;
                }
                if (this.blockedRecoveryTime > 0.0f) {
                    f2 = unitCommand.targetUnit.radius + this.radius + 31.0f;
                }
                if (fDistanceSq < f2 * f2) {
                    z = true;
                }
            } else {
                float f3 = unitCommand.targetUnit.radius + this.radius + 5.0f;
                if (fDistanceSq < f3 * f3) {
                    z = true;
                }
            }
            if (!z) {
                this.isPathingActive = true;
                this.pathTargetX = targetX;
                this.pathTargetY = targetY;
                this.pathTargetRadius = 0;
                if (unitCommand.targetUnit.isBuildingInstance()) {
                    Rect rectCc = unitCommand.targetUnit.getFootprintBounds();
                    this.pathTargetRadius = Utility.min(rectCc.c() / 2, rectCc.b() / 2) + 1;
                }
                if (this.repathCooldown > 90.0f) {
                    this.repathCooldown = 90.0f;
                }
                this.repathDistanceThreshold = 18;
                if (fDistanceSq < 48400.0f) {
                    unitStateTracker.isReset = false;
                    if (this.repathCooldown > 0.0f && getCurrentPathPosition() == null) {
                        this.canAttack = true;
                    }
                }
                if (this.transportedBy != null && !this.transportedBy.isAlive()) {
                    unitStateTracker.isReset = false;
                }
            }
            if (z) {
                a(UnitEventType.touchTargetSuccess, unitCommand.targetUnit);
                advanceWaypoint();
            }
        }
    }

    /* JADX INFO: renamed from: e */
    /**
     * “装载到运输单位”命令：目标无效时丢弃路径点；否则靠近目标并在交互范围内执行装载。
     */
    private void updateLoadUpCommand(float delta, UnitCommand command, UnitStateTracker state) {
        float targetX = command.getTargetX();
        float targetY = command.getTargetY();
        float distanceSq = Utility.distanceSq(this.posX, this.posY, targetX, targetY);

        // 1) 目标已死亡/消失：命令作废
        if (command.targetUnit == null || command.targetUnit.isDead || !command.targetUnit.isAlive()) {
            advanceWaypoint();
            command = null;
        }
        // 2) 目标不可见时仍推进路径点（保留原行为，不提前返回）
        if (command != null && !canLoadUnit(command.targetUnit, false)) {
            advanceWaypoint();
        }
        if (command == null) {
            return;
        }

        this.targetUnit = command.targetUnit;
        float interactionRange = getTransportInteractionRange();
        if (distanceSq > interactionRange * interactionRange) {
            // 3) 还不在交互范围：继续寻路；270 单位内允许进入重置/攻击辅助状态
            this.isPathingActive = true;
            this.pathTargetX = targetX;
            this.pathTargetY = targetY;
            if (this.repathCooldown > 90.0f) {
                this.repathCooldown = 90.0f;
            }
            this.repathDistanceThreshold = 18;
            if (distanceSq < 72900.0f) {
                state.isReset = false;
                if (this.repathCooldown > 0.0f && this.aU == null) {
                    this.canAttack = true;
                }
            }
            if (this.transportedBy != null && !this.transportedBy.isAlive()) {
                state.isReset = false;
            }
            return;
        }

        // 4) 已在范围内：执行装载并推进命令
        loadUnit(command.targetUnit, false);
        advanceWaypoint();
    }

    /* JADX INFO: renamed from: a */
    private void updateMoveAttackMovePatrolCommand(float f, UnitCommand unitCommand, UnitStateTracker unitStateTracker, boolean z) {
        UnitCommand repairBayCommand;
        BaseUnit nearbyEnemy;
        float targetX = unitCommand.getTargetX();
        float targetY = unitCommand.getTargetY();
        float distanceSqToTarget = Utility.distanceSq(this.posX, this.posY, targetX, targetY);
        GameEngine gameEngine = GameEngine.getInstance();
        // 阶段 1：当前无法执行移动时放弃命令；可脱离挂载点的单位先卸下再继续。
        if (!canExecuteMovementCommands()) {
            boolean unloadedFromAttachment = false;
            AttachmentSlotDefinition attachmentSlot = getAttachmentData();
            if (attachmentSlot != null && attachmentSlot.H) {
                detachFromParent();
                unloadedFromAttachment = true;
            }
            if (!unloadedFromAttachment) {
                advanceWaypointWithTransportedUnits();
                unitCommand = null;
            }
        }
        // 阶段 2：到达半径随停留时间放宽，避免单位在终点附近反复抖动。
        float arriveRadius = 7.0f;
        if (distanceSqToTarget < 1681.0f) {
            this.waypointDwellTimer += f;
        }
        if (this.waypointDwellTimer > 240.0f) {
            arriveRadius = 16.0f;
        }
        if (this.waypointDwellTimer > 340.0f) {
            arriveRadius = 36.0f;
        }
        if (unitCommand != null && unitCommand.commandType == UnitCommandType.patrol) {
            if (getWaypointCount() != 1) {
                // 多点巡逻：接近下一个路径点时把当前点追加回队尾，形成往返循环。
                arriveRadius = 20.0f;
                float contactRadius = 30.0f;
                if (!z || this.lastCollisionTick == gameEngine.currentTick || this.lastCollisionTick == gameEngine.currentTick - 1) {
                    contactRadius = 70.0f;
                }
                if (distanceSqToTarget < contactRadius * contactRadius) {
                    appendWaypointCopy(unitCommand);
                    advanceWaypointWithTransportedUnits();
                    unitCommand = null;
                }
            } else {
                // 单点巡逻：在路径点周围绕行，碰撞后放宽半径。
                arriveRadius = 30.0f;
                if (!z || this.lastCollisionTick == gameEngine.currentTick || this.lastCollisionTick == gameEngine.currentTick - 1) {
                    arriveRadius = 80.0f;
                }
            }
        }
        if (unitCommand != null) {
            // 阶段 3：已到达则推进路径点；攻击移动在仍有交战目标时保持命令。
            if (distanceSqToTarget < arriveRadius * arriveRadius) {
                if (unitCommand.commandType == UnitCommandType.patrol) {
                    if (getWaypointCount() == 1) {
                        // 单点巡逻保持命令，由上面的停留计时器继续放宽半径。
                    }
                } else if (unitCommand.commandType == UnitCommandType.attackMove) {
                    boolean engagingOnArrival = this.attackTarget != null && !this.attackTarget.isDead && isValidAttackTarget(this.attackTarget, false);
                    if (!engagingOnArrival) {
                        advanceWaypointWithTransportedUnits();
                        unitCommand = null;
                    }
                } else {
                    advanceWaypointWithTransportedUnits();
                    unitCommand = null;
                }
            } else {
                this.isPathingActive = true;
                this.pathTargetX = targetX;
                this.pathTargetY = targetY;
                this.pathTargetRadius = 0;
                if (unitCommand.commandType == UnitCommandType.patrol) {
                    this.isLowPriority = true;
                    clearTransportState();
                }
            }
        }
        if (unitCommand != null) {
            // 阶段 4：行进途中顺带处理交战目标。
            if (unitCommand.commandType == UnitCommandType.attackMove || unitCommand.commandType == UnitCommandType.patrol) {
                if (this.attackTarget != null && !this.attackTarget.isDead && isValidAttackTarget(this.attackTarget, false)) {
                    updateAttackTargetState(f, this.attackTarget, unitStateTracker, true);
                }
                if (this.transportedBy != null && this.transportedBy.attackTarget != null) {
                    unitStateTracker.isReset = false;
                }
            }
            // 阶段 5：巡逻时搜索附近敌人，并按固定节拍检查是否需要回维修湾。
            if (unitCommand.commandType == UnitCommandType.patrol) {
                if (this.attackTarget == null && (nearbyEnemy = q(3.0f)) != null && isValidPassiveTarget(nearbyEnemy, true)) {
                    if (this.repathCooldown > 90.0f) {
                        this.repathCooldown = 90.0f;
                    }
                    this.isPathingActive = true;
                    this.pathTargetX = nearbyEnemy.posX;
                    this.pathTargetY = nearbyEnemy.posY;
                    this.pathTargetRadius = 0;
                    this.canAttack = true;
                }
                if (canMove() && gameEngine.currentTick % 10 == this.objectId % 10 && (repairBayCommand = RepairBay.a(this, f, 150.0f, true)) != null) {
                    repairBayCommand.isRepeating = false;
                    repairBayCommand.attackMoveRange = 200.0f;
                    this.isPathingActive = false;
                    clearPathData();
                }
            }
        }
    }

    /* JADX INFO: renamed from: f */
    /**
     * 建造命令入口：校验建造类型 → 判断距离/高度 → 靠近目标 → 执行建造或转为维修。
     */
    private void updateBuildCommand(float delta, UnitCommand command, UnitStateTracker state) {
        float buildX = command.getTargetX();
        float buildY = command.getTargetY();
        float distanceSq = Utility.distanceSq(this.posX, this.posY, buildX, buildY);
        GameEngine engine = GameEngine.getInstance();
        UnitType buildType = command.buildUnitType;

        // 1) 命令缺少建造类型：直接丢弃该路径点
        if (buildType == null) {
            logUnit("activeBuildingType==null, removing waypoint");
            advanceWaypoint();
            command = null;
        }
        if (command == null) {
            return;
        }

        // 2) 判定是否已经在可建造范围/高度内
        float buildRange = f(buildType);
        boolean tooHigh = buildRange <= 25.0f && this.posZ > 4.0f;
        if (this.transportedBy != null) {
            UnitCommand transportCommand = this.transportedBy.getCurrentWaypoint();
            if (transportCommand == null || transportCommand.commandType != UnitCommandType.build) {
                state.isReset = false;
            }
            if (transportCommand != null && !command.isSameCommand(transportCommand)) {
                state.isReset = false;
            }
        }

        // 3) 800000 是“无限建造距离”的哨兵值
        boolean withinBuildRange = buildRange > 800000.0f || distanceSq <= buildRange * buildRange;
        boolean actionOnCooldown = !GameViewUtils.hasTimerElapsed(this.lastAttackTick, 200);

        if (!withinBuildRange || tooHigh) {
            // 4) 还够不到：设置寻路目标并靠近
            if (!canExecuteMovementCommands()) {
                advanceWaypoint();
                return;
            }
            this.isPathingActive = true;
            this.pathTargetX = buildX;
            this.pathTargetY = buildY;
            if (buildRange > 58.0f) {
                this.pathTargetRadius =
                        (int) ((buildRange - 41.0f) / (engine.tileMap.tileWorldSizeX * 1.414f));
            }
            if (this.repathCooldown > 90.0f) {
                this.repathCooldown = 90.0f;
            }
            if (this.pathRetryCount > 3) {
                advanceWaypoint();
            }
            return;
        }

        // 5) 已在范围内：等动作冷却结束，再检查朝向并执行
        if (actionOnCooldown) {
            return;
        }
        if (requiresFacingForActions()
                && Utility.abs(rotateTowardWorldPoint(delta, buildX, buildY)) > 30.0f) {
            return;
        }

        TriggerDebugAction action = buildUnitForCommand(
                command, command.buildUnitType, command.buildQueueSize, command.targetX, command.targetY);
        BaseUnit target = null;
        if (action.sourceUnit != null) {
            target = action.sourceUnit;
        } else if (action.targetUnit != null) {
            target = action.targetUnit;
        }
        if (target != null) {
            action.action.onTargetSelected(this, target);
            if (!canRepairTarget(target)) {
                advanceWaypoint();
            } else if (getDistanceToTarget(target) > 10000.0f) {
                target.r(1.0f);
                advanceWaypointWithTransportedUnits();
            } else {
                command.resetCommand();
                command.commandType = UnitCommandType.repair;
                command.targetUnit = target;
                clearPathData();
            }
            this.lastAttackTick = -9999;
            return;
        }

        if (command.buildUnitType == null) {
            GameEngine.log("active.build==null");
        }
        if (!action.isActive) {
            advanceWaypoint();
        }
    }

    /* JADX INFO: renamed from: a */
    /**
     * 攻击目标状态：必要时把目标坐标设为寻路目标并追近；进入有效射程后停止追击。
     *
     * <p>被运输的单位会把“运输载具与目标的距离”也纳入判断；
     * {@code fromMoveCommand} 表示本次调用来自移动/攻击移动/巡逻命令，
     * 进入射程时会取消路径以避免继续移动。
     */
    private void updateAttackTargetState(float delta, BaseUnit target, UnitStateTracker state, boolean fromMoveCommand) {
        UnitBehaviorType behavior = getBehaviorType();
        float targetX = target.posX;
        float targetY = target.posY;
        float distanceSq = Utility.distanceSq(this.posX, this.posY, targetX, targetY);

        // 1) 被运输时：根据运输载具的距离/攻击目标维护“支援计时”
        if (this.transportedBy != null) {
            if (distanceSq < 490000.0f) {
                if (distanceSq < 48400.0f) {
                    state.isReset = false;
                }
                float transportDistanceSq = Utility.distanceSq(
                        this.transportedBy.posX, this.transportedBy.posY, targetX, targetY);
                if (transportDistanceSq < 48400.0f) {
                    state.isReset = false;
                }
                if (transportDistanceSq < 270400.0f && useVelocityExtendedRange()) {
                    state.isReset = false;
                }
            }
            if (this.transportedBy.attackTarget == target) {
                state.isReset = false;
            }
            if (state.isReset) {
                this.transportAttackAssistTimer = 0.0f;
            } else {
                this.transportAttackAssistTimer += delta;
            }
        } else {
            this.transportAttackAssistTimer = 500.0f;
        }

        // 2) 进入交战距离：切换/保持攻击目标
        float engagementRange = getEngagementRange(target);
        boolean needsRepath = true;
        if (distanceSq < engagementRange * engagementRange) {
            if (this.attackTarget != target) {
                if (PathfindingUtils.a(this, target)) {
                    this.attackTarget = target;
                    this.turretRotation = 10.0f;
                    refreshTurretShadowJitter(-1);
                }
            } else {
                this.turretRotation = 10.0f;
            }

            // 3) 有效射程略小于交战距离，避免在边缘反复进出
            float effectiveRange = engagementRange;
            if (!isFixedFiring()) {
                effectiveRange -= 1.0f;
                if (useVelocityExtendedRange()) {
                    effectiveRange -= 2.0f;
                }
                if (getTurretWarmup(0) > 5.0f) {
                    effectiveRange -= 3.0f;
                }
            }
            if (distanceSq < effectiveRange * effectiveRange && behavior != UnitBehaviorType.bomber) {
                if (target == null) {
                    needsRepath = false;
                } else if (canEngageTargetNow(target)) {
                    needsRepath = false;
                    if (fromMoveCommand) {
                        this.isPathingActive = false;
                    }
                } else if (!canEngageTargetWithMovement(target)) {
                    needsRepath = false;
                }
            }
        }

        // 4) 仍够不到：把目标坐标设为寻路目标并继续追击
        if (needsRepath) {
            this.isPathingActive = true;
            this.pathTargetX = targetX;
            this.pathTargetY = targetY;
            this.pathTargetRadius = 0;
            if (behavior == UnitBehaviorType.bomber) {
                navigateToPosition(distanceSq, targetX, targetY);
            }
            this.pathTargetRadius = getPathingTargetRadiusTiles(target);
            if (this.repathCooldown > 90.0f) {
                this.repathCooldown = 90.0f;
            }
            if (distanceSq < 810000.0f) {
                if (isAirborne() || useVelocityExtendedRange()) {
                    this.canAttack = true;
                }
                if (!state.isReset && this.transportAttackAssistTimer < 120.0f) {
                    this.repathCooldown = 0.1f;
                    this.canAttack = true;
                }
            }
        }
    }

    /**
     * 攻击命令状态机：目标失效/同队/不可见时重选或丢弃；否则进入攻击目标状态。
     * 轰炸机使用独立的目标重选与“投弹后待机”逻辑。
     */
    /* JADX INFO: renamed from: g */
    private void updateAttackCommand(float delta, UnitCommand command, UnitStateTracker state) {
        GameEngine engine = GameEngine.getInstance();

        if (getBehaviorType() == UnitBehaviorType.bomber) {
            // 1a) 轰炸机：目标无效且没有待处理搜索时，重新搜索一次
            if (command != null && isInvalidOrFriendlyTarget(command.targetUnit)
                    && !this.isTargetSearchPending) {
                if (this.attackTarget != null && this.attackTarget.isDead) {
                    this.attackTarget = null;
                }
                queryNearbyCollisionUnits(engine, delta, getTargetSearchRange(true) + 200.0f);
                if (this.attackTarget != null) {
                    command.targetUnit = this.attackTarget;
                    clearTransportState();
                    clearPathData();
                } else {
                    this.isTargetSearchPending = true;
                    this.isSecondaryRecharging = true;
                }
            }
            // 1b) 仍无有效目标且不在待机：推进命令
            if (command != null && isInvalidOrFriendlyTarget(command.targetUnit)
                    && (command.targetUnit == null || !this.isSecondaryRecharging)) {
                advanceWaypoint();
                command = null;
            }
        } else if (isInvalidOrFriendlyTarget(command.targetUnit)) {
            // 2) 普通单位：只有最后一条命令才尝试自动补目标
            boolean isLastCommand = getWaypointCount() <= 1;
            command.targetUnit = null;
            if (isLastCommand) {
                if (this.attackTarget != null && this.attackTarget.isDead) {
                    this.attackTarget = null;
                }
                queryNearbyCollisionUnits(engine, delta, getTargetSearchRange(true));
                if (this.attackTarget != null) {
                    command.targetUnit = this.attackTarget;
                    clearTransportState();
                    clearPathData();
                }
            }
            if (command.targetUnit == null) {
                advanceWaypoint();
                command = null;
            }
        }

        // 3) 目标对敌方不可见且无法寻路：放弃该命令
        if (command != null && command.targetUnit != null && !command.targetUnit.isDead
                && !command.targetUnit.isVisibleToEnemies()
                && this.team.isEnemyTeam(command.targetUnit.team)
                && !PathfindingUtils.b(this, command.targetUnit)) {
            advanceWaypoint();
            return;
        }

        // 4) 既不能移动也不能攻击：丢弃命令
        if (command != null && !canExecuteMovementCommands() && !canAttack()) {
            advanceWaypoint();
            command = null;
        }

        // 5) 有效命令：进入攻击目标状态
        if (command != null) {
            updateAttackTargetState(delta, command.targetUnit, state, false);
        }
    }

    /** 目标为空、已死亡或与自身同队时视为无效攻击目标。 */
    private boolean isInvalidOrFriendlyTarget(BaseUnit target) {
        return target == null || target.isDead || target.team == this.team;
    }

    /* JADX INFO: renamed from: h */
    /**
     * “装载进目标运输单位”命令：靠近后由目标执行装载；
     * 若目标本身是可运输单位，则使用更严格的贴身距离/停留时间判定。
     */
    private void updateLoadIntoCommand(float delta, UnitCommand command, UnitStateTracker state) {
        float targetX = command.getTargetX();
        float targetY = command.getTargetY();
        float distanceSq = Utility.distanceSq(this.posX, this.posY, targetX, targetY);

        // 1) 目标无效：丢弃命令
        if (command.targetUnit == null || command.targetUnit.isDead) {
            advanceWaypoint();
            command = null;
        }
        // 2) 目标不可见时推进路径点（保留原行为，后续仍按旧命令处理）
        if (command != null && !command.targetUnit.canLoadUnit(this, false)) {
            advanceWaypoint();
        }
        if (command == null) {
            return;
        }

        BaseUnit transport = command.targetUnit;
        this.targetUnit = transport;
        boolean inLoadRange = false;

        if (transport.isBuildingInstance()) {
            // 3a) 目标可被运输：要求贴身，或停留超过 240 帧
            float interactionRange = transport.getTransportInteractionRange() + 10.0f;
            if (distanceSq < interactionRange * interactionRange) {
                this.waypointDwellTimer += delta;
            }
            if (this.waypointDwellTimer > 240.0f) {
                inLoadRange = true;
            }
            float loadRadius = 21.0f;
            if (transport.getFootprintBounds().a()) {
                loadRadius = 11.0f;
            }
            if (this.blockedRecoveryTime > 0.0f) {
                loadRadius = transport.radius + 31.0f;
            }
            if (distanceSq < loadRadius * loadRadius) {
                inLoadRange = true;
            }
        } else {
            // 3b) 普通目标：只要进入交互范围即可
            float interactionRange = transport.getTransportInteractionRange();
            if (distanceSq < interactionRange * interactionRange) {
                inLoadRange = true;
            }
        }

        if (!inLoadRange) {
            // 4) 继续靠近；220 单位内允许重置/攻击辅助状态
            this.isPathingActive = true;
            this.pathTargetX = targetX;
            this.pathTargetY = targetY;
            if (this.repathCooldown > 90.0f) {
                this.repathCooldown = 90.0f;
            }
            this.repathDistanceThreshold = 18;
            if (distanceSq < 48400.0f) {
                state.isReset = false;
                if (this.repathCooldown > 0.0f && this.aU == null) {
                    this.canAttack = true;
                }
            }
            if (this.transportedBy != null && !this.transportedBy.isAlive()) {
                state.isReset = false;
            }
            return;
        }

        // 5) 进入范围：由目标单位执行装载
        command.targetUnit.loadUnit(this, false);
        advanceWaypoint();
    }

    /* JADX INFO: renamed from: a_ */
    public float getRepairProgressRate(BaseUnit baseUnit) {
        float fD = baseUnit.getUnitType().getBuildSpeed();
        if (baseUnit.getUpgradeLevel() == 2) {
            fD *= 0.5f;
        }
        if (baseUnit.getUpgradeLevel() == 3) {
            fD *= 0.25f;
        }
        return fD * getDistanceToTarget(baseUnit);
    }

    /* JADX INFO: renamed from: f */
    public float getReclaimRate(BaseUnit baseUnit) {
        return 0.001f * 5.1f;
    }

    /* JADX INFO: renamed from: g */
    public UnitPrice getRepairOrReclaimPrice(BaseUnit baseUnit) {
        if (baseUnit.additionalCost != null) {
            return baseUnit.additionalCost;
        }
        return baseUnit.getUnitType().getStreamingCost();
    }

    /* JADX INFO: renamed from: i */
    private void updateRepairOrReclaimCommand(float f, UnitCommand unitCommand, UnitStateTracker unitStateTracker) {
        GameEngine gameEngine = GameEngine.getInstance();
        boolean needsNewReclaimTarget = false;
        boolean isResourceReclaim = false;
        if (unitCommand == null) {
            return;
        }
        float targetX = unitCommand.getTargetX();
        float targetY = unitCommand.getTargetY();
        float distanceSqToTarget = Utility.distanceSq(this.posX, this.posY, targetX, targetY);
        // 阶段 1：判定目标是否还值得维修/回收（存活、未被装载、资源未采完）。
        if (unitCommand.commandType == UnitCommandType.reclaim && unitCommand.targetUnit != null && unitCommand.targetUnit.getResourceRate() > 0.0f) {
            isResourceReclaim = true;
        }
        if (unitCommand.targetUnit == null || unitCommand.targetUnit.isDead || unitCommand.targetUnit.transportContainer != null) {
            if (isResourceReclaim) {
                needsNewReclaimTarget = true;
            } else {
                advanceWaypointWithTransportedUnits();
                unitCommand = null;
            }
        }
        if (unitCommand != null && !needsNewReclaimTarget && isResourceReclaim && unitCommand.targetUnit != null) {
            // 阶段 2：资源点被采空后限频搜索同类型资源点，避免每帧全图扫描。
            boolean searchThrottled = this.lastReclaimSearchTick >= gameEngine.gameTimeMillis - 100;
            if (!g(unitCommand.targetUnit, searchThrottled)) {
                needsNewReclaimTarget = true;
            }
            if (!needsNewReclaimTarget) {
                this.lastReclaimSearchTick = gameEngine.gameTimeMillis;
            }
        }
        if (unitCommand != null && needsNewReclaimTarget) {
            // 阶段 2b：在搜索范围内找同资源标签的替代目标。
            AnimationSet similarResourcesTag = null;
            if (unitCommand.targetUnit != null) {
                similarResourcesTag = unitCommand.targetUnit.getSimilarResourcesTag();
            }
            BaseUnit replacementTarget = findNearestUnitInRadius(this, unitCommand.targetUnit.posX, unitCommand.targetUnit.posY, getReclaimSearchRange(), similarResourcesTag);
            if (replacementTarget != null) {
                unitCommand.targetUnit = replacementTarget;
                targetX = unitCommand.getTargetX();
                targetY = unitCommand.getTargetY();
                distanceSqToTarget = Utility.distanceSq(this.posX, this.posY, targetX, targetY);
                clearTransportState();
            } else {
                advanceWaypointWithTransportedUnits();
                unitCommand = null;
            }
        }
        // 阶段 3：目标类型不匹配、已修满或目标就是自己时结束命令。
        if (unitCommand != null) {
            if (unitCommand.commandType == UnitCommandType.repair) {
                if (!canRepairTarget(unitCommand.targetUnit)) {
                    advanceWaypoint();
                    unitCommand = null;
                }
            } else if (!isResourceReclaim && !canReclaimTarget(unitCommand.targetUnit)) {
                advanceWaypoint();
                unitCommand = null;
            }
        }
        if (unitCommand != null && unitCommand.commandType == UnitCommandType.repair && unitCommand.targetUnit != null && unitCommand.targetUnit.currentHealth >= unitCommand.targetUnit.maxHealth && unitCommand.targetUnit.buildProgress >= 1.0f) {
            advanceWaypointWithTransportedUnits();
            unitCommand = null;
        }
        if (unitCommand != null && unitCommand.targetUnit == this) {
            advanceWaypoint();
            unitCommand = null;
        }
        // 产资源的目标不能被维修。
        if (unitCommand != null && unitCommand.targetUnit != null && unitCommand.targetUnit.getResourceRate() != 0.0f && unitCommand.commandType == UnitCommandType.repair) {
            advanceWaypoint();
            unitCommand = null;
        }
        // 敌方且已无资源产出的残骸不值得回收（单人战役中的盟友目标除外）。
        if (unitCommand != null && unitCommand.commandType == UnitCommandType.reclaim && unitCommand.targetUnit.team != this.team && unitCommand.targetUnit.getResourceRate() == 0.0f) {
            boolean shouldStop = true;
            if (gameEngine.isSinglePlayerGame() && this.team.isSameTeam(unitCommand.targetUnit.team)) {
                shouldStop = false;
            }
            if (shouldStop) {
                advanceWaypoint();
                unitCommand = null;
            }
        }
        if (unitCommand == null) {
            return;
        }
        // 阶段 4：按命令类型取交互半径，并判断是否需要继续移动。
        BaseUnit targetUnit = unitCommand.targetUnit;
        int interactionRange;
        boolean isMeleeInteraction;
        if (unitCommand.commandType == UnitCommandType.reclaim) {
            interactionRange = getReclaimRange(targetUnit);
            isMeleeInteraction = isReclaimRangeMelee(targetUnit);
        } else {
            interactionRange = getRepairRange(targetUnit);
            isMeleeInteraction = isRepairRangeMelee(targetUnit);
        }
        if (this.transportedBy != null) {
            int transportedRange = interactionRange + 80;
            if (Utility.distanceSq(this.transportedBy.posX, this.transportedBy.posY, targetX, targetY) < transportedRange * transportedRange) {
                unitStateTracker.isReset = false;
            }
            UnitCommand transportWaypoint = this.transportedBy.getCurrentWaypoint();
            if (transportWaypoint == null) {
                unitStateTracker.isReset = false;
            }
            if (transportWaypoint != null && !unitCommand.isSameCommand(transportWaypoint)) {
                unitStateTracker.isReset = false;
            }
        }
        float effectiveRange = interactionRange;
        if (this.isActing) {
            effectiveRange += 5.0f;
        }
        if (distanceSqToTarget > effectiveRange * effectiveRange) {
            // 阶段 4a：仍在交互范围外 —— 校验攻击移动范围后重新寻路。
            if (!canExecuteMovementCommands() || unitCommand.attackMoveRange == 0.0f) {
                advanceWaypoint();
                return;
            }
            boolean exceedsAttackMoveRange = false;
            if (unitCommand.attackMoveRange >= 0.0f) {
                if (unitCommand.attackMoveRange < Utility.fastSquareRootInt((int) distanceSqToTarget) - effectiveRange) {
                    exceedsAttackMoveRange = true;
                }
            }
            if (exceedsAttackMoveRange) {
                advanceWaypoint();
                return;
            }
            this.isPathingActive = true;
            this.pathTargetX = targetX;
            this.pathTargetY = targetY;
            if (interactionRange > 58) {
                this.pathTargetRadius = (int) ((interactionRange - 41.0f) / (gameEngine.tileMap.tileWorldSizeX * 1.414f));
            } else {
                this.pathTargetRadius = 0;
            }
            if (interactionRange < 30 || isMeleeInteraction) {
                if (distanceSqToTarget < 841.0f) {
                    this.canAttack = true;
                }
                float nearRange = interactionRange + 14;
                if (distanceSqToTarget < nearRange * nearRange && this.repathCooldown > 0.0f && this.aU == null) {
                    this.canAttack = true;
                }
            }
            this.repathDistanceThreshold = this.pathTargetRadius;
            if (this.repathCooldown > 90.0f) {
                this.repathCooldown = 90.0f;
            }
            return;
        }
        // 阶段 4b：已进入交互范围 —— 转向目标并蓄力，蓄满后才开始作业。
        int turretIndex = getDefaultTurretIndex();
        if (turretIndex == -1) {
            turretIndex = 0;
        }
        float facingDelta = 0.0f;
        if (requiresFacingForActions()) {
            facingDelta = rotateTowardWorldPoint(f, targetX, targetY);
        }
        boolean actionReady = false;
        if (Utility.abs(facingDelta) < 30.0f || !requiresFacingForActions()) {
            this.isActing = true;
            unitStateTracker.stateFlag1 = true;
            UnitMovementData actionData = this.movementLevels[turretIndex];
            if (actionData.speed < getTurretWarmup(turretIndex)) {
                actionData.speed += f;
            } else {
                actionData.speed = getTurretWarmup(turretIndex);
                actionReady = true;
            }
        }
        if (!actionReady) {
            return;
        }
        // 阶段 5：维修 —— 建造中的目标推进建造进度，已建成的目标补充生命值。
        if (unitCommand.commandType != UnitCommandType.reclaim) {
            if (targetUnit.buildProgress < 1.0f) {
                updateUnitMovement();
                float repairProgressRate = getRepairProgressRate(targetUnit);
                float buildProgressDelta = repairProgressRate * f;
                boolean cappedAtFull = false;
                boolean insufficientResources = false;
                UnitPrice repairOrReclaimPrice = getRepairOrReclaimPrice(targetUnit);
                if (repairOrReclaimPrice != null) {
                    if (targetUnit.buildProgress + buildProgressDelta > 1.0f) {
                        buildProgressDelta = 1.0f - targetUnit.buildProgress;
                        cappedAtFull = true;
                    }
                    double unpaidProgress = (targetUnit.buildProgress + buildProgressDelta) - targetUnit.paidBuildProgress;
                    double billableProgress = 0.0d;
                    if (cappedAtFull) {
                        billableProgress = 1.0f - targetUnit.paidBuildProgress;
                    } else if (unpaidProgress >= 0.0010000000474974513d) {
                        // 只按 0.1% 的整数倍结算，避免浮点误差累积成额外费用。
                        billableProgress = ((double) ((int) (unpaidProgress / 0.0010000000474974513d))) * 0.0010000000474974513d;
                    }
                    boolean resourceShortage = false;
                    if (billableProgress > 0.0d && this.team.resourceShortageTracker.a(repairOrReclaimPrice)) {
                        resourceShortage = true;
                    }
                    if (!resourceShortage && (billableProgress <= 0.0d || repairOrReclaimPrice.tryPay(this, billableProgress))) {
                        targetUnit.paidBuildProgress = (float) (((double) targetUnit.paidBuildProgress) + billableProgress);
                    } else {
                        if (!resourceShortage) {
                            this.team.resourceShortageTracker.a(repairOrReclaimPrice, this, billableProgress);
                        }
                        buildProgressDelta = 0.0f;
                        cappedAtFull = false;
                        insufficientResources = true;
                    }
                }
                if (!insufficientResources) {
                    a(targetUnit, f, turretIndex);
                    float newBuildProgress = targetUnit.buildProgress + buildProgressDelta;
                    if (cappedAtFull) {
                        newBuildProgress = 1.0f;
                    }
                    targetUnit.r(newBuildProgress);
                    if (newBuildProgress >= 1.0f && repairProgressRate < 0.3d && targetUnit.team == gameEngine.playerTeam) {
                        gameEngine.gameUI.warLogDisplay.logUnitCreated(targetUnit);
                    }
                    this.aO = false;
                    return;
                }
                this.aO = true;
                return;
            }
            a(targetUnit, f, turretIndex);
            targetUnit.currentHealth += getNanoRepairSpeed(targetUnit) * f;
            if (targetUnit.currentHealth > targetUnit.maxHealth) {
                targetUnit.currentHealth = targetUnit.maxHealth;
                advanceWaypoint();
            }
            this.aO = false;
            return;
        }
        // 阶段 6：回收 —— 先拆建造进度，再扣生命值，归零时标记销毁。
        b(targetUnit, f, turretIndex);
        this.aO = false;
        updateUnitMovement();
        boolean targetDestroyed = false;
        boolean awardsCredits = isResourceNode(targetUnit);
        float reclaimDamagePerSecond = calculateUnitSpeed(targetUnit);
        boolean isResourceNode = targetUnit.getResourceRate() > 0.0f;
        UnitPrice repairOrReclaimPrice2 = getRepairOrReclaimPrice(targetUnit);
        boolean switchToReclaim = false;
        if (!isResourceNode && this.wayPointTimer < 100.0f) {
            if (targetUnit.buildProgress < 0.5d) {
                if (repairOrReclaimPrice2 == null) {
                    switchToReclaim = true;
                }
            } else if (targetUnit.currentHealth / targetUnit.maxHealth < 0.5d) {
                switchToReclaim = true;
            }
        }
        if (!switchToReclaim) {
            if (targetUnit.buildProgress < 1.0f) {
                float reclaimStep = getReclaimRate(targetUnit) * f;
                if (reclaimStep >= targetUnit.buildProgress) {
                    reclaimStep = targetUnit.buildProgress;
                    targetUnit.buildProgress = 0.0f;
                } else {
                    targetUnit.buildProgress -= reclaimStep;
                }
                targetUnit.paidBuildProgress = targetUnit.buildProgress;
                if (repairOrReclaimPrice2 != null) {
                    repairOrReclaimPrice2.refund((BaseUnit) this, reclaimStep, true);
                }
                if (targetUnit.buildProgress <= 0.0f) {
                    targetDestroyed = true;
                }
            } else {
                float healthDamage = reclaimDamagePerSecond * f;
                if (healthDamage >= targetUnit.currentHealth) {
                    healthDamage = targetUnit.currentHealth;
                    targetUnit.currentHealth = -1.0f;
                } else {
                    targetUnit.currentHealth -= healthDamage;
                }
                targetUnit.damageEffectDurationTimer = 1000.0f;
                if (awardsCredits) {
                    // 按损失的生命比例返还资源，不足 1 的资源先累计到 pendingCredits。
                    float healthFraction = healthDamage / targetUnit.maxHealth;
                    UnitPrice rewardPrice = targetUnit.getBuildPrice();
                    UnitPrice reclaimPrice = targetUnit.getReclaimPrice();
                    if (reclaimPrice != null) {
                        rewardPrice = reclaimPrice;
                    }
                    if (rewardPrice.getCredits() > 0) {
                        this.pendingCredits += healthFraction * rewardPrice.getCredits();
                        if (this.pendingCredits > 1.0f) {
                            this.team.credits += (double) ((int) this.pendingCredits);
                            this.pendingCredits -= (int) this.pendingCredits;
                        }
                        rewardPrice.refund((BaseUnit) this, healthFraction, false);
                    } else {
                        rewardPrice.refund((BaseUnit) this, healthFraction, true);
                    }
                }
                if (targetUnit.currentHealth <= 0.0f) {
                    targetDestroyed = true;
                }
            }
        }
        if (targetDestroyed && !targetUnit.isDead) {
            // 阶段 7：返还残值（回收价为 null 时用建造成本打八折）并移除目标。
            if (!awardsCredits) {
                UnitPrice reclaimRefund = targetUnit.getReclaimPrice();
                if (reclaimRefund != null) {
                    GameEngine.log("refund: " + reclaimRefund.formatPriceText(false, true, 10, true));
                    reclaimRefund.refund((BaseUnit) this, 1.0d, true);
                } else {
                    UnitPrice buildRefund = targetUnit.getBuildPrice();
                    if (targetUnit.price != null) {
                        buildRefund = targetUnit.price;
                        GameEngine.log("refund==null overridePriceBuildCost: " + buildRefund.formatPriceText(false, true, 10, true));
                    }
                    buildRefund.refund((BaseUnit) this, 0.800000011920929d, true);
                    if (targetUnit.buildProgress >= 1.0f && repairOrReclaimPrice2 != null) {
                        repairOrReclaimPrice2.refund((BaseUnit) this, 0.800000011920929d, true);
                    }
                }
            }
            targetUnit.isDead = true;
            targetUnit.unitCreationTime = gameEngine.gameTimeMillis;
            targetUnit.removeFromGame();
            if ((targetUnit instanceof OrderableUnit) && targetUnit.isBuildingInstance()) {
                gameEngine.pathfindingEngine.updateDynamicCosts((OrderableUnit) targetUnit);
            }
        }
    }

    /* JADX INFO: renamed from: k */
    public void updateMovementLogic(float delta) {
        GameEngine gameEngine = GameEngine.getInstance();

        // 1) 清理上一帧的临时目标；攻击目标保留一小段时间供炮塔转向
        if (this.targetUnit != null) {
            this.targetUnit = null;
        }
        if (this.attackTargetUnit != null) {
            this.bS = Utility.moveTowardsZero(this.bS, delta);
            this.targetUnit = this.attackTargetUnit;
            if (this.bS == 0.0f) {
                this.attackTargetUnit = null;
            }
        }

        // 2) 路径重试冷却与移动节流衰减
        if (this.repathCooldown != 0.0f) {
            this.repathCooldown = Utility.moveTowardsZero(this.repathCooldown, delta);
        }
        if (this.rotation != 0.0f) {
            this.moveThrottle = Utility.moveTowardsZero(this.moveThrottle, delta);
        }

        // 3) 取当前命令；目标处于传送事务中时只保留命令，不与其交互
        UnitCommand command = getCurrentWaypoint();
        if (command != null && command.targetUnit != null && command.targetUnit.isTransferUnavailable()) {
            command = null;
        }
        this.canAttack = false;
        boolean wasPathingActive = this.isPathingActive;
        this.isPathingActive = false;
        this.isLowPriority = false;
        this.repathDistanceThreshold = 150;
        if (command != null && command.maxWayPointSurvivingTime > 0.0f
                && command.maxWayPointSurvivingTime < this.wayPointTimer) {
            advanceWaypointWithTransportedUnits();
            command = null;
        }

        // 4) 按命令类型分派到对应的状态机
        UnitStateTracker state = aP;
        state.a();
        if (command != null) {
            this.wayPointTimer += delta;
            UnitCommandType commandType = command.commandType;
            if (commandType == UnitCommandType.move || commandType == UnitCommandType.attackMove
                    || commandType == UnitCommandType.patrol) {
                updateMoveAttackMovePatrolCommand(delta, command, state, wasPathingActive);
            } else if (commandType == UnitCommandType.attack) {
                updateAttackCommand(delta, command, state);
            } else if (commandType == UnitCommandType.build) {
                updateBuildCommand(delta, command, state);
            } else if (commandType == UnitCommandType.repair || commandType == UnitCommandType.reclaim) {
                updateRepairOrReclaimCommand(delta, command, state);
            } else if (commandType == UnitCommandType.loadInto) {
                updateLoadIntoCommand(delta, command, state);
            } else if (commandType == UnitCommandType.loadUp) {
                updateLoadUpCommand(delta, command, state);
            } else if (commandType == UnitCommandType.touchTarget) {
                updateTouchTargetCommand(delta, command, state);
            } else if (commandType == UnitCommandType.guard || commandType == UnitCommandType.guardAt
                    || commandType == UnitCommandType.follow) {
                updateGuardOrFollowCommand(delta, command, state);
            } else if (commandType == UnitCommandType.triggerAction
                    || commandType == UnitCommandType.triggerActionWhenInRange) {
                updateTriggerActionCommand(delta, command, state);
            } else if (commandType == UnitCommandType.setPassiveTarget) {
                updateSetPassiveTargetCommand(delta, command, state);
            }
            if (command != getCurrentWaypoint()) {
                command = null;
            }
        }
        this.isActing = state.stateFlag1;

        // 5) 重复命令：执行完一条后推进到下一条（guard/patrol 作为下一命令时除外）
        if (command != null && command.isRepeating && this.waypointCount > 1) {
            boolean shouldAdvanceRepeating = true;
            UnitCommand nextCommand = getWaypointAt(1);
            if (nextCommand != null && (nextCommand.commandType == UnitCommandType.guard
                    || nextCommand.commandType == UnitCommandType.patrol)) {
                shouldAdvanceRepeating = false;
            }
            if (shouldAdvanceRepeating) {
                advanceWaypoint();
                command = null;
            }
        }
        if (command == null) {
            this.isPathingActive = false;
        }

        // 6) 路径/挂载状态收尾
        if (this.isPathingActive) {
            AttachmentSlotDefinition slot = getAttachmentData();
            if (slot != null && slot.H) {
                detachFromParent();
            }
        } else if (this.pathRetryCount != 0) {
            this.pathRetryCount = (byte) 0;
        }

        // 7) 自动索敌与按命令更新移动状态
        updateAttackTargeting(gameEngine, delta);
        updateMovementStateFromCommand(gameEngine, delta, command, state);
    }

    /* JADX INFO: renamed from: a */
    private void navigateToPosition(float f, float f2, float f3) {
        if (this.navigationAngle < -900.0f) {
            this.navigationAngle = Utility.getAngleBetweenPoints(this.posX, this.posY, f2, f3);
        }
        if (f < 10000.0f && isSecondaryBarRecharging()) {
            this.isSecondaryRecharging = true;
        }
        if (this.isSecondaryRecharging) {
            if (this.currentEnergy < ((double) getMaxEnergy()) * 0.6d || (f < 40000.0f && this.currentEnergy < getMaxEnergy())) {
                this.pathTargetX += Utility.fastCos(this.navigationAngle + 180.0f) * 600.0f;
                this.pathTargetY += Utility.fastSin(this.navigationAngle + 180.0f) * 600.0f;
            } else {
                this.isSecondaryRecharging = false;
                this.navigationAngle = -999.0f;
                clearPathData();
            }
        }
    }

    /* JADX INFO: renamed from: a */
    private void updateTransportMovementState(float f, PositionData positionData, UnitStateTracker unitStateTracker, UnitCommand unitCommand) {
        PositionData pathPositionAt;
        PositionData pathPositionAt2;
        float f2;
        float f3;
        float f4;
        GameEngine gameEngine = GameEngine.getInstance();
        OrderableUnit orderableUnit = this.transportedBy;
        float f5 = orderableUnit.posX + this.transportOffsetX;
        float f6 = orderableUnit.posY + this.transportOffsetY;
        int i = gameEngine.gameTimeMillis - orderableUnit.lastTransportPathUpdateTick;
        float fDistanceSq = Utility.distanceSq(this.posX, this.posY, f5, f6);
        if (i > 300 || this.blockedRecoveryTime > 1.0f) {
            this.transportRecoveryTime += f;
        }
        boolean z = false;
        if (this.transportRecoveryTime > 300.0f) {
            z = true;
        }
        if (i > 300 && fDistanceSq > 250000.0f) {
            z = true;
        }
        if (this.blockedRecoveryTime > 1.0f) {
            if (this.moveThrottle != 0.0f) {
                z = true;
            }
            if (this.transportRecoveryTime > 10.0f) {
                z = true;
            }
        }
        if (z) {
            this.moveThrottle = 90.0f;
        }
        if (this.moveThrottle == 0.0f) {
            clearPathData();
            unitStateTracker.stateValue1 = f5;
            unitStateTracker.stateValue2 = f6;
            PositionData pathPositionAt3 = null;
            if (i < 3000 && 0 == 0 && orderableUnit.totalPathPositions > 2 && orderableUnit.totalPathPositions - orderableUnit.activePathCount <= 2) {
                pathPositionAt3 = orderableUnit.getPathPositionAt(2);
            }
            if (i < 1500 && pathPositionAt3 == null && orderableUnit.totalPathPositions > 0 && orderableUnit.activePathCount + 0 >= orderableUnit.totalPathPositions) {
                PositionData pathPositionAt4 = orderableUnit.getPathPositionAt(0);
                pathPositionAt3 = aW;
                float angleBetweenPoints = Utility.getAngleBetweenPoints(orderableUnit.posX, orderableUnit.posY, pathPositionAt4.posX, pathPositionAt4.posY);
                float f7 = 80.0f;
                if (i > 300) {
                    f7 = 80.0f - ((i - 300) * 0.06666667f);
                }
                pathPositionAt3.posX = orderableUnit.posX + (Utility.fastCos(angleBetweenPoints) * f7);
                pathPositionAt3.posY = orderableUnit.posY + (Utility.fastSin(angleBetweenPoints) * f7);
            }
            if (pathPositionAt3 != null) {
                unitStateTracker.stateFlag3 = true;
                unitStateTracker.stateValue1 = pathPositionAt3.posX + this.transportOffsetX;
                unitStateTracker.stateValue2 = pathPositionAt3.posY + this.transportOffsetY;
            } else if (orderableUnit.totalPathPositions >= 2 && orderableUnit.activePathCount >= 1) {
                if (orderableUnit.activePathCount >= 2) {
                    pathPositionAt = orderableUnit.getPathPositionAt(0);
                    pathPositionAt2 = orderableUnit.getPathPositionAt(1);
                } else {
                    pathPositionAt = orderableUnit.getPathPositionAt(0);
                    pathPositionAt2 = orderableUnit.getPathPositionAt(0);
                }
                if (pathPositionAt != null && pathPositionAt2 != null) {
                    float fDistanceInt = 1.0f - ((Utility.distanceInt(orderableUnit.posX, orderableUnit.posY, pathPositionAt.posX, pathPositionAt.posY) - 15.0f) * 0.05f);
                    if (fDistanceInt > 2.0f) {
                        fDistanceInt = 2.0f;
                    }
                    if (fDistanceInt < 0.0f) {
                        fDistanceInt = 0.0f;
                    }
                    if (fDistanceInt > 1.0f) {
                        if (orderableUnit.activePathCount >= 3) {
                            PositionData pathPositionAt5 = orderableUnit.getPathPositionAt(2);
                            float f8 = pathPositionAt2.posX - pathPositionAt.posX;
                            float f9 = pathPositionAt2.posY - pathPositionAt.posY;
                            f2 = f8 + ((pathPositionAt5.posX - pathPositionAt2.posX) * (fDistanceInt - 1.0f));
                            f3 = f9 + ((pathPositionAt5.posY - pathPositionAt2.posY) * (fDistanceInt - 1.0f));
                        } else {
                            f2 = pathPositionAt2.posX - pathPositionAt.posX;
                            f3 = pathPositionAt2.posY - pathPositionAt.posY;
                        }
                    } else {
                        f2 = (pathPositionAt2.posX - pathPositionAt.posX) * fDistanceInt;
                        f3 = (pathPositionAt2.posY - pathPositionAt.posY) * fDistanceInt;
                    }
                    float f10 = pathPositionAt.posX + this.transportOffsetX + f2;
                    float f11 = pathPositionAt.posY + this.transportOffsetY + f3;
                    unitStateTracker.stateValue1 = f10;
                    unitStateTracker.stateValue2 = f11;
                }
            }
            float f12 = 45.0f;
            if (this.blockedRecoveryTime <= 1.0f) {
                f12 = 60.0f;
            } else if (i < 500 && this.blockedRecoveryTime <= 1.0f) {
                f12 = 110.0f;
            }
            if (fDistanceSq < f12 * f12) {
                this.transportRecoveryTime = 0.0f;
            }
            boolean z2 = false;
            UnitCommand currentWaypoint = orderableUnit.getCurrentWaypoint();
            if (currentWaypoint == null || unitCommand != null) {
            }
            if (currentWaypoint == null || 0 != 0) {
                this.transportRecoveryDelay += f;
                boolean z3 = false;
                if (unitCommand != null && (unitCommand.commandType == UnitCommandType.move || unitCommand.commandType == UnitCommandType.attackMove || unitCommand.commandType == UnitCommandType.patrol)) {
                    z3 = true;
                }
                if (z3 && this.transportRecoveryDelay > 600.0f) {
                    f4 = 260.0f;
                } else if (z3 && this.transportRecoveryDelay > 360.0f) {
                    f4 = 140.0f;
                } else if (z3 && this.transportRecoveryDelay > 180.0f) {
                    f4 = 70.0f;
                } else if (z3 && this.transportRecoveryDelay > 120.0f) {
                    f4 = 50.0f;
                } else {
                    f4 = 16.0f;
                }
                if (fDistanceSq < f4 * f4) {
                    z2 = true;
                }
                if (0 != 0) {
                    z2 = true;
                }
            }
            if (z2) {
                boolean z4 = false;
                if (currentWaypoint == null) {
                    z4 = true;
                }
                if (0 != 0) {
                    z4 = true;
                }
                if (z4 && Utility.abs(faceTowardPosition(f, this.formationSlotAngle)) < 3.0f && unitCommand != null) {
                    if (unitCommand.commandType == UnitCommandType.move || unitCommand.commandType == UnitCommandType.attackMove) {
                        advanceWaypoint();
                        if (orderableUnit != null) {
                            boolean z5 = false;
                            UnitCommand currentWaypoint2 = getCurrentWaypoint();
                            UnitCommand currentWaypoint3 = orderableUnit.getCurrentWaypoint();
                            if (currentWaypoint2 != null && currentWaypoint3 != null && currentWaypoint2.isSameCommand(currentWaypoint3)) {
                                z5 = true;
                            }
                            if (!z5) {
                                setTransportParent((OrderableUnit) null);
                                return;
                            }
                            return;
                        }
                        return;
                    }
                    return;
                }
                return;
            }
            if (0 == 0) {
                unitStateTracker.stateFlag2 = true;
                return;
            }
            return;
        }
        PositionData pathPositionAt6 = null;
        if (0 == 0 && orderableUnit.totalPathPositions > 2 && 8 < orderableUnit.activePathCount) {
            pathPositionAt6 = orderableUnit.getPathPositionAt(8);
        }
        if (pathPositionAt6 == null) {
            pathPositionAt6 = aW;
            pathPositionAt6.posX = orderableUnit.posX;
            pathPositionAt6.posY = orderableUnit.posY;
        }
        float fDistanceSq2 = Utility.distanceSq(this.posX, this.posY, pathPositionAt6.posX, pathPositionAt6.posY);
        float f13 = this.radius + orderableUnit.radius + 15.0f;
        float f14 = this.radius + orderableUnit.radius + 100.0f;
        if (fDistanceSq2 < f13 * f13) {
            this.transportRecoveryTime = 0.0f;
            this.moveThrottle = 0.0f;
        } else if (fDistanceSq2 < f14 * f14) {
        }
        if (this.aU == null && positionData != null && ((Utility.abs(this.lastPathTargetX - pathPositionAt6.posX) > 300.0f || Utility.abs(this.lastPathTargetY - pathPositionAt6.posY) > 300.0f) && this.repathCooldown > 30.0f)) {
            this.repathCooldown = 30.0f;
        }
        if (this.repathCooldown == 0.0f && this.aU == null) {
            this.repathCooldown = 700.0f;
            requestPathToTarget(pathPositionAt6.posX, pathPositionAt6.posY, 0, false, false);
        }
        if (positionData != null) {
            unitStateTracker.stateValue1 = positionData.posX;
            unitStateTracker.stateValue2 = positionData.posY;
            if (0 == 0) {
                unitStateTracker.stateFlag2 = true;
            }
        }
    }

    /* JADX INFO: renamed from: a */
    private void updateMovementStateFromCommand(GameEngine gameEngine, float f, UnitCommand unitCommand, UnitStateTracker unitStateTracker) {
        boolean canMoveNow = isMovable();
        // 阶段 1：提交待处理路径结果；运输父单位失效时解除挂载。
        if (this.aU != null) {
            applyPendingPathResult(gameEngine);
        }
        if (this.transportedBy != null && (this.transportedBy.isDead || !this.transportedBy.isAlive())) {
            setTransportParent((OrderableUnit) null);
        }
        if (this.isPathingActive) {
            PositionData currentPathPosition = getCurrentPathPosition();
            UnitCommand currentWaypoint = getCurrentWaypoint();
            if (currentWaypoint == null) {
                unitStateTracker.isReset = false;
            }
            if (L) {
                unitStateTracker.isReset = false;
            }
            if (this.isTransportAttached && this.transportedUnitCount > 0 && isPathStuck()) {
                this.lastTransportPathUpdateTick = gameEngine.gameTimeMillis;
            }
            // 运输单位换了命令时，被运输单位不能沿用旧状态。
            UnitCommand transportWaypoint;
            if (currentWaypoint != null && this.transportedBy != null && unitStateTracker.isReset && (transportWaypoint = this.transportedBy.getCurrentWaypoint()) != null && !transportWaypoint.isSameCommand(currentWaypoint)) {
                unitStateTracker.isReset = false;
            }
            if (this.transportedBy != null && unitStateTracker.isReset) {
                // 阶段 2a：被运输时由运输单位决定移动状态。
                updateTransportMovementState(f, currentPathPosition, unitStateTracker, unitCommand);
            } else if (this.spawnExitLockTimer != 0.0f) {
                // 阶段 2b：出生点尚未解锁，直接停在目标点。
                unitStateTracker.stateValue1 = this.pathTargetX;
                unitStateTracker.stateValue2 = this.pathTargetY;
                unitStateTracker.stateFlag2 = true;
            } else {
                // 阶段 2c：判断是否需要重新请求路径。
                boolean needsRepath = false;
                if (this.aU == null) {
                    if (currentPathPosition == null) {
                        if (this.isPathIncomplete && this.repathCooldown < 450.0f && this.aU == null) {
                            needsRepath = true;
                        }
                        if (this.repathCooldown == 0.0f) {
                            needsRepath = true;
                        }
                    }
                    // 空军/惯性单位在目标点偏移时也要重算路径。
                    if (this.repathCooldown == 0.0f && (isAirborne() || useVelocityExtendedRange())) {
                        float repathTolerance = getAttackRange() - 1.0f;
                        if (Utility.abs(this.lastPathTargetX - this.pathTargetX) > repathTolerance || Utility.abs(this.lastPathTargetY - this.pathTargetY) > repathTolerance) {
                            needsRepath = true;
                        }
                    }
                    if (unitCommand != null && this.repathCooldown == 0.0f && ((unitCommand.commandType == UnitCommandType.loadInto || unitCommand.commandType == UnitCommandType.loadUp) && (Utility.abs(this.lastPathTargetX - this.pathTargetX) > 12.0f || Utility.abs(this.lastPathTargetY - this.pathTargetY) > 12.0f))) {
                        needsRepath = true;
                    }
                    if (unitCommand != null) {
                        float repathThreshold = this.repathDistanceThreshold;
                        if (Utility.abs(this.lastPathTargetX - this.pathTargetX) > repathThreshold || Utility.abs(this.lastPathTargetY - this.pathTargetY) > repathThreshold) {
                            if (this.repathCooldown > 30.0f) {
                                this.repathCooldown = 30.0f;
                            }
                            if (this.repathCooldown == 0.0f) {
                                needsRepath = true;
                            }
                        }
                    }
                }
                if (needsRepath) {
                    this.repathCooldown = 500.0f;
                    requestPathToTarget(this.pathTargetX, this.pathTargetY, this.pathTargetRadius, this.isTransportAttached && this.formationSlotIndex > 1, this.isLowPriority);
                }
                // 阶段 2d：路径点足够近时推进，避免在弯折处反复减速。
                if (currentPathPosition != null && this.pathPositionProvider == null && this.activePathCount >= 2 && getMoveSpeed() > 5.0f) {
                    PositionData nextPathPosition = this.pathPositions[1];
                    float distanceSqToCurrent = Utility.distanceSq(this.posX, this.posY, currentPathPosition.posX, currentPathPosition.posY);
                    float distanceSqToNext = Utility.distanceSq(this.posX, this.posY, nextPathPosition.posX, nextPathPosition.posY);
                    if (distanceSqToCurrent < 36.0f || distanceSqToNext < 361.0f) {
                        advancePathPosition();
                        currentPathPosition = getCurrentPathPosition();
                    }
                }
                // 有路径点时沿路径移动；否则在可攻击状态下直冲目标点。
                if (currentPathPosition != null) {
                    unitStateTracker.stateValue1 = currentPathPosition.posX;
                    unitStateTracker.stateValue2 = currentPathPosition.posY;
                    unitStateTracker.stateFlag2 = true;
                } else if (this.canAttack) {
                    unitStateTracker.stateValue1 = this.pathTargetX;
                    unitStateTracker.stateValue2 = this.pathTargetY;
                    unitStateTracker.stateFlag2 = true;
                }
            }
        }
        applyMovementToward(f, unitStateTracker, unitCommand, canMoveNow);
    }

    /* JADX INFO: renamed from: a */
    private void applyMovementToward(float f, UnitStateTracker unitStateTracker, UnitCommand unitCommand, boolean z) {
        float throttle = 0.0f;
        GameEngine gameEngine = GameEngine.getInstance();
        if (this.isPathingActive && unitStateTracker.stateFlag2 && z) {
            // 阶段 1：取当前路径点，计算距离与朝向。
            float steerX = unitStateTracker.stateValue1;
            float steerY = unitStateTracker.stateValue2;
            float moveSpeed = getMoveSpeed();
            float distanceSqToSteerPoint = Utility.distanceSq(this.posX, this.posY, steerX, steerY);
            float bearingToSteerPoint = Utility.getAngleBetweenPoints(this.posX, this.posY, steerX, ((steerY - this.posY) * getMoveYAxisScalingInverse()) + this.posY);
            // 编队越紧密（bc() 越大），允许的转向越激进。
            boolean sharpFormationTurn = false;
            float formationFactor = getReverseSpeedPercentage();
            if (formationFactor > 0.95f) {
                sharpFormationTurn = true;
            } else if (formationFactor > 0.87d) {
                if (this.formationSlotIndex <= 1 && this.activePathCount > 0 && this.activePathCount <= 9 && this.isTransportAttached && distanceSqToSteerPoint < 250000.0f) {
                    sharpFormationTurn = true;
                }
            } else if (formationFactor > 0.7d) {
                if (this.formationSlotIndex <= 1 && this.activePathCount > 0 && this.activePathCount <= 4 && this.isTransportAttached && distanceSqToSteerPoint < 40000.0f) {
                    sharpFormationTurn = true;
                }
            } else if (formationFactor > 0.4d && this.formationSlotIndex <= 1 && this.activePathCount > 0 && this.activePathCount <= 2 && this.isTransportAttached && distanceSqToSteerPoint < 10000.0f) {
                sharpFormationTurn = true;
            }
            // 阶段 2：转向目标方向。忽略移动命令的单位（如正在开火）只记录目标朝向。
            float facingDelta = 179.0f;
            if (this.attackTarget != null && isFixedFiring() && isIgnoreMoveOrders() && !useVelocityExtendedRange()) {
                this.targetRotation = bearingToSteerPoint;
            } else if (this.bodyMovementFreezeTimer <= 0.0f) {
                facingDelta = rotateToward(f, bearingToSteerPoint, true, sharpFormationTurn);
            }
            // 阶段 3：允许的朝向误差随距离、最大转向速度与惯性放宽。
            float allowedFacingError = 20.0f;
            if (distanceSqToSteerPoint > 361.0f) {
                allowedFacingError = 46.0f;
            }
            if (distanceSqToSteerPoint > 3600.0f) {
                allowedFacingError = 89.0f;
            }
            float maxTurnSpeed = getMaxTurnSpeed();
            if (maxTurnSpeed < 1.4d) {
                if (distanceSqToSteerPoint > 6400.0f) {
                    allowedFacingError *= 0.5f;
                } else {
                    allowedFacingError = 17.0f;
                }
            }
            if (moveSpeed > 5.0f && this.rotation < 0.01d && this.rotation > -0.01d) {
                allowedFacingError = 1.0f;
            }
            if (maxTurnSpeed < 1.1d) {
                allowedFacingError *= 0.7f;
            }
            if (this.rotation > 0.4d && distanceSqToSteerPoint > 16900.0f) {
                allowedFacingError = 180.0f;
            }
            if (requiresExactFacingOnAllWaypoints() && this.totalPathPositions == this.activePathCount) {
                allowedFacingError = 1.0f;
            }
            if (isIgnoreMoveOrders()) {
                allowedFacingError = 181.0f;
            }
            // 阶段 4：朝向误差达标后给油门，并按与路径点的距离减速。
            boolean isSinglePathNode = this.activePathCount == 1;
            if ((!isSinglePathNode || distanceSqToSteerPoint >= 4.0f * 4.0f) && Utility.abs(facingDelta) <= allowedFacingError) {
                throttle = 1.0f;
                if (unitStateTracker.stateFlag3) {
                    // 编队收拢阶段：接近目标时逐级降速。
                    if (distanceSqToSteerPoint < 2500.0f) {
                        throttle = 1.0f - 0.15f;
                    }
                    if (distanceSqToSteerPoint < 900.0f) {
                        throttle -= 0.15f;
                    }
                    if (distanceSqToSteerPoint < 225.0f) {
                        throttle -= 0.3f;
                    }
                } else if (this.transportedBy != null) {
                    // 跟随运输单位时允许略微超速追队。
                    if (distanceSqToSteerPoint > 400.0f) {
                        throttle = 1.0f + 0.2f;
                    }
                    if (distanceSqToSteerPoint < 49.0f) {
                        throttle -= 0.15f;
                    }
                    if (distanceSqToSteerPoint < 9.0f) {
                        throttle -= 0.15f;
                    }
                }
                if (distanceSqToSteerPoint < 9.0f) {
                    throttle = 0.0f;
                }
            }
            // 阶段 5：单节点路径的进站微调，避免高速冲过终点。
            if (isSinglePathNode && throttle != 0.0f) {
                if (distanceSqToSteerPoint < 324.0f && getMoveDecelerationSpeed() < 0.13f && getMoveSpeed() > 1.0f) {
                    throttle = 0.5f * throttle;
                }
                if (distanceSqToSteerPoint < 169.0f && getMoveDecelerationSpeed() < 0.15f && getMoveSpeed() > 0.9f) {
                    throttle = 0.5f * throttle;
                }
                if (moveSpeed > 5.0f) {
                    if (distanceSqToSteerPoint < 324.0f && throttle > 0.5f) {
                        throttle = 0.5f;
                    }
                    if (distanceSqToSteerPoint < 81.0f && throttle > 0.25f) {
                        throttle = 0.25f;
                    }
                }
            }
            // 阶段 6：判断是否已到达当前路径点（单节点 4 单位内，多节点 16 单位内）。
            boolean reachedPathNode = false;
            if (!isSinglePathNode && distanceSqToSteerPoint < 256.0f) {
                reachedPathNode = true;
            }
            if (isSinglePathNode && distanceSqToSteerPoint < 4.0f * 4.0f) {
                reachedPathNode = true;
            }
            if ((this.lastCollisionTick == gameEngine.currentTick || this.lastCollisionTick == gameEngine.currentTick - 1) && this.lastDamagedBy != null && this.lastDamagedBy.isWithinRange(steerX, steerY, 2.0f)) {
                reachedPathNode = true;
            }
            // 阶段 7：卡住计时——过久未推进则跳到下一个路径点或直接清空路径。
            if (throttle > 0.0f) {
                this.pathRetryTimer += f;
                if (this.pathRetryTimer > 200.0f && distanceSqToSteerPoint < 3600.0f && this.activePathCount >= 2) {
                    float retryTimerSnapshot = this.pathRetryTimer;
                    advancePathPosition();
                    this.pathRetryTimer = retryTimerSnapshot;
                }
                if (this.pathRetryTimer > 600.0f && this.activePathCount >= 2 && this.pathPositionProvider == null) {
                    clearPathData();
                }
                if (this.pathRetryTimer > 80.0f && this.blockedRecoveryTime > 30.0f) {
                    clearPathData();
                }
                if (this.pathRetryTimer > 40.0f && this.activePathCount >= 2 && this.pathPositionProvider == null) {
                    PositionData nextPathPosition = this.pathPositions[1];
                    if (Utility.distanceSq(this.posX, this.posY, nextPathPosition.posX, nextPathPosition.posY) < distanceSqToSteerPoint) {
                        float retryTimerSnapshot = this.pathRetryTimer;
                        advancePathPosition();
                        this.pathRetryTimer = retryTimerSnapshot;
                    }
                }
            }
            // 阶段 8：到达路径点；单节点移动命令直接完成。
            if (reachedPathNode) {
                advancePathPosition();
                if (isSinglePathNode) {
                    this.transportRecoveryTime = 0.0f;
                    this.moveThrottle = 0.0f;
                    if (!this.isPathIncomplete && this.transportedBy == null && unitCommand != null && unitCommand.commandType == UnitCommandType.move) {
                        advanceWaypointWithTransportedUnits();
                    }
                }
            }
        }
        // 阶段 9：把油门写入 rotation（倒车取负，冰冻时归零）。
        if (this.isRotating && !isIgnoreMoveOrders()) {
            throttle = (-throttle) * getReverseSpeedPercentage();
        }
        if (this.bodyMovementFreezeTimer > 0.0f) {
            throttle = 0.0f;
        }
        if (isSlidingMovement()) {
            this.rotation = throttle;
        } else {
            // 加速与减速受加速度/制动能力限制。
            if (this.rotation < throttle) {
                this.rotation = Utility.distanceSq(this.rotation, throttle, getMoveAccelerationSpeed() * f);
            }
            if (this.rotation > throttle) {
                this.rotation = Utility.distanceSq(this.rotation, throttle, getMoveDecelerationSpeed() * f);
            }
        }
        this.isMoving = unitStateTracker.stateFlag2 && z;
    }


    @Deprecated
    /* JADX INFO: renamed from: Z */
    public boolean hasAttackTarget() {
        return this.attackTarget != null;
    }

    /* JADX INFO: renamed from: aa */
    public boolean hasActiveMovementTarget() {
        if (this.attackTarget != null && !this.attackTarget.isDead) {
            int techLevel = getTechLevel();
            for (int i = 0; i < techLevel; i++) {
                if (this.movementLevels[i].targetUnit != null && canTurretShoot(i)) {
                    return true;
                }
            }
            return false;
        }
        return false;
    }

    /* JADX INFO: renamed from: ab */
    public BaseUnit getCommandOrAttackTarget() {
        if (this.attackTarget != null && !this.attackTarget.isDead) {
            return this.attackTarget;
        }
        UnitCommand currentWaypoint = getCurrentWaypoint();
        if (currentWaypoint != null && currentWaypoint.targetUnit != null && !currentWaypoint.targetUnit.isDead) {
            return currentWaypoint.targetUnit;
        }
        return null;
    }

    /* JADX INFO: renamed from: a */
    private void queryNearbyCollisionUnits(GameEngine gameEngine, float f, float f2) {
        aQ.a(f2);
        gameEngine.unitSpatialIndex.a(this.posX, this.posY, f2, this, f, aQ);
        if (aQ.callbackCount != 0) {
            if (this.attackTarget == null || !isWithinEngagementRange(this.attackTarget)) {
                aR.a(f2);
                gameEngine.unitSpatialIndex.a(this.posX, this.posY, f2, this, f, aR);
            }
        }
    }

    /* JADX INFO: renamed from: ac */
    public boolean supportsIndependentTurretTargets() {
        return getTechLevel() > 1;
    }

    /* JADX INFO: renamed from: a */
    /**
     * 把主攻击目标下发到各移动层/炮塔。
     * 支持独立炮塔时，每层单独判断能否攻击该目标；不能攻击的层清空目标，
     * 并触发一次空间查询让这些层自行寻找替代目标。
     */
    private void syncAttackTargetToMovementLevels(GameEngine gameEngine, float delta) {
        int techLevel = getTechLevel();
        if (!supportsIndependentTurretTargets()) {
            for (int level = 0; level < techLevel; level++) {
                this.movementLevels[level].targetUnit = this.attackTarget;
            }
            return;
        }

        boolean needsFallbackTarget = false;
        for (int level = 0; level < techLevel; level++) {
            UnitMovementData movement = this.movementLevels[level];
            if (getLinkedTurretIndex(level) != -1) {
                continue;
            }
            if (a(level, this.attackTarget, false, false)) {
                movement.targetUnit = this.attackTarget;
            } else {
                needsFallbackTarget = true;
                if (movement.targetUnit == this.attackTarget) {
                    movement.targetUnit = null;
                }
            }
        }

        if (needsFallbackTarget) {
            float searchRange = getTargetSearchRange(false);
            aT.prepareForUnit(this);
            gameEngine.unitSpatialIndex.a(this.posX, this.posY, searchRange, this, delta, aT);
        }

        for (int level = 0; level < techLevel; level++) {
            int linkedLevel = getLinkedTurretIndex(level);
            if (linkedLevel != -1) {
                this.movementLevels[level].targetUnit = this.movementLevels[linkedLevel].targetUnit;
            }
        }
    }

    /* JADX INFO: renamed from: ad */
    public boolean canAutoAcquireTargets() {
        if (!canAttack()) {
            return false;
        }
        AttachmentSlotDefinition attachmentSlotDefinitionDn = getAttachmentData();
        if (attachmentSlotDefinitionDn != null && !attachmentSlotDefinitionDn.M) {
            return false;
        }
        return true;
    }

    /**
     * 每帧自动索敌与炮塔目标维护：
     * 校验现有目标 → 冷却/炮塔回正 → 必要时范围内搜索 → 下发到炮塔 → 更新激活/旋转。
     */
    /* JADX INFO: renamed from: b */
    private void updateAttackTargeting(GameEngine gameEngine, float f) {
        int techLevel = getTechLevel();
        boolean keepWeaponSpeed = false;
        if (canAutoAcquireTargets()) {
            boolean sharedParentTarget = false;
            boolean targetOutOfRange = false;
            // 阶段 1：校验现有攻击目标；父实体共用目标时保留。
            if (this.attackTarget != null) {
                AttachmentSlotDefinition attachmentSlot = getAttachmentData();
                if (attachmentSlot != null && this.parentEntity != null && attachmentSlot.L && this.parentEntity.attackTarget == this.attackTarget) {
                    sharedParentTarget = true;
                }
                if (!isValidAttackTarget(this.attackTarget, false) && !sharedParentTarget) {
                    this.attackTarget = null;
                }
            }
            if (this.attackTarget != null && !sharedParentTarget) {
                targetOutOfRange = !isWithinEngagementRange(this.attackTarget);
            }
            // 阶段 2：冷却期间炮塔回正；归零后才允许重新索敌。
            this.turretRotation = Utility.moveTowardsZero(this.turretRotation, f);
            this.targetTurretRotation = Utility.moveTowardsZero(this.targetTurretRotation, f);
            if ((this.attackTarget == null || targetOutOfRange) && this.turretRotation == 0.0f && isPassiveTargetingEnabled()) {
                // 用单位坐标做抖动，错开同屏单位的索敌帧。
                this.turretRotation = 20.0f + (this.posX % 5.0f) + (this.posY % 5.0f);
                queryNearbyCollisionUnits(gameEngine, f, getTargetSearchRange(false));
                if (this.attackTarget != null) {
                    this.targetTurretRotation = 0.0f;
                }
            }
            if (this.attackTarget != null && this.targetTurretRotation == 0.0f) {
                this.targetTurretRotation = 20.0f + (this.posX % 5.0f) + (this.posY % 5.0f);
                syncAttackTargetToMovementLevels(gameEngine, f);
            }
            // 阶段 3：逐炮塔决定是否激活（射程内 + 朝向误差足够小）。
            for (int level = 0; level < techLevel; level++) {
                this.movementLevels[level].isActive = false;
            }
            if (this.attackTarget != null) {
                float distanceSqToTarget = Utility.distanceSq(this.posX, this.posY, this.attackTarget.posX, this.attackTarget.posY);
                float engagementRange = getEngagementRange(this.attackTarget);
                if (distanceSqToTarget < engagementRange * engagementRange || sharedParentTarget) {
                    int defaultTurretIndex = getDefaultTurretIndex();
                    for (int level = 0; level < techLevel; level++) {
                        UnitMovementData movement = this.movementLevels[level];
                        BaseUnit turretTarget = movement.targetUnit;
                        if (turretTarget != null) {
                            boolean isPrimaryTarget = turretTarget == this.attackTarget;
                            if (!isPrimaryTarget && !isValidPassiveTarget(turretTarget, true)) {
                                movement.targetUnit = null;
                            } else if (!a(level, turretTarget, false, !isPrimaryTarget)) {
                                movement.targetUnit = null;
                            } else {
                                PointF turretOrigin = getTurretMuzzlePosition(level);
                                PointF targetPoint = getShadowOffsetForLevel(level);
                                targetPoint.x += turretTarget.posX;
                                targetPoint.y += turretTarget.posY;
                                float bearingToTarget = Utility.getAngleBetweenPoints(turretOrigin.x, turretOrigin.y, targetPoint.x, targetPoint.y);
                                // 独立炮塔：先按炮塔自身角度对准；非默认炮塔再校验车体朝向。
                                if (getLinkedTurretIndex(level) == -1 && level != defaultTurretIndex) {
                                    if (!isFixedFiring()) {
                                        movement.a(70);
                                        movement.targetY = movement.targetX;
                                        float turretFacingDelta = 179.0f;
                                        if (!movement.b()) {
                                            turretFacingDelta = rotateTurretTowards(f, bearingToTarget, level);
                                        }
                                        if (Utility.abs(turretFacingDelta) < getTurretMaxAttackAngle(level)) {
                                            movement.isActive = true;
                                        }
                                    } else {
                                        // 建造/维修/回收或正在沿路径移动时不转车体。
                                        boolean hasBuildOrder = false;
                                        UnitCommand currentWaypoint = getCurrentWaypoint();
                                        if (currentWaypoint != null && (currentWaypoint.commandType == UnitCommandType.build || currentWaypoint.commandType == UnitCommandType.repair || currentWaypoint.commandType == UnitCommandType.reclaim)) {
                                            hasBuildOrder = true;
                                        }
                                        if (!hasBuildOrder && (!this.isPathingActive || isIgnoreMoveOrders())) {
                                            float bodyFacingDelta = faceTowardPosition(f, bearingToTarget);
                                            movement.targetY = movement.targetX;
                                            if (Utility.abs(bodyFacingDelta) < getTurretMaxAttackAngle(level)) {
                                                movement.isActive = true;
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    // 阶段 4：推进炮塔转向/射击动画；正在开火的炮塔保持武器转速。
                    for (int level = 0; level < techLevel; level++) {
                        UnitMovementData movement = this.movementLevels[level];
                        BaseUnit turretTarget = movement.targetUnit;
                        if (turretTarget != null) {
                            if (isTurretActive(level) && movement.rotation == 0.0f) {
                                keepWeaponSpeed = true;
                            }
                            if (isTurretActive(level)) {
                                advanceMovementLevelTowardTarget(f, turretTarget, level);
                            }
                        }
                    }
                } else if (!this.isPathingActive && isChaseAttackMode()) {
                    // 阶段 5：追击模式下直接以攻击目标为路径点。
                    this.canAttack = true;
                    this.isPathingActive = true;
                    this.pathTargetX = this.attackTarget.posX;
                    this.pathTargetY = this.attackTarget.posY;
                    this.pathTargetRadius = 0;
                }
            }
        }
        if (this.aN && getCurrentRepairOrReclaimTarget() != null) {
            keepWeaponSpeed = true;
        }
        // 阶段 6：没有持续开火/维修时，武器转速回落到零。
        for (int level = 0; level < techLevel; level++) {
            UnitMovementData movement = this.movementLevels[level];
            if (!keepWeaponSpeed && movement.speed != 0.0f) {
                movement.speed = Utility.moveTowardsZero(movement.speed, getTurretWarmupCooldownRate(level) * f);
            }
        }
    }


    public void onTurretWarmupStart(BaseUnit baseUnit, int i) {
    }

    /* JADX INFO: renamed from: a */
    public boolean advanceMovementLevelTowardTarget(float f, BaseUnit baseUnit, int i) {
        if (isTransferUnavailable() || baseUnit.isTransferUnavailable()) return false;
        UnitMovementData movement = this.movementLevels[i];
        // 阶段 1：共用炮塔直接复制主炮塔的目标点。
        int linkedTurretIndex = getLinkedTurretIndex(i);
        if (linkedTurretIndex != -1) {
            movement.targetX = this.movementLevels[linkedTurretIndex].targetX;
        }
        // 阶段 2：武器转速先升到上限，蓄满后可开火。
        boolean turretReady = isTurretWarmupNoReset(i);
        boolean hasShot = false;
        if (turretReady) {
            if (movement.speed < getTurretWarmup(i)) {
                if (movement.speed == 0.0f) {
                    onTurretWarmupStart(baseUnit, i);
                }
                movement.speed += f;
            } else {
                movement.speed = getTurretWarmup(i);
            }
            hasShot = true;
        }
        if (movement.rotation == 0.0f && canTurretShoot(i)) {
            // 阶段 3：目标不可攻击时炮塔回退，否则蓄满后开火并切换奇偶射。
            if (!a(i, baseUnit, false, false)) {
                movement.rotation = -10.0f;
                return false;
            }
            if (!turretReady) {
                if (movement.speed < getTurretWarmup(i)) {
                    if (movement.speed == 0.0f) {
                        onTurretWarmupStart(baseUnit, i);
                    }
                    movement.speed += f;
                } else {
                    hasShot = true;
                }
            }
            if (hasShot) {
                movement.rotation = getAttackDelay(i) + getTurretWarmupShootDelayTransfer(i);
                if (!turretReady) {
                    movement.speed = 0.0f;
                }
                fireProjectile(baseUnit, i);
                refreshTurretShadowJitter(i);
                movement.isOddShot = !movement.isOddShot;
                return true;
            }
            return false;
        }
        return false;
    }


    /* JADX INFO: renamed from: h */
    public boolean isWithinEngagementRange(BaseUnit baseUnit) {
        float fDistanceSq = Utility.distanceSq(this.posX, this.posY, baseUnit.posX, baseUnit.posY);
        float engagementRange = getEngagementRange(baseUnit);
        if (fDistanceSq < engagementRange * engagementRange) {
            return true;
        }
        return false;
    }

    /* JADX INFO: renamed from: ae */
    public boolean canAttackSubmergedUnits() {
        return false;
    }

    /* JADX INFO: renamed from: af */
    public boolean canAttackFlyingUnits() {
        return true;
    }

    /* JADX INFO: renamed from: ag */
    public boolean canAttackSurfaceUnits() {
        return true;
    }

    public boolean canAttackTargetsNotTouchingWater() {
        return true;
    }

    /* JADX INFO: renamed from: i */
    public boolean canEngageTargetNow(BaseUnit baseUnit) {
        if (isTransferUnavailable() || baseUnit.isTransferUnavailable()) return false;
        int linkedTurretIndex;
        int techLevel = getTechLevel();
        for (int i = 0; i < techLevel; i++) {
            if (canTurretShoot(i) && a(i, baseUnit, false, false) && ((linkedTurretIndex = getLinkedTurretIndex(i)) == -1 || a(linkedTurretIndex, baseUnit, false, false))) {
                return true;
            }
        }
        return false;
    }

    /* JADX INFO: renamed from: j */
    public boolean canEngageTargetWithMovement(BaseUnit baseUnit) {
        if (isTransferUnavailable() || baseUnit.isTransferUnavailable()) return false;
        int linkedTurretIndex;
        int techLevel = getTechLevel();
        for (int i = 0; i < techLevel; i++) {
            if (canTurretShoot(i) && a(i, baseUnit, true, false) && ((linkedTurretIndex = getLinkedTurretIndex(i)) == -1 || a(linkedTurretIndex, baseUnit, true, false))) {
                return true;
            }
        }
        return false;
    }

    public boolean a(int i, BaseUnit baseUnit, boolean z, boolean z2) {
        if (isTransferUnavailable() || baseUnit.isTransferUnavailable()) return false;
        if (!z && z2 && !isWithinEngagementRange(baseUnit)) {
            return false;
        }
        return true;
    }

    /* JADX INFO: renamed from: k */
    public boolean canAttackUnitType(BaseUnit baseUnit) {
        if (baseUnit.isFlying()) {
            return canAttackFlyingUnits();
        }
        if (baseUnit.isSubmerged()) {
            return canAttackSubmergedUnits();
        }
        if (!canAttackTargetsNotTouchingWater() && !baseUnit.isTouchingWater()) {
            return false;
        }
        return canAttackSurfaceUnits();
    }

    /* JADX INFO: renamed from: a */
    public boolean canRepairTarget(BaseUnit baseUnit) {
        return false;
    }

    /* JADX INFO: renamed from: l */
    public boolean canReclaimTarget(BaseUnit baseUnit) {
        if (baseUnit.getResourceRate() != 0.0f && h(baseUnit, true)) {
            return true;
        }
        return canRepairTarget(baseUnit);
    }

    /* JADX INFO: renamed from: a */
    public AbstractUnitAction findActionForUnitType(UnitType unitType, boolean z) {
        return findActionForUnitTypeWithQueueSize(unitType, -1, z);
    }

    /* JADX INFO: renamed from: ai */
    public boolean hasHighPriorityAction() {
        Iterator it = getAvailableActions().iterator();
        while (it.hasNext()) {
            if (((AbstractUnitAction) it.next()).isHighPriority()) {
                return true;
            }
        }
        return false;
    }

    /* JADX INFO: renamed from: a */
    public AbstractUnitAction findActionForUnitTypeWithQueueSize(UnitType unitType, int queueSize, boolean z) {
        // 阶段 1：优先找“可立即执行”的动作；找不到时退回类型匹配项，供 UI 解释为何不可用。
        UnitType actionType;
        ArrayList<AbstractUnitAction> availableActions = getAvailableActions();
        AbstractUnitAction lastMatchingAction = null;
        if (availableActions.size() > 0) {
            for (AbstractUnitAction action : availableActions) {
                UnitType attachedUnitType = action.getAttachedUnitType();
                // AI 视角下把“同类型建造单位”当成同一建筑类型匹配。
                if (z && (actionType = action.getAiConsiderSameAsBuildingUnitType()) != null) {
                    attachedUnitType = actionType;
                }
                // queueSize == -1 表示不限制队列长度。
                if (attachedUnitType == unitType && (queueSize == -1 || queueSize == action.getQueueSize())) {
                    lastMatchingAction = action;
                    if (action.isAvailableWithoutQueue(this) && action.canAfford((BaseUnit) this, false)) {
                        return action;
                    }
                }
            }
        }
        return lastMatchingAction;
    }

    /* JADX INFO: renamed from: b */
    public boolean canUseActionForUnitType(UnitType unitType, boolean z) {
        AbstractUnitAction action = findActionForUnitType(unitType, z);
        if (action == null || action.isNotAvailable(this) || !action.isAvailableWithoutQueue(this)) {
            return false;
        }
        return true;
    }


    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: aj */
    public boolean canUnitAttack() {
        return getUnitType().isUsableAsBuilder();
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: ak */
    public boolean canMove() {
        return getUnitType().isBuilder();
    }

    public void onUnitConstructed(BaseUnit baseUnit) {
    }

    /* JADX INFO: renamed from: al */
    public boolean isTurretUnit() {
        return false;
    }

    public final boolean isValidAttackTarget(BaseUnit baseUnit, boolean z) {
        if (isTransferUnavailable() || baseUnit.isTransferUnavailable()) return false;
        if (this.team == baseUnit.team || baseUnit.isDead || !this.team.isEnemyTeam(baseUnit.team) || this.attackMode == AttackMode.holdFire || this.attackMode == AttackMode.returnFire || baseUnit.transportContainer != null || !canAttackUnitType(baseUnit) || !baseUnit.d((BaseUnit) this)) {
            return false;
        }
        if (!z) {
            float fDistanceSq = Utility.distanceSq(this.posX, this.posY, baseUnit.posX, baseUnit.posY);
            float targetSearchRange = getTargetSearchRange(false);
            if (fDistanceSq < targetSearchRange * targetSearchRange) {
                return true;
            }
            return false;
        }
        return true;
    }

    public final boolean isValidPassiveTarget(BaseUnit baseUnit, boolean z) {
        if (baseUnit.isNotPassivelyTargetedByOtherUnits()) {
            return false;
        }
        return isValidAttackTarget(baseUnit, z);
    }

    /* JADX INFO: renamed from: am */
    public float getPassiveTargetSearchRangeBonus() {
        return 0.0f;
    }

    /* JADX INFO: renamed from: an */
    public boolean isChaseAttackMode() {
        return this.attackMode == AttackMode.outOfRange || this.attackMode == AttackMode.guardArea || this.attackMode == AttackMode.aggressive;
    }

    /* JADX INFO: renamed from: b */
    public float getTargetSearchRange(boolean z) {
        float passiveTargetSearchRangeBonus;
        float fM = getAttackRange();
        UnitCommand currentWaypoint = getCurrentWaypoint();
        if (currentWaypoint != null && (currentWaypoint.commandType == UnitCommandType.attackMove || currentWaypoint.commandType == UnitCommandType.patrol || currentWaypoint.commandType == UnitCommandType.guard)) {
            if (currentWaypoint.commandType == UnitCommandType.patrol) {
                fM += 110.0f;
            } else if (currentWaypoint.commandType == UnitCommandType.guard) {
                fM += 90.0f;
            } else {
                fM += 20.0f;
            }
            if (fM < 190.0f) {
                fM = 190.0f;
            }
        }
        if (this.attackMode == AttackMode.outOfRange) {
            passiveTargetSearchRangeBonus = fM + 250.0f;
        } else if (this.attackMode == AttackMode.guardArea) {
            passiveTargetSearchRangeBonus = fM + 150.0f;
        } else if (this.attackMode == AttackMode.aggressive) {
            passiveTargetSearchRangeBonus = fM + 180.0f;
        } else {
            passiveTargetSearchRangeBonus = fM + getPassiveTargetSearchRangeBonus();
            if (z) {
                passiveTargetSearchRangeBonus += 110.0f;
            }
        }
        return passiveTargetSearchRangeBonus;
    }

    /* JADX INFO: renamed from: ao */
    public UnitCommand queueNextWaypoint() {
        // 阶段 1：先让旧队首退出，再整体后移一格，空出的尾部槽位复用来承载新命令。
        ensureWaypointCapacityForIndex(29);
        if (this.waypointCount > 0) {
            onCurrentWaypointRemoved(this.waypoints[0]);
        }
        UnitCommand recycledCommand = this.waypoints[29];
        for (int index = 29; index >= 1; index--) {
            this.waypoints[index] = this.waypoints[index - 1];
        }
        this.waypoints[0] = recycledCommand;
        if (this.waypointCount < 29) {
            this.waypointCount++;
        }
        if (this.waypoints[0] == null) {
            this.waypoints[0] = new UnitCommand();
        }
        // 阶段 2：把队首重置成一条干净的新命令，并同步重置计时/路径状态。
        UnitCommand newCommand = this.waypoints[0];
        newCommand.resetCommand();
        this.wayPointTimer = 0.0f;
        this.waypointDwellTimer = 0.0f;
        this.pathRetryTimer = 0.0f;
        onCurrentWaypointChanged(newCommand);
        clearPathData();
        return newCommand;
    }


    public void a(UnitCommand unitCommand) {
    }

    /* JADX INFO: renamed from: b */
    public final void onCurrentWaypointRemoved(UnitCommand unitCommand) {
        this.isActing = false;
    }

    /* JADX INFO: renamed from: c */
    public void onCurrentWaypointChanged(UnitCommand unitCommand) {
        updateUnitMovement();
        this.lastReclaimSearchTick = -9999;
        if (this.attackTarget != null && this.attackTarget.isNotPassivelyTargetedByOtherUnits()) {
            this.attackTarget = null;
        }
    }

    /* JADX INFO: renamed from: ap */
    public UnitCommand appendWaypoint() {
        // 阶段 1：在队尾空槽创建或复用命令对象（容量 30，最多保留 29 条待执行命令）。
        ensureWaypointCapacityForIndex(this.waypointCount);
        if (this.waypoints[this.waypointCount] == null) {
            this.waypoints[this.waypointCount] = new UnitCommand();
        }
        UnitCommand newCommand = this.waypoints[this.waypointCount];
        newCommand.resetCommand();
        if (this.waypointCount < 29) {
            this.waypointCount++;
        }
        // 阶段 2：队首可能变化（从空队列添加时），需要刷新当前命令状态。
        if (this.waypointCount > 0) {
            onCurrentWaypointChanged(this.waypoints[0]);
        }
        return newCommand;
    }

    /* JADX INFO: renamed from: d */
    public UnitCommand appendMoveWaypoint(float f, float f2) {
        UnitCommand unitCommandAppendWaypoint = appendWaypoint();
        unitCommandAppendWaypoint.setMoveTarget(f, f2);
        return unitCommandAppendWaypoint;
    }

    /* JADX INFO: renamed from: n */
    public UnitCommand appendAttackWaypoint(BaseUnit baseUnit) {
        UnitCommand unitCommandAppendWaypoint = appendWaypoint();
        unitCommandAppendWaypoint.setAttackTarget(baseUnit);
        return unitCommandAppendWaypoint;
    }

    /* JADX INFO: renamed from: e */
    public UnitCommand appendAttackMoveWaypoint(float f, float f2) {
        UnitCommand unitCommandAppendWaypoint = appendWaypoint();
        unitCommandAppendWaypoint.setAttackMoveTarget(f, f2);
        return unitCommandAppendWaypoint;
    }

    /* JADX INFO: renamed from: a */
    public boolean isValidNewWaypoint(UnitCommand newWaypoint, boolean logRejection) {
        if (newWaypoint == null) {
            if (logRejection) {
                GameEngine.logColored("isValidNewWaypoint: Skipping null waypoint");
            }
            return false;
        }
        if (newWaypoint.getCommandType() == UnitCommandType.build) {
            // 阶段 1：建造命令必须带建筑类型。
            if (newWaypoint.buildUnitType == null) {
                if (logRejection) {
                    GameEngine.logColored("isValidNewWaypoint: Skipping build waypoint with no buildType");
                }
                return false;
            }
            // 阶段 2：当前单位必须存在对应的建造动作（已解锁且队列长度匹配）。
            AbstractUnitAction buildAction = findActionForUnitTypeWithQueueSize(newWaypoint.buildUnitType, newWaypoint.buildQueueSize, false);
            if (buildAction == null) {
                if (logRejection) {
                    GameEngine.logColored("Unit '" + getUnitType().getUnitTypeDescriptionShort() + "' can not queue build:" + newWaypoint.buildUnitType.getUnitTypeDescriptionShort());
                }
                return false;
            }
            // 强制移动的建造命令跳过可用性检查。
            if (!newWaypoint.isForceMove) {
                if (buildAction.isNotAvailable(this)) {
                    if (logRejection) {
                        GameEngine.logColored("Builder '" + getUnitType().getUnitTypeDescriptionShort() + "' tried to queue a locked building:" + buildAction.getActionIdString());
                    }
                    return false;
                }
                if (!buildAction.isAvailableWithoutQueue(this)) {
                    if (logRejection) {
                        GameEngine.logColored("Builder '" + getUnitType().getUnitTypeDescriptionShort() + "' tried to queue a unavailable building:" + buildAction.getActionIdString());
                    }
                    return false;
                }
                return true;
            }
            return true;
        }
        return true;
    }

    /* JADX INFO: renamed from: d */
    public UnitCommand appendWaypointCopy(UnitCommand unitCommand) {
        UnitCommand copiedCommand = appendWaypoint();
        copiedCommand.copyFrom(unitCommand);
        return copiedCommand;
    }

    /* JADX INFO: renamed from: aq */
    public boolean hasNoCurrentWaypoint() {
        return getCurrentWaypoint() == null;
    }

    /* JADX INFO: renamed from: ar */
    public UnitCommand getCurrentWaypoint() {
        if (this.waypointCount == 0) {
            return null;
        }
        return this.waypoints[0];
    }

    /* JADX INFO: renamed from: as */
    public UnitCommand getNextWaypoint() {
        if (this.waypointCount <= 1) {
            return null;
        }
        return this.waypoints[1];
    }

    /* JADX INFO: renamed from: at */
    public UnitCommand getLastWaypoint() {
        if (this.waypointCount == 0) {
            return null;
        }
        return this.waypoints[this.waypointCount - 1];
    }

    /* JADX INFO: renamed from: au */
    public void removeLastWaypoint() {
        if (this.waypointCount == 0) {
            return;
        }
        if (this.waypointCount == 1) {
            advanceWaypoint();
        } else {
            this.waypointCount--;
        }
    }

    /* JADX INFO: renamed from: k */
    public UnitCommand getWaypointAt(int i) {
        return this.waypoints[i];
    }

    /* JADX INFO: renamed from: av */
    public int getWaypointCount() {
        return this.waypointCount;
    }

    /* JADX INFO: renamed from: aw */
    public boolean isAttackCommandActive() {
        UnitCommand currentWaypoint = getCurrentWaypoint();
        if (currentWaypoint != null && currentWaypoint.commandType == UnitCommandType.attack) {
            return true;
        }
        return false;
    }

    /* JADX INFO: renamed from: a */
    public boolean hasBuildWaypointNear(UnitType unitType, float worldX, float worldY) {
        // 目标点 10 世界单位内已存在同类型建筑命令时视为重复下单。
        for (int index = 0; index < this.waypointCount; index++) {
            UnitCommand waypoint = this.waypoints[index];
            if (waypoint.commandType == UnitCommandType.build && waypoint.buildUnitType == unitType && Utility.abs(waypoint.targetX - worldX) < 10.0f && Utility.abs(waypoint.targetY - worldY) < 10.0f) {
                return true;
            }
        }
        return false;
    }

    /* JADX INFO: renamed from: l */
    public void ensurePathPositionCapacityForIndex(int i) {
        if (i >= 120) {
            throw new RuntimeException("PathNode index:" + i + " too large");
        }
        if (this.pathPositions == at) {
            this.pathPositions = new PositionData[120];
        }
    }

    /* JADX INFO: renamed from: m */
    public void ensureWaypointCapacityForIndex(int i) {
        if (i >= 30) {
            throw new RuntimeException("Waypoint index:" + i + " too large");
        }
        if (this.waypoints == O) {
            this.waypoints = new UnitCommand[30];
        }
    }

    /* JADX INFO: renamed from: n */
    public void removeWaypointAt(int index) {
        if (this.waypointCount <= index) {
            throw new IndexOutOfBoundsException("completeWaypoint: waypointsCount:" + this.waypointCount + ", waypointIndex:" + index);
        }
        // 队首命令删除等同于完成当前命令。
        if (index == 0) {
            advanceWaypoint();
            return;
        }
        if (this.waypoints.length > 0) {
            // 其余命令整体前移，被删除的命令放到尾部槽位以便复用。
            UnitCommand removedCommand = this.waypoints[index];
            for (int moveIndex = index; moveIndex < this.waypointCount - 1; moveIndex++) {
                this.waypoints[moveIndex] = this.waypoints[moveIndex + 1];
            }
            this.waypoints[this.waypointCount - 1] = removedCommand;
        }
        this.waypointCount--;
    }

    /* JADX INFO: renamed from: ax */
    public void advanceWaypointWithTransportedUnits() {
        syncTransportedUnitsWaypointProgress();
        advanceWaypoint();
    }

    /* JADX INFO: renamed from: ay */
    public void advanceWaypoint() {
        // 阶段 1：重置逐命令计时器与瞬时状态。
        this.wayPointTimer = 0.0f;
        this.waypointDwellTimer = 0.0f;
        this.pathRetryTimer = 0.0f;
        this.isSecondaryRecharging = false;
        this.navigationAngle = -999.0f;
        this.isTargetSearchPending = false;
        this.longRangePathing = 0;
        // 阶段 2：没有命令时只需清理路径与移动状态。
        if (this.waypointCount == 0) {
            clearPathData();
            this.transportRecoveryDelay = 0.0f;
            this.transportRecoveryTime = 0.0f;
            this.moveThrottle = 0.0f;
            return;
        }
        // 阶段 3：只剩一条命令时完成并清空队列。
        if (this.waypointCount == 1) {
            onCurrentWaypointRemoved(this.waypoints[0]);
            this.waypointCount = 0;
            clearPathData();
            this.transportRecoveryDelay = 0.0f;
            this.transportRecoveryTime = 0.0f;
            this.moveThrottle = 0.0f;
            onCurrentWaypointChanged((UnitCommand) null);
            return;
        }
        // 阶段 4：多条命令时把队首移到队尾、其余前移（保留对象供入队复用）。
        if (this.waypoints.length > 0) {
            UnitCommand completedCommand = this.waypoints[0];
            onCurrentWaypointRemoved(completedCommand);
            for (int index = 0; index < this.waypointCount - 1; index++) {
                this.waypoints[index] = this.waypoints[index + 1];
            }
            this.waypoints[this.waypointCount - 1] = completedCommand;
        }
        this.waypointCount--;
        if (this.waypointCount > 0) {
            onCurrentWaypointChanged(this.waypoints[0]);
        } else {
            onCurrentWaypointChanged((UnitCommand) null);
        }
        clearPathData();
    }

    /* JADX INFO: renamed from: az */
    public void clearAllWaypoints() {
        int previousWaypointCount = this.waypointCount;
        if (this.waypointCount > 0) {
            onCurrentWaypointRemoved(this.waypoints[0]);
        }
        // 一并清理命令队列、路径、运输挂载与移动计时。
        this.wayPointTimer = 0.0f;
        this.waypointDwellTimer = 0.0f;
        this.isSecondaryRecharging = false;
        this.navigationAngle = -999.0f;
        this.isTargetSearchPending = false;
        this.waypointCount = 0;
        clearPathData();
        detachTransportedUnits();
        setTransportParent((OrderableUnit) null);
        this.transportRecoveryDelay = 0.0f;
        this.transportRecoveryTime = 0.0f;
        this.moveThrottle = 0.0f;
        this.longRangePathing = 0;
        // 只有原本存在命令时才需要通知“当前命令变为空”。
        if (previousWaypointCount > 0) {
            onCurrentWaypointChanged((UnitCommand) null);
        }
    }

    /* JADX INFO: renamed from: aA */
    public void removeNonBuildRepairWaypoints() {
        // 仅保留 build/repair 命令；删除后索引继续前进，与原实现一致。
        for (int index = 0; index < this.waypointCount; index++) {
            UnitCommand waypoint = this.waypoints[index];
            if (waypoint != null && waypoint.commandType != UnitCommandType.build && waypoint.commandType != UnitCommandType.repair) {
                removeWaypointAt(index);
            }
        }
    }

    /* JADX INFO: renamed from: a */
    public void setTransportParent(OrderableUnit orderableUnit) {
        if (this.transportedBy != null) {
            this.transportedBy.transportedUnitCount--;
        }
        this.transportedBy = orderableUnit;
        if (orderableUnit != null) {
            this.transportedBy.transportedUnitCount++;
        }
    }

    /* JADX INFO: renamed from: aB */
    public void clearTransportState() {
        setTransportParent((OrderableUnit) null);
        this.isTransportAttached = false;
        this.inFormation = false;
        this.transportOffsetX = 0.0f;
        this.transportOffsetY = 0.0f;
        this.waypointSyncGroupId = 0;
        this.moveThrottle = 0.0f;
    }

    /* JADX INFO: renamed from: aC */
    public void syncTransportedUnitsWaypointProgress() {
        if (this.transportedUnitCount == 0) {
            return;
        }
        // 阶段 1：取本单位的“下一条命令”，逐个比对被运输单位。
        UnitCommand nextWaypoint = getNextWaypoint();
        BaseUnit[] unitsSnapshot = BaseUnit.bE.a();
        int unitCount = BaseUnit.bE.size();
        for (int index = 0; index < unitCount; index++) {
            BaseUnit unit = unitsSnapshot[index];
            if (unit instanceof OrderableUnit orderableUnit) {
                if (orderableUnit.transportedBy == this) {
                    // 距离过远时不再同步，避免把散开的单位强行推进命令。
                    boolean isNearTransport = Utility.distanceSq(this.posX, this.posY, orderableUnit.posX, orderableUnit.posY) < 108900.0f;
                    boolean hasSameNextWaypoint = false;
                    boolean bothHaveNoNextWaypoint = false;
                    UnitCommand unitNextWaypoint = orderableUnit.getNextWaypoint();
                    if (nextWaypoint != null && unitNextWaypoint != null) {
                        if (nextWaypoint.isSameCommand(unitNextWaypoint)) {
                            hasSameNextWaypoint = true;
                        }
                    } else if (nextWaypoint == null && unitNextWaypoint == null) {
                        bothHaveNoNextWaypoint = true;
                    }
                    // 阶段 2：命令一致且距离近则同步推进；否则解除挂载。
                    if (hasSameNextWaypoint && isNearTransport) {
                        orderableUnit.advanceWaypoint();
                    } else if (!bothHaveNoNextWaypoint) {
                        orderableUnit.setTransportParent((OrderableUnit) null);
                    }
                }
            }
        }
    }

    /* JADX INFO: renamed from: aD */
    public void detachTransportedUnits() {
        UnitCommand currentWaypoint;
        FormationGroup formationGroup;
        OrderableUnit lastDetachedUnit = null;
        if (this.transportedUnitCount == 0) {
            return;
        }
        // 阶段 1：解除所有挂在自身上的单位，并记住最后一个用于清理编队目标。
        BaseUnit[] unitsSnapshot = BaseUnit.bE.a();
        int unitCount = BaseUnit.bE.size();
        for (int index = 0; index < unitCount; index++) {
            BaseUnit unit = unitsSnapshot[index];
            if (unit instanceof OrderableUnit) {
                OrderableUnit orderableUnit = (OrderableUnit) unit;
                if (orderableUnit.transportedBy == this) {
                    orderableUnit.setTransportParent((OrderableUnit) null);
                    lastDetachedUnit = orderableUnit;
                }
            }
        }
        if (this.transportedUnitCount != 0) {
            this.transportedUnitCount = 0;
        }
        // 阶段 2：最后一个被卸下单位的运输编队目标需要复位。
        if (lastDetachedUnit != null && (currentWaypoint = lastDetachedUnit.getCurrentWaypoint()) != null && (formationGroup = currentWaypoint.transportTarget) != null) {
            formationGroup.c();
        }
    }

    /* JADX INFO: renamed from: aE */
    public PositionData getCurrentPathPosition() {
        if (this.activePathCount == 0) {
            return null;
        }
        if (this.pathPositionProvider != null) {
            return this.pathPositionProvider.a(this);
        }
        return this.pathPositions[0];
    }

    /* JADX INFO: renamed from: aF */
    public PositionData getNextPathPosition() {
        if (this.activePathCount < 2) {
            return null;
        }
        if (this.pathPositionProvider != null) {
            return this.pathPositionProvider.b(this);
        }
        return this.pathPositions[1];
    }

    /* JADX INFO: renamed from: a */
    public void setPathPosition(int index, float worldX, float worldY) {
        ensurePathPositionCapacityForIndex(index);
        if (this.pathPositions[index] == null) {
            this.pathPositions[index] = new PositionData();
        }
        this.pathPositions[index].posX = worldX;
        this.pathPositions[index].posY = worldY;
    }


    /* JADX INFO: renamed from: aG */
    public boolean isPathStuck() {
        // 由外部提供者驱动的路径不算卡住；至少要有两个节点才能判断推进失败。
        if (this.pathPositionProvider != null || this.activePathCount < 2) {
            return false;
        }
        // 移动较快的单位用 150 的阈值，慢速单位用 300。
        if (getMoveSpeed() > 0.5d) {
            if (this.pathRetryTimer > 150.0f || this.previousPathRetryTimer > 150.0f) {
                return true;
            }
            return false;
        }
        if (this.pathRetryTimer > 300.0f || this.previousPathRetryTimer > 300.0f) {
            return true;
        }
        return false;
    }

    /* JADX INFO: renamed from: aH */
    public void clearPathData() {
        // 只清路径节点与重试计数，保留路径目标点与冷却。
        this.activePathCount = 0;
        this.isPathIncomplete = false;
        this.totalPathPositions = 0;
        this.repathCooldown = 0.0f;
        this.pathRetryTimer = 0.0f;
        this.previousPathRetryTimer = 0.0f;
        this.pathRetryCount = (byte) 0;
    }


    @Override
    public void rebaseTransferState(float dx, float dy, int timeDelta) {
        super.rebaseTransferState(dx, dy, timeDelta);
        for (int i = 0; i < this.waypointCount; i++) {
            this.waypoints[i].targetX += dx;
            this.waypoints[i].targetY += dy;
        }
        this.pathTargetX += dx;
        this.pathTargetY += dy;
        this.lastPathTargetX += dx;
        this.lastPathTargetY += dy;
        clearPathingState();
        this.pathPositionProvider = null;
        this.lastDamagedBy = null;
        this.nextCollisionQueryTick = 0;
    }

    @Override
    public void rebaseTransferClock(int timeDelta) {
        super.rebaseTransferClock(timeDelta);
        this.lastTransportPathUpdateTick = rebaseTransferStamp(this.lastTransportPathUpdateTick, timeDelta);
        if (this.activeStatusEffects != null) {
            for (Object effect : this.activeStatusEffects) {
                ((com.corrodinggames.rts.game.units.effects.AirUnitEffect) effect).rebaseTransferClock(timeDelta);
            }
        }
    }

    /* JADX INFO: renamed from: aI */
    public void clearPathingState() {
        clearPathData();
        // 归还路径缓冲并丢弃邻近单位缓存。
        this.pathPositions = at;
        this.nearbyCollisionSize = (byte) 0;
        this.nearbyUnits = null;
        this.nearbyUnitDistances = null;
    }

    /* JADX INFO: renamed from: aJ */
    public void advancePathPosition() {
        // 阶段 1：保留上一次的卡住计时，供 aG() 判断。
        this.previousPathRetryTimer = this.pathRetryTimer;
        this.pathRetryTimer = 0.0f;
        // 阶段 2：外部路径提供者自行推进。
        if (this.pathPositionProvider != null) {
            this.pathPositionProvider.c(this);
            return;
        }
        if (this.activePathCount == 0) {
            return;
        }
        if (this.activePathCount == 1) {
            this.activePathCount = 0;
            return;
        }
        // 阶段 3：其余节点前移，已走过的节点放回尾部槽位复用。
        PositionData completedPosition = this.pathPositions[0];
        for (int index = 0; index < this.activePathCount - 1; index++) {
            this.pathPositions[index] = this.pathPositions[index + 1];
        }
        this.pathPositions[this.activePathCount - 1] = completedPosition;
        this.activePathCount--;
    }

    /* JADX INFO: renamed from: aK */
    public boolean isCurrentTileBlocked() {
        GameEngine gameEngine = GameEngine.getInstance();
        boolean blocked = false;
        // 空军不受地形阻挡影响。
        if (isAirborne()) {
            blocked = true;
        }
        gameEngine.tileMap.setCursorTileIndexFromWorldPoint(this.posX, this.posY);
        int tileX = gameEngine.tileMap.cursorTileX;
        int tileY = gameEngine.tileMap.cursorTileY;
        if (gameEngine.pathfindingEngine.isTileBlockedForMovement(getMovementType(), tileX, tileY) && !gameEngine.pathfindingEngine.isTileOccupied(getMovementType(), tileX, tileY)) {
            blocked = true;
        }
        return blocked;
    }

    /* JADX INFO: renamed from: a */
    public void requestPathToTarget(float targetX, float targetY, int pathRadiusTiles, boolean isFormationMember, boolean asyncPath) {
        GameEngine gameEngine = GameEngine.getInstance();
        PathEngine pathEngine = gameEngine.pathfindingEngine;
        TileMap tileMap = gameEngine.tileMap;
        this.isMoving = true;
        boolean skipPathfinding = false;
        boolean startTileBlocked = false;
        // 阶段 1：空军直接走直线；起点所在格不可通行时也退化为直线。
        if (isAirborne()) {
            skipPathfinding = true;
        }
        tileMap.setCursorTileIndexFromWorldPoint(this.posX, this.posY);
        int startTileX = tileMap.cursorTileX;
        int startTileY = tileMap.cursorTileY;
        if (pathEngine.isTileBlockedForMovement(getMovementType(), startTileX, startTileY) && !pathEngine.isTileOccupied(getMovementType(), startTileX, startTileY)) {
            skipPathfinding = true;
            startTileBlocked = true;
        }
        // 阶段 2：目标变化时重置路径重试计数。
        if (targetX != this.lastPathTargetX || this.lastPathTargetY != targetY) {
            this.pathRetryCount = (byte) 0;
        }
        this.lastPathTargetX = targetX;
        this.lastPathTargetY = targetY;
        if (skipPathfinding) {
            // 阶段 3a：直线路径只放一个点；起点被卡住时把前进距离压到 60 并标记路径不完整。
            this.isPathIncomplete = false;
            this.activePathCount = 0;
            this.pathPositionProvider = null;
            float clampedX = tileMap.clampWorldX(targetX);
            float clampedY = tileMap.clampWorldY(targetY);
            if (startTileBlocked) {
                float angle = Utility.getAngleBetweenPoints(this.posX, this.posY, clampedX, clampedY);
                float distance = Utility.distance(this.posX, this.posY, clampedX, clampedY);
                if (distance > 60.0f) {
                    distance = 60.0f;
                    this.isPathIncomplete = true;
                    if (this.repathCooldown > 10.0f) {
                        this.repathCooldown = 10.0f;
                    }
                }
                clampedX = this.posX + (Utility.fastCos(angle) * distance);
                clampedY = this.posY + (Utility.fastSin(angle) * distance);
            }
            setPathPosition(this.activePathCount, clampedX, clampedY);
            this.activePathCount++;
            this.totalPathPositions = this.activePathCount;
            return;
        }
        // 阶段 3b：目标直线可达时按 20 单位步进铺点（上限 119 个节点）。
        int pathFlags = 0;
        if (isFormationMember) {
            pathFlags = 3;
        }
        if (PathfindingUtils.a(getMovementType(), this.posX, this.posY, targetX, targetY, 80, pathFlags, 1)) {
            this.isPathIncomplete = false;
            this.activePathCount = 0;
            this.pathPositionProvider = null;
            float clampedX2 = tileMap.clampWorldX(targetX);
            float clampedY2 = tileMap.clampWorldY(targetY);
            float stepX = this.posX;
            float stepY = this.posY;
            float angle2 = Utility.getAngleBetweenPoints(this.posX, this.posY, clampedX2, clampedY2);
            float distance2 = Utility.distance(this.posX, this.posY, clampedX2, clampedY2);
            float dirX = Utility.fastCos(angle2);
            float dirY = Utility.fastSin(angle2);
            int stepCount = (int) ((distance2 * 0.05f) - 1.0f);
            int skipBudget = 1;
            if (stepCount < 4) {
                skipBudget = 0;
            }
            int stepIndex = 0;
            while (true) {
                if (stepIndex >= stepCount) {
                    break;
                }
                stepX += dirX * 20.0f;
                stepY += dirY * 20.0f;
                if (skipBudget <= 0) {
                    setPathPosition(this.activePathCount, stepX, stepY);
                    this.activePathCount++;
                    if (this.activePathCount >= 119) {
                        this.isPathIncomplete = true;
                        break;
                    }
                } else {
                    // 第一步先跳过一个步长，避免节点落在单位脚下。
                    skipBudget--;
                }
                stepIndex++;
            }
            if (!this.isPathIncomplete) {
                if (this.activePathCount < 119) {
                    setPathPosition(this.activePathCount, clampedX2, clampedY2);
                    this.activePathCount++;
                } else {
                    this.isPathIncomplete = true;
                }
            }
            this.totalPathPositions = this.activePathCount;
            return;
        }
        // 阶段 4：编队共享路径缓存命中时直接复用，省掉一次寻路。
        FormationGroup formationGroup = null;
        UnitCommand currentWaypoint = getCurrentWaypoint();
        if (currentWaypoint != null) {
            formationGroup = currentWaypoint.transportTarget;
        }
        if (formationGroup != null && formationGroup.commandTargets != null) {
            CommandTarget matchedTarget = null;
            for (CommandTarget commandTarget : formationGroup.commandTargets) {
                if (commandTarget.path != null && commandTarget.path.a() != null && Utility.abs(commandTarget.targetX - targetX) <= 10.0f && Utility.abs(commandTarget.targetY - targetY) <= 10.0f && commandTarget.createdTick + SlickToAndroidKeycodes.AndroidCodes.KEYCODE_STB_INPUT >= gameEngine.currentTick && commandTarget.movementType == getMovementType() && Utility.distanceSq(this.posX, this.posY, commandTarget.startX, commandTarget.startY) < 3600.0f) {
                    matchedTarget = commandTarget;
                }
            }
            if (matchedTarget != null) {
                this.aU = matchedTarget.path;
                return;
            }
        }
        // 阶段 5：提交异步路径请求，结果由 applyPendingPathResult 消费。
        if (L && pathRadiusTiles > 2) {
            pathRadiusTiles = 2;
        }
        this.aU = createPathToTarget(targetX, targetY, pathRadiusTiles, isFormationMember, true, asyncPath);
    }

    /* JADX INFO: renamed from: a */
    public Path createPathToTarget(float targetX, float targetY, int pathRadiusTiles, boolean isFormationMember, boolean asyncPath, boolean isLowPriority) {
        GameEngine gameEngine = GameEngine.getInstance();
        PathEngine pathEngine = gameEngine.pathfindingEngine;
        TileMap tileMap = gameEngine.tileMap;
        Path path = pathEngine.createPath(asyncPath);
        tileMap.setCursorTileIndexFromWorldPoint(this.posX, this.posY);
        // 阶段 1：写入起点、转向速度、终点与寻路参数。
        boolean useRotation = false;
        if (canReverse() || this.isRotating) {
            useRotation = true;
        }
        path.a(getMovementType(), (short) tileMap.cursorTileX, (short) tileMap.cursorTileY, Float.valueOf(this.rotationSpeed), useRotation);
        tileMap.setCursorTileIndexFromWorldPoint(targetX, targetY);
        path.a((short) tileMap.cursorTileX, (short) tileMap.cursorTileY, (short) pathRadiusTiles);
        path.p = isFormationMember;
        path.q = bh();
        path.isLowPriority = isLowPriority;
        // 阶段 2：异步路径先查 60 帧内的等价缓存，命中则直接返回。
        boolean previousIsMoving = this.isMoving;
        this.isMoving = true;
        if (asyncPath && path.b()) {
            Iterator it = aV.iterator();
            while (it.hasNext()) {
                Path cachedPath = (Path) it.next();
                if (cachedPath.creationTick + 60 < gameEngine.currentTick) {
                    it.remove();
                } else if (cachedPath.a(path)) {
                    return cachedPath;
                }
            }
        }
        pathEngine.submitPath(path, asyncPath);
        this.isMoving = previousIsMoving;
        if (asyncPath && path.b()) {
            aV.add(path);
        }
        return path;
    }

    /* JADX INFO: renamed from: b */
    void applyPendingPathResult(GameEngine gameEngine) {
        if (this.aU == null) {
            return;
        }
        TileMap tileMap = gameEngine.tileMap;
        LinkedList pendingPathPoints = this.aU.a();
        if (pendingPathPoints != null) {
            // 阶段 1：外部提供者优先；否则把路径点转换成世界坐标节点（上限 120）。
            this.pathPositionProvider = this.aU.a(this);
            this.activePathCount = 0;
            this.isPathIncomplete = false;
            Iterator pointIterator = pendingPathPoints.iterator();
            while (true) {
                if (!pointIterator.hasNext()) {
                    break;
                }
                PathPoint pathPoint = (PathPoint) pointIterator.next();
                tileMap.setCursorTileIndexFromTileIndex((int) pathPoint.tileX, (int) pathPoint.tileY);
                setPathPosition(this.activePathCount, tileMap.cursorTileX + tileMap.halfTileWorldSizeX, tileMap.cursorTileY + tileMap.halfTileWorldSizeY);
                this.activePathCount++;
                if (this.activePathCount >= 120) {
                    this.isPathIncomplete = true;
                    break;
                }
            }
            // 阶段 2：只有一个节点说明几乎原地，累计一次重试。
            if (this.activePathCount == 1) {
                this.pathRetryCount = (byte) (this.pathRetryCount + 1);
            }
            // 阶段 3：末节点落在真实目标格时，用精确目标点覆盖，避免停在格心。
            boolean endsAtExactTarget = false;
            if (pendingPathPoints.size() != 0) {
                tileMap.setCursorTileIndexFromWorldPoint(this.lastPathTargetX, this.lastPathTargetY);
                if (!this.isPathIncomplete && ((PathPoint) pendingPathPoints.getLast()).tileX == tileMap.cursorTileX && ((PathPoint) pendingPathPoints.getLast()).tileY == tileMap.cursorTileY) {
                    endsAtExactTarget = true;
                }
            }
            if (endsAtExactTarget) {
                if (this.activePathCount == 0) {
                    this.activePathCount++;
                }
                setPathPosition(this.activePathCount - 1, this.lastPathTargetX, this.lastPathTargetY);
            }
            // 阶段 4：清空待处理路径并做节点上限保护。
            this.aU = null;
            if (this.activePathCount > 120) {
                GameEngine.logColored("activePathCount>maxPathNodes: activePathCount:" + this.activePathCount);
                this.activePathCount = 120;
            }
            this.totalPathPositions = this.activePathCount;
        }
    }

    /* JADX INFO: renamed from: aL */
    public long getPathChecksum() {
        // 逐节点累加坐标的原始位模式，用于快速比较两条路径是否一致。
        long checksum = 0;
        for (int index = 0; index < this.activePathCount; index++) {
            PositionData pathPosition = this.pathPositions[index];
            if (pathPosition != null) {
                checksum = checksum + ((long) Float.floatToRawIntBits(pathPosition.posX)) + ((long) Float.floatToRawIntBits(pathPosition.posY));
            }
        }
        return checksum;
    }

    /* JADX INFO: renamed from: o */
    PositionData getPathPositionAt(int index) {
        // 外部提供者只暴露当前/下一个节点。
        if (this.pathPositionProvider != null) {
            if (index == 0) {
                return getCurrentPathPosition();
            }
            return getNextPathPosition();
        }
        if (index >= this.activePathCount) {
            return null;
        }
        return this.pathPositions[index];
    }


    @Override // com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.GameObject
    public void d(float f) {
        super.d(f);
    }

    /* JADX INFO: renamed from: aM */
    public float getPathStepScale() {
        return 1.0f;
    }

    /* JADX INFO: renamed from: l */
    public int getSubmergedRenderAlpha(float f) {
        if (f < -0.3f) {
            int i = (int) (((1.0f - ((-f) / 10.0f)) * 130.0f) + 45.0f);
            if (i < 45) {
                i = 45;
            }
            return i;
        }
        return 255;
    }

    /* JADX INFO: renamed from: aN */
    public Paint getRenderPaint() {
        int iA;
        BlendColorFilter blendColorFilter = null;
        if (this.posZ < -0.3f) {
            iA = ArgbColor.a(getSubmergedRenderAlpha(this.posZ), 255, 255, 255);
        } else {
            iA = -1;
        }
        if (this.buildProgress < 1.0f && this.buildProgress < getPathStepScale()) {
            iA = ArgbColor.a((int) (20.0f + ((this.buildProgress / getPathStepScale()) * 220.0f)), 140, 255, 140);
            blendColorFilter = overlayFilterLightGreen;
        }
        if (this.isUnitParalyzed) {
            if (this.isUnitDisabled) {
                iA = ArgbColor.a(200, 20, 255, 20);
                blendColorFilter = overlayFilterGreen;
            }
            if (this.isUnitCapturable) {
                iA = ArgbColor.a(200, 255, 20, 20);
                blendColorFilter = overlayFilterRed;
            }
            if (this.isUnitInvulnerable) {
                iA = ArgbColor.a(50, 70, 70, 245);
                blendColorFilter = overlayFilterBlue;
                if (this.isUnitCapturable) {
                    iA = ArgbColor.a(50, 255, 20, 20);
                    blendColorFilter = overlayFilterRed;
                }
            }
            if (this.isUnitUntargetable) {
                iA = ArgbColor.a(150, 100, 100, 100);
            }
        }
        return getTintPaint(iA, blendColorFilter, isRenderAntiAliasEnabled());
    }

    /* JADX INFO: renamed from: aO */
    public boolean isRenderAntiAliasEnabled() {
        GameEngine gameEngine = GameEngine.getInstance();
        boolean z = gameEngine.settingsEngine.renderAntiAlias;
        if (!isImageSmoothingWhenZoomedIn()) {
            z = false;
            if (gameEngine.zoom < 1.0f) {
                z = true;
            }
        }
        if (this.isUnitStunned) {
            z = UnitTypeEnum.ag;
        }
        return z;
    }

    public float getTurretImageScale(int i) {
        return 1.0f;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.GameObject
    public boolean c(float f) {
        GameEngine gameEngine = GameEngine.getInstance();
        GraphicsEngine graphicsEngine = gameEngine.renderGraphicsEngine;
        Paint renderPaint = getRenderPaint();
        float fCD = getRenderScale();
        if (this.ew) {
            PointF pointFCY = getRenderOffset();
            float f2 = (this.posX + pointFCY.x) - gameEngine.viewpointXSnapped;
            float f3 = ((this.posY + pointFCY.y) - gameEngine.viewpointYSnapped) - this.posZ;
            drawShadow();
            if (fCD != 1.0f) {
                graphicsEngine.k();
                graphicsEngine.a(fCD, fCD, f2, f3);
            }
            graphicsEngine.a(this.baseTexture, f2, f3, getRenderRotation(false) - 90.0f, renderPaint);
            if (fCD != 1.0f) {
                graphicsEngine.l();
                return true;
            }
            return true;
        }
        PointF pointFCY2 = getRenderOffset();
        RectF rectFCF = getUnitBounds();
        float f4 = pointFCY2.x;
        float f5 = pointFCY2.y - this.posZ;
        rectFCF.a += f4;
        rectFCF.b += f5;
        rectFCF.c += f4;
        rectFCF.d += f5;
        Rect rectA_ = a_(false);
        float f6 = (rectFCF.a + rectFCF.c) * 0.5f;
        float f7 = (rectFCF.b + rectFCF.d) * 0.5f;
        graphicsEngine.k();
        drawShadow();
        if (fCD != 1.0f) {
            graphicsEngine.a(fCD, fCD, f6, f7);
        }
        graphicsEngine.a(getRenderRotation(false), f6, f7);
        graphicsEngine.a(this.baseTexture, rectA_, rectFCF, renderPaint);
        graphicsEngine.l();
        return true;
    }

    /* JADX INFO: renamed from: F */
    public boolean canDrawShadow() {
        return this.posZ > 0.0f && this.buildProgress >= 1.0f && !this.isUnitInvulnerable;
    }

    /* JADX INFO: renamed from: aP */
    public PointF getShadowOffset() {
        tempPointF1.a(getShadowOffsetX(), getShadowOffsetY());
        return tempPointF1;
    }

    /* JADX INFO: renamed from: G */
    public float getShadowOffsetX() {
        return 0.0f;
    }

    /* JADX INFO: renamed from: H */
    public float getShadowOffsetY() {
        return 0.0f;
    }

    /* JADX INFO: renamed from: aQ */
    public boolean drawShadow() {
        if (this.shadowTexture != null && canDrawShadow()) {
            GameEngine gameEngine = GameEngine.getInstance();
            if (!gameEngine.shouldDrawSmallUnitShadows && this.radius < 18.0f && this.posZ < 0.5d) {
                return true;
            }
            if (!gameEngine.shouldDrawUnitShadows && this.radius < 28.0f && this.posZ < 5.0f) {
                return true;
            }
            PointF shadowOffset = getShadowOffset();
            float f = (this.posX + shadowOffset.x) - gameEngine.viewpointXSnapped;
            float f2 = (this.posY + shadowOffset.y) - gameEngine.viewpointYSnapped;
            float fCD = getRenderScale();
            GraphicsEngine graphicsEngine = gameEngine.renderGraphicsEngine;
            if (fCD != 1.0f) {
                graphicsEngine.k();
                graphicsEngine.a(fCD, fCD, f, f2);
            }
            if (hasShadowFrames()) {
                Rect rectA_ = a_(true);
                RectF rectF = dB;
                rectF.a(f - this.eu, f2 - this.ev, f + this.eu, f2 + this.ev);
                graphicsEngine.k();
                graphicsEngine.a(getRenderRotation(true), f, f2);
                graphicsEngine.a(this.shadowTexture, rectA_, rectF, getSelectionPaint());
                graphicsEngine.l();
            } else {
                graphicsEngine.a(this.shadowTexture, f, f2, getRenderRotation(true) - 90.0f, getSelectionPaint());
            }
            if (fCD != 1.0f) {
                graphicsEngine.l();
                return true;
            }
            return true;
        }
        return false;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: s_ */
    public boolean isVisibleOnScreen() {
        return RectF.a(GameEngine.getInstance().visibleScreenRect, getVisibilityBounds());
    }

    /* JADX INFO: renamed from: aR */
    public boolean canExecuteMovementCommands() {
        AttachmentSlotDefinition attachmentSlotDefinitionDn = getAttachmentData();
        if (attachmentSlotDefinitionDn != null && !attachmentSlotDefinitionDn.O) {
            return false;
        }
        return isMovable();
    }

    public boolean canAcceptCommands() {
        return canExecuteMovementCommands();
    }

    /* JADX INFO: renamed from: b_ */
    public boolean requiresFacingForActions() {
        return true;
    }

    /* JADX INFO: renamed from: aT */
    public int getDefaultTurretIndex() {
        return -1;
    }

    /* JADX INFO: renamed from: o */
    public float getEngagementRange(BaseUnit baseUnit) {
        if (useVelocityExtendedRange() && baseUnit != null) {
            return getAttackRange() + this.radius + baseUnit.radius;
        }
        return getAttackRange();
    }

    /* JADX INFO: renamed from: p */
    public float getPathingEngagementRange(BaseUnit baseUnit) {
        if (useVelocityExtendedRange() && baseUnit != null) {
            return getBasePathingRange() + this.radius + baseUnit.radius;
        }
        return getBasePathingRange();
    }

    /* JADX INFO: renamed from: aU */
    public float getBasePathingRange() {
        return getAttackRange();
    }

    /* JADX INFO: renamed from: q */
    public int getPathingTargetRadiusTiles(BaseUnit baseUnit) {
        GameEngine gameEngine = GameEngine.getInstance();
        int i = 0;
        float pathingEngagementRange = getPathingEngagementRange(baseUnit);
        if (pathingEngagementRange > 58.0f) {
            i = (int) ((pathingEngagementRange - 41.0f) / (gameEngine.tileMap.tileWorldSizeX * 1.414f));
        }
        return i;
    }

    /* JADX INFO: renamed from: aV */
    public boolean useVelocityExtendedRange() {
        return false;
    }

    public float getDamage(int i) {
        return 0.0f;
    }

    /* JADX INFO: renamed from: aW */
    public void clampMovementLevelRotations() {
        // 炮塔后坐角不得超过该层的最大仰角。
        int techLevel = getTechLevel();
        for (int level = 0; level < techLevel; level++) {
            if (level < this.movementLevels.length) {
                UnitMovementData movement = this.movementLevels[level];
                if (movement.rotation > getAttackDelay(level)) {
                    movement.rotation = getAttackDelay(level);
                }
            }
        }
    }



    public ArrayList<UnitStatistics> collectMovementLevelStatistics() {
        // 汇总各炮塔的（伤害类型, 射程）组合，用于 UI 面板展示。
        ArrayList<UnitStatistics> statistics = new ArrayList();
        if (this.canAttack()) {
            int techLevel = this.getTechLevel();
            for (int level = 0; level < techLevel; level++) {
                float damageType = this.getDamage(level);
                if (damageType != 0.0F) {
                    float range = this.getAttackDelay(level);
                    // 9000 是“无限射程”哨兵值，展示时归零。
                    if (range == 9000.0F) {
                        range = 0.0F;
                    }
                    boolean merged = false;
                    // 同伤害类型且射程兼容（含 0 通配）时合并为一行。
                    for (UnitStatistics existing : statistics) {
                        if (existing.a == damageType && (existing.b == range || range == 0.0F || existing.b == 0.0F)) {
                            existing.count++;
                            if (existing.b == 0.0F) {
                                existing.b = range;
                            }
                            merged = true;
                            break;
                        }
                    }
                    if (!merged) {
                        UnitStatistics entry = new UnitStatistics();
                        entry.a = damageType;
                        entry.b = range;
                        entry.c = this.getTurretWarmup(level);
                        statistics.add(entry);
                    }
                }
            }
        }
        return statistics;
    }


    public boolean canTurretShoot(int i) {
        return true;
    }

    public float getTurretWarmup(int i) {
        return 0.0f;
    }

    public boolean isTurretWarmupNoReset(int i) {
        return false;
    }

    public float getTurretWarmupShootDelayTransfer(int i) {
        return 0.0f;
    }

    public float getTurretWarmupCooldownRate(int i) {
        return 4.0f;
    }

    public boolean isTurretActive(int turretIndex) {
        // 共用炮塔跟随主炮塔的激活状态。
        int linkedTurretIndex = getLinkedTurretIndex(turretIndex);
        if (linkedTurretIndex == -1) {
            return this.movementLevels[turretIndex].isActive;
        }
        return this.movementLevels[linkedTurretIndex].isActive;
    }

    /* JADX INFO: renamed from: v */
    public int getLinkedTurretIndex(int i) {
        return -1;
    }

    public float getTurnAcceleration() {
        return -1.0f;
    }

    public float getTurretTurnSpeedAcceleration(int i) {
        return -1.0f;
    }

    public float getTurretMaxAttackAngle(int i) {
        return 5.0f;
    }

    public float getTurretTurnSpeedDeceleration(int i) {
        return getTurretTurnSpeedAcceleration(i);
    }

    public boolean isFixedFiring() {
        return false;
    }

    public boolean requiresExactFacingOnAllWaypoints() {
        return false;
    }

    /* JADX INFO: renamed from: aZ */
    public float getMoveYAxisScaling() {
        return 1.0f;
    }

    /* JADX INFO: renamed from: ba */
    public float getMoveYAxisScalingInverse() {
        return 1.0f;
    }

    public boolean canReverse() {
        return getReverseSpeedPercentage() > 0.95f;
    }

    public float getReverseSpeedPercentage() {
        return 0.6f;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    public float getMaxEnergy() {
        return 0.0f;
    }

    public UnitBehaviorType getBehaviorType() {
        return UnitBehaviorType.normal;
    }

    public boolean isPassiveTargetingEnabled() {
        return true;
    }

    public boolean joinsGroupFormations() {
        return true;
    }

    public int bh() {
        return 0;
    }

    /* JADX INFO: renamed from: C */
    public float getMoveAccelerationSpeed() {
        return 99.0f;
    }

    public float getMoveDecelerationSpeed() {
        return 99.0f;
    }

    /* JADX INFO: renamed from: bi */
    public boolean isSlidingMovement() {
        return false;
    }

    /* JADX INFO: renamed from: bj */
    public boolean isIgnoreMoveOrders() {
        return false;
    }

    public boolean updateTurretIdleBehavior(int i, float f) {
        return true;
    }

    public boolean shouldSkipMovementLogic() {
        return false;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: bl */
    public int getTechLevel() {
        return 1;
    }

    public boolean isTurretRotateWithBody() {
        return true;
    }

    public float getTurretBarrelY(int i) {
        return 0.0f;
    }

    /* JADX INFO: renamed from: z */
    public float getTurretTargetSearchRange(int i) {
        return 99999.0f;
    }

    public float getTurretMinRangeSquared(int i) {
        return -1.0f;
    }

    public float getTurretIdleDirectionOffset(int i) {
        return 0.0f;
    }

    public float getTurretRestAngle(int i) {
        if (this.isRotating && canReverse()) {
            return this.rotationSpeed + 180.0f;
        }
        return this.rotationSpeed;
    }

    /* JADX INFO: renamed from: bn */
    public Vector3D getMainTurretAimPoint() {
        // 主炮塔（无独立炮塔时为 0 号）的 3D 朝向点。
        int defaultTurretIndex = getDefaultTurretIndex();
        if (defaultTurretIndex == -1) {
            return D(0);
        }
        return D(defaultTurretIndex);
    }


    public Vector3D D(int turretIndex) {
        // 复用共享向量对象，避免每帧分配。
        bf.a(getTurretAimPoint(turretIndex));
        return bf;
    }


    public PointF getTurretAimPoint(int turretIndex) {
        UnitMovementData movement = this.movementLevels[turretIndex];
        float muzzleDistance = getTurretBarrelY(turretIndex);
        // 忽略移动命令的单位（建筑/开火中）用当前车体朝向，否则用炮塔目标角。
        float facingAngle = isFixedFiring() ? this.rotationSpeed : movement.targetX;
        PointF turretOrigin = getTurretMuzzlePosition(turretIndex);
        tempPointF2.a(turretOrigin.x + (Utility.fastCos(facingAngle) * muzzleDistance), turretOrigin.y + (Utility.fastSin(facingAngle) * muzzleDistance));
        return tempPointF2;
    }


    public Vector3D F(int i) {
        bi.a(getTurretMuzzlePosition(i));
        bi.z = 0.0f;
        return bi;
    }

    public PointF getTurretMuzzlePosition(int turretIndex) {
        UnitMovementData movement = this.movementLevels[turretIndex];
        float turretX = this.posX;
        float turretY = this.posY;
        float recoilDistance = getTurretRecoilDistance(turretIndex);
        // 后坐力偏移按 I（后坐时间）/ J（回落时间）做梯形插值。
        if (movement.rotation != 0.0f && recoilDistance != 0.0f) {
            float recoilInTime = getTurretRecoilInTime(turretIndex);
            float recoilOutTime = getTurretRecoilOutTime(turretIndex);
            float recoilOffset = 0.0f;
            float recoilProgress = getAttackDelay(turretIndex) - movement.rotation;
            if (recoilProgress < recoilInTime) {
                recoilOffset = (recoilProgress / recoilInTime) * recoilDistance;
            } else if (recoilProgress < recoilOutTime + recoilInTime) {
                recoilOffset = recoilDistance - (((recoilProgress - recoilInTime) / recoilOutTime) * recoilDistance);
            }
            if (recoilOffset != 0.0f) {
                turretX += Utility.fastCos(movement.targetX) * recoilOffset;
                turretY += Utility.fastSin(movement.targetX) * recoilOffset;
            }
        }
        tempPointF3.a(turretX, turretY);
        return tempPointF3;
    }


    public float getTurretRecoilDistance(int i) {
        return 0.0f;
    }

    public float getTurretRecoilInTime(int i) {
        return 4.0f;
    }

    public float getTurretRecoilOutTime(int i) {
        return 6.0f;
    }

    /* JADX INFO: renamed from: K */
    public PointF getShadowOffsetForLevel(int turretIndex) {
        // 复用共享点对象；偏移来自炮塔的随机抖动缓存。
        PointF shadowOffset = tempPointF4;
        shadowOffset.a(0.0f, 0.0f);
        UnitMovementData movement = this.movementLevels[turretIndex];
        shadowOffset.x += movement.shadowOffsetX;
        shadowOffset.y += movement.shadowOffsetY;
        return shadowOffset;
    }


    public float L(int i) {
        return 0.6f;
    }

    public void refreshTurretShadowJitter(int turretIndex) {
        // -1 表示刷新所有炮塔的阴影抖动。
        if (turretIndex == -1) {
            int techLevel = getTechLevel();
            for (int level = 0; level < techLevel; level++) {
                refreshTurretShadowJitter(level);
            }
            return;
        }
        UnitMovementData movement = this.movementLevels[turretIndex];
        movement.shadowOffsetX = 0.0f;
        movement.shadowOffsetY = 0.0f;
        if (this.attackTarget != null && L(turretIndex) != 0.0f) {
            // 抖动幅度与目标半径成正比，用确定性随机保证回放一致。
            float jitterRadius = this.attackTarget.radius * L(turretIndex);
            movement.shadowOffsetX += Utility.getDeterministicRandomInt((GameObject) this, (int) (-jitterRadius), (int) jitterRadius, 1 + turretIndex);
            movement.shadowOffsetY += Utility.getDeterministicRandomInt((GameObject) this, (int) (-jitterRadius), (int) jitterRadius, 2 + turretIndex);
        }
    }


    public void playDestructionEffect(UnitSize unitSize) {
        playDestructionEffect(unitSize, true);
    }

    public void playDestructionEffect(UnitSize unitSize, boolean z) {
        Effect smokePuff;
        GameEngine gameEngine = GameEngine.getInstance();
        // 阶段 1：按单位尺寸播放对应的爆炸音效与基础特效。
        if (unitSize == UnitSize.verylargeBuilding) {
            gameEngine.soundEngine.playSound(SoundEngine.buildingExplodeSound, 0.8f, this.posX, this.posY);
            gameEngine.effectManager.createExplosion(this.posX, this.posY, this.posZ);
            gameEngine.effectManager.setOverrideEffectQuality(EffectQuality.critical);
            Effect delayedBlast = gameEngine.effectManager.createSmallExplosion(this.posX, this.posY, this.posZ, -1127220);
            if (delayedBlast != null) {
                delayedBlast.scaleFrom = 0.2f;
                delayedBlast.scaleTo = 2.0f;
                delayedBlast.drawLayer = (short) 2;
                delayedBlast.lifeTimer = 45.0f;
                delayedBlast.lifeMax = delayedBlast.lifeTimer;
                delayedBlast.delayedStartTimer = 0.0f;
            }
        } else if (unitSize == UnitSize.large || unitSize == UnitSize.building || unitSize == UnitSize.buildingNoShockwaveOrSmoke) {
            gameEngine.soundEngine.playSound(SoundEngine.buildingExplodeSound, 0.8f, this.posX, this.posY);
            gameEngine.effectManager.createExplosion(this.posX, this.posY, this.posZ);
        } else if (unitSize == UnitSize.verysmall) {
            gameEngine.soundEngine.playSoundAt(SoundEngine.unitExplodeSound, 0.4f, 1.0f + Utility.randomFloatInRange(-0.07f, 0.07f), this.posX, this.posY);
            gameEngine.effectManager.createSmallExplosion(this.posX, this.posY, this.posZ);
        } else if (unitSize == UnitSize.largeUnit) {
            gameEngine.soundEngine.playSoundAt(SoundEngine.unitExplodeSound, 0.8f, 1.0f + Utility.randomFloatInRange(-0.07f, 0.07f), this.posX, this.posY);
            gameEngine.effectManager.createSmallExplosion(this.posX, this.posY, this.posZ);
            gameEngine.effectManager.setOverrideEffectQuality(EffectQuality.critical);
            Effect secondaryBlast = gameEngine.effectManager.createSmallExplosion(this.posX, this.posY, this.posZ, -1127220);
            if (secondaryBlast != null) {
                secondaryBlast.scaleFrom = 0.2f;
                secondaryBlast.scaleTo = 2.0f;
                secondaryBlast.drawLayer = (short) 2;
                secondaryBlast.lifeTimer = 45.0f;
                secondaryBlast.lifeMax = secondaryBlast.lifeTimer;
                secondaryBlast.delayedStartTimer = 0.0f;
            }
        } else {
            gameEngine.soundEngine.playSoundAt(SoundEngine.unitExplodeSound, 0.8f, 1.0f + Utility.randomFloatInRange(-0.07f, 0.07f), this.posX, this.posY);
            gameEngine.effectManager.createSmallExplosion(this.posX, this.posY, this.posZ);
        }
        // 阶段 2：非最小单位补一层淡烟，可选喷血、持续火焰与焦痕。
        if (unitSize != UnitSize.verysmall) {
            if (unitSize != UnitSize.buildingNoShockwaveOrSmoke && (smokePuff = gameEngine.effectManager.createSmallExplosionInternal(this.posX, this.posY, this.posZ, 0)) != null) {
                smokePuff.alpha = 0.9f;
            }
            if (z) {
                if (!isBioUnit()) {
                    spawnBloodParticles();
                }
                if (unitSize != UnitSize.buildingNoShockwaveOrSmoke && !isOverLiquid()) {
                    EffectEmitter.createDefaultFireEmitter(this.posX, this.posY);
                    EffectEmitter.createAlternateFireEmitter(this.posX, this.posY);
                    spawnScorchMark();
                }
            }
        }
    }


    /* JADX INFO: renamed from: bo */
    public void spawnBloodParticles() {
        // 按单位规模决定血液粒子的数量与缩放。
        GameEngine gameEngine = GameEngine.getInstance();
        float scaleFrom = 1.0f;
        float scaleTo = 1.0f;
        int bloodParticleCount = getBloodParticleCount();
        if (bloodParticleCount >= 10) {
            scaleFrom = 1.2f;
            scaleTo = 1.4f;
        }
        if (bloodParticleCount >= 20) {
            scaleFrom = 1.5f;
            scaleTo = 1.7f;
        }
        // 水下（posZ <= -1）不喷血。
        if (this.posZ > -1.0f) {
            for (int index = 0; index < bloodParticleCount; index++) {
                gameEngine.effectManager.createBloodEffectInternal(this.posX, this.posY, this.posZ, scaleFrom, scaleTo);
            }
        }
    }


    /* JADX INFO: renamed from: bp */
    public int getBloodParticleCount() {
        // 实验单位、飞行单位与普通单位的血液粒子数量不同。
        if (isExperimental()) {
            return 8;
        }
        if (isBuildingInstance()) {
            return 7;
        }
        return 4;
    }


    /* JADX INFO: renamed from: bq */
    public void spawnScorchMark() {
        // 液体表面不留焦痕。
        if (!isOverLiquid()) {
            ScorchMark.a(this.posX, this.posY);
        }
    }


    /* JADX INFO: renamed from: s */
    public int getVisionRadiusTiles() {
        // 单位提供的视野半径（格）。
        return 15;
    }


    @Override // com.corrodinggames.rts.game.units.BaseUnit
    public void c(boolean z) {
        // 被装载或挂在父实体上的单位不参与视野计算。
        GameEngine gameEngine = GameEngine.getInstance();
        int visibilityRange;
        if (this.transportContainer == null && this.parentEntity == null && (visibilityRange = getVisionRadiusTiles()) > 0) {
            gameEngine.tileMap.updateFogVisibilityForTeamsAtWorldPoint(this.posX, this.posY, visibilityRange, this.team, z);
        }
    }


    /* JADX INFO: renamed from: br */
    public void clearDebrisAroundFootprint() {
        // 以占地矩形（外扩 10 世界单位）清理范围内的残骸与树木。
        GameEngine gameEngine = GameEngine.getInstance();
        RectF footprint = new RectF();
        footprint.a(getFootprintSize());
        footprint.b *= gameEngine.tileMap.tileWorldSizeY;
        footprint.d *= gameEngine.tileMap.tileWorldSizeY;
        footprint.a *= gameEngine.tileMap.tileWorldSizeX;
        footprint.c *= gameEngine.tileMap.tileWorldSizeX;
        footprint.a(this.posX, this.posY);
        footprint.a(-getTileOffsetX(), -getTileOffsetY());
        footprint.b -= 10.0f;
        footprint.d += 10.0f;
        footprint.a -= 10.0f;
        footprint.c += 10.0f;
        for (BaseUnit unit : BaseUnit.getGlobalUnitList()) {
            if ((unit instanceof BaseUnit) && unit != this && unit.isWithinRect(footprint)) {
                // 已死亡的可命令单位直接移除，树木被铲除。
                if ((unit instanceof OrderableUnit) && unit.isDead) {
                    unit.remove();
                }
                if (unit instanceof Tree) {
                    ((Tree) unit).k();
                }
            }
        }
    }

    /* JADX INFO: renamed from: c */
    public boolean canPlaceAtCurrentPosition(PlayerTeam playerTeam) {
        return getPlacementFailureReason(false, playerTeam) == null;
    }

    /* JADX INFO: renamed from: a */
    public boolean canPlaceAtCurrentPositionWithIgnoreUnits(boolean z, PlayerTeam playerTeam) {
        return getPlacementFailureReason(z, playerTeam) == null;
    }

    /* JADX INFO: renamed from: b */
    public String getPlacementFailureReason(boolean ignoreUnits, PlayerTeam playerTeam) {
        String placementError;
        GameEngine gameEngine = GameEngine.getInstance();
        // 阶段 1：自定义放置规则优先。
        PlacementRules placementRules = getUnitType().getPlacementRules();
        if (placementRules != null && (placementError = placementRules.a(this, this.posX, this.posY)) != null) {
            return placementError;
        }
        // 阶段 2：资源类建筑必须落在资源池上。
        if (getUnitType().isPlaceOnlyOnResPool()) {
            gameEngine.tileMap.setCursorTileIndexFromWorldPoint(this.posX, this.posY);
            MapTile overrideTile = gameEngine.tileMap.getPathingOverrideTileAt(gameEngine.tileMap.cursorTileX, gameEngine.tileMap.cursorTileY);
            if (overrideTile == null || !overrideTile.isResourcePool) {
                return "{2}";
            }
        }
        // 阶段 3：周围存在阻挡单位时不可放置（ignoreUnits 时跳过）。
        if (!ignoreUnits && hasBlockingUnitNearby((BaseUnit) null, playerTeam)) {
            return "{0}";
        }
        // 阶段 4：非资源建筑逐格检查地形与建造限制。
        if (!getUnitType().isPlaceOnlyOnResPool()) {
            Rect footprintTiles = getFootprintSize();
            Point originTile = a(gameEngine.tileMap, tempPoint1);
            int originTileX = originTile.worldX;
            int originTileY = originTile.worldY;
            UnitType unitType = getUnitType();
            UnitMovementType movementType = unitType.getMovementType();
            for (int tileX = originTileX + footprintTiles.a; tileX <= originTileX + footprintTiles.c; tileX++) {
                for (int tileY = originTileY + footprintTiles.b; tileY <= originTileY + footprintTiles.d; tileY++) {
                    String tileError = BaseBuilding.getPlacementError(this, unitType, movementType, tileX, tileY, false, playerTeam);
                    if (tileError != null) {
                        return tileError;
                    }
                }
            }
            return null;
        }
        return null;
    }

    /* JADX INFO: renamed from: N */
    public void drawPlacementOverlay(int placementMode) {
        GameEngine gameEngine = GameEngine.getInstance();
        // 只有非资源建筑绘制占地网格。
        if (!getUnitType().isPlaceOnlyOnResPool()) {
            Rect footprintTiles = getFootprintSize();
            Point originTile = a(gameEngine.tileMap, tempPoint2);
            int originTileX = originTile.worldX;
            int originTileY = originTile.worldY;
            getUnitType();
            int leftTile = originTileX + footprintTiles.a;
            int topTile = originTileY + footprintTiles.b;
            int rightTile = originTileX + footprintTiles.c;
            int bottomTile = originTileY + footprintTiles.d;
            if (placementMode != -2) {
                gameEngine.tileMap.renderBuildPlacementOverlay(this, leftTile, topTile, rightTile, bottomTile, (int) gameEngine.viewpointXSnapped, (int) gameEngine.viewpointYSnapped, gameEngine.renderGraphicsEngine, true, placementMode);
            }
        }
    }

    /* JADX INFO: renamed from: r */
    public boolean isUnitOverlappingRadius(BaseUnit otherUnit) {
        float distanceSq = Utility.distanceSq(this.posX, this.posY, otherUnit.posX, otherUnit.posY);
        // 建筑类单位用固定 9，其他单位用双方半径和（至少 11）。
        float minDistance = 9.0f;
        if (!otherUnit.isBuildingInstance()) {
            minDistance = this.radius + otherUnit.radius;
            if (minDistance < 11.0f) {
                minDistance = 11.0f;
            }
        }
        if (distanceSq < minDistance * minDistance) {
            return true;
        }
        return false;
    }

    /* JADX INFO: renamed from: a */
    public boolean hasBlockingUnitNearby(BaseUnit ignoredUnit, PlayerTeam playerTeam) {
        // 建筑只与建筑冲突，其他单位可与任意存活实体冲突。
        boolean blockOnAnyUnit = false;
        if (!isBuildingInstance()) {
            blockOnAnyUnit = true;
        }
        float searchRadius = this.radius + CustomUnitConfigParser.maxUnitRadius + 10.0f;
        float minX = this.posX - searchRadius;
        float maxX = this.posX + searchRadius;
        float minY = this.posY - searchRadius;
        float maxY = this.posY + searchRadius;
        BaseUnit[] unitsSnapshot = BaseUnit.bE.a();
        int unitCount = BaseUnit.bE.size();
        for (int index = 0; index < unitCount; index++) {
            BaseUnit otherUnit = unitsSnapshot[index];
            float otherX = otherUnit.posX;
            float otherY = otherUnit.posY;
            if (minX <= otherX && otherX <= maxX && minY <= otherY && otherY <= maxY && otherUnit != this && ((blockOnAnyUnit || otherUnit.isBuildingInstance()) && !otherUnit.isDead && isUnitOverlappingRadius(otherUnit) && otherUnit != ignoredUnit && (playerTeam == null || otherUnit.isVisibleToTeam(playerTeam)))) {
                return true;
            }
        }
        return false;
    }

    /* JADX INFO: renamed from: bs */
    public OrderableUnit findNearbySameTypeUnitForPlacement() {
        // 同队、同类型且已重叠的单位（用于放置时合并/替换判断）。
        for (BaseUnit unit : BaseUnit.bE) {
            if (unit != this && (unit instanceof OrderableUnit orderableUnit)) {
                if (!orderableUnit.isDead && orderableUnit.team == this.team && orderableUnit.getUnitType() == getUnitType() && isCollidingWith(orderableUnit)) {
                    return orderableUnit;
                }
            }
        }
        return null;
    }


    @Override
    // com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.SizedObject, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: a */
    public void remove() {
        // 传送门迁移中的单位不执行常规移除。
        if (this.pendingPortalTransfer != null) return;
        if (this.parentEntity != null) {
            detachFromParent();
        }
        clearAllWaypoints();
        clearPathingState();
        super.remove();
    }


    @Override // com.corrodinggames.rts.game.units.BaseUnit
    public void onRemovedFromGame() {
        // 死亡清理：解除运输挂载、清空攻击目标与命令/路径。
        if (this.pendingPortalTransfer != null) return;
        setTransportParent((OrderableUnit) null);
        this.attackTarget = null;
        clearAllWaypoints();
        clearPathingState();
    }


    @Override // com.corrodinggames.rts.game.units.BaseUnit
    public void markDeadAndCleanup() {
        // 移除前先解除父实体挂载。
        if (this.pendingPortalTransfer != null) return;
        if (this.parentEntity != null) {
            detachFromParent();
        }
        super.markDeadAndCleanup();
    }


    @Override // com.corrodinggames.rts.game.units.BaseUnit
    public void runDeathFlow() {
        super.runDeathFlow();
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    public int computeMassHealthHash() {
        // 由移动速度/转向速度/射程/炮塔角/加速度派生的哈希，用于比较单位配置。
        return (((((((((((0 * 31) + super.computeMassHealthHash()) * 31) + ((int) (getMoveSpeed() * 100.0f))) * 31) + ((int) (getMaxTurnSpeed() * 100.0f))) * 31) + ((int) (getAttackRange() * 100.0f))) * 31) + ((int) getAttackDelay(0))) * 31) + ((int) (getMoveAccelerationSpeed() * 100.0f));
    }


    @Override
        // com.corrodinggames.rts.game.units.BaseUnit
        /* JADX INFO: renamed from: m */
    PointF calculateMaxAttackRange(float f) {
        // 用下一帧的移动位移估计最大攻击落点。
        PointF movementDeltaOffset = getMovementDeltaOffset(f);
        dE.a(this.posX + movementDeltaOffset.x, this.posY + movementDeltaOffset.y);
        return dE;
    }

    /* JADX INFO: renamed from: n */
    public PointF getMovementDeltaOffset(float f) {
        float deltaX = 0.0f;
        float deltaY = 0.0f;
        if (isMovable() && this.blockedRecoveryTime == 0.0f) {
            if (isSlidingMovement()) {
                // 滑行单位直接用速度分量。
                deltaX = this.velocityX * f;
                deltaY = this.velocityY * f;
            } else if (this.rotation != 0.0f) {
                // 普通单位按朝向与油门比例换算位移。
                float facingAngle = this.rotationSpeed;
                if (isIgnoreMoveOrders()) {
                    facingAngle = this.targetRotation;
                }
                float moveSpeed = getMoveSpeed() * this.rotation * f;
                deltaX = Utility.fastCos(facingAngle) * moveSpeed;
                deltaY = Utility.fastSin(facingAngle) * moveSpeed;
            }
        }
        bm.a(deltaX, deltaY);
        return bm;
    }


    public boolean a(CommandType commandType) {
        return false;
    }

    public void a(AbstractUnitAction abstractUnitAction, boolean z, float f, float f2) {
    }

    public boolean a(AbstractUnitAction abstractUnitAction, float f, float f2) {
        return true;
    }

    public void a(BaseUnit baseUnit, float f, int i) {
        // 炮塔转向计时归零时喷一次维修焊花（复用共享向量对象）。
        this.turretTurnSpeed = Utility.moveTowardsZero(this.turretTurnSpeed, f);
        if (this.turretTurnSpeed == 0.0f) {
            this.turretTurnSpeed = 5.0f;
            if (isVisibleOnScreen()) {
                Vector3D muzzlePoint = getMainTurretAimPoint();
                Effect spark = GameEngine.getInstance().effectManager.createEffectInternal(muzzlePoint.x, muzzlePoint.y, this.posZ + muzzlePoint.z, EffectType.custom, false, EffectQuality.low);
                if (spark != null) {
                    // 落点在目标周围 16×16 内随机抖动。
                    float sparkAngle = Utility.getAngleBetweenPoints(muzzlePoint.x, muzzlePoint.y, (float) (((double) baseUnit.posX) + (-8.0d) + (Math.random() * 16.0d)), (float) (((double) baseUnit.posY) + (-8.0d) + (Math.random() * 16.0d)));
                    spark.velocityX = Utility.fastCos(sparkAngle) * Utility.randomFloatInRange(2.0f, 4.0f);
                    spark.velocityY = Utility.fastSin(sparkAngle) * Utility.randomFloatInRange(2.0f, 4.0f);
                    spark.frameIndex = 6;
                    spark.lifeTimer = 20.0f;
                    spark.lifeMax = spark.lifeTimer;
                    spark.fadeIn = true;
                    spark.alpha = 0.8f;
                    spark.scaleFrom = 0.2f;
                    spark.scaleTo = 1.0f;
                }
            }
        }
    }


    public void b(BaseUnit baseUnit, float f, int i) {
        // 回收火花从目标位置喷向炮口方向（帧索引 5）。
        this.turretTurnSpeed = Utility.moveTowardsZero(this.turretTurnSpeed, f);
        if (this.turretTurnSpeed == 0.0f) {
            this.turretTurnSpeed = 5.0f;
            if (isVisibleOnScreen()) {
                PointF muzzlePoint = getTurretAimPoint(0);
                Effect spark = GameEngine.getInstance().effectManager.createEffectInternal(baseUnit.posX, baseUnit.posY, baseUnit.posZ, EffectType.custom, false, EffectQuality.low);
                if (spark != null) {
                    float sparkAngle = Utility.getAngleBetweenPoints(baseUnit.posX, baseUnit.posY - baseUnit.posZ, (float) (((double) muzzlePoint.x) + (-8.0d) + (Math.random() * 16.0d)), (float) (((double) muzzlePoint.y) + (-8.0d) + (Math.random() * 16.0d)));
                    spark.velocityX = Utility.fastCos(sparkAngle) * Utility.randomFloatInRange(2.0f, 4.0f);
                    spark.velocityY = Utility.fastSin(sparkAngle) * Utility.randomFloatInRange(2.0f, 4.0f);
                    spark.frameIndex = 5;
                    spark.lifeTimer = 20.0f;
                    spark.lifeMax = spark.lifeTimer;
                    spark.fadeIn = true;
                    spark.alpha = 0.8f;
                    spark.scaleFrom = 0.2f;
                    spark.scaleTo = 1.0f;
                }
            }
        }
    }


    public TriggerDebugAction buildUnitForCommand(UnitCommand unitCommand, UnitType unitType, int buildQueueSize, float targetX, float targetY) {
        GameEngine gameEngine = GameEngine.getInstance();
        // 阶段 1：校验建造动作存在、已解锁且当前可用（强制移动跳过可用性检查）。
        AbstractUnitAction buildAction = findActionForUnitTypeWithQueueSize(unitType, buildQueueSize, false);
        if (buildAction == null) {
            GameEngine.logColored("Unit '" + getUnitType().getUnitTypeDescriptionShort() + "' can not build:" + unitType.getUnitTypeDescriptionShort());
            return bn.a();
        }
        if (!unitCommand.isForceMove) {
            if (buildAction.isNotAvailable(this)) {
                GameEngine.logColored("Builder '" + getUnitType().getUnitTypeDescriptionShort() + "' tried to build a locked building:" + buildAction.getActionIdString());
                return bn.a();
            }
            if (!buildAction.isAvailableWithoutQueue(this) && !buildAction.isActivated(this)) {
                GameEngine.logColored("Builder '" + getUnitType().getUnitTypeDescriptionShort() + "' tried to build a unavailable building:" + buildAction.getActionIdString() + " (add isLocked:false to fix)");
                return bn.a();
            }
        }
        // 阶段 2：单位数量上限检查（右键动作与建筑类型不受限）。
        if (!unitType.isIgnoredInUnitCap() && !buildAction.isRightClickAction() && this.team.getNonBuildingUnitCountIncludingQueued() >= this.team.getUnitCap()) {
            if (this.team == gameEngine.playerTeam) {
                gameEngine.gameUI.showMediumPriorityMessage(gameEngine.gameUI.interfaceRenderer.unitCapReachedText);
            }
            return bn.a();
        }
        // 阶段 3：必须有可用的炮塔/锚点位置，否则无法生成建筑。
        if (BaseUnit.findTurretPosition(unitType) == null) {
            String buildTypeName = "{build is null}";
            if (unitCommand.buildUnitType != null) {
                buildTypeName = unitCommand.buildUnitType.getUnitTypeDescriptionShort();
            }
            GameEngine.log("Build unit type missing: " + buildTypeName);
            return bn.a();
        }
        // 阶段 4：按动作价格创建建筑实例，并初始化建造进度。
        BaseUnit building = BaseBuilding.createUnitInstance(unitType);
        if (!UnitPrice.arePricesEqual(unitType.getUnitPrice(), buildAction.getPrice()) || !UnitPrice.arePricesEqual(unitType.getStreamingCost(), buildAction.getAdditionalCost())) {
            building.price = buildAction.getPrice();
            building.additionalCost = buildAction.getAdditionalCost();
        }
        if (buildAction instanceof FilteredUnitAction) {
            building.price = null;
            building.additionalCost = null;
        }
        building.buildProgress = 0.0f;
        building.paidBuildProgress = 0.0f;
        // 阶段 5：把世界坐标对齐到格心并落位。
        gameEngine.tileMap.updateCursorTileIndexFromWorldPoint((targetX - building.getTileOffsetX()) + 1.0f, (targetY - building.getTileOffsetY()) + 1.0f);
        building.posX = gameEngine.tileMap.cursorTileX + building.getTileOffsetX();
        building.posY = gameEngine.tileMap.cursorTileY + building.getTileOffsetY();
        building.applyUnitTeam(this.team);
        building.setCommandTargetUnit(this);
        if (buildQueueSize != 1 && (building instanceof OrderableUnit)) {
            ((OrderableUnit) building).applyUpgradeLevel(buildQueueSize);
        }
        building.onUnitSpawned();
        // 阶段 6：落位后立即检查重叠；重叠则撤销并返回就近同类单位。
        if (building instanceof OrderableUnit) {
            OrderableUnit placedUnit = (OrderableUnit) building;
            boolean placementBlocked = false;
            OrderableUnit ignoredUnit = null;
            // 炮塔单位或已阵亡的非建筑单位允许与自身重叠。
            if (isTurretUnit()) {
                ignoredUnit = this;
            } else if (!this.isAlive && !isBuildingInstance()) {
                ignoredUnit = this;
            }
            if (placedUnit.hasBlockingUnitNearby(ignoredUnit, (PlayerTeam) null)) {
                placementBlocked = true;
            }
            if (!placementBlocked && !placedUnit.canPlaceAtCurrentPositionWithIgnoreUnits(true, (PlayerTeam) null)) {
                placementBlocked = true;
            }
            if (placementBlocked) {
                building.remove();
                TriggerDebugAction blockedResult = bn.a();
                OrderableUnit nearbySameType = placedUnit.findNearbySameTypeUnitForPlacement();
                blockedResult.targetUnit = nearbySameType;
                blockedResult.action = buildAction;
                return blockedResult;
            }
        }
        // 阶段 7：扣费；余额不足则撤销建造并闪烁建造预览。
        UnitPrice chargePrice = buildAction.getPrice();
        if (unitCommand.isForceMove) {
            chargePrice = UnitPrice.a;
        }
        if (!chargePrice.tryPay(this)) {
            building.remove();
            TriggerDebugAction insufficientFundsResult = bn.a();
            this.lastAttackTick = gameEngine.gameTimeMillis;
            if (this.wayPointTimer < 1000.0f) {
                insufficientFundsResult.isActive = true;
                BuildPreview closestPreview = BuildPreview.findClosestPreview(this.team, building.posX, building.posY);
                if (closestPreview != null) {
                    closestPreview.showFoundation = true;
                }
            }
            return insufficientFundsResult;
        }
        // 阶段 8：成功——回调、清理占地残骸、注册寻路与队伍统计。
        onUnitConstructed(building);
        if (building instanceof OrderableUnit) {
            OrderableUnit placedUnit = (OrderableUnit) building;
            placedUnit.clearDebrisAroundFootprint();
            if (building.isBuildingInstance()) {
                gameEngine.pathfindingEngine.updateDynamicCosts(placedUnit);
            }
        }
        PlayerTeam.hideUnit(building);
        TriggerDebugAction successResult = bn.a();
        successResult.sourceUnit = building;
        successResult.action = buildAction;
        return successResult;
    }


    public boolean a(OrderableUnit orderableUnit, AttachmentSlotDefinition attachmentSlotDefinition) {
        return false;
    }

    public boolean b(OrderableUnit orderableUnit) {
        return false;
    }

    /* JADX INFO: renamed from: bx */
    public void detachFromParent() {
        // 解除与父实体的挂载；父实体拒绝解除时强制清空。
        if (this.parentEntity == null) {
            return;
        }
        if (!this.parentEntity.b(this)) {
            GameEngine.logColored("Deattach failed, forcing deattach. Child:" + getUnitDebugName() + " Parent:" + this.parentEntity.getUnitDebugName());
            this.parentEntity = null;
            this.attachmentData = null;
        }
    }


    public AttachmentSlotDefinition a(short s) {
        return null;
    }

    public static BaseUnit findNearestUnitInRadius(OrderableUnit searchingUnit, float searchX, float searchY, float searchRadius, AnimationSet animationSet) {
        // 在 searchRadius 内搜索最近的同类资源/单位（复用共享回调对象 bo）。
        if (searchRadius <= 0.0f) {
            return null;
        }
        bo.checkLineOfSight = true;
        bo.includeNonGroundUnits = false;
        bo.nearestUnit = null;
        bo.closestDistanceSq = searchRadius * searchRadius;
        bo.animationSetFilter = animationSet;
        bo.searchPosX = searchX;
        bo.searchPosY = searchY;
        GameEngine.getInstance().unitSpatialIndex.a(searchX, searchY, searchRadius, searchingUnit, 0.0f, bo);
        return bo.nearestUnit;
    }


    public UnitPrice by() {
        return UnitPrice.a;
    }

    /* JADX INFO: renamed from: bz */
    public FastArrayList getTransportedUnitList() {
        return bq;
    }

    /* JADX INFO: renamed from: bA */
    public boolean isTransportUnloadingActive() {
        return false;
    }

    /* JADX INFO: renamed from: bB */
    public int getTransportedUnitCount() {
        return 0;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: bC */
    public void updateUnitMovement() {
        // 阶段 1：合并维修/回收与排队动作的价格增量，作为单位的资源变化提示。
        UnitPrice repairOrReclaimPriceDelta = getRepairOrReclaimPriceDelta();
        UnitPrice queuedActionPriceDelta = getQueuedActionPriceDelta();
        UnitPrice combinedPriceDelta;
        if (repairOrReclaimPriceDelta == null) {
            combinedPriceDelta = queuedActionPriceDelta;
        } else if (queuedActionPriceDelta == null) {
            combinedPriceDelta = repairOrReclaimPriceDelta;
        } else {
            combinedPriceDelta = UnitPrice.add(repairOrReclaimPriceDelta, queuedActionPriceDelta);
        }
        if (this.unitCustomData == null && combinedPriceDelta == null) {
            return;
        }
        // 阶段 2：价格无变化时跳过队伍资源统计刷新。
        if (this.unitCustomData != null && combinedPriceDelta != null && this.unitCustomData.isStructurallyEqual(combinedPriceDelta)) {
            return;
        }
        PlayerTeam.showUnit((BaseUnit) this);
        this.unitCustomData = combinedPriceDelta;
        PlayerTeam.hideUnit(this);
    }

    /* JADX INFO: renamed from: bD */
    public UnitPrice getQueuedActionPriceDelta() {
        return null;
    }

    /* JADX INFO: renamed from: bE */
    public UnitPrice getRepairOrReclaimPriceDelta() {
        BaseUnit repairTarget = getCurrentRepairOrReclaimTarget();
        UnitCommand currentWaypoint;
        if (repairTarget != null && (currentWaypoint = getCurrentWaypoint()) != null) {
            // 维修未完工建筑：按每秒修复进度折价（负值表示消耗）。
            if (currentWaypoint.commandType == UnitCommandType.repair && repairTarget.buildProgress < 1.0f) {
                UnitPrice repairPrice = getRepairOrReclaimPrice(repairTarget);
                float repairRatePerSecond = getRepairProgressRate(repairTarget) * 60.0f;
                if (repairPrice != null) {
                    return UnitPrice.scale(repairPrice, -repairRatePerSecond);
                }
            }
            if (currentWaypoint.commandType != UnitCommandType.reclaim) {
                return null;
            }
            // 回收未完工建筑：按拆除进度计价。
            if (repairTarget.buildProgress < 1.0f) {
                UnitPrice reclaimPrice = getRepairOrReclaimPrice(repairTarget);
                float reclaimRatePerSecond = getReclaimRate(repairTarget) * 60.0f;
                if (reclaimPrice != null) {
                    return UnitPrice.scale(reclaimPrice, reclaimRatePerSecond);
                }
                return null;
            }
            // 已建成目标：按每秒伤害占最大生命的比例返还。
            if (isResourceNode(repairTarget)) {
                float reclaimDamagePerSecond = calculateUnitSpeed(repairTarget);
                UnitPrice rewardPrice = repairTarget.getBuildPrice();
                UnitPrice reclaimPriceOverride = repairTarget.getReclaimPrice();
                if (reclaimPriceOverride != null) {
                    rewardPrice = reclaimPriceOverride;
                }
                return UnitPrice.scale(rewardPrice, (reclaimDamagePerSecond * 60.0f) / repairTarget.maxHealth);
            }
            return null;
        }
        return null;
    }

}
