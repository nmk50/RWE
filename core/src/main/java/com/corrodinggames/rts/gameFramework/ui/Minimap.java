package com.corrodinggames.rts.gameFramework.ui;

import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.Projectile;
import com.corrodinggames.rts.game.map.TileMap;
import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.PerformanceProfiler;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.effects.BuildPreview;
import com.corrodinggames.rts.gameFramework.graphics.GamePaint;
import com.corrodinggames.rts.gameFramework.graphics.GraphicsEngine;
import com.corrodinggames.rts.gameFramework.graphics.RenderTargetMode;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import com.corrodinggames.rts.gameFramework.utility.SlickToAndroidKeycodes;
import io.github.rwx.geometry.Point;
import io.github.rwx.geometry.Rect;
import io.github.rwx.render.canvas.ArgbColor;
import io.github.rwx.render.canvas.Paint;

import java.util.ArrayList;
import java.util.Iterator;

/**
 * 小地图。
 * <p>
 * 绘制被拆成三张等大的离屏纹理，各自负责一部分内容，最后合成为一张图：
 * <ul>
 *   <li>{@link #backgroundTexture} —— 静态地形（setup 时一次性渲染）+ 迷雾合成后的"地面+迷雾"；</li>
 *   <li>{@link #fogTexture} —— 当前帧的迷雾遮罩（按地块分块绘制，可由 {@link #drawFog} 局部重绘）；</li>
 *   <li>{@link #unitsTexture} —— 最终画面：地形打底 + 以上迷雾 + 单位/建筑的即时点绘制。</li>
 * </ul>
 * 迷雾重绘采用"分片推进"：一次只更新纵向 4% 的条带，避免大图一次性重绘造成卡顿。
 * <p>
 * 坐标换算：{@link #worldToScreen} / {@link #screenToWorld} 都返回内部复用的
 * {@code scratchPoint}，调用方必须在下次调用前自行拷贝。
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.f.o */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/f/o.class */
public class Minimap {

    /** 绑定的渲染后端（离屏纹理都由它创建）。 */
    private GraphicsEngine graphicsBackend;

    // ------------------------------------------------------------------
    // 一、位置与尺寸
    // ------------------------------------------------------------------

    /** 小地图左上角屏幕坐标。 */
    /* JADX INFO: renamed from: a */
    float x;
    /* JADX INFO: renamed from: b */
    float y;

    /** 宽高（正方形，等于侧栏宽度）。 */
    /* JADX INFO: renamed from: c */
    public float width = 120.0f;
    /* JADX INFO: renamed from: d */
    public float height = 120.0f;

    /** 小地图在屏幕上的矩形（绘制边框、命中测试用）。 */
    /* JADX INFO: renamed from: w */
    public final Rect minimapBoundsRect = new Rect();

    /** 当前摄像机可视区域在小地图上的矩形。 */
    /* JADX INFO: renamed from: E */
    final Rect cameraViewportRect = new Rect();

    /** 侧栏显示时小地图的高度/最小高度。 */
    /* JADX INFO: renamed from: R */
    int minimapHeightWhenSidebarVisible = 30;
    /* JADX INFO: renamed from: S */
    int minimapMinHeightWhenSidebarVisible = -1;

    // ------------------------------------------------------------------
    // 二、地图缩放状态
    // ------------------------------------------------------------------

    /** 是否已完成 setup、地图尺寸是否已知。 */
    /* JADX INFO: renamed from: e */
    public boolean isSetup;
    /* JADX INFO: renamed from: f */
    public boolean isMapReady;

    /** 地图世界尺寸（像素）。 */
    /* JADX INFO: renamed from: g */
    public int mapWidth;
    /* JADX INFO: renamed from: h */
    public int mapHeight;

    /** 世界坐标 → 小地图比例的倒数（1 / mapWidth）。 */
    /* JADX INFO: renamed from: i */
    public float scaleX;
    /* JADX INFO: renamed from: j */
    public float scaleY;

    // ------------------------------------------------------------------
    // 三、元素位置缓存
    // ------------------------------------------------------------------

    /** 上次刷新元素位置时的小地图坐标（移动后需要重算）。 */
    /* JADX INFO: renamed from: k */
    int lastElementUpdateX;
    /* JADX INFO: renamed from: l */
    int lastElementUpdateY;

    /** 标记"布局变了，下一帧要重算元素位置"。 */
    /* JADX INFO: renamed from: m */
    boolean elementPositionsDirty;

    /** 元素位置刷新计时（每 15 秒强制刷新一次）。 */
    /* JADX INFO: renamed from: L */
    float elementPositionRefreshTimer = 0.0f;

    /** 需要在小地图上持续标记的单位（如跟随视角的目标）。 */
    /* JADX INFO: renamed from: af */
    ArrayList trackedUnits = new ArrayList();

    /** 战略点（地图上预置的争夺点）。 */
    /* JADX INFO: renamed from: ag */
    private final ArrayList<StrategicPoint> strategicPoints = new ArrayList();

    // ------------------------------------------------------------------
    // 四、离屏纹理与后端
    // ------------------------------------------------------------------

    /** 地形底图。 */
    /* JADX INFO: renamed from: F */
    Texture backgroundTexture;
    /* JADX INFO: renamed from: G */
    GraphicsEngine backgroundGraphics;

    /** 迷雾遮罩。 */
    /* JADX INFO: renamed from: H */
    Texture fogTexture;
    /* JADX INFO: renamed from: I */
    GraphicsEngine fogGraphics;

    /** 最终合成图（地形 + 迷雾）。 */
    /* JADX INFO: renamed from: J */
    public Texture unitsTexture;
    /* JADX INFO: renamed from: K */
    GraphicsEngine unitsGraphics;

    /** 小地图上的图标纹理。 */
    /* JADX INFO: renamed from: T */
    public Texture pingTexture;
    /* JADX INFO: renamed from: U */
    public Texture buildingTexture;

    // ------------------------------------------------------------------
    // 五、迷雾推进状态
    // ------------------------------------------------------------------

    /** 迷雾重绘：待启动 / 进行中 / 进度 0..1。 */
    /* JADX INFO: renamed from: O */
    public boolean isFogRefreshPending = false;
    /* JADX INFO: renamed from: P */
    public boolean isFogRefreshActive = false;
    /* JADX INFO: renamed from: Q */
    public float fogRefreshProgress = 0.0f;

    /** 启动延迟与每片之间的节拍计时。 */
    /* JADX INFO: renamed from: M */
    float fogRefreshDelayTimer;
    /* JADX INFO: renamed from: N */
    float fogRefreshStepTimer;

    /** 本片重绘使用的临时矩形。 */
    /* JADX INFO: renamed from: ab */
    Rect fogUpdateRect = new Rect();

    /** 绘制迷雾分块时的临时矩形。 */
    /* JADX INFO: renamed from: V */
    final Rect tempDrawRect = new Rect();

    /** 11 档 alpha 的黑色迷雾画笔（索引 0..10，alpha = index*25）。 */
    /* JADX INFO: renamed from: W */
    GamePaint[] fogAlphaPaints;

    /** 完全遮蔽（未知区域）用的不透明黑。 */
    /* JADX INFO: renamed from: X */
    GamePaint shroudFogPaint;

    // ------------------------------------------------------------------
    // 六、画笔
    // ------------------------------------------------------------------

    /** 合成纹理、边框、动态队伍色。 */
    /* JADX INFO: renamed from: n */
    final Paint minimapTexturePaint = new Paint();
    /* JADX INFO: renamed from: o */
    final Paint borderPaint = new Paint();
    /* JADX INFO: renamed from: p */
    final Paint dynamicTeamColorPaint = new Paint();

    /** 摄像机窗口框。 */
    /* JADX INFO: renamed from: s */
    final Paint cameraViewportPaint = new GamePaint();

    /** 警报/单位/消息三种脉冲效果画笔。 */
    /* JADX INFO: renamed from: t */
    final Paint alertEffectPaint = new Paint();
    /* JADX INFO: renamed from: u */
    final Paint unitEffectPaint = new Paint();
    /* JADX INFO: renamed from: v */
    final Paint messageEffectPaint = new Paint();

    /** 己方/友军/敌军单位点。 */
    /* JADX INFO: renamed from: x */
    final Paint ownUnitPaint = new GamePaint();
    /* JADX INFO: renamed from: y */
    final Paint allyUnitPaint = new GamePaint();
    /* JADX INFO: renamed from: z */
    final Paint enemyUnitPaint = new GamePaint();

    /** 建造预览点（对应单位颜色的暗色版）。 */
    /* JADX INFO: renamed from: A */
    final Paint ownBuildPreviewPaint = new GamePaint();
    /* JADX INFO: renamed from: B */
    final Paint allyBuildPreviewPaint = new GamePaint();
    /* JADX INFO: renamed from: C */
    final Paint enemyBuildPreviewPaint = new GamePaint();

    /** 战略点标记。 */
    /* JADX INFO: renamed from: D */
    final Paint strategicPointPaint = new GamePaint();

    // ------------------------------------------------------------------
    // 七、脉冲与标记
    // ------------------------------------------------------------------

    /** 边框/效果脉冲相位（0..180 循环）。 */
    /* JADX INFO: renamed from: q */
    float borderPulsePhase = 0.0f;
    /* JADX INFO: renamed from: r */
    float effectPulsePhase = 0.0f;

    /** 上一次处理 ping 的时间累计（被当作步长复用，见 update 注释）。 */
    /* JADX INFO: renamed from: Y */
    float lastPingTime;

    /** 正在闪烁的 ping 标记。 */
    /* JADX INFO: renamed from: Z */
    public final ArrayList<MinimapPing> pingMarkers = new ArrayList();

    /** 正在播放的脉冲效果（警报圈、消息圈等）。 */
    /* JADX INFO: renamed from: aa */
    public final ArrayList<MinimapEffect> activeEffects = new ArrayList<>();

    /** 坐标换算复用点（调用方需自行拷贝）。 */
    /* JADX INFO: renamed from: ad */
    Point scratchPoint = new Point();

    /** LineDrawer 对象池（避免每次都为批量点分配顶点缓冲）。 */
    /* JADX INFO: renamed from: ac */
    static ArrayList<LineDrawer> lineDrawerPool = new ArrayList();

    // ------------------------------------------------------------------
    // 八、Ping
    // ------------------------------------------------------------------

    /**
     * 在小地图上产生一次 ping。
     * <p>
     * 40 像素内的同类 ping（敌/友）会合并成一次半径增长，避免刷屏。
     *
     * @param sourceUnit 触发单位；非空且是建筑时按"敌方/建筑"样式显示
     */
    /* JADX INFO: renamed from: a */
    public void ping(int pingX, int pingY, float radiusStep, BaseUnit sourceUnit) {
        boolean isBuildingPing = sourceUnit != null && sourceUnit.isBuildingInstance();
        for (MinimapPing existingPing : this.pingMarkers) {
            if (existingPing.isEnemy == isBuildingPing
                    && Utility.abs(pingX - existingPing.x) < 40
                    && Utility.abs(pingY - existingPing.y) < 40) {
                existingPing.radius += radiusStep;
                return;
            }
        }
        this.pingMarkers.add(new MinimapPing(this, radiusStep, pingX, pingY, isBuildingPing));
    }

    // ------------------------------------------------------------------
    // 九、初始化与释放
    // ------------------------------------------------------------------

    /** 建立全部画笔与迷雾 alpha 梯度（只调用一次）。 */
    /* JADX INFO: renamed from: a */
    public void init() {
        this.borderPaint.a(Paint.Style.STROKE);
        this.borderPaint.a(1.0f);

        this.cameraViewportPaint.a(255, 255, 255, 255);
        this.cameraViewportPaint.a(Paint.Style.STROKE);
        this.cameraViewportPaint.a(1.0f);

        // 11 档迷雾：alpha 0,25,50,...,250
        this.fogAlphaPaints = new GamePaint[11];
        for (int level = 0; level <= 10; level++) {
            this.fogAlphaPaints[level] = new GamePaint();
            this.fogAlphaPaints[level].b(-16777216);
            this.fogAlphaPaints[level].a(Paint.Style.FILL);
            this.fogAlphaPaints[level].c(level * 25);
        }

        this.shroudFogPaint = new GamePaint();
        this.shroudFogPaint.b(-16777216);
        this.shroudFogPaint.a(Paint.Style.FILL);

        // 警报（红）、单位（半透明红）、消息（紫）三种脉冲框
        this.alertEffectPaint.a(255, 255, 0, 0);
        this.alertEffectPaint.a(Paint.Style.STROKE);
        this.alertEffectPaint.a(2.0f);

        this.unitEffectPaint.a(155, 255, 0, 0);
        this.unitEffectPaint.a(Paint.Style.STROKE);
        this.unitEffectPaint.a(2.0f);

        this.messageEffectPaint.a(200, 12, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_11, 219);
        this.messageEffectPaint.a(Paint.Style.STROKE);
        this.messageEffectPaint.a(2.0f);

        // 单位点颜色：己方绿、友军黄、敌军红
        this.ownUnitPaint.b(-16711936);
        this.allyUnitPaint.b(-256);
        this.enemyUnitPaint.b(-65536);

        // 建造预览用同色系的一半亮度
        this.ownBuildPreviewPaint.b(darkenColor(this.ownUnitPaint.e()));
        this.allyBuildPreviewPaint.b(darkenColor(this.allyUnitPaint.e()));
        this.enemyBuildPreviewPaint.b(darkenColor(this.enemyUnitPaint.e()));

        this.strategicPointPaint.a(210, 255, 255, 255);
    }

    /** 保留 alpha，把 RGB 各减半。 */
    /* JADX INFO: renamed from: a */
    public static int darkenColor(int color) {
        return ArgbColor.a(
                ArgbColor.a(color),
                (int) (ArgbColor.b(color) * 0.5f),
                (int) (ArgbColor.c(color) * 0.5f),
                (int) (ArgbColor.d(color) * 0.5f));
    }

    /** 按侧栏位置把小地图贴到屏幕角落（左侧栏贴左下，右侧栏贴右上）。 */
    /* JADX INFO: renamed from: a */
    public void updateMinimapPosition() {
        GameEngine gameEngine = GameEngine.getInstance();
        if (!GameUI.isSidebarOnLeft) {
            this.x = (int) (gameEngine.screenWidth - (this.width + 0.0f));
            this.y = 0.0f;
        } else {
            this.x = 0.0f;
            this.y = (int) (gameEngine.screenHeight - (this.height + 0.0f));
        }
    }

    /** 小地图底边的屏幕 Y 坐标。 */
    /* JADX INFO: renamed from: b */
    public int getBottomY() {
        return (int) (this.y + this.height);
    }

    /**
     * 重置小地图状态。
     *
     * @param keepMapData true 时只清单位列表并标记重算（换地图但尺寸不变）
     */
    /* JADX INFO: renamed from: a */
    public void reset(TileMap tileMap, boolean keepMapData) {
        this.trackedUnits.clear();
        if (keepMapData) {
            this.elementPositionsDirty = true;
            return;
        }
        this.mapWidth = 1;
        this.mapHeight = 1;
        this.scaleX = 1.0f;
        this.scaleY = 1.0f;
        this.isMapReady = false;
        this.isSetup = false;
    }

    /** 释放全部离屏纹理与后端（尺寸变化或换图时调用）。 */
    /* JADX INFO: renamed from: c */
    public void release() {
        if (this.backgroundGraphics != null) {
            this.backgroundGraphics.q();
            this.backgroundGraphics = null;
        }
        if (this.unitsGraphics != null) {
            this.unitsGraphics.q();
            this.unitsGraphics = null;
        }
        if (this.fogGraphics != null) {
            this.fogGraphics.q();
            this.fogGraphics = null;
        }
        if (this.unitsTexture != null) {
            this.unitsTexture.o();
            this.unitsTexture = null;
        }
        if (this.backgroundTexture != null) {
            this.backgroundTexture.o();
            this.backgroundTexture = null;
        }
        if (this.pingTexture != null) {
            this.pingTexture.o();
            this.pingTexture = null;
        }
        if (this.buildingTexture != null) {
            this.buildingTexture.o();
            this.buildingTexture = null;
        }
        if (this.fogTexture != null) {
            this.fogTexture.o();
            this.fogTexture = null;
        }
        this.isSetup = false;
    }

    /** 绑定渲染后端；切换后端会先释放旧纹理。 */
    public void bindGraphicsBackend(GraphicsEngine graphicsEngine) {
        if (graphicsEngine == null) {
            throw new IllegalArgumentException("graphicsEngine cannot be null");
        }
        if (this.graphicsBackend == graphicsEngine) {
            return;
        }
        release();
        this.graphicsBackend = graphicsEngine;
    }

    /** 小地图边长 = 侧栏宽度。 */
    /* JADX INFO: renamed from: d */
    public float getMinimapWidth() {
        return GameEngine.getInstance().sidebarWidth;
    }

    /** 创建三张离屏纹理及其绘制上下文。 */
    /* JADX INFO: renamed from: e */
    public void createImageBuffers() {
        GraphicsEngine graphicsEngine = this.graphicsBackend;
        if (graphicsEngine == null) {
            throw new IllegalStateException("Minimap graphics backend is not bound");
        }
        updateDimensions();
        GameEngine.log("Creating minimap image buffers..");

        if (this.backgroundTexture == null) {
            this.backgroundTexture = graphicsEngine.a((int) this.width, (int) this.height, false);
            this.backgroundGraphics = graphicsEngine.b(this.backgroundTexture, RenderTargetMode.IMMEDIATE);
        }
        if (this.unitsTexture == null) {
            this.unitsTexture = graphicsEngine.a((int) this.width, (int) this.height, false);
            this.unitsGraphics = graphicsEngine.b(this.unitsTexture, RenderTargetMode.IMMEDIATE);
        }
        if (this.fogTexture == null) {
            this.fogTexture = graphicsEngine.a((int) this.width, (int) this.height, false);
            this.fogGraphics = graphicsEngine.b(this.fogTexture, RenderTargetMode.IMMEDIATE);
        }
    }

    /** 按侧栏宽度刷新尺寸与小地图位置。 */
    /* JADX INFO: renamed from: f */
    public void updateDimensions() {
        this.width = getMinimapWidth();
        this.height = this.width;
        updateMinimapPosition();
    }

    /**
     * 建立地形底图：把地面层分四个象限各渲染一次到迷雾纹理，再拼进合成纹理。
     * <p>
     * 这样做的原因是地形层渲染接口一次只能输出一个完整区块；
     * 四个象限各取 1/2 尺寸，拼起来正好是整张地图的缩略图。
     */
    /* JADX INFO: renamed from: g */
    public void setup() {
        long setupStartTime = PerformanceProfiler.a();
        GameEngine.log("--setting up minimap--");
        GameEngine gameEngine = GameEngine.getInstance();
        updateDimensions();

        this.mapWidth = gameEngine.tileMap.tileCountX * gameEngine.tileMap.tileWorldSizeX;
        this.mapHeight = gameEngine.tileMap.tileCountY * gameEngine.tileMap.tileWorldSizeY;
        if (this.mapWidth <= 0) {
            this.mapWidth = 1;
        }
        if (this.mapHeight <= 0) {
            this.mapHeight = 1;
        }
        this.scaleX = 1.0f / this.mapWidth;
        this.scaleY = 1.0f / this.mapHeight;
        this.isMapReady = true;

        createImageBuffers();
        this.pingMarkers.clear();
        this.activeEffects.clear();
        this.strategicPoints.clear();
        for (Point strategicPoint : gameEngine.tileMap.unitObjects) {
            this.strategicPoints.add(new StrategicPoint(this, strategicPoint.worldX, strategicPoint.worldY));
        }

        this.backgroundGraphics.b(-16777216);
        this.unitsGraphics.b(-16777216);

        // 阶段 1：四个象限分别渲染地面层，拼成合成图的地形底
        for (int quadrantX = 0; quadrantX < 2; quadrantX++) {
            for (int quadrantY = 0; quadrantY < 2; quadrantY++) {
                this.fogGraphics.b(-16777216);
                int halfTextureWidth = ((int) this.width) / 2;
                int halfTextureHeight = ((int) this.height) / 2;
                int halfMapWidth = this.mapWidth / 2;
                int halfMapHeight = this.mapHeight / 2;

                gameEngine.tileMap.groundLayer.renderLayerRegion(
                        this.fogGraphics,
                        halfMapWidth * quadrantX, halfMapHeight * quadrantY,
                        halfMapWidth * quadrantX, halfMapHeight * quadrantY,
                        halfMapWidth, halfMapHeight,
                        this.width / halfMapWidth, this.height / halfMapHeight,
                        false, false, false);
                this.fogGraphics.p();

                Rect fullTextureRect = new Rect(0, 0, (int) this.width, (int) this.height);
                Rect quadrantRect = new Rect(
                        halfTextureWidth * quadrantX, halfTextureHeight * quadrantY,
                        halfTextureWidth * (quadrantX + 1), halfTextureHeight * (quadrantY + 1));
                Paint quadrantPaint = new Paint();
                quadrantPaint.a(true);
                quadrantPaint.d(true);
                quadrantPaint.b(true);
                this.unitsGraphics.a(this.fogTexture, fullTextureRect, quadrantRect, quadrantPaint);
            }
        }
        this.unitsGraphics.p();

        // 阶段 2：把合成图整体复制到背景纹理（作为迷雾重绘的底图）
        Rect fullRect = new Rect(0, 0, (int) this.width, (int) this.height);
        this.backgroundGraphics.b(-16777216);
        Paint backgroundPaint = new Paint();
        backgroundPaint.a(true);
        backgroundPaint.d(true);
        backgroundPaint.b(true);
        backgroundPaint.a(200, 255, 255, 255);
        this.backgroundGraphics.a(this.unitsTexture, fullRect, fullRect, backgroundPaint);
        this.backgroundGraphics.p();

        // 阶段 3：清空两张工作纹理，首次完整绘制迷雾
        this.fogGraphics.b(-16777216);
        this.unitsGraphics.b(-16777216);
        this.fogRefreshDelayTimer = 50.0f;
        drawFog(0.0f, 1.0f);
        this.isSetup = true;

        GameEngine.log("Minimap map render took:" + PerformanceProfiler.a(PerformanceProfiler.a(setupStartTime)));
    }

    /**
     * 重绘迷雾条带。
     *
     * @param startFraction 纵向起点（0..1）
     * @param endFraction   纵向终点（0..1，含）
     */
    /* JADX INFO: renamed from: a */
    void drawFog(float startFraction, float endFraction) {
        GameEngine gameEngine = GameEngine.getInstance();

        this.fogUpdateRect.a(0, (int) (startFraction * this.height), (int) this.width, (int) (endFraction * this.height));
        // 先用底图还原该条带，再叠迷雾
        this.fogGraphics.a(this.backgroundTexture, this.fogUpdateRect, this.fogUpdateRect, (Paint) null);

        TileMap tileMap = gameEngine.tileMap;
        if (tileMap.fogEnabled) {
            boolean fogRenderActive = tileMap.fogRenderActive;
            GamePaint halfFogPaint = this.fogAlphaPaints[5];
            GamePaint fullFogPaint = this.fogAlphaPaints[10];
            GamePaint shroudPaint = this.shroudFogPaint;

            // 阴影渲染开启时，用两层 alpha 合成出等效遮罩浓度
            shroudPaint.c(255);
            if (fogRenderActive) {
                shroudPaint.c((int) ((1.0f - ((1.0f - (halfFogPaint.f() / 255.0f)) * (1.0f - (this.fogAlphaPaints[7].f() / 255.0f)))) * 255.0f));
            }

            float tilePixelWidth = this.width / tileMap.tileCountX;
            float tilePixelHeight = this.height / tileMap.tileCountY;

            // 纵向范围（多留一行，避免边缘缺块）
            int firstRow = ((int) (startFraction * tileMap.tileCountY)) - 1;
            int lastRow = ((int) (endFraction * tileMap.tileCountY)) + 1;
            if (firstRow < 0) {
                firstRow = 0;
            }
            if (lastRow < 0) {
                lastRow = 0;
            }
            if (firstRow > gameEngine.tileMap.tileCountY) {
                firstRow = tileMap.tileCountY;
            }
            if (lastRow > gameEngine.tileMap.tileCountY) {
                lastRow = tileMap.tileCountY;
            }

            byte[][] fogData = gameEngine.playerTeam.fogOfWarData;
            if (fogData != null) {
                int rowTileCount = tileMap.tileCountX;
                Rect blockRect = this.tempDrawRect;

                // 逐行扫描，把同值的连续地块合并成一个矩形批量绘制
                for (int row = firstRow; row < lastRow; row++) {
                    int column = 0;
                    while (column < rowTileCount) {
                        byte fogValue = fogData[column][row];
                        if (fogValue == 0) {
                            column++;
                            continue;
                        }
                        int blockStart = column;
                        int blockEnd = column;
                        while (blockEnd < rowTileCount - 1 && fogData[blockEnd][row] == fogValue) {
                            blockEnd++;
                        }
                        column = blockEnd + 1;

                        blockRect.a(
                                0 + ((int) (blockStart * tilePixelWidth)),
                                0 + ((int) (row * tilePixelHeight)),
                                0 + ((int) ((blockEnd + 1) * tilePixelWidth)),
                                0 + ((int) ((row + 1) * tilePixelHeight)));

                        // 完全未知区域用不透明黑，其余用半透明黑
                        GamePaint blockPaint = fogValue == 10 ? shroudPaint : halfFogPaint;
                        this.fogGraphics.b(blockRect, blockPaint);
                    }
                }
            }
        }

        this.fogGraphics.p();
        this.unitsGraphics.a(this.fogTexture, this.fogUpdateRect, this.fogUpdateRect, (Paint) null);
        this.unitsGraphics.p();
        // 历史实现此处有一个空的 isGDXVersion 分支，已无作用
    }

    // ------------------------------------------------------------------
    // 十、LineDrawer 池
    // ------------------------------------------------------------------

    /** 从池中取一个容量足够且最紧凑的 LineDrawer；没有合适就新建。 */
    /* JADX INFO: renamed from: a */
    static LineDrawer getLineDrawer(int minCapacity, Paint paint) {
        synchronized (lineDrawerPool) {
            LineDrawer bestFit = null;
            for (LineDrawer candidate : lineDrawerPool) {
                if (candidate.capacity >= minCapacity
                        && (bestFit == null || candidate.capacity < bestFit.capacity)) {
                    bestFit = candidate;
                }
            }
            if (bestFit != null) {
                lineDrawerPool.remove(bestFit);
                bestFit.paint = paint;
                return bestFit;
            }
            return new LineDrawer(minCapacity + 15, paint);
        }
    }

    /** 归还 LineDrawer：池上限 20，满了就替换掉容量更小的那个。 */
    /* JADX INFO: renamed from: a */
    static void returnLineDrawer(LineDrawer lineDrawer) {
        lineDrawer.paint = null;
        lineDrawer.vertexIndex = 0;
        synchronized (lineDrawerPool) {
            if (lineDrawerPool.size() < 20) {
                lineDrawerPool.add(lineDrawer);
                return;
            }
            Iterator<LineDrawer> iterator = lineDrawerPool.iterator();
            while (iterator.hasNext()) {
                if (iterator.next().capacity < lineDrawer.capacity) {
                    iterator.remove();
                    lineDrawerPool.add(lineDrawer);
                    return;
                }
            }
        }
    }

    // ------------------------------------------------------------------
    // 十一、单位与建造预览点
    // ------------------------------------------------------------------

    /**
     * 按队伍批量绘制小地图上的单位点与建造预览点。
     * <p>
     * 每个队伍只取一次 LineDrawer，把该队伍所有符合条件的点塞进同一个顶点缓冲，
     * 因此一次 draw call 就能画完一支队伍。
     *
     * @param offsetX/offsetY 预留的屏幕偏移（当前调用方都传 0）
     */
    /* JADX INFO: renamed from: a */
    void drawUnitsAndBuildings(GraphicsEngine graphicsEngine, int offsetX, int offsetY, float unusedA, float unusedB) {
        GameEngine gameEngine = GameEngine.getInstance();

        // 单位点大小随小地图尺寸分档（历史上还计算过一组未使用的边界值）
        int pointSize;
        if (this.width < 50.0f) {
            pointSize = 1;
        } else if (this.width < 120.0f) {
            pointSize = 2;
        } else {
            pointSize = 3;
        }

        // 观战/回放时用队伍本色，而不是"我方/友军/敌军"三色
        boolean useTeamColors = gameEngine.playerTeam.isSpectatorTeamColor() || gameEngine.replayEngine.isReplaying();

        for (int teamIndex = -1; teamIndex < PlayerTeam.TEAM_NEUTRAL; teamIndex++) {
            PlayerTeam team = PlayerTeam.getTeamById(teamIndex);
            if (team == null) {
                continue;
            }

            // ---- 单位点 ----
            Paint unitPaint = team.teamColorPaint;
            if (gameEngine.settingsEngine.useMinimapAllyColors) {
                if (useTeamColors) {
                    this.dynamicTeamColorPaint.b(PlayerTeam.getTeamColorArgbByIndex(team.teamColorId));
                    unitPaint = this.dynamicTeamColorPaint;
                } else if (gameEngine.playerTeam == team) {
                    unitPaint = this.ownUnitPaint;
                } else if (gameEngine.playerTeam.isSameTeam(team)) {
                    unitPaint = this.allyUnitPaint;
                } else if (gameEngine.playerTeam.isEnemyTeam(team)) {
                    unitPaint = this.enemyUnitPaint;
                }
            }

            int unitCount = 0;
            if (team.getUnitCount(true, false) > 0) {
                BaseUnit[] units = BaseUnit.bE.a();
                int size = BaseUnit.bE.size();
                for (int index = 0; index < size; index++) {
                    BaseUnit unit = units[index];
                    if (unit.team == team && unit.hasMinimapPosition) {
                        unitCount++;
                    }
                }
            }

            if (unitCount > 0) {
                unitPaint.a((float) pointSize);
                LineDrawer unitDrawer = getLineDrawer(unitCount, unitPaint);
                unitDrawer.drawAsPoints = !gameEngine.settingsEngine.renderWithLineWidth;

                BaseUnit[] units = BaseUnit.bE.a();
                int size = BaseUnit.bE.size();
                for (int index = 0; index < size; index++) {
                    BaseUnit unit = units[index];
                    if (unit.team == team && unit.hasMinimapPosition) {
                        unitDrawer.addPoint(unit.minimapScreenX, unit.minimapScreenY);
                    }
                }
                if (unitDrawer.vertexIndex != 0) {
                    gameEngine.renderGraphicsEngine.a(unitDrawer);
                }
            }

            // ---- 建造预览点 ----
            Paint previewPaint = team.teamTextPaint;
            if (gameEngine.settingsEngine.useMinimapAllyColors) {
                if (useTeamColors) {
                    this.dynamicTeamColorPaint.b(PlayerTeam.getTeamColorArgbByIndex(team.teamColorId));
                    previewPaint = this.dynamicTeamColorPaint;
                } else if (gameEngine.playerTeam == team) {
                    previewPaint = this.ownBuildPreviewPaint;
                } else if (gameEngine.playerTeam.isSameTeam(team)) {
                    previewPaint = this.allyBuildPreviewPaint;
                } else if (gameEngine.playerTeam.isEnemyTeam(team)) {
                    previewPaint = this.enemyBuildPreviewPaint;
                }
            }

            int previewCount = 0;
            Object[] previews = BuildPreview.activePreviews.backingArray();
            int previewSize = BuildPreview.activePreviews.size();
            for (int index = 0; index < previewSize; index++) {
                BuildPreview preview = (BuildPreview) previews[index];
                if (preview.team == team && preview.hasMinimapPosition) {
                    previewCount++;
                }
            }

            if (previewCount > 0) {
                previewPaint.a((float) pointSize);
                LineDrawer previewDrawer = getLineDrawer(previewCount, previewPaint);

                Object[] previewsForDraw = BuildPreview.activePreviews.backingArray();
                int previewSizeForDraw = BuildPreview.activePreviews.size();
                for (int index = 0; index < previewSizeForDraw; index++) {
                    BuildPreview preview = (BuildPreview) previewsForDraw[index];
                    if (preview.team == team && preview.hasMinimapPosition) {
                        previewDrawer.addPoint(preview.gridX, preview.gridY);
                    }
                }
                if (previewDrawer.vertexIndex != 0) {
                    gameEngine.renderGraphicsEngine.a(previewDrawer);
                }
            }
        }
    }

    /** 在指定小地图坐标播放一次脉冲效果。 */
    /* JADX INFO: renamed from: a */
    public void addEffect(int effectX, int effectY, MinimapEffectType effectType) {
        MinimapEffect effect = new MinimapEffect(this);
        effect.x = effectX;
        effect.y = effectY;
        effect.type = effectType;
        effect.intensity = 0.9f;
        effect.duration = 0.9f;
        this.activeEffects.add(effect);
    }

    /**
     * 重算所有元素的小地图坐标。
     * <p>
     * 单位筛选条件：存活、不在运输载具内、对本地玩家可见、参与小地图显示、且未被隐藏。
     */
    /* JADX INFO: renamed from: h */
    public void updateElementPositions() {
        GameEngine gameEngine = GameEngine.getInstance();
        this.elementPositionsDirty = false;
        this.lastElementUpdateX = (int) this.x;
        this.lastElementUpdateY = (int) this.y;

        // 单位
        BaseUnit[] units = BaseUnit.bE.a();
        int unitSize = BaseUnit.bE.size();
        for (int index = 0; index < unitSize; index++) {
            BaseUnit unit = units[index];
            if (!unit.isDead && unit.transportContainer == null && unit.isVisibleToLocalPlayer()
                    && unit.c_() && !unit.isHelperObject()) {
                Point screenPosition = worldToScreen(unit.posX, unit.posY);
                unit.minimapScreenX = screenPosition.worldX;
                unit.minimapScreenY = screenPosition.worldY;
                unit.hasMinimapPosition = true;
            } else {
                unit.hasMinimapPosition = false;
            }
        }

        // 吸附型建造预览（建造形态走队列坐标，不在这里）
        Object[] previews = BuildPreview.activePreviews.backingArray();
        int previewSize = BuildPreview.activePreviews.size();
        for (int index = 0; index < previewSize; index++) {
            BuildPreview preview = (BuildPreview) previews[index];
            if (!preview.isBuilding && preview.isVisibleOnMinimap) {
                Point screenPosition = worldToScreen(preview.worldX, preview.worldY);
                preview.gridX = screenPosition.worldX;
                preview.gridY = screenPosition.worldY;
                preview.hasMinimapPosition = true;
            }
        }

        // 战略点：仅当对应地块对本地玩家可见
        PlayerTeam playerTeam = gameEngine.playerTeam;
        for (StrategicPoint strategicPoint : this.strategicPoints) {
            strategicPoint.isVisible = false;
            if (gameEngine.tileMap.isTileVisibleForTeam(playerTeam, strategicPoint.gridX, strategicPoint.gridY)) {
                strategicPoint.isVisible = true;
                Point screenPosition = worldToScreen(
                        strategicPoint.gridX * gameEngine.tileMap.tileWorldSizeX,
                        strategicPoint.gridY * gameEngine.tileMap.tileWorldSizeY);
                strategicPoint.screenX = screenPosition.worldX;
                strategicPoint.screenY = screenPosition.worldY;
            }
        }
    }

    // ------------------------------------------------------------------
    // 十二、每帧更新
    // ------------------------------------------------------------------

    /**
     * 推进小地图状态：定时刷新元素位置、处理 ping 生命周期。
     * <p>
     * 注意：ping 处理阶段把累计的 {@code lastPingTime} 当作步长传给
     * {@code moveTowardsZero}（历史行为），因此收敛速度随距上次处理的间隔变化。
     */
    /* JADX INFO: renamed from: a */
    public void update(float delta) {
        if (GameEngine.isNonAndroidVersion && !GameEngine.isPCOrIOSVersion) {
            return;
        }
        GameEngine gameEngine = GameEngine.getInstance();

        // 阶段 1：每 15 秒强制重算一次元素位置
        this.elementPositionRefreshTimer = Utility.moveTowardsZero(this.elementPositionRefreshTimer, delta);
        if (this.elementPositionRefreshTimer == 0.0f) {
            this.elementPositionRefreshTimer = 15.0f;
            updateElementPositions();
        }

        // 阶段 2：每 15 秒处理一次 ping（扩散到阈值后转成脉冲效果并淡出）
        this.lastPingTime += delta;
        if (this.lastPingTime > 15.0f) {
            MinimapPing finishedPing = null;

            for (MinimapPing ping : this.pingMarkers) {
                if (ping.fadeOutTimer != 0.0f) {
                    ping.radius = 0.0f;
                } else if (ping.radius > 15.0f) {
                    ping.radius = 0.0f;
                    ping.fadeOutTimer = 300.0f;

                    MinimapEffect effect = new MinimapEffect(this);
                    effect.x = ping.x;
                    effect.y = ping.y;
                    if (ping.isEnemy) {
                        effect.type = MinimapEffectType.base;
                    } else {
                        effect.type = MinimapEffectType.unit;
                        effect.intensity = 0.4f;
                        effect.duration = 0.8f;
                    }
                    this.activeEffects.add(effect);
                }

                ping.radius = Utility.moveTowardsZero(ping.radius, 2.0f * this.lastPingTime);
                ping.fadeOutTimer = Utility.moveTowardsZero(ping.fadeOutTimer, this.lastPingTime);
                if (ping.radius == 0.0f && ping.fadeOutTimer == 0.0f) {
                    finishedPing = ping;
                }
            }
            if (finishedPing != null) {
                this.pingMarkers.remove(finishedPing);
            }

            // 效果点进入可视区域后立即结束（玩家已经看到了）
            for (MinimapEffect effect : this.activeEffects) {
                if (effect.type != MinimapEffectType.message
                        && gameEngine.visibleWorldRect.b(effect.x, effect.y)) {
                    effect.intensity = 0.0f;
                    effect.duration = 0.0f;
                }
            }
            this.lastPingTime = 0.0f;
        }
    }

    // ------------------------------------------------------------------
    // 十三、坐标换算
    // ------------------------------------------------------------------

    /** 世界 X → 小地图内部 X（不含屏幕偏移）。 */
    /* JADX INFO: renamed from: b */
    public float worldToMinimapX(float worldX) {
        return worldX * this.scaleX * this.width;
    }

    /** 世界坐标 → 屏幕坐标；地图未就绪时返回 (-1,-1)。 */
    /* JADX INFO: renamed from: b */
    public Point worldToScreen(float worldX, float worldY) {
        if (!this.isMapReady) {
            this.scratchPoint.a(-1, -1);
            return this.scratchPoint;
        }
        this.scratchPoint.a(
                (int) ((worldX * this.scaleX * this.width) + this.x),
                (int) ((worldY * this.scaleY * this.height) + this.y));
        return this.scratchPoint;
    }

    /** 屏幕坐标 → 世界坐标；超出小地图范围返回 null。 */
    /* JADX INFO: renamed from: c */
    public Point screenToWorld(float screenX, float screenY) {
        if (screenX < this.x || screenY < this.y
                || screenX > this.x + this.width || screenY > this.y + this.height) {
            return null;
        }
        this.scratchPoint.a(
                (int) (((screenX - this.x) / this.width) * this.mapWidth),
                (int) (((screenY - this.y) / this.height) * this.mapHeight));
        return this.scratchPoint;
    }

    /** 把 X 夹到小地图横向范围内。 */
    /* JADX INFO: renamed from: c */
    public float clampX(float value) {
        return value < this.x ? this.x : value > this.x + this.width ? this.x + this.width : value;
    }

    /** 把 Y 夹到小地图纵向范围内。 */
    /* JADX INFO: renamed from: d */
    public float clampY(float value) {
        return value < this.y ? this.y : value > this.y + this.height ? this.y + this.height : value;
    }

    // ------------------------------------------------------------------
    // 十四、绘制
    // ------------------------------------------------------------------

    /**
     * 每帧绘制小地图。
     * <p>
     * 顺序：尺寸校验 → 合成图 → 边框（按有无警报脉冲变色）→ 战略点 → 单位/预览点
     * → 跟踪标记 → 核弹标记 → 摄像机窗口 → 脉冲效果。
     */
    /* JADX INFO: renamed from: e */
    public void draw(float delta) {
        GameEngine gameEngine = GameEngine.getInstance();
        GraphicsEngine graphicsEngine = gameEngine.renderGraphicsEngine;
        updateMinimapPosition();

        // 阶段 1：尺寸变化则重建
        if (this.unitsTexture != null && !Utility.isDifferenceWithinTolerance(this.width, getMinimapWidth(), 5.0f)) {
            GameEngine.log("minimap", "minimap size has changed, reseting");
            release();
        }
        if (!this.isSetup || this.unitsTexture == null) {
            setup();
        }
        if (this.lastElementUpdateX != ((int) this.x)
                || this.lastElementUpdateY != ((int) this.y)
                || this.elementPositionsDirty) {
            updateElementPositions();
        }

        // 阶段 2：迷雾分片重绘（先等待 40 帧，再每 3 帧推进 4%）
        if (gameEngine.tileMap.fogEnabled) {
            if (this.isFogRefreshPending && !this.isFogRefreshActive) {
                this.fogRefreshDelayTimer = Utility.moveTowardsZero(this.fogRefreshDelayTimer, 1.0f);
                if (this.fogRefreshDelayTimer == 0.0f) {
                    this.fogRefreshDelayTimer = 40.0f;
                    this.isFogRefreshPending = false;
                    this.fogRefreshProgress = 0.0f;
                    this.isFogRefreshActive = true;
                }
            }
            if (this.isFogRefreshActive) {
                this.fogRefreshStepTimer = Utility.moveTowardsZero(this.fogRefreshStepTimer, 1.0f);
                if (this.fogRefreshStepTimer == 0.0f) {
                    this.fogRefreshStepTimer = 3.0f;
                    if (this.unitsTexture != null) {
                        float previousProgress = this.fogRefreshProgress - 0.005f;
                        this.fogRefreshProgress = (float) (((double) this.fogRefreshProgress) + 0.04d);
                        if (previousProgress < 0.0f) {
                            previousProgress = 0.0f;
                        }
                        if (this.fogRefreshProgress >= 1.0f) {
                            this.fogRefreshProgress = 1.0f;
                            this.isFogRefreshActive = false;
                        }
                        drawFog(previousProgress, this.fogRefreshProgress);
                    }
                }
            }
        }

        // 阶段 3：合成图与边界矩形
        graphicsEngine.b(this.unitsTexture, this.x, this.y, this.minimapTexturePaint);
        this.minimapBoundsRect.a(
                (int) this.x,
                (int) this.y,
                (int) (this.x + this.width),
                (int) (((double) (this.y + this.height)) - 0.4d));

        // 阶段 4：判断边框是否要脉冲（有非单位类效果 / 有核弹在飞）
        boolean hasAnyEffect = false;
        boolean hasAlertEffect = false;
        boolean hasNukeInFlight = false;

        Object[] projectiles = Projectile.a.backingArray();
        int projectileCount = Projectile.a.size;
        for (int index = 0; index < projectileCount; index++) {
            if (((Projectile) projectiles[index]).isNuke) {
                hasNukeInFlight = true;
                hasAlertEffect = true;
            }
        }
        for (MinimapEffect effect : this.activeEffects) {
            if (effect.type != MinimapEffectType.unit) {
                hasAnyEffect = true;
                if (effect.type != MinimapEffectType.message) {
                    hasAlertEffect = true;
                }
            }
        }

        if (!hasAnyEffect && !hasNukeInFlight) {
            // 静止：灰边框（现代侧栏下为半透明黑）
            this.borderPaint.a(255, 100, 100, 100);
            this.borderPaint.a(1.0f);
            if (GameUI.showModernSidebar) {
                this.borderPaint.a(115, 0, 0, 0);
                this.borderPaint.a(2.0f);
            }
        } else {
            // 脉冲：核弹=绿、警报=红、消息=紫
            this.borderPulsePhase += 5.0f * delta;
            if (this.borderPulsePhase > 180.0f) {
                this.borderPulsePhase -= 180.0f;
            }
            float pulse = Utility.fastSin(this.borderPulsePhase);

            if (hasNukeInFlight) {
                this.borderPaint.a(255, 0, (int) (0.0f + (pulse * 230.0f)), 0);
            } else if (!hasAlertEffect) {
                this.borderPaint.a(255, 12, (int) (0.0f + (pulse * 220.0f)), (int) (0.0f + (pulse * 220.0f)));
            } else {
                this.borderPaint.a(255, (int) (0.0f + (pulse * 230.0f)), 0, 0);
            }
            this.borderPaint.a(2.0f);
        }
        graphicsEngine.b(this.minimapBoundsRect, this.borderPaint);

        // 阶段 5：战略点
        for (StrategicPoint strategicPoint : this.strategicPoints) {
            if (strategicPoint.isVisible) {
                this.tempDrawRect.a(
                        strategicPoint.screenX, strategicPoint.screenY,
                        strategicPoint.screenX + 2, strategicPoint.screenY + 2);
                graphicsEngine.b(this.tempDrawRect, this.strategicPointPaint);
            }
        }

        // 阶段 6：单位与建造预览
        drawUnitsAndBuildings(graphicsEngine, 0, 0, 0.0f, 1.0f);

        // 阶段 7：被跟踪单位（不在视野内时画一个 4px 圆点）
        if (this.trackedUnits.size() != 0) {
            Iterator<MinimapTrackedUnit> trackedIterator = this.trackedUnits.iterator();
            while (trackedIterator.hasNext()) {
                MinimapTrackedUnit tracked = trackedIterator.next();
                if (tracked.unit.isDead) {
                    trackedIterator.remove();
                } else {
                    BaseUnit unit = tracked.unit;
                    Point screenPosition = worldToScreen(unit.posX, unit.posY);
                    if (!unit.a(screenPosition.worldX, screenPosition.worldY)) {
                        graphicsEngine.a(screenPosition.worldX, screenPosition.worldY, 4.0f, unit.team.teamColorPaint);
                    }
                }
            }
        }

        // 阶段 8：飞行中的核弹（含子母弹）
        int nukeProjectileCount = Projectile.a.size;
        for (int index = 0; index < nukeProjectileCount; index++) {
            Projectile projectile = (Projectile) projectiles[index];
            if ((projectile.isNuke || (projectile.parentProjectile != null && projectile.parentProjectile.isNuke))
                    && projectile.sourceUnit != null) {
                Point screenPosition = worldToScreen(projectile.posX, projectile.posY);
                float markerSize = 2.0f;
                if (projectile.isNuke) {
                    markerSize = 4.0f;
                }
                graphicsEngine.a(screenPosition.worldX, screenPosition.worldY, markerSize, projectile.sourceUnit.team.teamColorPaint);
            }
        }

        // 阶段 9：摄像机窗口矩形（夹到小地图边界内）
        Point viewTopLeft = worldToScreen(gameEngine.viewpointXSnapped, gameEngine.viewpointYSnapped);
        this.cameraViewportRect.a = viewTopLeft.worldX;
        this.cameraViewportRect.b = viewTopLeft.worldY;

        Point viewBottomRight = worldToScreen(
                gameEngine.viewpointXSnapped + gameEngine.visibleWorldWidth,
                gameEngine.viewpointYSnapped + gameEngine.visibleWorldHeight);
        this.cameraViewportRect.c = viewBottomRight.worldX;
        this.cameraViewportRect.d = viewBottomRight.worldY;

        if (this.cameraViewportRect.a < this.minimapBoundsRect.a) {
            this.cameraViewportRect.a = this.minimapBoundsRect.a;
        }
        if (this.cameraViewportRect.c > this.minimapBoundsRect.c) {
            this.cameraViewportRect.c = this.minimapBoundsRect.c;
        }
        if (this.cameraViewportRect.b < this.minimapBoundsRect.b) {
            this.cameraViewportRect.b = this.minimapBoundsRect.b;
        }
        if (this.cameraViewportRect.d > this.minimapBoundsRect.d) {
            this.cameraViewportRect.d = this.minimapBoundsRect.d;
        }
        graphicsEngine.b(this.cameraViewportRect, this.cameraViewportPaint);

        // 阶段 10：脉冲效果（单位=斜十字、其余=正十字），强度归零后移除
        this.effectPulsePhase += 6.0f * delta;
        if (this.effectPulsePhase > 180.0f) {
            this.effectPulsePhase -= 180.0f;
        }

        Iterator<MinimapEffect> effectIterator = this.activeEffects.iterator();
        while (effectIterator.hasNext()) {
            MinimapEffect effect = effectIterator.next();
            Point screenPosition = worldToScreen(effect.x, effect.y);

            float intensity = effect.intensity;
            float minIntensity = 0.05f;
            Paint effectPaint;

            if (effect.type == MinimapEffectType.unit) {
                effectPaint = this.unitEffectPaint;
                minIntensity = 0.03f;
                float pulse = Utility.fastSin(this.effectPulsePhase);
                effectPaint.a(
                        (int) (50.0f + (pulse * 190.0f)),
                        (int) (50.0f + (pulse * 190.0f)), 0, 0);
            } else if (effect.type == MinimapEffectType.message) {
                effectPaint = this.messageEffectPaint;
            } else {
                effectPaint = this.alertEffectPaint;
                float pulse = Utility.fastSin(this.effectPulsePhase);
                effectPaint.a(
                        (int) (50.0f + (pulse * 190.0f)),
                        (int) (50.0f + (pulse * 190.0f)), 0, 0);
            }

            float clampedIntensity = Utility.clampTo255(intensity, minIntensity, 1.0f);

            if (effect.type == MinimapEffectType.unit) {
                // 单位效果：画一个斜十字
                float halfWidth = this.width * clampedIntensity;
                float halfHeight = this.height * clampedIntensity;
                graphicsEngine.a(
                        clampX(screenPosition.worldX - halfWidth), clampY(screenPosition.worldY - halfHeight),
                        clampX(screenPosition.worldX + halfWidth), clampY(screenPosition.worldY + halfHeight),
                        effectPaint);
                graphicsEngine.a(
                        clampX(screenPosition.worldX + halfWidth), clampY(screenPosition.worldY - halfHeight),
                        clampX(screenPosition.worldX - halfWidth), clampY(screenPosition.worldY + halfHeight),
                        effectPaint);
            } else {
                // 其余效果：画正十字
                graphicsEngine.a(
                        clampX(screenPosition.worldX - (this.width * clampedIntensity)), clampY(screenPosition.worldY),
                        clampX(screenPosition.worldX + (this.width * clampedIntensity)), clampY(screenPosition.worldY),
                        effectPaint);
                graphicsEngine.a(
                        clampX(screenPosition.worldX), clampY(screenPosition.worldY - (this.height * clampedIntensity)),
                        clampX(screenPosition.worldX), clampY(screenPosition.worldY + (this.height * clampedIntensity)),
                        effectPaint);
            }

            // 先淡出强度，再淡出时长；两者都归零后移除
            effect.intensity = Utility.moveTowardsZero(effect.intensity, 0.04f * delta);
            if (effect.intensity == 0.0f) {
                effect.duration = Utility.moveTowardsZero(effect.duration, 0.005f * delta);
                if (effect.duration == 0.0f) {
                    effectIterator.remove();
                }
            }
        }
    }

    // ------------------------------------------------------------------
    // 十五、跟踪标记
    // ------------------------------------------------------------------

    /** 把单位加入跟踪列表（重复添加会被忽略）。 */
    /* JADX INFO: renamed from: a */
    public void addTrackedUnitMarker(BaseUnit unit) {
        for (Object tracked : this.trackedUnits) {
            if (((MinimapTrackedUnit) tracked).unit == unit) {
                return;
            }
        }
        MinimapTrackedUnit tracked = new MinimapTrackedUnit(this);
        tracked.unit = unit;
        this.trackedUnits.add(tracked);
    }
}
