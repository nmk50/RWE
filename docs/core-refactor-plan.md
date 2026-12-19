# core 模块结构梳理与分阶段重构方案

> 基线：`nmk50/RWE` 工作区 `dae786c`（2026-12-19 检出）。
> 范围：`core/src/main/java`（707 个 Java）与 `core/src/main/kotlin`（223 个 Kotlin）。
> 性质：只梳理与规划，本文件不包含代码改动。
> 环境：当前沙箱没有 JDK（`java: command not found`，`~/.gradle/jdks` 为空），
> 因此所有编译、API 门禁、字节码门禁与差分类结论均标注为「待环境验证」。

---

## 0. 摘要

1. **core 没有可执行的层次边界。** 按 import 构图，27 个包落在同一个强连通分量（SCC）里：
   `game`、`game.units`、`game.ai`、`map`、`mission`、`gameFramework` 及其 18 个子包互相可达。
   `game → gameFramework` 有 880 条 import，反向有 316 条，属于结构性双向依赖，不是个别文件的例外。
2. **最大的耦合点是 `GameEngine` 单例服务定位器。** Java 侧 917 处
   `GameEngine.getInstance()`，分布在 206 个文件；Kotlin 侧另有 89 处、31 个文件。
   [GameEngine.java](../core/src/main/java/com/corrodinggames/rts/gameFramework/GameEngine.java#L893)
   的类注释也明确写了「为兼容数百处调用点，公开字段和方法名保持不变」，说明它被有意冻结。
3. **现有改造是「语义化改名」而非「结构重构」。** 199 个文件进入重写清单、69 个进入严格字节码清单，
   但 334 个文件仍有 1,199 个单字母方法和 1,224 个单字母字段。改名管线与门禁已经成熟，
   下一阶段应先把「可安全改名的叶子层」清干净，再动结构。
4. **最值得先做的是配置/数据模型短名，而不是 God class。** `custom/hooks`、
   `custom/condition/resources`、`pathfinding` 三个叶子区域合计约 430 个短成员，
   扇出只有 2–19 个文件；前两个区域以字段读写为主，`pathfinding` 以字段和纯算法为主，
   是当前收益/风险比最高的一批。
5. **两套 UI 并存。** `gameFramework.ui` 有 42 个 Java 立即模式 UI 文件，
   `ui` 模块有 40 个 Kotlin 文件（29 个含 `@Composable`），由
   `io.github.rwx.ui.*Bridge` 连接。这是中期结构债，但不应放进第一批。

---

## 1. 范围与数字核对

### 1.1 653 / 214 的口径

任务描述中的 653 与 214 可以和仓库实际文件数精确对上：

| 口径 | 数量 | 说明 |
| --- | ---: | --- |
| `com.corrodinggames.rts` 下 Java | 670 | 含 `debug` 16 个与 `R.java` |
| 减去 `debug`（根 2 + `debug/test` 14） | 16 | `debug/test` 在 main 源集，但主代码 0 引用 |
| 减去 `R.java` | 1 | Android 资源索引，不参与引擎重写 |
| **= 任务口径的 Java** | **653** | 与描述一致 |
| `io.github.rwx` Kotlin | 214 | 与描述一致 |
| 另：`net.rudp` | 28 | 第三方可靠 UDP 实现，不建议纳入重写范围 |
| 另：`io.github.rwx` Java 桥接 | 9 | 平台/UI 桥接 |
| 另：`com.corrodinggames.rts` Kotlin | 9 | 图形兼容层（`Texture`、`GraphicsEngine` 等） |
| **Java 合计** | **707** | 653 + 16 + 1 + 28 + 9 |
| **Kotlin 合计** | **223** | 214 + 9 |

### 1.2 规模

| 指标 | 数值 |
| --- | ---: |
| Java 文件 / 代码行 | 707 / 161,964 |
| Kotlin 文件 / 代码行 | 223 / 36,284 |
| Java 包目录 | 59 |
| Java 方法数（声明级） | 8,963 |
| 仍有 `JADX INFO: renamed from` 标记的 Java 文件 | 665 / 707（94.1%） |
| 已进入 `scripts/rewritten-files.txt` | 199 |
| 已进入 `scripts/bytecode-strict-files.txt` | 69 |
| `docs/API-MAP.md` 已记录映射 | 1,638 条，24 个包，批次号已到 36 |
| 单字母方法 / 字段（按类体深度解析） | 1,199 / 1,224（下界，不含局部变量与嵌套类字段） |
| 含单字母成员的文件 | 334 |

> 说明：`scripts/coverage-report.py` 的「有短名」列会把 `int i;` 这类局部变量也算进去，
> 得到 378 个文件；按类体深度剔除局部变量后是 334 个。两者都可用于趋势对比，
> 但对外汇报应使用 334/1,199/1,224 这组口径。

---

## 2. 现状结论

### 2.1 实际分层

代码在目录上分四层，但依赖上没有：

| 层 | 位置 | 规模 | 实际职责 |
| --- | --- | ---: | --- |
| Kotlin 应用层 | `core/src/main/kotlin/io/github/rwx/app`、`ui`、`session`、`p2p`、`mod` | 214 文件 | Compose 应用装配、会话、联机、mod、设置；Koin 装配在 [CoreModules.kt](../core/src/main/kotlin/io/github/rwx/di/CoreModules.kt) |
| 平台替身层 | `io.github.rwx.geometry`、`render`、`render.canvas`、`platform`、`input` | 约 50 文件 | 替代 Android `Paint`/`Rect`/`PointF`/`Canvas` 等；`SkiaGraphicsEngine` 是桌面后端 |
| 遗留引擎层 | `com.corrodinggames.rts.gameFramework`（314 文件） | 63,451 行 | 渲染、音频、网络、设置、寻路、UI、存档、回放 |
| 遗留领域层 | `com.corrodinggames.rts.game`（339 文件） | 91,920 行 | 单位、AI、地图、任务、弹道、玩家/队伍 |

问题在于：`gameFramework` 既被当作「基础设施」，又直接依赖 `game.units`、`game.PlayerTeam`；
`game` 也直接依赖 `gameFramework.ui`、`network`、`path`。目录名暗示上下层，import 图并不支持。

### 2.2 依赖关系：一个 27 包的强连通分量

按 import 语句构图（5 段包名粒度，忽略同包引用与通配导入，因此是下界）：

| 方向 | import 条数 |
| --- | ---: |
| `rts.game` → `rts.gameFramework` | 880 |
| `rts.gameFramework` → `rts.game` | 316 |
| `rts.game` → `rwx.geometry` | 164 |
| `rts.game` → `rwx.render` | 94 |
| `rts.gameFramework` → `rwx.render` | 69 |
| `rts.gameFramework` → `rwx.geometry` | 66 |
| `rts.gameFramework` → `rwx.mod` | 14 |
| `rwx.ui` → `rts.gameFramework` | 13 |
| `rts.game` → `rwx.ui` | 6 |

最强的双向边（A→B / B→A）：

| 包对 | 双向 import |
| --- | ---: |
| `game.ai` ↔ `game.units` | 50 / 3 |
| `gameFramework.ui` ↔ `game.units` | 49 / 8 |
| `gameFramework.network` ↔ `gameFramework` | 47 / 30 |
| `gameFramework` ↔ `game.units` | 42 / 34 |
| `game` ↔ `game.units` | 41 / 22 |
| `gameFramework.network` ↔ `game.units` | 39 / 20 |
| `gameFramework.mission` ↔ `game.units` | 34 / 2 |
| `gameFramework.ui` ↔ `gameFramework` | 34 / 4 |

SCC 共 27 个节点：

```
com.corrodinggames.rts.game
com.corrodinggames.rts.game.ai
com.corrodinggames.rts.game.map
com.corrodinggames.rts.game.units
com.corrodinggames.rts.gameFramework
com.corrodinggames.rts.gameFramework.{audio,debug,effects,file,graphics,local,
  mission,mod,network,path,pathfinding,platform,sound,statistics,stats,steam,ui,utility}
io.github.rwx.{input,map,platform,ui}
```

**结论：** 现在不存在「把 X 移到 Y 层」就能解决的依赖方向问题；任何分层动作都必须
逐条边反转（引入接口或移动类型），不能整体搬迁包。这也是本方案把结构改造排到后面的原因。

### 2.3 耦合热点

#### 热点 1：`GameEngine` 服务定位器（最高扇入）

- Java：251 个文件显式 `import`，328 个文件出现该标识符，917 处 `getInstance()` 调用。
- Kotlin：31 个文件、89 处 `GameEngine.getInstance()`，其中应用层 38 个文件依赖
  `GameEngine` 类型。
- 持有 `networkEngine`、`replayEngine`、`settingsEngine`、渲染/音频/输入等几乎全部服务；
  同时承担生命周期、线程切换、相机、统计。
- [GameEngine.java:73-82](../core/src/main/java/com/corrodinggames/rts/gameFramework/GameEngine.java#L73)
  明确说明公开名字为兼容调用点而冻结。
- **影响：** 任何新功能都默认走单例，测试无法替换依赖，模块边界无法收敛。
- **风险：** 直接去单例化会触碰 200+ 文件，不能作为第一批。

#### 热点 2：`NetworkEngine` 巨类

- 5,637 行，41 处 `synchronized`，62 处 `getInstance()`，23 个短字段 + 12 个短方法。
- 同时承担：rudp 传输、房间状态、大厅、包编解码、地图传输、Steam 适配、玩家身份。
- `network` 包 50 个文件里只有 8 个进入重写清单；`GameInputStream`/`GameOutputStream`
  被 79 个文件引用，是全局序列化入口。
- [NetworkEngine.java](../core/src/main/java/com/corrodinggames/rts/gameFramework/network/NetworkEngine.java)
  的字段区仍夹杂 `A`、`D`、`E`、`G`、`i`、`j`、`k`、`u` 等短名。
- **风险：** 序列化顺序和线程模型都不能变；网络差分覆盖不足，结构拆分应排在数据模型之后。

#### 热点 3：单位继承体系

```
BaseUnit (2,675 行, 39 个短成员)
  └─ UnitBase
      └─ OrderableUnit (5,875 行, 23 个短成员)
          └─ MovableUnit
              └─ CustomUnit (4,955 行, 61 个短成员)
```

- 直接子类 10 个，`CustomUnit` 子类 14 个；`OrderableUnit` 被 89 个文件 import，
  `BaseUnit` 被 182 个文件 import。
- 命令状态机已经抽出了 `updateAttackCommand`、`updateBuildCommand` 等辅助方法
  （见 [OrderableUnit.java](../core/src/main/java/com/corrodinggames/rts/game/units/OrderableUnit.java)），
  但类本身仍是移动、战斗、运输、建造、渲染的集合。
- **机会：** 先改数据模型（`custom`、`hooks`、`pathfinding`），再拆 `CustomUnit`/`OrderableUnit`。

#### 热点 4：UI 双栈

- `gameFramework.ui`：42 个文件、18 个含短名文件；`GameUI` 4,649 行、
  `GameInterfaceRenderer` 2,714 行。
- `ui` 模块：40 个 Kotlin 文件，29 个含 `@Composable`。
- 连接层是 [BattleRoomUiBridge.java](../core/src/main/java/io/github/rwx/ui/BattleRoomUiBridge.java)、
  [InGameMenuController.java](../core/src/main/java/io/github/rwx/ui/InGameMenuController.java) 等 5 个 Java 桥。
- **风险：** 两套渲染/输入模型并存，拆 UI 需要先定义状态快照接口；属于中期工作。

#### 热点 5：配置模型与解析器

- `game.units.custom` 69 个文件，41 个含短名文件；
  `CustomUnitConfigParser` 3,456 行，`CustomUnitConfig` 2,041 行。
- 配套的 `custom/hooks` 14 个文件中 13 个含短名，`condition/resources` 7 个文件中 6 个含短名。
- `ProjectileTemplate` 51 个短成员、`LegConfig` 48、`AttachmentSlotDefinition` 43、
  `DecalDefinition` 52、`Resource` 59、`ResourceDefinition` 31。
- **特点：** 绝大多数是纯数据字段，方法只做字段读写；是第一批的最佳目标。

#### 热点 6：`gameFramework.utility` 与 `gameFramework` 根包杂物间

- `utility` 45 个文件：`IniFile`（1,313 行）、`FastArrayList`、`UnitList`、
  `SlickToAndroidKeycodes`（键码映射表）、`saf/*`、`Log`、`Debug`、文件流混在一起。
- `gameFramework` 根包 74 个文件：`GameEngine`、`SettingsEngine`、`ReplayEngine`、
  `MusicManager`、`InputController`（53 个短成员）、`CollisionEngine`、
  `AbstractC0003aj`（空抽象类）、`statistics/` 等。
- **风险：** `IniFile` 被 36 个文件 import，`FastArrayList` 被 63 个文件 import，
  直接换包会制造大规模 import 改动；应先改名，后按「新包 + 旧类转发」渐进迁移。

#### 热点 7：Kotlin/Java 边界

- Kotlin 直接访问遗留 Java 的短字段/短方法：仅 `com.corrodinggames.rts` 包下的 9 个
  Kotlin 图形兼容文件就有 124 个 `fun a(` 形式的短方法。
- `io.github.rwx` 的 Kotlin 侧还有 153 个短 `fun`、38 个短属性；
  `render.canvas.Paint`、`geometry.Rect/RectF` 的短名是 Android 替身协议的一部分。
- **含义：** 改名批次必须同时改 Kotlin 调用点；`rename-plan.py fix` 不解析 Kotlin 编译日志，
  需要手工同步（规范第四节已说明）。

#### 热点 8：渲染兼容层的短名不是同一种债

- `io.github.rwx.render.canvas.Paint`（44 个短方法）、`ArgbColor`、`Typeface`、
  `geometry.Rect/RectF/PointF` 的短名，是为了替换 `android.graphics.*` 而保留的兼容面，
  在 [INHERITED-SYMBOLS.md](../INHERITED-SYMBOLS.md) 中有逐条映射。
- `gameFramework.graphics.GraphicsEngine`（Kotlin，56 个短方法）是遗留渲染抽象，
  `SkiaGraphicsEngine` 实现它。
- **策略：** 不能和业务短名一起批量改；应作为独立的「渲染 API 语义化」批次，
  以 `:desktop:headlessVerification` 和截图/启动冒烟为主验证。

### 2.4 技术债量化

| 债务 | 证据 | 规模 |
| --- | --- | ---: |
| 未语义化短名 | 类体深度解析 | 1,199 方法 + 1,224 字段，334 文件 |
| JADX 标记残留 | `grep JADX INFO: renamed from` | 665 / 707 文件 |
| 重写清单 | `scripts/rewritten-files.txt` | 199 文件 |
| 严格字节码清单 | `scripts/bytecode-strict-files.txt` | 69 文件 |
| 字节码差异 | [bytecode-debt.md](bytecode-debt.md) | 41 类 / 137 方法（2 operand-only、73 near、62 structural） |
| 已复核差异 | 同上 | structural 64/65 等价、near 115/115 等价、1 个已修 |
| 并发同步 | `grep synchronized` | 273 处；`NetworkEngine` 41、`ReliableSocket` 51 |
| 单字母包名 | 目录扫描 | `game/units/g`（5 文件）、`gameFramework/statistics/a`（1 文件） |
| 混淆类名 | 类声明扫描 | `AbstractC0003aj`（空抽象类） |
| 重复/错位包 | 目录对照 | `stats`（6）与 `statistics`（5）职责交叉；`AndroidMenu` 在 `statistics` 下 |
| main 源集中的测试/死代码 | 引用扫描 | `debug/test` 14 文件，主代码 0 引用、外部 0 引用 |
| 第三方代码混入 | `net.rudp` | 28 文件 / 2,997 行，12 个 core 文件 import |
| 度量盲区 | `coverage-report.py` 只扫 Java | 223 个 Kotlin 文件的短名未纳入统计 |

### 2.5 优先级排序（收益/风险）

| 优先级 | 事项 | 收益 | 风险 | 依赖 |
| --- | --- | --- | --- | --- |
| P0 | 批次 37：`custom/hooks` 数据模型字段改名 | 高（读配置/调 mod 直接受益） | 低（字段读写，扇出 5–11 文件） | 无 |
| P0 | 批次 38：`condition/resources` 继承族改名 | 高 | 中（`Resource` 19 个 importer，父类+6 子类同批） | 37 的映射工具链 |
| P1 | 批次 39：`pathfinding` 字段改名 | 高（寻路是核心可读性黑洞） | 中（异步线程，字段只改声明） | 2400/6000 tick 差分 |
| P1 | 批次 40：小类残余短方法清零 | 中（覆盖率指标明显改善） | 低 | 无 |
| P2 | 批次 41：`network` 字段/方法改名 | 中 | 中（序列化、同步块） | 网络冒烟 + 存档语料 |
| P2 | 批次 42：渲染抽象语义化 | 高 | 中–高（跨 26+ 文件与 Kotlin 实现） | 无头渲染验证 |
| P3 | 批次 43：死代码/单字母包清理 | 中 | 低–中（破坏性删除需确认） | 用户确认 |
| P4 | 批次 44：逐边打破反向依赖 | 高 | 高（跨包接口设计） | 43 + 依赖分析脚本 |
| P5 | 批次 45+：God class 拆分/去单例 | 最高 | 最高 | 网络/UI 测试覆盖扩展 |

**不建议现在做：** 全量包重排、`GameEngine` 去单例、`OrderableUnit`/`CustomUnit` 大拆分、
`net.rudp` 重写、删除公开成员。这些都会让现有门禁失去判据。

---

## 3. 第一批重构范围（批次 37–40）

### 3.0 共同约束

1. **只改名，不改行为。** 方法体、字段初始化、执行顺序、序列化顺序都不动
   （[rewrite-conventions.md](rewrite-conventions.md) 第一节）。
2. **一个提交一个类或一个继承族。** 父类与子类必须同批，不能只改子类。
3. **保留 `JADX INFO: renamed from: X` 注释**，作为原版对照线索。
4. **序列化回调不改名：** `a(GameOutputStream)`、`a(GameInputStream)`、`equals`、
   `hashCode`、`toString`、`compareTo`、`finalize`。
5. **不删除公开成员。** 需要「旧名 + 新名」并存时，旧名保留一轮，并在类注释写清迁移方向。
6. **Kotlin 调用点同批手工同步。** 不用 `fix` 猜 Kotlin 日志。
7. **每批先跑 `precheck`，再 `decl`，再按编译错误 `fix`，最后 `verify`。**

### 3.1 批次 37：`custom/hooks` 数据模型字段（建议首单）

**目标包：** `com.corrodinggames.rts.game.units.custom.hooks`

| 文件 | 短字段 | 短方法 | 外部引用文件数 | 说明 |
| --- | ---: | ---: | ---: | --- |
| [DecalDefinition.java](../core/src/main/java/com/corrodinggames/rts/game/units/custom/hooks/DecalDefinition.java) | 52 | 0 | 5 | 纯数据载体，`Comparable` 已语义化 |
| [AttachmentSlotDefinition.java](../core/src/main/java/com/corrodinggames/rts/game/units/custom/hooks/AttachmentSlotDefinition.java) | 41 | 2 | 11 | 配置解析后只读 |
| [LegConfig.java](../core/src/main/java/com/corrodinggames/rts/game/units/custom/LegConfig.java) | 46 | 2 | 8 | 腿部配置，字段为主 |
| [LegInstance.java](../core/src/main/java/com/corrodinggames/rts/game/units/custom/hooks/LegInstance.java) | 19 | 0 | 5 | 运行时实例，只有字段 |
| [DecalImageSlice.java](../core/src/main/java/com/corrodinggames/rts/game/units/custom/hooks/DecalImageSlice.java) | 6 | 1 | — | 先随 DecalDefinition 一起处理 |

合计约 **164 个短字段 + 5 个短方法**，集中在 5 个文件。

**为什么风险低：**
- 外部模块（`ui`/`desktop`/`android`/`mod-api`）对这几个类的引用为 0。
- 字段只被同包渲染/解析类读写，没有反射调用点（未发现 `getDeclaredField` 引用这些名字）。
- 不涉及序列化回调；`DecalDefinition` 的 `compareTo` 已是语义名。

**改动方式：**
1. `python3 scripts/rename-plan.py plan com.corrodinggames.rts.game.units.custom.hooks.DecalDefinition`
   等，先看短成员与调用点。
2. 写 TSV 映射：声明列 + 调用列（优先 `TOKEN` 模式，避免参数正则漏网）。
3. `precheck` 检查目标名占用、关键字、重载重绑定。
4. `decl` 改声明；编译；用 `fix` 只改报错行；重复到编译通过。
5. `verify`：源码残留 0 + 字节码审计旧签名引用 0。
6. 文件加入 `scripts/rewritten-files.txt`；若 `verify-bytecode-rewritten.sh --all`
   只报字段 MEMBER 差异、方法体 DIFF 为 0，可加入严格清单。
7. 在 `INHERITED-SYMBOLS.md` 增加一行批次锚点（是否逐字段记录见第 6 节取舍点）。

**验证：** 见第 5.1 节：编译、语义 API、字节码、差分冒烟、`CONFIG=1`、
`:desktop:headlessVerification`、`SAVE_CORPUS=1`。

### 3.2 批次 38：`condition/resources` 继承族

**目标包：** `com.corrodinggames.rts.game.units.custom.condition.resources`（7 文件）

| 文件 | 短字段 | 短方法 | 角色 |
| --- | ---: | ---: | --- |
| [Resource.java](../core/src/main/java/com/corrodinggames/rts/game/units/custom/condition/resources/Resource.java) | 34 | 25 | 基类/注册表，含 `CreditsResource` 等静态实例 |
| `AbstractResource.java` | 0 | 0 | 抽象基类 |
| `AmmoResource.java` | 0 | 3 | 子类覆盖 |
| `CreditsResource.java` | 0 | 4 | 子类覆盖 |
| `EnergyResource.java` | 0 | 3 | 子类覆盖 |
| `HpResource.java` | 0 | 3 | 子类覆盖 |
| `ShieldResource.java` | 0 | 3 | 子类覆盖 |

合计约 **34 个短字段 + 41 个短方法**。这是一个完整的继承族，适合用
`scripts/action-family-impact.py` 先统计调用点，再父类+6 子类同批改名。

**为什么风险中：**
- `Resource` 被 19 个文件显式 import（含 `BaseUnit`、`PlayerTeam`、`GameUI`、`IniFile`），
  `ResourceDefinition` 被 4 个文件引用；没有 `ui`/`desktop`/`android`/`mod-api` 引用。
- 没有 `GameOutputStream`/`GameInputStream` 回调（已检查）。
- 方法体是资源数值读写与格式化，没有线程/顺序敏感逻辑。
- 唯一需要注意的是 `Resource.D/E/F/H` 这类静态实例字段被其他类直接访问，改名要覆盖所有调用点。

### 3.3 批次 39：`pathfinding` 数值字段

**目标包：** `com.corrodinggames.rts.gameFramework.pathfinding`

| 文件 | 短字段 | 短方法 | 说明 |
| --- | ---: | ---: | --- |
| [PathSolver.java](../core/src/main/java/com/corrodinggames/rts/gameFramework/pathfinding/PathSolver.java) | 30 | 0 | 只有字段；类注释已经把 `b/c/d/e/f/l/m/i` 的语义写清楚 |
| [FastNodeQueue.java](../core/src/main/java/com/corrodinggames/rts/gameFramework/pathfinding/FastNodeQueue.java) | 18 | 11 | 优先队列；先字段，后方法 |
| [PathCostMap.java](../core/src/main/java/com/corrodinggames/rts/gameFramework/pathfinding/PathCostMap.java) | 15 | 0 | 代价图缓存 |
| `PathOpenListPool.java` | 3 | 6 | 对象池 |
| `PathOpenListNode.java` | 2 | 2 | 链表节点 |

合计约 **68 个短字段 + 19 个短方法**。建议本批**只改字段**，方法留到下一批，
把「并发/线程」风险与方法改名分开。

**为什么风险中：**
- `PathSolver` 每实例一条守护线程，`PathEngine` 用 `synchronized`/`wait` 调度；
  字段改名本身不改锁与顺序，但必须确保不顺手改 `synchronized` 块。
- 寻路结果会被 2400 tick 整局差分直接捕捉，是很好的功能金丝雀。

**改动方式：** 字段只改声明与同文件/同包引用；`PathEngine` 的 `H` 列表、`o` 字段等
跨类引用要一并改。改完用 2400 与 6000 tick 两档差分验证。

### 3.4 批次 40：小类残余短方法

这些类已经在重写清单里，剩余方法少、语义清楚，适合作为「覆盖率收尾批」：

| 文件 | 方法 | 建议语义名 |
| --- | --- | --- |
| [TriggerWrapper.java](../core/src/main/java/com/corrodinggames/rts/gameFramework/mission/TriggerWrapper.java#L16) | `a()`、`b()` | `getDisplayText()`、`isActive()` |
| [TriggerCondition.java](../core/src/main/java/com/corrodinggames/rts/gameFramework/mission/conditions/TriggerCondition.java#L19) | `a()`、`b()`、`c()` | `shouldCheck()`、`isSatisfied()`、`isOneShot()`（父类+2 子类同批） |
| [SafFileLoader.java](../core/src/main/java/com/corrodinggames/rts/gameFramework/utility/saf/SafFileLoader.java#L15) | `h()`、`i()`、`j()`、`k()` | `logSafMessage()`、`logSafNoop()` 等；`i/k` 是空实现，需确认调用方意图 |
| [UnitList.java](../core/src/main/java/com/corrodinggames/rts/gameFramework/utility/UnitList.java#L65) | `a()`、`b()` | 已有 `backingArray()`/`addFast()` 别名；本批决定「转正并删旧名」还是「保留别名」 |
| [TurretConfig.java](../core/src/main/java/com/corrodinggames/rts/game/units/custom/TurretConfig.java) | 3 | 解析/取整方法 |
| [TurretFactory.java](../core/src/main/java/com/corrodinggames/rts/game/units/buildings/turrets/TurretFactory.java) | 4 | 旋转/开火判定 |
| [UnitCountCondition.java](../core/src/main/java/com/corrodinggames/rts/gameFramework/mission/conditions/UnitCountCondition.java) | 3 | 条件复制/判定 |
| [NukeLauncher.java](../core/src/main/java/com/corrodinggames/rts/game/units/buildings/NukeLauncher.java) | 8 | 瞄准/发射 |
| [BaseBuilding.java](../core/src/main/java/com/corrodinggames/rts/game/units/buildings/BaseBuilding.java) | 5 | 建造进度 |

**为什么放在第一批：** 每个类 2–8 个方法，调用点集中，单提交可审；
能快速把「已重写文件仍有短名」的数量降下来，给后续批次建立节奏。

**注意：** `TriggerCondition` 的 3 个方法按名字被 `MapTrigger` 分派（类注释已写明），
必须父类与 `UnitCountCondition`、`TeamTagDetectCondition` 同批改，并在 `MapTrigger`
调用点同步。

### 3.5 第一批明确不做

- 不改 `GameEngine`、`OrderableUnit`、`CustomUnit`、`GameUI`、`NetworkEngine` 的方法体。
- 不动 `net.rudp`、`debug/test`、`R.java`。
- 不做包移动/类删除（留到批次 43）。
- 不改 `io.github.rwx.render.canvas` 的 Android 兼容短名（留到批次 42）。

---

## 4. 后续批次规划与依赖顺序

### 4.1 路线总览

```
批次 37 hooks 数据模型
   ↓
批次 38 resources 继承族
   ↓
批次 39 pathfinding 字段 ──→ 批次 40 小类残余方法
   ↓                              ↓
批次 41 network 字段/方法     批次 42 渲染抽象语义化
   ↓                              ↓
批次 43 死代码/单字母包清理 ←──────┘
   ↓
批次 44 逐边打破反向依赖
   ↓
批次 45+ God class 拆分 / 去单例
```

37–40 可以并行开发（包不相交），但**提交与基线更新必须串行**，避免
`rewritten-files.txt`/`bytecode-strict-files.txt` 冲突。41 以后每批都要先扩展对应验证。

### 4.2 批次 41：`network` 命名

- 先字段后方法：`NetworkEngine`（23 字段 + 12 方法）、`ConnectionAcceptor`（5 字段）、
  `NetworkConnection`（4 字段）、`GameRoomSettings`、`ConnectionAttemptTracker`、
  `ChecksumField`、`ChatMessage`。
- 再接口族：`NetworkCallbacks`（14 个方法）、`GameInputStream`（8 个方法）。
- **禁止改** `a(GameOutputStream)`/`a(GameInputStream)` 覆盖。
- 验证：`HEADLESS=1`、`MATCH=1`、`SAVE_CORPUS=1`；网络相关冒烟场景需要补充
  （当前 `tests/` 有 `NetworkSocketsTest`，但不在无头差分主链路）。

### 4.3 批次 42：渲染抽象语义化

- 顺序：`Paint` → `Rect`/`RectF`/`PointF` → `GraphicsEngine` → `SkiaGraphicsEngine`。
- 每个类型单独一批，不要一次改 44+56 个方法。
- 验证：`:desktop:headlessVerification`、启动冒烟、`MATCH_GOLDEN=1`；
  渲染差异目前没有像素级金标，建议补一张固定场景截图对比。
- **取舍：** `render.canvas` 的短名是 Android 替身协议，是否要改取决于是否还计划兼容
  Android 原生绘制调用；如果只保留 Skia 后端，可以改。

### 4.4 批次 43：死代码与包名清理（破坏性，需确认）

| 动作 | 文件 | 风险 | 说明 |
| --- | ---: | --- | --- |
| `debug/test` 移出 main | 14 | 低 | 主代码/外部 0 引用；建议移到 `core/src/test/java`，顺带建立 core 测试源集 |
| 删除/合并 `AbstractC0003aj` | 3 引用 | 低 | 空抽象类，仅作为 `InputController.a` 的静态类型；可并入 `InputHandler` |
| `game/units/g` → `game/units/effects` | 5 + 约 20 处 import | 中 | 单字母包名，语义明确（AirUnitEffect 等） |
| `gameFramework/statistics/a` 并入 `ui` | 1 + 1 import | 低 | `BasicUIElement` 是空子类 |
| `statistics` 与 `stats` 归并 | 11 | 中 | `AndroidMenu*` 实际是 UI 菜单，不是统计；需要先定目标包 |
| `net.rudp` 独立模块/依赖 | 28 | 中 | 不建议重写；先隔离，避免污染覆盖率 |

### 4.5 批次 44：逐边打破反向依赖

按「反向边最少」排序，先做便宜的：

| 反向边 | 数量 | 建议 |
| --- | ---: | --- |
| `game.units` → `game.ai` | 3 | 把 AI 需要的单位查询抽成接口，或把 3 处调用改为事件回调 |
| `game.units` → `gameFramework.mission` | 2 | 任务触发改为监听器接口 |
| `game.units` → `gameFramework.ui` | 8 | UI 只读快照接口；短期可先把类型移到 `gameFramework.ui.model` |
| `gameFramework.ui` → `gameFramework` | 34 | UI 依赖 `GameEngine` 的相机/输入；先抽 `UiContext` |
| `gameFramework.network` → `gameFramework` | 47 | 网络依赖引擎服务；先抽 `NetworkContext` |
| `game` ↔ `game.units` | 41/22 | 领域内部循环，最后处理 |

每反转一条边，跑一次完整 `MATCH=1` + `HEADLESS=1`；不要一次改多条边。

### 4.6 批次 45+：God class 拆分

按「有测试金丝雀」排序：

1. **`NetworkEngine`**：拆 `NetworkTransport`（rudp/Steam socket）、`RoomSession`（房间状态）、
   `LobbyService`（大厅/服务器列表）、`PacketCodec`（`GameInputStream/OutputStream`）、
   `MapTransferService`。先做纯委托抽取，保持 `NetworkEngine` 门面不变。
2. **`OrderableUnit`**：命令状态机已抽出，下一步抽 `UnitMovementController`、
   `UnitCombatController`、`UnitTransportController`。必须保持 `update(float)` 的调用顺序。
3. **`CustomUnit`**：先拆配置/渲染 hook（`CustomUnitDecalRenderer`、`CustomUnitLegController`
   已经独立），再拆运行时状态。
4. **`GameUI`/`GameInterfaceRenderer`**：拆为 `UiStateModel`、`UiRenderer`、`UiInputRouter`；
   与 Compose UI 的桥接统一走 `io.github.rwx.ui`。
5. **`GameEngine` 去单例**：不建议「一次性删 `getInstance`」。先在 `io.github.rwx.app`
   与新代码中引入构造注入的 `EngineServices`，给 `getInstance` 加 `@Deprecated`，
   再加 lint 禁止指定包新增调用；存量按包逐步替换。

---

## 5. 验证方案

### 5.1 门禁矩阵

整局差分由 [tests/MatchDiff.java](../tests/MatchDiff.java) 驱动、由
`scripts/run-match-differential.sh` 执行；金标是
`tests/differential-smoke.golden.txt` 与 `MATCH_GOLDEN=1` 的多地图轨迹。

| 检查 | 命令 | 适用批次 | 判定 |
| --- | --- | --- | --- |
| 编译 | `./gradlew :core:compileJava :desktop:compileKotlin` | 全部 | 0 error |
| 语义 API | `SEMANTIC=1 bash scripts/verify-api-rewritten.sh` | 全部 | FAIL 0（改名降级 WARN） |
| 严格字节码 | `bash scripts/verify-bytecode-rewritten.sh` | 全部 | 严格清单方法体 DIFF 0 |
| 新文件字节码 | `bash scripts/verify-bytecode-rewritten.sh --all` | 37–42 | 方法体 DIFF 0；字段差异只报告 |
| 差分冒烟 | `bash scripts/run-differential-smoke.sh` | 全部 | 14 场景通过 |
| 整局差分 | `MATCH=1 MATCH_TICKS=2400 SKIP_COMPILE=1 SKIP_REFERENCE=1 bash scripts/check.sh` | 39 起 | 状态哈希一致 |
| 长局差分 | 同上，`MATCH_TICKS=6000` | 39/45 | 一致 |
| 无头运行时 | `./gradlew :desktop:headlessVerification` | 38 起 | 启动、存档往返、原版存档读取通过 |
| 配置差分 | `CONFIG=1 bash scripts/check.sh` | 37/38/41 | 全量单位配置解析一致 |
| 配置模糊 | `CONFIG_FUZZ=1` | 38 | 金标一致 |
| 存档语料 | `SAVE_CORPUS=1` | 38/41 | 金标一致 |
| 金标轨迹 | `MATCH_GOLDEN=1` | 39/42 | 多地图一致 |
| 覆盖率 | `python3 scripts/coverage-report.py --markdown` | 每批前后 | 短名文件数下降 |
| 命名 lint | `python3 scripts/naming-lint.py`（收尾用 `--strict`） | 每批 | 无 error |
| 一键全套 | `bash scripts/gates-all.sh full` | 每批收尾 | 全部 PASS |

### 5.2 每批执行顺序

```bash
# 1. 预检与改名（示例）
python3 scripts/rename-plan.py plan com.corrodinggames.rts.game.units.custom.hooks.DecalDefinition
python3 scripts/rename-plan.py precheck batch37.tsv \
  core/src/main/java/com/corrodinggames/rts/game/units/custom/hooks/DecalDefinition.java
python3 scripts/rename-plan.py decl batch37.tsv \
  core/src/main/java/com/corrodinggames/rts/game/units/custom/hooks/DecalDefinition.java

# 2. 编译，保存日志
./gradlew --no-daemon --console=plain :core:compileJava :desktop:compileKotlin 2>&1 | tee /tmp/batch37-compile.log

# 3. 按错误修调用点
python3 scripts/rename-plan.py fix batch37.tsv /tmp/batch37-compile.log

# 4. 复核
python3 scripts/rename-plan.py verify batch37.tsv \
  core/src/main/java/com/corrodinggames/rts/game/units/custom/hooks/DecalDefinition.java \
  --log /tmp/batch37-compile.log

# 5. 门禁
JAVA_HOME=<jdk25> GRADLE=./gradlew bash scripts/check.sh
```

> 注意：`scripts/check.sh` 默认 `GRADLE=/d/gradle/bin/gradle`（Windows 路径），
> 在 Linux 沙箱要显式传 `GRADLE=./gradlew`，否则会回退到 PATH 上的 `gradle`。

### 5.3 基线更新顺序（不能反）

按 [rewrite-conventions.md](rewrite-conventions.md#七ci-基线)：

1. 先过本地原版字节码门禁与 2400 tick 整局差分。
2. 再 `python3 scripts/bytecode-baseline.py --write`。
3. 再 `bash scripts/run-differential-smoke.sh --record`。

**任何一步失败都不得写基线**，否则会把错误行为固化进 CI。

### 5.4 当前环境缺什么

| 依赖 | 状态 | 影响的验证 |
| --- | --- | --- |
| JDK 25 | 缺失（`java` 不存在，`~/.gradle/jdks` 为空） | 编译、API、字节码、全部差分 |
| 原版 classes（`ORIG_CLASSES`） | 未配置（无 `/tmp/rwx-orig-dir.txt`） | 原版字节码门禁、整局差分 |
| desktop fat jar | 未构建 | `HEADLESS`、`MATCH`、`CONFIG`、`SAVE_CORPUS` |
| Android SDK | 未确认 | `:android` 构建（不影响 core 首批） |

---

## 6. 需要确认的取舍点

1. **第一批是否坚持「只改名」？**
   建议是。改名批有 API/字节码/差分三重判据，能稳定推进；结构拆分目前只有整局差分兜底，
   网络/UI 覆盖不足。若希望第一批就动结构，需要先补测试场景。
2. **core 是否属于 mod ABI？**
   当前 `mod-api` 不 import `com.corrodinggames.rts`，所以 core 公开成员改名不会破坏仓库内 mod。
   但外部 JVM mod 可能直接编译 core；需要确认是否把 core 非 `mod-api` 包视为内部实现。
3. **`INHERITED-SYMBOLS.md` 的记录粒度。**
   批次 37/38 会产生约 240 条字段/方法改名。逐条记录会让账本膨胀；建议「每类一行 + 批次提交号」，
   字段级细节由 `docs/API-MAP.md`（自动生成）承担。需要确认。
4. **别名保留策略。**
   `UnitList.a()` 与 `backingArray()`、`b()` 与 `addFast()` 已经并存。
   是「新名转正、旧名保留一轮」还是「同批删除旧名」？删除会减少 API 面，但属于破坏性变更。
5. **`net.rudp` 是否纳入 core 改造。**
   建议不纳入：它是第三方实现，28 个文件、2,997 行，重写收益低。是否隔离成独立模块由你决定。
6. **`debug/test` 的处理方式。**
   建议移到 `core/src/test/java`（顺带建立 core 测试源集），而不是直接删除；
   需要确认这些用例是否还有参考价值。
7. **渲染兼容短名是否要改。**
   `render.canvas.Paint`/`Rect` 的短名是 Android 替身协议。若确定只保留 Skia 后端，
   可以排批次 42；若还要兼容 Android 原生绘制，则保持现状。
8. **覆盖率度量是否修正。**
   `coverage-report.py` 把局部变量计入短名。建议改成类体深度解析，否则「短名文件数」
   会长期高估约 12%。这是工具改动，不属于 core 代码。
9. **结构改造的验证预算。**
   God class 拆分需要新增网络/UI 场景；是否接受把 `MATCH` 从 2400 tick 扩到多地图多场景、
   并增加截图对比，需要确认时间与机器成本。
10. **提交粒度与并行度。**
    37–40 包不相交，可以并行开发；但基线文件是共享的，建议串行合并，避免门禁互相踩踏。

---

## 7. 已确认与待验证

### 7.1 已确认（静态可复现）

- 文件数、包分布、LOC、方法/字段/短名统计（本文件第 1、2 节）。
- 653/214 与 707/223 的口径关系。
- 包级 import 图、双向边、27 包 SCC（按 import 构图的下界）。
- `GameEngine.getInstance()` 的 Java/Kotlin 调用点数量。
- 199/69 清单状态、665 个 JADX 标记、41 类/137 方法字节码差异（来自入库报告）。
- 门禁脚本的检查项与顺序（`check.sh`、`verify-api-rewritten.sh`、
  `verify-bytecode-rewritten.sh`、`gates-all.sh`）。
- `debug/test` 0 引用、`net.rudp` 28 文件、`game/units/g` 与 `statistics/a` 单字母包。
- 当前环境无 JDK。

### 7.2 待环境就绪后验证

- 编译是否通过（尤其 Kotlin 对 Java 字段/方法改名的同步）。
- API 门禁的实际 FAIL/WARN 列表。
- 字节码门禁 `--all` 对批次 37–40 的逐方法结果。
- 2400/6000 tick 整局差分是否仍一致。
- `:desktop:headlessVerification`、配置差分、存档语料的实际通过情况。
- 短名统计修正后的准确基线与每批下降幅度。

---

## 附录 A：复现命令

```bash
# 文件数与包分布
find core/src/main/java -name '*.java' | wc -l
find core/src/main/kotlin -name '*.kt' | wc -l

# 短名（简化版，正式口径用深度解析）
python3 scripts/coverage-report.py --markdown

# 批次候选
python3 scripts/find-batch.py --no-calls --top 15

# 包级依赖（可用任意脚本复刻；本报告使用 import 聚合）
# 关键数字复核
grep -rho 'GameEngine\.getInstance()' core/src/main/java | wc -l
grep -rl 'GameEngine\.getInstance()' core/src/main/java | wc -l
grep -rho 'GameEngine\.getInstance()' core/src/main/kotlin | wc -l

# 未引用/死代码候选
grep -rl 'com\.corrodinggames\.rts\.debug' core/src/main/java | grep -v '/debug/' | wc -l

# 门禁
JAVA_HOME=<jdk25> GRADLE=./gradlew bash scripts/check.sh
JAVA_HOME=<jdk25> GRADLE=./gradlew bash scripts/gates-all.sh quick
```

## 附录 B：批次提交模板

```text
批次 37：custom/hooks 数据模型字段语义化

范围：DecalDefinition / AttachmentSlotDefinition / LegConfig / LegInstance / DecalImageSlice
改动：52+41+46+19+6 个短字段，5 个短方法；无方法体改动
影响面：core 内 5–11 个引用文件/类，无 ui/desktop/android/mod-api 引用
门禁：
  - :core:compileJava :desktop:compileKotlin 通过
  - SEMANTIC API FAIL 0
  - 字节码 --all：方法体 DIFF 0；字段 MEMBER 差异 N 处（仅报告）
  - 差分冒烟 14/14
  - MATCH 2400 tick 一致
  - headlessVerification 通过
  - 配置差分通过
未验证：<逐条列出>
基线：未更新 / 已按顺序更新（写明命令与结果）
```

---

## 附录 C：目标结构（方向，不是本批动作）

```
io.github.rwx.app / ui / desktop / android     应用与 Compose UI
        │  只依赖稳定接口
        ▼
io.github.rwx.api（新增门面）                  EngineServices / UnitSnapshot / UiContext
        │
        ▼
com.corrodinggames.rts.game.{units,ai,map,mission}   领域模型（不依赖 UI）
        │
        ▼
com.corrodinggames.rts.gameFramework.{network,render,audio,path,settings}
        │
        ▼
io.github.rwx.{platform,render,geometry,input}        平台层（不依赖游戏）
```

达到这个方向需要依次完成：命名收敛 → 死代码/包名清理 → 逐边反转依赖 →
God class 拆分 → `GameEngine` 门面化。任何一步都不应跳过门禁。
