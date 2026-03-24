-- 安全修复角色数据脚本
-- 使用 INSERT ... ON DUPLICATE KEY UPDATE 避免唯一键冲突

INSERT INTO t_role (id, role_name, role_key, sort_order, status, del_flag, create_time, update_time, remark)
VALUES 
(1, '超级管理员', 'super_admin', 1, '0', '0', NOW(), NOW(), '超级管理员，拥有所有权限')
ON DUPLICATE KEY UPDATE
    role_name = VALUES(role_name),
    sort_order = VALUES(sort_order),
    status = VALUES(status),
    del_flag = VALUES(del_flag),
    update_time = NOW(),
    remark = VALUES(remark);

INSERT INTO t_role (id, role_name, role_key, sort_order, status, del_flag, create_time, update_time, remark)
VALUES 
(2, '系统管理员', 'admin', 2, '0', '0', NOW(), NOW(), '普通管理员')
ON DUPLICATE KEY UPDATE
    role_name = VALUES(role_name),
    sort_order = VALUES(sort_order),
    status = VALUES(status),
    del_flag = VALUES(del_flag),
    update_time = NOW(),
    remark = VALUES(remark);

INSERT INTO t_role (id, role_name, role_key, sort_order, status, del_flag, create_time, update_time, remark)
VALUES 
(3, '实验室管理员', 'lab_manager', 3, '0', '0', NOW(), NOW(), '实验室管理员角色')
ON DUPLICATE KEY UPDATE
    role_name = VALUES(role_name),
    sort_order = VALUES(sort_order),
    status = VALUES(status),
    del_flag = VALUES(del_flag),
    update_time = NOW(),
    remark = VALUES(remark);

INSERT INTO t_role (id, role_name, role_key, sort_order, status, del_flag, create_time, update_time, remark)
VALUES 
(4, '教师', 'teacher', 4, '0', '0', NOW(), NOW(), '教师角色')
ON DUPLICATE KEY UPDATE
    role_name = VALUES(role_name),
    sort_order = VALUES(sort_order),
    status = VALUES(status),
    del_flag = VALUES(del_flag),
    update_time = NOW(),
    remark = VALUES(remark);

INSERT INTO t_role (id, role_name, role_key, sort_order, status, del_flag, create_time, update_time, remark)
VALUES 
(5, '学生', 'student', 5, '0', '0', NOW(), NOW(), '学生角色')
ON DUPLICATE KEY UPDATE
    role_name = VALUES(role_name),
    sort_order = VALUES(sort_order),
    status = VALUES(status),
    del_flag = VALUES(del_flag),
    update_time = NOW(),
    remark = VALUES(remark);

-- 查看修复后的数据
SELECT '=== 角色表数据 ===' AS info;
SELECT * FROM t_role;

-- 查看用户角色关联数据
SELECT '=== 用户角色关联数据 ===' AS info;
SELECT u.user_id, u.username, u.real_name, r.role_name, r.role_key
FROM t_user u
LEFT JOIN t_user_role ur ON u.user_id = ur.user_id
LEFT JOIN t_role r ON ur.role_id = r.id
ORDER BY u.user_id;