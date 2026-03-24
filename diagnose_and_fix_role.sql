-- 完整诊断和修复脚本
USE `lab_resource_db`;

-- 第一步：诊断 - 查看当前角色数据
SELECT '=== 第一步：当前角色表数据 ===' AS step;
SELECT id, role_name, role_key, status, sort_order FROM t_role ORDER BY id;

-- 第二步：诊断 - 查看用户角色关联
SELECT '=== 第二步：用户角色关联数据 ===' AS step;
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
WHERE u.del_flag = '0'
ORDER BY u.id
LIMIT 20;

-- 第三步：修复 - 强制更新角色名称
SELECT '=== 第三步：开始修复角色名称 ===' AS step;

-- 方法1：按 ID 更新（最可靠）
UPDATE t_role SET role_name = '超级管理员', role_key = 'super_admin' WHERE id = 1;
UPDATE t_role SET role_name = '管理员', role_key = 'admin' WHERE id = 2;
UPDATE t_role SET role_name = '实验室管理员', role_key = 'lab_manager' WHERE id = 3;
UPDATE t_role SET role_name = '教师', role_key = 'teacher' WHERE id = 4;
UPDATE t_role SET role_name = '学生', role_key = 'student' WHERE id = 5;

-- 第四步：验证修复结果
SELECT '=== 第四步：修复后的角色表数据 ===' AS step;
SELECT id, role_name, role_key, status, sort_order FROM t_role ORDER BY id;

-- 第五步：验证用户角色关联
SELECT '=== 第五步：修复后的用户角色关联 ===' AS step;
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
WHERE u.del_flag = '0'
ORDER BY u.id
LIMIT 20;

-- 第六步：检查是否有问题的数据
SELECT '=== 第六步：检查问题数据 ===' AS step;
SELECT '角色名称为空的用户:' AS info;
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
WHERE u.del_flag = '0' AND (r.role_name IS NULL OR r.role_name = '' OR r.role_name = 'null');

SELECT '没有角色的用户:' AS info;
SELECT 
    u.id AS user_id,
    u.user_name AS username,
    u.real_name
FROM t_user u
LEFT JOIN t_user_role ur ON u.id = ur.user_id
WHERE u.del_flag = '0' AND ur.role_id IS NULL;