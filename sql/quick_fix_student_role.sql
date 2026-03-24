-- 快速检查学生角色数据
-- 作者：deqi1
-- 日期：2026-03-24

USE `lab_resource_db`;

-- 检查角色表
SELECT '=== 角色表数据 ===' AS info;
SELECT id, role_name, role_key, status FROM t_role WHERE id = 5;

-- 如果学生角色的 role_key 或 role_name 不正确，修复它
UPDATE t_role 
SET role_key = 'student', 
    role_name = '学生'
WHERE id = 5;

-- 再次检查
SELECT '=== 修复后的角色数据 ===' AS info;
SELECT id, role_name, role_key, status FROM t_role WHERE id = 5;
