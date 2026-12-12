package com.corrodinggames.rts.gameFramework.effects;

import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.map.TileMap;
import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.OrderableUnit;
import com.corrodinggames.rts.game.units.UnitType;
import com.corrodinggames.rts.game.units.UnitTypeEnum;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.graphics.GamePaint;
import com.corrodinggames.rts.gameFramework.utility.TransactionalArrayList;
import io.github.rwx.geometry.Point;
import io.github.rwx.geometry.Rect;
import io.github.rwx.geometry.RectF;
import io.github.rwx.render.canvas.Paint;

import java.util.Iterator;

/**
 * 建造预览：玩家在建造模式下看到的"半透明蓝图"。
 * <p>
 * 两种存在形态：
 * <ul>
 *   <li><b>建造预览</b>（{@code isBuilding}）—— 由工程单位的生产队列驱动：显示地基框线、
 *       由暗到亮的淡入动画，并与队列取消/目标失效联动；</li>
 *   <li><b>吸附预览</b>（{@code !isBuilding}）—— 依附在已存在的单位上，仅当该单位对本地玩家不可见时显示。</li>
 * </ul>
 * 所有实例登记在 {@link #activePreviews}，由渲染阶段统一 update / draw；
 * 蓝图的"占位判定"（是否可以在这里建造）也由这里的静态方法提供，供单位寻路与放置校验复用。
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.d.a */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/d/a.class */
public class BuildPreview {

    // ------------------------------------------------------------------
    // 一、生命周期与状态
    // ------------------------------------------------------------------

    /** 有效帧计时器，按整数帧累加（每 6 帧做一次队列/合法性检查）。 */
    /* JADX INFO: renamed from: a */
    float timer;

    /** 存活时长（秒），超过 180 秒后即使仍合法也允许被清理。 */
    /* JADX INFO: renamed from: b */
    float lifeTimer;

    /** 标记待移除；实际移除在下一帧的 {@link #updateAll(float)} 尾部统一执行。 */
    /* JADX INFO: renamed from: c */
    public boolean isDead;

    /** 曾经在工程单位的目标点附近存在过（用于区分"刚放下"与"已被取消"）。 */
    /* JADX INFO: renamed from: p */
    boolean wasEverPlaceable = false;

    /** 强制绘制：未用过 {@code wasEverPlaceable} 时反而跳过绘制（供外部临时抑制）。 */
    /* JADX INFO: renamed from: q */
    public boolean forceDraw = false;

    /** 仍然可见于小地图。 */
    /* JADX INFO: renamed from: u */
    public boolean isVisibleOnMinimap;

    // ------------------------------------------------------------------
    // 二、建造目标
    // ------------------------------------------------------------------

    /** 要建造的单位类型。 */
    /* JADX INFO: renamed from: d */
    public UnitType unitType;

    /** 蓝图所属队伍（用于渲染与占位判定）。 */
    /* JADX INFO: renamed from: e */
    public PlayerTeam team;

    /** 实际执行放置的队伍（可能与 team 不同，例如观战视角）。 */
    /* JADX INFO: renamed from: j */
    public PlayerTeam placingTeam;

    /** 世界坐标。 */
    /* JADX INFO: renamed from: g */
    public float worldX;
    /* JADX INFO: renamed from: h */
    public float worldY;

    /** 是否在小地图上给出坐标（{@link #gridX}/{@link #gridY} 有效）。 */
    /* JADX INFO: renamed from: k */
    public boolean hasMinimapPosition;

    /** 小地图格坐标。 */
    /* JADX INFO: renamed from: l */
    public int gridX;
    /* JADX INFO: renamed from: m */
    public int gridY;

    /** 是否为"建造预览"；false 表示吸附在单位上的预览。 */
    /* JADX INFO: renamed from: n */
    public boolean isBuilding;

    /** 发起建造的工程单位。 */
    /* JADX INFO: renamed from: o */
    public OrderableUnit builder;

    /** 对应的生产队列条目 id，用于与队列取消/重排关联。 */
    /* JADX INFO: renamed from: r */
    public int buildQueueId;

    /** 预览用的单位等级（外观随等级变化）。 */
    /* JADX INFO: renamed from: f */
    public int previewUnitLevel = 1;

    /** 吸附形态绑定的既有单位。 */
    /* JADX INFO: renamed from: v */
    public BaseUnit attachedUnit;

    // ------------------------------------------------------------------
    // 三、动画
    // ------------------------------------------------------------------

    /** 淡入进度 0..1，驱动地基框线的展开与透明度。 */
    /* JADX INFO: renamed from: s */
    public float fadeInProgress;

    /** 淡入速度（每秒进度）。 */
    /* JADX INFO: renamed from: t */
    public float fadeInSpeed = 0.04f;

    /** 是否显示地基标记（false 时只画单位本体）。 */
    /* JADX INFO: renamed from: i */
    public boolean showFoundation;

    // ------------------------------------------------------------------
    // 四、静态表与共享资源
    // ------------------------------------------------------------------

    /** 全部活跃预览；使用事务式列表以支持遍历中安全移除。 */
    /* JADX INFO: renamed from: w */
    public static TransactionalArrayList<BuildPreview> activePreviews = new TransactionalArrayList();

    /** 复用点/矩形，避免每帧分配。 */
    /* JADX INFO: renamed from: x */
    static Point tempPoint = new Point();
    /* JADX INFO: renamed from: y */
    static RectF tempRectF = new RectF();
    /* JADX INFO: renamed from: z */
    static RectF tempRectF2 = new RectF();
    /* JADX INFO: renamed from: A */
    static RectF tempRectF3 = new RectF();
    /* JADX INFO: renamed from: E */
    static RectF tempRectF4 = new RectF();

    /** 地基框线画笔：激活态（亮蓝）与未激活态（暗蓝）。 */
    /* JADX INFO: renamed from: C */
    static Paint foundationPaint = new GamePaint();
    /* JADX INFO: renamed from: D */
    static Paint foundationPaintInactive;

    /** 绘制实例自身的画笔。 */
    /* JADX INFO: renamed from: B */
    Paint paint = new Paint();

    public BuildPreview() {
        // 构造即入表；a() 提交本次事务（把新增项并入底层数组）
        activePreviews.add(this);
        activePreviews.commit();
    }

    static {
        foundationPaint.a(90, 0, 0, 255);
        foundationPaint.a(Paint.Style.STROKE);
        foundationPaint.a(2.0f);

        foundationPaintInactive = new GamePaint();
        foundationPaintInactive.a(40, 0, 0, 255);
        foundationPaintInactive.a(Paint.Style.STROKE);
        foundationPaintInactive.a(2.0f);
    }

    /** 清空全部预览（读档/重开）。 */
    /* JADX INFO: renamed from: a */
    public static void clearAll() {
        activePreviews.clear();
    }

    /** 推进全部预览，并在末尾统一提交移除操作。 */
    /* JADX INFO: renamed from: a */
    public static void updateAll(float delta) {
        Iterator<BuildPreview> iterator = activePreviews.iterator();
        while (iterator.hasNext()) {
            iterator.next().update(delta);
        }
        activePreviews.commit();
    }

    /** 绘制全部预览（使用事务列表的快照数组，避免绘制期间结构变化）。 */
    /* JADX INFO: renamed from: b */
    public static void drawAll(float delta) {
        Object[] snapshot = activePreviews.backingArray();
        int count = activePreviews.size();
        for (int index = 0; index < count; index++) {
            ((BuildPreview) snapshot[index]).draw(delta);
        }
    }

    // ------------------------------------------------------------------
    // 五、占位查询（供寻路/放置校验调用）
    // ------------------------------------------------------------------

    /**
     * 指定地块是否被某支队伍的建造蓝图覆盖。
     *
     * @param queueId 只匹配该队列条目；-1 表示不限制
     */
    /* JADX INFO: renamed from: a */
    public static boolean isTileOverBlueprint(PlayerTeam playerTeam, int tileX, int tileY, int queueId) {
        GameEngine gameEngine = GameEngine.getInstance();
        gameEngine.tileMap.setCursorTileIndexFromTileIndex(tileX, tileY);
        float tileCenterX = gameEngine.tileMap.cursorTileX + gameEngine.tileMap.halfTileWorldSizeX;
        float tileCenterY = gameEngine.tileMap.cursorTileY + gameEngine.tileMap.halfTileWorldSizeY;
        tempRectF.a(tileCenterX, tileCenterY, tileCenterX + 1.0f, tileCenterY + 1.0f);
        return isRectOverBlueprint(playerTeam, tempRectF, queueId);
    }

    /** 单位包围盒是否与某支队伍的建造蓝图相交。 */
    /* JADX INFO: renamed from: a */
    public static boolean isUnitOverBlueprint(PlayerTeam playerTeam, OrderableUnit unit, int queueId) {
        tempRectF = unit.a(GameEngine.getInstance().tileMap, tempRectF);
        return isRectOverBlueprint(playerTeam, tempRectF, queueId);
    }

    /** 两个单位的包围盒是否相交（不管队伍）。 */
    /* JADX INFO: renamed from: a */
    public static boolean doUnitsOverlap(OrderableUnit unitA, OrderableUnit unitB) {
        TileMap tileMap = GameEngine.getInstance().tileMap;
        tempRectF = unitA.a(tileMap, tempRectF);
        tempRectF2 = unitB.a(tileMap, tempRectF2);
        return Utility.rectanglesOverlap(tempRectF, tempRectF2);
    }

    /**
     * 给定矩形是否与某支队伍的建造蓝图相交。
     * <p>
     * 通过把共享的原型单位临时放到蓝图坐标上来取包围盒，避免为预览单独构建幽灵单位。
     */
    /* JADX INFO: renamed from: a */
    public static boolean isRectOverBlueprint(PlayerTeam playerTeam, RectF rect, int queueId) {
        TileMap tileMap = GameEngine.getInstance().tileMap;
        RectF footprint = tempRectF3;

        for (BuildPreview preview : activePreviews) {
            if (preview.placingTeam != playerTeam || !preview.isBuilding) {
                continue;
            }
            if (queueId != -1 && queueId != preview.buildQueueId) {
                continue;
            }
            BaseUnit sharedPrototype = BaseUnit.findTurretPosition(preview.unitType);
            if (sharedPrototype == null) {
                GameEngine.log("isTileRectOverBlueprint: Failed to get shared unit for: " + preview.unitType);
                continue;
            }
            sharedPrototype.posX = preview.worldX;
            sharedPrototype.posY = preview.worldY;
            footprint = sharedPrototype.a(tileMap, footprint);
            if (Utility.rectanglesOverlap(footprint, rect)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 找到离某点最近、且仍在建造中的蓝图（半径取该单位半径 +1，且不小于 20）。
     *
     * @return 命中的预览；没有则返回 null
     */
    /* JADX INFO: renamed from: a */
    public static BuildPreview findClosestPreview(PlayerTeam playerTeam, float worldX, float worldY) {
        for (BuildPreview preview : activePreviews) {
            if (preview.placingTeam != playerTeam || !preview.isBuilding) {
                continue;
            }
            float distanceSq = Utility.distanceSq(preview.worldX, preview.worldY, worldX, worldY);
            float searchRadius = BaseUnit.findTurretPosition(preview.unitType).radius + 1.0f;
            if (searchRadius < 20.0f) {
                searchRadius = 20.0f;
            }
            if (distanceSq < searchRadius * searchRadius) {
                return preview;
            }
        }
        return null;
    }

    // ------------------------------------------------------------------
    // 六、合法性
    // ------------------------------------------------------------------

    /**
     * 当前预览是否仍然有意义。
     * <p>
     * 建造形态：工程单位必须存活且该位置允许建造；
     * 吸附形态：只在绑定单位对本地玩家不可见时保留。
     */
    /* JADX INFO: renamed from: b */
    public boolean isValid() {
        if (this.isBuilding) {
            if (this.builder == null || this.builder.isDead
                    || !UnitTypeEnum.canPlaceUnit(this.unitType, this.worldX, this.worldY, 0.0f, 0.0f, this.team)) {
                return false;
            }
            return true;
        }
        if (this.attachedUnit == null || this.attachedUnit.isVisibleToLocalPlayer()) {
            return false;
        }
        return true;
    }

    // ------------------------------------------------------------------
    // 七、每帧更新
    // ------------------------------------------------------------------

    /**
     * 推进淡入与失效判定。
     * <p>
     * 建造形态每 6 帧检查一次工程单位的目标点：曾经出现过目标点后又消失、
     * 或存活超过 180 秒、或位置失效，都会让预览标记为死亡；
     * 吸附形态每 2 帧检查一次即可。
     */
    /* JADX INFO: renamed from: c */
    public void update(float delta) {
        this.timer += 1.0f;
        this.lifeTimer += delta;
        boolean shouldRemove = false;

        this.fadeInProgress = Utility.moveTowardsZero(this.fadeInProgress, this.fadeInSpeed * delta);

        if (this.isBuilding) {
            if (this.timer > 6.0f) {
                this.timer = 0.0f;
                boolean hasWaypointNear = this.builder.hasBuildWaypointNear(this.unitType, this.worldX, this.worldY);
                if (!this.wasEverPlaceable && hasWaypointNear) {
                    this.wasEverPlaceable = true;
                }
                // 目标点消失后（或超时）就回收，避免幽灵蓝图长期残留
                if (!hasWaypointNear && (this.wasEverPlaceable || this.lifeTimer > 180.0f)) {
                    shouldRemove = true;
                }
                if (!isValid()) {
                    shouldRemove = true;
                }
            }
        } else if (this.timer > 2.0f && !isValid()) {
            shouldRemove = true;
        }

        if (shouldRemove) {
            this.isDead = true;
            activePreviews.queueRemove(this);
        }
    }

    // ------------------------------------------------------------------
    // 八、绘制
    // ------------------------------------------------------------------

    /**
     * 绘制蓝图：地基框线（建造形态 + 淡入未完成时）+ 半透明单位本体。
     */
    /* JADX INFO: renamed from: d */
    public void draw(float delta) {
        GameEngine gameEngine = GameEngine.getInstance();

        // 阶段 1：只画给放置者本人，且必须在可视范围内
        if (gameEngine.playerTeam != this.placingTeam
                || !gameEngine.bufferedVisibleWorldRectF.b(this.worldX, this.worldY)) {
            return;
        }
        if (this.forceDraw && !this.wasEverPlaceable) {
            return;
        }

        // 阶段 2：绘制模式标记
        float fadeAmount = 0.0f;
        float drawX = this.worldX;
        float drawY = this.worldY;
        boolean previewOnly = false;
        boolean isBuildMode = false;
        if (this.isBuilding) {
            isBuildMode = true;
        } else {
            previewOnly = true;
        }
        boolean drawFoundationless = true;
        if (this.showFoundation) {
            drawFoundationless = false;
        }

        // 阶段 3：淡入曲线（0 → 1，用 1-cos 缓动）
        if (isBuildMode) {
            float progress = this.fadeInProgress;
            if (progress <= 0.0f) {
                fadeAmount = 0.0f;
            } else if (this.fadeInProgress < 1.0f) {
                fadeAmount = 1.0f - Utility.fastCos(progress * 90.0f);
            } else {
                fadeAmount = 1.0f;
            }
        }

        // 阶段 4：地基框线（把单位占地矩形放大、按淡入进度向外扩张后描边）
        if (isBuildMode && this.fadeInProgress < 1.0f) {
            BaseUnit prototype = BaseUnit.getPrototypeForUnitType(this.unitType);
            Rect footprintTiles;
            if (prototype != null && prototype.isBuildingInstance() && (footprintTiles = prototype.getFootprintSize()) != null) {
                tempRectF4.a(footprintTiles);
                tempRectF4.b *= gameEngine.tileMap.tileWorldSizeY;
                tempRectF4.d *= gameEngine.tileMap.tileWorldSizeY;
                tempRectF4.a *= gameEngine.tileMap.tileWorldSizeX;
                tempRectF4.c *= gameEngine.tileMap.tileWorldSizeX;
                tempRectF4.a(
                        -(prototype.getTileOffsetX() - gameEngine.tileMap.halfTileWorldSizeX),
                        -(prototype.getTileOffsetY() - gameEngine.tileMap.halfTileWorldSizeY));
                Utility.grow(tempRectF4, (gameEngine.tileMap.halfTileWorldSizeX - 3) + (fadeAmount * 5.0f));
                tempRectF4.a(this.worldX - gameEngine.viewpointXSnapped, (this.worldY - gameEngine.viewpointYSnapped) - 0.0f);

                float bracketOverhang = 3.0f + (fadeAmount * 7.0f);
                Paint framePaint = foundationPaint;
                if (this.fadeInProgress <= 0.0f) {
                    framePaint = foundationPaintInactive;
                }
                // 画四条向外伸出的"角标"横竖线
                gameEngine.renderGraphicsEngine.a(tempRectF4.a - bracketOverhang, tempRectF4.b, tempRectF4.c + bracketOverhang, tempRectF4.b, framePaint);
                gameEngine.renderGraphicsEngine.a(tempRectF4.a - bracketOverhang, tempRectF4.d, tempRectF4.c + bracketOverhang, tempRectF4.d, framePaint);
                gameEngine.renderGraphicsEngine.a(tempRectF4.a, tempRectF4.b - bracketOverhang, tempRectF4.a, tempRectF4.d + bracketOverhang, framePaint);
                gameEngine.renderGraphicsEngine.a(tempRectF4.c, tempRectF4.b - bracketOverhang, tempRectF4.c, tempRectF4.d + bracketOverhang, framePaint);
            }
        }

        // 阶段 5：单位本体（建造形态随淡入略微上浮）
        float verticalOffset = 0.0f;
        if (isBuildMode) {
            verticalOffset = 0.0f - (10.0f * fadeAmount);
        }
        UnitTypeEnum.drawUnitWithBoolean(
                this.unitType,
                drawX,
                drawY + verticalOffset,
                0.0f,
                0.0f,
                this.team,
                1.0f,
                500.0f,
                previewOnly,
                isBuildMode,
                this.previewUnitLevel,
                drawFoundationless,
                null);
    }
}
