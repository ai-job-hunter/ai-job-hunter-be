# Plan — site-home-auth

## 改哪些仓

| 仓 | 改动 |
|---|---|
| `ai-job-hunter-fe` | `/` 官网；`/dashboard`；layout 图标；auth 跳转；e2e；README |
| `ai-job-hunter-be` | 仅 `specs/` + roadmap（无 API 变更） |

## 任务组

- [x] 1. 仪表盘内容迁 `pages/dashboard.vue`
- [x] 2. `pages/index.vue` 公开官网首页
- [x] 3. `layouts/default.vue`：登录/退出图标；`/` 隐藏业务 nav
- [x] 4. `useAuth.logout` → `/`；layout 去掉无 token 强制跳登录
- [x] 5. e2e auth/stats 对齐新路由与图标
- [x] 6. README + roadmap

## 风险

- e2e 仍断言「仪表盘」在 `/` → 改为首页品牌 + `/dashboard`
