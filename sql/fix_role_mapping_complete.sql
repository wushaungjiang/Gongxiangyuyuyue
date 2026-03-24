-- ========================================
-- 完整修复角色数据脚本
-- ========================================

-- 1. 查看当前角色数据
SELECT '当前角色数据:' as info;
SELECT * FROM t_role ORDER BY id;

-- 2. 确保角色 ID 和 role_key 正确对应
-- 根据前端代码，角色映射应该是：
-- super_admin: 1
-- admin: 2
-- lab_manager: 3
-- teacher: 4
-- student: 5

-- 3. 修复角色数据（如果 ID 不正确）
UPDATE t_role SET id = 1 WHERE role_key = 'super_admin';
UPDATE t_role SET id = 2 WHERE role_key = 'admin';
UPDATE t_role SET id = 3 WHERE role_key = 'lab_manager';
UPDATE t_role SET id = 4 WHERE role_key = 'teacher';
UPDATE t_role SET id = 5 WHERE role_key = 'student';

-- 4. 查看修复后的角色数据
SELECT '修复后的角色数据:' as info;
SELECT * FROM t_role ORDER BY id;

-- 5. 查看用户角色关联
SELECT '用户角色关联数据:' as info;
SELECT 
    ur.id,
    ur.user_id,
    ur.role_id,
    u.user_name,
    r.role_name,
    r.role_key
FROM t_user_role ur
LEFT JOIN t_user u ON ur.user_id = u.id
LEFT JOIN t_role r ON ur.role_id = r.id
ORDER BY ur.user_id;

-- 6. 检查无效的角色关联
SELECT '无效的角色关联:' as info;
SELECT ur.* FROM t_user_role ur
LEFT JOIN t_role r ON ur.role_id = r.id
WHERE r.id IS NULL;

-- 7. 修复无效的角色关联
-- 如果有 role_id = 8 的记录，将其改为 4（教师）
UPDATE t_user_role SET role_id = 4 WHERE role_id = 8;

-- 如果有 role_id = 9 的记录，将其改为 5（学生）
UPDATE t_user_role SET role_id = 5 WHERE role_id = 9;

-- 8. 查看修复后的用户角色关联
SELECT '修复后的用户角色关联:' as info;
SELECT 
    ur.id,
    ur.user_id,
    ur.role_id,
    u.user_name,
    r.role_name,
    r.role_key
FROM t_user_role ur
LEFT JOIN t_user u ON ur.user_id = u.id
LEFT JOIN t_role r ON ur.role_id = r.id
ORDER BY ur.user_id;

-- 9. 验证所有用户都有有效的角色
SELECT '验证结果:' as info;
SELECT 
    COUNT(*) as total_users,
    COUNT(DISTINCT ur.user_id) as users_with_role,
    COUNT(*) - COUNT(DISTINCT ur.user_id) as users_without_role
FROM t_user u
LEFT JOIN t_user_role ur ON u.id = ur.user_id
LEFT JOIN t_role r ON ur.role_id = r.id;
