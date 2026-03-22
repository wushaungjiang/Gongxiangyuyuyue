-- 检查和修复管理员角色问题
-- 作者：deqi1
-- 日期：2026-03-15

USE `lab_resource_db`;

-- 1. 查看所有角色
SELECT id, role_name, role_key, status FROM t_role;

-- 2. 查看 admin 用户的角色关联
SELECT u.id, u.user_name, u.real_name, r.role_name, r.role_key
FROM t_user u
LEFT JOIN t_user_role ur ON u.id = ur.user_id
LEFT JOIN t_role r ON ur.role_id = r.id
WHERE u.user_name = 'admin';

-- 3. 如果 admin 用户没有角色或角色不正确，执行以下修复：
-- 先删除 admin 用户的所有角色关联
DELETE FROM t_user_role WHERE user_id = (SELECT id FROM t_user WHERE user_name = 'admin');

-- 为 admin 用户分配 super_admin 角色
INSERT INTO t_user_role (user_id, role_id)
SELECT u.id, r.id
FROM t_user u, t_role r
WHERE u.user_name = 'admin' AND r.role_key = 'super_admin';

-- 4. 验证修复结果
SELECT u.id, u.user_name, u.real_name, r.role_name, r.role_key
FROM t_user u
LEFT JOIN t_user_role ur ON u.id = ur.user_id
LEFT JOIN t_role r ON ur.role_id = r.id
WHERE u.user_name = 'admin';

-- 5. 查看所有用户及其角色
SELECT u.id, u.user_name, u.real_name, r.role_name, r.role_key
FROM t_user u
LEFT JOIN t_user_role ur ON u.id = ur.user_id
LEFT JOIN t_role r ON ur.role_id = r.id
ORDER BY u.id;
