-- 诊断角色显示问题
USE `lab_resource_db`;

-- 1. 检查角色表数据
SELECT '=== 角色表数据 ===' AS info;
SELECT id, role_name, role_key, status, sort_order FROM t_role ORDER BY id;

-- 2. 检查用户角色关联表
SELECT '=== 用户角色关联表数据 ===' AS info;
SELECT * FROM t_user_role ORDER BY user_id LIMIT 20;

-- 3. 检查用户表数据（前20个用户）
SELECT '=== 用户表数据 ===' AS info;
SELECT id, user_name, real_name, status FROM t_user WHERE del_flag = '0' ORDER BY id LIMIT 20;

-- 4. 检查用户和角色的完整关联（前20个用户）
SELECT '=== 用户角色完整关联数据 ===' AS info;
SELECT 
    u.id AS user_id,
    u.user_name AS username,
    u.real_name,
    ur.role_id,
    r.role_name,
    r.role_key,
    r.status AS role_status
FROM t_user u
LEFT JOIN t_user_role ur ON u.id = ur.user_id
LEFT JOIN t_role r ON ur.role_id = r.id
WHERE u.del_flag = '0'
ORDER BY u.id
LIMIT 20;

-- 5. 检查是否有用户的角色名称为空
SELECT '=== 角色名称为空的用户 ===' AS info;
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
WHERE u.del_flag = '0' AND (r.role_name IS NULL OR r.role_name = '')
ORDER BY u.id;