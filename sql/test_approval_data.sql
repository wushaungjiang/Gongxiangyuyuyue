-- 测试审批管理API返回的数据

-- 1. 查询待审批的预约记录
SELECT 
    id AS reservationId,
    user_id,
    user_name AS userName,
    resource_name AS resourceName,
    start_time AS startTime,
    end_time AS endTime,
    purpose,
    status,
    create_time AS createTime
FROM t_reservation 
WHERE status = '0' AND del_flag = '0'
ORDER BY create_time DESC
LIMIT 10;

-- 2. 查询用户电话
SELECT 
    r.id AS reservationId,
    r.user_name AS userName,
    u.phone
FROM t_reservation r
LEFT JOIN t_user u ON r.user_id = u.id
WHERE r.status = '0' AND r.del_flag = '0'
LIMIT 5;

-- 3. 验证数据完整性
SELECT 
    COUNT(*) AS total_pending,
    COUNT(user_name) AS has_user_name,
    COUNT(resource_name) AS has_resource_name,
    COUNT(start_time) AS has_start_time,
    COUNT(end_time) AS has_end_time,
    COUNT(purpose) AS has_purpose
FROM t_reservation
WHERE status = '0' AND del_flag = '0';
