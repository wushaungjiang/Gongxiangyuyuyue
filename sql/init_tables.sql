-- 违规记录表
CREATE TABLE IF NOT EXISTS t_violation_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    user_name VARCHAR(100) COMMENT '用户姓名',
    user_type VARCHAR(20) COMMENT '用户类型：STUDENT/TEACHER',
    
    reservation_id BIGINT COMMENT '关联预约ID',
    reservation_type VARCHAR(50) COMMENT '预约类型：VENUE/EQUIPMENT/CONSUMABLE',
    
    violation_type VARCHAR(50) NOT NULL COMMENT '违规类型：OVERTIME/DAMAGE/LOSS/OTHER',
    violation_level VARCHAR(20) COMMENT '违规级别：MINOR/MODERATE/MAJOR',
    
    description TEXT COMMENT '违规描述',
    evidence TEXT COMMENT '证据材料（JSON格式）',
    
    handler_id BIGINT COMMENT '处理人ID',
    handler_name VARCHAR(100) COMMENT '处理人姓名',
    
    penalty_type VARCHAR(50) COMMENT '处罚类型：WARNING/SUSPEND/BAN/FINE',
    penalty_detail TEXT COMMENT '处罚详情',
    
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态：PENDING/PROCESSING/COMPLETED/APPEALED',
    
    appeal_content TEXT COMMENT '申诉内容',
    appeal_result TEXT COMMENT '申诉结果',
    appeal_time DATETIME COMMENT '申诉时间',
    
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    INDEX idx_user_id (user_id),
    INDEX idx_reservation_id (reservation_id),
    INDEX idx_status (status),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='违规记录表';

-- 设备报修表
CREATE TABLE IF NOT EXISTS t_equipment_repair (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    
    equipment_id BIGINT NOT NULL COMMENT '设备ID',
    equipment_name VARCHAR(200) COMMENT '设备名称',
    
    reporter_id BIGINT NOT NULL COMMENT '报修人ID',
    reporter_name VARCHAR(100) COMMENT '报修人姓名',
    
    fault_type VARCHAR(50) NOT NULL COMMENT '故障类型：HARDWARE/SOFTWARE/NETWORK/OTHER',
    fault_description TEXT COMMENT '故障描述',
    fault_images TEXT COMMENT '故障图片（JSON格式）',
    
    urgency_level VARCHAR(20) DEFAULT 'NORMAL' COMMENT '紧急程度：URGENT/HIGH/NORMAL/LOW',
    
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态：PENDING/PROCESSING/COMPLETED/CANCELLED',
    
    handler_id BIGINT COMMENT '处理人ID',
    handler_name VARCHAR(100) COMMENT '处理人姓名',
    
    repair_result TEXT COMMENT '维修结果',
    repair_cost DECIMAL(10,2) COMMENT '维修费用',
    
    report_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '报修时间',
    handle_time DATETIME COMMENT '开始处理时间',
    complete_time DATETIME COMMENT '完成时间',
    
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    INDEX idx_equipment_id (equipment_id),
    INDEX idx_reporter_id (reporter_id),
    INDEX idx_status (status),
    INDEX idx_urgency_level (urgency_level),
    INDEX idx_report_time (report_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备报修表';

-- 系统设置表
CREATE TABLE IF NOT EXISTS t_system_settings (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    
    setting_key VARCHAR(100) NOT NULL UNIQUE COMMENT '设置键',
    setting_value TEXT COMMENT '设置值',
    setting_type VARCHAR(50) COMMENT '设置类型：STRING/NUMBER/BOOLEAN/JSON',
    description VARCHAR(500) COMMENT '设置描述',
    group_name VARCHAR(50) COMMENT '分组名称',
    
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    INDEX idx_setting_key (setting_key),
    INDEX idx_group_name (group_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统设置表';

-- 预约提醒表
CREATE TABLE IF NOT EXISTS t_reservation_reminder (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    
    reservation_id BIGINT NOT NULL COMMENT '预约ID',
    reservation_type VARCHAR(50) NOT NULL COMMENT '预约类型：VENUE/EQUIPMENT/CONSUMABLE',
    
    user_id BIGINT NOT NULL COMMENT '用户ID',
    user_name VARCHAR(100) COMMENT '用户姓名',
    
    reminder_type VARCHAR(50) NOT NULL COMMENT '提醒类型：BEFORE_START/AFTER_END/OVERTIME/CANCEL',
    reminder_time DATETIME NOT NULL COMMENT '提醒时间',
    
    title VARCHAR(200) COMMENT '提醒标题',
    content TEXT COMMENT '提醒内容',
    
    is_sent TINYINT(1) DEFAULT 0 COMMENT '是否已发送：0-否，1-是',
    send_time DATETIME COMMENT '实际发送时间',
    send_channel VARCHAR(50) COMMENT '发送渠道：SYSTEM/EMAIL/SMS',
    
    is_read TINYINT(1) DEFAULT 0 COMMENT '是否已读：0-否，1-是',
    read_time DATETIME COMMENT '阅读时间',
    
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    INDEX idx_reservation_id (reservation_id),
    INDEX idx_user_id (user_id),
    INDEX idx_reminder_time (reminder_time),
    INDEX idx_is_sent (is_sent)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约提醒表';

-- 安全须知确认表
CREATE TABLE IF NOT EXISTS t_safety_confirm (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    
    user_id BIGINT NOT NULL COMMENT '用户ID',
    user_name VARCHAR(100) COMMENT '用户姓名',
    
    safety_type VARCHAR(50) NOT NULL COMMENT '安全须知类型：LAB/EQUIPMENT/CHEMICAL/GENERAL',
    safety_version VARCHAR(50) COMMENT '安全须知版本',
    
    confirm_time DATETIME NOT NULL COMMENT '确认时间',
    expire_time DATETIME COMMENT '过期时间',
    
    ip_address VARCHAR(50) COMMENT 'IP地址',
    device_info VARCHAR(500) COMMENT '设备信息',
    
    is_valid TINYINT(1) DEFAULT 1 COMMENT '是否有效：0-否，1-是',
    
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    INDEX idx_user_id (user_id),
    INDEX idx_safety_type (safety_type),
    INDEX idx_expire_time (expire_time),
    INDEX idx_is_valid (is_valid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='安全须知确认表';

-- 操作日志表（如果不存在）
CREATE TABLE IF NOT EXISTS t_operation_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    
    user_id BIGINT COMMENT '操作用户ID',
    user_name VARCHAR(100) COMMENT '操作用户名',
    user_type VARCHAR(20) COMMENT '用户类型',
    
    operation_type VARCHAR(50) NOT NULL COMMENT '操作类型：CREATE/UPDATE/DELETE/LOGIN/LOGOUT/EXPORT/IMPORT',
    operation_module VARCHAR(100) COMMENT '操作模块',
    operation_desc VARCHAR(500) COMMENT '操作描述',
    
    request_method VARCHAR(10) COMMENT '请求方法：GET/POST/PUT/DELETE',
    request_url VARCHAR(500) COMMENT '请求URL',
    request_params TEXT COMMENT '请求参数',
    response_result TEXT COMMENT '响应结果',
    
    ip_address VARCHAR(50) COMMENT 'IP地址',
    device_info VARCHAR(500) COMMENT '设备信息',
    
    is_success TINYINT(1) DEFAULT 1 COMMENT '是否成功：0-否，1-是',
    error_msg TEXT COMMENT '错误信息',
    
    execute_time BIGINT COMMENT '执行时长（毫秒）',
    
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    
    INDEX idx_user_id (user_id),
    INDEX idx_operation_type (operation_type),
    INDEX idx_operation_module (operation_module),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 公告表（如果不存在）
CREATE TABLE IF NOT EXISTS t_announcement (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    
    title VARCHAR(200) NOT NULL COMMENT '公告标题',
    content TEXT NOT NULL COMMENT '公告内容',
    summary VARCHAR(500) COMMENT '公告摘要',
    
    announcement_type VARCHAR(50) DEFAULT 'NORMAL' COMMENT '公告类型：NORMAL/IMPORTANT/URGENT',
    
    publisher_id BIGINT COMMENT '发布人ID',
    publisher_name VARCHAR(100) COMMENT '发布人姓名',
    
    target_type VARCHAR(50) DEFAULT 'ALL' COMMENT '目标类型：ALL/STUDENT/TEACHER',
    target_ids TEXT COMMENT '目标用户ID列表（JSON格式）',
    
    publish_time DATETIME COMMENT '发布时间',
    expire_time DATETIME COMMENT '过期时间',
    
    is_top TINYINT(1) DEFAULT 0 COMMENT '是否置顶：0-否，1-是',
    is_published TINYINT(1) DEFAULT 0 COMMENT '是否发布：0-否，1-是',
    
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    INDEX idx_publisher_id (publisher_id),
    INDEX idx_announcement_type (announcement_type),
    INDEX idx_publish_time (publish_time),
    INDEX idx_is_published (is_published)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- 初始化系统设置数据
INSERT INTO t_system_settings (setting_key, setting_value, setting_type, description, group_name) VALUES
('reservation.max_days_advance', '30', 'NUMBER', '最大提前预约天数', 'RESERVATION'),
('reservation.max_hours_per_day', '8', 'NUMBER', '每天最大预约时长', 'RESERVATION'),
('reservation.cancel_hours_before', '2', 'NUMBER', '提前取消预约小时数', 'RESERVATION'),
('reservation.auto_approve', 'false', 'BOOLEAN', '是否自动审批', 'RESERVATION'),
('safety.confirm_required', 'true', 'BOOLEAN', '是否需要安全须知确认', 'SAFETY'),
('safety.confirm_validity_days', '30', 'NUMBER', '安全须知确认有效期(天)', 'SAFETY'),
('reminder.before_minutes', '30', 'NUMBER', '预约开始前提醒时间(分钟)', 'NOTIFICATION'),
('reminder.overtime_minutes', '15', 'NUMBER', '超时提醒时间(分钟)', 'NOTIFICATION'),
('reminder.email_enabled', 'true', 'BOOLEAN', '是否启用邮件提醒', 'NOTIFICATION'),
('reminder.sms_enabled', 'false', 'BOOLEAN', '是否启用短信提醒', 'NOTIFICATION'),
('consumable.low_stock_threshold', '10', 'NUMBER', '库存预警阈值', 'CONSUMABLE'),
('consumable.max_reservation_quantity', '100', 'NUMBER', '最大预约数量', 'CONSUMABLE')
ON DUPLICATE KEY UPDATE update_time = CURRENT_TIMESTAMP;