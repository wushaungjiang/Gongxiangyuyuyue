-- 检查角色表结构
-- 作者：deqi1
-- 日期：2026-03-24

USE `lab_resource_db`;

-- 1. 查看表结构
DESC t_role;

-- 2. 查看所有数据
SELECT * FROM t_role;

-- 3. 检查 role_name 字段的值
SELECT 
    id,
    role_key,
    role_name,
    LENGTH(role_name) as name_length,
    CHAR_LENGTH(role_name) as name_char_length,
    HEX(role_name) as name_hex
FROM t_role;