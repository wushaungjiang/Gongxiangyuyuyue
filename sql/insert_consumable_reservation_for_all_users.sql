-- =====================================================
-- 为所有用户插入耗材预约测试数据
-- 解决问题：不同用户登录后都能看到耗材预约数据
-- =====================================================

-- 1. 查看当前数据
SELECT '========== 1. 当前耗材预约数据 ==========' AS step;
SELECT 
    cr.id,
    cr.user_id,
    u.user_name,
    u.real_name,
    cr.consumable_name,
    cr.quantity,
    cr.status,
    CASE cr.status
        WHEN '0' THEN '待审批'
        WHEN '1' THEN '已通过'
        WHEN '2' THEN '已驳回'
        ELSE '未知'
    END AS status_text,
    cr.create_time
FROM t_consumable_reservation cr
LEFT JOIN t_user u ON cr.user_id = u.id
ORDER BY cr.create_time DESC;

-- 2. 为管理员（user_id=1）插入测试数据
SELECT '========== 2. 为管理员插入测试数据 ==========' AS step;
INSERT INTO t_consumable_reservation (
    user_id, consumable_id, consumable_name, quantity, status, del_flag, create_time, update_time
) VALUES 
(1, 1, '网线', 20, '0', '0', NOW(), NOW()),
(1, 2, 'RJ45水晶头', 100, '1', '0', NOW(), NOW())
ON DUPLICATE KEY UPDATE update_time = NOW();

-- 3. 为实验室管理员（user_id=3）插入测试数据
SELECT '========== 3. 为实验室管理员插入测试数据 ==========' AS step;
INSERT INTO t_consumable_reservation (
    user_id, consumable_id, consumable_name, quantity, status, del_flag, create_time, update_time
) VALUES 
(3, 1, '网线', 15, '1', '0', NOW(), NOW()),
(3, 3, '键盘', 3, '0', '0', NOW(), NOW())
ON DUPLICATE KEY UPDATE update_time = NOW();

-- 4. 为学生王小明（user_id=5）插入测试数据
SELECT '========== 4. 为学生王小明插入测试数据 ==========' AS step;
INSERT INTO t_consumable_reservation (
    user_id, consumable_id, consumable_name, quantity, status, del_flag, create_time, update_time
) VALUES 
(5, 2, 'RJ45水晶头', 30, '0', '0', NOW(), NOW()),
(5, 1, '网线', 5, '2', '0', NOW(), NOW())
ON DUPLICATE KEY UPDATE update_time = NOW();

-- 5. 为用户Test（user_id=6）插入测试数据
SELECT '========== 5. 为用户Test插入测试数据 ==========' AS step;
INSERT INTO t_consumable_reservation (
    user_id, consumable_id, consumable_name, quantity, status, del_flag, create_time, update_time
) VALUES 
(6, 3, '键盘', 2, '1', '0', NOW(), NOW())
ON DUPLICATE KEY UPDATE update_time = NOW();

-- 6. 为用户test001（user_id=7）插入测试数据
SELECT '========== 6. 为用户test001插入测试数据 ==========' AS step;
INSERT INTO t_consumable_reservation (
    user_id, consumable_id, consumable_name, quantity, status, del_flag, create_time, update_time
) VALUES 
(7, 1, '网线', 8, '0', '0', NOW(), NOW())
ON DUPLICATE KEY UPDATE update_time = NOW();

-- 7. 验证插入结果
SELECT '========== 7. 验证插入结果 ==========' AS step;
SELECT 
    u.id AS user_id,
    u.user_name,
    u.real_name,
    COUNT(cr.id) AS reservation_count
FROM t_user u
LEFT JOIN t_consumable_reservation cr ON u.id = cr.user_id
WHERE u.id IN (1, 3, 4, 5, 6, 7)
GROUP BY u.id, u.user_name, u.real_name
ORDER BY u.id;

-- 8. 显示所有耗材预约数据
SELECT '========== 8. 所有耗材预约数据 ==========' AS step;
SELECT 
    cr.id,
    cr.user_id,
    u.user_name,
    u.real_name,
    cr.consumable_id,
    cr.consumable_name,
    cr.quantity,
    cr.status,
    CASE cr.status
        WHEN '0' THEN '待审批'
        WHEN '1' THEN '已通过'
        WHEN '2' THEN '已驳回'
        ELSE '未知'
    END AS status_text,
    cr.del_flag,
    cr.create_time
FROM t_consumable_reservation cr
LEFT JOIN t_user u ON cr.user_id = u.id
ORDER BY cr.user_id, cr.create_time DESC;

-- 9. 统计信息
SELECT '========== 9. 统计信息 ==========' AS step;
SELECT 
    '总记录数' AS type,
    COUNT(*) AS count
FROM t_consumable_reservation
UNION ALL
SELECT 
    '待审批记录数' AS type,
    COUNT(*) AS count
FROM t_consumable_reservation
WHERE status = '0'
UNION ALL
SELECT 
    '已通过记录数' AS type,
    COUNT(*) AS count
FROM t_consumable_reservation
WHERE status = '1'
UNION ALL
SELECT 
    '已驳回记录数' AS type,
    COUNT(*) AS count
FROM t_consumable_reservation
WHERE status = '2';

SELECT '========== 数据插入完成 ==========' AS step;
SELECT '现在可以使用任意用户登录查看耗材预约数据' AS message;
SELECT '每个用户至少有1-2条预约记录' AS note;