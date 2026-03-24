-- =====================================================
-- 正确的角色修复脚本（基于实际表结构）
-- t_role 表字段：id, role_name, role_key, sort_order, status, 
--              del_flag, create_time, update_time, remark
-- =====================================================

USE `lab_resource_db`;

-- 1. 查看当前角色表数据
SELECT '=== 当前角色数据 ===' AS info;
SELECT id, role_name, role_key, sort_order, status, del_flag FROM t_role;

-- 2. 更新角色数据
UPDATE t_role SET 
    role_name = '超级管理员', 
    role_key = 'super_admin', 
    sort_order = 1,
    status = '0',
    del_flag = '0',
    update_time = NOW()
WHERE id = 1;

UPDATE t_role SET 
    role_name = '系统管理员', 
    role_key = 'admin', 
    sort_order = 2,
    status = '0',
    del_flag = '0',
    update_time = NOW()
WHERE id = 2;

UPDATE t_role SET 
    role_name = '实验室管理员', 
    role_key = 'lab_manager', 
    sort_order = 3,
    status = '0',
    del_flag = '0',
    update_time = NOW()
WHERE id = 3;

UPDATE t_role SET 
    role_name = '教师', 
    role_key = 'teacher', 
    sort_order = 4,
    status = '0',
    del_flag = '0',
    update_time = NOW()
WHERE id = 4;

UPDATE t_role SET 
    role_name = '学生', 
    role_key = 'student', 
    sort_order = 5,
    status = '0',
    del_flag = '0',
    update_time = NOW()
WHERE id = 5;

-- 3. 检查并插入缺失的角色
INSERT INTO t_role (id, role_name, role_key, sort_order, status, del_flag, create_time, update_time)
SELECT 1, '超级管理员', 'super_admin', 1, '0', '0', NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM t_role WHERE id = 1);

INSERT INTO t_role (id, role_name, role_key, sort_order, status, del_flag, create_time, update_time)
SELECT 2, '系统管理员', 'admin', 2, '0', '0', NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM t_role WHERE id = 2);

INSERT INTO t_role (id, role_name, role_key, sort_order, status, del_flag, create_time, update_time)
SELECT 3, '实验室管理员', 'lab_manager', 3, '0', '0', NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM t_role WHERE id = 3);

INSERT INTO t_role (id, role_name, role_key, sort_order, status, del_flag, create_time, update_time)
SELECT 4, '教师', 'teacher', 4, '0', '0', NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM t_role WHERE id = 4);

INSERT INTO t_role (id, role_name, role_key, sort_order, status, del_flag, create_time, update_time)
SELECT 5, '学生', 'student', 5, '0', '0', NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM t_role WHERE id = 5);

-- 4. 查看修复后的角色数据
SELECT '=== 修复后的角色数据 ===' AS info;
SELECT id, role_name, role_key, sort_order, status, del_flag FROM t_role;

-- 5. 查看用户角色关联数据
SELECT '=== 用户角色关联数据 ===' AS info;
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
ORDER BY u.id;

-- 6. 检查是否有用户没有角色
SELECT '=== 没有角色的用户 ===' AS info;
SELECT 
    u.id,
    u.user_name,
    u.real_name
FROM t_user u
LEFT JOIN t_user_role ur ON u.id = ur.user_id
WHERE ur.user_id IS NULL;

-- 7. 为没有角色的用户分配默认角色（学生）
INSERT INTO t_user_role (user_id, role_id, create_time)
SELECT u.id, 5, NOW()
FROM t_user u
LEFT JOIN t_user_role ur ON u.id = ur.user_id
WHERE ur.user_id IS NULL;

-- 8. 查看最终结果
SELECT '=== 最终用户角色数据 ===' AS info;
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
ORDER BY u.id;