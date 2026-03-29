-- =====================================================
-- 修复 t_reservation 表结构（兼容旧版本MySQL）
-- 执行前请先备份数据：mysqldump -u root -p database_name t_reservation > t_reservation_backup.sql
-- =====================================================

-- 使用存储过程安全添加字段（如果字段不存在则添加）
DELIMITER $$

DROP PROCEDURE IF EXISTS add_column_if_not_exists$$

CREATE PROCEDURE add_column_if_not_exists(
    IN table_name_param VARCHAR(100),
    IN column_name_param VARCHAR(100),
    IN column_definition VARCHAR(500)
)
BEGIN
    DECLARE column_exists INT DEFAULT 0;
    
    -- 检查字段是否存在
    SELECT COUNT(*) INTO column_exists
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = table_name_param
      AND COLUMN_NAME = column_name_param;
    
    -- 如果字段不存在，则添加
    IF column_exists = 0 THEN
        SET @sql = CONCAT('ALTER TABLE ', table_name_param, ' ADD COLUMN ', column_name_param, ' ', column_definition);
        PREPARE stmt FROM @sql;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
        SELECT CONCAT('字段 ', column_name_param, ' 已成功添加') AS result;
    ELSE
        SELECT CONCAT('字段 ', column_name_param, ' 已存在，跳过添加') AS result;
    END IF;
END$$

DELIMITER ;

-- =====================================================
-- 开始修复表结构
-- =====================================================

-- 1. 添加删除标记字段
CALL add_column_if_not_exists('t_reservation', 'del_flag', "CHAR(1) DEFAULT '0' COMMENT '删除标记（0-未删除，1-已删除）'");

-- 2. 添加超时相关字段
CALL add_column_if_not_exists('t_reservation', 'is_overtime', "CHAR(1) DEFAULT '0' COMMENT '是否超时（0否 1是）'");
CALL add_column_if_not_exists('t_reservation', 'overtime_minutes', 'INT DEFAULT 0 COMMENT '超时时间（分钟）'');

-- 3. 添加安全确认相关字段
CALL add_column_if_not_exists('t_reservation', 'safety_confirm_time', 'DATETIME DEFAULT NULL COMMENT '安全须知确认时间'');

-- 4. 添加取消相关字段
CALL add_column_if_not_exists('t_reservation', 'cancel_reason', 'VARCHAR(500) DEFAULT NULL COMMENT '取消原因'');
CALL add_column_if_not_exists('t_reservation', 'cancel_time', 'DATETIME DEFAULT NULL COMMENT '取消时间'');
CALL add_column_if_not_exists('t_reservation', 'cancelled_by', 'VARCHAR(50) DEFAULT NULL COMMENT '取消人'');
CALL add_column_if_not_exists('t_reservation', 'cancelled_by_id', 'BIGINT DEFAULT NULL COMMENT '取消人ID'');

-- 5. 添加提醒相关字段
CALL add_column_if_not_exists('t_reservation', 'reminder_sent', 'TINYINT DEFAULT 0 COMMENT '是否已发送提醒（0否 1是）'');

-- =====================================================
-- 清理存储过程
-- =====================================================
DROP PROCEDURE IF EXISTS add_column_if_not_exists;

-- =====================================================
-- 验证表结构
-- =====================================================
DESC t_reservation;

-- 查看表创建语句
SHOW CREATE TABLE t_reservation;

-- 查询当前表中的数据数量
SELECT COUNT(*) AS total_records FROM t_reservation;

-- 查询当前表中的用户ID分布
SELECT user_id, COUNT(*) AS count FROM t_reservation GROUP BY user_id;
