-- 插入预约测试数据（修正版）
-- 已修复：添加 reservation_date 字段，修正 start_time/end_time 为 TIME 类型

USE lab_resource_db;

-- 清空现有预约数据
DELETE FROM t_reservation WHERE id IN (1, 2, 3, 4, 5, 6);

-- 1. 插入场地预约数据到 t_reservation 表
-- resource_type = '1' 表示场地
INSERT INTO t_reservation (id, user_id, user_name, resource_type, resource_id, resource_name, dept_id, reservation_date, start_time, end_time, purpose, status, create_time, update_time) VALUES
(1, 5, '王小明', '1', 1, '计算机基础实验室', 1, CURDATE() + INTERVAL 1 DAY, '09:00:00', '11:00:00', '课程实验', '0', NOW(), NOW()),
(2, 4, '张老师', '1', 2, '计算机网络实验室', 1, CURDATE() + INTERVAL 2 DAY, '14:00:00', '17:00:00', '教学使用', '1', NOW(), NOW()),
(3, 5, '王小明', '1', 3, '电子技术实验室', 2, CURDATE() + INTERVAL 3 DAY, '09:00:00', '11:00:00', '科研项目', '2', NOW(), NOW());

-- 2. 插入设备预约数据到 t_reservation 表
-- resource_type = '2' 表示设备
INSERT INTO t_reservation (id, user_id, user_name, resource_type, resource_id, resource_name, dept_id, reservation_date, start_time, end_time, purpose, status, create_time, update_time) VALUES
(4, 5, '王小明', '2', 1, '台式电脑', 1, CURDATE() + INTERVAL 1 DAY, '09:00:00', '13:00:00', '编程实验', '1', NOW(), NOW()),
(5, 4, '张老师', '2', 2, '投影仪', 1, CURDATE() + INTERVAL 2 DAY, '14:00:00', '16:00:00', '教学演示', '0', NOW(), NOW()),
(6, 5, '王小明', '2', 3, '路由器', 1, CURDATE() + INTERVAL 4 DAY, '09:00:00', '12:00:00', '网络实验', '3', NOW(), NOW());

-- 查看插入的数据
SELECT '场地和设备预约数据：' as info;
SELECT id, user_id, user_name, resource_type, resource_id, resource_name, reservation_date, start_time, end_time, purpose, status FROM t_reservation;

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
