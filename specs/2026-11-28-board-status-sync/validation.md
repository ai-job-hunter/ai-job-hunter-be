# Validation — board-status-sync

## 可执行检查（实现后勾）

### BE LiveIT

- [ ] 缺 `applicationId` 或 `targetStatus` 建 `UPDATE_APP_STATUS` → 400
- [ ] 合法任务确认 → 200；对应投递 `status` 变为目标值；时间线有状态变更
- [ ] 未登录调 platforms 任务 → 401（若已有通用覆盖可引用，不强制重复）

> 2026-11-28：对旧进程 `8088` 跑过一轮，PLAT-014/015 失败（400 不支持动作）。**须 IDEA 重启本 BE 加载新 class 后再勾。**

命令形态（端口以本机为准）：

```bash
# IDEA 已启本 BE 后
LIVE_API_BASE=http://127.0.0.1:8088 ./gradlew test --tests com.aijobhunter.controller.PlatformTaskLiveIT
```

### FE E2E

- [ ] 登录 → `/platforms` → MOCK 连接 → `UPDATE_APP_STATUS` → 选投递与状态 → 确认 → 任务完成；打开看板可见新列

```bash
PLAYWRIGHT_BASE_URL=http://127.0.0.1:3010 npm run test:e2e -- e2e/platforms.spec.ts
```

### 手工烟测

1. 先 `MARK_APPLIED` 或看板已有一条投递  
2. 平台页推进到「面试中」并备注 → 看板面试中列出现该卡，时间线可见  
3. 页面顶部仍提示不代登、不存 Cookie  

## 不做本期

- 自动从聊天推断状态的用例  
- 真站联调  
