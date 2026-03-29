-- ============================================
-- 修复所有数据库表结构问题
-- 执行前请先备份数据
-- ============================================

-- 1. 修复耗材表 t_consumable
DELIMITER $$

DROP PROCEDURE IF EXISTS fix_all_tables$$
CREATE PROCEDURE fix_all_tables()
BEGIN
    
    -- ============================================
    -- 1.1 修复耗材表：添加 consumable_name 字段（如果不存在）
    -- ============================================
    IF NOT EXISTS (
        SELECT * FROM information_schema.COLUMNS 
        WHERE TABLE_SCHEMA = DATABASE() 
        AND TABLE_NAME = 't_consumable' 
        AND COLUMN_NAME = 'consumable_name'
    ) THEN
        ALTER TABLE t_consumable ADD COLUMN consumable_name VARCHAR(100) NOT NULL COMMENT '耗材名称' FIRST;
    END IF;
    
    -- ============================================
    -- 1.2 修复耗材表：添加 consumable_code 字段（如果不存在）
    -- ============================================
    IF NOT EXISTS (
        SELECT * FROM information_schema.COLUMNS 
        WHERE TABLE_SCHEMA = DATABASE() 
        AND TABLE_NAME = 't_consumable' 
        AND COLUMN_NAME = 'consumable_code'
    ) THEN
        ALTER TABLE t_consumable ADD COLUMN consumable_code VARCHAR(50) DEFAULT NULL COMMENT '耗材编号' AFTER consumable_name;
    END IF;
    
    -- ============================================
    -- 1.3 修复耗材表：添加 stock_quantity 字段（如果不存在）
    -- ============================================
    IF NOT EXISTS (
        SELECT * FROM information_schema.COLUMNS 
        WHERE TABLE_SCHEMA = DATABASE() 
        AND TABLE_NAME = 't_consumable' 
        AND COLUMN_NAME = 'stock_quantity'
    ) THEN
        ALTER TABLE t_consumable ADD COLUMN stock_quantity INT DEFAULT 0 COMMENT '库存数量' AFTER unit;
    END IF;
    
    -- ============================================
    -- 1.4 如果存在 name 字段，重命名为 consumable_name
    -- ============================================
    IF EXISTS (
        SELECT * FROM information_schema.COLUMNS 
        WHERE TABLE_SCHEMA = DATABASE() 
        AND TABLE_NAME = 't_consumable' 
        AND COLUMN_NAME = 'name'
    ) THEN
        ALTER TABLE t_consumable CHANGE COLUMN name consumable_name VARCHAR(100) NOT NULL COMMENT '耗材名称';
    END IF;
    
    -- ============================================
    -- 1.5 如果存在 total_stock 字段，重命名为 stock_quantity
    -- ============================================
    IF EXISTS (
        SELECT * FROM information_schema.COLUMNS 
        WHERE TABLE_SCHEMA = DATABASE() 
        AND TABLE_NAME = 't_consumable' 
        AND COLUMN_NAME = 'total_stock'
    ) THEN
        ALTER TABLE t_consumable CHANGE COLUMN total_stock stock_quantity INT DEFAULT 0 COMMENT '库存数量';
    END IF;
    
    -- ============================================
    -- 1.6 添加 warning_threshold 字段（如果不存在）
    -- ============================================
    IF NOT EXISTS (
        SELECT * FROM information_schema.COLUMNS 
        WHERE TABLE_SCHEMA = DATABASE() 
        AND TABLE_NAME = 't_consumable' 
        AND COLUMN_NAME = 'warning_threshold'
    ) THEN
        ALTER TABLE t_consumable ADD COLUMN warning_threshold INT DEFAULT 0 COMMENT '库存预警阈值' AFTER stock_quantity;
    END IF;
    
    -- ============================================
    -- 1.7 添加 max_reservation 字段（如果不存在）
    -- ============================================
    IF NOT EXISTS (
        SELECT * FROM information_schema.COLUMNS 
        WHERE TABLE_SCHEMA = DATABASE() 
        AND TABLE_NAME = 't_consumable' 
        AND COLUMN_NAME = 'max_reservation'
    ) THEN
        ALTER TABLE t_consumable ADD COLUMN max_reservation INT DEFAULT NULL COMMENT '单次最大领用数量' AFTER supplier;
    END IF;
    
    -- ============================================
    -- 1.8 添加 daily_limit 字段（如果不存在）
    -- ============================================
    IF NOT EXISTS (
        SELECT * FROM information_schema.COLUMNS 
        WHERE TABLE_SCHEMA = DATABASE() 
        AND TABLE_NAME = 't_consumable' 
        AND COLUMN_NAME = 'daily_limit'
    ) THEN
        ALTER TABLE t_consumable ADD COLUMN daily_limit INT DEFAULT NULL COMMENT '每日最大领用数量' AFTER max_reservation;
    END IF;
    
    -- ============================================
    -- 2. 修复预约表 t_reservation：添加 resource_type 字段
    -- ============================================
    IF NOT EXISTS (
        SELECT * FROM information_schema.COLUMNS 
        WHERE TABLE_SCHEMA = DATABASE() 
        AND TABLE_NAME = 't_reservation' 
        AND COLUMN_NAME = 'resource_type'
    ) THEN
        ALTER TABLE t_reservation ADD COLUMN resource_type VARCHAR(1) NOT NULL DEFAULT '1' COMMENT '资源类型（1 场地 2 设备 3 耗材）' AFTER user_name;
    END IF;
    
    -- ============================================
    -- 3. 修复设备表 t_equipment
    -- ============================================
    
    -- 3.1 添加 available_quantity 字段
    IF NOT EXISTS (
        SELECT * FROM information_schema.COLUMNS 
        WHERE TABLE_SCHEMA = DATABASE() 
        AND TABLE_NAME = 't_equipment' 
        AND COLUMN_NAME = 'available_quantity'
    ) THEN
        ALTER TABLE t_equipment ADD COLUMN available_quantity INT DEFAULT 1 COMMENT '可用数量' AFTER quantity;
    END IF;
    
    -- 3.2 添加 description 字段
    IF NOT EXISTS (
        SELECT * FROM information_schema.COLUMNS 
        WHERE TABLE_SCHEMA = DATABASE() 
        AND TABLE_NAME = 't_equipment' 
        AND COLUMN_NAME = 'description'
    ) THEN
        ALTER TABLE t_equipment ADD COLUMN description TEXT DEFAULT NULL COMMENT '设备描述' AFTER available_quantity;
    END IF;
    
    -- 3.3 添加 lab_room_id 字段
    IF NOT EXISTS (
        SELECT * FROM information_schema.COLUMNS 
        WHERE TABLE_SCHEMA = DATABASE() 
        AND TABLE_NAME = 't_equipment' 
        AND COLUMN_NAME = 'lab_room_id'
    ) THEN
        ALTER TABLE t_equipment ADD COLUMN lab_room_id BIGINT DEFAULT NULL COMMENT '所属实验室 ID' AFTER description;
    END IF;
    
    -- 3.4 添加 lab_room_name 字段
    IF NOT EXISTS (
        SELECT * FROM information_schema.COLUMNS 
        WHERE TABLE_SCHEMA = DATABASE() 
        AND TABLE_NAME = 't_equipment' 
        AND COLUMN_NAME = 'lab_room_name'
    ) THEN
        ALTER TABLE t_equipment ADD COLUMN lab_room_name VARCHAR(100) DEFAULT NULL COMMENT '所属实验室名称' AFTER lab_room_id;
    END IF;
    
    -- 3.5 添加 specification 字段
    IF NOT EXISTS (
        SELECT * FROM information_schema.COLUMNS 
        WHERE TABLE_SCHEMA = DATABASE() 
        AND TABLE_NAME = 't_equipment' 
        AND COLUMN_NAME = 'specification'
    ) THEN
        ALTER TABLE t_equipment ADD COLUMN specification VARCHAR(200) DEFAULT NULL COMMENT '规格参数' AFTER lab_room_name;
    END IF;
    
    -- 3.6 添加 supplier 字段
    IF NOT EXISTS (
        SELECT * FROM information_schema.COLUMNS 
        WHERE TABLE_SCHEMA = DATABASE() 
        AND TABLE_NAME = 't_equipment' 
        AND COLUMN_NAME = 'supplier'
    ) THEN
        ALTER TABLE t_equipment ADD COLUMN supplier VARCHAR(100) DEFAULT NULL COMMENT '供应商' AFTER specification;
    END IF;
    
    -- 3.7 添加 purchase_price 字段
    IF NOT EXISTS (
        SELECT * FROM information_schema.COLUMNS 
        WHERE TABLE_SCHEMA = DATABASE() 
        AND TABLE_NAME = 't_equipment' 
        AND COLUMN_NAME = 'purchase_price'
    ) THEN
        ALTER TABLE t_equipment ADD COLUMN purchase_price DECIMAL(10,2) DEFAULT NULL COMMENT '购买价格' AFTER supplier;
    END IF;
    
    -- 3.8 添加 category 字段
    IF NOT EXISTS (
        SELECT * FROM information_schema.COLUMNS 
        WHERE TABLE_SCHEMA = DATABASE() 
        AND TABLE_NAME = 't_equipment' 
        AND COLUMN_NAME = 'category'
    ) THEN
        ALTER TABLE t_equipment ADD COLUMN category VARCHAR(50) DEFAULT NULL COMMENT '设备分类' AFTER equipment_no;
    END IF;
    
END$$

DELIMITER ;

-- 执行存储过程
CALL fix_all_tables();

-- 删除临时存储过程
DROP PROCEDURE IF EXISTS fix_all_tables;

-- ============================================
-- 验证修复结果
-- ============================================
SELECT '===== 耗材表结构 =====' AS message;
DESC t_consumable;

SELECT '===== 预约表结构 =====' AS message;
DESC t_reservation;

SELECT '===== 设备表结构 =====' AS message;
DESC t_equipment;

SELECT '===== 数据库修复完成 =====' AS message;
