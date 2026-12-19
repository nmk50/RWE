package com.corrodinggames.rts.gameFramework.pathfinding;

import com.corrodinggames.rts.game.map.TileMap;
import com.corrodinggames.rts.game.units.UnitMovementType;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.pathfinding.PathEngine;
import com.corrodinggames.rts.gameFramework.utility.Debug;
import com.corrodinggames.rts.gameFramework.utility.Log;
import io.github.rwx.render.canvas.Paint;

import java.util.Iterator;
import java.util.LinkedList;

/**
 * 单条路径的求解器。每个 {@link PathEngine} 持有一批 PathSolver，每个求解器跑在自己的守护线程上，
 * 通过 {@link #submitPath(Path)} 提交任务、由工作线程在 {@link #run()} 里取出求解、把结果写回 Path，
 * 再 {@code notifyAll} 唤醒等待方（{@code PathEngine.G} 这把锁）。
 *
 * <p>求解分两种：
 * <ul>
 *   <li>普通 {@link Path}：双向栅格 A*（{@link #findPath()}），两侧各自从起点/终点生长，在某一格"对上"即停止；</li>
 *   <li>{@link DynamicUnitPath}：一次性生成整张 {@link FlowField} 流场（{@link #buildFlowField()}），
 *       之后单位只需查表得到前进方向，适合大量单位共享同一目标。</li>
 * </ul>
 *
 * <p>方向用 0..7 表示（{@link #computeTurnCost(int,int)}、{@link #computeTurnCostWithFacing(int,int)} 与 PathPoint 的 m 低 3 位一致）：
 * <pre>
 *   5(+x-y) 6(0,-y) 7(+x,-y)      按顺时针排列：
 *   4(-x)    +       0(+x)        0=东 1=东南 2=南 3=西南 4=西 5=西北 6=北 7=东北
 *   3(-x+y) 2(0,+y) 1(+x,+y)      即 tileX += dx[dir]; tileY += dy[dir]，y 轴朝下
 * </pre>
 *
 * <p>每个方格上有三份代价数组（来自 {@link PathCostMap}）与一份"本世代"标记：
 * <ul>
 *   <li>{@code b} 地形代价、{@code c} 建筑代价、{@code d} 物体代价，任一为 -1 即不可通行；</li>
 *   <li>{@code e} 孤岛分组号（判断"终点在一座孤岛上"时把目标改到最近的同组格子）；</li>
 *   <li>{@code f} 净空等级 0..4，越开阔代价越低，用于让路径贴在路中间走；</li>
 *   <li>{@code l}/{@code m} 是每个格子、每个方向（0 正常 / 1 反向）一份的"开放代价"和"标志位"，
 *       标志位 bit0..2 存进入方向、bit3 表示"已在反向侧闭合"、bit4 表示"本世代已闭合"。
 *       {@link #i} 是世代基准值，任何 {@code l[..] >= i} 就表示"本世代访问过"，避免每次求解清空数组。</li>
 * </ul>
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.k.o */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/k/o.class */
public final class PathSolver implements Runnable {

    // ==================== 一、外部依赖与地图数据 ====================

    /** 拥有本求解器的寻路引擎；{@code C.G} 是"路径结果已就绪"的全局锁 */
    private final PathEngine C;

    /** 地形代价（来自 PathCostMap，-1 = 不可通行） */
    public byte[] b;

    /** 建筑占据代价（-1 = 不可通行） */
    public byte[] c;

    /** 物体占据代价（-1 = 不可通行） */
    public byte[] d;

    /** 孤岛分组号（相同值的格子属于同一块连通区域，-1 表示不参与分组） */
    public short[] e;

    /** 净空等级 0..4（4 = 最开阔），仅用于代价微调，不影响可达性 */
    public byte[] f;

    /** 当前正在求解的路径；非 null 表示有任务排队 */
    private Path D;

    /** 地图宽（格） */
    int g;

    /** 地图高（格） */
    int h;

    /** 每个方向一份的"开放代价"，索引 {@code [方向侧][格]}；-1 表示尚未访问 */
    int[][] l;

    /** 每个方向一份的标志位，索引 {@code [方向侧][格]}；见类注释 */
    byte[][] m;

    /** 当前路径使用的代价图（随路径的 movementType 切换，可能逐路径不同） */
    PathCostMap n;

    /**
     * 静态共享的"空路径"占位：3 个 (-9,-9) 点。
     * {@link DynamicUnitPath} 走流场、不需要瓦片路径，就把这份常量链表交给 Path；
     * 任何求解器都不会往里加点，所以可以安全共享。
     */
    static LinkedList t = new LinkedList();

    /** 求解器编号分配器（静态，供线程命名与调试） */
    static int u;

    /** 本求解器的编号 */
    int v;

    /** 工作线程，由 {@link #startWorkerThread()} 创建 */
    Thread w;

    /** 本次求解开始时间（毫秒），用于调试日志 */
    long y;

    /** 本次求解结束时间（毫秒），用于调试日志 */
    long z;

    /** 工作线程存活标志，false 时 {@link #run()} 的循环退出 */
    boolean a = true;

    /**
     * 世代基准值。每次求解调用 {@link #advanceGeneration()} 把它加上"地图格数 × 42 + 1"，
     * 于是上一轮的标记自动"过期"，无需清空 {@code l}/{@code m}。
     */
    int i = 5;

    /** 原版保留但未使用的槽位（保持字段布局不变） */
    int j = 0;

    /** 原版保留但未使用的槽位（保持字段布局不变） */
    int k = 0;

    /** 正常侧（从起点生长）的开放列表 */
    final PathOpenListPool o = new PathOpenListPool();

    /** 反向侧（从终点生长）的开放列表 */
    final PathOpenListPool p = new PathOpenListPool();

    /** 复用的"当前节点"临时点，避免每步 new */
    final PathPoint q = new PathPoint();

    /** 复用的"邻居/回溯"临时点，避免每步 new */
    final PathPoint r = new PathPoint();

    /** true = 空闲可接任务；提交路径时置 false，结果写回后置 true */
    public volatile boolean s = true;

    /** 工作线程的等待/唤醒监视器（run() 里 wait） */
    Object x = new Object();

    /** 用于唤醒等待结果的调用方（与 PathEngine.G 配合使用） */
    Object A = new Object();

    /** 调试绘制用画笔（原版保留） */
    Paint B = new Paint();

    // ==================== 二、任务提交与线程生命周期 ====================

    /**
     * 提交一条路径给本求解器，并立即绑定代价图。
     * 同一求解器同时只能有一条路径在算，否则直接抛错（调用方保证不会并发提交）。
     */
    public void submitPath(Path path) {
        if (!this.s) {
            throw new RuntimeException("setupNewPath: last path not yet finished");
        }
        this.s = false;
        linkToPath(path.movementType, path);
        // 这里只是"已绑定"，真正的求解在 run() → solveCurrentPath() 里做
        path.isSolved = true;
        this.D = path;
    }

    /** 唤醒工作线程（提交路径后由调用方调用；{@code w} 必须已创建） */
    public void wakeWorker() {
        if (this.w == null) {
            throw new RuntimeException("thread==null");
        }
        synchronized (this.x) {
            this.x.notifyAll();
        }
    }

    /**
     * 工作线程主循环：没有任务时在 {@code x} 上睡，有任务时求解并发布结果。
     * 循环体末尾不清理异常——线程内异常交给全局未捕获异常处理器处理。
     */
    @Override // java.lang.Runnable
    public void run() {
        GameEngine.setupUncaughtExceptionHandler();
        while (this.a) {
            synchronized (this.x) {
                if (this.D == null) {
                    try {
                        this.x.wait();
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            }
            if (this.D != null) {
                solveCurrentPath();
            }
        }
    }

    static {
        // 三条占位点：Path 的路径长度恒为 3 时表示"走流场，没有瓦片路径"
        t.add(new PathPoint((short) -9, (short) -9));
        t.add(new PathPoint((short) -9, (short) -9));
        t.add(new PathPoint((short) -9, (short) -9));
        u = 0;
    }

    /**
     * 求解当前路径并发布结果。
     * 先算，再在 {@code PathEngine.G} 锁内把点链表交给 Path、清空代价引用、置空闲，最后唤醒所有等待者。
     */
    public void solveCurrentPath() {
        LinkedList result;
        if (this.D instanceof DynamicUnitPath) {
            // 动态单位路径：算流场，瓦片路径给占位常量
            solveFlowField();
            result = t;
        } else {
            result = findPath();
        }
        synchronized (this.C.G) {
            this.D.f(); // 释放 Path 持有的代价数组引用
            this.b = null;
            this.c = null;
            this.d = null;
            this.e = null;
            this.f = null;
            this.D.a(result); // 写回路径点
            this.D = null;
            this.s = true;
            this.C.G.notifyAll();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /** 构造：只记下所属引擎并分配编号；代价数据等真正求解时才绑定 */
    public PathSolver(PathEngine pathEngine) {
        this.C = pathEngine;
        int id = u;
        u = id + 1;
        this.v = id;
    }

    /** 创建并启动工作线程（高优先级、守护线程） */
    public synchronized void startWorkerThread() {
        if (this.w != null) {
            throw new RuntimeException("thread!=null");
        }
        this.w = new Thread(this);
        this.w.setName("PathSolver-" + this.v);
        this.w.setPriority(10);
        this.w.setDaemon(true);
        this.w.start();
    }

    // ==================== 三、地图尺寸与世代推进 ====================

    /** 换地图时重建"每格 × 每方向"的两组数组 */
    public void setupMap(TileMap tileMap) {
        this.g = tileMap.groundLayer.widthTiles;
        this.h = tileMap.groundLayer.heightTiles;
        this.l = new int[2][this.g * this.h];
        this.m = new byte[2][this.g * this.h];
        advanceGeneration();
    }

    /**
     * 推进世代。
     * 正常情况下只需把 {@code i} 抬高一个足够大的步长（每格 42 个计数），上一轮的标记就全部失效；
     * 只有在计数器接近溢出/已经回绕时才真正把 {@code l} 填成 -1 重新开始。
     *
     * <p>原版的判断里还挂着恒为假的 {@code 0 != 0}（反编译遗留的常量折叠残留），保留原样。
     */
    public void advanceGeneration() {
        int step = (this.g * this.h * 42) + 1;
        this.i += step;
        if (this.i > Integer.MAX_VALUE - step || this.i < 0 || 0 != 0) {
            this.i = 5;
            for (int side = 0; side < 2; side++) {
                for (int x = 0; x < this.g; x++) {
                    for (int y = 0; y < this.h; y++) {
                        this.l[side][(x * this.h) + y] = -1;
                    }
                }
            }
        }
    }

    // ==================== 四、单格通行代价 ====================

    /**
     * 某格能否站上去：三份代价任一为 -1 即不可通行。
     * 可通行时返回"进入该格的额外代价"（地形 + 建筑 + 物体 × 10）。
     */
    public final int getTileEntryCost(int x, int y) {
        int index = (x * this.h) + y;
        if (this.b[index] == -1 || this.c[index] == -1 || this.d[index] == -1) {
            return -1;
        }
        return this.b[index] + this.c[index] + (this.d[index] * 10);
    }

    // ==================== 五、把路径绑定到本求解器 ====================

    /**
     * 绑定路径：取出该移动类型的代价图，并把路径上预先算好的各份代价数组挂到本求解器。
     * 三份代价数组缺一不可（Path 侧应已调用过 e() 填充）。
     */
    public void linkToPath(UnitMovementType unitMovementType, Path path) {
        if (unitMovementType == null) {
            throw new RuntimeException("MovementType is null");
        }
        PathCostMap costMap = this.C.getCostMap(unitMovementType);
        if (costMap == null) {
            throw new RuntimeException("Could not get costs for:" + unitMovementType.toString());
        }
        this.n = costMap;
        this.b = path.y;
        this.c = path.z;
        this.d = path.A;
        this.e = path.B;
        this.f = path.C;
        if (this.b == null) {
            throw new RuntimeException("linkToPath failed mapCosts_mapCosts is null");
        }
        if (this.c == null) {
            throw new RuntimeException("linkToPath failed mapCosts_buildingCosts is null");
        }
        if (this.d == null) {
            throw new RuntimeException("linkToPath failed mapCosts_objectCosts is null");
        }
    }

    /**
     * 埋入起点。代价先设为世代基准值（表示"本世代已访问"），标记为端点（允许八方向展开），
     * 最后清掉"已闭合"位——起点是开放节点。
     *
     * @param facingAngle 起始朝向（度），null 表示不关心朝向（方向按 0 处理）。
     *                    它只影响第一步的转向惩罚与流场起点方向，不限制出发点。
     */
    public void seedStartPoint(UnitMovementType unitMovementType, short startX, short startY, Float facingAngle) {
        if (PathEngine.a) {
            Log.d("RustedWarfare", "path start is:" + ((int) startX) + "," + ((int) startY));
        }
        PathPoint point = new PathPoint(startX, startY);
        point.a(this, (byte) 0, this.i);
        if (facingAngle == null) {
            point.a(this, (byte) 0, (byte) 0);
            point.b(this, (byte) 0, true);
        } else {
            point.a(this, (byte) 0, facingAngle.floatValue());
            point.b(this, (byte) 0, true);
        }
        point.a(this, (byte) 0, false);
    }

    /**
     * 埋入终点（反向侧的种子）。同样标记为端点、开放。
     * {@code goalRadius} 由调用方单独通过字段/参数传入求解过程，这里不写入格子。
     */
    public void seedEndPoint(short endX, short endY, short goalRadius) {
        if (PathEngine.a) {
            Log.d("RustedWarfare", "path end is:" + ((int) endX) + "," + ((int) endY) + " size:" + ((int) goalRadius));
        }
        PathPoint point = new PathPoint(endX, endY);
        point.a(this, (byte) 1, (byte) 0);
        point.b(this, (byte) 1, true);
        point.a(this, (byte) 1, this.i);
        point.a(this, (byte) 1, false);
    }

    // ==================== 六、转向代价 ====================

    /**
     * 转向代价（普通档）：方向差按环形取最小，直行 0、45° 4、90° 21、135° 25。
     * 八方向差 0..4，4 以上取 8-差（即反向绕回来）。
     */
    static int computeTurnCost(int fromDirection, int toDirection) {
        if (fromDirection == toDirection) {
            return 0;
        }
        int delta = fromDirection - toDirection;
        if (delta < 0) {
            delta = -delta;
        }
        if (delta > 4) {
            delta = 8 - delta;
        }
        if (delta == 1) {
            return 4;
        }
        return delta == 2 ? 21 : 25;
    }

    /**
     * 转向代价（"起始朝向已知"档，Path.k 为 true 时使用）。
     * 与 {@link #computeTurnCost(int,int)} 的差别：90° 给 21、135° 给 25，但 180° 与 135°(=差 3/5) 给更小的值，
     * 也就是对"掉头"更宽容——这是原版针对已知朝向的坦克类单位调出来的表，保留原样。
     */
    static int computeTurnCostWithFacing(int fromDirection, int toDirection) {
        if (fromDirection == toDirection) {
            return 0;
        }
        int delta = Math.abs(fromDirection - toDirection);
        if (delta > 4) {
            delta = 8 - delta;
        }
        if (delta == 1) {
            return 4;
        }
        if (delta == 2) {
            return 21;
        }
        if (delta == 3) {
            return 4;
        }
        return (delta == 4 || delta == 5) ? 0 : 25;
    }

    // ==================== 七、双向栅格 A* ====================

    /**
     * 普通路径求解，返回从起点到终点（含两端）的 {@link PathPoint} 链表。
     *
     * <p>流程：
     * <ol>
     *   <li>参数整理：起点/终点、目标半径、净空权重、调试开关；</li>
     *   <li>终点修正（两轮）：<br>
     *       ① 孤岛分组——路径起点所在的分组里若无法覆盖终点，就把目标改到半径 25 内（再不行就全图）
     *          最近的"同组或 0 组"格子，并把目标半径清零；<br>
     *       ② 通行性——终点周围半径内只要有一格可站立就不修正；否则在半径 9 内、再不行全图，
     *          找最近的"可站立且本世代访问过"的格子，作为假终点。没有这一步，终点卡在建筑里就会
     *          永远搜不出来；</li>
     *   <li>两个开放列表各自以假终点/起点为目标点（用于启发式）播种：正常侧从起点开始，
     *      反向侧从终点开始；</li>
     *   <li>交替扩展两侧（每 400 步切换一次侧），直到某一侧的节点发现"另一侧已在本世代闭合过"，
     *      或在正常侧扩散到目标区域——**这时不能直接取当前格**，因为另一侧的代价信息才是完整的，
     *      要沿结束后方向回溯一步，取两侧真正的衔接点；</li>
     *   <li>回溯出两段路径拼接，去掉重复的首点。</li>
     * </ol>
     *
     * <p>注意：取消（{@code path.w}）是在循环里轮询的，所以一条长路径可能跑好几十 tick 才返回空结果。
     */
    public LinkedList findPath() {
        // --- 7.1 参数整理 ---
        if (PathEngine.l && !GameEngine.getInstance().isMenuBackgroundMap) {
            Debug.startMethodTracing("pathTrace", 110000000);
        }
        Path path = this.D;
        int clearanceWeight = path.p ? 7 : 1; // 净空惩罚权重（每低一级补 1 或 7）
        int clearanceThreshold = path.q;       // 净空低于该值的格子再加 100，迫使绕开狭窄处
        if (PathEngine.a) {
            Log.d("RustedWarfare", "starting path for:" + this.n.a.toString());
        }

        PathPoint scratchEnd = this.r;   // 反向侧的衔接点临时对象
        PathPoint currentNode = this.q;  // 当前正在扩展的节点
        short height = (short) this.h;
        int width = this.g;

        this.y = GameEngine.getCurrentTimeMillis();

        short startX = path.startTileX;
        short startY = path.startTileY;
        boolean useEightWayTurnCost = path.k; // 起始朝向已知 → 用 c() 那张更宽容的转向表

        this.advanceGeneration();
        this.seedStartPoint(path.movementType, path.startTileX, path.startTileY, path.j);

        int targetX = path.endTileX;
        int targetY = path.endTileY;
        short goalRadius = path.n;

        LinkedList result = new LinkedList();

        if (startX == targetX && startY == targetY) {
            if (PathEngine.a) {
                Log.d("RustedWarfare", "no point pathing when start=end");
            }
            result.clear();
            result.add(new PathPoint((short) targetX, (short) targetY));
            return result;
        }
        if (this.n.a.equals(UnitMovementType.NONE)) {
            if (PathEngine.a) {
                Log.d("RustedWarfare", "no point pathing for none");
            }
            result.clear();
            return result;
        }

        int iterations = 0;      // 扩展次数（调试日志里的 ticks）
        int searchEndX = targetX; // 可能被修正后的"实际搜索目标"
        int searchEndY = targetY;
        short endRadius = goalRadius;

        // --- 7.2 终点修正 ①：孤岛分组 ---
        if (this.e != null) {
            short[] groupIds = this.e;
            int groupId = groupIds[startX * height + startY];
            boolean endBlockedByGroup = true;
            if (groupId == -1) {
                // 起点不在任何分组内：这套修正不适用，直接跳过
                endBlockedByGroup = false;
            } else {
                for (int scanX = targetX - goalRadius; scanX <= targetX + goalRadius; scanX = (short) (scanX + 1)) {
                    for (int scanY = (short) (targetY - goalRadius); scanY <= targetY + goalRadius; scanY = (short) (scanY + 1)) {
                        if (scanX < 0 || scanX >= width || scanY < 0 || scanY >= height || groupId != groupIds[scanX * height + scanY]) {
                            continue;
                        }
                        endBlockedByGroup = false;
                    }
                }
            }

            if (endBlockedByGroup) {
                if (PathEngine.a) {
                    Log.d("RustedWarfare", "end is blocked on isolated groups");
                }
                int fakeEndX = searchEndX;
                int fakeEndY = searchEndY;
                float bestDistance = -1.0f;

                // 先在半径 25 内找同组（或 0 组）最近的格子
                for (int scanX = targetX - 25; scanX <= targetX + 25; scanX = (short) (scanX + 1)) {
                    for (int scanY = (short) (targetY - 25); scanY <= targetY + 25; scanY = (short) (scanY + 1)) {
                        if (scanX < 0 || scanX >= width || scanY < 0 || scanY >= height
                                || (groupId != groupIds[scanX * height + scanY] && groupIds[scanX * height + scanY] != 0)) {
                            continue;
                        }
                        float distance = Utility.distanceSq(scanX, scanY, targetX, targetY);
                        if (bestDistance != -1.0f && !(distance < bestDistance)) {
                            continue;
                        }
                        bestDistance = distance;
                        fakeEndX = scanX;
                        fakeEndY = scanY;
                        endRadius = 0;
                    }
                }

                // 还找不到就退化成全图扫描（极端地图才会走到）
                if (bestDistance == -1.0f) {
                    for (int scanX = 0; scanX < width; scanX = (short) (scanX + 1)) {
                        for (int scanY = 0; scanY < height; scanY = (int) ((short) (scanY + 1))) {
                            if (groupId != groupIds[scanX * height + scanY] && groupIds[scanX * height + scanY] != 0) {
                                continue;
                            }
                            float distance = Utility.distanceSq(scanX, scanY, targetX, targetY);
                            if (bestDistance != -1.0f && !(distance < bestDistance)) {
                                continue;
                            }
                            bestDistance = distance;
                            fakeEndX = scanX;
                            fakeEndY = scanY;
                            endRadius = 0;
                        }
                    }
                }

                searchEndX = fakeEndX;
                searchEndY = fakeEndY;
                if (PathEngine.a) {
                    long elapsed = System.currentTimeMillis() - this.y;
                    Log.d("RustedWarfare", "fakeNode search was:" + elapsed);
                }
            }
        }

        // --- 7.3 终点修正 ②：目标格不可站立 ---
        boolean noOpenEndTile = true;
        endScan:
        for (int scanX = searchEndX - endRadius; scanX <= searchEndX + endRadius; scanX = (short) (scanX + 1)) {
            for (int scanY = searchEndY - endRadius; scanY <= searchEndY + endRadius; scanY = (short) (scanY + 1)) {
                if (scanX < 0 || scanX >= width || scanY < 0 || scanY >= height || this.getTileEntryCost(scanX, scanY) == -1) {
                    continue;
                }
                noOpenEndTile = false;
                break endScan;
            }
        }

        if (noOpenEndTile) {
            if (PathEngine.a) {
                Log.d("RustedWarfare", "end is blocked on non isolated groups");
            }
            int closestX = searchEndX;
            int closestY = searchEndY;
            float bestDistance = -1.0f;

            // 半径 9 内找最近的"可站立且本世代访问过"的格子
            for (int scanX = (short) (searchEndX - 9); scanX <= searchEndX + 9; scanX = (short) (scanX + 1)) {
                for (int scanY = searchEndY - 9; scanY <= searchEndY + 9; scanY = (short) (scanY + 1)) {
                    if (scanX < 0 || scanX >= width || scanY < 0 || scanY >= height || this.getTileEntryCost(scanX, scanY) == -1) {
                        continue;
                    }
                    float distance = Utility.distanceSq(scanX, scanY, searchEndX, searchEndY);
                    if (bestDistance != -1.0f && !(distance < bestDistance)) {
                        continue;
                    }
                    bestDistance = distance;
                    closestX = scanX;
                    closestY = scanY;
                    endRadius = 0;
                }
            }

            if (bestDistance == -1.0f) {
                for (int scanX = 0; scanX < width; scanX = (short) (scanX + 1)) {
                    for (short scanY = 0; scanY < height; scanY = (short) ((short) (scanY + 1))) {
                        if (this.getTileEntryCost(scanX, scanY) == -1) {
                            continue;
                        }
                        float distance = Utility.distanceSq(scanX, scanY, searchEndX, searchEndY);
                        if (bestDistance != -1.0f && !(distance < bestDistance)) {
                            continue;
                        }
                        bestDistance = distance;
                        closestX = scanX;
                        closestY = scanY;
                        endRadius = 0;
                    }
                }
            }

            searchEndX = closestX;
            searchEndY = closestY;
            if (PathEngine.a) {
                long elapsed = System.currentTimeMillis() - this.y;
                Log.d("RustedWarfare", "fakeNode search was:" + elapsed);
            }
        }

        if (PathEngine.a && (searchEndX != targetX || searchEndY != targetY)) {
            Log.d("RustedWarfare", "Moved end to fakeEndX:" + searchEndX + " fakeEndY:" + searchEndY);
        }

        // --- 7.4 播种两个开放列表 ---
        // o 以"假终点"为启发式参考点，塞入起点；p 以起点为参考点，塞入终点。
        this.o.a(searchEndX, searchEndY);
        this.o.a(0, startX, startY);
        this.p.a(startX, startY);
        this.seedEndPoint((short) searchEndX, (short) searchEndY, endRadius);
        this.p.a(0, (short) searchEndX, (short) searchEndY);

        // --- 7.5 双向交替扩展 ---
        boolean found = false;         // 是否已找到两侧衔接点
        int runFromOppositeSide = 0;   // 0 = 扩展正常侧，1 = 扩展反向侧（每 400 步切换）
        int foundX = -1;               // 正常侧的衔接点
        short foundY = -1;
        short oppositeX = -1;          // 反向侧的衔接点
        short oppositeY = -1;
        short oppositeFoundY = -1;     // 原版遗留的额外变量（未参与最终拼接）
        int switchCountdown = 400;     // 侧切换倒计时
        int tick = 0;                  // 扩展次数

        while (!found) {
            ++tick;
            if (path.w) {
                // 调用方已放弃这条路径
                result.clear();
                return result;
            }
            ++iterations;

            // 每跑 400 次就换一侧，让两边的搜索前沿保持大致同步
            if (switchCountdown > 0) {
                --switchCountdown;
            } else {
                runFromOppositeSide = runFromOppositeSide == 0 ? 1 : 0;
            }

            byte side = (byte) (runFromOppositeSide != 0 ? 1 : 0);
            PathOpenListPool pool = runFromOppositeSide == 0 ? this.o : this.p;
            PathOpenListNode openNode = pool.c();
            if (openNode == null) {
                if (runFromOppositeSide != 0) {
                    // 反向侧暂时抽空：换回正常侧继续，不能直接判失败
                    continue;
                }
                if (!PathEngine.a) {
                    break;
                }
                Log.d("RustedWarfare", "listNode==null for normal side ending path");
                break;
            }

            PathPoint current = currentNode.a(openNode);
            int currentCost = current.a(this, side);            // l[side][格]：到达该格的代价
            byte currentDirection = current.c(this, side);      // 进入该格的方向
            int isEndpoint = current.d(this, side) ? 1 : 0;     // 起点/终点格：不受方向限制
            int reachedGoal = 0;

            if (runFromOppositeSide == 0) {
                if (current.tileX == searchEndX && current.tileY == searchEndY) {
                    if (PathEngine.a) {
                        Log.d("RustedWarfare", "Over goal: fakeEnd");
                    }
                    reachedGoal = 1;
                }
                if (Utility.abs(current.tileX - targetX) <= goalRadius && Utility.abs(current.tileY - targetY) <= goalRadius) {
                    if (PathEngine.a) {
                        Log.d("RustedWarfare", "Over goal: real end");
                    }
                    reachedGoal = 1;
                }
            }

            boolean closedOnOtherSide = current.b(this, (byte) (1 - side));
            if (closedOnOtherSide || reachedGoal != 0) {
                // 命中：当前格的"另一侧"已经被对方闭合过，说明两侧在这里接上了
                if (!closedOnOtherSide) {
                    // 只是到达目标区域、还没和另一侧接上：目标本身就是终点，直接从当前格收尾
                    if (PathEngine.a) {
                        Log.d("RustedWarfare", "Not closedOnOtherSide");
                    }
                    foundX = currentNode.tileX;
                    foundY = currentNode.tileY;
                    found = true;
                    break;
                }

                // 沿当前侧的后退方向再走一格，才是两侧真正共享的衔接点
                scratchEnd.a(current);
                PathPoint otherConnection = scratchEnd.f(this, side);
                if (otherConnection == null) {
                    Log.d("RustedWarfare", "findPath: otherConnection==null");
                    Log.d("RustedWarfare", "currentNode:" + currentNode.tileX + "," + currentNode.tileY);
                    Log.d("RustedWarfare", "currentNode cost normal:" + currentNode.a(this, (byte) 0));
                    Log.d("RustedWarfare", "currentNode cost opposite:" + currentNode.a(this, (byte) 1));
                    result.clear();
                    return result;
                }
                if (runFromOppositeSide == 0) {
                    if (PathEngine.a) {
                        Log.d("RustedWarfare", "closing path runFromOppositeSide=false");
                    }
                    oppositeX = currentNode.tileX;
                    oppositeY = currentNode.tileY;
                    foundX = otherConnection.tileX;
                    foundY = otherConnection.tileY;
                } else {
                    if (PathEngine.a) {
                        Log.d("RustedWarfare", "closing path runFromOppositeSide=true");
                    }
                    oppositeX = otherConnection.tileX;
                    oppositeY = otherConnection.tileY;
                    foundX = currentNode.tileX;
                    foundY = currentNode.tileY;
                }
                found = true;
                break;
            }

            // 闭合当前格，开始展开邻居
            current.a(this, side, true);
            byte directionFrom;
            byte directionTo;
            if (isEndpoint != 0) {
                // 起终点：八个方向全展开
                directionFrom = 0;
                directionTo = 7;
            } else {
                // 普通格：只在"进入方向 ± 2"的锥形范围内展开（净空差的地方收窄到 ±1）
                byte spread = 2;
                if (this.f != null && this.f[current.tileX * height + current.tileY] > 1) {
                    spread = 1;
                }
                directionFrom = (byte) (currentDirection - spread);
                directionTo = (byte) (currentDirection + spread);
            }

            for (byte direction = directionFrom; direction <= directionTo; direction = (byte) ((byte) (direction + 1))) {
                scratchEnd.a(current);

                // 方向归一化到 0..7
                byte step = direction;
                if (step > 7) {
                    step = (byte) (step - 8);
                }
                if (step < 0) {
                    step = (byte) (step + 8);
                }

                // 八方向位移表（与类注释的图一致）
                if (step == 0) {
                    scratchEnd.tileX = (short) (scratchEnd.tileX + 1);
                }
                if (step == 1) {
                    scratchEnd.tileX = (short) (scratchEnd.tileX + 1);
                    scratchEnd.tileY = (short) (scratchEnd.tileY + 1);
                }
                if (step == 2) {
                    scratchEnd.tileY = (short) (scratchEnd.tileY + 1);
                }
                if (step == 3) {
                    scratchEnd.tileY = (short) (scratchEnd.tileY + 1);
                    scratchEnd.tileX = (short) (scratchEnd.tileX - 1);
                }
                if (step == 4) {
                    scratchEnd.tileX = (short) (scratchEnd.tileX - 1);
                }
                if (step == 5) {
                    scratchEnd.tileX = (short) (scratchEnd.tileX - 1);
                    scratchEnd.tileY = (short) (scratchEnd.tileY - 1);
                }
                if (step == 6) {
                    scratchEnd.tileY = (short) (scratchEnd.tileY - 1);
                }
                if (step == 7) {
                    scratchEnd.tileY = (short) (scratchEnd.tileY - 1);
                    scratchEnd.tileX = (short) (scratchEnd.tileX + 1);
                }

                if (scratchEnd.tileX < 0 || scratchEnd.tileX >= width || scratchEnd.tileY < 0 || scratchEnd.tileY >= height) {
                    continue;
                }
                int terrainCost = scratchEnd.a(this);
                if (terrainCost == -1) {
                    continue;
                }
                int existingCost = scratchEnd.a(this, side);
                if (scratchEnd.b(this, side)) {
                    continue; // 本世代已在该侧闭合，不必再放松
                }

                int newCost;
                if (scratchEnd.tileX != current.tileX && scratchEnd.tileY != current.tileY) {
                    // 斜向：两个相邻直角格都必须可通行，否则会"切角"穿墙
                    if (this.getTileEntryCost(scratchEnd.tileX, current.tileY) == -1 || this.getTileEntryCost(current.tileX, scratchEnd.tileY) == -1) {
                        continue;
                    }
                    newCost = currentCost + (14 + terrainCost) + 1;
                } else {
                    newCost = currentCost + (10 + terrainCost) + 1;
                }

                if (currentDirection != step) {
                    if (isEndpoint == 0) {
                        newCost += PathSolver.computeTurnCost(currentDirection, step);
                    } else if (runFromOppositeSide == 0) {
                        // 起点格的具体朝向交给 computeTurnCostWithFacing()/computeTurnCost() 两张表之一
                        newCost = useEightWayTurnCost
                                ? newCost + PathSolver.computeTurnCostWithFacing(currentDirection, step)
                                : newCost + PathSolver.computeTurnCost(currentDirection, step);
                    }
                }

                if (this.f != null) {
                    // 净空越低越贵：等级 4 加 0，等级 0 加 4×权重
                    newCost += (4 - this.f[scratchEnd.tileX * height + scratchEnd.tileY]) * clearanceWeight;
                }
                if (clearanceThreshold > 0 && this.f != null) {
                    byte clearance = this.f[scratchEnd.tileX * height + scratchEnd.tileY];
                    if (clearance <= clearanceThreshold) {
                        newCost += 100;
                    }
                }

                if (existingCost >= this.i && newCost >= existingCost) {
                    continue; // 本世代已有更优解
                }

                scratchEnd.a(this, side, step);
                scratchEnd.a(this, side, false);
                scratchEnd.a(this, side, newCost);
                pool.a(newCost - this.i, scratchEnd.tileX, scratchEnd.tileY);
            }
        }

        if (PathEngine.a) {
            Log.d("RustedWarfare", "grid path finshed in :" + tick + " ticks");
            long elapsed = System.currentTimeMillis() - this.y;
            Log.d("RustedWarfare", "grid path done in:" + elapsed);
        }

        // --- 7.6 没找到衔接点：退化为"离终点最近的已访问格" ---
        // （目标被完全围死时走这里，路径只能走到最接近的地方）
        if (!found) {
            if (PathEngine.a) {
                Log.d("RustedWarfare", "could not find end node");
            }
            long scanStart = System.currentTimeMillis();
            float bestDistance = -1.0f;
            PathPoint probe = new PathPoint();
            for (int x = 0; x < width; x = (short) (x + 1)) {
                for (int y = 0; y < height; y = (short) (y + 1)) {
                    probe.a((short) x, (short) y);
                    if (!probe.e(this, (byte) 0)) {
                        continue; // 只看本世代访问过的格子
                    }
                    float distance = Utility.distanceSq(x, y, targetX, targetY);
                    if (bestDistance != -1.0f && !(distance < bestDistance)) {
                        continue;
                    }
                    bestDistance = distance;
                    foundX = x;
                    foundY = (short) y;
                }
            }
            if (PathEngine.a) {
                long elapsed = System.currentTimeMillis() - scanStart;
                Log.d("RustedWarfare", "got closest node in:" + elapsed);
            }
        }

        // --- 7.7 回溯、拼接、去重 ---
        result.clear();
        if (foundX != -1 && foundY != -1) {
            // 正常侧：从衔接点回溯到起点，再反转成正向
            LinkedList normalHalf = this.traceBackPath((byte) 0, (short) foundX, foundY);
            result.addAll(this.reversePath(normalHalf));
        }
        if (oppositeX != -1 && oppositeY != -1) {
            // 反向侧：从衔接点回溯到终点，方向本来就是正向，不用反转
            LinkedList oppositeHalf = this.traceBackPath((byte) 1, oppositeX, oppositeY);
            result.addAll(oppositeHalf);
        }
        if (result.size() > 1) {
            result.remove(0); // 两段共享衔接点，去掉重复的那一个
        }

        this.z = GameEngine.getCurrentTimeMillis();
        if (PathEngine.a) {
            long elapsed = this.z - this.y;
            Log.d("RustedWarfare", "path(" + path.pathId + ") finished in:" + elapsed);
        }
        if (PathEngine.l && !GameEngine.getInstance().isMenuBackgroundMap) {
            Debug.stopMethodTracing();
            PathEngine.l = false;
        }
        return result;
    }

    /**
     * 从 (x, y) 起沿指定侧的"进入方向"一路回溯到起点/终点，返回点链表（起点侧为逆序）。
     * 单向链表式回溯，遇到没有前驱（f() 返回 null）即停。
     */
    public LinkedList traceBackPath(byte side, short x, short y) {
        LinkedList points = new LinkedList();
        PathPoint point = new PathPoint(x, y);
        points.add(point);
        while (true) {
            PathPoint predecessor = point.f(this, side);
            if (predecessor != null) {
                points.add(predecessor);
                point = predecessor;
            } else {
                return points;
            }
        }
    }

    /** 把回溯得到的链表反转（addFirst 逐个插入，等价于 Collections.reverse 但不改入参） */
    public LinkedList reversePath(LinkedList points) {
        LinkedList reversed = new LinkedList();
        Iterator it = points.iterator();
        while (it.hasNext()) {
            reversed.addFirst((PathPoint) it.next());
        }
        return reversed;
    }

    // ==================== 八、流场求解（DynamicUnitPath） ====================

    /** 流场求解入口（历史入口名，保留以兼容调用方） */
    public void solveFlowField() {
        buildFlowField();
    }

    /**
     * 为 {@link DynamicUnitPath} 生成整张 {@link FlowField}：从终点反推每个格子的"下一步方向"。
     *
     * <p>与 {@link #findPath()} 的区别：
     * <ul>
     *   <li>只扩展**反向**一侧（从终点向全图扩散），得到的是到终点距离场，而不是一条路径；</li>
     *   <li>没有"两侧衔接"的概念，扩散到堆空即结束，剩下的格子没有方向（流向值为 0）；</li>
     *   <li>结果写进 {@code path.flowField} 并存到 {@code PathEngine.e} 供单位查询。</li>
     * </ul>
     *
     * <p>终点修正（孤岛分组 + 通行性）与 {@link #findPath()} 完全同构，这里只做批注不复述。
     */
    public void buildFlowField() {
        DynamicUnitPath dynamicPath = (DynamicUnitPath) this.D;
        FlowField field = new FlowField(this.g, this.h);
        if (PathEngine.l && !GameEngine.getInstance().isMenuBackgroundMap) {
            Debug.startMethodTracing("pathTrace", 110000000);
        }
        int clearanceWeight = 7;   // 流场固定用较大的净空权重，让行军路线更"居中"
        byte clearanceThreshold = 0;
        if (PathEngine.a) {
            Log.d("RustedWarfare", "starting path for:" + this.n.a.toString());
        }

        PathPoint scratchNeighbor = this.r;
        PathPoint currentNode = this.q;
        int height = this.h;
        int width = this.g;

        this.y = GameEngine.getCurrentTimeMillis();

        short startX = dynamicPath.startTileX;
        short startY = dynamicPath.startTileY;
        this.advanceGeneration();
        this.seedStartPoint(dynamicPath.movementType, dynamicPath.startTileX, dynamicPath.startTileY, dynamicPath.j);

        short targetX = dynamicPath.endTileX;
        short targetY = dynamicPath.endTileY;
        short goalRadius = dynamicPath.n;

        if (this.n.a.equals(UnitMovementType.NONE)) {
            if (PathEngine.a) {
                Log.d("RustedWarfare", "no point pathing for none");
            }
            return;
        }

        int tick = 0;                // 扩展次数（日志用）
        short searchEndX = targetX;  // 可能被修正后的目标
        short searchEndY = targetY;
        short endRadius = goalRadius;

        // --- 8.1 终点修正 ①：孤岛分组 ---
        if (this.e != null) {
            short[] groupIds = this.e;
            short groupId = groupIds[startX * height + startY];
            boolean endBlockedByGroup = true;
            if (groupId == -1) {
                endBlockedByGroup = false;
            } else {
                for (short scanX = (short) (targetX - goalRadius); scanX <= targetX + goalRadius; ++scanX) {
                    for (short scanY = (short) (targetY - goalRadius); scanY <= targetY + goalRadius; ++scanY) {
                        if (scanX >= 0 && scanX < width && scanY >= 0 && scanY < height
                                && groupId == groupIds[scanX * height + scanY]) {
                            endBlockedByGroup = false;
                        }
                    }
                }
            }

            if (endBlockedByGroup) {
                if (PathEngine.a) {
                    Log.d("RustedWarfare", "end is blocked on isolated groups");
                }
                short fakeEndX = searchEndX;
                short fakeEndY = searchEndY;
                float bestDistance = -1.0f;

                for (short scanX = (short) (targetX - 25); scanX <= targetX + 25; ++scanX) {
                    for (short scanY = (short) (targetY - 25); scanY <= targetY + 25; ++scanY) {
                        if (scanX >= 0 && scanX < width && scanY >= 0 && scanY < height
                                && (groupId == groupIds[scanX * height + scanY] || groupIds[scanX * height + scanY] == 0)) {
                            float distance = Utility.distanceSq(scanX, scanY, targetX, targetY);
                            if (bestDistance == -1.0f || distance < bestDistance) {
                                bestDistance = distance;
                                fakeEndX = scanX;
                                fakeEndY = scanY;
                                endRadius = 0;
                            }
                        }
                    }
                }

                if (bestDistance == -1.0f) {
                    for (short scanX = 0; scanX < width; ++scanX) {
                        for (short scanY = 0; scanY < height; ++scanY) {
                            if (groupId == groupIds[scanX * height + scanY] || groupIds[scanX * height + scanY] == 0) {
                                float distance = Utility.distanceSq(scanX, scanY, targetX, targetY);
                                if (bestDistance == -1.0f || distance < bestDistance) {
                                    bestDistance = distance;
                                    fakeEndX = scanX;
                                    fakeEndY = scanY;
                                    endRadius = 0;
                                }
                            }
                        }
                    }
                }

                searchEndX = fakeEndX;
                searchEndY = fakeEndY;
                if (PathEngine.a) {
                    Log.d("RustedWarfare", "fakeNode search was:" + (System.currentTimeMillis() - this.y));
                }
            }
        }

        // --- 8.2 终点修正 ②：目标格不可站立 ---
        int noOpenEndTile = 1;
        endScan:
        for (short scanX = (short) (searchEndX - endRadius); scanX <= searchEndX + endRadius; ++scanX) {
            for (short scanY = (short) (searchEndY - endRadius); scanY <= searchEndY + endRadius; ++scanY) {
                if (scanX >= 0 && scanX < width && scanY >= 0 && scanY < height && this.getTileEntryCost(scanX, scanY) != -1) {
                    noOpenEndTile = 0;
                    break endScan;
                }
            }
        }

        if (noOpenEndTile != 0) {
            if (PathEngine.a) {
                Log.d("RustedWarfare", "end is blocked on non isolated groups");
            }
            short closestX = searchEndX;
            short closestY = searchEndY;
            float bestDistance = -1.0f;

            for (short scanX = (short) (searchEndX - 9); scanX <= searchEndX + 9; ++scanX) {
                for (short scanY = (short) (searchEndY - 9); scanY <= searchEndY + 9; ++scanY) {
                    if (scanX >= 0 && scanX < width && scanY >= 0 && scanY < height && this.getTileEntryCost(scanX, scanY) != -1) {
                        float distance = Utility.distanceSq(scanX, scanY, searchEndX, searchEndY);
                        if (bestDistance == -1.0f || distance < bestDistance) {
                            bestDistance = distance;
                            closestX = scanX;
                            closestY = scanY;
                            endRadius = 0;
                        }
                    }
                }
            }

            if (bestDistance == -1.0f) {
                for (short scanX = 0; scanX < width; ++scanX) {
                    for (short scanY = 0; scanY < height; ++scanY) {
                        if (this.getTileEntryCost(scanX, scanY) != -1) {
                            float distance = Utility.distanceSq(scanX, scanY, searchEndX, searchEndY);
                            if (bestDistance == -1.0f || distance < bestDistance) {
                                bestDistance = distance;
                                closestX = scanX;
                                closestY = scanY;
                                endRadius = 0;
                            }
                        }
                    }
                }
            }

            searchEndX = closestX;
            searchEndY = closestY;
            if (PathEngine.a) {
                Log.d("RustedWarfare", "fakeNode search was:" + (System.currentTimeMillis() - this.y));
            }
        }

        if (PathEngine.a && (searchEndX != targetX || searchEndY != targetY)) {
            Log.d("RustedWarfare", "Moved end to fakeEndX:" + (int) searchEndX + " fakeEndY:" + (int) searchEndY);
        }

        // --- 8.3 播种：反向侧（p）以起点为启发式参考点，塞入终点 ---
        this.o.a(searchEndX, searchEndY);
        this.o.a(0, startX, startY);
        this.p.a(startX, startY);
        this.seedEndPoint(searchEndX, searchEndY, endRadius);
        this.p.a(0, searchEndX, searchEndY);

        // --- 8.4 从终点向全图扩散 ---
        boolean finished = false;     // 是否已扩散完（未知，仅用于跳出）
        short foundX = -1;            // 原版遗留（流场下不使用，保留以便对照）
        short foundY = -1;
        short oppositeX = -1;
        short oppositeY = -1;
        short oppositeFoundY = -1;
        int tickCounter = 0;          // 日志里的 ticks

        while (!finished) {
            ++tickCounter;
            if (dynamicPath.w) {
                return;
            }
            ++tick;

            byte side = 1;                 // 流场只用反向侧的方向数据
            PathOpenListPool pool = this.p;
            PathOpenListNode openNode = pool.c();
            if (openNode == null) {
                break;                     // 堆空：扩散结束
            }

            PathPoint current = currentNode.a(openNode);
            int currentCost = current.a(this, side);

            // flowDirections 里存的是"方向 + 1"，0 表示未访问过，所以减 1 得到进入方向
            byte currentDirection = (byte) (field.a(current) - 1);
            boolean isEndpoint = field.b(current); // 流向值 <= 0：终点本身
            field.a(current, true);               // 标记已扩散，防止重复入堆

            byte directionFrom;
            byte directionTo;
            if (isEndpoint) {
                directionFrom = 0;
                directionTo = 7;
            } else {
                byte spread = 2;
                if (this.f != null && this.f[current.tileX * height + current.tileY] > 1) {
                    spread = 1;
                }
                directionFrom = (byte) (currentDirection - spread);
                directionTo = (byte) (currentDirection + spread);
            }

            for (byte direction = directionFrom; direction <= directionTo; ++direction) {
                scratchNeighbor.a(current);

                byte step = direction;
                if (step > 7) {
                    step -= 8;
                }
                if (step < 0) {
                    step += 8;
                }

                if (step == 0) {
                    ++scratchNeighbor.tileX;
                }
                if (step == 1) {
                    ++scratchNeighbor.tileX;
                    ++scratchNeighbor.tileY;
                }
                if (step == 2) {
                    ++scratchNeighbor.tileY;
                }
                if (step == 3) {
                    ++scratchNeighbor.tileY;
                    --scratchNeighbor.tileX;
                }
                if (step == 4) {
                    --scratchNeighbor.tileX;
                }
                if (step == 5) {
                    --scratchNeighbor.tileX;
                    --scratchNeighbor.tileY;
                }
                if (step == 6) {
                    --scratchNeighbor.tileY;
                }
                if (step == 7) {
                    --scratchNeighbor.tileY;
                    ++scratchNeighbor.tileX;
                }

                if (scratchNeighbor.tileX < 0 || scratchNeighbor.tileX >= width
                        || scratchNeighbor.tileY < 0 || scratchNeighbor.tileY >= height) {
                    continue;
                }
                int terrainCost = scratchNeighbor.a(this);
                if (terrainCost == -1) {
                    continue;
                }
                int existingCost = scratchNeighbor.a(this, side);
                if (field.c(scratchNeighbor)) {
                    continue; // 已经扩散过
                }

                int newCost;
                if (scratchNeighbor.tileX != current.tileX && scratchNeighbor.tileY != current.tileY) {
                    if (this.getTileEntryCost(scratchNeighbor.tileX, current.tileY) == -1) {
                        continue;
                    }
                    if (this.getTileEntryCost(current.tileX, scratchNeighbor.tileY) == -1) {
                        continue;
                    }
                    newCost = currentCost + (14 + terrainCost) + 1;
                } else {
                    newCost = currentCost + (10 + terrainCost) + 1;
                }

                if (currentDirection != step && !isEndpoint) {
                    newCost += PathSolver.computeTurnCost(currentDirection, step);
                }
                if (this.f != null) {
                    newCost += (4 - this.f[scratchNeighbor.tileX * height + scratchNeighbor.tileY]) * clearanceWeight;
                }
                if (clearanceThreshold > 0 && this.f != null
                        && this.f[scratchNeighbor.tileX * height + scratchNeighbor.tileY] <= clearanceThreshold) {
                    newCost += 100;
                }

                if (existingCost >= this.i && newCost >= existingCost) {
                    continue;
                }

                field.a(scratchNeighbor, (byte) (step + 1)); // 记下"从该格往哪走"（+1 避开 0）
                field.a(scratchNeighbor, false);
                scratchNeighbor.a(this, side, newCost);
                pool.a(newCost - this.i, scratchNeighbor.tileX, scratchNeighbor.tileY);
            }
        }

        if (PathEngine.a) {
            Log.d("RustedWarfare", "grid path finshed in :" + tickCounter + " ticks");
            long elapsed = System.currentTimeMillis() - this.y;
            Log.d("RustedWarfare", "grid path done in:" + elapsed);
        }

        // --- 8.5 发布流场 ---
        field.c = searchEndX; // FlowField.c/d 记录真实目标格，供调用方判定"已到达"
        field.d = searchEndY;
        dynamicPath.flowField = field;
        PathEngine.e = dynamicPath;

        this.z = GameEngine.getCurrentTimeMillis();
        if (PathEngine.a) {
            Log.d("RustedWarfare", "path(" + dynamicPath.pathId + ") finished in:" + (this.z - this.y));
        }
        if (PathEngine.l && !GameEngine.getInstance().isMenuBackgroundMap) {
            Debug.stopMethodTracing();
            PathEngine.l = false;
        }
    }
}
