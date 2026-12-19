import java.io.File;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 原版 / 重写版差分冒烟测试。
 *
 * <p>用两个独立的 {@link URLClassLoader} 分别加载原始 classes 和重写后的 classes，
 * 对同一组纯逻辑操作记录结果轨迹并逐行比较。这样即使方法被重命名，只要行为一致，
 * 轨迹就一致；返回值、异常类型和异常消息都会被比较。
 *
 * <p>只使用反射，不直接依赖任何项目类，因此可以在编译期与项目完全隔离。
 *
 * <p>用法：{@code java DifferentialSmoke <原版classes目录> <重写版classes目录>}
 */
public final class DifferentialSmoke {

    private static ClassLoader originalLoader;
    private static ClassLoader rewrittenLoader;
    private static int scenarioCount;

    /** 金标轨迹文件：CI 在没有原版 classes 时用它检查行为是否变化。 */
    private static final String GOLDEN_PATH = "tests/differential-smoke.golden.txt";

    public static void main(String[] args) throws Exception {
        if (args.length == 2 && (args[0].equals("--golden") || args[0].equals("--record"))) {
            boolean record = args[0].equals("--record");
            rewrittenLoader = newLoader(new File(args[1]), System.getenv().getOrDefault("NEW_EXTRA_CLASSES", ""));
            StringBuilder trace = new StringBuilder();
            for (Map.Entry<String, Scenario> entry : scenarios().entrySet()) {
                scenarioCount++;
                List<String> lines = entry.getValue().run(rewrittenLoader, false);
                for (int i = 0; i < lines.size(); i++) {
                    trace.append(entry.getKey()).append('\t').append(i).append('\t').append(lines.get(i)).append('\n');
                }
            }
            String text = trace.toString();
            if (record) {
                Files.write(Paths.get(GOLDEN_PATH), text.getBytes(StandardCharsets.UTF_8));
                System.out.printf("differential-smoke: 已记录 %d 个场景到 %s%n", scenarioCount, GOLDEN_PATH);
                return;
            }
            List<String> expected = Files.readAllLines(Paths.get(GOLDEN_PATH), StandardCharsets.UTF_8);
            List<String> actual = text.lines().toList();
            if (expected.equals(actual)) {
                System.out.printf("differential-smoke: %d 个场景与金标一致%n", scenarioCount);
                return;
            }
            System.out.println("[FAIL] 金标轨迹不一致");
            int max = Math.max(expected.size(), actual.size());
            int shown = 0;
            for (int i = 0; i < max && shown < 10; i++) {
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
        if (args.length != 2) {
            System.err.println("用法: DifferentialSmoke <原版classes目录> <重写版classes目录>");
            System.err.println("      DifferentialSmoke --record|--golden <重写版classes目录>");
            System.exit(2);
        }
        originalLoader = newLoader(new File(args[0]), System.getenv().getOrDefault("ORIG_EXTRA_CLASSES", ""));
        rewrittenLoader = newLoader(new File(args[1]), System.getenv().getOrDefault("NEW_EXTRA_CLASSES", ""));

        int failures = 0;
        for (Map.Entry<String, Scenario> entry : scenarios().entrySet()) {
            failures += compare(entry.getKey(), entry.getValue());
        }
        // LogicString 的基类 LogicBoolean 在静态初始化时会构造 PlayerTeam/BaseUnit，
        // 需要完整的 GameEngine 实例；这类场景留给后续的无头冒烟/回放测试。
        System.out.println("[SKIP] LogicString：基类静态初始化需要 GameEngine 实例");

        System.out.printf("differential-smoke: %d 个场景，%d 个失败%n", scenarioCount, failures);
        if (failures != 0) {
            System.exit(1);
        }
    }

    private static ClassLoader newLoader(File directory, String extraClasspath) throws Exception {
        List<URL> urls = new ArrayList<>();
        urls.add(directory.toURI().toURL());
        for (String entry : extraClasspath.split(",")) {
            if (!entry.isBlank()) {
                urls.add(new File(entry.trim()).toURI().toURL());
            }
        }
        return new URLClassLoader(urls.toArray(new URL[0]), ClassLoader.getPlatformClassLoader());
    }

    /** 按固定顺序列出全部场景；普通差分与金标模式共用。 */
    private static Map<String, Scenario> scenarios() {
        Map<String, Scenario> map = new LinkedHashMap<>();
        map.put("FastArrayList", DifferentialSmoke::fastArrayList);
        map.put("TransactionalArrayList", DifferentialSmoke::transactionalArrayList);
        map.put("DirectAccessPathNodeArrayList", DifferentialSmoke::directAccessPathNodeArrayList);
        map.put("GameObjectArrayList(empty)", DifferentialSmoke::gameObjectArrayListEmpty);
        map.put("FastArrayList(edge)", DifferentialSmoke::fastArrayListEdge);
        map.put("FastArrayList(migrated)", DifferentialSmoke::fastArrayListMigrated);
        map.put("FastArrayListIterator", DifferentialSmoke::fastArrayListIterator);
        map.put("TransactionalArrayList(iterator)", DifferentialSmoke::transactionalArrayListIterator);
        map.put("GameObjectArrayList", DifferentialSmoke::gameObjectArrayList);
        map.put("DirectAccessPathNodeArrayList(edge)", DifferentialSmoke::directAccessPathNodeArrayListEdge);
        map.put("UnitList", DifferentialSmoke::unitList);
        map.put("StringUtils", DifferentialSmoke::stringUtils);
        map.put("IniFile", DifferentialSmoke::iniFile);
        map.put("StatHistory", DifferentialSmoke::statHistory);
        map.put("ListOperation", DifferentialSmoke::listOperation);
        return map;
    }

    private interface Scenario {
        List<String> run(ClassLoader loader, boolean original) throws Exception;
    }

    private static int compare(String name, Scenario scenario) throws Exception {
        scenarioCount++;
        List<String> expected = scenario.run(originalLoader, true);
        List<String> actual = scenario.run(rewrittenLoader, false);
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
    // 场景
    // ------------------------------------------------------------------

    private static List<String> fastArrayList(ClassLoader loader, boolean original) throws Exception {
        List<String> out = new ArrayList<>();
        String className = "com.corrodinggames.rts.gameFramework.utility.FastArrayList";
        Object list = construct(loader, className, new Class<?>[0]);
        add(out, "size0", list, "size", new Class<?>[0]);
        add(out, "add1", list, "add", new Class<?>[]{Object.class}, "one");
        add(out, "add2", list, "add", new Class<?>[]{Object.class}, "two");
        add(out, "add3", list, "add", new Class<?>[]{Object.class}, "three");
        add(out, "size3", list, "size", new Class<?>[0]);
        add(out, "get1", list, original ? "a" : "get", new Class<?>[]{int.class}, 1);
        add(out, "backing", list, original ? "a" : "backingArray", new Class<?>[0]);
        add(out, "removeObj", list, "remove", new Class<?>[]{Object.class}, "two");
        add(out, "size2", list, "size", new Class<?>[0]);
        add(out, "get1after", list, original ? "a" : "get", new Class<?>[]{int.class}, 1);
        add(out, "insert", list, "add", new Class<?>[]{int.class, Object.class}, 1, "mid");
        add(out, "size3after", list, "size", new Class<?>[0]);
        add(out, "get1mid", list, original ? "a" : "get", new Class<?>[]{int.class}, 1);
        add(out, "removeIndex", list, "remove", new Class<?>[]{int.class}, 2);
        add(out, "size2after", list, "size", new Class<?>[0]);
        out.add("iterator=" + iterate(list));
        return out;
    }

    private static List<String> transactionalArrayList(ClassLoader loader, boolean original) throws Exception {
        List<String> out = new ArrayList<>();
        String className = "com.corrodinggames.rts.gameFramework.utility.TransactionalArrayList";
        Object list = construct(loader, className, new Class<?>[0]);
        add(out, "queueAddA", list, original ? "a" : "queueAdd", new Class<?>[]{Object.class}, "a");
        add(out, "queueAddB", list, original ? "a" : "queueAdd", new Class<?>[]{Object.class}, "b");
        add(out, "queueRemoveA", list, original ? "b" : "queueRemove", new Class<?>[]{Object.class}, "a");
        add(out, "sizeBeforeCommit", list, "size", new Class<?>[0]);
        add(out, "commit", list, original ? "a" : "commit", new Class<?>[0]);
        add(out, "sizeAfterCommit", list, "size", new Class<?>[0]);
        add(out, "get0", list, "get", new Class<?>[]{int.class}, 0);
        add(out, "backing", list, original ? "b" : "backingArray", new Class<?>[0]);
        add(out, "addDirect", list, "add", new Class<?>[]{Object.class}, "c");
        add(out, "size3", list, "size", new Class<?>[0]);
        add(out, "removeB", list, "remove", new Class<?>[]{Object.class}, "b");
        add(out, "size2", list, "size", new Class<?>[0]);
        add(out, "containsB", list, "contains", new Class<?>[]{Object.class}, "b");
        add(out, "indexOfC", list, "indexOf", new Class<?>[]{Object.class}, "c");
        return out;
    }

    private static List<String> directAccessPathNodeArrayList(ClassLoader loader, boolean original) throws Exception {
        List<String> out = new ArrayList<>();
        String pkg = "com.corrodinggames.rts.gameFramework.pathfinding.";
        Object list = construct(loader, pkg + "DirectAccessPathNodeArrayList", new Class<?>[]{int.class}, 2);
        Object first = construct(loader, pkg + "PathOpenListNode", new Class<?>[0]);
        Object second = construct(loader, pkg + "PathOpenListNode", new Class<?>[0]);
        add(out, "addFirst", list, "add", new Class<?>[]{first.getClass()}, first);
        add(out, "addFastSecond", list, original ? "b" : "addFast", new Class<?>[]{second.getClass()}, second);
        add(out, "size2", list, "size", new Class<?>[0]);
        Object got0 = invoke(list, "get", new Class<?>[]{int.class}, 0);
        Object got1 = invoke(list, "get", new Class<?>[]{int.class}, 1);
        out.add("get0IsFirst=" + (got0 == first));
        out.add("get1IsSecond=" + (got1 == second));
        Object removed = invoke(list, original ? "b" : "removeLast", new Class<?>[0]);
        out.add("removedIsSecond=" + (removed == second));
        add(out, "size1", list, "size", new Class<?>[0]);
        add(out, "backing", list, original ? "a" : "backingArray", new Class<?>[0]);
        add(out, "reAdd", list, "add", new Class<?>[]{second.getClass()}, second);
        add(out, "size2again", list, "size", new Class<?>[0]);
        add(out, "containsSecond", list, "contains", new Class<?>[]{Object.class}, second);
        out.add("iterator=" + iterate(list));
        return out;
    }

    private static List<String> gameObjectArrayListEmpty(ClassLoader loader, boolean original) throws Exception {
        List<String> out = new ArrayList<>();
        String className = "com.corrodinggames.rts.gameFramework.utility.GameObjectArrayList";
        Object list = construct(loader, className, new Class<?>[]{String.class}, "smoke");
        add(out, "size0", list, "size", new Class<?>[0]);
        add(out, "isEmpty", list, "isEmpty", new Class<?>[0]);
        add(out, "removeMissing", list, "remove", new Class<?>[]{Object.class}, "missing");
        add(out, "backing", list, original ? "a" : "backingArray", new Class<?>[0]);
        add(out, "get0", list, "get", new Class<?>[]{int.class}, 0);
        add(out, "clearFast", list, original ? "b" : "clearFast", new Class<?>[0]);
        add(out, "sizeAfterClear", list, "size", new Class<?>[0]);
        add(out, "toArray", list, "toArray", new Class<?>[0]);
        return out;
    }

    private static List<String> fastArrayListEdge(ClassLoader loader, boolean original) throws Exception {
        List<String> out = new ArrayList<>();
        String className = "com.corrodinggames.rts.gameFramework.utility.FastArrayList";
        Object list = construct(loader, className, new Class<?>[0]);
        add(out, "empty", list, "isEmpty", new Class<?>[0]);
        add(out, "removeMissing", list, "remove", new Class<?>[]{Object.class}, "missing");
        add(out, "get0", list, "get", new Class<?>[]{int.class}, 0);
        add(out, "addAllEmpty", list, "addAll", new Class<?>[]{java.util.Collection.class}, java.util.Collections.emptyList());
        add(out, "addA", list, "add", new Class<?>[]{Object.class}, "a");
        add(out, "addB", list, "add", new Class<?>[]{Object.class}, "b");
        add(out, "addC", list, "add", new Class<?>[]{Object.class}, "c");
        add(out, "set1", list, "set", new Class<?>[]{int.class, Object.class}, 1, "B");
        add(out, "get1", list, "get", new Class<?>[]{int.class}, 1);
        add(out, "indexOfB", list, "indexOf", new Class<?>[]{Object.class}, "B");
        add(out, "lastIndexOfMissing", list, "lastIndexOf", new Class<?>[]{Object.class}, "z");
        add(out, "addNull", list, "add", new Class<?>[]{Object.class}, (Object) null);
        add(out, "containsNull", list, "contains", new Class<?>[]{Object.class}, (Object) null);
        add(out, "indexOfNull", list, "indexOf", new Class<?>[]{Object.class}, (Object) null);
        add(out, "addAtIndex", list, "add", new Class<?>[]{int.class, Object.class}, 1, "mid");
        add(out, "get1mid", list, "get", new Class<?>[]{int.class}, 1);
        add(out, "toArray", list, "toArray", new Class<?>[0]);
        add(out, "removeLast", list, original ? "b" : "removeLast", new Class<?>[0]);
        add(out, "removeLastFast", list, original ? "c" : "removeLastFast", new Class<?>[0]);
        add(out, "sizeAfterLast", list, "size", new Class<?>[0]);
        Object copy = invoke(list, "clone", new Class<?>[0]);
        out.add("clone=" + iterate(copy) + ";size=" + invoke(copy, "size", new Class<?>[0]));
        add(out, "addAfterClone", list, "add", new Class<?>[]{Object.class}, "after");
        add(out, "cloneStays", copy, "size", new Class<?>[0]);
        add(out, "clear", list, "clear", new Class<?>[0]);
        add(out, "sizeAfterClear", list, "size", new Class<?>[0]);
        add(out, "emptyAfterClear", list, "isEmpty", new Class<?>[0]);
        return out;
    }

    private static List<String> fastArrayListMigrated(ClassLoader loader, boolean original) throws Exception {
        List<String> out = new ArrayList<>();
        String className = "com.corrodinggames.rts.gameFramework.utility.FastArrayList";
        Object list = construct(loader, className, new Class<?>[0]);
        add(out, "removeLastEmpty", list, original ? "b" : "removeLast", new Class<?>[0]);
        add(out, "removeLastFastEmpty", list, original ? "c" : "removeLastFast", new Class<?>[0]);
        add(out, "addA", list, "add", new Class<?>[]{Object.class}, "a");
        add(out, "addB", list, "add", new Class<?>[]{Object.class}, "b");
        add(out, "addC", list, "add", new Class<?>[]{Object.class}, "c");
        add(out, "backing", list, original ? "a" : "backingArray", new Class<?>[0]);
        out.add("backingSame=" + (invoke(list, original ? "a" : "backingArray", new Class<?>[0])
                == invoke(list, original ? "a" : "backingArray", new Class<?>[0])));
        add(out, "getUnsafe0", list, original ? "a" : "getUnsafe", new Class<?>[]{int.class}, 0);
        add(out, "getUnsafe2", list, original ? "a" : "getUnsafe", new Class<?>[]{int.class}, 2);
        add(out, "getUnsafeBeyondSize", list, original ? "a" : "getUnsafe", new Class<?>[]{int.class}, 3);
        add(out, "getUnsafeOutOfArray", list, original ? "a" : "getUnsafe", new Class<?>[]{int.class}, 99);
        add(out, "set1", list, "set", new Class<?>[]{int.class, Object.class}, 1, "B");
        add(out, "getUnsafe1", list, original ? "a" : "getUnsafe", new Class<?>[]{int.class}, 1);
        add(out, "removeLast", list, original ? "b" : "removeLast", new Class<?>[0]);
        add(out, "sizeAfterRemoveLast", list, "size", new Class<?>[0]);
        add(out, "backingAfterRemove", list, original ? "a" : "backingArray", new Class<?>[0]);
        Object iterator = invoke(list, "iterator", new Class<?>[0]);
        out.add("nextBeforeRemoveLast=" + render(invoke(iterator, "next", new Class<?>[0])));
        add(out, "removeLastWhileIterating", list, original ? "b" : "removeLast", new Class<?>[0]);
        add(out, "nextAfterRemoveLast", iterator, "next", new Class<?>[0]);

        Object fastList = construct(loader, className, new Class<?>[0]);
        add(out, "fastAddX", fastList, "add", new Class<?>[]{Object.class}, "x");
        add(out, "fastAddY", fastList, "add", new Class<?>[]{Object.class}, "y");
        Object fastIterator = invoke(fastList, "iterator", new Class<?>[0]);
        out.add("fastNextBefore=" + render(invoke(fastIterator, "next", new Class<?>[0])));
        add(out, "removeLastFastWhileIterating", fastList, original ? "c" : "removeLastFast", new Class<?>[0]);
        add(out, "fastSizeAfterRemove", fastList, "size", new Class<?>[0]);
        add(out, "fastBackingAfterRemove", fastList, original ? "a" : "backingArray", new Class<?>[0]);
        add(out, "fastNextAfterRemove", fastIterator, "next", new Class<?>[0]);
        add(out, "fastHasNextAfterRemove", fastIterator, "hasNext", new Class<?>[0]);
        add(out, "fastNextAfterEnd", fastIterator, "next", new Class<?>[0]);

        Object nullList = construct(loader, className, new Class<?>[0]);
        add(out, "addNull", nullList, "add", new Class<?>[]{Object.class}, (Object) null);
        add(out, "removeLastNull", nullList, original ? "b" : "removeLast", new Class<?>[0]);
        add(out, "sizeAfterNull", nullList, "size", new Class<?>[0]);
        return out;
    }

    private static List<String> fastArrayListIterator(ClassLoader loader, boolean original) throws Exception {
        List<String> out = new ArrayList<>();
        String className = "com.corrodinggames.rts.gameFramework.utility.FastArrayList";
        Object list = construct(loader, className, new Class<?>[0]);
        add(out, "addA", list, "add", new Class<?>[]{Object.class}, "a");
        add(out, "addB", list, "add", new Class<?>[]{Object.class}, "b");
        add(out, "addC", list, "add", new Class<?>[]{Object.class}, "c");
        Object iterator = invoke(list, "iterator", new Class<?>[0]);
        out.add("next1=" + render(invoke(iterator, "next", new Class<?>[0])));
        add(out, "remove", iterator, "remove", new Class<?>[0]);
        out.add("remaining=" + iterate(list));
        add(out, "removeTwice", iterator, "remove", new Class<?>[0]);
        Object failing = invoke(list, "iterator", new Class<?>[0]);
        out.add("nextBeforeChange=" + render(invoke(failing, "next", new Class<?>[0])));
        add(out, "addWhileIterating", list, "add", new Class<?>[]{Object.class}, "d");
        add(out, "nextAfterChange", failing, "next", new Class<?>[0]);
        return out;
    }

    private static List<String> transactionalArrayListIterator(ClassLoader loader, boolean original) throws Exception {
        List<String> out = new ArrayList<>();
        String className = "com.corrodinggames.rts.gameFramework.utility.TransactionalArrayList";
        Object list = construct(loader, className, new Class<?>[0]);
        add(out, "addA", list, "add", new Class<?>[]{Object.class}, "a");
        add(out, "addB", list, "add", new Class<?>[]{Object.class}, "b");
        Object iterator = invoke(list, "iterator", new Class<?>[0]);
        out.add("next1=" + render(invoke(iterator, "next", new Class<?>[0])));
        add(out, "remove", iterator, "remove", new Class<?>[0]);
        out.add("remaining=" + iterate(list));
        Object failing = invoke(list, "iterator", new Class<?>[0]);
        out.add("nextBeforeChange=" + render(invoke(failing, "next", new Class<?>[0])));
        add(out, "queueAddWhileIterating", list, original ? "a" : "queueAdd", new Class<?>[]{Object.class}, "c");
        add(out, "nextAfterQueueAdd", failing, "next", new Class<?>[0]);
        add(out, "commit", list, original ? "a" : "commit", new Class<?>[0]);
        add(out, "sizeAfterCommit", list, "size", new Class<?>[0]);
        add(out, "getLast", list, "get", new Class<?>[]{int.class}, 2);
        return out;
    }

    private static List<String> gameObjectArrayList(ClassLoader loader, boolean original) throws Exception {
        List<String> out = new ArrayList<>();
        String className = "com.corrodinggames.rts.gameFramework.utility.GameObjectArrayList";
        Class<?> gameObject = loader.loadClass("com.corrodinggames.rts.gameFramework.GameObject");
        Object list = construct(loader, className, new Class<?>[]{String.class}, "edge");
        add(out, "addNull0", list, "add", new Class<?>[]{gameObject}, (Object) null);
        add(out, "addNull1", list, "add", new Class<?>[]{gameObject}, (Object) null);
        add(out, "addNull2", list, "add", new Class<?>[]{gameObject}, (Object) null);
        add(out, "size3", list, "size", new Class<?>[0]);
        add(out, "get1", list, "get", new Class<?>[]{int.class}, 1);
        add(out, "set0", list, "set", new Class<?>[]{int.class, gameObject}, 0, null);
        add(out, "indexOfNull", list, "indexOf", new Class<?>[]{Object.class}, (Object) null);
        add(out, "lastIndexOfNull", list, "lastIndexOf", new Class<?>[]{Object.class}, (Object) null);
        add(out, "addAt1", list, "add", new Class<?>[]{int.class, gameObject}, 1, null);
        add(out, "size4", list, "size", new Class<?>[0]);
        add(out, "getAtBounds", list, "get", new Class<?>[]{int.class}, 4);
        add(out, "addAtBounds", list, "add", new Class<?>[]{int.class, gameObject}, 9, null);
        add(out, "toArray", list, "toArray", new Class<?>[0]);
        Object copy = invoke(list, "clone", new Class<?>[0]);
        out.add("cloneSize=" + invoke(copy, "size", new Class<?>[0]));
        add(out, "removeIndex", list, "remove", new Class<?>[]{int.class}, 1);
        add(out, "size3after", list, "size", new Class<?>[0]);
        add(out, "clear", list, "clear", new Class<?>[0]);
        add(out, "size0", list, "size", new Class<?>[0]);
        add(out, "addNullAgain", list, "add", new Class<?>[]{gameObject}, (Object) null);
        add(out, "clearFast", list, original ? "b" : "clearFast", new Class<?>[0]);
        add(out, "sizeAfterClearFast", list, "size", new Class<?>[0]);
        return out;
    }

    private static List<String> directAccessPathNodeArrayListEdge(ClassLoader loader, boolean original) throws Exception {
        List<String> out = new ArrayList<>();
        String pkg = "com.corrodinggames.rts.gameFramework.pathfinding.";
        Class<?> nodeClass = loader.loadClass(pkg + "PathOpenListNode");
        Object list = construct(loader, pkg + "DirectAccessPathNodeArrayList", new Class<?>[0]);
        Object first = construct(loader, pkg + "PathOpenListNode", new Class<?>[0]);
        Object second = construct(loader, pkg + "PathOpenListNode", new Class<?>[0]);
        Object third = construct(loader, pkg + "PathOpenListNode", new Class<?>[0]);
        add(out, "addFirst", list, "add", new Class<?>[]{nodeClass}, first);
        add(out, "addSecond", list, "add", new Class<?>[]{nodeClass}, second);
        add(out, "addAtIndex", list, "add", new Class<?>[]{int.class, nodeClass}, 1, third);
        add(out, "size3", list, "size", new Class<?>[0]);
        out.add("get1IsThird=" + (invoke(list, "get", new Class<?>[]{int.class}, 1) == third));
        add(out, "set0", list, "set", new Class<?>[]{int.class, nodeClass}, 0, third);
        out.add("get0IsThird=" + (invoke(list, "get", new Class<?>[]{int.class}, 0) == third));
        add(out, "containsFirst", list, "contains", new Class<?>[]{Object.class}, first);
        out.add("remove1IsSecond=" + (invoke(list, "remove", new Class<?>[]{int.class}, 1) == second));
        add(out, "size2", list, "size", new Class<?>[0]);
        out.add("removeLastIsThird=" + (invoke(list, original ? "b" : "removeLast", new Class<?>[0]) == third));
        add(out, "size1", list, "size", new Class<?>[0]);
        Object iterator = invoke(list, "iterator", new Class<?>[0]);
        out.add("iteratorFirst=" + (invoke(iterator, "next", new Class<?>[0]) == first));
        add(out, "removeIterator", iterator, "remove", new Class<?>[0]);
        add(out, "size0", list, "size", new Class<?>[0]);
        add(out, "removeLastEmpty", list, original ? "b" : "removeLast", new Class<?>[0]);
        add(out, "get0Empty", list, "get", new Class<?>[]{int.class}, 0);
        add(out, "addAfterEmpty", list, "add", new Class<?>[]{nodeClass}, second);
        Object failing = invoke(list, "iterator", new Class<?>[0]);
        invoke(failing, "next", new Class<?>[0]);
        add(out, "addWhileIterating", list, "add", new Class<?>[]{nodeClass}, third);
        add(out, "nextAfterChange", failing, "next", new Class<?>[0]);
        add(out, "clear", list, "clear", new Class<?>[0]);
        return out;
    }

    private static List<String> unitList(ClassLoader loader, boolean original) throws Exception {
        List<String> out = new ArrayList<>();
        String className = "com.corrodinggames.rts.gameFramework.utility.UnitList";
        Class<?> baseUnit = loader.loadClass("com.corrodinggames.rts.game.units.BaseUnit");
        Object list = construct(loader, className, new Class<?>[0]);
        add(out, "empty", list, "isEmpty", new Class<?>[0]);
        add(out, "get0", list, "get", new Class<?>[]{int.class}, 0);
        add(out, "remove0", list, "remove", new Class<?>[]{int.class}, 0);
        add(out, "addNull", list, "add", new Class<?>[]{baseUnit}, (Object) null);
        add(out, "addFastNull", list, original ? "b" : "addFast", new Class<?>[]{baseUnit}, (Object) null);
        add(out, "addAtIndex", list, "add", new Class<?>[]{int.class, baseUnit}, 1, null);
        add(out, "size3", list, "size", new Class<?>[0]);
        add(out, "get1", list, "get", new Class<?>[]{int.class}, 1);
        add(out, "set0", list, "set", new Class<?>[]{int.class, baseUnit}, 0, null);
        add(out, "indexOfNull", list, "indexOf", new Class<?>[]{Object.class}, (Object) null);
        add(out, "lastIndexOfNull", list, "lastIndexOf", new Class<?>[]{Object.class}, (Object) null);
        add(out, "containsNull", list, "contains", new Class<?>[]{Object.class}, (Object) null);
        add(out, "toArray", list, "toArray", new Class<?>[0]);
        add(out, "addAtBounds", list, "add", new Class<?>[]{int.class, baseUnit}, 4, null);
        add(out, "getAtBounds", list, "get", new Class<?>[]{int.class}, 3);
        add(out, "removeAtBounds", list, "remove", new Class<?>[]{int.class}, 3);
        Object copy = invoke(list, "clone", new Class<?>[0]);
        out.add("clone=" + iterate(copy) + ";size=" + invoke(copy, "size", new Class<?>[0]));
        Object iterator = invoke(list, "iterator", new Class<?>[0]);
        out.add("next=" + render(invoke(iterator, "next", new Class<?>[0])));
        add(out, "removeIterator", iterator, "remove", new Class<?>[0]);
        add(out, "size2after", list, "size", new Class<?>[0]);
        Object failing = invoke(list, "iterator", new Class<?>[0]);
        invoke(failing, "next", new Class<?>[0]);
        add(out, "addWhileIterating", list, "add", new Class<?>[]{baseUnit}, (Object) null);
        add(out, "nextAfterChange", failing, "next", new Class<?>[0]);
        add(out, "removeNull", list, "remove", new Class<?>[]{Object.class}, (Object) null);
        add(out, "sizeAfterRemove", list, "size", new Class<?>[0]);
        add(out, "clear", list, "clear", new Class<?>[0]);
        add(out, "sizeAfterClear", list, "size", new Class<?>[0]);
        return out;
    }

    private static List<String> stringUtils(ClassLoader loader, boolean original) throws Exception {
        List<String> out = new ArrayList<>();
        String className = "com.corrodinggames.rts.gameFramework.utility.StringUtils";
        addStatic(out, "splitBasic", loader, className, original ? "a" : "splitWithBrackets",
                new Class<?>[]{String.class, String.class, boolean.class}, "one,two,,three", ",", false);
        addStatic(out, "splitQuoted", loader, className, original ? "a" : "splitWithBrackets",
                new Class<?>[]{String.class, String.class, boolean.class}, "a,\"b,c\",d", ",", false);
        addStatic(out, "splitEscaped", loader, className, original ? "a" : "splitWithBrackets",
                new Class<?>[]{String.class, String.class, boolean.class}, "a\\,b,c", ",", false);
        addStatic(out, "splitBrackets", loader, className, original ? "a" : "splitWithBrackets",
                new Class<?>[]{String.class, String.class, boolean.class}, "f(a,b),c,d(e,f)", ",", false);
        addStatic(out, "splitWordBoundary", loader, className, original ? "a" : "splitWithBrackets",
                new Class<?>[]{String.class, String.class, boolean.class}, "one and two AND three", "and", true);
        addStatic(out, "splitIgnoreCase", loader, className, original ? "a" : "splitWithQuotes",
                new Class<?>[]{String.class, String.class, boolean.class, boolean.class}, "A and B AND C", "and", false, true);
        addStatic(out, "splitMinus", loader, className, original ? "a" : "splitWithBrackets",
                new Class<?>[]{String.class, String.class, boolean.class}, "a-b*-c/d-e", "-", false);
        addStatic(out, "splitChar", loader, className, original ? "a" : "splitByCharWithQuotes",
                new Class<?>[]{String.class, char.class}, "a,b,,c", ',');
        addStatic(out, "splitCharQuoted", loader, className, original ? "a" : "splitByCharWithQuotes",
                new Class<?>[]{String.class, char.class}, "\"a,b\",c,d", ',');
        addStatic(out, "splitCharEscaped", loader, className, original ? "b" : "splitByCharEscaped",
                new Class<?>[]{String.class, char.class}, "a\\,b,c", ',');
        addStatic(out, "join", loader, className, original ? "a" : "joinEscaped",
                new Class<?>[]{String[].class}, (Object) new String[]{"a", "b\\c", "d,e", ""});
        return out;
    }

    private static List<String> iniFile(ClassLoader loader, boolean original) throws Exception {
        List<String> out = new ArrayList<>();
        String className = "com.corrodinggames.rts.gameFramework.utility.IniFile";
        String text = "# comment\n[general]\nname = Hello World\ncount = 42\nratio = 1.5\nflag = true\nother: yes\ndup = first\ndup = second\nempty =\n[list]\nitem_1 = a\nitem_2 = b\n[empty_section]\n[comment_meta]\nfree text\n";
        Object ini = construct(loader, className, new Class<?>[]{java.io.InputStream.class, String.class},
                new java.io.ByteArrayInputStream(text.getBytes(java.nio.charset.StandardCharsets.UTF_8)), "smoke.ini");
        add(out, "value", ini, "getValue", new Class<?>[]{String.class, String.class}, "general", "name");
        add(out, "valueMissing", ini, "getValue", new Class<?>[]{String.class, String.class}, "general", "missing");
        add(out, "string", ini, "getString", new Class<?>[]{String.class, String.class, String.class}, "general", "name", "d");
        add(out, "stringDefault", ini, "getString", new Class<?>[]{String.class, String.class, String.class}, "general", "missing", "d");
        add(out, "stringRaw", ini, "getStringRaw", new Class<?>[]{String.class, String.class, String.class}, "general", "name", "d");
        add(out, "intValue", ini, "getInt", new Class<?>[]{String.class, String.class, Integer.class}, "general", "count", 0);
        add(out, "intDefault", ini, "getInt", new Class<?>[]{String.class, String.class, Integer.class}, "general", "missing", 7);
        add(out, "floatValue", ini, "getFloat", new Class<?>[]{String.class, String.class, Float.class}, "general", "ratio", 0.0f);
        add(out, "longValue", ini, "getLong", new Class<?>[]{String.class, String.class, long.class}, "general", "count", 0L);
        add(out, "booleanTrue", ini, "getBoolean", new Class<?>[]{String.class, String.class, Boolean.class}, "general", "flag", false);
        add(out, "booleanFalse", ini, "getBoolean", new Class<?>[]{String.class, String.class, Boolean.class}, "general", "missing", false);
        add(out, "booleanTwoKeys", ini, "getBooleanFromTwoKeys", new Class<?>[]{String.class, String.class, String.class, Boolean.class}, "general", "flag", "other", false);
        add(out, "valueTwoKeys", ini, "getValueFromTwoKeys", new Class<?>[]{String.class, String.class, String.class, String.class}, "general", "name", "missing", "d");
        add(out, "hasKey", ini, "hasKey", new Class<?>[]{String.class, String.class}, "general", "count");
        add(out, "hasKeyMissing", ini, "hasKey", new Class<?>[]{String.class, String.class}, "general", "missing");
        add(out, "hasSection", ini, "hasSection", new Class<?>[]{String.class}, "list");
        add(out, "hasSectionMissing", ini, "hasSection", new Class<?>[]{String.class}, "missing");
        add(out, "sectionNotEmpty", ini, "isSectionNotEmpty", new Class<?>[]{String.class}, "list");
        add(out, "sectionEmpty", ini, "isSectionNotEmpty", new Class<?>[]{String.class}, "empty_section");
        add(out, "sectionsWithKey", ini, "getSectionsWithKey", new Class<?>[]{String.class}, "item_1");
        add(out, "startingWith", ini, "hasKeyStartingWith", new Class<?>[]{String.class, String.class}, "list", "item_");
        add(out, "hash", ini, "getHash", new Class<?>[0]);
        add(out, "strictMissing", ini, "getValueStrict", new Class<?>[]{String.class, String.class}, "general", "missing");
        addStatic(out, "unescape", loader, className, "unescape", new Class<?>[]{String.class}, "a\\nb\\\\c");
        add(out, "setValue", ini, "setValue", new Class<?>[]{String.class, String.class, String.class}, "general", "name", "Changed");
        add(out, "valueAfterSet", ini, "getValue", new Class<?>[]{String.class, String.class}, "general", "name");
        Object second = construct(loader, className, new Class<?>[]{java.io.InputStream.class, String.class},
                new java.io.ByteArrayInputStream("[general]\nname = Merged\ncount = 7\n[extra]\nx = y\n".getBytes(java.nio.charset.StandardCharsets.UTF_8)), "merge.ini");
        add(out, "merge", ini, "merge", new Class<?>[]{second.getClass()}, second);
        add(out, "mergedName", ini, "getValue", new Class<?>[]{String.class, String.class}, "general", "name");
        add(out, "mergedExtra", ini, "getValue", new Class<?>[]{String.class, String.class}, "extra", "x");
        add(out, "hashAfterMerge", ini, "getHash", new Class<?>[0]);
        Object unused = construct(loader, className, new Class<?>[]{java.io.InputStream.class, String.class},
                new java.io.ByteArrayInputStream("[u]\na = 1\nb = 2\n".getBytes(java.nio.charset.StandardCharsets.UTF_8)), "unused.ini");
        add(out, "trackA", unused, "trackRead", new Class<?>[]{String.class, String.class}, "u", "a");
        add(out, "checkUnused", unused, "checkForUnusedKeys", new Class<?>[0]);
        return out;
    }

    private static List<String> statHistory(ClassLoader loader, boolean original) throws Exception {
        List<String> out = new ArrayList<>();
        String className = "com.corrodinggames.rts.gameFramework.ui.StatHistory";
        Object history = construct(loader, className, new Class<?>[]{int.class}, 4);
        add(out, "ratioEmpty", history, "getRatio", new Class<?>[]{int.class}, 2);
        add(out, "set0", history, "setValue", new Class<?>[]{int.class, int.class}, 0, 10);
        add(out, "set1", history, "setValue", new Class<?>[]{int.class, int.class}, 1, 20);
        add(out, "set2", history, "setValue", new Class<?>[]{int.class, int.class}, 2, -5);
        add(out, "set3", history, "setValue", new Class<?>[]{int.class, int.class}, 3, 0);
        add(out, "ratio0", history, "getRatio", new Class<?>[]{int.class}, 0);
        add(out, "ratio1", history, "getRatio", new Class<?>[]{int.class}, 1);
        add(out, "ratio2", history, "getRatio", new Class<?>[]{int.class}, 2);
        add(out, "set0Again", history, "setValue", new Class<?>[]{int.class, int.class}, 0, 100);
        add(out, "ratioCached0", history, "getRatio", new Class<?>[]{int.class}, 0);
        add(out, "ratioCached1", history, "getRatio", new Class<?>[]{int.class}, 1);
        Object copy = construct(loader, className, new Class<?>[]{int.class, history.getClass()}, 7, history);
        add(out, "copySize", copy, "getRatio", new Class<?>[]{int.class}, 1);
        addField(out, "copyHistorySize", copy, "historySize");
        Object zero = construct(loader, className, new Class<?>[]{int.class}, 2);
        add(out, "allZero", zero, "getRatio", new Class<?>[]{int.class}, 0);
        return out;
    }

    private static List<String> listOperation(ClassLoader loader, boolean original) throws Exception {
        List<String> out = new ArrayList<>();
        Class<?> enumClass = loader.loadClass("com.corrodinggames.rts.gameFramework.utility.ListOperation");
        Object[] constants = enumClass.getEnumConstants();
        StringBuilder names = new StringBuilder();
        for (Object constant : constants) {
            if (names.length() > 0) {
                names.append(',');
            }
            names.append(((Enum<?>) constant).name());
        }
        out.add("values=" + names);
        out.add("valueOfAdd=" + ((Enum<?>) Enum.valueOf((Class) enumClass, "add")).name());
        out.add("valueOfRemove=" + ((Enum<?>) Enum.valueOf((Class) enumClass, "remove")).name());
        out.add("addOrdinal=" + ((Enum<?>) constants[0]).ordinal());
        out.add("removeOrdinal=" + ((Enum<?>) constants[1]).ordinal());
        return out;
    }

    // ------------------------------------------------------------------
    // 反射工具
    // ------------------------------------------------------------------

    private static Object construct(ClassLoader loader, String className, Class<?>[] parameterTypes, Object... args) throws Exception {
        Constructor<?> constructor = loader.loadClass(className).getDeclaredConstructor(parameterTypes);
        constructor.setAccessible(true);
        return constructor.newInstance(args);
    }

    private static Object invoke(Object target, String methodName, Class<?>[] parameterTypes, Object... args) throws Exception {
        Method method = target.getClass().getDeclaredMethod(methodName, parameterTypes);
        method.setAccessible(true);
        try {
            return method.invoke(target, args);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause() == null ? e : e.getCause();
            throw new InvocationTargetException(cause);
        }
    }

    private static void add(List<String> out, String label, Object target, String methodName, Class<?>[] parameterTypes, Object... args) {
        try {
            out.add(label + "=" + render(invoke(target, methodName, parameterTypes, args)));
        } catch (Throwable t) {
            Throwable cause = t instanceof InvocationTargetException && t.getCause() != null ? t.getCause() : t;
            out.add(label + "=EX " + cause.getClass().getName() + ": " + cause.getMessage());
        }
    }

    private static String iterate(Object list) throws Exception {
        Object iterator = invoke(list, "iterator", new Class<?>[0]);
        StringBuilder result = new StringBuilder();
        while ((Boolean) invoke(iterator, "hasNext", new Class<?>[0])) {
            if (result.length() > 0) {
                result.append(';');
            }
            result.append(render(invoke(iterator, "next", new Class<?>[0])));
        }
        return result.toString();
    }

    private static void addStatic(List<String> out, String label, ClassLoader loader, String className,
                                  String methodName, Class<?>[] parameterTypes, Object... args) {
        try {
            Method method = loader.loadClass(className).getDeclaredMethod(methodName, parameterTypes);
            method.setAccessible(true);
            out.add(label + "=" + render(method.invoke(null, args)));
        } catch (Throwable t) {
            Throwable cause = t instanceof InvocationTargetException && t.getCause() != null ? t.getCause() : t;
            out.add(label + "=EX " + cause.getClass().getName() + ": " + cause.getMessage());
        }
    }

    private static void addField(List<String> out, String label, Object target, String fieldName) {
        try {
            java.lang.reflect.Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            out.add(label + "=" + render(field.get(target)));
        } catch (Throwable t) {
            out.add(label + "=EX " + t.getClass().getName() + ": " + t.getMessage());
        }
    }

    private static String render(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof Object[]) {
            return Arrays.deepToString((Object[]) value);
        }
        if (value.getClass().isArray()) {
            StringBuilder result = new StringBuilder("[");
            int length = Array.getLength(value);
            for (int i = 0; i < length; i++) {
                if (i > 0) {
                    result.append(", ");
                }
                result.append(render(Array.get(value, i)));
            }
            return result.append(']').toString();
        }
        if (value instanceof Iterable) {
            StringBuilder result = new StringBuilder("[");
            boolean first = true;
            for (Object item : (Iterable<?>) value) {
                if (!first) {
                    result.append(", ");
                }
                first = false;
                result.append(render(item));
            }
            return result.append(']').toString();
        }
        if (value instanceof String) {
            return "\"" + value + "\"";
        }
        return String.valueOf(value);
    }
}
