-- 检查预约数据
-- 执行此脚本检查数据库中的预约数据是否正确

USE lab_resource_db;

-- 1. 检查用户数据
SELECT '用户数据：' as info;
SELECT id, user_name, real_name, status FROM t_user WHERE id IN (4, 5);

-- 2. 检查场地和设备预约数据
SELECT '场地和设备预约数据：' as info;
SELECT id, user_id, user_name, resource_type, resource_id, resource_name, reservation_date, start_time, end_time, purpose, status 
FROM t_reservation 
ORDER BY id;

-- 3. 检查耗材预约数据
SELECT '耗材预约数据：' as info;
SELECT id, user_id, user_name, consumable_id, consumable_name, quantity, purpose, status, expected_use_time 
FROM t_consumable_reservation 
ORDER BY id;

-- 4. 检查预约数据统计
SELECT '预约数据统计：' as info;
SELECT 
    user_id,
    user_name,
    resource_type,
    COUNT(*) as count,
    GROUP_CONCAT(DISTINCT status) as statuses
FROM t_reservation
GROUP BY user_id, user_name, resource_type;

-- 5. 检查耗材预约数据统计
SELECT '耗材预约数据统计：' as info;
SELECT 
    user_id,
    user_name,
    COUNT(*) as count,
    GROUP_CONCAT(DISTINCT status) as statuses
FROM t_consumable_reservation
GROUP BY user_id, user_name;

-- 说明：
-- 用户ID说明：
--   4: 张老师 (T2024001)
--   5: 王小明 (S2024001)
--
-- 预约状态说明：
--   0: 待审批
--   1: 已通过
--   2: 已驳回
--   3: 已取消
--   4: 已完成
--   5: 超时
--
-- 资源类型说明：
--   1: 场地
--   2: 设备
--   3: 耗材
