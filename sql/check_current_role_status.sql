-- 检查当前角色数据
SELECT '当前角色数据:' AS info;
SELECT id, role_name, role_key, sort_order, status FROM t_role ORDER BY id;

-- 检查用户角色关联
SELECT '用户角色关联数据:' AS info;
SELECT ur.user_id, ur.role_id, r.role_name, r.role_key 
FROM t_user_role ur 
LEFT JOIN t_role r ON ur.role_id = r.id 
ORDER BY ur.user_id;

-- 检查是否有 role_key 为 NULL 或空的角色
SELECT 'role_key 为空的角色:' AS info;
SELECT id, role_name, role_key FROM t_role WHERE role_key IS NULL OR role_key = '';
