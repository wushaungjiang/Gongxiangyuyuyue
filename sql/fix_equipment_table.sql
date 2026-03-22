-- 修复设备表字段名问题
-- 如果表中存在 equip_name 和 equip_code 字段，则重命名为 equipment_name 和 equipment_no

-- 检查字段是否存在并重命名
SET @dbname = DATABASE();
SET @tablename = 't_equipment';

-- 重命名 equip_name 为 equipment_name
SET @columnname = 'equip_name';
SET @preparedStatement = (SELECT IF(
  (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = @dbname AND TABLE_NAME = @tablename AND COLUMN_NAME = @columnname) > 0,
  CONCAT('ALTER TABLE ', @tablename, ' CHANGE COLUMN ', @columnname, ' equipment_name VARCHAR(100) NOT NULL COMMENT ''设备名称'''),
  'SELECT 1'
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

-- 重命名 equip_code 为 equipment_no
SET @columnname = 'equip_code';
SET @preparedStatement = (SELECT IF(
  (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = @dbname AND TABLE_NAME = @tablename AND COLUMN_NAME = @columnname) > 0,
  CONCAT('ALTER TABLE ', @tablename, ' CHANGE COLUMN ', @columnname, ' equipment_no VARCHAR(50) DEFAULT NULL COMMENT ''设备编号'''),
  'SELECT 1'
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;