# AI Job Hunter — Roadmap

> 活规格。只记 **Now / Next / Later**。历史 Sprint / V2 阶段表见归档 `docs/08-DEVELOPMENT-PLAN.md`、`docs/12-V2-PLATFORM-AGENT-PLAN.md`、`docs/11-SPRINT6-TEST-REPORT.md`（只读）。  
> 「仍未完成」来自上述归档与两端 README；**新活只改本文件 + feature 目录**。

## Status legend

- `complete` / `in-progress` / `pending` / `backlog` / `blocked`

---

## MVP（V1.0）— complete

| ID | 内容 | Status |
|---|---|---|
| mvp-auth-profile | 注册登录、资料、改密码 | complete |
| mvp-resume-ai | 简历上传解析 + AI 分析/建议 | complete |
| mvp-job-paste | 粘贴 JD、分析、匹配、打招呼、黑名单/模板 | complete |
| mvp-chat-board-stats | 沟通推荐、投递看板、统计周报、设置 | complete |

依据：`docs/11-SPRINT6-TEST-REPORT.md`（2026-11-23）。

---

## V2 半自动（A～C）— complete

| ID | 内容 | Status |
|---|---|---|
| v2-a-platform-mock | connection/task + BOSS/猎聘本机半自动确认流 + `/platforms`（已去 MOCK 主路径） | complete |
| v2-b-import-jd | 本机粘贴 JD → `IMPORT`；剪贴板话术 | complete |
| v2-c-chat-semi | `IMPORT_CHAT` / `DRAFT_*` / `SUGGEST_REPLY` 回填复制；`MARK_APPLIED` | complete |

依据：归档 `docs/12-V2-PLATFORM-AGENT-PLAN.md` §10；两端 README（2026-11-27）。  
**不建**独立 `ai-job-hunter-agent` 仓。

---

## 从归档捞出的未完成项（总表）

| 来源 | 项 | 归类 |
|---|---|---|
| V2 §5 阶段 C 延后 | ~~投递看板细粒度状态与平台任务更多联动~~（2026-12-07 → `board-status-sync` complete） | complete |
| `08` §7.2 | 薪资谈判助手 | **Now** |
| `08` §7.2 | Offer 对比 | **Now** |
| V2 §5 阶段 B | 猎聘等官方/开放 API | Next（**blocked**：需正式合作） |
| V2 §5 阶段 D / Sprint6 | BOSS 等真站代登代发 | Later（**blocked**：需官方授权） |
| `08` §7.2 | 面试辅助（题库 / 模拟） | Later |
| `08` §7.1 | 多平台连接（拉勾 / 智联等） | Later |
| `08` §7.1 | 简历 A/B 测试 | Later |
| `08` §7.1 | 投递优化（智能选简历 / 时机） | Later |
| Sprint6 §4 / §7 | 专项压测、正式渗透、依赖 CVE 全扫 | Later |
| `08` §7.3 | 智能策略优化、行业趋势分析 | Later |
| `application.yml` | 引入 Flyway、收敛 `ddl-auto` | Later（工程债，非产品承诺） |
| Sprint6 已知限制 | 独立「HR 意图」接口；完整策略引擎 | Later / 非目标见 mission |

---

## Now（≤3）

| ID | 内容 | Status | Feature spec |
|---|---|---|---|
| job-keyword-search | 岗位关键词真搜 + 基于资料的搜索建议（不爬站） | in-progress | `specs/2026-12-07-job-keyword-search/` |
| salary-assist | 薪资谈判助手 | pending | _尚未开夹_ |
| offer-compare | 多 Offer 对比分析 | pending | _尚未开夹_ |

### 本轮刚完成

| ID | 内容 | Status | Feature spec |
|---|---|---|---|
| site-home-auth | 公开官网首页；登录后回首页；顶栏账户菜单（资料/设置/退出） | complete | `specs/2026-12-07-site-home-auth/` |
| board-status-sync | 投递看板细粒度状态与平台任务联动 | complete | `specs/2026-11-28-board-status-sync/` |

> 实现前须写 `specs/YYYY-MM-DD-<slug>/` 三件套并等人确认。拍板前**不要**开写大功能代码。

---

## Next

| ID | 内容 | Status | Notes |
|---|---|---|---|
| liepin-official-api | 猎聘（或其它）官方/合作 API 同步岗位 | blocked | 有正式合作再开；在此之前继续本机导入 |
| interview-assist | 面试题库 / 模拟面试 | pending | 归档 `08` §7.2 P2 |
| apply-optimize | 智能选简历、优化投递时机 | pending | 归档 `08` §7.1 |

---

## Later / Backlog

| ID | 内容 | Status | Notes |
|---|---|---|---|
| stage-d-boss | BOSS 等真站半自动/代发 | blocked | **原因：需官方/明确授权**；默认仍半自动；单独威胁建模 |
| multi-platform | 拉勾 / 智联等平台连接 | backlog | 一次不上全平台 |
| resume-ab | 简历 A/B 测试 | backlog | |
| load-security-pass | 专项压测 + 正式渗透 + CVE 全扫 | backlog | 不阻塞已发布 V1 |
| flyway-migrate | 引入 Flyway，收敛 JPA `ddl-auto` | backlog | 工程债 |
| v3-strategy-trends | 智能策略优化、行业趋势 | backlog | 归档 V3 |
| hr-intent-api | 独立 HR 意图接口 | backlog | 现意图随推荐回复返回 |

---

## How to add work

见 `specs/method.md`。
