-- =====================================================
-- 耗材预约显示问题完整诊断脚本
-- 创建时间: 2026-03-26
-- 用途: 诊断耗材预约显示"暂无数据"的根本原因
-- =====================================================

USE lab_resource_db;

-- 1. 检查耗材预约表数据
SELECT '========== 1. 耗材预约表数据检查 ==========' AS step;
SELECT COUNT(*) AS total_records FROM t_consumable_reservation;
SELECT * FROM t_consumable_reservation ORDER BY create_time DESC LIMIT 10;

-- 2. 检查用户数据
SELECT '========== 2. 用户数据检查 ==========' AS step;
SELECT id, user_name, real_name, status, del_flag FROM t_user WHERE id IN (SELECT DISTINCT user_id FROM t_consumable_reservation);

-- 3. 检查耗材数据
SELECT '========== 3. 耗材数据检查 ==========' AS step;
SELECT id, consumable_name, stock_quantity, status, del_flag FROM t_consumable WHERE id IN (SELECT DISTINCT consumable_id FROM t_consumable_reservation);

-- 4. 检查用户角色关联
SELECT '========== 4. 用户角色关联检查 ==========' AS step;
SELECT 
    u.id AS user_id,
    u.user_name,
    u.real_name,
    ur.role_id,
    r.role_key,
    r.role_name
FROM t_user u
LEFT JOIN t_user_role ur ON u.id = ur.user_id
LEFT JOIN t_role r ON ur.role_id = r.id
WHERE u.id IN (SELECT DISTINCT user_id FROM t_consumable_reservation);

-- 5. 检查预约状态分布
SELECT '========== 5. 预约状态分布 ==========' AS step;
SELECT 
    status,
    CASE status
        WHEN 0 THEN '待审批'
        WHEN 1 THEN '已通过'
        WHEN 2 THEN '已驳回'
        WHEN 3 THEN '已取消'
        ELSE '未知'
    END AS status_name,
    COUNT(*) AS count
FROM t_consumable_reservation
WHERE del_flag = '0'
GROUP BY status;

-- 6. 检查删除标记
SELECT '========== 6. 删除标记检查 ==========' AS step;
SELECT 
    del_flag,
    CASE del_flag
        WHEN '0' THEN '正常'
        WHEN '1' THEN '已删除'
        ELSE '未知'
    END AS del_flag_name,
    COUNT(*) AS count
FROM t_consumable_reservation
GROUP BY del_flag;

-- 7. 模拟后端查询（检查是否能查到数据）
SELECT '========== 7. 模拟后端查询（user_id=4） ==========' AS step;
SELECT 
    cr.id,
    cr.user_id,
    cr.consumable_id,
    cr.consumable_name,
    cr.quantity,
    cr.status,
    cr.del_flag,
    cr.create_time,
    u.user_name,
    u.real_name
FROM t_consumable_reservation cr
LEFT JOIN t_user u ON cr.user_id = u.id
WHERE cr.user_id = 4 
  AND cr.del_flag = '0'
ORDER BY cr.create_time DESC;

-- 8. 检查是否有其他用户的预约数据
SELECT '========== 8. 所有用户的预约数据 ==========' AS step;
SELECT 
    cr.user_id,
    u.user_name,
    u.real_name,
    COUNT(*) AS reservation_count
FROM t_consumable_reservation cr
LEFT JOIN t_user u ON cr.user_id = u.id
WHERE cr.del_flag = '0'
GROUP BY cr.user_id, u.user_name, u.real_name;

-- 9. 检查数据库表结构
SELECT '========== 9. 表结构检查 ==========' AS step;
DESC t_consumable_reservation;

-- 10. 检查是否有空的必要字段
SELECT '========== 10. 空字段检查 ==========' AS step;
SELECT 
    COUNT(*) AS total,
    SUM(CASE WHEN consumable_name IS NULL OR consumable_name = '' THEN 1 ELSE 0 END) AS null_consumable_name,
    SUM(CASE WHEN user_id IS NULL THEN 1 ELSE 0 END) AS null_user_id,
    SUM(CASE WHEN consumable_id IS NULL THEN 1 ELSE 0 END) AS null_consumable_id,
    SUM(CASE WHEN quantity IS NULL THEN 1 ELSE 0 END) AS null_quantity
FROM t_consumable_reservation;

-- 11. 检查时间字段
SELECT '========== 11. 时间字段检查 ==========' AS step;
SELECT 
    id,
    consumable_name,
    create_time,
    update_time,
    reservation_time,
    return_time
FROM t_consumable_reservation
ORDER BY create_time DESC
LIMIT 5;

-- 12. 检查是否有索引
SELECT '========== 12. 索引检查 ==========' AS step;
SHOW INDEX FROM t_consumable_reservation;

-- 13. 最终诊断结论
SELECT '========== 诊断结论 ==========' AS conclusion;
SELECT 
    '如果以上查询都正常，问题可能在于：' AS note
UNION ALL
SELECT '1. 前端API调用路径错误' AS issue
UNION ALL
SELECT '2. 后端接口返回数据格式不匹配' AS issue
UNION ALL
SELECT '3. 前端数据解析逻辑错误' AS issue
UNION ALL
SELECT '4. 用户登录状态异常（userId获取失败）' AS issue
UNION ALL
SELECT '5. 前端过滤条件错误（如status过滤）' AS issue
UNION ALL
SELECT '6. 跨域或网络请求失败' AS issue;
