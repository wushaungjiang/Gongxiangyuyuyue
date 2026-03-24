-- =====================================================
-- 完整诊断和修复脚本
-- 作者：deqi1
-- 日期：2026-03-24
-- 说明：此脚本将诊断并修复所有角色相关问题
-- =====================================================

USE `lab_resource_db`;

-- 1. 查看当前角色表数据
SELECT '=== 当前角色表数据 ===' AS info;
SELECT id, role_name, role_key, status, del_flag FROM t_role ORDER BY id;

-- 2. 查看用户角色关联表
SELECT '=== 用户角色关联表数据 ===' AS info;
SELECT * FROM t_user_role ORDER BY user_id;

-- 3. 查看所有用户及其角色信息
SELECT '=== 所有用户及其角色信息 ===' AS info;
SELECT 
    u.id AS user_id,
    u.user_name AS username,
    u.real_name,
    ur.role_id,
    r.role_name,
    r.role_key
FROM t_user u
LEFT JOIN t_user_role ur ON u.id = ur.user_id
LEFT JOIN t_role r ON ur.role_id = r.id
ORDER BY u.id;

-- 4. 检查是否有角色的 role_name 为空
SELECT '=== role_name 为空的角色 ===' AS info;
SELECT * FROM t_role WHERE role_name IS NULL OR role_name = '';

-- 5. 强制修复所有角色名称
-- 方案1: 根据ID强制更新
UPDATE t_role SET role_name = '超级管理员', role_key = 'super_admin' WHERE id = 1;
UPDATE t_role SET role_name = '系统管理员', role_key = 'admin' WHERE id = 2;
UPDATE t_role SET role_name = '实验室管理员', role_key = 'lab_manager' WHERE id = 3;
UPDATE t_role SET role_name = '教师', role_key = 'teacher' WHERE id = 4;
UPDATE t_role SET role_name = '学生', role_key = 'student' WHERE id = 5;

-- 方案2: 根据role_key更新（如果role_key正确但role_name为空）
UPDATE t_role SET role_name = '超级管理员' WHERE role_key = 'super_admin' AND (role_name IS NULL OR role_name = '');
UPDATE t_role SET role_name = '系统管理员' WHERE role_key = 'admin' AND (role_name IS NULL OR role_name = '');
UPDATE t_role SET role_name = '实验室管理员' WHERE role_key = 'lab_manager' AND (role_name IS NULL OR role_name = '');
UPDATE t_role SET role_name = '教师' WHERE role_key = 'teacher' AND (role_name IS NULL OR role_name = '');
UPDATE t_role SET role_name = '学生' WHERE role_key = 'student' AND (role_name IS NULL OR role_name = '');

-- 6. 查看修复后的角色表数据
SELECT '=== 修复后的角色表数据 ===' AS info;
SELECT id, role_name, role_key, status, del_flag FROM t_role ORDER BY id;

-- 7. 再次检查是否有角色的 role_name 为空
SELECT '=== 修复后 role_name 为空的角色（应该为空） ===' AS info;
SELECT * FROM t_role WHERE role_name IS NULL OR role_name = '';

-- 8. 检查是否有用户的角色ID不在1-5范围内
SELECT '=== 角色ID异常的用户 ===' AS info;
SELECT 
    u.id AS user_id,
    u.user_name AS username,
    u.real_name,
    ur.role_id
FROM t_user u
INNER JOIN t_user_role ur ON u.id = ur.user_id
WHERE ur.role_id NOT IN (1, 2, 3, 4, 5);

-- 9. 如果有角色ID异常的用户，将其角色修正为学生（ID=5）
UPDATE t_user_role 
SET role_id = 5 
WHERE role_id NOT IN (1, 2, 3, 4, 5);

-- 10. 查找张老师用户
SELECT '=== 查找张老师用户 ===' AS info;
SELECT id, user_name, real_name FROM t_user WHERE real_name LIKE '%张%' OR user_name LIKE '%zhang%';

-- 11. 最终验证：所有用户的角色信息
SELECT '=== 最终验证：所有用户的角色信息 ===' AS info;
SELECT 
    u.id,
    u.user_name,
    u.real_name,
    ur.role_id,
    r.role_name,
    r.role_key
FROM t_user u
LEFT JOIN t_user_role ur ON u.id = ur.user_id
LEFT JOIN t_role r ON ur.role_id = r.id
ORDER BY u.id;

-- 12. 检查前端需要的字段是否完整
SELECT '=== 检查前端需要的字段 ===' AS info;
SELECT 
    '前端需要字段: id, username, realName, userNo, roleName, roleKey, roleId' AS fields;

SELECT 
    u.id,
    u.user_name AS username,
    u.real_name,
    u.user_name AS userNo,
    r.role_name,
    r.role_key,
    r.id AS roleId
FROM t_user u
LEFT JOIN t_user_role ur ON u.id = ur.user_id
LEFT JOIN t_role r ON ur.role_id = r.id
ORDER BY u.id
LIMIT 10;
