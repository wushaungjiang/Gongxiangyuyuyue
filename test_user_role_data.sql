-- =====================================================
-- 测试数据验证脚本
-- 作者：deqi1
-- 日期：2026-03-24
-- 说明：验证后端返回的数据是否正确
-- =====================================================

USE `lab_resource_db`;

-- 1. 测试用户列表查询（模拟后端查询）
SELECT '=== 测试用户列表查询 ===' AS info;
SELECT 
    u.id,
    u.user_name AS username,
    u.real_name,
    u.user_name AS userNo,
    u.email,
    u.phone,
    u.dept_id AS deptId,
    CASE u.status WHEN '0' THEN 1 ELSE 0 END AS status,
    CASE u.auth_status WHEN '2' THEN 1 ELSE 0 END AS verified,
    u.create_time AS createTime,
    u.last_login_time AS lastLoginTime,
    r.id AS roleId,
    r.role_name AS roleName,
    r.role_key AS roleKey,
    d.dept_name AS deptName
FROM t_user u
LEFT JOIN t_user_role ur ON u.id = ur.user_id
LEFT JOIN t_role r ON ur.role_id = r.id
LEFT JOIN t_department d ON u.dept_id = d.id
ORDER BY u.id
LIMIT 10;

-- 2. 测试特定用户查询（张老师）
SELECT '=== 测试张老师查询 ===' AS info;
SELECT 
    u.id,
    u.user_name AS username,
    u.real_name,
    r.id AS roleId,
    r.role_name AS roleName,
    r.role_key AS roleKey
FROM t_user u
LEFT JOIN t_user_role ur ON u.id = ur.user_id
LEFT JOIN t_role r ON ur.role_id = r.id
WHERE u.real_name LIKE '%张%' OR u.user_name LIKE '%zhang%';

-- 3. 检查所有学生的角色
SELECT '=== 所有学生的角色信息 ===' AS info;
SELECT 
    u.id,
    u.user_name,
    u.real_name,
    r.role_name,
    r.role_key
FROM t_user u
INNER JOIN t_user_role ur ON u.id = ur.user_id
INNER JOIN t_role r ON ur.role_id = r.id
WHERE r.role_key = 'student';

-- 4. 检查所有教师的角色
SELECT '=== 所有教师的角色信息 ===' AS info;
SELECT 
    u.id,
    u.user_name,
    u.real_name,
    r.role_name,
    r.role_key
FROM t_user u
INNER JOIN t_user_role ur ON u.id = ur.user_id
INNER JOIN t_role r ON ur.role_id = r.id
WHERE r.role_key = 'teacher';

-- 5. 检查所有管理员的角色
SELECT '=== 所有管理员的角色信息 ===' AS info;
SELECT 
    u.id,
    u.user_name,
    u.real_name,
    r.role_name,
    r.role_key
FROM t_user u
INNER JOIN t_user_role ur ON u.id = ur.user_id
INNER JOIN t_role r ON ur.role_id = r.id
WHERE r.role_key IN ('admin', 'super_admin');

-- 6. 检查是否有用户没有角色
SELECT '=== 没有角色的用户 ===' AS info;
SELECT 
    u.id,
    u.user_name,
    u.real_name
FROM t_user u
LEFT JOIN t_user_role ur ON u.id = ur.user_id
WHERE ur.user_id IS NULL;

-- 7. 检查是否有用户有多个角色
SELECT '=== 有多个角色的用户 ===' AS info;
SELECT 
    u.id,
    u.user_name,
    u.real_name,
    COUNT(ur.role_id) AS role_count
FROM t_user u
INNER JOIN t_user_role ur ON u.id = ur.user_id
GROUP BY u.id, u.user_name, u.real_name
HAVING COUNT(ur.role_id) > 1;
