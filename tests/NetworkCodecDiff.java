import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 网络编解码差分门禁（N0.1 + N0.4）。
 *
 * <p>用两个独立的 {@link URLClassLoader} 分别加载“改造前”和“改造后”的 classes，
 * 对同一组编解码操作记录轨迹并逐行比较。全部调用走反射，因此不依赖任何项目类。
 *
 * <p>覆盖范围：
 * <ul>
 *   <li>GameOutputStream / GameInputStream 的原语与字符串往返、流块（startBlock/endBlock）</li>
 *   <li>GameRoomSettings 的 writeToStream / readFromStream（含 v1..v4 历史版本分支）与摘要文本</li>
 *   <li>聊天包 140 / 141 的字节序与前缀顺序</li>
 *   <li>包分片 175 / 176 的包头布局与负载往返</li>
 *   <li>NetworkEngine 的纯函数静态面（n / formatChatMessage / sanitizeText）</li>
 *   <li>P2P 信令与 JSON 编解码纯函数（SignalEnvelope / P2PRoomAdvertisement / FeatureMessageFramer /
 *       WebRtcSignalExchange）</li>
 * </ul>
 *
 * <p>用法：
 * <pre>
 *   NetworkCodecDiff &lt;原版java classes&gt; &lt;原版kotlin classes&gt; &lt;重写java classes&gt; &lt;重写kotlin classes&gt;
 *   NetworkCodecDiff --record|--golden &lt;重写java classes&gt; &lt;重写kotlin classes&gt;
 * </pre>
 * 额外运行时依赖（Kotlin stdlib、kotlinx.serialization 等）由环境变量
 * {@code NETWORK_RUNTIME_CLASSPATH} 提供，按系统路径分隔符分隔。
 *
 * <p>注意：本机没有真实原版 classes 时，用改造前的重写树编译产物充当“原版”，
 * 并用 {@code tests/network-codec.golden.txt} 锁定行为。两者都只能证明“本次改造未改变行为”，
 * 不能证明与原版游戏一致。
 */
public final class NetworkCodecDiff {

    private static final String NET = "com.corrodinggames.rts.gameFramework.network";
    private static final String GOLDEN_PATH = "tests/network-codec.golden.txt";
    private static final Class<?>[] NO_ARGS = new Class<?>[0];

    private static ClassLoader originalLoader;
    private static ClassLoader rewrittenLoader;
    private static int scenarioCount;

    public static void main(String[] args) throws Exception {
        if (args.length >= 1 && (args[0].equals("--golden") || args[0].equals("--record"))) {
            if (args.length != 3) {
                System.err.println("用法: NetworkCodecDiff --record|--golden <重写java classes> <重写kotlin classes>");
                System.exit(2);
            }
            boolean record = args[0].equals("--record");
            rewrittenLoader = newLoader(new File(args[1]), new File(args[2]));
            String trace = trace(rewrittenLoader);
            if (record) {
                Files.write(Paths.get(GOLDEN_PATH), trace.getBytes(StandardCharsets.UTF_8));
                System.out.printf("network-codec: 已记录 %d 个场景到 %s%n", scenarioCount, GOLDEN_PATH);
                return;
            }
            List<String> expected = Files.readAllLines(Paths.get(GOLDEN_PATH), StandardCharsets.UTF_8);
            List<String> actual = trace.lines().toList();
            if (expected.equals(actual)) {
                System.out.printf("network-codec: %d 个场景与金标一致%n", scenarioCount);
                return;
            }
            System.out.println("[FAIL] 网络编解码金标轨迹不一致");
            int max = Math.max(expected.size(), actual.size());
            int shown = 0;
            for (int i = 0; i < max && shown < 20; i++) {
                String left = i < expected.size() ? expected.get(i) : "<缺少>";
                String right = i < actual.size() ? actual.get(i) : "<缺少>";
                if (!left.equals(right)) {
                    System.out.println("  - " + left);
                    System.out.println("  + " + right);
                    shown++;
                }
            }
            System.exit(1);
        }
        if (args.length != 4) {
            System.err.println("用法: NetworkCodecDiff <原版java classes> <原版kotlin classes> "
                    + "<重写java classes> <重写kotlin classes>");
            System.err.println("      NetworkCodecDiff --record|--golden <重写java classes> <重写kotlin classes>");
            System.exit(2);
        }
        originalLoader = newLoader(new File(args[0]), new File(args[1]));
        rewrittenLoader = newLoader(new File(args[2]), new File(args[3]));

        int failures = 0;
        for (Map.Entry<String, Scenario> entry : scenarios().entrySet()) {
            failures += compare(entry.getKey(), entry.getValue());
        }
        System.out.printf("network-codec: %d 个场景，%d 个失败%n", scenarioCount, failures);
        if (failures != 0) {
            System.exit(1);
        }
    }

    private static ClassLoader newLoader(File javaClasses, File kotlinClasses) throws Exception {
        List<URL> urls = new ArrayList<>();
        urls.add(javaClasses.toURI().toURL());
        urls.add(kotlinClasses.toURI().toURL());
        String extra = System.getenv().getOrDefault("NETWORK_RUNTIME_CLASSPATH", "");
        for (String entry : extra.split(java.io.File.pathSeparator)) {
            if (!entry.isBlank()) {
                urls.add(new File(entry.trim()).toURI().toURL());
            }
        }
        return new URLClassLoader(urls.toArray(new URL[0]), ClassLoader.getPlatformClassLoader());
    }

    private static Map<String, Scenario> scenarios() {
        Map<String, Scenario> map = new LinkedHashMap<>();
        map.put("codec-primitives", NetworkCodecDiff::codecPrimitives);
        map.put("codec-blocks", NetworkCodecDiff::codecBlocks);
        map.put("room-settings", NetworkCodecDiff::roomSettings);
        map.put("chat-packets", NetworkCodecDiff::chatPackets);
        map.put("split-packets", NetworkCodecDiff::splitPackets);
        map.put("network-statics", NetworkCodecDiff::networkStatics);
        map.put("p2p-signal-envelope", NetworkCodecDiff::p2pSignalEnvelope);
        map.put("p2p-room-advertisement", NetworkCodecDiff::p2pRoomAdvertisement);
        map.put("p2p-framer", NetworkCodecDiff::p2pFramer);
        map.put("p2p-signal-exchange", NetworkCodecDiff::p2pSignalExchange);
        return map;
    }

    private interface Scenario {
        List<String> run(ClassLoader loader) throws Exception;
    }

    private interface Action {
        Object run() throws Exception;
    }

    private static String trace(ClassLoader loader) throws Exception {
        StringBuilder trace = new StringBuilder();
        for (Map.Entry<String, Scenario> entry : scenarios().entrySet()) {
            scenarioCount++;
            List<String> lines = entry.getValue().run(loader);
            for (int i = 0; i < lines.size(); i++) {
                trace.append(entry.getKey()).append('\t').append(i).append('\t').append(lines.get(i)).append('\n');
            }
        }
        return trace.toString();
    }

    private static int compare(String name, Scenario scenario) throws Exception {
        scenarioCount++;
        List<String> expected = scenario.run(originalLoader);
        List<String> actual = scenario.run(rewrittenLoader);
        if (expected.equals(actual)) {
            System.out.println("[PASS] " + name);
            return 0;
        }
        System.out.println("[FAIL] " + name);
        int lines = Math.max(expected.size(), actual.size());
        for (int i = 0; i < lines; i++) {
            String left = i < expected.size() ? expected.get(i) : "<缺少>";
            String right = i < actual.size() ? actual.get(i) : "<缺少>";
            if (!left.equals(right)) {
                System.out.println("  - " + left);
                System.out.println("  + " + right);
            }
        }
        return 1;
    }

    // ------------------------------------------------------------------
    // 场景：流编解码
    // ------------------------------------------------------------------

    private static List<String> codecPrimitives(ClassLoader loader) throws Exception {
        List<String> out = new ArrayList<>();
        Class<?> outputType = type(loader, NET + ".GameOutputStream");
        Class<?> inputType = type(loader, NET + ".GameInputStream");
        Object stream = construct(outputType, NO_ARGS);
        call(stream, "writeByte", new Class<?>[]{int.class}, 0x7f);
        call(stream, "writeBoolean", new Class<?>[]{boolean.class}, true);
        call(stream, "writeBoolean", new Class<?>[]{boolean.class}, false);
        call(stream, "writeInt", new Class<?>[]{int.class}, -123456789);
        call(stream, "writeFloat", new Class<?>[]{float.class}, 1.5f);
        call(stream, "writeDouble", new Class<?>[]{double.class}, -2.25d);
        call(stream, "writeLong", new Class<?>[]{long.class}, Long.MIN_VALUE);
        call(stream, "writeShort", new Class<?>[]{short.class}, (short) -12345);
        call(stream, "writeMagicShort", NO_ARGS);
        call(stream, "writeStringUTF", new Class<?>[]{String.class}, "h\u00e9llo \u2713");
        call(stream, "writeStringNullable", new Class<?>[]{String.class}, (Object) null);
        call(stream, "writeStringNullable", new Class<?>[]{String.class}, "abc");
        call(stream, "writeIntNullable", new Class<?>[]{Integer.class}, (Object) null);
        call(stream, "writeIntNullable", new Class<?>[]{Integer.class}, 7);
        call(stream, "writeBytesWithLength", new Class<?>[]{byte[].class},
                (Object) new byte[]{0, 1, 2, 127, -1});
        call(stream, "writeBytesRaw", new Class<?>[]{byte[].class}, (Object) new byte[]{9, 8});
        call(stream, "writeUnitId", new Class<?>[]{long.class}, 42L);
        byte[] bytes = (byte[]) call(stream, "toByteArray", NO_ARGS);
        out.add("hex=" + hex(bytes));

        Object input = construct(inputType, new Class<?>[]{byte[].class}, (Object) bytes);
        out.add("byte=" + call(input, "readByte", NO_ARGS));
        out.add("boolTrue=" + call(input, "readBoolean", NO_ARGS));
        out.add("boolFalse=" + call(input, "readBoolean", NO_ARGS));
        out.add("int=" + call(input, "readInt", NO_ARGS));
        out.add("float=" + call(input, "readFloat", NO_ARGS));
        out.add("double=" + call(input, "readDouble", NO_ARGS));
        out.add("long=" + call(input, "readLong", NO_ARGS));
        out.add("short=" + call(input, "readShortValue", NO_ARGS));
        out.add("magic=" + call(input, "readShortValue", NO_ARGS));
        out.add("utf=" + call(input, "readUTF", NO_ARGS));
        out.add("nullableNull=" + call(input, "readNullableString", NO_ARGS));
        out.add("nullableText=" + call(input, "readNullableString", NO_ARGS));
        out.add("nullableIntNull=" + call(input, "readNullableInt", NO_ARGS));
        out.add("nullableInt=" + call(input, "readNullableInt", NO_ARGS));
        out.add("bytes=" + hex((byte[]) call(input, "readBytesWithLength", NO_ARGS)));
        out.add("raw=" + call(input, "readByte", NO_ARGS) + "," + call(input, "readByte", NO_ARGS));
        out.add("unitId=" + call(input, "readUnitId", NO_ARGS));
        out.add("packetType=" + getInt(call(stream, "buildPacketData", new Class<?>[]{int.class}, 99), "packetType"));
        return out;
    }

    private static List<String> codecBlocks(ClassLoader loader) throws Exception {
        List<String> out = new ArrayList<>();
        Class<?> outputType = type(loader, NET + ".GameOutputStream");
        Class<?> inputType = type(loader, NET + ".GameInputStream");
        Object stream = construct(outputType, NO_ARGS);
        call(stream, "startBlock", new Class<?>[]{String.class}, "outer");
        call(stream, "writeInt", new Class<?>[]{int.class}, 1);
        call(stream, "startBlock", new Class<?>[]{String.class}, "inner");
        call(stream, "writeStringUTF", new Class<?>[]{String.class}, "x");
        call(stream, "endBlock", new Class<?>[]{String.class}, "inner");
        call(stream, "writeBoolean", new Class<?>[]{boolean.class}, true);
        call(stream, "endBlock", new Class<?>[]{String.class}, "outer");
        byte[] bytes = (byte[]) call(stream, "toByteArray", NO_ARGS);
        out.add("hex=" + hex(bytes));

        Object input = construct(inputType, new Class<?>[]{byte[].class}, (Object) bytes);
        out.add("block1=" + call(input, "startBlockAndGetName", NO_ARGS));
        out.add("outerInt=" + call(input, "readInt", NO_ARGS));
        out.add("block2=" + call(input, "startBlockAndGetName", NO_ARGS));
        out.add("innerText=" + call(input, "readUTF", NO_ARGS));
        out.add("endInner=" + callEndBlock(input, "inner"));
        out.add("outerBool=" + call(input, "readBoolean", NO_ARGS));
        out.add("endOuter=" + callEndBlock(input, "outer"));
        return out;
    }

    private static Object callEndBlock(Object input, String name) throws Exception {
        // 读取端结束块的方法目前仍是混淆名 d，若将来改名 endBlock 则自动切换。
        try {
            return call(input, "endBlock", new Class<?>[]{String.class}, name);
        } catch (NoSuchMethodException e) {
            return call(input, "d", new Class<?>[]{String.class}, name);
        }
    }

    private static List<String> roomSettings(ClassLoader loader) throws Exception {
        List<String> out = new ArrayList<>();
        Class<?> settingsType = type(loader, NET + ".GameRoomSettings");
        Class<?> outputType = type(loader, NET + ".GameOutputStream");
        Class<?> inputType = type(loader, NET + ".GameInputStream");

        Object defaults = construct(settingsType, NO_ARGS);
        Object stream = construct(outputType, NO_ARGS);
        call(defaults, "writeToStream", new Class<?>[]{outputType}, stream);
        byte[] bytes = (byte[]) call(stream, "toByteArray", NO_ARGS);
        out.add("defaults.hex=" + hex(bytes));
        out.add("defaults.summary=" + call(defaults, "getSettingsSummary", NO_ARGS));

        Object decoded = construct(settingsType, NO_ARGS);
        call(decoded, "readFromStream", new Class<?>[]{inputType},
                construct(inputType, new Class<?>[]{byte[].class}, (Object) bytes));
        out.add("defaults.roundtrip=" + call(decoded, "getSettingsSummary", NO_ARGS));
        out.add("defaults.fields=" + fieldDump(decoded));

        Object custom = construct(settingsType, NO_ARGS);
        setField(custom, "fogMode", 1);
        setField(custom, "startingCredits", 5);
        setField(custom, "revealedMap", false);
        setField(custom, "aiDifficulty", 3);
        setField(custom, "startingUnits", 4);
        setField(custom, "incomeMultiplier", 2.5f);
        setField(custom, "noNukes", true);
        setField(custom, "j", true);
        setField(custom, "sharedControl", true);
        setField(custom, "teamLock", true);
        setField(custom, "fixedAllyTeams", true);
        setField(custom, "allowSpectators", false);
        setField(custom, "roomLock", true);
        setField(custom, "randomSeed", 123456789);
        Object customStream = construct(outputType, NO_ARGS);
        call(custom, "writeToStream", new Class<?>[]{outputType}, customStream);
        byte[] customBytes = (byte[]) call(customStream, "toByteArray", NO_ARGS);
        out.add("custom.hex=" + hex(customBytes));
        Object customDecoded = construct(settingsType, NO_ARGS);
        call(customDecoded, "readFromStream", new Class<?>[]{inputType},
                construct(inputType, new Class<?>[]{byte[].class}, (Object) customBytes));
        out.add("custom.roundtrip=" + call(customDecoded, "getSettingsSummary", NO_ARGS));
        out.add("custom.fields=" + fieldDump(customDecoded));
        out.add("custom.clone=" + call(customDecoded, "getSettingsSummary", NO_ARGS));

        // 历史版本分支：版本号之后的可选字段按 b>=1..4 逐级出现。
        for (int version = 1; version <= 4; version++) {
            byte[] legacy = legacySettingsBytes(loader, outputType, version);
            Object target = construct(settingsType, NO_ARGS);
            call(target, "readFromStream", new Class<?>[]{inputType},
                    construct(inputType, new Class<?>[]{byte[].class}, (Object) legacy));
            out.add("legacy" + version + ".summary=" + call(target, "getSettingsSummary", NO_ARGS));
            out.add("legacy" + version + ".fields=" + fieldDump(target));
        }
        return out;
    }

    private static byte[] legacySettingsBytes(ClassLoader loader, Class<?> outputType, int version)
            throws Exception {
        Object stream = construct(outputType, NO_ARGS);
        call(stream, "writeByte", new Class<?>[]{int.class}, version);
        call(stream, "writeInt", new Class<?>[]{int.class}, 2);
        call(stream, "writeInt", new Class<?>[]{int.class}, 3);
        call(stream, "writeBoolean", new Class<?>[]{boolean.class}, false);
        call(stream, "writeInt", new Class<?>[]{int.class}, 1);
        call(stream, "writeInt", new Class<?>[]{int.class}, 2);
        call(stream, "writeFloat", new Class<?>[]{float.class}, 1.25f);
        call(stream, "writeBoolean", new Class<?>[]{boolean.class}, true);
        call(stream, "writeBoolean", new Class<?>[]{boolean.class}, false);
        call(stream, "writeBoolean", new Class<?>[]{boolean.class}, true);
        if (version >= 1) {
            call(stream, "writeBoolean", new Class<?>[]{boolean.class}, true);
        }
        if (version >= 2) {
            call(stream, "writeBoolean", new Class<?>[]{boolean.class}, false);
        }
        if (version >= 3) {
            call(stream, "writeBoolean", new Class<?>[]{boolean.class}, false);
            call(stream, "writeBoolean", new Class<?>[]{boolean.class}, true);
        }
        if (version >= 4) {
            call(stream, "writeInt", new Class<?>[]{int.class}, 987654321);
        }
        return (byte[]) call(stream, "toByteArray", NO_ARGS);
    }

    private static List<String> chatPackets(ClassLoader loader) throws Exception {
        List<String> out = new ArrayList<>();
        Class<?> outputType = type(loader, NET + ".GameOutputStream");
        Class<?> inputType = type(loader, NET + ".GameInputStream");

        Object stream = construct(outputType, NO_ARGS);
        call(stream, "writeStringUTF", new Class<?>[]{String.class}, "hello \u2713");
        call(stream, "writeByte", new Class<?>[]{int.class}, 0);
        Object packet140 = call(stream, "buildPacketData", new Class<?>[]{int.class}, 140);
        byte[] bytes140 = (byte[]) getField(packet140, "bytes");
        out.add("p140.type=" + getInt(packet140, "packetType"));
        out.add("p140.delay=" + getInt(packet140, "delayMillis"));
        out.add("p140.hex=" + hex(bytes140));
        Object input140 = construct(inputType, new Class<?>[]{byte[].class}, (Object) bytes140);
        out.add("p140.text=" + call(input140, "readUTF", NO_ARGS));
        out.add("p140.flag=" + call(input140, "readByte", NO_ARGS));

        // 141：writeStringUTF(message) + writeByte(3) + writeStringNullable(sender)
        //      + writeConnectionIdInt(null) + writeInt(teamId)
        String[] senders = {null, "", "Bob"};
        int[] teams = {-1, 2};
        for (String sender : senders) {
            for (int team : teams) {
                Object stream141 = construct(outputType, NO_ARGS);
                call(stream141, "writeStringUTF", new Class<?>[]{String.class}, "msg " + team);
                call(stream141, "writeByte", new Class<?>[]{int.class}, 3);
                call(stream141, "writeStringNullable", new Class<?>[]{String.class}, sender);
                call(stream141, "writeConnectionIdInt", new Class<?>[]{type(loader, NET + ".NetworkConnection")},
                        (Object) null);
                call(stream141, "writeInt", new Class<?>[]{int.class}, team);
                Object packet141 = call(stream141, "buildPacketData", new Class<?>[]{int.class}, 141);
                byte[] bytes141 = (byte[]) getField(packet141, "bytes");
                Object input141 = construct(inputType, new Class<?>[]{byte[].class}, (Object) bytes141);
                out.add("p141[" + render(sender) + "," + team + "]=" + hex(bytes141)
                        + " text=" + call(input141, "readUTF", NO_ARGS)
                        + " prefix=" + call(input141, "readByte", NO_ARGS)
                        + " sender=" + render(call(input141, "readNullableString", NO_ARGS))
                        + " connection=" + call(input141, "readInt", NO_ARGS)
                        + " team=" + call(input141, "readInt", NO_ARGS));
            }
        }
        return out;
    }

    private static List<String> splitPackets(ClassLoader loader) throws Exception {
        List<String> out = new ArrayList<>();
        Class<?> outputType = type(loader, NET + ".GameOutputStream");
        Class<?> inputType = type(loader, NET + ".GameInputStream");
        Class<?> packetType = type(loader, NET + ".PacketData");
        Class<?> splitType = type(loader, NET + ".SplitPacketData");

        Object original = construct(packetType, new Class<?>[]{int.class}, 140);
        setField(original, "bytes", new byte[]{1, 2, 3, 4, 5});
        Object split = construct(splitType, new Class<?>[]{int.class, packetType}, 7, original);
        out.add("split.type=" + getInt(split, "packetType"));
        out.add("split.channel=" + getInt(split, "steamChannelId"));
        out.add("split.originalType=" + getInt(getField(split, "originalPacket"), "packetType"));

        // SendWorker 的首包格式：steamChannelId + originalPacket.packetType + bytesWithLength
        Object first = construct(outputType, NO_ARGS);
        call(first, "writeInt", new Class<?>[]{int.class}, getInt(split, "steamChannelId"));
        call(first, "writeInt", new Class<?>[]{int.class}, getInt(original, "packetType"));
        call(first, "writeBytesWithLength", new Class<?>[]{byte[].class}, getField(original, "bytes"));
        Object firstPacket = call(first, "buildPacketData", new Class<?>[]{int.class}, 175);
        byte[] firstBytes = (byte[]) getField(firstPacket, "bytes");
        out.add("p175.type=" + getInt(firstPacket, "packetType"));
        out.add("p175.hex=" + hex(firstBytes));
        Object firstInput = construct(inputType, new Class<?>[]{byte[].class}, (Object) firstBytes);
        int channel = ((Number) call(firstInput, "readInt", NO_ARGS)).intValue();
        int innerType = ((Number) call(firstInput, "readInt", NO_ARGS)).intValue();
        byte[] payload = (byte[]) call(firstInput, "readBytesWithLength", NO_ARGS);
        out.add("p175.roundtrip=" + channel + "," + innerType + ","
                + Arrays.equals(payload, (byte[]) getField(original, "bytes")));

        // 续包格式：只带 steamChannelId
        Object continuation = construct(outputType, NO_ARGS);
        call(continuation, "writeInt", new Class<?>[]{int.class}, getInt(split, "steamChannelId"));
        Object continuationPacket = call(continuation, "buildPacketData", new Class<?>[]{int.class}, 176);
        byte[] continuationBytes = (byte[]) getField(continuationPacket, "bytes");
        out.add("p176.type=" + getInt(continuationPacket, "packetType"));
        out.add("p176.hex=" + hex(continuationBytes));
        Object continuationInput = construct(inputType, new Class<?>[]{byte[].class},
                (Object) continuationBytes);
        out.add("p176.roundtrip=" + call(continuationInput, "readInt", NO_ARGS));
        return out;
    }

    private static List<String> networkStatics(ClassLoader loader) throws Exception {
        List<String> out = new ArrayList<>();
        Class<?> engineType = type(loader, NET + ".NetworkEngine");
        String[] commands = {null, "", "hello", "-t hi", ".Share x", "_qc z", "  --bad  "};
        for (String command : commands) {
            probe(out, "n(" + render(command) + ")", () ->
                    callStatic(engineType, "n", new Class<?>[]{String.class}, command));
        }
        probe(out, "format(null,x)", () ->
                callStatic(engineType, "formatChatMessage", new Class<?>[]{String.class, String.class},
                        null, "x"));
        probe(out, "format(Bob,hi)", () ->
                callStatic(engineType, "formatChatMessage", new Class<?>[]{String.class, String.class},
                        "Bob", "hi"));
        String[] texts = {null, "plain", "a\nb\u0000c", "x".repeat(300),
                "ctrl\u0007char", "multi\nline\ntext"};
        for (String text : texts) {
            probe(out, "sanitize(" + (text == null ? "null" : text.length()) + ")", () ->
                    callStatic(engineType, "sanitizeText", new Class<?>[]{String.class}, text));
        }
        return out;
    }

    // ------------------------------------------------------------------
    // 场景：P2P codec / 信令纯函数（N0.4）
    // ------------------------------------------------------------------

    private static List<String> p2pSignalEnvelope(ClassLoader loader) throws Exception {
        List<String> out = new ArrayList<>();
        Object json = p2pJson(loader);
        Class<?> envelopeType = type(loader, "io.github.rwx.p2p.SignalEnvelope");
        Object serializer = serializerOf(loader, "io.github.rwx.p2p.SignalEnvelope");

        String base = "{\"protocolVersion\":1,\"purpose\":\"game\",\"roomId\":\"room-1\","
                + "\"fromClientId\":\"peer-a\",\"toClientId\":\"peer-b\",\"type\":\"offer\","
                + "\"sessionId\":\"sess-1\",\"sdpType\":\"offer\",\"sdp\":\"v=0\","
                + "\"messageId\":\"m-1\",\"candidateSdpMLineIndex\":0,\"seq\":1,\"createdAtMs\":10}";
        String[] payloads = {
                base,
                base.replace("\"sdpType\":\"offer\"", "\"sdpType\":\"answer\""),
                base.replace("\"sdp\":\"v=0\"", "\"sdp\":null"),
                base.replace("\"type\":\"offer\"", "\"type\":\"ice\"")
                        .replace("\"sdp\":\"v=0\"", "\"candidateSdp\":\"candidate:1\",\"candidateSdpMLineIndex\":0"),
                base.replace("\"type\":\"offer\"", "\"type\":\"ice\"")
                        .replace("\"sdp\":\"v=0\"", "\"candidateSdp\":\"candidate:1\",\"candidateSdpMLineIndex\":70000"),
                base.replace("\"type\":\"offer\"", "\"type\":\"bye\""),
                base.replace("\"purpose\":\"game\"", "\"purpose\":\"transfer-v1\""),
                base.replace("\"purpose\":\"game\"", "\"purpose\":null"),
                base.replace("\"roomId\":\"room-1\"", "\"roomId\":\"" + "r".repeat(129) + "\""),
                base.replace("\"messageId\":\"m-1\"", "\"messageId\":\"\""),
                base.replace("\"protocolVersion\":1", "\"protocolVersion\":2"),
        };
        for (int i = 0; i < payloads.length; i++) {
            Object envelope = decode(json, serializer, payloads[i]);
            out.add("case" + i + ".valid=" + call(envelope, "isValid", NO_ARGS));
        }

        Object valid = decode(json, serializer, base);
        out.add("canonical=" + encode(json, serializer, valid));
        probe(out, "proxy.game", () -> call(valid, "toProxySignal", NO_ARGS));

        String transfer = "{\"protocolVersion\":1,\"purpose\":\"transfer-v1\",\"roomId\":\"room-1\","
                + "\"fromClientId\":\"peer-a\",\"toClientId\":\"peer-b\",\"type\":\"offer\","
                + "\"sessionId\":\"sess-1\",\"signedPayload\":\"x\",\"signerKey\":\"k\","
                + "\"signature\":\"s\",\"messageId\":\"m-2\"}";
        Object transferEnvelope = decode(json, serializer, transfer);
        out.add("transfer.valid=" + call(transferEnvelope, "isValid", NO_ARGS));
        probe(out, "proxy.transfer", () -> call(transferEnvelope, "toProxySignal", NO_ARGS));
        return out;
    }

    private static List<String> p2pRoomAdvertisement(ClassLoader loader) throws Exception {
        List<String> out = new ArrayList<>();
        Object json = p2pJson(loader);
        Object serializer = serializerOf(loader, "io.github.rwx.p2p.P2PRoomAdvertisement");
        String[] payloads = {
                "{\"schema\":2}",
                "{\"schema\":2,\"roomId\":\"room-1\",\"hostClientId\":\"host-1\",\"webrtcSignaling\":\"service\","
                        + "\"mapPath\":\"maps/Crossing Large.tmx\",\"gameVersionString\":\"1.1.4\","
                        + "\"requiresPassword\":true,\"hasMods\":true,\"modsRequired\":\"a,b\","
                        + "\"requiredRwxFeatures\":[\"f1\"],\"webrtcIceServers\":[\"stun:x:1\"],"
                        + "\"currentPlayers\":2,\"maxPlayers\":8,\"expiresAtMs\":1000,\"seq\":5}",
                "{\"schema\":2,\"roomId\":\"room-1\",\"hostClientId\":\"host-1\",\"webrtcSignaling\":\"service\","
                        + "\"mapPath\":\"C:\\\\games\\\\m.tmx\",\"expiresAtMs\":0}",
        };
        for (int i = 0; i < payloads.length; i++) {
            Object ad = decode(json, serializer, payloads[i]);
            out.add("case" + i + ".valid=" + call(ad, "isValid", NO_ARGS));
            out.add("case" + i + ".map=" + call(ad, "getMapDisplayName", NO_ARGS));
            out.add("case" + i + ".expired50=" + call(ad, "isExpired", new Class<?>[]{long.class}, 50L));
            out.add("case" + i + ".expired1000=" + call(ad, "isExpired", new Class<?>[]{long.class}, 1000L));
            out.add("case" + i + ".expired1001=" + call(ad, "isExpired", new Class<?>[]{long.class}, 1001L));
            out.add("case" + i + ".canonical=" + encode(json, serializer, ad));
        }
        return out;
    }

    private static List<String> p2pFramer(ClassLoader loader) throws Exception {
        List<String> out = new ArrayList<>();
        Class<?> framerType = type(loader, "io.github.rwx.p2p.FeatureMessageFramer");
        Object framer = construct(framerType, NO_ARGS);
        String[] chunks = {"hello\nwor", "ld\n\n  spaced  \npartial", "tail", "\n", "tail-no-newline"};
        for (String chunk : chunks) {
            List<String> frames = new ArrayList<>();
            Object callback = function1(loader, value -> frames.add(String.valueOf(value)));
            Object accepted = call(framer, "accept",
                    new Class<?>[]{ByteBuffer.class, type(loader, "kotlin.jvm.functions.Function1")},
                    ByteBuffer.wrap(chunk.getBytes(StandardCharsets.UTF_8)), callback);
            out.add("chunk[" + chunk.replace("\n", "\\n") + "]=" + accepted + " frames=" + frames);
        }
        out.add("maxFrameBytes=" + framerType.getField("MAX_FRAME_BYTES").get(null));
        return out;
    }

    private static List<String> p2pSignalExchange(ClassLoader loader) throws Exception {
        List<String> out = new ArrayList<>();
        Object json = p2pJson(loader);
        Object serializer = serializerOf(loader, "io.github.rwx.p2p.SignalEnvelope");
        Class<?> exchangeType = type(loader, "io.github.rwx.p2p.WebRtcSignalExchange");
        Class<?> signalType = type(loader, "io.github.rwx.p2p.WebRtcTunnelProxy$Signal");
        Object exchange = construct(exchangeType, new Class<?>[]{String.class, String.class},
                "room-1", "peer-local");

        Object signal = construct(signalType, new Class<?>[]{
                String.class, int.class, String.class, String.class, String.class, String.class,
                String.class, String.class, String.class, String.class, int.class, String.class, String.class
        }, "rwx-p2p-webrtc", 1, "room-1", "sess-1", "peer-local", "peer-remote",
                "offer", "offer", "v=0", null, 0, null, "game");
        probe(out, "prepare.local", () -> {
            Object envelope = call(exchange, "prepareOutgoing",
                    new Class<?>[]{signalType, long.class}, signal, 1000L);
            if (envelope == null) {
                return "null";
            }
            return call(envelope, "getProtocolVersion", NO_ARGS) + ","
                    + call(envelope, "getRoomId", NO_ARGS) + ","
                    + call(envelope, "getType", NO_ARGS) + ","
                    + call(envelope, "getCreatedAtMs", NO_ARGS) + ",messageId="
                    + (((String) call(envelope, "getMessageId", NO_ARGS)).isBlank() ? "blank" : "set")
                    + ",valid=" + call(envelope, "isValid", NO_ARGS);
        });
        Object foreignSignal = construct(signalType, new Class<?>[]{
                String.class, int.class, String.class, String.class, String.class, String.class,
                String.class, String.class, String.class, String.class, int.class, String.class, String.class
        }, "rwx-p2p-webrtc", 1, "room-2", "sess-1", "peer-local", "peer-remote",
                "offer", "offer", "v=0", null, 0, null, "game");
        out.add("prepare.foreign=" + call(exchange, "prepareOutgoing",
                new Class<?>[]{signalType, long.class}, foreignSignal, 1000L));
        out.add("cursor.initial=" + call(exchange, "pollCursor",
                new Class<?>[]{String.class, long.class}, "svc", 0L));

        List<Object> envelopes = new ArrayList<>();
        envelopes.add(envelope(loader, json, serializer, 1, "m-1", "peer-local", "offer", true));
        envelopes.add(envelope(loader, json, serializer, 2, "m-2", "peer-local", "answer", true));
        envelopes.add(envelope(loader, json, serializer, 2, "m-3", "peer-local", "offer", true));
        envelopes.add(envelope(loader, json, serializer, 3, "m-1", "peer-local", "offer", true));
        envelopes.add(envelope(loader, json, serializer, 4, "m-4", "peer-other", "offer", true));
        envelopes.add(envelope(loader, json, serializer, 5, "m-5", "peer-local", "offer", false));

        List<String> handled = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        Object handle = function1(loader, value -> {
            try {
                handled.add(call(value, "getSeq", NO_ARGS) + ":" + call(value, "getMessageId", NO_ARGS));
            } catch (Exception error) {
                handled.add("error:" + error);
            }
        });
        Object onError = function1(loader, value -> errors.add(String.valueOf(value)));
        Object result = call(exchange, "receive", new Class<?>[]{
                String.class, List.class, long.class,
                type(loader, "kotlin.jvm.functions.Function1"),
                type(loader, "kotlin.jvm.functions.Function1")
        }, "svc", envelopes, 2000L, handle, onError);
        out.add("receive.result=" + result);
        out.add("receive.handled=" + handled);
        out.add("receive.errors=" + errors);
        out.add("cursor.after=" + call(exchange, "pollCursor",
                new Class<?>[]{String.class, long.class}, "svc", 2000L));

        call(exchange, "recordFailure", new Class<?>[]{String.class, long.class}, "svc", 3000L);
        out.add("cursor.backoff=" + call(exchange, "pollCursor",
                new Class<?>[]{String.class, long.class}, "svc", 3500L));
        out.add("cursor.backoffDone=" + call(exchange, "pollCursor",
                new Class<?>[]{String.class, long.class}, "svc", 5000L));
        for (int failures = 0; failures <= 4; failures++) {
            out.add("backoff" + failures + "=" + call(exchange, "backoffDelayMs",
                    new Class<?>[]{int.class}, failures));
        }
        call(exchange, "close", NO_ARGS);
        out.add("active.afterClose=" + call(exchange, "isActive", NO_ARGS));
        out.add("prepare.afterClose=" + call(exchange, "prepareOutgoing",
                new Class<?>[]{signalType, long.class}, signal, 6000L));
        return out;
    }

    private static Object envelope(ClassLoader loader, Object json, Object serializer, long seq,
                                   String messageId, String toClientId, String type, boolean valid)
            throws Exception {
        String sdp = valid ? "\"v=0\"" : "null";
        String payload = "{\"protocolVersion\":1,\"purpose\":\"game\",\"roomId\":\"room-1\","
                + "\"fromClientId\":\"peer-remote\",\"toClientId\":\"" + toClientId + "\","
                + "\"type\":\"" + type + "\",\"sessionId\":\"sess-1\",\"sdpType\":\"" + type + "\","
                + "\"sdp\":" + sdp + ",\"messageId\":\"" + messageId + "\",\"seq\":" + seq
                + ",\"createdAtMs\":10}";
        return decode(json, serializer, payload);
    }

    // ------------------------------------------------------------------
    // P2P 反射辅助
    // ------------------------------------------------------------------

    private static Object p2pJson(ClassLoader loader) throws Exception {
        return callStatic(type(loader, "io.github.rwx.p2p.P2PJsonKt"), "getP2PJson", NO_ARGS);
    }

    private static Object serializerOf(ClassLoader loader, String className) throws Exception {
        Object companion = type(loader, className).getField("Companion").get(null);
        return call(companion, "serializer", NO_ARGS);
    }

    private static Object decode(Object json, Object serializer, String text) throws Exception {
        Class<?> strategy = type(json.getClass().getClassLoader(),
                "kotlinx.serialization.DeserializationStrategy");
        Method method = type(json.getClass().getClassLoader(), "kotlinx.serialization.json.Json")
                .getMethod("decodeFromString", strategy, String.class);
        return method.invoke(json, serializer, text);
    }

    private static Object encode(Object json, Object serializer, Object value) throws Exception {
        Class<?> strategy = type(json.getClass().getClassLoader(),
                "kotlinx.serialization.SerializationStrategy");
        Method method = type(json.getClass().getClassLoader(), "kotlinx.serialization.json.Json")
                .getMethod("encodeToString", strategy, Object.class);
        return method.invoke(json, serializer, value);
    }

    /** 生成一个 Kotlin Function1 代理，把回调值交给 Java 侧消费者。 */
    private static Object function1(ClassLoader loader, java.util.function.Consumer<Object> consumer)
            throws Exception {
        Class<?> functionType = type(loader, "kotlin.jvm.functions.Function1");
        Object unit = type(loader, "kotlin.Unit").getField("INSTANCE").get(null);
        return Proxy.newProxyInstance(loader, new Class<?>[]{functionType}, (proxy, method, args) -> {
            switch (method.getName()) {
                case "invoke":
                    consumer.accept(args == null ? null : args[0]);
                    return unit;
                case "toString":
                    return "Function1";
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "equals":
                    return proxy == args[0];
                default:
                    return null;
            }
        });
    }

    // ------------------------------------------------------------------
    // 反射工具
    // ------------------------------------------------------------------

    private static Class<?> type(ClassLoader loader, String name) throws ClassNotFoundException {
        return Class.forName(name, true, loader);
    }

    private static Object construct(Class<?> type, Class<?>[] signature, Object... args) throws Exception {
        Constructor<?> constructor = type.getDeclaredConstructor(signature);
        constructor.setAccessible(true);
        return constructor.newInstance(args);
    }

    private static Object call(Object target, String name, Class<?>[] signature, Object... args)
            throws Exception {
        Method method = findMethod(target.getClass(), name, signature);
        return method.invoke(target, args);
    }

    private static Object callStatic(Class<?> type, String name, Class<?>[] signature, Object... args)
            throws Exception {
        Method method = findMethod(type, name, signature);
        return method.invoke(null, args);
    }

    private static Method findMethod(Class<?> type, String name, Class<?>[] signature)
            throws NoSuchMethodException {
        Class<?> current = type;
        while (current != null) {
            try {
                Method method = current.getDeclaredMethod(name, signature);
                method.setAccessible(true);
                return method;
            } catch (NoSuchMethodException ignored) {
                current = current.getSuperclass();
            }
        }
        for (Class<?> itf : type.getInterfaces()) {
            try {
                return findMethod(itf, name, signature);
            } catch (NoSuchMethodException ignored) {
                // 继续找下一个接口。
            }
        }
        throw new NoSuchMethodException(type.getName() + "#" + name);
    }

    private static Object getField(Object target, String name) throws Exception {
        Class<?> current = target.getClass();
        while (current != null) {
            try {
                java.lang.reflect.Field field = current.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(target);
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    private static int getInt(Object target, String name) throws Exception {
        return ((Number) getField(target, name)).intValue();
    }

    private static void setField(Object target, String name, Object value) throws Exception {
        Class<?> current = target.getClass();
        while (current != null) {
            try {
                java.lang.reflect.Field field = current.getDeclaredField(name);
                field.setAccessible(true);
                field.set(target, value);
                return;
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    private static void probe(List<String> out, String label, Action action) {
        try {
            out.add(label + "=" + render(action.run()));
        } catch (InvocationTargetException error) {
            out.add(label + "=EX " + describe(error.getCause()));
        } catch (Throwable error) {
            out.add(label + "=EX " + describe(error));
        }
    }

    private static String describe(Throwable error) {
        if (error == null) {
            return "<null>";
        }
        return error.getClass().getSimpleName() + ": " + render(error.getMessage());
    }

    private static String render(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof byte[]) {
            return hex((byte[]) value);
        }
        if (value instanceof Float || value instanceof Double) {
            return value.toString();
        }
        if (value instanceof List) {
            List<?> list = (List<?>) value;
            StringBuilder builder = new StringBuilder("[");
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) {
                    builder.append(',');
                }
                builder.append(render(list.get(i)));
            }
            return builder.append(']').toString();
        }
        if (value.getClass().isArray()) {
            return value.getClass().getSimpleName();
        }
        return value.toString().replace("\r", "\\r").replace("\n", "\\n").replace("\t", "\\t");
    }

    private static String fieldDump(Object target) {
        java.lang.reflect.Field[] fields = target.getClass().getFields();
        Arrays.sort(fields, (left, right) -> left.getName().compareTo(right.getName()));
        StringBuilder builder = new StringBuilder();
        for (java.lang.reflect.Field field : fields) {
            if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) {
                continue;
            }
            try {
                if (builder.length() > 0) {
                    builder.append(';');
                }
                builder.append(field.getName()).append('=').append(render(field.get(target)));
            } catch (IllegalAccessException ignored) {
                // 公共字段理论上都可读。
            }
        }
        return builder.toString();
    }

    private static String hex(byte[] bytes) {
        StringBuilder builder = new StringBuilder(bytes.length * 2);
        for (byte value : bytes) {
            builder.append(String.format("%02x", value));
        }
        return builder.toString();
    }
}
