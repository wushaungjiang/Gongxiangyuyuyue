-- =====================================================
-- 诊断和修复角色名称脚本
-- 请在 MySQL 客户端中执行此脚本
-- =====================================================

USE lab_resource_db;

-- 1. 查看当前角色表结构
SELECT '=== 角色表结构 ===' AS info;
DESCRIBE t_role;

-- 2. 查看当前所有角色数据
SELECT '=== 当前角色数据 ===' AS info;
SELECT * FROM t_role;

-- 3. 查看用户角色关联数据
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

-- 4. 检查是否有角色的 role_name 为空
SELECT '=== role_name 为空的角色 ===' AS info;
SELECT * FROM t_role WHERE role_name IS NULL OR role_name = '';

-- 5. 修复所有角色的名称
-- 先根据 role_key 更新
UPDATE t_role SET role_name = '超级管理员' WHERE role_key = 'super_admin';
UPDATE t_role SET role_name = '管理员' WHERE role_key = 'admin';
UPDATE t_role SET role_name = '实验室管理员' WHERE role_key = 'lab_manager';
UPDATE t_role SET role_name = '教师' WHERE role_key = 'teacher';
UPDATE t_role SET role_name = '学生' WHERE role_key = 'student';

-- 如果 role_key 为空，根据 id 更新
UPDATE t_role SET role_name = '超级管理员', role_key = 'super_admin' WHERE id = 1 AND (role_name IS NULL OR role_name = '');
UPDATE t_role SET role_name = '管理员', role_key = 'admin' WHERE id = 2 AND (role_name IS NULL OR role_name = '');
UPDATE t_role SET role_name = '教师', role_key = 'teacher' WHERE id = 3 AND (role_name IS NULL OR role_name = '');
UPDATE t_role SET role_name = '学生', role_key = 'student' WHERE id = 4 AND (role_name IS NULL OR role_name = '');

-- 6. 查看修复后的角色数据
SELECT '=== 修复后的角色数据 ===' AS info;
SELECT * FROM t_role;

-- 7. 再次检查是否有角色的 role_name 为空
SELECT '=== 修复后 role_name 为空的角色（应该为空） ===' AS info;
SELECT * FROM t_role WHERE role_name IS NULL OR role_name = '';