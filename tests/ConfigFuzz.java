import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 配置解析模糊测试：把一批“合法但奇怪”的单位配置文本直接交给解析器，
 * 记录解析成功/失败以及归一化后的错误信息，供原版与重写版逐行比较。
 *
 * <p>所有核心类都通过反射和候选名定位，因此同一份测试类可以分别跑在
 * 原版（混淆类名）和重写版（语义类名）的 classpath 上。
 *
 * <p>用法：{@code java ConfigFuzz}
 */
public final class ConfigFuzz {

    private static final long LOAD_TIMEOUT_MS = 60_000;
    private static final String BASE = "[core]\n"
            + "name : fuzzBaseline\n"
            + "class : CustomUnitMetadata\n"
            + "price : 100\n"
            + "maxHp : 100\n"
            + "mass : 100\n"
            + "radius : 10\n"
            + "[graphics]\n"
            + "total_frames : 1\n"
            + "image : base3.png\n"
            + "[movement]\n"
            + "movementType : AIR\n"
            + "moveSpeed : 1.0\n"
            + "[attack]\n"
            + "canAttack : false\n";

    /** 在 [core] 段追加键值，保持基线其余部分合法。 */
    private static String core(String extra) {
        return BASE.replace("[graphics]", extra + "[graphics]");
    }

    /** 在 [graphics] 段追加键值。 */
    private static String graphics(String extra) {
        return BASE.replace("[movement]", extra + "[movement]");
    }

    public static void main(String[] args) throws Exception {
        Class<?> storageType = Class.forName("io.github.rwx.PlatformStorage");
        Object storage = Class.forName("io.github.rwx.DesktopPlatformStorage")
                .getConstructor().newInstance();
        Class.forName("io.github.rwx.testing.HeadlessKoinKt")
                .getMethod("startHeadlessKoin", storageType)
                .invoke(null, storage);

        Class<?> viewportType = Class.forName("io.github.rwx.geometry.Viewport");
        Object viewport = viewportType.getConstructor(int.class, int.class).newInstance(640, 480);
        Class<?> sessionType = Class.forName("io.github.rwx.headless.HeadlessGameSession");
        Object session = sessionType.getConstructor(storageType, boolean.class)
                .newInstance(storage, false);

        try {
            String mapPath = "maps/normal/l010;[demo]mission_1__-__Dividing_River.tmx";
            sessionType.getMethod("prepareMapAsync", String.class, viewportType)
                    .invoke(session, mapPath, viewport);
            Method step = sessionType.getMethod("step", float.class);
            Method loaded = sessionType.getMethod("isEngineGameLoaded");
            long deadline = System.currentTimeMillis() + LOAD_TIMEOUT_MS;
            while (!(Boolean) loaded.invoke(session)) {
                step.invoke(session, 0.0f);
                if (System.currentTimeMillis() > deadline) {
                    System.out.println("CONFIG_FUZZ_FAIL map load timeout: " + mapPath);
                    System.exit(1);
                }
                Thread.sleep(10L);
            }

            Class<?> parserClass = findParserClass();
            Method parse = findParseMethod(parserClass);
            Class<?> assetType = parse.getParameterTypes()[4];
            Field errorField = findErrorField(parserClass);

            int failures = 0;
            for (Map.Entry<String, String> entry : cases().entrySet()) {
                String id = entry.getKey();
                // 放在真实单位目录里，让 image : base3.png 能解析到已存在的图片。
                String configPath = "units/aa_beam_gunship/fuzz-" + id + ".ini";
                errorField.set(null, null);
                String status;
                String error;
                try {
                    Object asset = assetType.getConstructor(InputStream.class, String.class)
                            .newInstance(
                                    new ByteArrayInputStream(entry.getValue().getBytes(StandardCharsets.UTF_8)),
                                    configPath);
                    Object result = parse.invoke(null, configPath,
                            new ByteArrayInputStream(entry.getValue().getBytes(StandardCharsets.UTF_8)),
                            0L, null, asset, null, null);
                    if (result != null) {
                        status = "OK";
                        error = "<none>";
                    } else {
                        status = "FAIL";
                        error = normalizeError((String) errorField.get(null));
                        failures++;
                    }
                } catch (Throwable thrown) {
                    Throwable cause = thrown.getCause() == null ? thrown : thrown.getCause();
                    status = "THROW";
                    error = normalizeError(cause.getClass().getSimpleName() + ": " + cause.getMessage());
                    failures++;
                }
                System.out.println("case=" + id);
                System.out.println("result=" + status);
                System.out.println("error=" + error);
            }
            System.out.println("CONFIG_FUZZ_OK cases=" + cases().size() + " failures=" + failures);
        } finally {
            try {
                sessionType.getMethod("close").invoke(session);
            } catch (Throwable ignored) {
                // Shutdown hook also closes the session.
            }
        }
        System.exit(0);
    }

    /** 解析器类名在重写版叫 CustomUnitConfigParser，原版是混淆名 ag。 */
    private static Class<?> findParserClass() throws ClassNotFoundException {
        for (String name : new String[]{
                "com.corrodinggames.rts.game.units.custom.CustomUnitConfigParser",
                "com.corrodinggames.rts.game.units.custom.ag"}) {
            try {
                return Class.forName(name);
            } catch (ClassNotFoundException ignored) {
                // Try the next candidate.
            }
        }
        throw new ClassNotFoundException("CustomUnitConfigParser");
    }

    /** 按签名找静态 parse：(String, InputStream, long, ModInfo, AssetInputStream, String, String)。 */
    private static Method findParseMethod(Class<?> parserClass) {
        for (Method method : parserClass.getMethods()) {
            Class<?>[] types = method.getParameterTypes();
            if (Modifier.isStatic(method.getModifiers())
                    && types.length == 7
                    && types[0] == String.class
                    && types[1] == InputStream.class
                    && types[2] == long.class) {
                method.setAccessible(true);
                return method;
            }
        }
        throw new IllegalStateException("找不到解析入口 parse");
    }

    /** 错误信息字段：重写版叫 lastErrorMessage，原版是 s。 */
    private static Field findErrorField(Class<?> parserClass) throws NoSuchFieldException {
        for (String name : new String[]{"lastErrorMessage", "s"}) {
            try {
                Field field = parserClass.getDeclaredField(name);
                if (Modifier.isStatic(field.getModifiers()) && field.getType() == String.class) {
                    field.setAccessible(true);
                    return field;
                }
            } catch (NoSuchFieldException ignored) {
                // Try the next candidate.
            }
        }
        for (Field field : parserClass.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) && field.getType() == String.class) {
                field.setAccessible(true);
                return field;
            }
        }
        throw new NoSuchFieldException("lastErrorMessage");
    }

    /** 把多行错误压成一行，并把数字归一化，避免路径/版本号/时长造成噪声。 */
    private static String normalizeError(String text) {
        if (text == null) {
            return "<none>";
        }
        String line = text.replace('\r', ' ').replace('\n', ' ')
                .replace('\\', '/')
                .replaceAll("[0-9]+", "#")
                .replaceAll("\\s+", " ")
                .trim();
        return line.isEmpty() ? "<empty>" : line;
    }

    /** 固定顺序的用例；合法用例应成功，畸形用例应稳定失败。 */
    private static Map<String, String> cases() {
        Map<String, String> cases = new LinkedHashMap<>();
        cases.put("baseline", BASE);
        cases.put("empty-file", "");
        cases.put("no-section", "name : fuzzNoSection\nmaxHp : 100\n");
        cases.put("missing-name", "[core]\nmaxHp : 100\n[graphics]\nimage : base3.png\n");
        cases.put("duplicate-name", core("name : fuzzDupA\nname : fuzzDupB\n"));
        cases.put("duplicate-section", BASE + "[core]\nmaxHp : 200\nradius : 12\n");
        cases.put("unknown-core-key", core("totallyUnknownKey : 1\n"));
        cases.put("unknown-section", BASE + "[not_a_real_section]\nfoo : 1\n");
        cases.put("image-none", BASE.replace("image : base3.png", "image : NONE"));
        cases.put("hp-abc", core("maxHp : abc\n"));
        cases.put("hp-overflow", core("maxHp : 1e999\n"));
        cases.put("hp-nan", core("maxHp : NaN\n"));
        cases.put("hp-infinity", core("maxHp : Infinity\n"));
        cases.put("hp-negative", core("maxHp : -5\n"));
        cases.put("hp-int-min", core("maxHp : -2147483648\n"));
        cases.put("hp-int-max", core("maxHp : 2147483647\n"));
        cases.put("radius-huge", core("radius : 1e30\n"));
        cases.put("radius-negative", core("radius : -100\n"));
        cases.put("global-scale-nan", core("globalScale : NaN\n"));
        cases.put("build-speed-text", core("buildSpeed : 35s\nbuildSpeed : notATime\n"));
        cases.put("boolean-maybe", core("isBio : maybe\n"));
        cases.put("strict-level-2", core("strictLevel : 2\n"));
        cases.put("strict-level-negative", core("strictLevel : -1\n"));
        cases.put("name-self", "[core]\nname : self\nmaxHp : 100\n[graphics]\nimage : base3.png\n");
        cases.put("name-self-prefix", "[core]\nname : self.fuzz\nmaxHp : 100\n[graphics]\nimage : base3.png\n");
        cases.put("tags-space-strict", core("strictLevel : 1\ntags : bad tag\n"));
        cases.put("copy-from-missing", core("copyFrom : missing-template.ini\n"));
        cases.put("logic-deep", graphics("isVisible : if " + "not ".repeat(10) + "self.flying\n"));
        cases.put("logic-unbalanced", graphics("isVisible : if (self.flying\n"));
        cases.put("logic-unknown-function", graphics("isVisible : if self.isNotARealFunction(1)\n"));
        cases.put("logic-wrong-type", graphics("isVisible : if 123abc\n"));
        cases.put("logic-nested-attack", BASE
                + "canAttackFlyingUnits : if not not not self.flying\n");
        cases.put("logic-deep-attack", BASE
                + "canAttackLandUnits : if " + "not ".repeat(20) + "self.flying\n");
        return cases;
    }
}
