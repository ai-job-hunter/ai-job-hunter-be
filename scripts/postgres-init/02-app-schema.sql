-- =============================================================================
-- 第 2 步：在 job_hunter 库执行（扩展 + app schema）
-- 用法：psql -d job_hunter -f 02-app-schema.sql
-- =============================================================================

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
    RAISE NOTICE 'vector 扩展不可用（需 pgvector/pgvector 镜像），跳过';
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

CREATE SCHEMA IF NOT EXISTS app AUTHORIZATION postgres;

SELECT current_database() AS db,
       current_user      AS usr,
       (SELECT string_agg(extname, ', ' ORDER BY extname)
        FROM pg_extension
        WHERE extname IN ('uuid-ossp','vector','pg_trgm')) AS installed_extensions,
       (SELECT nspname FROM pg_namespace WHERE nspname = 'app') AS app_schema;
