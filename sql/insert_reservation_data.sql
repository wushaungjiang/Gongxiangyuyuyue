-- 插入预约测试数据
USE lab_resource_db;

-- 插入场地预约数据
INSERT INTO t_reservation (id, user_id, user_name, resource_type, resource_id, resource_name, dept_id, start_time, end_time, purpose, status, create_time, update_time) VALUES
(1, 5, '王小明', '1', 1, '计算机基础实验室', 1, DATE_ADD(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 1 DAY + INTERVAL 2 HOUR), '课程实验', '0', NOW(), NOW()),
(2, 4, '张老师', '1', 2, '计算机网络实验室', 1, DATE_ADD(NOW(), INTERVAL 2 DAY), DATE_ADD(NOW(), INTERVAL 2 DAY + INTERVAL 3 HOUR), '教学使用', '1', NOW(), NOW()),
(3, 5, '王小明', '1', 3, '电子技术实验室', 2, DATE_ADD(NOW(), INTERVAL 3 DAY), DATE_ADD(NOW(), INTERVAL 3 DAY + INTERVAL 2 HOUR), '科研项目', '0', NOW(), NOW());

-- 插入设备预约数据
INSERT INTO t_reservation (id, user_id, user_name, resource_type, resource_id, resource_name, dept_id, start_time, end_time, purpose, status, create_time, update_time) VALUES
(4, 5, '王小明', '2', 1, '台式电脑', 1, DATE_ADD(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 1 DAY + INTERVAL 4 HOUR), '编程实验', '1', NOW(), NOW()),
(5, 4, '张老师', '2', 2, '投影仪', 1, DATE_ADD(NOW(), INTERVAL 2 DAY), DATE_ADD(NOW(), INTERVAL 2 DAY + INTERVAL 2 HOUR), '教学演示', '0', NOW(), NOW()),
(6, 5, '王小明', '2', 3, '路由器', 1, DATE_ADD(NOW(), INTERVAL 4 DAY), DATE_ADD(NOW(), INTERVAL 4 DAY + INTERVAL 3 HOUR), '网络实验', '0', NOW(), NOW());

-- 插入耗材预约数据
INSERT INTO t_reservation (id, user_id, user_name, resource_type, resource_id, resource_name, dept_id, quantity, purpose, status, create_time, update_time) VALUES
(7, 5, '王小明', '3', 1, '网线', 1, 50, '网络布线实验', '1', NOW(), NOW()),
(8, 4, '张老师', '3', 2, 'RJ45水晶头', 1, 20, '网络实验', '0', NOW(), NOW()),
(9, 5, '王小明', '3', 3, '键盘', 1, 5, '更换损坏键盘', '0', NOW(), NOW());

-- 查看插入的数据
SELECT * FROM t_reservation;
