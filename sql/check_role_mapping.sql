-- 检查角色数据
SELECT * FROM t_role ORDER BY id;

-- 检查用户角色关联
SELECT ur.*, u.user_name, r.role_name, r.role_key 
FROM t_user_role ur 
LEFT JOIN t_user u ON ur.user_id = u.id 
LEFT JOIN t_role r ON ur.role_id = r.id 
ORDER BY ur.user_id;

-- 检查是否有无效的角色关联
SELECT ur.* FROM t_user_role ur 
LEFT JOIN t_role r ON ur.role_id = r.id 
WHERE r.id IS NULL;