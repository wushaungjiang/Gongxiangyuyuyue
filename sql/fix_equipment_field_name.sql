-- ========================================
-- 修复设备表字段名问题
-- ========================================
-- 问题：数据库中设备表的实际字段名是equipment_name，但某些SQL脚本使用了equip_name
-- 解决：确保数据库字段名为equipment_name，并修复所有相关字段

-- ========================================
-- 1. 检查当前表结构
-- ========================================
SELECT '========== 当前设备表结构 ==========' AS info;
SHOW COLUMNS FROM t_equipment;

-- ========================================
-- 2. 重命名字段（如果需要）
-- ========================================
-- 检查是否存在 equip_name 列，如果存在则重命名
SET @dbname = DATABASE();
SET @tablename = 't_equipment';
SET @columnname_old = 'equip_name';
SET @columnname_new = 'equipment_name';
SET @preparedStatement = (SELECT IF(
    (
        SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_SCHEMA = @dbname
        AND TABLE_NAME = @tablename
        AND COLUMN_NAME = @columnname_old
    ) > 0,
    CONCAT('ALTER TABLE ', @tablename, ' CHANGE COLUMN ', @columnname_old, ' ', @columnname_new, ' VARCHAR(100) NOT NULL COMMENT ''设备名称'''),
    'SELECT ''equip_name column does not exist, checking equipment_name...'''
));
PREPARE alterIfExists FROM @preparedStatement;
EXECUTE alterIfExists;
DEALLOCATE PREPARE alterIfExists;

-- 检查是否存在 equip_code 列，如果存在则重命名
SET @columnname_old = 'equip_code';
SET @columnname_new = 'equipment_no';
SET @preparedStatement = (SELECT IF(
    (
        SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_SCHEMA = @dbname
        AND TABLE_NAME = @tablename
        AND COLUMN_NAME = @columnname_old
    ) > 0,
    CONCAT('ALTER TABLE ', @tablename, ' CHANGE COLUMN ', @columnname_old, ' ', @columnname_new, ' VARCHAR(50) COMMENT ''设备编号'''),
    'SELECT ''equip_code column does not exist, checking equipment_no...'''
));
PREPARE alterIfExists FROM @preparedStatement;
EXECUTE alterIfExists;
DEALLOCATE PREPARE alterIfExists;

-- ========================================
-- 3. 确认字段名已修复
-- ========================================
SELECT '========== 修复后的设备表结构 ==========' AS info;
SHOW COLUMNS FROM t_equipment;

-- ========================================
-- 4. 查看现有设备数据
-- ========================================
SELECT '========== 现有设备数据 ==========' AS info;
SELECT id, equipment_name, equipment_no, model, brand, status FROM t_equipment LIMIT 10;
