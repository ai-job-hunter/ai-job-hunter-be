-- =============================================================================
-- 第 2 步：必须在 job_hunter 库执行（扩展 + schema app）
-- 用法：psql -d job_hunter -f 02-app-schema.sql
-- 注意：连错成 postgres 库会把 app 建到错误的库里，后端仍然找不到 app.users
-- =============================================================================

-- 防呆：当前库必须是业务库
DO $$
BEGIN
    IF current_database() IN ('postgres', 'template0', 'template1') THEN
        RAISE EXCEPTION '请先 \\c job_hunter（或 -d job_hunter）再执行本脚本；当前库是 %', current_database();
    END IF;
END
$$;

DO $$
BEGIN
    CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
EXCEPTION WHEN OTHERS THEN
    RAISE NOTICE 'uuid-ossp 扩展创建失败: %', SQLERRM;
END
$$;

DO $$
BEGIN
    CREATE EXTENSION IF NOT EXISTS "vector";
EXCEPTION WHEN feature_not_supported OR undefined_file THEN
    RAISE NOTICE 'vector 扩展不可用（需 pgvector 镜像），跳过';
WHEN OTHERS THEN
    RAISE NOTICE 'vector 扩展创建失败: %', SQLERRM;
END
$$;

DO $$
BEGIN
    CREATE EXTENSION IF NOT EXISTS "pg_trgm";
EXCEPTION WHEN OTHERS THEN
    RAISE NOTICE 'pg_trgm 扩展创建失败: %', SQLERRM;
END
$$;

-- 业务 schema（所有者=当前登录用户；不要写死 AUTHORIZATION postgres，否则非 postgres 账号会失败）
CREATE SCHEMA IF NOT EXISTS app;

-- 确认创建成功（失败则整脚本报错）
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_namespace WHERE nspname = 'app') THEN
        RAISE EXCEPTION 'schema app 创建失败，请检查当前用户是否有 CREATE 权限';
    END IF;
    RAISE NOTICE 'OK: database=% schema=app owner 可用', current_database();
END
$$;

SELECT current_database() AS db,
       current_user      AS usr,
       (SELECT string_agg(extname, ', ' ORDER BY extname)
        FROM pg_extension
        WHERE extname IN ('uuid-ossp','vector','pg_trgm')) AS installed_extensions,
       (SELECT nspname FROM pg_namespace WHERE nspname = 'app') AS app_schema;
