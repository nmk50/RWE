# 重写规范与完成标准

本文件规定反编译代码语义化重写的命名规则、验证顺序和“做完”的判据。
目标是：任何一批改动，别人都能按同一套规则检查。

## 一、基本原则

1. **只改名字，不改行为。** 方法体、字段初始化、执行顺序、序列化顺序都不动。
2. **一次只做一个方法族。** 一个提交覆盖一个类或一个继承族，便于审阅和回退。
3. **用门禁证明，不靠肉眼。** 每个提交都要跑完第五节的全部检查。
4. **先统计影响面，再动手。** 用 `scripts/action-family-impact.py` 或
   `scripts/coverage-report.py` 找出调用点数量，再决定是否本批处理。

## 二、命名规则

### 字段

| 种类 | 规则 | 例子 |
| --- | --- | --- |
| 普通字段 | 小驼峰，说明“是什么” | `pendingActivation`、`waveNumber` |
| 布尔字段 | `is`/`has`/`should`/`can` 开头 | `isTriggered`、`hasSpawned` |
| 缓存字段 | `cached` 前缀 | `cachedText`、`cachedReloadCount` |
| 配置值 | 保留原配置键的含义 | `spawnChance`、`offsetRandomX` |

不要为了对齐原版而保留 `a`、`b`、`c` 这样的字段名。字段改名不影响存档格式，
因为存档只依赖读写顺序。

### 方法

| 种类 | 规则 | 例子 |
| --- | --- | --- |
| 取值 | `getX()` | `getUnitType()`、`getDisplayName()` |
| 判定 | `isX()` / `hasX()` / `canX()` / `shouldX()` | `isPlaying()`、`hasItems()` |
| 解析配置 | `parseX()` / `parse()` | `parseConfig()`、`parse()` |
| 惰性解析并缓存 | `resolveX()` / `resolve()` | `resolve()`、`resolveItems()` |
| 生成对象/效果 | `spawn()` / `createX()` | `spawn()`、`createUnitTypeReference()` |
| 状态变更 | 动词开头，不加 `do` | `play()`、`stop()`、`clear()`、`update()` |
| 回调 | `onX()` | `onRemoved()`、`onUnitClicked()` |
| 转换/格式化 | `formatX()` / `toX()` | `formatForUnit()`、`formatMessage()` |

一个类里避免两个方法只差大小写或单复数。重载可以同名，但参数含义要能区分。

### 工厂与静态方法

- 从配置文本构造：`parse(...)`
- 从已解析对象构造：`fromX(...)`
- 返回共享实例：`getX()` 或 `X.EMPTY`

### 参数与局部变量

- 参数名要说明用途：`baseUnit`、`targetUnit`、`includeQueue`。
- 允许保留 `f`、`f2`、`i`、`z` 这类短局部变量，但只在方法很短且含义明显时。
- 新写的代码不要引入单字母局部变量。

## 三、不能改的名字

以下名字即使很短也必须保留，否则会破坏语言或框架的语义：

1. **Object / Comparable 覆盖方法**：`equals`、`hashCode`、`toString`、`compareTo`。
2. **序列化回调**：`a(GameOutputStream)`、`a(GameInputStream)`。它们覆盖父类方法，
   改名会让存档读写失效。
3. **`finalize()`**：它覆盖 `Object.finalize()`。
4. **未一起处理的父类方法**：子类覆盖的方法要和父类同一批改名。父类不在本批时，
   子类保持原名，并在类注释里写明原因。
5. **外部命名协议**：配置键、存档字段名、网络包字段名、资源文件名。这些是数据格式，
   不是代码标识符。

## 四、覆盖方法族的安全做法

1. 用 `scripts/find-batch.py` 找候选（按证据分与调用图排序）；先找全继承关系，
   包括匿名类和内部类。`scripts/action-family-impact.py` 会解析源码继承链。
2. 用 `scripts/rename-plan.py plan <类名>` 看短方法和调用点数量。
3. 写一个映射文件（TSV：声明旧正则、声明新文本、调用旧正则、调用新文本；或 TOKEN 行）。
4. 预检：`scripts/rename-plan.py precheck <映射> <文件...>` —— 检查目标名占用
   （同签名冲突）、保留名/关键字、旧名重载重绑定风险、TOKEN 冲突、Kotlin 引用。
   `decl` 会自动先跑 precheck，有 ERROR 时拒绝执行（`--force` 可强制）。
5. 改声明：`scripts/rename-plan.py decl <映射> <文件...>`。
6. 编译，把错误输出存成文件，用 `scripts/rename-plan.py fix <映射> <编译日志>`
   只改报错的行；重复直到编译通过。
7. 验证：`scripts/rename-plan.py verify <映射> <文件...> --log <编译日志>`
   —— 源码残留 + 字节码审计（旧签名引用必须 0）+ 改动行核对（改动行 = 错误行 + 声明行）。
8. 注意 Kotlin 源码：`core/src/main/kotlin` 也会调用 Java 方法
   （fix 不解析 Kotlin 编译日志，需手工同步）。

## 五、验证顺序（每个提交都要跑）

```bash
JAVA_HOME=<jdk25> bash scripts/check.sh            # 编译 + API + 字节码 + 冒烟
JAVA_HOME=<jdk25> MATCH=1 MATCH_TICKS=2400 \
  SKIP_COMPILE=1 SKIP_REFERENCE=1 bash scripts/check.sh
```

顺序固定：

1. `:core:compileJava`
2. 语义化 API 门禁（`SEMANTIC=1`）
3. 原版字节码门禁（只对 `scripts/bytecode-strict-files.txt`）
4. 原版/重写版差分冒烟（14 个场景）
5. 整局差分（2400 tick，mission_1）

## 六、两个清单

| 文件 | 含义 | 进清单的条件 |
| --- | --- | --- |
| `scripts/rewritten-files.txt` | 已做语义化重写，签名受 API 门禁保护 | 改名完成、编译通过、API 门禁 FAIL 0 |
| `scripts/bytecode-strict-files.txt` | 方法体与原版逐方法等价 | 字节码门禁该文件 0 差异 |

新文件先进 `rewritten-files.txt`。只有在原版字节码门禁里 0 差异，才加入严格清单。

### 类 / 包迁移的映射清单

`scripts/bytecode-strict-files.txt` 里的文件如果换了包或改了 FQCN，门禁按新路径推导
出的类名在原版 classes 里找不到，会直接报 `[错误] 原版中找不到该类` 并失败。
这时在 `scripts/bytecode-class-map.txt` 追加一行：

```
旧FQCN<TAB>新FQCN
```

- 门禁据此到原版 classes 里按旧 FQCN 找对应类，再与新版按新 FQCN 取到的类比对。
- 原版归一化文本里指向旧 FQCN 的类型引用（如 `Lcom/x/old/Foo;`）会先改写成新 FQCN
  再比对：类换包后，引用它的严格类不会因为描述符写法不同而误报 DIFF；指令仍逐条比对。
- 映射只决定“按什么名字比”，归一化规则、DIFF 判定、允许清单和退出码都不变；
  映射后原版仍找不到类，照样失败。
- 嵌套类（`$1`、`$Inner`）各占一行；未命中的映射条目会被忽略。
- 不做映射、且原版找不到类时的行为与之前完全一致。

## 七、CI 基线

CI 没有原版 classes，所以用两份入库基线：

- `scripts/bytecode-baseline.txt`：严格清单类的归一化字节码哈希。
- `tests/differential-smoke.golden.txt`：14 个差分场景的金标轨迹。

更新顺序不能反：

1. 先过本地原版字节码门禁和 2400 tick 整局差分。
2. 再 `python3 scripts/bytecode-baseline.py --write`。
3. 再 `bash scripts/run-differential-smoke.sh --record`。

跳过第 1 步就把错误行为写进基线，CI 以后会一直放行。

## 八、完成标准

### 单个文件

满足全部条件才算完成：

- 没有单字母的方法名或字段名（`scripts/coverage-report.py` 的“短名”列不再计入该文件）。
- 仍保留的 `JADX INFO: renamed from` 注释只用于标注“原名是什么”，不算未完成。
  改名时要保留这条注释，方便对照原版。
- 在 `scripts/rewritten-files.txt` 里。
- 编译通过，API 门禁 FAIL 0。
- 如果方法体没有变化，在 `scripts/bytecode-strict-files.txt` 里。

### 单个批次

- 提交信息说明改了什么族、影响面数量、门禁结果。
- 字节码门禁：本批涉及的严格文件 0 差异。
- 2400 tick 整局差分：状态哈希一致。
- 基线已同步更新（如果严格文件有变化）。
- 工作区干净。
- 未验证的项目要在提交说明或回复里写清楚。

### 整个项目

- 覆盖率报告的“有短名”列接近 0。剩余的短名必须是第三节列出的保留名字，
  或还没排进批次的其它类。
- 游戏能启动，能进一局，能打开单位配置界面。

注意：“含标记”列只是进度参考。标记会一直留到项目结束，用作对照原版的线索。

## 九、行尾与生成文件

- 仓库统一使用 LF。写文件的脚本必须用 `newline="\n"`。
- 日志、`docs/near-raw.md`、`docs/near-changes.md`、`docs/near-triage.tsv`
  是生成物，不入库。规则在 `.gitignore`。
- 覆盖率报告只打印，不提交。

## 十、相关脚本

| 脚本 | 用途 |
| --- | --- |
| `scripts/check.sh` | 统一门禁入口 |
| `scripts/verify-api-rewritten.sh` | 语义 API 门禁 |
| `scripts/verify-bytecode-rewritten.sh` | 原版字节码门禁 |
| `scripts/bytecode-class-map.txt` | 严格清单的旧/新 FQCN 映射（包迁移后用） |
| `scripts/bytecode-baseline.py` | CI 字节码基线 |
| `scripts/run-differential-smoke.sh` | 差分冒烟；`--golden` 供 CI 使用 |
| `scripts/coverage-report.py` | 按包统计覆盖率 |
| `scripts/action-family-impact.py` | 统计一个继承族的方法调用点 |
| `scripts/run-config-differential.sh` | 全量单位配置解析差分（原版 vs 重写版） |
| `scripts/rename-plan.py` | 映射文件驱动的改名管线：precheck / plan / decl / fix / verify |
| `scripts/gates-all.sh` | **门禁统一入口**：full / quick / push 三档 |
| `scripts/gen-api-map.py` | 从 git 历史生成语义化 API 对照文档 |
| `scripts/naming-lint.py` | 命名一致性 lint：新名规范 / 保留名 / 参数名 / 同义词并存 |
| `scripts/find-batch.py` | 批次候选发现：剩余短名方法 + 调用图 + 证据分，按类聚类推荐 |
| `scripts/install-hooks.sh` | 安装仓库内的 pre-push 钩子 |

## 十一、门禁一键化与 pre-push 钩子

每批收尾用统一入口，不再手动拼六个命令：

```bash
scripts/gates-all.sh full    # 全套：编译 + 对照源 + API + 字节码 + 自检 +
                             # 差分冒烟 + 无头 + 配置差分 + 2400 tick 整局 +
                             # 金标轨迹 + 配置模糊 + 存档语料（约 3 分钟）
scripts/gates-all.sh quick   # 快速：编译 + 基础门禁 + 差分冒烟（开发迭代）
scripts/gates-all.sh push    # pre-push 用：quick + 字节码基线 + API 文档最新检查
```

安装钩子（钩子模板在仓库内 `.git/hooks` 不随仓库分发，故需显式安装）：

```bash
bash scripts/install-hooks.sh          # 安装到 .git/hooks/pre-push（绝对路径软链）
bash scripts/install-hooks.sh --force  # 覆盖已有钩子
```

跳过与升档：

```bash
RWE_SKIP_GATES=1 git push    # 紧急跳过（钩子立即放行）
RWE_GATES_FULL=1 git push    # 推送前跑完整门禁而非 quick
```

注意：pre-push 默认只跑 push 档，完整验证由 CI 承担；不要在日常 push 中
把 `RWE_GATES_FULL=1` 设为全局环境变量，否则每次推送都要等约 3 分钟。
