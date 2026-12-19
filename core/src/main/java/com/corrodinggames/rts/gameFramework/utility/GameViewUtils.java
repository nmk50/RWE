package com.corrodinggames.rts.gameFramework.utility;

import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.map.MapTile;
import com.corrodinggames.rts.game.map.TileMap;
import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.OrderableUnit;
import com.corrodinggames.rts.game.units.UnitMovementType;
import com.corrodinggames.rts.game.units.air.AirUnit;
import com.corrodinggames.rts.game.units.sea.WaterUnit;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.graphics.GamePaint;
import com.corrodinggames.rts.gameFramework.graphics.GraphicsEngine;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import com.corrodinggames.rts.gameFramework.pathfinding.PathEngine;
import com.corrodinggames.rts.gameFramework.pathfinding.PathCostMap;
import io.github.rwx.geometry.PointF;
import io.github.rwx.geometry.Rect;
import io.github.rwx.geometry.RectF;
import io.github.rwx.render.canvas.Paint;

import java.util.ArrayList;
import java.util.Iterator;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.utility.y */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/utility/y.class */
/**
 * 游戏内视图/交互的通用工具集合。
 *
 * <p>包含四类职责：
 * <ul>
 *   <li>选择圈、血条、科技等级等覆盖层绘制；</li>
 *   <li>世界坐标的地形/寻路命中测试（是否在地图内、是否悬崖/水面、路径是否连通）；</li>
 *   <li>调试矩形与文字的延时绘制队列；</li>
 *   <li>小型 Paint 缓存，避免每帧创建画笔。</li>
 * </ul>
 *
 * <p>方法名多为反编译保留的短名，通过参数区分重载；新增代码建议优先阅读
 * 每个重载的 Javadoc 再调用。所有方法依赖 {@link GameEngine} 单例，需在游戏线程使用。
 */
public final class GameViewUtils {
    /** 默认的红色描边调试画笔。 */
    static final Paint a = new Paint();
    /** 通用临时矩形（避免每帧分配）。 */
    static final RectF b = new RectF();
    /** 待绘制的调试项；由 {@link #a(float)} 递减生命周期。 */
    static ArrayList<DebugDrawItem> c = new ArrayList<>();
    static final Rect d;
    static final RectF e;
    /** 缓存耗尽时的共享回退画笔。 */
    static Paint f;
    /** 30 个常用颜色/样式的画笔缓存。 */
    static PaintCache[] g;
    /** 是否已经提示过缓存回退，避免刷屏日志。 */
    static boolean h;

    static {
        a.a(205, 255, 0, 0);
        a.a(Paint.Style.STROKE);
        d = new Rect();
        e = new RectF();
        f = new Paint();
        g = new PaintCache[30];
        h = false;
    }

    public static void drawRangeCircle(BaseUnit baseUnit, float f2) {
        drawRangeCircle(baseUnit, f2, false, false);
    }

    public static void drawRangeCircle(BaseUnit baseUnit, float f2, boolean z) {
        drawRangeCircle(baseUnit, f2, z, false);
    }

    public static boolean isSingleSelected(BaseUnit baseUnit) {
        GameEngine gameEngine = GameEngine.getInstance();
        if (baseUnit.isSelected && gameEngine.gameUI.getSelectedUnitCount() == 1 && !gameEngine.gameUI.interfaceRenderer.isSelecting) {
            return true;
        }
        return false;
    }

    public static void drawRangeCircle(BaseUnit baseUnit, float f2, boolean z, boolean z2) {
        GameEngine gameEngine = GameEngine.getInstance();
        if (isSingleSelected(baseUnit) || z) {
            float f3 = baseUnit.posX - gameEngine.viewpointXSnapped;
            float f4 = baseUnit.posY - gameEngine.viewpointYSnapped;
            Paint paint = BaseUnit.dg;
            if (z2) {
                paint = BaseUnit.dh;
            }
            gameEngine.renderGraphicsEngine.a(f3, f4, f2, paint);
        }
    }

    public static void drawColoredRangeCircle(BaseUnit baseUnit, float f2, int i, int i2, boolean z) {
        GameEngine gameEngine = GameEngine.getInstance();
        if ((baseUnit.isSelected && gameEngine.gameUI.getSelectedUnitCount() < 10) || z) {
            float f3 = baseUnit.posX - gameEngine.viewpointXSnapped;
            float f4 = baseUnit.posY - gameEngine.viewpointYSnapped;
            Paint paint = BaseUnit.dk;
            paint.b(i);
            paint.a(i2);
            gameEngine.renderGraphicsEngine.a(f3, f4, f2, paint);
        }
    }

    public static void drawSecondaryRangeCircle(BaseUnit baseUnit, float f2, boolean z) {
        drawRangeCircleWithPaint(baseUnit, f2, z, BaseUnit.di);
    }

    public static void drawRangeCircleWithPaint(BaseUnit baseUnit, float f2, boolean z, Paint paint) {
        GameEngine gameEngine = GameEngine.getInstance();
        if (isSingleSelected(baseUnit) || z) {
            gameEngine.renderGraphicsEngine.a(baseUnit.posX - gameEngine.viewpointXSnapped, baseUnit.posY - gameEngine.viewpointYSnapped, f2, paint);
        }
    }

    public static void drawRotatedTexture(Texture texture, float f2, float f3, float f4, float f5, float f6, Paint paint, int i, int i2, int i3) {
        GameEngine gameEngine = GameEngine.getInstance();
        int i4 = 0 + (i3 * i);
        d.a(i4, 0, i4 + i, 0 + i2);
        float f7 = f6 * 0.5f;
        float f8 = f3 - f4;
        float f9 = i * f7;
        float f10 = i2 * f7;
        e.a(f2 - f9, f8 - f10, f2 + f9, f8 + f10);
        GraphicsEngine graphicsEngine = gameEngine.renderGraphicsEngine;
        graphicsEngine.k();
        graphicsEngine.a(f5 + 90.0f, f2, f8);
        if (f6 != 1.0f) {
            graphicsEngine.a(f6, f6, f2, f8);
        }
        graphicsEngine.a(texture, d, e, paint);
        graphicsEngine.l();
    }

    public static boolean canLoadUnit(BaseUnit baseUnit, boolean z, boolean z2) {
        if (baseUnit.canTransportUnits() && z2) {
            return false;
        }
        if ((z && ((baseUnit instanceof AirUnit) || (baseUnit instanceof WaterUnit))) || baseUnit.isBuildingInstance()) {
            return false;
        }
        if ((z && (baseUnit.isWaterUnit() || baseUnit.isAirborne())) || baseUnit.usesCustomRendering() || baseUnit.transportContainer != null || baseUnit.parentEntity != null) {
            return false;
        }
        return true;
    }

    public static Paint createAntiAliasedPaint() {
        GamePaint gamePaint = new GamePaint();
        if (GameEngine.getInstance().settingsEngine.renderAntiAlias) {
            gamePaint.a(true);
            gamePaint.d(true);
            gamePaint.b(true);
        } else {
            gamePaint.a(false);
            gamePaint.d(false);
            gamePaint.b(false);
        }
        return gamePaint;
    }

    public static GamePaint createSimplePaint() {
        GamePaint gamePaint = new GamePaint();
        gamePaint.a(false);
        gamePaint.d(false);
        gamePaint.b(false);
        return gamePaint;
    }

    public static void drawTechLevelIcons(OrderableUnit orderableUnit) {
        if (!orderableUnit.isDead) {
            int techLevel = orderableUnit.getTechLevel();
            for (int i = 0; i < techLevel; i++) {
                drawTurret(orderableUnit, i);
            }
        }
    }

    public static void drawTurretEffect(OrderableUnit orderableUnit, Texture texture, float f2, int i) {
        if (!orderableUnit.isDead && f2 != 0.0f) {
            GameEngine gameEngine = GameEngine.getInstance();
            Vector3D vector3DD = orderableUnit.D(i);
            gameEngine.renderGraphicsEngine.k();
            gameEngine.renderGraphicsEngine.b(vector3DD.x - gameEngine.viewpointXSnapped, ((vector3DD.y - vector3DD.z) - orderableUnit.posZ) - gameEngine.viewpointYSnapped);
            gameEngine.renderGraphicsEngine.a(f2, f2);
            gameEngine.renderGraphicsEngine.a(texture, 0.0f, 0.0f, (Paint) null);
            gameEngine.renderGraphicsEngine.l();
        }
    }

    public static void drawTurret(OrderableUnit orderableUnit, int i) {
        Texture textureD = orderableUnit.getTurretTexture(i);
        if (textureD == null) {
            return;
        }
        float fP = orderableUnit.getTurretImageScale(i);
        Paint renderPaint = orderableUnit.getRenderPaint();
        GameEngine gameEngine = GameEngine.getInstance();
        Vector3D vector3DF = orderableUnit.F(i);
        float f2 = vector3DF.x - GameEngine.getInstance().viewpointXSnapped;
        float f3 = ((vector3DF.y - GameEngine.getInstance().viewpointYSnapped) - orderableUnit.posZ) - vector3DF.z;
        GraphicsEngine graphicsEngine = gameEngine.renderGraphicsEngine;
        graphicsEngine.k();
        if (fP != 1.0f) {
            graphicsEngine.a(fP, fP, f2, f3);
        }
        graphicsEngine.a(orderableUnit.movementLevels[i].targetX + 90.0f, f2, f3);
        graphicsEngine.b(textureD, (f2 - textureD.t) - orderableUnit.getTurretOffsetX(i), (f3 - textureD.u) - orderableUnit.getTurretOffsetY(i), renderPaint);
        graphicsEngine.l();
    }

    /** 该单位能否移动到指定世界坐标（按它的移动类型判断）。 */
    public static boolean canUnitMoveTo(BaseUnit unit, float worldX, float worldY) {
        return !isPositionBlocked(worldX, worldY, unit.getMovementType());
    }

    /** 指定移动类型在目标瓦片是否被阻挡。 */
    public static boolean isPositionBlocked(float worldX, float worldY, UnitMovementType movementType) {
        GameEngine gameEngine = GameEngine.getInstance();
        PathEngine pathEngine = gameEngine.pathfindingEngine;
        TileMap tileMap = gameEngine.tileMap;
        tileMap.setCursorTileIndexFromWorldPoint(worldX, worldY);
        return pathEngine.isTileBlockedForMovement(
                movementType, tileMap.cursorTileX, tileMap.cursorTileY);
    }

    /**
     * 目标瓦片所属的连通区域 id。
     * 返回 -3 表示该移动类型没有区域数据，-2 表示坐标越界。
     */
    public static short getRegionId(float worldX, float worldY, UnitMovementType movementType) {
        GameEngine gameEngine = GameEngine.getInstance();
        TileMap tileMap = gameEngine.tileMap;
        PathCostMap costMap = gameEngine.pathfindingEngine.getCostMap(movementType);
        if (costMap.g == null) {
            return (short) -3;
        }
        tileMap.setCursorTileIndexFromWorldPoint(worldX, worldY);
        int tileX = tileMap.cursorTileX;
        int tileY = tileMap.cursorTileY;
        if (!tileMap.isInBounds(tileX, tileY)) {
            return (short) -2;
        }
        return costMap.g[(tileX * costMap.height) + tileY];
    }

    /** 目标瓦片所属连通区域的单位数量；无效区域返回 0。 */
    public static int getRegionUnitCount(float worldX, float worldY, UnitMovementType movementType) {
        short groupId = getRegionId(worldX, worldY, movementType);
        if (groupId == -3 || groupId == -2 || groupId == -1 || groupId == 0) {
            return 0;
        }
        Integer groupSize = (Integer) GameEngine.getInstance().pathfindingEngine
                .getCostMap(movementType).h.get(Short.valueOf(groupId));
        if (groupSize == null) {
            GameEngine.logColored("Could not find groupSize for:" + ((int) groupId)
                    + " at X:" + worldX + " y:" + worldY);
            return 0;
        }
        return groupSize;
    }

    /** 世界坐标是否落在地图范围内（地图未加载时返回 false）。 */
    public static boolean isInMap(float worldX, float worldY) {
        TileMap tileMap = GameEngine.getInstance().tileMap;
        if (tileMap == null) {
            GameEngine.log("isInMap called without map loaded");
            return false;
        }
        return tileMap.isInBounds((int) (worldX * tileMap.tileScaleX), (int) (worldY * tileMap.tileScaleY));
    }

    /** 世界坐标所在的瓦片是否为悬崖（地图未加载时返回 false）。 */
    public static boolean isOverCliff(float worldX, float worldY) {
        GameEngine gameEngine = GameEngine.getInstance();
        TileMap tileMap = gameEngine.tileMap;
        if (tileMap == null) {
            GameEngine.log("isOverClift called without map loaded");
            return false;
        }
        return gameEngine.pathfindingEngine.isOverCliff(
                (int) (worldX * tileMap.tileScaleX), (int) (worldY * tileMap.tileScaleY));
    }

    /** 世界坐标所在的瓦片是否为水面（地图未加载时返回 false）。 */
    public static boolean isOverWater(float worldX, float worldY) {
        GameEngine gameEngine = GameEngine.getInstance();
        TileMap tileMap = gameEngine.tileMap;
        if (tileMap == null) {
            GameEngine.log("isOverWater called without map loaded");
            return false;
        }
        return gameEngine.pathfindingEngine.isWaterTile(
                (int) (worldX * tileMap.tileScaleX), (int) (worldY * tileMap.tileScaleY));
    }

    /** 世界坐标所在的瓦片是否为液体（水或岩浆）。 */
    public static boolean isOverLiquid(float worldX, float worldY) {
        GameEngine gameEngine = GameEngine.getInstance();
        TileMap tileMap = gameEngine.tileMap;
        if (tileMap == null) {
            GameEngine.log("isOverLiquid called without map loaded");
            return false;
        }
        MapTile tile = tileMap.getTileAtWorldPoint(worldX, worldY);
        if (tile == null) {
            return false;
        }
        return tile.isWater || tile.isLava
                || gameEngine.pathfindingEngine.isWaterTile(
                        (int) (worldX * tileMap.tileScaleX), (int) (worldY * tileMap.tileScaleY));
    }

    /** 按 RGBA 分量构造（并缓存）一支画笔。 */
    public static final Paint getCachedPaint(int red, int green, int blue, int alpha, Paint.Style style) {
        return getCachedPaint(Utility.packArgb(red, green, blue, alpha), style);
    }

    /**
     * 取指定颜色/样式的缓存画笔。
     * 缓存满 30 项后回退到共享画笔，并只记录一次警告。
     */
    public static final Paint getCachedPaint(int color, Paint.Style style) {
        for (int slot = 0; slot < g.length; slot++) {
            if (g[slot] == null) {
                PaintCache cache = new PaintCache(color, style);
                g[slot] = cache;
                return cache.paint;
            }
            PaintCache cache = g[slot];
            if (cache.color == color && cache.style == style) {
                return cache.paint;
            }
        }
        if (!h) {
            h = true;
            GameEngine.logColored("----- getCachingPaint --- Paint fallback was needed!!");
        }
        f.b(color);
        f.a(style);
        return f;
    }

    /** 推进调试绘制的剩余时间；delta 为 0 时用于暂停下的强制清理。 */
    public static void updateDebugDrawItems(float delta) {
        if (c.isEmpty()) {
            return;
        }
        Iterator<DebugDrawItem> iterator = c.iterator();
        while (iterator.hasNext()) {
            DebugDrawItem item = iterator.next();
            if (item.remainingTime <= 0.0f) {
                iterator.remove();
            } else {
                item.remainingTime -= delta;
                if (delta == 0.0f && item.remainingTime < 1.0f) {
                    item.remainingTime = -1.0f;
                }
            }
        }
    }

    /** 绘制所有未过期的调试矩形/文字；参数保留用于兼容旧调用，当前未使用。 */
    public static void drawDebugItems(float ignoredDelta) {
        if (c.isEmpty()) {
            return;
        }
        GameEngine gameEngine = GameEngine.getInstance();
        for (DebugDrawItem item : c) {
            float left = item.rect.a;
            float top = item.rect.b;
            float right = item.rect.c;
            float bottom = item.rect.d;
            if (item.d) {
                left -= gameEngine.viewpointXSnapped;
                top -= gameEngine.viewpointYSnapped;
                right -= gameEngine.viewpointXSnapped;
                bottom -= gameEngine.viewpointYSnapped;
            }
            if (item.isExpired) {
                gameEngine.renderGraphicsEngine.a(left, top, right, bottom, item.paint);
            } else {
                gameEngine.renderGraphicsEngine.a(item.rect, item.paint);
            }
            if (item.text != null) {
                gameEngine.renderGraphicsEngine.i();
                gameEngine.restoreZoomTransform();
                float textX = right;
                float textY = bottom;
                if (item.d) {
                    textX *= gameEngine.zoom;
                    textY *= gameEngine.zoom;
                }
                gameEngine.renderGraphicsEngine.a(item.text, textX, textY, item.paint);
                gameEngine.renderGraphicsEngine.j();
            }
        }
    }

    /**
     * 从 {@code startTimeMillis} 起、持续 {@code durationMillis} 的计时是否已结束。
     * 时钟回退超过 1 秒也视为结束，避免暂停/重连后计时卡死。
     */
    public static final boolean hasTimerElapsed(int startTimeMillis, int durationMillis) {
        int now = GameEngine.getInstance().gameTimeMillis;
        return startTimeMillis + durationMillis < now || now < startTimeMillis - 1000;
    }

    /** 当前时间是否仍落在 {@code [startTimeMillis, startTimeMillis + durationMillis]} 内。 */
    public static final boolean isWithinTimeWindow(int startTimeMillis, int durationMillis) {
        int now = GameEngine.getInstance().gameTimeMillis;
        return startTimeMillis >= 0
                && startTimeMillis + durationMillis >= now
                && startTimeMillis <= now;
    }

    /**
     * 起点与终点是否在同一连通区域内（空中/无移动类型视为永远可达）。
     * 两端都必须是有效、未阻挡且区域 id 相同的瓦片。
     */
    public static boolean isPathPossible(float startX, float startY, float endX, float endY, UnitMovementType movementType) {
        if (movementType == UnitMovementType.AIR || movementType == UnitMovementType.NONE) {
            return true;
        }
        short startGroup = getRegionId(startX, startY, movementType);
        short endGroup = getRegionId(endX, endY, movementType);
        if (startGroup == -3 || endGroup == -3) {
            String typeName = movementType == null ? "null" : movementType.name();
            GameEngine.logWarningAndStack("pathPossible: no isolatedGroups found! (" + typeName + ")");
        }
        return startGroup != -1 && endGroup != -1
                && startGroup != -2 && endGroup != -2
                && startGroup == endGroup;
    }

    /** 单位当前位置到目标世界坐标是否可达。 */
    public static boolean canUnitReach(BaseUnit unit, float worldX, float worldY) {
        return isPathPossible(unit.posX, unit.posY, worldX, worldY, unit.getMovementType());
    }

    /**
     * 寻找一个适合作为镜头焦点的队伍单位：优先建造单位，其次可攻击单位，最后任意存活单位；
     * 都没有时返回地图中心。结果写入 {@code outPoint}。
     */
    public static void findCameraFocusUnit(PlayerTeam team, PointF outPoint) {
        GameEngine gameEngine = GameEngine.getInstance();
        for (int pass = 0; pass <= 2; pass++) {
            for (BaseUnit unit : BaseUnit.getGlobalUnitList()) {
                if (unit.isDead || unit.team != team) {
                    continue;
                }
                if ((pass == 0 && unit.isBuilder) || (pass == 1 && unit.isTargetable) || pass == 2) {
                    outPoint.a(unit.posX, unit.posY);
                    return;
                }
            }
        }
        outPoint.a(gameEngine.tileMap.getWorldWidth() / 2.0f, gameEngine.tileMap.getWorldHeight() / 2.0f);
    }

    public static void unloadUnit(BaseUnit baseUnit, OrderableUnit orderableUnit) {
        baseUnit.transportContainer = null;
        if (baseUnit instanceof OrderableUnit) {
            OrderableUnit orderableUnit2 = (OrderableUnit) baseUnit;
            if (orderableUnit2.parentEntity == orderableUnit) {
                if (orderableUnit2.getAttachmentData() == null) {
                    GameEngine.log("Unload, attachment data is null");
                }
                orderableUnit2.detachFromParent();
            }
        }
    }
}
