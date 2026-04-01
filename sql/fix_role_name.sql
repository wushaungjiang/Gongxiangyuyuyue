-- 修复角色名称为空的问题
-- 作者：deqi1
-- 日期：2026-03-24

USE `lab_resource_db`;

-- 1. 查看当前角色数据
SELECT '===== 修复前的角色数据 =====' AS info;
SELECT id, role_name, role_key, status FROM t_role;

-- 2. 修复角色名称
UPDATE t_role SET role_name = '超级管理员' WHERE role_key = 'super_admin';
UPDATE t_role SET role_name = '管理员' WHERE role_key = 'admin';
UPDATE t_role SET role_name = '实验室管理员' WHERE role_key = 'lab_manager';
UPDATE t_role SET role_name = '教师' WHERE role_key = 'teacher';
UPDATE t_role SET role_name = '学生' WHERE role_key = 'student';

-- 3. 查看修复后的角色数据
SELECT '===== 修复后的角色数据 =====' AS info;
SELECT id, role_name, role_key, status FROM t_role;