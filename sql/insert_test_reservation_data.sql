-- ========================================
-- 插入测试预约数据脚本
-- ========================================
-- 使用前请先执行诊断脚本查看实际的用户ID、资源ID等

-- 1. 首先查看可用的用户ID
SELECT id, user_name, real_name, dept_id FROM t_user WHERE status = '1' LIMIT 5;

-- 2. 查看可用的场地资源
SELECT id, room_name, dept_id FROM t_lab_room WHERE status = '1' LIMIT 5;

-- 3. 查看可用的设备资源
SELECT id, equip_name, dept_id FROM t_equipment WHERE status = '1' LIMIT 5;

-- ========================================
-- 插入测试预约数据（请根据实际查询结果替换ID）
-- ========================================

-- 假设用户ID为1，场地ID为1，设备ID为1
-- 请根据实际情况修改以下ID

-- 插入场地预约测试数据
INSERT INTO t_reservation (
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
    update_time
) VALUES (
    1,  -- 替换为实际用户ID
    '测试用户',  -- 替换为实际用户名
    '1',  -- 资源类型：场地
    1,  -- 替换为实际场地ID
    '测试实验室',  -- 替换为实际场地名称
    1,  -- 替换为实际院系ID
    DATE_ADD(NOW(), INTERVAL 1 DAY),
    DATE_ADD(DATE_ADD(NOW(), INTERVAL 1 DAY), INTERVAL 2 HOUR),
    '测试预约用途',
    '0',  -- 待审批
    'admin',
    NOW(),
    NOW()
);

-- 插入设备预约测试数据
INSERT INTO t_reservation (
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
    update_time
) VALUES (
    1,  -- 替换为实际用户ID
    '测试用户',  -- 替换为实际用户名
    '2',  -- 资源类型：设备
    1,  -- 替换为实际设备ID
    '测试设备',  -- 替换为实际设备名称
    1,  -- 替换为实际院系ID
    DATE_ADD(NOW(), INTERVAL 2 DAY),
    DATE_ADD(DATE_ADD(NOW(), INTERVAL 2 DAY), INTERVAL 3 HOUR),
    '设备测试预约',
    '1',  -- 已通过
    'admin',
    NOW(),
    NOW()
);

-- 插入更多测试数据（不同状态）
INSERT INTO t_reservation (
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
    update_time
) VALUES (
    1,  -- 替换为实际用户ID
    '测试用户',  -- 替换为实际用户名
    '1',  -- 资源类型：场地
    1,  -- 替换为实际场地ID
    '测试实验室',  -- 替换为实际场地名称
    1,  -- 替换为实际院系ID
    DATE_ADD(NOW(), INTERVAL 3 DAY),
    DATE_ADD(DATE_ADD(NOW(), INTERVAL 3 DAY), INTERVAL 2 HOUR),
    '已完成的预约',
    '4',  -- 已完成
    'admin',
    NOW(),
    NOW()
);

-- 验证插入结果
SELECT 
    id,
    user_id,
    user_name,
    resource_type,
    resource_id,
    resource_name,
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
    create_time
FROM t_reservation
ORDER BY create_time DESC
LIMIT 10;