-- ============================================================
-- 完整数据库表结构修复脚本
-- 目的：确保所有表结构与实体类字段映射一致
-- 执行前请备份数据库
-- ============================================================

-- 1. 修复耗材预约表 (t_consumable_reservation)
-- ============================================================

-- 1.1 检查并重命名 created_at 为 create_time（如果存在）
SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_consumable_reservation' 
    AND COLUMN_NAME = 'created_at');

SET @sql = IF(@col_exists > 0, 
    'ALTER TABLE t_consumable_reservation CHANGE COLUMN created_at create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT ''创建时间''', 
    'SELECT ''created_at column does not exist in t_consumable_reservation, skipping rename'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 1.2 检查并重命名 updated_at 为 update_time（如果存在）
SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_consumable_reservation' 
    AND COLUMN_NAME = 'updated_at');

SET @sql = IF(@col_exists > 0, 
    'ALTER TABLE t_consumable_reservation CHANGE COLUMN updated_at update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT ''更新时间''', 
    'SELECT ''updated_at column does not exist in t_consumable_reservation, skipping rename'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 1.3 添加缺失的字段
-- 添加 del_flag 字段
SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_consumable_reservation' 
    AND COLUMN_NAME = 'del_flag');

SET @sql = IF(@col_exists = 0, 
    'ALTER TABLE t_consumable_reservation ADD COLUMN del_flag CHAR(1) DEFAULT ''0'' COMMENT ''删除标记（0-未删除，1-已删除）''', 
    'SELECT ''del_flag column already exists in t_consumable_reservation, skipping'' AS message');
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
    'SELECT ''cancelled_by column already exists in t_consumable_reservation, skipping'' AS message');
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
    'SELECT ''cancelled_by_id column already exists in t_consumable_reservation, skipping'' AS message');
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
    'SELECT ''reminder_sent column already exists in t_consumable_reservation, skipping'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 2. 修复耗材表 (t_consumable)
-- ============================================================

-- 2.1 检查并重命名 created_at 为 create_time（如果存在）
SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_consumable' 
    AND COLUMN_NAME = 'created_at');

SET @sql = IF(@col_exists > 0, 
    'ALTER TABLE t_consumable CHANGE COLUMN created_at create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT ''创建时间''', 
    'SELECT ''created_at column does not exist in t_consumable, skipping rename'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 2.2 检查并重命名 updated_at 为 update_time（如果存在）
SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_consumable' 
    AND COLUMN_NAME = 'updated_at');

SET @sql = IF(@col_exists > 0, 
    'ALTER TABLE t_consumable CHANGE COLUMN updated_at update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT ''更新时间''', 
    'SELECT ''updated_at column does not exist in t_consumable, skipping rename'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 2.3 添加 create_by 字段
SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_consumable' 
    AND COLUMN_NAME = 'create_by');

SET @sql = IF(@col_exists = 0, 
    'ALTER TABLE t_consumable ADD COLUMN create_by VARCHAR(50) COMMENT ''创建人''', 
    'SELECT ''create_by column already exists in t_consumable, skipping'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 2.4 添加 update_by 字段
SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_consumable' 
    AND COLUMN_NAME = 'update_by');

SET @sql = IF(@col_exists = 0, 
    'ALTER TABLE t_consumable ADD COLUMN update_by VARCHAR(50) COMMENT ''更新人''', 
    'SELECT ''update_by column already exists in t_consumable, skipping'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 2.5 添加 remark 字段
SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_consumable' 
    AND COLUMN_NAME = 'remark');

SET @sql = IF(@col_exists = 0, 
    'ALTER TABLE t_consumable ADD COLUMN remark VARCHAR(500) COMMENT ''备注''', 
    'SELECT ''remark column already exists in t_consumable, skipping'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 2.6 添加 del_flag 字段
SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_consumable' 
    AND COLUMN_NAME = 'del_flag');

SET @sql = IF(@col_exists = 0, 
    'ALTER TABLE t_consumable ADD COLUMN del_flag CHAR(1) DEFAULT ''0'' COMMENT ''删除标记（0-未删除，1-已删除）''', 
    'SELECT ''del_flag column already exists in t_consumable, skipping'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 2.7 添加 consumable_code 字段（如果不存在）
SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_consumable' 
    AND COLUMN_NAME = 'consumable_code');

SET @sql = IF(@col_exists = 0, 
    'ALTER TABLE t_consumable ADD COLUMN consumable_code VARCHAR(50) COMMENT ''耗材编号''', 
    'SELECT ''consumable_code column already exists in t_consumable, skipping'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 2.8 添加 category_id 字段（如果不存在）
SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_consumable' 
    AND COLUMN_NAME = 'category_id');

SET @sql = IF(@col_exists = 0, 
    'ALTER TABLE t_consumable ADD COLUMN category_id BIGINT COMMENT ''分类ID''', 
    'SELECT ''category_id column already exists in t_consumable, skipping'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 2.9 添加 dept_id 字段（如果不存在）
SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_consumable' 
    AND COLUMN_NAME = 'dept_id');

SET @sql = IF(@col_exists = 0, 
    'ALTER TABLE t_consumable ADD COLUMN dept_id BIGINT COMMENT ''所属院系ID''', 
    'SELECT ''dept_id column already exists in t_consumable, skipping'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 2.10 添加 specification 字段（如果不存在）
SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_consumable' 
    AND COLUMN_NAME = 'specification');

SET @sql = IF(@col_exists = 0, 
    'ALTER TABLE t_consumable ADD COLUMN specification VARCHAR(200) COMMENT ''规格型号''', 
    'SELECT ''specification column already exists in t_consumable, skipping'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 2.11 添加 warning_threshold 字段（如果不存在）
SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_consumable' 
    AND COLUMN_NAME = 'warning_threshold');

SET @sql = IF(@col_exists = 0, 
    'ALTER TABLE t_consumable ADD COLUMN warning_threshold INT DEFAULT 0 COMMENT ''库存预警阈值''', 
    'SELECT ''warning_threshold column already exists in t_consumable, skipping'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 2.12 添加 image_url 字段（如果不存在）
SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_consumable' 
    AND COLUMN_NAME = 'image_url');

SET @sql = IF(@col_exists = 0, 
    'ALTER TABLE t_consumable ADD COLUMN image_url VARCHAR(500) COMMENT ''耗材图片路径''', 
    'SELECT ''image_url column already exists in t_consumable, skipping'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 2.13 添加 manager_id 字段（如果不存在）
SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_consumable' 
    AND COLUMN_NAME = 'manager_id');

SET @sql = IF(@col_exists = 0, 
    'ALTER TABLE t_consumable ADD COLUMN manager_id BIGINT COMMENT ''负责人ID''', 
    'SELECT ''manager_id column already exists in t_consumable, skipping'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 3. 检查并插入测试数据（如果不存在）
-- ============================================================

-- 3.1 检查耗材数据
SET @consumable_count = (SELECT COUNT(*) FROM t_consumable WHERE del_flag = '0' OR del_flag IS NULL);

-- 如果没有耗材数据，插入测试数据
INSERT INTO t_consumable (consumable_name, consumable_code, specification, unit, stock_quantity, warning_threshold, status, create_time, update_time, del_flag)
SELECT '试剂A', 'REAG-001', '500ml', '瓶', 100, 10, '0', NOW(), NOW(), '0'
FROM DUAL
WHERE @consumable_count = 0 AND NOT EXISTS (SELECT 1 FROM t_consumable WHERE consumable_name = '试剂A');

INSERT INTO t_consumable (consumable_name, consumable_code, specification, unit, stock_quantity, warning_threshold, status, create_time, update_time, del_flag)
SELECT '试剂B', 'REAG-002', '250ml', '瓶', 50, 5, '0', NOW(), NOW(), '0'
FROM DUAL
WHERE @consumable_count = 0 AND NOT EXISTS (SELECT 1 FROM t_consumable WHERE consumable_name = '试剂B');

INSERT INTO t_consumable (consumable_name, consumable_code, specification, unit, stock_quantity, warning_threshold, status, create_time, update_time, del_flag)
SELECT '试管', 'TUBE-001', '10ml', '支', 200, 20, '0', NOW(), NOW(), '0'
FROM DUAL
WHERE @consumable_count = 0 AND NOT EXISTS (SELECT 1 FROM t_consumable WHERE consumable_name = '试管');

-- 3.2 检查场地数据
SET @lab_room_count = (SELECT COUNT(*) FROM t_lab_room WHERE del_flag = '0' OR del_flag IS NULL);

-- 如果没有场地数据，插入测试数据
INSERT INTO t_lab_room (room_name, room_code, location, capacity, status, create_time, update_time, del_flag)
SELECT '实验室A101', 'LAB-001', '教学楼A栋1楼', 30, '0', NOW(), NOW(), '0'
FROM DUAL
WHERE @lab_room_count = 0 AND NOT EXISTS (SELECT 1 FROM t_lab_room WHERE room_name = '实验室A101');

INSERT INTO t_lab_room (room_name, room_code, location, capacity, status, create_time, update_time, del_flag)
SELECT '实验室B202', 'LAB-002', '教学楼B栋2楼', 40, '0', NOW(), NOW(), '0'
FROM DUAL
WHERE @lab_room_count = 0 AND NOT EXISTS (SELECT 1 FROM t_lab_room WHERE room_name = '实验室B202');

-- 4. 验证修复结果
-- ============================================================

-- 4.1 查看耗材预约表结构
SELECT '========== t_consumable_reservation 表结构 ==========' AS message;
DESC t_consumable_reservation;

-- 4.2 查看耗材表结构
SELECT '========== t_consumable 表结构 ==========' AS message;
DESC t_consumable;

-- 4.3 查看场地表结构
SELECT '========== t_lab_room 表结构 ==========' AS message;
DESC t_lab_room;

-- 4.4 查看耗材数据
SELECT '========== 耗材数据 ==========' AS message;
SELECT id, consumable_name, consumable_code, stock_quantity, status FROM t_consumable WHERE del_flag = '0' OR del_flag IS NULL LIMIT 10;

-- 4.5 查看场地数据
SELECT '========== 场地数据 ==========' AS message;
SELECT id, room_name, room_code, capacity, status FROM t_lab_room WHERE del_flag = '0' OR del_flag IS NULL LIMIT 10;

-- 4.6 查看耗材预约数据
SELECT '========== 耗材预约数据 ==========' AS message;
SELECT id, user_id, user_name, consumable_name, quantity, status, create_time FROM t_consumable_reservation LIMIT 10;

SELECT '========== 数据库修复完成 ==========' AS message;
