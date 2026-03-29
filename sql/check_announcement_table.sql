-- 检查公告表结构
SELECT '检查公告表 t_announcement' as check_item;

-- 检查表是否存在
SELECT TABLE_NAME, TABLE_COMMENT 
FROM information_schema.TABLES 
WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_announcement';

-- 查看列信息
SELECT COLUMN_NAME, DATA_TYPE, IS_NULLABLE, COLUMN_DEFAULT, COLUMN_COMMENT
FROM information_schema.COLUMNS 
WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_announcement'
ORDER BY ORDINAL_POSITION;

-- 检查现有数据
SELECT COUNT(*) as total_count FROM t_announcement;
SELECT id, title, type, status, publisher_name, publish_time, create_time 
FROM t_announcement 
ORDER BY create_time DESC 
LIMIT 10;
