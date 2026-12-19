package com.corrodinggames.rts.game.units.buildings;

import com.corrodinggames.rts.R;
import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.map.MapTile;
import com.corrodinggames.rts.game.map.TileMap;
import com.corrodinggames.rts.game.units.*;
import com.corrodinggames.rts.game.units.custom.PlacementRules;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.effects.BuildPreview;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import com.corrodinggames.rts.gameFramework.network.GameInputStream;
import com.corrodinggames.rts.gameFramework.network.GameOutputStream;
import io.github.rwx.geometry.Rect;
import io.github.rwx.geometry.RectF;
import io.github.rwx.render.canvas.ArgbColor;
import io.github.rwx.render.canvas.BlendColorFilter;
import io.github.rwx.render.canvas.Paint;

import java.io.IOException;

/**
 * 建筑类单位基类。
 *
 * <p>建筑不可移动（{@link #I()} 返回 false），死亡时播放大型爆炸，
 * 未完工的建筑只会留下小爆炸。放置合法性由静态方法按格子逐个校验。</p>
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.d.d */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/d/d.class */
public abstract class BaseBuilding extends OrderableUnit {

    // ---- 绘制资源 ----
    /* JADX INFO: renamed from: m */
    Texture overlayTexture;

    /* JADX INFO: renamed from: n */
    public Rect buildingTargetRect;

    /* JADX INFO: renamed from: o */
    public Rect buildingVelocityRect;

    /* JADX INFO: renamed from: p */
    public static Texture buildingIconTexture = null;

    /* JADX INFO: renamed from: q */
    public static Texture[] teamColoredIconTextures = new Texture[10];

    // ---- 动画状态 ----
    /* JADX INFO: renamed from: r */
    int buildingAnimationState;

    /* JADX INFO: renamed from: s */
    int currentAnimationFrame;

    /**
     * 建筑是否处于“激活”外观（由子类覆盖，默认否）。
     */
    /* JADX INFO: renamed from: ds */
    public boolean isBuildingActive() {
        return false;
    }

    @Override
    // com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.PositionedObject, com.corrodinggames.rts.gameFramework.GameObject, com.corrodinggames.rts.gameFramework.Serializable
    public void a(GameOutputStream gameOutputStream) throws IOException {
        gameOutputStream.writeInt(this.buildingAnimationState);
        super.a(gameOutputStream);
    }

    @Override
    // com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.PositionedObject, com.corrodinggames.rts.gameFramework.GameObject
    public void a(GameInputStream gameInputStream) throws IOException {
        // 协议 15 起才同步建筑动画状态。
        if (gameInputStream.getProtocolVersion() >= 15) {
            setBuildingAnimationState(gameInputStream.readInt());
        }
        super.a(gameInputStream);
    }

    /**
     * 用临时建筑实例模拟落位，判断该世界坐标能否放置建筑。
     */
    /* JADX INFO: renamed from: a */
    public static boolean canBuildingBePlacedAt(UnitType unitType, float worldX, float worldY, PlayerTeam playerTeam) {
        GameEngine gameEngine = GameEngine.getInstance();
        OrderableUnit ghostBuilding = (OrderableUnit) BaseUnit.findTurretPosition(unitType);
        gameEngine.tileMap.updateCursorTileIndexFromWorldPoint(worldX, worldY);
        ghostBuilding.posX = gameEngine.tileMap.cursorTileX + ghostBuilding.getTileOffsetX();
        // 注意：与原实现一致，Y 方向也使用 X 偏移。
        ghostBuilding.posY = gameEngine.tileMap.cursorTileY + ghostBuilding.getTileOffsetX();
        ghostBuilding.setUnitTeam(playerTeam);
        return ghostBuilding.canPlaceAtCurrentPosition((PlayerTeam) null);
    }

    /* JADX INFO: renamed from: R */
    public void setBuildingAnimationState(int animationState) {
        this.buildingAnimationState = animationState;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    public Texture getTurretTexture(int i) {
        return null;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    public Texture getBodyTexture() {
        // 中立队（teamId == -1）没有队伍配色图标。
        if (this.team.teamId == -1) {
            return null;
        }
        return teamColoredIconTextures[this.team.getTeamColorIndex()];
    }

    public static void loadBuildingIcons() {
        // 加载建筑图标并按队伍配色生成 10 套纹理。
        buildingIconTexture = GameEngine.getInstance().renderGraphicsEngine.a(R.drawable.unit_icon_building);
        teamColoredIconTextures = PlayerTeam.getTeamColorTextures(buildingIconTexture);
    }

    public BaseBuilding(boolean z) {
        super(z);
        this.buildingTargetRect = new Rect();
        this.buildingVelocityRect = new Rect();
        this.buildingAnimationState = 1;
        this.currentAnimationFrame = 0;
        this.rotationSpeed = -90.0f;
        this.isAlive = false;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    public void f_() {
        this.isAlive = false;
    }

    /* JADX INFO: renamed from: L */
    public boolean playLargeExplosion() {
        // 建筑默认播放大型爆炸；返回 false 表示不再执行额外死亡处理。
        playDestructionEffect(UnitSize.large);
        return false;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    public boolean onDeath() {
        GameEngine.getInstance().pathfindingEngine.updateDynamicCosts(this);
        // 未完工建筑只留小爆炸，不触发正式死亡流程。
        if (this.buildProgress < 1.0f) {
            playDestructionEffect(UnitSize.verysmall);
            return false;
        }
        this.currentAnimationFrame = 0;
        return playLargeExplosion();
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    public Rect getFootprintSize() {
        return this.buildingVelocityRect;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    public Rect getFootprintBounds() {
        return this.buildingTargetRect;
    }

    /**
     * 快速放置检查（可见性由迷雾自行判断）。
     *
     * @param teamId 用于判断蓝图占用的队伍 ID
     */
    public static boolean isPlacementAllowedForTeam(OrderableUnit builder, UnitType unitType, UnitMovementType movementType, int tileX, int tileY, int teamId) {
        GameEngine gameEngine = GameEngine.getInstance();
        TileMap tileMap = gameEngine.tileMap;
        if (!tileMap.isInBounds(tileX, tileY)) {
            return false;
        }
        // 阶段 1：完全未探索的格子不可放置。
        boolean tileVisible = false;
        if (tileMap.fogEnabled && gameEngine.playerTeam.fogOfWarData != null) {
            if (!tileMap.fogRenderActive && gameEngine.playerTeam.fogOfWarData[tileX][tileY] == 10) {
                return false;
            }
            tileVisible = gameEngine.playerTeam.fogOfWarData[tileX][tileY] >= 5;
        }
        if (isPlacementAllowed(builder, unitType, movementType, tileX, tileY, tileVisible)) {
            // 阶段 2：资源建筑要求格子是资源池。
            if (unitType.isPlaceOnlyOnResPool()) {
                MapTile overrideTile = tileMap.getPathingOverrideTileAt(tileX, tileY);
                if (overrideTile != null && overrideTile.isResourcePool) {
                    return true;
                }
                return false;
            }
            // 阶段 3：被蓝图占用的格子不能再放。
            if (BuildPreview.isTileOverBlueprint(gameEngine.playerTeam, tileX, tileY, teamId)) {
                return false;
            }
            return true;
        }
        return false;
    }

    public static boolean isPlacementAllowed(OrderableUnit builder, UnitType unitType, UnitMovementType movementType, int tileX, int tileY, boolean tileVisible) {
        return getPlacementError(builder, unitType, movementType, tileX, tileY, tileVisible, null) == null;
    }

    /**
     * 逐格放置校验，返回失败原因键（{0}/{3} 等），可放置时返回 null。
     *
     * @param tileVisible 该格是否对玩家可见（影响陆地建筑判定）
     */
    public static String getPlacementError(OrderableUnit builder, UnitType unitType, UnitMovementType movementType, int tileX, int tileY, boolean tileVisible, PlayerTeam playerTeam) {
        String placementError;
        GameEngine gameEngine = GameEngine.getInstance();
        if (!gameEngine.tileMap.isInBounds(tileX, tileY)) {
            return "{0}";
        }
        // 阶段 1：自定义放置规则优先。
        PlacementRules placementRules = unitType.getPlacementRules();
        if (placementRules != null && (placementError = placementRules.a(builder, tileX, tileY)) != null) {
            return placementError;
        }
        // 阶段 2：水上建筑只能建在水面。
        if (unitType == UnitTypeEnum.seaFactory || movementType == UnitMovementType.WATER) {
            if (!gameEngine.pathfindingEngine.isTileBlocked(gameEngine.pathfindingEngine.airCostMap, tileX, tileY)) {
                return null;
            }
            return "{3}";
        }
        // 阶段 3：资源池格子仅允许资源建筑。
        MapTile overrideTile = gameEngine.tileMap.getPathingOverrideTileAt(tileX, tileY);
        if (overrideTile != null && overrideTile.isResourcePool) {
            if (unitType.isPlaceOnlyOnResPool()) {
                return null;
            }
            return "{0}";
        }
        if (movementType == UnitMovementType.AIR) {
            return null;
        }
        // 阶段 4：按移动类型检查对应的通行代价图。
        if (movementType == UnitMovementType.HOVER) {
            if (!gameEngine.pathfindingEngine.isTileBlocked(gameEngine.pathfindingEngine.C, tileX, tileY)) {
                return null;
            }
            return "{0}";
        }
        if (movementType == UnitMovementType.OVER_CLIFF) {
            if (!gameEngine.pathfindingEngine.isTileBlocked(gameEngine.pathfindingEngine.D, tileX, tileY)) {
                return null;
            }
            return "{0}";
        }
        if (movementType == UnitMovementType.OVER_CLIFF_WATER) {
            if (!gameEngine.pathfindingEngine.isTileBlocked(gameEngine.pathfindingEngine.E, tileX, tileY)) {
                return null;
            }
            return "{0}";
        }
        // 阶段 5：陆地建筑检查建筑代价图；对玩家不可见的格子视为可用。
        if (gameEngine.pathfindingEngine.isTileBlocked(gameEngine.pathfindingEngine.buildingCostMap, tileX, tileY, tileVisible)) {
            boolean hiddenFromTeam = false;
            if (playerTeam != null && !gameEngine.tileMap.isTileVisibleForTeam(tileX, tileY, playerTeam)) {
                hiddenFromTeam = true;
            }
            if (!hiddenFromTeam) {
                return "{0}";
            }
            return null;
        }
        return null;
    }

    /**
     * 取格心处的地面单位（用于提示“该位置已有单位”）。
     */
    public static BaseUnit getGroundUnitAtTile(int tileX, int tileY) {
        GameEngine gameEngine = GameEngine.getInstance();
        gameEngine.tileMap.setCursorTileIndexFromTileIndex(tileX, tileY);
        float centerX = gameEngine.tileMap.cursorTileX + gameEngine.tileMap.halfTileWorldSizeX;
        float centerY = gameEngine.tileMap.cursorTileY + gameEngine.tileMap.halfTileWorldSizeY;
        for (BaseUnit unit : gameEngine.unitSpatialIndex.b(centerX, centerY, 0.0f)) {
            if (unit.isBuildingInstance() && !unit.isDead && unit.isWithinRange(centerX, centerY, 0.0f)) {
                return unit;
            }
        }
        return null;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    public void applyUpgradeLevel(int i) {
    }

    public static BaseUnit createUnitInstance(UnitType unitType) {
        if (unitType == null) {
            throw new RuntimeException("type is null");
        }
        return unitType.createUnitInstance();
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    public boolean isMovable() {
        return false;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    public UnitMovementType getMovementType() {
        return UnitMovementType.NONE;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    public boolean isFlying() {
        return false;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    public boolean isSubmerged() {
        return false;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: z */
    public float getMoveSpeed() {
        return 0.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: A */
    public float getMaxTurnSpeed() {
        return 0.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: b_ */
    public boolean requiresFacingForActions() {
        return false;
    }

    /**
     * 建筑绘制颜色：建造进度 → 淡绿；瘫痪状态按类型覆盖。
     */
    /* JADX INFO: renamed from: f */
    public Paint getBuildingPaint() {
        int paintColor;
        GameEngine gameEngine = GameEngine.getInstance();
        BlendColorFilter blendFilter = null;
        // 阶段 1：建造中按进度由暗到亮。
        if (this.buildProgress < 1.0f) {
            paintColor = ArgbColor.a((int) (40.0f + (this.buildProgress * 200.0f)), 140, 255, 140);
            blendFilter = overlayFilterLightGreen;
        } else {
            paintColor = ArgbColor.a(255, 255, 255, 255);
        }
        // 阶段 2：瘫痪状态按类型覆盖颜色（禁用/可捕获/无敌/不可选中）。
        if (this.isUnitParalyzed) {
            if (this.isUnitDisabled) {
                paintColor = ArgbColor.a(200, 20, 255, 20);
                blendFilter = overlayFilterGreen;
            }
            if (this.isUnitCapturable) {
                paintColor = ArgbColor.a(200, 255, 20, 20);
                blendFilter = overlayFilterRed;
            }
            if (this.isUnitInvulnerable) {
                paintColor = ArgbColor.a(70, 70, 70, 245);
                blendFilter = overlayFilterBlue;
                if (this.isUnitCapturable) {
                    paintColor = ArgbColor.a(70, 255, 20, 20);
                    blendFilter = overlayFilterRed;
                }
            }
            if (this.isUnitUntargetable) {
                paintColor = ArgbColor.a(150, 100, 100, 100);
            }
        }
        // 阶段 3：抗锯齿开关（缩放小于 1 时强制开启）。
        boolean antiAlias = gameEngine.settingsEngine.renderAntiAlias;
        if (!isImageSmoothingWhenZoomedIn()) {
            antiAlias = false;
            if (gameEngine.zoom < 1.0f) {
                antiAlias = true;
            }
        }
        if (this.isUnitStunned) {
            antiAlias = UnitTypeEnum.ag;
        }
        return getTintPaint(paintColor, blendFilter, antiAlias);
    }

    @Override
    // com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.GameObject
    public boolean c(float delta) {
        // 按当前动画帧从图集中取子图绘制建筑本体。
        GameEngine gameEngine = GameEngine.getInstance();
        int frameX = this.currentAnimationFrame * this.es;
        RectF unitBounds = getUnitBounds();
        dv.a(frameX, 0, frameX + this.es, 0 + this.et);
        gameEngine.renderGraphicsEngine.a(this.baseTexture, dv, unitBounds, getBuildingPaint());
        return true;
    }

    @Override
    // com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.GameObject
    public void d(float delta) {
        super.d(delta);
        if (this.overlayTexture == null) {
            return;
        }
        GameEngine gameEngine = GameEngine.getInstance();
        // 激活状态直接按纹理偏移平铺；否则作为单帧覆盖层绘制。
        if (isBuildingActive()) {
            gameEngine.renderGraphicsEngine.b(this.overlayTexture, (this.posX - ((int) (this.overlayTexture.t + 0.1f))) - gameEngine.viewpointXSnapped, (this.posY - ((int) (this.overlayTexture.u + 0.1f))) - gameEngine.viewpointYSnapped, getBuildingPaint());
            return;
        }
        RectF unitBounds = getUnitBounds();
        dv.a(0, 0, 0 + this.es, 0 + this.et);
        gameEngine.renderGraphicsEngine.a(this.overlayTexture, dv, unitBounds, getBuildingPaint());
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    public boolean isBuildingInstance() {
        return true;
    }
}
