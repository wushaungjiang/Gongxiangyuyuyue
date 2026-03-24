-- =====================================================
-- 安全修复角色名称和角色键脚本
-- 使用 UPDATE 语句逐条更新，避免删除整个表
-- =====================================================

USE `lab_resource_db`;

-- 1. 查看当前角色表数据
SELECT '=== 当前角色数据 ===' AS info;
SELECT * FROM t_role;

-- 2. 安全更新角色数据（使用 UPDATE 而不是 DELETE）
-- 更新超级管理员
UPDATE t_role SET 
    role_name = '超级管理员', 
    role_key = 'super_admin', 
    description = '超级管理员，拥有所有权限',
    update_time = NOW()
WHERE id = 1;

-- 更新系统管理员
UPDATE t_role SET 
    role_name = '系统管理员', 
    role_key = 'admin', 
    description = '系统管理员，拥有系统管理权限',
    update_time = NOW()
WHERE id = 2;

-- 更新实验室管理员
UPDATE t_role SET 
    role_name = '实验室管理员', 
    role_key = 'lab_manager', 
    description = '实验室管理员，管理实验室资源',
    update_time = NOW()
WHERE id = 3;

-- 更新教师
UPDATE t_role SET 
    role_name = '教师', 
    role_key = 'teacher', 
    description = '教师用户',
    update_time = NOW()
WHERE id = 4;

-- 更新学生
UPDATE t_role SET 
    role_name = '学生', 
    role_key = 'student', 
    description = '学生用户',
    update_time = NOW()
WHERE id = 5;

-- 3. 检查并插入缺失的角色（如果某个ID不存在则插入）
INSERT INTO t_role (id, role_name, role_key, description, status, create_time, update_time)
SELECT 1, '超级管理员', 'super_admin', '超级管理员，拥有所有权限', 1, NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM t_role WHERE id = 1);

INSERT INTO t_role (id, role_name, role_key, description, status, create_time, update_time)
SELECT 2, '系统管理员', 'admin', '系统管理员，拥有系统管理权限', 1, NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM t_role WHERE id = 2);

INSERT INTO t_role (id, role_name, role_key, description, status, create_time, update_time)
SELECT 3, '实验室管理员', 'lab_manager', '实验室管理员，管理实验室资源', 1, NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM t_role WHERE id = 3);

INSERT INTO t_role (id, role_name, role_key, description, status, create_time, update_time)
SELECT 4, '教师', 'teacher', '教师用户', 1, NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM t_role WHERE id = 4);

INSERT INTO t_role (id, role_name, role_key, description, status, create_time, update_time)
SELECT 5, '学生', 'student', '学生用户', 1, NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM t_role WHERE id = 5);

-- 4. 查看修复后的角色数据
SELECT '=== 修复后的角色数据 ===' AS info;
SELECT * FROM t_role;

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