-- 检查并修复学生角色显示问题
-- 作者：deqi1
-- 日期：2026-03-24

USE `lab_resource_db`;

-- 1. 检查角色表中的所有数据
SELECT '=== 角色表数据 ===' AS info;
SELECT id, role_name, role_key, status FROM t_role ORDER BY id;

-- 2. 检查是否有 role_key 为空或 NULL 的角色
SELECT '=== role_key 为空的角色 ===' AS info;
SELECT id, role_name, role_key FROM t_role WHERE role_key IS NULL OR role_key = '' OR TRIM(role_key) = '';

-- 3. 检查是否有 role_name 为空或 NULL 的角色
SELECT '=== role_name 为空的角色 ===' AS info;
SELECT id, role_name, role_key FROM t_role WHERE role_name IS NULL OR role_name = '' OR TRIM(role_name) = '';

-- 4. 检查学生角色的数据
SELECT '=== 学生角色数据 ===' AS info;
SELECT id, role_name, role_key, status FROM t_role WHERE id = 5 OR role_key = 'student' OR role_name LIKE '%学生%';

-- 5. 检查学生用户及其角色信息
SELECT '=== 学生用户及其角色信息 ===' AS info;
SELECT 
    u.id AS user_id,
    u.user_name,
    u.real_name,
    ur.role_id,
    r.role_name,
    r.role_key
FROM t_user u
LEFT JOIN t_user_role ur ON u.id = ur.user_id
LEFT JOIN t_role r ON ur.role_id = r.id
WHERE r.role_key = 'student' OR r.role_name LIKE '%学生%' OR r.id = 5
LIMIT 10;

-- 6. 如果学生角色的 role_key 或 role_name 为空，进行修复
-- 确保 ID=5 的角色是学生角色，并且 role_key 和 role_name 正确
UPDATE t_role 
SET role_key = 'student', 
    role_name = '学生'
WHERE id = 5;

-- 7. 如果没有 ID=5 的角色，插入学生角色
INSERT INTO t_role (id, role_name, role_key, sort_order, status, create_time, update_time, remark)
SELECT 5, '学生', 'student', 5, 1, NOW(), NOW(), '学生用户'
WHERE NOT EXISTS (SELECT 1 FROM t_role WHERE id = 5);

-- 8. 查看修复后的角色数据
SELECT '=== 修复后的角色数据 ===' AS info;
SELECT id, role_name, role_key, status FROM t_role ORDER BY id;

-- 9. 验证学生用户的角色信息
SELECT '=== 验证学生用户角色信息 ===' AS info;
SELECT 
    u.id AS user_id,
    u.user_name,
    u.real_name,
    ur.role_id,
    r.role_name,
    r.role_key
FROM t_user u
LEFT JOIN t_user_role ur ON u.id = ur.user_id
LEFT JOIN t_role r ON ur.role_id = r.id
WHERE ur.role_id = 5 OR r.role_key = 'student'
LIMIT 10;
