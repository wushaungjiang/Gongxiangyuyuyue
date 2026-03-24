-- 检查表结构
USE `lab_resource_db`;

-- 查看角色表结构
SHOW CREATE TABLE t_role;

-- 查看用户角色关联表结构
SHOW CREATE TABLE t_user_role;

-- 查看用户表结构
SHOW CREATE TABLE t_user;

-- 查看角色表所有数据
SELECT '角色表所有数据:' AS info;
SELECT * FROM t_role;

-- 查看用户角色关联表所有数据
SELECT '用户角色关联表所有数据:' AS info;
SELECT * FROM t_user_role;

-- 查看前10位用户的角色信息
SELECT '用户角色信息:' AS info;
SELECT 
    u.id AS user_id,
    u.user_name AS username,
    u.real_name,
    ur.role_id,
    r.role_name,
    r.role_key
FROM t_user u
LEFT JOIN t_user_role ur ON u.id = ur.user_id
LEFT JOIN t_role r ON ur.role_id = r.id
WHERE u.del_flag = '0'
ORDER BY u.id
LIMIT 10;