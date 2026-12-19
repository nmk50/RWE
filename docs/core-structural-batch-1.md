# core 结构批次 S1 施工说明

> 定位：把原方案「批次 43」里风险最低、扇出最小的结构动作拆成可独立提交的施工单。
> 基线：`dae786c`。本文件只描述施工，不改代码。
> 前置：当前沙箱没有 JDK 25，也未配置原版 classes；下列命令在环境就绪后执行。
> 总方案见 [core-refactor-plan.md](core-refactor-plan.md)。

**涉及的主要文件**

- [PathEngine.java](../core/src/main/java/com/corrodinggames/rts/gameFramework/path/PathEngine.java)
- [CustomUnitDecalRenderer.java](../core/src/main/java/com/corrodinggames/rts/game/units/custom/hooks/CustomUnitDecalRenderer.java)
- [SafFileLoader.java](../core/src/main/java/com/corrodinggames/rts/gameFramework/utility/saf/SafFileLoader.java)
- [DebugGameOutputStream.java](../core/src/main/java/com/corrodinggames/rts/gameFramework/network/debug/DebugGameOutputStream.java)
- [Ladybug.java](../core/src/main/java/com/corrodinggames/rts/game/units/bug/Ladybug.java)
- [rewritten-files.txt](../scripts/rewritten-files.txt) / [api-baseline.txt](../scripts/api-baseline.txt)

---

## 0. 本批做什么、不做什么

### 0.1 做

| 子项 | 类型 | 包/类 | 风险 | 差分覆盖 |
| --- | --- | --- | --- | --- |
| S1.1 | 包归位 | `game.units.g` → `game.units.effects` | 低 | 编译 + 整局（效果是否出现取决于地图） |
| S1.2 | 包合并（API 影响） | `gameFramework.path.PathEngine` → `pathfinding` | 中 | 寻路/整局（强） |
| S1.3 | 包归位 | `utility.saf.SafFileLoader` → `gameFramework.file` | 低 | 无头/存档/文件路径 |
| S1.4 | 包归位 | `network.debug.DebugGameOutputStream` → `network` | 低 | 编译/无头（弱） |
| S1.5 | 包归位 | `units.bug.Ladybug` → `units.land` | 低 | 编译/整局（弱） |
| S1.6 | 拆分数据与逻辑 | `CustomUnitDecalRenderer` 解析段 → `DecalDefinitionParser` | 低–中 | 配置差分/整局（强） |
| S1.7 | 收窄可见性（可选） | `CustomUnitDecalRenderer` 4 个 scratch 字段 | 低 | 编译/整局（弱） |

**建议拆成两个可独立取舍的子批：**

- **S1-A 安全子批**：S1.1、S1.3、S1.4、S1.5、S1.6、S1.7。
- **S1-B API 子批**：S1.2。它会让 `GameEngine.pathfindingEngine` 的字段描述符变化，
  单独提交、单独评估；不通过就整条回退，不影响 S1-A。

### 0.2 不做（附原因）

| 候选 | 不做原因 |
| --- | --- |
| `debug/test` 移出 main | `tests/HeadlessBoot.java` 直接 import 这 5 个测试类，移走要改无头差分 classpath 并处理原版 classes 中的同名类，属于独立批次 |
| `game.units → game.ai` 反转 | 整局差分把 AI 决策关掉了（`AIController.canBuild`/`enableScouting`），没有行为金丝雀 |
| `game.units → gameFramework.ui` 反转 | UI 不在差分链路；涉及 8 个渲染/UI 类型，需要先定义 UI 快照接口 |
| `map.TileMap → mission.MissionEngine` 反转 | `MissionEngine` 在 `TileMap.loadMap` 内部创建并立即 `loadMap`，依赖刚解析出的 trigger 图层；移动会改初始化顺序，需要专门的 mission 差分 |
| `BasicUIElement` 合并 | `GameUI` 同时在本批 strict 与 rewritten 清单里，动它的类型引用会威胁严格字节码保证 |
| `AbstractC0003aj` 折叠 | 空抽象类，但 `InputController.a` 是 public static 字段，属于公开类型层级变更 |
| 公开字段收窄 | 会改变 public 字段可见性，属于公开 API 变更；本批只收窄包私有成员 |
| `NetworkEngine`/`GameUI`/`OrderableUnit` 拆分 | 超出首批风险预算 |

---

## 1. 依赖边现状与目标

| 边 | 现状 | 本批动作 | 目标 |
| --- | --- | --- | --- |
| `gameFramework.pathfinding` → `gameFramework.path` | `Path`、`PathCostMap`、`DynamicUnitPath`、`PathSolver` 共 4 处 import `PathEngine` | S1.2 把 `PathEngine` 并入 `pathfinding` | 0（包消失） |
| `gameFramework.path` → `gameFramework.pathfinding` | `PathEngine` import 4 个算法类 | 同上 | 0 |
| `gameFramework.file` → `gameFramework.utility.saf` | `FileLoader` import `SafFileLoader` | S1.3 把 `SafFileLoader` 并入 `file` | 0（saf 包消失） |
| `game.units` → `game.units.g` | 4 条 import（`OrderableUnit`、`GameInterfaceRenderer`、`AbstractUnitAction`、`UnitStatsAction`） | S1.1 改包名 | 同名替换为 `units.effects` |
| `game.units.actions` → `network.debug` | `UnitInfoAction` import `DebugGameOutputStream` | S1.4 并入 `network` | 0（debug 包消失） |
| `game.units` → `game.units.bug` | `UnitTypeEnum` import `Ladybug` | S1.5 并入 `units.land` | 0（bug 包消失） |

> 注意：S1.3 只消除 `file ↔ utility.saf` 这一对，不消除 `file ↔ utility` 的大循环
> （`FileLoader` 仍 import `utility.IFileLoader`/`FileLoaderFactory`）。大循环留到后续。

---

## 2. 逐项施工

### S1.1 `game.units.g` → `game.units.effects`

**为什么做**

`g` 是反编译残留的单字母包名；5 个类都是单位的空中/移动/特殊动作效果，
和 `game.units` 同域。包名是当前最明显的结构噪声之一。

**改动清单**

| 文件 | 改动 |
| --- | --- |
| `game/units/g/AirUnitEffect.java` | `package ...units.g;` → `...units.effects;` |
| `game/units/g/AirUnitEffectManager.java` | 同上 |
| `game/units/g/AirUnitEffectType.java` | 同上 |
| `game/units/g/MovementSpeedEffect.java` | 同上 |
| `game/units/g/SpecialActionBlockEffect.java` | 同上 |
| `game/units/OrderableUnit.java` | `import ...units.g.AirUnitEffectManager;` → `...units.effects.AirUnitEffectManager;` |
| `game/units/actions/AbstractUnitAction.java` | `...units.g.SpecialActionBlockEffect;` → `...units.effects...` |
| `game/units/custom/logic/actions/UnitStatsAction.java` | 同上 |
| `gameFramework/ui/GameInterfaceRenderer.java` | 同上 |

**行为边界**

- 只改 `package` 与 `import`，类名、方法体、字段名、初始化顺序、序列化顺序都不变。
- 已确认这些类没有 `getClass().getName()`、`Class.forName`、反射字段名依赖。
- `OrderableUnit` 等方法体里如果出现 `instanceof`/强制转换，类型语义不变。

**公开 API 影响**

- 5 个 public 类的 FQCN 变化；仓库内 `ui`/`desktop`/`android`/`mod-api` 引用为 0。
- `api-baseline.txt` 里仍是旧包条目：新包类会被视为新增，旧包类在 `verify-api --all`
  下会被视为删除；对本批目标（新文件）`SEMANTIC=1` 会把新增降级为 WARN。
- 外部 JVM mod 若直接 import 这 5 个类会编译失败；按「core 是否 mod ABI」的结论决定。

**验证**

```bash
./gradlew --no-daemon :core:compileJava :desktop:compileKotlin
JAVA_HOME=<jdk25> GRADLE=./gradlew bash scripts/check.sh
MATCH=1 MATCH_TICKS=2400 SKIP_COMPILE=1 SKIP_REFERENCE=1 \
  bash scripts/check.sh
```

关注：`UnitStatsAction` 同时在 strict 清单里，跑 `verify-bytecode-rewritten.sh` 时
如果出现方法体 DIFF，优先怀疑类名归一化没有覆盖到 `instanceof`/`checkcast`；
此时本项回退，不修改 strict 清单。

---

### S1.2 `gameFramework.path.PathEngine` → `pathfinding`（API 子批）

**为什么做**

`path` 包只有 `PathEngine` 一个类，且与 `pathfinding` 形成双向 import：
`PathEngine` 依赖 4 个算法类，4 个算法类又依赖 `PathEngine`。这不是跨层循环，
而是同一子系统的机械拆分；合并包比抽接口更简单，也不会增加间接层。

**改动清单**

| 文件 | 改动 |
| --- | --- |
| `gameFramework/path/PathEngine.java` | 移到 `gameFramework/pathfinding/PathEngine.java`，改 `package` |
| `gameFramework/pathfinding/Path.java` | import 改为同包（可删 import） |
| `gameFramework/pathfinding/PathCostMap.java` | 同上 |
| `gameFramework/pathfinding/DynamicUnitPath.java` | 同上 |
| `gameFramework/pathfinding/PathSolver.java` | 同上 |
| `gameFramework/GameEngine.java` | `PathEngine` import 改新包 |
| `gameFramework/utility/GameViewUtils.java` | 同上 |
| `game/GameLogic.java` | 同上 |
| `game/units/OrderableUnit.java` | 同上 |
| `game/units/PathfindingUtils.java` | 同上 |
| `scripts/rewritten-files.txt` | 路径从 `path/PathEngine.java` 改为 `pathfinding/PathEngine.java` |

删除空的 `gameFramework/path/` 目录。

**行为边界**

- `PathEngine` 的字段、方法、线程创建、日志文本都不变；日志里已有 `"PathEngine:"`
  前缀，不依赖包名。
- `PathSolver` 构造器是 `public PathSolver(PathEngine)`，合并后同包，访问不变。
- 同步/异步调度、`PathEngine.G` 锁、`PathEngine.n` 开关都不动。

**公开 API 影响（必须单独标注）**

- `PathEngine` 是 public 类，FQCN 变化。
- `GameEngine.pathfindingEngine` 的字段描述符从
  `Lcom/corrodinggames/rts/gameFramework/path/PathEngine;` 变为
  `L.../pathfinding/PathEngine;`。`api-baseline.txt` 会把它判为「签名变更」；
  `SEMANTIC=1` 下降级为 WARN，但对直接访问该字段的外部代码是真实破坏。
- 如果确认 core 不是 mod ABI，本项可做；否则本项跳过，或在旧包保留一个
  `@Deprecated` 转发类（`PathEngine` 是 final，不能继承，只能做组合转发，成本较高）。

**验证**

```bash
./gradlew --no-daemon :core:compileJava :desktop:compileKotlin
SEMANTIC=1 bash scripts/verify-api-rewritten.sh      # 预期 FAIL 0，WARN 含 GameEngine 描述符
bash scripts/verify-bytecode-rewritten.sh
bash scripts/run-differential-smoke.sh
MATCH=1 MATCH_TICKS=2400 SKIP_COMPILE=1 SKIP_REFERENCE=1 bash scripts/check.sh
# 寻路对 tick 敏感，再加一档
MATCH=1 MATCH_TICKS=6000 SKIP_COMPILE=1 SKIP_REFERENCE=1 bash scripts/check.sh
./gradlew --no-daemon :desktop:headlessVerification
```

**回滚点**

单独一个提交；若 6000 tick 或 headless 失败，整条回退，S1-A 不受影响。

---

### S1.3 `utility.saf.SafFileLoader` → `gameFramework.file`

**为什么做**

`utility/saf` 只有 `SafFileLoader` 一个类；它是 `IFileLoader` 的 SAF 实现，
和 `gameFramework.file` 的 `FileLoader`/`FileHelper` 同域，放在 `utility` 下
割裂了文件加载家族。

**改动清单**

| 文件 | 改动 |
| --- | --- |
| `utility/saf/SafFileLoader.java` | 移到 `gameFramework/file/SafFileLoader.java`，改 `package` |
| `utility/FileLoaderFactory.java` | import 改为 `...file.SafFileLoader` |
| `file/FileLoader.java` | import 同上 |
| `SettingsEngine.java` | import 同上 |

删除空的 `utility/saf/` 目录。

**行为边界**

- 只改包/import；`SafFileLoader` 的静态方法、路径判断、SAF 链接解析逻辑不动。
- `SafFileLoader extends IFileLoader`；`IFileLoader` 在 `utility` 且为 public，
  跨包继承不变。
- 已确认没有描述符引用 `SafFileLoader`（只出现在 import 与类自身）。

**公开 API 影响**

- public 类 FQCN 变化；仓库外引用为 0；无字段/返回值描述符引用。
- `api-baseline.txt` 会报旧类删除/新类新增，`SEMANTIC=1` 降级为 WARN。

**验证**

```bash
./gradlew --no-daemon :core:compileJava :desktop:compileKotlin
bash scripts/run-differential-smoke.sh
SAVE_CORPUS=1 bash scripts/check.sh          # 文件加载/存档路径
./gradlew --no-daemon :desktop:headlessVerification
```

---

### S1.4 `network.debug.DebugGameOutputStream` → `network`

**为什么做**

`network/debug` 只有一个 62 行的 `DebugGameOutputStream`，它是
`GameOutputStream` 的调试子类，放在子包没有额外边界价值。

**改动清单**

| 文件 | 改动 |
| --- | --- |
| `network/debug/DebugGameOutputStream.java` | 移到 `network/DebugGameOutputStream.java`，改 `package` |
| `game/units/actions/UnitInfoAction.java` | import 改为 `...network.DebugGameOutputStream` |

删除空的 `network/debug/` 目录。

**行为边界**

- 只改包/import；写出格式、字段顺序、调试开关不动。
- 已确认没有描述符引用该类。

**注意**

`UnitInfoAction` 同时在 strict 清单里。若 `verify-bytecode-rewritten.sh` 因
类名变化报方法体 DIFF，本项回退；不要为了一个 62 行类削弱 strict 保证。

**验证**

```bash
./gradlew --no-daemon :core:compileJava :desktop:compileKotlin
bash scripts/verify-bytecode-rewritten.sh
bash scripts/run-differential-smoke.sh
./gradlew --no-daemon :desktop:headlessVerification
```

---

### S1.5 `units.bug.Ladybug` → `units.land`

**为什么做**

`units/bug` 只有一个 `Ladybug`，它 `extends LandUnit`；把它放回
`units.land`，与父类和同类单位在一起。

**改动清单**

| 文件 | 改动 |
| --- | --- |
| `units/bug/Ladybug.java` | 移到 `units/land/Ladybug.java`，改 `package` |
| `units/UnitTypeEnum.java` | import 改为 `...units.land.Ladybug` |

删除空的 `units/bug/` 目录。

**行为边界**

- 只改包/import；单位属性、纹理、行为不变。
- 已确认没有描述符引用该类。

**验证**

```bash
./gradlew --no-daemon :core:compileJava :desktop:compileKotlin
bash scripts/run-differential-smoke.sh
MATCH=1 MATCH_TICKS=2400 SKIP_COMPILE=1 SKIP_REFERENCE=1 bash scripts/check.sh
```

---

### S1.6 拆分 `CustomUnitDecalRenderer` 的解析段

**为什么做**

`CustomUnitDecalRenderer` 833 行，其中 `a(CustomUnitConfig, IniFile)`
（第 59–383 行，约 325 行）是纯配置解析，其余是绘制。解析和渲染混在一个类里，
既难读，也让渲染类承担了 `ConfigParseException`、`IniFile`、`customAttachments`
装配等数据职责。

**目标结构**

```text
hooks/
  CustomUnitDecalRenderer.java   # 绘制 + 现有 public 静态入口（保留委托）
  DecalDefinitionParser.java     # 新增，package-private final，纯解析
```

**施工步骤**

1. 新建 `final class DecalDefinitionParser`（同包，package-private）。
2. 增加 `static void parse(CustomUnitConfig config, IniFile ini)`。
3. 把 `CustomUnitDecalRenderer.a(CustomUnitConfig, IniFile)` 的方法体
   **逐行搬入** `parse`，不重排、不改写：
   - 保留 `for (String section : ini.getSectionsStartingWith("decal_"))` 的顺序；
   - 保留 `customUnitConfig.a("1.15p9", 115009, ...)` 调用；
   - 保留所有 `ConfigParseException` 文本与抛出顺序；
   - 保留 `customAttachments.add(decalDefinition)` 之后对
     `CustomUnitDecalRenderer` 实例的 `h = true`、`c.add(...)` 等操作。
4. `CustomUnitDecalRenderer.a(...)` 改成一行委托：
   ```java
   public static void a(CustomUnitConfig customUnitConfig, IniFile iniFile)
           throws ConfigParseException {
       DecalDefinitionParser.parse(customUnitConfig, iniFile);
   }
   ```
5. `CustomUnitDecalRenderer` 的实例字段 `c`、`h` 仍是包私有，`DecalDefinitionParser`
   同包可直接访问；不扩大可见性。
6. 不改 `CustomUnitDecalRenderer.c(CustomUnitConfig, String)` 查找方法。

**行为边界**

- 解析顺序、异常类型/文本、日志、`customAttachments` 顺序必须完全一致。
- 不改变 `DecalDefinition` 字段的写入顺序；这是配置语义的一部分。
- 不改变 `CustomUnitDecalRenderer` 实例的创建条件与注册顺序。

**验证**

```bash
./gradlew --no-daemon :core:compileJava :desktop:compileKotlin
CONFIG=1 bash scripts/check.sh          # 全量单位配置解析差分
CONFIG_FUZZ=1 bash scripts/check.sh     # 配置模糊金标
MATCH=1 MATCH_TICKS=2400 SKIP_COMPILE=1 SKIP_REFERENCE=1 bash scripts/check.sh
SAVE_CORPUS=1 bash scripts/check.sh
./gradlew --no-daemon :desktop:headlessVerification
bash scripts/verify-bytecode-rewritten.sh --all   # 只对 CustomUnitDecalRenderer 关注
```

**回滚点**

单独提交；若 `CONFIG=1` 出现任一差异，整条回退。不要通过改金标来「修」解析差异。

---

### S1.7 收窄 `CustomUnitDecalRenderer` 的 scratch 字段（可选）

**为什么做**

4 个包私有静态字段只在本类使用，却对同包可见；收窄为 `private` 可以缩小内部面，
且不涉及 public API。

**改动清单**

| 字段 | 当前 | 改为 | 外部引用 |
| --- | --- | --- | ---: |
| `static GamePaint b` | 包私有 | `private` | 0 |
| `static final DecalListProcessor j` | 包私有 | `private` | 0 |
| `static final Rect k` | 包私有 | `private` | 0 |
| `static final RectF l` | 包私有 | `private` | 0 |

`static Paint a`（3 处外部引用）和 `static final PointF i`（2 处）保持包私有。

**行为边界**

- 只改修饰符，不改初始化、不改读写顺序。
- 不涉及 public/protected 成员，不属于对外 API 变更。
- `CustomUnitDecalRenderer` 不在 rewritten/strict 清单，API 门禁不会扫描它；
  若把它加入 rewritten 清单，可见性降低会以 WARN 出现，可接受。

**验证**

```bash
./gradlew --no-daemon :core:compileJava :desktop:compileKotlin
MATCH=1 MATCH_TICKS=2400 SKIP_COMPILE=1 SKIP_REFERENCE=1 bash scripts/check.sh
```

---

## 3. 行为保持边界（全批统一）

1. **只允许三类 diff**：
   - `package` 声明；
   - `import` 语句；
   - S1.6 的方法体逐行搬移 + 一行委托；
   - S1.7 的访问修饰符。
2. **不允许**改字段名、方法名、参数名、字段初始化、语句顺序、异常文本、日志文本。
3. **不允许**改序列化/反序列化顺序；`GameOutputStream`/`GameInputStream` 调用点不动。
4. **不允许**改线程创建、锁、`wait/notify`、`synchronized` 块。
5. **不允许**借机删除「看起来没用」的成员；删除属于后续批次。
6. 已检查被移动类没有 `getClass().getName()`、`Class.forName`、反射字段名依赖。

---

## 4. 验证矩阵

| 子项 | 编译 | API | 字节码 | 差分冒烟 | 整局 2400 | 整局 6000 | 无头 | 配置差分 | 存档语料 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| S1.1 | 必跑 | 必跑 | strict 关注 | 必跑 | 必跑 | — | 必跑 | — | — |
| S1.2 | 必跑 | 必跑（WARN） | 必跑 | 必跑 | 必跑 | 必跑 | 必跑 | — | — |
| S1.3 | 必跑 | 必跑 | — | 必跑 | — | — | 必跑 | — | 必跑 |
| S1.4 | 必跑 | 必跑 | strict 关注 | 必跑 | — | — | 必跑 | — | — |
| S1.5 | 必跑 | 必跑 | — | 必跑 | 必跑 | — | — | — | — |
| S1.6 | 必跑 | — | `--all` 关注 | 必跑 | 必跑 | — | 必跑 | 必跑 | 必跑 |
| S1.7 | 必跑 | — | — | — | 必跑 | — | — | — | — |

收尾：

```bash
JAVA_HOME=<jdk25> GRADLE=./gradlew bash scripts/gates-all.sh full
```

完整门禁包含原版对照、API、字节码、自检、14 场景差分冒烟、无头、配置差分、
2400 tick 整局、金标、配置模糊、存档语料。

---

## 5. 提交顺序与回滚点

建议顺序（每项一个提交）：

1. `S1.1 units.g → units.effects`
2. `S1.3 SafFileLoader → file`
3. `S1.4 DebugGameOutputStream → network`
4. `S1.5 Ladybug → units.land`
5. `S1.6 抽出 DecalDefinitionParser`
6. `S1.7 scratch 字段收窄`
7. `S1.2 PathEngine → pathfinding`（API 子批，最后做，可单独放弃）

**回滚规则：**

- 任一子项失败，只回退该子项提交；前面的提交不回退。
- S1.1/S1.4 若导致 strict 文件出现方法体 DIFF，直接回退该子项，
  不改 `bytecode-strict-files.txt`。
- S1.6 若 `CONFIG=1` 失败，回退；不改金标。
- S1.2 若 6000 tick 或 API 决策不通过，回退；S1-A 保持。
- 基线文件（`bytecode-baseline.txt`、`differential-smoke.golden.txt`）
  只在 `gates-all.sh full` 全绿后按顺序更新；本批任何单项失败都不写基线。

---

## 6. 公开 API / mod-api 标注

| 子项 | 是否动公开符号 | 具体影响 | 建议 |
| --- | --- | --- | --- |
| S1.1 | 是（FQCN） | 5 个 public 类换包；仓库内外部引用 0 | 若 core 非 mod ABI，直接做 |
| S1.2 | 是（FQCN + 字段描述符） | `GameEngine.pathfindingEngine` 描述符变化 | 单独提交；确认 core 非 mod ABI 后再做 |
| S1.3 | 是（FQCN） | `SafFileLoader` 换包；无描述符引用 | 低风险，直接做 |
| S1.4 | 是（FQCN） | `DebugGameOutputStream` 换包；无描述符引用 | 低风险，直接做 |
| S1.5 | 是（FQCN） | `Ladybug` 换包；无描述符引用 | 低风险，直接做 |
| S1.6 | 否 | 新增 package-private 类；public 入口签名不变 | 直接做 |
| S1.7 | 否 | 包私有 → private | 直接做 |

当前 `mod-api` 不 import `com.corrodinggames.rts`；如果外部 JVM mod 直接编译 core，
S1.1–S1.5 的 FQCN 变化会破坏它们。需要先确认「core 非 `mod-api` 包是否视为内部实现」。

---

## 7. 预期收益与风险

**收益：**

- 消除 4 个单类包：`path`、`utility/saf`、`network/debug`、`units/bug`；
  包目录数从 59 降到 55。
- 消除 `path ↔ pathfinding` 的双向包边（4/4）。
- 把 325 行配置解析从渲染类中拆出，`CustomUnitDecalRenderer` 只保留绘制入口。
- `game.units.g` 这个单字母包消失，单位效果类归位。
- 为后续「数据/逻辑分离」建立模板：先在同包内拆，不跨包、不抽接口、不改 API。

**风险：**

- 包移动会改变 public FQCN；已确认仓库内 `ui`/`desktop`/`android`/`mod-api` 无引用，
  但外部 mod 未知。
- `UnitStatsAction`、`UnitInfoAction` 在 strict 清单里，类名变化可能触发字节码归一化盲区。
- S1.2 会改变 `GameEngine` 字段描述符，属于真实 API 破坏。
- S1.6 是唯一改方法体的项，解析顺序/异常文本必须逐行保持；配置差分是主要判据。
- 所有移动都不改变运行逻辑，因此整局差分预期无变化；如果变化，说明改动越界。

---

## 8. 施工前检查清单

- [ ] 工作区干净，基线提交已记录（`git rev-parse HEAD`）。
- [ ] JDK 25 可用；`./gradlew :core:compileJava :desktop:compileKotlin` 通过。
- [ ] `bash scripts/gates-all.sh quick` 通过，记录当前 API/字节码 WARN 数。
- [ ] `MATCH=1 ... bash scripts/check.sh` 通过，记录 2400 tick 结果。
- [ ] 确认 `mod-api` 与 `ui`/`desktop`/`android` 对本批类无引用（本文件已静态确认）。
- [ ] 确认 `core` 是否属于 mod ABI；若属于，S1.1–S1.5 暂停或补转发。
- [ ] 每项提交只包含该项改动；提交信息写明包移动/拆分范围与门禁结果。
- [ ] 每项完成后更新 `scripts/rewritten-files.txt` 中受影响路径（S1.2 必须）。
- [ ] 全部通过后再考虑 `INHERITED-SYMBOLS.md` 的包迁移记录。
