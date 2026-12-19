package com.corrodinggames.rts.game.map;

/**
 * 地图加载期间对任务引擎的最小生命周期契约。
 *
 * <p>{@link TileMap} 原本直接 {@code new MissionEngine()} 并读写
 * {@code GameEngine.missionEngine}，形成 {@code game.map → gameFramework.mission}
 * 的反向依赖。把这三个动作收敛成本接口后，地图层只依赖“能创建/清空任务引擎、
 * 能判断迷雾共享规则”，实现仍留在装配层（{@code GameLogic}）。
 *
 * <p>实现必须在 {@link TileMap#setMissionLifecycle} 注入；未注入时
 * {@link TileMap#loadMapFromStream} 会抛 {@link IllegalStateException}。
 */
public interface MapMissionLifecycle {

    /** 解析地图中段清空任务引擎，等价于原来的 {@code gameEngine.missionEngine = null}。 */
    void clearMissionEngine();

    /**
     * 创建新的任务引擎并立即加载地图，保持“先赋值、再 {@code loadMap}”的顺序。
     *
     * @param mapLoadFlags 原样传给 {@code MissionEngine.loadMap(boolean)}
     */
    void loadMissionEngine(boolean mapLoadFlags) throws MapLoadException;

    /**
     * 是否按“与友军共享视野”处理迷雾，等价于原表达式的德摩根展开：
     * {@code missionEngine == null || missionEngine.isSkirmishMode() || missionEngine.isShareFogWithAllies()}。
     *
     * <p>求值顺序必须是 null → skirmish → share，调用方只做取反。
     */
    boolean shouldShareFogWithAllies();
}
