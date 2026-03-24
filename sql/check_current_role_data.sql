-- 检查当前角色数据
SELECT '当前角色数据:' as info;
SELECT id, role_name, role_key FROM t_role ORDER BY id;

-- 检查学生用户及其角色
SELECT '学生用户及其角色:' as info;
SELECT 
    u.id as user_id,
    u.user_name,
    u.real_name,
    ur.role_id,
    r.role_name,
    r.role_key
FROM t_user u
LEFT JOIN t_user_role ur ON u.id = ur.user_id
LEFT JOIN t_role r ON ur.role_id = r.id
WHERE r.role_key = 'student' OR r.role_name LIKE '%学生%'
LIMIT 10;
