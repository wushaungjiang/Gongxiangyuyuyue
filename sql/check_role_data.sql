-- 查看当前角色表数据
-- 执行此脚本查看数据库中实际的角色ID

USE lab_resource_db;

SELECT '=== 当前角色表数据 ===' AS info;
SELECT id, role_name, role_key, sort_order, status FROM t_role ORDER BY id;

SELECT '=== 用户角色关联数据 ===' AS info;
SELECT ur.user_id, ur.role_id, r.role_name, r.role_key 
FROM t_user_role ur 
LEFT JOIN t_role r ON ur.role_id = r.id;