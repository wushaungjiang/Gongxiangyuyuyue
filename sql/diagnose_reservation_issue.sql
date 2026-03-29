-- 预约管理数据问题诊断脚本
-- 执行此脚本可以全面排查预约数据无法显示的问题

USE lab_resource_db;

-- ========================================
-- 1. 检查用户数据
-- ========================================
SELECT '========== 1. 用户数据检查 ==========' as info;
SELECT id, user_name, real_name, status, user_type, del_flag 
FROM t_user 
WHERE del_flag = '0' 
ORDER BY id;

-- ========================================
-- 2. 检查预约表结构
-- ========================================
SELECT '========== 2. 预约表结构检查 ==========' as info;
DESCRIBE t_reservation;

-- ========================================
-- 3. 检查预约数据
-- ========================================
SELECT '========== 3. 预约数据检查 ==========' as info;
SELECT 
    id, 
    user_id, 
    user_name, 
    resource_type, 
    resource_id, 
    resource_name,
    reservation_date,
    start_time, 
    end_time, 
    purpose, 
    status, 
    create_time 
FROM t_reservation 
ORDER BY id;

-- ========================================
-- 4. 检查预约数据统计
-- ========================================
SELECT '========== 4. 预约数据统计 ==========' as info;
SELECT 
    user_id,
    user_name,
    COUNT(*) as reservation_count,
    GROUP_CONCAT(DISTINCT status) as statuses
FROM t_reservation
GROUP BY user_id, user_name;

-- ========================================
-- 5. 检查用户角色关联
-- ========================================
SELECT '========== 5. 用户角色关联检查 ==========' as info;
SELECT 
    u.id as user_id,
    u.user_name,
    u.real_name,
    r.role_name,
    r.role_key
FROM t_user u
LEFT JOIN t_user_role ur ON u.id = ur.user_id
LEFT JOIN t_role r ON ur.role_id = r.id
WHERE u.del_flag = '0'
ORDER BY u.id;

-- ========================================
-- 6. 检查当前登录用户（模拟）
-- ========================================
SELECT '========== 6. 测试用户检查 ==========' as info;
-- 用户ID 5 是学生 S2024001 (王小明)
-- 用户ID 4 是教师 T2024001 (张老师)
SELECT 
    '用户ID=5 (学生王小明) 的预约数据:' as info;
SELECT * FROM t_reservation WHERE user_id = 5;

SELECT 
    '用户ID=4 (教师张老师) 的预约数据:' as info;
SELECT * FROM t_reservation WHERE user_id = 4;

-- ========================================
-- 7. 如果预约表为空，插入测试数据
-- ========================================
SELECT '========== 7. 检查是否需要插入测试数据 ==========' as info;
SELECT 
    CASE 
        WHEN (SELECT COUNT(*) FROM t_reservation) = 0 
        THEN '预约表为空，请执行下面的插入语句'
        ELSE CONCAT('预约表有 ', (SELECT COUNT(*) FROM t_reservation), ' 条数据')
    END as result;

-- 如果预约表为空，取消下面的注释执行插入
/*
-- 插入测试预约数据
INSERT INTO t_reservation (user_id, user_name, resource_type, resource_id, resource_name, dept_id, reservation_date, start_time, end_time, purpose, status, create_time, update_time) VALUES
(5, '王小明', '1', 1, '计算机基础实验室', 1, CURDATE() + INTERVAL 1 DAY, '09:00:00', '11:00:00', '课程实验', '0', NOW(), NOW()),
(5, '王小明', '2', 1, '台式电脑', 1, CURDATE() + INTERVAL 1 DAY, '14:00:00', '16:00:00', '编程实验', '1', NOW(), NOW()),
(4, '张老师', '1', 2, '计算机网络实验室', 1, CURDATE() + INTERVAL 2 DAY, '09:00:00', '12:00:00', '教学使用', '0', NOW(), NOW()),
(4, '张老师', '2', 2, '投影仪', 1, CURDATE() + INTERVAL 2 DAY, '14:00:00', '16:00:00', '教学演示', '1', NOW(), NOW());
*/

-- ========================================
-- 8. 检查预约状态常量对照
-- ========================================
SELECT '========== 8. 预约状态说明 ==========' as info;
SELECT '0 = 待审批' as status_code;
SELECT '1 = 已通过' as status_code;
SELECT '2 = 已驳回' as status_code;
SELECT '3 = 已取消' as status_code;
SELECT '4 = 已完成' as status_code;
SELECT '5 = 超时' as status_code;

-- ========================================
-- 9. 检查资源类型常量对照
-- ========================================
SELECT '========== 9. 资源类型说明 ==========' as info;
SELECT '1 = 场地（实验室）' as resource_type;
SELECT '2 = 设备' as resource_type;
SELECT '3 = 耗材' as resource_type;