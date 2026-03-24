-- 强制修复角色名称
-- 作者：deqi1
-- 日期：2026-03-24

USE `lab_resource_db`;

-- 1. 先查看当前数据
SELECT '===== 修复前 =====' AS info;
SELECT id, role_name, role_key, status FROM t_role ORDER BY id;

-- 2. 强制更新所有角色名称（使用 CASE WHEN 确保所有角色都有名称）
UPDATE t_role 
SET role_name = CASE role_key
    WHEN 'super_admin' THEN '超级管理员'
    WHEN 'admin' THEN '管理员'
    WHEN 'lab_manager' THEN '实验室管理员'
    WHEN 'teacher' THEN '教师'
    WHEN 'student' THEN '学生'
    ELSE role_name
END
WHERE role_key IN ('super_admin', 'admin', 'lab_manager', 'teacher', 'student');

-- 3. 查看修复后的数据
SELECT '===== 修复后 =====' AS info;
SELECT id, role_name, role_key, status FROM t_role ORDER BY id;

-- 4. 验证用户角色关联
SELECT '===== 用户角色关联验证 =====' AS info;
SELECT 
    u.id as user_id,
    u.username, 
    u.real_name,
    r.id as role_id,
    r.role_name, 
    r.role_key 
FROM t_user u 
LEFT JOIN t_user_role ur ON u.id = ur.user_id 
LEFT JOIN t_role r ON ur.role_id = r.id 
ORDER BY u.id;
