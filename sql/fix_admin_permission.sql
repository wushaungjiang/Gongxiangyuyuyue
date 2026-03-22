-- 修复管理员权限问题
-- 作者：deqi1
-- 日期：2026-03-15

USE `lab_resource_db`;

-- 1. 查看所有角色
SELECT '===== 所有角色 =====' AS info;
SELECT id, role_name, role_key, status FROM t_role;

-- 2. 查看 admin 用户的角色关联
SELECT '===== admin用户当前角色 =====' AS info;
SELECT u.id, u.user_name, u.real_name, r.role_name, r.role_key
FROM t_user u
LEFT JOIN t_user_role ur ON u.id = ur.user_id
LEFT JOIN t_role r ON ur.role_id = r.id
WHERE u.user_name = 'admin';

-- 3. 确保 super_admin 角色存在
INSERT INTO t_role (role_name, role_key, status, create_time, update_time)
SELECT '超级管理员', 'super_admin', '0', NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM t_role WHERE role_key = 'super_admin');

-- 4. 确保 admin 角色存在
INSERT INTO t_role (role_name, role_key, status, create_time, update_time)
SELECT '管理员', 'admin', '0', NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM t_role WHERE role_key = 'admin');

-- 5. 确保 teacher 角色存在
INSERT INTO t_role (role_name, role_key, status, create_time, update_time)
SELECT '教师', 'teacher', '0', NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM t_role WHERE role_key = 'teacher');

-- 6. 确保 student 角色存在
INSERT INTO t_role (role_name, role_key, status, create_time, update_time)
SELECT '学生', 'student', '0', NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM t_role WHERE role_key = 'student');

-- 7. 确保 lab_manager 角色存在（实验室管理员）
INSERT INTO t_role (role_name, role_key, status, create_time, update_time)
SELECT '实验室管理员', 'lab_manager', '0', NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM t_role WHERE role_key = 'lab_manager');

-- 8. 删除 admin 用户的所有角色关联
DELETE FROM t_user_role WHERE user_id = (SELECT id FROM t_user WHERE user_name = 'admin');

-- 9. 为 admin 用户分配 super_admin 角色
INSERT INTO t_user_role (user_id, role_id)
SELECT u.id, r.id
FROM t_user u, t_role r
WHERE u.user_name = 'admin' AND r.role_key = 'super_admin';

-- 10. 验证修复结果
SELECT '===== 修复后 admin 用户角色 =====' AS info;
SELECT u.id, u.user_name, u.real_name, r.role_name, r.role_key
FROM t_user u
LEFT JOIN t_user_role ur ON u.id = ur.user_id
LEFT JOIN t_role r ON ur.role_id = r.id
WHERE u.user_name = 'admin';

-- 11. 查看所有用户及其角色
SELECT '===== 所有用户及其角色 =====' AS info;
SELECT u.id, u.user_name, u.real_name, r.role_name, r.role_key
FROM t_user u
LEFT JOIN t_user_role ur ON u.id = ur.user_id
LEFT JOIN t_role r ON ur.role_id = r.id
ORDER BY u.id;