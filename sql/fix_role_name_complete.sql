-- =====================================================
-- 完整修复角色名称脚本
-- 执行此脚本确保所有角色都有正确的名称
-- =====================================================

USE lab_resource_db;

-- 1. 查看修复前的数据
SELECT '=== 修复前的角色数据 ===' AS info;
SELECT id, role_name, role_key, status FROM t_role;

-- 2. 更新所有角色的名称（根据 role_key 设置正确的 role_name）
UPDATE t_role SET role_name = '超级管理员' WHERE role_key = 'super_admin';
UPDATE t_role SET role_name = '管理员' WHERE role_key = 'admin';
UPDATE t_role SET role_name = '实验室管理员' WHERE role_key = 'lab_manager';
UPDATE t_role SET role_name = '教师' WHERE role_key = 'teacher';
UPDATE t_role SET role_name = '学生' WHERE role_key = 'student';

-- 如果 role_key 为空但有 id，则根据 id 更新
UPDATE t_role SET role_name = '超级管理员' WHERE id = 1 AND (role_name IS NULL OR role_name = '');
UPDATE t_role SET role_name = '管理员' WHERE id = 2 AND (role_name IS NULL OR role_name = '');
UPDATE t_role SET role_name = '教师' WHERE id = 3 AND (role_name IS NULL OR role_name = '');
UPDATE t_role SET role_name = '学生' WHERE id = 4 AND (role_name IS NULL OR role_name = '');

-- 3. 查看修复后的数据
SELECT '=== 修复后的角色数据 ===' AS info;
SELECT id, role_name, role_key, status FROM t_role;

-- 4. 查看用户角色关联
SELECT '=== 用户角色关联数据 ===' AS info;
SELECT u.id as user_id, u.user_name, u.real_name, r.id as role_id, r.role_name, r.role_key
FROM t_user u
LEFT JOIN t_user_role ur ON u.id = ur.user_id
LEFT JOIN t_role r ON ur.role_id = r.id
ORDER BY u.id;