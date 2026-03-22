-- 实验室资源共享预约系统数据库迁移脚本
-- 执行前请备份数据库

-- 1. 场地开放时间设置表
CREATE TABLE IF NOT EXISTS `lab_room_schedule` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `lab_room_id` bigint NOT NULL COMMENT '场地ID',
  `day_of_week` int NOT NULL COMMENT '星期几（1-7）',
  `open_time` time NOT NULL COMMENT '开放时间',
  `close_time` time NOT NULL COMMENT '关闭时间',
  `is_available` tinyint(1) DEFAULT 1 COMMENT '是否可用',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_lab_room_id` (`lab_room_id`),
  UNIQUE KEY `uk_lab_room_day` (`lab_room_id`, `day_of_week`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='场地开放时间设置表';

-- 2. 超时提醒表
CREATE TABLE IF NOT EXISTS `overtime_reminder` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `reservation_id` bigint NOT NULL COMMENT '预约ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `resource_type` varchar(20) NOT NULL COMMENT '资源类型（LAB_ROOM/EQUIPMENT/CONSUMABLE）',
  `resource_id` bigint NOT NULL COMMENT '资源ID',
  `resource_name` varchar(100) NOT NULL COMMENT '资源名称',
  `reminder_type` varchar(20) NOT NULL COMMENT '提醒类型（BEFORE_EXPIRE/OVERTIME）',
  `reminder_time` datetime NOT NULL COMMENT '提醒时间',
  `message` text COMMENT '提醒消息',
  `is_read` tinyint(1) DEFAULT 0 COMMENT '是否已读',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_reservation_id` (`reservation_id`),
  KEY `idx_is_read` (`is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='超时提醒表';

-- 3. 安全须知表
CREATE TABLE IF NOT EXISTS `safety_knowledge` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title` varchar(200) NOT NULL COMMENT '标题',
  `content` text NOT NULL COMMENT '内容',
  `category` varchar(50) COMMENT '分类',
  `sort_order` int DEFAULT 0 COMMENT '排序',
  `is_required` tinyint(1) DEFAULT 1 COMMENT '是否必须确认',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态（1：启用，0：禁用）',
  `created_by` bigint COMMENT '创建人ID',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_status` (`status`),
  KEY `idx_category` (`category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='安全须知表';

-- 4. 安全须知确认记录表
CREATE TABLE IF NOT EXISTS `safety_knowledge_confirmation` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `safety_knowledge_id` bigint NOT NULL COMMENT '安全须知ID',
  `confirmed_at` datetime NOT NULL COMMENT '确认时间',
  `ip_address` varchar(50) COMMENT 'IP地址',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_safety_knowledge_id` (`safety_knowledge_id`),
  UNIQUE KEY `uk_user_knowledge` (`user_id`, `safety_knowledge_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='安全须知确认记录表';

-- 5. 设备维护记录表
CREATE TABLE IF NOT EXISTS `equipment_maintenance` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `equipment_id` bigint NOT NULL COMMENT '设备ID',
  `equipment_name` varchar(100) COMMENT '设备名称',
  `maintenance_type` varchar(50) NOT NULL COMMENT '维护类型（ROUTINE/REPAIR/CALIBRATION/OTHER）',
  `maintenance_date` date NOT NULL COMMENT '维护日期',
  `maintenance_content` text COMMENT '维护内容',
  `maintenance_person` varchar(50) COMMENT '维护人员',
  `cost` decimal(10,2) COMMENT '维护费用',
  `status` varchar(20) DEFAULT 'PLANNED' COMMENT '状态（PLANNED/IN_PROGRESS/COMPLETED）',
  `next_maintenance_date` date COMMENT '下次维护日期',
  `remark` text COMMENT '备注',
  `created_by` bigint COMMENT '创建人ID',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_equipment_id` (`equipment_id`),
  KEY `idx_maintenance_date` (`maintenance_date`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备维护记录表';

-- 6. 耗材出入库记录表
CREATE TABLE IF NOT EXISTS `consumable_stock_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `consumable_id` bigint NOT NULL COMMENT '耗材ID',
  `consumable_name` varchar(100) COMMENT '耗材名称',
  `operation_type` varchar(20) NOT NULL COMMENT '操作类型（IN/OUT）',
  `quantity` int NOT NULL COMMENT '数量',
  `before_stock` int COMMENT '操作前库存',
  `after_stock` int COMMENT '操作后库存',
  `operator_id` bigint COMMENT '操作人ID',
  `operator_name` varchar(50) COMMENT '操作人姓名',
  `operation_time` datetime NOT NULL COMMENT '操作时间',
  `remark` text COMMENT '备注',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_consumable_id` (`consumable_id`),
  KEY `idx_operation_type` (`operation_type`),
  KEY `idx_operation_time` (`operation_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='耗材出入库记录表';

-- 7. 预约取消记录表
CREATE TABLE IF NOT EXISTS `reservation_cancel_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `reservation_id` bigint NOT NULL COMMENT '预约ID',
  `user_id` bigint NOT NULL COMMENT '取消用户ID',
  `cancel_reason` varchar(500) COMMENT '取消原因',
  `cancel_time` datetime NOT NULL COMMENT '取消时间',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_reservation_id` (`reservation_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约取消记录表';

-- 8. 用户实名认证表（如果不存在）
CREATE TABLE IF NOT EXISTS `user_real_name_auth` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `real_name` varchar(50) NOT NULL COMMENT '真实姓名',
  `id_card` varchar(18) NOT NULL COMMENT '身份证号',
  `student_id` varchar(50) COMMENT '学号/工号',
  `department` varchar(100) COMMENT '院系/部门',
  `phone` varchar(20) COMMENT '联系电话',
  `status` varchar(20) DEFAULT 'PENDING' COMMENT '状态（PENDING/APPROVED/REJECTED）',
  `auth_time` datetime COMMENT '认证时间',
  `reject_reason` varchar(500) COMMENT '驳回原因',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_id` (`user_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户实名认证表';

-- 9. 初始化安全须知数据
INSERT INTO `safety_knowledge` (`title`, `content`, `category`, `sort_order`, `is_required`, `status`) VALUES
('实验室安全须知', '1. 进入实验室必须穿着实验服\n2. 严禁在实验室内饮食\n3. 实验前必须了解实验步骤和安全注意事项\n4. 发生意外立即报告指导老师', 'GENERAL', 1, 1, 1),
('设备使用安全须知', '1. 使用设备前必须接受培训\n2. 严格按照操作规程使用设备\n3. 发现设备异常立即停机报告\n4. 使用完毕后做好清洁工作', 'EQUIPMENT', 2, 1, 1),
('化学品安全须知', '1. 了解化学品的安全数据表（MSDS）\n2. 正确使用个人防护装备\n3. 化学品废弃物按规定处理\n4. 发生泄漏立即采取应急措施', 'CHEMICAL', 3, 1, 1),
('紧急情况处理须知', '1. 熟悉实验室紧急出口位置\n2. 了解灭火器、急救箱位置和使用方法\n3. 发生火灾立即报警并疏散\n4. 受伤立即进行急救处理', 'EMERGENCY', 4, 1, 1);

-- 10. 为用户表添加实名认证相关字段（如果不存在）
ALTER TABLE `user` ADD COLUMN IF NOT EXISTS `is_real_name_verified` tinyint(1) DEFAULT 0 COMMENT '是否已实名认证';
ALTER TABLE `user` ADD COLUMN IF NOT EXISTS `real_name` varchar(50) COMMENT '真实姓名';
ALTER TABLE `user` ADD COLUMN IF NOT EXISTS `id_card` varchar(18) COMMENT '身份证号';
ALTER TABLE `user` ADD COLUMN IF NOT EXISTS `student_id` varchar(50) COMMENT '学号/工号';
ALTER TABLE `user` ADD COLUMN IF NOT EXISTS `department` varchar(100) COMMENT '院系/部门';

-- 11. 为预约表添加取消相关字段（如果不存在）
ALTER TABLE `reservation` ADD COLUMN IF NOT EXISTS `cancel_reason` varchar(500) COMMENT '取消原因';
ALTER TABLE `reservation` ADD COLUMN IF NOT EXISTS `cancel_time` datetime COMMENT '取消时间';
ALTER TABLE `reservation` ADD COLUMN IF NOT EXISTS `cancelled_by` bigint COMMENT '取消人ID';

-- 12. 为设备表添加维护相关字段（如果不存在）
ALTER TABLE `equipment` ADD COLUMN IF NOT EXISTS `last_maintenance_date` date COMMENT '上次维护日期';
ALTER TABLE `equipment` ADD COLUMN IF NOT EXISTS `next_maintenance_date` date COMMENT '下次维护日期';
ALTER TABLE `equipment` ADD COLUMN IF NOT EXISTS `maintenance_status` varchar(20) DEFAULT 'NORMAL' COMMENT '维护状态（NORMAL/NEED_MAINTENANCE/IN_MAINTENANCE）';

-- 13. 为耗材表添加库存预警相关字段（如果不存在）
ALTER TABLE `consumable` ADD COLUMN IF NOT EXISTS `warning_threshold` int DEFAULT 10 COMMENT '库存预警阈值';
ALTER TABLE `consumable` ADD COLUMN IF NOT EXISTS `max_borrow_quantity` int DEFAULT 10 COMMENT '最大领用数量';
ALTER TABLE `consumable` ADD COLUMN IF NOT EXISTS `borrow_duration_limit` int COMMENT '领用时长限制（天）';

-- 14. 创建索引优化查询性能
CREATE INDEX IF NOT EXISTS `idx_reservation_status` ON `reservation` (`status`);
CREATE INDEX IF NOT EXISTS `idx_reservation_user_id` ON `reservation` (`user_id`);
CREATE INDEX IF NOT EXISTS `idx_reservation_resource` ON `reservation` (`resource_type`, `resource_id`);
CREATE INDEX IF NOT EXISTS `idx_reservation_time` ON `reservation` (`start_time`, `end_time`);

-- 15. 插入系统默认设置
INSERT INTO `system_settings` (`setting_key`, `setting_value`, `description`) VALUES
('reservation_cancel_deadline', '24', '预约取消截止时间（小时）'),
('overtime_reminder_before', '30', '超时提前提醒时间（分钟）'),
('max_reservation_days', '7', '最大预约天数'),
('enable_safety_confirm', 'true', '是否启用安全须知确认'),
('enable_overtime_reminder', 'true', '是否启用超时提醒'),
('lab_open_time', '08:00', '实验室开放时间'),
('lab_close_time', '22:00', '实验室关闭时间')
ON DUPLICATE KEY UPDATE `setting_key` = VALUES(`setting_key`);

-- 完成
SELECT '数据库迁移完成！' AS message;