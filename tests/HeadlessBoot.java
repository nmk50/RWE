import com.corrodinggames.rts.debug.test.FastNodeQueueTest;
import com.corrodinggames.rts.debug.test.GameLogicTest;
import com.corrodinggames.rts.debug.test.LogicBooleanTest;
import com.corrodinggames.rts.debug.test.MathTest;
import com.corrodinggames.rts.debug.test.UtilityTests;
import com.corrodinggames.rts.gameFramework.GameEngine;
import io.github.rwx.DesktopPlatformStorage;
import io.github.rwx.PlatformStorage;
import io.github.rwx.geometry.Point;
import io.github.rwx.render.SkiaGraphicsEngine;
import io.github.rwx.testing.HeadlessKoinKt;

/**
 * 最小无头启动实验。
 *
 * <p>不打开窗口，只创建 GameLogic 并运行不依赖地图的纯逻辑测试。
 * 用来确认无头模式需要哪些平台服务。
 */
public final class HeadlessBoot {

    public static void main(String[] args) throws Exception {
        GameEngine.isHeadlessMode = true;
        GameEngine.isNonAndroidVersion = true;
        GameEngine.isPCOrIOSVersion = false;
        GameEngine.externalGameLoopDriver = true;
        GameEngine.isAutomatedTesting = true;
        GameEngine.screenSize = new Point(640, 480);
        GameEngine.graphicsEngine = new SkiaGraphicsEngine(new DesktopPlatformStorage());

        HeadlessKoinKt.startHeadlessKoin(new DesktopPlatformStorage());

        GameEngine engine = GameEngine.createGameEngine(null);
        System.out.println("engine=" + engine.getClass().getName());

        new GameLogicTest().testTiming();
        new MathTest().runTests();
        new UtilityTests().runAllTests();
        new FastNodeQueueTest().runAllTests();
        new LogicBooleanTest().runTests();
        System.out.println("HEADLESS_OK");
        System.exit(0);
    }
}
