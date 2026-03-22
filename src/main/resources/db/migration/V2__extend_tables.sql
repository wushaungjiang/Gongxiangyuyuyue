-- 扩展数据库表结构
-- 作者: deqi1
-- 时间: 2024-01-01

-- 1. 修改用户表，添加实名认证字段
ALTER TABLE t_user ADD COLUMN id_card VARCHAR(18) COMMENT '身份证号';
ALTER TABLE t_user ADD COLUMN student_id VARCHAR(50) COMMENT '学号';
ALTER TABLE t_user ADD COLUMN major VARCHAR(100) COMMENT '专业';
ALTER TABLE t_user ADD COLUMN class_name VARCHAR(100) COMMENT '班级';
ALTER TABLE t_user ADD COLUMN real_name_status VARCHAR(1) DEFAULT '0' COMMENT '实名认证状态（0未认证 1已认证 2认证中）';

-- 2. 创建违规记录表
CREATE TABLE IF NOT EXISTS t_violation_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '违规记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    user_name VARCHAR(50) COMMENT '用户姓名',
    resource_type VARCHAR(1) COMMENT '资源类型（1场地 2设备 3耗材）',
    resource_id BIGINT COMMENT '资源ID',
    resource_name VARCHAR(100) COMMENT '资源名称',
    violation_type VARCHAR(1) NOT NULL COMMENT '违规类型（1超时使用 2设备损坏 3未按规定使用 4其他）',
    violation_desc VARCHAR(500) COMMENT '违规描述',
    penalty_type VARCHAR(1) COMMENT '处罚类型（1警告 2限制预约 3禁止使用）',
    penalty_days INT COMMENT '处罚天数',
    penalty_end_date DATE COMMENT '处罚截止日期',
    handler_id BIGINT COMMENT '处理人ID',
    handler_name VARCHAR(50) COMMENT '处理人姓名',
    status VARCHAR(1) DEFAULT '0' COMMENT '状态（0待处理 1已处理）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    del_flag VARCHAR(1) DEFAULT '0' COMMENT '删除标志（0未删除 1已删除）'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='违规记录表';

-- 3. 创建系统公告表
CREATE TABLE IF NOT EXISTS t_announcement (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '公告ID',
    title VARCHAR(200) NOT NULL COMMENT '公告标题',
    content TEXT COMMENT '公告内容',
    type VARCHAR(1) DEFAULT '0' COMMENT '公告类型（0普通公告 1重要公告 2紧急公告）',
    status VARCHAR(1) DEFAULT '0' COMMENT '状态（0草稿 1已发布 2已下线）',
    publish_time DATETIME COMMENT '发布时间',
    publisher_id BIGINT COMMENT '发布人ID',
    publisher_name VARCHAR(50) COMMENT '发布人姓名',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    del_flag VARCHAR(1) DEFAULT '0' COMMENT '删除标志（0未删除 1已删除）'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统公告表';

-- 4. 创建系统设置表
CREATE TABLE IF NOT EXISTS t_system_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '配置ID',
    config_key VARCHAR(100) NOT NULL UNIQUE COMMENT '配置键',
    config_value VARCHAR(500) COMMENT '配置值',
    config_desc VARCHAR(200) COMMENT '配置描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- 5. 创建操作日志表
CREATE TABLE IF NOT EXISTS t_operation_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    user_id BIGINT COMMENT '操作用户ID',
    user_name VARCHAR(50) COMMENT '操作用户名',
    operation_type VARCHAR(50) COMMENT '操作类型',
    operation_desc VARCHAR(200) COMMENT '操作描述',
    request_method VARCHAR(10) COMMENT '请求方法',
    request_url VARCHAR(200) COMMENT '请求URL',
    request_params TEXT COMMENT '请求参数',
    response_result TEXT COMMENT '响应结果',
    ip VARCHAR(50) COMMENT 'IP地址',
    status VARCHAR(1) COMMENT '操作状态（0成功 1失败）',
    error_msg TEXT COMMENT '错误信息',
    execute_time INT COMMENT '执行时长（毫秒）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 6. 创建安全须知确认表
CREATE TABLE IF NOT EXISTS t_safety_confirmation (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '确认ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    user_name VARCHAR(50) COMMENT '用户姓名',
    reservation_id BIGINT COMMENT '预约ID',
    safety_type VARCHAR(1) COMMENT '安全须知类型（1实验室安全 2设备操作安全 3化学品安全）',
    confirm_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '确认时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='安全须知确认表';

-- 7. 创建设备报修表
CREATE TABLE IF NOT EXISTS t_equipment_repair (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '报修ID',
    equipment_id BIGINT NOT NULL COMMENT '设备ID',
    equipment_name VARCHAR(100) COMMENT '设备名称',
    reporter_id BIGINT NOT NULL COMMENT '报修人ID',
    reporter_name VARCHAR(50) COMMENT '报修人姓名',
    fault_type VARCHAR(1) COMMENT '故障类型（1硬件故障 2软件故障 3网络故障 4其他）',
    fault_desc VARCHAR(500) COMMENT '故障描述',
    fault_images VARCHAR(1000) COMMENT '故障图片（JSON数组）',
    urgency VARCHAR(1) DEFAULT '1' COMMENT '紧急程度（1一般 2紧急 3非常紧急）',
    status VARCHAR(1) DEFAULT '0' COMMENT '状态（0待处理 1处理中 2已完成 3已关闭）',
    handler_id BIGINT COMMENT '处理人ID',
    handler_name VARCHAR(50) COMMENT '处理人姓名',
    handle_time DATETIME COMMENT '处理时间',
    handle_result VARCHAR(500) COMMENT '处理结果',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    del_flag VARCHAR(1) DEFAULT '0' COMMENT '删除标志（0未删除 1已删除）'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备报修表';

-- 8. 创建预约提醒表
CREATE TABLE IF NOT EXISTS t_reservation_reminder (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '提醒ID',
    reservation_id BIGINT NOT NULL COMMENT '预约ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    reminder_type VARCHAR(1) COMMENT '提醒类型（1开始前提醒 2超时提醒 3取消提醒）',
    reminder_time DATETIME COMMENT '提醒时间',
    content VARCHAR(500) COMMENT '提醒内容',
    is_sent VARCHAR(1) DEFAULT '0' COMMENT '是否已发送（0否 1是）',
    send_time DATETIME COMMENT '发送时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约提醒表';

-- 9. 修改预约表，添加耗材预约相关字段
ALTER TABLE t_reservation ADD COLUMN quantity INT DEFAULT 1 COMMENT '预约数量（耗材）';
ALTER TABLE t_reservation ADD COLUMN is_returned VARCHAR(1) DEFAULT '0' COMMENT '是否已归还（0否 1是）';
ALTER TABLE t_reservation ADD COLUMN return_time DATETIME COMMENT '归还时间';
ALTER TABLE t_reservation ADD COLUMN safety_confirmed VARCHAR(1) DEFAULT '0' COMMENT '是否已确认安全须知（0否 1是）';
ALTER TABLE t_reservation ADD COLUMN actual_start_time DATETIME COMMENT '实际开始时间';
ALTER TABLE t_reservation ADD COLUMN actual_end_time DATETIME COMMENT '实际结束时间';
ALTER TABLE t_reservation ADD COLUMN overtime_status VARCHAR(1) DEFAULT '0' COMMENT '超时状态（0正常 1超时）';

-- 10. 创建数据统计表
CREATE TABLE IF NOT EXISTS t_statistics (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '统计ID',
    stat_date DATE NOT NULL COMMENT '统计日期',
    stat_type VARCHAR(1) NOT NULL COMMENT '统计类型（1场地 2设备 3耗材）',
    resource_id BIGINT COMMENT '资源ID',
    resource_name VARCHAR(100) COMMENT '资源名称',
    total_reservations INT DEFAULT 0 COMMENT '总预约次数',
    total_hours DECIMAL(10,2) DEFAULT 0 COMMENT '总使用时长（小时）',
    total_users INT DEFAULT 0 COMMENT '使用人数',
    utilization_rate DECIMAL(5,2) DEFAULT 0 COMMENT '利用率（%）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据统计表';

-- 11. 初始化系统配置数据
INSERT INTO t_system_config (config_key, config_value, config_desc) VALUES
('max_reservation_days', '7', '最大预约天数'),
('max_reservation_hours', '4', '单次最大预约时长（小时）'),
('cancel_before_hours', '2', '预约开始前多少小时可取消'),
('overtime_reminder_minutes', '15', '超时提前多少分钟提醒'),
('safety_confirmation_required', '1', '是否需要安全须知确认（0否 1是）'),
('max_violation_count', '3', '最大违规次数，超过后禁止预约'),
('violation_ban_days', '30', '违规后禁止预约天数');

-- 12. 创建批量导入记录表
CREATE TABLE IF NOT EXISTS t_import_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '导入ID',
    import_type VARCHAR(1) NOT NULL COMMENT '导入类型（1用户 2设备 3耗材）',
    file_name VARCHAR(200) COMMENT '文件名',
    total_count INT DEFAULT 0 COMMENT '总条数',
    success_count INT DEFAULT 0 COMMENT '成功条数',
    fail_count INT DEFAULT 0 COMMENT '失败条数',
    error_info TEXT COMMENT '错误信息',
    operator_id BIGINT COMMENT '操作人ID',
    operator_name VARCHAR(50) COMMENT '操作人姓名',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='批量导入记录表';

-- 13. 创建耗材领用表
CREATE TABLE IF NOT EXISTS t_consumable_requisition (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '领用ID',
    user_id BIGINT NOT NULL COMMENT '领用人ID',
    user_name VARCHAR(50) COMMENT '领用人姓名',
    consumable_id BIGINT NOT NULL COMMENT '耗材ID',
    consumable_name VARCHAR(100) COMMENT '耗材名称',
    quantity INT NOT NULL COMMENT '领用数量',
    purpose VARCHAR(500) COMMENT '领用目的',
    status VARCHAR(1) DEFAULT '0' COMMENT '状态（0待审批 1已通过 2已驳回 3已领用 4已归还）',
    approver_id BIGINT COMMENT '审批人ID',
    approver_name VARCHAR(50) COMMENT '审批人姓名',
    approve_time DATETIME COMMENT '审批时间',
    approve_remark VARCHAR(500) COMMENT '审批备注',
    actual_quantity INT COMMENT '实际领用数量',
    requisition_time DATETIME COMMENT '领用时间',
    return_time DATETIME COMMENT '归还时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    del_flag VARCHAR(1) DEFAULT '0' COMMENT '删除标志（0未删除 1已删除）'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='耗材领用表';

-- 14. 为预约表添加取消相关字段
ALTER TABLE t_reservation ADD COLUMN cancel_reason VARCHAR(500) COMMENT '取消原因';
ALTER TABLE t_reservation ADD COLUMN cancel_time DATETIME COMMENT '取消时间';
ALTER TABLE t_reservation ADD COLUMN cancel_by_id BIGINT COMMENT '取消人ID';
ALTER TABLE t_reservation ADD COLUMN cancel_by_name VARCHAR(50) COMMENT '取消人姓名';

-- 15. 为用户表添加用户类型字段
ALTER TABLE t_user ADD COLUMN user_type VARCHAR(1) DEFAULT '1' COMMENT '用户类型（1学生 2教师）';
ALTER TABLE t_user ADD COLUMN auth_status VARCHAR(1) DEFAULT '0' COMMENT '实名认证状态（0未认证 1待审核 2已认证 3认证失败）';
ALTER TABLE t_user ADD COLUMN auth_time DATETIME COMMENT '认证时间';

-- 16. 为设备表添加维护相关字段
ALTER TABLE t_equipment ADD COLUMN last_maintenance_time DATETIME COMMENT '上次维护时间';
ALTER TABLE t_equipment ADD COLUMN next_maintenance_time DATETIME COMMENT '下次维护时间';
ALTER TABLE t_equipment ADD COLUMN maintenance_cycle INT COMMENT '维护周期（天）';

-- 17. 为场地表添加开放时间设置字段
ALTER TABLE t_lab_room ADD COLUMN open_time VARCHAR(20) COMMENT '开放开始时间（HH:mm）';
ALTER TABLE t_lab_room ADD COLUMN close_time VARCHAR(20) COMMENT '开放结束时间（HH:mm）';
ALTER TABLE t_lab_room ADD COLUMN open_days VARCHAR(50) COMMENT '开放日期（1,2,3,4,5,6,7代表周一到周日）';
