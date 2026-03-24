-- 强制修复角色名称
USE `lab_resource_db`;

-- 1. 显示修复前的数据
SELECT '=== 修复前的角色数据 ===' AS info;
SELECT id, role_name, role_key, status FROM t_role ORDER BY id;

-- 2. 强制更新所有角色名称（使用 CASE WHEN 确保所有情况都被覆盖）
UPDATE t_role 
SET role_name = CASE 
    WHEN id = 1 OR role_key = 'super_admin' THEN '超级管理员'
    WHEN id = 2 OR role_key = 'admin' THEN '管理员'
    WHEN id = 3 OR role_key = 'lab_manager' THEN '实验室管理员'
    WHEN id = 4 OR role_key = 'teacher' THEN '教师'
    WHEN id = 5 OR role_key = 'student' THEN '学生'
    ELSE CONCAT('角色', id)
END
WHERE id IN (1, 2, 3, 4, 5) OR role_key IN ('super_admin', 'admin', 'lab_manager', 'teacher', 'student');

-- 3. 如果上面的更新没有影响行，说明可能 role_key 不匹配，尝试按 ID 更新
UPDATE t_role SET role_name = '超级管理员' WHERE id = 1;
UPDATE t_role SET role_name = '管理员' WHERE id = 2;
UPDATE t_role SET role_name = '实验室管理员' WHERE id = 3;
UPDATE t_role SET role_name = '教师' WHERE id = 4;
UPDATE t_role SET role_name = '学生' WHERE id = 5;

-- 4. 显示修复后的数据
SELECT '=== 修复后的角色数据 ===' AS info;
SELECT id, role_name, role_key, status FROM t_role ORDER BY id;

-- 5. 验证用户角色关联
SELECT '=== 用户角色关联验证 ===' AS info;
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
LIMIT 20;