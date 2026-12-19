package com.corrodinggames.rts.gameFramework.path;

import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.map.MapLayer;
import com.corrodinggames.rts.game.map.TileMap;
import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.OrderableUnit;
import com.corrodinggames.rts.game.units.UnitMovementType;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.pathfinding.DynamicUnitPath;
import com.corrodinggames.rts.gameFramework.pathfinding.Path;
import com.corrodinggames.rts.gameFramework.pathfinding.PathCostMap;
import com.corrodinggames.rts.gameFramework.pathfinding.PathSolver;
import io.github.rwx.geometry.Rect;
import io.github.rwx.render.canvas.Paint;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;

/**
 * 寻路引擎：持有地图的若干张"代价图"，调度 {@link PathSolver} 求解路径，并管理路径的时间预算。
 * <p>
 * 每张 {@link PathCostMap} 对应一种移动类型，按 {@code 单位类型 × 地形/建筑} 预计算格子代价。
 * 只有静态代价随地图变化；动态代价（单位堵塞）由 {@link #a(OrderableUnit)} 在每个区域内周期性重算。
 * <p>
 * 求路径分两条路：
 * <ul>
 *   <li>同步（{@link #a(Path, boolean, boolean)} 且关闭 {@link #n}）—— 立即占用调用线程求解；</li>
 *   <li>异步 —— 放进 {@link #J} 队列，由空闲的 {@link PathSolver} 线程逐个取走。</li>
 * </ul>
 * 路径带有时间预算 {@code remainingTimeMs}，超出即被判超时（{@code isTimedOut}），
 * 由 {@link #d(float)} 决定是继续等待还是同步补算。
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.k.l */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/k/l.class */
public final class PathEngine {

    // ------------------------------------------------------------------
    // 一、调试与运行开关（沿用原版混淆名，外部仍按名访问）
    // ------------------------------------------------------------------

    /** 保留字段，无引用。 */
    public static final boolean a = false;

    /** 路径阻塞时是否输出诊断日志。 */
    static boolean b;

    /** 保留字段，无引用。 */
    static boolean c;

    /** 启用"路径可视化"调试分支。 */
    static boolean d;

    /** 当前被选中的可视化路径（调试用）。 */
    public static DynamicUnitPath e;

    /** 启用代价图叠加渲染。 */
    static boolean f;

    /** 保留字段，无引用。 */
    static boolean g;

    /** 保留字段，无引用。 */
    static boolean h;

    /** 保留字段（原值 20）。 */
    static int i;

    /** 记录最近超时的路径，便于事后查看。 */
    static boolean j;

    /** {@link #j} 开启时保存最近 10 条超时路径。 */
    static ArrayList<Path> k;

    /** 保留字段，无引用。 */
    public static boolean l;

    /** 保留字段，无引用。 */
    public static final boolean m;

    static {
        b = !GameEngine.isGameBeta;
        c = false;
        d = false;
        f = false;
        g = false;
        h = false;
        i = 20;
        j = false;
        k = new ArrayList();
        l = false;
        m = false;
    }

    // ------------------------------------------------------------------
    // 二、地图与代价图
    // ------------------------------------------------------------------

    /** 当前绑定的地图。 */
    public TileMap tileMap;

    /** 地图校验和，用于在换关时判断能否复用已有代价图。 */
    int mapSignature;

    public short widthTiles;
    public short heightTiles;

    /** 不移动的物体使用的代价图。 */
    public PathCostMap noneCostMap;
    /** 陆地单位。 */
    public PathCostMap landCostMap;
    /** 建筑（用于放置判定）。 */
    public PathCostMap buildingCostMap;
    /** 注意：字段名为 air，实际类型是 WATER —— 水上单位。 */
    public PathCostMap airCostMap;

    /**
     * 后面四个字段沿用混淆名，含义按初始化顺序固定：
     * B = AIR，C = HOVER，D = OVER_CLIFF，E = OVER_CLIFF_WATER。
     */
    public PathCostMap B;
    public PathCostMap C;
    public PathCostMap D;
    public PathCostMap E;

    /** 是否启用异步求解（false 时全部同步阻塞）。 */
    public boolean n = true;

    /** 主求解器（同步路径使用）。 */
    PathSolver o = new PathSolver(this);

    /** 引擎是否在运行（false 时拒绝新路径）。 */
    boolean p = true;

    /** 当前区域内的所有动态代价图。 */
    public ArrayList u = new ArrayList();

    /** 按移动类型登记的代价图（供 {@link #a(UnitMovementType)} 查找）。 */
    public PathCostMap[] v = new PathCostMap[0];

    /** 调试绘制用的画笔。 */
    public Paint w = new Paint();
    Paint F = new Paint();

    /** 同步等待求解结果用的锁。 */
    public Object G = new Object();

    /** 尚未完成、需要继续推进的路径（每帧扣减预算）。 */
    LinkedList<Path> I = new LinkedList();

    /** 等待空闲求解器的路径队列。 */
    LinkedList<Path> J = new LinkedList();

    /** 保护 {@link #J} 的锁。 */
    Object K = new Object();

    /** 全部求解器（通常 1~2 个，按 CPU 核数决定）。 */
    ArrayList<PathSolver> H = new ArrayList();

    // ------------------------------------------------------------------
    // 三、查询
    // ------------------------------------------------------------------

    /** 按移动类型查找代价图；未登记返回 null。 */
    public PathCostMap getCostMap(UnitMovementType movementType) {
        for (PathCostMap costMap : this.v) {
            if (costMap.a == movementType) {
                return costMap;
            }
        }
        return null;
    }

    /** 该格是否不可通行（含"不可建造/不可站"标记）。 */
    public boolean isTileBlockedForMovement(UnitMovementType movementType, int tileX, int tileY) {
        return isTileBlocked(getCostMap(movementType), tileX, tileY);
    }

    /** 该格是否被单位占据（忽略"不可站"标记）。 */
    public boolean isTileOccupied(UnitMovementType movementType, int tileX, int tileY) {
        return isTileBlocked(getCostMap(movementType), tileX, tileY, true);
    }

    public boolean isTileBlocked(PathCostMap costMap, int tileX, int tileY) {
        return isTileBlocked(costMap, tileX, tileY, false);
    }

    /**
     * 格子阻挡判定。
     *
     * @param ignorePlacementOnly true 时不再检查 {@code e}（"仅不可放置"）标记
     */
    public boolean isTileBlocked(PathCostMap costMap, int tileX, int tileY, boolean ignorePlacementOnly) {
        if (!this.tileMap.isInBounds(tileX, tileY)) {
            return true;
        }
        // 空中单位忽略一切地面阻挡
        if (costMap.a == UnitMovementType.AIR) {
            return false;
        }
        int index = (tileX * this.heightTiles) + tileY;
        if ((!ignorePlacementOnly && costMap.e[index] == -1) || costMap.d[index] == -1 || costMap.f[index] == -1) {
            return true;
        }
        return false;
    }

    /**
     * 格子综合代价：地形代价 + 单位堵塞代价 + 危险/其他代价 ×10；不可通行返回 -1。
     */
    public final int getTileCost(PathCostMap costMap, int tileX, int tileY) {
        if (!this.tileMap.isInBounds(tileX, tileY)) {
            return -1;
        }
        if (costMap.a == UnitMovementType.AIR) {
            return 0;
        }
        int index = (tileX * this.heightTiles) + tileY;
        if (costMap.d[index] == -1 || costMap.e[index] == -1 || costMap.f[index] == -1) {
            return -1;
        }
        return costMap.d[index] + costMap.e[index] + (costMap.f[index] * 10);
    }

    /** 读取原始附加代价数组；空中单位恒为 4，缺数组返回 -1。 */
    public final int getRawExtraCost(PathCostMap costMap, int tileX, int tileY) {
        if (!this.tileMap.isInBounds(tileX, tileY)) {
            return -1;
        }
        if (costMap.a == UnitMovementType.AIR) {
            return 4;
        }
        if (costMap.j == null) {
            return -1;
        }
        return costMap.j[(tileX * this.heightTiles) + tileY];
    }

    /** 水面判定：对 OVER_CLIFF 不可通行但对 WATER 可通行时为 true。 */
    public boolean isWaterTile(int tileX, int tileY) {
        if (!this.tileMap.isInBounds(tileX, tileY)) {
            return true;
        }
        int index = (tileX * this.heightTiles) + tileY;
        if (this.D.d[index] != -1 || this.airCostMap.d[index] == -1) {
            return false;
        }
        return true;
    }

    /** 悬崖判定：对 HOVER 不可通行但对 OVER_CLIFF_WATER 可通行时为 true。 */
    public boolean isOverCliff(int tileX, int tileY) {
        if (!this.tileMap.isInBounds(tileX, tileY)) {
            return true;
        }
        int index = (tileX * this.heightTiles) + tileY;
        if (this.C.d[index] != -1 || this.E.d[index] == -1) {
            return false;
        }
        return true;
    }

    // ------------------------------------------------------------------
    // 四、地图初始化
    // ------------------------------------------------------------------

    /**
     * 绑定地图并（重新）构建全部代价图。
     *
     * @param reuseExistingCosts 若地图尺寸与校验和都未变，只是记录日志保留旧代价图
     *                           —— 原版此处有一个空分支，代价图仍会被整体重建
     */
    public synchronized void setupMap(TileMap newTileMap, boolean reuseExistingCosts) {
        solvePendingPaths();
        GameEngine.log("PathEngine: Setting up map costs");

        boolean canKeepExisting = false;
        if (reuseExistingCosts && this.tileMap != null && this.tileMap == newTileMap
                && this.widthTiles == newTileMap.groundLayer.widthTiles
                && this.heightTiles == newTileMap.groundLayer.heightTiles) {
            if (this.mapSignature == PathCostMap.computeMapChecksum(newTileMap)) {
                GameEngine.log("PathEngine: Keeping existing map costs");
                canKeepExisting = true;
            } else {
                GameEngine.log("PathEngine: Error: Map checksum does not match!!!");
            }
        }
        // 历史遗留：canKeepExisting 从未改变下面的重建流程
        if (canKeepExisting) {
        }

        this.tileMap = newTileMap;
        this.mapSignature = PathCostMap.computeMapChecksum(newTileMap);
        this.widthTiles = (short) newTileMap.groundLayer.widthTiles;
        this.heightTiles = (short) newTileMap.groundLayer.heightTiles;

        e = null;
        this.u.clear();
        this.v = new PathCostMap[0];

        // 每种移动类型一张代价图；带 rebuildIsolatedGroups()/rebuildClearance(null) 的三张是"动态"图（会被单位逐帧刷新）
        this.noneCostMap = new PathCostMap(this, UnitMovementType.NONE, this.widthTiles, this.heightTiles);

        this.landCostMap = new PathCostMap(this, UnitMovementType.LAND, this.widthTiles, this.heightTiles);
        this.landCostMap.rebuildIsolatedGroups();
        this.landCostMap.rebuildClearance((OrderableUnit) null);

        this.buildingCostMap = new PathCostMap(this, UnitMovementType.BUILDING, this.widthTiles, this.heightTiles);

        // 字段名是 air，类型却是 WATER（历史命名错误）
        this.airCostMap = new PathCostMap(this, UnitMovementType.WATER, this.widthTiles, this.heightTiles);
        this.airCostMap.rebuildIsolatedGroups();
        this.airCostMap.rebuildClearance((OrderableUnit) null);

        this.B = new PathCostMap(this, UnitMovementType.AIR, this.widthTiles, this.heightTiles);

        this.C = new PathCostMap(this, UnitMovementType.HOVER, this.widthTiles, this.heightTiles);
        this.C.rebuildIsolatedGroups();
        this.C.rebuildClearance((OrderableUnit) null);

        this.D = new PathCostMap(this, UnitMovementType.OVER_CLIFF, this.widthTiles, this.heightTiles);
        this.D.rebuildIsolatedGroups();
        this.D.rebuildClearance((OrderableUnit) null);

        this.E = new PathCostMap(this, UnitMovementType.OVER_CLIFF_WATER, this.widthTiles, this.heightTiles);
        this.E.rebuildIsolatedGroups();
        this.E.rebuildClearance((OrderableUnit) null);

        Iterator<PathSolver> solverIterator = this.H.iterator();
        while (solverIterator.hasNext()) {
            solverIterator.next().setupMap(newTileMap);
        }
        this.o.setupMap(newTileMap);
        GameEngine.log("PathEngine: Ready");
    }

    // ------------------------------------------------------------------
    // 五、代价图叠加渲染（调试）
    // ------------------------------------------------------------------

    /**
     * 在可视区域绘制陆地代价图：R = 地形代价，G = 堵塞代价，B = 附加代价，
     * 未被使用的格画成 255（纯色）。
     */
    public void drawCostMapOverlay() {
        int redChannel;
        int greenChannel;
        int blueChannel;
        GameEngine gameEngine = GameEngine.getInstance();
        PathCostMap costMap = this.landCostMap;
        Rect tileRect = new Rect();
        float viewX = gameEngine.viewpointXSnapped;
        float viewY = gameEngine.viewpointYSnapped;
        float viewWidth = gameEngine.visibleWorldWidth;
        float viewHeight = gameEngine.visibleWorldHeight;
        MapLayer groundLayer = gameEngine.tileMap.groundLayer;

        // 可视范围转成格子范围，各向外扩 1 格
        int startTileX = (int) ((viewX * this.tileMap.tileScaleX) - 1.0f);
        if (startTileX < 0) {
            startTileX = 0;
        }
        int startTileY = (int) ((viewY * this.tileMap.tileScaleY) - 1.0f);
        if (startTileY < 0) {
            startTileY = 0;
        }
        int endTileX = (int) (((viewX + viewWidth) * this.tileMap.tileScaleX) + 1.0f);
        if (endTileX > this.widthTiles - 1) {
            endTileX = this.widthTiles - 1;
        }
        int endTileY = (int) (((viewY + viewHeight) * this.tileMap.tileScaleY) + 1.0f);
        if (endTileY > this.heightTiles - 1) {
            endTileY = this.heightTiles - 1;
        }

        for (int tileX = startTileX; tileX < endTileX + 1; tileX++) {
            for (int tileY = startTileY; tileY < endTileY + 1; tileY++) {
                if (groundLayer.getTileAt(tileX, tileY) != null) {
                    int worldX = tileX * this.tileMap.tileWorldSizeX;
                    int worldY = tileY * this.tileMap.tileWorldSizeY;
                    tileRect.a(worldX, worldY, worldX + this.tileMap.tileWorldSizeX, worldY + this.tileMap.tileWorldSizeY);
                    tileRect.a((int) (-viewX), (int) (-viewY));

                    // 选中框起点所在的格子用文字标出附加值
                    boolean isSelectionTile = tileRect.b(
                            (int) (gameEngine.gameUI.selectionBoxStartX / gameEngine.zoom),
                            (int) (gameEngine.gameUI.selectionBoxStartY / gameEngine.zoom));

                    if (!g || isSelectionTile) {
                        int index = (tileX * this.heightTiles) + tileY;
                        byte terrainCost = costMap.d[index];
                        byte blockageCost = costMap.e[index];
                        int extraCost = costMap.f[index];

                        if (terrainCost == -1) {
                            redChannel = 255;
                        } else {
                            redChannel = terrainCost * 2;
                        }
                        if (blockageCost == -1) {
                            greenChannel = 255;
                        } else {
                            greenChannel = blockageCost * 2;
                        }
                        if (extraCost == -1) {
                            blueChannel = 255;
                        } else {
                            if (extraCost != 0) {
                                extraCost += 30;
                            }
                            blueChannel = extraCost * 2;
                        }

                        this.F.a(128, redChannel, greenChannel, blueChannel);
                        gameEngine.renderGraphicsEngine.b(tileRect, this.F);
                        if (isSelectionTile && costMap.f != null) {
                            gameEngine.renderGraphicsEngine.a("o:" + ((int) costMap.f[index]),
                                    tileRect.d(), tileRect.e(), gameEngine.loadingPaint);
                        }
                    }
                }
            }
        }
    }

    /** 根据当前视野内单位重算动态代价图（按队伍）。 */
    public void updateDynamicCosts(OrderableUnit referenceUnit) {
        if (referenceUnit != null) {
            PlayerTeam.broadcastUnitBuilt(referenceUnit);
        }
        for (PathCostMap costMap : this.v) {
            costMap.rebuildOccupancyLayer(referenceUnit);
        }
        this.landCostMap.rebuildClearance(referenceUnit);
        this.C.rebuildClearance(referenceUnit);
        this.D.rebuildClearance(referenceUnit);
        this.E.rebuildClearance(referenceUnit);
    }

    /** 清空所有代价图的动态部分。 */
    public void clearDynamicCosts() {
        for (PathCostMap costMap : this.v) {
            costMap.rebuildAvoidanceLayer();
        }
    }

    /** 按 CPU 核数创建求解器（至少 1 个，多核时 2 个）。 */
    public PathEngine() {
        this.H.add(new PathSolver(this));
        int cpuCoreCount = Utility.getCpuCoreCount();
        if (cpuCoreCount > 1) {
            GameEngine.log("PathEngine", "We have " + cpuCoreCount + " cores, creating extra solvers");
            this.H.add(new PathSolver(this));
        } else {
            GameEngine.log("PathEngine", "We only have one core, using single solver");
        }
        Iterator<PathSolver> solverIterator = this.H.iterator();
        while (solverIterator.hasNext()) {
            solverIterator.next().startWorkerThread();
        }
    }

    // ------------------------------------------------------------------
    // 六、待完成路径的生命周期
    // ------------------------------------------------------------------

    /** 放弃所有待完成路径（标记 {@code w = true} 即"已取消"）。 */
    public void cancelPendingPaths() {
        Iterator<Path> iterator = this.I.iterator();
        while (iterator.hasNext()) {
            iterator.next().w = true;
        }
        this.I.clear();
        clearQueue();
    }

    /** 立即（阻塞）求解所有待完成路径，然后清空。 */
    public void solvePendingPaths() {
        Iterator<Path> iterator = this.I.iterator();
        while (iterator.hasNext()) {
            waitForPath(iterator.next());
        }
        this.I.clear();
        clearQueue();
    }

    /**
     * 按需刷新一张动态代价图。
     *
     * @param force true 用于快速路径（阈值 30 tick），false 用于常规路径（阈值 50 tick）
     */
    public void refreshCostMapIfNeeded(PathCostMap costMap, boolean force) {
        GameEngine gameEngine = GameEngine.getInstance();
        if (!force) {
            if (costMap.k + 50 < gameEngine.currentTick) {
                costMap.k = gameEngine.currentTick - 40;
                costMap.rebuildAvoidanceLayer();
            }
            costMap.applyDeferredRefresh(force);
            return;
        }
        if (costMap.k + 30 < gameEngine.currentTick) {
            costMap.k = gameEngine.currentTick;
            costMap.rebuildAvoidanceLayer();
        }
        costMap.applyDeferredRefresh(force);
    }

    /** 创建路径对象：需要动态跟随单位的用 {@link DynamicUnitPath}。 */
    public Path createPath(boolean forUnit) {
        Path path;
        if (OrderableUnit.L) {
            path = new DynamicUnitPath(this, forUnit);
        } else {
            path = new Path(this, forUnit);
        }
        return path;
    }

    public void submitPath(Path path, boolean forUnit) {
        submitPath(path, forUnit, false);
    }

    /**
     * 提交一条路径。
     * <p>
     * 时间预算按起点到终点的切比雪夫距离分档（越远给越多），
     * 单人/回放模式再放宽到 180/360ms；低优先级路径预算翻倍并额外 +50ms。
     *
     * @param forceSync 即使启用了异步求解也立即同步算完
     */
    public void submitPath(Path path, boolean forUnit, boolean forceSync) {
        if (!this.p) {
            GameEngine.log("PathEngine", "Cannot start new path, not running");
            return;
        }
        GameEngine gameEngine = GameEngine.getInstance();

        // 先确保该移动类型的动态代价是最新的
        refreshCostMapIfNeeded(getCostMap(path.movementType), forUnit);

        path.e();
        path.remainingTimeMs = 300.0f;

        int deltaX = Utility.abs(path.startTileX - path.endTileX);
        int deltaY = Utility.abs(path.startTileY - path.endTileY);
        if (deltaX < 15 && deltaY < 15) {
            path.remainingTimeMs = 12.0f;
        } else if (deltaX < 50 && deltaY < 50) {
            path.remainingTimeMs = 16.0f;
        } else if (deltaX < 200 && deltaY < 200) {
            path.remainingTimeMs = 24.0f;
        } else if (deltaX < 400 && deltaY < 400) {
            path.remainingTimeMs = 50.0f;
        } else if (deltaX < 1000 && deltaY < 1000) {
            path.remainingTimeMs = 100.0f;
        } else if (deltaX < 2000 && deltaY < 2000) {
            path.remainingTimeMs = 200.0f;
        }

        // 离线/回放没有网络抖动，预算可以更宽松
        if (!gameEngine.networkEngine.networkGameActive && !gameEngine.replayEngine.isActive()) {
            if (deltaX < 1000 && deltaY < 1000) {
                path.remainingTimeMs = 180.0f;
            } else {
                path.remainingTimeMs = 360.0f;
            }
        }

        if (path.isLowPriority) {
            path.remainingTimeMs *= 2.0f;
            path.remainingTimeMs += 50.0f;
        }
        path.allowedDelayMs = path.remainingTimeMs;

        if (!this.n || forceSync) {
            // 同步：用主求解器当场算完
            this.o.submitPath(path);
            this.o.solveCurrentPath();
            this.I.add(path);
        } else {
            // 异步：先排队，等空闲求解器
            enqueuePath(path);
            this.I.add(path);
        }
    }

    /** 每帧推进异步求解（把排队路径分配给空闲求解器）。 */
    public void update(float deltaTime) {
        dispatchQueuedPaths();
    }

    /** 重置动态代价图后推进求解。 */
    public void resetAndUpdate(float deltaTime) {
        for (PathCostMap costMap : this.v) {
            costMap.p = 0;
            if (costMap.o) {
                costMap.o = false;
                costMap.rebuildOccupancyLayer(null);
            }
        }
        dispatchQueuedPaths();
        updateUnfinishedPaths(deltaTime);
    }

    /** 调试：可视化被选中单位的路径，以及代价图叠加。 */
    public void drawDebugVisuals(float deltaTime) {
        if (j) {
            for (Path path : k) {
                path.h();
                path.g();
            }
        }
        if (d) {
            boolean handled = false;
            GameEngine gameEngine = GameEngine.getInstance();
            if (gameEngine.gameUI.selectedUnitsList.b > 0) {
                BaseUnit selectedUnit = gameEngine.gameUI.selectedUnitsList.get(0);
                if (selectedUnit instanceof OrderableUnit) {
                    OrderableUnit orderableUnit = (OrderableUnit) selectedUnit;
                    if (orderableUnit.pathPositionProvider != null) {
                        orderableUnit.pathPositionProvider.d(orderableUnit);
                        handled = false;
                    }
                }
            }
            // 历史遗留：handled 之后没有分支
            if (handled) {
            }
        }
        if (f) {
            drawCostMapOverlay();
        }
        if (h) {
        }
    }

    /** 是否存在已超时且仍未解出的路径。 */
    public boolean hasTimedOutPaths() {
        for (Path path : this.I) {
            if (path.remainingTimeMs <= 0.0f && !path.c()) {
                return true;
            }
        }
        return false;
    }

    /** 超时路径的调试摘要。 */
    public String describeTimedOutPaths() {
        String sample = null;
        int timedOutCount = 0;
        for (Path path : this.I) {
            if (path.remainingTimeMs <= 0.0f && !path.c()) {
                if (sample == null) {
                    sample = "[distance:" + Utility.distance(path.startTileX, path.startTileY, path.endTileX, path.endTileY)
                            + ", allowedDelay:" + path.allowedDelayMs + " lowPriority:" + path.isLowPriority + "]";
                }
                timedOutCount++;
            }
        }
        String summary = "(total:" + timedOutCount + ") ";
        if (sample != null) {
            summary = summary + sample;
        }
        return summary;
    }

    /**
     * 扣减预算并淘汰超时路径：超时后仍未解出的会同步补算一次；
     * 已解出（或被取消）的从待完成列表移除。
     */
    private void updateUnfinishedPaths(float deltaTime) {
        Iterator<Path> iterator = this.I.iterator();
        while (iterator.hasNext()) {
            Path path = iterator.next();
            if (path.remainingTimeMs <= 0.0f) {
                path.remainingTimeMs = 0.0f;
                path.isTimedOut = true;
                if (j) {
                    k.add(path);
                    if (k.size() > 10) {
                        k.remove(0);
                    }
                }
                if (!path.c()) {
                    if (GameEngine.getInstance().isInNetworkOrReplay()) {
                        GameEngine.log("PathEngine",
                                "updateUnfinishedPaths: path wasn't solved, isGoingToBlockThisFrame did not protect");
                    }
                    waitForPath(path);
                }
                if (path.c()) {
                    iterator.remove();
                }
            } else {
                path.remainingTimeMs -= deltaTime;
            }
        }
    }

    /** 从队列里取"最紧急"（剩余预算最少）的路径。 */
    private Path pollMostUrgentPath() {
        Path bestPath = null;
        for (Path candidate : this.J) {
            if (bestPath == null || bestPath.remainingTimeMs > candidate.remainingTimeMs) {
                bestPath = candidate;
            }
        }
        if (bestPath == null) {
            throw new RuntimeException("Failed to find any paths");
        }
        if (!this.J.remove(bestPath)) {
            throw new RuntimeException("Failed remove found path");
        }
        return bestPath;
    }

    /** 放入等待队列。 */
    private void enqueuePath(Path path) {
        synchronized (this.K) {
            this.J.add(path);
        }
    }

    /** 清空等待队列。 */
    private void clearQueue() {
        synchronized (this.K) {
            this.J.clear();
        }
    }

    /** 把排队路径尽可能多地分派给空闲求解器。 */
    private void dispatchQueuedPaths() {
        PathSolver pathSolver;
        LinkedList<Path> queue = this.J;
        if (queue.size() > 0) {
            synchronized (this.K) {
                while (queue.size() > 0 && (pathSolver = findIdleSolver()) != null) {
                    Path path = pollMostUrgentPath();
                    if (!path.isSolved) {
                        solvePathLocked(pathSolver, path);
                    }
                }
            }
        }
    }

    /** 找一个空闲的求解器；全部忙碌返回 null。 */
    private PathSolver findIdleSolver() {
        for (PathSolver pathSolver : this.H) {
            if (pathSolver.s) {
                return pathSolver;
            }
        }
        return null;
    }

    /**
     * 阻塞等待路径解出：先确保它已被某个求解器接手，再在锁上轮询直到
     * {@code path.c()}（已解出或被取消）为真。等待超过一次超时周期会打印诊断日志。
     */
    public void waitForPath(Path path) {
        PathSolver pathSolver;
        if (!path.isSolved) {
            while (true) {
                synchronized (this.G) {
                    pathSolver = findIdleSolver();
                    if (pathSolver != null) {
                        break;
                    } else {
                        try {
                            this.G.wait(2000L);
                        } catch (InterruptedException ignored) {
                        }
                    }
                }
            }
            solvePathLocked(pathSolver, path);
        }

        boolean waited = false;
        long waitStartMs = GameEngine.getCurrentTimeMillis();
        while (true) {
            synchronized (this.G) {
                if (path.c()) {
                    break;
                }
                waited = true;
                dispatchQueuedPaths();
                try {
                    this.G.wait(2000L);
                } catch (InterruptedException ignored) {
                }
            }
            if (!waited && b) {
                GameEngine.log("PathEngine", "We were blocked path(" + path.pathId + ") for:"
                        + (GameEngine.getCurrentTimeMillis() - waitStartMs));
                return;
            }
        }
        // 历史遗留空分支
        if (!waited) {
        }
    }

    /** 在路径对象自身上加锁后求解，避免与读取线程竞争。 */
    private void solvePathLocked(PathSolver pathSolver, Path path) {
        synchronized (path) {
            if (!path.isSolved) {
                pathSolver.submitPath(path);
                pathSolver.wakeWorker();
            }
        }
    }
}
