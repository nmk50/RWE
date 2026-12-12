import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * 全量配置解析差分：加载同一张地图，让引擎解析全部自定义单位配置，
 * 再把每个配置对象的字段值按“声明顺序路径”导出成文本。
 *
 * <p>只比较值，不比较类名和方法名，所以原版（混淆名）和重写版（语义名）
 * 可以直接逐行比较。枚举按序号输出，避免枚举常量改名造成噪声。
 *
 * <p>用法：{@code java ConfigDiff <地图路径>}
 */
public final class ConfigDiff {

    private static final long LOAD_TIMEOUT_MS = 60_000;
    private static final int MAX_DEPTH = 3;

    public static void main(String[] args) throws Exception {
        if (args.length == 2 && args[0].equals("--source")) {
            Class<?> target = Class.forName(args[1], false, ConfigDiff.class.getClassLoader());
            System.out.println("source=" + target.getProtectionDomain().getCodeSource().getLocation());
            return;
        }
        String mapPath = args.length > 0 ? args[0] : "maps/normal/l010;[demo]mission_1__-__Dividing_River.tmx";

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
            sessionType.getMethod("prepareMapAsync", String.class, viewportType)
                    .invoke(session, mapPath, viewport);
            Method step = sessionType.getMethod("step", float.class);
            Method loaded = sessionType.getMethod("isEngineGameLoaded");
            long deadline = System.currentTimeMillis() + LOAD_TIMEOUT_MS;
            while (!(Boolean) loaded.invoke(session)) {
                step.invoke(session, 0.0f);
                if (System.currentTimeMillis() > deadline) {
                    System.out.println("CONFIG_FAIL map load timeout: " + mapPath);
                    System.exit(1);
                }
                Thread.sleep(10L);
            }

            Class<?> configClass = Class.forName("com.corrodinggames.rts.game.units.custom.CustomUnitConfig");
            List<?> configs = findConfigList(configClass);
            if (configs == null || configs.isEmpty()) {
                System.out.println("CONFIG_FAIL 找不到已解析的单位配置列表");
                System.exit(1);
            }

            List<String> records = new ArrayList<>();
            for (Object config : configs) {
                if (config == null) {
                    continue;
                }
                List<String> lines = new ArrayList<>();
                walk(config, "c", 0, lines);
                Collections.sort(lines);
                records.add(String.join(" ", lines));
            }
            Collections.sort(records);

            System.out.println("map=" + mapPath);
            System.out.println("CONFIG_COUNT=" + records.size());
            for (String record : records) {
                System.out.println("unit=" + record);
            }
            System.out.println("CONFIG_OK");
        } finally {
            try {
                sessionType.getMethod("close").invoke(session);
            } catch (Throwable ignored) {
                // Shutdown hook also closes the session.
            }
        }
        System.exit(0);
    }

    /** 找到存放全部单位配置的静态列表；按元素类型匹配，不依赖字段名。 */
    private static List<?> findConfigList(Class<?> configClass) throws Exception {
        for (Field field : configClass.getDeclaredFields()) {
            if (!java.lang.reflect.Modifier.isStatic(field.getModifiers())) {
                continue;
            }
            if (!List.class.isAssignableFrom(field.getType())) {
                continue;
            }
            field.setAccessible(true);
            Object value = field.get(null);
            if (!(value instanceof List)) {
                continue;
            }
            List<?> list = (List<?>) value;
            if (list.isEmpty() || !configClass.isInstance(list.get(0))) {
                continue;
            }
            if (list.size() > 10) {
                return list;
            }
        }
        for (Field field : configClass.getDeclaredFields()) {
            if (!java.lang.reflect.Modifier.isStatic(field.getModifiers())) {
                continue;
            }
            if (!List.class.isAssignableFrom(field.getType())) {
                continue;
            }
            field.setAccessible(true);
            Object value = field.get(null);
            if (value instanceof List && !((List<?>) value).isEmpty()
                    && configClass.isInstance(((List<?>) value).get(0))) {
                return (List<?>) value;
            }
        }
        return null;
    }

    private static void walk(Object target, String path, int depth, List<String> out) {
        if (target == null) {
            out.add(path + "=null");
            return;
        }
        Class<?> type = target.getClass();
        if (depth > MAX_DEPTH) {
            out.add(path + "=<depth>");
            return;
        }
        if (type.getPackageName().startsWith("com.corrodinggames")
                && isNoisy(type.getPackageName(), type.getSimpleName())) {
            out.add(path + "=<skipped>");
            return;
        }
        Field[] fields = type.getDeclaredFields();
        for (int index = 0; index < fields.length; index++) {
            Field field = fields[index];
            if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) {
                continue;
            }
            String fieldPath = path + "." + field.getName();
            Object value;
            try {
                field.setAccessible(true);
                value = field.get(target);
            } catch (Throwable error) {
                out.add(fieldPath + "=<inaccessible>");
                continue;
            }
            String text = scalar(value);
            if (text != null) {
                out.add(fieldPath + "=" + text);
                continue;
            }
            if (value == null) {
                out.add(fieldPath + "=null");
                continue;
            }
            Class<?> valueType = value.getClass();
            if (valueType.isArray()) {
                int length = Array.getLength(value);
                if (valueType.getComponentType().isPrimitive()) {
                    StringBuilder array = new StringBuilder("[");
                    for (int i = 0; i < length; i++) {
                        if (i > 0) {
                            array.append(',');
                        }
                        array.append(Array.get(value, i));
                    }
                    out.add(fieldPath + "=" + array.append(']'));
                } else {
                    out.add(fieldPath + "=array(" + length + ")");
                }
                continue;
            }
            if (value instanceof Collection) {
                out.add(fieldPath + "=collection(" + ((Collection<?>) value).size() + ")");
                continue;
            }
            if (valueType.getPackageName().startsWith("com.corrodinggames")
                    && !isNoisy(valueType.getPackageName(), valueType.getSimpleName())) {
                walk(value, fieldPath, depth + 1, out);
                continue;
            }
            out.add(fieldPath + "=<ref>");
        }
    }

    private static String scalar(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof String) {
            return '"' + ((String) value).replace(" ", "\\s") + '"';
        }
        if (value instanceof Number || value instanceof Boolean || value instanceof Character) {
            return String.valueOf(value);
        }
        if (value instanceof Enum) {
            return "enum#" + ((Enum<?>) value).ordinal();
        }
        return null;
    }

    private static boolean isNoisy(String packageName, String simpleName) {
        if (packageName.startsWith("com.corrodinggames.rts.gameFramework.graphics")
                || packageName.startsWith("com.corrodinggames.rts.gameFramework.audio")
                || packageName.startsWith("com.corrodinggames.rts.gameFramework.local")) {
            return true;
        }
        switch (simpleName) {
            case "Texture":
            case "Sound":
            case "GameEngine":
            case "Paint":
                return true;
            default:
                return false;
        }
    }
}
