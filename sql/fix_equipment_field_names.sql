-- ========================================
-- 修复设备表字段名问题
-- ========================================
-- 问题描述：数据库中设备表的实际字段名是 equipment_name 和 equipment_no
-- 但某些SQL脚本中使用了旧字段名 equip_name 和 equip_code
-- 本脚本用于检查并修复字段名不一致的问题

-- ========================================
-- 1. 检查当前表结构
-- ========================================
SELECT '========== 当前设备表结构 ==========' AS info;
SHOW COLUMNS FROM t_equipment;

-- ========================================
-- 2. 检查是否存在旧字段名
-- ========================================
SELECT '========== 检查是否存在旧字段名 ==========' AS info;
SELECT 
    COLUMN_NAME,
    DATA_TYPE,
    IS_NULLABLE,
    COLUMN_DEFAULT,
    COLUMN_COMMENT
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 't_equipment'
    AND COLUMN_NAME IN ('equip_name', 'equip_code', 'equipment_name', 'equipment_no')
ORDER BY ORDINAL_POSITION;

-- ========================================
-- 3. 如果存在旧字段名，则重命名为新字段名
-- ========================================
-- 注意：以下操作会修改表结构，请确保已备份数据

-- 重命名 equip_name 为 equipment_name（如果存在）
SET @dbname = DATABASE();
SET @tablename = 't_equipment';
SET @columnname = 'equip_name';
SET @preparedStatement = (SELECT IF(
    (
        SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_SCHEMA = @dbname
        AND TABLE_NAME = @tablename
        AND COLUMN_NAME = @columnname
    ) > 0,
    CONCAT('ALTER TABLE ', @tablename, ' CHANGE COLUMN ', @columnname, ' equipment_name VARCHAR(100) NOT NULL COMMENT ''设备名称'''),
    'SELECT ''equip_name column does not exist, skipping rename'''
));
PREPARE alterIfExists FROM @preparedStatement;
EXECUTE alterIfExists;
DEALLOCATE PREPARE alterIfExists;

-- 重命名 equip_code 为 equipment_no（如果存在）
SET @columnname = 'equip_code';
SET @preparedStatement = (SELECT IF(
    (
        SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_SCHEMA = @dbname
        AND TABLE_NAME = @tablename
        AND COLUMN_NAME = @columnname
    ) > 0,
    CONCAT('ALTER TABLE ', @tablename, ' CHANGE COLUMN ', @columnname, ' equipment_no VARCHAR(50) COMMENT ''设备编号'''),
    'SELECT ''equip_code column does not exist, skipping rename'''
));
PREPARE alterIfExists FROM @preparedStatement;
EXECUTE alterIfExists;
DEALLOCATE PREPARE alterIfExists;

-- ========================================
-- 4. 验证修复结果
-- ========================================
SELECT '========== 修复后的设备表结构 ==========' AS info;
SHOW COLUMNS FROM t_equipment;

SELECT '========== 检查字段名是否正确 ==========' AS info;
SELECT 
    COLUMN_NAME,
    DATA_TYPE,
    IS_NULLABLE,
    COLUMN_DEFAULT,
    COLUMN_COMMENT
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 't_equipment'
    AND COLUMN_NAME IN ('equipment_name', 'equipment_no')
ORDER BY ORDINAL_POSITION;

-- ========================================
-- 5. 检查设备数据
-- ========================================
SELECT '========== 设备数据 ==========' AS info;
SELECT id, equipment_name, equipment_no, status FROM t_equipment LIMIT 10;

-- ========================================
-- 执行说明
-- ========================================
-- 1. 在MySQL客户端中执行此脚本：
--    source E:/aaaruanjian/Gongxiangyuyuyue/sql/fix_equipment_field_names.sql
-- 
-- 2. 或者直接复制SQL语句到数据库管理工具中执行
--
-- 3. 执行完成后，请重新运行初始化数据脚本：
--    source E:/aaaruanjian/Gongxiangyuyuyue/sql/init_data.sql
--    或
--    source E:/aaaruanjian/Gongxiangyuyuyue/sql/init_complete_test_data.sql
