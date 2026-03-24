-- =====================================================
-- 完整诊断和修复脚本
-- 请在 MySQL 客户端中执行此脚本
-- =====================================================

USE `lab_resource_db`;

-- 1. 查看当前角色表数据
SELECT '=== 当前角色表数据 ===' AS info;
SELECT id, role_name, role_key, status FROM t_role ORDER BY id;

-- 2. 查看用户角色关联数据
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

-- 3. 检查是否有角色的 role_name 为空或乱码
SELECT '=== role_name 为空或异常的角色 ===' AS info;
SELECT * FROM t_role 
WHERE role_name IS NULL 
   OR role_name = '' 
   OR role_name NOT IN ('超级管理员', '管理员', '实验室管理员', '教师', '学生');

-- 4. 强制修复所有角色的名称（根据 role_key）
UPDATE t_role SET role_name = '超级管理员', role_key = 'super_admin' WHERE id = 1;
UPDATE t_role SET role_name = '管理员', role_key = 'admin' WHERE id = 2;
UPDATE t_role SET role_name = '实验室管理员', role_key = 'lab_manager' WHERE id = 3;
UPDATE t_role SET role_name = '教师', role_key = 'teacher' WHERE id = 4;
UPDATE t_role SET role_name = '学生', role_key = 'student' WHERE id = 5;

-- 如果通过 role_key 更新
UPDATE t_role SET role_name = '超级管理员' WHERE role_key = 'super_admin';
UPDATE t_role SET role_name = '管理员' WHERE role_key = 'admin';
UPDATE t_role SET role_name = '实验室管理员' WHERE role_key = 'lab_manager';
UPDATE t_role SET role_name = '教师' WHERE role_key = 'teacher';
UPDATE t_role SET role_name = '学生' WHERE role_key = 'student';

-- 5. 查看修复后的角色数据
SELECT '=== 修复后的角色数据 ===' AS info;
SELECT id, role_name, role_key, status FROM t_role ORDER BY id;

-- 6. 检查张老师的角色关联
SELECT '=== 张老师的角色信息 ===' AS info;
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
WHERE u.real_name LIKE '%张%' OR u.user_name LIKE '%zhang%';

-- 7. 如果张老师的角色不正确，手动修复
-- 先查看张老师的用户ID
SELECT '=== 所有用户列表 ===' AS info;
SELECT id, user_name, real_name FROM t_user ORDER BY id;

-- 8. 验证修复结果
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