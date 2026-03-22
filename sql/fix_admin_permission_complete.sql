-- 修复管理员权限问题
-- 确保角色数据正确
USE `lab_resource_db`;

-- 1. 确认角色数据存在
INSERT INTO `t_role` (`id`, `role_name`, `role_key`, `sort_order`, `status`, `del_flag`) VALUES
(1, '超级管理员', 'super_admin', 1, '0', '0'),
(2, '系统管理员', 'admin', 2, '0', '0'),
(3, '实验室管理员', 'lab_manager', 3, '0', '0'),
(4, '教师', 'teacher', 4, '0', '0'),
(5, '学生', 'student', 5, '0', '0')
ON DUPLICATE KEY UPDATE 
    role_name = VALUES(role_name),
    role_key = VALUES(role_key),
    sort_order = VALUES(sort_order),
    status = VALUES(status),
    del_flag = VALUES(del_flag);

-- 2. 删除所有用户角色关联，重新插入
DELETE FROM `t_user_role`;

-- 3. 重新插入用户角色关联
-- admin 用户（ID=1）关联超级管理员角色（ID=1）
-- sysadmin 用户（ID=2）关联系统管理员角色（ID=2）
-- labmanager 用户（ID=3）关联实验室管理员角色（ID=3）
-- T2024001 用户（ID=4）关联教师角色（ID=4）
-- S2024001 用户（ID=5）关联学生角色（ID=5）
INSERT INTO `t_user_role` (`user_id`, `role_id`) VALUES
(1, 1),
(2, 2),
(3, 3),
(4, 4),
(5, 5);

-- 4. 验证数据
SELECT '=== 角色数据 ===' AS info;
SELECT * FROM t_role;

SELECT '=== 用户角色关联 ===' AS info;
SELECT ur.id, ur.user_id, u.user_name, ur.role_id, r.role_name, r.role_key 
FROM t_user_role ur 
LEFT JOIN t_user u ON ur.user_id = u.id 
LEFT JOIN t_role r ON ur.role_id = r.id;

-- 5. 确认 admin 用户的角色
SELECT '=== admin 用户角色 ===' AS info;
SELECT u.id, u.user_name, u.real_name, r.role_name, r.role_key 
FROM t_user u 
LEFT JOIN t_user_role ur ON u.id = ur.user_id 
LEFT JOIN t_role r ON ur.role_id = r.id 
WHERE u.user_name = 'admin';