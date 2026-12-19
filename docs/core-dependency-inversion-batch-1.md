# 批次 44 施工说明：逐边反转反向依赖（第 1 批）

> 对应 [core-refactor-plan.md](core-refactor-plan.md) §4.5。本文只给施工说明，不含代码改动。
> 所有行号取自当前工作区 `main`；数字均由命令实测，和方案 §4.5 的旧数字有出入的地方单独标注。

## 0. 结论先行

| 边 | 实测规模 | 本批处置 | 理由摘要 |
| --- | --- | --- | --- |
| `game.map` → `gameFramework.mission` | 1 行 import / 1 个文件 | **施工（E1）** | 唯一组合根清晰、且被 4 张 mission 金标地图覆盖的反向边 |
| `game.units` → `gameFramework.mission` | 2 行 import / 1 个文件 | **建议关闭（E2）** | 要动 strict 的 `MissionEngine` 签名才能真反转；收益仅是编辑器 DTO |
| `game.units` → `game.ai` | 3 行 import / 2 个文件，但 39 处 `aB/aC` 引用 + 17 处 `AIController` 使用 | **推迟（E3）** | 反转需要改公开字段描述符 + 大批 AI 侧改动；MATCH 里 AI 决策被关闭，无行为覆盖 |
| `game.units` → `gameFramework.ui` | **28 行 import / 22 个文件**（方案里写的 8 是早期抽样） | **推迟（E4）** | 跨层面积最大，且渲染/UI 完全不在差分链路里 |

一句话：**本批只做 E1，一条边、一个提交、一次完整门禁**；E2 建议作为“已评估、不反转”结案，E3/E4 等 AI/UI 专用差分就绪后再排批。

---

## 1. 证据复核（与方案 §4.5 的差异）

| 项目 | 方案 §4.5 | 实测 | 复核命令 |
| --- | ---: | ---: | --- |
| `units→ai` | 3 | 3 行 import；但 `.aB/.aC` 共 **39 处**引用分布在 6 个 AI 文件，`EditorOrBuilder` 另有 **17 处** `AIController` 使用 | `grep -rn "\.aB\b\|\.aC\b" core/src/main/java` |
| `units→mission` | 2 | 2 行（均在 `EditorOrBuilder`） | `grep -rn "^import .*gameFramework.mission\." core/src/main/java/com/corrodinggames/rts/game/units` |
| `units→ui` | 8 | **28 行 / 22 个文件**：`GameUI` 11、`TextRenderQueue` 5、`GameInterfaceRenderer` 5、`LagHidingManager` 4、`widgets` 3 | `grep -rh "^import com.corrodinggames.rts.gameFramework.ui\." .../game/units \| wc -l` |
| `map→mission` | 未单列 | 1 行（`TileMap.java:19`） | 同上 |

“import 行数”只能说明编译期耦合，不能说明改动量；E3/E4 的改动量由引用点数决定，所以下面按引用点数评估。

另外两条与施工直接相关的实测事实：

1. `MissionEngine` 在 strict 清单里：`scripts/bytecode-strict-files.txt:13`。**本批任何方案都不能改它的方法体或签名。**
2. `game/map` 反向依赖 `mission` 只有 `TileMap` 一处；而 `mission → game.map` 有 17 行 / 9 个文件。E1 完成后这条边变成**单向**，环被打断。

---

## 2. E1：`game.map` → `gameFramework.mission`（本批唯一施工项）

### 2.1 现状（三处调用点 + 一个类型引用）

文件：`core/src/main/java/com/corrodinggames/rts/game/map/TileMap.java`

| 位置 | 现状代码 | 语义 |
| --- | --- | --- |
| `:19` | `import com.corrodinggames.rts.gameFramework.mission.MissionEngine;` | 唯一 import |
| `:1192` | `gameEngine.missionEngine = null;` | 地图解析中段清空任务引擎 |
| `:1212-1213` | `gameEngine.missionEngine = new MissionEngine();`<br>`gameEngine.missionEngine.loadMap(z);` | **先赋值再加载**，`loadMap` 抛 `MapLoadException` 时现场保留半初始化引擎 |
| `:1415` | `MissionEngine missionEngine;`（局部变量声明） | 迷雾查询的临时变量 |
| `:1424` | `if (!gameEngine.isInNetworkOrReplay() && (missionEngine = gameEngine.missionEngine) != null && !missionEngine.isSkirmishMode() && !missionEngine.isShareFogWithAllies())` | 决定是否对友军共享迷雾 |

进入路径：`TileMap.loadMap(String, boolean)`（`:999`）→ `loadMapFromStream(InputStream, boolean)`（`:1057`，`:1006` 调用）。
`loadMapFromStream` 在 `:1184` 先给 `objectsLayer` 赋值，`:1212` 才建 `MissionEngine`；而 `MissionEngine.loadMap`（`MissionEngine.java:429`）要读 `GameEngine.getInstance().tileMap.objectsLayer`。**这个先后顺序是本批最关键的约束。**

### 2.2 目标形态：回调接口注入

新增一个只属于 map 层的生命周期接口（放 `game.map` 包，因此可以直接引用同包的 `MapLoadException`，不新增任何包间边）：

```java
package com.corrodinggames.rts.game.map;

/**
 * 地图加载期间对任务引擎的生命周期回调。
 *
 * <p>由组合根（{@code GameLogic}）安装到 {@link TileMap}，使 map 包不再直接依赖
 * gameFramework.mission。回调必须在地图加载线程、同一调用点同步执行。
 */
public interface MapMissionLifecycle {

    /** 清空当前任务引擎，对应原先的 {@code gameEngine.missionEngine = null}。 */
    void clearMissionEngine();

    /** 用当前地图创建并加载任务引擎；异常原样上抛给地图加载方。 */
    void loadMissionEngine(boolean mapLoadFlags) throws MapLoadException;

    /** 迷雾是否对友军共享：任务引擎缺失、遭遇战模式或显式共享时为 {@code true}。 */
    boolean shouldShareFogWithAllies();
}
```

`TileMap` 侧（只加一个字段 + 一个 setter，改三处调用点，删一个 import）：

```java
private MapMissionLifecycle missionLifecycle;

/** 必须在 {@link #loadMap(String, boolean)} 之前调用。 */
public void setMissionLifecycle(MapMissionLifecycle lifecycle) {
    this.missionLifecycle = lifecycle;
}
```

三处调用点改成：

```java
// :1192 附近
this.missionLifecycle.clearMissionEngine();

// :1212 附近
this.missionLifecycle.loadMissionEngine(z);

// :1424 附近
if (!gameEngine.isInNetworkOrReplay() && !this.missionLifecycle.shouldShareFogWithAllies()) {
```

`GameLogic` 侧（组合根，唯一构造点 `GameLogic.java:690`）：

```java
this.missionEngine = null;
this.tileMap = new TileMap();
this.tileMap.setMissionLifecycle(GAME_MISSION_LIFECYCLE);
```

回调实现建议放在 `GameLogic` 内，避免在 `game.map` 里留默认实现：

```java
private static final MapMissionLifecycle GAME_MISSION_LIFECYCLE = new GameMapMissionLifecycle();

private static final class GameMapMissionLifecycle implements MapMissionLifecycle {
    @Override
    public void clearMissionEngine() {
        GameEngine.getInstance().missionEngine = null;
    }

    @Override
    public void loadMissionEngine(boolean mapLoadFlags) throws MapLoadException {
        MissionEngine engine = new MissionEngine();
        // 先赋值再 loadMap，保持原顺序：loadMap 抛异常时现场仍是已赋值的半初始化引擎
        GameEngine.getInstance().missionEngine = engine;
        engine.loadMap(mapLoadFlags);
    }

    @Override
    public boolean shouldShareFogWithAllies() {
        MissionEngine engine = GameEngine.getInstance().missionEngine;
        return engine == null || engine.isSkirmishMode() || engine.isShareFogWithAllies();
    }
}
```

用 `GameEngine.getInstance()` 而不是 `GameLogic.this`，是为了让写入目标与原来**逐字节一致**（原来写的就是单例字段）。

### 2.3 初始化顺序对照（必须逐项对齐）

| 阶段 | 现状 | E1 后 | 是否一致 |
| --- | --- | --- | --- |
| `GameLogic` 清空 | `:689 this.missionEngine = null` | 不变 | 是 |
| 构造 `TileMap` | `:690 new TileMap()` | 不变，紧跟一行 `setMissionLifecycle(...)` | 是（新增调用不改变顺序） |
| 地图解析中段清空 | `:1192` 写单例字段 | `:1192` 回调内写同一字段 | 是 |
| `objectsLayer` 赋值 | `:1184` | 不变 | 是 |
| 创建任务引擎 | `:1212` `new MissionEngine()` | 回调内 `new MissionEngine()` | 是 |
| 赋值与加载先后 | 先赋值，后 `loadMap(z)` | 先赋值，后 `loadMap(mapLoadFlags)` | 是（顺序被显式保留） |
| `loadMap` 参数 | `z` = `loadMapFromStream` 的第二个参数 | 原样透传 | 是 |
| 异常传播 | `MapLoadException` 冒泡到 `GameLogic:994` 的 catch | 接口声明 `throws MapLoadException`，同路冒泡 | 是 |
| 自动测试模式 | `GameLogic:997` 转 `RuntimeException` | 不变 | 是 |
| 线程 | 地图加载 IO 线程 | 不变（回调同步执行，不加锁、不切线程） | 是 |
| 存读档字段 | `GameSaver` 只写 `fogEnabled`/`fogPeriodicMaintenanceEnabled`/`fogRenderActive` 与光标块 | 新字段不参与序列化 | 是 |

### 2.4 行为保持边界（不变量清单）

必须满足，评审时逐条对照：

1. `MissionEngine` 的**创建点相对 `objectsLayer` 赋值的先后**不变。
2. `new MissionEngine()` 之后**立即**赋值给 `GameEngine.missionEngine`，然后才 `loadMap`；不得改成“加载成功后再赋值”。
3. `loadMap` 抛异常时，`missionEngine` 保持非 null（与现状一致），且异常类型、消息、抛出位置不变。
4. `clearMissionEngine()` 的调用位置不变（仍在读出 `map_info` 之前），保证该区间内 `missionEngine == null`。
5. 迷雾判定保持短路顺序：先 `isInNetworkOrReplay()`，再查任务引擎；`shouldShareFogWithAllies()` 内部按“null → skirmish → share”顺序求值，等价于原表达式的德摩根展开。
6. 不新增同步、不加 `volatile`、不把回调换成异步——可见性与现状（读 `GameEngine` 公开字段）同级。
7. `TileMap` 的公开构造器与 `loadMap` / `loadMapFromStream` 签名保持不变。

### 2.5 未注入回调时的行为（需要定一个策略）

全仓库 `new TileMap()` 只有 `GameLogic.java:690` 一处（`TileMap.java:749` 是构造器声明），所以“未注入”在正常路径不会发生。两个可选策略：

- **推荐：fail-fast**。在 `loadMapFromStream` 入口校验 `missionLifecycle != null`，否则抛 `IllegalStateException`（消息里写明“必须由 GameLogic 在构造后注入”）。好处是以后有人新增第二个构造点时立刻暴露，不会静默丢任务引擎。
- 备选：`null` 时 `GameEngine.log` 一条警告并跳过任务创建。不会新增崩溃路径，但会把“接线漏了”变成难以发现的行为变化。

### 2.6 备选方案与否决依据（评审要能回答“为什么不那样做”）

| 方案 | 做法 | 结论 |
| --- | --- | --- |
| A. 回调接口 + setter（本文） | 新接口 `MapMissionLifecycle`，`TileMap` 持字段 | **推荐** |
| B. 把创建逻辑收进 `GameEngine` 新方法 | `TileMap` 调 `gameEngine.reloadMissionEngine(z)` | **否决**：`GameEngine` 在 `scripts/gate-regression-classes.txt` 里，金标 `self.methods=832`（`scripts/gate-regression-golden.txt`）。加方法会改方法数 → `gate-regression.py` FAIL，等于顺带改门禁基线 |
| C. 构造器注入 `new TileMap(lifecycle)` | 删 `public TileMap()` | 可行但不推荐：`scripts/api-baseline.txt:9729` 有 `M ... TileMap <init> ()V`，删构造器在 `SEMANTIC=1` 下虽降级为 WARN，但属于公开 API 收缩，和“只加不改”的本批基调冲突 |
| D. 把 `MissionEngine` 下沉到 map 包 | 类迁移 | 否决：`MissionEngine` 是 strict 文件，迁移即改包名/描述符，字节码门禁必挂 |

### 2.7 对 API / strict / 账本 / 基线 / 清单的影响

| 对象 | 影响 | 说明 |
| --- | --- | --- |
| `scripts/api-baseline.txt` | **不改** | 本批不改任何既有签名 |
| `verify-api.sh`（SEMANTIC=1） | 预期 FAIL 0；新增 WARN | `TileMap` 新增 1 个 public setter → “新增非 private 成员” WARN；`GameLogic` 新增私有字段/私有内部类 → INFO |
| 新文件 `MapMissionLifecycle.java` | **不加入** `scripts/rewritten-files.txt` | 现有 202 条清单里 0 个 `.kt`、0 个 `io/github/rwx` 路径，即“新写文件不记账”是既成事实；且 `verify-api.sh` 只对单个新文件运行时会因基线里查不到该类直接 `die`（`classes_checked==0` 分支）。若想纳入，需同时接受“不能单文件调用”这一副作用 |
| `scripts/bytecode-strict-files.txt` | **不改** | 本批不碰 `MissionEngine` 等任何 strict 文件 |
| `verify-bytecode-rewritten.sh` | 无新增差异 | 只校验 strict 清单；`TileMap`/`GameLogic` 不在其中 |
| `scripts/bytecode-baseline.txt` | **不重写** | strict 类零改动 |
| `INHERITED-SYMBOLS.md` | **不加条目** | 该文件“使用说明”明确：fork 自己新写的类不记账；本批无改名、无签名变更 |
| `docs/API-MAP.md` | 不变 | 无 `renamed from` 变化；若顺手改了任何名字，必须重跑 `gen-api-map.py` 并提交文档 |
| 各类 golden | **不重写** | `tests/differential-smoke.golden.txt`、`tests/matches/*.golden.txt` 全部不动 |

### 2.8 验证矩阵

| 顺序 | 命令 | 期望 | 失败含义 |
| ---: | --- | --- | --- |
| 1 | `./gradlew --no-daemon --console=plain -Pkotlin.compiler.execution.strategy=in-process :core:compileJava :desktop:compileKotlin` | BUILD SUCCESSFUL | 接线或泛型写错；`desktop` 也要过，确认 Kotlin 调用点不受影响 |
| 2 | `SEMANTIC=1 bash scripts/verify-api-rewritten.sh` | FAIL 0，仅新增 WARN | 出现 FAIL 说明删了既有成员/降了可见性 |
| 3 | `bash scripts/verify-bytecode-rewritten.sh` | 与改动前完全一致 | 任何变化说明误改了 strict 文件 |
| 4 | `python3 scripts/bytecode-baseline.py --check` | PASS | 同上 |
| 5 | `python3 scripts/gate-regression.py` | `self.*`/`fixture.*` 与金标一致 | 说明碰了 `GameEngine`/`OrderableUnit` 等受监控类 |
| 6 | `python3 scripts/gen-api-map.py --check` | PASS | 说明出现了未记录的改名 |
| 7 | `bash scripts/run-differential-smoke.sh --golden` | 14 个场景与金标一致 | 冒烟只覆盖集合/逻辑类，E1 不应影响；一旦失败说明误伤公共路径 |
| 8 | `MATCH_GOLDEN=1 bash scripts/run-match-differential.sh --golden` | 6 张图（mission1/2/3/6、skirmish_big_island、unit_stress）2400 tick 轨迹一致 | **E1 的核心行为门禁**：任务图会真实走 `loadMap` → 触发器/波次；接线错误会直接崩或哈希漂移 |
| 9 | `MATCH=1 MATCH_TICKS=2400 bash scripts/check.sh` | 与原版逐行一致 | 需要 `ORIG_CLASSES`（当前环境缺） |
| 10 | `HEADLESS=1 bash scripts/check.sh` | 日志一致 | 需要 desktop fat jar；只启动 `GameLogic`，不加载地图 |
| 11 | `./gradlew :desktop:headlessVerification` | PASS | 桌面宿主回归 |
| 12 | 手工 | mission_1 进图看简报/触发器/波次；skirmish 图看迷雾；编辑器区域控制面板正常 | 见表 6 的覆盖缺口 |

回滚判据：第 8 步与第 9 步任一失败即回滚，不进入基线更新；本批不产生基线变更，因此“回滚 = revert 提交”。

### 2.9 回滚

- E1 只有一个提交（见 2.10），`git revert` 即可完整回滚，不涉及数据迁移、存档格式、基线。
- 若拆成两个提交（接口文件 + 接线），回滚只需 revert 接线提交；单独保留接口文件是惰性代码（无人实现、无人调用），不影响编译与门禁，但**不允许**把“只改 `TileMap`、不改 `GameLogic`”的中间态提交上去——那样会因回调缺失导致任务引擎不创建。
- 回滚后必须重跑第 1/2/3/7/8 步，确认门禁回到改动前状态。

### 2.10 子步与提交边界

| 子步 | 内容 | 是否可独立提交 | 门禁 |
| --- | --- | --- | --- |
| E1.0 | 本文档 | 可 | 无 |
| E1.1 | 新增 `game/map/MapMissionLifecycle.java`（无人引用） | 可，惰性 | 编译 + API 门禁 |
| E1.2 | `TileMap` 三处调用点 + 字段/setter + 删 import | **必须与 E1.3 同一提交** | 全套 |
| E1.3 | `GameLogic` 注入与回调实现 | 同上 | 全套 |
| E1.4 | 验证记录写回提交说明（不含基线变更） | 随 E1.2/E1.3 | — |

提交信息模板（沿用仓库习惯）：

```
refactor(core): invert map->mission dependency in TileMap

- add MapMissionLifecycle and inject it from GameLogic
- keep MissionEngine creation point and MapLoadException propagation unchanged
- gates: compile, SEMANTIC API, bytecode strict, gate-regression, smoke, MATCH_GOLDEN
- not verified: MATCH vs original (no ORIG_CLASSES), fog branch (no automated diff)
```

---

## 3. E2：`game.units` → `gameFramework.mission`（建议关闭）

现状只有 `EditorOrBuilder` 的两行 import（`:22` `AreaControlMode`、`:23` `MapPortalMode`），消费点是两个嵌套 DTO：

- `AreaControlMode.EditorZoneProperties`（`AreaControlMode.java:1180`）
- `MapPortalMode.EditorPortalProperties`（`MapPortalMode.java:821`）

关键事实：这两个 DTO 的构造工厂是 `private static fromZone(ControlZone)` / `fromPortal(Portal)`，参数是 mission 包内部类型；`EditorOrBuilder` 只是接住 `MissionEngine.getAreaControlEditorZone(...)` 的返回值，从不直接碰 `ControlZone`/`Portal`。

因此“把 DTO 移到中立包”不是纯搬家：要么把 `ControlZone`/`Portal` 一起迁（mission 内部大改），要么改 `MissionEngine.getAreaControlEditorZone` 的返回类型——**两者都要动 strict 的 `MissionEngine`**，字节码门禁直接 FAIL。

可选但收益很低的另一条路：把 `requestEditAreaZoneDialog` / `requestEditMapPortalDialog`（`EditorOrBuilder:2212`、`:2305`，仅类内两处调用）整段迁到 UI 侧。结果只是把 2 行 `units→mission` 换成 1~2 行 `units→ui`，属于“改证书不改结构”，而且这段代码没有任何自动覆盖。

**建议：本批结案为“已评估、不反转”，在方案 §4.5 表格里把它标为例外并写明 strict 约束。** 若用户坚持要做，单独开一个“编辑器对话框迁移”批，前置条件是先给编辑器加一个最小冒烟（打开区域/传送门面板不崩）。

---

## 4. E3：`game.units` → `game.ai`（推迟）

现状：

- import 3 行 / 2 个文件：`OrderableUnit:5-6`（`AIUnitGroupBase`、`BaseZone`）、`EditorOrBuilder:6`（`AIController`）。
- 真正的耦合是 `OrderableUnit:262-263` 的两个公开字段：

```java
public AIUnitGroupBase aB;
public BaseZone aC;
```

- `.aB/.aC` 引用 **39 处 / 6 个 AI 文件**（`AIController` 16、`AIUnitGroupBase` 9、`BaseZone` 8、`UnitGroup` 3、`RallyGroup` 2、`TransporterGroup` 1），全部写在 AI 侧；`Projectile` 里的 `aB` 是同名布尔字段，不在本条边内。
- `EditorOrBuilder` 另有 17 处 `AIController` 使用（`instanceof`、强转、`new AIController(...)`、`initializeBuildStrategies()`）。

要把这条边反转，最小可行方案是把字段类型换成 `game.units` 里的两个窄接口（例如 `UnitGroupHandle` / `ZoneHandle`），让 `AIUnitGroupBase`、`BaseZone` 实现它们，然后把 AI 侧所有 `aB/aC` 的读写改为接口方法——这会同时改：
1. 两个公开字段的描述符（API 门禁：签名变更，`SEMANTIC=1` 下 WARN，非语义模式 FAIL）；
2. 至少 6 个 AI 文件的读写点；
3. `EditorOrBuilder` 的 AI 分支（要么一起抽接口，要么保留 `AIController` 直接依赖）。

覆盖问题更致命：`MatchDiff.disableAi()`（`tests/MatchDiff.java:92-110`）把 `canBuild`/`enableScouting` 置真，`AIController.updateTeam`（`AIController.java:1246`）随即早退，**AI 决策整体不执行**；金标轨迹里也没有 AI 行为。等于改完只有“能编译”这一层保障。

**建议推迟**，前置条件：先补一个不关 AI 的小地图确定性轨迹（或对 `AIController.updateTeam` 的固定种子快照），再谈反转。

---

## 5. E4：`game.units` → `gameFramework.ui`（推迟）

实测 **28 行 import / 22 个文件**：`GameUI` 11、`TextRenderQueue` 5、`GameInterfaceRenderer` 5、`LagHidingManager` 4、`widgets.{UIEvent, UIEventHandler, MenuDialog}` 3。分布已经不是“少数几个 action 类”，而是覆盖 `actions/*`、`custom/logic/*`、`custom/condition/*`、`custom/hooks/*`、`EditorOrBuilder` 等主干。

反转需要先定义 UI/渲染端口（如 `UnitUiPort`：显示消息、文本队列、延迟隐藏、接口渲染器），再由 UI 侧实现并注入。这本质上是“渲染抽象”批次（批次 42）之后的自然延伸，单独做会与 42 的实现选择冲突。

覆盖问题：无头会话 `HeadlessGameSession.kt:81` 直接 `engine.shouldSkipNextDraw = true`，`GameLogic:1408` 跳过绘制；`MATCH` 只对模拟状态做哈希；`units→ui` 的调用不在任何差分链路里。

**建议推迟到 UI 批次**，并与 `ui→GameEngine`（34 行）一起做，否则只是把耦合换个方向。

---

## 6. 差分覆盖评估（本批的核心风险表）

| 边 | 现有自动覆盖 | 覆盖缺口 | 补强建议 |
| --- | --- | --- | --- |
| `map→mission` | `MATCH_GOLDEN=1` 覆盖 4 张 mission 图 2400 tick（`tests/matches/maps.txt`）；`MATCH=1` 默认地图也是 mission_1；自动测试模式下 `MapLoadException` 会被转成 `RuntimeException`（`GameLogic:997`），接线错误会直接失败 | ① 迷雾共享分支不进状态哈希，`shouldShareFogWithAllies` 写错可能无感；② 无“非 skirmish + 不共享迷雾”的固定场景；③ 本机没有 `ORIG_CLASSES`，只能跑重写版金标 | 手工在带 `fog=los/map` 的 mission 图上对比改动前后迷雾；后续可给 `updateFogVisibilityForTeamsAtWorldPoint` 加纯函数级快照 |
| `units→mission` | 无（只有编译） | 编辑器面板无自动测试 | 先补编辑器打开/关闭冒烟 |
| `units→ai` | 名义上有 MATCH，但 `AIController.updateTeam` 早退（`:1246`） | AI 决策路径完全不执行 | 需“AI 开启 + 固定种子”轨迹 |
| `units→ui` | 无；无头跳过绘制（`HeadlessGameSession.kt:81`） | 渲染/UI 完全不在链路 | 随渲染批次引入命令差分/像素金标 |

补充：`run-differential-smoke.sh` 的 14 个场景是集合与逻辑类（`tests/DifferentialSmoke.java:111` 起），不加载地图，对 E1 不构成覆盖，只能用来证明“没有误伤公共路径”。

---

## 7. 批次顺序与门禁节奏

1. E1.1 新接口（惰性）→ 编译 + API 门禁。
2. E1.2+E1.3 接线（同一提交）→ 第 1~8 步全跑。
3. 环境就绪后补第 9 步（`MATCH=1`，与原版对比）与第 10/11 步。
4. E2 出结论（关闭/另开编辑器批），E3/E4 只更新排期，不动代码。
5. 全部门禁通过后才允许动基线；**本批不产生基线变更**，所以不存在“先写基线再验证”的诱惑。

---

## 8. 需要用户确认的取舍

| # | 取舍 | 推荐 | 影响 |
| ---: | --- | --- | --- |
| 1 | 本批是否只做 E1（`map→mission`） | **是** | 一条边一个提交，符合方案“每反转一条边跑一次完整 MATCH+HEADLESS” |
| 2 | 新接口放 `game.map` 并新增 `public setMissionLifecycle` | **是** | 新增公开 API（WARN 级）；替代方案会撞 `gate-regression` 的 832 方法数 |
| 3 | 新文件是否加入 `rewritten-files.txt` | **不加** | 与现有 202 条清单（0 个新写文件）一致；加了会让单文件 `verify-api.sh` 直接报错 |
| 4 | 未注入回调时的行为 | **fail-fast（`IllegalStateException`）**；备选“警告后跳过” | 影响未来新增构造点的暴露方式 |
| 5 | E2 `units→mission` 是否就此关闭 | **关闭并记为例外** | 真反转必须动 strict 的 `MissionEngine` 签名 |
| 6 | E3/E4 是否确认推迟 | **推迟** | 需要 AI 轨迹/渲染金标作为前置，否则是无覆盖大改 |
| 7 | 是否允许本轮更新任何基线 | **不允许** | 本机缺 JDK 25、原版 classes，`MATCH=1` 无法执行，按规范不能写基线 |

---

## 9. 环境限制与未验证项

- 当前环境**没有 JDK 25**（`java` 不在 PATH，`~/.gradle/jdks` 为空）、没有 Android SDK、没有原版 classes/fat jar。
- 因此本文所有“期望结果”均为**待执行**：编译、API 门禁、字节码门禁、`MATCH_GOLDEN`、`MATCH=1`、`HEADLESS=1`、`headlessVerification` 都未在本机跑过。
- 已确认（静态可复现）：调用点行号、import 数量、引用点数、strict/rewritten 清单归属、`gate-regression` 金标方法数、`MatchDiff` 关 AI 的机制、无头跳过绘制、`GameSaver` 只序列化显式字段。
- 需要环境就绪后确认：`MissionEngine.loadMap` 在本批改动前后是否产生完全相同的日志与状态哈希；迷雾共享分支的手工对比结果。

---

## 附录 A：命令清单

```bash
# 编译
./gradlew --no-daemon --console=plain \
  -Pkotlin.compiler.execution.strategy=in-process :core:compileJava :desktop:compileKotlin

# 门禁
SEMANTIC=1 bash scripts/verify-api-rewritten.sh
bash scripts/verify-bytecode-rewritten.sh
python3 scripts/bytecode-baseline.py --check
python3 scripts/gate-regression.py
python3 scripts/gen-api-map.py --check

# 差分
bash scripts/run-differential-smoke.sh --golden
MATCH_GOLDEN=1 bash scripts/run-match-differential.sh --golden
MATCH=1 MATCH_TICKS=2400 bash scripts/check.sh      # 需要 ORIG_CLASSES
HEADLESS=1 bash scripts/check.sh                    # 需要 desktop fat jar

# 一键
bash scripts/gates-all.sh quick    # 迭代
bash scripts/gates-all.sh full     # 收尾（含原版对照、金标、存档语料）
```
