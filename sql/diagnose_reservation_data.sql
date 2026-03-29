-- ========================================
-- 预约管理模块数据诊断脚本
-- ========================================

-- 1. 检查 t_reservation 表是否存在
SELECT 
    TABLE_NAME,
    TABLE_ROWS,
    CREATE_TIME,
    UPDATE_TIME
FROM information_schema.TABLES 
WHERE TABLE_SCHEMA = DATABASE() 
AND TABLE_NAME = 't_reservation';

-- 2. 查看预约表中的所有数据
SELECT 
    id,
    user_id,
    user_name,
    resource_type,
    resource_id,
    resource_name,
    dept_id,
    start_time,
    end_time,
    purpose,
    status,
    create_by,
    create_time,
    update_time,
    remark
FROM t_reservation
ORDER BY create_time DESC
LIMIT 20;

-- 3. 统计各状态的预约数量
SELECT 
    status,
    CASE status
        WHEN '0' THEN '待审批'
        WHEN '1' THEN '已通过'
        WHEN '2' THEN '已驳回'
        WHEN '3' THEN '已取消'
        WHEN '4' THEN '已完成'
        WHEN '5' THEN '已超时'
        ELSE '未知'
    END AS status_name,
    COUNT(*) AS count
FROM t_reservation
GROUP BY status
ORDER BY status;

-- 4. 统计各资源类型的预约数量
SELECT 
    resource_type,
    CASE resource_type
        WHEN '1' THEN '场地'
        WHEN '2' THEN '设备'
        ELSE '未知'
    END AS resource_type_name,
    COUNT(*) AS count
FROM t_reservation
GROUP BY resource_type
ORDER BY resource_type;

-- 5. 检查用户表中的用户数据
SELECT 
    id,
    user_name,
    real_name,
    dept_id,
    status,
    create_time
FROM t_user
WHERE status = '1'  -- 正常状态的用户
ORDER BY create_time DESC
LIMIT 10;

-- 6. 检查当前登录用户是否有预约数据（需要替换 YOUR_USER_ID 为实际用户ID）
-- SELECT 
--     r.*,
--     u.user_name,
--     u.real_name
-- FROM t_reservation r
-- LEFT JOIN t_user u ON r.user_id = u.id
-- WHERE r.user_id = YOUR_USER_ID
-- ORDER BY r.create_time DESC;

-- 7. 检查场地资源数据
SELECT 
    id,
    room_name,
    dept_id,
    status,
    is_cross_dept
FROM t_lab_room
WHERE status = '1'  -- 可用状态
ORDER BY create_time DESC
LIMIT 10;

-- 8. 检查设备资源数据
SELECT 
    id,
    equip_name,
    dept_id,
    status,
    is_cross_dept
FROM t_equipment
WHERE status = '1'  -- 可用状态
ORDER BY create_time DESC
LIMIT 10;

-- 9. 检查预约表字段是否完整
SHOW COLUMNS FROM t_reservation;

-- 10. 如果预约表为空，插入测试数据
-- INSERT INTO t_reservation (
--     user_id, user_name, resource_type, resource_id, resource_name,
--     dept_id, start_time, end_time, purpose, status, create_by, create_time, update_time
-- ) VALUES (
--     1,  -- 替换为实际用户ID
--     '测试用户',
--     '1',  -- 场地
--     1,  -- 替换为实际场地ID
--     '测试实验室',
--     1,  -- 替换为实际院系ID
--     DATE_ADD(NOW(), INTERVAL 1 DAY),
--     DATE_ADD(NOW(), INTERVAL 1 DAY) + INTERVAL 2 HOUR,
--     '测试预约用途',
--     '0',  -- 待审批
--     'admin',
--     NOW(),
--     NOW()
-- );
