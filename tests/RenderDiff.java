import java.io.File;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 渲染层差分门禁（R0.1 + R0.2 + R0.3）。
 *
 * <p>用两个独立的 {@link URLClassLoader} 分别加载“改造前”和“改造后”的 core classes，
 * 对同一组渲染操作记录轨迹并逐行比较。全部调用走反射，因此本文件不依赖任何项目类。
 * Skia / Kotlin 运行时放在父加载器（系统类路径）中，避免原生库被重复加载。
 *
 * <p>覆盖范围：
 * <ul>
 *   <li>R0.1 文本度量：给 {@code GameFontMetrics} 安装纯 CPU 的假 provider，
 *       记录 {@code Paint} 的宽度测量、断行计数、字体度量与对齐状态。</li>
 *   <li>R0.2 draw call 轨迹：用动态代理包住 {@code GraphicsEngine}，记录每次调用的
 *       方法签名、参数、状态栈深度、裁剪、文本与纹理；默认方法经代理转发后仍进入日志。</li>
 *   <li>R0.3 软件光栅像素金标：在 {@code SkiaTexture} 的 raster surface 上绘制固定场景，
 *       对 ARGB 像素做 SHA-256。图形场景进入金标；文本场景依赖系统字体，只做版本间比较。</li>
 * </ul>
 *
 * <p>用法：
 * <pre>
 *   RenderDiff &lt;原版java classes&gt; &lt;原版kotlin classes&gt; &lt;重写java classes&gt; &lt;重写kotlin classes&gt;
 *   RenderDiff --record|--golden &lt;重写java classes&gt; &lt;重写kotlin classes&gt;
 * </pre>
 * 金标模式只比较与运行环境无关的行（{@code render-command.golden.txt} /
 * {@code render-frame.golden.txt}）；版本间比较包含依赖字体的测量值与文本像素。
 */
public final class RenderDiff {
    private static final String GRAPHICS = "com.corrodinggames.rts.gameFramework.graphics.";
    private static final String RENDER = "io.github.rwx.render.";
    private static final String CANVAS = "io.github.rwx.render.canvas.";
    private static final String GEOMETRY = "io.github.rwx.geometry.";

    private static final String COMMAND_GOLDEN = "tests/render-command.golden.txt";
    private static final String FRAME_GOLDEN = "tests/render-frame.golden.txt";

    private static int scenarioCount;

    public static void main(String[] args) throws Exception {
        if (args.length >= 1 && (args[0].equals("--golden") || args[0].equals("--record"))) {
            if (args.length != 3) {
                System.err.println("用法: RenderDiff --record|--golden <重写java classes> <重写kotlin classes>");
                System.exit(2);
            }
            boolean record = args[0].equals("--record");
            ClassLoader loader = newLoader(new File(args[1]), new File(args[2]));
            Trace trace = new Trace(true);
            run(loader, trace);
            if (record) {
                Files.write(Paths.get(COMMAND_GOLDEN), trace.commands.toString().getBytes(StandardCharsets.UTF_8));
                Files.write(Paths.get(FRAME_GOLDEN), trace.frames.toString().getBytes(StandardCharsets.UTF_8));
                System.out.printf("render-diff: 已记录 %d 个场景到 %s / %s%n",
                        scenarioCount, COMMAND_GOLDEN, FRAME_GOLDEN);
                return;
            }
            List<String> failures = new ArrayList<>();
            failures.addAll(compareGolden(COMMAND_GOLDEN, trace.commands.toString()));
            failures.addAll(compareGolden(FRAME_GOLDEN, trace.frames.toString()));
            if (failures.isEmpty()) {
                System.out.printf("render-diff: %d 个场景与金标一致%n", scenarioCount);
                return;
            }
            System.out.println("[FAIL] 渲染金标轨迹不一致");
            printDiff(failures, 40);
            System.exit(1);
        }
        if (args.length != 4) {
            System.err.println("用法: RenderDiff <原版java classes> <原版kotlin classes> "
                    + "<重写java classes> <重写kotlin classes>");
            System.err.println("      RenderDiff --record|--golden <重写java classes> <重写kotlin classes>");
            System.exit(2);
        }
        ClassLoader originalLoader = newLoader(new File(args[0]), new File(args[1]));
        ClassLoader rewrittenLoader = newLoader(new File(args[2]), new File(args[3]));

        Trace expected = new Trace(false);
        run(originalLoader, expected);
        Trace actual = new Trace(false);
        run(rewrittenLoader, actual);

        int failures = 0;
        failures += compareTrace("commands", expected.commands.toString(), actual.commands.toString());
        failures += compareTrace("frames", expected.frames.toString(), actual.frames.toString());
        System.out.printf("render-diff: %d 个场景，%d 个失败%n", scenarioCount, failures);
        if (failures != 0) {
            System.exit(1);
        }
    }

    // ------------------------------------------------------------------
    // 场景调度
    // ------------------------------------------------------------------

    private static void run(ClassLoader loader, Trace trace) throws Exception {
        metrics(loader, trace);
        commands(loader, trace);
        frames(loader, trace);
    }

    // ------------------------------------------------------------------
    // R0.1 文本度量（纯 CPU，假 provider）
    // ------------------------------------------------------------------

    private static void metrics(ClassLoader loader, Trace trace) throws Exception {
        scenarioCount++;
        Class<?> paintType = Class.forName(CANVAS + "Paint", true, loader);
        Class<?> metricsType = Class.forName(CANVAS + "GameFontMetrics", true, loader);
        Class<?> providerType = Class.forName(CANVAS + "GameFontMetricsProvider", true, loader);

        Object provider = Proxy.newProxyInstance(loader, new Class<?>[]{providerType}, (proxy, method, args) -> {
            switch (method.getName()) {
                case "lineHeight": {
                    float size = ((Number) args[0]).floatValue();
                    return size * 1.25f;
                }
                case "textWidth": {
                    String text = (String) args[0];
                    float size = ((Number) args[1]).floatValue();
                    return fakeWidth(text, size);
                }
                default:
                    if (method.getDeclaringClass() == Object.class) {
                        return objectMethod(proxy, method, args);
                    }
                    return null;
            }
        });
        Object metrics = metricsType.getField("INSTANCE").get(null);
        invoke(metrics, "install", provider);

        Object paint = paintType.getConstructor().newInstance();
        invoke(paint, "b", 16f);
        line(trace, "metrics size=16.0 width(\"Hello, world!\")=" + fmt(invoke(paint, "a", "Hello, world!")));
        line(trace, "metrics size=16.0 width(\"\")=" + fmt(invoke(paint, "a", "")));
        line(trace, "metrics size=16.0 width(\"iiiiiiiiii\")=" + fmt(invoke(paint, "a", "iiiiiiiiii")));
        line(trace, "metrics size=16.0 width(\"WWW\")=" + fmt(invoke(paint, "a", "WWW")));
        line(trace, "metrics size=16.0 lineHeight=" + fmt(invoke(paint, "l"))
                + " descent=" + fmt(invoke(paint, "m")));

        Class<?> fontMetricsType = Class.forName(CANVAS + "Paint$FontMetrics", true, loader);
        Object fontMetrics = fontMetricsType.getConstructor().newInstance();
        line(trace, "metrics fontMetrics lineHeight=" + fmt(invoke(paint, "a", fontMetrics))
                + " a=" + fmt(field(fontMetrics, "a")) + " b=" + fmt(field(fontMetrics, "b"))
                + " c=" + fmt(field(fontMetrics, "c")) + " d=" + fmt(field(fontMetrics, "d")));
        Object measured = invoke(paint, "n");
        line(trace, "metrics n() a=" + fmt(field(measured, "a")) + " b=" + fmt(field(measured, "b"))
                + " c=" + fmt(field(measured, "c")) + " d=" + fmt(field(measured, "d")));

        for (float size : new float[]{12.5f, 33.25f}) {
            invoke(paint, "b", size);
            line(trace, "metrics size=" + fmt(size) + " width(\"The quick brown fox\")="
                    + fmt(invoke(paint, "a", "The quick brown fox")));
            line(trace, "metrics size=" + fmt(size) + " lineHeight=" + fmt(invoke(paint, "l"))
                    + " descent=" + fmt(invoke(paint, "m")));
        }

        // 断行：按字符宽度累加，返回可放入 maxWidth 的字符数。
        invoke(paint, "b", 16f);
        char[] chars = "The quick brown fox jumps".toCharArray();
        for (float maxWidth : new float[]{0f, 10f, 40f, 160f}) {
            float[] widths = new float[chars.length];
            int count = (Integer) invoke(paint, "a", chars, 0, chars.length, maxWidth, widths);
            line(trace, "metrics break maxWidth=" + fmt(maxWidth) + " count=" + count
                    + " width0=" + fmt(widths[0]) + " widthLast=" + fmt(widths[chars.length - 1]));
        }
        for (boolean forwards : new boolean[]{true, false}) {
            float[] measuredWidth = new float[1];
            int count = (Integer) invoke(paint, "a", "abcdef", forwards, 25f, measuredWidth);
            line(trace, "metrics break forwards=" + forwards + " count=" + count
                    + " measured=" + fmt(measuredWidth[0]));
        }
        float[] widths = new float[chars.length];
        int filled = (Integer) invoke(paint, "a", chars, 0, chars.length, widths);
        line(trace, "metrics widths count=" + filled + " first=" + fmt(widths[0])
                + " last=" + fmt(widths[chars.length - 1]));

        // 零宽字符走 k() 回退分支。
        char[] zero = {'a', '\u0000', 'b'};
        float[] zeroWidths = new float[3];
        invoke(paint, "a", zero, 0, 3, zeroWidths);
        line(trace, "metrics zero-width first=" + fmt(zeroWidths[0])
                + " middle=" + fmt(zeroWidths[1]) + " last=" + fmt(zeroWidths[2]));

        Object rect = Class.forName(GEOMETRY + "Rect", true, loader).getConstructor().newInstance();
        invoke(paint, "a", "Hello", 0, 5, rect);
        line(trace, "metrics bounds=" + rect(rect));

        Class<?> alignType = Class.forName(CANVAS + "Paint$Align", true, loader);
        for (String name : new String[]{"LEFT", "CENTER", "RIGHT"}) {
            invoke(paint, "a", enumValue(alignType, name));
            line(trace, "metrics align=" + name + " get=" + invoke(paint, "j"));
        }
    }

    private static float fakeWidth(String text, float size) {
        float width = 0f;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == ' ') {
                width += 0.5f * size;
            } else if (c == 'i' || c == 'l' || c == '.' || c == '!') {
                width += 0.3f * size;
            } else if (c == 'W' || c == 'M') {
                width += 0.9f * size;
            } else if (c == '\u0000') {
                width += 0f;
            } else {
                width += 0.6f * size;
            }
        }
        return width;
    }

    // ------------------------------------------------------------------
    // R0.2 draw call 轨迹（动态代理）
    // ------------------------------------------------------------------

    private static void commands(ClassLoader loader, Trace trace) throws Exception {
        scenarioCount++;
        Class<?> engineType = Class.forName(RENDER + "SkiaGraphicsEngine", true, loader);
        Class<?> ifaceType = Class.forName(GRAPHICS + "GraphicsEngine", true, loader);
        Class<?> textureType = Class.forName(GRAPHICS + "Texture", true, loader);
        Class<?> paintType = Class.forName(CANVAS + "Paint", true, loader);
        Class<?> blendType = Class.forName(CANVAS + "CanvasBlendMode", true, loader);
        Class<?> alignType = Class.forName(CANVAS + "Paint$Align", true, loader);
        Class<?> styleType = Class.forName(CANVAS + "Paint$Style", true, loader);
        Class<?> rectType = Class.forName(GEOMETRY + "Rect", true, loader);
        Class<?> rectFType = Class.forName(GEOMETRY + "RectF", true, loader);

        Object root = newEngine(loader);
        Object source = invoke(root, "b", 16, 16, true);
        Object target = invoke(root, "b", 32, 24, true);
        Object engine = invoke(root, "b", target);

        Handler handler = new Handler(engine, ifaceType, textureType, paintType, trace);
        handler.register(source, "tex#0");
        handler.register(target, "tex#1");
        Object proxy = Proxy.newProxyInstance(loader, new Class<?>[]{ifaceType}, handler);

        Object fill = paintType.getConstructor().newInstance();
        invoke(fill, "b", 0xFF00FF00);
        Object stroke = paintType.getConstructor().newInstance();
        invoke(stroke, "b", 0xFFE0E0E0);
        invoke(stroke, "a", 2.5f);
        invoke(stroke, "a", enumValue(styleType, "STROKE"));

        Object rect = rect(rectType, 2, 3, 20, 18);
        Object rect2 = rect(rectType, 4, 5, 12, 9);
        Object rectF = rectF(rectFType, 1.5f, 2.25f, 18.75f, 16.5f);
        float[] points = {0f, 0f, 4f, 2f, 8f, 8f};

        invoke(proxy, "o");
        invoke(proxy, "a", 0xFF102030);
        invoke(proxy, "a", rect, fill);
        invoke(proxy, "a", rectF, fill);
        invoke(proxy, "c", rect, fill);
        invoke(proxy, "a", 1f, 2f, 4f, fill);
        invoke(proxy, "a", 0f, 0f, 10f, 5f, stroke);
        invoke(proxy, "a", points, 0, 6, stroke);
        invoke(proxy, "a", points, 2, 4, stroke);
        invoke(proxy, "b", source, rect, rect2, fill);

        // 状态栈：平移 / 旋转 / 缩放 / 复位
        invoke(proxy, "i");
        invoke(proxy, "b", 4f, 5f);
        invoke(proxy, "a", 30f, 8f, 8f);
        invoke(proxy, "a", 2f, 0.5f);
        invoke(proxy, "a", rect, fill);
        invoke(proxy, "a", 1.25f, 0.75f, 3f, 4f);
        invoke(proxy, "a", rectF, fill);
        invoke(proxy, "k");
        invoke(proxy, "a", 10f, 10f, 10f);
        invoke(proxy, "l");
        invoke(proxy, "j");
        invoke(proxy, "j");

        // 裁剪
        invoke(proxy, "i");
        invoke(proxy, "a", rect);
        invoke(proxy, "a", rectF);
        invoke(proxy, "a", rect, fill);
        invoke(proxy, "j");

        // 文本：对齐、换行、描边
        Object textPaint = paintType.getConstructor().newInstance();
        invoke(textPaint, "b", 14f);
        Object background = paintType.getConstructor().newInstance();
        invoke(background, "b", 0x80000000);
        invoke(proxy, "a", "single line", 10f, 12f, textPaint);
        invoke(textPaint, "a", enumValue(alignType, "CENTER"));
        invoke(proxy, "a", "centered", 16f, 12f, textPaint);
        invoke(textPaint, "a", enumValue(alignType, "RIGHT"));
        invoke(proxy, "a", "right", 30f, 12f, textPaint);
        invoke(textPaint, "a", enumValue(alignType, "LEFT"));
        invoke(proxy, "a", "row one\nrow two\nrow three", 4f, 20f, textPaint);
        invoke(proxy, "a", "outlined", 12f, 22f, textPaint, background, 1.5f);
        invoke(proxy, "a", "out\nlined", 12f, 22f, textPaint, background, 1.5f);
        handler.sensitive("RET a(String,Paint)=" + invoke(proxy, "a", "measure", textPaint));
        handler.sensitive("RET b(String,Paint)=" + invoke(proxy, "b", "measure", textPaint));
        handler.sensitive("RET a(String,Paint) multi=" + invoke(proxy, "a", "aa\nbbbb\nc", textPaint));
        handler.sensitive("RET b(String,Paint) multi=" + invoke(proxy, "b", "aa\nbbbb\nc", textPaint));
        invoke(proxy, "a", "", 0f, 0f, textPaint);

        // 纹理：整图、子矩形、平铺、旋转
        invoke(proxy, "a", source, rect, rect2, fill);
        invoke(proxy, "a", source, rect, rectF, fill);
        invoke(proxy, "b", source, 6f, 7f, fill);
        invoke(proxy, "a", source, 8f, 9f, fill, 45f, 1.5f);
        invoke(proxy, "a", source, rect, fill, 0, 0, 2, 3);
        invoke(proxy, "a", source, rectF, fill, 1.5f, -2f, 1, 1);

        // 混合与清屏
        invoke(proxy, "b", 0x80112233);
        invoke(proxy, "a", 0x4000FF00, enumValue(blendType, "Source"));
        invoke(proxy, "a", 0x00000000, enumValue(blendType, "Clear"));

        // DrawTimeOperation 默认方法：内部绘制也要进入日志
        Class<?> operationType = Class.forName(GRAPHICS + "DrawTimeOperation", true, loader);
        Object operation = Proxy.newProxyInstance(loader, new Class<?>[]{operationType}, (p, m, a) -> {
            if (m.getName().equals("draw")) {
                invoke(proxy, "a", rect, fill);
            }
            return null;
        });
        invoke(proxy, "a", operation);

        // 视口与状态查询
        invoke(proxy, "a", 40, 30);
        invoke(proxy, "m");
        invoke(proxy, "n");
        invoke(proxy, "p");
        invoke(proxy, "f");

        // 非法参数：异常类型也要一致
        try {
            invoke(proxy, "a", 1f, 2f, -1f, fill);
            handler.plain("THROW circle: none");
        } catch (IllegalArgumentException e) {
            handler.plain("THROW circle: " + e.getClass().getName());
        }
        try {
            invoke(proxy, "a", new float[]{1f, 2f}, 1, 2, fill);
            handler.plain("THROW points: none");
        } catch (IllegalArgumentException e) {
            handler.plain("THROW points: " + e.getClass().getName());
        }
        try {
            invoke(proxy, "a", 0, 5);
            handler.plain("THROW viewport: none");
        } catch (IllegalArgumentException e) {
            handler.plain("THROW viewport: " + e.getClass().getName());
        }

        invoke(proxy, "q");
        invoke(root, "q");
    }

    /** 记录并转发 GraphicsEngine 调用。 */
    private static final class Handler implements InvocationHandler {
        private final Object target;
        private final Class<?> ifaceType;
        private final Class<?> textureType;
        private final Class<?> paintType;
        private final Class<?> operationType;
        private final Trace trace;
        private final Map<Object, String> labels = new IdentityHashMap<>();
        private int depth;

        Handler(Object target, Class<?> ifaceType, Class<?> textureType, Class<?> paintType, Trace trace) {
            this.target = target;
            this.ifaceType = ifaceType;
            this.textureType = textureType;
            this.paintType = paintType;
            this.trace = trace;
            try {
                this.operationType = Class.forName(GRAPHICS + "DrawTimeOperation", true, ifaceType.getClassLoader());
            } catch (ClassNotFoundException e) {
                throw new IllegalStateException(e);
            }
        }

        void register(Object texture, String label) {
            labels.put(texture, label);
        }

        private String labelFor(Object texture) {
            String label = labels.get(texture);
            if (label != null) {
                return label;
            }
            label = "tex#" + labels.size();
            labels.put(texture, label);
            return label;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            if (method.getDeclaringClass() == Object.class) {
                return objectMethod(proxy, method, args);
            }
            StringBuilder line = new StringBuilder("CMD depth=").append(depth).append(' ')
                    .append(signature(method)).append(' ').append(describe(args));
            trace.command(line.toString(), false);

            if (method.getName().equals("a") && args != null && args.length == 1
                    && args[0] != null && operationType.isInstance(args[0])) {
                Method draw = args[0].getClass().getMethod("draw", ifaceType);
                draw.invoke(args[0], proxy);
                trace.command("RET " + signature(method), false);
                return null;
            }

            Object result;
            try {
                result = method.invoke(target, args);
            } catch (InvocationTargetException e) {
                Throwable cause = e.getCause();
                trace.command("THROW " + signature(method) + " " + cause.getClass().getName(), false);
                throw cause;
            }

            if (method.getName().equals("i") || method.getName().equals("k")) {
                depth++;
            } else if (method.getName().equals("j") || method.getName().equals("l")) {
                depth = Math.max(0, depth - 1);
            }
            if (result != null && textureType.isInstance(result)) {
                trace.command("RET " + signature(method) + " " + labelFor(result)
                        + " " + RenderDiff.invoke(result, "width") + "x"
                        + RenderDiff.invoke(result, "height"), false);
            } else if (result instanceof Number || result instanceof Boolean) {
                // Text measurement depends on the host's system fonts, so it is kept
                // out of the committed golden and only compared between versions.
                trace.command("RET " + signature(method) + " " + result, isTextMeasure(method));
            } else if (result != null) {
                trace.command("RET " + signature(method) + " " + result.getClass().getSimpleName(), false);
            }
            return result;
        }

        void plain(String line) {
            trace.command(line, false);
        }

        private boolean isTextMeasure(Method method) {
            Class<?>[] parameters = method.getParameterTypes();
            return parameters.length == 2
                    && parameters[0] == String.class
                    && paintType.isAssignableFrom(parameters[1]);
        }

        void sensitive(String line) {
            trace.command(line, true);
        }

        private String describe(Object[] args) {
            if (args == null || args.length == 0) {
                return "[]";
            }
            List<String> parts = new ArrayList<>(args.length);
            for (Object arg : args) {
                parts.add(describe(arg));
            }
            return parts.toString();
        }

        private String describe(Object arg) {
            if (arg == null) {
                return "null";
            }
            if (arg instanceof String) {
                return quote((String) arg);
            }
            if (arg instanceof Float) {
                return fmt(((Float) arg).floatValue());
            }
            if (arg instanceof Number || arg instanceof Boolean) {
                return arg.toString();
            }
            if (textureType.isInstance(arg)) {
                return labelFor(arg);
            }
            if (paintType.isInstance(arg)) {
                return describePaint(arg);
            }
            if (arg instanceof float[]) {
                float[] values = (float[]) arg;
                StringBuilder text = new StringBuilder("[");
                for (int i = 0; i < values.length; i++) {
                    if (i > 0) {
                        text.append(',');
                    }
                    text.append(fmt(values[i]));
                }
                return text.append(']').toString();
            }
            if (arg instanceof char[]) {
                return quote(new String((char[]) arg));
            }
            if (arg instanceof Enum) {
                return ((Enum<?>) arg).name();
            }
            if (operationType.isInstance(arg)) {
                return "drawOperation";
            }
            String name = arg.getClass().getSimpleName();
            if (name.equals("Rect") || name.equals("RectF")) {
                return rect(arg);
            }
            return name;
        }

        private String describePaint(Object paint) {
            try {
                return "paint[color=" + hex(RenderDiff.invoke(paint, "e"))
                        + " alpha=" + RenderDiff.invoke(paint, "f")
                        + " width=" + fmt(RenderDiff.invoke(paint, "g"))
                        + " size=" + fmt(RenderDiff.invoke(paint, "k"))
                        + " align=" + RenderDiff.invoke(paint, "j")
                        + " style=" + RenderDiff.invoke(paint, "d")
                        + " flags=" + RenderDiff.invoke(paint, "b") + "]";
            } catch (Exception e) {
                return "paint[error=" + e.getClass().getSimpleName() + "]";
            }
        }
    }

    // ------------------------------------------------------------------
    // R0.3 软件光栅像素金标
    // ------------------------------------------------------------------

    private static void frames(ClassLoader loader, Trace trace) throws Exception {
        scenarioCount++;
        String shapesHash = renderFrameHash(loader, false);
        String shapesAgain = renderFrameHash(loader, false);
        trace.frame("frame shapes 96x64 repeats=" + (shapesHash.equals(shapesAgain) ? "stable" : "unstable")
                + " sha256=" + shapesHash, false);

        String textHash = renderFrameHash(loader, true);
        String textAgain = renderFrameHash(loader, true);
        trace.frame("frame text 96x64 repeats=" + (textHash.equals(textAgain) ? "stable" : "unstable")
                + " sha256=" + textHash, true);
    }

    private static String renderFrameHash(ClassLoader loader, boolean withText) throws Exception {
        Class<?> paintType = Class.forName(CANVAS + "Paint", true, loader);
        Class<?> rectType = Class.forName(GEOMETRY + "Rect", true, loader);
        Class<?> rectFType = Class.forName(GEOMETRY + "RectF", true, loader);
        Class<?> styleType = Class.forName(CANVAS + "Paint$Style", true, loader);
        Class<?> alignType = Class.forName(CANVAS + "Paint$Align", true, loader);
        Class<?> blendType = Class.forName(CANVAS + "CanvasBlendMode", true, loader);

        Object root = newEngine(loader);
        try {
            Object canvasTexture = invoke(root, "b", 96, 64, true);
            Object canvas = invoke(root, "b", canvasTexture);

            Object fill = paintType.getConstructor().newInstance();
            invoke(fill, "b", 0xFF3A7BD5);
            Object stroke = paintType.getConstructor().newInstance();
            invoke(stroke, "b", 0xFFE0E0E0);
            invoke(stroke, "a", 2f);
            invoke(stroke, "a", enumValue(styleType, "STROKE"));
            Object translucent = paintType.getConstructor().newInstance();
            invoke(translucent, "b", 0x8020C040);

            invoke(canvas, "o");
            invoke(canvas, "a", 0xFF101820);
            invoke(canvas, "a", rect(rectType, 4, 4, 40, 24), fill);
            invoke(canvas, "a", rectF(rectFType, 8.5f, 8.25f, 36.75f, 22.5f), translucent);
            invoke(canvas, "c", rect(rectType, 44, 4, 92, 24), stroke);
            invoke(canvas, "a", 0f, 32f, 96f, 40f, stroke);
            invoke(canvas, "a", 30f, 14f, 10f, fill);
            invoke(canvas, "a", new float[]{2f, 44f, 18f, 50f, 34f, 44f, 50f, 52f}, 0, 8, stroke);

            invoke(canvas, "i");
            invoke(canvas, "b", 8f, 34f);
            invoke(canvas, "a", 20f, 8f, 8f);
            invoke(canvas, "a", 1.25f, 0.75f);
            invoke(canvas, "a", rect(rectType, 0, 0, 32, 10), fill);
            invoke(canvas, "j");

            invoke(canvas, "i");
            invoke(canvas, "a", rect(rectType, 8, 8, 88, 56));
            invoke(canvas, "a", rect(rectType, 60, 44, 90, 60), translucent);
            invoke(canvas, "j");

            Object sprite = invoke(root, "b", 8, 8, true);
            Object spriteCanvas = invoke(root, "b", sprite);
            invoke(spriteCanvas, "o");
            invoke(spriteCanvas, "a", 0xFFD04020);
            invoke(spriteCanvas, "a", rect(rectType, 0, 0, 8, 8), fill);
            invoke(canvas, "a", sprite, rect(rectType, 0, 0, 8, 8), rect(rectType, 70, 6, 86, 22), fill);
            invoke(canvas, "a", sprite, rect(rectType, 0, 0, 8, 8), rectF(rectFType, 70f, 30f, 90f, 40f), translucent);

            if (withText) {
                Object textPaint = paintType.getConstructor().newInstance();
                invoke(textPaint, "b", 12f);
                invoke(textPaint, "a", 0xFFFFFFFF);
                Object background = paintType.getConstructor().newInstance();
                invoke(background, "b", 0xC0000000);
                invoke(canvas, "a", "render frame", 4f, 12f, textPaint);
                invoke(textPaint, "a", enumValue(alignType, "CENTER"));
                invoke(canvas, "a", "center", 48f, 30f, textPaint);
                invoke(textPaint, "a", enumValue(alignType, "RIGHT"));
                invoke(canvas, "a", "right", 92f, 44f, textPaint);
                invoke(textPaint, "a", enumValue(alignType, "LEFT"));
                invoke(canvas, "a", "row one\nrow two", 6f, 56f, textPaint);
                invoke(canvas, "a", "outline", 50f, 56f, textPaint, background, 1f);
            }
            invoke(canvas, "a", 0x4000FF00, enumValue(blendType, "Source"));

            int[] pixels = (int[]) invoke(canvasTexture, "getArgbPixelsCopy");
            return sha256(pixels);
        } finally {
            invoke(root, "q");
        }
    }

    // ------------------------------------------------------------------
    // 反射与格式化工具
    // ------------------------------------------------------------------

    private static ClassLoader newLoader(File javaClasses, File kotlinClasses) throws Exception {
        List<URL> urls = new ArrayList<>();
        urls.add(javaClasses.toURI().toURL());
        urls.add(kotlinClasses.toURI().toURL());
        return new URLClassLoader(urls.toArray(new URL[0]), ClassLoader.getSystemClassLoader());
    }

    private static Object newEngine(ClassLoader loader) throws Exception {
        Class<?> engineType = Class.forName(RENDER + "SkiaGraphicsEngine", true, loader);
        Class<?> functionType = Class.forName("kotlin.jvm.functions.Function1", true, loader);
        Object readAsset = Proxy.newProxyInstance(loader, new Class<?>[]{functionType}, (proxy, method, args) ->
                method.getDeclaringClass() == Object.class ? objectMethod(proxy, method, args) : null);
        Constructor<?> constructor = engineType.getConstructor(functionType);
        return constructor.newInstance(readAsset);
    }

    private static Object objectMethod(Object proxy, Method method, Object[] args) {
        switch (method.getName()) {
            case "equals":
                return proxy == args[0];
            case "hashCode":
                return System.identityHashCode(proxy);
            case "toString":
                return proxy.getClass().getName() + "@" + Integer.toHexString(System.identityHashCode(proxy));
            default:
                return null;
        }
    }

    private static Object invoke(Object target, String name, Object... args) throws Exception {
        Method method = resolve(target.getClass(), name, args);
        try {
            return method.invoke(target, args);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof Exception) {
                throw (Exception) cause;
            }
            if (cause instanceof Error) {
                throw (Error) cause;
            }
            throw e;
        }
    }

    private static Method resolve(Class<?> type, String name, Object[] args) {
        for (Method method : type.getMethods()) {
            if (!method.getName().equals(name) || method.getParameterCount() != args.length) {
                continue;
            }
            Class<?>[] parameters = method.getParameterTypes();
            boolean matches = true;
            for (int i = 0; i < parameters.length; i++) {
                if (!compatible(parameters[i], args[i])) {
                    matches = false;
                    break;
                }
            }
            if (matches) {
                return method;
            }
        }
        throw new IllegalArgumentException("找不到方法 " + type.getSimpleName() + "." + name
                + "/" + args.length);
    }

    private static boolean compatible(Class<?> parameter, Object arg) {
        if (arg == null) {
            return !parameter.isPrimitive();
        }
        if (parameter.isInstance(arg)) {
            return true;
        }
        return (parameter == int.class && arg instanceof Integer)
                || (parameter == float.class && arg instanceof Float)
                || (parameter == boolean.class && arg instanceof Boolean)
                || (parameter == long.class && arg instanceof Long)
                || (parameter == double.class && arg instanceof Double);
    }

    private static Object rect(Class<?> rectType, int left, int top, int right, int bottom) throws Exception {
        Constructor<?> constructor = rectType.getConstructor(int.class, int.class, int.class, int.class);
        return constructor.newInstance(left, top, right, bottom);
    }

    private static Object rectF(Class<?> rectType, float left, float top, float right, float bottom)
            throws Exception {
        Constructor<?> constructor = rectType.getConstructor(float.class, float.class, float.class, float.class);
        return constructor.newInstance(left, top, right, bottom);
    }

    private static Object enumValue(Class<?> type, String name) {
        for (Object constant : type.getEnumConstants()) {
            if (((Enum<?>) constant).name().equals(name)) {
                return constant;
            }
        }
        throw new IllegalArgumentException("找不到枚举常量 " + name);
    }

    private static Object field(Object target, String name) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(target);
    }

    private static String rect(Object rect) {
        try {
            return "(" + fmt(field(rect, "a")) + "," + fmt(field(rect, "b")) + ","
                    + fmt(field(rect, "c")) + "," + fmt(field(rect, "d")) + ")";
        } catch (Exception e) {
            return "(error)";
        }
    }

    private static String fmt(Object value) {
        if (value instanceof Float) {
            return String.format(Locale.ROOT, "%.4f", ((Float) value).floatValue());
        }
        if (value instanceof Integer) {
            return String.format(Locale.ROOT, "%.1f", ((Integer) value).floatValue());
        }
        return String.valueOf(value);
    }

    private static String hex(Object value) {
        return String.format(Locale.ROOT, "%08x", ((Number) value).intValue());
    }

    private static String quote(String text) {
        return "\"" + text.replace("\\", "\\\\").replace("\n", "\\n").replace("\r", "\\r") + "\"";
    }

    private static String signature(Method method) {
        StringBuilder text = new StringBuilder(method.getName()).append('(');
        Class<?>[] parameters = method.getParameterTypes();
        for (int i = 0; i < parameters.length; i++) {
            if (i > 0) {
                text.append(',');
            }
            text.append(parameters[i].getSimpleName());
        }
        return text.append(')').toString();
    }

    private static String sha256(int[] pixels) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        ByteBuffer buffer = ByteBuffer.allocate(pixels.length * 4).order(ByteOrder.LITTLE_ENDIAN);
        for (int pixel : pixels) {
            buffer.putInt(pixel);
        }
        byte[] hash = digest.digest(buffer.array());
        StringBuilder text = new StringBuilder(hash.length * 2);
        for (byte value : hash) {
            text.append(String.format(Locale.ROOT, "%02x", value));
        }
        return text.toString();
    }

    // ------------------------------------------------------------------
    // 轨迹与比较
    // ------------------------------------------------------------------

    private static final class Trace {
        final StringBuilder commands = new StringBuilder();
        final StringBuilder frames = new StringBuilder();
        final boolean portable;
        private int commandIndex;
        private int frameIndex;

        Trace(boolean portable) {
            this.portable = portable;
        }

        void command(String line, boolean sensitive) {
            if (portable && sensitive) {
                return;
            }
            commands.append("command\t").append(commandIndex++).append('\t').append(line).append('\n');
        }

        void frame(String line, boolean sensitive) {
            if (portable && sensitive) {
                return;
            }
            frames.append("frame\t").append(frameIndex++).append('\t').append(line).append('\n');
        }
    }

    private static void line(Trace trace, String text) {
        trace.command(text, false);
    }

    private static List<String> compareGolden(String path, String actual) throws Exception {
        List<String> expected = Files.readAllLines(Paths.get(path), StandardCharsets.UTF_8);
        List<String> lines = actual.lines().toList();
        return expected.equals(lines) ? List.of() : diffLines(expected, lines);
    }

    private static int compareTrace(String name, String expected, String actual) {
        if (expected.equals(actual)) {
            System.out.println("[PASS] " + name);
            return 0;
        }
        System.out.println("[FAIL] " + name);
        List<String> lines = diffLines(expected.lines().toList(), actual.lines().toList());
        printDiff(lines, 40);
        return 1;
    }

    private static List<String> diffLines(List<String> expected, List<String> actual) {
        List<String> out = new ArrayList<>();
        int max = Math.max(expected.size(), actual.size());
        for (int i = 0; i < max; i++) {
            String left = i < expected.size() ? expected.get(i) : "<缺少>";
            String right = i < actual.size() ? actual.get(i) : "<缺少>";
            if (!left.equals(right)) {
                out.add("  - " + left);
                out.add("  + " + right);
            }
        }
        return out;
    }

    private static void printDiff(List<String> lines, int limit) {
        for (int i = 0; i < lines.size() && i < limit; i++) {
            System.out.println(lines.get(i));
        }
    }

    private RenderDiff() {
    }
}
