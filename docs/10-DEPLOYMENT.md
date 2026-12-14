# 部署与运维手册

> 本文件说明 AI Job Hunter Backend 的部署流程、回滚机制、通知配置。
> 工作流文件：`.github/workflows/cd.yml`

---

## [变更记录]
| 日期 | 版本 | 变更摘要 | 负责人 |
|---|---|---|---|
| 2026-12-14 | v1.23 | 应用日志：保留 7 天、单文件 50MB、总上限 200MB | orjrs |
| 2026-12-14 | v1.22 | 去掉启动时自动建 schema；只保留 init 脚本手工建 `app` | orjrs |
| 2026-12-14 | v1.21 | init 脚本：去掉 `AUTHORIZATION postgres`；连错库直接报错；结束后校验 `job_hunter.app` | orjrs |
| 2026-12-14 | v1.20 | ~~启动时自动建 schema app~~（v1.22 撤销，改回只靠脚本） | orjrs |
| 2026-12-14 | v1.19 | 应用日志落盘：文件名与 compose 服务名一致；挂载 `APP_LOG_DIR` | orjrs |
| 2026-12-03 | v1.18 | 补 `init-job-hunter.sh` + 拆分 01/02 SQL；00-init 改为用法说明 | orjrs |
| 2026-12-03 | v1.17 | 共用网 proxy/db-net 改回 external+name（对齐服务器）；澄清 CD 仍因缺 job_hunter 库失败 | orjrs |
| 2026-12-02 | v1.16 | FAQ：CD 因 `database "job_hunter" does not exist`；init 幂等；CD 告警自动建 `cd-alert` 标签 | orjrs |
| 2026-12-02 | v1.15 | ~~compose 网络一律不用 external~~（v1.17：共用网仍须 external；自有网才 driver+name） | orjrs |
| 2026-11-27 | v1.14 | CD：SSH 端口先解析再连；timeout 60s；FAQ 补 handshake EOF（非远程脚本） | orjrs |
| 2026-11-23 | v1.13 | prod 弱 JWT 启动失败；Agent 接口须登录（与 compose 无直接关系） | orjrs |
| 2026-11-20 | v1.12 | BE 健康检查改 wget；镜像装 curl 兼容旧 compose；CD 等 3 分钟并打日志 | orjrs |
| 2026-10-14 | v1.11 | 每个 compose 服务补 cpus；同机多项目防 CPU 打满 | orjrs |
| 2026-10-14 | v1.10 | 每个 compose 服务都写 mem_limit（fe/be/agent）；skill 模板同步 | orjrs |
| 2026-10-14 | v1.9 | JVM 参数只留 Dockerfile；compose 仅 mem_limit | orjrs |
| 2026-10-13 | v1.8 | 后端限内存：Dockerfile JAVA_OPTS + compose mem_limit，防小机登录卡死 | orjrs |
| 2026-10-12 | v1.7 | CD 对齐 cogniforge：构建同时推时间戳+latest，服务器始终 pull/up :latest | orjrs |
| 2026-10-12 | v1.6 | ~~自动部署用时间戳 tag~~（v1.7 改为双 tag + 服务器 latest，与 cogniforge 一致） | orjrs |
| 2026-10-12 | v1.5 | 删除后端 CORS（方案 A 同源 + 本地 Nuxt 代理），避免 Origin 白名单 403 | orjrs |
| 2026-10-11 | v1.4 | 放行 `/actuator/health`（修复 BE unhealthy 403）；Dockerfile 健康检查改 127.0.0.1 | orjrs |
| 2026-10-18 | v1.4 | CI smoke 强制 RUN_TESTCONTAINERS + ApiFlowIT；unit 拆 Jwt/JobService | orjrs |
| 2026-10-11 | v1.3 | 方案 A：前端 Traefik 端口 80 + Host(DOMAIN)；FAQ 补 502 | orjrs |

## [变更] 应用日志保留 7 天并限大小（2026-12-14）

- **变更原因**：磁盘有限，需明确轮转策略。
- **变更后**：Logback `max-history=7`、`max-file-size=50MB`、`total-size-cap=200MB`、启动时清理超限归档。
- **包含代码**：`application.yml`；`specs/tech-stack.md`。

## [变更] 去掉启动自动建 schema，只靠 init 脚本（2026-12-14）

- **变更原因**：schema 只需手工建一次；启动时再跑 `CREATE SCHEMA` 多余。
- **变更后**：删除 `AppSchemaConfig` 与 `hbm2ddl.create_namespaces`；首次部署仍用 `init-job-hunter.sh`（或 `02-app-schema.sql`）在 `job_hunter` 建 `app`。
- **包含代码**：删除 `common/config/AppSchemaConfig.java`；`application.yml`；`specs/tech-stack.md`。

## [变更] init 脚本确保创建 schema app（2026-12-14）

- **变更原因**：`02-app-schema.sql` 写死 `AUTHORIZATION postgres`，非 postgres 账号执行会失败；连到 `postgres` 库执行会把 `app` 建错库。
- **变更后**：`CREATE SCHEMA IF NOT EXISTS app`（所有者=当前用户）；连系统库直接 `RAISE EXCEPTION`；`init-job-hunter.sh` 结束后校验 `job_hunter.app`。
- **包含代码**：`scripts/postgres-init/02-app-schema.sql`、`init-job-hunter.sh`、`01-create-database.sql`、`dev-reset-db.sh`。

## [变更] 应用日志落盘（2026-12-14）

- **变更原因**：原先只打控制台 / `docker logs`，不便按服务名查文件。
- **约定**：
  - 后端文件：`ai-job-hunter-be.log`（与 compose 服务名一致）
  - 容器内路径：`/var/log/ai-job-hunter/ai-job-hunter-be.log`
  - 宿主机默认：`/opt/project/ai-job-hunter/logs/`（可用 `.env` 的 `APP_LOG_DIR` 改）
  - 本地 IDEA：`./logs/ai-job-hunter-be.log`（相对运行工作目录）
  - 仍同时打控制台；Docker 引擎 json 日志轮转仍走整机 `daemon.json`，不在本 compose 抄 `logging:`
  - 应用文件日志轮转：单文件 ≤50MB、保留 7 天、总上限 200MB（见 `application.yml`）
- **包含**：`application.yml` `logging.file.name` + rollingpolicy；`docker-compose.yml` volume + `LOGGING_FILE_NAME`
- **服务器首次**：

```bash
sudo mkdir -p /opt/project/ai-job-hunter/logs
sudo chown -R root:root /opt/project/ai-job-hunter/logs   # 或按容器用户调整
cd /opt/project/ai-job-hunter
# 把仓库里更新后的 docker-compose.yml 同步到部署目录后：
sudo docker compose up -d --force-recreate ai-job-hunter-be
ls -la /opt/project/ai-job-hunter/logs/
```

## [变更] 共用网恢复 external（2026-12-03）

- **变更原因**：CD 日志警告 `a network with name db-net exists but was not created for project "ai-job-hunter". Set external: true`；服务器已改为 `proxy`/`db-net` 用 `external: true`。
- **约定**：
  - `proxy`、`db-net`（他栈创建）→ `external: true` + `name:`
  - `internal` 等本项目网 → `driver: bridge` + `name:`（不要 external）
- **仍须人工**：缺库 `job_hunter` 时 BE 起不来（见 FAQ Q1）；建库后再 redeploy。

## [变更] CD 缺库 job_hunter + 告警标签（2026-12-02）

- **变更原因**：重建公用 PG 后未建业务库，BE 起不来；日志 `FATAL: database "job_hunter" does not exist`，健康检查 Connection refused。告警步骤又因仓库无 `cd-alert` 标签二次报错。
- **包含代码**：`scripts/postgres-init/init-job-hunter.sh`（推荐）+ `01-create-database.sql` / `02-app-schema.sql`；`.github/workflows/cd.yml` 告警标签；本节 FAQ。
- **服务器须人工**（AI/CD 不代建库、不改远程 `.env`）：

```bash
cd /path/to/ai-job-hunter-be
export PGSQL_PASSWORD='...'    # 勿贴进聊天
bash scripts/postgres-init/init-job-hunter.sh
# DB_CONTAINER=db-postgres bash scripts/postgres-init/init-job-hunter.sh

cd /opt/project/ai-job-hunter
sudo docker compose up -d --force-recreate ai-job-hunter-be
sudo docker logs --tail 50 ai-job-hunter-be
```

## [变更] 网络强制同名 + Redis ACL 运维约定（2026-12-02）

- **变更原因**：Compose V2 用 `driver` + `name` 可让多份 compose 共用真实网名，避免 `external: true` 缺网即挂；公用 Redis 用 conf + aclfile。
- **包含代码**：仓库 `docker-compose.yml`（be/fe）`networks.proxy` / `db-net`；权威模板见 `~/.cursor/skills/deploy/references/`。
- **服务器须人工**（CD 不覆盖 compose；远程若已改好可只核对）：

```bash
# 业务编排：networks 应为（与服务器一致）
#   proxy:  { external: true, name: proxy }     # Traefik 已建
#   db-net: { external: true, name: db-net }     # /opt/databases 已建
#   internal（若有）: { driver: bridge, name: internal }  # 本项目自有

# 公用 Redis（/opt/databases）首次 / 重建 ACL 目录时：
cd /opt/databases
mkdir -p ./redis/config ./redis/data/acl
touch ./redis/data/acl/users.acl
sudo chown -R 999:999 ./redis/data
# redis 服务挂载 conf + command --aclfile /data/acl/users.acl（见 deploy skill 模板）
```

## [变更] CD SSH 端口解析与握手超时（2026-11-27）

- **变更原因**：CD 报 `ssh: handshake failed: EOF`；远程 `script` 在握手成功前不会执行，排除「部署脚本写坏」作为本次根因。
- **包含代码**：`.github/workflows/cd.yml`（`Resolve SSH port` 步骤；`timeout: 60s`）。
- **影响范围**：仅 Actions 连接参数；服务器上的 compose / `.env` 不变。
- **变更前**：`port: ${{ secrets.DEPLOY_SSH_PORT || 22 }}`，空 Secret 偶发仍传空串；无显式握手超时。
- **变更后**：先把端口解析成数字（非法/空 → 22）再交给 appleboy；握手超时 60s。
- **运维自查**：本机 `ssh -v -p <端口> <用户>@<主机>`；核对 Secrets 的 `DEPLOY_HOST` / `DEPLOY_USER` / `DEPLOY_SSH_PORT`；服务器侧看 sshd 监听、防火墙、安全组。

## [变更] 生产 JWT 与 Agent 鉴权（2026-11-23）

- **变更原因**：误用默认 JWT / 匿名调 Agent 有风险。
- **包含代码**：`ProdSecretValidator`；`SecurityConfig`。
- **运维注意**：compose 已设 `SPRING_PROFILES_ACTIVE=prod` 时，服务器 `.env` 的 `JWT_SECRET` 必须是 ≥32 字符随机串，否则容器起不来（健康检查失败）。

## [变更] BE 健康检查 curl→wget（2026-11-20）

- **变更原因**：`eclipse-temurin:21-jre-alpine` 无 curl；compose 用 `curl -f` → Docker 状态一直 `starting`，CD 90 秒超时失败并回滚。
- **包含代码**：`docker-compose.yml`（be/fe）healthcheck 改 `wget`；`Dockerfile` 额外 `apk add curl` 兼容旧服务器 compose；`cd.yml` 等待约 3 分钟，失败输出 `docker logs` + Health inspect。
- **服务器须人工**（CD 不覆盖 compose）：

```bash
cd /opt/project/ai-job-hunter
# 把 ai-job-hunter-be.healthcheck.test 从 curl 改成：
# ["CMD", "wget", "-qO-", "http://127.0.0.1:8080/actuator/health"]
# start_period 建议 90s；interval 建议 15s
sudo docker compose up -d --force-recreate ai-job-hunter-be
```

> 新镜像已内置 curl，即使暂时不改服务器 compose，健康检查也应能通过；仍建议改成 wget 与仓库一致。

## [变更] CI 测试真执行（2026-10-18）

- **变更原因**：smoke 未设 `RUN_TESTCONTAINERS` 导致上下文测试被跳过仍绿灯。
- **包含代码**：`.github/workflows/ci.yml`；新增 `ApiFlowIT` / 单元测试。
- **约定**：unit job 只跑 Jwt/JobService；smoke 必须带 `RUN_TESTCONTAINERS=true` 跑 ContextLoads + ApiFlowIT。
| 2026-09-28 | v1.2 | fix：三处 `sed -i` 改 `tee` 原子写入；加 §0 边界声明；详见 §5「工作流踩坑」 | orjrs |
| 2026-09-24 | v1.1 | 通知改用 GitHub Issue（去 SMTP 配置），自动去重告警 | orjrs |
| 2026-09-24 | v1.0 | 初始版本（自动回滚 + 邮件通知 + 手动触发） | orjrs |

---

## [变更] 后端内存 / CPU 上限（2026-10-13 / v1.11）

**变更原因**：远端小机登录卡死；JVM 与 compose 重复配置易混淆；同机 agent-insight 曾打满 CPU。

**约定（v1.11）**：

| 项 | 放哪里 |
|---|---|
| JVM 堆 / GC（`JAVA_OPTS`） | **只在 Dockerfile** |
| 容器硬顶（`mem_limit` + `cpus`） | **compose 每个服务都要写**（fe/be/agent；镜像做不了） |

默认：fe `128m`/`0.25`、be `768m`/`1.0`、agent `1g`/`1.0`（见 `.env.example`）。deploy skill §七·六 与模板已同步。

**服务器须人工**（CD 不覆盖 compose）：

```bash
free -h && sudo docker stats --no-stream
cd /opt/project/ai-job-hunter
# 对齐仓库：fe/be（及 agent）都加 mem_limit + cpus 后
sudo docker compose up -d --force-recreate
# 期望 stats 的 LIMIT 列是 128MiB / 768MiB，而不是整机 3.8GiB
```

勿开 `profiles: [agent]`（Playwright 更吃内存），除非机器够大。

---

## [变更] CD 双 tag + 服务器始终 latest（2026-10-12）

**变更原因**：与 cogniforge 对齐；避免「只推时间戳、部署却拉旧 latest」或「只部署时间戳、latest 滞后」的鸡生蛋问题。

**包含代码**：`.github/workflows/cd.yml`

**变更前 → 变更后**：

| 项 | 变更前 | 变更后 |
|---|---|---|
| 构建推送 | 仅时间戳（或事后再打 latest） | **同时**推 `yyyyMMddHHmmss` + `latest` |
| 自动部署 | 部署新建时间戳 tag | **始终** `pull/up :latest` |
| 失败回滚 | 用旧 tag 名 | 用部署前本地镜像 ID → `rollback-local` |

**影响范围**：CD 自动/手动部署；服务器 compose 默认 `${IMAGE_TAG:-latest}` 即可。

---

## [变更] 方案 A 前端端口与 Host 路由（2026-10-11）

**变更原因**：FE 镜像已改为 Nginx:80，服务器旧 compose 仍把 Traefik 指到 **3000** → 公网 **502 Bad Gateway**。

**包含代码**：`docker-compose.yml`（be/fe 对齐）、`ai-job-hunter-fe/nginx.conf`

**变更前 → 变更后**：

| 项 | 变更前 | 变更后 |
|---|---|---|
| Traefik upstream 端口 | 3000 | **80** |
| 路由规则 | `PathPrefix(\`/\`)` | `Host(\`${DOMAIN}\`)` |
| FE 健康检查 | 无 / 错端口 | `wget ...:80/health` |

**服务器必须人工改** `/opt/project/ai-job-hunter/docker-compose.yml`（CD 不覆盖），改完后：

```bash
cd /opt/project/ai-job-hunter
docker compose up -d --force-recreate ai-job-hunter-fe
docker compose ps
docker logs ai-job-hunter-fe --tail 50
```

---

## [边界声明] AI 与远程 .env 的权限分离

**硬规则（强制）**：

> **AI 助手（含 Cursor / Codex / Agent 自动化）不允许直接读写远程服务器上的 `.env` 文件。**

任何对**远程** `/opt/project/ai-job-hunter/.env` 的改动，**只能**通过下面两个合法路径之一：

1. **CI 自动化**（由本仓库的 `cd.yml` 触发）：仅允许改 `IMAGE_TAG` 一项；其它行不触碰。
2. **运维手工**（人工 `ssh deploy@...`，`vim` 或 `vi` 编辑）：用于首装、改密钥、改数据库连接等任何其它字段。

**禁止路径**：
- ❌ AI 直连 SSH 写 `.env`（即使是 `tee` 也不行）
- ❌ AI 读 `.env` 后回显到 chat（包含密钥、API Key、JWT Secret）
- ❌ AI 推断 `IMAGE_TAG` 的「当前值」并据此重写历史回滚逻辑

**理由**：
- `.env` 含真实密钥（参考 `.env.example` 的数据库密码 / JWT / 加密密钥 / DeepSeek API Key 共 5+ 项）
- 部署目录 `/opt/project/ai-job-hunter/` 由 root 拥有，SSH 用户无写权限是有意为之
- cd.yml 用 `tee` 原子覆写是「CI 安全写法」，与「AI 直连」是不同的事，不能混用

**自动化层面的边界**：

| 改的内容 | 谁改 | 路径 |
|---|---|---|
| git tracked 代码 / 文档 | AI / 开发者 | 本地改 → push → CI |
| `.env.example` 占位符 | AI / 开发者 | git 提交，不含真实值 |
| 服务器 `.env` 的 IMAGE_TAG | **CI 自动化** | `cd.yml` 的 `tee .env` 步骤 |
| 服务器 `.env` 的其它密钥 | **人工** | ssh + vim |
| 服务器 `docker-compose.yml` | **人工** | ssh + vim；CD 不覆盖 |

**对应工作流注释**：`.github/workflows/cd.yml` 顶部 `## 边界声明` 已固化本约定，避免后续人维护 workflow 时遗漏。

---

## [变更] sed -i 改 tee 原子写入（2026-09-28）

**原因**：`cd.yml` 旧版本用 `sed -i "s|^IMAGE_TAG=.*|..." .env` 原地改 `.env`，以及 `sed -i` 改 `UPGRADE_LOG.md`。

**症状**：CD 跑到 "Update .env" 步骤时失败，整 job exit 4：

```
sed: couldn't open temporary file ./seda96rCm: Permission denied
2026/09/26 08:19:37 Process exited with status 4
Error: Process completed with exit code 1.
```

**根因**：`sed -i` 在**当前工作目录**（即 `$DEPLOY_PATH`）建临时文件再 `rename`。CD 通过 SSH 以 `deploy` 用户登录，`/opt/project/ai-job-hunter/` 由 root 拥有时 `deploy` 无 `.` 写权限，临时文件建不起来。

**影响范围**：`.github/workflows/cd.yml` 三处 `sed -i`（L210 / L221 / L262），覆盖以下场景：

1. 把当前（即将被替换的）旧 tag 在 `UPGRADE_LOG.md` 中标为「历史」—— 这是日志，原本看 `|| true` 兜住，但语义错误，且对 Owner 严格的目录仍可能炸。
2. 部署新 tag 时把 `.env` 的 `IMAGE_TAG` 改成新值 —— **这处没 `|| true`，脚本 `set -e` 直接非 0**，整个 deploy job 失败，GHCR 镜像已 push 但没进健康检查。
3. 失败回滚时把 `.env` 改回旧 tag —— 回滚路径同样问题。

**变更前 → 变更后**：

```diff
- # ── 1. .env 更新 IMAGE_TAG（旧写法，set -e 直接 exit）──
- if grep -qE '^IMAGE_TAG=' .env 2>/dev/null; then
-   sed -i "s|^IMAGE_TAG=.*|IMAGE_TAG=$DEPLOY_TAG|" .env
- else
-   echo "IMAGE_TAG=$DEPLOY_TAG" >> .env
- fi
+ # ── 1. .env 更新 IMAGE_TAG（tee 原子写入）──
+ {
+   echo "IMAGE_TAG=$DEPLOY_TAG"
+   grep -v '^IMAGE_TAG=' .env 2>/dev/null || true
+ } | tee .env > /dev/null
```

**关键差异**：

| 维度 | sed -i（旧） | tee（新） |
|---|---|---|
| 临时文件 | 在当前目录（`./sedaXXXXX`） | 无 |
| 是否创建新文件 | 是（mv 替换） | 否（流式覆写） |
| 对 `.` 写权限的依赖 | 强依赖 | 不依赖 |
| 跨用户 mv 报错 | 偶尔发生（root tmp → 用户 mv） | 不存在 |
| 兼容性 | BSD / GNU / BusyBox 差异 | POSIX 标准用法 |

`UPGRADE_LOG.md` 的「历史标记」改法改用 `awk` + `tee`，无需临时文件即可完成字段替换。

**为什么不直接 `chmod` 整个目录**：

- `/opt/project/ai-job-hunter/` 是 root 拥有是有意为之（防运维误改）
- 让 SSH 用户拿到大目录写权会扩大攻击面
- `tee` 流式写入只触碰被改的两个文件，不动目录的 owner/mode

---

## 1. 部署流程

```
git push → CI 通过 → CD 自动构建镜像 → 推送 GHCR → SSH 到服务器 → pull & up → 健康检查
```

触发条件：
- **自动部署**：push 到 `main` 且 CI 通过
- **手动部署**：GitHub → Actions → CD → Run workflow（可选填入 `image_tag` 回滚到任意版本）

---

## 2. 自动回滚机制

| 步骤 | 说明 |
|---|---|
| 读取当前 tag | 从服务器的 `UPGRADE_LOG.md` 第一条 `| latest |` 行提取镜像 tag（**不读 .env**，废弃 IMAGE_TAG 约定） |
| 部署新 tag | `docker compose pull + up -d` |
| 健康检查 | 最多 90 秒（18 × 5s），用 Docker 原生 `HEALTHCHECK` 状态 |
| 失败回滚 | 健康检查不通过 → 用部署前本地镜像 ID（`rollback-local`）重启 → 升级日志记录 |
| 失败告警 | 自动创建 `cd-alert` Issue（含回滚信息），已存在则追加评论 |

**回滚触发条件**：
1. 新容器 90 秒内未进入 `healthy` 状态
2. 容器在等待过程中停止运行

---

## 3. GitHub Secrets 配置清单

### 必需（部署相关）
| Secret | 说明 |
|---|---|
| `DEPLOY_SSH_KEY` | SSH 私钥（推荐 ed25519） |
| `DEPLOY_HOST` | 服务器地址（如 `cogniforge.example.com`） |
| `DEPLOY_USER` | SSH 用户名（如 `deploy`） |
| `DEPLOY_SSH_PORT` | SSH 端口（可选；空/非法时 workflow 强制用 22） |
| `DEPLOY_PATH` | 服务器部署目录（如 `/opt/project/ai-job-hunter`） |

### 通知机制（无需配置）

CD 失败时 GitHub Actions 会自动在仓库创建告警 Issue（标签 `cd-alert`），通过 GitHub 自身的通知体系送达（站内 + 邮件订阅，无需任何 SMTP 配置）。

如需订阅通知：`https://github.com/<owner>/ai-job-hunter-be/issues` → Watch → Custom → Issues

---

## 4. 手动回滚（运维手动操作）

### 方式 A：GitHub 网页（推荐）
1. 打开 `https://github.com/<owner>/ai-job-hunter-be/actions/workflows/cd.yml`
2. 点 `Run workflow`
3. `image_tag` 填写要回滚到的 tag（**纯时间戳格式**，如 `20260924153000`），留空则部署 **`:latest`**
4. `reason` 填写回滚原因

### 方式 B：SSH 到服务器手动操作
```bash
ssh deploy@cogniforge.example.com
cd /opt/project/ai-job-hunter
# 查看历史 tag（升级日志里）
cat UPGRADE_LOG.md
# 手动 pull + up 指定旧 tag（不依赖 .env IMAGE_TAG）
docker pull ghcr.io/liujun/ai-job-hunter-be:<旧tag>
IMAGE_TAG=<旧tag> docker compose up -d ai-job-hunter-be
# 升级日志里把旧 tag 标为 latest（手工编辑 UPGRADE_LOG.md）
```

---

## 6. 镜像 tag 命名规范（对齐 cogniforge）

| 项 | 值 |
|---|---|
| 仓库 | `ghcr.io/<owner>/ai-job-hunter-be` |
| 每次构建推送 | **两个 tag**：`yyyyMMddHHmmss`（历史）+ `latest`（当前） |
| 服务器 | compose 始终 `IMAGE_TAG=latest`（或默认 latest） |
| 手动回滚 | CD `workflow_dispatch` 填历史时间戳，或 SSH `IMAGE_TAG=<时间戳> compose up` |

历史 tag 通过 GHCR + `UPGRADE_LOG.md` 追溯。

---

## 5. 常见问题

### Q0b：注册/登录 Nginx 日志 403（方案 A 同源仍 403）

**架构**：浏览器 → 同域 Nginx → 内网后端，**同源，不需要 CORS**。

**旧因**：后端挂了过严的 `CorsConfigurationSource`（只允许 localhost），Spring 校验 `Origin` 头直接 403。

**修复（v1.5）**：后端 **去掉 CORS**（`.cors(disable)`）；本地用 Nuxt `vite.server.proxy` 把 `/api` 转到 `8080`，与生产 Nginx 同思路。部署新 be（+ 如需则 fe）镜像后生效。

### Q0：域名打开是 502 Bad Gateway

**最常见根因**：Traefik 仍转发到容器 **3000**，但新前端镜像 Nginx 只听 **80**。

```bash
# 看 Traefik 实际连的端口（应看到 80）
docker inspect ai-job-hunter-fe --format '{{json .Config.Labels}}' | tr ',' '\n' | grep loadbalancer

# 容器内自检
docker exec ai-job-hunter-fe wget -qO- http://127.0.0.1:80/health

# 后端是否在同一 Docker 网、能否被 Nginx 反代
docker exec ai-job-hunter-fe wget -qO- http://ai-job-hunter-be:8080/actuator/health || true
docker ps --format 'table {{.Names}}\t{{.Status}}\t{{.Ports}}' | grep ai-job-hunter
```

修复：把 compose 里 `loadbalancer.server.port` 改成 **80**，`expose` 改成 **80**，路由改成 `Host(\`${DOMAIN}\`)`，然后 `docker compose up -d --force-recreate ai-job-hunter-fe`。

若首页已通、只有 `/api` 502：查后端是否 healthy、是否与前端同在 `proxy` 网。

### Q0：CD 报 `ssh: handshake failed: EOF`（连接阶段就挂）

**症状**：

```
Run appleboy/ssh-action@…
  err: ssh: handshake failed: EOF
```

且同一次 run 里 **Validate SSH key** 已成功（私钥格式没问题）。

**结论**：不是远程部署脚本写坏。appleboy 必须先完成 TCP + SSH 握手，才会把 `script:` 发到服务器；握手 EOF 时远程 shell / `docker compose` / `UPGRADE_LOG` **一行都没跑**。

**常见原因**（按优先级自查）：

1. `DEPLOY_HOST` / `DEPLOY_SSH_PORT` 填错，或端口 Secret 为空导致连错端口（v1.14 起 workflow 会把空/非法端口收成 22）
2. 云安全组 / 本机防火墙未放行 Actions 出口 IP 到该 SSH 端口
3. 服务器 `sshd` 未监听、挂了，或只绑了内网地址
4. 中间设备掐断 TLS/SSH 握手（少见）

**自查**（在能上公网的机器上，用与 Secrets 相同的主机/端口/用户）：

```bash
ssh -v -p <DEPLOY_SSH_PORT> <DEPLOY_USER>@<DEPLOY_HOST>
```

连不上就先修服务器/网络；连得上再重跑 CD。私钥本身已在 Actions 里 `ssh-keygen -l` 校验过，一般不是「密钥文件坏了」。

### Q1：部署卡在「Health check」/ 后端起不来

- 查看 GHCR 是否有新镜像：`docker images | grep ai-job-hunter-be`
- SSH 进去看日志：`docker logs ai-job-hunter-be --tail 100`
- 看健康详情：`docker inspect ai-job-hunter-be --format '{{json .State.Health}}'`

**若 Log 含 `FATAL: database "job_hunter" does not exist`**（重建 `/opt/databases` 后常见）：业务库尚未创建。在服务器执行：

```bash
export PGSQL_PASSWORD='...'   # 勿贴进聊天
bash scripts/postgres-init/init-job-hunter.sh
# 或：DB_CONTAINER=db-postgres bash scripts/postgres-init/init-job-hunter.sh
```

（CD **不会**自动建库。）核对 `.env` 的 `PGSQL_DB=job_hunter` 后 `docker compose up -d --force-recreate ai-job-hunter-be`。

**若 Health Log 含 `curl: not found` / exit 127**：服务器 compose 仍用 curl，而旧镜像无 curl。处理：① 拉含 curl 的新镜像；或 ② 把 healthcheck 改成 `wget -qO-`（见上文 v1.12）。

**若 Log 里是 `HTTP/1.1 403`**：旧镜像未放行 `/actuator/health`（v1.4 已修）。v1.7 起构建即推 `:latest`，服务器拉 latest 即可吃到修复。

**临时止血**：
```bash
cd /opt/project/ai-job-hunter
# 自动：拉最新 latest
docker compose pull ai-job-hunter-be && docker compose up -d --force-recreate ai-job-hunter-be
# 或指定历史时间戳回滚
IMAGE_TAG=20261012140810 docker compose pull ai-job-hunter-be
IMAGE_TAG=20261012140810 docker compose up -d --force-recreate ai-job-hunter-be
docker exec ai-job-hunter-be wget -qO- http://127.0.0.1:8080/actuator/health
```

### Q2：部署失败告警
- 失败时 GitHub 会自动创建 `cd-alert` 标签的 Issue
- 如果已有同名 Issue 没关闭，会自动追加评论（去重）
- 在 `https://github.com/<owner>/ai-job-hunter-be/issues` 可查看
- 修复后请手动关闭 Issue

### Q3：回滚失败
- 如果当前没有可回滚的 tag（首次部署失败），不会触发自动回滚
- 手动 SSH 上去处理即可

### Q4：CD 失败，SSH 步骤报错 `sed: couldn't open temporary file ./sedaXXXXX: Permission denied`

**症状**：

```
=== Login to GHCR ===
  Login Succeeded
  Deploying tag: 20260926081732 (mode: auto)
  sed: couldn't open temporary file ./seda96rCm: Permission denied
  Process exited with status 4
  Error: Process completed with exit code 1.
```

**根因**：旧版 cd.yml（< v1.2）用 `sed -i` 改 `.env` 文件，`sed -i` 在当前目录（`$DEPLOY_PATH`）建临时文件，SSH 用户无写权限时失败。

**修复**：v1.2（2026-09-28）已彻底废弃 `.env` 的 `IMAGE_TAG` 约定，改为**只通过 `UPGRADE_LOG.md` 记录镜像 tag 历史**。CD workflow 不会再触碰 `.env`。当前版本已自带修复；合并 PR 后 pull 最新即可。

**临时绕过（v1.2 之前止血）**：

```bash
ssh deploy@cogniforge.example.com
# 编辑 UPGRADE_LOG.md，手动把当前失败的 tag 改回上一行
# 不需要动 .env
```

⚠️ 不推荐长期 `chown` 部署目录，会让 SSH 用户能改 compose / `.env`，扩大运维事故面；正确做法是合并 PR 升级 workflow。
