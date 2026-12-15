# AGENTS — ai-job-hunter-be

本仓是 AI Job Hunter **后端**，并承载工作区 **活规格**（colincalnan SDD）。前端仓：`ai-job-hunter-fe`。

## 先读

1. `specs/mission.md`
2. `specs/tech-stack.md`（含 FE UI 红线 §2.1）
3. `specs/roadmap.md`
4. 流程细节：`specs/method.md`（短文；全局默认见 `~/.cursor/rules/sdd-development.mdc`）

## 规则

- **有行为变更**：先挂 `specs/roadmap.md`，再写 `specs/YYYY-MM-DD-<slug>/` 三件套（requirements / plan / validation），等人确认后再改 be/fe 代码。
- **旧 `docs/` 不算 SDD**：`docs/01`～`08`、`11`、`12` 等产品/技术/Sprint 材料只作**归档参考**，不为新功能改；冲突以 `specs/` + 代码为准。
- **例外（非规格材料，仍可维护）**：须是运维 / 测试门禁类，且**本文件写明路径**。当前仍维护：
  - `docs/10-DEPLOYMENT.md`（部署与运维、CD / Traefik FAQ）
  - `docs/09-TEST-STRATEGY.md`（测试策略与本地/CI 门禁）
- **小修**（typo / 纯注释 / 纯格式 / 不改对外行为的重构）：可跳过 feature spec。
- 提交说明类型：`feat|fix|refactor|docs|chore|…`（全局 git 规则）；**不要**自动 `git commit`，除非用户当次明确要求。

## 旧文档怎么引用

在 feature `requirements.md` 写一行即可，例如：

> 背景见归档 `docs/12-V2-PLATFORM-AGENT-PLAN.md` §5；本次以本 spec 为准。

## 用户说明书

面向求职者的用法说明以 **`ai-job-hunter-fe/README.md`** 为准（页面路径、本地启停、E2E）。
