# AI Job Hunter — Tech Stack

> 活规格。技术红线以本文 + 代码为准。旧设计见归档 `docs/02-TDS.md`（只读；冲突时改本文或代码，不回写归档）。

## 1. 仓库

| 仓库 | 职责 |
|---|---|
| `ai-job-hunter-be` | Spring Boot API + Spring AI；**本仓 `specs/` 为工作区真相**；`docs/` 多为归档 |
| `ai-job-hunter-fe` | Nuxt 4 SPA；用户说明书以 FE `README.md` 为准 |
| ~~`ai-job-hunter-agent`~~ | **不建**独立远程仓（2026-11-26 起） |

本地工作区常把两仓放在 `ai-job-hunter/` 目录下，各自独立 git。

## 2. 前端（以 `ai-job-hunter-fe` 为准）

| 项 | 现状 |
|---|---|
| 运行时 | Node.js **22+** |
| 框架 | Nuxt **^4.7.1**（勿用 4.7.0：静态构建会拼坏 `index.html`）+ Vue **^3.5** + TypeScript；`type: module` |
| 渲染 | `ssr: false`；生产 `npm run generate` 静态托管 |
| 目录 | 仍用 Nuxt 3 顶层布局（`pages/` 等，未强制迁 `app/`） |
| 样式 | `@nuxtjs/tailwindcss` + `assets/css/main.css`（`--ink-*` 黛青水墨；布局类见 §2.1）；品牌标 `public/logo.svg`（lonely √3） |
| 测试 | Playwright E2E（`e2e/*.spec.ts`） |
| 本机 | 默认 dev 端口常被占用时可换；`NUXT_DEV_PROXY_TARGET` 代理到 BE（同源 `/api/*`，后端不必开 CORS） |

**红线**

- 浏览器不直连 DeepSeek；密钥只在 BE `.env`
- 生产镜像构建时 `API_BASE=` 空，靠 Nginx 同源反代 `/api/`
- 401/403 清本地登录态并跳转登录页
- FE 布局密度与对照排版遵守 **§2.1**（实现以 `main.css` 为准）

### 2.1 前端 UI 红线（布局 / 表单）

> 属 tech-stack 红线，不另建顶层规格文件。改约定先改本节，再改 `main.css` 与各页。

**页内优先级（详情 / 结果页）**

| 优先级 | 放什么 |
|---|---|
| 1 | 对照区（原文 ↔ AI 结果） |
| 2 | 操作条（字段 + 按钮，一行工具条） |
| 3 | 文件元信息等（折叠靠后） |

禁止：大块操作面板压正文；成功提示再占一整行 `app-alert-ok`；分析/建议与原文上下堆叠无法对照。

**左右对照（原文 vs AI 产出）** — 简历详情、岗位详情等：

| 侧 | 内容 |
|---|---|
| 左 | 原文（简历全文 / JD 原文），本栏独立滚动 |
| 右 | 分析 / 优化 / 匹配 / 打招呼等 Tab，本栏独立滚动 |

宽屏 ≥900px 用 `app-compare` 两列；窄屏上下叠。操作后自动切对应 Tab。展示可读结构，不默认铺满 JSON。  
类名：`app-compare` / `app-compare-pane` / `app-tabs` / `app-tab`。

**页头**：`header.app-page-head`；返回 / 标题 / 说明尽量同行；返回短写 `← 返回`。

**操作条**：`app-toolbar` / `app-panel-bar` + `app-toolbar-actions`；成功用 `app-inline-ok` 贴按钮旁。

**列表页新建**：主舞台是已保存列表；新建（如粘贴 JD）用 **`app-modal` 弹窗**，不占列表上方整块。弹窗内主按钮仍在标题行。

**看板卡片**：列与卡片高度尽量统一；卡片只放摘要（标题 / 一行 meta / 动态摘录 / 状态+「更多」）。时间线、备注等详情点「更多」进 **`app-modal`**，禁止在卡片内堆大段表单把列撑乱。

**表单字段**

| 场景 | 结构 | 类名 |
|---|---|---|
| 短字段 | label 左、控件右 | `app-field` |
| 两列短字段 | 宽屏并排 | `app-field-pair` |
| 长文本 | label 上、控件下 | `app-field-stack` |

禁止短字段 label 独占一行再拉满宽控件。可选说明写 `placeholder`；label 宽约 `5.5rem`。

**密度**：页标题 ~1.05rem；label / 说明 ~0.75rem；按钮与主区内边距偏紧。

**建议词 / 可点标签**：用 `app-suggest` + `app-chip`（细边框小块），**不要**拿状态用的 `app-badge` 圆 pill 当一排搜索建议。

## 3. 后端（以 `ai-job-hunter-be` 为准）

| 项 | 现状 |
|---|---|
| 语言 | JDK **21**；Gradle；`com.aijobhunter` |
| 框架 | Spring Boot **4.1.2** |
| ORM | Spring Data JPA；`ddl-auto: update`；schema **`app`**（由 `scripts/postgres-init` 手工建一次；表由 Hibernate 启动时建） |
| 迁移 | Flyway **未引入**（`application.yml` 内配置仍注释）→ 正式迁移方案 _TBD_ |
| 鉴权 | JWT（jjwt 0.12.x）；`prod` profile 拒绝弱默认 `JWT_SECRET` |
| AI | Spring AI BOM **2.0.1** + `spring-ai-starter-model-deepseek` |
| 简历解析 | PDFBox 3.0.x；POI（docx + 旧 .doc scratchpad） |
| 测试 | JUnit；部分 CI 用 Testcontainers（PG）；本地功能门禁优先 `*LiveIT`（IDEA 已启本 BE） |
| 默认端口 | **8080**（冲突时可 `SERVER_PORT` / IDEA 改，例如 8088） |
| 日志 | SLF4J + **Logback**（Boot 默认）；`ai-job-hunter-be.log`；单文件 50MB、保留 7 天、总上限 200MB；`LOGGING_FILE_NAME` / 卷 `APP_LOG_DIR` |

**红线**

- `/api/v1/agent/**` 须登录，禁止匿名烧 LLM
- 明文 API Key / JWT / DB 密码不进 git、不进 Redis、不进对话与 commit message
- **禁止**为跑测去 Docker 起应用服务；本机业务用 IDEA / `bootRun`，依赖用已有 PG/Redis
- AI 不得直连改远程服务器 `.env` / compose / Traefik（见 `.cursor/rules/ai-job-hunter.mdc`）

## 4. 数据与中间件

| 组件 | 约定 |
|---|---|
| PostgreSQL | 库名常见 `job_hunter`；业务 schema `app`；初始化脚本 `scripts/postgres-init/` |
| Redis | 配置在 `application.yml`（db0）；健康检查会用到。业务键实际读写 **代码中未见 `RedisTemplate` 等用法** → 键约定沿用归档 TDS 前缀 `aijobhunter:{模块}:{名字}`，落地前先写清用途，**禁止明文密钥进 Redis** |
| 上传 | 本机 `uploads/`（gitignore）；大小上限见 `spring.servlet.multipart`（当前 10MB） |

## 5. AI

| 项 | 现状 |
|---|---|
| 厂商 | DeepSeek（Spring AI starter） |
| 配置 | `DEEPSEEK_API_KEY`；可选 `SPRING_AI_DEEPSEEK_BASE_URL` / `CHAT_MODEL` / `TEMPERATURE` |
| 能力 | JD 分析、匹配、打招呼、简历分析/建议、聊天推荐回复、周报等（均在 BE） |

其它 LLM 厂商切换 _TBD_（当前代码路径以 DeepSeek 为准，禁止文档假装已多厂商）。

## 6. 通信与部署

| 场景 | 方式 |
|---|---|
| 本机开发 | FE Vite 代理 `/api` → BE；`API_BASE` 空 |
| 生产 | Traefik `Host(DOMAIN)` → FE Nginx **:80** → `/api/*` 反代 BE **:8080**；`/*` → SPA |
| CD | 各仓 `.github/workflows/cd.yml`；服务器 compose / `.env` **人工维护，CD 不覆盖** |
| Docker 网络 | **共用网**（`proxy` / `db-net`，由 Traefik、databases 先建）：`external: true` + `name:`；**项目自有网**（如 `internal`）：`driver: bridge` + `name:`，不要 external |
| 公用 Redis | `/opt/databases`：`redis.conf` + `--aclfile /data/acl/users.acl`；ACL 目录 `chown 999:999` 为**人工**步骤 |
| 业务库 | PostgreSQL 库名 `job_hunter`（`.env` 的 `PGSQL_DB`）；重建 databases 后须人工跑 `scripts/postgres-init/00-init.sql`，否则 CD 健康检查失败 |

模板权威：`~/.cursor/skills/deploy/references/`。运维细节仍维护：`docs/10-DEPLOYMENT.md`。

## 7. 命名（摘要）

- 仓库 / 服务：kebab-case（`ai-job-hunter-be`）
- Java 包：`com.aijobhunter.*`
- Redis 键（若使用）：`aijobhunter:{模块}:{名字}`，一律 db0
- API 前缀：现网为 `/api/v1/**`（以 Controller 映射为准）
