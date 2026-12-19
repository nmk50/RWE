import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;

/**
 * AI 决策差分门禁：在无头环境里真正执行 AIController.updateTeam 的决策逻辑。
 *
 * <p>背景：{@code tests/MatchDiff.java} 为了消除 Math.random 对整局哈希的影响，
 * 会把 AI 队伍的 {@code canBuild}/{@code enableScouting} 置真。这两个字段在
 * {@code AIController.updateTeam} 开头直接 return，导致 AI 决策根本没跑，
 * {@code game.units → game.ai} 的依赖反转只能验证“能编译”。本类换一条路线：
 *
 * <ul>
 *   <li>保持 AI 开启（{@code canBuild}/{@code enableScouting} 都为 false），
 *       让 {@code updateTeam → updateAILogic/updateCoreLogic} 真正执行；</li>
 *   <li>关闭异步寻路，并把三处随机源固定下来：{@code Utility.a} 种子、
 *       {@code Math.random()} 的底层 {@link Random}（static final，需 Unsafe 替换）、
 *       以及 JVM 身份哈希（脚本传 {@code -XX:+UnlockExperimentalVMOptions -XX:hashCode=2}，
 *       否则 HashMap 的身份哈希顺序会让 AI 决策抖动）；</li>
 *   <li>每 {@link #SNAPSHOT_INTERVAL} tick 采样一次 AI 队伍状态、所属单位的
 *       当前 waypoint 命令类型/ActionId，拼成排序后的文本并取 SHA-256；</li>
 *   <li>输出可逐行比较的轨迹，{@code --golden} 模式与金标比对。</li>
 * </ul>
 *
 * <p>用法：{@code AiDiff <地图路径> <tick 数> [种子]}；环境变量：
 * {@code AI_DIFF_CONTROL=1} 复现旧的“AI 关闭”对照（canBuild/enableScouting 置真），
 * {@code AI_DIFF_ALLOW_UNSTABLE=1} 允许身份哈希不固定（仅调试用）。
 */
public final class AiDiff {
    private static final int SNAPSHOT_INTERVAL = 60;
    private static final long LOAD_TIMEOUT_MS = 60_000;
    private static final long DEFAULT_SEED = 0x5EEDL;

    /** 单位 waypoint 状态变化计数，用来证明 AI 真的下发了命令。 */
    private static int waypointTransitions;
    private static int sampledTicks;

    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.err.println("用法: AiDiff <地图路径> <tick 数> [种子]");
            System.exit(2);
        }
        String mapPath = args[0];
        int ticks = Integer.parseInt(args[1]);
        long seed = args.length > 2 ? Long.parseLong(args[2]) : DEFAULT_SEED;
        long credits = args.length > 3 ? Long.parseLong(args[3]) : 0L;
        boolean control = "1".equals(System.getenv("AI_DIFF_CONTROL"));

        boolean identityHashConstant = System.identityHashCode(new Object())
                == System.identityHashCode(new Object());
        if (!identityHashConstant && !"1".equals(System.getenv("AI_DIFF_ALLOW_UNSTABLE"))) {
            System.out.println("AI_FAIL identity hash is per-object; "
                    + "run with -XX:+UnlockExperimentalVMOptions -XX:hashCode=2");
            System.exit(3);
        }

        Class<?> storageType = Class.forName("io.github.rwx.PlatformStorage");
        Object storage = Class.forName("io.github.rwx.DesktopPlatformStorage")
                .getConstructor().newInstance();
        Class.forName("io.github.rwx.testing.HeadlessKoinKt")
                .getMethod("startHeadlessKoin", storageType)
                .invoke(null, storage);

        Class<?> viewportType = Class.forName("io.github.rwx.geometry.Viewport");
        Object viewport = viewportType.getConstructor(int.class, int.class)
                .newInstance(640, 480);
        Class<?> sessionType = Class.forName("io.github.rwx.headless.HeadlessGameSession");
        Object session = sessionType.getConstructor(storageType, boolean.class)
                .newInstance(storage, false);

        Method step = sessionType.getMethod("step", float.class);
        Method loaded = sessionType.getMethod("isEngineGameLoaded");
        try {
            sessionType.getMethod("prepareMapAsync", String.class, viewportType)
                    .invoke(session, mapPath, viewport);
            long deadline = System.currentTimeMillis() + LOAD_TIMEOUT_MS;
            while (!(Boolean) loaded.invoke(session)) {
                step.invoke(session, 0.0f);
                if (System.currentTimeMillis() > deadline) {
                    System.out.println("AI_FAIL map load timeout: " + mapPath);
                    System.exit(1);
                }
                Thread.sleep(10L);
            }

            Object engine = getField(session, "gameEngine");
            disableAsyncPathfinding(engine);
            seedRandomSources(seed);

            Class<?> teamClass = Class.forName("com.corrodinggames.rts.game.PlayerTeam");
            Class<?> aiClass = Class.forName("com.corrodinggames.rts.game.ai.AIController");
            Method getTeam = teamLookup(teamClass);
            if (control) {
                setAiFlags(getTeam, aiClass, true, true);
            }
            if (credits > 0) {
                setAiCredits(getTeam, aiClass, credits);
            }

            System.out.println("map=" + mapPath);
            System.out.println("ticks=" + ticks);
            System.out.println("seed=" + Long.toHexString(seed));
            System.out.println("credits=" + credits);
            System.out.println("mode=" + (control ? "control-ai-off" : "ai-on"));
            System.out.println("identityHash=" + (identityHashConstant ? "constant" : "unique"));

            int aiTeams = 0;
            for (int i = 0; i < 8; i++) {
                Object team = getTeam.invoke(null, i);
                if (team == null || !aiClass.isInstance(team)) {
                    continue;
                }
                aiTeams++;
                System.out.println("team=" + i
                        + " class=" + team.getClass().getSimpleName()
                        + " startUnits=" + countTeamUnits(team)
                        + " startNodes=" + sizeOf(getField(team, "strategyNodes")));
            }
            if (aiTeams == 0) {
                System.out.println("AI_FAIL no AIController team on map: " + mapPath);
                System.exit(1);
            }

            String[] previousWaypoints = waypointTable(getTeam, aiClass);
            int decisions = 0;
            for (int t = 1; t <= ticks; t++) {
                step.invoke(session, 1f / 60f);
                String[] current = waypointTable(getTeam, aiClass);
                decisions += countChanges(previousWaypoints, current);
                previousWaypoints = current;
                if (t % SNAPSHOT_INTERVAL == 0) {
                    sampledTicks++;
                    System.out.println("tick=" + t + " " + snapshot(getTeam, aiClass));
                }
            }

            int activeAiTeams = 0;
            int strategyNodes = 0;
            for (int i = 0; i < 8; i++) {
                Object team = getTeam.invoke(null, i);
                if (team == null || !aiClass.isInstance(team)) {
                    continue;
                }
                int nodes = sizeOf(getField(team, "strategyNodes"));
                strategyNodes += nodes;
                if (nodes > 0) {
                    activeAiTeams++;
                }
            }

            // AI 真的执行了决策：至少一个 AI 队伍建立了策略节点，且 waypoint 有变化。
            if (!control) {
                if (activeAiTeams == 0) {
                    System.out.println("AI_FAIL no AI strategy nodes; AIController.updateTeam likely early-returned");
                    System.exit(1);
                }
                if (decisions == 0) {
                    System.out.println("AI_FAIL no AI waypoint decisions observed");
                    System.exit(1);
                }
            }
            System.out.println("AI_OK ticks=" + ticks + " samples=" + sampledTicks
                    + " aiTeams=" + aiTeams + " activeAiTeams=" + activeAiTeams
                    + " strategyNodes=" + strategyNodes + " decisions=" + decisions);
        } finally {
            try {
                sessionType.getMethod("close").invoke(session);
            } catch (Throwable ignored) {
                // Shutdown hook also closes the session.
            }
        }
        System.exit(0);
    }

    // ------------------------------------------------------------------
    // 确定性设置
    // ------------------------------------------------------------------

    /** 关闭异步寻路：路径当场算完，避免线程调度顺序改变单位目标。 */
    private static void disableAsyncPathfinding(Object engine) throws Exception {
        Object pathEngine = getField(engine, "pathfindingEngine");
        findField(pathEngine.getClass(), "n").setBoolean(pathEngine, false);
    }

    /**
     * 固定 AI 依赖的随机源：
     * 1. {@code Utility.a}（getRandomInt/getRandomIntInRange）；
     * 2. {@code Math.random()} 的底层 Random（static final，普通反射无法赋值，改用 Unsafe）；
     * 3. {@code Utility.b} 初始化时已 setSeed(0)，无需处理。
     */
    private static void seedRandomSources(long seed) throws Exception {
        Class<?> utility = Class.forName("com.corrodinggames.rts.gameFramework.Utility");
        Field rand = utility.getDeclaredField("a");
        rand.setAccessible(true);
        ((Random) rand.get(null)).setSeed(seed);

        Field mathRandom = Class.forName("java.lang.Math$RandomNumberGeneratorHolder")
                .getDeclaredField("randomNumberGenerator");
        mathRandom.setAccessible(true);
        Class<?> unsafeType = Class.forName("sun.misc.Unsafe");
        Field theUnsafe = unsafeType.getDeclaredField("theUnsafe");
        theUnsafe.setAccessible(true);
        Object unsafe = theUnsafe.get(null);
        Object base = unsafeType.getMethod("staticFieldBase", Field.class)
                .invoke(unsafe, mathRandom);
        long offset = (Long) unsafeType.getMethod("staticFieldOffset", Field.class)
                .invoke(unsafe, mathRandom);
        unsafeType.getMethod("putObject", Object.class, long.class, Object.class)
                .invoke(unsafe, base, offset, new Random(seed ^ 0x9E3779B97F4A7C15L));
    }

    private static Method teamLookup(Class<?> teamClass) {
        try {
            return teamClass.getMethod("getTeamById", int.class);
        } catch (NoSuchMethodException e) {
            try {
                return teamClass.getMethod("k", int.class);
            } catch (NoSuchMethodException ignored) {
                throw new IllegalStateException(e);
            }
        }
    }

    private static void setAiFlags(Method getTeam, Class<?> aiClass, boolean canBuild,
                                   boolean scouting) throws Exception {
        Field canBuildField = aiClass.getField("canBuild");
        Field scoutingField = aiClass.getField("enableScouting");
        for (int i = 0; i < 8; i++) {
            Object team = getTeam.invoke(null, i);
            if (team != null && aiClass.isInstance(team)) {
                canBuildField.setBoolean(team, canBuild);
                scoutingField.setBoolean(team, scouting);
            }
        }
    }

    /** 给 AI 队伍一笔起始资金，让“造兵/造建筑”等决策在有限 tick 内稳定发生。 */
    private static void setAiCredits(Method getTeam, Class<?> aiClass, long credits)
            throws Exception {
        Field creditsField = findField(Class.forName("com.corrodinggames.rts.game.PlayerTeam"),
                "credits");
        for (int i = 0; i < 8; i++) {
            Object team = getTeam.invoke(null, i);
            if (team != null && aiClass.isInstance(team)) {
                creditsField.setDouble(team, (double) credits);
            }
        }
    }

    // ------------------------------------------------------------------
    // 状态采样
    // ------------------------------------------------------------------

    /**
     * 采样所有 AI 队伍的可观察状态：
     * 资源、单位/建筑/生产计数、策略节点、当前 waypoint 命令与 ActionId 直方图。
     * 输出按 key 排序，跨进程稳定；最后一列是对全部单位记录排序后的 SHA-256。
     */
    private static String snapshot(Method getTeam, Class<?> aiClass)
            throws Exception {
        StringBuilder state = new StringBuilder();
        List<String> unitRecords = new ArrayList<>();
        int totalUnits = 0;
        int totalNodes = 0;
        int totalActive = 0;
        int totalProd = 0;
        long totalCredits = 0;
        int readyTeams = 0;
        int scoutingTeams = 0;
        Map<String, Integer> allCommands = new TreeMap<>();
        Map<String, Integer> allActions = new TreeMap<>();
        for (int i = 0; i < 8; i++) {
            Object team = getTeam.invoke(null, i);
            if (team == null || !aiClass.isInstance(team)) {
                continue;
            }
            int teamId = ((Number) getField(team, "teamId")).intValue();
            Map<String, Integer> commands = new TreeMap<>();
            Map<String, Integer> actions = new TreeMap<>();
            Object units = Class.forName("com.corrodinggames.rts.game.units.BaseUnit")
                    .getMethod("getGlobalUnitList").invoke(null);
            int count = (int) units.getClass().getMethod("size").invoke(units);
            Method getUnit = units.getClass().getMethod("get", int.class);
            int teamUnits = 0;
            for (int u = 0; u < count; u++) {
                Object unit = getUnit.invoke(units, u);
                if (unit == null || getFieldOrNull(unit, "team") != team) {
                    continue;
                }
                teamUnits++;
                List<String> parts = new ArrayList<>();
                parts.add("counter=" + intString(unit, "unitCounter"));
                parts.add("type=" + unitTypeName(unit));
                parts.add("pos=" + floatHex(unit, "posX") + "," + floatHex(unit, "posY"));
                parts.add("hp=" + floatHex(unit, "currentHealth"));
                parts.add("build=" + floatHex(unit, "buildProgress"));
                Object waypoint = null;
                try {
                    waypoint = call(unit, "getCurrentWaypoint");
                } catch (Throwable ignored) {
                }
                String command = "none";
                String action = "-";
                if (waypoint != null) {
                    Object type = call(waypoint, "getCommandType");
                    command = type == null ? "null" : type.toString();
                    Object actionId = getFieldOrNull(waypoint, "actionId");
                    action = actionId == null ? "-" : String.valueOf(call(actionId, "getId"));
                }
                parts.add("command=" + command);
                parts.add("action=" + action);
                parts.add("wps=" + intString(unit, "waypointCount"));
                commands.merge(command, 1, Integer::sum);
                actions.merge(action, 1, Integer::sum);
                allCommands.merge(command, 1, Integer::sum);
                allActions.merge(action, 1, Integer::sum);
                unitRecords.add("team=" + teamId + " " + String.join(" ", parts));
            }
            Collections.sort(unitRecords);
            int nodes = sizeOf(getField(team, "strategyNodes"));
            int active = sizeOf(getField(team, "activeStrategies"));
            int prod = intField(team, "unitProductionTimer");
            long credits = Math.round(((Number) getField(team, "credits")).doubleValue());
            totalUnits += teamUnits;
            totalNodes += nodes;
            totalActive += active;
            totalProd += prod;
            totalCredits += credits;
            if (Boolean.TRUE.equals(getFieldOrNull(team, "isReadyForAttack"))) {
                readyTeams++;
            }
            if (Boolean.TRUE.equals(getFieldOrNull(team, "enableScouting"))) {
                scoutingTeams++;
            }
            String line = "t" + teamId
                    + " units=" + teamUnits
                    + " cred=" + credits
                    + " uc=" + intString(team, "unitCount")
                    + " bc=" + intString(team, "buildingCount")
                    + " prod=" + prod
                    + " nodes=" + nodes
                    + " active=" + active
                    + " ready=" + boolString(team, "isReadyForAttack")
                    + " scout=" + boolString(team, "enableScouting")
                    + " canBuild=" + boolString(team, "canBuild")
                    + " mapSeed=" + intString(team, "mapSeed")
                    + " commands=" + commands
                    + " actions=" + actions;
            state.append(line).append('\n');
        }
        for (String record : unitRecords) {
            state.append(record).append('\n');
        }
        return "hash=" + sha256(state.toString())
                + " units=" + totalUnits
                + " nodes=" + totalNodes
                + " active=" + totalActive
                + " prod=" + totalProd
                + " credits=" + totalCredits
                + " ready=" + readyTeams
                + " scout=" + scoutingTeams
                + " commands=" + allCommands
                + " actions=" + allActions;
    }

    /** 每个 AI 单位的 (对象id -> 当前 waypoint 签名)；用于统计 AI 是否真的改过命令。 */
    private static String[] waypointTable(Method getTeam, Class<?> aiClass) throws Exception {
        Map<String, String> table = new TreeMap<>();
        Object units = Class.forName("com.corrodinggames.rts.game.units.BaseUnit")
                .getMethod("getGlobalUnitList").invoke(null);
        int count = (int) units.getClass().getMethod("size").invoke(units);
        Method getUnit = units.getClass().getMethod("get", int.class);
        for (int i = 0; i < count; i++) {
            Object unit = getUnit.invoke(units, i);
            if (unit == null) {
                continue;
            }
            Object team = getFieldOrNull(unit, "team");
            if (team == null || !aiClass.isInstance(team)) {
                continue;
            }
            Object waypoint = null;
            try {
                waypoint = call(unit, "getCurrentWaypoint");
            } catch (Throwable ignored) {
            }
            String signature = "none";
            if (waypoint != null) {
                Object type = call(waypoint, "getCommandType");
                Object actionId = getFieldOrNull(waypoint, "actionId");
                signature = (type == null ? "null" : type.toString())
                        + "/" + (actionId == null ? "-" : call(actionId, "getId"))
                        + "/" + intString(unit, "waypointCount");
            }
            table.put("u" + intString(unit, "unitCounter"), signature);
        }
        List<String> lines = new ArrayList<>();
        for (Map.Entry<String, String> entry : table.entrySet()) {
            lines.add(entry.getKey() + "=" + entry.getValue());
        }
        return lines.toArray(new String[0]);
    }

    private static int countChanges(String[] previous, String[] current) {
        if (previous.length == 0) {
            return current.length;
        }
        Map<String, String> before = new LinkedHashMap<>();
        for (String line : previous) {
            int eq = line.indexOf('=');
            before.put(line.substring(0, eq), line.substring(eq + 1));
        }
        int changes = 0;
        for (String line : current) {
            int eq = line.indexOf('=');
            String key = line.substring(0, eq);
            String value = line.substring(eq + 1);
            if (!value.equals(before.get(key))) {
                changes++;
            }
        }
        return changes;
    }

    private static int countTeamUnits(Object team) throws Exception {
        Object units = Class.forName("com.corrodinggames.rts.game.units.BaseUnit")
                .getMethod("getGlobalUnitList").invoke(null);
        int count = (int) units.getClass().getMethod("size").invoke(units);
        Method getUnit = units.getClass().getMethod("get", int.class);
        int n = 0;
        for (int i = 0; i < count; i++) {
            Object unit = getUnit.invoke(units, i);
            if (unit != null && getFieldOrNull(unit, "team") == team) {
                n++;
            }
        }
        return n;
    }

    private static String unitTypeName(Object unit) {
        try {
            Object type = call(unit, "getUnitType");
            if (type == null) {
                return "null";
            }
            Object shortName = call(type, "getUnitTypeDescriptionShort");
            return type.getClass().getSimpleName() + "(" + shortName + ")";
        } catch (Throwable ignored) {
            return unit.getClass().getSimpleName();
        }
    }

    private static Object call(Object target, String name) throws Exception {
        Method method = target.getClass().getMethod(name);
        return method.invoke(target);
    }

    private static int sizeOf(Object collection) throws Exception {
        return (int) collection.getClass().getMethod("size").invoke(collection);
    }

    private static Object getField(Object target, String name) throws Exception {
        return findField(target.getClass(), name).get(target);
    }

    private static Object getFieldOrNull(Object target, String name) {
        try {
            return getField(target, name);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int intField(Object target, String name) {
        Object value = getFieldOrNull(target, name);
        return value instanceof Number ? ((Number) value).intValue() : -1;
    }

    private static String intString(Object target, String name) {
        Object value = getFieldOrNull(target, name);
        return value instanceof Number ? Integer.toString(((Number) value).intValue()) : "missing";
    }

    private static String boolString(Object target, String name) {
        Object value = getFieldOrNull(target, name);
        return value instanceof Boolean ? value.toString() : "missing";
    }

    private static String floatHex(Object target, String name) {
        Object value = getFieldOrNull(target, name);
        return value instanceof Number
                ? Integer.toHexString(Float.floatToIntBits(((Number) value).floatValue()))
                : "missing";
    }

    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        Class<?> current = type;
        while (current != null) {
            try {
                Field field = current.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    private static String sha256(String text) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(text.getBytes("UTF-8"));
        StringBuilder hex = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            hex.append(String.format("%02x", digest[i]));
        }
        return hex.toString();
    }

    private AiDiff() {
    }
}
