# PhotoSpot（影点）

> **把每一个好机位，标在地图上。**

**一句话介绍**：PhotoSpot 是一个**以「机位」为索引**的摄影社区 —— 先在地图上找到拍摄点，再看别人在同一机位怎么拍，最后把自己的作品挂回机位，形成"同一地点、不同时间、不同人"的对比。

副标语：每一个机位，都是一个影点。

---

## 项目简介

国内主流摄影社区（图虫、500px、米拍）都是**以作品为中心**：作品多、流量大，但"这张在哪拍的、几点去、用什么焦段"这类信息散落在攻略和帖子里，真假难辨。

PhotoSpot 把顺序反过来：**机位（Spot）才是第一实体**，作品、路线、打卡、点评全部挂在机位上。

| 支柱 | 说明 |
| --- | --- |
| **机位是核心** | 机位自带坐标、最佳时段、朝向、难度、推荐焦段、到达方式 |
| **作品是机位的证据** | 作品自动解析 EXIF（机身/镜头/焦段/光圈/快门/ISO）并回填到机位 |
| **点评是质量的抓手** | 不只点赞，按构图/用光/色彩/后期/表达五维打分，作者可"采纳" |

---

## 技术栈

> 状态：✅ 已接入 ｜ 🚧 进行中 ｜ ⏳ 规划中（按周引入，不一次性堆上去）

### 后端

| 技术 | 版本 | 用途 | 状态 |
| --- | --- | --- | --- |
| Java | 21 (LTS) | 开发语言 | ✅ |
| Spring Boot | 3.3.5 | 应用框架 | ✅ |
| Spring MVC | 随 Boot | REST 接口 | ✅ |
| MyBatis-Plus | 3.5.x | ORM / 单表 CRUD | ⏳ |
| MySQL | 8.0 | 业务主数据 | ⏳ 未接入 |
| Redis | 7.x | 计数 / 缓存 / Refresh Token | ⏳ |
| Spring Security + JWT | — | 认证与授权 | ⏳ |
| SpringDoc OpenAPI | 2.x | 自动接口文档（Swagger UI） | ⏳ |
| Thumbnailator | 0.4.x | 图片缩放 / 派生多规格 | ⏳ |
| metadata-extractor | 2.19.x | 解析 EXIF（含 GPS） | ⏳ |
| MinIO / 阿里云 OSS | — | 对象存储（开发用 MinIO） | ⏳ |
| Flyway | — | 数据库版本化迁移 | ⏳ |
| JUnit 5 + Testcontainers | — | 单元测试 / 集成测试 | ⏳ |

### 前端

| 技术 | 版本 | 用途 | 状态 |
| --- | --- | --- | --- |
| Vue | 3.4+ | 前端框架 | ⏳ |
| TypeScript | 5.x | 类型约束 | ⏳ |
| Vite | 5.x | 构建工具 | ⏳ |
| Pinia | 2.x | 状态管理 | ⏳ |
| Vue Router | 4.x | 路由与权限守卫 | ⏳ |
| Element Plus | 2.x | UI 组件库（后台为主） | ⏳ |
| SCSS | — | 样式与设计 token | ⏳ |
| 高德地图 JS API | 2.0 | 机位地图与聚合 | ⏳ |

### 部署

| 技术 | 用途 | 状态 |
| --- | --- | --- |
| Docker Compose | 一键起 MySQL / Redis / MinIO / 应用 | 🚧 中间件已编排 |
| Nginx | 静态资源 + 反向代理 + HTTPS + 防盗链 | ⏳ |
| GitHub Actions | CI：编译 + 测试 + 构建 | 🚧 已配置，待推送验证 |

---

## 目录结构

> 当前为第 1 周的实际结构；标 `⏳` 的是随后续开发创建，不是已经存在。

```
影点/
├── server/                          # 后端（Spring Boot 3）
│   ├── pom.xml                      # 依赖与构建配置
│   └── src/main/
│       ├── java/com/photospot/
│       │   ├── PhotospotApplication.java    # 程序入口
│       │   └── controller/                  # 接口层
│       │       └── PingController.java      # GET /api/v1/ping
│       └── resources/
│           └── application.yml              # 端口、时区、日志级别
│
├── web/                             # ⏳ 前端（Vue 3 + TS + Vite）
│
├── docs/                            # 设计与施工文档（见 docs/README.md）
│   ├── 00-开发环境.md
│   ├── 01-需求与设计.md              # 原始设计文档 v2.0
│   ├── 02-数据库设计.md
│   ├── 03-接口契约.md
│   ├── 04-架构决策-ADR.md
│   ├── 05-工程实施规划.md            # 原始施工文档 v1.0
│   ├── 06-排期与验收.md              # 每天勾这张表
│   ├── 07-部署手册.md
│   ├── notes.md                     # 踩坑笔记 + 面试素材
│   └── images/
│
├── sql/                             # 数据库脚本（见 sql/README.md）
│   ├── migration/V1__init.sql       # 29 张表（24 业务 + 5 支撑）
│   └── seed/01-dictionary.sql       # 题材标签 + 常见器材（可重复执行）
│
├── tools/
│   └── maven-settings-aliyun.xml    # 国内 Maven 镜像配置（按需启用）
│
├── docker-compose.yml               # 本地环境：MySQL + Redis + MinIO
├── .editorconfig                    # 编码 / 换行 / 缩进统一
├── .gitignore
└── README.md
```

**后端后续将扩展为按模块分包**：

```
com.photospot
├── common/      # 统一返回、异常、错误码、工具类
├── config/      # Security / Redis / MyBatis / 线程池配置
├── security/    # JWT、当前用户上下文
├── module/      # auth / user / photo / asset / spot / route / interaction / feed / notify / admin
└── infra/       # storage（本地/MinIO/OSS）、cache、job
```

---

## 快速开始

> 当前只有后端骨架可运行，前端尚未创建。中间件可选 —— 骨架阶段不依赖数据库。

### 环境要求

| 依赖 | 版本要求 | 备注 |
| --- | --- | --- |
| JDK | 21（17 亦可） | 已验证 21.0.4 |
| Maven | 3.9+ | 命令行构建用；IDEA 内置 Maven 亦可 |
| Docker Desktop | 最新稳定版 | 起 MySQL / Redis / MinIO |
| Node.js | 20+ | 前端使用，已验证 24.21.0 |
| IntelliJ IDEA | 2023+ | 社区版即可 |

完整的环境说明与常见坑见 [docs/00-开发环境.md](docs/00-开发环境.md)。

### 1. 启动中间件（可选）

```bash
docker compose up -d
docker compose ps
```

MySQL `3306` · Redis `6379` · MinIO `9000`（控制台 `9001`），默认账号见 compose 文件。

> 本机已装 MySQL 时，3306 会冲突：把 compose 里改成 `3307:3306`，并同步 JDBC 端口。

### 2. 启动后端

**推荐：IDEA 打开 `server` 目录，运行 `PhotospotApplication`。**

命令行方式（注意：项目路径含中文时，`mvn spring-boot:run` 会因 classpath 编码报 `ClassNotFoundException`，改用打包运行）：

```bash
cd server
mvn -DskipTests package
java -jar target/server-0.0.1-SNAPSHOT.jar
```

启动成功标志：

```
Tomcat started on port 8080 (http) with context path ''
Started PhotospotApplication in 12.464 seconds
```

### 3. 验证接口

```bash
curl http://localhost:8080/api/v1/ping
curl http://localhost:8080/api/v1/photos
```

`/api/v1/ping` 预期响应：

```json
{
  "code": 0,
  "message": "ok",
  "data": {
    "app": "PhotoSpot",
    "version": "0.0.1",
    "time": "2026-11-26T17:00:00"
  }
}
```

`/api/v1/photos` 返回作品列表（演示数据 3 条），字段为 `id / title / theme / city / likeCount / coverUrl / publishedAt`。注意 `id` 是字符串——后端把 `Long` 序列化成了 `String`，避免前端大数精度丢失。

### 4. 初始化数据库（开发期）

```bash
# 1) 建库
mysql -uroot -p -e "CREATE DATABASE IF NOT EXISTS photospot DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci"

# 2) 建表（29 张）
mysql -uroot -p --default-character-set=utf8mb4 photospot < sql/migration/V1__init.sql

# 3) 字典 + 演示数据（3 个用户 / 3 张图 / 3 条作品）
mysql -uroot -p --default-character-set=utf8mb4 < sql/seed/01-dictionary.sql
mysql -uroot -p --default-character-set=utf8mb4 < sql/seed/02-demo-data.sql
```

PowerShell 不支持 `<` 重定向时改用管道：

```powershell
Get-Content sql/migration/V1__init.sql -Raw -Encoding UTF8 | mysql -uroot -p --default-character-set=utf8mb4 photospot
```

> 数据库密码在 `server/src/main/resources/application.yml`，默认读环境变量 `DB_PASSWORD`，没有则用本地值。

### 5. 启动前端

```bash
cd web
npm install
npm run dev
```

打开 http://localhost:5173 ，应看到 3 张作品卡片（封面图来自 `server/src/main/resources/static/files/`）。
前端通过 Vite 代理把 `/api` 和 `/files` 转发到 `http://localhost:8080`，因此不存在跨域问题。

---

## 仓库规范

### 分支

| 分支 | 用途 |
| --- | --- |
| `main` | 可运行、可演示的稳定版本 |
| `dev` | 日常集成分支 |
| `feat/<模块>-<功能>` | 单个功能，如 `feat/photo-upload` |
| `fix/<模块>-<问题>` | 单个修复，如 `fix/auth-refresh-rotate` |
| `docs/<主题>` | 纯文档改动 |

每个功能一个分支 + 自己给自己提 PR，PR 描述写"做了什么 / 怎么验的"。

### 提交信息（Conventional Commits）

```
feat(spot): 支持按 geohash 前缀聚合
fix(auth): 修复 refresh 轮换后旧 token 仍可用
docs(db): 补全 24 张表数据字典
chore(repo): 初始化仓库结构
```

### 提交前自检

- [ ] `mvn -q -DskipTests package` 通过（server）
- [ ] `npm run type-check` 通过（web，前端建立后）
- [ ] 没有把 `.env`、密码、密钥提交上去
- [ ] 改过的接口同步更新了 `docs/03-接口契约.md`

---

## 文档

| 文档 | 内容 |
| --- | --- |
| [开发环境](docs/00-开发环境.md) | 版本基线、端口、环境变量、高德 Key、常见坑 |
| [需求与设计](docs/01-需求与设计.md) | 产品定位、功能清单（P0/P1/P2）、数据模型、接口设计、核心技术方案 |
| [数据库设计](docs/02-数据库设计.md) | 命名规范、24 表清单、建表顺序、索引评审 |
| [接口契约](docs/03-接口契约.md) | 全局约定、错误码分段、接口清单 |
| [架构决策 ADR](docs/04-架构决策-ADR.md) | 6 条关键技术取舍 |
| [工程实施规划](docs/05-工程实施规划.md) | 12 个板块的施工步骤、交付物、验收标准、风险预案 |
| [排期与验收](docs/06-排期与验收.md) | 每周目标、W1 逐日清单、DoD、复盘模板 |
| [部署手册](docs/07-部署手册.md) | 部署拓扑、Nginx、备份、上线检查单 |
| [开发笔记](docs/notes.md) | 踩坑记录 + 面试素材卡 |

---

## 开发进度

| 阶段 | 内容 | 状态 |
| --- | --- | --- |
| W1 | 仓库治理、数据模型、工程骨架、前端骨架、CI | 🚧 进行中（DDL 待补） |
| W2 | 认证授权、图片上传链路 | ⬜ 未开始 |
| W3 | 作品发布、互动、Feed、通知 | ⬜ 未开始 |
| W4 | 机位地图、位置隐私、摄影路线 | ⬜ 未开始 |
| W5 | 后台管理、检索筛选、测试与压测 | ⬜ 未开始 |
| W6 | 部署上线、文档与演示视频 | ⬜ 未开始 |

**下一个阻塞项**：后端骨架 9 件事（Result / ErrorCode / 全局异常 / traceId / Swagger）。

---

## 许可

本项目为个人学习与求职作品，暂未指定开源许可证。文档与代码未经许可请勿用于商业用途。