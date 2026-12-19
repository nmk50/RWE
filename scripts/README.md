# scripts 说明

命名规则、验证顺序和完成标准见 [`docs/rewrite-conventions.md`](../docs/rewrite-conventions.md)。

## 日常检查

```bash
JAVA_HOME=<jdk25> bash scripts/check.sh
```

`check.sh` 依次运行：编译、语义 API 门禁、字节码门禁、差分冒烟、整局差分。
常用变量：

- `MATCH=1`：启用整局差分；`MATCH_TICKS` 指定 tick 数，默认 2400。
- `CONFIG=1`：启用全量配置解析差分（121 个单位配置）。
- `AI_DECISIONS=1`：启用 AI 决策差分（真实执行 AIController.updateTeam，默认关闭）。
- `UI_RENDER=1`：启用 UI 层（HUD/菜单控件）渲染金标（默认关闭）。
- `SKIP_COMPILE=1`、`SKIP_REFERENCE=1`：跳过编译或原版构建。

## CI 里跑的门禁（不需要原版 classes）

CI 拿不到 `/tmp/rwx-orig-*` 里的原版 classes，所以用两份入库的基线：

| 脚本 | 基线文件 | 作用 |
| --- | --- | --- |
| `bytecode-baseline.py --check` | `scripts/bytecode-baseline.txt` | 归一化字节码哈希；严格清单里的类有任何方法体、成员或签名变化就失败 |
| `run-differential-smoke.sh --golden` | `tests/differential-smoke.golden.txt` | 只跑重写版，与记录的 14 个场景轨迹逐行比对 |
| `run-ai-diff.sh --golden` | `tests/ai/*.golden.txt` | 开启 AI 跑固定 tick，比较 AI 队伍状态与单位 waypoint 决策轨迹 |
| `run-ui-render-diff.sh --golden` | `tests/ui/*.golden.txt` | 走真实 HUD/菜单绘制入口，比较 GraphicsEngine draw call 序列与无文字像素哈希 |
| `coverage-report.py` | 无（只打印） | 按包统计文件数、剩余标记、已入清单数和短名文件数 |
| `gate-regression.py` | 无 | 固定类集合与夹具上的门禁统计金标，发现门禁自身漂移 |
| `rename-plan.py` | 无 | 改名管线：precheck 预检 / plan 影响面 / decl 改声明 / fix 修调用点 / verify 验证 |

## 配置解析差分

```bash
bash scripts/run-config-differential.sh [地图路径]
```

分别启动原版和重写版无头引擎，解析同一张地图涉及的全部单位配置，
按字段名对齐后比较值。配套 `scripts/compare-config-dump.py` 输出差异摘要。

重写批次完成后，如果严格清单里的类确实变了，要同时更新基线：

```bash
python3 scripts/bytecode-baseline.py --write
bash scripts/run-differential-smoke.sh --record
```

只有在原版差分和字节码门禁都通过之后，才更新这两个基线。否则基线会记录错误行为。

覆盖率报告：

```bash
python3 scripts/coverage-report.py            # 文本表格
python3 scripts/coverage-report.py --markdown # Markdown 表格，可直接贴进 issue
python3 scripts/coverage-report.py --top 20   # 只看剩余标记最多的包
```

## 字节码分析（输出只在本地）

这些脚本生成的文件已在 `.gitignore` 中，不入库，需要时重新生成：

| 脚本 | 生成文件 |
| --- | --- |
| `bytecode-debt.sh` | `docs/bytecode-debt.md`、`docs/bytecode-debt.tsv`（报告本身入库） |
| `dump-near.py` | `docs/near-raw.md`（原始差异转储） |
| `triage-near.py` | `docs/near-triage.tsv`、`docs/near-changes.md` |
| `review-near.py` | `docs/bytecode-near-review.tsv`（人工审查记录，入库） |

运行顺序：先 `verify-bytecode-rewritten.sh --all` 生成门禁日志，再按
`dump-near.py` → `triage-near.py` → `review-near.py` 执行。
`review-near.py` 依赖 `docs/near-triage.tsv`；文件缺失时会提示先运行
`triage-near.py`。

## 命名一致性 lint

```bash
python3 scripts/naming-lint.py            # 摘要；0 error 退出 0
python3 scripts/naming-lint.py --list     # 列出全部告警
python3 scripts/naming-lint.py --strict   # warning 也视为失败
python3 scripts/naming-lint.py --report   # 首词分布 + 同义词并存提示
python3 scripts/naming-lint.py --json     # 机器可读
```

数据源是 git 历史里的改名映射（复用 `gen-api-map.py`）与 `rewritten-files.txt`：

- error：非法标识符形态、与 `Object`/`Comparable` 保留名冲突
- warn：方法首词非动词/前缀、`do` 前缀、布尔字段非标准前缀、
  同类大小写/单复数重名、参数仍是 `z`/`i`/`str2` 等 JADX 默认名
- info：短局部变量统计（规范允许，仅提示）

已接入 `scripts/self-test-gates.sh`（单测 + 运行通过）。

## 批次候选发现

```bash
python3 scripts/find-batch.py                 # 推荐候选类 top 8
python3 scripts/find-batch.py --top 15
python3 scripts/find-batch.py --class NetworkEngine   # 单类全部剩余短方法明细
python3 scripts/find-batch.py --min-evidence 60
python3 scripts/find-batch.py --json
python3 scripts/find-batch.py --no-calls      # 只用源码，不跑 javap（秒级）
```

扫描剩余短名方法（<=2 字符），用 `javap` 统计调用图（跨类 + self-call），
结合源码证据打分（注释 30 / 字符串 25 / 短体 20 / @Override 15 /
已重写文件 10 / 调用 10 / static 5），按类聚类排序推荐下一批候选。
需要先编译 `:core:compileJava`（`--no-calls` 除外）。

## 改名管线（rename-plan.py）

一个映射文件（TSV）驱动整批改名，流程：预检 → 计划 → 执行 → 验证。

```bash
# 0. 预检（改声明前）：目标名占用、保留名/关键字、旧名重载重绑定、TOKEN 冲突、Kotlin 引用
python3 scripts/rename-plan.py precheck batch.tsv core/src/main/java/.../Foo.java

# 1. 看影响面
python3 scripts/rename-plan.py plan com.foo.Foo

# 2. 改声明（自动先跑 precheck；有 ERROR 拒绝执行，--force 可强制）
python3 scripts/rename-plan.py decl batch.tsv core/src/main/java/.../Foo.java

# 3. 编译后按错误修调用点（可重复）
python3 scripts/rename-plan.py fix batch.tsv /tmp/javac.log

# 4. 验证：源码残留 + 字节码审计（旧签名引用须为 0）+ 改动行核对
python3 scripts/rename-plan.py verify batch.tsv core/src/main/java/.../Foo.java --log /tmp/javac.log
```

`verify` 的改动行核对需要工作区尚未提交（基于 `git diff -U0`）。
