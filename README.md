# 影点 PhotoSpot

> **把每一个好机位，标在地图上。**

一个**以「机位」为索引**的摄影社区：先在地图上找到拍摄点，再看别人在同一机位怎么拍，最后把自己的作品挂回机位。

国内摄影社区大多以「作品」为中心，而「这张在哪拍的、几点去、什么焦段」散落在攻略里。PhotoSpot 把顺序反过来：**机位（Spot）才是第一实体** —— 机位自带坐标、最佳时段、朝向、难度、到达方式；作品是机位的证据；AI 还能按你的一句话需求生成拍摄路线。

| | |
| --- | --- |
| 后端 | Java 21 · Spring Boot 3.3.5 · MyBatis-Plus 3.5.9 · MySQL 8 · JWT · RestClient |
| 前端 | Vue 3 · TypeScript · Vite 5 · Pinia · Vue Router · axios · 高德地图 JS API 2.0 |
| 部署 | nginx（静态托管 + 反代 + SSE）· tunnelmole 内网穿透 · GitHub Actions CI |

![首页](docs/images/screenshot-home.png)
## 功能（已实现）

- **账号**：注册 / 登录（JWT + BCrypt）、个人主页、关注 / 取关、关注流
- **作品**：多图上传（MD5 秒传，单张 30MB）、**EXIF 自动识别**（光圈 / 快门 / ISO / 焦段 / 拍摄时间，读不到可手填或标记为截图）、发布、详情、删除自己的作品、点赞（幂等）、评论
- **机位**：高德地图 JS API 2.0（含 WGS-84 ↔ GCJ-02 坐标转换，加载失败回退示意地图）、地图点选坐标新建机位、机位详情（样片墙）、创建者删除机位
- **发现**：首页「最新 / 关注」、按作品名 / 作者名模糊搜索（`?q=` 可分享）
- **机位规划 Agent**：一句话需求 → LLM 调工具查真实机位/天气/作品 → 输出带到达时间与参数建议的路线（详见下文）
- **工程**：统一 `Result` + 全局异常处理、`@AuthRequired` JWT 拦截、nginx 部署（静态 + 反代 + SSE）、一键启动脚本、20 条固定 query 评测集

| 机位地图 | 发布作品（EXIF） |
| --- | --- |
| ![机位地图](docs/images/screenshot-spots.png) | ![发布](docs/images/screenshot-publish.png) |
## 架构

```text
浏览器（Vue 3 SPA）
   │  http://localhost
   ▼
nginx :80
   ├─ /        → web/dist（try_files 回退 index.html）
   ├─ /api/    → Spring Boot :8080（proxy_buffering off，SSE 可流式推送）
   └─ /files/  → Spring Boot :8080（演示图 + uploads）
                   ├─ MySQL :3306  photospot（29 张业务表 + 4 张 ai_ 表）
                   └─ LLM（OpenAI 兼容：DeepSeek；不配 Key 自动走规则模式）
```

代码分层 `controller → service → mapper(MyBatis-Plus) → MySQL`；Agent 在 `com.photospot.ai`：`LlmClient / ToolRegistry / AgentTool 实现 / PromptTemplate / RulePlanner / IntentParser`。

## 快速开始

```bash
# 1) 数据库（MySQL 8）
mysql -uroot -p -e "CREATE DATABASE photospot DEFAULT CHARSET utf8mb4"
for f in sql/migration/V1__init.sql sql/migration/V2__ai_agent.sql sql/seed/01-dictionary.sql sql/seed/02-demo-data.sql sql/seed/03-demo-spots.sql; do
  mysql -uroot -p photospot < "$f"
done

# 2) 后端 :8080
cd server && mvn -DskipTests package && java -jar target/server-0.0.1-SNAPSHOT.jar

# 3) 前端
cd web && npm install && npm run dev     # :5173，/api 与 /files 代理到 8080
npm run build                            # 产物 web/dist，交给 nginx
```
常用环境变量（`application.yml` 里都有默认值）：

| 变量 | 默认 | 说明 |
| --- | --- | --- |
| `DB_PASSWORD` | `2006` | 本地开发默认值，生产请覆盖 |
| `JWT_SECRET` | dev 占位 | 生产必须换成 32 字节随机值 |
| `AI_API_KEY` | 空 | **为空 → 规则模式**（不是 AI，是 SQL 规则推荐） |
| `AI_BASE_URL` | `https://api.deepseek.com` | 任何 OpenAI 兼容网关 / Ollama 都行 |
| `AI_MODEL` | `deepseek-chat` | 对话模型 |
| `AI_INTENT_MODEL` | 空 | 配了才启用「小模型意图识别」 |
| `WEATHER_KEY` | 空 | 和风天气 key；为空时天气返回 `available:false` |

## 机位规划 Agent（核心亮点）

```http
POST /api/v1/agent/plan             {"query":"周六下午在陆家嘴，有2小时，想拍城市夜景，别太难走","city":"上海"}
GET  /api/v1/agent/plan/stream?q=…  SSE：event: step … event: done（完整 PlanVO）
POST /api/v1/agent/plan/{id}/accept 采纳某条规划
```

- **工具调用而非塞 prompt**：模型通过 function calling 调 `search_spots / get_spot_detail / get_weather / rank_photos`，数据实时、上下文不爆
- **熔断**：最多 6 轮 LLM 往返；单个工具 8s 超时；整次 30s 预算
- **降级链**：没 Key / LLM 报错 / 超时 / 事实校验失败 → `RulePlanner`（按 `fav_count` + 题材 SQL 推荐），接口不空白
- **事实校验**：模型给的 `spotId` 必须能在 `spot` 表查到且 `status=1`，否则丢弃并让它重答 1 次；展示字段一律以数据库为准
- **成本控制**：同城同题材 24h 缓存（进程内 ConcurrentHashMap）+ 每用户每天 20 次限流 + 可选小模型做意图识别
- **可观测**：`ai_session` / `ai_message`（tokens、latency）/ `ai_tool_call`（入参、出参、耗时、成败）/ `ai_plan`
- **评测集**：20 条固定 query（`docs/ai-agent-eval.md`）+ `tools/eval-agent.ps1` 一键跑，记录命中率与人工评分

实测（deepseek-chat）：**20/20 命中、平均 3.7s、0 次降级**；单次规划约 4 轮 LLM、7 次工具调用。

![Agent 规划页](docs/images/screenshot-plan.png)
## 数据库

- `sql/migration/V1__init.sql`：29 张业务表（用户 / 作品 / 机位 / 互动 / 路线 / 运营 / 支撑）
- `sql/migration/V2__ai_agent.sql`：4 张 ai_ 表（`ai_session` / `ai_message` / `ai_tool_call` / `ai_plan`）

## 目录结构

```text
server/   Spring Boot 后端（com.photospot：controller / service / mapper / entity / vo / dto / ai）
web/      Vue 3 前端（9 个页面 + api / utils / stores / components）
sql/      V1 + V2 迁移脚本与 seed
docs/     需求 / 数据库 / 接口 / 架构 / 部署 / 评测 / 上线审计
tools/    eval-agent.ps1（评测）、start-all.ps1（一键启动）
```

## 文档

| 文档 | 内容 |
| --- | --- |
| [docs/01-需求与设计.md](docs/01-需求与设计.md) | 产品定位、功能清单、页面与交互 |
| [docs/07-部署手册.md](docs/07-部署手册.md) | 部署拓扑，§8 为已落地的 nginx 方案 |
| [docs/ai-agent-eval.md](docs/ai-agent-eval.md) | Agent 评测集（20 条）与评测记录 |
| [docs/08-上线审计报告.md](docs/08-上线审计报告.md) | 上线前审计：已知风险与缺口 |

## 已知不足

- 没有单元测试（只有 Agent 评测脚本）
- 计数用 MySQL 冗余字段，没上 Redis；缓存 / 限流是进程内实现（重启即清零）
- 图片没做多规格派生，也没剥离 EXIF 中的 GPS
- 收藏夹、站内通知、举报、后台审核未实现
- 目前部署在本机 nginx + 内网穿透，没有正式域名 / HTTPS / 对象存储