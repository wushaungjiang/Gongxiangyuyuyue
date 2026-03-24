-- =====================================================
-- 完整修复角色名称和用户角色关联脚本
-- 作者：deqi1
-- 日期：2026-03-24
-- 说明：此脚本将修复所有角色名称问题，并确保用户角色关联正确
-- =====================================================

USE `lab_resource_db`;

-- 1. 查看当前角色表数据
SELECT '=== 当前角色表数据 ===' AS info;
SELECT * FROM t_role ORDER BY id;

-- 2. 强制修复所有角色名称和role_key
-- 先删除可能存在的重复数据（保留ID最小的）
DELETE r1 FROM t_role r1
INNER JOIN t_role r2 
WHERE r1.id > r2.id AND r1.role_key = r2.role_key;

-- 强制更新所有角色的role_name和role_key
UPDATE t_role SET role_name = '超级管理员', role_key = 'super_admin' WHERE id = 1;
UPDATE t_role SET role_name = '系统管理员', role_key = 'admin' WHERE id = 2;
UPDATE t_role SET role_name = '实验室管理员', role_key = 'lab_manager' WHERE id = 3;
UPDATE t_role SET role_name = '教师', role_key = 'teacher' WHERE id = 4;
UPDATE t_role SET role_name = '学生', role_key = 'student' WHERE id = 5;

-- 如果ID不存在，则插入
INSERT IGNORE INTO t_role (id, role_name, role_key, sort_order, status, create_time, update_time, del_flag)
VALUES 
(1, '超级管理员', 'super_admin', 1, '0', NOW(), NOW(), '0'),
(2, '系统管理员', 'admin', 2, '0', NOW(), NOW(), '0'),
(3, '实验室管理员', 'lab_manager', 3, '0', NOW(), NOW(), '0'),
(4, '教师', 'teacher', 4, '0', NOW(), NOW(), '0'),
(5, '学生', 'student', 5, '0', NOW(), NOW(), '0');

-- 3. 查看修复后的角色表数据
SELECT '=== 修复后的角色表数据 ===' AS info;
SELECT * FROM t_role ORDER BY id;

-- 4. 查看用户角色关联表
SELECT '=== 用户角色关联表数据 ===' AS info;
SELECT * FROM t_user_role ORDER BY user_id;

-- 5. 查看所有用户及其角色信息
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

-- 6. 检查是否有用户的角色ID不在1-5范围内
SELECT '=== 角色ID异常的用户 ===' AS info;
SELECT 
    u.id AS user_id,
    u.user_name AS username,
    u.real_name,
    ur.role_id
FROM t_user u
INNER JOIN t_user_role ur ON u.id = ur.user_id
WHERE ur.role_id NOT IN (1, 2, 3, 4, 5);

-- 7. 如果有角色ID异常的用户，将其角色修正为学生（ID=5）
UPDATE t_user_role 
SET role_id = 5 
WHERE role_id NOT IN (1, 2, 3, 4, 5);

-- 8. 如果张老师（或其他教师）的角色不正确，可以手动修复
-- 先查看是否有名为"张老师"的用户
SELECT '=== 查找张老师 ===' AS info;
SELECT id, user_name, real_name FROM t_user WHERE real_name LIKE '%张%' OR user_name LIKE '%zhang%';

-- 如果需要手动修改某个用户的角色，请使用以下SQL（替换用户ID和角色ID）
-- 例如：将用户ID为X的用户设置为教师（role_id=4）
-- UPDATE t_user_role SET role_id = 4 WHERE user_id = X;

-- 9. 最终验证：所有用户的角色信息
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

-- 10. 检查角色名称是否为空
SELECT '=== 检查角色名称为空的记录（应该为空） ===' AS info;
SELECT * FROM t_role WHERE role_name IS NULL OR role_name = '';
