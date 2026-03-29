-- ==========================================
-- 预约管理问题诊断和修复脚本
-- ==========================================
-- 问题：预约管理页面显示"暂无数据"
-- 可能原因：
-- 1. 数据库中没有预约数据
-- 2. 用户ID不匹配
-- 3. 前端API调用问题
-- 4. 后端查询逻辑问题
-- ==========================================

USE lab_resource_db;

-- 1. 检查数据库中是否有预约数据
SELECT '========== 1. 检查预约表数据 ==========' as info;
SELECT COUNT(*) as total_reservations FROM t_reservation;

-- 2. 检查预约表结构
SELECT '========== 2. 检查预约表结构 ==========' as info;
DESCRIBE t_reservation;

-- 3. 查看所有预约数据
SELECT '========== 3. 所有预约数据 ==========' as info;
SELECT 
    id, 
    user_id, 
    user_name, 
    resource_type, 
    CASE resource_type 
        WHEN '1' THEN '场地' 
        WHEN '2' THEN '设备' 
        ELSE '未知' 
    END as resource_type_name,
    resource_id, 
    resource_name,
    reservation_date,
    start_time, 
    end_time, 
    purpose, 
    CASE status 
        WHEN '0' THEN '待审批' 
        WHEN '1' THEN '已通过' 
        WHEN '2' THEN '已驳回' 
        WHEN '3' THEN '已取消' 
        WHEN '4' THEN '已完成' 
        ELSE '未知' 
    END as status_name,
    create_time 
FROM t_reservation 
ORDER BY create_time DESC;

-- 4. 检查用户数据
SELECT '========== 4. 检查用户数据 ==========' as info;
SELECT id, user_name, real_name, role_id, status FROM t_user;

-- 5. 检查用户角色关系
SELECT '========== 5. 检查用户角色关系 ==========' as info;
SELECT 
    u.id as user_id, 
    u.user_name, 
    u.real_name, 
    r.role_name,
    r.role_key
FROM t_user u
LEFT JOIN t_user_role ur ON u.id = ur.user_id
LEFT JOIN t_role r ON ur.role_id = r.id;

-- 6. 检查预约数据与用户的关联
SELECT '========== 6. 检查预约数据与用户的关联 ==========' as info;
SELECT 
    r.id as reservation_id,
    r.user_id,
    r.user_name as reservation_user_name,
    u.user_name as db_user_name,
    u.real_name as db_real_name,
    CASE WHEN u.id IS NULL THEN '用户不存在' ELSE '用户存在' END as user_status
FROM t_reservation r
LEFT JOIN t_user u ON r.user_id = u.id;

-- 7. 如果预约表为空，插入测试数据
SELECT '========== 7. 检查是否需要插入测试数据 ==========' as info;

-- 先删除旧的测试数据（如果存在）
DELETE FROM t_reservation WHERE id BETWEEN 1 AND 10;

-- 插入新的测试数据
-- 注意：确保用户ID=4和ID=5存在
INSERT INTO t_reservation (
    id, user_id, user_name, resource_type, resource_id, resource_name, 
    dept_id, reservation_date, start_time, end_time, purpose, status, 
    create_by, create_time, update_time
) VALUES
-- 学生王小明的预约（假设用户ID=5）
(1, 5, '王小明', '1', 1, '计算机基础实验室', 1, 
 DATE(NOW() + INTERVAL 1 DAY), 
 DATE_ADD(NOW(), INTERVAL 1 DAY), 
 DATE_ADD(NOW(), INTERVAL 1 DAY + INTERVAL 2 HOUR), 
 '课程实验', '0', '王小明', NOW(), NOW()),

(2, 5, '王小明', '1', 2, '计算机网络实验室', 1, 
 DATE(NOW() + INTERVAL 2 DAY), 
 DATE_ADD(NOW(), INTERVAL 2 DAY), 
 DATE_ADD(NOW(), INTERVAL 2 DAY + INTERVAL 3 HOUR), 
 '网络实验', '1', '王小明', NOW(), NOW()),

(3, 5, '王小明', '2', 1, '台式电脑', 1, 
 DATE(NOW() + INTERVAL 1 DAY), 
 DATE_ADD(NOW(), INTERVAL 1 DAY), 
 DATE_ADD(NOW(), INTERVAL 1 DAY + INTERVAL 4 HOUR), 
 '编程练习', '0', '王小明', NOW(), NOW()),

-- 教师张老师的预约（假设用户ID=4）
(4, 4, '张老师', '1', 1, '计算机基础实验室', 1, 
 DATE(NOW() + INTERVAL 3 DAY), 
 DATE_ADD(NOW(), INTERVAL 3 DAY), 
 DATE_ADD(NOW(), INTERVAL 3 DAY + INTERVAL 2 HOUR), 
 '教学使用', '1', '张老师', NOW(), NOW()),

(5, 4, '张老师', '2', 2, '投影仪', 1, 
 DATE(NOW() + INTERVAL 4 DAY), 
 DATE_ADD(NOW(), INTERVAL 4 DAY), 
 DATE_ADD(NOW(), INTERVAL 4 DAY + INTERVAL 2 HOUR), 
 '教学演示', '0', '张老师', NOW(), NOW());

-- 8. 验证插入结果
SELECT '========== 8. 验证插入后的预约数据 ==========' as info;
SELECT 
    id, 
    user_id, 
    user_name, 
    resource_type, 
    CASE resource_type 
        WHEN '1' THEN '场地' 
        WHEN '2' THEN '设备' 
        ELSE '未知' 
    END as resource_type_name,
    resource_id, 
    resource_name,
    reservation_date,
    start_time, 
    end_time, 
    purpose, 
    CASE status 
        WHEN '0' THEN '待审批' 
        WHEN '1' THEN '已通过' 
        WHEN '2' THEN '已驳回' 
        WHEN '3' THEN '已取消' 
        WHEN '4' THEN '已完成' 
        ELSE '未知' 
    END as status_name,
    create_time 
FROM t_reservation 
ORDER BY create_time DESC;

-- 9. 统计各用户的预约数量
SELECT '========== 9. 各用户预约统计 ==========' as info;
SELECT 
    user_id,
    user_name,
    COUNT(*) as total_count,
    SUM(CASE WHEN status = '0' THEN 1 ELSE 0 END) as pending_count,
    SUM(CASE WHEN status = '1' THEN 1 ELSE 0 END) as approved_count,
    SUM(CASE WHEN resource_type = '1' THEN 1 ELSE 0 END) as lab_count,
    SUM(CASE WHEN resource_type = '2' THEN 1 ELSE 0 END) as equipment_count
FROM t_reservation
GROUP BY user_id, user_name;

-- 10. 检查场地和设备数据是否存在
SELECT '========== 10. 检查场地数据 ==========' as info;
SELECT id, room_name, status FROM t_lab_room LIMIT 5;

SELECT '========== 11. 检查设备数据 ==========' as info;
SELECT id, equip_name, status FROM t_equipment LIMIT 5;

-- 12. 最终确认
SELECT '========== 诊断完成 ==========' as info;
SELECT '如果预约数据已插入，请检查：' as note
UNION ALL
SELECT '1. 前端是否正确调用 /api/reservations/my 接口' as note
UNION ALL
SELECT '2. JWT Token 是否正确传递用户ID' as note
UNION ALL
SELECT '3. 浏览器控制台是否有错误信息' as note
UNION ALL
SELECT '4. 后端日志是否显示查询用户ID' as note;