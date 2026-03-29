-- 修复设备表结构，使其与实体类匹配（MySQL兼容版本）
-- 执行前请先备份数据

-- 1. 添加缺失的字段（使用存储过程检查字段是否存在）
DELIMITER $$

-- 创建临时存储过程添加字段
DROP PROCEDURE IF EXISTS add_column_if_not_exists$$
CREATE PROCEDURE add_column_if_not_exists()
BEGIN
    -- 添加 quantity 字段
    IF NOT EXISTS (SELECT * FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_equipment' AND COLUMN_NAME = 'quantity') THEN
        ALTER TABLE t_equipment ADD COLUMN quantity INT DEFAULT 1 COMMENT '数量' AFTER price;
    END IF;
    
    -- 添加 available_quantity 字段
    IF NOT EXISTS (SELECT * FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_equipment' AND COLUMN_NAME = 'available_quantity') THEN
        ALTER TABLE t_equipment ADD COLUMN available_quantity INT DEFAULT 1 COMMENT '可用数量' AFTER quantity;
    END IF;
    
    -- 添加 description 字段
    IF NOT EXISTS (SELECT * FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_equipment' AND COLUMN_NAME = 'description') THEN
        ALTER TABLE t_equipment ADD COLUMN description TEXT COMMENT '设备描述' AFTER available_quantity;
    END IF;
    
    -- 添加 lab_room_id 字段
    IF NOT EXISTS (SELECT * FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_equipment' AND COLUMN_NAME = 'lab_room_id') THEN
        ALTER TABLE t_equipment ADD COLUMN lab_room_id BIGINT DEFAULT NULL COMMENT '所属实验室ID' AFTER description;
    END IF;
    
    -- 添加 lab_room_name 字段
    IF NOT EXISTS (SELECT * FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_equipment' AND COLUMN_NAME = 'lab_room_name') THEN
        ALTER TABLE t_equipment ADD COLUMN lab_room_name VARCHAR(100) DEFAULT NULL COMMENT '所属实验室名称' AFTER lab_room_id;
    END IF;
    
    -- 添加 specification 字段
    IF NOT EXISTS (SELECT * FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_equipment' AND COLUMN_NAME = 'specification') THEN
        ALTER TABLE t_equipment ADD COLUMN specification VARCHAR(200) DEFAULT NULL COMMENT '规格参数' AFTER lab_room_name;
    END IF;
    
    -- 添加 supplier 字段
    IF NOT EXISTS (SELECT * FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_equipment' AND COLUMN_NAME = 'supplier') THEN
        ALTER TABLE t_equipment ADD COLUMN supplier VARCHAR(100) DEFAULT NULL COMMENT '供应商' AFTER specification;
    END IF;
    
    -- 添加 purchase_price 字段
    IF NOT EXISTS (SELECT * FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_equipment' AND COLUMN_NAME = 'purchase_price') THEN
        ALTER TABLE t_equipment ADD COLUMN purchase_price DECIMAL(10,2) DEFAULT NULL COMMENT '购买价格' AFTER supplier;
    END IF;
    
    -- 添加 category 字段
    IF NOT EXISTS (SELECT * FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_equipment' AND COLUMN_NAME = 'category') THEN
        ALTER TABLE t_equipment ADD COLUMN category VARCHAR(50) DEFAULT NULL COMMENT '设备分类' AFTER equipment_no;
    END IF;
    
    -- 添加 del_flag 字段
    IF NOT EXISTS (SELECT * FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_equipment' AND COLUMN_NAME = 'del_flag') THEN
        ALTER TABLE t_equipment ADD COLUMN del_flag CHAR(1) DEFAULT '0' COMMENT '删除标志（0正常 1删除）';
    END IF;
END$$

DELIMITER ;

-- 执行存储过程
CALL add_column_if_not_exists();

-- 删除临时存储过程
DROP PROCEDURE IF EXISTS add_column_if_not_exists;

-- 修改 status 字段长度确保足够
ALTER TABLE t_equipment MODIFY COLUMN status CHAR(1) DEFAULT '0' COMMENT '状态（0空闲 1占用 2维护中 3已报废）';

-- 查看表结构确认
DESC t_equipment;