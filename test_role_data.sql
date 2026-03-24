-- 简单测试：检查数据库中的角色名称
USE `lab_resource_db`;

-- 查看角色表
SELECT '角色表数据:' AS info;
SELECT * FROM t_role;

-- 查看用户角色关联
SELECT '用户角色关联:' AS info;
SELECT * FROM t_user_role LIMIT 10;

-- 查看用户和角色的关联
SELECT '用户角色完整信息:' AS info;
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
WHERE u.del_flag = '0'
LIMIT 10;