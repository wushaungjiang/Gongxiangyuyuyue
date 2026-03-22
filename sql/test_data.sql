-- 插入测试数据到违规记录表
INSERT INTO t_violation_record (user_id, user_name, user_type, reservation_id, reservation_type, violation_type, violation_level, description, handler_id, handler_name, penalty_type, penalty_detail, status, create_time, update_time) VALUES
(1, '张三', 'STUDENT', 1, 'VENUE', 'OVERTIME', 'MINOR', '超时使用实验室场地30分钟', 2, '李老师', 'WARNING', '警告一次，提醒注意时间', 'COMPLETED', NOW(), NOW()),
(2, '李四', 'STUDENT', 2, 'EQUIPMENT', 'DAMAGE', 'MODERATE', '使用设备时造成轻微损坏', 2, '李老师', 'WARNING', '警告一次，需赔偿维修费用', 'COMPLETED', NOW(), NOW()),
(3, '王五', 'STUDENT', 3, 'CONSUMABLE', 'OTHER', 'MINOR', '未按规定归还耗材', 2, '李老师', 'WARNING', '警告一次', 'COMPLETED', NOW(), NOW());

-- 插入测试数据到设备报修表
INSERT INTO t_equipment_repair (equipment_id, equipment_name, reporter_id, reporter_name, fault_type, fault_description, urgency_level, status, report_time, create_time, update_time) VALUES
(1, '光学显微镜A001', 2, '李老师', 'HARDWARE', '显微镜调焦旋钮失灵，无法正常调节焦距', 'HIGH', 'PENDING', NOW(), NOW(), NOW()),
(2, '电子天平B002', 3, '王老师', 'SOFTWARE', '显示屏显示异常，数字跳动不稳定', 'NORMAL', 'PENDING', NOW(), NOW(), NOW()),
(3, '离心机C003', 2, '李老师', 'HARDWARE', '离心机运转时噪音过大，疑似轴承损坏', 'URGENT', 'PENDING', NOW(), NOW(), NOW());

-- 插入测试数据到公告表
INSERT INTO t_announcement (title, content, announcement_type, publisher_id, publisher_name, target_type, publish_time, is_published, create_time, update_time) VALUES
('实验室预约系统升级通知', '系统将于本周末进行升级维护，届时预约功能将暂停使用，请提前做好安排。', 'IMPORTANT', 1, '管理员', 'ALL', NOW(), 1, NOW(), NOW()),
('实验室安全须知', '请所有用户在使用实验室前仔细阅读安全须知，确保实验安全。', 'NORMAL', 1, '管理员', 'ALL', NOW(), 1, NOW(), NOW()),
('新设备上线通知', '实验室新进了一批光学显微镜，欢迎预约使用。', 'NORMAL', 2, '李老师', 'ALL', NOW(), 1, NOW(), NOW());

-- 插入测试数据到安全须知确认表
INSERT INTO t_safety_confirm (user_id, user_name, safety_type, confirm_time, expire_time, is_valid, create_time, update_time) VALUES
(1, '张三', 'LAB', NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 1, NOW(), NOW()),
(2, '李四', 'EQUIPMENT', NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 1, NOW(), NOW()),
(3, '王五', 'CHEMICAL', NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 1, NOW(), NOW());