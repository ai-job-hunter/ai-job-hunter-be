# Validation — site-home-auth

## FE E2E

- [ ] 未登录 `/` 可见产品名与登录图标，不跳 `/login`（代码已对齐；需本机 FE 跑过）
- [ ] 注册/登录后停在 `/`，可见退出图标
- [ ] `/dashboard` 可见「仪表盘」

```bash
PLAYWRIGHT_BASE_URL=http://127.0.0.1:3010 npm run test:e2e -- e2e/auth.spec.ts e2e/stats.spec.ts
```

## 手工

1. 隐身窗口打开 `/` → 官网 + 登录图标  
2. 登录 → 仍在首页 + 退出图标 →「进入工作台」  
3. 退出 → 回首页 + 登录图标  
