-- 插入测试预约数据
USE lab_resource_db;

-- 插入多条预约记录
INSERT INTO t_reservation (user_id, user_name, resource_type, resource_id, resource_name, start_time, end_time, purpose, status, create_time, update_time) VALUES
(5, 'S2024001', '1', 1, '计算机基础实验室', NOW(), DATE_ADD(NOW(), INTERVAL 2 HOUR), '课程实验', '0', NOW(), NOW()),
(4, 'T2024001', '1', 2, '物理实验室', NOW(), DATE_ADD(NOW(), INTERVAL 3 HOUR), '教学活动', '1', NOW(), NOW()),
(5, 'S2024001', '2', 1, '光学显微镜', NOW(), DATE_ADD(NOW(), INTERVAL 4 HOUR), '科研实验', '0', NOW(), NOW()),
(3, 'labmanager', '1', 3, '化学实验室', NOW(), DATE_ADD(NOW(), INTERVAL 5 HOUR), '实验室管理', '2', NOW(), NOW());

-- 查询插入结果
SELECT COUNT(*) as total_reservations FROM t_reservation;
SELECT * FROM t_reservation;
