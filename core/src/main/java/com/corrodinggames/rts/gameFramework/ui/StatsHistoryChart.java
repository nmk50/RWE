package com.corrodinggames.rts.gameFramework.ui;

import com.corrodinggames.rts.R;
import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.gameFramework.*;
import com.corrodinggames.rts.gameFramework.graphics.GamePaint;
import com.corrodinggames.rts.gameFramework.graphics.GraphicsEngine;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import com.corrodinggames.rts.gameFramework.local.Locale;
import com.corrodinggames.rts.gameFramework.statistics.StatHistoryBuilder;
import com.corrodinggames.rts.gameFramework.statistics.ValueDisplayMode;
import com.corrodinggames.rts.gameFramework.stats.TeamStats;
import io.github.rwx.geometry.Rect;
import io.github.rwx.render.canvas.ArgbColor;
import io.github.rwx.render.canvas.Paint;
import io.github.rwx.render.canvas.Typeface;

import java.util.ArrayList;
import java.util.Iterator;

/**
 * 游戏结束后的统计历史图表面板。
 *
 * <p>两种视图：
 * <ul>
 *   <li>{@link StatsTab#overallStats}：纯文字列表，逐项从 0 递增到最终数值（数字滚动效果）；</li>
 *   <li>其余四个标签：按时间轴画各队伍的曲线，可切换"绝对值 / 相对占比"和"分队伍 / 按颜色合并"。</li>
 * </ul>
 *
 * <p>数据链路：{@link TeamHistory} 保存每个统计项的时间点序列 → {@link StatHistoryBuilder}
 * 汇总出取值区间（min/max/maxTime）并按时间采样成 {@link StatHistory} 快照 → 本类负责绘制。
 *
 * <p>坐标约定（全类通用）：数值由下往上增长；x 轴是游戏时间（毫秒），右端是当前时刻。
 *
 * <p>原版类名为 {@code com.corrodinggames.rts.gameFramework.f.y}。
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.f.y */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/f/y.class */
public class StatsHistoryChart {

    // ==================================================================
    // 1. 数据源与派生图表
    // ==================================================================

    /** 总览页的文字统计项（由 GameStatistic.getGameStatistics 生成） */
    /* JADX INFO: renamed from: e */
    private ArrayList<GameStatistic> statistics;

    /** 当前参与绘制的图表集合：分队伍视图用 teamCharts，合并视图用 combinedTeamCharts */
    /* JADX INFO: renamed from: l */
    private ArrayList<TeamHistoryChart> displayedTeamCharts;

    /** 与 displayedTeamCharts 对应的采样器数组，下标是 StatisticType.ordinal() */
    /* JADX INFO: renamed from: m */
    private StatHistoryBuilder[] statBuilders;

    /** 当前高亮的队伍（鼠标悬停/点击选中的那条曲线），null = 未选中 */
    /* JADX INFO: renamed from: a */
    TeamHistoryChart currentTeamChart;

    /** 上次切标签/切模式的时间戳，用于曲线的"从左到右生长"动画 */
    /* JADX INFO: renamed from: n */
    private long lastTabSwitchTime;

    /** 相对占比视图里的填充贴图（原版从未赋值，恒为 null，走纯色填充分支） */
    /* JADX INFO: renamed from: o */
    private Texture teamTexture;

    /** 标签栏按钮贴图，下标 0..4 对应 StatsTab，5 = 相对/绝对，6 = 分队伍/合并 */
    /* JADX INFO: renamed from: p */
    private Texture[] tabTextures;

    /** teamTexture 的源区域（与 teamTexture 一样，原版未使用） */
    /* JADX INFO: renamed from: q */
    private Rect teamTextureRect;

    /** 一个标签按钮的源矩形（0,0,贴图宽,贴图高），所有按钮共用 */
    /* JADX INFO: renamed from: r */
    private Rect tabRect;

    /** 左侧数值文字画笔（绿色，16px） */
    /* JADX INFO: renamed from: c */
    Paint leftTextPaint;

    /** 右侧数值文字画笔（绿色，16px，右对齐） */
    /* JADX INFO: renamed from: d */
    Paint rightTextPaint;

    // ==================================================================
    // 2. 视图状态
    // ==================================================================

    /** 当前标签页 */
    /* JADX INFO: renamed from: f */
    private StatsTab currentTab = StatsTab.overallStats;

    /** 数值显示方式：绝对值，或占该时刻总量的比例 */
    /* JADX INFO: renamed from: g */
    private ValueDisplayMode valueDisplayMode = ValueDisplayMode.absolute;

    /** 每支队伍一条曲线（原始视图） */
    /* JADX INFO: renamed from: h */
    private ArrayList teamCharts = new ArrayList();

    /** 分队伍视图的采样器，按统计项缓存 */
    /* JADX INFO: renamed from: i */
    private StatHistoryBuilder[] perTeamBuilders = new StatHistoryBuilder[StatisticType.values().length];

    /** 把同色队伍合并后的曲线（例如所有蓝色玩家合成一条） */
    /* JADX INFO: renamed from: j */
    private ArrayList combinedTeamCharts = new ArrayList();

    /** 合并视图的采样器，按统计项缓存 */
    /* JADX INFO: renamed from: k */
    private StatHistoryBuilder[] combinedBuilders = new StatHistoryBuilder[StatisticType.values().length];

    /** 悬浮框里的文本行：第一行是时间，之后每队一行 */
    /* JADX INFO: renamed from: s */
    private ArrayList<String> markerLines = new ArrayList();

    /** 与 markerLines 一一对应的颜色（ARGB） */
    /* JADX INFO: renamed from: t */
    private ArrayList markerColors = new ArrayList();

    /** 悬浮框对应的游戏时刻（毫秒），-1 = 无 */
    /* JADX INFO: renamed from: u */
    private int markerTime = -1;

    /** 上次计算悬浮框时的屏幕坐标：坐标没变就复用 markerLines，避免每帧重建字符串 */
    /* JADX INFO: renamed from: v */
    private int markerX = -1;

    /** 同上，y 坐标 */
    /* JADX INFO: renamed from: w */
    private int markerY = -1;

    /** 通用临时矩形：既用于文字测量，也用于标签按钮、悬浮框布局 */
    /* JADX INFO: renamed from: b */
    Rect workRect = new Rect();

    // ==================================================================
    // 3. 创建与初始化
    // ==================================================================

    /** 用当前对局的有效队伍统计和总览统计项构造图表 */
    /* JADX INFO: renamed from: a */
    public static StatsHistoryChart create() {
        return new StatsHistoryChart(
                GameEngine.getInstance().gameStatistics.getActiveTeamStatistics(),
                GameStatistic.getGameStatistics());
    }

    /**
     * @param teamStatistics 每支参战队伍的统计（StatisticsData）
     * @param gameStatistics 总览页的文字条目
     */
    private StatsHistoryChart(ArrayList teamStatistics, ArrayList gameStatistics) {
        this.statistics = gameStatistics;

        // ---- 3.1 每支队伍一条曲线 ----
        Iterator iterator = teamStatistics.iterator();
        while (iterator.hasNext()) {
            StatisticsData data = (StatisticsData) iterator.next();
            PlayerTeam team = PlayerTeam.getTeamById(data.teamHistory.b());
            this.teamCharts.add(new TeamHistoryChart(
                    data.teamHistory, team.teamName, team.getTeamColorArgb()));
        }

        // ---- 3.2 同色队伍合并：按调色板顺序，把 teamColorId 相同的统计叠加 ----
        for (Integer colorId : PlayerTeam.getTeamColorIds()) {
            ArrayList sameColorTeams = new ArrayList();
            Iterator sameColorIterator = teamStatistics.iterator();
            while (sameColorIterator.hasNext()) {
                StatisticsData data = (StatisticsData) sameColorIterator.next();
                if (PlayerTeam.getTeamById(data.teamHistory.b()).teamColorId == colorId.intValue()) {
                    sameColorTeams.add(data);
                }
            }
            if (!sameColorTeams.isEmpty()) {
                // TeamStatistics 会把多份 TeamHistory 逐点相加
                this.combinedTeamCharts.add(new TeamHistoryChart(
                        new TeamStatistics(sameColorTeams).teamHistory,
                        "Team " + PlayerTeam.getTeamSlotLabel(colorId.intValue()),
                        PlayerTeam.getTeamColorArgbByIndex(colorId.intValue())));
            }
        }

        // ---- 3.3 每个统计项各建一个采样器（两种视图各一套，切换时零成本） ----
        for (StatisticType statisticType : StatisticType.values()) {
            this.perTeamBuilders[statisticType.ordinal()] =
                    new StatHistoryBuilder(statisticType, this.teamCharts);
            this.combinedBuilders[statisticType.ordinal()] =
                    new StatHistoryBuilder(statisticType, this.combinedTeamCharts);
        }

        // 默认从"分队伍 + 绝对值"开始
        this.displayedTeamCharts = this.teamCharts;
        this.statBuilders = this.perTeamBuilders;
        resetView();
    }

    /** 重置到总览页并（重新）创建文字画笔与标签贴图；每次开面板都会调用 */
    /* JADX INFO: renamed from: b */
    public void resetView() {
        this.currentTab = StatsTab.overallStats;
        GameEngine gameEngine = GameEngine.getInstance();

        // 左侧画笔：绿色，左对齐
        this.leftTextPaint = new Paint();
        this.leftTextPaint.a(true);
        this.leftTextPaint.a(Paint.Align.LEFT);
        this.leftTextPaint.a(255, 0, 255, 0);
        gameEngine.setScaledTextSize(this.leftTextPaint, 16.0f);

        // 右侧画笔：绿色，右对齐
        this.rightTextPaint = new Paint();
        this.rightTextPaint.a(true);
        this.rightTextPaint.a(Paint.Align.RIGHT);
        this.rightTextPaint.a(255, 0, 255, 0);
        gameEngine.setScaledTextSize(this.rightTextPaint, 16.0f);

        loadTabTextures();
    }

    /**
     * 加载标签栏贴图。
     * <p>数组长度是 {@code StatsTab.values().length + 2}：前面依次是 5 个页面按钮，
     * 后面两个是"相对/绝对"和"分队伍/合并"开关。
     */
    /* JADX INFO: renamed from: c */
    private void loadTabTextures() {
        GameEngine gameEngine = GameEngine.getInstance();
        this.tabTextures = new Texture[StatsTab.values().length + 2];
        this.tabTextures[0] = gameEngine.renderGraphicsEngine.a(R.drawable.stats_button_info);
        this.tabTextures[1] = gameEngine.renderGraphicsEngine.a(R.drawable.stats_button_income);
        this.tabTextures[2] = gameEngine.renderGraphicsEngine.a(R.drawable.stats_button_armyvalue);
        this.tabTextures[3] = gameEngine.renderGraphicsEngine.a(R.drawable.stats_button_buildingvalue);
        this.tabTextures[4] = gameEngine.renderGraphicsEngine.a(R.drawable.stats_button_totalvalue);
        this.tabTextures[5] = gameEngine.renderGraphicsEngine.a(R.drawable.stats_toggle_relative);
        this.tabTextures[6] = gameEngine.renderGraphicsEngine.a(R.drawable.stats_toggle_teams);
        // 所有按钮共用第一张贴图的尺寸
        this.tabRect = new Rect(0, 0, this.tabTextures[0].m(), this.tabTextures[0].l());
    }

    // ==================================================================
    // 4. 主入口：标签栏 + 内容
    // ==================================================================

    /**
     * 绘制整个面板。
     *
     * @param chartRect   内容区域（切到曲线页时会被裁掉标签栏高度）
     * @param panelRect   整个面板矩形，标签栏贴着它的底边上方排布
     * @param deltaTime   帧时间系数，用于数字/曲线的揭示动画
     * @param drawContent 是否真正绘制曲线（false 时只画标签栏）
     * @param showTabs    是否显示标签栏（结束界面里才显示）
     */
    /* JADX INFO: renamed from: a */
    public void drawChart(Rect chartRect, Rect panelRect, float deltaTime, boolean drawContent, boolean showTabs) {
        GameEngine gameEngine = GameEngine.getInstance();
        GameUI gameUI = gameEngine.gameUI;

        // 默认走总览页；只有"显示了标签栏且切到了曲线页"才会改
        boolean showOverallStats = true;

        if (showTabs) {
            // ---- 4.1 标签栏几何 ----
            int tabCount = StatsTab.values().length;
            int tabHeight = gameEngine.toScreenPixels(30);
            int tabWidth = tabHeight * 2;
            int gap = gameEngine.toScreenPixels(20);
            int tabBarY = (panelRect.d - tabHeight) - gap;

            // 非紧凑模式下总览页按钮是隐藏的，按钮数少一个
            int visibleButtonCount = gameUI.isCompactEndGameUi ? tabCount + 2 : tabCount - 1;
            int x = (int) ((gameEngine.currentScreenWidthPixels / 2.0f)
                    - (((tabWidth * visibleButtonCount) + (gap * (visibleButtonCount - 1))) / 2));

            Paint paint = new Paint();
            Paint dimPaint = new Paint();
            dimPaint.a(100, 255, 255, 255); // 半透明白，用来"压暗"未选中的按钮

            // ---- 4.2 五个页面按钮 ----
            for (int tabIndex = 0; tabIndex < tabCount; tabIndex++) {
                StatsTab statsTab = StatsTab.values()[tabIndex];

                // 非紧凑模式下不显示总览按钮（总览是默认页）
                if (gameUI.isCompactEndGameUi || statsTab != StatsTab.overallStats) {
                    if (gameUI.isRectPressed(x, tabBarY, tabWidth, tabHeight, IconGroup.none, false)) {
                        if (this.currentTab != statsTab) {
                            this.currentTab = statsTab;
                            this.lastTabSwitchTime = System.currentTimeMillis();
                            // 换页后旧的悬浮框坐标失效
                            this.markerTime = -1;
                            this.markerX = -1;
                            this.markerY = -1;
                        }
                        // 点过任意曲线页后就进入紧凑模式（总览按钮此时才出现）
                        if (this.currentTab != StatsTab.overallStats) {
                            gameUI.isCompactEndGameUi = true;
                        }
                    }

                    this.workRect.a(x, tabBarY, x + tabWidth, tabBarY + tabHeight);
                    gameEngine.renderGraphicsEngine.a(gameEngine.gameUI.uiTexture1, this.tabRect, this.workRect, paint);

                    // 选中页用正常亮度，未选中页压暗
                    Paint iconPaint = dimPaint;
                    if (!gameUI.isCompactEndGameUi || this.currentTab == statsTab) {
                        iconPaint = paint;
                    }
                    gameEngine.renderGraphicsEngine.a(this.tabTextures[tabIndex], this.tabRect, this.workRect, iconPaint);

                    x += gap + tabWidth;
                }
            }

            // ---- 4.3 相对/绝对 开关（只在紧凑模式下出现） ----
            int relativeToggleX = x + gap;
            if (gameUI.isCompactEndGameUi) {
                boolean relativeMode = this.valueDisplayMode != ValueDisplayMode.absolute;
                if (gameUI.isRectPressed(relativeToggleX, tabBarY, tabWidth, tabHeight, IconGroup.none, false)) {
                    this.valueDisplayMode = !relativeMode ? ValueDisplayMode.relative : ValueDisplayMode.absolute;
                    this.lastTabSwitchTime = System.currentTimeMillis();
                }

                this.workRect.a(relativeToggleX, tabBarY, relativeToggleX + tabWidth, tabBarY + tabHeight);
                Paint backgroundPaint = paint;
                if (this.currentTab == StatsTab.overallStats) {
                    backgroundPaint = dimPaint;
                }
                gameEngine.renderGraphicsEngine.a(gameEngine.gameUI.uiTexture1, this.tabRect, this.workRect, backgroundPaint);

                // 原版逻辑：已开启相对模式时图标反而用暗色（表示"按下"状态）
                Paint togglePaint = paint;
                if (!relativeMode || this.currentTab == StatsTab.overallStats) {
                    togglePaint = dimPaint;
                }
                gameEngine.renderGraphicsEngine.a(this.tabTextures[5], this.tabRect, this.workRect, togglePaint);

                // ---- 4.4 分队伍/合并 开关 ----
                int teamToggleX = relativeToggleX + gap + tabWidth;
                boolean combinedMode = this.displayedTeamCharts == this.combinedTeamCharts;
                if (gameUI.isRectPressed(teamToggleX, tabBarY, tabWidth, tabHeight, IconGroup.none, false)) {
                    if (!combinedMode) {
                        this.displayedTeamCharts = this.combinedTeamCharts;
                        this.statBuilders = this.combinedBuilders;
                    } else {
                        this.displayedTeamCharts = this.teamCharts;
                        this.statBuilders = this.perTeamBuilders;
                    }
                    this.lastTabSwitchTime = System.currentTimeMillis();
                }

                this.workRect.a(teamToggleX, tabBarY, teamToggleX + tabWidth, tabBarY + tabHeight);
                Paint teamBackgroundPaint = paint;
                if (this.currentTab == StatsTab.overallStats) {
                    teamBackgroundPaint = dimPaint;
                }
                gameEngine.renderGraphicsEngine.a(gameEngine.gameUI.uiTexture1, this.tabRect, this.workRect, teamBackgroundPaint);

                Paint teamTogglePaint = paint;
                if (!combinedMode || this.currentTab == StatsTab.overallStats) {
                    teamTogglePaint = dimPaint;
                }
                gameEngine.renderGraphicsEngine.a(this.tabTextures[6], this.tabRect, this.workRect, teamTogglePaint);
            }

            // ---- 4.5 切换内容区 ----
            if (this.currentTab == StatsTab.overallStats) {
                showOverallStats = true;
            } else {
                showOverallStats = false;
                // 给标签栏让出底部空间
                chartRect.d = tabBarY - gameEngine.toScreenPixels(10);
                if (drawContent) {
                    drawTeamStatsChart(this.currentTab.getStatType(), this.valueDisplayMode, chartRect);
                }
            }
        }

        if (showOverallStats) {
            drawOverallStats(chartRect, deltaTime);
        }
    }

    // ==================================================================
    // 5. 总览页：逐项数字揭示
    // ==================================================================

    /**
     * 总览页：每行 "名称 …… 数值"，名称和数值都按 revealProgress 从 0 逐帧"长"出来。
     *
     * <p>每帧有一个 1.5 的推进预算：已接近完成的行先花掉一部分，剩余预算再给下一行，
     * 于是列表会自上而下依次完成，而不是所有行同时跳变。
     *
     * @param rect      内容区域
     * @param deltaTime 帧时间系数
     */
    /* JADX INFO: renamed from: a */
    private void drawOverallStats(Rect rect, float deltaTime) {
        String valueText;
        GameEngine gameEngine = GameEngine.getInstance();

        // 剩余动画预算：1.5 表示本帧最多把 1.5 行推到"完全显示"
        float remainingBudget = 1.5f;
        int y = rect.b + gameEngine.toScreenPixels(25);
        int rightEdge = rect.d();

        // 用 "123|" 量一次行高
        this.leftTextPaint.a("123|", 0, "123|".length(), this.workRect);
        float rowHeight = this.workRect.c() + 6;

        for (GameStatistic statistic : this.statistics) {
            // ---- 5.1 推进揭示进度 ----
            if (statistic.revealProgress != 1.0f && remainingBudget > 0.0f) {
                // Utility.distanceSq 在这里是"朝目标推进"的辅助函数，不是几何距离
                statistic.revealProgress = Utility.distanceSq(
                        statistic.revealProgress, 1.0f, 0.01f * remainingBudget * deltaTime);
                remainingBudget -= 1.0f - statistic.revealProgress;
            }
            float progress = Utility.clampTo255(statistic.revealProgress, 0.0f, 1.0f);

            // ---- 5.2 数值文本 ----
            if (statistic.stringValue != null) {
                valueText = statistic.stringValue;
            } else {
                valueText = VariableScope.nullOrMissingString
                        + ((int) (statistic.numericValue * progress));
                if (progress <= 0.0f) {
                    valueText = " "; // 0% 时画空格，避免出现一个孤零零的 0
                }
            }

            // ---- 5.3 名称逐字揭示：按进度截断，未完成处补下划线 ----
            String name = statistic.name;
            float nameProgress = Utility.clampTo255(statistic.revealProgress * 2.2f, 0.0f, 1.0f);
            int visibleChars = 0;
            if (nameProgress > 0.0f) {
                visibleChars = (int) (name.length() * nameProgress);
            }
            int clampedChars = Utility.distance(visibleChars, 0, name.length());
            String cursor = VariableScope.nullOrMissingString;
            if (clampedChars > 0 && clampedChars < name.length() - 1) {
                cursor = "_";
            }

            // 用空格补齐到原长度，保证右侧数值列不会随揭示进度左右晃动；
            // 原版两处偏移都用 leftTextPaint 取宽度（两个 Paint 字号相同），保持一致
            gameEngine.renderGraphicsEngine.a(
                    name.substring(0, clampedChars) + cursor
                            + Utility.repeat(" ", (name.length() + cursor.length()) - clampedChars),
                    rightEdge - (8.0f * this.leftTextPaint.k()),
                    y,
                    this.leftTextPaint);

            gameEngine.renderGraphicsEngine.a(
                    valueText,
                    rightEdge + (8.0f * this.leftTextPaint.k()),
                    y,
                    this.rightTextPaint);

            y = (int) (y + rowHeight);
        }
    }

    // ==================================================================
    // 6. 曲线页入口
    // ==================================================================

    /** 用全局渲染引擎绘制曲线页 */
    /* JADX INFO: renamed from: a */
    private void drawTeamStatsChart(StatisticType statisticType, ValueDisplayMode valueDisplayMode, Rect rect) {
        drawTeamStatsChart(GameEngine.getInstance().renderGraphicsEngine, statisticType, valueDisplayMode, rect);
    }

    /**
     * 曲线页：标题 + 坐标轴 + 各队伍曲线（或堆叠占比）+ 十字标记。
     *
     * <p>布局：
     * <pre>
     *   [标题]
     *   y 轴刻度 |  绘图区（左右留白给 x/y 轴标签）  |  x 轴时间标签
     * </pre>
     *
     * @param graphicsEngine 渲染引擎（显式传入便于在同一帧内复用）
     * @param statisticType  要画的统计项
     * @param displayMode    绝对值或相对占比
     * @param rect           内容区域
     */
    /* JADX INFO: renamed from: a */
    private void drawTeamStatsChart(GraphicsEngine graphicsEngine, StatisticType statisticType,
                                    ValueDisplayMode displayMode, Rect rect) {
        GameEngine gameEngine = GameEngine.getInstance();
        GameUI gameUI = gameEngine.gameUI;
        StatHistoryBuilder builder = this.statBuilders[statisticType.ordinal()];

        // 切换标签/模式后的生长动画进度（250ms 走完全程）
        float revealTime = (float) (System.currentTimeMillis() - this.lastTabSwitchTime) / 250.0F;

        // ---- 6.1 画笔 ----
        Paint labelPaint = new Paint();
        labelPaint.a(255, 0, 255, 0);
        labelPaint.a(true);
        labelPaint.c(true); // 抗锯齿
        labelPaint.a(Typeface.a(Typeface.c, 0));
        gameEngine.setScaledTextSize(labelPaint, 14.0F);

        Paint centeredPaint = new Paint(labelPaint);
        centeredPaint.a(Paint.Align.CENTER);
        gameEngine.setScaledTextSize(centeredPaint, 14.0F);

        Paint axisPaint = new Paint();
        axisPaint.a(2.0F);
        if (GameEngine.isIOSVersion) {
            axisPaint.a(3.0F); // iOS 上线条偏细，加粗补偿
        }
        axisPaint.a(Paint.Cap.ROUND);

        Rect plotRect = new Rect();
        Paint titlePaint = gameUI.buildingPreviewInvalidPaint;

        // ---- 6.2 标题（统计项本地化名） ----
        String title = Locale.get("gui.leaderboard.type." + statisticType.name());
        titlePaint.a(title, 0, title.length(), this.workRect);
        graphicsEngine.a(title, rect.d(), rect.b + this.workRect.c(), titlePaint);

        // 绘图区上下留出标题高度 + 3px 边距
        plotRect.b = rect.b + this.workRect.c() + 3;
        plotRect.d = rect.d - this.workRect.c() - 3;

        int valueRange = Math.max(1, builder.b - builder.c);
        float pixelsPerValue = (float) plotRect.c() / valueRange;

        // 左下角的时间 "0:00"：先量宽，再让绘图区左边界避开它的一半
        String zeroTimeLabel = Utility.formatDuration(0L);
        int labelWidth = graphicsEngine.b(zeroTimeLabel, centeredPaint);
        graphicsEngine.a(zeroTimeLabel, rect.a + labelWidth / 2, rect.d, centeredPaint);
        plotRect.a = rect.a + labelWidth / 2;

        // 用 "123|" 量行高（用于 y 轴标签垂直居中）
        String measureText = "123|";
        labelPaint.a(measureText, 0, measureText.length(), this.workRect);
        int lineHeight = this.workRect.c();

        // ---- 6.3 y 轴与右侧刻度 ----
        if (displayMode == ValueDisplayMode.absolute) {
            String maxLabel = TeamStats.formatValue(builder.a.a(), builder.b);
            String minLabel = TeamStats.formatValue(builder.a.a(), builder.c);
            labelWidth = Math.max(graphicsEngine.b(maxLabel, labelPaint),
                    graphicsEngine.b(minLabel, labelPaint));
            plotRect.c = rect.c - labelWidth - 2;

            int halfLineHeight = lineHeight / 2;
            graphicsEngine.b(plotRect, gameUI.minimapBorderPaint); // 边框
            axisPaint.b(-13619152); // 深灰网格线

            // 0%,25%,50%,75%,100% 五条横向刻度线
            for (int step = 0; step <= 4; step++) {
                float value = builder.c + (float) valueRange * step / 4.0F;
                float lineY = plotRect.d - (value - builder.c) * pixelsPerValue;
                String stepLabel = TeamStats.formatValue(builder.a.a(), (int) value);
                graphicsEngine.a(stepLabel, plotRect.c + 2, lineY + halfLineHeight, labelPaint);
                if (step > 0 && step < 4) {
                    graphicsEngine.a(plotRect.a, lineY, plotRect.c, lineY, axisPaint);
                }
            }
        } else {
            // 相对模式不显示 y 轴刻度，右侧只留 10px 边距
            plotRect.c = rect.c - gameEngine.toScreenPixels(10);
        }

        // x 轴最大值标签（当前游戏时长）
        String maxTimeLabel = Utility.formatDuration((long) (builder.d / 1000));
        labelWidth = graphicsEngine.b(maxTimeLabel, centeredPaint);
        graphicsEngine.a(maxTimeLabel, plotRect.c, rect.d, centeredPaint);

        // 时间 → 像素
        float pixelsPerMs = (float) plotRect.b() / builder.d;

        // ---- 6.4 曲线内容 ----
        if (displayMode == ValueDisplayMode.absolute) {
            drawPasses:
            for (int pass = 0; pass <= 2; pass++) {
                Iterator<TeamHistoryChart> chartIterator = this.displayedTeamCharts.iterator();

                while (true) {
                    TeamHistoryChart chart;
                    IntLookupTable<Point2i> valuePoints;
                    short alpha;
                    boolean isBackdropPass;

                    // 取下一条曲线，并决定它在当前 pass 下的透明度
                    while (true) {
                        if (!chartIterator.hasNext()) {
                            // 本遍画完，进入下一遍
                            continue drawPasses;
                        }

                        chart = chartIterator.next();
                        valuePoints = chart.teamHistory.a(statisticType);
                        isBackdropPass = pass == 0;

                        if (!isBackdropPass) {
                            alpha = 220;
                            if (this.currentTeamChart != null) {
                                if (chart == this.currentTeamChart) {
                                    alpha = 255;
                                } else {
                                    alpha = 50;
                                }
                            }
                            break;
                        }

                        // 底色遍只处理纯黑队伍（-16777216 = 0xFF000000）
                        if (chart.teamColor == -16777216) {
                            alpha = 255;
                            if (this.currentTeamChart != null) {
                                if (chart == this.currentTeamChart) {
                                    alpha = 255;
                                } else {
                                    alpha = 50;
                                }
                            }
                            break;
                        }
                    }

                    // pass 2 只画选中项；pass 1 只画非选中项；pass 0 全画
                    if (pass == 2 ? chart == this.currentTeamChart
                            : pass != 1 || chart != this.currentTeamChart) {
                        Point2i point = valuePoints.get(0);
                        float previousX = plotRect.a;
                        float previousY = plotRect.d - pixelsPerValue * (point.y - builder.c);

                        // 阶梯折线：先横着走到下一个时间点，再竖着跳到新数值
                        for (int i = 1; i < valuePoints.size(); i++) {
                            point = valuePoints.get(i);
                            float x = plotRect.a + pixelsPerMs * point.x;
                            float y = plotRect.d - pixelsPerValue * (point.y - builder.c);

                            // 从左向右渐显：曲线越靠右，出现得越晚
                            int lineAlpha = (int) (alpha * Math.min(1.0F,
                                    Math.max(0.0F, revealTime - (float) point.x / builder.d)));
                            GamePaint paint = chart.getPaintForAlpha(lineAlpha, isBackdropPass);

                            graphicsEngine.a(previousX, previousY, x, previousY, paint);
                            graphicsEngine.a(x, previousY, x, y, paint);

                            previousX = x;
                            previousY = y;
                        }
                    }
                }
            }
        } else {
            // ---- 6.5 相对模式：按时间片的堆叠面积 ----
            ArrayList snapshots = builder.e;
            StatHistory previousSnapshot = (StatHistory) snapshots.get(0);

            for (int snapshotIndex = 1; snapshotIndex < snapshots.size(); snapshotIndex++) {
                StatHistory snapshot = (StatHistory) snapshots.get(snapshotIndex);
                float leftX = plotRect.a + pixelsPerMs * previousSnapshot.historySize;
                float rightX = plotRect.a + pixelsPerMs * snapshot.historySize;
                float bottomY = plotRect.d;
                float chartHeight = plotRect.c();

                // 自下而上逐队累加
                for (int teamIndex = 0; teamIndex < this.displayedTeamCharts.size(); teamIndex++) {
                    float ratio = previousSnapshot.getRatio(teamIndex);
                    float topY = bottomY - chartHeight * ratio;

                    if (ratio > 0.0F) {
                        TeamHistoryChart chart = this.displayedTeamCharts.get(teamIndex);
                        float fade = Math.min(1.0F, Math.max(0.0F,
                                revealTime - (float) previousSnapshot.historySize / builder.d));
                        GamePaint paint = chart.getPaintForAlpha((int) (fade * 255.0F), false);

                        this.workRect.a((int) leftX, (int) (topY + 0.5F),
                                (int) rightX, (int) (bottomY + 0.5F));
                        if (this.teamTexture != null) {
                            graphicsEngine.a(this.teamTexture, this.teamTextureRect, this.workRect, paint);
                        } else {
                            graphicsEngine.b(this.workRect, paint);
                        }
                    }

                    bottomY = topY;
                }

                previousSnapshot = snapshot;
            }
        }

        // ---- 6.6 十字标记与悬浮框 ----
        if (plotRect.b((int) gameUI.selectionBoxStartX, (int) gameUI.selectionBoxStartY)) {
            // 把指针限制在绘图区内，避免提示框算出区外的时间
            gameUI.forceModifiersInsideRect(plotRect.a, plotRect.b, plotRect.b(), plotRect.c());
            axisPaint.b(-1);
            graphicsEngine.a(gameUI.selectionBoxStartX, plotRect.b,
                    gameUI.selectionBoxStartX, plotRect.d, axisPaint);

            int screenX = (int) gameUI.selectionBoxStartX;
            int screenY = (int) gameUI.selectionBoxStartY;
            int timeAtCursor = (int) ((gameUI.selectionBoxStartX - plotRect.a) / pixelsPerMs);

            // 坐标变化时才重建行文本
            if (this.markerX != screenX || this.markerY != screenY) {
                this.markerX = screenX;
                this.markerY = screenY;
                this.markerTime = timeAtCursor;

                this.markerLines.clear();
                this.markerColors.clear();
                this.markerLines.add(Utility.formatDuration((long) (this.markerTime / 1000)));
                this.markerColors.add(-1); // 白色

                // 找出离指针最近（30px 内）的曲线，作为高亮对象
                TeamHistoryChart nearestChart = null;
                if (displayMode == ValueDisplayMode.absolute) {
                    float nearestDistance = 30.0F;
                    for (TeamHistoryChart chart : this.displayedTeamCharts) {
                        TeamHistory teamHistory = chart.teamHistory;
                        int value = teamHistory.a(statisticType, this.markerTime);
                        float lineY = plotRect.d - pixelsPerValue * (value - builder.c);
                        float distance = Utility.abs(lineY - gameUI.selectionBoxStartY);
                        if (distance < nearestDistance) {
                            nearestDistance = distance;
                            nearestChart = chart;
                        }
                    }
                }
                this.currentTeamChart = nearestChart;

                // 每支队伍一行 "数值 队名"；非高亮队伍颜色压到 alpha 60
                for (TeamHistoryChart chart : this.displayedTeamCharts) {
                    TeamHistory teamHistory = chart.teamHistory;
                    int value = teamHistory.a(statisticType, this.markerTime);
                    String line = TeamStats.formatValue(builder.a.a(), value) + " " + chart.teamName;
                    this.markerLines.add(line);

                    int color = chart.teamColor;
                    if (this.currentTeamChart != null && this.currentTeamChart != chart) {
                        byte dimAlpha = 60;
                        color = ArgbColor.a(dimAlpha,
                                ArgbColor.b(color), ArgbColor.c(color), ArgbColor.d(color));
                    }
                    this.markerColors.add(color);
                }
            }

            // 悬浮框：左上角贴绘图区，宽高按内容撑开
            this.workRect.a = plotRect.a + gameEngine.toScreenPixels(5);
            this.workRect.b = plotRect.b + gameEngine.toScreenPixels(5);
            this.workRect.d = this.workRect.b + gameEngine.toScreenPixels(5)
                    + lineHeight * this.markerLines.size();

            // 以最长的一行定宽
            String longestLine = "";
            for (String line : this.markerLines) {
                if (longestLine.length() < line.length()) {
                    longestLine = line;
                }
            }
            int textWidth = graphicsEngine.b(longestLine, labelPaint);
            this.workRect.c = this.workRect.a + gameEngine.toScreenPixels(10) + textWidth;

            graphicsEngine.b(this.workRect, gameUI.minimapPaint);

            // 逐行绘制，每行用自己的队伍颜色
            int textY = this.workRect.b + lineHeight + 3;
            for (int lineIndex = 0; lineIndex < this.markerLines.size(); lineIndex++) {
                labelPaint.b((Integer) this.markerColors.get(lineIndex));
                graphicsEngine.a((String) this.markerLines.get(lineIndex),
                        this.workRect.a + 3, textY, labelPaint);
                textY += lineHeight;
            }
        } else {
            this.currentTeamChart = null;
        }
    }
}
