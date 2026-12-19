package com.corrodinggames.rts.game.units.buildings.turrets;

import com.corrodinggames.rts.R;
import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.UnitSize;
import com.corrodinggames.rts.game.units.UnitTypeEnum;
import com.corrodinggames.rts.game.units.actions.AbstractUnitAction;
import com.corrodinggames.rts.game.units.actions.ActionDisplayType;
import com.corrodinggames.rts.game.units.actions.ActionId;
import com.corrodinggames.rts.game.units.actions.PopupQueueAction;
import com.corrodinggames.rts.game.units.buildings.FactoryWithQueue;
import com.corrodinggames.rts.game.units.buildings.Projectile;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import com.corrodinggames.rts.gameFramework.local.Locale;
import com.corrodinggames.rts.gameFramework.network.GameInputStream;
import com.corrodinggames.rts.gameFramework.network.GameOutputStream;
import com.corrodinggames.rts.gameFramework.network.NetworkEngine;
import com.corrodinggames.rts.gameFramework.utility.GameViewUtils;
import com.corrodinggames.rts.gameFramework.utility.SlickToAndroidKeycodes;
import io.github.rwx.geometry.PointF;
import io.github.rwx.geometry.Rect;

import java.io.IOException;
import java.util.ArrayList;

/**
 * 炮塔工厂：可变形的防御建筑。
 * <p>
 * 一个 {@code TurretFactory} 由两部分组成：
 * <ul>
 *   <li><b>底座</b> —— 固定，决定血量、占格与队伍色；</li>
 *   <li><b>炮塔实现</b>（{@link TurretImplementation}）—— 可替换，决定攻击方式
 *       （机枪/机炮/火炮/喷火/防空），升级动作会整体换掉它并保留通用状态。</li>
 * </ul>
 * 升级通过 {@link PopupQueueAction} 走生产队列：确认后调用
 * {@link #setTurretTypeInternal(String)} 切换实现，再刷新界面（{@code W()}）。
 * 未交战时会做左右缓慢扫视的待机动画（{@link #updateTurretRotation(float)}）。
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.d.a.b */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/d/a/b.class */
public class TurretFactory extends FactoryWithQueue {

    // ------------------------------------------------------------------
    // 一、炮塔类型与升级状态
    // ------------------------------------------------------------------

    /** 是否已升级（协议字段，与具体炮塔类型分开记录）。 */
    /* JADX INFO: renamed from: j */
    boolean isUpgraded;

    /** 旧版协议中的炮塔类型标记（1 = 已升级）。 */
    /* JADX INFO: renamed from: k */
    int turretType;

    /** 当前炮塔实现（决定火力、射程、贴图与音效）。 */
    /* JADX INFO: renamed from: l */
    TurretImplementation turretImplementation;

    // ------------------------------------------------------------------
    // 二、待机扫视动画
    // ------------------------------------------------------------------

    /** true 表示刚从交战状态切回待机，需要重新取一个扫视基准角。 */
    /* JADX INFO: renamed from: H */
    boolean isAnimating;

    /** 扫视基准角（度）。 */
    /* JADX INFO: renamed from: I */
    float animationTargetAngle;

    /** 扫视计时器：前 120 帧左右摆动，450 帧后换向。 */
    /* JADX INFO: renamed from: J */
    float animationTimer;

    /** 扫视方向（左右交替）。 */
    /* JADX INFO: renamed from: K */
    boolean animationDirection;

    /** 炮塔绘制用的临时矩形。 */
    /* JADX INFO: renamed from: dK */
    Rect drawRect;

    // ------------------------------------------------------------------
    // 三、共享纹理
    // ------------------------------------------------------------------

    /** 底座纹理（按队伍着色）。 */
    /* JADX INFO: renamed from: g */
    static Texture sharedBaseTexture = null;

    /** 各级/各型炮塔顶部纹理。 */
    /* JADX INFO: renamed from: a */
    static Texture turretTopL1Texture = null;
    /* JADX INFO: renamed from: b */
    static Texture turretTopL2Texture = null;
    /* JADX INFO: renamed from: c */
    static Texture turretTopL3Texture = null;
    /* JADX INFO: renamed from: d */
    static Texture turretTopArtilleryTexture = null;
    /* JADX INFO: renamed from: e */
    static Texture turretTopFlameTexture = null;

    /** 底座纹理的各队伍配色版本。 */
    /* JADX INFO: renamed from: h */
    static Texture[] teamTextures = new Texture[10];

    /** 废墟纹理。 */
    /* JADX INFO: renamed from: i */
    static Texture deadTexture = null;

    /** 小地图/建造菜单图标及其队伍配色版本。 */
    /* JADX INFO: renamed from: F */
    static Texture iconTexture = null;
    /* JADX INFO: renamed from: G */
    static Texture[] teamIconTextures = new Texture[10];

    // ------------------------------------------------------------------
    // 四、炮塔类型标识（存档、自定义配置与升级动作共用）
    // ------------------------------------------------------------------

    /* JADX INFO: renamed from: t */
    static String GUN_TURRET_TYPE = "gun";
    /* JADX INFO: renamed from: u */
    static String GUN_TURRET_T2_TYPE = "gunT2";
    /* JADX INFO: renamed from: v */
    static String GUN_TURRET_T3_TYPE = "gunT3";
    /* JADX INFO: renamed from: w */
    static String ARTILLERY_TURRET_TYPE = "artillery";
    /* JADX INFO: renamed from: x */
    static String FLAMETHROWER_TURRET_TYPE = "flamethrower";
    /* JADX INFO: renamed from: C */
    static String AA_TURRET_T1_TYPE = "aa_t1";
    /* JADX INFO: renamed from: D */
    static String AA_TURRET_T2_TYPE = "aa_t2";
    /* JADX INFO: renamed from: E */
    static String AA_FLAK_TURRET_TYPE = "aa_flak";

    // ------------------------------------------------------------------
    // 五、升级动作
    // ------------------------------------------------------------------

    /** 机枪塔 T1 → T2：提升血量、伤害与射程。 */
    /* JADX INFO: renamed from: dL */
    public static AbstractUnitAction upgradeToT2Action = new UpgradeToGunT2Action();

    /** 机枪塔 T2 → T3：大幅提升火力与血量，并获得自修。 */
    /* JADX INFO: renamed from: dM */
    public static AbstractUnitAction upgradeToT3Action = new UpgradeToGunT3Action();

    /** 机枪塔 → 火炮：射程大幅提升。 */
    /* JADX INFO: renamed from: dN */
    public static AbstractUnitAction upgradeToArtilleryAction = new UpgradeToArtilleryAction();

    /** 机枪塔 → 喷火：短程范围伤害，并获得自修。 */
    /* JADX INFO: renamed from: dO */
    public static AbstractUnitAction upgradeToFlamethrowerAction = new UpgradeToFlamethrowerAction();

    /** 建筑可用的全部升级动作（原始顺序即界面顺序）。 */
    /* JADX INFO: renamed from: dP */
    static ArrayList upgradeActions = new ArrayList();

    static {
        upgradeActions.add(upgradeToT2Action);
        upgradeActions.add(upgradeToT3Action);
        upgradeActions.add(upgradeToArtilleryAction);
        upgradeActions.add(upgradeToFlamethrowerAction);
    }

    /** 升级到机枪塔 T2（要求当前为 T1 且队列空闲）。 */
    static class UpgradeToGunT2Action extends PopupQueueAction {
        UpgradeToGunT2Action() {
            super(101);
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: g */
        public boolean isHighPriority() {
            return false;
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: a */
        public String getDescription() {
            return "-Increases HP, attack damage, and range";
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: b */
        public String getDisplayName() {
            return Locale.get("gui.actions.upgradeToGunT2", new Object[0]);
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: c */
        public int getCostAmount() {
            return 1000;
        }

        @Override // com.corrodinggames.rts.game.units.actions.PopupQueueAction
        public float getProgressPerTick() {
            return 0.001f;
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: a */
        public boolean canAfford(BaseUnit unit, boolean ignoreQueue) {
            TurretFactory turret = (TurretFactory) unit;
            if (turret.getTurretTechLevel() != 1 || turret.a(AbstractUnitAction.NONE_ACTION_ID, ignoreQueue) > 0) {
                return false;
            }
            return super.canAfford(unit, ignoreQueue);
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        public boolean isAvailableWithoutQueue(BaseUnit unit) {
            return ((TurretFactory) unit).getTurretTechLevel() == 1;
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: L, reason: merged with bridge method [inline-methods] */
        public UnitTypeEnum getUnitType() {
            return null;
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: f */
        public ActionDisplayType getActionDisplayType() {
            return ActionDisplayType.upgrade;
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: f */
        public void onConfirmed(BaseUnit unit) {
            TurretFactory turret = (TurretFactory) unit;
            turret.setTurretTypeInternal(GUN_TURRET_T2_TYPE);
            turret.logUnitUpgraded();
        }
    }

    /** 升级到机枪塔 T3（要求当前为 T2）。 */
    static class UpgradeToGunT3Action extends PopupQueueAction {
        UpgradeToGunT3Action() {
            super(104);
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: g */
        public boolean isHighPriority() {
            return false;
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: a */
        public String getDescription() {
            return "-Extra attack damage, and range.\n-Large amount of HP\n-Self repair";
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: b */
        public String getDisplayName() {
            return Locale.get("gui.actions.upgradeToGunT3", new Object[0]);
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: c */
        public int getCostAmount() {
            return 11000;
        }

        @Override // com.corrodinggames.rts.game.units.actions.PopupQueueAction
        public float getProgressPerTick() {
            return 3.0E-4f;
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: a */
        public boolean canAfford(BaseUnit unit, boolean ignoreQueue) {
            if (((TurretFactory) unit).a(AbstractUnitAction.NONE_ACTION_ID, ignoreQueue) > 0) {
                return false;
            }
            return super.canAfford(unit, ignoreQueue);
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        public boolean isAvailableWithoutQueue(BaseUnit unit) {
            return ((TurretFactory) unit).turretImplementation instanceof GunTurretT2;
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: L, reason: merged with bridge method [inline-methods] */
        public UnitTypeEnum getUnitType() {
            return null;
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: f */
        public ActionDisplayType getActionDisplayType() {
            return ActionDisplayType.upgrade;
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: f */
        public void onConfirmed(BaseUnit unit) {
            TurretFactory turret = (TurretFactory) unit;
            turret.setTurretTypeInternal(GUN_TURRET_T3_TYPE);
            turret.logUnitUpgraded();
        }
    }

    /** 改造为火炮（要求当前为 T1）。 */
    static class UpgradeToArtilleryAction extends PopupQueueAction {
        UpgradeToArtilleryAction() {
            super(102);
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: g */
        public boolean isHighPriority() {
            return false;
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: a */
        public String getDescription() {
            return "-Large increase in range";
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: b */
        public String getDisplayName() {
            return Locale.get("gui.actions.upgradeToArtillery", new Object[0]);
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: c */
        public int getCostAmount() {
            return 1600;
        }

        @Override // com.corrodinggames.rts.game.units.actions.PopupQueueAction
        public float getProgressPerTick() {
            return 4.0E-4f;
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: a */
        public boolean canAfford(BaseUnit unit, boolean ignoreQueue) {
            TurretFactory turret = (TurretFactory) unit;
            if (turret.getTurretTechLevel() != 1 || turret.a(AbstractUnitAction.NONE_ACTION_ID, ignoreQueue) > 0) {
                return false;
            }
            return super.canAfford(unit, ignoreQueue);
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        public boolean isAvailableWithoutQueue(BaseUnit unit) {
            return ((TurretFactory) unit).getTurretTechLevel() == 1;
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: L, reason: merged with bridge method [inline-methods] */
        public UnitTypeEnum getUnitType() {
            return null;
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: f */
        public ActionDisplayType getActionDisplayType() {
            return ActionDisplayType.upgrade;
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: f */
        public void onConfirmed(BaseUnit unit) {
            TurretFactory turret = (TurretFactory) unit;
            turret.setTurretTypeInternal(ARTILLERY_TURRET_TYPE);
            turret.logUnitUpgraded();
        }
    }

    /** 改造为喷火塔（要求当前为 T1）。 */
    static class UpgradeToFlamethrowerAction extends PopupQueueAction {
        UpgradeToFlamethrowerAction() {
            super(103);
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: g */
        public boolean isHighPriority() {
            return false;
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: a */
        public String getDescription() {
            return "-Short range area affect\n-Adds self-repair";
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: b */
        public String getDisplayName() {
            return Locale.get("gui.actions.upgradeToFlamethrower", new Object[0]);
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: c */
        public int getCostAmount() {
            return 700;
        }

        @Override // com.corrodinggames.rts.game.units.actions.PopupQueueAction
        public float getProgressPerTick() {
            return 0.002f;
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: a */
        public boolean canAfford(BaseUnit unit, boolean ignoreQueue) {
            TurretFactory turret = (TurretFactory) unit;
            if (turret.getTurretTechLevel() != 1 || turret.a(AbstractUnitAction.NONE_ACTION_ID, ignoreQueue) > 0) {
                return false;
            }
            return super.canAfford(unit, ignoreQueue);
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        public boolean isAvailableWithoutQueue(BaseUnit unit) {
            return ((TurretFactory) unit).getTurretTechLevel() == 1;
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: L, reason: merged with bridge method [inline-methods] */
        public UnitTypeEnum getUnitType() {
            return null;
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: f */
        public ActionDisplayType getActionDisplayType() {
            return ActionDisplayType.upgrade;
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: f */
        public void onConfirmed(BaseUnit unit) {
            TurretFactory turret = (TurretFactory) unit;
            turret.setTurretTypeInternal(FLAMETHROWER_TURRET_TYPE);
            turret.logUnitUpgraded();
        }
    }

    // ------------------------------------------------------------------
    // 六、类型切换
    // ------------------------------------------------------------------

    /** 当前炮塔的技术等级（1..3）。 */
    public int getTurretTechLevel() {
        return this.turretImplementation.getTechLevel();
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    public float getTurretRecoilDistance(int index) {
        return this.turretImplementation.getTurretOffset(index);
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    public void applyTypeName(String typeName) {
        setTurretTypeInternal(typeName);
    }

    /**
     * 切换到指定炮塔类型；类型相同则不做任何事。
     * <p>
     * 切换后会从旧实现复制通用状态（如弹药/冷却），避免升级时丢失进度。
     */
    /* JADX INFO: renamed from: b */
    public void setTurretTypeInternal(String typeName) {
        if (this.turretImplementation.isSameType(typeName)) {
            return;
        }
        TurretImplementation previousImplementation = this.turretImplementation;
        this.turretImplementation = createTurretImplementation(typeName);
        this.turretImplementation.copyFrom(previousImplementation);
    }

    /** 按类型标识构造炮塔实现；未知类型返回 null。 */
    /* JADX INFO: renamed from: c */
    public TurretImplementation createTurretImplementation(String typeName) {
        if (typeName.equals(GUN_TURRET_TYPE)) {
            return new GunTurret(this);
        }
        if (typeName.equals(GUN_TURRET_T2_TYPE)) {
            return new GunTurretT2(this);
        }
        if (typeName.equals(GUN_TURRET_T3_TYPE)) {
            return new GunTurretT3(this);
        }
        if (typeName.equals(ARTILLERY_TURRET_TYPE)) {
            return new ArtilleryTurret(this);
        }
        if (typeName.equals(FLAMETHROWER_TURRET_TYPE)) {
            return new FlamethrowerTurret(this);
        }
        return null;
    }

    // ------------------------------------------------------------------
    // 七、网络同步
    // ------------------------------------------------------------------

    @Override
    // com.corrodinggames.rts.game.units.buildings.FactoryWithQueue, com.corrodinggames.rts.game.units.buildings.BaseBuilding, com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.PositionedObject, com.corrodinggames.rts.gameFramework.GameObject, com.corrodinggames.rts.gameFramework.Serializable
    public void a(GameOutputStream gameOutputStream) throws IOException {
        gameOutputStream.writeBoolean(this.isUpgraded);
        gameOutputStream.writeBoolean(this.turretType == 1);
        gameOutputStream.writeStringUTF(this.turretImplementation.c());
        gameOutputStream.writeInt(this.turretType);
        super.a(gameOutputStream);
    }

    @Override
    // com.corrodinggames.rts.game.units.buildings.FactoryWithQueue, com.corrodinggames.rts.game.units.buildings.BaseBuilding, com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.PositionedObject, com.corrodinggames.rts.gameFramework.GameObject
    public void a(GameInputStream gameInputStream) throws IOException {
        // 旧字段：是否升级
        boolean upgradedFlag = gameInputStream.readBoolean();
        if (upgradedFlag) {
            applyUpgradeLevel(2);
        }

        // 协议 27+：布尔形式的炮塔类型
        if (gameInputStream.getProtocolVersion() >= 27) {
            this.turretType = gameInputStream.readBoolean() ? 1 : 0;
        }

        // 协议 35+：字符串类型 + 整数类型；更早的版本只能靠 upgradedFlag 推断
        if (gameInputStream.getProtocolVersion() >= 35) {
            String typeName = gameInputStream.readUTF();
            if (!this.turretImplementation.isSameType(typeName)) {
                setTurretTypeInternal(typeName);
            }
            this.turretType = gameInputStream.readInt();
        } else if (upgradedFlag && !(this instanceof AntiAirTurret)) {
            setTurretTypeInternal(GUN_TURRET_T2_TYPE);
        }
        super.a(gameInputStream);
    }

    // ------------------------------------------------------------------
    // 八、纹理
    // ------------------------------------------------------------------

    /** 小地图/菜单图标（无队伍时返回 null）。 */
    @Override // com.corrodinggames.rts.game.units.buildings.BaseBuilding, com.corrodinggames.rts.game.units.BaseUnit
    public Texture getBodyTexture() {
        if (this.team.teamId == -1) {
            return null;
        }
        return teamIconTextures[this.team.getTeamColorIndex()];
    }

    /** 底座纹理：废墟 / 中立 / 队伍配色。 */
    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    public Texture getBaseTexture() {
        if (this.isDead) {
            return deadTexture;
        }
        if (this.team == null) {
            return teamTextures[teamTextures.length - 1];
        }
        return teamTextures[this.team.getTeamColorIndex()];
    }

    /** 炮塔工厂没有履带类贴图。 */
    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    public Texture getShadowTexture() {
        return null;
    }

    /** 顶部炮塔纹理（由具体实现决定）。 */
    @Override
    // com.corrodinggames.rts.game.units.buildings.BaseBuilding, com.corrodinggames.rts.game.units.OrderableUnit
    public Texture getTurretTexture(int index) {
        return this.turretImplementation.getTurretTopTexture(index);
    }

    // ------------------------------------------------------------------
    // 九、构造与资源加载
    // ------------------------------------------------------------------

    public TurretFactory(boolean isNeutral) {
        super(isNeutral);
        this.turretImplementation = new GunTurret(this);
        this.isAnimating = true;
        this.drawRect = new Rect();
        setWidthInt(35);
        setHeightInt(42);
        this.radius = 16.0f;
        this.displayRadius = this.radius;
        this.maxHealth = 700.0f;
        this.currentHealth = this.maxHealth;
        super.baseTexture = sharedBaseTexture;
        // 初始扫视角取确定性的随机值，保证联机双方一致
        this.movementLevels[0].targetX = Utility.getDeterministicRandomInt(this, -180, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_STB_INPUT);
        this.buildingTargetRect.a(0, 0, 1, 1);
        this.buildingVelocityRect.a(0, 0, 1, 1);
    }

    /** 加载底座/各级顶部/图标纹理，并生成各队伍配色。 */
    /* JADX INFO: renamed from: dB */
    public static void loadTextures() {
        GameEngine gameEngine = GameEngine.getInstance();
        sharedBaseTexture = gameEngine.renderGraphicsEngine.a(R.drawable.turret_base);
        deadTexture = gameEngine.renderGraphicsEngine.a(R.drawable.turret_base_dead);
        turretTopL1Texture = gameEngine.renderGraphicsEngine.a(R.drawable.turret_top);
        turretTopL2Texture = gameEngine.renderGraphicsEngine.a(R.drawable.turret_top_l2);
        turretTopL3Texture = gameEngine.renderGraphicsEngine.a(R.drawable.turret_top_l3);
        turretTopArtilleryTexture = gameEngine.renderGraphicsEngine.a(R.drawable.turret_top_artillery);
        turretTopFlameTexture = gameEngine.renderGraphicsEngine.a(R.drawable.turret_top_flame);
        teamTextures = PlayerTeam.getTeamColorTextures(sharedBaseTexture);
        iconTexture = gameEngine.renderGraphicsEngine.a(R.drawable.unit_icon_building_turrent);
        teamIconTextures = PlayerTeam.getTeamColorTextures(iconTexture);
    }

    // ------------------------------------------------------------------
    // 十、死亡与每帧更新
    // ------------------------------------------------------------------

    /** 死亡：换成废墟底座、清除炮塔、体积升为 large。 */
    @Override // com.corrodinggames.rts.game.units.buildings.BaseBuilding
    /* JADX INFO: renamed from: L */
    public boolean onDeath() {
        super.baseTexture = deadTexture;
        S(0);
        this.isAlive = false;
        playDestructionEffect(UnitSize.large);
        return true;
    }

    /**
     * 待机扫视：没有攻击目标时炮塔左右缓慢摆动，让建筑看起来"活着"。
     * <p>
     * 动画分两段：计时 &lt; 120 时按方向偏转 ±20°，之后静止；超过 450 帧换向并重置计时。
     * 一旦重新进入交战（{@code movementLevels[0].a()} 为 false），把 isAnimating 置回 true，
     * 下次待机时重新取基准角。
     */
    /* JADX INFO: renamed from: s */
    public void updateTurretRotation(float delta) {
        if (this.movementLevels[0].a()) {
            if (this.isAnimating) {
                this.animationTargetAngle = this.movementLevels[0].targetX;
                this.isAnimating = false;
                this.animationTimer = Utility.getDeterministicRandomInt(this, 0, 120);
            }
            this.animationTimer += delta;
            if (this.animationTimer > 450.0f) {
                this.animationTimer = Utility.getDeterministicRandomInt(this, 0, 30);
                this.animationDirection = !this.animationDirection;
            }
            if (this.animationTimer < 120.0f) {
                if (this.animationDirection) {
                    rotateTurretTowards(delta * 0.3f, this.animationTargetAngle - 20.0f, 0);
                } else {
                    rotateTurretTowards(delta * 0.3f, this.animationTargetAngle + 20.0f, 0);
                }
            }
            return;
        }
        // 交战中：停止扫视
        this.isAnimating = true;
    }

    /** 每帧更新：建筑逻辑 + 存活时推进炮塔实现（冷却、炮口特效等）。 */
    @Override
    // com.corrodinggames.rts.game.units.buildings.FactoryWithQueue, com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: a */
    public void update(float delta) {
        super.update(delta);
        if (isAlive()) {
            this.turretImplementation.update(delta);
        }
    }

    // ------------------------------------------------------------------
    // 十一、战斗参数（全部转发给炮塔实现）
    // ------------------------------------------------------------------

    /** 开火：由具体实现决定弹道/弹药类型。 */
    @Override
    // com.corrodinggames.rts.game.units.buildings.FactoryWithQueue, com.corrodinggames.rts.game.units.OrderableUnit
    public void fireProjectile(BaseUnit target, int turretIndex) {
        this.turretImplementation.fireProjectile(target, turretIndex);
    }

    /** 攻击射程。 */
    @Override
    // com.corrodinggames.rts.game.units.buildings.FactoryWithQueue, com.corrodinggames.rts.game.units.OrderableUnit
    public float getAttackRange() {
        return this.turretImplementation.getAttackRange();
    }

    /** 攻击间隔。 */
    @Override
    // com.corrodinggames.rts.game.units.buildings.FactoryWithQueue, com.corrodinggames.rts.game.units.OrderableUnit
    public float getAttackDelay(int turretIndex) {
        return this.turretImplementation.getAttackDelay(turretIndex);
    }

    /** 待机回转速度。 */
    @Override
    // com.corrodinggames.rts.game.units.buildings.FactoryWithQueue, com.corrodinggames.rts.game.units.OrderableUnit
    public float getTurretTurnSpeed(int turretIndex) {
        return this.turretImplementation.getTurretRestingRotationSpeed(turretIndex);
    }

    /** 追踪回转速度。 */
    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    public float getTurretTurnSpeedAcceleration(int turretIndex) {
        return this.turretImplementation.getTurretTurnSpeed(turretIndex);
    }

    /** 炮塔不做待机摆动，也不自动回正到静止角（保持最后朝向）。 */
    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    public boolean updateTurretIdleBehavior(int turretIndex, float angle) {
        return false;
    }

    /** 炮塔高度。 */
    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    public float getTurretBarrelY(int turretIndex) {
        return this.turretImplementation.getTurretHeight(turretIndex);
    }

    /** 单发伤害。 */
    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    public float getDamage(int turretIndex) {
        return this.turretImplementation.getAttackDamage(turretIndex);
    }

    /** 炮塔瞄准参考点（由炮塔实现给出）。 */
    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    public PointF getTurretAimPoint(int turretIndex) {
        return this.turretImplementation.getTurretType(turretIndex);
    }

    /** 炮口位置：在基类结果上抬 5 像素。 */
    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    public PointF getTurretMuzzlePosition(int turretIndex) {
        tempPointF3.a(super.getTurretMuzzlePosition(turretIndex));
        tempPointF3.b(0.0f, -5.0f);
        return tempPointF3;
    }

    /** 攻击冷却相关：间隔过短（&lt;10）时忽略本次重置。 */
    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    public void refreshTurretShadowJitter(int turretIndex) {
        if (getAttackDelay(turretIndex) < 10.0f) {
            return;
        }
        super.refreshTurretShadowJitter(turretIndex);
    }

    /**
     * 火炮在装填（旋转计时 &gt; 0）时给界面一个 0..1 的装填进度，其余情况沿用基类。
     */
    @Override
    // com.corrodinggames.rts.game.units.buildings.FactoryWithQueue, com.corrodinggames.rts.game.units.BaseUnit
    public float getBuildProgressBar() {
        if (this.movementLevels[0].rotation > 0.0f && this.turretImplementation.isSameType(ARTILLERY_TURRET_TYPE)) {
            return 1.0f - (this.movementLevels[0].rotation / getAttackDelay(0));
        }
        return super.getBuildProgressBar();
    }

    /** 炮塔是否能攻击地面单位。 */
    @Override
    // com.corrodinggames.rts.game.units.buildings.FactoryWithQueue, com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: l */
    public boolean canAttack() {
        return true;
    }

    /** 普通炮塔不能打空中（防空塔由 AntiAirTurret 覆写）。 */
    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: af */
    public boolean canAttackFlyingUnits() {
        return false;
    }

    // ------------------------------------------------------------------
    // 十二、绘制
    // ------------------------------------------------------------------

    /** 建筑绘制：先画底座，再画顶部炮塔。 */
    @Override
    // com.corrodinggames.rts.game.units.buildings.FactoryWithQueue, com.corrodinggames.rts.game.units.buildings.BaseBuilding, com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.GameObject
    public boolean c(float delta) {
        if (!super.c(delta)) {
            return false;
        }
        if (!this.isDead) {
            drawTurret();
        }
        return true;
    }

    /** 绘制顶部炮塔（位置来自 {@link #G(int)}，角度取当前扫视/瞄准角）。 */
    /* JADX INFO: renamed from: dC */
    void drawTurret() {
        GameEngine gameEngine = GameEngine.getInstance();
        Texture topTexture = getTurretTexture(0);
        PointF muzzlePosition = getTurretMuzzlePosition(0);
        gameEngine.renderGraphicsEngine.a(
                topTexture,
                muzzlePosition.x - GameEngine.getInstance().viewpointXSnapped,
                muzzlePosition.y - GameEngine.getInstance().viewpointYSnapped,
                this.movementLevels[0].targetX,
                getBuildingPaint());
    }

    // ------------------------------------------------------------------
    // 十三、界面动作
    // ------------------------------------------------------------------

    /** 建筑类型：炮塔。 */
    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: K, reason: merged with bridge method [inline-methods] */
    public UnitTypeEnum getUnitType() {
        return UnitTypeEnum.turret;
    }

    /** 炮塔工厂自身占 1x1 格，偏移取地块尺寸。 */
    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: cZ */
    public float getTileOffsetX() {
        return GameEngine.getInstance().tileMap.tileWorldSizeX;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: da */
    public float getTileOffsetY() {
        return GameEngine.getInstance().tileMap.tileWorldSizeY;
    }

    /** 选中圈比基类略小，贴合底座。 */
    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: db */
    public float getSelectionRadius() {
        return super.getSelectionRadius() - 8.0f;
    }

    /** 炮塔实现的内部编号（用于外观/音效选择）。 */
    @Override // com.corrodinggames.rts.game.units.BaseUnit
    public int getUpgradeCost() {
        return this.turretImplementation.d();
    }

    /**
     * 生产队列完成一条升级动作。
     * <p>
     * 通过动作 id 找回动作对象并执行确认；找不到说明联机状态不一致，上报 desync。
     */
    @Override
    // com.corrodinggames.rts.game.units.buildings.FactoryWithQueue, com.corrodinggames.rts.game.units.buildings.FactoryQueueInterface
    public void completeQueueItem(Projectile completedItem) {
        AbstractUnitAction action = validateActionId(completedItem.j);
        if (action != null) {
            action.onConfirmed(this);
        } else {
            NetworkEngine.reportDesyncVerbose(
                    "specialAction=null on completeQueueItem(turret) for item.uIndex:" + completedItem.j + " id:" + this.objectId,
                    true);
        }
    }

    /** 界面左上角默认动作：T1 显示"升级 T2"，T2 显示"升级 T3"。 */
    @Override // com.corrodinggames.rts.game.units.BaseUnit
    public ActionId getHighPriorityActionId() {
        if (getTurretTechLevel() == 1) {
            return upgradeToT2Action.getActionId();
        }
        if (this.turretImplementation instanceof GunTurretT2) {
            return upgradeToT3Action.getActionId();
        }
        return AbstractUnitAction.NONE_ACTION_ID;
    }

    /** 第二层可选动作：T1 时可改造成火炮或喷火塔。 */
    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: a */
    public void clearAndAddAction(ArrayList actionIds) {
        actionIds.clear();
        if (getTurretTechLevel() == 1) {
            actionIds.add(upgradeToArtilleryAction.getActionId());
            actionIds.add(upgradeToFlamethrowerAction.getActionId());
        }
    }

    /** 兼容旧的"升级等级"接口：1 = 未升级，2 = 已升级（幂等）。 */
    @Override
    // com.corrodinggames.rts.game.units.buildings.BaseBuilding, com.corrodinggames.rts.game.units.OrderableUnit
    public void applyUpgradeLevel(int level) {
        if (level == 1) {
            this.isUpgraded = false;
        } else if (level == 2 && !this.isUpgraded) {
            this.isUpgraded = true;
        }
    }

    /** 该建筑的全部升级动作（界面按此顺序展示）。 */
    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: N */
    public ArrayList getAvailableActions() {
        return upgradeActions;
    }

    /** 绘制额外元素（攻击范围指示等）。 */
    @Override // com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.GameObject
    public void e(float delta) {
        super.e(delta);
        GameViewUtils.drawRangeCircle(this, getAttackRange());
    }
}
