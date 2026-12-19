package com.corrodinggames.rts.game.ai;

import com.corrodinggames.rts.game.map.MapTile;
import com.corrodinggames.rts.game.units.*;
import com.corrodinggames.rts.game.units.actions.AbstractUnitAction;
import com.corrodinggames.rts.game.units.buildings.BaseBuilding;
import com.corrodinggames.rts.game.units.buildings.CommandCenter;
import com.corrodinggames.rts.game.units.buildings.FactoryQueueInterface;
import com.corrodinggames.rts.game.units.custom.AnimationSet;
import com.corrodinggames.rts.game.units.custom.AnimationTag;
import com.corrodinggames.rts.game.units.custom.CustomUnitConfig;
import com.corrodinggames.rts.game.units.custom.price.UnitPrice;
import com.corrodinggames.rts.game.units.management.UnitListIterator;
import com.corrodinggames.rts.gameFramework.Command;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.network.GameInputStream;
import com.corrodinggames.rts.gameFramework.network.GameOutputStream;
import com.corrodinggames.rts.gameFramework.utility.FastArrayList;
import com.corrodinggames.rts.gameFramework.utility.GameViewUtils;
import com.corrodinggames.rts.gameFramework.utility.SlickToAndroidKeycodes;
import com.corrodinggames.rts.gameFramework.utility.UnitList;
import io.github.rwx.geometry.PointF;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;

/**
 * AI 的"基地区域"：AI 把地图切成若干个圆形区域（圆心 {@code posX/posY}、半径 {@code radius}），
 * 每个区域自己负责统计区内单位、决定造什么建筑、攒兵、受到攻击时求援。
 *
 * <p>生命周期（由 {@link AIController} 驱动）：
 * <pre>
 *   每 tick：updateZoneStrategy(f)   —— 攻击/防御/回收三档计时器与建筑评分，决定造兵与造建筑
 *   周期：  updateZone(f)           —— 刷新单位统计、维修、收获机与建造者分配、区域合并
 * </pre>
 *
 * <p>本类里有大量"计数器"字段（{@code numberOfWaterUnits}、{@code numberOfBuildings}、
 * {@code numberOfAirUnits}、{@code numberOfLandUnits} …）在反编译产物里被当成通用自增槽位在用，
 * 它们**不代表字段名的含义**，只是原版的调试/占位计数。重写时全部保留并在用到处注明，
 * 以免以后有人按字段名去"修正"逻辑而改变 AI 行为。
 *
 * <p>评分字段（{@code reclaimScore}/{@code defensiveScore}/{@code lastFoundBuildingPriority} 等）
 * 的数值区间是原版反复调参的结果：优先级 0..1（负数表示"这批建筑都不用造"），
 * 计时器单位毫秒，靠 {@link Utility#moveTowardsZero(float, float)} 每帧减到 0。
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.game.a.i */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/a/i.class */
public class BaseZone extends AIStrategyNode {

    // ==================== 一、评分与计时器 ====================

    /** 回收（造收集单位/回收资源）紧迫度：≥1 才允许花 1300+ 的钱，≥3 会连续补造 */
    float resourceScore;

    /** 区域阶段：Pre（还没富起来，只剩采集）→ Active（正常发展） */
    BaseZoneStage stage;

    /** 区域类型（前线/后方等，影响支援与防御权重） */
    BaseZoneType zoneType;

    /** 回收评分（与 resourceScore 同族，见 updateZoneStrategy 的累加规则） */
    float reclaimScore;

    /** 防御紧迫度：≤0 时重置为 270..285（疯狂难度更高），顺带触发一次"造防御建筑"判定 */
    float defensiveScore;

    /** 上一次 getBestBuildingToBuild() 选出的建筑优先级，0..1，-1 表示没得选 */
    float lastFoundBuildingPriority;

    /** 通用更新倒计时（造兵/求援冷却），归零才允许再动 */
    float updateTimer;

    /** 累计被攻击次数（求援次数），≥2 时把 updateTimer 再加 11 秒压制连续求援 */
    int lastAttackedTimer;

    /** 陆军/空军/海军生产评分（0 表示"这个兵种现在该造"） */
    float landUnitsScore;
    float airUnitsScore;
    float waterUnitsScore;

    /** 阶段推进计时器：Pre 阶段持续满足条件 2000ms 后转为 Active */
    float extractorScore;

    /** 距离上次被敌军打到的时间（0 = 当前未被攻击） */
    float lastTimeAttackedByEnemy;

    // ==================== 二、区域内容与状态标记 ====================

    /** 区内的资源点是否存在（兼容用的旧字段） */
    boolean hasResources;

    /** 区内是否有可用的陆地通路 */
    boolean hasLandAccess;

    /** 区内出现过的单位类型（去重，供 canBuild 快速筛选） */
    FastArrayList unitTypesInZone;

    /** 区内我方单位（含建筑，每次 updateUnitsInZone 重建） */
    UnitList unitsInZone;

    /** 区内资源产出单位（getResourceRate() > 0 的单位） */
    UnitList buildingsInZone;

    /** 正在被攻击（本轮内被敌人打） */
    boolean isUnderAttack;

    /** 正在争夺中（原版直接等于 isUnderAttack） */
    boolean isContested;

    /** 上次侦察的时间（被打时被重置为 100，逐步衰减） */
    float lastTimeScouted;

    /** 连续受攻击的累计时间，超过 6000ms 才认为脱离战斗 */
    float lastTimeReclaimed;

    /** 临时坐标点 1（找资源点用，避免每次 new） */
    PointF tempPoint1;

    /** 临时坐标点 2（回收/维修目标位置） */
    PointF tempPoint2;

    /** findBuilderForUnitType 里统计"符合条件建造者"的数量（顺带兼作调试计数） */
    int lastTimeBuilt;

    /** 上一次尝试建造的单位类型（调试/存档用） */
    UnitType lastBuiltUnitType;

    /** 上一次建造的自定义单位价格 */
    UnitPrice lastBuiltCustomUnit;

    /** 上一次建造的自定义单位"按具体单位实例化后"的价格（用于让收获机换目标） */
    UnitPrice lastBuiltCustomUnit2;

    /** 区内陆军/空军/海军数量统计（refreshUnitCounts 只维护其中一部分） */
    int numberOfLandUnits;
    int numberOfAirUnits;

    /** 调试文本（外部渲染 AI 调试信息用） */
    String debugText;

    /** 见类注释：这些计数器在原版里没有严格语义，保留原样 */
    int numberOfWaterUnits;

    /** 区内的建筑数（原版只在造兵失败分支里自增，不代表真实建筑数） */
    int numberOfBuildings;

    /** 初始化/建造状态标志（外部读取，本类只负责置位） */
    boolean isInitialized;

    /** 区内建筑数（refreshUnitCounts 里按 isBuildingUnit() 统计，字段名沿用旧名） */
    int numberOfExtractors;

    /** 区内生产建筑数（useAsBuilder() 与工厂队列容量之和） */
    int numberOfFactories;

    /** 区内"生产建筑且空闲/回收中"的数量（原版就是拿它当战斗单位数在用） */
    int numberOfCombatUnits;

    /** 区内采集单位（useAsHarvester()）数 */
    int numberOfIdleCombatUnits;

    /** 是否为"主要区域"：区内有资源产出单位时为 true，只有主要区域才会补建收获机 */
    boolean isPrimary;

    /** 临时收集随机单位类型的容器（addRandomUnitTypesForBuild 复用，避免每次 new） */
    ArrayList rallyPoints;

    /** 上一次由工厂造出的建筑类型 */
    UnitType lastBuiltFactoryType;

    /** 上一次工厂订单的自定义单位价格（及其实例化版本） */
    UnitPrice lastBuiltFactoryCustomUnit;

    // ==================== 三、存档序列化 ====================

    /**
     * 写出存档：版本号 4。
     * 只写"跨存档需要恢复"的评分与状态，区内单位列表每帧重建，不入档。
     */
    @Override // com.corrodinggames.rts.game.ai.AIStrategyNode, com.corrodinggames.rts.gameFramework.Serializable
    public void a(GameOutputStream gameOutputStream) throws IOException {
        gameOutputStream.writeEnumOrdinal(this.stage);
        gameOutputStream.writeEnumOrdinal(this.zoneType);
        gameOutputStream.writeFloat(this.reclaimScore);
        gameOutputStream.writeFloat(this.defensiveScore);
        gameOutputStream.writeFloat(this.lastFoundBuildingPriority);
        gameOutputStream.writeFloat(this.updateTimer);
        gameOutputStream.writeFloat(this.landUnitsScore);
        gameOutputStream.writeFloat(this.airUnitsScore);
        gameOutputStream.writeFloat(this.waterUnitsScore);
        gameOutputStream.writeFloat(this.extractorScore);
        gameOutputStream.writeByte(4); // 存档版本
        gameOutputStream.writeFloat(this.lastTimeReclaimed);
        gameOutputStream.writeFloat(this.lastTimeAttackedByEnemy);
        gameOutputStream.writeBoolean(this.hasResources);
        gameOutputStream.writeBoolean(this.hasLandAccess);
        gameOutputStream.writeInt(this.lastAttackedTimer);
        super.a(gameOutputStream);
    }

    /** 读档：按版本号逐段读，老存档缺的字段保持默认值（向后兼容） */
    @Override // com.corrodinggames.rts.game.ai.AIStrategyNode
    /* JADX INFO: renamed from: a */
    public void readFromInputStream(GameInputStream gameInputStream) throws IOException {
        this.stage = (BaseZoneStage) gameInputStream.readEnumOrdinalOrNull(BaseZoneStage.class);
        this.zoneType = (BaseZoneType) gameInputStream.readEnumOrdinalOrNull(BaseZoneType.class);
        this.reclaimScore = gameInputStream.readFloat();
        this.defensiveScore = gameInputStream.readFloat();
        this.lastFoundBuildingPriority = gameInputStream.readFloat();
        this.updateTimer = gameInputStream.readFloat();
        this.landUnitsScore = gameInputStream.readFloat();
        this.airUnitsScore = gameInputStream.readFloat();
        this.waterUnitsScore = gameInputStream.readFloat();
        this.extractorScore = gameInputStream.readFloat();
        byte version = gameInputStream.readByte();
        if (version >= 1) {
            this.lastTimeReclaimed = gameInputStream.readFloat();
        }
        if (version >= 2) {
            this.lastTimeAttackedByEnemy = gameInputStream.readFloat();
        }
        if (version >= 3) {
            this.hasResources = gameInputStream.readBoolean();
            this.hasLandAccess = gameInputStream.readBoolean();
        }
        if (version >= 4) {
            this.lastAttackedTimer = gameInputStream.readInt();
        }
        super.readFromInputStream(gameInputStream);
    }

    // ==================== 四、构造 ====================

    /**
     * @param posX/posY 区域圆心（世界坐标）
     */
    public BaseZone(AIController aIController, float posX, float posY) {
        super(aIController, posX, posY);
        this.reclaimScore = -1.0f;   // -1：尚未开始计分
        this.updateTimer = 100.0f;   // 开局先冷却 100ms
        this.landUnitsScore = 50.0f; // 陆军优先
        this.airUnitsScore = 50.0f;
        this.unitTypesInZone = new FastArrayList();
        this.unitsInZone = new UnitList();
        this.buildingsInZone = new UnitList();
        this.lastTimeReclaimed = 0.0f;
        this.tempPoint1 = new PointF();
        this.tempPoint2 = new PointF();
        this.isInitialized = false;
        this.rallyPoints = new ArrayList();
    }

    // ==================== 五、区域内的单位查询与统计 ====================

    /**
     * 在区域半径内随机挑一个"资源点"返回世界坐标，找不到返回 null。
     *
     * <p>判定：地图 tile 覆盖层标记为资源池（isResourcePool），且该格上要么没有建筑，
     * 要么建筑属于"可回收"（OrderableUnit 且资源产出为 0）。
     * 命中后按 50% 概率更新返回值（等价于从命中格子里随机选一个，避免总是最左上角那个）。
     */
    /* JADX INFO: renamed from: a */
    public PointF findClosestResource() {
        MapTile overrideTile;
        GameEngine gameEngine = GameEngine.getInstance();
        PointF result = null;
        int radiusInTiles = (int) (this.radius * gameEngine.tileMap.tileScaleX);
        gameEngine.tileMap.setCursorTileIndexFromWorldPoint(this.posX, this.posY);
        int centerTileX = gameEngine.tileMap.cursorTileX;
        int centerTileY = gameEngine.tileMap.cursorTileY;
        for (int tileX = centerTileX - radiusInTiles; tileX <= centerTileX + radiusInTiles; tileX++) {
            for (int tileY = centerTileY - radiusInTiles; tileY <= centerTileY + radiusInTiles; tileY++) {
                if (!gameEngine.tileMap.isInBounds(tileX, tileY)) {
                    continue;
                }
                overrideTile = gameEngine.tileMap.getPathingOverrideTileAt(tileX, tileY);
                if (overrideTile == null || !overrideTile.isResourcePool) {
                    continue;
                }
                BaseUnit occupant = BaseBuilding.getGroundUnitAtTile(tileX, tileY);
                boolean usable = false;
                if (occupant == null) {
                    usable = true;
                }
                if (occupant != null && (occupant instanceof OrderableUnit) && !((OrderableUnit) occupant).getUnitType().isPlaceOnlyOnResPool()) {
                    // 格子上的建筑不是"只能建在资源点上"的采集器 → 资源点还空着
                    usable = true;
                }
                if (usable) {
                    gameEngine.tileMap.setCursorTileIndexFromTileIndex(tileX, tileY);
                    if (result == null || Utility.getRandomIntInRange(0, 100) < 50) {
                        this.tempPoint1.a(gameEngine.tileMap.cursorTileX + gameEngine.tileMap.halfTileWorldSizeX,
                                gameEngine.tileMap.cursorTileY + gameEngine.tileMap.halfTileWorldSizeY);
                        result = this.tempPoint1;
                    }
                }
            }
        }
        return result;
    }

    /** 单位离开区域时由外部调用，从区内列表里摘掉 */
    /* JADX INFO: renamed from: a */
    public void removeUnit(OrderableUnit orderableUnit) {
        this.unitsInZone.remove(orderableUnit);
    }

    /**
     * 重建"区内我方单位"列表与类型集合。
     * 遍历全图单位，条件：属于本 AI 的队伍、未死亡、未销毁、且本区域认领（见 {@link #belongsToZone}）。
     */
    /* JADX INFO: renamed from: b */
    public void updateUnitsInZone() {
        this.unitTypesInZone.clear();
        this.unitsInZone.clear();
        BaseUnit[] allUnits = BaseUnit.bE.a();
        int size = BaseUnit.bE.size();
        for (int i = 0; i < size; i++) {
            BaseUnit baseUnit = allUnits[i];
            if (baseUnit.team == this.aiController && !baseUnit.isDead && !baseUnit.isHelperObject() && countUnitsForStrategy(baseUnit)) {
                this.unitsInZone.add(baseUnit);
                UnitType unitType = baseUnit.unitType;
                if (!this.unitTypesInZone.contains(unitType)) {
                    this.unitTypesInZone.add(unitType);
                }
            }
        }
    }

    /** 区内是否有能生产指定单位的工厂（非空闲也接受） */
    /* JADX INFO: renamed from: a */
    public boolean hasBuilderFor(UnitType unitType) {
        if (findFactoryForUnitType(unitType, false, true) != null) {
            return true;
        }
        return false;
    }

    /**
     * 区内是否存在能建造 {@code unitType} 的单位。
     * 依次按"区内出现过的类型"→"该类型的具体单位"两层遍历，命中第一个可用的就返回。
     */
    /* JADX INFO: renamed from: b */
    public boolean canBuild(UnitType unitType) {
        if ((GameEngine.getInstance().isDemo && !unitType.isAvailableInDemo()) || unitType.isLocked()) {
            return false; // 试玩版不可用 或 该类型在当前模式被锁
        }
        Object[] knownTypes = this.unitTypesInZone.backingArray();
        int typeCount = this.unitTypesInZone.size();
        for (int t = 0; t < typeCount; t++) {
            UnitType knownType = (UnitType) knownTypes[t];
            BaseUnit[] zoneUnits = this.unitsInZone.a();
            int unitIndex = 0;
            int unitCount = this.unitsInZone.size();
            while (true) {
                if (unitIndex >= unitCount) {
                    break;
                }
                BaseUnit baseUnit = zoneUnits[unitIndex];
                if (baseUnit.getUnitType() != knownType || !(baseUnit instanceof OrderableUnit)) {
                    unitIndex++;
                } else if (((OrderableUnit) baseUnit).canUseActionForUnitType(unitType, true)) {
                    return true;
                } else {
                    unitIndex++;
                }
            }
        }
        return false;
    }

    // ==================== 六、建筑评分与建造 ====================

    /**
     * 选出本区域"最该造"的建筑类型，同时把它的优先级写进 {@link #lastFoundBuildingPriority}。
     *
     * <p>评分规则（全部是原版手调的表）：
     * <ul>
     *   <li>收集器（{@code p()} = 只能建在资源点上）：按已有数量递减，0 个时优先级最高
     *       （钱多时反而降到 0.58，避免早期把钱全砸在采集上），并要求区内确实还有资源点（90% 概率）；</li>
     *   <li>三大工厂：陆厂 0.8（0 个时）→ 0.46/…，海厂 0.3，空厂 0.48；</li>
     *   <li>防御：炮台 0.47、激光防御 0.018、维修坞 0.02、防空 0.42（疯狂难度更积极）；</li>
     *   <li>辅助：建造者 0.11、反核 0.06（需 2200 钱且关闭了 noNukes 或不在对局中）、实验厂 0.04；</li>
     *   <li>自定义单位：直接取 mod 配置里的 {@code buildPriority}，并按
     *       "推荐数量未达成 / 全局 0 个 / 本基地 0 个"加成；</li>
     *   <li>最后 1% 概率随机接受略差的候选，避免所有 AI 永远造同一栋。</li>
     * </ul>
     * 返回 null 表示"现在不造建筑"（侵略型 AI 直接不造）。
     */
    /* JADX INFO: renamed from: c */
    public UnitType getBestBuildingToBuild() {
        GameEngine gameEngine = GameEngine.getInstance();
        if (this.aiController.isAggressive) {
            return null;
        }
        int enemyUnitsNear = countUnitsForBuildStrategy(this.aiController.airFactoryUnitBuildStrategy);
        UnitType bestType = null;
        float bestPriority = -1.0f;

        for (UnitType candidate : UnitTypeEnum.ae) {
            if (!candidate.isBuildingUnit() || !canBuild(candidate)) {
                continue;
            }
            int assignedCount = this.aiController.assignTaskToUnitTypeOnCommand(candidate, UnitFilterMode.include);
            int existingCount = countUnitsOfType(candidate);
            boolean isCustom = false;

            // 自定义单位可以把"关联单位"一起算进已建数量
            if (candidate instanceof CustomUnitConfig) {
                isCustom = true;
                CustomUnitConfig customUnitConfig = (CustomUnitConfig) candidate;
                if (customUnitConfig.relatedUnits.size() != 0) {
                    for (UnitType related : customUnitConfig.relatedUnits) {
                        assignedCount += this.aiController.assignTaskToUnitTypeOnCommand(related, UnitFilterMode.include);
                        existingCount += countUnitsOfType(related);
                    }
                }
            }

            float priority = -2.0f; // 负数 = 本轮不考虑

            // ---- 资源收集器 ----
            if (candidate.isPlaceOnlyOnResPool() && !isCustom) {
                int builtCount = existingCount;
                if (findClosestResource() != null && Utility.getRandomIntInRange(0, 100) < 90) {
                    if (builtCount == 0) {
                        if (this.aiController.credits < 5000.0d) {
                            priority = 0.98f;
                        } else {
                            priority = 0.58f;
                        }
                    }
                    if (builtCount == 1) {
                        priority = 0.55f;
                    }
                    if (builtCount == 2) {
                        priority = 0.4f;
                    }
                    if (builtCount >= 3) {
                        priority = 0.25f / builtCount;
                    }
                    if (assignedCount >= 3) {
                        priority = (float) (((double) priority) * 0.6d);
                    }
                }
            }

            // ---- 陆厂：缺厂或附近没有敌空军时补 ----
            if (candidate == UnitTypeEnum.landFactory && (assignedCount < 5 || enemyUnitsNear == 0)) {
                if (assignedCount == 0) {
                    priority = 0.8f;
                } else if (existingCount < 2) {
                    priority = 0.46f / (assignedCount + (existingCount * 2));
                }
            }

            // ---- 海厂：只在寻路过载（单位太多）时才补，压制海军规模 ----
            if (candidate == UnitTypeEnum.seaFactory && this.aiController.isPathfindingOverloaded()
                    && (assignedCount < 5 || enemyUnitsNear == 0)) {
                if (assignedCount == 0) {
                    priority = 0.3f;
                } else if (existingCount < 1) {
                    priority = 0.1f / (assignedCount + (existingCount * 2));
                }
            }

            // ---- 空厂 ----
            if (candidate == UnitTypeEnum.airFactory && (assignedCount < 5 || enemyUnitsNear == 0)) {
                if (assignedCount == 0) {
                    priority = 0.48f;
                } else if (existingCount < 2) {
                    priority = 0.29f / (assignedCount + existingCount);
                }
            }

            // ---- 炮台：前 3 座价值递减 ----
            if (candidate == UnitTypeEnum.turret) {
                if (existingCount == 0) {
                    priority = 0.47f;
                } else if (existingCount < 3) {
                    priority = 0.35f / existingCount;
                } else if (existingCount < 4) {
                    priority = 0.025f / existingCount;
                }
            }
            if (candidate == UnitTypeEnum.laserDefence && existingCount == 0) {
                priority = 0.018f;
            }
            if (candidate == UnitTypeEnum.repairbay && existingCount == 0) {
                priority = 0.02f;
            }

            // ---- 防空：疯狂难度会造到 4 座 ----
            if (candidate == UnitTypeEnum.antiAirTurret) {
                if (existingCount == 0) {
                    priority = 0.42f;
                } else if (this.aiController.isInsaneDifficulty()) {
                    if (existingCount < 4) {
                        priority = 0.3f / existingCount;
                    }
                } else if (existingCount < 3) {
                    priority = 0.3f / existingCount;
                } else if (existingCount < 4) {
                    priority = 0.02f / existingCount;
                }
            }

            // ---- 建造者（fabricator）：钱多才考虑 ----
            if (candidate == UnitTypeEnum.fabricator && this.aiController.credits > 2000.0d && existingCount < 5) {
                if (assignedCount == 0) {
                    priority = 0.11f;
                } else {
                    priority = 0.07f / ((0.2f * assignedCount) + existingCount);
                }
            }

            // ---- 反核：2200 钱以上、且本局没禁用核弹 ----
            if (candidate == UnitTypeEnum.AntiNukeLaucher
                    && ((!gameEngine.isInGameOrLobby() || !gameEngine.networkEngine.roomSettings.noNukes)
                        && this.aiController.credits > 2200.0d && assignedCount < 4)) {
                if (assignedCount == 0) {
                    priority = 0.06f;
                } else if (existingCount < 1) {
                    priority = 0.05f / (assignedCount + (existingCount * 2));
                }
            }

            // ---- 自定义单位：用 mod 配置里的优先级 ----
            if (isCustom) {
                CustomUnitConfig customUnitConfig2 = (CustomUnitConfig) candidate;
                if (!customUnitConfig2.disableUse
                        && ((assignedCount < customUnitConfig2.maxGlobal || customUnitConfig2.maxGlobal == -1)
                            && (existingCount < customUnitConfig2.maxEachBase || customUnitConfig2.maxEachBase == -1))) {
                    priority = customUnitConfig2.buildPriority;
                    if (existingCount < customUnitConfig2.recommendedInEachBaseNum) {
                        priority = customUnitConfig2.recommendedInEachBasePriorityIfUnmet;
                    }
                    if (existingCount == 0) {
                        priority += customUnitConfig2.nonInBaseExtraPriority;
                    }
                    if (assignedCount == 0) {
                        priority += customUnitConfig2.nonGlobalExtraPriority;
                    }
                    if (candidate.isPlaceOnlyOnResPool() && findClosestResource() == null) {
                        priority = -2.0f; // 需要资源点但没有
                    }
                }
            }

            // ---- 实验厂：高难度且钱极多 ----
            if (this.aiController.isHardOrAboveDifficulty() && candidate == UnitTypeEnum.experimentalLandFactory
                    && this.aiController.credits > 15000.0d) {
                if (assignedCount == 0) {
                    priority = 0.04f;
                }
                if (this.aiController.credits > 55000.0d && assignedCount == 1) {
                    priority = 0.03f;
                }
            }

            // 选最优；1% 的概率接受一个更差的候选
            if (priority >= 0.0f && (priority > bestPriority || Utility.randomFloatInRange(0.0f, 1.0f) < 0.01d)) {
                bestPriority = priority;
                bestType = candidate;
            }
        }
        this.lastFoundBuildingPriority = bestPriority;
        return bestType;
    }

    /** 把一条建造策略里所有优先级的"已建数量"加起来 */
    /* JADX INFO: renamed from: a */
    public int countUnitsForBuildStrategy(UnitBuildStrategy unitBuildStrategy) {
        int total = 0;
        Iterator it = unitBuildStrategy.unitPriorities.iterator();
        while (it.hasNext()) {
            total += countUnitsOfType(((UnitBuildPriority) it.next()).unitType);
        }
        return total;
    }

    /** 区内属于本 AI、类型为该类型、且本区域认领的数量 */
    /* JADX INFO: renamed from: c */
    public int countUnitsOfType(UnitType unitType) {
        int count = 0;
        UnitList unitList = this.unitsInZone;
        BaseUnit[] zoneUnits = unitList.a();
        int size = unitList.size();
        for (int i = 0; i < size; i++) {
            BaseUnit baseUnit = zoneUnits[i];
            if (baseUnit.team == this.aiController && baseUnit.unitType == unitType && countUnitsForStrategy(baseUnit)) {
                count++;
            }
        }
        return count;
    }

    /**
     * 区内"空闲可调动的战斗单位"数量：属于本区域、没有动作、没有编组、
     * 是 AI 认可的作战自定义单位、且通过随机筛选。
     */
    /* JADX INFO: renamed from: d */
    public int countIdleCombatUnits() {
        int count = 0;
        UnitList unitList = this.unitsInZone;
        BaseUnit[] zoneUnits = unitList.a();
        int size = unitList.size();
        for (int i = 0; i < size; i++) {
            BaseUnit baseUnit = zoneUnits[i];
            if (baseUnit.team == this.aiController && (baseUnit instanceof OrderableUnit)) {
                OrderableUnit orderableUnit = (OrderableUnit) baseUnit;
                if (belongsToZoneUnit(orderableUnit, false) && !orderableUnit.isActive && orderableUnit.aB == null
                        && this.aiController.isCombatCustomUnit(orderableUnit)
                        && this.aiController.isEligibleUnitForRandomSelection(orderableUnit)) {
                    count++;
                }
            }
        }
        return count;
    }

    /** 区内的"战斗单位"计数（取值见 refreshUnitCounts，实际是空闲生产建筑数） */
    /* JADX INFO: renamed from: e */
    public int getNumberOfCombatUnits() {
        return this.numberOfCombatUnits;
    }

    /**
     * 区内是否有敌人（范围内 60px 的"可攻击我方"单位）。
     * 注意这里的敌人判定要求 {@code canAttack()}，纯运输单位不算。
     */
    /* JADX INFO: renamed from: f */
    public boolean hasEnemyUnits() {
        return countEnemyUnits() != 0;
    }

    /**
     * 返回区内最近的敌方单位（先用方形包围盒粗筛，再按 120px 半径精确判定）。
     * 只返回"与我是敌对关系、且 AI 允许选为目标"的单位。
     */
    /* JADX INFO: renamed from: g */
    public BaseUnit getClosestEnemyUnit() {
        float extent = this.radius + 120.0f;
        BaseUnit[] allUnits = BaseUnit.bE.a();
        int size = BaseUnit.bE.size();
        for (int i = 0; i < size; i++) {
            BaseUnit baseUnit = allUnits[i];
            if (baseUnit.posX + extent > this.posX && baseUnit.posX - extent < this.posX
                    && baseUnit.posY + extent > this.posY && baseUnit.posY - extent < this.posY
                    && baseUnit.team != this.aiController
                    && isUnitInRange(baseUnit, 120.0f)
                    && baseUnit.team.isEnemyTeam(this.aiController)
                    && this.aiController.isUnitAllowedForSelection(baseUnit)) {
                return baseUnit;
            }
        }
        return null;
    }

    /** 区内可攻击的敌人数量（60px） */
    /* JADX INFO: renamed from: h */
    public int countEnemyUnits() {
        return countEnemyUnitsInRange(60.0f);
    }

    /**
     * 以区域圆心为中心、半径 {@code radius + range} 的方形范围里，
     * 能攻击我方、且 AI 允许选中的敌方单位数量。
     */
    /* JADX INFO: renamed from: a */
    public int countEnemyUnitsInRange(float range) {
        int count = 0;
        float extent = this.radius + range;
        BaseUnit[] allUnits = BaseUnit.bE.a();
        int size = BaseUnit.bE.size();
        for (int i = 0; i < size; i++) {
            BaseUnit baseUnit = allUnits[i];
            if (baseUnit.posX + extent > this.posX && baseUnit.posX - extent < this.posX
                    && baseUnit.posY + extent > this.posY && baseUnit.posY - extent < this.posY
                    && baseUnit.team != this.aiController
                    && isUnitInRange(baseUnit, range)
                    && baseUnit.team.isEnemyTeam(this.aiController)
                    && baseUnit.canAttack()
                    && this.aiController.isUnitAllowedForSelection(baseUnit)) {
                count++;
            }
        }
        return count;
    }

    /**
     * 让区内空闲单位去攻击最近的敌人。
     * 距离门槛不同：完全空闲（没在移动）的单位允许 800，正在行动中的只允许 540，
     * 避免为了追一个远处目标把正在干活的单位全抽走。
     */
    /* JADX INFO: renamed from: i */
    public void commandUnitsToAttackClosestEnemy() {
        GameEngine gameEngine = GameEngine.getInstance();
        BaseUnit closestEnemy = getClosestEnemyUnit();
        if (closestEnemy == null) {
            return;
        }
        Command command = gameEngine.commandController.newCommandForTeam(this.aiController);
        BaseUnit[] allUnits = BaseUnit.bE.a();
        int size = BaseUnit.bE.size();
        for (int i = 0; i < size; i++) {
            BaseUnit baseUnit = allUnits[i];
            if (!(baseUnit instanceof OrderableUnit)) {
                continue;
            }
            OrderableUnit orderableUnit = (OrderableUnit) baseUnit;
            if (baseUnit.team == this.aiController
                    && this.aiController.canUnitEngageTarget(baseUnit, closestEnemy)
                    && this.aiController.isEligibleUnitForRandomSelection(orderableUnit)
                    && orderableUnit.hasNoCurrentWaypoint()) {
                if (!baseUnit.isActive) {
                    if (AIController.isPathPossibleForUnit(baseUnit, this.posX, this.posY, 800.0f)) {
                        command.addUnitToCommand(orderableUnit);
                    }
                } else if (AIController.isPathPossibleForUnit(baseUnit, this.posX, this.posY, 540.0f)) {
                    command.addUnitToCommand(orderableUnit);
                }
            }
        }
        command.setAttackTarget(closestEnemy);
    }

    // ==================== 七、区域归属判定 ====================

    /** 单位是否属于本区域（统计入口，等价于 belongsToZone(unit, false)） */
    /* JADX INFO: renamed from: a */
    public boolean countUnitsForStrategy(BaseUnit baseUnit) {
        return belongsToZone(baseUnit, false);
    }

    /**
     * @param requireInside 为 true 时还要求单位当前确实在圆内（否则只要求"认领关系"）
     */
    /* JADX INFO: renamed from: a */
    public boolean belongsToZone(BaseUnit baseUnit, boolean requireInside) {
        if ((baseUnit instanceof OrderableUnit) && ((OrderableUnit) baseUnit).aC == this) {
            if (!requireInside || isUnitInside(baseUnit)) {
                return true;
            }
            return false;
        }
        return false;
    }

    /** 同上，参数已经是 OrderableUnit（避免重复强转） */
    /* JADX INFO: renamed from: a */
    public boolean belongsToZoneUnit(OrderableUnit orderableUnit, boolean requireInside) {
        if (orderableUnit.aC == this) {
            if (!requireInside || isUnitInside(orderableUnit)) {
                return true;
            }
            return false;
        }
        return false;
    }

    /** 用空间索引遍历圆形区域，数还在圈内的敌方（敌对且可认领）单位 */
    /* JADX INFO: renamed from: j */
    public int countEnemyUnitsInsideZone() {
        int count = 0;
        for (Object zoneUnit : getUnitsInZoneIterator()) {
            BaseUnit baseUnit = (BaseUnit) zoneUnit;
            if (this.aiController != baseUnit.team && baseUnit.team.isEnemyTeam(this.aiController)
                    && (baseUnit instanceof OrderableUnit) && isUnitInside(baseUnit)) {
                count++;
            }
        }
        return count;
    }

    /** 圆形区域内的单位迭代器（空间索引查询，位于世界坐标 posX/posY、半径 radius 的圆） */
    /* JADX INFO: renamed from: k */
    public UnitListIterator getUnitsInZoneIterator() {
        return GameEngine.getInstance().unitSpatialIndex.b(this.posX, this.posY, this.radius);
    }

    // ==================== 八、找建造者 / 收获机 ====================

    /** 区内的空闲可移动单位（用于跨区域支援） */
    /* JADX INFO: renamed from: x */
    private OrderableUnit findIdleCombatUnit() {
        return findBuilderForUnitType((UnitType) null, (PointF) null, true);
    }

    /** 任意可用的建造者（不限类型、不限位置） */
    /* JADX INFO: renamed from: y */
    private OrderableUnit findAvailableBuilder() {
        return findAvailableBuilderForUnitType(null);
    }

    /** 指定类型的可用建造者 */
    /* JADX INFO: renamed from: f */
    private OrderableUnit findAvailableBuilderForUnitType(UnitType unitType) {
        return findBuilderForUnitType(unitType, (PointF) null, false);
    }

    /**
     * 找一个能造 {@code unitType} 的单位。
     *
     * <p>筛选条件：属于本 AI、被本区域认领、不在运输船里、能攻击（原版用这个排除纯建筑）、
     * 是 OrderableUnit、通过随机筛选、处于空闲或回收状态。
     * 选择方式：优先离 {@code pointF} 最近的，同时有 20% 概率直接换成后来的候选
     * ——这是原版刻意加的"随机化"，避免所有基地总挑同一个建造者。
     *
     * @param pointF        建造目标位置，null 表示不比较距离（用于"随便找一个空闲单位"）
     * @param requireMovable true 时只接受可移动单位（{@code I()} 为真，即非建筑）
     */
    /* JADX INFO: renamed from: a */
    private OrderableUnit findBuilderForUnitType(UnitType unitType, PointF pointF, boolean requireMovable) {
        if (this.numberOfCombatUnits == 0) {
            return null;
        }
        this.lastTimeBuilt = 0;
        float bestDistance = Float.MAX_VALUE;
        OrderableUnit bestUnit = null;
        GameEngine gameEngine = GameEngine.getInstance();
        if (unitType != null && ((gameEngine.isDemo && !unitType.isAvailableInDemo()) || unitType.isLocked())) {
            return null;
        }
        BaseUnit[] allUnits = BaseUnit.bE.a();
        int size = BaseUnit.bE.size();
        for (int i = 0; i < size; i++) {
            BaseUnit baseUnit = allUnits[i];
            if (baseUnit.team != this.aiController
                    || !countUnitsForStrategy(baseUnit)
                    || baseUnit.transportContainer != null
                    || !baseUnit.canUnitAttack()
                    || !(baseUnit instanceof OrderableUnit)
                    || !this.aiController.isEligibleUnitForRandomSelection(baseUnit)) {
                continue;
            }
            OrderableUnit candidate = (OrderableUnit) baseUnit;
            if (!AIUnitActionUtils.isIdleOrReclaiming(candidate) || (requireMovable && !candidate.isMovable())) {
                continue;
            }
            this.lastTimeBuilt++;
            if (unitType != null && !candidate.canUseActionForUnitType(unitType, true)) {
                continue;
            }
            boolean take = false;
            float distanceSq = -1.0f;
            if (pointF != null) {
                distanceSq = Utility.distanceSq(pointF.x, pointF.y, baseUnit.posX, baseUnit.posY);
            }
            if (bestUnit == null) {
                take = true;
            } else {
                if (pointF != null && distanceSq < bestDistance) {
                    take = true;
                }
                if (Utility.randomFloatInRange(0.0f, 1.0f) < 0.2d) {
                    take = true;
                }
            }
            if (take) {
                bestUnit = candidate;
                if (pointF != null) {
                    bestDistance = distanceSq;
                }
            }
        }
        return bestUnit;
    }

    /**
     * 从区内最近的采集单位里挑一个，用于回收/修理 {@code target}。
     *
     * <p>额外规则：若该单位的自定义配置要求"基地里必须有某种动画标签的单位"才启用
     * （{@code onlyUseAsHarvester_ifBaseHasUnitTagged}），不满足就直接跳过。
     *
     * @param target       要回收/修理的目标，null 表示不限制
     * @param pointF       目标位置（距离排序用）
     * @param requireMovable true 时只接受可移动单位
     */
    private OrderableUnit findHarvesterForBuildTarget(BaseUnit target, PointF pointF, boolean requireMovable) {
        // 原版用 numberOfIdleCombatUnits（采集单位数）做快速短路，字段名与含义不符，保留原样
        if (this.numberOfIdleCombatUnits == 0) {
            return null;
        }
        float bestDistance = Float.MAX_VALUE;
        OrderableUnit bestUnit = null;
        GameEngine gameEngine = GameEngine.getInstance();
        BaseUnit[] zoneUnits = this.unitsInZone.a();
        int size = this.unitsInZone.size();
        for (int i = 0; i < size; i++) {
            BaseUnit baseUnit = zoneUnits[i];
            if (baseUnit.team != this.aiController || !this.countUnitsForStrategy(baseUnit) || baseUnit.transportContainer != null) {
                continue;
            }
            UnitType unitType = baseUnit.getUnitType();
            if (!unitType.isUsableAsHarvester() || !(baseUnit instanceof OrderableUnit) || !this.aiController.isEligibleUnitForRandomSelection(baseUnit)) {
                continue;
            }
            OrderableUnit harvester = (OrderableUnit) baseUnit;
            boolean idle = AIUnitActionUtils.isIdle(harvester);
            if (!idle || (requireMovable && !harvester.isMovable()) || (target != null && !harvester.h(target, true))) {
                continue;
            }

            // mod 条件标签：基地里没有该标签的单位就不用它当采集
            if (unitType instanceof CustomUnitConfig) {
                CustomUnitConfig config = (CustomUnitConfig) unitType;
                if (config.onlyUseAsHarvester_ifBaseHasUnitTagged != null
                        && !this.hasUnitWithAnimationTag(config.onlyUseAsHarvester_ifBaseHasUnitTagged)) {
                    continue;
                }
            }

            boolean take = false;
            float distanceSq = -1.0f;
            if (pointF != null) {
                distanceSq = Utility.distanceSq(pointF.x, pointF.y, baseUnit.posX, baseUnit.posY);
            }
            if (bestUnit == null) {
                take = true;
            } else {
                if (pointF != null && distanceSq < bestDistance) {
                    take = true;
                }
                if (Utility.randomFloatInRange(0.0F, 1.0F) < 0.2) {
                    take = true; // 同上：刻意随机化
                }
            }
            if (take) {
                bestUnit = harvester;
                if (pointF != null) {
                    bestDistance = distanceSq;
                }
            }
        }
        return bestUnit;
    }

    // ==================== 九、下单建造 ====================

    /**
     * 尝试造一栋建筑（或采集器）。
     * 采集类用 {@link #findClosestResource()} 找落点，其余用 {@link #findBuildLocation(UnitType)}。
     * 找到落点 + 建造者后，按动作类型分别下"建筑目标"或"动作目标"命令。
     *
     * <p>原版怪癖：动作查不到时只打日志，随后仍然对 null 调用 {@code b()}/{@code canAfford()}，
     * 也就是会抛 NPE —— 保留原样（正常情况下 getBuildUnitAction 一定存在）。
     */
    /* JADX INFO: renamed from: g */
    private boolean tryBuildUnit(UnitType unitType) {
        PointF buildPoint;
        OrderableUnit builder;
        this.lastBuiltUnitType = unitType;
        this.lastBuiltCustomUnit = null;
        this.lastBuiltCustomUnit2 = null;
        GameEngine gameEngine = GameEngine.getInstance();
        if (unitType.isPlaceOnlyOnResPool()) {
            buildPoint = findClosestResource();
        } else {
            buildPoint = findBuildLocation(unitType);
        }
        if (buildPoint == null || (builder = findBuilderForUnitType(unitType, buildPoint, false)) == null) {
            return false;
        }

        // 海厂要求落点附近有足够的水域（水格数 < 3000 直接放弃）
        if (unitType == UnitTypeEnum.seaFactory) {
            int waterTiles = GameViewUtils.getRegionUnitCount(buildPoint.x, buildPoint.y, UnitMovementType.WATER);
            this.aiController.getClass();
            if (waterTiles < 3000) {
                return false;
            }
        }

        int queueSize = 1;
        AbstractUnitAction buildAction = builder.findActionForUnitType(unitType, true);
        if (buildAction != null) {
            queueSize = buildAction.getQueueSize();
        } else {
            GameEngine.logColored("buildBuilding: could not find getBuildUnitAction for builder this shouldn't happen:"
                    + unitType.getUnitTypeDescriptionShort());
        }

        if (!buildAction.isAvailableWithoutQueue(builder) || !buildAction.canAfford((BaseUnit) builder, false)) {
            // 不可用/买不起：两条分支都返回 true（本次尝试算"已处理"），
            // 只有"路径不可达"时才记下价格，供收获机以后改目标
            if (!this.aiController.isPathPossibleBetweenPoints(buildAction.getPrice(), builder)) {
                this.lastBuiltCustomUnit = buildAction.getPrice();
                this.lastBuiltCustomUnit2 = this.lastBuiltCustomUnit.computeMissingPrice(builder);
                return true;
            }
            return true;
        }

        if (buildAction.usesActionTarget()) {
            // 动作型建造（如某些 mod 的放置动作）：下"动作目标"命令
            Command command = gameEngine.commandController.newCommandForTeam(this.aiController);
            command.addUnitToCommand(builder);
            command.setActionTarget(buildAction.getActionId(), buildPoint, (BaseUnit) null);
            return true;
        }

        // 普通建造：直接下"建筑目标"命令
        Command command2 = gameEngine.commandController.newCommandForTeam(this.aiController);
        command2.addUnitToCommand(builder);
        command2.setBuildTarget(buildPoint.x, buildPoint.y, unitType, queueSize);
        return true;
    }

    /** 区内是否有单位正在执行高优先级动作（原版用它当"有资源"的判断依据） */
    /* JADX INFO: renamed from: z */
    private boolean hasUnitWithHighPriorityAction() {
        BaseUnit[] allUnits = BaseUnit.bE.a();
        int size = BaseUnit.bE.size();
        for (int i = 0; i < size; i++) {
            BaseUnit baseUnit = allUnits[i];
            if (baseUnit.team == this.aiController && countUnitsForStrategy(baseUnit) && baseUnit.isAlive()
                    && !baseUnit.isHelperObject() && (baseUnit instanceof OrderableUnit)
                    && ((OrderableUnit) baseUnit).hasHighPriorityAction()) {
                return true;
            }
        }
        return false;
    }

    /** 区内是否有单位的动画标签与给定集合有交集（mod 条件用） */
    /* JADX INFO: renamed from: a */
    public boolean hasUnitWithAnimationTag(AnimationSet animationSet) {
        AnimationSet unitTags;
        BaseUnit[] zoneUnits = this.unitsInZone.a();
        int size = this.unitsInZone.size();
        for (int i = 0; i < size; i++) {
            BaseUnit baseUnit = zoneUnits[i];
            if (baseUnit.team == this.aiController && baseUnit.isAlive()
                    && (unitTags = baseUnit.getTags()) != null
                    && AnimationTag.a(animationSet, unitTags)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 找一个能生产 {@code unitType} 的工厂。
     *
     * @param allowBusyQueue 允许队列已满的工厂（厂里已有订单也算可用）
     * @param requireIdle    只接受"空闲"工厂（{@code aD} 标记，含该厂没有排队的生产任务）
     *
     * <p>指挥部（CommandCenter）有额外限制：只有在"目标不是建筑，或厂数 > 2，
     * 或正被攻击，或调用方明确不要求空闲"时才允许用它造。
     */
    /* JADX INFO: renamed from: a */
    private OrderableUnit findFactoryForUnitType(UnitType unitType, boolean allowBusyQueue, boolean requireIdle) {
        BaseUnit[] zoneUnits = this.unitsInZone.a();
        int size = this.unitsInZone.size();
        for (int i = 0; i < size; i++) {
            BaseUnit candidate = zoneUnits[i];
            if (candidate.team != this.aiController || !candidate.isAlive()
                    || !this.aiController.isEligibleUnitForRandomSelection(candidate)
                    || !(candidate instanceof FactoryQueueInterface)
                    || !(candidate instanceof OrderableUnit)) {
                continue;
            }
            OrderableUnit factory = (OrderableUnit) candidate;
            FactoryQueueInterface queue = (FactoryQueueInterface) candidate;
            AbstractUnitAction action = candidate.getUnitAction(unitType);
            if (action != null
                    && (queue.dy() || !allowBusyQueue)                 // 队列有空位，或调用方不要求
                    && !action.isAiDisabled(candidate)
                    && action.isAvailableWithoutQueue(factory)
                    && action.canAfford((BaseUnit) factory, false)
                    && (!(candidate instanceof CommandCenter) || unitType.isUsableAsBuilder() || getNumberOfExtractors() <= 2
                        || this.isUnderAttack || !allowBusyQueue)
                    && (!requireIdle || factory.aD)) {
                return factory;
            }
        }
        return null;
    }

    /** 按一条策略的"打乱后的优先级列表"逐个尝试造，成功一个就返回 */
    /* JADX INFO: renamed from: a */
    private boolean tryBuildFromStrategy(UnitBuildStrategy unitBuildStrategy, boolean requireIdleFactory) {
        Iterator it = unitBuildStrategy.getShuffledUnits().iterator();
        while (it.hasNext()) {
            if (buildUnit(((UnitBuildPriority) it.next()).unitType, requireIdleFactory)) {
                return true;
            }
        }
        return false;
    }

    /** 造一个（数量 = 1） */
    /* JADX INFO: renamed from: a */
    private boolean buildUnit(UnitType unitType, boolean requireIdleFactory) {
        return buildUnit(unitType, requireIdleFactory, 1);
    }

    /**
     * 通过工厂队列造 {@code quantity} 个单位：每次循环下一条独立命令。
     * 试玩版禁止排队造兵（避免用试玩版无限出兵）。
     */
    /* JADX INFO: renamed from: a */
    private boolean buildUnit(UnitType unitType, boolean requireIdleFactory, int quantity) {
        if (quantity < 1) {
            GameEngine.log("AI", "buildUnit: quantity cannot be < 1");
            return false;
        }
        OrderableUnit factory = findFactoryForUnitType(unitType, true, requireIdleFactory);
        // 原版这里写了两遍形同虚设的空判断，保留一次空块以示此处曾有调试代码
        if (factory == null) {
        }
        if (factory == null) {
            return false;
        }
        GameEngine gameEngine = GameEngine.getInstance();
        AbstractUnitAction action = factory.getUnitAction(unitType);
        if (action == null) {
            GameEngine.log("AI", "buildUnit: action is null!");
            return false;
        }
        if (!action.isAvailableWithoutQueue(factory)) {
            GameEngine.log("AI", "buildUnit: isAvailable==false");
            return false;
        }
        if (!action.canAfford((BaseUnit) factory, false)) {
            GameEngine.log("AI", "buildUnit: isActive==false");
            return false;
        }
        if (action.isNotAvailable(factory)) {
            return false;
        }
        if (action.isQueuable() && gameEngine.isDemo) {
            return false;
        }
        for (int i = 0; i < quantity; i++) {
            Command command = gameEngine.commandController.newCommandForTeam(this.aiController);
            command.addUnitToCommand(factory);
            command.setActionId(action.getQueueId());
        }
        return true;
    }

    // ==================== 十、区域支援与求援 ====================

    /** 找最近的、有富余战斗单位（> 1）的其它区域 */
    BaseZone findNearestSupportZone() {
        BaseZone bestZone = null;
        float bestDistance = -1.0f;
        for (AIStrategyNode node : this.aiController.activeStrategies) {
            if (!(node instanceof BaseZone)) {
                continue;
            }
            BaseZone candidate = (BaseZone) node;
            if (candidate == this || candidate.getNumberOfCombatUnits() <= 1) {
                continue;
            }
            float distanceSq = candidate.getDistanceSqToZone(this);
            if (bestZone == null || distanceSq < bestDistance) {
                bestDistance = distanceSq;
                bestZone = candidate;
            }
        }
        return bestZone;
    }

    /**
     * 被攻击时从邻区求援：把一个空闲战斗单位派过来。
     * 每次求援会把 {@link #updateTimer} 推后 1.8~2.5 秒（≥2 次后额外 +11 秒），避免刷屏。
     * 走不过来的单位改成"需要运输"，交给 {@link RallyGroup} 处理。
     */
    /* JADX INFO: renamed from: m */
    public void requestReinforcement() {
        OrderableUnit helper;
        GameEngine gameEngine = GameEngine.getInstance();
        BaseZone supportZone = findNearestSupportZone();
        if (supportZone == null || supportZone.getNumberOfCombatUnits() <= 1
                || (helper = supportZone.findIdleCombatUnit()) == null) {
            return;
        }
        PointF target = getRandomPointInside();
        if (!GameViewUtils.canUnitMoveTo(helper, target.x, target.y)) {
            return;
        }
        boolean pathPossible = this.aiController.isPathPossibleForUnit(helper, target.x, target.y);
        if (!pathPossible && this.aiController.activeTransporterGroupCount == 0) {
            return;
        }
        Command command = gameEngine.commandController.newCommandForTeam(this.aiController);
        command.addUnitToCommand(helper);
        command.setMoveTarget(target.x, target.y);
        this.lastAttackedTimer++;
        this.updateTimer = Utility.getRandomIntInRange(1800, 2500);
        if (this.lastAttackedTimer >= 2) {
            this.updateTimer += 11000.0f;
        }
        supportZone.numberOfCombatUnits--;

        if (!pathPossible) {
            // 陆路不通：挂到集结组/运输船
            boolean attachToRallyGroup = true;
            if (helper.aB != null) {
                if (!helper.aB.isActive()) {
                    helper.aB.removeUnit(helper);
                } else {
                    attachToRallyGroup = false;
                    if (!helper.aB.unitsNeedingTransport.contains(helper)) {
                        helper.aB.unitsNeedingTransport.add(helper);
                    }
                }
            }
            if (attachToRallyGroup) {
                RallyGroup rallyGroup = new RallyGroup(this.aiController);
                rallyGroup.addUnitNeedingTransport(helper);
                rallyGroup.posX = target.x;
                rallyGroup.posY = target.y;
            }
            this.updateTimer = Utility.getRandomIntInRange(12000, 14000);
        }
    }

    /** 找一个区内可修理的目标：建筑、未满血或未造完 */
    /* JADX INFO: renamed from: A */
    private BaseUnit findRepairTarget() {
        BaseUnit[] allUnits = BaseUnit.bE.a();
        int size = BaseUnit.bE.size();
        for (int i = 0; i < size; i++) {
            BaseUnit baseUnit = allUnits[i];
            if (baseUnit.team == this.aiController && belongsToZone(baseUnit, true)
                    && baseUnit.isBuildingInstance()
                    && (baseUnit.currentHealth < baseUnit.maxHealth - 1.0f || baseUnit.buildProgress < 1.0f)) {
                return baseUnit;
            }
        }
        return null;
    }

    /** 按策略补建"推荐数量"的采集单位（最多试 8 次随机采样，避免每次都挑同一个类型） */
    /* JADX INFO: renamed from: n */
    public void buildRecommendedHarvesters() {
        GameEngine.getInstance();
        if (this.buildingsInZone.size() == 0 || this.isUnderAttack) {
            return;
        }
        for (int i = 0; i < 8; i++) {
            UnitType randomUnitType = this.aiController.extractorUnitBuildStrategy.getRandomUnitType();
            if (randomUnitType != null && hasBuilderFor(randomUnitType) && tryBuildRecommendedHarvester(randomUnitType)) {
                return;
            }
        }
    }

    /**
     * 如果某自定义采集单位还没达到"本基地推荐数 / 全局推荐数"，就造一个。
     *
     * <p>{@code includeOtherHarvesterCounts} 为真时，全局计数把"所有采集单位"都算上，
     * 否则只算同类型（或其 relatedUnits）。
     */
    public boolean tryBuildRecommendedHarvester(UnitType unitType) {
        if (!(unitType instanceof CustomUnitConfig)) {
            return false;
        }
        CustomUnitConfig config = (CustomUnitConfig) unitType;
        if (config.whenUsingAsHarvester_recommendedInEachBase == -1 && config.whenUsingAsHarvester_recommendedGlobal == -1) {
            return false;
        }
        int inZoneCount = 0;
        int globalCount = 0;
        boolean includeOtherHarvesterCounts = config.whenUsingAsHarvester_includeOtherHarvesterCounts;
        BaseUnit[] allUnits = BaseUnit.bE.a();
        int size = BaseUnit.bE.size();
        for (int i = 0; i < size; i++) {
            BaseUnit baseUnit = allUnits[i];
            if (baseUnit.team != this.aiController || baseUnit.transportContainer != null
                    || !(baseUnit instanceof OrderableUnit)
                    || !this.aiController.isEligibleUnitForRandomSelection(baseUnit)) {
                continue;
            }
            UnitType type = baseUnit.getUnitType();
            if (includeOtherHarvesterCounts ? type.isUsableAsHarvester() : (type == config || config.relatedUnits.contains(type))) {
                globalCount++;
                if (this.countUnitsForStrategy(baseUnit)) {
                    inZoneCount++;
                }
            }
        }
        if (config.whenUsingAsHarvester_recommendedInEachBase != -1 && inZoneCount >= config.whenUsingAsHarvester_recommendedInEachBase) {
            return false;
        }
        if (config.whenUsingAsHarvester_recommendedGlobal != -1 && globalCount >= config.whenUsingAsHarvester_recommendedGlobal) {
            return false;
        }
        return this.buildUnit(config, true);
    }

    // ==================== 十一、回收（reclaim） ====================

    /** 派一个采集单位去回收区内一栋建筑 */
    /* JADX INFO: renamed from: o */
    public void sendHarvesterToReclaim() {
        BaseUnit target;
        if (this.buildingsInZone.size() != 0 && (target = getRandomBuilding()) != null) {
            this.tempPoint2.a(target.posX, target.posY);
            OrderableUnit harvester = findHarvesterForBuildTarget(target, this.tempPoint2, true);
            if (harvester != null) {
                issueReclaimCommand(harvester, target);
            }
        }
    }

    /**
     * 让"正在回收别的东西"的采集单位改用最新造出来的那类目标。
     * 只有当新目标的价格与旧目标不同、且旧目标还有资源可收时才换（30% 概率）。
     */
    /* JADX INFO: renamed from: q */
    public void retargetHarvestersToBetterBuilding() {
        OrderableUnit harvester;
        UnitCommand currentWaypoint;
        BaseUnit targetUnit;
        if (this.buildingsInZone.size() == 0 || this.lastBuiltCustomUnit2 == null) {
            return;
        }
        BaseUnit[] zoneUnits = this.unitsInZone.a();
        int size = this.unitsInZone.size();
        for (int i = 0; i < size; i++) {
            BaseUnit baseUnit = zoneUnits[i];
            if (baseUnit.team != this.aiController || !countUnitsForStrategy(baseUnit)
                    || baseUnit.transportContainer != null || !baseUnit.getUnitType().isUsableAsHarvester()
                    || !(baseUnit instanceof OrderableUnit)
                    || !this.aiController.isEligibleUnitForRandomSelection(baseUnit)
                    || Utility.randomFloatInRange(0.0f, 1.0f) <= 0.3d) {
                continue;
            }
            harvester = (OrderableUnit) baseUnit;
            currentWaypoint = harvester.getCurrentWaypoint();
            if (currentWaypoint == null || currentWaypoint.getCommandType() != UnitCommandType.reclaim) {
                continue;
            }
            targetUnit = currentWaypoint.getTargetUnit();
            if (targetUnit == null || targetUnit.getResourceRate() <= 0.0f) {
                continue;
            }
            if (this.lastBuiltCustomUnit2.hasOverlappingCosts(targetUnit.getBuildPrice())) {
                continue; // 已经在收这种了
            }
            issueReclaimCommand(harvester, getRandomBuilding());
            return;
        }
    }

    /** 从区内资源产出单位里随机挑一个（最多重试 20 次，避免总挑到"价格不匹配"的那个） */
    /* JADX INFO: renamed from: r */
    public BaseUnit getRandomBuilding() {
        BaseUnit baseUnit = null;
        for (int i = 0; i < 20; i++) {
            baseUnit = this.buildingsInZone.get(Utility.getRandomIntInRange(0, this.buildingsInZone.size() - 1));
            if (baseUnit == null || this.lastBuiltCustomUnit2 == null
                    || this.lastBuiltCustomUnit2.hasOverlappingCosts(baseUnit.getBuildPrice())) {
                break;
            }
        }
        return baseUnit;
    }

    /** 对目标下回收命令（先确认单位确实能回收它） */
    /* JADX INFO: renamed from: a */
    public void issueReclaimCommand(OrderableUnit orderableUnit, BaseUnit baseUnit) {
        GameEngine gameEngine = GameEngine.getInstance();
        if (orderableUnit.g(baseUnit, true)) {
            Command command = gameEngine.commandController.newCommandForTeam(this.aiController);
            command.addUnitToCommand(orderableUnit);
            command.setReclaimTarget(baseUnit);
        }
    }

    /** 派建造者修最近的受损建筑（距离 < 2 才修，避免满图跑） */
    /* JADX INFO: renamed from: s */
    public void repairDamagedBuildings() {
        GameEngine gameEngine = GameEngine.getInstance();
        BaseUnit target = findRepairTarget();
        if (target == null) {
            return;
        }
        this.tempPoint2.a(target.posX, target.posY);
        OrderableUnit builder = findBuilderForUnitType((UnitType) null, this.tempPoint2, true);
        if (builder != null && builder.canRepairTarget(target) && target.e(builder) < 2) {
            Command command = gameEngine.commandController.newCommandForTeam(this.aiController);
            command.addUnitToCommand(builder);
            command.setRepairTarget(target);
        }
    }

    // ==================== 十二、周期更新（区域维护） ====================

    /**
     * 区域维护（比 updateZoneStrategy 更"重"，由 AIController 按周期调用）：
     * <ol>
     *   <li>刷新单位统计（先用上一帧的建筑/采集数，再重建单位列表）；</li>
     *   <li>有建筑就派人维修；</li>
     *   <li>主要区域补采集单位、换回收目标；</li>
     *   <li>厂不足且有建造评分时补建造者；</li>
     *   <li>没有厂也没有采集器的区域：水兵评分持续上涨，涨到 11000 就废弃本区域；</li>
     *   <li>Pre 阶段满足"厂 + 采集器"或"采集器 > 5 且无敌人"2000ms 后进入 Active；</li>
     *   <li>最后处理与其它区域重叠。</li>
     * </ol>
     */
    /* JADX INFO: renamed from: b */
    public void updateZone(float deltaMs) {
        refreshUnitCounts(deltaMs);
        int factoryCount = this.numberOfFactories;
        int extractorCount = this.numberOfExtractors;
        updateUnitsInZone();
        this.hasResources = hasUnitWithHighPriorityAction();
        if (this.hasResources) {
            this.hasLandAccess = true;
        }

        if (factoryCount >= 1) {
            repairDamagedBuildings();
        }
        if (this.isPrimary && this.numberOfExtractors > 0) {
            buildRecommendedHarvesters();
            retargetHarvestersToBetterBuilding();
            sendHarvesterToReclaim();
        }

        // 厂不足 2 且陆军生产评分归零：补建造者（fabricator）
        if (factoryCount < 2 && this.landUnitsScore == 0.0f) {
            this.landUnitsScore = 300.0f;
            int fabricatorCount = this.aiController.countUnitsForBuildStrategyWithFilter(
                    this.aiController.fabricatorUnitBuildStrategy, UnitFilterMode.include);
            if (!this.isUnderAttack || fabricatorCount <= 2) {
                boolean giveUpThisRound = Utility.getRandomIntInRange(0, 100) < 5; // 5% 概率本轮不造
                if (!giveUpThisRound && tryBuildFromStrategy(this.aiController.fabricatorUnitBuildStrategy, true)) {
                    this.isInitialized = false;
                    this.landUnitsScore = 900.0f;
                } else {
                    if (!giveUpThisRound) {
                        this.isInitialized = true;
                    }
                    if (!this.isUnderAttack && this.lastTimeReclaimed == 0.0f && factoryCount < 1 && this.updateTimer == 0.0f) {
                        requestReinforcement();
                    }
                }
            }
        }

        // 完全没有产出的区域：维护成本不断累积，最终自毁
        int enemiesInside = countEnemyUnitsInsideZone();
        if (factoryCount == 0 && extractorCount == 0) {
            this.waterUnitsScore += deltaMs;
            if (enemiesInside > 2) {
                this.waterUnitsScore += 2.0f * deltaMs;
            }
            if (enemiesInside > 5) {
                this.waterUnitsScore += 4.0f * deltaMs;
            }
        } else {
            this.waterUnitsScore = Utility.moveTowardsZero(this.waterUnitsScore, deltaMs);
        }
        if (this.waterUnitsScore > 11000.0f) {
            destroy();
        }

        // Pre → Active
        if (this.stage == BaseZoneStage.Pre && ((factoryCount != 0 && extractorCount != 0) || (extractorCount > 5 && enemiesInside == 0))) {
            this.extractorScore += deltaMs;
            if (this.extractorScore > 2000.0f) {
                this.stage = BaseZoneStage.Active;
            }
        }

        fixOverlaps();
    }

    /**
     * 处理两个区域靠得太近（圆心距离 &lt; 20px，比较的是 400 = 20²）：
     * 保留阶段更靠后的那个，销毁落后的。阶段都为 null 时只打日志。
     */
    /* JADX INFO: renamed from: t */
    public void fixOverlaps() {
        if (this.stage == null) {
            GameEngine.logErrorColored("fixOverlaps: this.state==null");
            GameEngine.logErrorColored("id:" + this.strategyId);
            GameEngine.logErrorColored("x:" + this.posX);
            GameEngine.logErrorColored("y:" + this.posY);
            GameEngine.logErrorColored("radius:" + this.radius);
            if (this.aiController != null) {
                GameEngine.logErrorColored("team:" + this.aiController.teamId);
                return;
            }
            return;
        }
        for (AIStrategyNode node : this.aiController.strategyNodes) {
            if (!(node instanceof BaseZone) || node == this) {
                continue;
            }
            BaseZone other = (BaseZone) node;
            if (Utility.distanceSq(this.posX, this.posY, other.posX, other.posY) >= 400.0f) {
                continue;
            }
            if (other.stage == null) {
                GameEngine.logErrorColored("fixOverlaps: targetBase.state==null");
            } else if (other.stage.getOrdinal() < this.stage.getOrdinal()) {
                other.destroy();
            } else {
                destroy();
            }
        }
    }

    /** 区内的建筑数（见 refreshUnitCounts 的口径说明） */
    /* JADX INFO: renamed from: u */
    public int getNumberOfExtractors() {
        return this.numberOfExtractors;
    }

    /**
     * 重建计数器。口径（原版如此，字段名与实际含义不完全一致）：
     * <ul>
     *   <li>{@code buildingsInZone}：区内资源产出 > 0 的单位；只要有就置 {@code isPrimary}；</li>
     *   <li>{@code numberOfExtractors}：区内所有 {@code isBuildingUnit()} 的单位数；</li>
     *   <li>{@code numberOfFactories}：{@code useAsBuilder()} 的单位数 + 工厂队列里 builder 的数量；</li>
     *   <li>{@code numberOfCombatUnits}：生产建筑中处于空闲/回收状态的数量；</li>
     *   <li>{@code numberOfIdleCombatUnits}：{@code useAsHarvester()} 的单位数。</li>
     * </ul>
     */
    /* JADX INFO: renamed from: c */
    public void refreshUnitCounts(float deltaMs) {
        this.numberOfExtractors = 0;
        this.numberOfFactories = 0;
        this.numberOfIdleCombatUnits = 0;
        this.numberOfCombatUnits = 0;
        this.isPrimary = false;
        this.buildingsInZone.clear();
        for (Object zoneUnit : getUnitsInZoneIterator()) {
            BaseUnit baseUnit = (BaseUnit) zoneUnit;
            if (baseUnit.getResourceRate() > 0.0f && isUnitInside(baseUnit)) {
                this.isPrimary = true;
                this.buildingsInZone.add(baseUnit);
            }
        }
        BaseUnit[] allUnits = BaseUnit.bE.a();
        int size = BaseUnit.bE.size();
        for (int i = 0; i < size; i++) {
            BaseUnit candidate = allUnits[i];
            if (candidate.team != this.aiController || !(candidate instanceof OrderableUnit)) {
                continue;
            }
            OrderableUnit orderableUnit = (OrderableUnit) candidate;
            if (!belongsToZoneUnit(orderableUnit, false) || !candidate.isAlive()
                    || !this.aiController.isEligibleUnitForRandomSelection(candidate) || candidate.isHelperObject()) {
                continue;
            }
            UnitType unitType = candidate.getUnitType();
            if (unitType.isBuildingUnit()) {
                this.numberOfExtractors++;
            }
            if (unitType.isUsableAsBuilder()) {
                this.numberOfFactories++;
                if (AIUnitActionUtils.isIdleOrReclaiming(orderableUnit)) {
                    this.numberOfCombatUnits++;
                }
            }
            if (unitType.isUsableAsHarvester()) {
                this.numberOfIdleCombatUnits++;
            }
            if (candidate instanceof FactoryQueueInterface) {
                // 队列里已排的 builder 也算"厂"
                this.numberOfFactories += ((FactoryQueueInterface) candidate).h(UnitTypeEnum.builder);
            }
        }
    }

    // ==================== 十三、每 tick 决策（攻击/防御/生产） ====================

    /**
     * 每 tick 的策略更新：
     * <ol>
     *   <li>战斗状态：区内有敌人 → 受攻击，累计时间超过 6 秒才脱离；</li>
     *   <li>各类计时器衰减；</li>
     *   <li>空军评分归零 → 下一次防空/空军判定（受攻击时顺便调附近单位顶上）；</li>
     *   <li>防御评分归零 → 评一次"该不该造建筑"，钱够（按优先级阶梯）就下单；</li>
     *   <li>回收评分按钱数阶梯累加，然后循环造兵，直到评分降到 3.0 以下（最多 12 次）。</li>
     * </ol>
     */
    /* JADX INFO: renamed from: d */
    public void updateZoneStrategy(float deltaMs) {
        UnitType bestBuilding;
        this.isUnderAttack = hasEnemyUnits();
        this.isContested = this.isUnderAttack;
        if (this.isUnderAttack) {
            this.lastTimeReclaimed += deltaMs;
            this.lastTimeScouted = 100.0f;
        } else {
            this.lastTimeReclaimed = 0.0f;
        }
        if (this.lastTimeReclaimed > 6000.0f) {
            this.isUnderAttack = false;
        }

        // 计时器衰减
        this.lastTimeAttackedByEnemy = Utility.moveTowardsZero(this.lastTimeAttackedByEnemy, deltaMs);
        this.defensiveScore = Utility.moveTowardsZero(this.defensiveScore, deltaMs);
        this.updateTimer = Utility.moveTowardsZero(this.updateTimer, deltaMs);
        this.landUnitsScore = Utility.moveTowardsZero(this.landUnitsScore, deltaMs);
        this.airUnitsScore = Utility.moveTowardsZero(this.airUnitsScore, deltaMs);

        // 空军/防空判定
        if (this.isUnderAttack && this.airUnitsScore == 0.0f) {
            this.airUnitsScore = 100 + (this.strategyId % 15);
            if (!this.aiController.isAggressive) {
                commandUnitsToAttackClosestEnemy();
            }
        }

        // 防御判定
        if (this.defensiveScore <= 0.0f) {
            this.defensiveScore = 270 + (this.strategyId % 15);
            if (this.aiController.isInsaneDifficulty()) {
                this.defensiveScore = SlickToAndroidKeycodes.AndroidCodes.KEYCODE_BUTTON_3 + (this.strategyId % 15);
            }
            if (this.lastFoundBuildingPriority < 0.2d) {
                this.defensiveScore += 180.0f;
            }
            if (this.lastFoundBuildingPriority < 0.08d) {
                this.defensiveScore += 180.0f;
            }
            // 有钱（按优先级阶梯逐级放宽）且有空闲建造者才造
            if ((findAvailableBuilder() != null) && (bestBuilding = getBestBuildingToBuild()) != null
                    && ((this.lastFoundBuildingPriority > 0.8d || this.aiController.hasCredits(1300.0d))
                        && ((this.lastFoundBuildingPriority > 0.4d || this.aiController.hasCredits(1700.0d))
                            && ((this.lastFoundBuildingPriority > 0.2d || this.aiController.hasCredits(2100.0d))
                                && ((this.lastFoundBuildingPriority > 0.1d || this.aiController.hasCredits(2800.0d))
                                    && ((this.lastFoundBuildingPriority > 0.05d || this.aiController.hasCredits(3100.0d))
                                        && (this.lastFoundBuildingPriority > 0.01d || this.aiController.hasCredits(4800.0d)))))))) {
                this.numberOfLandUnits++;
                if (!tryBuildUnit(bestBuilding)) {
                    this.defensiveScore -= 120.0f; // 建造失败：稍后再试
                    this.numberOfAirUnits++;
                }
            }
        }

        // 回收评分：采集器越多，累加越快
        float extractorFactor = getNumberOfExtractors() / 3.0f;
        if (extractorFactor < 1.0f) {
            extractorFactor = 1.0f;
        }
        if (this.isUnderAttack) {
            this.reclaimScore = (float) (((double) this.reclaimScore) + (((double) deltaMs) * 0.015d));
        }
        if (this.lastFoundBuildingPriority < 0.6d) {
            if (this.aiController.unitCount < 2) {
                this.reclaimScore = (float) (((double) this.reclaimScore) + (((double) deltaMs) * 7.0E-4d * ((double) extractorFactor)));
            } else if (this.aiController.hasCredits(1200.0d)) {
                this.reclaimScore = (float) (((double) this.reclaimScore) + (((double) deltaMs) * 1.0E-4d * ((double) extractorFactor)));
            }
            if (this.aiController.hasCredits(1600.0d)) {
                this.reclaimScore = (float) (((double) this.reclaimScore) + (((double) deltaMs) * 0.001d));
            }
            if (this.aiController.hasCredits(2200.0d)) {
                this.reclaimScore = (float) (((double) this.reclaimScore) + (((double) deltaMs) * 0.001d));
            }
            if (this.aiController.hasCredits(2600.0d)) {
                this.reclaimScore = (float) (((double) this.reclaimScore) + (((double) deltaMs) * 0.001d));
            }
            if (this.aiController.hasCredits(8000.0d)) {
                this.reclaimScore = (float) (((double) this.reclaimScore) + (((double) deltaMs) * 0.005d));
            }
            if (this.aiController.hasCredits(9000.0d)) {
                this.reclaimScore = (float) (((double) this.reclaimScore) + (((double) deltaMs) * 0.01d));
            }
            if (this.aiController.hasCredits(10100.0d)) {
                this.reclaimScore = (float) (((double) this.reclaimScore) + (((double) deltaMs) * 0.01d));
            }
            if (this.aiController.hasCredits(30000.0d)) {
                this.reclaimScore = (float) (((double) this.reclaimScore) + (((double) deltaMs) * 0.05d));
            }
        }
        if (this.aiController.hasCredits(5000.0d)) {
            this.reclaimScore = (float) (((double) this.reclaimScore) + (((double) deltaMs) * 0.001d));
        }
        // 没钱且没被打：压住分数，避免把钱花光
        if (!this.aiController.hasCredits(800.0d) && !this.isUnderAttack && this.reclaimScore > 1.2f) {
            this.reclaimScore = 1.2f;
        }
        if (this.reclaimScore > 3.5f) {
            this.reclaimScore = 3.5f;
        }

        // 只要评分还高就继续补兵（最多 12 个，防止一帧下单过多）
        for (int i = 0; i < 12; i++) {
            tryBuildCombatUnits();
            if (this.reclaimScore < 3.0f) {
                return;
            }
        }
    }

    /**
     * 把一条策略里随机挑出的、属于指定移动类型的单位类型加进 {@code out}。
     * {@code rallyPoints} 只用作去重缓冲（本方法每次先清空）。
     */
    /* JADX INFO: renamed from: a */
    public void addRandomUnitTypesForBuild(ArrayList out, UnitBuildStrategy unitBuildStrategy, UnitMovementType movementType, int count) {
        this.rallyPoints.clear();
        for (int i = 0; i < count; i++) {
            UnitType randomUnitType = unitBuildStrategy.getRandomUnitTypeByMovement(movementType);
            if (randomUnitType != null && !this.rallyPoints.contains(randomUnitType)) {
                this.rallyPoints.add(randomUnitType);
            }
        }
        out.addAll(this.rallyPoints);
    }

    /**
     * 造兵决策，一次调用最多成功造一个单位。
     *
     * <p>兵种混合比例由"是否准备好进攻/是否攒够兵"决定（陆 40%→10%、气垫 30%→50%、空 10%→…）。
     * 产线选择还要看寻路是否过载（过载时改产海军泄压）。
     *
     * <p>注意 {@code numberOfWaterUnits}/{@code numberOfBuildings}/{@code numberOfAirUnits}
     * 在这个方法里被当作"这次尝试的结果计数器"随手自增，没有真实含义（反编译残留），保留原样。
     */
    /* JADX INFO: renamed from: v */
    public void tryBuildCombatUnits() {
        UnitMovementType chosenMovement;
        BaseUnit closestEnemy;
        int idleCombatUnits = countIdleCombatUnits();
        int buildingCap = 12;
        int productionTimerCap = 50;
        if (this.aiController.isInsaneDifficulty()) {
            productionTimerCap = 65;
            buildingCap = 16;
        }
        boolean rich = this.aiController.hasCredits(25000.0d);
        ArrayList candidates = new ArrayList();
        boolean attackBlocked = this.aiController.isAttackBlockedByConditions();
        boolean shouldLaunchAttack = this.aiController.shouldLaunchAttack();

        // 兵种比例：默认 陆40% / 气垫30% / 空30%，随进攻准备度调整
        float landChance = 0.4f;
        float hoverChance = 0.3f;
        if (!this.aiController.isReadyForAttack) {
            landChance = 0.1f;
            hoverChance = 0.5f;
        }
        if (!this.aiController.hasSufficientUnitsForAttack) {
            landChance = 0.2f;
            hoverChance = 0.1f;
        }
        float roll = Utility.randomFloatInRange(0.0f, 1.0f);
        if (roll < landChance) {
            chosenMovement = UnitMovementType.LAND;
        } else if (roll < landChance + hoverChance) {
            chosenMovement = UnitMovementType.HOVER;
        } else {
            chosenMovement = UnitMovementType.AIR;
        }

        if ((this.aiController.hasCredits(1300.0d) && this.reclaimScore >= 1.0f)
                || (this.aiController.hasCredits(300.0d) && this.reclaimScore >= 3.0f)) {
            // 寻路过载时改产海军（35% 概率）
            if (this.aiController.isPathfindingOverloaded() && this.aiController.buildingCount < buildingCap
                    && Utility.getRandomInt(100) < 35) {
                addRandomUnitTypesForBuild(candidates, this.aiController.seaUnitBuildStrategy, null, 2);
                if (rich) {
                    // 原版空块：富裕时的额外加成位置（保留以示此处曾有逻辑）
                }
            }
            if (idleCombatUnits < 3 && this.aiController.unitProductionTimer < productionTimerCap) {
                if (chosenMovement == UnitMovementType.LAND) {
                    addRandomUnitTypesForBuild(candidates, this.aiController.builderUnitBuildStrategy, null, 4);
                    if (rich) {
                    }
                } else if (chosenMovement == UnitMovementType.HOVER) {
                    addRandomUnitTypesForBuild(candidates, this.aiController.landUnitBuildStrategy, null, 4);
                    if (rich) {
                    }
                } else {
                    addRandomUnitTypesForBuild(candidates, this.aiController.airUnitBuildStrategy, null, 4);
                    if (rich) {
                    }
                }
            }
            // 防线尚未建立时补防空/侦察
            if (this.reclaimScore >= 1.0f && attackBlocked && this.lastTimeAttackedByEnemy == 0.0f) {
                int defenseCount = this.aiController.countUnitsForBuildStrategyWithFilter(
                        this.aiController.baseDefenseUnitBuildStrategy, UnitFilterMode.include);
                int defenseAndScoutCount = defenseCount + this.aiController.countUnitsForBuildStrategyWithFilter(
                        this.aiController.scoutUnitBuildStrategy, UnitFilterMode.include);
                int groupCount = this.aiController.countUnitsInGroups();
                if ((this.aiController.hasCredits(1700.0d) || groupCount > 10
                        || (this.aiController.attackCooldownTimer == 0 && groupCount >= 1 && defenseCount == 0))
                        && (defenseAndScoutCount < 3 || (groupCount > 20 && defenseAndScoutCount < 5))) {
                    if (shouldLaunchAttack && defenseAndScoutCount < 2) {
                        addRandomUnitTypesForBuild(candidates, this.aiController.antiNukeUnitBuildStrategy, null, 2);
                    } else {
                        addRandomUnitTypesForBuild(candidates, this.aiController.antiNukeUnitBuildStrategy, UnitMovementType.AIR, 2);
                    }
                }
            }
        }

        if (candidates.size() == 0) {
            this.numberOfWaterUnits++; // 无候选：占位计数（无实际含义）
        }
        while (candidates.size() != 0) {
            UnitType unitType = (UnitType) candidates.remove(candidates.size() - 1);
            BaseUnit representative = BaseUnit.findAttackDamageSource(unitType);
            boolean tryNow = true;
            // 受攻击时有 10% 概率跳过"打不到最近敌人"的兵种
            if (this.isUnderAttack && Utility.getRandomInt(100) < 10
                    && (closestEnemy = getClosestEnemyUnit()) != null
                    && !this.aiController.canUnitEngageTarget(representative, closestEnemy)) {
                this.numberOfWaterUnits++;
                tryNow = false;
            }
            if (tryNow) {
                if (buildUnit(unitType, false)) {
                    this.numberOfWaterUnits++;
                    this.aiController.buildPreferenceCache.invalidateUnitType(unitType);
                    this.reclaimScore -= 1.0f;
                    if (this.aiController.isNonCombatCustomUnit(representative)) {
                        // 非战斗单位（如工程车）造出后暂停攻击一阵
                        this.lastTimeAttackedByEnemy = 1000.0f;
                        this.aiController.attackCooldownTimer++;
                        return;
                    }
                    return;
                }
                this.numberOfBuildings++;
            }
        }
    }

    // ==================== 十四、外部通知 ====================

    /**
     * 工厂造出单位后由外部回调，记录"最后造出的是什么"，供收获机改目标比对。
     *
     * @param clearCustom 为 true 时清空自定义价格记录（常规单位）
     */
    /* JADX INFO: renamed from: a */
    public void recordBuiltFactoryUnit(OrderableUnit orderableUnit, UnitPrice unitPrice, boolean clearCustom) {
        this.lastBuiltFactoryType = orderableUnit.getUnitType();
        if (clearCustom) {
            this.lastBuiltFactoryCustomUnit = null;
            this.lastBuiltCustomUnit2 = null;
        } else {
            this.lastBuiltFactoryCustomUnit = unitPrice;
            this.lastBuiltCustomUnit2 = unitPrice.computeMissingPrice(orderableUnit);
        }
    }
}
