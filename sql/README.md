# sql

## 现状

| 文件 | 内容 | 说明 |
| --- | --- | --- |
| `01-schema.sql` | 3 张表：`user` / `asset` / `photo` | 开发期临时脚本，**含 DROP，仅限本地** |

## 目标

- 24 张业务表 + 5 张工程支撑表（清单见 `docs/02-数据库设计.md`）
- 迁移工具 Flyway，脚本目录：

```
sql/
├── migration/          # V1__init.sql, V2__add_spot.sql ...
├── seed/               # 种子数据，可重复执行
└── 01-schema.sql       # 历史临时脚本，迁移完成后删除
```

## 约定

1. `migration/` 下的脚本**一旦提交就不再修改**，改结构加新版本。
2. 所有脚本必须能在空库上从 V1 一路执行到最新。
3. `seed/` 用 `INSERT ... ON DUPLICATE KEY UPDATE` 保证可重复执行。
4. 生产环境禁止执行任何含 `DROP` 的脚本。