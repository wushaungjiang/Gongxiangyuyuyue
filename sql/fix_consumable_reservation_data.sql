-- ==========================================
-- 耗材预约数据修复脚本
-- ==========================================
-- 问题：耗材预约页面显示"暂无数据"
-- 原因：t_consumable_reservation 表数据为空
-- 解决：插入测试数据
-- ==========================================

USE `lab_resource_db`;

-- 1. 检查耗材预约表是否存在
SELECT '========== 1. 检查耗材预约表是否存在 ==========' AS info;
SELECT COUNT(*) as table_exists 
FROM INFORMATION_SCHEMA.TABLES 
WHERE TABLE_SCHEMA = DATABASE() 
AND TABLE_NAME = 't_consumable_reservation';

-- 2. 查看耗材预约表结构
SELECT '========== 2. 耗材预约表结构 ==========' AS info;
DESCRIBE t_consumable_reservation;

-- 3. 检查耗材预约数据量
SELECT '========== 3. 检查耗材预约数据量 ==========' AS info;
SELECT COUNT(*) as total_count FROM t_consumable_reservation;
SELECT COUNT(*) as valid_count FROM t_consumable_reservation WHERE del_flag = '0' OR del_flag IS NULL;

-- 4. 检查耗材数据
SELECT '========== 4. 检查耗材数据 ==========' AS info;
SELECT id, consumable_name, stock_quantity, status 
FROM t_consumable 
WHERE del_flag = '0' OR del_flag IS NULL
LIMIT 10;

-- 5. 检查用户数据
SELECT '========== 5. 检查用户数据 ==========' AS info;
SELECT id, user_name, real_name 
FROM t_user 
WHERE del_flag = '0' OR del_flag IS NULL
LIMIT 10;

-- 6. 如果数据为空，插入测试数据
SELECT '========== 6. 插入测试数据（如果为空） ==========' AS info;

-- 创建临时表存储测试数据
CREATE TEMPORARY TABLE IF NOT EXISTS temp_consumable_reservation_data (
    consumable_id BIGINT,
    consumable_name VARCHAR(100),
    user_id BIGINT,
    user_name VARCHAR(50),
    quantity INT,
    purpose VARCHAR(500),
    expected_use_time DATETIME,
    status VARCHAR(1)
);

-- 清空临时表
TRUNCATE TABLE temp_consumable_reservation_data;

-- 插入测试数据到临时表
INSERT INTO temp_consumable_reservation_data VALUES
(1, '网线', 4, 'T2024001', 10, '实验室网络布线', DATE_ADD(NOW(), INTERVAL 1 DAY), '0'),
(2, 'RJ45水晶头', 4, 'T2024001', 50, '网络维修', DATE_ADD(NOW(), INTERVAL 2 DAY), '1'),
(3, '键盘', 4, 'T2024001', 5, '计算机实验室更换', DATE_ADD(NOW(), INTERVAL 3 DAY), '2');

-- 检查是否需要插入数据
SET @reservation_count = (SELECT COUNT(*) FROM t_consumable_reservation WHERE del_flag = '0' OR del_flag IS NULL);

-- 如果数据为空，插入测试数据
INSERT INTO t_consumable_reservation (
    consumable_id, consumable_name, user_id, user_name, 
    quantity, purpose, expected_use_time, status,
    create_by, create_time, update_time, del_flag
)
SELECT 
    consumable_id, consumable_name, user_id, user_name,
    quantity, purpose, expected_use_time, status,
    'admin', NOW(), NOW(), '0'
FROM temp_consumable_reservation_data
WHERE @reservation_count = 0;

-- 清理临时表
DROP TEMPORARY TABLE IF EXISTS temp_consumable_reservation_data;

-- 7. 验证插入结果
SELECT '========== 7. 验证插入结果 ==========' AS info;
SELECT 
    id,
    consumable_name,
    user_name,
    quantity,
    status,
    CASE status
        WHEN '0' THEN '待审批'
        WHEN '1' THEN '已通过'
        WHEN '2' THEN '已驳回'
        WHEN '3' THEN '已取消'
        WHEN '4' THEN '已完成'
        ELSE '未知'
    END as status_name,
    expected_use_time,
    create_time
FROM t_consumable_reservation
WHERE del_flag = '0' OR del_flag IS NULL
ORDER BY create_time DESC;

-- 8. 统计各状态数量
SELECT '========== 8. 统计各状态数量 ==========' AS info;
SELECT 
    status,
    CASE status
        WHEN '0' THEN '待审批'
        WHEN '1' THEN '已通过'
        WHEN '2' THEN '已驳回'
        WHEN '3' THEN '已取消'
        WHEN '4' THEN '已完成'
        ELSE '未知'
    END as status_name,
    COUNT(*) as count
FROM t_consumable_reservation
WHERE del_flag = '0' OR del_flag IS NULL
GROUP BY status
ORDER BY status;

-- ==========================================
-- 诊断信息
-- ==========================================
SELECT '========== 诊断完成 ==========' AS info;
SELECT '如果数据已成功插入，请刷新前端页面查看耗材预约列表' AS note;
SELECT '如果仍然显示"暂无数据"，请检查：' AS note;
SELECT '1. 前端API接口是否正确调用' AS step1;
SELECT '2. 后端服务是否正常运行' AS step2;
SELECT '3. 用户ID是否匹配（当前测试数据user_id=4）' AS step3;
SELECT '4. 查看浏览器控制台是否有错误信息' AS step4;
