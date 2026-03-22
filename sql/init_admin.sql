-- =============================================
-- 初始化管理员账户脚本
-- 作者：deqi1
-- 日期：2026-03-12
-- 说明：创建一个管理员账户，用于访问/users等管理员专属页面
-- =============================================

-- 1. 插入管理员角色（如果不存在）
INSERT INTO t_role (role_name, role_key, sort_order, status, create_by, remark)
SELECT '管理员', 'admin', 1, '0', 'system', '系统管理员角色'
WHERE NOT EXISTS (SELECT 1 FROM t_role WHERE role_key = 'admin');

-- 2. 插入教师角色（如果不存在）
INSERT INTO t_role (role_name, role_key, sort_order, status, create_by, remark)
SELECT '教师', 'teacher', 2, '0', 'system', '教师角色'
WHERE NOT EXISTS (SELECT 1 FROM t_role WHERE role_key = 'teacher');

-- 3. 插入学生角色（如果不存在）
INSERT INTO t_role (role_name, role_key, sort_order, status, create_by, remark)
SELECT '学生', 'student', 3, '0', 'system', '学生角色'
WHERE NOT EXISTS (SELECT 1 FROM t_role WHERE role_key = 'student');

-- 4. 插入管理者角色（如果不存在）
INSERT INTO t_role (role_name, role_key, sort_order, status, create_by, remark)
SELECT '管理者', 'manager', 4, '0', 'system', '管理者角色'
WHERE NOT EXISTS (SELECT 1 FROM t_role WHERE role_key = 'manager');

-- 5. 创建管理员用户
-- 密码为：admin123（使用BCrypt加密）
-- BCrypt加密后的密码（admin123）
INSERT INTO t_user (user_name, real_name, password, gender, phone, email, status, create_by, remark)
SELECT 'admin', '系统管理员', '$2a$10$EqKcp1WFKVQISheBxmXNGexPR.i7QYXOJC.OFfQDT8iSaHuuPdlrW', '0', '13800138000', 'admin@example.com', '0', 'system', '系统默认管理员账户'
WHERE NOT EXISTS (SELECT 1 FROM t_user WHERE user_name = 'admin');

-- 6. 为管理员用户分配admin角色
INSERT INTO t_user_role (user_id, role_id)
SELECT u.id, r.id
FROM t_user u, t_role r
WHERE u.user_name = 'admin' 
  AND r.role_key = 'admin'
  AND NOT EXISTS (
    SELECT 1 FROM t_user_role ur 
    WHERE ur.user_id = u.id AND ur.role_id = r.id
  );

-- =============================================
-- 使用说明：
-- 1. 在MySQL数据库中执行此脚本
-- 2. 使用以下账号登录系统：
--    用户名：admin
--    密码：admin123
-- 3. 登录后即可访问 /users 等管理员专属页面
-- 
-- 安全建议：
-- - 首次登录后请立即修改密码
-- - 生产环境中请删除或禁用默认管理员账户
-- =============================================

-- 查询验证
SELECT '管理员账户创建成功！' AS message;
SELECT u.user_name, u.real_name, r.role_name 
FROM t_user u
JOIN t_user_role ur ON u.id = ur.user_id
JOIN t_role r ON ur.role_id = r.id
WHERE u.user_name = 'admin';
