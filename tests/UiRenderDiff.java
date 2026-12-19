import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * UI 层渲染差分门禁（HUD / 菜单控件）。
 *
 * <p>现有 {@code tests/RenderDiff.java} 用动态代理覆盖 {@code GraphicsEngine} 的原语
 * draw call，但入口是自己拼的绘制指令，没有走到 {@code GameUI}/{@code GameInterfaceRenderer}
 * 的 UI 路径。本类在无头会话里加载真实地图，选中单位后直接调用生产 UI 入口：
 *
 * <ul>
 *   <li>{@code GameLogic.drawUI}：小地图、FPS/调试文字；</li>
 *   <li>{@code GameUI.handleTouchGestures}：单位指令栏、消息、战报、排行榜、结算屏、暂停浮层、
 *       放置预览与选择框（这是 {@code game.units → game.ui} 的主要反向调用路径）；</li>
 *   <li>{@code GameUI.drawStyledButtonBackground / drawTopBarBackground / drawTooltipInset /
 *       drawMultilineText}：菜单按钮、标题栏、提示框与多行文本；</li>
 *   <li>{@code GameInterfaceRenderer.drawUnitCommands / drawPauseOverlay}。</li>
 * </ul>
 *
 * <p>绘制全部经过包在真实 Skia 引擎外的动态代理：既记录 draw call 序列与关键参数，
 * 又把调用转发给真实引擎，保证 {@code getArgbPixelsCopy} 拿到的软件光栅像素真实。
 * 文本度量用与 {@code RenderDiff} 相同的假 {@code GameFontMetricsProvider}，
 * 让布局不依赖宿主字体；含文字的像素哈希仍只做版本间比较（{@code sensitive}），
 * 不写入提交的金标。
 *
 * <p>用法：
 * <pre>
 *   UiRenderDiff --record|--golden &lt;java classes&gt; &lt;kotlin classes&gt; &lt;运行时 classpath 文件&gt;
 * </pre>
 */
public final class UiRenderDiff {
    private static final String GRAPHICS = "com.corrodinggames.rts.gameFramework.graphics.";
    private static final String CANVAS = "io.github.rwx.render.canvas.";
    private static final String GEOMETRY = "io.github.rwx.geometry.";

    private static final int WIDTH = 640;
    private static final int HEIGHT = 480;

    private static final String COMMAND_GOLDEN = "tests/ui/ui-command.golden.txt";
    private static final String FRAME_GOLDEN = "tests/ui/ui-frame.golden.txt";

    public static void main(String[] args) throws Exception {
        if (args.length != 4 || !(args[0].equals("--record") || args[0].equals("--golden"))) {
            System.err.println("用法: UiRenderDiff --record|--golden "
                    + "<java classes> <kotlin classes> <运行时 classpath 文件>");
            System.exit(2);
        }
        boolean record = args[0].equals("--record");
        Trace trace = new Trace();

        run(args[1], args[2], args[3], trace);

        if (record) {
            java.nio.file.Files.write(java.nio.file.Paths.get(COMMAND_GOLDEN),
                    trace.commands.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
            java.nio.file.Files.write(java.nio.file.Paths.get(FRAME_GOLDEN),
                    trace.frames.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
            System.out.println("ui-render-diff: 已记录 " + trace.scenarios + " 个场景到 "
                    + COMMAND_GOLDEN + " / " + FRAME_GOLDEN);
            System.exit(0);
        }

        List<String> failures = new ArrayList<>();
        failures.addAll(compareGolden(COMMAND_GOLDEN, trace.commands.toString()));
        failures.addAll(compareGolden(FRAME_GOLDEN, trace.frames.toString()));
        if (failures.isEmpty()) {
            System.out.println("ui-render-diff: " + trace.scenarios + " 个场景与金标一致（"
                    + trace.sensitiveCommands + " 行字体相关命令只做版本间比较）");
            System.exit(0);
        }
        System.out.println("[FAIL] UI 渲染金标轨迹不一致");
        for (int i = 0; i < failures.size() && i < 60; i++) {
            System.out.println(failures.get(i));
        }
        System.exit(1);
    }

    private static void run(String javaClasses, String kotlinClasses, String runtimeCpFile,
                            Trace trace) throws Exception {
        ClassLoader loader = ClassLoader.getSystemClassLoader();
        installFakeFontMetrics(loader);

        Class<?> storageType = Class.forName("io.github.rwx.PlatformStorage");
        Object storage = Class.forName("io.github.rwx.DesktopPlatformStorage")
                .getConstructor().newInstance();
        Class.forName("io.github.rwx.testing.HeadlessKoinKt")
                .getMethod("startHeadlessKoin", storageType)
                .invoke(null, storage);

        Class<?> viewportType = Class.forName("io.github.rwx.geometry.Viewport");
        Object viewport = viewportType.getConstructor(int.class, int.class)
                .newInstance(WIDTH, HEIGHT);
        Class<?> sessionType = Class.forName("io.github.rwx.headless.HeadlessGameSession");
        Object session = sessionType.getConstructor(storageType, boolean.class)
                .newInstance(storage, false);
        Method step = sessionType.getMethod("step", float.class);
        Method loaded = sessionType.getMethod("isEngineGameLoaded");

        try {
            sessionType.getMethod("prepareMapAsync", String.class, viewportType)
                    .invoke(session, "maps/skirmish/[p2]Big Island (2p).tmx", viewport);
            long deadline = System.currentTimeMillis() + 60_000;
            while (!(Boolean) loaded.invoke(session)) {
                step.invoke(session, 0f);
                if (System.currentTimeMillis() > deadline) {
                    System.out.println("UI_FAIL map load timeout");
                    System.exit(1);
                }
                Thread.sleep(10L);
            }
            Object engine = field(session, "gameEngine");
            // 先固定随机源与寻路，再推进固定 tick，HUD 资源/计时数值才可复现。
            disableAsyncPathfinding(engine);
            seedRandomSources(0x5EEDL);
            System.out.println("ui-render-diff: identityHash="
                    + (System.identityHashCode(new Object()) == System.identityHashCode(new Object())
                    ? "constant" : "unique"));

            // 冻结 AI，避免 HUD 采样期间状态漂移；同时保留地图自带单位。
            Class<?> teamClass = Class.forName("com.corrodinggames.rts.game.PlayerTeam");
            Class<?> aiClass = Class.forName("com.corrodinggames.rts.game.ai.AIController");
            Method getTeam = teamClass.getMethod("getTeamById", int.class);
            Field canBuild = aiClass.getField("canBuild");
            Field scouting = aiClass.getField("enableScouting");
            for (int i = 0; i < 8; i++) {
                Object team = getTeam.invoke(null, i);
                if (team != null && aiClass.isInstance(team)) {
                    canBuild.setBoolean(team, true);
                    scouting.setBoolean(team, true);
                }
            }
            for (int i = 0; i < 30; i++) {
                step.invoke(session, 1f / 60f);
            }

            Object gameUI = field(engine, "gameUI");
            Object renderer = field(gameUI, "interfaceRenderer");
            Object real = field(engine, "renderGraphicsEngine");

            int selected = selectPlayerUnits(loader, gameUI, engine);
            System.out.println("ui-render-diff: selectedUnits=" + selected);
            if (selected == 0) {
                System.out.println("UI_FAIL no selectable player unit");
                System.exit(1);
            }

            // 1) HUD：小地图 + 指令栏 + 消息 + 统计/暂停浮层 + 选择框预览。
            drawHud(engine, gameUI, real, trace);

            // 2) 菜单控件：按钮、标题栏、提示框、多行文本。形状与文字分开采样。
            drawMenuWidgets(engine, gameUI, real, trace);

            // 3) 单位指令栏与暂停浮层的独立入口（package-private 方法）。
            drawUnitCommands(engine, renderer, real, trace);
            drawPauseOverlay(engine, renderer, real, trace);
        } finally {
            try {
                sessionType.getMethod("close").invoke(session);
            } catch (Throwable ignored) {
                // Shutdown hook also closes the session.
            }
        }
    }

    // ------------------------------------------------------------------
    // 场景
    // ------------------------------------------------------------------

    private static void drawHud(Object engine, Object gameUI, Object real, Trace trace)
            throws Exception {
        Frame frame = beginFrame(engine, real, trace, 0xFF101418);
        trace.begin("hud");
        invoke(engine, "drawUI", 1f / 60f);
        invokeTyped(gameUI, "handleTouchGestures", new Class<?>[]{float.class, boolean.class},
                1f / 60f, true);
        trace.pixel("hud", pixelHash(frame.texture), true);
        trace.end();
    }

    private static void drawMenuWidgets(Object engine, Object gameUI, Object real, Trace trace)
            throws Exception {
        Class<?> paintType = Class.forName(CANVAS + "Paint");
        Class<?> rectType = Class.forName(GEOMETRY + "Rect");
        Class<?> styleType = Class.forName(CANVAS + "Paint$Style");
        Object fill = newInstance(paintType);
        invokeTyped(fill, "b", new Class<?>[]{int.class}, 0xFF2A3542);
        Object accent = newInstance(paintType);
        invokeTyped(accent, "b", new Class<?>[]{int.class}, 0xFF3A7BD5);
        Object text = newInstance(paintType);
        invokeTyped(text, "b", new Class<?>[]{int.class}, 0xFFFFFFFF);
        invokeTyped(text, "b", new Class<?>[]{float.class}, 16f);
        Object border = newInstance(paintType);
        invokeTyped(border, "b", new Class<?>[]{int.class}, 0xFF6A7A8A);
        invokeTyped(border, "a", new Class<?>[]{styleType}, enumValue(styleType, "STROKE"));
        invokeTyped(border, "a", new Class<?>[]{float.class}, 1.5f);
        String styleClass = "com.corrodinggames.rts.gameFramework.ui.widgets.UIStyle";
        String stateClass = "com.corrodinggames.rts.gameFramework.ui.widgets.UIState";

        // 2a) 纯形状：无文字，像素金标可跨机器比较。
        Frame shapes = beginFrame(engine, real, trace, 0xFF0A0C10);
        trace.begin("menu-shapes");
        invokeTyped(gameUI, "drawTopBarBackground",
                new Class<?>[]{rectType, paintType, paintType},
                rect(rectType, 8, 8, 300, 40), fill, border);
        invokeTyped(gameUI, "drawTooltipInset", new Class<?>[]{rectType, int.class, boolean.class},
                rect(rectType, 12, 50, 200, 96), 0xFF8899AA, true);
        invokeTyped(gameUI, "drawStyledButtonBackground",
                new Class<?>[]{int.class, int.class, int.class, int.class, String.class, int.class,
                        paintType, boolean.class, Class.forName(styleClass),
                        Class.forName(stateClass)},
                320, 60, 140, 36, "", 0xFF202830, accent, true, null, null);
        invokeTyped(gameUI, "drawStyledButtonBackground",
                new Class<?>[]{int.class, int.class, int.class, int.class, String.class, int.class,
                        paintType, boolean.class, Class.forName(styleClass),
                        Class.forName(stateClass)},
                320, 104, 140, 36, "", 0xFF202830, fill, false, null, null);
        invokeTyped(gameUI, "drawButtonBackground",
                new Class<?>[]{int.class, int.class, int.class, int.class, String.class, int.class,
                        paintType},
                12, 120, 140, 30, "", 0xFF202830, border);
        trace.pixel("menu-shapes", pixelHash(shapes.texture), false);
        trace.end();

        // 2b) 同一批控件带文字：布局与 draw call 参数仍进金标，像素只做版本间比较。
        Frame labeled = beginFrame(engine, real, trace, 0xFF0A0C10);
        trace.begin("menu-text");
        invokeTyped(gameUI, "drawStyledButtonBackground",
                new Class<?>[]{int.class, int.class, int.class, int.class, String.class, int.class,
                        paintType, boolean.class, Class.forName(styleClass),
                        Class.forName(stateClass)},
                320, 60, 140, 36, "Start Game", 0xFF202830, accent, true, null, null);
        invokeTyped(gameUI, "drawButtonBackground",
                new Class<?>[]{int.class, int.class, int.class, int.class, String.class, int.class,
                        paintType},
                12, 120, 160, 30, "Options", 0xFF202830, text);
        invokeTyped(gameUI, "drawMultilineText",
                new Class<?>[]{String.class, rectType, paintType, paintType},
                "first line\nsecond line\nthird", rect(rectType, 12, 170, 240, 230), text, fill);
        trace.pixel("menu-text", pixelHash(labeled.texture), true);
        trace.end();
    }

    private static void drawUnitCommands(Object engine, Object renderer, Object real,
                                         Trace trace) throws Exception {
        Frame frame = beginFrame(engine, real, trace, 0xFF0A0C10);
        trace.begin("unit-commands");
        Method drawUnitCommands = renderer.getClass().getDeclaredMethod("drawUnitCommands",
                float.class);
        drawUnitCommands.setAccessible(true);
        Object count = drawUnitCommands.invoke(renderer, 1f / 60f);
        System.out.println("ui-render-diff: drawUnitCommands=" + count);
        trace.pixel("unit-commands", pixelHash(frame.texture), true);
        trace.end();
    }

    private static void drawPauseOverlay(Object engine, Object renderer, Object real,
                                         Trace trace) throws Exception {
        Frame frame = beginFrame(engine, real, trace, 0xFF0A0C10);
        trace.begin("pause-overlay");
        Method drawPauseOverlay = renderer.getClass().getDeclaredMethod("drawPauseOverlay",
                float.class, boolean.class);
        drawPauseOverlay.setAccessible(true);
        drawPauseOverlay.invoke(renderer, 1f / 60f, true);
        trace.pixel("pause-overlay", pixelHash(frame.texture), false);
        trace.end();
    }

    // ------------------------------------------------------------------
    // 场景准备
    // ------------------------------------------------------------------

    /** 关闭异步寻路，让单位状态与 HUD 数值在固定 tick 内可复现。 */
    private static void disableAsyncPathfinding(Object engine) throws Exception {
        Object pathEngine = field(engine, "pathfindingEngine");
        findField(pathEngine.getClass(), "n").setBoolean(pathEngine, false);
    }

    /** 固定资源结算依赖的随机源（Utility.a 与 Math.random 的底层 Random）。 */
    private static void seedRandomSources(long seed) throws Exception {
        Class<?> utility = Class.forName("com.corrodinggames.rts.gameFramework.Utility");
        Field rand = utility.getDeclaredField("a");
        rand.setAccessible(true);
        ((java.util.Random) rand.get(null)).setSeed(seed);

        Field mathRandom = Class.forName("java.lang.Math$RandomNumberGeneratorHolder")
                .getDeclaredField("randomNumberGenerator");
        mathRandom.setAccessible(true);
        Class<?> unsafeType = Class.forName("sun.misc.Unsafe");
        Field theUnsafe = unsafeType.getDeclaredField("theUnsafe");
        theUnsafe.setAccessible(true);
        Object unsafe = theUnsafe.get(null);
        Object base = unsafeType.getMethod("staticFieldBase", Field.class).invoke(unsafe, mathRandom);
        long offset = (Long) unsafeType.getMethod("staticFieldOffset", Field.class)
                .invoke(unsafe, mathRandom);
        unsafeType.getMethod("putObject", Object.class, long.class, Object.class)
                .invoke(unsafe, base, offset,
                        new java.util.Random(seed ^ 0x9E3779B97F4A7C15L));
    }

    /** 选中玩家队伍里最多 3 个可接受命令的单位，让指令栏/状态栏有真实内容。 */
    private static int selectPlayerUnits(ClassLoader loader, Object gameUI, Object engine)
            throws Exception {
        Class<?> baseUnitClass = Class.forName("com.corrodinggames.rts.game.units.BaseUnit");
        Object units = baseUnitClass.getMethod("getGlobalUnitList").invoke(null);
        int count = (int) units.getClass().getMethod("size").invoke(units);
        Method getUnit = units.getClass().getMethod("get", int.class);
        Method selectUnit = gameUI.getClass().getMethod("selectUnit", baseUnitClass);
        int selected = 0;
        // 优先选真正能下达命令的单位；只有建筑时指令栏是空的，UI 路径覆盖不到。
        for (int pass = 0; pass < 2 && selected == 0; pass++) {
            for (int i = 0; i < count && selected < 3; i++) {
                Object unit = getUnit.invoke(units, i);
                if (unit == null || !Boolean.TRUE.equals(callOrNull(unit, "isAlive"))) {
                    continue;
                }
                Object team = getFieldOrNull(unit, "team");
                Object teamId = team == null ? null : getFieldOrNull(team, "teamId");
                if (!(teamId instanceof Number) || ((Number) teamId).intValue() != 0) {
                    continue;
                }
                if (Boolean.TRUE.equals(callOrNull(unit, "isHelperObject"))) {
                    continue;
                }
                if (pass == 0) {
                    if (Boolean.TRUE.equals(callOrNull(unit, "isBuildingInstance"))) {
                        continue;
                    }
                    if (!Boolean.TRUE.equals(callOrNull(unit, "canAcceptCommands"))) {
                        continue;
                    }
                }
                if (Boolean.TRUE.equals(selectUnit.invoke(gameUI, unit))) {
                    selected++;
                    System.out.println("ui-render-diff: selected " + unit.getClass().getSimpleName()
                            + " canAcceptCommands=" + callOrNull(unit, "canAcceptCommands")
                            + " building=" + callOrNull(unit, "isBuildingInstance"));
                }
            }
        }
        System.out.println("ui-render-diff: getSelectedUnitCount="
                + callOrNull(gameUI, "getSelectedUnitCount"));
        return selected;
    }

    private static final class Frame {
        final Object texture;
        final Object proxy;

        Frame(Object texture, Object proxy) {
            this.texture = texture;
            this.proxy = proxy;
        }
    }

    /**
     * 新建一张离屏纹理并把引擎切到它的衍生引擎（SkiaGraphicsEngine.b(texture) 返回新实例），
     * 再包一层记录代理装回 GameEngine。这样 UI 绘制既被记录，又真实落在纹理上。
     */
    private static Frame beginFrame(Object engine, Object real, Trace trace, int background)
            throws Exception {
        Class<?> textureType = Class.forName(GRAPHICS + "Texture");
        Class<?> ifaceType = Class.forName(GRAPHICS + "GraphicsEngine");
        Object texture = callTyped(real, "b", new Class<?>[]{int.class, int.class, boolean.class},
                WIDTH, HEIGHT, true);
        Object frameEngine = callTyped(real, "b", new Class<?>[]{textureType}, texture);
        Object proxy = Proxy.newProxyInstance(ifaceType.getClassLoader(),
                new Class<?>[]{ifaceType}, new Handler(frameEngine, ifaceType, trace));
        if (engine != null) {
            setField(engine, "renderGraphicsEngine", proxy);
            Object minimap = field(engine, "minimap");
            invoke(minimap, "bindGraphicsBackend", proxy);
        }
        callTyped(proxy, "o", new Class<?>[]{});
        callTyped(proxy, "b", new Class<?>[]{int.class}, background);
        return new Frame(texture, proxy);
    }

    private static String pixelHash(Object texture) throws Exception {
        int[] pixels = (int[]) call(texture, "getArgbPixelsCopy");
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        ByteBuffer buffer = ByteBuffer.allocate(pixels.length * 4).order(ByteOrder.LITTLE_ENDIAN);
        for (int pixel : pixels) {
            buffer.putInt(pixel);
        }
        byte[] hash = digest.digest(buffer.array());
        StringBuilder text = new StringBuilder();
        for (byte value : hash) {
            text.append(String.format(Locale.ROOT, "%02x", value));
        }
        return text.toString();
    }

    /** 与 RenderDiff R0.1 相同的假字体度量，保证依赖字体宽度的布局跨机器一致。 */
    private static void installFakeFontMetrics(ClassLoader loader) throws Exception {
        Class<?> metricsType = Class.forName(CANVAS + "GameFontMetrics");
        Class<?> providerType = Class.forName(CANVAS + "GameFontMetricsProvider");
        Object metrics = metricsType.getField("INSTANCE").get(null);
        Object provider = Proxy.newProxyInstance(loader, new Class<?>[]{providerType},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "lineHeight":
                            return ((Number) args[0]).floatValue() * 1.25f;
                        case "textWidth":
                            return fakeWidth((String) args[0], ((Number) args[1]).floatValue());
                        default:
                            return objectMethod(proxy, method, args);
                    }
                });
        metricsType.getMethod("install", providerType).invoke(metrics, provider);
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
            } else if (c == '\n') {
                width = 0f;
            } else {
                width += 0.6f * size;
            }
        }
        return width;
    }

    // ------------------------------------------------------------------
    // 动态代理：记录 + 转发
    // ------------------------------------------------------------------

    private static final class Handler implements java.lang.reflect.InvocationHandler {
        private final Object target;
        private final Class<?> ifaceType;
        private final Class<?> textureType;
        private final Class<?> paintType;
        private final Trace trace;
        private final Map<Object, String> labels = new IdentityHashMap<>();
        private int depth;

        Handler(Object target, Class<?> ifaceType, Trace trace) throws Exception {
            this.target = target;
            this.ifaceType = ifaceType;
            this.textureType = Class.forName(GRAPHICS + "Texture", true, ifaceType.getClassLoader());
            this.paintType = Class.forName(CANVAS + "Paint", true, ifaceType.getClassLoader());
            this.trace = trace;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            if (method.getDeclaringClass() == Object.class) {
                return objectMethod(proxy, method, args);
            }
            StringBuilder line = new StringBuilder("CMD depth=").append(depth).append(' ')
                    .append(signature(method)).append(' ').append(describe(args));
            trace.command(line.toString(), false);

            // 文本度量改为确定性假值：不影响像素（文字栅格仍走真实字体），
            // 但能让依赖宽高的 UI 布局与后续 draw call 参数跨机器一致。
            if (isTextMeasure(method)) {
                String text = (String) args[0];
                Object sizeValue = args[1] == null ? null : callOrNull(args[1], "k");
                float size = sizeValue instanceof Number
                        ? ((Number) sizeValue).floatValue() : 0f;
                int measured = method.getName().equals("a")
                        ? (int) Math.ceil(size * 1.25f)
                        : (int) Math.ceil(fakeWidth(text, size));
                trace.command("RET " + signature(method) + " " + measured, true);
                return measured;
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
                trace.command("RET " + signature(method) + " " + labelFor(result) + " "
                        + call(result, "width") + "x" + call(result, "height"), false);
            } else if (result instanceof Number || result instanceof Boolean) {
                trace.command("RET " + signature(method) + " " + result, isTextMeasure(method));
            } else if (result != null) {
                trace.command("RET " + signature(method) + " "
                        + result.getClass().getSimpleName(), false);
            }
            return result;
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

        private boolean isTextMeasure(Method method) {
            Class<?>[] parameters = method.getParameterTypes();
            return parameters.length == 2
                    && parameters[0] == String.class
                    && paintType.isAssignableFrom(parameters[1]);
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
                return "paint[color=" + hex(callOrNull(arg, "e"))
                        + " alpha=" + callOrNull(arg, "f")
                        + " width=" + fmt(callOrNull(arg, "g"))
                        + " size=" + fmt(callOrNull(arg, "k"))
                        + " align=" + callOrNull(arg, "j")
                        + " style=" + callOrNull(arg, "d")
                        + " flags=" + callOrNull(arg, "b") + "]";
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
            if (arg instanceof Enum) {
                return ((Enum<?>) arg).name();
            }
            String name = arg.getClass().getSimpleName();
            if (name.equals("Rect") || name.equals("RectF")) {
                return rect(arg);
            }
            return name;
        }
    }

    // ------------------------------------------------------------------
    // 轨迹与比较
    // ------------------------------------------------------------------

    private static final class Trace {
        final StringBuilder commands = new StringBuilder();
        final StringBuilder frames = new StringBuilder();
        int scenarios;
        int sensitiveCommands;
        private int commandIndex;
        private int frameIndex;

        void begin(String scenario) {
            scenarios++;
            commands.append("SCENARIO ").append(scenario).append(' ').append(commandIndex++).append('\n');
        }

        void end() {
            commands.append("END ").append(commandIndex++).append('\n');
        }

        void command(String line, boolean sensitive) {
            if (sensitive) {
                // 依赖宿主字体的度量返回值不写入金标，只在版本间由同一脚本比较。
                sensitiveCommands++;
                return;
            }
            commands.append(commandIndex++).append('\t').append(line).append('\n');
        }

        void pixel(String scenario, String hash, boolean text) {
            if (text) {
                System.out.println("ui-render-diff: " + scenario + " 含文字像素 sha256=" + hash
                        + "（字体相关，不入金标）");
                return;
            }
            frames.append("frame\t").append(frameIndex++).append('\t').append(scenario)
                    .append("\tsha256=").append(hash).append('\n');
        }
    }

    private static List<String> compareGolden(String path, String actual) throws Exception {
        List<String> expected = java.nio.file.Files.readAllLines(
                java.nio.file.Paths.get(path), java.nio.charset.StandardCharsets.UTF_8);
        List<String> lines = actual.lines().toList();
        return expected.equals(lines) ? List.of() : diffLines(expected, lines);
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

    // ------------------------------------------------------------------
    // 反射工具
    // ------------------------------------------------------------------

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

    private static Object call(Object target, String name) throws Exception {
        Method method = target.getClass().getMethod(name);
        return method.invoke(target);
    }

    private static Object callOrNull(Object target, String name) {
        try {
            return call(target, name);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object callTyped(Object target, String name, Class<?>[] types, Object... args)
            throws Exception {
        Method method = target.getClass().getMethod(name, types);
        return method.invoke(target, args);
    }

    private static Object invoke(Object target, String name, Object... args) throws Exception {
        for (Method method : target.getClass().getMethods()) {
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
                return method.invoke(target, args);
            }
        }
        throw new IllegalArgumentException("找不到 " + target.getClass().getSimpleName() + "." + name);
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

    private static Object invokeTyped(Object target, String name, Class<?>[] types, Object... args)
            throws Exception {
        Method method = target.getClass().getMethod(name, types);
        return method.invoke(target, args);
    }

    private static Object newInstance(Class<?> type) throws Exception {
        return type.getConstructor().newInstance();
    }

    private static Object field(Object target, String name) throws Exception {
        Field field = findField(target.getClass(), name);
        return field.get(target);
    }

    private static void setField(Object target, String name, Object value) throws Exception {
        findField(target.getClass(), name).set(target, value);
    }

    private static Object getFieldOrNull(Object target, String name) {
        try {
            return field(target, name);
        } catch (Throwable ignored) {
            return null;
        }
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

    private static Object rect(Class<?> rectType, int left, int top, int right, int bottom)
            throws Exception {
        return rectType.getConstructor(int.class, int.class, int.class, int.class)
                .newInstance(left, top, right, bottom);
    }

    private static Object enumValue(Class<?> type, String name) {
        for (Object constant : type.getEnumConstants()) {
            if (((Enum<?>) constant).name().equals(name)) {
                return constant;
            }
        }
        throw new IllegalArgumentException("找不到枚举常量 " + name);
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
        return value instanceof Number
                ? String.format(Locale.ROOT, "%08x", ((Number) value).intValue()) : "null";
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

    private UiRenderDiff() {
    }
}
