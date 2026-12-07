# Plan — job-keyword-search

## 改哪些仓

| 仓 | 改动 |
|---|---|
| `ai-job-hunter-be` | `JobService` / `JobController`；LiveIT；`docs/09`；roadmap |
| `ai-job-hunter-fe` | `/jobs` 搜索 + 建议 chips；e2e |

## 任务组

- [x] 1. BE：`list(userId, keyword)` 内存过滤（岗位量小，够用）
- [x] 2. BE：`searchSuggestions(userId)` 聚合 preferences + jobs
- [x] 3. BE：`GET ?keyword=` + `GET /search-suggestions`（路由在 `/{id}` 前）
- [x] 4. BE：`JobLiveIT` JOB-003 搜索 + JOB-010 suggestions（插在合适 Order）
- [x] 5. FE：搜索框 + 建议；debounce 可选（先按钮/回车/点 chip）
- [x] 6. FE：`e2e/jobs.spec.ts` 补搜索断言
- [x] 7. roadmap：本项 in-progress → 门禁通过后 complete；`board-status-sync` 已标 complete

## 风险

- `/{id}` 误吃 `search-suggestions` → 专用 mapping 放前面 / 精确路径
- keywords jsonb 过滤：Java 侧转字符串匹配即可
