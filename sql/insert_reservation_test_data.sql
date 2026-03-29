-- 插入预约测试数据
-- 执行此脚本前，请确保已经执行了 fix_consumable_reservation_fields.sql 修复耗材预约表字段名

USE lab_resource_db;

-- 1. 插入场地预约数据到 t_reservation 表
-- resource_type = '1' 表示场地
INSERT INTO t_reservation (id, user_id, user_name, resource_type, resource_id, resource_name, dept_id, reservation_date, start_time, end_time, purpose, status, create_by, create_time, update_time) VALUES
(1, 5, '王小明', '1', 1, '计算机基础实验室', 1, DATE(NOW() + INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 1 DAY + INTERVAL 2 HOUR), '课程实验', '0', '王小明', NOW(), NOW()),
(2, 4, '张老师', '1', 2, '计算机网络实验室', 1, DATE(NOW() + INTERVAL 2 DAY), DATE_ADD(NOW(), INTERVAL 2 DAY), DATE_ADD(NOW(), INTERVAL 2 DAY + INTERVAL 3 HOUR), '教学使用', '1', '张老师', NOW(), NOW()),
(3, 5, '王小明', '1', 3, '电子技术实验室', 2, DATE(NOW() + INTERVAL 3 DAY), DATE_ADD(NOW(), INTERVAL 3 DAY), DATE_ADD(NOW(), INTERVAL 3 DAY + INTERVAL 2 HOUR), '科研项目', '2', '王小明', NOW(), NOW());

-- 2. 插入设备预约数据到 t_reservation 表
-- resource_type = '2' 表示设备
INSERT INTO t_reservation (id, user_id, user_name, resource_type, resource_id, resource_name, dept_id, reservation_date, start_time, end_time, purpose, status, create_by, create_time, update_time) VALUES
(4, 5, '王小明', '2', 1, '台式电脑', 1, DATE(NOW() + INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 1 DAY + INTERVAL 4 HOUR), '编程实验', '1', '王小明', NOW(), NOW()),
(5, 4, '张老师', '2', 2, '投影仪', 1, DATE(NOW() + INTERVAL 2 DAY), DATE_ADD(NOW(), INTERVAL 2 DAY), DATE_ADD(NOW(), INTERVAL 2 DAY + INTERVAL 2 HOUR), '教学演示', '0', '张老师', NOW(), NOW()),
(6, 5, '王小明', '2', 3, '路由器', 1, DATE(NOW() + INTERVAL 4 DAY), DATE_ADD(NOW(), INTERVAL 4 DAY), DATE_ADD(NOW(), INTERVAL 4 DAY + INTERVAL 3 HOUR), '网络实验', '3', '王小明', NOW(), NOW());

-- 3. 插入耗材预约数据到 t_consumable_reservation 表
INSERT INTO t_consumable_reservation (id, user_id, user_name, consumable_id, consumable_name, quantity, dept_id, purpose, status, expected_use_time, create_time, update_time) VALUES
(1, 5, '王小明', 1, '网线', 50, 1, '网络布线实验', '0', DATE_ADD(NOW(), INTERVAL 1 DAY), NOW(), NOW()),
(2, 4, '张老师', 2, 'RJ45水晶头', 20, 1, '网络实验', '1', DATE_ADD(NOW(), INTERVAL 2 DAY), NOW(), NOW()),
(3, 5, '王小明', 3, '键盘', 5, 1, '更换损坏键盘', '2', DATE_ADD(NOW(), INTERVAL 3 DAY), NOW(), NOW()),
(4, 5, '王小明', 1, '网线', 30, 1, '网络实验', '3', DATE_ADD(NOW(), INTERVAL 4 DAY), NOW(), NOW());

-- 查看插入的数据
SELECT '场地和设备预约数据：' as info;
SELECT * FROM t_reservation;

SELECT '耗材预约数据：' as info;
SELECT * FROM t_consumable_reservation;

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