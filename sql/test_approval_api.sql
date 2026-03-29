-- 测试审批管理API数据
-- 检查待审批的预约记录是否有完整数据

-- 1. 查看所有待审批的预约记录
SELECT 
    id AS reservation_id,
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
WHERE status = '0' AND del_flag = '0'
ORDER BY create_time DESC;

-- 2. 检查用户表中是否有电话号码
SELECT 
    u.id AS user_id,
    u.username,
    u.name,
    u.phone,
    r.id AS reservation_id,
    r.resource_name
FROM t_user u
LEFT JOIN t_reservation r ON u.id = r.user_id
WHERE r.status = '0' AND r.del_flag = '0';

-- 3. 验证数据完整性
SELECT 
    '总记录数' AS metric,
    COUNT(*) AS value
FROM t_reservation
WHERE status = '0' AND del_flag = '0'
UNION ALL
SELECT 
    '有resource_name的记录数' AS metric,
    COUNT(*) AS value
FROM t_reservation
WHERE status = '0' AND del_flag = '0' AND resource_name IS NOT NULL AND resource_name != ''
UNION ALL
SELECT 
    '有user_name的记录数' AS metric,
    COUNT(*) AS value
FROM t_reservation
WHERE status = '0' AND del_flag = '0' AND user_name IS NOT NULL AND user_name != ''
UNION ALL
SELECT 
    '有start_time的记录数' AS metric,
    COUNT(*) AS value
FROM t_reservation
WHERE status = '0' AND del_flag = '0' AND start_time IS NOT NULL
UNION ALL
SELECT 
    '有end_time的记录数' AS metric,
    COUNT(*) AS value
FROM t_reservation
WHERE status = '0' AND del_flag = '0' AND end_time IS NOT NULL;
