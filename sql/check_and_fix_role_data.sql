-- 检查角色数据是否正确
-- 如果角色名称为空或NULL，更新为正确的名称

-- 更新管理员角色
UPDATE t_role SET role_name = '管理员' WHERE role_key = 'admin' AND (role_name IS NULL OR role_name = '');

-- 更新教师角色
UPDATE t_role SET role_name = '教师' WHERE role_key = 'teacher' AND (role_name IS NULL OR role_name = '');

-- 更新学生角色
UPDATE t_role SET role_name = '学生' WHERE role_key = 'student' AND (role_name IS NULL OR role_name = '');

-- 更新管理者角色
UPDATE t_role SET role_name = '管理者' WHERE role_key = 'manager' AND (role_name IS NULL OR role_name = '');

-- 查看所有角色数据
SELECT id, role_name, role_key, status FROM t_role;

-- 查看用户角色关联
SELECT u.id, u.user_name, u.real_name, r.role_name, r.role_key 
FROM t_user u 
LEFT JOIN t_user_role ur ON u.id = ur.user_id 
LEFT JOIN t_role r ON ur.role_id = r.id 
LIMIT 20;