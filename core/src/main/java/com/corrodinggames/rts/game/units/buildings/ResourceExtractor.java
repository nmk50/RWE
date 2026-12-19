package com.corrodinggames.rts.game.units.buildings;

import com.corrodinggames.rts.R;
import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.map.MapTile;
import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.UnitTypeEnum;
import com.corrodinggames.rts.game.units.actions.AbstractUnitAction;
import com.corrodinggames.rts.game.units.actions.ActionDisplayType;
import com.corrodinggames.rts.game.units.actions.ActionId;
import com.corrodinggames.rts.game.units.actions.PopupQueueAction;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.audio.SoundEngine;
import com.corrodinggames.rts.gameFramework.effects.Effect;
import com.corrodinggames.rts.gameFramework.effects.EffectEmitter;
import com.corrodinggames.rts.gameFramework.effects.EffectQuality;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import com.corrodinggames.rts.gameFramework.local.Locale;
import com.corrodinggames.rts.gameFramework.network.GameInputStream;
import com.corrodinggames.rts.gameFramework.network.GameOutputStream;
import io.github.rwx.geometry.Rect;

import java.io.IOException;
import java.util.ArrayList;

/**
 * 资源提取器（采矿场）：只能建在资源池地块上，按等级持续产出资金。
 *
 * <p>三个等级：
 * <ul>
 *   <li>T1：8 资金/单位时间，800 血；</li>
 *   <li>T2：12 资金/单位时间，+200 血；</li>
 *   <li>T3：18 资金/单位时间，再 +1000 血。</li>
 * </ul>
 * 升级不是瞬间完成，而是走 {@link PopupQueueAction} 的建造队列（进度条 + 队列槽）。
 *
 * <p>生产动画：{@code animationFrame} 在 0..7 之间来回摆动（0,1,2,3,4,5,6,7,6,5,...），
 * 映射到 {@code currentAnimationFrame} 的 0..3 帧贴图。
 *
 * <p>原版类名为 {@code com.corrodinggames.rts.game.units.d.g}。
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.d.g */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/d/g.class */
public class ResourceExtractor extends FactoryWithQueue {

    // ==================================================================
    // 1. 实例状态
    // ==================================================================

    /** 距下次发放资金累计的时间（秒） */
    /* JADX INFO: renamed from: a */
    float resourceGenerationTimer;

    /** 当前等级（1/2/3），决定产出、血量与贴图 */
    /* JADX INFO: renamed from: b */
    int extractorLevel;

    /** 生产动画倒计时：归零时切下一帧，再重置为 17 */
    /* JADX INFO: renamed from: c */
    float animationTimer;

    /** 生产动画的摆动计数（0..7，到 7 后回绕到 0） */
    /* JADX INFO: renamed from: d */
    int animationFrame;

    Rect j;

    Rect k;

    // ==================================================================
    // 2. 静态数据：各等级可用动作 + 贴图
    // ==================================================================

    /** T2 时可用动作（升级到 T3） */
    /* JADX INFO: renamed from: w */
    static ArrayList level2Actions;

    /** T3 时可用动作（空列表） */
    /* JADX INFO: renamed from: x */
    static ArrayList level3Actions;

    /** T1 的分队伍配色贴图（下标 = 队伍颜色索引，9 = 中立/无队伍） */
    /* JADX INFO: renamed from: e */
    static Texture[] level1Textures = new Texture[10];

    /** T2 的分队伍配色贴图 */
    /* JADX INFO: renamed from: f */
    static Texture[] level2Textures = new Texture[10];

    /** T3 的分队伍配色贴图 */
    /* JADX INFO: renamed from: g */
    static Texture[] level3Textures = new Texture[10];

    /** 建筑底图（画在主体下方的"基座"），死亡时清空 */
    /* JADX INFO: renamed from: h */
    static Texture backgroundTexture = null;

    /** 死亡后的残骸贴图 */
    /* JADX INFO: renamed from: i */
    static Texture deadTexture = null;

    /** 供外部读取的临时值（当前版本未被本类使用） */
    public static int l = 0;

    /**
     * 升级到 T2 的队列动作（动作 id 102）。
     * <p>只在等级正好是 1、且队列里没有同类升级时可用；建造耗时系数 {@code K()=6.0E-4}。
     */
    /* JADX INFO: renamed from: t */
    static AbstractUnitAction upgradeToLevel2Action = new PopupQueueAction(102) { // from class: com.corrodinggames.rts.game.units.d.g.1
        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: g */
        public boolean isHighPriority() {
            return false;
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: a */
        public String getDescription() {
            return Locale.get("units.extractor.upgrade.description", new Object[0]);
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: b */
        public String getDisplayName() {
            return Locale.get("gui.actions.upgradeT2", new Object[0]);
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: c */
        public int getCostAmount() {
            return UnitTypeEnum.extractor.getUpgradeCost(2);
        }

        @Override // com.corrodinggames.rts.game.units.actions.PopupQueueAction
        public float getProgressPerTick() {
            return 6.0E-4f;
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: a */
        public boolean canAfford(BaseUnit baseUnit, boolean z) {
            ResourceExtractor resourceExtractor = (ResourceExtractor) baseUnit;
            if (resourceExtractor.extractorLevel != 1 || resourceExtractor.a(getActionId(), z) > 0) {
                return false;
            }
            return super.canAfford(baseUnit, z);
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
    };

    /**
     * 升级到 T3 的队列动作（动作 id 103）。
     * <p>只在等级正好是 2 时可用；建造耗时系数 {@code K()=3.0E-4}（比 T2 更快）。
     */
    /* JADX INFO: renamed from: u */
    static AbstractUnitAction upgradeToLevel3Action = new PopupQueueAction(103) { // from class: com.corrodinggames.rts.game.units.d.g.2
        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: g */
        public boolean isHighPriority() {
            return false;
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: a */
        public String getDescription() {
            return Locale.get("units.extractor.upgrade.descriptionT3", new Object[0]);
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: b */
        public String getDisplayName() {
            return Locale.get("gui.actions.upgradeT3", new Object[0]);
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: c */
        public int getCostAmount() {
            return UnitTypeEnum.extractor.getUpgradeCost(3);
        }

        @Override // com.corrodinggames.rts.game.units.actions.PopupQueueAction
        public float getProgressPerTick() {
            return 3.0E-4f;
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: a */
        public boolean canAfford(BaseUnit baseUnit, boolean z) {
            ResourceExtractor resourceExtractor = (ResourceExtractor) baseUnit;
            if (resourceExtractor.extractorLevel != 2 || resourceExtractor.a(getActionId(), z) > 0) {
                return false;
            }
            return super.canAfford(baseUnit, z);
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
    };

    /** T1 时可用动作（升级到 T2），静态块里填充 */
    /* JADX INFO: renamed from: v */
    static ArrayList level1Actions = new ArrayList();

    // ==================================================================
    // 3. 存档 / 读档
    // ==================================================================

    /**
     * 存档：时间累计、一个"是否已升级"的旧版布尔标记、等级 int（新协议）。
     * <p>布尔标记是给老版本客户端的兼容字段，现代码只读 int。
     */
    @Override
    // com.corrodinggames.rts.game.units.buildings.FactoryWithQueue, com.corrodinggames.rts.game.units.buildings.BaseBuilding, com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.PositionedObject, com.corrodinggames.rts.gameFramework.GameObject, com.corrodinggames.rts.gameFramework.Serializable
    public void a(GameOutputStream gameOutputStream) throws IOException {
        gameOutputStream.writeFloat(this.resourceGenerationTimer);
        gameOutputStream.writeBoolean(this.extractorLevel > 1);
        gameOutputStream.writeInt(this.extractorLevel);
        super.a(gameOutputStream);
    }

    /**
     * 读档：协议版本 31 起读真实等级，更老的存档只有"是否升级过"的布尔值（true 视为 T2）。
     *
     * <p><b>原版怪癖</b>：{@code applyUpgradeLevel(level)} 在 {@code super.a(...)} 之前调用，
     * 因此它做的加血/队伍统计更新会先执行，随后又被基类反序列化出的血量覆盖
     * （见本方法末尾的 super 调用）。等级与 {@code S()} 的外观刷新才是有效结果。
     */
    @Override
    // com.corrodinggames.rts.game.units.buildings.FactoryWithQueue, com.corrodinggames.rts.game.units.buildings.BaseBuilding, com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.PositionedObject, com.corrodinggames.rts.gameFramework.GameObject
    public void a(GameInputStream gameInputStream) throws IOException {
        this.resourceGenerationTimer = gameInputStream.readFloat();

        int level = 1;
        if (gameInputStream.readBoolean()) {
            level = 2;
        }
        if (gameInputStream.getProtocolVersion() >= 31) {
            level = gameInputStream.readInt();
        }

        // 只在非 1 级时应用：1 级是默认值，不必触发"重置血量"分支
        if (level != 1) {
            applyUpgradeLevel(level);
        }
        super.a(gameInputStream);
    }

    /** 单位类型（用于图标、建造列表、单位计数） */
    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: b, reason: merged with bridge method [inline-methods] */
    public UnitTypeEnum getUnitType() {
        return UnitTypeEnum.extractor;
    }

    /** 静态块：T1 只有"升 T2"，T2 只有"升 T3"，T3 没有动作 */
    static {
        level1Actions.add(upgradeToLevel2Action);
        level2Actions = new ArrayList();
        level2Actions.add(upgradeToLevel3Action);
        level3Actions = new ArrayList();
    }

    // ==================================================================
    // 4. 建造合法性
    // ==================================================================

    /**
     * 只能建在资源池（{@link MapTile#isResourcePool}）上。
     * <p>先用单位坐标定位光标地块，再做资源池判定，最后交给基类做通用合法性检查。
     */
    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: c */
    public boolean canPlaceAtCurrentPosition(PlayerTeam playerTeam) {
        GameEngine gameEngine = GameEngine.getInstance();
        gameEngine.tileMap.setCursorTileIndexFromWorldPoint(this.posX, this.posY);
        MapTile pathingOverrideTileAt = gameEngine.tileMap.getPathingOverrideTileAt(
                gameEngine.tileMap.cursorTileX, gameEngine.tileMap.cursorTileY);
        if (pathingOverrideTileAt == null || !pathingOverrideTileAt.isResourcePool) {
            return false;
        }
        return super.canPlaceAtCurrentPosition(playerTeam);
    }

    // ==================================================================
    // 5. 贴图加载
    // ==================================================================

    /**
     * 加载三套主贴图 + 残骸 + 基座，并把主贴图展开成"每队伍一份颜色"的数组。
     *
     * <p>展开后对原始贴图调用 {@code n()} 释放（颜色副本已各自持有像素数据）。
     */
    /* JADX INFO: renamed from: K */
    public static void loadTextures() {
        GameEngine gameEngine = GameEngine.getInstance();
        Texture level1Base = gameEngine.renderGraphicsEngine.a(R.drawable.extractor);
        Texture level2Base = gameEngine.renderGraphicsEngine.a(R.drawable.extractor_t2);
        Texture level3Base = gameEngine.renderGraphicsEngine.a(R.drawable.extractor_t3);
        deadTexture = gameEngine.renderGraphicsEngine.a(R.drawable.extractor_dead);

        level1Textures = PlayerTeam.getTeamColorTextures(level1Base);
        level2Textures = PlayerTeam.getTeamColorTextures(level2Base);
        level3Textures = PlayerTeam.getTeamColorTextures(level3Base);

        level1Base.n();
        level2Base.n();
        level3Base.n();

        backgroundTexture = gameEngine.renderGraphicsEngine.a(R.drawable.extractor_back);
    }

    // ==================================================================
    // 6. 构造与基础属性
    // ==================================================================

    public ResourceExtractor(boolean z) {
        super(z);
        this.extractorLevel = 1;
        this.animationTimer = 0.0f;
        this.animationFrame = 0;
        this.j = new Rect();
        this.k = new Rect();

        // 中立/默认配色是数组最后一格
        this.baseTexture = level1Textures[9];

        setWidthInt(37); // 宽度（同时同步半宽）
        setHeightInt(56); // 高度（同时同步半高）

        this.radius = 18.0f;
        this.displayRadius = this.radius;
        this.maxHealth = 800.0f;
        this.currentHealth = this.maxHealth;

        // 建造预览的落点矩形：宽 0、高 -1（贴地的一条线）
        this.buildingTargetRect.a(0, -1, 0, 0);
        this.buildingVelocityRect.a(this.buildingTargetRect);
        refreshTextures();
    }

    /** 死亡时产生的碎片数量（交给基类的爆裂逻辑） */
    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    public int getBloodParticleCount() {
        return 16;
    }

    /**
     * 刷新外观：活着时挂上基座底图，死亡后清空 overlay。
     * <p>构造、升级、读档后都会调用。
     */
    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    public void refreshTextures() {
        super.refreshTextures();
        if (this.isDead) {
            this.overlayTexture = null;
        } else {
            this.overlayTexture = backgroundTexture;
        }
    }

    /** 提取器没有"供电/激活"概念，永远处于工作状态 */
    @Override // com.corrodinggames.rts.game.units.buildings.BaseBuilding
    /* JADX INFO: renamed from: ds */
    public boolean isBuildingActive() {
        return true;
    }

    /**
     * 当前等级对应的主贴图：
     * 死亡 → 残骸；无队伍 → 中立配色（数组最后一格）；否则按队伍颜色索引取对应等级的贴图。
     */
    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    public Texture getBaseTexture() {
        if (this.isDead) {
            return deadTexture;
        }
        if (this.team == null) {
            return level1Textures[level1Textures.length - 1];
        }
        if (this.extractorLevel == 3) {
            return level3Textures[this.team.getTeamColorIndex()];
        }
        if (this.extractorLevel == 2) {
            return level2Textures[this.team.getTeamColorIndex()];
        }
        return level1Textures[this.team.getTeamColorIndex()];
    }

    /** 没有独立炮塔贴图 */
    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    public Texture getShadowTexture() {
        return null;
    }

    // ==================================================================
    // 7. 死亡
    // ==================================================================

    /**
     * 死亡表现：爆炸、换成残骸贴图、清空 overlay/动画层、播放爆炸音效，
     * 再补两簇橙红色火焰和一次小爆炸，最后让基类生成碎片。
     *
     * @return 恒为 false，表示不走基类的默认死亡处理（本方法已自行完成表现）
     */
    @Override // com.corrodinggames.rts.game.units.buildings.BaseBuilding
    /* JADX INFO: renamed from: L */
    public boolean onDeath() {
        GameEngine gameEngine = GameEngine.getInstance();
        gameEngine.effectManager.createExplosion(this.posX, this.posY, this.posZ);

        this.baseTexture = deadTexture;
        this.overlayTexture = null;
        S(0); // 残骸画在最底层
        this.isAlive = false;

        gameEngine.soundEngine.playSound(SoundEngine.buildingExplodeSound, 0.8f, this.posX, this.posY);

        // 两簇火焰：默认火焰 + 500ms 的交替火焰，颜色都改成暗橙
        EffectEmitter.createDefaultFireEmitter(this.posX, this.posY).startColorOverride = -6684775;
        EffectEmitter alternateFire = EffectEmitter.createAlternateFireEmitter(this.posX, this.posY);
        alternateFire.duration = 500.0f;
        alternateFire.startColorOverride = -6684775;

        // 死亡瞬间统一用 critical 画质，保证爆炸不被低画质裁掉
        gameEngine.effectManager.setOverrideEffectQuality(EffectQuality.critical);
        Effect smallExplosion = gameEngine.effectManager.createSmallExplosion(
                this.posX, this.posY, this.posZ, -1127220);
        if (smallExplosion != null) {
            smallExplosion.scaleFrom = 0.15f;
            smallExplosion.scaleTo = 1.0f;
            smallExplosion.drawLayer = (short) 2;
            smallExplosion.lifeTimer = 35.0f;
            smallExplosion.lifeMax = smallExplosion.lifeTimer;
            smallExplosion.delayedStartTimer = 0.0f;
            smallExplosion.startColor = -13378253;
        }

        spawnBloodParticles(); // 生成碎片
        return false;
    }

    // ==================================================================
    // 8. 每帧更新与产出
    // ==================================================================

    /**
     * 每帧：
     * <ol>
     *   <li>推进生产动画（{@code animationTimer} 倒数到 0 就换帧，等级越高转得越快）；</li>
     *   <li>累计时间，超过"收入刷新间隔 - 0.1"就发放一次资金。</li>
     * </ol>
     * 死亡或未存活直接返回，不推进任何计时。
     */
    @Override
    // com.corrodinggames.rts.game.units.buildings.FactoryWithQueue, com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: a */
    public void update(float deltaTime) {
        super.update(deltaTime);
        if (!isAlive() || this.isDead) {
            return;
        }

        // ---- 8.1 生产动画：0→7→0 来回摆动 ----
        this.animationTimer = Utility.moveTowardsZero(
                this.animationTimer, deltaTime * this.extractorLevel);
        if (this.animationTimer == 0.0f) {
            this.animationTimer = 17.0f;
            this.animationFrame++;
            if (this.animationFrame > 7) {
                this.animationFrame = 0;
            }
            // 0,1,2,3,4,5,6,7 → 0,1,2,3,4,3,2,1（镜像成 0..4 的贴图序列）
            if (this.animationFrame <= 3) {
                this.currentAnimationFrame = this.animationFrame;
            } else {
                this.currentAnimationFrame = 7 - this.animationFrame;
            }
        }

        // ---- 8.2 资金产出 ----
        this.resourceGenerationTimer += deltaTime;
        if (this.resourceGenerationTimer > PlayerTeam.resourceIncomeUpdateInterval - 0.1f) {
            // 减去整个间隔而不是清零，避免低帧率下产出变慢
            this.resourceGenerationTimer -= PlayerTeam.resourceIncomeUpdateInterval;
            // 把"每秒收入"折算成"每个刷新间隔的收入"
            this.team.addIncome(getCreditIncomeRate()
                    * (PlayerTeam.resourceIncomeUpdateInterval / PlayerTeam.resourceIncomeRatePeriod));
        }
    }

    /** 资金产出速率：T1 8/s、T2 12/s、T3 18/s */
    @Override // com.corrodinggames.rts.game.units.BaseUnit
    public float getCreditIncomeRate() {
        if (this.extractorLevel == 3) {
            return 18.0f;
        }
        if (this.extractorLevel == 2) {
            return 12.0f;
        }
        return 8.0f;
    }

    /** 高度/地形相关更新全部交给基类（建筑自身不需要额外处理） */
    @Override
    // com.corrodinggames.rts.game.units.buildings.FactoryWithQueue, com.corrodinggames.rts.game.units.buildings.BaseBuilding, com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.GameObject
    public boolean c(float deltaTime) {
        return super.c(deltaTime);
    }

    // ==================================================================
    // 9. 升级流程
    // ==================================================================

    /** 提取器永远不能攻击 */
    @Override
    // com.corrodinggames.rts.game.units.buildings.FactoryWithQueue, com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: l */
    public boolean canAttack() {
        return false;
    }

    /** 不会开火；真被调用说明上层逻辑有 bug，直接抛异常暴露 */
    @Override
    // com.corrodinggames.rts.game.units.buildings.FactoryWithQueue, com.corrodinggames.rts.game.units.OrderableUnit
    public void fireProjectile(BaseUnit baseUnit, int i) {
        throw new RuntimeException("Unit cannot shoot");
    }

    /** 炮塔相关参数全部为 0（没有炮塔） */
    @Override
    // com.corrodinggames.rts.game.units.buildings.FactoryWithQueue, com.corrodinggames.rts.game.units.OrderableUnit
    public float getAttackRange() {
        return 0.0f;
    }

    /** 同上：炮塔偏移/角度桩函数 */
    @Override
    // com.corrodinggames.rts.game.units.buildings.FactoryWithQueue, com.corrodinggames.rts.game.units.OrderableUnit
    public float getAttackDelay(int i) {
        return 0.0f;
    }

    /** 同上：炮塔偏移/角度桩函数 */
    @Override
    // com.corrodinggames.rts.game.units.buildings.FactoryWithQueue, com.corrodinggames.rts.game.units.OrderableUnit
    public float getTurretTurnSpeed(int i) {
        return 0.0f;
    }

    /**
     * 队列项完成时的回调：升级动作出队 → 应用等级 → 记一条"单位已升级"战报。
     * <p>两个 if 是并列的（不是 else if），但两个动作 id 不可能相同，所以等价于互斥。
     */
    @Override
    // com.corrodinggames.rts.game.units.buildings.FactoryWithQueue, com.corrodinggames.rts.game.units.buildings.FactoryQueueInterface
    public void completeQueueItem(Projectile projectile) {
        if (projectile.j.equals(upgradeToLevel2Action.getActionId())) {
            applyUpgradeLevel(2);
            logUnitUpgraded();
        }
        if (projectile.j.equals(upgradeToLevel3Action.getActionId())) {
            applyUpgradeLevel(3);
            logUnitUpgraded();
        }
    }

    /** 当前可执行的升级动作（给底部动作栏/快捷键用） */
    @Override // com.corrodinggames.rts.game.units.BaseUnit
    public ActionId getHighPriorityActionId() {
        if (this.extractorLevel == 1) {
            return upgradeToLevel2Action.getActionId();
        }
        if (this.extractorLevel == 2) {
            return upgradeToLevel3Action.getActionId();
        }
        return AbstractUnitAction.NONE_ACTION_ID;
    }

    /** 升级等级对外暴露（1..3） */
    @Override // com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: V */
    public int getUpgradeLevel() {
        return this.extractorLevel;
    }

    /**
     * 应用等级（升级/降级共用）。
     *
     * <p>顺序：
     * <ol>
     *   <li>先把本单位从队伍统计里摘出（{@code PlayerTeam.b}）；</li>
     *   <li>如果是在降级（当前等级 &gt; 目标），先重置回 T1 的 800 血；</li>
     *   <li>按"跨越的等级"加血：升到 T2 +200、升到 T3 +1000；</li>
     *   <li>写入新等级，再登记回队伍统计（{@code PlayerTeam.c}），刷新外观。</li>
     * </ol>
     * 注意降级时 {@code maxHealth} 被直接覆盖成 800，而不是按等级差额逐级减。
     */
    @Override
    // com.corrodinggames.rts.game.units.buildings.BaseBuilding, com.corrodinggames.rts.game.units.OrderableUnit
    public void applyUpgradeLevel(int level) {
        PlayerTeam.showUnit((BaseUnit) this);

        if (this.extractorLevel > level) {
            // 降级：回到 T1 的基础血量
            this.extractorLevel = 1;
            this.maxHealth = 800.0f;
            if (this.currentHealth > this.maxHealth) {
                this.currentHealth = this.maxHealth;
            }
        }
        if (this.extractorLevel < 2 && level >= 2) {
            this.maxHealth += 200.0f;
            this.currentHealth += 200.0f;
        }
        if (this.extractorLevel < 3 && level >= 3) {
            this.maxHealth += 1000.0f;
            this.currentHealth += 1000.0f;
        }

        this.extractorLevel = level;
        PlayerTeam.hideUnit(this);
        refreshTextures();
    }

    // ==================================================================
    // 10. 可用动作
    // ==================================================================

    /** 按等级返回动作列表（T3 返回空列表，而不是 null） */
    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: N */
    public ArrayList getAvailableActions() {
        if (this.extractorLevel == 1) {
            return level1Actions;
        }
        if (this.extractorLevel == 2) {
            return level2Actions;
        }
        return level3Actions;
    }
}
