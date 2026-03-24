-- =====================================================
-- 完整修复角色名称和角色键脚本
-- 请在 MySQL 客户端中执行此脚本
-- =====================================================

USE `lab_resource_db`;

-- 1. 查看当前角色表数据
SELECT '=== 当前角色数据 ===' AS info;
SELECT * FROM t_role;

-- 2. 强制修复所有角色的名称和键
-- 先删除所有旧数据
DELETE FROM t_role;

-- 重新插入正确的角色数据
INSERT INTO t_role (id, role_name, role_key, description, status, create_time, update_time) VALUES
(1, '超级管理员', 'super_admin', '超级管理员，拥有所有权限', 1, NOW(), NOW()),
(2, '系统管理员', 'admin', '系统管理员，拥有系统管理权限', 1, NOW(), NOW()),
(3, '实验室管理员', 'lab_manager', '实验室管理员，管理实验室资源', 1, NOW(), NOW()),
(4, '教师', 'teacher', '教师用户', 1, NOW(), NOW()),
(5, '学生', 'student', '学生用户', 1, NOW(), NOW());

-- 3. 查看修复后的角色数据
SELECT '=== 修复后的角色数据 ===' AS info;
SELECT * FROM t_role;

-- 4. 查看用户角色关联数据
SELECT '=== 用户角色关联数据 ===' AS info;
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
ORDER BY u.id;

-- 5. 检查是否有用户没有角色
SELECT '=== 没有角色的用户 ===' AS info;
SELECT 
    u.id,
    u.user_name,
    u.real_name
FROM t_user u
LEFT JOIN t_user_role ur ON u.id = ur.user_id
WHERE ur.user_id IS NULL;

-- 6. 为没有角色的用户分配默认角色（学生）
INSERT INTO t_user_role (user_id, role_id, create_time)
SELECT u.id, 5, NOW()
FROM t_user u
LEFT JOIN t_user_role ur ON u.id = ur.user_id
WHERE ur.user_id IS NULL;

-- 7. 查看最终结果
SELECT '=== 最终用户角色数据 ===' AS info;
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
ORDER BY u.id;