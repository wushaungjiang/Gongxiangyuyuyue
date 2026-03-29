-- ============================================
-- 实验室资源预约管理系统 - 数据库升级脚本
-- 功能：密码找回、数据备份、统计功能增强
-- 版本：安全版本（包含存在性检查）
-- ============================================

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

-- ============================================
-- 使用存储过程安全添加字段和索引
-- ============================================

-- 删除已存在的存储过程（如果有）
DROP PROCEDURE IF EXISTS add_column_if_not_exists;
DROP PROCEDURE IF EXISTS add_index_if_not_exists;

-- 创建添加字段的存储过程
DELIMITER //
CREATE PROCEDURE add_column_if_not_exists()
BEGIN
    -- 检查并添加 resource_type 字段
    IF NOT EXISTS (
        SELECT * FROM information_schema.COLUMNS 
        WHERE TABLE_SCHEMA = DATABASE() 
        AND TABLE_NAME = 't_reservation' 
        AND COLUMN_NAME = 'resource_type'
    ) THEN
        ALTER TABLE t_reservation ADD COLUMN resource_type VARCHAR(50) COMMENT '资源类型：LAB_ROOM-场地，EQUIPMENT-设备，CONSUMABLE-耗材';
    END IF;
END //
DELIMITER ;

-- 创建添加索引的存储过程
DELIMITER //
CREATE PROCEDURE add_index_if_not_exists()
BEGIN
    -- 检查并添加 idx_resource_type 索引
    IF NOT EXISTS (
        SELECT * FROM information_schema.STATISTICS 
        WHERE TABLE_SCHEMA = DATABASE() 
        AND TABLE_NAME = 't_reservation' 
        AND INDEX_NAME = 'idx_resource_type'
    ) THEN
        ALTER TABLE t_reservation ADD INDEX idx_resource_type (resource_type);
    END IF;
    
    -- 检查并添加 idx_create_time 索引
    IF NOT EXISTS (
        SELECT * FROM information_schema.STATISTICS 
        WHERE TABLE_SCHEMA = DATABASE() 
        AND TABLE_NAME = 't_reservation' 
        AND INDEX_NAME = 'idx_create_time'
    ) THEN
        ALTER TABLE t_reservation ADD INDEX idx_create_time (create_time);
    END IF;
END //
DELIMITER ;

-- 执行存储过程
CALL add_column_if_not_exists();
CALL add_index_if_not_exists();

-- 删除存储过程
DROP PROCEDURE IF EXISTS add_column_if_not_exists;
DROP PROCEDURE IF EXISTS add_index_if_not_exists;

-- ============================================
-- 修改设备状态字段
-- ============================================
ALTER TABLE t_equipment MODIFY COLUMN status VARCHAR(50) COMMENT '状态：AVAILABLE-可用，IN_USE-使用中，MAINTENANCE-维护中，DAMAGED-损坏，REPAIRING-维修中，SCRAPPED-已报废';

-- ============================================
-- 验证表结构
-- ============================================
SELECT 't_password_reset_token 表创建成功' AS message FROM dual WHERE EXISTS (
    SELECT * FROM information_schema.TABLES 
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_password_reset_token'
);

SELECT 't_database_backup 表创建成功' AS message FROM dual WHERE EXISTS (
    SELECT * FROM information_schema.TABLES 
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_database_backup'
);

SELECT 't_reservation.resource_type 字段添加成功' AS message FROM dual WHERE EXISTS (
    SELECT * FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_reservation' 
    AND COLUMN_NAME = 'resource_type'
);

-- ============================================
-- 升级完成提示
-- ============================================
SELECT '数据库升级完成！' AS status;
