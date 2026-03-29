-- 测试审批管理查询
-- 查询待审批的预约记录，包含所有需要的字段

SELECT 
    r.id AS reservationId,
    r.resource_name AS resourceName,
    r.user_name AS userName,
    r.start_time AS startTime,
    r.end_time AS endTime,
    r.purpose,
    u.phone,
    r.status,
    r.create_time AS createTime
FROM t_reservation r
LEFT JOIN t_user u ON r.user_id = u.id
WHERE r.status = '0' AND r.del_flag = '0'
ORDER BY r.create_time DESC
LIMIT 10;