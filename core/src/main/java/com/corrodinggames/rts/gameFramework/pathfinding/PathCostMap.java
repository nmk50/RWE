package com.corrodinggames.rts.gameFramework.pathfinding;

import com.corrodinggames.rts.game.map.MapLayer;
import com.corrodinggames.rts.game.map.MapTile;
import com.corrodinggames.rts.game.map.TileMap;
import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.OrderableUnit;
import com.corrodinggames.rts.game.units.Tree;
import com.corrodinggames.rts.game.units.UnitMovementType;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.PerformanceProfiler;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.pathfinding.PathEngine;
import com.corrodinggames.rts.gameFramework.utility.CircularDeque;
import com.corrodinggames.rts.gameFramework.utility.Log;
import com.corrodinggames.rts.gameFramework.utility.ShortPair;
import io.github.rwx.geometry.Point;
import io.github.rwx.geometry.Rect;

import java.util.HashMap;

/**
 * 一种移动类型的地图代价图，按格（{@code tileX * height + tileY}）存放四层信息：
 * <ul>
 *   <li>{@link #d} —— 静态地形阻挡/通行等级（{@code -1} = 不可通行），随地图重建；</li>
 *   <li>{@link #e} —— 动态单位占据（{@code -1} = 被挡住），每个区域周期性刷新；</li>
 *   <li>{@link #f} —— 单位周边的"避让"附加代价（0..127，越大越不想走）；</li>
 *   <li>{@link #j} —— 到最近阻挡格的切比雪夫距离（0 = 阻挡本身，1..4，4 表示足够远），
 *       用于让单位远离墙角，寻路器用它算 clearance 代价。</li>
 * </ul>
 * 另外 {@link #g}/{@link #h}/{@link #i} 记录"连通区域"编号、各区域大小与最大区域大小，
 * 用来判断两点是否可达，以及挑选出单位时的落点区域。
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.k.i */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/k/i.class */
public final class PathCostMap {

    /** 所属寻路引擎。 */
    private final PathEngine q;

    /** 本图对应的移动类型。 */
    public UnitMovementType a;

    public final int width;
    public final int height;

    /** 静态地形层：0 = 可通行，-1 = 阻挡，其余为地形的 movementBlockLevel。 */
    public byte[] d;

    /** 动态占据层：-1 = 有单位/建筑占位。 */
    public byte[] e;

    /** 避让代价层：靠近单位越近值越大。 */
    public byte[] f;

    /** 连通区域编号（0 = 未访问，-1 = 阻挡）。 */
    public short[] g;

    /** 区域编号 → 该区域格子数。 */
    public HashMap h;

    /** 已知最大区域大小。 */
    public int i;

    /** 到最近阻挡格的切比雪夫距离层（0..4）。 */
    public byte[] j;

    /** 因刷新过于频繁而跳过了 clearance 重建。 */
    public boolean m;

    /** 占据层需要整体重建（刷新被节流时置位）。 */
    public boolean o;

    /** 占据层的连续刷新计数，超过 50 就置 {@link #o}。 */
    public int p;

    /** 静态层最近一次因动态变化而刷新的 tick（-99 表示从未）。 */
    public int k = -99;

    /** clearance 层的连续刷新计数。 */
    public int l = 0;

    /** 世界坐标转格子的临时对象。 */
    Point n = new Point();

    /* JADX INFO: Access modifiers changed from: package-private */
    public PathCostMap(PathEngine pathEngine, UnitMovementType movementType, int width, int height) {
        this.width = width;
        this.height = height;
        this.q = pathEngine;
        this.a = movementType;
        this.d = new byte[width * height];
        this.q.u.add(this);
        this.q.v = (PathCostMap[]) this.q.u.toArray(new PathCostMap[0]);
        rebuildAll();
    }

    /** 完整重建：静态层 → 占据层 → 避让层。 */
    void rebuildAll() {
        rebuildTerrainLayer();
        rebuildOccupancyLayer(null);
        rebuildAvoidanceLayer();
    }

    /**
     * 重建 clearance 层 {@link #j}。
     * <p>
     * 传 null 表示全图重建；传单位表示只刷新该单位周边一小块。
     * 同一帧内被要求刷新超过 50 次时直接跳过，避免大量单位同屏时卡顿。
     */
    /* JADX INFO: Access modifiers changed from: package-private */
    public void rebuildClearance(OrderableUnit referenceUnit) {
        if (referenceUnit != null) {
            ++this.l;
            if (this.l > 50) {
                if (!this.m) {
                    GameEngine.log("buildAndReplaceClearanceCost being skipped");
                }
                this.m = true;
                return;
            }
        }

        if (referenceUnit != null) {
            this.refreshClearanceAroundUnit(referenceUnit);
            return;
        }

        // ---- 全图重建 ----
        long startTime = PerformanceProfiler.a();
        TileMap tileMap = this.q.tileMap;

        this.j = new byte[this.width * this.height];
        for (short tileX = 0; tileX < this.q.widthTiles; ++tileX) {
            for (short tileY = 0; tileY < this.q.heightTiles; ++tileY) {
                int index = (tileX * this.height) + tileY;
                boolean blocked = false;
                if (this.d[index] == -1) {
                    blocked = true;
                }
                if (this.e[index] == -1) {
                    blocked = true;
                }
                // 4 表示"足够远"，只有阻挡格本身（及随后被波及的邻格）会被改小
                this.j[index] = blocked ? (byte) 0 : (byte) 4;
            }
        }

        // 从每个阻挡格向外 7×7 扩散距离
        for (short tileX = 0; tileX < this.q.widthTiles; ++tileX) {
            for (short tileY = 0; tileY < this.q.heightTiles; ++tileY) {
                if (this.j[(tileX * this.height) + tileY] == 0) {
                    this.spreadClearance(tileMap, tileX, tileY, this.j);
                }
            }
        }

        // 地图外的边界同样视为阻挡，沿四条边补一圈
        for (short tileX = 0; tileX < this.q.widthTiles; ++tileX) {
            this.spreadClearance(tileMap, tileX, (short) (-1), this.j);
            this.spreadClearance(tileMap, tileX, (short) (this.q.heightTiles + 1), this.j);
        }
        for (short tileY = 0; tileY < this.q.heightTiles; ++tileY) {
            this.spreadClearance(tileMap, (short) (-1), tileY, this.j);
            this.spreadClearance(tileMap, (short) (this.q.widthTiles + 1), tileY, this.j);
        }

        double elapsedMs = PerformanceProfiler.a(startTime);
        if (elapsedMs > 30.0) {
            GameEngine.log("buildAndReplaceClearanceCostNew took:" + PerformanceProfiler.a(elapsedMs) + " for:" + this.a);
        }
    }

    /** 以 (tileX, tileY) 为中心 7×7 内用切比雪夫距离刷新 clearance。 */
    final void spreadClearance(TileMap tileMap, short tileX, short tileY, byte[] clearanceMap) {
        int startX = tileX - 3;
        int startY = tileY - 3;
        int endX = tileX + 3;
        int endY = tileY + 3;
        if (startX < 0) {
            startX = 0;
        }
        if (startY < 0) {
            startY = 0;
        }
        if (endX > tileMap.tileCountX - 1) {
            endX = tileMap.tileCountX - 1;
        }
        if (endY > tileMap.tileCountY - 1) {
            endY = tileMap.tileCountY - 1;
        }

        for (int x = startX; x <= endX; x++) {
            for (int y = startY; y <= endY; y++) {
                int index = (x * this.height) + y;
                byte currentDistance = clearanceMap[index];
                if (currentDistance != 0) {
                    int distance = Utility.chebyshevDistance((int) tileX, (int) tileY, x, y);
                    if (distance < currentDistance) {
                        clearanceMap[index] = (byte) distance;
                    }
                }
            }
        }
    }

    /**
     * 局部刷新：拷贝旧的 clearance 层，然后只重算单位周围（单位矩形各外扩 5 格）的那一块。
     */
    void refreshClearanceAroundUnit(OrderableUnit referenceUnit) {
        long startTime = 0L;
        if (referenceUnit == null) {
            startTime = PerformanceProfiler.a();
        }

        TileMap tileMap = this.q.tileMap;
        byte[] previousClearance = this.j;
        if (this.j == null) {
            // 还没有旧的 clearance 数据，退化成全图重建
            referenceUnit = null;
        }

        this.j = new byte[this.width * this.height];
        short startX = 0;
        short startY = 0;
        short endX = this.q.widthTiles;
        short endY = this.q.heightTiles;

        if (referenceUnit != null) {
            Utility.copyByteArray(previousClearance, this.j);
            tileMap.setCursorTileIndexFromWorldPoint(referenceUnit.posX, referenceUnit.posY);
            Rect bounds = referenceUnit.getFootprintBounds();
            short unitTileX = (short) tileMap.cursorTileX;
            short unitTileY = (short) tileMap.cursorTileY;
            startX = (short) (unitTileX - 5 + bounds.a);
            startY = (short) (unitTileY - 5 + bounds.b);
            endX = (short) (unitTileX + 5 + bounds.c);
            endY = (short) (unitTileY + 5 + bounds.d);
        }

        if (startX < 0) {
            startX = 0;
        }
        if (startY < 0) {
            startY = 0;
        }
        if (endX > this.q.widthTiles) {
            endX = this.q.widthTiles;
        }
        if (endY > this.q.heightTiles) {
            endY = this.q.heightTiles;
        }

        for (short tileX = startX; tileX < endX; ++tileX) {
            for (short tileY = startY; tileY < endY; ++tileY) {
                this.j[(tileX * this.height) + tileY] = this.computeTileClearance(tileMap, tileX, tileY);
            }
        }

        if (referenceUnit == null) {
            GameEngine.log("buildAndReplaceClearanceCost took:"
                    + PerformanceProfiler.a(PerformanceProfiler.a(startTime)) + " for:" + this.a);
        }
    }

    /**
     * 单格 clearance：阻挡格返回 0，否则取 7×7 邻域内到阻挡格/地图外的最近切比雪夫距离，
     * 上限 4（"足够远"）。
     */
    final byte computeTileClearance(TileMap tileMap, short tileX, short tileY) {
        if (this.d[(tileX * this.height) + tileY] == -1) {
            return (byte) 0;
        }
        int startY = tileY - 3;
        int endX = tileX + 3;
        int endY = tileY + 3;
        int nearestDistance = 4;

        for (int x = tileX - 3; x <= endX; x++) {
            for (int y = startY; y <= endY; y++) {
                boolean blocked = false;
                if (tileMap.isInBounds(x, y)) {
                    if (this.d[(x * this.height) + y] == -1) {
                        blocked = true;
                    }
                    if (this.e[(x * this.height) + y] == -1) {
                        blocked = true;
                    }
                } else {
                    blocked = true;
                }
                if (blocked) {
                    int distance = Utility.chebyshevDistance((int) tileX, (int) tileY, x, y);
                    if (distance < nearestDistance) {
                        nearestDistance = distance;
                    }
                }
            }
        }
        return (byte) nearestDistance;
    }

    /** 重建连通区域编号表 {@link #g}、区域大小表 {@link #h} 与最大区域大小 {@link #i}。 */
    /* JADX INFO: Access modifiers changed from: package-private */
    public void rebuildIsolatedGroups() {
        int mapWidth = this.width;
        int mapHeight = this.height;
        this.g = new short[mapWidth * mapHeight];
        this.h = new HashMap();

        short nextGroupId = 1;
        for (short tileX = 0; tileX < mapWidth; ++tileX) {
            for (short tileY = 0; tileY < mapHeight; ++tileY) {
                if (this.g[(tileX * mapHeight) + tileY] == 0) {
                    if (nextGroupId <= 0) {
                        Log.d("RustedWarfare", "warning buildIsolatedGroups looped, ending");
                        return;
                    }
                    int groupSize = this.floodFillGroup(tileX, tileY, nextGroupId);
                    if (groupSize > 0) {
                        this.h.put(nextGroupId, groupSize);
                        if (this.i < groupSize) {
                            this.i = groupSize;
                        }
                        ++nextGroupId;
                    }
                }
            }
        }
    }

    /**
     * 洪水填充（四邻域），把与 (startX, startY) 连通的格子标成 groupId，返回格子数。
     * 阻挡格标 -1 并返回 0。
     */
    int floodFillGroup(short startX, short startY, short groupId) {
        int mapHeight = this.height;
        TileMap tileMap = this.q.tileMap;
        short[] groupIds = this.g;
        byte[] terrainMap = this.d;

        if (terrainMap[(startX * mapHeight) + startY] == -1) {
            groupIds[(startX * mapHeight) + startY] = -1;
            return 0;
        }
        if (groupId == 0) {
            throw new RuntimeException("id cannot be 0 is will cause can endless loop");
        }

        int groupSize = 0;
        CircularDeque queue = new CircularDeque();
        queue.add(new ShortPair(startX, startY));

        while (!queue.isEmpty()) {
            ShortPair tile = (ShortPair) queue.a();
            short tileX = tile.x;
            short tileY = tile.y;
            if (tileMap.isInBounds((int) tileX, (int) tileY)) {
                int index = (tileX * mapHeight) + tileY;
                if (groupIds[index] == 0 && terrainMap[index] != -1) {
                    groupIds[index] = groupId;
                    groupSize++;
                    queue.add(new ShortPair((short) (tileX - 1), tileY));
                    queue.add(new ShortPair((short) (tileX + 1), tileY));
                    queue.add(new ShortPair(tileX, (short) (tileY - 1)));
                    queue.add(new ShortPair(tileX, (short) (tileY + 1)));
                }
            }
        }
        return groupSize;
    }

    /** 该移动类型是否需要地形代价（空中/无移动类型直接跳过所有计算）。 */
    boolean needsTerrainCost() {
        return (this.a.equals(UnitMovementType.AIR) || this.a.equals(UnitMovementType.NONE)) ? false : true;
    }

    /**
     * 地图校验和：按地形特征（水/悬崖/大型物体/岩浆/水桥）与坐标加权求和，
     * 用来判断换关时能否复用旧代价图。
     */
    public static int computeMapChecksum(TileMap tileMap) {
        MapLayer groundLayer = tileMap.groundLayer;
        int checksum = 0;
        for (int tileX = 0; tileX < groundLayer.widthTiles; tileX++) {
            for (int tileY = 0; tileY < groundLayer.heightTiles; tileY++) {
                MapTile tile = groundLayer.getTileAt(tileX, tileY);
                if (tile != null) {
                    checksum += (0 + (tile.isWater ? 1 : 0) + (tile.isCliff ? 2 : 0)
                            + (tile.hasLargeObject ? 4 : 0) + (tile.isLava ? 8 : 0)
                            + (tile.isWaterBridge ? 16 : 0)) * (tileX + tileY);
                }
            }
        }
        return checksum;
    }

    /**
     * 构建静态地形层 {@link #d}：先按移动类型筛掉不可通行地形，再叠加
     * pathing override 层与 ground overlay 层（覆盖层的可通行性优先）。
     */
    void rebuildTerrainLayer() {
        TileMap tileMap = this.q.tileMap;
        byte[] terrainMap = this.d;
        short[] tileIds = tileMap.groundLayer.getTileIds();
        MapTile[] uniqueTiles = tileMap.uniqueTiles;
        UnitMovementType movementType = this.a;
        int mapWidth = this.width;
        int mapHeight = this.height;

        if (!needsTerrainCost()) {
            return;
        }

        // 三种"跨界"能力：水上、悬崖、大型物体
        boolean canCrossWater = movementType.equals(UnitMovementType.WATER)
                || movementType.equals(UnitMovementType.HOVER)
                || movementType.equals(UnitMovementType.OVER_CLIFF_WATER);
        boolean canCrossCliff = movementType.equals(UnitMovementType.HOVER)
                || movementType.equals(UnitMovementType.OVER_CLIFF)
                || movementType.equals(UnitMovementType.OVER_CLIFF_WATER);
        boolean canCrossLargeObject = movementType.equals(UnitMovementType.OVER_CLIFF)
                || movementType.equals(UnitMovementType.OVER_CLIFF_WATER);

        for (int tileX = 0; tileX < mapWidth; tileX++) {
            for (int tileY = 0; tileY < mapHeight; tileY++) {
                int index = (tileX * mapHeight) + tileY;
                terrainMap[index] = 0;

                MapTile tile = uniqueTiles[tileIds[index]];
                if (tile != null) {
                    if (tile.isWater && !canCrossWater) {
                        terrainMap[index] = -1;
                    }
                    if (tile.isCliff && !canCrossCliff) {
                        terrainMap[index] = -1;
                    }
                    if (tile.hasLargeObject && !canCrossLargeObject) {
                        terrainMap[index] = -1;
                    }
                    if (tile.isLava) {
                        terrainMap[index] = -1;
                    }
                    // 水上单位只能走水面或水桥
                    if (movementType == UnitMovementType.WATER && !tile.isWater && !tile.isWaterBridge) {
                        terrainMap[index] = -1;
                    }
                }

                // pathing override 层（用于地图作者覆盖自动寻路结果）
                MapTile overrideTile = tileMap.getPathingOverrideTileAt(tileX, tileY);
                if (overrideTile != null) {
                    if (movementType == UnitMovementType.LAND && overrideTile.isResourcePool) {
                        terrainMap[index] = -1;
                    }
                    if (overrideTile.hasLargeObject && !canCrossLargeObject) {
                        terrainMap[index] = -1;
                    }
                    if (terrainMap[index] == 0) {
                        terrainMap[index] = overrideTile.movementBlockLevel;
                    }
                }

                if (tile != null && terrainMap[index] == 0) {
                    terrainMap[index] = tile.movementBlockLevel;
                }
            }
        }

        // ground overlay 层（如桥、装饰）完全覆盖底层地图结果
        if (tileMap.groundOverlayLayer != null) {
            for (int tileX = 0; tileX < mapWidth; tileX++) {
                for (int tileY = 0; tileY < mapHeight; tileY++) {
                    MapTile overlayTile = tileMap.groundOverlayLayer.getTileAt(tileX, tileY);
                    if (overlayTile != null) {
                        int index = (tileX * mapHeight) + tileY;
                        terrainMap[index] = 0;
                        if (overlayTile.isWater && !canCrossWater) {
                            terrainMap[index] = -1;
                        }
                        if (overlayTile.isCliff && !canCrossCliff) {
                            terrainMap[index] = -1;
                        }
                        if (overlayTile.hasLargeObject && !canCrossLargeObject) {
                            terrainMap[index] = -1;
                        }
                        // 覆盖层上的岩浆一律不可通行（原版条件写成 isLava && 0 == 0）
                        if (overlayTile.isLava && 0 == 0) {
                            terrainMap[index] = -1;
                        }
                        if (terrainMap[index] == 0) {
                            terrainMap[index] = overlayTile.movementBlockLevel;
                        }
                        if (movementType == UnitMovementType.WATER && !overlayTile.isWater && !overlayTile.isWaterBridge) {
                            terrainMap[index] = -1;
                        }
                    }
                }
            }
        }
    }

    /**
     * 构建动态占据层 {@link #e}：把所有存活单位（可阻挡移动的）覆盖到的格子标 -1。
     * 建筑类型用"建造占地矩形"，其他单位用自身碰撞矩形。
     */
    public void rebuildOccupancyLayer(OrderableUnit unitContext) {
        if (unitContext != null) {
            this.p++;
            if (this.p > 50) {
                this.o = true;
                return;
            }
        }
        this.e = new byte[this.width * this.height];
        byte[] occupancyMap = this.e;
        if (this.a.equals(UnitMovementType.AIR)) {
            return;
        }

        TileMap tileMap = this.q.tileMap;
        BaseUnit[] allUnits = BaseUnit.bE.a();
        int unitCount = BaseUnit.bE.size();

        for (int unitIndex = 0; unitIndex < unitCount; unitIndex++) {
            BaseUnit unit = allUnits[unitIndex];
            if (unit.isBuildingInstance() && !unit.isDead) {
                Point tilePoint = unit.a(tileMap, this.n);
                int centerTileX = tilePoint.worldX;
                int centerTileY = tilePoint.worldY;
                Rect bounds = this.a.equals(UnitMovementType.BUILDING) ? unit.getFootprintSize() : unit.getFootprintBounds();

                for (int tileX = centerTileX + bounds.a; tileX <= centerTileX + bounds.c; tileX++) {
                    for (int tileY = centerTileY + bounds.b; tileY <= centerTileY + bounds.d; tileY++) {
                        if (tileMap.isInBounds(tileX, tileY)) {
                            occupancyMap[(tileX * this.height) + tileY] = -1;
                        }
                    }
                }
            }
        }
    }

    /**
     * 构建避让代价层 {@link #f}：静止的非树木单位在周围 0~2 格内叠加代价，
     * 越靠近中心代价越高（6 与 6/3），让寻路结果绕开单位队伍。
     */
    public void rebuildAvoidanceLayer() {
        int mapHeight = this.height;
        this.f = new byte[this.width * mapHeight];
        if (this.a.equals(UnitMovementType.AIR)) {
            return;
        }

        TileMap tileMap = this.q.tileMap;
        int halfTileWorldSizeX = tileMap.halfTileWorldSizeX;
        int halfTileWorldSizeY = tileMap.halfTileWorldSizeY;
        BaseUnit[] allUnits = BaseUnit.bE.a();

        for (int unitIndex = 0; unitIndex < BaseUnit.bE.size(); unitIndex++) {
            BaseUnit unit = allUnits[unitIndex];
            // 只处理静止、非树木、未被运输类单位
            if (unit.isAlive && !unit.isBuildingInstance() && !unit.isMoving && !(unit instanceof Tree)
                    && !unit.isDead && !unit.isFlying() && unit.transportContainer == null && !unit.isSubmerged()) {

                int radiusTiles = 2;
                tileMap.setCursorTileIndexFromWorldPoint(unit.posX, unit.posY);
                int centerTileX = tileMap.cursorTileX;
                int centerTileY = tileMap.cursorTileY;

                float innerRadius = unit.radius + 5.0f;
                float outerRadius = unit.radius + 10.0f;
                if (outerRadius < 10.0f) {
                    radiusTiles = 0;
                } else if (outerRadius < 20.0f) {
                    radiusTiles = 1;
                }

                for (int tileX = centerTileX - radiusTiles; tileX <= centerTileX + radiusTiles; ++tileX) {
                    for (int tileY = centerTileY - radiusTiles; tileY <= centerTileY + radiusTiles; ++tileY) {
                        if (tileMap.isInBounds(tileX, tileY)) {
                            tileMap.setCursorTileIndexFromTileIndex(tileX, tileY);
                            // 注意：这里用 cursorTileX/Y（世界坐标）加半格偏移，与格子索引混用是原版遗留写法
                            float distanceSq = Utility.distanceSq((float) (tileMap.cursorTileX + halfTileWorldSizeX),
                                    (float) (tileMap.cursorTileY + halfTileWorldSizeY), unit.posX, unit.posY);
                            byte cost = 6;
                            int index = (tileX * mapHeight) + tileY;
                            if (distanceSq < innerRadius * innerRadius) {
                                this.f[index] += cost;
                            } else if (distanceSq < outerRadius * outerRadius) {
                                this.f[index] += (byte) (cost * 0.333);
                            }
                            // 字节溢出后回绕成正数
                            if (this.f[index] < -1) {
                                this.f[index] = 127;
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * 节流后的补偿刷新：若之前因调用过密跳过了重建，这里把挂起的重建补做一次。
     *
     * @param refresh true 表示本轮允许刷新（由调用方的快/慢路径决定）
     */
    public void applyDeferredRefresh(boolean refresh) {
        if (!refresh) {
            return;
        }
        if (this.m) {
            this.l = 0;
            this.m = false;
            rebuildOccupancyLayer(null);
            if (this.j != null) {
                rebuildClearance((OrderableUnit) null);
            }
        }
        this.l = 0;
    }
}
