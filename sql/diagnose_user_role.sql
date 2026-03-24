-- 诊断角色和用户数据
-- 作者：deqi1
-- 日期：2026-03-24

USE `lab_resource_db`;

-- 1. 查看所有角色数据
SELECT '===== 角色数据 =====' AS info;
SELECT id, role_name, role_key, status FROM t_role ORDER BY id;

-- 2. 查看用户和角色的关联关系
SELECT '===== 用户角色关联 =====' AS info;
SELECT u.id, u.username, u.real_name, r.role_name, r.role_key 
FROM t_user u 
LEFT JOIN t_user_role ur ON u.id = ur.user_id 
LEFT JOIN t_role r ON ur.role_id = r.id 
ORDER BY u.id;

-- 3. 检查角色名称是否为空
SELECT '===== 角色名称为空的记录 =====' AS info;
SELECT id, role_name, role_key FROM t_role WHERE role_name IS NULL OR role_name = '';
