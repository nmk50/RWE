# 批次 44 施工说明：逐边反转反向依赖（v2，含 AI/UI 新门禁）

> 对应 [core-refactor-plan.md](core-refactor-plan.md) §4.5。本文只给施工说明，不含代码改动。
> v1 基于本分支 `main`；v2 按质量门禁分支 `trae/agent-5f1a077991f478d2` @ `1a2e01c` 复核。
> E1 的行号已在该提交上逐条复验一致（`TileMap:19/1057/1184/1192/1212-1213/1415/1424`、`GameLogic:689/690/700/702/994/997`）。

## 0. 结论先行

| 边 | 实测规模 | 新门禁后的结论 | 本批处置 |
| --- | --- | --- | --- |
| `game.map` → `mission` | 1 行 import / 1 文件 | 覆盖未变，方案不变 | **施工（E1）** |
| `game.units` → `ui` | 28 行 / 22 文件 | UI 金标能守住“图标分支 + 指令栏文本 + 菜单/暂停/小地图”，但守不住 tooltip 真实输入、购买价格文本、LagHiding 网络分支 | **拆成 5 个子边（E4.1–E4.5），本批只做 E4.1 之外的排序，不动代码** |
| `game.units` → `ai` | 3 行 import / 2 文件，39 处 `aB/aC` + 17 处 `AIController` | AI 金标补上了**行为**覆盖，但 `AIController` 在 strict 清单里，**门禁仍不允许改**；且 `aB` 编组路径没有被金标证明覆盖 | **仍推迟（E3），需用户决定是否 de-strict** |
| `game.units` → `mission` | 2 行 / 1 文件 | class-map 让“搬 DTO”在技术上可行，但收益仍是 2 行 import | **维持结案（E2）** |

一句话：**新门禁解决的是“改坏了能不能发现”，没有解决“改的时候门禁让不让改”。**
E3 的阻塞点从“没有行为覆盖”变成了“strict 字节码契约”，这是本 v2 最重要的判断。

---

## 1. 新门禁事实核对（以 `1a2e01c` 为准）

### 1.1 接入方式

- `scripts/check.sh` 新增两个开关：
  - `AI_DECISIONS=1` → `scripts/run-ai-diff.sh --golden`
  - `UI_RENDER=1` → `scripts/run-ui-render-diff.sh --golden`
  两者都需要 `desktop/build/match-runtime-classpath.txt`；缺失时脚本自动先跑 `:desktop:writeMatchRuntimeClasspath`。
- `scripts/gates-all.sh full` 已默认带 `AI_DECISIONS=1 UI_RENDER=1`；`quick`/`push` **不带**。
- `check.sh` 同时新增：编译 `:core:testClasses`、`verify-api.sh --removals`（公开类删除 allowlist 审计）、`run-network-loopback.sh`（固定跑）。
- 新机制（与反转直接相关）：
  - `scripts/bytecode-class-map.txt`：strict 类换包时，按“旧 FQCN → 新 FQCN”到原版 classes 找类，并把原版归一化文本里**指向旧 FQCN 的类型引用**改写成新名再比对；`invokestatic Owner.method` 这类方法所属类引用也在改写范围内（`bytecode-diff.sh` 的 `old(?=[;.\s]|$)` 重写）。已有两条先例：`SafFileLoader`、`PathEngine`——后者正是“被移动的类型出现在 strict 类方法体/字段描述符里”的场景，说明 E4.1 这种迁移已被验证可行。
  - `scripts/bytecode-removals.txt`、`scripts/api-removals.txt`：删除类/文件的可审计 allowlist；条目失效（文件还在）会 FAIL。
- 清单现状：`rewritten-files.txt` 199 条、`bytecode-strict-files.txt` 69 条、class-map 2 条。

### 1.2 `AI_DECISIONS`（`tests/AiDiff.java`）

| 项 | 实测 |
| --- | --- |
| 场景 | `tests/ai/scenarios.txt` 只有 1 条：`skirmish_big_island` / `[p2]Big Island (2p).tmx` / 3000 tick / seed 24301 / 起始资金 20000 |
| 金标 | `tests/ai/skirmish_big_island.golden.txt`，末行 `AI_OK ticks=3000 samples=50 aiTeams=7 activeAiTeams=7 strategyNodes=24 decisions=10` |
| 采样 | 每 60 tick：队伍 `credits/unitCount/buildingCount/unitProductionTimer/strategyNodes/activeStrategies/isReadyForAttack/enableScouting/canBuild/mapSeed`、命令与 ActionId 直方图；每单位 `unitCounter/type/pos/hp/buildProgress/waypoint 命令/actionId/waypointCount`；全部排序后取 SHA-256 |
| 确定性 | 关异步寻路；固定 `Utility.a`、`Math.random` 底层 `Random`（Unsafe 替换）；脚本加 `-XX:+UnlockExperimentalVMOptions -XX:hashCode=2` 固定身份哈希 |
| 自证 | `AI_OK` 要求 `activeAiTeams>0` 且 `decisions>0`；`AI_DIFF_CONTROL=1` 复现旧行为（0 决策） |
| 覆盖不到 | 只有 1 张图；末帧 `commands={none=7}`、`decisions=10`，说明**没有出现攻击/运输类的 waypoint 命令**，`aB`（`AIUnitGroupBase` 编组）路径未被金标证明执行 |

### 1.3 `UI_RENDER`（`tests/UiRenderDiff.java`）

| 项 | 实测 |
| --- | --- |
| 场景 | 地图同上，冻结 AI（`canBuild/enableScouting=true`），推进 30 tick，选中最多 3 个玩家单位 |
| 入口 | `GameLogic.drawUI`、`GameUI.handleTouchGestures`、`GameUI.drawStyledButtonBackground/drawTopBarBackground/drawTooltipInset/drawMultilineText`、`GameInterfaceRenderer.drawUnitCommands/drawPauseOverlay` |
| 金标 | `tests/ui/ui-command.golden.txt` 286 行：hud 153 / menu-shapes 10 / menu-text 11 / unit-commands ≈100 / pause-overlay 3；`tests/ui/ui-frame.golden.txt` 2 行无文字像素哈希（menu-shapes、pause-overlay） |
| 能抓到什么 | 指令栏出现真实动作名（如 `"Patrol Area"`）与图标绘制；`drawUnitCommands` 内部直接读 `GameUI.showModernActionIcons`，因此“现代图标分支”被覆盖；描边 1.0→1.5 这类参数变化会命中命令/像素金标 |
| 覆盖不到 | 需要真实输入的 tooltip；购买/价格文本路径；`LagHidingManager` 的网络快照分支（非网络局直接回退）；Compose 模块、桌面 Slick/Swing、Android UI；`unit_stress_test`（`new Random()` 不稳定）；依赖宿主字体的度量命令被标 `sensitive`，**不写入金标** |

### 1.4 strict 归属（决定“能不能改”）

| 文件 | strict | 说明 |
| --- | --- | --- |
| `MissionEngine` | 是 | E1/E2 都不能改它的签名 |
| `AIController` | **是** | E3 的硬阻塞：字段类型变化会把 `invokevirtual` 变 `invokeinterface`、并引入 `checkcast`，这不是 FQCN 改名，class-map 救不了 |
| `GameUI` | **是** | E4 不能给 `GameUI` 加方法/改签名；只能“读它的静态成员”或“用适配器包一层” |
| `CustomAction`、`ConfigurableCustomAction`、`UnitInfoAction` | 是 | E4.1 只改类型引用（class-map 可保）；E4.3 改方法所属类就会 DIFF，需要 allowlist |
| `TileMap`、`GameLogic`、`GameEngine`、`OrderableUnit`、`EditorOrBuilder`、`BaseZone` | 否 | 方法体可改；`GameEngine` 仍受 gate-regression 金标约束（见 3.2） |

---

## 2. E1：`game.map` → `mission`（本批唯一施工项，结论不变）

### 2.1 三处调用点

| 位置 | 现状 | 语义 |
| --- | --- | --- |
| `TileMap.java:19` | `import ...mission.MissionEngine;` | 唯一 import |
| `:1192` | `gameEngine.missionEngine = null;` | 解析中段清空 |
| `:1212-1213` | `gameEngine.missionEngine = new MissionEngine();`<br>`gameEngine.missionEngine.loadMap(z);` | **先赋值再加载** |
| `:1415/:1424` | 局部 `MissionEngine` + `!= null && !isSkirmishMode() && !isShareFogWithAllies()` | 迷雾共享判定 |

进入路径 `TileMap.loadMap(String,boolean):999` → `loadMapFromStream(InputStream,boolean):1057`；`:1184` 先赋 `objectsLayer`，`:1212` 才建任务引擎，而 `MissionEngine.loadMap:429` 要读 `GameEngine.tileMap.objectsLayer`。

### 2.2 目标形态（与 v1 相同）

新增同包接口 `com.corrodinggames.rts.game.map.MapMissionLifecycle`：

```java
public interface MapMissionLifecycle {
    void clearMissionEngine();
    void loadMissionEngine(boolean mapLoadFlags) throws MapLoadException;
    boolean shouldShareFogWithAllies();
}
```

`TileMap`：加私有字段 + `public void setMissionLifecycle(MapMissionLifecycle)`（必须在 `loadMap` 前调用），三处调用点改为回调，删掉 `MissionEngine` import。
`GameLogic`：`new TileMap()` 后一行 `setMissionLifecycle(GAME_MISSION_LIFECYCLE)`；实现放在 `GameLogic` 的私有静态内部类里，内部仍写 `GameEngine.getInstance().missionEngine`，并保持**先赋值再 `loadMap`**。

### 2.3 行为不变量

1. 创建点相对 `objectsLayer` 赋值的先后不变；
2. `new MissionEngine()` 后立即赋值，再 `loadMap`；
3. `loadMap` 抛 `MapLoadException` 时现场保持非 null，异常类型/消息不变，仍冒到 `GameLogic:994`，自动测试模式仍在 `:997` 转 `RuntimeException`；
4. `clearMissionEngine()` 位置不变；
5. 迷雾判定短路顺序不变（`isInNetworkOrReplay()` 先求值；`shouldShareFogWithAllies()` 内部按 null → skirmish → share 求值，是原表达式的德摩根展开）；
6. 不加同步、不切线程；`MissionEngine` 一行不改；
7. `TileMap` 的公开构造器与两个 `loadMap` 签名不变。

### 2.4 未注入回调

全仓库只有 `GameLogic:690` 一处 `new TileMap()`。推荐在 `loadMapFromStream` 入口 fail-fast（`IllegalStateException`），备选是警告后跳过任务创建。

### 2.5 门禁影响

- API：`TileMap` 新增 1 个 public setter → WARN；新接口文件**不加** `rewritten-files.txt`（该清单 199 条里 0 个新写文件；单文件跑 `verify-api.sh` 会因基线查不到类直接 `die`）。
- strict/字节码：不碰任何 strict 文件，`bytecode-baseline.py --check` 不变。
- 账本：新类不记 `INHERITED-SYMBOLS.md`。
- 基线/golden：全部不动。

### 2.6 验证

1. `./gradlew ... :core:compileJava :core:testClasses :desktop:compileKotlin`
2. `SEMANTIC=1 bash scripts/verify-api-rewritten.sh`（FAIL 0）
3. `bash scripts/verify-api.sh --removals`（本批无删除，应 PASS）
4. `bash scripts/verify-bytecode-rewritten.sh`（与改动前一致）
5. `python3 scripts/bytecode-baseline.py --check`、`python3 scripts/gate-regression.py`、`python3 scripts/gen-api-map.py --check`
6. `bash scripts/run-differential-smoke.sh --golden`
7. `MATCH_GOLDEN=1 bash scripts/run-match-differential.sh --golden`（4 张 mission 图是 E1 的核心行为门禁）
8. `AI_DECISIONS=1 UI_RENDER=1 bash scripts/check.sh`（**新增必跑**，证明没有误伤 AI/UI）
9. `MATCH=1 MATCH_TICKS=2400`（需原版 classes）、`HEADLESS=1`、`./gradlew :desktop:headlessVerification`
10. 手工：mission_1 简报/触发器/波次；skirmish 迷雾；带 `fog=los/map` 的图对比迷雾共享

回滚：E1.1（新接口）可单独提交且惰性；E1.2（`TileMap`）+ E1.3（`GameLogic`）必须同一提交，`git revert` 即回滚。

---

## 3. E3：`game.units` → `game.ai` 重新评估

### 3.1 新门禁带来的变化

- **行为覆盖从 0 变成“有条件覆盖”**：`AiDiff` 真正执行 `AIController.updateTeam`（`canBuild/enableScouting=false`），金标自证 `activeAiTeams=7 / decisions=10`，对照实验 0 决策。`aC`（`BaseZone`）由建基地/扩点决策驱动，大概率被执行。
- **门禁覆盖仍不足**：只有 1 张图；末帧命令直方图 `{none=7}` 说明没有攻击/运输命令，`aB`（`AIUnitGroupBase` 编组）路径无法证明被执行。
- **但真正的阻塞换成了 strict**：`AIController` 在 `bytecode-strict-files.txt` 里。E3 必然要改它（16 处 `aB/aC` 读写），字段类型由类换成接口会把 `invokevirtual` 变成 `invokeinterface` 并插入 `checkcast`——这是指令级变化，`bytecode-class-map` 只对齐类型名，不放行指令变化，所以会 DIFF → FAIL。

### 3.2 四条路线（A–D）

| 路线 | 做法 | 代价 | 结论 |
| --- | --- | --- | --- |
| A. de-strict `AIController` | 从 strict 清单移除该文件，`bytecode-baseline.py --write` 重记基线，账本写明“AI 行为改由 AI 金标守住” | 失去与原版的逐方法等价保证；CI 基线变更必须走“先原版差分 + MATCH 通过，再写基线”的顺序 | **需用户批准** |
| B. 不动 `AIController` 只抽接口 | `OrderableUnit.aB/aC` 换成窄接口，AI 侧全部强转 | 强转/接口调用就发生在 `AIController` 里 → 仍然 DIFF；不成立 | **否决** |
| C. 类迁移（把 `BaseZone`/`AIUnitGroupBase` 搬出 `game.ai`） | 靠 class-map 保住 strict | `BaseZone` 直接引用 `AIController` 与 `RallyGroup`（构造参数、静态调用），搬出去会把 `game.ai` 的依赖带到新包，边没断 | **否决** |
| D. 保持推迟 | 只更新排期 | 无 | **推荐** |

补充数据：`AIController` 2352 行；`.aB/.aC` 39 处分布在 6 个 AI 文件（`AIController` 16、`AIUnitGroupBase` 9、`BaseZone` 8、`UnitGroup` 3、`RallyGroup` 2、`TransporterGroup` 1）；`EditorOrBuilder` 另有 17 处 `AIController` 使用（`instanceof`、强转、`new AIController`、`initializeBuildStrategies`）。

### 3.3 若批准 A 路线，怎么拆

- **E3.1（`aC`/`BaseZone`）**：在 `game.units` 定义 `UnitZoneHandle`（AI 需要的少量查询），`BaseZone` 实现；`OrderableUnit.aC` 改接口；`AIController` 的 8 处读写改接口调用。覆盖：AI 金标的建基地/扩点决策可守。
- **E3.2（`aB`/编组）**：同理抽 `UnitGroupHandle`；`UnitGroup`/`RallyGroup`/`TransporterGroup`/`AIUnitGroupBase` 实现。**前置条件**：AI 金标必须先能证明编组被执行（见 3.4）。
- **E3.3（`EditorOrBuilder` 的 17 处）**：把“创建 AI 队伍”移到 `game` 包的工厂（`GameLogic:676` 已有 `new AIController` 先例，`game → ai` 边原本就存在）；但 `instanceof AIController` 的 UI 展示逻辑需要一个“AI 队伍视图”抽象，属于编辑器批，单独排。

### 3.4 E3 的前置补强（建议交给质量门禁工程师）

1. AI 场景从 1 张扩到至少 2 张，其中一张能在 3000 tick 内产生攻击/运输命令（末帧 `commands` 出现 `attack`/`move`/`load` 之类）。
2. 或在 `AiDiff.snapshot` 里增加 `groups=`（`aB` 非空单位数）与 `zones=`（`aC` 非空单位数）两列并写入金标；当前两者不可见，等于“不知道有没有跑到”。
3. 把 `decisions` 的下界写进断言（现在只要求 `>0`，10 次决策对编组路径几乎没有代表性）。

---

## 4. E4：`game.units` → `ui` 重新评估

### 4.1 拆边（28 行 import 的真实构成）

| 子边 | 调用点 | 文件 | 性质 | 能否不动 strict |
| --- | ---: | ---: | --- | --- |
| E4.1 `LagHidingManager`/`UnitSnapshot` | ~10 | 4（`UnitPrice`、`CustomAction`、`ConfigurableCustomAction`、`AttachmentManagerHook`） | **不是 UI**：网络局单位快照存储，放错包 | 能（class-map 保 `CustomAction`/`ConfigurableCustomAction`/`GameUI`） |
| E4.2 `GameUI` 静态标志/通知 | 11（`showModernActionIcons`）+ 1（`showModernSidebar`）+ 4（`notifySelectionChanged`） | 11 | UI 配置读取 + 选择变更通知 | 能（`GameUI` 不改，只读） |
| E4.3 文本辅助 | `isUnitOnScreen` 1 + `clearMessageIfSame` 4 | 5 | 纯字符串格式化 + 一处读 `gameUI.selectedUnitsList` | 部分：`CustomAction`/`UnitInfoAction` 是 strict，改方法所属类需 allowlist |
| E4.4 `TextRenderQueue` | 类型出现在 8 个公开方法签名（另有 2 处私有重载）+ 2 处 `new TextRenderQueue()` | 5 | 文本/元素缓冲，UI 构造后传给单位动作 | 能（改签名，非 strict），但与渲染批次 42 重叠 |
| E4.5 `MenuDialog`/`UIEvent`/`UIEventHandler` | 1 段确认弹窗 | 1（`EditorOrBuilder`） | 编辑器对话框 | 能（端口化），但属编辑器批 |

### 4.2 E4.1：`LagHidingManager` + `UnitSnapshot` 迁移（推荐先做）

事实：`LagHidingManager` 只有 134 行，内容是“单位快照 + 资源/逻辑布尔回退”，**与 UI 无关**；`addResources/removeResources` 在非网络局直接 `return`，`canAfford/readLogicBoolean` 在无快照时回退到直读，因此 AI 金标覆盖的是回退分支，网络快照分支不被 AI/UI 门禁覆盖（但迁移不改方法体，风险在“改错引用”而不是“改错逻辑”）。

做法：

1. 目标包二选一（需用户确认）：`com.corrodinggames.rts.gameFramework.network`（语义最贴近网络滞后，且 `units→network` 边已存在）或 `com.corrodinggames.rts.gameFramework.utility`（改动面更小）。
2. 源文件只改 `package` 行；4 个 units 文件、`Command`、`GameUI` 改 import/限定名。
3. `scripts/bytecode-class-map.txt` 追加两行（旧 ui FQCN → 新 FQCN），让 strict 的 `CustomAction`、`ConfigurableCustomAction`、`GameUI` 的方法体按改名后仍逐指令一致。
4. `INHERITED-SYMBOLS.md` 第一节补一行“包名迁移”（这是原版同符号换包，属于应记账的情形）。
5. 若 `UnitSnapshot` 有嵌套类，按 `$Inner` 各登记一行。

验证：compile → `SEMANTIC=1 verify-api-rewritten.sh`（`LagHidingManager` 不在 rewritten 清单则不受成员检查；若加入清单，成员不变 → 无 FAIL）→ `verify-bytecode-rewritten.sh` 应打印“类映射引用归一化：N 处”且 0 DIFF → `AI_DECISIONS=1` / `UI_RENDER=1` / `MATCH_GOLDEN=1` 三条金标全等 → `SAVE_CORPUS=1`（快照不入存档，仅确认无附带影响）。

行为边界：静态 `snapshots`/`placeholderUnit` 仍是类级状态，迁移不重置；方法体一行不改；`clearSnapshots` 调用点不变。
回滚：单文件级 revert（package 行 + import + class-map 两行）。

### 4.3 E4.2 + E4.3：`GameUI` 静态端口与文本辅助（推荐第二步）

新增 `com.corrodinggames.rts.game.units.ui.UnitUiPort`：

```java
public interface UnitUiPort {
    boolean showModernActionIcons();
    boolean showModernSidebar();
    void notifySelectionChanged();
    String describeUnitOnScreen(AbstractUnitAction action, boolean newLine);
    void confirmDialog(String title, String message, Runnable onAccept);
}
```

- 适配器 `com.corrodinggames.rts.gameFramework.ui.GameUiPort`（非 strict）逐个转调原有静态方法；**`GameUI` 一行不改**。
- 注入方式：`GameEngine` 增加一个 **public 字段** `unitUiPort`（非 strict）。注意：`GameEngine` 在 `gate-regression-classes.txt` 的固定类集合里，金标 `self.methods=832`——**加方法会挂，加字段不会**（字段只比较“差异数”，自比恒 0；方法数会变）。所以只能用字段，不能加 getter。
- 单位侧 11 个文件改为 `GameEngine.getInstance().unitUiPort.showModernActionIcons()` 等。
- E4.3 的两项可以并入本步或单独一步：`isUnitOnScreen` 走端口；`clearMessageIfSame` 移到 `game.units` 的新格式化类。**只改非 strict 的 3 处**（`AbstractUnitAction`/`PlaceBuildingAction`/`QueueUnitAction`），`CustomAction`/`UnitInfoAction` 暂留（要改就得给 `bytecode-allowlist.txt` 加方法级条目，按实际方法数 1~3 条，理由写“纯搬家、方法体逐行相同”）。

覆盖判断：
- 能守住：`showModernActionIcons` 直接决定 `drawUnitCommands` 的图标分支 → `unit-commands` 场景 100 行金标；`notifySelectionChanged` 影响 HUD 选中态 → `hud` 场景。
- 守不住：`confirmDialog`（编辑器弹窗，金标不打开）；`clearMessageIfSame` 的真实文案（tooltip 需要真实输入）→ 建议补一个“动作描述纯文本金标”（不渲染，只比较字符串），或人工对比。

### 4.4 E4.4：`TextRenderQueue` 抽象（推迟到渲染批）

5 个文件在**公开方法签名**里用它（`renderDisplayText`、`onPurchase`、`renderPriceText*`、`renderText`），其中 `StoredResources:512`、`UnitPrice:615` 还会 `new TextRenderQueue()` 来拼字符串。要反转需要：`UnitTextSink` 接口（约 6 个方法：`addText`/`addColoredTextWithColor`/`trimLastTextSuffix`/`getText`/`currentPaint` 等）+ 工厂方法 `newTextQueue()`，`TextRenderQueue` 实现该接口。
`TextRenderQueue` 自身依赖 `TextRenderLayout/TextRenderer/ColoredTextRenderer/TextureRenderer/RenderElement`，整栈迁移与批次 42（渲染抽象）冲突，**建议随 42 一起做**，E4 只留 TODO 记录。

覆盖：`unit-commands` 金标里有动作名文本，但**购买价格路径**（`GameUI:4205` 的 `renderDisplayText`）在无输入时不一定执行；需人工或补场景。

### 4.5 E4.5：`MenuDialog`（推迟到编辑器批）

`EditorOrBuilder:795` 起的确认弹窗用 `MenuDialog.create(...).addButton(..., UIEventHandler)`。端口化需要单位侧的回调接口 + 适配器；同文件还有 `AreaControlMode`/`MapPortalMode` 两个 DTO（E2）。**建议与编辑器批一起做**，避免两次改同一个文件。

---

## 5. 覆盖矩阵（v2）

| 边 | 新门禁能守住 | 仍守不住 | 结论 |
| --- | --- | --- | --- |
| `map→mission` | 4 张 mission 图的 MATCH 金标；`MapLoadException` 在自动测试模式直接崩 | 迷雾共享分支不进哈希；无“非 skirmish + 不共享迷雾”场景 | E1 可施工 |
| `units→ai` | `updateTeam` 真执行；队伍资源/策略节点/命令直方图；身份哈希固定后跨进程可复现 | `aB` 编组路径未证明；只有 1 张图；strict 拦截 | 推迟，先补场景 + 决定 de-strict |
| `units→ui` | 指令栏图标分支与真实动作名、菜单控件、暂停浮层、小地图、无文字像素哈希 | tooltip 真实输入、购买价格文本、LagHiding 网络分支、Compose/Slick/Swing/Android、`unit_stress` | 拆 5 子边，逐步做 |
| `units→mission` | 无 | 编辑器面板无测试 | 结案 |

---

## 6. 子批顺序与门禁节奏

| 顺序 | 子批 | 内容 | 前置 | 每批必跑 |
| ---: | --- | --- | --- | --- |
| 1 | **44.1** | E1 `map→mission` | 无 | 第 2.6 节 1–10 |
| 2 | 45.1 | E4.1 `LagHidingManager` 迁移 | 确认目标包 | 2.6 的 1–8 + `SAVE_CORPUS=1` |
| 3 | 45.2 | E4.2 `UnitUiPort`（标志/通知） | 确认 `GameEngine` 加字段 | 同上 + 手工编辑器弹窗 |
| 4 | 45.3 | E4.3 `isUnitOnScreen` + 3 处格式化 | 45.2 | 同上 + 动作描述文本对比 |
| 5 | 46.1 | E3.1 `aC`/`BaseZone` | **用户批准 de-strict + AI 场景补强** | 全部 + `AI_DIFF_CONTROL` 对照 |
| 6 | 46.2 | E3.2 `aB`/编组 + E3.3 编辑器 | 46.1 + 编组场景 | 同上 |
| 7 | 47 | E4.4 文本队列、E4.5 弹窗 | 渲染批 42 / 编辑器批 | 同上 |

节奏要求：
- 新门禁默认关闭，`check.sh` 不落开关就等于没跑。**反转批次一律显式 `AI_DECISIONS=1 UI_RENDER=1`**，或直接用 `gates-all full`。
- 每个子批一个提交，回滚边界 = 该提交；E1 的 `TileMap`+`GameLogic` 必须同提交。
- 任何基线（`bytecode-baseline.txt`、`api-baseline.txt`、`tests/ai|ui|matches/*.golden.txt`）都不在子批内改；只有 de-strict（E3）才涉及基线，且必须先过原版差分 + `MATCH=1`。

---

## 7. 对 API / strict / 账本 / 基线的影响（汇总）

| 对象 | E1 | E4.1 | E4.2/E4.3 | E3（若做） |
| --- | --- | --- | --- | --- |
| `api-baseline.txt` | 不改 | 不改 | 不改（新增接口/字段是 WARN） | 不改 |
| `verify-api.sh` | 1 个新增 public 方法 WARN | 无 | 新增 public 字段/接口 WARN | 字段签名变更 → WARN（SEMANTIC） |
| `bytecode-strict-files.txt` | 不改 | 不改（靠 class-map） | 不改（`clearMessageIfSame` 若动 strict 则用 allowlist） | **移除 `AIController`** |
| `bytecode-baseline.txt` | 不改 | 不改 | 不改 | **需 `--write`** |
| `bytecode-class-map.txt` | 不加 | **+2 行** | 不加 | 不加（不能靠映射绕过指令变化） |
| `bytecode-allowlist.txt` | 不加 | 不加 | 视是否改 strict 两个文件 | 不加 |
| `rewritten-files.txt` | 新接口不入清单 | 迁移后路径需同步（若原在清单） | 新接口不入清单 | `OrderableUnit` 已在 |
| `INHERITED-SYMBOLS.md` | 不记（新类） | **记 1 行包迁移** | 不记 | 记字段类型变更 |
| golden / 基线 | 不动 | 不动 | 不动 | AI 金标需先补强 |
| `gate-regression` | 不碰 11 个固定类 | 不碰 | **`GameEngine` 只能加字段，不能加方法** | 不碰 |

---

## 8. 需要用户确认的取舍

| # | 取舍 | 推荐 | 影响 |
| ---: | --- | --- | --- |
| 1 | 本批是否只施工 E1 | **是** | 保持“一边一提交、一次完整门禁” |
| 2 | E3 是否 de-strict `AIController` | **否，继续推迟** | 同意则失去该类的原版字节码等价保证，改由 AI 金标接管，并要重记基线 |
| 3 | 若同意 de-strict，是否先补 AI 场景/加 `groups=`、`zones=` 列 | **必须先补** | 否则 `aB` 编组路径无覆盖 |
| 4 | E4.1 目标包：`network` 还是 `utility` | **`network`**（语义准；`units→network` 已存在） | 与批次 41 的网络服务改动同包，注意冲突 |
| 5 | E4.2 是否允许在 `GameEngine` 加 public 字段 | **允许** | 加方法会破坏 `self.methods=832` 金标 |
| 6 | E4.3 是否给 strict 的 `CustomAction`/`UnitInfoAction` 加 allowlist | **暂不加，先做非 strict 3 处** | 不加则 `units→ui` 边还剩 2 个文件 |
| 7 | E4.4/E4.5 是否并入渲染批/编辑器批 | **是** | 避免与批次 42 的文本栈方案打架 |
| 8 | 本批是否更新任何基线 | **否** | 本机仍缺 JDK 25 与原版 classes |
| 9 | 文档与分支如何合并 | 需先决定 | 门禁分支 `1a2e01c` 上**没有** `docs/core-*.md` 系列（相对本分支是被删除状态），施工前要把方案文档补回该分支，否则施工说明与代码不在同一分支 |

---

## 9. 环境限制与未验证项

- 本机仍无 JDK 25、无 Android SDK、无原版 classes/fat jar，所有编译/门禁/金标均**未在本机执行**。
- 新门禁的额外前置：`desktop/build/match-runtime-classpath.txt`（`check.sh` 会自动生成）、桌面包的 Skia 版本；`ui-frame.golden.txt` 的无文字像素哈希与 Skia 版本绑定，换环境可能出现“非行为性”不一致。
- `AiDiff` 依赖 `-XX:hashCode=2` 与 Unsafe 替换 `Math.random` 底层 `Random`；脚本已带参数，但换 JVM 版本需复核。
- 已确认（静态）：两处调用点/import 数、strict 归属、class-map 改写范围（含 `invokestatic Owner` 形式）、PathEngine/SafFileLoader 两条迁移先例、AI/UI 金标内容与断言、`GameEngine` 方法数与 gate-regression 的关系。
- 待环境就绪验证：E1 前后 mission 图的哈希一致性；E4.1 迁移后 strict 门禁的“类映射引用归一化”计数；E4.2 端口化后 UI 金标是否逐行不变；E3 若 de-strict，`AI_DECISIONS` 能否守住 `aC`。

---

## 附录：命令

```bash
# 编译（新门禁要求 testClasses）
./gradlew --no-daemon --console=plain \
  -Pkotlin.compiler.execution.strategy=in-process \
  :core:compileJava :core:testClasses :desktop:compileKotlin

# 门禁
SEMANTIC=1 bash scripts/verify-api-rewritten.sh
bash scripts/verify-api.sh --removals
bash scripts/verify-bytecode-rewritten.sh
python3 scripts/bytecode-baseline.py --check
python3 scripts/gate-regression.py
python3 scripts/gen-api-map.py --check

# 差分与金标
bash scripts/run-differential-smoke.sh --golden
bash scripts/run-network-loopback.sh
AI_DECISIONS=1 bash scripts/run-ai-diff.sh --golden
AI_DIFF_CONTROL=1 bash scripts/run-ai-diff.sh          # 对照：应 0 决策
UI_RENDER=1 bash scripts/run-ui-render-diff.sh --golden
MATCH_GOLDEN=1 bash scripts/run-match-differential.sh --golden
MATCH=1 MATCH_TICKS=2400 bash scripts/check.sh         # 需 ORIG_CLASSES
HEADLESS=1 bash scripts/check.sh

# 一键
bash scripts/gates-all.sh quick    # 不含 AI/UI，反转批次不建议单独用
bash scripts/gates-all.sh full     # 含 AI_DECISIONS=1 UI_RENDER=1
```
