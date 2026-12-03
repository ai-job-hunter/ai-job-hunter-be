#!/usr/bin/env bash
# =============================================================================
# 在公用 / 本机 PostgreSQL 上初始化 AI Job Hunter 业务库
# - 建库 job_hunter（已存在则跳过）
# - 建扩展 + schema app
#
# 用法（服务器，经 docker 进公用库容器，推荐）：
#   bash scripts/postgres-init/init-job-hunter.sh
#   DB_CONTAINER=db-postgres bash scripts/postgres-init/init-job-hunter.sh
#
# 用法（本机有 psql，直连）：
#   PGSQL_HOST=127.0.0.1 PGSQL_PORT=5432 PGSQL_USERNAME=postgres \
#   PGSQL_PASSWORD='***' bash scripts/postgres-init/init-job-hunter.sh --host
#
# 安全：密码只从环境变量读，不要写进命令历史以外的文件；勿把密码贴进聊天。
# =============================================================================
set -euo pipefail

ROOT="$(cd "$(dirname "$0")" && pwd)"
DB_CONTAINER="${DB_CONTAINER:-db-postgres}"
PG_USER="${PGSQL_USERNAME:-postgres}"
PG_DB="${PGSQL_DB:-job_hunter}"
PG_HOST="${PGSQL_HOST:-127.0.0.1}"
PG_PORT="${PGSQL_PORT:-5432}"
MODE="docker"

if [[ "${1:-}" == "--host" ]]; then
  MODE="host"
fi

if [[ -z "${PGSQL_PASSWORD:-}" ]]; then
  echo "ERROR: 请先 export PGSQL_PASSWORD=...（或写入当前 shell 环境）" >&2
  exit 1
fi
export PGPASSWORD="${PGSQL_PASSWORD}"

run_psql() {
  local db="$1"
  shift
  if [[ "${MODE}" == "docker" ]]; then
    if ! docker ps --format '{{.Names}}' | grep -qx "${DB_CONTAINER}"; then
      echo "ERROR: 容器 ${DB_CONTAINER} 未运行。可改 DB_CONTAINER=... 或加 --host 直连。" >&2
      exit 1
    fi
    docker exec -e PGPASSWORD -i "${DB_CONTAINER}" \
      psql -v ON_ERROR_STOP=1 -U "${PG_USER}" -d "${db}" "$@"
  else
    psql -v ON_ERROR_STOP=1 -h "${PG_HOST}" -p "${PG_PORT}" -U "${PG_USER}" -d "${db}" "$@"
  fi
}

echo ">>> mode=${MODE}  user=${PG_USER}  db=${PG_DB}  container/host=${DB_CONTAINER}/${PG_HOST}:${PG_PORT}"

echo ">>> 1. 确保数据库 ${PG_DB} 存在"
EXISTS="$(run_psql postgres -Atc "SELECT 1 FROM pg_database WHERE datname = '${PG_DB}'" || true)"
if [[ "${EXISTS}" == "1" ]]; then
  echo "    已存在，跳过 CREATE DATABASE"
else
  run_psql postgres -v ON_ERROR_STOP=1 <<SQL
CREATE DATABASE ${PG_DB}
    WITH OWNER = ${PG_USER}
    ENCODING = 'UTF8'
    LC_COLLATE = 'C'
    LC_CTYPE   = 'C'
    TEMPLATE   = template0;
SQL
  echo "    已创建 ${PG_DB}"
fi

echo ">>> 2. 扩展 + app schema（在 ${PG_DB}）"
if [[ "${MODE}" == "docker" ]]; then
  docker exec -e PGPASSWORD -i "${DB_CONTAINER}" \
    psql -v ON_ERROR_STOP=1 -U "${PG_USER}" -d "${PG_DB}" < "${ROOT}/02-app-schema.sql"
else
  psql -v ON_ERROR_STOP=1 -h "${PG_HOST}" -p "${PG_PORT}" -U "${PG_USER}" -d "${PG_DB}" \
    -f "${ROOT}/02-app-schema.sql"
fi

echo ""
echo "✅ 完成。可重启 BE：docker compose up -d --force-recreate ai-job-hunter-be"
