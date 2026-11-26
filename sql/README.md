# sql

## 目录

```
sql/
├── migration/
│   └── V1__init.sql        # 29 张表（24 业务 + 5 支撑），Flyway 迁移
└── seed/
    └── 01-dictionary.sql   # 题材标签 + 常见器材，可重复执行
```

## 怎么用

### 方式一：Docker（首次启动自动执行）

`docker-compose.yml` 已把 `sql/migration` 挂到 `docker-entrypoint-initdb.d`，
**数据卷为空时**首次启动 MySQL 会自动建表。
种子数据需手动执行：

```bash
docker exec -i photospot-mysql mysql -uroot -p123456 photospot < sql/seed/01-dictionary.sql
```

### 方式二：本机 MySQL

```bash
mysql -uroot -p123456 -e "CREATE DATABASE IF NOT EXISTS photospot DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;"
mysql -uroot -p123456 photospot < sql/migration/V1__init.sql
mysql -uroot -p123456 photospot < sql/seed/01-dictionary.sql
```

Windows PowerShell 不支持 `<` 重定向，用 Git Bash，或：

```powershell
Start-Process -FilePath 'mysql' -ArgumentList @('-uroot','-p123456','photospot') -RedirectStandardInput 'sql\migration\V1__init.sql' -NoNewWindow -Wait
```

## 约定

1. `migration/` 下的脚本**一旦提交就不再修改**，改结构加新版本 `V2__xxx.sql`。
2. 所有迁移必须能在空库上从 V1 一路执行到最新。
3. `seed/` 用 `INSERT ... ON DUPLICATE KEY UPDATE` 保证可重复执行。
4. 不建外键约束，一致性由应用层事务 + 唯一索引 + 对账保证。
5. 生产环境禁止执行任何含 `DROP` 的脚本（本目录已无 DROP 语句）。
6. 管理员账号不进仓库，由初始化脚本 + 环境变量创建。

## 验收记录（2026-11-26）

- [x] 空库执行通过，建表 29/29
- [x] 中文表/字段注释写入正常
- [x] `idx_feed.published_at` 为降序索引（DESC）
- [x] `photo.status` / `spot.status` 默认值均为 1
- [x] `ck_follow_self` 能拦截自己关注自己