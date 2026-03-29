-- ============================================
-- 实验室资源预约管理系统 - 数据库升级脚本（手动版）
-- 功能：密码找回、数据备份、统计功能增强
-- 说明：此版本需要手动检查字段是否存在，适合不支持存储过程的环境
-- ============================================

-- ============================================
-- 第一步：创建新表（这些语句是安全的，如果表存在会跳过）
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
-- 第二步：检查并添加字段（请先执行检查SQL）
-- ============================================

-- 检查 t_reservation 表是否存在 resource_type 字段
-- 执行此查询，如果返回结果为空，说明字段不存在，需要添加
SELECT COLUMN_NAME 
FROM information_schema.COLUMNS 
WHERE TABLE_SCHEMA = DATABASE() 
  AND TABLE_NAME = 't_reservation' 
  AND COLUMN_NAME = 'resource_type';

-- 如果上面的查询返回为空，执行以下语句添加字段：
-- ALTER TABLE t_reservation ADD COLUMN resource_type VARCHAR(50) COMMENT '资源类型：LAB_ROOM-场地，EQUIPMENT-设备，CONSUMABLE-耗材';

-- ============================================
-- 第三步：检查并添加索引（请先执行检查SQL）
-- ============================================

-- 检查 t_reservation 表是否存在 idx_resource_type 索引
SELECT INDEX_NAME 
FROM information_schema.STATISTICS 
WHERE TABLE_SCHEMA = DATABASE() 
  AND TABLE_NAME = 't_reservation' 
  AND INDEX_NAME = 'idx_resource_type';

-- 如果上面的查询返回为空，执行以下语句添加索引：
-- ALTER TABLE t_reservation ADD INDEX idx_resource_type (resource_type);

-- 检查 t_reservation 表是否存在 idx_create_time 索引
SELECT INDEX_NAME 
FROM information_schema.STATISTICS 
WHERE TABLE_SCHEMA = DATABASE() 
  AND TABLE_NAME = 't_reservation' 
  AND INDEX_NAME = 'idx_create_time';

-- 如果上面的查询返回为空，执行以下语句添加索引：
-- ALTER TABLE t_reservation ADD INDEX idx_create_time (create_time);

-- ============================================
-- 第四步：修改设备状态字段（此语句是安全的）
-- ============================================
ALTER TABLE t_equipment MODIFY COLUMN status VARCHAR(50) COMMENT '状态：AVAILABLE-可用，IN_USE-使用中，MAINTENANCE-维护中，DAMAGED-损坏，REPAIRING-维修中，SCRAPPED-已报废';

-- ============================================
-- 执行说明：
-- 1. 直接执行第一步的 CREATE TABLE 语句（安全）
-- 2. 执行第二步的检查SQL，根据结果决定是否执行 ALTER TABLE
-- 3. 执行第三步的检查SQL，根据结果决定是否执行 ALTER TABLE
-- 4. 直接执行第四步的 ALTER TABLE 语句（安全）
-- ============================================