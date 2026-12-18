import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 存档往返测试：进一局、存档、在新进程里读档，比较状态哈希。
 *
 * <p>分两个进程运行，因为无头引擎要求一个进程一个会话：
 * <pre>
 *   SaveRoundTrip save &lt;地图&gt; &lt;tick 数&gt; &lt;存档名&gt;
 *   SaveRoundTrip load &lt;存档名&gt;
 * </pre>
 * 两次输出 {@code STATE_HASH=...}，由脚本比较。全部调用走反射，因此同一个
 * 测试类可以在原版和重写版的 classpath 下运行。
 *
 * <p>用 {@code -Dlaunch.dir=...} 指定存档根目录，避免写到用户目录。
 */
public final class SaveRoundTrip {
    private static final long LOAD_TIMEOUT_MS = 60_000;
    private static final int FIXED_SEED = 0x5EED;

    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.err.println("用法: SaveRoundTrip save|load|roundtrip|golden ...");
            System.exit(2);
        }
        String mode = args[0];
        if ("roundtrip".equals(mode) || "golden".equals(mode) || "corpus".equals(mode)) {
            orchestrate(mode, args);
            return;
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

        try {
            Method step = sessionType.getMethod("step", float.class);
            if ("save".equals(mode)) {
                save(session, sessionType, step, viewport, viewportType, args[1],
                        Integer.parseInt(args[2]), args[3]);
            } else if ("load".equals(mode)) {
                load(session, sessionType, step, args[1], null);
            } else if ("loadfile".equals(mode)) {
                load(session, sessionType, step, null, args[1]);
            } else {
                System.err.println("未知模式: " + mode);
                System.exit(2);
            }
        } catch (Throwable error) {
            Throwable cause = error.getCause() == null ? error : error.getCause();
            System.out.println("LOAD_ERROR " + cause.getClass().getSimpleName()
                    + ": " + oneLine(cause.getMessage()));
            System.exit(3);
        } finally {
            try {
                sessionType.getMethod("close").invoke(session);
            } catch (Throwable ignored) {
                // 关闭失败不影响已经输出的哈希。
            }
        }
        System.exit(0);
    }


    private static void orchestrate(String mode, String[] args) throws Exception {
        if ("roundtrip".equals(mode)) {
            String map = args[1];
            int ticks = Integer.parseInt(args[2]);
            String name = "save-roundtrip-" + ProcessHandle.current().pid();
            String saved = runChild("save", map, Integer.toString(ticks), name);
            String loaded;
            try {
                loaded = runChild("load", name);
            } finally {
                deleteSave(name);
            }
            requireEqual(mode, saved, loaded);
            System.out.println("SAVE_ROUNDTRIP_OK hash=" + saved);
        } else if ("corpus".equals(mode)) {
            corpus(args[1]);
        } else {
            String fixture = args[1];
            String expected = args[2];
            if (!new java.io.File(fixture).isFile()) {
                System.out.println("SAVE_GOLDEN_FAIL missing fixture: " + fixture);
                System.exit(1);
            }
            String loaded = runChild("loadfile", new java.io.File(fixture).getAbsolutePath());
            requireEqual(mode, expected, loaded);
            System.out.println("SAVE_GOLDEN_OK hash=" + loaded);
        }
    }

    private static String runChild(String... args) throws Exception {
        ChildResult result = runChildRaw(120L, args);
        if (result.exitCode != 0) {
            System.out.print(result.output);
            System.out.println("SAVE_CHILD_FAIL exit=" + result.exitCode);
            System.exit(1);
        }
        for (String line : result.output.split("\\r?\\n")) {
            if (line.startsWith("STATE_HASH=")) {
                return line.substring("STATE_HASH=".length()).replace("hash=", "");
            }
        }
        System.out.print(result.output);
        System.out.println("SAVE_CHILD_FAIL no STATE_HASH");
        System.exit(1);
        return "";
    }

    private static final class ChildResult {
        final String output;
        final int exitCode;
        final boolean timedOut;

        ChildResult(String output, int exitCode, boolean timedOut) {
            this.output = output;
            this.exitCode = exitCode;
            this.timedOut = timedOut;
        }
    }

    /** 子进程运行一次加载；超时则强杀，避免损坏存档把测试挂死。 */
    private static ChildResult runChildRaw(long timeoutSeconds, String... args) throws Exception {
        List<String> command = new ArrayList<>();
        command.add(System.getProperty("java.home") + java.io.File.separator + "bin"
                + java.io.File.separator + "java");
        command.add("-Djava.awt.headless=true");
        command.add("-Dstdout.encoding=UTF-8");
        command.add("-cp");
        command.add(System.getProperty("java.class.path"));
        command.add("SaveRoundTrip");
        Collections.addAll(command, args);
        Process process = new ProcessBuilder(command)
                .redirectErrorStream(true)
                .start();
        java.util.concurrent.CompletableFuture<String> reader =
                java.util.concurrent.CompletableFuture.supplyAsync(() -> {
                    try {
                        return new String(process.getInputStream().readAllBytes(),
                                java.nio.charset.StandardCharsets.UTF_8);
                    } catch (java.io.IOException error) {
                        return "";
                    }
                });
        boolean finished = process.waitFor(timeoutSeconds, java.util.concurrent.TimeUnit.SECONDS);
        if (!finished) {
            process.destroyForcibly();
            return new ChildResult("", -1, true);
        }
        return new ChildResult(reader.get(), process.exitValue(), false);
    }

    /** 存档兼容性语料库：逐个加载，比对期望哈希或期望失败。 */
    private static void corpus(String manifestPath) throws Exception {
        List<String> lines = java.nio.file.Files.readAllLines(
                java.nio.file.Path.of(manifestPath), java.nio.charset.StandardCharsets.UTF_8);
        int cases = 0;
        int failures = 0;
        for (String line : lines) {
            if (line.isBlank() || line.startsWith("#")) {
                continue;
            }
            String[] parts = line.split("\\t");
            if (parts.length < 3) {
                System.out.println("SAVE_CORPUS_FAIL bad manifest line: " + line);
                System.exit(2);
            }
            cases++;
            String name = parts[0].trim();
            String file = new java.io.File(parts[1].trim()).getAbsolutePath();
            String expected = parts[2].trim();

            ChildResult result = new java.io.File(file).isFile()
                    ? runChildRaw(60L, "loadfile", file)
                    : new ChildResult("", -1, false);
            String hash = null;
            String category = "TIMEOUT";
            if (!result.timedOut) {
                if (result.exitCode == 0 && result.output.contains("LOAD_OK")) {
                    hash = hashFrom(result.output);
                    category = "OK";
                } else {
                    for (String outputLine : result.output.split("\\r?\\n")) {
                        if (outputLine.startsWith("LOAD_ERROR ")) {
                            category = outputLine.substring("LOAD_ERROR ".length());
                        } else if (outputLine.startsWith("LOAD_FAIL") && "TIMEOUT".equals(category)) {
                            category = "loadSaveFile returned false";
                        }
                    }
                    if ("TIMEOUT".equals(category)) {
                        category = "exit=" + result.exitCode;
                    }
                }
            }
            category = normalize(category);

            if ("OK".equals(category)) {
                if ("FAIL".equals(expected)) {
                    System.out.println("case=" + name);
                    System.out.println("result=UNEXPECTED_OK");
                    System.out.println("error=<none>");
                    failures++;
                } else if (!expected.equals(hash)) {
                    System.out.println("case=" + name);
                    System.out.println("result=HASH_MISMATCH");
                    System.out.println("error=expected " + expected + " got " + hash);
                    failures++;
                } else {
                    System.out.println("case=" + name);
                    System.out.println("result=OK");
                    System.out.println("error=<none>");
                }
            } else {
                boolean expectFail = "FAIL".equals(expected);
                System.out.println("case=" + name);
                System.out.println("result=" + (expectFail ? "FAIL" : "UNEXPECTED_FAIL"));
                System.out.println("error=" + category);
                if (!expectFail) {
                    failures++;
                }
            }
        }
        System.out.println("SAVE_CORPUS_OK cases=" + cases + " failures=" + failures);
        if (cases == 0 || failures != 0) {
            System.out.println("SAVE_CORPUS_FAIL cases=" + cases + " failures=" + failures);
            System.exit(1);
        }
    }

    private static String hashFrom(String output) {
        for (String line : output.split("\\r?\\n")) {
            if (line.startsWith("STATE_HASH=")) {
                return line.substring("STATE_HASH=".length()).replace("hash=", "");
            }
        }
        return "<missing>";
    }

    /** 错误类别压成一行并归一化数字，避免偏移量造成噪声。 */
    private static String normalize(String text) {
        if (text == null) {
            return "<none>";
        }
        return text.replace('\r', ' ').replace('\n', ' ')
                .replace('\\', '/')
                .replaceAll("[0-9]+", "#")
                .replaceAll("\\s+", " ")
                .trim();
    }

    private static String oneLine(String text) {
        return normalize(text);
    }

    private static boolean readSaveFile(Object saver, String filePath) throws Exception {
        try (java.io.DataInputStream data =
                     new java.io.DataInputStream(new java.io.BufferedInputStream(
                             new java.io.FileInputStream(filePath)))) {
            Class<?> streamClass = Class.forName(
                    "com.corrodinggames.rts.gameFramework.network.GameInputStream");
            Object stream = streamClass.getConstructor(java.io.DataInputStream.class)
                    .newInstance(data);
            return (Boolean) saver.getClass()
                    .getMethod("readSaveFromStream", streamClass, boolean.class,
                            boolean.class, boolean.class)
                    .invoke(saver, stream, false, false, false);
        }
    }

    private static java.io.File saveFile(String name) throws Exception {
        // 用引擎自己的保存路径推导方式，保证和 load 找到同一个文件。
        Class<?> saverClass = Class.forName("com.corrodinggames.rts.gameFramework.GameSaver");
        return (java.io.File) saverClass
                .getMethod("getSaveFile", String.class, String.class, boolean.class)
                .invoke(null, name + ".rwsave", "saves/", true);
    }

    private static void deleteSave(String name) {
        try {
            java.io.File file = saveFile(name);
            java.nio.file.Files.deleteIfExists(file.toPath());
        } catch (Throwable ignored) {
            // 清理失败不影响结果。
        }
    }

    private static void requireEqual(String mode, String expected, String actual) {
        if (!expected.equals(actual)) {
            System.out.println(mode.toUpperCase() + "_FAIL expected=" + expected + " actual=" + actual);
            System.exit(1);
        }
    }

    private static void save(Object session, Class<?> sessionType, Method step, Object viewport,
                             Class<?> viewportType, String mapPath, int ticks, String saveName)
            throws Exception {
        sessionType.getMethod("prepareMapAsync", String.class, viewportType)
                .invoke(session, mapPath, viewport);
        long deadline = System.currentTimeMillis() + LOAD_TIMEOUT_MS;
        Method loaded = sessionType.getMethod("isEngineGameLoaded");
        while (!(Boolean) loaded.invoke(session)) {
            step.invoke(session, 0.0f);
            if (System.currentTimeMillis() > deadline) {
                System.out.println("SAVE_FAIL map load timeout: " + mapPath);
                System.exit(1);
            }
            Thread.sleep(10L);
        }

        Object engine = getField(session, "gameEngine");
        setIntField(engine, "globalSeed", FIXED_SEED);
        Object pathEngine = getField(engine, "pathfindingEngine");
        findField(pathEngine.getClass(), "n").setBoolean(pathEngine, false);
        disableAi();
        issueTestOrders(engine);

        for (int i = 0; i < ticks; i++) {
            step.invoke(session, 1.0f / 60.0f);
        }
        System.out.println("STATE_HASH=" + snapshotHash(engine));
        System.out.println("STATE_LINE=" + snapshot(engine));

        Object saver = getField(engine, "gameSaver");
        saver.getClass().getMethod("saveGame", String.class, boolean.class)
                .invoke(saver, saveName, false);
        Object savedFile = saver.getClass()
                .getMethod("getSaveFilePath", String.class, boolean.class)
                .invoke(saver, saveName.endsWith(".rwsave") ? saveName : saveName + ".rwsave", true);
        System.out.println("SAVED=" + ((java.io.File) savedFile).getAbsolutePath());
    }

    private static void load(Object session, Class<?> sessionType, Method step, String saveName,
                             String filePath) throws Exception {
        // 先启动引擎；会话只有 step 过一次之后才持有 GameEngine。
        step.invoke(session, 0.0f);
        Object engine = getField(session, "gameEngine");
        Object saver = getField(engine, "gameSaver");
        boolean ok;
        if (filePath != null) {
            ok = readSaveFile(saver, filePath);
        } else {
            String fileName = saveName.endsWith(".rwsave") ? saveName : saveName + ".rwsave";
            ok = (Boolean) saver.getClass()
                    .getMethod("loadSaveFile", String.class, boolean.class)
                    .invoke(saver, fileName, false);
        }
        if (!ok) {
            System.out.println("LOAD_FAIL " + saveName);
            System.exit(1);
        }
        // 读档会触发地图加载；再推进 0 帧让引擎完成这一帧的收尾。
        step.invoke(session, 0.0f);
        System.out.println("STATE_HASH=" + snapshotHash(engine));
        System.out.println("STATE_LINE=" + snapshot(engine));
        System.out.println("LOAD_OK");
    }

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
            appendAttackMove.invoke(unit, teamId == 0 ? targetX0 : targetX1,
                    teamId == 0 ? targetY0 : targetY1);
        }
    }

    /** 与 MatchDiff 相同的状态摘要；读档前后应当完全一致。 */
    private static String snapshotHash(Object engine) throws Exception {
        return "hash=" + sha256(snapshotBody(engine));
    }

    private static String snapshot(Object engine) throws Exception {
        if (System.getenv("SAVE_DUMP") != null) {
            for (String record : snapshotRecords(engine)) {
                System.out.println("REC=" + record);
            }
            System.out.println("TICK=" + getInt(engine, "currentTick"));
        }
        return snapshotHash(engine) + " " + snapshotCounts(engine);
    }

    private static List<String> snapshotRecords(Object engine) throws Exception {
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
        Collections.sort(records);
        return records;
    }

    private static String snapshotBody(Object engine) throws Exception {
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
                }
            }
        } catch (Throwable ignored) {
            // 弹道列表缺失时只用单位状态。
        }
        Collections.sort(records);
        // 存档不保存 currentTick，读档后从 0 开始；比较单位与弹道状态即可。
        StringBuilder state = new StringBuilder();
        for (String record : records) {
            state.append(record).append(';');
        }
        return state.toString();
    }

    private static String snapshotCounts(Object engine) throws Exception {
        Object units = Class.forName("com.corrodinggames.rts.game.units.BaseUnit")
                .getMethod("getGlobalUnitList")
                .invoke(null);
        int unitCount = (int) units.getClass().getMethod("size").invoke(units);
        return "units=" + unitCount;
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
