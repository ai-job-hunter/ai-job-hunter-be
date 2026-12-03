-- =============================================================================
-- 第 1 步：在 postgres 库执行（只建业务库）
-- 用法：psql -d postgres -f 01-create-database.sql
-- 若库已存在会报 duplicate_database，可忽略后继续跑 02
-- =============================================================================

CREATE DATABASE job_hunter
    WITH OWNER = postgres
    ENCODING = 'UTF8'
    LC_COLLATE = 'C'
    LC_CTYPE   = 'C'
    TEMPLATE   = template0;
