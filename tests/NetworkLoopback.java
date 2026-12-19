import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * 网络层裸回环冒烟（N0.2 可行性探针 + N0.3 net.rudp 裸 loopback）。
 *
 * <p>只用反射加载项目 classes，不依赖任何项目类型：
 * <pre>
 *   NetworkLoopback loopback &lt;core java classes 目录&gt;
 *   NetworkLoopback engine   &lt;core java classes 目录&gt;
 * </pre>
 *
 * <p>{@code loopback} 直接使用 net.rudp 的 {@code ReliableServerSocket} / {@code ReliableSocket}
 * 在 127.0.0.1 上建连并双向收发一小段字节。它验证的是 rudp 传输本身可用，
 * 不经过 {@code NetworkEngine}，也不作为重构对象。
 *
 * <p>{@code engine} 是 N0.2 的可行性探针：结论是当前无法在无引导环境里构造
 * {@code NetworkEngine}（字段初始化就调用 {@code GameEngine.getInstance().getVersionCode()}，
 * 无头引导也拿不到 GameEngine 实例），因此 N0.2 的 loopback 冒烟需要等
 * {@code GameEngine.createGameEngine(...)} 级别的引导（N3+ 再补），本门禁只记录结论。
 */
public final class NetworkLoopback {

    public static void main(String[] args) throws Exception {
        if (args.length < 2 || args.length > 3) {
            System.err.println("用法: NetworkLoopback loopback|engine <core java classes 目录> [kotlin classes 目录]");
            System.exit(2);
        }
        File classes = new File(args[1]);
        if (!classes.isDirectory()) {
            System.err.println("NetworkLoopback: 找不到 classes 目录: " + classes);
            System.exit(2);
        }
        List<URL> urls = new ArrayList<>();
        urls.add(classes.toURI().toURL());
        if (args.length == 3 && new File(args[2]).isDirectory()) {
            urls.add(new File(args[2]).toURI().toURL());
        }
        String extra = System.getenv().getOrDefault("NETWORK_RUNTIME_CLASSPATH", "");
        for (String entry : extra.split(File.pathSeparator)) {
            if (!entry.isBlank()) {
                urls.add(new File(entry.trim()).toURI().toURL());
            }
        }
        ClassLoader loader = new URLClassLoader(
                urls.toArray(new URL[0]), ClassLoader.getPlatformClassLoader());
        if ("engine".equals(args[0])) {
            engineProbe(loader);
            return;
        }
        if (!"loopback".equals(args[0])) {
            System.err.println("未知模式: " + args[0]);
            System.exit(2);
        }
        loopback(loader);
    }

    // ------------------------------------------------------------------
    // N0.2：NetworkEngine loopback 可行性探针
    // ------------------------------------------------------------------

    private static void engineProbe(ClassLoader loader) throws Exception {
        Class<?> engineType = type(loader, "com.corrodinggames.rts.gameFramework.network.NetworkEngine");
        try {
            engineType.getConstructor().newInstance();
            System.out.println("N0.2=SUPPORTED NetworkEngine 可独立构造");
        } catch (InvocationTargetException error) {
            Throwable cause = error.getCause();
            StackTraceElement[] trace = cause.getStackTrace();
            String where = trace.length == 0 ? "<unknown>" : trace[0].toString();
            System.out.println("N0.2=UNSUPPORTED 构造 NetworkEngine 失败: "
                    + cause.getClass().getSimpleName() + " at " + where);
        } catch (Throwable error) {
            System.out.println("N0.2=UNSUPPORTED 构造 NetworkEngine 失败: "
                    + error.getClass().getSimpleName() + ": " + error.getMessage());
        }
        Object instance;
        try {
            instance = callStatic(type(loader, "com.corrodinggames.rts.gameFramework.GameEngine"),
                    "getInstance", new Class<?>[0]);
            System.out.println("GameEngine.getInstance()=" + (instance == null ? "null" : "present"));
        } catch (Throwable error) {
            System.out.println("GameEngine.getInstance()=ERROR " + error.getClass().getSimpleName()
                    + ": " + error.getMessage());
        }
        System.out.println("N0.2_NOTE=需要 GameEngine.createGameEngine(PlatformCallbacks) 级别的引导，"
                + "当前无头会话无法提供 GameEngine；loopback 冒烟推迟到 N3+");
    }

    // ------------------------------------------------------------------
    // N0.3：net.rudp 裸 loopback
    // ------------------------------------------------------------------

    private static void loopback(ClassLoader loader) throws Exception {
        byte[] payload = new byte[32];
        for (int i = 0; i < payload.length; i++) {
            payload[i] = (byte) (i * 7 + 1);
        }
        byte[] reply = "rudp-loopback-ack".getBytes(StandardCharsets.UTF_8);

        Class<?> inetAddress = type(loader, "java.net.InetAddress");
        Object loopbackAddress = callStatic(inetAddress, "getByName", new Class<?>[]{String.class}, "127.0.0.1");
        Class<?> serverType = type(loader, "net.rudp.ReliableServerSocket");
        Object server = serverType
                .getConstructor(int.class, int.class, inetAddress, boolean.class)
                .newInstance(0, 10, loopbackAddress, false);
        int port = ((Number) call(server, "getLocalPort", new Class<?>[0])).intValue();
        System.out.println("LOOPBACK port=" + port);

        List<Throwable> serverErrors = new ArrayList<>();
        List<byte[]> serverReceived = new ArrayList<>();
        Thread serverThread = new Thread(() -> {
            try {
                Object connection = call(server, "accept", new Class<?>[0]);
                try {
                    InputStream in = (InputStream) call(connection, "getInputStream", new Class<?>[0]);
                    byte[] received = readFully(in, payload.length);
                    serverReceived.add(received);
                    OutputStream out = (OutputStream) call(connection, "getOutputStream", new Class<?>[0]);
                    out.write(reply);
                    out.flush();
                } finally {
                    call(connection, "close", new Class<?>[0]);
                }
            } catch (Throwable error) {
                serverErrors.add(error);
            }
        }, "rudp-loopback-server");
        serverThread.setDaemon(true);
        serverThread.start();

        Class<?> clientType = type(loader, "net.rudp.ReliableSocket");
        Object client = clientType.getConstructor().newInstance();
        boolean sentOk;
        byte[] echoed;
        try {
            Class<?> socketAddress = type(loader, "java.net.SocketAddress");
            Object target = type(loader, "java.net.InetSocketAddress")
                    .getConstructor(String.class, int.class)
                    .newInstance("127.0.0.1", port);
            call(client, "connect", new Class<?>[]{socketAddress, int.class}, target, 5000);
            call(client, "setSoTimeout", new Class<?>[]{int.class}, 5000);
            OutputStream out = (OutputStream) call(client, "getOutputStream", new Class<?>[0]);
            out.write(payload);
            out.flush();
            sentOk = true;
            InputStream in = (InputStream) call(client, "getInputStream", new Class<?>[0]);
            echoed = readFully(in, reply.length);
        } catch (Throwable error) {
            System.out.println("LOOPBACK_FAIL client=" + error);
            System.exit(1);
            return;
        } finally {
            try {
                call(client, "close", new Class<?>[0]);
            } catch (Throwable ignored) {
                // 关闭失败不影响已记录的收发结果。
            }
            try {
                call(server, "close", new Class<?>[0]);
            } catch (Throwable ignored) {
                // 同上。
            }
            serverThread.join(5000L);
        }

        if (!serverErrors.isEmpty()) {
            System.out.println("LOOPBACK_FAIL server=" + serverErrors.get(0));
            System.exit(1);
        }
        if (serverReceived.isEmpty()) {
            System.out.println("LOOPBACK_FAIL server 未收到数据");
            System.exit(1);
        }
        boolean payloadMatch = java.util.Arrays.equals(serverReceived.get(0), payload);
        boolean echoMatch = java.util.Arrays.equals(echoed, reply);
        System.out.println("LOOPBACK_OK sent=" + payload.length
                + " received=" + serverReceived.get(0).length
                + " echo=" + echoed.length
                + " payloadMatch=" + payloadMatch
                + " echoMatch=" + echoMatch + " sentOk=" + sentOk);
        if (!payloadMatch || !echoMatch) {
            System.exit(1);
        }
    }

    private static byte[] readFully(InputStream in, int length) throws Exception {
        byte[] buffer = new byte[length];
        int offset = 0;
        long deadline = System.currentTimeMillis() + 5000L;
        while (offset < length) {
            int read = in.read(buffer, offset, length - offset);
            if (read < 0) {
                throw new java.io.EOFException("提前结束: " + offset + "/" + length);
            }
            offset += read;
            if (System.currentTimeMillis() > deadline) {
                throw new java.io.IOException("读取超时: " + offset + "/" + length);
            }
        }
        return buffer;
    }

    // ------------------------------------------------------------------
    // 反射工具
    // ------------------------------------------------------------------

    private static Class<?> type(ClassLoader loader, String name) throws ClassNotFoundException {
        return Class.forName(name, true, loader);
    }

    private static Object call(Object target, String name, Class<?>[] signature, Object... args)
            throws Exception {
        Method method = target.getClass().getMethod(name, signature);
        method.setAccessible(true);
        return method.invoke(target, args);
    }

    private static Object callStatic(Class<?> type, String name, Class<?>[] signature, Object... args)
            throws Exception {
        Method method = type.getMethod(name, signature);
        method.setAccessible(true);
        return method.invoke(null, args);
    }
}
