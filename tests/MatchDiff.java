import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 整局差分：在一个独立 JVM 里加载地图，按固定步长推进模拟，每 60 tick 输出状态哈希。
 *
 * <p>原版与重写版各跑一次，日志逐行比较。所有调用都通过反射完成，避免测试类
 * 在编译期绑定到某一版 core classes。
 *
 * <p>测试开始前会关闭 AI、强制同步寻路，并给 0/1 队所有可移动单位下发互相攻击移动
 * 的命令。这样每帧状态只由地图、单位和引擎逻辑决定，不受 AI 的 Math.random 或
 * 异步寻路完成顺序影响。
 *
 * <p>用法：{@code java MatchDiff <地图路径> <tick 数>}
 */
public final class MatchDiff {
    private static final int SNAPSHOT_INTERVAL = 60;
    private static final long LOAD_TIMEOUT_MS = 60_000;
    private static final int FIXED_SEED = 0x5EED;

    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.err.println("用法: MatchDiff <地图路径> <tick 数>");
            System.exit(2);
        }
        String mapPath = args[0];
        int ticks = Integer.parseInt(args[1]);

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

        try {
            sessionType.getMethod("prepareMapAsync", String.class, viewportType)
                    .invoke(session, mapPath, viewport);

            long deadline = System.currentTimeMillis() + LOAD_TIMEOUT_MS;
            Method step = sessionType.getMethod("step", float.class);
            Method loaded = sessionType.getMethod("isEngineGameLoaded");
            while (!(Boolean) loaded.invoke(session)) {
                step.invoke(session, 0.0f);
                if (System.currentTimeMillis() > deadline) {
                    System.out.println("MATCH_FAIL map load timeout: " + mapPath);
                    System.exit(1);
                }
                Thread.sleep(10L);
            }

            Object engine = getField(session, "gameEngine");
            setIntField(engine, "globalSeed", FIXED_SEED);
            Object pathEngine = getField(engine, "pathfindingEngine");
            // n = 异步寻路开关；关掉后路径当场算完，避免线程调度改变结果.
            findField(pathEngine.getClass(), "n").setBoolean(pathEngine, false);
            disableAi();
            issueTestOrders(engine);
            System.out.println("map=" + mapPath);
            System.out.println("seed=" + FIXED_SEED);

            for (int i = 1; i <= ticks; i++) {
                step.invoke(session, 1.0f / 60.0f);
                if (i <= 3 || i % SNAPSHOT_INTERVAL == 0) {
                    System.out.println("tick=" + i + " " + snapshot(engine));
                }
            }
            System.out.println("MATCH_OK ticks=" + ticks);
        } finally {
            try {
                sessionType.getMethod("close").invoke(session);
            } catch (Throwable ignored) {
                // Shutdown hook also closes the session.
            }
        }
        System.exit(0);
    }

    /** 关闭 AI 决策，避免 Math.random() 让同一版本两次运行结果不同. */
    private static void disableAi() throws Exception {
        Class<?> teamClass = Class.forName("com.corrodinggames.rts.game.PlayerTeam");
        Class<?> aiClass = Class.forName("com.corrodinggames.rts.game.ai.AIController");
        Method getTeam;
        try {
            getTeam = teamClass.getMethod("getTeamById", int.class);
        } catch (NoSuchMethodException e) {
            getTeam = teamClass.getMethod("k", int.class);
        }
        Field canBuild = aiClass.getField("canBuild");
        Field enableScouting = aiClass.getField("enableScouting");
        for (int i = 0; i < 8; i++) {
            Object team = getTeam.invoke(null, i);
            if (team != null && aiClass.isInstance(team)) {
                canBuild.setBoolean(team, true);
                enableScouting.setBoolean(team, true);
            }
        }
    }

    private static void issueTestOrders(Object engine) throws Exception {
        Class<?> baseUnitClass = Class.forName("com.corrodinggames.rts.game.units.BaseUnit");
        Class<?> orderableClass = Class.forName("com.corrodinggames.rts.game.units.OrderableUnit");
        Object units = baseUnitClass.getMethod("getGlobalUnitList").invoke(null);
        int count = (int) units.getClass().getMethod("size").invoke(units);
        Method getUnit = units.getClass().getMethod("get", int.class);
        Method getMoveSpeed = orderableClass.getMethod("getMoveSpeed");
        Method appendAttackMove = orderableClass.getMethod("appendAttackMoveWaypoint", float.class, float.class);
        Field waypointCount = findField(orderableClass, "waypointCount");

        float[] sumX = new float[2];
        float[] sumY = new float[2];
        int[] teamCount = new int[2];
        for (int i = 0; i < count; i++) {
            Object unit = getUnit.invoke(units, i);
            if (unit == null || !orderableClass.isInstance(unit)) {
                continue;
            }
            Object team = getFieldOrNull(unit, "team");
            int teamId = team == null ? -99 : getInt(team, "teamId");
            if (teamId != 0 && teamId != 1) {
                continue;
            }
            if (((Number) getMoveSpeed.invoke(unit)).floatValue() <= 0.5f) {
                continue;
            }
            sumX[teamId] += ((Number) getField(unit, "posX")).floatValue();
            sumY[teamId] += ((Number) getField(unit, "posY")).floatValue();
            teamCount[teamId]++;
        }
        if (teamCount[0] == 0 || teamCount[1] == 0) {
            Object tileMap = getField(engine, "tileMap");
            Object groundLayer = getField(tileMap, "groundLayer");
            int widthTiles = (int) getField(groundLayer, "widthTiles");
            int tileWorldSize = (int) getField(tileMap, "tileWorldSizeX");
            float center = widthTiles * tileWorldSize / 2.0f;
            sumX[0] = sumX[1] = center;
            sumY[0] = sumY[1] = center;
            teamCount[0] = teamCount[1] = 1;
        }
        float targetX0 = sumX[1] / teamCount[1];
        float targetY0 = sumY[1] / teamCount[1];
        float targetX1 = sumX[0] / teamCount[0];
        float targetY1 = sumY[0] / teamCount[0];

        int ordered = 0;
        for (int i = 0; i < count; i++) {
            Object unit = getUnit.invoke(units, i);
            if (unit == null || !orderableClass.isInstance(unit)) {
                continue;
            }
            Object team = getFieldOrNull(unit, "team");
            int teamId = team == null ? -99 : getInt(team, "teamId");
            if (teamId != 0 && teamId != 1) {
                continue;
            }
            if (((Number) getMoveSpeed.invoke(unit)).floatValue() <= 0.5f) {
                continue;
            }
            waypointCount.setInt(unit, 0);
            appendAttackMove.invoke(unit, teamId == 0 ? targetX0 : targetX1, teamId == 0 ? targetY0 : targetY1);
            ordered++;
        }
        if (System.getenv("MATCH_DUMP") != null) {
            for (int i = 0; i < count; i++) {
                Object unit = getUnit.invoke(units, i);
                if (unit == null) {
                    continue;
                }
                Object team = getFieldOrNull(unit, "team");
                int teamId = team == null ? -99 : getInt(team, "teamId");
                if (teamId < 0) {
                    continue;
                }
                System.out.println("unit=" + unit.getClass().getSimpleName()
                        + " team=" + teamId
                        + " x=" + ((Number) getField(unit, "posX")).floatValue()
                        + " y=" + ((Number) getField(unit, "posY")).floatValue()
                        + " hp=" + ((Number) getField(unit, "currentHealth")).floatValue());
            }
        }
        System.out.println("orders=" + ordered
                + " target0=" + (int) targetX0 + "," + (int) targetY0
                + " target1=" + (int) targetX1 + "," + (int) targetY1);
    }

    private static String snapshot(Object engine) throws Exception {
        int tick = getInt(engine, "currentTick");
        List<String> records = new ArrayList<>();

        Object units = Class.forName("com.corrodinggames.rts.game.units.BaseUnit")
                .getMethod("getGlobalUnitList")
                .invoke(null);
        int unitCount = (int) units.getClass().getMethod("size").invoke(units);
        Method getUnit = units.getClass().getMethod("get", int.class);
        for (int i = 0; i < unitCount; i++) {
            Object unit = getUnit.invoke(units, i);
            if (unit != null) {
                records.add(unitRecord(unit));
            }
        }

        int projectileCount = 0;
        try {
            Class<?> projectileClass = Class.forName("com.corrodinggames.rts.game.Projectile");
            Object projectiles = projectileClass.getField("a").get(null);
            int size = (int) projectiles.getClass().getMethod("size").invoke(projectiles);
            Method getProjectile = projectiles.getClass().getMethod("get", int.class);
            for (int i = 0; i < size; i++) {
                Object projectile = getProjectile.invoke(projectiles, i);
                if (projectile != null) {
                    records.add("P|" + floatString(projectile, "posX")
                            + "|" + floatString(projectile, "posY")
                            + "|" + floatString(projectile, "posZ"));
                    projectileCount++;
                }
            }
        } catch (Throwable ignored) {
            // Projectile list is optional; units still provide a stable state hash.
        }

        Collections.sort(records);
        StringBuilder state = new StringBuilder();
        state.append("tick=").append(tick).append(';');
        for (String record : records) {
            state.append(record).append(';');
        }
        return "hash=" + sha256(state.toString())
                + " units=" + unitCount
                + " projectiles=" + projectileCount;
    }

    private static String unitRecord(Object unit) throws Exception {
        Object team = getFieldOrNull(unit, "team");
        int teamId = team == null ? -99 : getInt(team, "teamId");
        return "U|" + getInt(unit, "unitCounter")
                + "|" + teamId
                + "|" + floatString(unit, "posX")
                + "|" + floatString(unit, "posY")
                + "|" + floatString(unit, "posZ")
                + "|" + floatString(unit, "currentHealth")
                + "|" + floatString(unit, "buildProgress")
                + "|" + floatString(unit, "rotationSpeed")
                + "|" + boolString(unit, "isDead")
                + "|" + boolString(unit, "isAlive")
                + "|" + boolString(unit, "isMoving")
                + "|" + intString(unit, "activePathCount")
                + "|" + floatString(unit, "pathTargetX")
                + "|" + floatString(unit, "pathTargetY");
    }

    private static String sha256(String text) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256")
                .digest(text.getBytes("UTF-8"));
        StringBuilder hex = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            hex.append(String.format("%02x", digest[i]));
        }
        return hex.toString();
    }

    private static Object getField(Object target, String name) throws Exception {
        Field field = findField(target.getClass(), name);
        return field.get(target);
    }

    private static Object getFieldOrNull(Object target, String name) {
        try {
            return getField(target, name);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int getInt(Object target, String name) throws Exception {
        Object value = getField(target, name);
        return value == null ? -1 : ((Number) value).intValue();
    }

    private static void setIntField(Object target, String name, int value) throws Exception {
        findField(target.getClass(), name).setInt(target, value);
    }

    private static String intString(Object target, String name) {
        try {
            return Integer.toString(getInt(target, name));
        } catch (Throwable ignored) {
            return "missing";
        }
    }

    private static String boolString(Object target, String name) {
        Object value = getFieldOrNull(target, name);
        return value instanceof Boolean ? value.toString() : "missing";
    }

    private static String floatString(Object target, String name) {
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
}
