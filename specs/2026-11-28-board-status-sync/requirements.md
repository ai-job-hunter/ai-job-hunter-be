# Requirements — board-status-sync

> 归档引用：`docs/12-V2-PLATFORM-AGENT-PLAN.md` §5 阶段 C「投递状态与看板联动的更多自动化」延后项。冲突以本 spec 为准。  
> Roadmap：`board-status-sync`（Now #1）。

## Goal

在**不代登、不爬站**前提下，让用户能从「平台」半自动流程里，把已有投递记录推进到看板细粒度状态（已查看 / 有回复 / 面试中 / Offer / 拒绝 / 撤回），并留下时间线，而不必只去看板页手改。

## In scope（本期提案，待确认）

1. 平台新动作 **`UPDATE_APP_STATUS`**
   - 选一条**已有**投递记录 + 目标状态（现有枚举）+ 可选备注
   - 建任务 → 用户确认 → 调用现有 `ApplicationService.updateStatus`（时间线与看板页改状态一致）
2. FE `/platforms`：动作下拉增加该项；表单选投递（展示岗位/公司/当前状态）+ 目标状态 + 备注
3. 确认成功后：任务结果带 `applicationId` / 新 `status`；可链到 `/applications`
4. 门禁：BE `*LiveIT` 一条；FE `e2e/platforms.spec.ts` 补一条主路径

**状态枚举（沿用现网，不新增）**：`SUBMITTED` | `VIEWED` | `REPLIED` | `INTERVIEWING` | `OFFERED` | `REJECTED` | `WITHDRAWN`

## Out of scope

- ❌ 根据聊天内容**自动猜**状态（不做 AI 推断）
- ❌ `IMPORT_CHAT` / `SUGGEST_REPLY` 隐式改看板状态
- ❌ 真站回写 / Cookie / 代发（阶段 D）
- ❌ 改看板页本身的交互（已有下拉推进）
- ❌ 新建投递（仍用 `MARK_APPLIED`）
- ❌ 薪资谈判 / Offer 对比（其它 Now 项）

## Success / failure

| 场景 | 期望 |
|---|---|
| 有投递记录，选合法目标状态并确认 | 看板该卡进对应列；时间线有「状态 → …」；任务 `DONE` |
| 未选投递或未选状态就建任务 | 400 + 中文提示 |
| 投递不属于当前用户 / 不存在 | 400 或不存在类错误（与现网一致） |
| 非法状态字符串 | 400「不支持的状态」 |
| 未登录 | 401 |

## 已拍板（2026-11-28）

1. **入口**：平台新动作 `UPDATE_APP_STATUS` ✅  
2. **同状态再确认**：允许（可当补备注 / 再记一笔时间线）✅  
3. **目标状态**：空白必选，无默认 ✅
