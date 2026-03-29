-- 修复耗材表结构，使其与实体类匹配
-- 执行前请先备份数据

-- 1. 检查并添加缺失的字段
DELIMITER $$

DROP PROCEDURE IF EXISTS fix_consumable_structure$$
CREATE PROCEDURE fix_consumable_structure()
BEGIN
    -- 添加 consumable_name 字段（如果不存在）
    IF NOT EXISTS (
        SELECT * FROM information_schema.COLUMNS 
        WHERE TABLE_SCHEMA = DATABASE() 
        AND TABLE_NAME = 't_consumable' 
        AND COLUMN_NAME = 'consumable_name'
    ) THEN
        ALTER TABLE t_consumable ADD COLUMN consumable_name VARCHAR(100) NOT NULL COMMENT '耗材名称' FIRST;
    END IF;
    
    -- 添加 consumable_code 字段
    IF NOT EXISTS (
        SELECT * FROM information_schema.COLUMNS 
        WHERE TABLE_SCHEMA = DATABASE() 
        AND TABLE_NAME = 't_consumable' 
        AND COLUMN_NAME = 'consumable_code'
    ) THEN
        ALTER TABLE t_consumable ADD COLUMN consumable_code VARCHAR(50) COMMENT '耗材编号' AFTER consumable_name;
    END IF;
    
    -- 添加 stock_quantity 字段
    IF NOT EXISTS (
        SELECT * FROM information_schema.COLUMNS 
        WHERE TABLE_SCHEMA = DATABASE() 
        AND TABLE_NAME = 't_consumable' 
        AND COLUMN_NAME = 'stock_quantity'
    ) THEN
        ALTER TABLE t_consumable ADD COLUMN stock_quantity INT DEFAULT 0 COMMENT '库存数量' AFTER unit;
    END IF;
    
    -- 添加 warning_threshold 字段
    IF NOT EXISTS (
        SELECT * FROM information_schema.COLUMNS 
        WHERE TABLE_SCHEMA = DATABASE() 
        AND TABLE_NAME = 't_consumable' 
        AND COLUMN_NAME = 'warning_threshold'
    ) THEN
        ALTER TABLE t_consumable ADD COLUMN warning_threshold INT DEFAULT 0 COMMENT '库存预警阈值' AFTER stock_quantity;
    END IF;
    
    -- 添加 max_reservation 字段
    IF NOT EXISTS (
        SELECT * FROM information_schema.COLUMNS 
        WHERE TABLE_SCHEMA = DATABASE() 
        AND TABLE_NAME = 't_consumable' 
        AND COLUMN_NAME = 'max_reservation'
    ) THEN
        ALTER TABLE t_consumable ADD COLUMN max_reservation INT COMMENT '单次最大领用数量' AFTER supplier;
    END IF;
    
    -- 添加 daily_limit 字段
    IF NOT EXISTS (
        SELECT * FROM information_schema.COLUMNS 
        WHERE TABLE_SCHEMA = DATABASE() 
        AND TABLE_NAME = 't_consumable' 
        AND COLUMN_NAME = 'daily_limit'
    ) THEN
        ALTER TABLE t_consumable ADD COLUMN daily_limit INT COMMENT '每日最大领用数量' AFTER max_reservation;
    END IF;
    
    -- 添加 reservation_limit 字段
    IF NOT EXISTS (
        SELECT * FROM information_schema.COLUMNS 
        WHERE TABLE_SCHEMA = DATABASE() 
        AND TABLE_NAME = 't_consumable' 
        AND COLUMN_NAME = 'reservation_limit'
    ) THEN
        ALTER TABLE t_consumable ADD COLUMN reservation_limit INT DEFAULT 10 COMMENT '单次预约最大数量' AFTER stock_quantity;
    END IF;
    
    -- 添加 reserved_quantity 字段
    IF NOT EXISTS (
        SELECT * FROM information_schema.COLUMNS 
        WHERE TABLE_SCHEMA = DATABASE() 
        AND TABLE_NAME = 't_consumable' 
        AND COLUMN_NAME = 'reserved_quantity'
    ) THEN
        ALTER TABLE t_consumable ADD COLUMN reserved_quantity INT DEFAULT 0 COMMENT '已预约数量' AFTER reservation_limit;
    END IF;
END$$

DELIMITER ;

-- 执行存储过程
CALL fix_consumable_structure();

-- 删除临时存储过程
DROP PROCEDURE IF EXISTS fix_consumable_structure;

-- 2. 修改 name 字段为 consumable_name（如果存在 name 字段）
-- 注意：这可能需要手动执行，因为不同 MySQL 版
