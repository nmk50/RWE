# 死代码 / 单字母包清理施工说明（D0–D3）

> 定位：把方案里的「第 43 批 死代码 / 单字母包清理」细化成可施工说明。
> 基线：`dae786c`。本文件只描述施工，不改代码。
> 前置：当前沙箱没有 JDK 25、没有原版 classes、没有 Android SDK；
> 「无调用点」目前只能给出静态证据，字节码/运行时证据待环境就绪后补。
> 总方案见 [core-refactor-plan.md](core-refactor-plan.md)。

**涉及的主要文件**

- [TextureAtlas.kt](../core/src/main/kotlin/com/corrodinggames/rts/gameFramework/graphics/opengl/TextureAtlas.kt)（174 行）
- [AtlasRegion.kt](../core/src/main/kotlin/com/corrodinggames/rts/gameFramework/graphics/opengl/AtlasRegion.kt)（23 行，仅被 TextureAtlas 使用）
- [BufferedReaderImpl.java](../core/src/main/java/com/corrodinggames/rts/gameFramework/utility/BufferedReaderImpl.java)（288 行）
- [PlatformResolver.java](../core/src/main/java/com/corrodinggames/rts/gameFramework/PlatformResolver.java)（27 行）
- [RunnableQueue.java](../core/src/main/java/com/corrodinggames/rts/gameFramework/utility/RunnableQueue.java)（24 行）
- [ProfilerTimer.java](../core/src/main/java/com/corrodinggames/rts/gameFramework/ProfilerTimer.java)（96 行，strict）
- [LogicBooleanActionFilter.java](../core/src/main/java/com/corrodinggames/rts/game/units/custom/logicBooleans/LogicBooleanActionFilter.java)（21 行，strict）
- [BasicUIElement.java](../core/src/main/java/com/corrodinggames/rts/gameFramework/statistics/a/BasicUIElement.java)（空子类）
- [AbstractC0003aj.java](../core/src/main/java/com/corrodinggames/rts/gameFramework/AbstractC0003aj.java)（空抽象类）
- 清单：[rewritten-files.txt](../scripts/rewritten-files.txt)、[bytecode-strict-files.txt](../scripts/bytecode-strict-files.txt)、[api-baseline.txt](../scripts/api-baseline.txt)、[bytecode-baseline.txt](../scripts/bytecode-baseline.txt)
- 账本：[INHERITED-SYMBOLS.md](../INHERITED-SYMBOLS.md)

---

## 0. 结论先行

1. **「零引用」不等于「可删」。** 必须同时满足：源码零引用、字节码零引用、反射/配置零字符串、
   外部模块/模组零依赖、不是入口点。公开类还要额外确认 core 是否属于 mod ABI。
2. **删除公开类会让 API 门禁直接 FAIL。** `verify-api.sh` 对 public 类的删除是
   **FAIL**，`SEMANTIC=1` 只降级「成员删除」，不降级「类删除」。
   当前 `check.sh` 只检查 `rewritten-files.txt` 的目标前缀，所以把文件从
   `rewritten-files.txt` 移除，删除就“看不见”了；但 `verify-api --all` 仍会 FAIL。
3. **strict 类删除还会打穿字节码基线。** `bytecode-baseline.py --check` 对
   `bytecode-strict-files.txt` 里的类做 `MISSING` 检查；删除 strict 类必须同时
   处理 strict 清单和 `bytecode-baseline.txt`，否则 `gates-all` 必挂。
4. **本批建议只删「无门禁负担」的类，strict 类默认保留。**
   最干净的目标是 `TextureAtlas.kt` + `AtlasRegion.kt`（Kotlin、零引用、不在任何清单/基线）。
   `BufferedReaderImpl`/`PlatformResolver`/`RunnableQueue` 是公开 Java 类，
   删除需要通过 mod ABI 确认，且 `verify-api --all` 会记录为预期 FAIL。
   `ProfilerTimer`/`LogicBooleanActionFilter` 是 strict + rewritten + 基线类，
   删除成本最高，建议保留或隔离，不在本批删。
5. **单字母包只有两个：** `game.units.g` 与 `gameFramework.statistics.a`。
   前者可安全改名为 `game.units.effects`（4 条 import）；
   后者被 `GameUI`（strict）引用，建议本批不做。

---

## 1. 范围盘点

### 1.1 单字母包清单

| 包 | 文件 | 外部 import | 引用方 | 建议 |
| --- | ---: | ---: | --- | --- |
| `com.corrodinggames.rts.game.units.g` | 5 | 4 条 | `OrderableUnit`、`GameInterfaceRenderer`、`AbstractUnitAction`、`UnitStatsAction` | 改名 `game.units.effects` |
| `com.corrodinggames.rts.gameFramework.statistics.a` | 1 | 1 条 | `GameUI`（strict） | 本批不动；等 `GameUI` 退出 strict 或单独批准 |

`game/units/g` 的 5 个文件：

- `AirUnitEffect.java`
- `AirUnitEffectManager.java`
- `AirUnitEffectType.java`
- `MovementSpeedEffect.java`
- `SpecialActionBlockEffect.java`

### 1.2 单类包（不是单字母，但属于同一类结构债）

| 包 | 文件 | 归属批次 | 本批动作 |
| --- | --- | --- | --- |
| `gameFramework.path` | `PathEngine` | 结构批次 S1.2（尚未执行） | 不重复，按 S1.2 执行 |
| `gameFramework.utility.saf` | `SafFileLoader` | 结构批次 S1.3 | 不重复 |
| `gameFramework.network.debug` | `DebugGameOutputStream` | network 批次 N1.0 | 不重复 |
| `game.units.bug` | `Ladybug` | 结构批次 S1.5 | 不重复 |
| `gameFramework.steam` | `DisabledSteamEngine` | 平台替身 | 保留 |
| `io.github.rwx.map` / `io.github.rwx.platform` | Java 桥 | 平台桥 | 保留 |
| `com.corrodinggames.rts` | `R.java` | Android 资源索引 | 保留 |

> 说明：如果 S1/network 批次已经执行，对应包已经不在了；本批只做剩余项，
> 不要重复改动同一文件。

### 1.3 死代码候选与判定

| 类 | 行数 | 跨文件引用 | rewritten | strict | bytecode 基线 | API 基线 | 分类 | 建议 |
| --- | ---: | ---: | --- | --- | --- | --- | --- | --- |
| `TextureAtlas`（Kotlin） | 174 | 0 | 否 | 否 | 否 | 否 | A | 本批删除（需确认是否保留 atlas 功能） |
| `AtlasRegion`（Kotlin，core） | 23 | 0（仅 TextureAtlas） | 否 | 否 | 否 | 否 | A | 随 TextureAtlas 一起删 |
| `BufferedReaderImpl` | 288 | 0 | 否 | 否 | 否 | 是 | B | 本批可删，需 mod ABI 确认 |
| `PlatformResolver` | 27 | 0 | 否 | 否 | 否 | 是 | B | 本批可删，需 mod ABI 确认 |
| `RunnableQueue` | 24 | 0 | 否 | 否 | 否 | 是 | B | 本批可删，需 mod ABI 确认 |
| `ProfilerTimer` | 96 | 0 | **是** | **是** | **是** | 是 | C | 保留/隔离；删除成本高 |
| `LogicBooleanActionFilter` | 21 | 0 | **是** | **是** | **是** | 是 | C | 保留/隔离；删除成本高 |
| `NetworkSocketsTest` | 34 | 0 | 否 | 否 | 否 | 是 | D | 移到测试源集，不删 |
| `BasicUIElement` | 空 | 1（`GameUI`） | 否 | 否 | 否 | 是 | E | 非死代码；合并需动 strict |
| `AbstractC0003aj` | 空 | 2 | 否 | 否 | 否 | 是 | E | 非死代码；标记基类，保留 |

> `FileCrashReporter` 不是死代码：桌面/Android 的 `CrashReporter` 装配直接使用它，
> 之前的零引用扫描是误报，已排除。

**分类定义：**

- **A**：Kotlin/新代码，零引用，不在 rewritten/strict/bytecode/API 基线 → 删除成本最低。
- **B**：公开 Java 类，零引用，不在 rewritten/strict/bytecode 基线，但在 `api-baseline.txt` → 当前 CI 不检查，`--all` 会 FAIL。
- **C**：在 rewritten + strict + bytecode 基线 → 删除要动三套清单和基线，且失去一个严格金丝雀。
- **D**：测试/诊断代码，零引用但不是产品死代码 → 归位，不删。
- **E**：空类/标记基类，仍被引用 → 合并属于类型层级变更，不是死代码删除。

---

## 2. 「无调用点」的判定标准

### 2.1 证据等级

| 等级 | 证据 | 命令/方法 | 本批要求 |
| --- | --- | --- | --- |
| L1 | 源码零引用 | `grep -rnw ClassName --include=*.java --include=*.kt core desktop ui android mod-api mod-tools tests` | 必须 |
| L2 | 字节码零引用 | `javap -c -p` 全量 class + `grep ClassName`；或 `jdeps` | 必须（需 JDK） |
| L3 | 反射/配置零字符串 | `grep -rn 'Class.forName\|getDeclaredMethod\|ServiceLoader'`；全仓 `grep ClassName` | 必须 |
| L4 | 外部模块/模组零依赖 | `grep -rn ClassName mod-api mod-tools ui desktop android`；mod ABI 结论 | 公开类必须 |
| L5 | 运行时无 `NoClassDefFoundError` | headless 启动、菜单、地图、UI 冒烟 | 必须 |

**判定规则：**

- A 类：L1+L2+L3 通过即可删。
- B 类：L1+L2+L3+L4 通过，且用户确认 core 不属于 mod ABI，才可删。
- C 类：默认不删；若要删，必须 L1–L5 全通过，并按第 3 节处理 strict/基线。
- D 类：只归位，不删。
- E 类：只做合并/重命名，按结构批次处理。

### 2.2 当前静态证据

已确认：

- `TextureAtlas`：全仓只出现在自身文件；`GameEngine.isTextureAtlasDisabled` 只是同名功能开关，不是类引用。
- `AtlasRegion`（core Kotlin）：只被 `TextureAtlas` 使用；Android 侧另有同名的 shader 资源类，不在本项范围。
- `BufferedReaderImpl`：全仓只出现在自身文件 + `api-baseline.txt`；没有 `new BufferedReaderImpl`。
- `PlatformResolver`：全仓只出现在自身文件 + `api-baseline.txt`；没有 `PlatformResolver.a()` 调用。
- `RunnableQueue`：全仓只出现在自身文件 + `api-baseline.txt`；`GameLogic` 的字段是 `ConcurrentLinkedQueue`，不是 `RunnableQueue`。
- `ProfilerTimer`：全仓只出现在自身文件 + `docs/API-MAP.md` + 清单/基线；没有调用点。
- `LogicBooleanActionFilter`：全仓只出现在自身文件 + 清单/基线；没有 `new`/`instanceof`/反射字符串。
- `NetworkSocketsTest`：只出现在自身文件 + `api-baseline.txt`；不是产品代码。

待补：

- L2 字节码引用（需 JDK + 编译产物）。
- `Class.forName` 动态拼接类名的扫描（目前只做了字面量）。
- 外部模组是否直接 import 这些类（mod-api 不 import core，但外部 mod 可能）。

---

## 3. 删除类的门禁处理

### 3.1 API 门禁：public 类删除是 FAIL

`scripts/verify-api.sh` 的规则：

- public/protected 类被删除 → **FAIL**（`SEMANTIC=1` 不降级类删除）。
- 当前 `check.sh` 只检查 `rewritten-files.txt` 的目标前缀；文件不在清单里，
  删除不会被这个门禁看到。
- `verify-api --all` 会检查全量基线，删除会 FAIL。

**因此：**

- **A 类**（Kotlin，无 API 基线）：无影响。
- **B 类**（不在 rewritten）：`check.sh` 通过；`--all` 预期 FAIL，需在施工记录里注明。
- **C 类**（在 rewritten）：必须在同一提交里从 `rewritten-files.txt` 移除路径，
  否则 `check.sh` FAIL；移除后该类不再被 API 门禁保护，必须在账本记录“已删除”。

**建议的长期做法：** 新增 `scripts/api-removals.txt`，列出「已批准删除的公开类」，
让 `verify-api.sh --all` 对这些类报 WARN/INFO 而不是 FAIL。
这是工具改动，属于 D0；不做的话，`--all` 不能作为删除批次的判据。

### 3.2 strict / 字节码基线：删除 C 类会 MISSING

`bytecode-baseline.py --check` 从 `bytecode-strict-files.txt` 推导类清单；
删除 strict 类会导致 `[MISSING]` 并 FAIL。

**处理方式（按优先级）：**

1. **推荐：新增 `scripts/bytecode-removals.txt`**
   - 每行一个已批准删除的 FQCN；
   - `bytecode-baseline.py --check` 对列表中的 missing 类跳过（打印 `REMOVED`），
     其他 missing 仍 FAIL；
   - 该文件与 `INHERITED-SYMBOLS.md` 的删除记录一一对应；
   - 需要改 `bytecode-baseline.py`（工具代码），不改 core。
2. **备选：删除专用提交 + `--write` 重写基线**
   - 只在删除提交上跑 `python3 scripts/bytecode-baseline.py --write`；
   - diff `bytecode-baseline.txt`，确认只少了被删类的行，没有其他漂移；
   - 缺点：基线是“原始快照”，重写会掩盖同期其他变化，不如 allowlist 可审计。
3. **默认：不要删 C 类。** `ProfilerTimer`/`LogicBooleanActionFilter` 保留，
   成本最低。

### 3.3 清单与文档

| 对象 | A 类 | B 类 | C 类 |
| --- | --- | --- | --- |
| `rewritten-files.txt` | 无 | 无（不在清单） | 删除对应行 |
| `bytecode-strict-files.txt` | 无 | 无 | 删除对应行 |
| `bytecode-baseline.txt` | 无 | 无 | allowlist 或 `--write` |
| `api-baseline.txt` | 无 | **不删行**（历史快照） | **不删行** |
| `docs/API-MAP.md` | 无 | 无 | 重新生成（`gen-api-map.py`） |
| `INHERITED-SYMBOLS.md` | 记录删除 | 记录删除 | 记录删除 + 批准人 |
| `differential-smoke.golden.txt` | 不动 | 不动 | 不动（无行为变化） |
| `coverage-report.py` | 分母变化 | 分母变化 | 分母变化 |

**账本格式建议**（在 `INHERITED-SYMBOLS.md` 增加一节）：

```markdown
## 四、已删除的继承符号

| 符号 | 类型 | 删除批次 | 提交 | 理由 | 确认 |
| --- | --- | --- | --- | --- | --- |
| `com.corrodinggames.rts.gameFramework.utility.RunnableQueue` | 类 | D2 | `<sha>` | 源码/字节码零引用，纯遗留队列 | 用户确认 core 非 mod ABI |
```

### 3.4 为什么不能只删文件

- `check.sh` 的 API 步骤会因 rewritten 目标缺失而报“基线中找不到类”或 FAIL；
- `gates-all.sh` 的字节码基线会对 strict 缺失报 `MISSING`；
- `gen-api-map.py --check` 会因文档未更新而失败；
- 删除公开类会让外部 mod 编译失败（如果 core 是 mod ABI）。

---

## 4. 子批拆分与施工顺序

```
D0 判定与工具（不改 core）
 ├ D0.1 死代码报告（L1–L4）
 ├ D0.2 决定 bytecode/api removal allowlist 政策
 └ D0.3 记录候选矩阵与批准
        ↓
D1 A 类删除（无门禁负担）
 └ D1.1 TextureAtlas.kt + AtlasRegion.kt
        ↓
D2 B 类公开零引用 Java（需 mod ABI 确认）
 ├ D2.1 BufferedReaderImpl
 ├ D2.2 PlatformResolver
 └ D2.3 RunnableQueue
        ↓
D3 单字母包
 ├ D3.1 game.units.g → game.units.effects
 ├ D3.2 statistics.a（本批不做，条件项）
 └ D3.3 net.rudp 排除/边界（不改代码）
        ↓
D4 单类包归位（按 S1/network 批次执行，不重复）
        ↓
D5 测试/诊断代码归位（不删）
 └ debug/test → core/src/test/java
        ↓
D6 收尾：API-MAP、账本、基线、full gates
```

**建议本轮范围：D0 + D1 + D2（需确认）+ D3.1 + D3.3。**
D3.2、D5 视用户确认；C 类删除（`ProfilerTimer`/`LogicBooleanActionFilter`）默认不做。

---

## 5. 逐项施工

### D0.1 死代码报告

**产物：** 一张候选表（本文件第 1.3 节）+ 每类的 L1–L4 证据。

**命令：**

```bash
# L1 源码
grep -rnw 'ClassName' --include='*.java' --include='*.kt' \
  core/src desktop/src ui/src android/src mod-api mod-tools tests

# L3 全仓字符串（含配置/资源/脚本）
grep -rn 'ClassName' --exclude-dir=.git --exclude='*.class' .

# L3 反射入口
grep -rn 'Class.forName\|getDeclaredMethod\|ServiceLoader' \
  --include='*.java' --include='*.kt' core/src desktop/src ui/src android/src

# L2 字节码（需 JDK/编译产物）
find core/build/classes/java/main desktop/build/classes -name '*.class' -print0 \
  | xargs -0 javap -c -p 2>/dev/null | grep -n 'ClassName'
```

**判定：** 只有 L1+L2+L3（A 类）或 L1–L4（B 类）全部为零，才进入删除。

### D1.1 删除 `TextureAtlas.kt` / `AtlasRegion.kt`

**文件：**

- `core/src/main/kotlin/com/corrodinggames/rts/gameFramework/graphics/opengl/TextureAtlas.kt`（174 行）
- `core/src/main/kotlin/com/corrodinggames/rts/gameFramework/graphics/opengl/AtlasRegion.kt`（23 行）

**依据：**

- 两文件合计 197 行；`AtlasRegion` 只被 `TextureAtlas` 引用；
- 不在 `rewritten-files.txt`/`bytecode-strict-files.txt`；
- 不在 `api-baseline.txt`/`bytecode-baseline.txt`（Kotlin 输出不在 `classes/java/main`）；
- 无反射字符串；
- `GameEngine.isTextureAtlasDisabled` 只是功能开关，不是类引用。

**动作：**

1. 删除两个文件；`graphics/opengl` 目录变空后删除目录。
2. 保留 `GameEngine.isTextureAtlasDisabled` 字段（public，删它属于 API 变更）；
   在账本记录“字段已无实现，保留兼容”。
3. 不更新任何清单/基线。

**行为边界：**

- 两个类没有静态初始化副作用、没有线程、没有 native 调用。
- 如果未来要恢复 atlas 功能，需要从 git 历史取回；需用户确认这不是“暂时下线”。

**验证：** 编译、`jar tf` 无 `TextureAtlas`/`AtlasRegion`、headless、桌面启动、菜单/地图/战斗一帧。

**回滚：** 恢复两个文件即可；无清单变更。

### D2.1 删除 `BufferedReaderImpl`

**文件：** `.../gameFramework/utility/BufferedReaderImpl.java`（288 行）

**依据：**

- 零源码引用；全仓只出现在自身文件 + `api-baseline.txt`；
- 不在 rewritten/strict/bytecode 基线；
- 没有 `new BufferedReaderImpl`、没有 `Class.forName` 字符串。

**动作：**

1. 删除文件。
2. 不改 `api-baseline.txt`（历史快照）。
3. 不改 rewritten/strict（本来就没有）。
4. 在账本记录删除。
5. `verify-api --all` 预期报 `非 private 类被删除`；在施工记录中标注为“已批准删除”。

**风险：** 公开类，外部 mod 若直接使用会编译失败；需 mod ABI 确认。

**验证：** 编译所有模块、`FileHelper`/存档路径、headless、`SAVE_CORPUS`、smoke。

### D2.2 删除 `PlatformResolver`

**文件：** `.../gameFramework/PlatformResolver.java`（27 行）

**依据：** 零引用；只有 `Platform` 枚举解析；`GameEngine` 直接用 `Platform`。
**动作：** 删除；不改基线；账本记录。
**风险：** 公开工具类；外部可能用它判断 OS。
**验证：** 编译、headless、桌面启动（`os.name` 分支已由 `Platform` 提供）。

### D2.3 删除 `RunnableQueue`

**文件：** `.../gameFramework/utility/RunnableQueue.java`（24 行）

**依据：** 零引用；`GameLogic.gameThreadRunnableQueue` 的类型是
`ConcurrentLinkedQueue`，不是 `RunnableQueue`。
**动作：** 删除；不改基线；账本记录。
**风险：** 公开工具类；外部可能用它做线程队列。
**验证：** 编译、`GameLogic` 启动/线程 tick、headless、2400 tick。

### D3.1 `game.units.g` → `game.units.effects`

**文件：** 5 个类改 `package`；4 条 import：

- `game/units/OrderableUnit.java`（`AirUnitEffectManager`）
- `game/units/actions/AbstractUnitAction.java`（`SpecialActionBlockEffect`）
- `game/units/custom/logic/actions/UnitStatsAction.java`（`SpecialActionBlockEffect`，strict）
- `gameFramework/ui/GameInterfaceRenderer.java`（`SpecialActionBlockEffect`）

**动作：** 移动文件到 `game/units/effects/`，改 package/import；类名不变。

**行为边界：**

- 只改包/import；类名、字段、方法体、序列化顺序不变。
- 已确认这些类没有 `getClass().getName()`/`Class.forName` 依赖。
- `UnitStatsAction` 在 strict 清单；包移动后跑 `verify-bytecode-rewritten.sh --all`，
  若出现方法体 DIFF，回退本项，不改 strict 清单。

**API 影响：** 5 个 public 类 FQCN 变化；仓库内 `ui`/`desktop`/`android`/`mod-api` 零引用；
`api-baseline.txt` 旧类会在 `--all` 下报删除，新类报新增。
**验证：** 编译、strict `--all`、smoke、2400 tick、headless、手动进游戏。
**回滚：** 恢复包/import；无基线变更。

### D3.2 `gameFramework.statistics.a`（条件项，建议不做）

**文件：** `statistics/a/BasicUIElement.java`（空子类，被 `GameUI` 引用）。

**动作：**

- 方案 A：移动到 `gameFramework/ui/widgets/BasicUIElement.java`，改 `GameUI` import。
- 方案 B：把 `new BasicUIElement()` 改为 `new UIElement()`，删除类。

**为什么本批不做：**

- `GameUI` 在 strict + rewritten 清单；改它的类型引用会导致严格字节码 DIFF；
- `BasicUIElement` 是空类，没有行为，但类型层级变化属于 API 变更；
- 收益（消除一个单字母包）小于动 strict 金丝雀的风险。

**建议：** 等 `GameUI` 拆分/退出 strict 后，再和 `statistics` 包归并一起做。

### D3.3 `net.rudp` 边界（不改代码）

**现状：** 28 文件 / 2,997 行，vendored 第三方 RUDP；
`net.rudp` 包内已有 `JADX INFO: loaded from: net/rudp/...` 标记；
3 个 network 类 import 它。

**建议：**

- **排除在 core 改造之外**：不做改名、不做结构拆分、不计入覆盖率分母。
- 在 `scripts/coverage-report.py` / 命名 lint 中增加排除规则（工具改动，D0）。
- 未来若需要隔离，拆成独立 Gradle 模块；本批不做。

**为什么不是删除：** 传输仍在使用（`ConnectionAcceptor`/`SendWorker`），不能删。

### D4 单类包归位

按 S1/network 批次执行，本批不重复：

- `path` → `pathfinding`（S1.2）
- `utility/saf` → `file`（S1.3）
- `network/debug` → `network`（network N1.0）
- `units/bug` → `units/land`（S1.5）

### D5 `debug/test` 归位（不删）

**现状：** 14 个文件在 `core/src/main/java/com/corrodinggames/rts/debug/test/`；
`tests/HeadlessBoot.java` import 其中 `GameLogicTest`/`Assert` 等。

**动作：**

1. 移动到 `core/src/test/java/.../debug/test/`（FQCN 不变）。
2. 在 `scripts/run-headless-differential.sh` 的 `new_cp` 中加入
   `core/build/classes/java/test`，并让 `:core:compileTestJava` 参与构建。
3. `NetworkSocketsTest` 一并移过去；它仍不是门禁，只作为手动压力测试。
4. 处理原版 classes 中同名 `debug/test` 类的 classpath 冲突（原版 main 里仍有这些类）。

**风险：** 无头差分 classpath 变化；需要专门验证。
**建议：** 独立提交，放在 D1/D2 之后；如果 classpath 冲突难解，保留现状，只记录。

---

## 6. 行为保持边界

1. A 类删除：类从未被加载/调用，删除不改变运行时行为；不删同名功能开关字段。
2. B 类删除：同上，但公开 API 面缩小；外部 mod 可能编译失败。
3. C 类删除（若批准）：strict 保证消失；必须用差分/金标补位，并在账本记录。
4. 包改名：只改 `package`/`import`；类名、方法体、字段、序列化顺序不变。
5. 不改 `GameEngine.isTextureAtlasDisabled` 字段；不删 `R`、入口点、测试 harness。
6. 不把“看起来没用”的方法/字段一起删；本批只删整类，且逐类审批。

---

## 7. 验证矩阵

| 子批 | 编译 | 字节码引用 | jar 缺失 | API | bytecode 基线 | headless | smoke | 2400 tick | 手动 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| D1.1 | 必跑 | 必跑 | 必跑 | — | — | 必跑 | 必跑 | — | 桌面启动 |
| D2.x | 必跑 | 必跑 | 必跑 | `--all` 记录预期 | — | 必跑 | 必跑 | 必跑 | 菜单/地图 |
| D3.1 | 必跑 | — | — | 必跑 | strict `--all` | 必跑 | 必跑 | 必跑 | 游戏内 |
| D3.2 | 条件 | — | — | — | strict 关注 | — | — | — | — |
| D5 | 必跑 | — | — | — | — | 必跑 | 必跑 | — | 无头差分 |

命令：

```bash
./gradlew --no-daemon :core:compileJava :core:compileKotlin \
  :desktop:compileKotlin :ui:compileKotlin :android:compileDebugKotlin
SEMANTIC=1 bash scripts/verify-api-rewritten.sh
bash scripts/verify-bytecode-rewritten.sh
bash scripts/verify-bytecode-rewritten.sh --all      # D3.1 必跑
python3 scripts/bytecode-baseline.py --check
python3 scripts/gen-api-map.py --check
./gradlew --no-daemon :desktop:headlessVerification
bash scripts/run-differential-smoke.sh
MATCH=1 MATCH_TICKS=2400 SKIP_COMPILE=1 SKIP_REFERENCE=1 bash scripts/check.sh
JAVA_HOME=<jdk25> GRADLE=./gradlew bash scripts/gates-all.sh full
```

**明确：** 删除类后，`verify-api --all` 对 public 类报 FAIL 是**预期的**；
要么在施工记录中标注，要么先做 `api-removals.txt` allowlist。
不能把 `--all` 的 FAIL 当成“无关噪声”忽略。

---

## 8. 回滚点

- D1/D2 每个类一个提交；回滚 = 恢复文件。
- D3.1 一个提交；回滚 = 恢复包/import。
- 若使用 `bytecode-removals.txt`，回滚时同时移除 allowlist 条目。
- 若使用 `bytecode-baseline.py --write`，回滚时同时恢复 `bytecode-baseline.txt`。
- 账本行随删除提交一起加；回滚时一起删。
- 任何删除导致 headless/菜单/地图出现 `NoClassDefFoundError`，立即回滚。

---

## 9. 需要用户确认的取舍

1. **core 的非 `mod-api` 公开类是否属于外部 mod ABI？**
   如果是，D2（`BufferedReaderImpl`/`PlatformResolver`/`RunnableQueue`）全部不做；
   只做 D1（`TextureAtlas`/`AtlasRegion`）和 D3.1。
2. **`TextureAtlas` 是死代码还是暂停的 atlas 功能？**
   `GameEngine.isTextureAtlasDisabled` 字段仍存在，可能是保留功能。
   如果未来还要恢复 atlas，建议不删，只标记 `@Deprecated` 或移入 `legacy` 包。
3. **`ProfilerTimer`/`LogicBooleanActionFilter` 是否删除？**
   建议保留：它们是 strict + rewritten 类，删除要动三套清单/基线，
   收益只有 117 行，风险不划算。
4. **删除公开类的门禁政策：allowlist 还是重写基线？**
   建议新增 `scripts/bytecode-removals.txt` + `scripts/api-removals.txt`，
   让 `--all` 仍然有意义；不推荐直接 `--write` 重写 `bytecode-baseline.txt`。
5. **`api-baseline.txt` 是否允许删行？**
   建议不允许：它是原始 API 快照；删除记录放账本/removal allowlist。
6. **`statistics/a` 与 `BasicUIElement` 是否本批处理？**
   建议不处理：`GameUI` 在 strict，动它不划算；等 UI 批次。
7. **`debug/test` 是删除还是移到测试源集？**
   建议移动，不删除；`tests/HeadlessBoot` 还在用。
8. **`NetworkSocketsTest` 是保留还是删除？**
   建议移到测试源集保留；它是目前唯一的网络压力测试，虽然不在门禁里。
9. **`AtlasRegion` 与 Android 同名类如何处理？**
   core 的 `graphics/opengl/AtlasRegion.kt` 随 `TextureAtlas` 删除；
   Android 的 `com.corrodinggames.rts.gameFramework.android.graphics.opengl.AtlasRegion.java`
   是 shader 资源类，仍在用，不能删。两者只是同名，不同职责。
10. **`net.rudp` 是否明确排除？**
    建议排除：vendored 第三方、已语义命名、传输仍在用；不删、不改、不进覆盖率分母。
11. **单字母包 `units/g` 与 S1.1 重复怎么办？**
    如果 S1.1 已执行，本批跳过；如果没有，本批执行，并在 S1 文档标注“已由 D3.1 完成”。
12. **`verify-api --all` 的预期 FAIL 是否接受？**
    如果不接受，必须先做 `api-removals.txt` 工具改动，再删公开类。

---

## 10. 施工检查清单

- [ ] D0 候选表完成，每类有 L1–L3 证据；公开类有 L4 结论。
- [ ] 用户确认 core 是否属于 mod ABI。
- [ ] 用户确认 `TextureAtlas` 是否保留 atlas 功能。
- [ ] D1 删除后 `jar tf` 无该类，headless/桌面启动通过。
- [ ] D2 每个类单独提交，`verify-api --all` 的 FAIL 已记录为预期。
- [ ] D3.1 后 `UnitStatsAction` 的 strict 检查通过；否则回退。
- [ ] D5 的 classpath 变更通过 `headlessVerification`。
- [ ] 账本增加删除记录，包含提交号、理由、批准人。
- [ ] `bytecode-baseline.py --check` 和 `gen-api-map.py --check` 通过。
- [ ] 未修改 `api-baseline.txt`；未在无批准时重写 `bytecode-baseline.txt`。
- [ ] `gates-all.sh full` 通过；`differential-smoke.golden.txt` 未变。
