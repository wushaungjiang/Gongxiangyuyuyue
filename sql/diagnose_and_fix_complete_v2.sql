-- 完整诊断和修复脚本（修正字段名版本）
-- 作者：deqi1
-- 日期：2026-03-24

USE lab_resource_db;

-- 1. 查看当前角色表数据
SELECT '=== 当前角色表数据 ===' AS info;
SELECT * FROM t_role ORDER BY id;

-- 2. 查看用户角色关联数据
SELECT '=== 当前用户角色关联数据 ===' AS info;
SELECT ur.*, u.user_name, u.real_name, r.role_name, r.role_key
FROM t_user_role ur
LEFT JOIN t_user u ON ur.user_id = u.id
LEFT JOIN t_role r ON ur.role_id = r.id
ORDER BY ur.user_id;

-- 3. 检查是否有无效的角色关联（role_id 不存在于 t_role 表）
SELECT '=== 无效的角色关联（需要修复） ===' AS info;
SELECT ur.*, u.user_name, u.real_name
FROM t_user_role ur
LEFT JOIN t_user u ON ur.user_id = u.id
WHERE ur.role_id NOT IN (SELECT id FROM t_role);

-- 4. 修复角色数据（确保 ID 正确）
-- 先删除可能存在的重复数据
DELETE FROM t_role WHERE id IN (1,2,3,4,5);

-- 重新插入正确的角色数据
INSERT INTO t_role (id, role_name, role_key, sort_order, status, del_flag, create_time, update_time, remark) VALUES
(1, '超级管理员', 'super_admin', 1, '0', '0', NOW(), NOW(), '超级管理员，拥有所有权限'),
(2, '系统管理员', 'admin', 2, '0', '0', NOW(), NOW(), '普通管理员'),
(3, '实验室管理员', 'lab_manager', 3, '0', '0', NOW(), NOW(), '实验室管理员角色'),
(4, '教师', 'teacher', 4, '0', '0', NOW(), NOW(), '教师角色'),
(5, '学生', 'student', 5, '0', '0', NOW(), NOW(), '学生角色');

-- 5. 修复用户角色关联（将无效的 role_id 修正）
-- 如果 role_id=8 存在，将其改为 4（教师）
UPDATE t_user_role SET role_id = 4 WHERE role_id = 8;

-- 如果 role_id=9 存在，将其改为 5（学生）
UPDATE t_user_role SET role_id = 5 WHERE role_id = 9;

-- 6. 验证修复结果
SELECT '=== 修复后的角色表数据 ===' AS info;
SELECT * FROM t_role ORDER BY id;

SELECT '=== 修复后的用户角色关联数据 ===' AS info;
SELECT ur.user_id, ur.role_id, u.user_name, u.real_name, r.role_name, r.role_key
FROM t_user_role ur
LEFT JOIN t_user u ON ur.user_id = u.id
LEFT JOIN t_role r ON ur.role_id = r.id
ORDER BY ur.user_id;

-- 7. 检查是否还有无效关联
SELECT '=== 检查无效关联（应该为空） ===' AS info;
SELECT ur.*, u.user_name
FROM t_user_role ur
LEFT JOIN t_user u ON ur.user_id = u.id
WHERE ur.role_id NOT IN (SELECT id FROM t_role);
