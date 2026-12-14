# AI Job Hunter Backend

Spring Boot 后端：求职材料管理 + DeepSeek AI（分析 JD / 简历 / 打招呼 / 回复 / 周报）。

**活规格（SDD）**：先读 [`AGENTS.md`](./AGENTS.md) → `specs/mission.md` / `tech-stack.md` / `roadmap.md`。旧 `docs/` 多为归档；运维与测试门禁仍维护 `docs/10-DEPLOYMENT.md`、`docs/09-TEST-STRATEGY.md`。

## 范围

- **V1**：注册登录、简历（txt/PDF/Word）、粘贴 JD、**关键词搜索与建议**、匹配与打招呼、手动沟通、投递看板、统计与设置  
- **V2（已落地 A～C + 看板推进）**：`/api/v1/platforms/**` BOSS/猎聘本机半自动 + 导入 JD/会话、草稿/AI 推荐复制与回填、`UPDATE_APP_STATUS` 推进投递状态；**不建**独立 agent 仓  
- **不做 / 待授权**：BOSS 等真站代登代发（阶段 D）

方案：`docs/12-V2-PLATFORM-AGENT-PLAN.md`。用户说明书见前端 `ai-job-hunter-fe/README.md`。

## 本地启动

```bash
# 需本机 PostgreSQL + Redis；环境变量见 .env.example（只填键，勿把密钥贴进对话）
./gradlew bootRun
# 健康检查
curl -s http://127.0.0.1:8080/actuator/health
```

端口默认 `8080`；若被占用可在 IDEA / `SERVER_PORT` 改成 `8088`。

## 测试门禁

```bash
# CI 同款单元测试
./gradlew test \
  --tests com.aijobhunter.common.security.JwtTokenProviderTest \
  --tests com.aijobhunter.service.JobServiceTest \
  --tests com.aijobhunter.service.ResumeWordExtractTest

# Live API：先 IDEA 启本后端
LIVE_API_BASE=http://127.0.0.1:8088 ./gradlew test --tests com.aijobhunter.controller.JobLiveIT
```

完整策略：`docs/09-TEST-STRATEGY.md`。Sprint6 发布结论：`docs/11-SPRINT6-TEST-REPORT.md`。

## 文档

| 文档 | 内容 |
|------|------|
| `AGENTS.md` + `specs/*` | **活规格（SDD）** |
| `docs/09-TEST-STRATEGY.md` | 测试策略（仍维护） |
| `docs/10-DEPLOYMENT.md` | 部署运维（仍维护） |
| `docs/01`～`08`、`11`、`12` | 归档参考（非 SDD，不为新功能改） |

## 部署

生产 compose 与 Traefik 见 `docker-compose.yml` + `docs/10-DEPLOYMENT.md`。  
CD：`.github/workflows/cd.yml`（服务器 compose / `.env` 由人工维护，CD 不覆盖）。
