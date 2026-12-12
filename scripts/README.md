# scripts 说明

## 日常检查

```bash
JAVA_HOME=<jdk25> bash scripts/check.sh
```

`check.sh` 依次运行：编译、语义 API 门禁、字节码门禁、差分冒烟、整局差分。
常用变量：

- `MATCH=1`：启用整局差分；`MATCH_TICKS` 指定 tick 数，默认 2400。
- `SKIP_COMPILE=1`、`SKIP_REFERENCE=1`：跳过编译或原版构建。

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
