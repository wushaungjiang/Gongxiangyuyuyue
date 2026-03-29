-- 密码重置令牌表
CREATE TABLE IF NOT EXISTS t_password_reset_token (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    token VARCHAR(255) NOT NULL COMMENT '重置令牌',
    expire_time DATETIME NOT NULL COMMENT '过期时间',
    used TINYINT DEFAULT 0 COMMENT '是否已使用：0-否，1-是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_id (user_id),
    INDEX idx_token (token),
    INDEX idx_expire_time (expire_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='密码重置令牌表';

-- 数据库备份记录表
CREATE TABLE IF NOT EXISTS t_database_backup (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    file_name VARCHAR(255) NOT NULL COMMENT '备份文件名',
    file_path VARCHAR(500) NOT NULL COMMENT '备份文件路径',
    file_size BIGINT COMMENT '备份文件大小（字节）',
    backup_type VARCHAR(20) NOT NULL COMMENT '备份类型：FULL-全量备份，INCREMENTAL-增量备份',
    status VARCHAR(20) NOT NULL COMMENT '备份状态：SUCCESS-成功，FAILED-失败，IN_PROGRESS-进行中',
    description VARCHAR(500) COMMENT '备份描述',
    create_time DATETIME NOT NULL COMMENT '创建时间',
    create_by BIGINT COMMENT '创建人ID',
    update_time DATETIME COMMENT '更新时间',
    INDEX idx_backup_type (backup_type),
    INDEX idx_status (status),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据库备份记录表';

-- 添加预约相关字段（先检查字段是否存在，不存在则添加）
-- 注意：如果字段已存在，请注释掉以下语句或手动执行
ALTER TABLE t_reservation ADD COLUMN resource_type VARCHAR(50) COMMENT '资源类型：LAB_ROOM-场地，EQUIPMENT-设备，CONSUMABLE-耗材';
ALTER TABLE t_reservation ADD INDEX idx_resource_type (resource_type);
ALTER TABLE t_reservation ADD INDEX idx_create_time (create_time);

-- 添加设备状态字段
ALTER TABLE t_equipment MODIFY COLUMN status VARCHAR(50) COMMENT '状态：AVAILABLE-可用，IN_USE-使用中，MAINTENANCE-维护中，DAMAGED-损坏，REPAIRING-维修中，SCRAPPED-已报废';
