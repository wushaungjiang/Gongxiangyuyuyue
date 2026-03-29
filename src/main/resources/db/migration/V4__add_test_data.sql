-- V4: 添加测试数据
-- 此脚本为使用记录、违规记录和设备报修添加测试数据

-- 1. 插入使用记录测试数据
-- 注意：resource_type 字段在数据库中是 CHAR(1) 类型，值为 '1' 表示场地，'2' 表示设备
-- 先检查是否已有数据，避免重复插入
INSERT INTO t_usage_record (user_id, user_name, resource_type, resource_id, resource_name, start_time, end_time, usage_content, create_time, update_time)
SELECT 1, '张三', '1', 1, '化学实验室A101', '2024-01-15 09:00:00', '2024-01-15 12:00:00', '化学实验课程使用', NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM t_usage_record WHERE user_id = 1 AND resource_id = 1);

INSERT INTO t_usage_record (user_id, user_name, resource_type, resource_id, resource_name, start_time, end_time, usage_content, create_time, update_time)
SELECT 2, '李四', '2', 1, '显微镜A001', '2024-01-16 14:00:00', '2024-01-16 17:00:00', '生物学实验使用', NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM t_usage_record WHERE user_id = 2 AND resource_id = 1 AND resource_type = '2');

INSERT INTO t_usage_record (user_id, user_name, resource_type, resource_id, resource_name, start_time, end_time, usage_content, create_time, update_time)
SELECT 3, '王五', '1', 2, '物理实验室B202', '2024-01-17 10:00:00', '2024-01-17 13:00:00', '物理实验课程使用', NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM t_usage_record WHERE user_id = 3 AND resource_id = 2);

INSERT INTO t_usage_record (user_id, user_name, resource_type, resource_id, resource_name, start_time, end_time, usage_content, create_time, update_time)
SELECT 1, '张三', '2', 2, '离心机B002', '2024-01-18 08:00:00', '2024-01-18 10:00:00', '样品分离实验', NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM t_usage_record WHERE user_id = 1 AND resource_id = 2 AND resource_type = '2');

INSERT INTO t_usage_record (user_id, user_name, resource_type, resource_id, resource_name, start_time, end_time, usage_content, create_time, update_time)
SELECT 4, '赵六', '1', 3, '计算机实验室C303', '2024-01-19 13:00:00', '2024-01-19 16:00:00', '编程课程上机练习', NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM t_usage_record WHERE user_id = 4 AND resource_id = 3);

-- 2. 插入违规记录测试数据
-- 注意：根据ViolationRecordDO实体，表结构包含以下字段
-- 状态：PENDING-待处理，RESOLVED-已处理
INSERT INTO t_violation_record (user_id, user_name, resource_type, resource_id, resource_name, violation_type, violation_desc, penalty_type, penalty_days, penalty_score, status, create_time, update_time, del_flag)
SELECT 1, '张三', 'lab', 1, '化学实验室A101', 'damage', '使用设备时操作不当导致设备损坏', 'warning', 0, 5, 'PENDING', NOW(), NOW(), '0'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM t_violation_record WHERE user_id = 1 AND violation_type = 'damage');

INSERT INTO t_violation_record (user_id, user_name, resource_type, resource_id, resource_name, violation_type, violation_desc, penalty_type, penalty_days, penalty_score, status, create_time, update_time, del_flag)
SELECT 2, '李四', 'equipment', 1, '显微镜A001', 'late_return', '超过预约时间2小时未归还设备', 'ban', 7, 10, 'RESOLVED', NOW(), NOW(), '0'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM t_violation_record WHERE user_id = 2 AND violation_type = 'late_return');

INSERT INTO t_violation_record (user_id, user_name, resource_type, resource_id, resource_name, violation_type, violation_desc, penalty_type, penalty_days, penalty_score, status, create_time, update_time, del_flag)
SELECT 3, '王五', 'lab', 2, '物理实验室B202', 'safety', '未按规定穿戴实验防护装备', 'warning', 0, 3, 'PENDING', NOW(), NOW(), '0'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM t_violation_record WHERE user_id = 3 AND violation_type = 'safety');

INSERT INTO t_violation_record (user_id, user_name, resource_type, resource_id, resource_name, violation_type, violation_desc, penalty_type, penalty_days, penalty_score, status, create_time, update_time, del_flag)
SELECT 4, '赵六', 'equipment', 3, 'PCR仪C003', 'misuse', '未经授权私自使用设备', 'ban', 14, 20, 'RESOLVED', NOW(), NOW(), '0'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM t_violation_record WHERE user_id = 4 AND violation_type = 'misuse');

INSERT INTO t_violation_record (user_id, user_name, resource_type, resource_id, resource_name, violation_type, violation_desc, penalty_type, penalty_days, penalty_score, status, create_time, update_time, del_flag)
SELECT 5, '孙七', 'lab', 1, '化学实验室A101', 'other', '浪费实验材料', 'score', 0, 5, 'PENDING', NOW(), NOW(), '0'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM t_violation_record WHERE user_id = 5 AND violation_type = 'other');

-- 3. 插入设备报修测试数据
-- 注意：字段名使用下划线命名（数据库）而非驼峰（Java实体）
-- 状态值：0-待处理，1-处理中，2-已完成，3-已关闭
-- 故障类型：1-硬件故障，2-软件故障，3-网络故障，4-其他
-- 紧急程度：1-一般，2-紧急，3-非常紧急
INSERT INTO t_equipment_repair (equipment_id, equipment_name, reporter_id, reporter_name, fault_type, fault_desc, urgency, status, create_time, update_time, del_flag)
SELECT 1, '显微镜A001', 1, '张三', '1', '显微镜镜头模糊，无法正常对焦', '2', '0', NOW(), NOW(), '0'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM t_equipment_repair WHERE equipment_id = 1 AND reporter_id = 1);

INSERT INTO t_equipment_repair (equipment_id, equipment_name, reporter_id, reporter_name, fault_type, fault_desc, urgency, status, create_time, update_time, del_flag)
SELECT 2, '离心机B002', 2, '李四', '1', '离心机运转时有异常噪音', '3', '1', NOW(), NOW(), '0'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM t_equipment_repair WHERE equipment_id = 2 AND reporter_id = 2);

INSERT INTO t_equipment_repair (equipment_id, equipment_name, reporter_id, reporter_name, fault_type, fault_desc, urgency, status, handler_id, handler_name, handle_time, handle_result, create_time, update_time, del_flag)
SELECT 3, 'PCR仪C003', 3, '王五', '2', '控制软件无法正常启动', '1', '2', 10, '管理员', NOW(), '重新安装软件后恢复正常', NOW(), NOW(), '0'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM t_equipment_repair WHERE equipment_id = 3 AND reporter_id = 3);

INSERT INTO t_equipment_repair (equipment_id, equipment_name, reporter_id, reporter_name, fault_type, fault_desc, urgency, status, create_time, update_time, del_flag)
SELECT 4, '光谱仪D004', 4, '赵六', '3', '无法连接到数据采集系统', '2', '0', NOW(), NOW(), '0'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM t_equipment_repair WHERE equipment_id = 4 AND reporter_id = 4);

INSERT INTO t_equipment_repair (equipment_id, equipment_name, reporter_id, reporter_name, fault_type, fault_desc, urgency, status, create_time, update_time, del_flag)
SELECT 5, '培养箱E005', 5, '孙七', '1', '温度控制不稳定', '3', '1', NOW(), NOW(), '0'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM t_equipment_repair WHERE equipment_id = 5 AND reporter_id = 5);

INSERT INTO t_equipment_repair (equipment_id, equipment_name, reporter_id, reporter_name, fault_type, fault_desc, urgency, status, handler_id, handler_name, handle_time, handle_result, create_time, update_time, del_flag)
SELECT 6, '天平F006', 1, '张三', '4', '校准偏差', '1', '2', 10, '管理员', NOW(), '已重新校准', NOW(), NOW(), '0'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM t_equipment_repair WHERE equipment_id = 6 AND reporter_id = 1);
