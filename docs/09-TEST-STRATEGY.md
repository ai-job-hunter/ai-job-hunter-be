# AI Job Hunter - 测试策略

> 版本：V1.0
> 日期：2026-09-02
> 状态：草稿
> 负责人：待定

## [变更记录]
| 日期 | 版本 | 变更摘要 | 负责人 |
|---|---|---|-----|
| 2026-12-07 | v1.20 | JOB-003 关键词搜索；JOB-010 搜索建议；FE jobs 搜索 E2E | orjrs |
| 2026-11-28 | v1.19 | PLAT-014/015 UPDATE_APP_STATUS；platforms e2e 推进状态 | orjrs |
| 2026-11-27 | v1.18 | 勾掉「Nuxt 4 未做」；平台 A～C 门禁已含 LiveIT/e2e | orjrs |
| 2026-11-26 | v1.17 | 平台导入 JD→IMPORT；明确不建 agent 仓 | orjrs |
| 2026-11-26 | v1.16 | PlatformTaskLiveIT PLAT-001～004；FE platforms E2E | orjrs |
| 2026-11-26 | v1.15 | USER-004 改密码；FE profile E2E | orjrs |
| 2026-11-26 | v1.14 | APP-004 投递时间线备注；ConversationLiveIT 扩展 | orjrs |
| 2026-11-23 | v1.13 | Sprint6 报告落地；安全抽查：Agent 须登录 | orjrs |
| 2026-11-20 | v1.12 | Word 抽文本单测 ResumeWordExtractTest；部署健康检查修复 | orjrs |
| 2026-11-19 | v1.11 | 本地回归：JobLiveIT 001～009 + FE E2E 全套通过；黑名单/模板单测 | orjrs |
| 2026-11-19 | v1.10 | JobService 接入黑名单/模板；PDFBox；Boot 4.1.2 | orjrs |
| 2026-11-06 | v1.9 | StatsLiveIT；ApiFlowIT FLOW-007；FE stats E2E | orjrs |
| 2026-10-26 | v1.8 | ConversationLiveIT + ApiFlowIT FLOW-006；FE conversations E2E | orjrs |
| 2026-10-26 | v1.7 | ResumeLiveIT 增 RES-006/007 分析与重写 | orjrs |
| 2026-10-18 | v1.6 | CI：单元测试 + Testcontainers ApiFlowIT；修 smoke 假绿；FE jobs E2E | orjrs |
| 2026-10-17 | v1.5 | 岗位 JobLiveIT（粘贴 JD / 分析 / 匹配 / 打招呼 / 删除） | orjrs |
| 2026-10-17 | v1.4 | 用户信息 / 简历 Live IT（UsersMeLiveIT、ResumeLiveIT） | orjrs |
| 2026-10-14 | v1.3 | 前端 Playwright E2E：注册自动登录 + 邮箱/用户名登录 | orjrs |
| 2026-10-14 | v1.2 | 落地 AUTH Live API 测试；约定「功能完成 → 写测 → 通过再下一任务」 | orjrs |
| 2026-09-23 | v1.1 | 同步 Testcontainers 2.0.5 集成测试方案（见 §2.2.2、§4.2） | orjrs |
| 2026-09-02 | v1.0 | 初始版本 | - |

## [变更] 岗位关键词搜索与建议（2026-12-07）

- **变更原因**：`GET /jobs?keyword=` 真过滤；`GET /jobs/search-suggestions` 来自资料与岗位，不爬站。
- **包含代码**：`JobService` / `JobController`；`JobLiveIT` JOB-003/010；`JobServiceTest`；FE `pages/jobs/index.vue` + `e2e/jobs.spec.ts`。
- **约定**：空 keyword = 全量；建议上限 12；门禁见 `specs/2026-12-07-job-keyword-search/validation.md`。

## [变更] Sprint6 测试报告（2026-11-23）

- **变更原因**：把门禁结果与安全抽查写成可验收文档。
- **包含代码/文档**：`docs/11-SPRINT6-TEST-REPORT.md`；`SecurityConfig` 收紧 Agent。
- **约定**：正式渗透与压测仍不在 V1 门禁内。

## [变更] Word 抽文本单测（2026-11-20）

- **变更原因**：doc/docx 解析落地后补门禁。
- **包含代码**：`ResumeWordExtractTest`（内存生成 docx → `extractWordText`）；损坏文件返回 null。
- **约定**：与 PDF 一样，抽不出字不阻断上传，分析阶段再报「无可分析文本」。

## [变更] 功能完成必须测通再继续（2026-10-14）

- **变更原因**：认证用例原先只在文档表里，无代码；注册/登录改动后易回归。
- **包含代码**：`src/test/java/com/aijobhunter/support/AbstractIntegrationTest.java`、`controller/AuthControllerIT.java`；`ContextLoadsTest` 改为继承基类。
- **硬规则**：每个功能开发完 → 补齐对应用例（优先集成测试）→ `./gradlew test` 通过 → 才进入下一任务。见下文 **§1.3**。
- **AUTH 预期校正**：注册成功不返回 token（登录才有）；密码无服务端最短长度校验；错误密码文案为「用户名/邮箱或密码错误」。

---

# 一、测试目标

## 1.1 测试愿景

```
保证产品质量 → 提升用户体验 → 持续交付价值
```

## 1.2 测试范围

| 测试类型 | 覆盖范围 | 测试目标 |
|---------|---------|---------|
| 单元测试 | 核心业务逻辑 | > 80% 覆盖率 |
| 集成测试 | API 接口、数据存储 | 关键路径覆盖 |
| E2E 测试 | 核心用户流程 | 关键流程通过 |
| AI 效果测试 | Agent 输出质量 | 人工评估 + 自动评估 |

## 1.3 开发门禁（强制）

> **每个功能开发完，必须先写测试用例并跑通，再开始下一个任务。**

| 步骤 | 要求 |
|-----|------|
| 1. 功能代码 | 实现业务逻辑 + 同步对应 `docs/` |
| 2. 补测试 | API：`*LiveIT`（打已启动后端）；页面流程：**Playwright**（`ai-job-hunter-fe/e2e`）；CI 冒烟可用 Testcontainers |
| 3. 跑通 | **本地不启 Docker 装应用**；IDEA/本机启 BE+FE → `AuthApiLiveIT` + `npm run test:e2e`；CI 设 `RUN_TESTCONTAINERS=true` |
| 4. 下一任务 | **仅当本功能相关测试全部通过** 才继续 |

对照表（用例 ID ↔ 代码）：

| 用例 ID | 自动化位置 | 当前预期（与实现一致） |
|--------|-----------|----------------------|
| AUTH-001 | `AuthApiLiveIT#auth001_*` | 注册成功，响应含用户信息，**无** token |
| AUTH-002 | `AuthApiLiveIT#auth002_*` | `3002` 邮箱已被注册 |
| AUTH-003 | `AuthApiLiveIT#auth003_*` | ~~至少8位~~（2026-10-14）当前无服务端长度校验，短密码可注册 |
| AUTH-004 | `AuthApiLiveIT#auth004_*` | `account` 用户名或邮箱登录，`data.token` 有值 |
| AUTH-005 | `AuthApiLiveIT#auth005_*` | `2001` 用户名/邮箱或密码错误 |
| AUTH-006 | `AuthApiLiveIT#auth006_*` | 无效/过期 Bearer → 受保护路径 4xx |
| USER-001～004 | `UsersMeLiveIT` | GET/PUT `/users/me`；改密码；无 Token → 4xx |
| PLAT-001～015 | `PlatformTaskLiveIT` | MOCK→导入/草稿/投递/会话/推荐；UPDATE_APP_STATUS 推进看板 |
| RES-001～007 | `ResumeLiveIT` | 上传 txt、列表、详情、更新、分析、重写、删除 |
| JOB-001～009 | `JobLiveIT` | 粘贴 JD…打招呼/删除；JOB-008 黑名单拦截；JOB-009 默认模板打招呼 |
| CHAT-001～006 / APP-001～004 | `ConversationLiveIT` | 创建对话、消息、推荐回复、投递、看板、改状态、时间线备注 |
| STAT-001～004 / TPL-001 / BL-001 | `StatsLiveIT` | 今日/漏斗/趋势/周报；模板与黑名单 CRUD |
| UNIT-JWT / UNIT-JOB / UNIT-WORD | `JwtTokenProviderTest`、`JobServiceTest`、`ResumeWordExtractTest` | CI unit job 必跑，不依赖 Docker |
| FLOW-001～007 | `ApiFlowIT` | CI smoke：…→投递看板→统计漏斗/模板/黑名单 |

## [变更] CI 真绿 + 功能打通门禁（2026-10-18）

- **变更原因**：原先 smoke 未设 `RUN_TESTCONTAINERS`，`ContextLoadsTest` 被跳过仍显示成功；unit job 几乎无断言。
- **BE CI**：unit → Jwt/JobService/ResumeWordExtract；smoke → `RUN_TESTCONTAINERS=true` 跑 ContextLoads + **ApiFlowIT**（真实 PG/Redis）。
- **FE CI**：新增 `ci.yml` 做 `npm run generate`；Playwright 本地强制；可选 Variables `E2E_WITH_BACKEND=true`。
- **本地打通**：每个功能仍须 `*LiveIT`（IDEA 启 BE）+ `npm run test:e2e`（含 `e2e/jobs.spec.ts`）。

本地运行（先启动 **本项目** 后端，**不要**为跑测去 `docker compose up` 应用；也别误用占用 8080 的其他工程）：

```bash
# 0) CI 同款单元测试（无需后端）
cd ai-job-hunter-be
./gradlew test --tests com.aijobhunter.common.security.JwtTokenProviderTest \
  --tests com.aijobhunter.service.JobServiceTest \
  --tests com.aijobhunter.service.ResumeWordExtractTest

# 1) API Live（后端仓，IDEA/本机已启 BE）
LIVE_API_BASE=http://127.0.0.1:8088 ./gradlew test --tests com.aijobhunter.controller.AuthApiLiveIT
LIVE_API_BASE=http://127.0.0.1:8088 ./gradlew test --tests com.aijobhunter.controller.JobLiveIT
LIVE_API_BASE=http://127.0.0.1:8088 ./gradlew test --tests com.aijobhunter.controller.ConversationLiveIT

# 2) 页面 E2E（前端仓 Playwright）
cd ../ai-job-hunter-fe
NUXT_DEV_PROXY_TARGET=http://127.0.0.1:8088 npm run dev -- --port 3010   # 另开终端
PLAYWRIGHT_BASE_URL=http://127.0.0.1:3010 npm run test:e2e
```

- `*LiveIT`：后端未起则整类 **跳过**（不拉 Docker）。
- Playwright：`e2e/auth.spec.ts` + `e2e/jobs.spec.ts` + `e2e/conversations.spec.ts`（沟通/看板）。
- CI smoke：`ApiFlowIT` 在 Actions 内起容器，验证契约，不代替本地浏览器 E2E。

## [变更] Sprint6 本地回归收口（2026-11-19）

- **变更原因**：PDF/黑名单/模板落地后补门禁并跑通本地全套。
- **结果**：`JobLiveIT` 001～009；`JobServiceTest` 含黑名单/模板；FE `auth/jobs/conversations/resume-ai/stats` E2E 全过。
- **未做**：正式测试报告归档、性能压测、安全专项。~~Nuxt 4 升级~~（2026-11-26 已完成）。

## [变更] Sprint4 沟通与投递测试（2026-10-26）

- **变更原因**：落地对话/推荐回复/投递看板后补齐门禁。
- **包含代码**：`ConversationLiveIT`、`ApiFlowIT#conversationAndApplication`、`e2e/conversations.spec.ts`。

---

# 二、测试分层

## 2.1 测试金字塔

```
                        ▲
                       /E\
                      /2E \          E2E 测试
                     /     \         (少量，高价值)
                    /───────\
                   /Integration\     集成测试
                  /             \    (适量，关键路径)
                 /───────────────┐
                /   Unit Tests   \   单元测试
               /                 \   (大量，快速反馈)
              /───────────────────┘
```

## 2.2 各层测试说明

### 2.2.1 单元测试

| 项目 | 说明 |
|-----|------|
| 测试对象 | Service、Util、Agent 核心逻辑 |
| 测试框架 | JUnit 5 + Mockito |
| 运行频率 | 每次提交触发 |
| 覆盖率目标 | 核心业务 > 80% |

### 2.2.2 集成测试

| 项目 | 说明 |
|-----|------|
| 测试对象 | API 接口、数据库操作、缓存操作 |
| 测试框架 | Spring Boot Test + **Testcontainers 2.0.5**（真实 PostgreSQL + Redis 容器，与生产环境完全等价） |
| 运行频率 | 每次 push 到 main / PR 时由 CI 的 `compile` → `test` → `smoke` 三阶段触发 |
| 覆盖范围 | 关键 API 端点 + Spring 上下文冒烟（`ContextLoadsTest`） |

#### 2.2.2.1 Testcontainers 依赖约束

`build.gradle` 统一使用 `org.testcontainers:testcontainers-bom:2.0.5`，**所有子模块必须同步 2.x**，否则会触发 `org.testcontainers.shaded.*` 类缺失导致 `NoClassDefFoundError`：

| 子模块 | 坐标（2.x 新格式） | 旧坐标（1.x，已废弃） |
|--------|--------------------|------------------------|
| JUnit Jupiter 集成 | `org.testcontainers:testcontainers-junit-jupiter` | `org.testcontainers:junit-jupiter` |
| PostgreSQL | `org.testcontainers:testcontainers-postgresql` | `org.testcontainers:postgresql` |
| MySQL | `org.testcontainers:testcontainers-mysql` | `org.testcontainers:mysql` |

容器类包名也变了：`org.testcontainers.containers.PostgreSQLContainer`（1.x，有 `<SELF>` 泛型）→ `org.testcontainers.postgresql.PostgreSQLContainer`（2.x，无泛型，final class）。

> **历史教训**：2026-09-23 修复 commit `126737d`/`fix(be): 统一升级 Testcontainers 到 2.0.5` 就是因为 Spring Boot 4.1.1 的 `spring-boot-starter-test` 间接拉入了 `testcontainers:2.0.5` (core)，但 BOM 仍把子模块固定在 `1.20.4`，造成 core / module 版本错配。详细背景见 [Issue #11481](https://github.com/testcontainers/testcontainers-java/issues/11481)。

#### 2.2.2.2 集成测试基类 + 冒烟 + 认证

| 类 | 作用 |
|----|------|
| `com.aijobhunter.controller.AuthApiLiveIT` | **本地默认**：打 IDEA 已启动后端；AUTH-001～006；不启 Docker |
| `com.aijobhunter.support.AbstractIntegrationTest` | CI：共享 Testcontainers（PG + Redis） |
| `com.aijobhunter.ContextLoadsTest` | CI 冒烟（需 `RUN_TESTCONTAINERS=true`）；上下文能起 |

| 项 | 值 |
|----|----|
| 测试基类 | `AbstractIntegrationTest`（`@SpringBootTest(RANDOM_PORT)`） |
| 容器启动 | 基类 `static` 块，`POSTGRES.start()` + `REDIS.start()` |
| Property 注入 | `@DynamicPropertySource` → datasource / redis / jwt / deepseek 占位 |
| 启动镜像 | `postgres:18-alpine`、`redis:7-alpine` |
| Schema 初始化 | `withInitScript("schema-test.sql")`（创建 `app` schema） |

**禁止绕过冒烟测试**：业务代码启动报错会立即失败，阻断 CD（历史背景：2026-09-22 `ChatAgent`/`ObjectMapper` bean 缺失逃逸到生产）。

### 2.2.3 E2E 测试

| 项目 | 说明 |
|-----|------|
| 测试对象 | 核心用户流程 |
| 测试框架 | Playwright |
| 运行频率 | 预发布前 |
| 覆盖场景 | 登录、简历上传、打招呼、聊天、投递 |

---

# 三、测试用例设计

## 3.1 功能模块测试用例

### 3.1.1 用户认证模块

| 用例ID | 用例名称 | 前置条件 | 测试步骤 | 预期结果 | 优先级 |
|-------|---------|---------|---------|---------|-------|
| AUTH-001 | 正常注册 | 无 | 输入有效信息提交 | 注册成功，返回用户信息（**不含 token**）；自动化：`AuthApiLiveIT` | P0 |
| AUTH-002 | 邮箱已存在 | 已注册邮箱 | 用已注册邮箱注册 | `3002` 邮箱已被注册；`AuthApiLiveIT` | P0 |
| AUTH-003 | 短密码 | 无 | 输入6位密码 | ~~提示至少8位~~（2026-10-14）当前无服务端长度校验，可注册成功；若日后加校验须同步改测试 | P1 |
| AUTH-004 | 正常登录 | 已注册用户 | `account`=邮箱或用户名 + 正确密码 | `data.token` 有值；`AuthApiLiveIT` | P0 |
| AUTH-005 | 密码错误 | 已注册用户 | 输入错误密码 | `2001` 用户名/邮箱或密码错误；`AuthApiLiveIT` | P0 |
| AUTH-006 | Token过期 | 无效/过期 JWT | 带 `Authorization: Bearer` 访问受保护路径 | HTTP 4xx；`AuthApiLiveIT` | P0 |

### 3.1.2 简历管理模块

| 用例ID | 用例名称 | 前置条件 | 测试步骤 | 预期结果 | 优先级 |
|-------|---------|---------|---------|---------|-------|
| RES-001 | 上传PDF简历 | 已登录 | 上传有效PDF文件 | 解析成功，返回简历数据 | P0 |
| RES-002 | 上传Word简历 | 已登录 | 上传有效Word文件 | 解析成功，返回简历数据 | P0 |
| RES-003 | 上传图片简历 | 已登录 | 上传图片文件 | OCR解析成功，返回简历数据 | P1 |
| RES-004 | 上传过大文件 | 已登录 | 上传超过10MB文件 | 提示文件过大 | P1 |
| RES-005 | 上传无效格式 | 已登录 | 上传无效格式文件 | 提示不支持的格式 | P0 |
| RES-006 | 简历分析 | 有简历 | 点击分析按钮 | 开始分析，返回分析报告 | P0 |
| RES-007 | 简历重写 | 有简历 | 点击重写按钮 | 开始重写，返回新版本 | P0 |
| RES-008 | 查看分析进度 | 分析中 | 查看分析状态 | 返回分析进度 | P1 |
| RES-009 | 删除简历 | 有简历 | 点击删除 | 确认删除，简历删除 | P0 |
| RES-010 | 设置默认简历 | 有多个简历 | 设置某简历为默认 | 设置成功，默认简历变更 | P0 |

### 3.1.3 岗位管理模块

| 用例ID | 用例名称 | 前置条件 | 测试步骤 | 预期结果 | 优先级 |
|-------|---------|---------|---------|---------|-------|
| JOB-001 | 查看岗位列表 | 已登录 | 进入岗位列表页 | 显示岗位列表 | P0 |
| JOB-002 | 筛选岗位 | 有岗位数据 | 按城市、状态筛选 | 显示筛选后结果 | P0 |
| JOB-003 | 搜索岗位 | 有岗位数据 | `GET /jobs?keyword=` | 只返回匹配项；无匹配 `total=0` | P0 |
| JOB-004 | 查看岗位详情 | 有岗位 | 点击岗位查看详情 | 显示岗位完整信息 | P0 |
| JOB-005 | JD分析 | 有岗位 | 点击分析JD | 开始分析，返回分析结果 | P0 |
| JOB-006 | 计算匹配度 | 有简历和岗位 | 请求匹配度 | 返回匹配度分数和详情 | P0 |
| JOB-007 | 添加黑名单 | 有岗位 | 点击加入黑名单 | 岗位移至黑名单 | P1 |
| JOB-008 | 删除岗位 | 有岗位 | 点击删除岗位 | 确认后删除岗位 | P1 |
| JOB-010 | 搜索建议 | 有资料关键词或岗位 | `GET /jobs/search-suggestions` | `items` 来自 preferences / 岗位真实字段 | P0 |

### 3.1.4 打招呼模块

| 用例ID | 用例名称 | 前置条件 | 测试步骤 | 预期结果 | 优先级 |
|-------|---------|---------|---------|---------|-------|
| GRT-001 | 生成打招呼话术 | 有简历和岗位 | 点击生成话术 | 返回个性化话术 | P0 |
| GRT-002 | 发送打招呼 | 已生成话术 | 点击发送 | 打招呼发送成功 | P0 |
| GRT-003 | 半自动模式确认 | 模式=半自动 | 生成后确认发送 | 确认后发送 | P0 |
| GRT-004 | 话术复制 | 已生成话术 | 点击复制 | 话术复制到剪贴板 | P1 |
| GRT-005 | 话术编辑 | 已生成话术 | 点击编辑 | 可编辑话术后发送 | P1 |

### 3.1.5 聊天模块

| 用例ID | 用例名称 | 前置条件 | 测试步骤 | 预期结果 | 优先级 |
|-------|---------|---------|---------|---------|-------|
| CHT-001 | 查看对话列表 | 有对话 | 进入对话列表 | 显示对话列表 | P0 |
| CHT-002 | 查看聊天详情 | 有对话 | 点击对话查看 | 显示完整聊天记录 | P0 |
| CHT-003 | 获取AI推荐回复 | HR有新消息 | 请求推荐回复 | 返回多条推荐回复 | P0 |
| CHT-004 | 发送推荐回复 | 有推荐回复 | 点击发送 | 回复发送成功 | P0 |
| CHT-005 | 手动发送消息 | 在聊天页 | 输入消息发送 | 消息发送成功 | P0 |
| CHT-006 | 复制推荐回复 | 有推荐回复 | 点击复制 | 回复复制成功 | P1 |
| CHT-007 | 编辑后发送 | 有推荐回复 | 编辑后发送 | 编辑后消息发送 | P1 |

### 3.1.6 投递模块

| 用例ID | 用例名称 | 前置条件 | 测试步骤 | 预期结果 | 优先级 |
|-------|---------|---------|---------|---------|-------|
| APP-001 | 查看投递看板 | 有投递 | 进入投递看板 | 显示Kanban看板 | P0 |
| APP-002 | 查看投递列表 | 有投递 | 进入投递列表 | 显示投递列表 | P0 |
| APP-003 | 查看投递详情 | 有投递 | 点击投递查看 | 显示投递详情和时间线 | P0 |
| APP-004 | 更新投递状态 | 有投递 | 修改投递状态 | 状态更新成功 | P0 |
| APP-005 | 查看投递统计 | 有投递数据 | 进入统计页 | 显示统计图表 | P0 |

### 3.1.7 策略模块

| 用例ID | 用例名称 | 前置条件 | 测试步骤 | 预期结果 | 优先级 |
|-------|---------|---------|---------|---------|-------|
| STR-001 | 设置求职偏好 | 已登录 | 设置关键词、城市等 | 设置成功 | P0 |
| STR-002 | 设置自动化模式 | 已登录 | 切换自动化模式 | 模式切换成功 | P0 |
| STR-003 | 添加黑名单 | 已登录 | 添加公司/关键词黑名单 | 添加成功 | P0 |
| STR-004 | 删除黑名单 | 有黑名单 | 删除黑名单项 | 删除成功 | P1 |
| STR-005 | 管理打招呼模板 | 已登录 | 创建/编辑模板 | 操作成功 | P0 |

### 3.1.8 统计模块

| 用例ID | 用例名称 | 前置条件 | 测试步骤 | 预期结果 | 优先级 |
|-------|---------|---------|---------|---------|-------|
| STA-001 | 查看今日概览 | 有数据 | 进入首页仪表盘 | 显示今日数据 | P0 |
| STA-002 | 查看求职漏斗 | 有数据 | 进入统计页 | 显示漏斗图 | P0 |
| STA-003 | 查看趋势图 | 有数据 | 查看周/月趋势 | 显示趋势图 | P0 |
| STA-004 | 生成周报 | 有本周数据 | 点击生成周报 | 生成周报成功 | P0 |

---

## 3.2 AI Agent 测试用例

### 3.2.1 JD Analyzer Agent

| 用例ID | 输入 | 预期输出 | 评估标准 |
|-------|-----|---------|---------|
| JD-001 | 标准Java岗位JD | 返回完整分析 | 包含所有技能、要求 |
| JD-002 | 简短JD（少于100字） | 返回分析 | 能提取有效信息 |
| JD-003 | 格式混乱的JD | 返回分析 | 能处理格式问题 |
| JD-004 | 纯图片JD | 返回OCR结果 | 能提取文字信息 |

### 3.2.2 Match Agent

| 用例ID | 输入 | 预期输出 | 评估标准 |
|-------|-----|---------|---------|
| MT-001 | 完全匹配简历+岗位 | 85+分 | 分数合理 |
| MT-002 | 部分匹配 | 60-80分 | 分数与匹配度相符 |
| MT-003 | 完全不匹配 | <40分 | 分数低 |
| MT-004 | 缺少关键技能 | 低分+缺失技能识别 | 缺失技能正确识别 |

### 3.2.3 Greet Agent

| 用例ID | 输入 | 预期输出 | 评估标准 |
|-------|-----|---------|---------|
| GR-001 | 标准输入 | 个性化话术 | 话术个性化、非模板 |
| GR-002 | 不同岗位 | 不同话术 | 话术与岗位相关 |
| GR-003 | 不同简历 | 不同话术 | 话术与简历相关 |
| GR-004 | 话术长度 | 100-200字 | 长度适中 |

### 3.2.4 Chat Agent

| 用例ID | 场景 | 预期输出 | 评估标准 |
|-------|-----|---------|---------|
| CA-001 | 询问薪资 | 合适回复 | 回复合理、符合角色 |
| CA-002 | 询问经历 | 合适回复 | 回复突出简历亮点 |
| CA-003 | 约面试 | 合适回复 | 积极回应、确认时间 |
| CA-004 | 拒绝 | 合适回复 | 礼貌接受 |

---

# 四、测试环境

## 4.1 环境划分

```
┌─────────────────────────────────────────────────────────────┐
│                        测试环境                              │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│  ┌─────────────┐    ┌─────────────┐    ┌─────────────┐     │
│  │   Dev       │    │   Test      │    │   Staging   │     │
│  │  开发环境    │    │  测试环境   │    │   预发布环境 │     │
│  │             │    │             │    │             │     │
│  │ 开发人员自测 │    │ 功能测试    │    │ 集成测试    │     │
│  │ 本地运行    │    │ CI/CD触发   │    │ 发布前验证   │     │
│  └─────────────┘    └─────────────┘    └─────────────┘     │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

## 4.2 环境配置

| 环境 | 用途 | 数据 | 特点 |
|-----|------|-----|------|
| Dev | 开发自测 | 模拟数据 | 可随意操作 |
| Test | 功能测试 | 脱敏真实数据 | 独立数据库 |
| Staging | 预发布 | 生产数据副本 | 与生产一致 |

> **Testcontainers 镜像对齐约定**：集成测试中 Testcontainers 拉取的镜像必须与 `docker-compose.yml` 生产配置严格一致（`postgres:18-alpine`、`redis:7-alpine`）。镜像不一致会导致测试通过但生产失败。每次升级中间件版本时，必须先改 `docker-compose.yml` → 再同步 Testcontainers 镜像 tag → 再跑 `ContextLoadsTest` 验证。

---

# 五、测试数据

## 5.1 测试数据策略

| 类型 | 来源 | 脱敏 | 管理 |
|-----|------|-----|------|
| 用户数据 | 测试账号 | 是 | Fixtures |
| 简历数据 | 模拟简历 | 是 | Fixtures |
| 岗位数据 | 模拟JD | 是 | Fixtures |
| 对话数据 | 模拟对话 | 是 | Fixtures |

## 5.2 Fixtures 示例

```python
# tests/fixtures/resumes.py
@pytest.fixture
def sample_resume():
    return {
        "name": "测试简历",
        "type": "TECHNICAL",
        "parsed_data": {
            "personal_info": {
                "name": "张三",
                "phone": "138****8888",
                "email": "test@example.com"
            },
            "skills": ["Java", "Spring", "MySQL"],
            "experience": [
                {
                    "company": "XX科技",
                    "position": "Java工程师",
                    "duration": "2021-2024"
                }
            ]
        }
    }
```

---

# 六、自动化测试

## 6.1 CI/CD 流水线

```
┌─────────────────────────────────────────────────────────────┐
│                     CI/CD 流水线                             │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│  代码提交 → 静态检查 → 单元测试 → 构建 → 集成测试 → 部署     │
│                                                             │
│     ↓           ↓           ↓           ↓          ↓      │
│  ESLint      JUnit       Docker      Spring      Test      │
│  Prettier    Coverage    Build       Boot       Env        │
│  SonarQube                                    Deploy       │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

## 6.2 GitHub Actions 配置

```yaml
# .github/workflows/ci.yml
name: CI

on:
  push:
    branches: [main, develop]
  pull_request:
    branches: [main]

jobs:
  test:
    runs-on: ubuntu-latest
    
    services:
      postgres:
        image: postgres:18
        env:
          POSTGRES_PASSWORD: test
        options: >-
          --health-cmd pg_isready
          --health-interval 10s
          --health-timeout 5s
          --health-retries 5
      
      redis:
        image: redis:7
        options: >-
          --health-cmd "redis-cli ping"
          --health-interval 10s
          --health-timeout 5s
          --health-retries 5

    steps:
      - uses: actions/checkout@v4
      
      - name: Set up JDK 21
        uses: actions/setup-java@v4
        with:
          distribution: 'temurin'
          java-version: '21'
      
      - name: Run Unit Tests
        run: ./gradlew test
        
      - name: Run Integration Tests
        run: ./gradlew integrationTest
        
      - name: Upload Coverage
        uses: codecov/codecov-action@v3
```

## 6.3 测试覆盖率要求

| 模块 | 覆盖率目标 |
|-----|----------|
| Controller | > 70% |
| Service | > 80% |
| Repository | > 70% |
| Agent | > 80% |
| Util | > 90% |
| **整体** | **> 75%** |

---

# 七、AI 效果评估

## 7.1 评估指标

| 指标 | 说明 | 评估方式 |
|-----|------|---------|
| 准确性 | 输出内容是否正确 | 人工评估 |
| 相关性 | 输出是否与输入相关 | 人工评估 + 自动评估 |
| 流畅性 | 输出语言是否流畅 | 人工评估 |
| 实用性 | 输出是否可使用 | 人工评估 |
| 响应时间 | 生成速度 | 自动统计 |

## 7.2 评估标准

### 7.2.1 打招呼话术评分标准

| 维度 | 权重 | 评分标准 |
|-----|-----|---------|
| 个性化 | 30% | 话术与JD/简历相关程度 |
| 完整性 | 20% | 包含必要信息程度 |
| 流畅性 | 20% | 语言自然程度 |
| 长度合适 | 15% | 100-200字范围 |
| 引导性 | 15% | 是否有后续沟通引导 |

### 7.2.2 聊天回复评分标准

| 维度 | 权重 | 评分标准 |
|-----|-----|---------|
| 准确性 | 30% | 回复内容正确程度 |
| 适当性 | 25% | 回复符合场景程度 |
| 专业性 | 20% | 回复专业程度 |
| 礼貌性 | 15% | 语气礼貌程度 |
| 效率 | 10% | 回复效率 |

## 7.3 人工评估流程

```
1. 随机抽样输出样本
2. 评估人员独立评分
3. 计算平均分
4. 低于阈值则触发优化
```

---

# 八、缺陷管理

## 8.1 缺陷等级

| 等级 | 定义 | 处理要求 |
|-----|------|---------|
| P0 | 系统崩溃、数据丢失 | 立即修复 |
| P1 | 核心功能不可用 | 24小时内修复 |
| P2 | 功能异常、不影响主流程 | 72小时内修复 |
| P3 | UI问题、体验问题 | 下个版本修复 |

## 8.2 缺陷报告模板

```markdown
## 缺陷标题

**缺陷ID**: BUG-001
**严重等级**: P0/P1/P2/P3
**发现日期**: 2026-09-02
**发现人**: 张三
**版本**: V1.0.0

### 环境信息
- 浏览器：
- 操作系统：
- 网络环境：

### 复现步骤
1. 
2. 
3. 

### 预期结果
...

### 实际结果
...

### 截图/日志
[附件]

### 根因分析
...

### 修复方案
...
```

---

# 九、测试里程碑

## 9.1 测试计划

| 阶段 | 时间 | 主要任务 |
|-----|------|---------|
| 测试设计 | Sprint 1 | 测试用例编写 |
| 单元测试 | Sprint 2-5 | 随开发进行 |
| 功能测试 | Sprint 4-5 | 全面测试 |
| 集成测试 | Sprint 5 | E2E 测试 |
| 回归测试 | Sprint 6 | BUG 修复后 |
| 验收测试 | Sprint 6 | 预发布验证 |
| 发布测试 | Sprint 6 | 生产验证 |

## 9.2 测试里程碑

```
里程碑 M1：Sprint 3 结束
  ✅ 测试用例完成

里程碑 M2：Sprint 5 结束
  ✅ 第一轮功能测试完成

里程碑 M3：Sprint 6 结束
  ✅ 集成测试完成
  ✅ BUG 全部修复
  ✅ 验收测试通过
```

---

# 十、风险与应对

## 10.1 测试风险

| 风险 | 影响 | 可能性 | 应对措施 |
|-----|-----|-------|---------|
| BOSS 接口变化 | 高 | 中 | 建立接口监控，及时更新测试用例 |
| AI 输出不稳定 | 中 | 高 | 增加评估样本量，多次测试 |
| 测试环境不稳定 | 中 | 低 | 容器化部署，自动化恢复 |
| 测试数据不足 | 中 | 中 | 提前准备测试数据 |
| 人员不足 | 高 | 低 | 合理分配任务，优先级排序 |

## 10.2 回归测试策略

```
每次发布前执行回归测试：
1. 核心功能（登录、简历、打招呼、聊天、投递）
2. 最近修改的功能
3. 相关联的功能
4. 边界条件测试
```

---

# 十一、附录

## 11.1 测试工具清单

| 工具 | 用途 |
|-----|------|
| JUnit 5 | Java 单元测试 |
| Mockito | Mock 框架 |
| Testcontainers | 容器化测试数据库（2.0.5，BOM 统一管控） |
| Testcontainers PostgreSQL | PostgreSQL 容器模块（`org.testcontainers:testcontainers-postgresql`） |
| Testcontainers JUnit Jupiter | JUnit 5 集成（`org.testcontainers:testcontainers-junit-jupiter`） |
| Playwright | E2E 测试 |
| JaCoCo | 覆盖率统计 |
| SonarQube | 代码质量检查 |
| Postman/Newman | API 测试 |
| JMeter | 性能测试 |

## 11.2 参考文档

| 文档 | 路径 |
|-----|------|
| API 规范 | `docs/05-API-SPECIFICATION.md` |
| Agent 规范 | `docs/06-AGENT-SPECIFICATION.md` |
| 开发计划 | `docs/08-DEVELOPMENT-PLAN.md` |
