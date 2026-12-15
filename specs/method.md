# AI Job Hunter — SDD Method

本工作区采用 [colincalnan/sdd](https://github.com/colincalnan/sdd) 思路（与全局规则 `~/.cursor/rules/sdd-development.mdc` 一致）：**先规格，再代码**。  
活规格在 **`ai-job-hunter-be/specs/`**；本文件只写本仓差异，不重复全局全文。

## Constitution（每会话先读）

1. `specs/mission.md`
2. `specs/tech-stack.md`
3. `specs/roadmap.md`

改这三份 = 改「宪法」，须用户明确同意；禁止借做功能之机偷偷改。

## 目录

```text
ai-job-hunter-be/
├── AGENTS.md
├── specs/
│   ├── mission.md
│   ├── tech-stack.md          # 含 FE UI 红线 §2.1
│   ├── roadmap.md
│   ├── method.md              # 本文件
│   └── YYYY-MM-DD-<slug>/
│       ├── requirements.md
│       ├── plan.md
│       └── validation.md
└── docs/                      # 多为归档；例外见 AGENTS.md
```

前端仓 `ai-job-hunter-fe/AGENTS.md` 指向本目录。改 FE 布局时改 `tech-stack.md` §2.1，不另建顶层规格文件。

## 与归档 `docs/` 的关系

- **旧 `docs/` 不算 SDD**：PRD / TDS / Sprint / V2 规划等只作归档参考；冲突以 `specs/` + 代码为准。
- **仍维护（非规格）**：`docs/10-DEPLOYMENT.md`、`docs/09-TEST-STRATEGY.md`（见 `AGENTS.md`）。
- 引用时写：`见归档 docs/….md §…；冲突以本 feature spec / mission 为准。`
- 不要双写：不要既改归档 PRD/TDS 又改 `specs/`。

## 主循环（摘要）

1. **Read** — constitution + roadmap；确认工作已在 Now/Next  
2. **Interview** — 缺要什么 / 约束 / 失败与成功场景则停，禁止瞎编（未知标 `_TBD_`）  
3. **Spec** — feature 三件套  
4. **Confirm** — 等人确认后再写应用代码  
5. **Implement** — 按 plan；门禁见 `docs/09-TEST-STRATEGY.md` §1.3（`*LiveIT` + FE e2e）  
6. **Validate** — 勾 validation  
7. **Ship** — roadmap 标 complete；提交说明只给文本除非用户要求 commit  

**可跳过 feature spec**：typo、纯注释、纯格式、不改对外行为的重构。

## MVP

- 本项目 MVP = roadmap **V1.0 complete**，不必再开 `mvp-*` 功能夹。  
- V2 A～C 已 complete；新增强走普通 feature 目录。  
- 阶段 D / 官方 API 等 **blocked** 项未解除前不要当成 Now 强开。
