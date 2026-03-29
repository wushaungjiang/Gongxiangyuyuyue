-- ============================================================
-- 修复耗材预约表结构，使其与实体类字段映射一致
-- 问题：数据库表中使用 created_at 和 updated_at，但实体类中使用 create_time 和 update_time
-- 执行前请备份数据库
-- ============================================================

-- 1. 检查并重命名 created_at 为 create_time（如果存在）
SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_consumable_reservation' 
    AND COLUMN_NAME = 'created_at');

SET @sql = IF(@col_exists > 0, 
    'ALTER TABLE t_consumable_reservation CHANGE COLUMN created_at create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT ''创建时间''', 
    'SELECT ''created_at column does not exist, skipping rename''');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 2. 检查并重命名 updated_at 为 update_time（如果存在）
SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_consumable_reservation' 
    AND COLUMN_NAME = 'updated_at');

SET @sql = IF(@col_exists > 0, 
    'ALTER TABLE t_consumable_reservation CHANGE COLUMN updated_at update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT ''更新时间''', 
    'SELECT ''updated_at column does not exist, skipping rename''');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 3. 添加缺失的字段（如果不存在）
-- 添加 del_flag 字段
SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_consumable_reservation' 
    AND COLUMN_NAME = 'del_flag');

SET @sql = IF(@col_exists = 0, 
    'ALTER TABLE t_consumable_reservation ADD COLUMN del_flag CHAR(1) DEFAULT ''0'' COMMENT ''删除标记（0-未删除，1-已删除）''', 
    'SELECT ''del_flag column already exists, skipping''');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 添加 cancelled_by 字段
SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_consumable_reservation' 
    AND COLUMN_NAME = 'cancelled_by');

SET @sql = IF(@col_exists = 0, 
    'ALTER TABLE t_consumable_reservation ADD COLUMN cancelled_by VARCHAR(50) COMMENT ''取消人''', 
    'SELECT ''cancelled_by column already exists, skipping''');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 添加 cancelled_by_id 字段
SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_consumable_reservation' 
    AND COLUMN_NAME = 'cancelled_by_id');

SET @sql = IF(@col_exists = 0, 
    'ALTER TABLE t_consumable_reservation ADD COLUMN cancelled_by_id BIGINT COMMENT ''取消人ID''', 
    'SELECT ''cancelled_by_id column already exists, skipping''');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 添加 reminder_sent 字段
SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_consumable_reservation' 
    AND COLUMN_NAME = 'reminder_sent');

SET @sql = IF(@col_exists = 0, 
    'ALTER TABLE t_consumable_reservation ADD COLUMN reminder_sent TINYINT(1) DEFAULT 0 COMMENT ''是否已发送提醒''', 
    'SELECT ''reminder_sent column already exists, skipping''');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 4. 验证表结构
DESC t_consumable_reservation;

-- 5. 查看当前数据
SELECT * FROM t_consumable_reservation LIMIT 10;

-- 6. 检查是否有测试数据，如果没有则插入测试数据
SELECT COUNT(*) AS reservation_count FROM t_consumable_reservation;
