package com.corrodinggames.rts.game.map;

import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.graphics.GamePaint;
import com.corrodinggames.rts.gameFramework.graphics.GraphicsEngine;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import com.corrodinggames.rts.gameFramework.utility.Log;
import com.corrodinggames.rts.gameFramework.utility.SlickToAndroidKeycodes;
import io.github.rwx.geometry.Point;
import io.github.rwx.geometry.Rect;
import io.github.rwx.geometry.RectF;
import io.github.rwx.render.canvas.ArgbColor;
import io.github.rwx.render.canvas.MultiplyAddColorFilter;
import io.github.rwx.render.canvas.Paint;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Locale;
import java.util.Properties;
import java.util.zip.GZIPInputStream;
import java.util.zip.InflaterInputStream;

/**
 * TMX 地图中的单个图层（地面、地形、物品/装饰等）。
 *
 * <p>瓦片数据按列优先存于一维数组：{@code tileIds[x * heightTiles + y]}，值是对
 * {@link TileMap#getUniqueTile(short)} 的索引。构造器既可以直接创建空图层，也可以从
 * {@code <layer>} 元素解析 base64 + zlib/gzip（或 CSV）数据。
 *
 * <p>{@link #renderLayerRegion} 只绘制与视口相交的瓦片，并按三种情况处理迷雾：
 * <ul>
 *   <li>整块不可见/全可见（迷雾值 ≥ 5）：直接铺半透明黑色，并在竖直方向合并同值瓦片，
 *       把一次绘制从"每格一次"降到"每段一次"；</li>
 *   <li>边缘（迷雾值 &lt; 5）：用"邻格遮蔽掩码 → 图集格子"的平滑迷雾贴图，掩码计算一次后缓存在
 *       {@code fogOfWarCurrent/Next} 里（127 表示"未计算"）；</li>
 *   <li>没有平滑图集时退化为打印一次缺失日志（{@code androidKeyStates} 当"已报过"标记用）。</li>
 * </ul>
 */
public class MapLayer {

    // ==================== 一、静态表与画笔 ====================

    /** Base64 解码表：合法字符映射到 0..63，其余为 -1（非法） */
    /* JADX INFO: renamed from: x */
    private static byte[] base64DecodeTable = new byte[SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_CONTENTS_MENU];

    /** 纯黑填充（全不可见格用） */
    /* JADX INFO: renamed from: a */
    static GamePaint paintFillBlack;

    /** 11 档黑色透明填充（每档 25/255 个透明度单位，0..250） */
    /* JADX INFO: renamed from: b */
    static GamePaint[] alphaFillPaints;

    /** 动态透明度填充（每帧按当前迷雾混合比设置 alpha） */
    /* JADX INFO: renamed from: c */
    static GamePaint dynamicAlphaFillPaint;

    /** 地面层贴图（不缩放采样、不抗锯齿） */
    /* JADX INFO: renamed from: d */
    static GamePaint groundTexturePaint;

    /** 地面层贴图（缩放采样，缩小视角时用） */
    /* JADX INFO: renamed from: e */
    static GamePaint groundScaledTexturePaint;

    /** 物品/装饰层贴图 */
    /* JADX INFO: renamed from: f */
    static GamePaint objectsTexturePaint;

    /** 物品/装饰层贴图（缩放采样） */
    /* JADX INFO: renamed from: g */
    static GamePaint objectsScaledTexturePaint;

    /** 11 档"变暗"颜色滤镜（用 MultiplyAdd 实现，模拟光照衰减） */
    /* JADX INFO: renamed from: h */
    static GamePaint[] lightingPaints;

    // ==================== 二、所属地图与图层身份 ====================

    /** 所属地图 */
    /* JADX INFO: renamed from: i */
    public TileMap tileMap;

    /** 在 TMX 中的层序（0 = 最底层） */
    /* JADX INFO: renamed from: j */
    public int layerIndex;

    /** 原始图层名 */
    /* JADX INFO: renamed from: k */
    public String name;

    /** 小写图层名（按名字判断层类型用） */
    /* JADX INFO: renamed from: l */
    public String lowerName;

    /** 名字里含 "items" → 物品/装饰层 */
    /* JADX INFO: renamed from: m */
    public boolean isItemsLayer;

    // ==================== 三、瓦片数据 ====================

    /** 宽（格） */
    /* JADX INFO: renamed from: n */
    public int widthTiles;

    /** 高（格） */
    /* JADX INFO: renamed from: o */
    public int heightTiles;

    /** {@code <properties>} 里的自定义属性 */
    /* JADX INFO: renamed from: p */
    public Properties properties;

    /** 每格的唯一瓦片索引（列优先，见类注释）；null 表示还没分配 */
    /* JADX INFO: renamed from: q */
    public short[] tileIds;

    /** 地面层（名字等于 "ground"） */
    /* JADX INFO: renamed from: r */
    public boolean isGroundLayer;

    /** 地形层（地面/物品/grounddetails 之一） */
    /* JADX INFO: renamed from: s */
    public boolean isTerrainLayer;

    /** 视口矩形临时对象（世界坐标，浮点） */
    /* JADX INFO: renamed from: t */
    final Rect tempRect = new Rect();

    /** 图集源矩形临时对象 */
    /* JADX INFO: renamed from: u */
    final Rect tempRect2 = new Rect();

    /** 整数像素矩形临时对象 */
    /* JADX INFO: renamed from: v */
    final RectF tempRectF = new RectF();

    /** 图层是否带透明度（TMX 的 {@code opacity} < 1） */
    /* JADX INFO: renamed from: w */
    public boolean hasAlpha;

    static {
        // ---- Base64 解码表 ----
        for (int index = 0; index < 256; index++) {
            base64DecodeTable[index] = -1;
        }
        for (int code = 65; code <= 90; code++) {
            base64DecodeTable[code] = (byte) (code - 65); // 'A'-'Z' → 0..25
        }
        for (int code = 97; code <= 122; code++) {
            base64DecodeTable[code] = (byte) ((26 + code) - 97); // 'a'-'z' → 26..51
        }
        for (int code = 48; code <= 57; code++) {
            base64DecodeTable[code] = (byte) ((52 + code) - 48); // '0'-'9' → 52..61
        }
        base64DecodeTable[43] = 62; // '+'
        base64DecodeTable[47] = 63; // '/'

        // ---- 填充与贴图画笔 ----
        paintFillBlack = new GamePaint();
        paintFillBlack.b(-16777216); // 0xFF000000
        paintFillBlack.a(Paint.Style.FILL);

        alphaFillPaints = new GamePaint[11];
        for (int level = 0; level <= 10; level++) {
            alphaFillPaints[level] = new GamePaint();
            alphaFillPaints[level].b(-16777216);
            alphaFillPaints[level].a(Paint.Style.FILL);
            alphaFillPaints[level].c(level * 25); // alpha = level * 25
        }

        dynamicAlphaFillPaint = new GamePaint();
        dynamicAlphaFillPaint.b(-16777216);
        dynamicAlphaFillPaint.a(Paint.Style.FILL);

        // 地面/物品各两套：普通与缩放采样
        groundTexturePaint = new GamePaint();
        groundTexturePaint.a(false);   // 关闭抗锯齿/平滑
        groundTexturePaint.d(false);   // 关闭 dither
        groundTexturePaint.b(false);   // 关闭过滤
        groundScaledTexturePaint = new GamePaint();
        groundScaledTexturePaint.a(true);

        objectsTexturePaint = new GamePaint();
        objectsTexturePaint.a(false);
        objectsTexturePaint.d(false);
        objectsTexturePaint.b(false);
        objectsScaledTexturePaint = new GamePaint();
        objectsScaledTexturePaint.a(true);

        // 光照：MultiplyAdd 滤镜，level 越高越暗
        lightingPaints = new GamePaint[11];
        for (int level = 0; level <= 10; level++) {
            GamePaint lightingPaint = new GamePaint();
            lightingPaint.a(new MultiplyAddColorFilter(
                    ArgbColor.a(255 - (level * 25), 255 - (level * 25), 255 - (level * 25)), 0));
            lightingPaints[level] = lightingPaint;
        }
    }

    /** 惰性分配瓦片数组；空图层在第一次访问时才占用内存。 */
    private void ensureTileIdsAllocated() {
        if (this.tileIds == null) {
            this.tileIds = new short[this.widthTiles * this.heightTiles];
        }
    }

    // ==================== 四、瓦片读写 ====================

    /** 取指定瓦片坐标的瓦片。 */
    /* JADX INFO: renamed from: a */
    public final MapTile getTileAt(int tileX, int tileY) {
        ensureTileIdsAllocated();
        return this.tileMap.getUniqueTile(this.tileIds[(tileX * this.heightTiles) + tileY]);
    }

    /** 直接暴露底层瓦片 id 数组，供渲染/序列化快速遍历。 */
    /* JADX INFO: renamed from: a */
    public short[] getTileIds() {
        ensureTileIdsAllocated();
        return this.tileIds;
    }

    /**
     * 写入一个瓦片。
     *
     * <p>副作用（都是地图初始化必须的）：
     * <ul>
     *   <li>资源点瓦片会把坐标登记进 {@code tileMap.unitObjects}（重复登记只打日志）；</li>
     *   <li>从未注册过的瓦片会拿到一个新的 uniqueTileId。</li>
     * </ul>
     *
     * @param useRandomVariant 为 true 时先按坐标选取随机变体（资源池/特殊装饰常用）
     */
    /* JADX INFO: renamed from: a */
    public void setTileAt(int tileX, int tileY, MapTile tile, boolean useRandomVariant) {
        ensureTileIdsAllocated();
        int slot = (tileX * this.heightTiles) + tileY;
        if (tile == null) {
            this.tileIds[slot] = 0;
            return;
        }
        if (useRandomVariant) {
            tile = this.tileMap.getTileVariant(tile, tileX, tileY);
        }
        if (tile.isResourcePool) {
            boolean alreadyRegistered = false;
            for (Point unitObject : this.tileMap.unitObjects) {
                if (unitObject.worldX == tileX && unitObject.worldY == tileY) {
                    GameEngine.log("resPools point:" + tileX + ", " + tileY + " already exists");
                    alreadyRegistered = true;
                }
            }
            if (!alreadyRegistered) {
                this.tileMap.unitObjects.add(new Point(tileX, tileY));
            }
        }
        if (tile.uniqueTileId == -1) {
            tile.uniqueTileId = this.tileMap.registerUniqueTile(tile);
        }
        this.tileIds[slot] = tile.uniqueTileId;
    }

    // ==================== 五、渲染 ====================

    /**
     * 绘制图层与视口相交的部分。
     *
     * @param camOffsetX    相机偏移 X（已含缩放前的视口平移）
     * @param camOffsetY    相机偏移 Y
     * @param viewX         视口左上世界坐标 X
     * @param viewY         视口左上世界坐标 Y
     * @param viewWidth     视口宽（世界单位）
     * @param viewHeight    视口高（世界单位）
     * @param scaleX        横向缩放（1 = 原尺寸）
     * @param scaleY        纵向缩放
     * @param drawFog       是否绘制迷雾（没有迷雾数据时自动降级为 false）
     * @param highQualityFog true 时按 15 档判断"完全遮蔽"，否则按 10 档
     * @param fogOnly       只画迷雾、不画瓦片本身（小地图/迷雾层单独刷新时用）
     *
     * <p>瓦片按列优先存储，所以外层循环是 X、内层是 Y（与内存顺序一致，缓存友好）。
     */
    /* JADX INFO: renamed from: a */
    public void renderLayerRegion(GraphicsEngine graphicsEngine, float camOffsetX, float camOffsetY, float viewX, float viewY, float viewWidth, float viewHeight, float scaleX, float scaleY, boolean drawFog, boolean highQualityFog, boolean fogOnly) {
        GamePaint tilePaint;
        TileAtlasCache fogAtlasCache;
        GamePaint fogPaint;
        GameEngine gameEngine = GameEngine.getInstance();
        TileMap tileMap = this.tileMap;

        // ---- 5.1 视口 → 瓦片范围（并夹到图层边界内）----
        int startTileX = (int) (viewX * tileMap.tileScaleX);
        if (startTileX < 0) {
            startTileX = 0;
        }
        int startTileY = (int) (viewY * tileMap.tileScaleY);
        if (startTileY < 0) {
            startTileY = 0;
        }
        int endTileX = (int) ((viewX + viewWidth) * tileMap.tileScaleX);
        if (endTileX > this.widthTiles - 1) {
            endTileX = this.widthTiles - 1;
        }
        int endTileY = (int) ((viewY + viewHeight) * tileMap.tileScaleY);
        if (endTileY > this.heightTiles - 1) {
            endTileY = this.heightTiles - 1;
        }

        byte[][] visibilityData = gameEngine.playerTeam.fogOfWarData;

        // 屏幕位移与单格世界尺寸（都按当前缩放换算）
        float screenOffsetX = camOffsetX * scaleX;
        float screenOffsetY = camOffsetY * scaleY;
        float tileWorldWidth = tileMap.tileWorldSizeX * scaleX;
        float tileWorldHeight = tileMap.tileWorldSizeY * scaleY;

        // ---- 5.2 迷雾参数 ----
        // fogValue >= skipThreshold 的格子直接铺色；fogRenderActive 时统一用 15 档
        byte skipThreshold = 15;
        if (!highQualityFog) {
            skipThreshold = 10;
        }
        boolean fogRenderActive = tileMap.fogRenderActive;
        if (fogRenderActive) {
            skipThreshold = 15;
        }
        if (drawFog && visibilityData == null) {
            drawFog = false;
        }

        GamePaint midAlphaPaint = alphaFillPaints[5];
        GamePaint darkFillPaint = paintFillBlack;
        GamePaint dynamicPaint = dynamicAlphaFillPaint;
        dynamicPaint.c(255);
        if (fogRenderActive) {
            // 两档迷雾叠加：中间档 5 + 黑档 7，按"1-(1-a)(1-b)"合成动态透明度
            darkFillPaint = alphaFillPaints[7];
            dynamicPaint.c((int) ((1.0f - ((1.0f - (midAlphaPaint.f() / 255.0f)) * (1.0f - (darkFillPaint.f() / 255.0f)))) * 255.0f));
        }

        // 缩小时用"缩放采样"贴图，避免地面出现摩尔纹/接缝
        boolean useScaledTextures = false;
        if (GameEngine.isPC() && scaleX < 1.0f && scaleY < 1.0f) {
            useScaledTextures = true;
        }
        if (fogOnly) {
            // 原版空块：曾用于 fogOnly 时切换其它绘制状态
        }
        if (!this.isGroundLayer) {
            tilePaint = objectsTexturePaint;
            if (useScaledTextures) {
                tilePaint = objectsScaledTexturePaint;
            }
        } else {
            tilePaint = groundTexturePaint;
            if (useScaledTextures) {
                tilePaint = groundScaledTexturePaint;
            }
        }

        // ---- 5.3 单格重叠量与非 PC 的整数矩形路径 ----
        // tileOverlap：缩小时相邻瓦片各向外扩半像素，遮住采样缝隙
        float tileOverlap = 0.0f;
        boolean useIntegerRects = false;
        if (!GameEngine.isPC()) {
            useIntegerRects = true; // 手机端一律走整数像素绘制
        } else if (fogOnly) {
            if (scaleX < 1.0f || scaleY >= 1.0f) {
                // 原版空块：fogOnly 下曾经也有重叠修正
            }
        } else if (scaleX < 1.0f || scaleY < 1.0f) {
            tileOverlap = 0.5f * scaleX;
        }

        if (scaleX < 0.5f) {
            fogAtlasCache = TileMap.fogTileAtlasCacheHalfScale;
        } else {
            fogAtlasCache = TileMap.fogTileAtlasCacheFullScale;
        }

        short[] tileIds = getTileIds();
        MapTile[] uniqueTiles = tileMap.uniqueTiles;
        RectF worldRect = this.tempRectF;
        Rect intRect = this.tempRect2;
        int layerHeight = this.heightTiles;
        boolean isGround = this.isGroundLayer;
        Rect atlasRect = this.tempRect;

        tileMap.ensureFogCacheAllocated();
        byte[][] fogCurrent = tileMap.fogOfWarCurrent; // 本轮已缓存的"完全遮蔽"掩码
        byte[][] fogNext = tileMap.fogOfWarNext;       // 平滑边缘掩码（127 = 待计算）
        Texture smoothFogTexture = TileMap.fogSmoothAtlasTexture;

        // ---- 5.4 逐格绘制 ----
        for (int tileX = startTileX; tileX < endTileX + 1; tileX++) {
            int tileY = startTileY;
            while (tileY < endTileY + 1) {
                MapTile tile = uniqueTiles[tileIds[(tileX * layerHeight) + tileY]];
                if (tile != null) {
                    byte fogValue = 0;
                    if (drawFog) {
                        fogValue = visibilityData[tileX][tileY];
                    }
                    if (fogValue != skipThreshold) {
                        // 该格在屏幕上的世界矩形（含重叠修正）
                        float left = (tileX * tileWorldWidth) + 0.0f;
                        float top = (tileY * tileWorldHeight) + 0.0f;
                        float right = ((tileX + 1) * tileWorldWidth) + tileOverlap;
                        float bottom = ((tileY + 1) * tileWorldHeight) + tileOverlap;
                        worldRect.a(left - screenOffsetX, top - screenOffsetY, right - screenOffsetX, bottom - screenOffsetY);
                        if (useScaledTextures && !fogOnly) {
                            // 缩放绘制时把坐标取整，减少闪烁
                            worldRect.b = (int) worldRect.b;
                            worldRect.a = (int) worldRect.a;
                        }

                        // ---- 瓦片本体 ----
                        if (!fogOnly) {
                            Tileset tileset = tile.tileset;
                            if (!useIntegerRects) {
                                // 浮点矩形：优先走"已烘焙到迷雾图集"的瓦片，否则逐格渲染
                                if (tile.atlasSlotIndex >= 0) {
                                    graphicsEngine.a(fogAtlasCache.getAtlasTextureForIndex(tile.atlasSlotIndex),
                                            fogAtlasCache.getRectForIndex(tile.atlasSlotIndex), worldRect, tilePaint);
                                } else {
                                    tile.renderTile(graphicsEngine, worldRect, scaleX, tilePaint);
                                }
                            } else {
                                // 手机端：整数矩形，直接从 tileset 贴图上取源矩形
                                intRect.a((int) (left - screenOffsetX), (int) (top - screenOffsetY),
                                        (int) (right - screenOffsetX), (int) (bottom - screenOffsetY));
                                if (tile.atlasSlotIndex >= 0) {
                                    graphicsEngine.b(fogAtlasCache.getAtlasTextureForIndex(tile.atlasSlotIndex),
                                            fogAtlasCache.getRectForIndex(tile.atlasSlotIndex), intRect, tilePaint);
                                } else {
                                    graphicsEngine.a(tileset.tilesetBitmap,
                                            tileset.getTileRectCached(tile.tilesetLocalIndex), intRect, tilePaint);
                                }
                            }
                            // mod 地形覆盖层（水面/特殊地面）只画在地面层
                            if (this.isGroundLayer) {
                                io.github.rwx.mod.registry.TerrainRegistry.drawOverlay(tileMap, tileX, tileY, graphicsEngine, worldRect);
                            }
                        }

                        // ---- 迷雾 ----
                        if (drawFog && isGround && highQualityFog
                                && (fogValue != 0 || fogNext[tileX][tileY] != 0 || fogCurrent[tileX][tileY] != 0)) {
                            if (fogValue >= 5) {
                                // 整块区域：竖直方向合并同值瓦片，一次画一段
                                if (fogOnly && (fogValue == 10 || fogCurrent[tileX][tileY] == 0)) {
                                    int scanY = tileY + 1;
                                    while (scanY < endTileY) {
                                        if (fogValue != visibilityData[tileX][scanY]
                                                || (fogValue != 10 && fogCurrent[tileX][scanY] != 0)) {
                                            break;
                                        } else {
                                            scanY++;
                                        }
                                    }
                                    int lastY = scanY - 1;
                                    if (lastY > tileY) {
                                        worldRect.d += (lastY - tileY) * tileWorldHeight;
                                        tileY = lastY;
                                    }
                                }
                                if (fogValue == 10) {
                                    fogPaint = dynamicPaint; // 中间档：半透明且每帧可变
                                } else {
                                    fogPaint = midAlphaPaint;
                                }
                                intRect.a = (int) worldRect.a;
                                intRect.c = (int) worldRect.c;
                                intRect.b = (int) worldRect.b;
                                intRect.d = (int) worldRect.d;
                                graphicsEngine.a(intRect, fogPaint);
                            } else {
                                // 边缘：用邻格遮蔽掩码选平滑迷雾图块
                                byte mask = fogNext[tileX][tileY];
                                if (mask == 127) {
                                    mask = tileMap.calculateFogNeighborMask(tileX, tileY, visibilityData, (byte) 5);
                                    fogNext[tileX][tileY] = mask;
                                }
                                if (mask != 0) {
                                    int atlasIndex = mask + 128; // 掩码图集从 128 开始编号
                                    if (smoothFogTexture != null) {
                                        TileMap.computeFogAtlasTileRect(atlasIndex, atlasRect);
                                        intRect.a((int) (left - screenOffsetX), (int) (top - screenOffsetY),
                                                (int) (right - screenOffsetX), (int) (bottom - screenOffsetY));
                                        graphicsEngine.b(smoothFogTexture, atlasRect, intRect, midAlphaPaint);
                                    } else if (!tileMap.androidKeyStates[atlasIndex]) {
                                        GameEngine.log("SmoothFog, missing: " + ((int) mask));
                                        tileMap.androidKeyStates[atlasIndex] = true; // 只报一次
                                    }
                                }
                            }

                            // 第二档迷雾（fogValue != 10 时补画），同样的掩码机制
                            if (fogValue != 10) {
                                byte mask2 = fogCurrent[tileX][tileY];
                                if (mask2 == 127) {
                                    mask2 = tileMap.calculateFogNeighborMask(tileX, tileY, visibilityData, (byte) 10);
                                    fogCurrent[tileX][tileY] = mask2;
                                }
                                if (mask2 != 0) {
                                    int atlasIndex2 = mask2 + 128;
                                    if (smoothFogTexture != null) {
                                        TileMap.computeFogAtlasTileRect(atlasIndex2, atlasRect);
                                        intRect.a((int) (left - screenOffsetX), (int) (top - screenOffsetY),
                                                (int) (right - screenOffsetX), (int) (bottom - screenOffsetY));
                                        graphicsEngine.b(smoothFogTexture, atlasRect, intRect, darkFillPaint);
                                    } else if (!tileMap.androidKeyStates[atlasIndex2]) {
                                        GameEngine.log("SmoothFog, missing: " + ((int) mask2));
                                        tileMap.androidKeyStates[atlasIndex2] = true;
                                    }
                                }
                            }
                        }
                    }
                }
                tileY++;
            }
        }
    }

    // ==================== 六、构造与图层识别 ====================

    /** 释放对地图与瓦片数据的引用（换图时调用） */
    /* JADX INFO: renamed from: b */
    public void resetLayer() {
        this.tileIds = null;
        this.properties = null;
        this.tileMap = null;
    }

    /** 直接建一个空图层（编辑器/程序生成地图用）；会立刻分配瓦片数组 */
    public MapLayer(TileMap tileMap, String name, int widthTiles, int heightTiles) {
        this.tileMap = tileMap;
        initNameAndFlags(name);
        this.widthTiles = widthTiles;
        this.heightTiles = heightTiles;
        getTileIds();
    }

    /**
     * 按名字判定图层类型：
     * <ul>
     *   <li>名字含 "items" → 物品/装饰层；</li>
     *   <li>名字等于 "ground" → 地面层；</li>
     *   <li>这两者，以及 "grounddetails"，都算地形层（参与地形/寻路相关逻辑）。</li>
     * </ul>
     */
    /* JADX INFO: renamed from: a */
    void initNameAndFlags(String name) {
        this.name = name;
        Log.d("RustedWarfare", "MapLayer create: " + name);
        if (name != null) {
            this.lowerName = name.toLowerCase(Locale.ENGLISH);
        }
        this.isItemsLayer = this.lowerName.contains("items");
        this.isGroundLayer = this.lowerName.equalsIgnoreCase("ground");
        if (this.isItemsLayer || this.isGroundLayer) {
            this.isTerrainLayer = true;
        }
        if (name != null && name.equalsIgnoreCase("grounddetails")) {
            this.isTerrainLayer = true;
        }
    }

    /**
     * 从 TMX 的 {@code <layer>} 元素构造：
     * 读 name/width/height、{@code <properties>}，再解析 {@code <data>} 块（base64 + zlib/gzip）。
     */
    public MapLayer(TileMap tileMap, Element element) throws MapLoadException {
        NodeList propertyNodes;
        this.tileMap = tileMap;
        initNameAndFlags(element.getAttribute("name"));
        this.widthTiles = Short.parseShort(element.getAttribute("width"));
        this.heightTiles = Short.parseShort(element.getAttribute("height"));
        Element propertiesElement = (Element) element.getElementsByTagName("properties").item(0);
        if (propertiesElement != null && (propertyNodes = propertiesElement.getElementsByTagName("property")) != null) {
            this.properties = new Properties();
            for (int index = 0; index < propertyNodes.getLength(); index++) {
                Element propertyElement = (Element) propertyNodes.item(index);
                this.properties.setProperty(propertyElement.getAttribute("name"), propertyElement.getAttribute("value"));
            }
        }
        Element dataElement = (Element) element.getElementsByTagName("data").item(0);
        if (dataElement == null) {
            throw new MapLoadException("Map is missing <data> element");
        }
        try {
            InputStream decodedStream = decodeCompressedBase64Stream(
                    dataElement.getFirstChild().getNodeValue(),
                    dataElement.getAttribute("encoding"),
                    dataElement.getAttribute("compression"));
            BufferedInputStream bufferedStream = new BufferedInputStream(decodedStream);
            parseTileDataStream(bufferedStream);
            if (bufferedStream != null) {
                bufferedStream.close();
            }
            if (decodedStream != null) {
                decodedStream.close();
            }
        } catch (IOException e) {
            throw new MapLoadException("Unable to decompress base64 block", e);
        }
    }

    // ==================== 七、瓦片数据解析 ====================

    /**
     * 解析解码后的瓦片流：每格 4 字节小端 int（Tiled 的 GID 格式）。
     * <ul>
     *   <li>最高位（bit31）= 水平翻转、bit30 = 垂直翻转、bit29 = 对角翻转；</li>
     *   <li>低 29 位是全局瓦片 id，0 表示空格；</li>
     *   <li>同一 GID 连续出现时复用上一次的 {@link MapTile}（省掉查表与创建），
     *       全图层共用一个 {@code gid → tile} 缓存。</li>
     * </ul>
     * 找不到对应 tileset 时视为地图损坏，直接抛 {@link MapLoadException}。
     */
    /* JADX INFO: renamed from: a */
    void parseTileDataStream(InputStream inputStream) throws IOException, MapLoadException {
        TileMap map = this.tileMap;
        MapTile previousTile = null;
        int previousGid = -1;
        boolean terrainLayer = this.isTerrainLayer;
        HashMap<Integer, MapTile> tileCache = new HashMap<Integer, MapTile>();
        byte[] tileData = readTileData(inputStream);
        int dataOffset = 0;
        for (short tileY = 0; tileY < this.heightTiles; tileY = (short) ((short) (tileY + 1))) {
            for (short tileX = 0; tileX < this.widthTiles; tileX = (short) ((short) (tileX + 1))) {
                int gid = (tileData[dataOffset] & 255)
                        | ((tileData[dataOffset + 1] & 255) << 8)
                        | ((tileData[dataOffset + 2] & 255) << 16)
                        | ((tileData[dataOffset + 3] & 255) << 24);
                dataOffset += 4;
                boolean flippedHorizontally = (gid & Integer.MIN_VALUE) != 0;
                boolean flippedVertically = (gid & 0x40000000) != 0;
                boolean flippedDiagonally = (gid & 0x20000000) != 0;
                gid &= 0x1FFFFFFF; // 去掉三个翻转标志位
                if (flippedHorizontally || flippedVertically || flippedDiagonally) {
                    // 原版空块：本作不使用 TMX 的翻转标志，读到就忽略
                }
                if (gid == 0) {
                    continue; // 空格
                }
                if (previousGid == gid && previousTile != null) {
                    this.setTileAt(tileX, tileY, previousTile, true);
                    continue;
                }
                MapTile cachedTile = tileCache.get(gid);
                if (cachedTile != null) {
                    previousTile = cachedTile;
                    previousGid = gid;
                    this.setTileAt(tileX, tileY, previousTile, true);
                    continue;
                }
                Tileset tileset = map.findTilesetByGlobalTileId(gid);
                if (tileset != null) {
                    previousTile = MapTile.createTile(map, this, tileset, gid - tileset.firstGid, tileX, tileY, terrainLayer);
                    if (previousTile != null) {
                        this.setTileAt(tileX, tileY, previousTile, true);
                        tileCache.put(gid, previousTile);
                    }
                    previousGid = gid;
                    continue;
                }
                throw new MapLoadException("Unable to decode base64 block, could not find tileId: " + gid);
            }
        }
    }

    /** 读满 {@code 宽 × 高 × 4} 字节；遇到 0 字节读（某些流实现会这样）就单字节重试 */
    private byte[] readTileData(InputStream inputStream) throws IOException {
        byte[] tileData = new byte[this.widthTiles * this.heightTiles * 4];
        int bytesRead = 0;
        while (bytesRead < tileData.length) {
            int count = inputStream.read(tileData, bytesRead, tileData.length - bytesRead);
            if (count < 0) {
                throw new IOException("Unexpected end of compressed tile layer");
            }
            if (count == 0) {
                int value = inputStream.read();
                if (value < 0) {
                    throw new IOException("Unexpected end of compressed tile layer");
                }
                tileData[bytesRead++] = (byte) value;
            } else {
                bytesRead += count;
            }
        }
        return tileData;
    }

    // ==================== 八、Base64 / 压缩解码 ====================

    /**
     * 把 TMX 的 {@code <data>} 文本解成原始瓦片字节流。
     * 只支持 {@code encoding="base64"}，压缩支持空（不压缩）、{@code gzip}、{@code zlib}；
     * 其它组合会给出"去 Tiled 首选项里把地图存成 base64+gzip"的提示。
     */
    /* JADX INFO: renamed from: a */
    public static InputStream decodeCompressedBase64Stream(String data, String encoding, String compression) throws MapLoadException {
        InputStream stream;
        if (encoding.equals("base64")) {
            byte[] decoded = decodeBase64(data.toCharArray());
            if ("gzip".equals(compression)) {
                try {
                    stream = new GZIPInputStream(new ByteArrayInputStream(decoded));
                } catch (IOException e) {
                    throw new MapLoadException("Unable to decode block in map", e);
                }
            } else if (VariableScope.nullOrMissingString.equals(compression)) {
                stream = new ByteArrayInputStream(decoded);
            } else if ("zlib".equals(compression)) {
                stream = new InflaterInputStream(new ByteArrayInputStream(decoded));
            } else {
                throw new MapLoadException("Unsupport tiled map compression: " + encoding + "," + compression
                        + " (only gzip base64 is supported, this can be set in Tiled's Preferences)");
            }
            return stream;
        }
        throw new MapLoadException("Unsupport tiled map encoding: " + encoding + "," + compression
                + " (only gzip base64 is supported, this can be set in Tiled's Preferences)");
    }

    /**
     * 解码 base64。
     *
     * <p>先数"有效字符数"（非法字符与 &gt;255 的字符跳过），按 4→3 字节换算输出长度，
     * 再逐字符累积 6 bit 输出整字节；末尾不足一字节的位被丢弃。
     * 最后校验写出的字节数与预算长度一致，不一致说明数据被截断/损坏，直接抛 RuntimeException。
     */
    /* JADX INFO: renamed from: a */
    public static byte[] decodeBase64(char[] chars) {
        int validLength = chars.length;
        byte[] table = base64DecodeTable;
        for (int index = 0; index < chars.length; index++) {
            if (chars[index] > 255 || table[chars[index]] < 0) {
                validLength--;
            }
        }
        int outputLength = (validLength / 4) * 3;
        if (validLength % 4 == 3) {
            outputLength += 2;
        }
        if (validLength % 4 == 2) {
            outputLength++;
        }
        byte[] output = new byte[outputLength];
        int bitCount = 0;
        int accumulator = 0;
        int written = 0;
        for (int index = 0; index < chars.length; index++) {
            byte value = chars[index] > 255 ? (byte) -1 : table[chars[index]];
            if (value >= 0) {
                bitCount += 6;
                accumulator = (accumulator << 6) | value;
                if (bitCount >= 8) {
                    bitCount -= 8;
                    int writeIndex = written;
                    written++;
                    output[writeIndex] = (byte) ((accumulator >> bitCount) & 255);
                }
            }
        }
        if (written != output.length) {
            throw new RuntimeException("Data length appears to be wrong (wrote " + written + " should be " + output.length + ")");
        }
        return output;
    }
}
