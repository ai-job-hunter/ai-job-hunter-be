-- =============================================================================
-- 第 1 步：在 postgres 库执行（只建业务库 job_hunter，不建表、不建 schema）
-- 用法：psql -d postgres -f 01-create-database.sql
-- 下一步：必须再对 job_hunter 执行 02-app-schema.sql（创建 schema app）
-- 若库已存在会报 duplicate_database，可忽略后继续跑 02
-- =============================================================================

CREATE DATABASE job_hunter
    WITH OWNER = CURRENT_USER
    ENCODING = 'UTF8'
    LC_COLLATE = 'C'
    LC_CTYPE   = 'C'
    TEMPLATE   = template0;
