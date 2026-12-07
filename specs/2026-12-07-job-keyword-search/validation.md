# Validation — job-keyword-search

## 单元测试（已过）

- [x] `JobServiceTest`：keyword 过滤 + searchSuggestions 聚合

```bash
./gradlew test --tests com.aijobhunter.service.JobServiceTest
```

## BE LiveIT（IDEA 启本 BE，端口勿占 8080 时用 8088）

- [ ] `keyword=Java` 命中已建岗位；无匹配词 → items 空或更少
- [ ] `/search-suggestions` 200；有资料/岗位关键词时 items 含真实值

```bash
LIVE_API_BASE=http://127.0.0.1:8088 ./gradlew test --tests com.aijobhunter.controller.JobLiveIT
```

## FE E2E

- [ ] `/jobs` 保存岗位后输入关键词可过滤；点建议 chip 可搜

```bash
PLAYWRIGHT_BASE_URL=http://127.0.0.1:3010 npm run test:e2e -- e2e/jobs.spec.ts
```

## 手工

1. 资料填「Java, 后端」与城市 → 岗位页建议出现  
2. 搜「不存在的词」→ 列表空  
3. 清空搜索 → 恢复全量  
