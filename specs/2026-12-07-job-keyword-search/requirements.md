# Requirements — job-keyword-search

> 归档引用：`docs/05-API-SPECIFICATION.md` GET `/jobs` 的 `keyword`；`docs/09-TEST-STRATEGY.md` JOB-003「搜索岗位」。冲突以本 spec 为准。  
> 范围：**A** 已入库岗位真搜 + **B** 基于资料的真实搜索建议（不爬站、不 LLM 瞎编）。

## Goal

在「我的岗位」能用关键词**真实过滤**已粘贴/导入的 JD；并根据资料里的求职关键词、意向城市、已有岗位技能给出**可点的搜索建议**（数据来自用户自己的内容）。

## In scope

### A — 关键词搜索

- `GET /api/v1/jobs?keyword=`：对当前用户岗位做不区分大小写包含匹配  
  字段：`title` / `companyName` / `city` / `salaryText` / `rawDescription` / `keywords`（JSON 列表拼成文本）
- 空 `keyword` = 全量列表（与现行为一致）
- FE `/jobs`：搜索框；输入后请求带 `keyword`；清空恢复全量

### B — 搜索建议

- `GET /api/v1/jobs/search-suggestions`：返回 `items: string[]`（去重、保序、上限 12）
- 来源（真实数据，无假列表）：
  1. 资料 `preferences` 里的求职关键词 / 意向城市（与 profile 页一致）
  2. 用户已有岗位的 `keywords`、出现过的 `city`
- FE：建议以可点击 chip 展示；点一下填入搜索并触发 A

## Out of scope

- ❌ 招聘站真搜岗 / Cookie / 爬虫（阶段 D）
- ❌ 本轮不接 LLM 生成「建议搜什么」（后续可另开）
- ❌ 分页、复杂筛选（状态/薪资区间）
- ❌ 改投递看板 / 平台页

## Success / failure

| 场景 | 期望 |
|---|---|
| 有岗位含「Java」，`keyword=Java` | 列表只含匹配项 |
| `keyword` 无匹配 | `items=[]`，`total=0` |
| 未登录 | 401 |
| 资料有关键词 / 有岗位技能 | suggestions 非空且来自真实字段 |
| 新用户无资料无岗位 | suggestions 可为 `[]` |
