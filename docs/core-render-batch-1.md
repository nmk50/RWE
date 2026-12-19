# 渲染抽象结构批次施工说明（R0–R2）

> 定位：把方案里的「第 42 批 渲染抽象」细化成可施工的结构说明。
> 基线：`dae786c`。本文件只描述施工，不改代码。
> 前置：当前沙箱没有 JDK 25、没有 Android SDK，也没有 GPU；
> 渲染相关的编译、差分和截图结论都标注为「待环境验证」。
> 总方案见 [core-refactor-plan.md](core-refactor-plan.md)。

**涉及的主要文件**

- [GraphicsEngine.kt](../core/src/main/kotlin/com/corrodinggames/rts/gameFramework/graphics/GraphicsEngine.kt)（接口，61 个方法，其中 56 个短名）
- [SkiaGraphicsEngine.kt](../core/src/main/kotlin/io/github/rwx/render/SkiaGraphicsEngine.kt)（653 行）
- [Paint.kt](../core/src/main/kotlin/io/github/rwx/render/canvas/Paint.kt)（583 行）
- [Texture.kt](../core/src/main/kotlin/com/corrodinggames/rts/gameFramework/graphics/Texture.kt)（399 行）
- [GamePaint.kt](../core/src/main/kotlin/com/corrodinggames/rts/gameFramework/graphics/GamePaint.kt)
- [SkiaResources.kt](../core/src/main/kotlin/io/github/rwx/render/SkiaResources.kt)
- [SkiaPaintAdapter.kt](../core/src/main/kotlin/io/github/rwx/render/SkiaPaintAdapter.kt)
- [AndroidGraphicsEngine.kt](../android/src/main/kotlin/io/github/rwx/AndroidGraphicsEngine.kt)
- [HeadlessGameSession.kt](../desktop/src/main/kotlin/io/github/rwx/headless/HeadlessGameSession.kt)

---

## 0. 结论先行

1. **当前渲染没有任何行为差分。** `HeadlessGameSession` 在 `updateFrame` 里把
   `engine.shouldSkipNextDraw = true`（[HeadlessGameSession.kt:81](../desktop/src/main/kotlin/io/github/rwx/headless/HeadlessGameSession.kt#L81)），
   `GameLogic` 因此跳过 `drawThreadSafe`（[GameLogic.java:1408](../core/src/main/java/com/corrodinggames/rts/game/GameLogic.java#L1408)）。
   `:desktop:headlessVerification` 只做启动、存档往返和原版存档读取，不画一帧。
2. **`MATCH` 也不覆盖渲染。** 它比较的是模拟状态哈希，不是 draw call 或像素；
   不能用「MATCH 通过」证明渲染重构正确。
3. **无 GPU 也可以做渲染差分。** 两条可行路径：
   - **RenderCommandDiff**：用动态代理包住 `GraphicsEngine`，记录 draw call 序列与参数，
     再委托给真实的 `SkiaGraphicsEngine`；CPU 执行，不需要 GPU。
   - **软件光栅像素金标**：`Surface.makeRasterN32Premul` + Skia CPU 渲染，输出 PNG/像素哈希。
     只能做「重写版自身基线」，不能和原版 OpenGL/Android 逐像素对比。
4. **本批先做 JVM-only 的内部拆分，不动 `GraphicsEngine` 接口。**
   接口有 61 个方法（56 个短名）、被 33 个文件引用、有 Skia/Android 两个实现；改签名必须同步
   Android 后端，而当前环境没有 Android SDK。先把 `SkiaGraphicsEngine` 拆成
   `SkiaFrameState` + `SkiaTextRenderer`，风险可控且不影响 Android。
5. **`Paint` 文本测量拆分（R3）与 Android 共享，建议放到 R1/R2 之后**，
   或用纯文本度量金标 + Android 模拟器人工验证后再做。

---

## 1. 范围与依赖边

### 1.1 规模与扇出

| 项 | 数值 |
| --- | ---: |
| `io.github.rwx.render` Kotlin 文件 | 20 |
| 代码行 | 2,773 |
| `gameFramework.graphics` Kotlin 文件 | 8 / 954 行 |
| `gameFramework.graphics` Java 文件 | 5 / 415 行 |
| `GraphicsEngine` 引用文件 | 33 |
| `Texture` 引用文件 | 127 |
| `Paint` 引用文件 | 95（Java import 77） |
| `ArgbColor` 引用文件 | 62（Java import 58） |
| `Rect` / `RectF` 引用文件 | 90 / 47 |
| `GamePaint` 引用文件 | 33 |
| `SkiaGraphicsEngine` | 653 行 |
| `Paint` | 583 行 |
| `Texture` | 399 行 |

### 1.2 关键依赖边

当前是**双向依赖**，不是单向分层：

| 方向 | 内容 |
| --- | --- |
| `io.github.rwx.render` → `gameFramework.graphics` | `GraphicsEngine`、`Texture`、`GamePaint`、`ShaderProgram`、`BlendMode`、`TeamColorFilter`、`GraphicsBackendCapabilities`、`RenderTargetMode` 等 17 处 import |
| `gameFramework.graphics` → `io.github.rwx.render.canvas` | `Paint`、`Typeface`、`ColorFilter`、`DisplacementEffect`、`CanvasBlendMode` 等 7 处 |
| 遗留 Java → `render.canvas` | `Paint` 77、`ArgbColor` 58、`Typeface` 8、`CanvasBlendMode` 7 等 |
| `SkiaGraphicsEngine` → `GamePaint` | 2 处 `as? GamePaint` 取 `shaderProgram()` |
| `SkiaPaintAdapter` → legacy `BlendMode`/`TeamColorFilter` | 队伍色/叠加色过滤 |
| `AndroidGraphicsEngine` → legacy `graphics.*` / `m.GraphicsContext` | 通配 import + Android GL 上下文 |

**结论：** 彻底反转（把 `GraphicsEngine`/`Texture`/`GamePaint` 移到 `io.github.rwx.render`）
要改 127/33 个引用文件，并同步 Android 后端和 API 基线，属于多批次工程，
不在本批。本批只做 `SkiaGraphicsEngine` 与 `Paint` 的内部职责拆分，**FQCN 和公共签名不变**。

### 1.3 本批要处理的边

| 边 | 处理 |
| --- | --- |
| `SkiaGraphicsEngine` 内部状态/绘制/文本混在一起 | R1 拆出 `SkiaFrameState`，R2 拆出 `SkiaTextRenderer` |
| `Paint` 状态与文本测量混在一起 | R3（条件项）拆出 `PaintTextLayout` |
| `io.github.rwx.render` ↔ `gameFramework.graphics` 循环 | 本批不处理，记录为 R5 |
| `SkiaGraphicsEngine` → `GamePaint` 强转 | 本批不处理；R5 用接口替换 |

---

## 2. 子批拆分与先后顺序

```
R0 覆盖补齐（前置）
 ├ R0.1 文本度量金标（fake provider，纯 CPU）
 ├ R0.2 RenderCommandDiff（代理 + Skia 软件光栅）
 └ R0.3 软件光栅像素金标（可选）
        ↓
R1 SkiaFrameState（JVM-only）
        ↓
R2 SkiaTextRenderer（JVM-only）
        ↓
R3 Paint 文本测量拆分（与 Android 共享，条件项）
        ↓
R4 SkiaImageRenderer（图像批处理/采样，下一批）
R5 包边界与角色接口（后续）
R6 Android 后端对齐（需 Android SDK/模拟器）
```

**本轮施工范围：R0 + R1 + R2。**
R3 只有在「接受纯文本金标 + 无 Android 编译」或「Android 环境可用」时才做；
R4/R5/R6 不在本轮。

**停点：** R1 完成跑一次 RenderCommandDiff；R2 完成再跑一次。
任何一次 diff 出现非预期差异，回退该子批，不改金标。

---

## 3. R0：覆盖补齐

### R0.1 文本度量金标

**目标：** 在无 GPU、无真实字体依赖的情况下，锁定 `Paint` 的文本测量行为。

**做法：**

1. 新增 `tests/RenderTextDiff.java`（Java，反射调用，模式同 `SaveRoundTrip`）。
2. 通过反射安装一个确定性的 `GameFontMetricsProvider`：
   - `lineHeight(size) = size * 1.2`
   - `textWidth(text, size) = text.length * size * 0.6`
3. 构造测试矩阵：
   - 空串、ASCII、中文、emoji、混合换行；
   - `textSize` 8/16/24/48；
   - `textScaleX` 0.5/1/2；
   - `fakeBold`/`antiAlias`/`subpixel` 开关；
   - `measureText`、`breakText`、`getTextWidths`、`getTextBounds`、`FontMetrics`。
4. 输出每个用例的 width/height/breakCount 与总哈希 `TEXT_METRICS_HASH`。
5. 基线提交记录一次，重构提交再跑一次；差异即失败。

**覆盖：** `Paint` 文本测量逻辑（R3 的主要风险面）。
**不覆盖：** 真实字体字形、Skia 文本绘制、Android 字体。

### R0.2 RenderCommandDiff

**目标：** 记录一帧的 draw call 序列与参数，在重构前后比较，验证「画的东西和顺序不变」。

**做法：**

1. 新增 `tests/RenderCommandDiff.java`，用 `java.lang.reflect.Proxy` 包住
   `GraphicsEngine` 接口：
   - `InvocationHandler` 记录 `methodName` + 归一化参数；
   - 调用真实 `SkiaGraphicsEngine`；
   - 返回 `GraphicsEngine`/`Texture` 时继续包装/分配稳定 id。
2. 用 `Surface.makeRasterN32Premul(640, 480)` 作为 CPU 目标，调用
   `SkiaGraphicsEngine.render(canvas, 640, 480) { proxy -> ... }`。
   注意 `render` 回调传入的是真实引擎；必须先把 `GameEngine.graphicsEngine` 和
   `GameLogic.renderGraphicsEngine` 都指向 proxy，再在回调里调用
   `drawThreadSafe`，否则记录不到 draw call。
3. 场景来源：
   - headless session 启动一张固定地图，step 到固定 tick；
   - 通过反射调用 `GameLogic.drawThreadSafe(0f)`，让 proxy 记录整帧；
   - 最少覆盖：菜单/战斗室一帧、游戏内一帧、相机缩放/平移后一帧。
4. 参数归一化：
   - `Texture` → 稳定 id（创建顺序或 identity map）；
   - `Paint` → color/alpha/style/strokeWidth/textSize/typeface key/blend/filter；
   - `Rect`/`RectF` → 4 个 float；
   - `float[]` → 拷贝后按元素记录；
   - `String` → 原文；
   - `null` → 显式标记。
5. 输出 `RENDER_COMMAND_HASH`；基线提交/重构提交比较。

**覆盖：** draw 调用顺序、参数、状态栈、裁剪、文本、纹理绑定。
**不覆盖：** 像素级抗锯齿差异、GPU/Android 后端。

**可行性风险：** Kotlin 接口的默认方法、`render` 是具体类方法（不在接口里），
需要用一个 `Function1` 作为 draw 回调。若 `GraphicsEngine` 的默认方法被编译成
`DefaultImpls` 静态调用，代理会漏记这些调用；必须先 `javap` 检查，必要时改为
手写 `DelegatingGraphicsEngine`（实现 61 个方法，工作量大但可控）。

### R0.3 软件光栅像素金标（可选）

**目标：** 在 CPU 上用 Skia 软件光栅渲染一帧，输出 PNG 或像素哈希。
**做法：** 同 R0.2 的 `Surface`，`makeImageSnapshot().encodeToData(PNG)`，比较字节/像素哈希。
**限制：**
- 只能和「重构前的重写版」比较，不能和原版 OpenGL/Android 比较；
- 字体、AA、平台 Skia 版本会影响像素；必须固定 CI 镜像；
- 建议作为 R1/R2 的辅助证据，不作唯一判据。

---

## 4. R1：拆出 `SkiaFrameState`

### 4.1 目标

把 `SkiaGraphicsEngine` 里的「画布借用 + 状态栈 + 变换 + 裁剪」抽成
`internal class SkiaFrameState`，让引擎只保留绘制/纹理/文本入口。

### 4.2 搬移范围

**字段：**

- `state`、`appliedState`
- `frameBaseMatrix`、`frameStateRestoreCount`
- `states`（`ArrayDeque<CanvasState>`）

**方法：**

- `i()` / `j()` / `k()` / `l()`：save/restore
- `a(f, f2, f3)`：rotate
- `a(f, f2)`、`a(f, f2, f3, f4)`：scale / scale+translate
- `b(f, f2)`：translate
- `a(Rect)` / `a(RectF)`：clip
- 私有 `clip`、`concat`、`applyState`

**保留在引擎：**

- `render(canvas, width, height, draw)` 的 canvas 借用与 save/restore 外层
- `withCanvas` 的 foreign target 像素同步、target 分支、`restoreToCount`
- `o()`/`p()` 清屏/刷新、`m()`/`n()` 尺寸、纹理/文本/图像绘制

### 4.3 目标结构

```text
SkiaGraphicsEngine
  ├─ SkiaFrameState      # canvas 期间的逻辑状态：matrix/clips/save stack
  ├─ SkiaPaintAdapter    # 已有
  ├─ SkiaResources       # 已有
  ├─ SkiaAtlasBatch      # 已有
  └─ 绘制/文本入口
```

`SkiaFrameState` 与引擎的接口建议：

```kotlin
internal class SkiaFrameState {
    fun begin(canvas: Canvas, base: Matrix33)
    fun end()
    fun save(); fun restore()
    fun rotate(...); fun scale(...); fun translate(...)
    fun clip(rect: SkiaRect?)
    fun applyTo(canvas: Canvas, base: Matrix33)
    fun needsReapply(current: CanvasState): Boolean
    val current: CanvasState
}
```

具体签名可按实现调整，但**不能让 `SkiaFrameState` 反过来持有 `SkiaGraphicsEngine`**，
否则只是把耦合换了个位置。

### 4.4 行为保持边界

- `render()` 进入时的 `INITIAL_STATE`、`appliedState = null`、`states.clear()` 顺序不变。
- `frameBaseMatrix = canvas.localToDeviceAsMatrix33` 的取值时机不变。
- `withCanvas` 的优化路径不变：
  - `appliedState === state` 时不重建；
  - clips 不变时只更新 matrix；
  - clips 变化时 `restoreToCount(frameStateRestoreCount)` + `save()` + `applyState`。
- `clip` 的设备空间换算（`Clip(rect, state.matrix)`）不变。
- target 纹理分支的 `canvas.save()`/`applyState(canvas, canvas.localToDeviceAsMatrix33)` 不变。

### 4.5 验证

- 编译 `:core:compileKotlin :desktop:compileKotlin`。
- R0.1 文本金标（状态不影响文本，但保证回归）。
- R0.2 RenderCommandDiff：必须覆盖 `save/restore/translate/rotate/scale/clip`。
- R0.3 像素金标（可选）：相机缩放/平移后一帧。
- `:desktop:headlessVerification`。
- 手动桌面启动：缩放、拖动、窗口 resize、打开菜单。

### 4.6 风险与回滚

**风险：中。** frame state 是所有 draw 的公共路径，save/restore 计数错误会导致
整帧偏移/裁剪错误，但命令/像素金标能捕捉。
**回滚：** R1 单独提交；diff 失败整条回退，R0 保留。

---

## 5. R2：拆出 `SkiaTextRenderer`

### 5.1 目标

把文本绘制、文本对齐、文本行拆分、文本宽度测量从 `SkiaGraphicsEngine`
抽成 `internal class SkiaTextRenderer`。

### 5.2 搬移范围

- `a(str, f, f2, paint, paint2, f3)`
- `a(str, f, f2, paint)`
- `a(str, paint): Int`
- `b(str, paint): Int`
- 私有 `drawTextRows(...)`
- 私有 `alignedX(...)`
- 与 `SkiaFonts`/`SkiaPaintAdapter` 的文本配置调用

### 5.3 做法

1. `SkiaTextRenderer` 持有 `SkiaPaintAdapter` 与 `SkiaFonts`（从 `SkiaResources` 取）。
2. 引擎把 `withCanvas` 作为内部函数传入，或给 `SkiaTextRenderer` 一个
   `internal fun withCanvas(block: (Canvas) -> Unit)` 回调；不要让它持有整个引擎。
3. 引擎的 6 个文本方法改一行委托。
4. 文本测量仍走 `Paint`；R3 之前不改 `Paint`。

### 5.4 行为保持边界

- 文本行拆分规则不变（`\n`、自动换行、`maxWidth`）。
- `Paint.Align.LEFT/CENTER/RIGHT` 的对齐偏移不变。
- `paint2`（描边/阴影）与 `paint` 的绘制顺序不变。
- 文本宽度取整（`ceil`）与 `alignedX` 的浮点运算顺序不变。
- 不改字体缓存、不改 `SkiaFonts` 的 fallback。

### 5.5 验证

- R0.1 文本度量金标。
- R0.2 命令差分必须包含文本 draw call 与参数。
- R0.3 文本截图（可选）。
- 手动：游戏内 HUD、聊天、菜单、不同 DPI/字号。

### 5.6 风险与回滚

**风险：中低。** 文本路径独立，主要风险是换行/对齐的浮点顺序。
**回滚：** R2 单独提交；diff 失败回退，R1 保留。

---

## 6. R3（条件项）：拆出 `PaintTextLayout`

### 6.1 目标

把 `Paint` 的文本测量/断行逻辑从 583 行的状态对象中拆出，`Paint` 只保留
颜色/样式/字体属性，测量委托给 `internal object PaintTextLayout`。

### 6.2 搬移范围

- `a(str): Float`
- `a(chars, start, count, maxWidth, measuredWidth): Int`
- 私有 `a(str, i2)`、`a(chars, ...)`、`a(str, forwards, ...)`、`a(charSequence, ...)`
- `a(chars, ..., widths)`
- `a(str, start, end, rect)`
- 私有 `typefaceKey()`、`breakTextMeasured()`、`fillTextWidths()`
- `l()`/`m()`/`a(FontMetrics?)`/`n()`（行高/字体度量）可一并搬移

### 6.3 难点

`Paint` 的测量依赖私有字段（`textSize`、`textScaleX`、`fakeBold`、`flags`、`typeface`）。
建议：

- 新增 `internal data class PaintTextSpec(textSize, scaleX, fakeBold, flags, typefaceKey)`；
- `Paint` 用私有字段构造 spec，传给 `PaintTextLayout`；
- 不把 spec 暴露为 public API；Kotlin `internal` 不进入 Java 公共面。

### 6.4 行为保持边界

- `ceil` 取整位置不变；
- `measureForwards` 反转字符串的逻辑不变；
- 负 count、空串、越界异常的文本/类型不变；
- `TemporaryBuffer` 的复用与 `measuredWidth` 写回不变；
- `GameFontMetrics` 的 provider 调用次数/参数不变。

### 6.5 验证

- R0.1 文本度量金标（核心判据）。
- `:android:compileDebugKotlin`（需 Android SDK）。
- Android 模拟器人工打开 HUD/聊天/菜单，对比字号与换行。
- 桌面手动截图。

### 6.6 风险

**中。** `Paint` 被 Android 与桌面共享；测量逻辑有浮点/异常边界。
**建议：** 如果本轮没有 Android 编译/模拟器，R3 不做；先完成 R1/R2。

---

## 7. 后续批次（只给边界）

| 子批 | 内容 | 为什么不在本轮 |
| --- | --- | --- |
| R4 | `SkiaImageRenderer`：图像绘制变体、`tile`、`drawImage`、采样判断 | 与批处理/采样/纹理紧密耦合，需命令+像素金标先稳定 |
| R5 | 包边界与角色接口：`GraphicsEngine`/`Texture`/`GamePaint` 迁移到 `io.github.rwx.render`；拆 `TextureFactory`/`Canvas2D`/`TextOps` | 127/33 个引用文件，Android 后端与 API 基线都要动 |
| R6 | `AndroidGraphicsEngine` 对齐：移除 `graphics.*` 通配依赖，统一 `Paint` 语义 | 需 Android SDK/模拟器，当前环境不可验证 |
| R7 | 短名清理：`GraphicsEngine` 61 个方法（56 个短名）、`Texture` 58 个方法（36 个短名） | 纯改名，与结构批次分开，避免混在一起 |

---

## 8. 行为保持边界（全批统一）

1. **不改 `GraphicsEngine` 接口签名。** 61 个方法原样保留；本批只拆实现。
2. **不改 `Texture`、`Paint` 的公共 FQCN/方法签名。** 只搬内部实现，公共方法保留委托。
3. **不改 draw call 顺序、参数、状态栈语义。** `save/restore` 计数必须逐帧一致。
4. **不改纹理创建/缓存/释放顺序。** `SkiaResources` 的 `textures` 集合、
   `imports` LRU、`fallback` 初始化顺序不变。
5. **不改文本换行/对齐/取整。**
6. **不改 `shouldSkipNextDraw` 的生产语义。** 测试若需要渲染，用反射或测试专用入口，
   不让 headless 默认开始绘制。
7. **不改 Android 后端。** R1/R2 只在 Skia（JVM）后端内部；R3 才碰共享 `Paint`。

---

## 9. 对 API / strict / 账本 / 基线的影响

| 对象 | 影响 | 处理 |
| --- | --- | --- |
| `GraphicsEngine`（Kotlin） | 签名不变 | 无 API 变化 |
| `SkiaGraphicsEngine`（Kotlin） | 内部字段/方法搬移，公共方法保留 | 编译通过即可 |
| `Paint`（Kotlin） | R3 才动内部；公共方法签名不变 | 无 API 变化 |
| `Texture`（Kotlin） | 本批不动 | — |
| strict 清单 | 无 Kotlin 文件；只有 `GameModeType` 等 Java | 不受影响 |
| rewritten 清单 | 无 Kotlin 文件 | 不受影响 |
| `api-baseline.txt` | 只有 Java 签名里的 `Paint`/`GraphicsEngine` 描述符；FQCN 不变 | 不变 |
| `API-MAP.md` | 只映射 Java 公共 API | 不变 |
| `INHERITED-SYMBOLS.md` | `render.canvas` 映射保留；结构拆分不改符号名 | 不新增账本行 |
| `bytecode-baseline.txt` | 无 strict 变更 | 不更新 |
| `differential-smoke.golden.txt` | 与渲染无关 | 不动 |
| 新增 `render-command.golden.txt` / `render-frame.golden.txt` | R0 生成 | 只在渲染批次开关下比较 |

**重要：** 当前 `coverage-report.py` 只扫描 Java，Kotlin 渲染文件（`Paint`、`Texture`、
`GraphicsEngine`、`Skia*`）不在债务统计里。本批的结构收益不能从现有覆盖率报告体现，
需要单独用「文件行数/职责数」记录。

---

## 10. 验证矩阵

| 阶段 | 编译 | 文本金标 | 命令差分 | 像素金标 | headless | 桌面手动 | Android 编译/模拟器 |
| --- | --- | --- | --- | --- | --- | --- | --- |
| R0.1 | 必跑 | 必跑 | — | — | — | — | — |
| R0.2 | 必跑 | — | 必跑 | — | 必跑 | — | — |
| R0.3 | 必跑 | — | 必跑 | 可选 | 必跑 | — | — |
| R1 | 必跑 | 必跑 | 必跑 | 可选 | 必跑 | 必跑 | — |
| R2 | 必跑 | 必跑 | 必跑 | 可选 | 必跑 | 必跑 | — |
| R3 | 必跑 | 必跑 | 必跑 | 可选 | 必跑 | 必跑 | 必跑 |

命令：

```bash
./gradlew --no-daemon :core:compileKotlin :desktop:compileKotlin
./gradlew --no-daemon :desktop:headlessVerification
RENDER_TEXT=1 bash scripts/check.sh       # 新增，R0.1
RENDER_COMMAND=1 bash scripts/check.sh    # 新增，R0.2
RENDER_FRAME=1 bash scripts/check.sh      # 可选，R0.3
# Android（需 SDK）
./gradlew --no-daemon :android:compileDebugKotlin
```

**明确：** `MATCH=1` 对本批没有判据价值；不要用整局差分宣称渲染已验证。
**性能：** 本批不建立帧时间基线；如果担心回归，可加一个固定场景的
`System.nanoTime` 采样，但不作为通过/失败判据。

---

## 11. 回滚点

- R0 先落地，harness 独立于重构；R1/R2 失败时保留 R0。
- R1、R2 各自一个提交；回退只回退对应提交。
- 命令差分/像素金标失败时，**不允许**更新金标来「修」；必须回退代码或证明差异是预期的。
- R3 与 Android 共享，若 Android 编译/模拟器不可用，R3 不做。
- 任何阶段都不写 `bytecode-baseline.txt` 和 `api-baseline.txt`。

---

## 12. 需要用户确认的取舍

1. **`GraphicsEngine`/`Texture`/`GamePaint` 的包迁移是否在本批？**
   建议：不在。它们被 127/33 个文件引用，且 Android 后端必须同步；本批只做
   `SkiaGraphicsEngine`/`Paint` 内部拆分，FQCN 不变。
2. **渲染差分用「重写版自身金标」是否可接受？**
   建议：接受。原版是 OpenGL/Android 渲染，无法与 Skia 逐像素比较；
   命令差分 + 自身像素金标是当前最可靠的回归手段。
3. **无 Android SDK 时是否允许做 R3（共享 `Paint` 拆分）？**
   建议：不做。R3 放到 Android 编译/模拟器可用之后；本轮只做 R1/R2。
4. **是否接受动态代理作为 `GraphicsEngine` 记录器？**
   建议：先做 spike；如果 Kotlin 默认方法/返回类型包装不可控，退化为手写委托类。
5. **是否新增 `RENDER_TEXT` / `RENDER_COMMAND` / `RENDER_FRAME` 门禁开关？**
   建议：新增，默认不进 `quick`，在渲染批次和 `full` 中跑。
6. **是否允许测试代码反射调用 `GameLogic.drawThreadSafe` 和
   `SkiaGraphicsEngine.render`？**
   建议：允许。两者都是 public；不修改生产类的可见性，也不让 headless 默认真绘制。
7. **像素金标的平台范围？**
   建议：只承诺 Linux CI 镜像内稳定；Windows/macOS 字体/AA 差异不纳入门禁。
8. **是否接受本批不改 `GraphicsEngine` 的 56 个短方法名？**
   建议：接受。短名清理是独立改名批次，和结构拆分混在一起会让 diff 无法审。
9. **`SkiaGraphicsEngine` 拆到多细？**
   建议：本轮只拆 `SkiaFrameState` 和 `SkiaTextRenderer`；
   `SkiaImageRenderer` 留下批，因为图像批处理/采样风险最高。
10. **渲染性能是否需要门禁？**
    建议：本批不设硬门槛；只做一次固定场景的帧时间记录，供后续对比。

---

## 13. 施工检查清单

- [ ] JDK 25 可用，`:core:compileKotlin :desktop:compileKotlin` 通过。
- [ ] R0.1 文本金标在原版/重写版输出一致，golden 已记录。
- [ ] R0.2 命令差分能记录一帧，hash 稳定（连续跑两次一致）。
- [ ] R0.3 像素金标在同一 CI 镜像内稳定（可选）。
- [ ] R1 后 `SkiaGraphicsEngine` 的公共方法签名 diff 为 0。
- [ ] R1 后命令差分覆盖 save/restore/translate/rotate/scale/clip。
- [ ] R2 后文本 draw call 顺序与参数不变。
- [ ] R3 前确认 Android SDK/模拟器可用；否则跳过。
- [ ] 每阶段跑 `headlessVerification` 和桌面手动截图。
- [ ] 不更新 bytecode/API 基线；不修改 `differential-smoke.golden.txt`。
- [ ] 记录 `SkiaGraphicsEngine`、`Paint` 的行数变化，作为结构收益证据。
