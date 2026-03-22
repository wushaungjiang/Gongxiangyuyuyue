-- =====================================================
-- 完整的权限修复脚本（安全版）
-- 执行此脚本前请确保已备份数据库
-- =====================================================

USE lab_resource_db;

-- 1. 先查看当前角色数据
SELECT '=== 当前角色表数据 ===' AS info;
SELECT id, role_name, role_key, sort_order, status FROM t_role;

-- 2. 清理用户角色关联表中的所有数据
DELETE FROM t_user_role;

-- 3. 清空角色表
TRUNCATE TABLE t_role;

-- 4. 重新插入角色数据
INSERT INTO t_role (id, role_name, role_key, sort_order, status, create_time, update_time, remark) VALUES
(1, '超级管理员', 'super_admin', 1, '0', NOW(), NOW(), '超级管理员，拥有所有权限'),
(2, '管理员', 'admin', 2, '0', NOW(), NOW(), '系统管理员'),
(3, '教师', 'teacher', 3, '0', NOW(), NOW(), '教师用户'),
(4, '学生', 'student', 4, '0', NOW(), NOW(), '学生用户');

-- 5. 检查并修复用户表
-- 确保admin用户存在且状态正常
UPDATE t_user SET status = '0' WHERE user_name = 'admin';

-- 6. 为admin用户分配超级管理员角色
INSERT INTO t_user_role (user_id, role_id, create_time) VALUES (1, 1, NOW());

-- 7. 为其他测试用户分配角色（如果存在）
-- 学生用户
INSERT INTO t_user_role (user_id, role_id, create_time) 
SELECT 2, 4, NOW() FROM DUAL 
WHERE EXISTS (SELECT 1 FROM t_user WHERE id = 2);

-- 教师用户
INSERT INTO t_user_role (user_id, role_id, create_time) 
SELECT 3, 3, NOW() FROM DUAL 
WHERE EXISTS (SELECT 1 FROM t_user WHERE id = 3);

-- 8. 验证数据
SELECT '=== 用户表 ===' AS info;
SELECT id, user_name, real_name, status FROM t_user WHERE id IN (1, 2, 3);

SELECT '=== 角色表 ===' AS info;
SELECT id, role_name, role_key, sort_order FROM t_role;

SELECT '=== 用户角色关联表 ===' AS info;
SELECT ur.user_id, u.user_name, ur.role_id, r.role_name, r.role_key 
FROM t_user_role ur
LEFT JOIN t_user u ON ur.user_id = u.id
LEFT JOIN t_role r ON ur.role_id = r.id
WHERE ur.user_id IN (1, 2, 3);

SELECT '=== 修复完成 ===' AS info;
SELECT '请重启后端服务并重新登录' AS message;