-- 完整修复角色数据脚本
USE `lab_resource_db`;

-- 1. 先查看当前角色数据
SELECT '=== 当前角色数据 ===' AS info;
SELECT id, role_name, role_key, status FROM t_role ORDER BY id;

-- 2. 更新角色名称（确保所有角色都有名称）
UPDATE t_role SET role_name = '超级管理员' WHERE role_key = 'super_admin' OR id = 1;
UPDATE t_role SET role_name = '管理员' WHERE role_key = 'admin' OR id = 2;
UPDATE t_role SET role_name = '实验室管理员' WHERE role_key = 'lab_manager' OR id = 3;
UPDATE t_role SET role_name = '教师' WHERE role_key = 'teacher' OR id = 4;
UPDATE t_role SET role_name = '学生' WHERE role_key = 'student' OR id = 5;

-- 3. 查看更新后的角色数据
SELECT '=== 更新后的角色数据 ===' AS info;
SELECT id, role_name, role_key, status FROM t_role ORDER BY id;

-- 4. 查看用户角色关联
SELECT '=== 用户角色关联数据 ===' AS info;
SELECT ur.user_id, ur.role_id, r.role_name, r.role_key 
FROM t_user_role ur 
LEFT JOIN t_role r ON ur.role_id = r.id 
ORDER BY ur.user_id;

-- 5. 查看用户的完整信息（包括角色）
SELECT '=== 用户完整信息 ===' AS info;
SELECT 
    u.id, 
    u.user_name AS username, 
    u.real_name, 
    ur.role_id, 
    r.role_name, 
    r.role_key
FROM t_user u
LEFT JOIN t_user_role ur ON u.id = ur.user_id
LEFT JOIN t_role r ON ur.role_id = r.id
WHERE u.del_flag = '0'
ORDER BY u.id;