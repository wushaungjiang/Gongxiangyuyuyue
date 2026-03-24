-- 检查角色表数据
USE `lab_resource_db`;

-- 查看所有角色数据
SELECT id, role_name, role_key, status FROM t_role ORDER BY id;

-- 查看用户角色关联表
SELECT ur.user_id, ur.role_id, r.role_name, r.role_key 
FROM t_user_role ur 
LEFT JOIN t_role r ON ur.role_id = r.id 
ORDER BY ur.user_id;

-- 查看具体用户的角色信息
SELECT u.id, u.user_name, u.real_name, ur.role_id, r.role_name, r.role_key
FROM t_user u
LEFT JOIN t_user_role ur ON u.id = ur.user_id
LEFT JOIN t_role r ON ur.role_id = r.id
WHERE u.del_flag = '0'
ORDER BY u.id;