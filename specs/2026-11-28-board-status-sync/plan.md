# Plan — board-status-sync

> 实现前须 `requirements.md` 拍板通过。下列任务在确认后勾选推进。

## 改哪些仓

| 仓 | 改动 |
|---|---|
| `ai-job-hunter-be` | `PlatformService` / `PlatformController` 支持 `UPDATE_APP_STATUS`；复用 `ApplicationService.updateStatus`；LiveIT |
| `ai-job-hunter-fe` | `/platforms` 表单 + e2e；可选列表拉 `/api/v1/applications/kanban` 或列表 API |
| `ai-job-hunter-be/specs` | 本目录；`roadmap.md` 状态 |

## 任务组

- [x] 1. BE：`ALLOWED_ACTIONS` 加入 `UPDATE_APP_STATUS`；createTask 校验 `applicationId` + `targetStatus`（及可选 note）
- [x] 2. BE：confirm 时 `updateStatus`；result 回写 `applicationId` / `status` / message
- [x] 3. BE：`CreateTaskRequest` 增加字段（备注复用 `applyNote`）；Controller 透传
- [x] 4. BE：`PlatformTaskLiveIT` PLAT-014/015（须本机重启新 BE 后跑绿）
- [x] 5. FE：`/platforms` 动作与表单；加载 `/api/v1/applications`
- [x] 6. FE：`e2e/platforms.spec.ts` 主路径（须代理指向新 BE）
- [ ] 7. roadmap `board-status-sync` → complete；两端 README 已更新能力说明；门禁勾完后收尾

## 技术要点

- 不新增状态枚举；不访问招聘站
- 鉴权与跨用户隔离沿用现有 platform / application 查询
- 本地门禁：IDEA 启本 BE → LiveIT；FE Playwright（代理指向本 BE）

## 风险

- 投递列表 API：若只有 kanban 无扁平 list，FE 可展平 columns，或 BE 小补 list 接口（确认实现时再选更简单的）
- 与 `MARK_APPLIED` 重复建投递无关；本动作只更新已有记录
