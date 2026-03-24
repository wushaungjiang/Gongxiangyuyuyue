-- 完整诊断并修复学生角色显示问题
-- 作者：deqi1
-- 日期：2026-03-24

USE `lab_resource_db`;

-- 1. 检查角色表数据
SELECT '=== 1. 检查角色表数据 ===' AS info;
SELECT id, role_name, role_key, status, sort_order FROM t_role ORDER BY id;

-- 2. 检查学生角色的详细信息
SELECT '=== 2. 检查学生角色详细信息 ===' AS info;
SELECT * FROM t_role WHERE id = 5;

-- 3. 检查用户角色关联表
SELECT '=== 3. 检查用户角色关联表 ===' AS info;
SELECT ur.user_id, ur.role_id, r.role_name, r.role_key 
FROM t_user_role ur 
LEFT JOIN t_role r ON ur.role_id = r.id 
WHERE ur.role_id = 5
LIMIT 10;

-- 4. 修复学生角色数据（如果 role_key 或 role_name 不正确）
UPDATE t_role 
SET role_key = 'student', 
    role_name = '学生',
    status = '0'
WHERE id = 5;

-- 5. 验证修复结果
SELECT '=== 4. 验证修复后的学生角色数据 ===' AS info;
SELECT id, role_name, role_key, status FROM t_role WHERE id = 5;

-- 6. 检查所有用户和角色的关联关系
SELECT '=== 5. 检查所有用户和角色的关联关系 ===' AS info;
SELECT 
    u.id AS user_id,
    u.user_name,
    u.real_name,
    ur.role_id,
    r.role_name,
    r.role_key
FROM t_user u
LEFT JOIN t_user_role ur ON u.id = ur.user_id
LEFT JOIN t_role r ON ur.role_id = r.id
ORDER BY u.id
LIMIT 20;

-- 7. 检查是否有用户的角色ID为5但角色信息不完整
SELECT '=== 6. 检查角色ID为5的用户 ===' AS info;
SELECT 
    u.id,
    u.user_name,
    u.real_name,
    ur.role_id,
    r.role_name,
    r.role_key
FROM t_user u
INNER JOIN t_user_role ur ON u.id = ur.user_id
INNER JOIN t_role r ON ur.role_id = r.id
WHERE ur.role_id = 5;

-- 8. 最终验证
SELECT '=== 7. 最终验证 ===' AS info;
SELECT '如果上面的查询结果中 role_name 和 role_key 都正确，说明数据已修复' AS message;
SELECT '请重启后端服务，然后刷新前端页面查看效果' AS next_step;
