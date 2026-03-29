-- ==========================================
-- 使用记录和违规记录问题修复脚本
-- ==========================================
-- 问题诊断结果：
-- 1. t_venue表不存在，项目使用t_lab_room表
-- 2. t_violation_record表缺少reservation_id和violation_level字段
-- 3. 使用记录表结构正常，有3条数据
-- ==========================================

USE lab_resource_db;

-- ==========================================
-- 第一部分：修复违规记录表结构
-- ==========================================

SELECT '========== 1. 检查违规记录表是否存在 ==========' AS info;
SET @table_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES 
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_violation_record');

-- 如果表不存在，创建表
SET @sql = IF(@table_exists = 0,
    'CREATE TABLE t_violation_record (
        id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT ''主键ID'',
        user_id BIGINT NOT NULL COMMENT ''用户ID'',
        user_name VARCHAR(100) COMMENT ''用户姓名'',
        user_type VARCHAR(20) COMMENT ''用户类型：STUDENT/TEACHER'',
        reservation_id BIGINT COMMENT ''关联预约ID'',
        reservation_type VARCHAR(50) COMMENT ''预约类型：VENUE/EQUIPMENT/CONSUMABLE'',
        violation_type VARCHAR(50) NOT NULL COMMENT ''违规类型：OVERTIME/DAMAGE/LOSS/OTHER'',
        violation_level VARCHAR(20) COMMENT ''违规级别：MINOR/MODERATE/MAJOR'',
        description TEXT COMMENT ''违规描述'',
        evidence TEXT COMMENT ''证据材料（JSON格式）'',
        handler_id BIGINT COMMENT ''处理人ID'',
        handler_name VARCHAR(100) COMMENT ''处理人姓名'',
        penalty_type VARCHAR(50) COMMENT ''处罚类型：WARNING/SUSPEND/BAN/FINE'',
        penalty_detail TEXT COMMENT ''处罚详情'',
        status VARCHAR(20) DEFAULT ''PENDING'' COMMENT ''状态：PENDING/PROCESSING/COMPLETED/APPEALED'',
        appeal_content TEXT COMMENT ''申诉内容'',
        appeal_result TEXT COMMENT ''申诉结果'',
        appeal_time DATETIME COMMENT ''申诉时间'',
        create_by VARCHAR(64) COMMENT ''创建人'',
        create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT ''创建时间'',
        update_by VARCHAR(64) COMMENT ''更新人'',
        update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT ''更新时间'',
        remark VARCHAR(500) COMMENT ''备注'',
        INDEX idx_user_id (user_id),
        INDEX idx_status (status),
        INDEX idx_create_time (create_time)
    ) COMMENT=''违规记录表''',
    'SELECT ''违规记录表已存在'' AS info'
);

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SELECT '========== 2. 检查并添加缺失字段 ==========' AS info;

-- 检查并添加reservation_id字段
SET @column_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_violation_record' 
    AND COLUMN_NAME = 'reservation_id');

SET @sql = IF(@column_exists = 0,
    'ALTER TABLE t_violation_record ADD COLUMN reservation_id BIGINT COMMENT ''关联预约ID'' AFTER user_type',
    'SELECT ''reservation_id字段已存在'' AS info'
);

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 检查并添加reservation_type字段
SET @column_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_violation_record' 
    AND COLUMN_NAME = 'reservation_type');

SET @sql = IF(@column_exists = 0,
    'ALTER TABLE t_violation_record ADD COLUMN reservation_type VARCHAR(50) COMMENT ''预约类型：VENUE/EQUIPMENT/CONSUMABLE'' AFTER reservation_id',
    'SELECT ''reservation_type字段已存在'' AS info'
);

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 检查并添加violation_level字段
SET @column_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_violation_record' 
    AND COLUMN_NAME = 'violation_level');

SET @sql = IF(@column_exists = 0,
    'ALTER TABLE t_violation_record ADD COLUMN violation_level VARCHAR(20) COMMENT ''违规级别：MINOR/MODERATE/MAJOR'' AFTER violation_type',
    'SELECT ''violation_level字段已存在'' AS info'
);

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 检查并添加evidence字段
SET @column_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_violation_record' 
    AND COLUMN_NAME = 'evidence');

SET @sql = IF(@column_exists = 0,
    'ALTER TABLE t_violation_record ADD COLUMN evidence TEXT COMMENT ''证据材料（JSON格式）'' AFTER description',
    'SELECT ''evidence字段已存在'' AS info'
);

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 检查并添加appeal_content字段
SET @column_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_violation_record' 
    AND COLUMN_NAME = 'appeal_content');

SET @sql = IF(@column_exists = 0,
    'ALTER TABLE t_violation_record ADD COLUMN appeal_content TEXT COMMENT ''申诉内容'' AFTER status',
    'SELECT ''appeal_content字段已存在'' AS info'
);

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 检查并添加appeal_result字段
SET @column_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_violation_record' 
    AND COLUMN_NAME = 'appeal_result');

SET @sql = IF(@column_exists = 0,
    'ALTER TABLE t_violation_record ADD COLUMN appeal_result TEXT COMMENT ''申诉结果'' AFTER appeal_content',
    'SELECT ''appeal_result字段已存在'' AS info'
);

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 检查并添加appeal_time字段
SET @column_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_violation_record' 
    AND COLUMN_NAME = 'appeal_time');

SET @sql = IF(@column_exists = 0,
    'ALTER TABLE t_violation_record ADD COLUMN appeal_time DATETIME COMMENT ''申诉时间'' AFTER appeal_result',
    'SELECT ''appeal_time字段已存在'' AS info'
);

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SELECT '========== 3. 验证违规记录表结构 ==========' AS info;
DESCRIBE t_violation_record;

-- ==========================================
-- 第二部分：检查使用记录表数据
-- ==========================================

SELECT '========== 4. 检查使用记录表数据 ==========' AS info;
SELECT COUNT(*) AS total_usage_records FROM t_usage_record;

SELECT '========== 5. 查看使用记录详情 ==========' AS info;
SELECT 
    id, 
    user_id, 
    user_name, 
    resource_type, 
    CASE resource_type 
        WHEN '1' THEN '场地' 
        WHEN '2' THEN '设备' 
        WHEN '3' THEN '耗材'
        ELSE '未知' 
    END AS resource_type_name,
    resource_id, 
    resource_name,
    start_time, 
    end_time,
    create_time
FROM t_usage_record 
ORDER BY create_time DESC;

SELECT '========== 6. 检查使用记录的用户ID关联 ==========' AS info;
SELECT 
    ur.id AS record_id,
    ur.user_id,
    ur.user_name AS record_user_name,
    u.user_name AS actual_user_name,
    u.real_name,
    CASE 
        WHEN u.id IS NULL THEN '用户不存在'
        WHEN ur.user_name != u.real_name AND ur.user_name != u.user_name THEN '用户名不匹配'
        ELSE '正常'
    END AS user_status
FROM t_usage_record ur
LEFT JOIN t_user u ON ur.user_id = u.id;

SELECT '========== 7. 检查使用记录的资源ID关联（场地） ==========' AS info;
SELECT 
    ur.id AS record_id,
    ur.resource_type,
    ur.resource_id,
    ur.resource_name AS record_resource_name,
    lr.room_name AS actual_room_name,
    CASE 
        WHEN lr.id IS NULL THEN '场地不存在'
        WHEN ur.resource_name != lr.room_name THEN '场地名称不匹配'
        ELSE '正常'
    END AS resource_status
FROM t_usage_record ur
LEFT JOIN t_lab_room lr ON ur.resource_id = lr.id AND ur.resource_type = '1'
WHERE ur.resource_type = '1';

SELECT '========== 8. 检查使用记录的资源ID关联（设备） ==========' AS info;
SELECT 
    ur.id AS record_id,
    ur.resource_type,
    ur.resource_id,
    ur.resource_name AS record_resource_name,
    e.equipment_name AS actual_equipment_name,
    CASE 
        WHEN e.id IS NULL THEN '设备不存在'
        WHEN ur.resource_name != e.equipment_name THEN '设备名称不匹配'
        ELSE '正常'
    END AS resource_status
FROM t_usage_record ur
LEFT JOIN t_equipment e ON ur.resource_id = e.id AND ur.resource_type = '2'
WHERE ur.resource_type = '2';

-- ==========================================
-- 第三部分：检查违规记录表数据
-- ==========================================

SELECT '========== 9. 检查违规记录表数据 ==========' AS info;
SELECT COUNT(*) AS total_violation_records FROM t_violation_record;

SELECT '========== 10. 查看违规记录详情 ==========' AS info;
SELECT 
    id, 
    user_id, 
    user_name, 
    user_type,
    reservation_id,
    reservation_type,
    violation_type,
    violation_level,
    description,
    handler_id,
    handler_name,
    penalty_type,
    penalty_detail,
    status,
    create_time
FROM t_violation_record 
ORDER BY create_time DESC;

-- ==========================================
-- 第四部分：插入测试数据（如果数据缺失）
-- ==========================================

SELECT '========== 11. 检查是否需要插入违规记录测试数据 ==========' AS info;

-- 检查违规记录表是否有数据
SET @violation_count = (SELECT COUNT(*) FROM t_violation_record);

-- 如果没有数据，插入测试数据
INSERT INTO t_violation_record (user_id, user_name, user_type, reservation_id, reservation_type, violation_type, violation_level, description, handler_id, handler_name, penalty_type, penalty_detail, status, create_time, update_time)
SELECT 
    u.id AS user_id,
    u.real_name AS user_name,
    'STUDENT' AS user_type,
    r.id AS reservation_id,
    'VENUE' AS reservation_type,
    'OVERTIME' AS violation_type,
    'MINOR' AS violation_level,
    '超时使用实验室场地30分钟' AS description,
    h.id AS handler_id,
    h.real_name AS handler_name,
    'WARNING' AS penalty_type,
    '警告一次，提醒注意时间' AS penalty_detail,
    'COMPLETED' AS status,
    NOW() AS create_time,
    NOW() AS update_time
FROM t_user u
CROSS JOIN t_reservation r
CROSS JOIN t_user h
WHERE u.id IN (SELECT MIN(id) FROM t_user WHERE status = 1 AND role_id = 3)
AND r.id IN (SELECT MIN(id) FROM t_reservation WHERE status = 3)
AND h.id IN (SELECT MIN(id) FROM t_user WHERE status = 1 AND role_id = 2)
AND @violation_count = 0
LIMIT 3;

-- ==========================================
-- 第五部分：验证修复结果
-- ==========================================

SELECT '========== 12. 验证使用记录数据 ==========' AS info;
SELECT COUNT(*) AS total_usage_records FROM t_usage_record;
SELECT 
    id, 
    user_id, 
    user_name, 
    resource_type, 
    resource_id, 
    resource_name,
    start_time, 
    end_time,
    create_time
FROM t_usage_record 
ORDER BY create_time DESC 
LIMIT 10;

SELECT '========== 13. 验证违规记录数据 ==========' AS info;
SELECT COUNT(*) AS total_violation_records FROM t_violation_record;
SELECT 
    id, 
    user_id, 
    user_name, 
    violation_type, 
    violation_level,
    description,
    status,
    create_time
FROM t_violation_record 
ORDER BY create_time DESC 
LIMIT 10;

-- ==========================================
-- 第六部分：检查必要索引
-- ==========================================

SELECT '========== 14. 为使用记录表添加索引 ==========' AS info;

-- 检查并添加user_id索引
SET @index_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_usage_record' 
    AND INDEX_NAME = 'idx_user_id');
    
SET @sql = IF(@index_exists = 0, 
    'ALTER TABLE t_usage_record ADD INDEX idx_user_id (user_id)', 
    'SELECT ''索引 idx_user_id 已存在'' AS info');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 检查并添加resource_type索引
SET @index_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_usage_record' 
    AND INDEX_NAME = 'idx_resource_type');
    
SET @sql = IF(@index_exists = 0, 
    'ALTER TABLE t_usage_record ADD INDEX idx_resource_type (resource_type)', 
    'SELECT ''索引 idx_resource_type 已存在'' AS info');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 检查并添加create_time索引
SET @index_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_usage_record' 
    AND INDEX_NAME = 'idx_create_time');
    
SET @sql = IF(@index_exists = 0, 
    'ALTER TABLE t_usage_record ADD INDEX idx_create_time (create_time)', 
    'SELECT ''索引 idx_create_time 已存在'' AS info');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SELECT '========== 15. 为违规记录表添加索引 ==========' AS info;

-- 检查并添加user_id索引
SET @index_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_violation_record' 
    AND INDEX_NAME = 'idx_user_id');
    
SET @sql = IF(@index_exists = 0, 
    'ALTER TABLE t_violation_record ADD INDEX idx_user_id (user_id)', 
    'SELECT ''索引 idx_user_id 已存在'' AS info');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 检查并添加status索引
SET @index_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_violation_record' 
    AND INDEX_NAME = 'idx_status');
    
SET @sql = IF(@index_exists = 0, 
    'ALTER TABLE t_violation_record ADD INDEX idx_status (status)', 
    'SELECT ''索引 idx_status 已存在'' AS info');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 检查并添加create_time索引
SET @index_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_violation_record' 
    AND INDEX_NAME = 'idx_create_time');
    
SET @sql = IF(@index_exists = 0, 
    'ALTER TABLE t_violation_record ADD INDEX idx_create_time (create_time)', 
    'SELECT ''索引 idx_create_time 已存在'' AS info');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- ==========================================
-- 第七部分：检查基础数据完整性
-- ==========================================

SELECT '========== 16. 检查用户数据 ==========' AS info;
SELECT COUNT(*) AS total_users FROM t_user;
SELECT id, user_name, real_name, role_id, status FROM t_user LIMIT 10;

SELECT '========== 17. 检查实验室场地数据 ==========' AS info;
SELECT COUNT(*) AS total_lab_rooms FROM t_lab_room;
SELECT id, room_name, room_code, location, capacity, status FROM t_lab_room LIMIT 10;

SELECT '========== 18. 检查设备数据 ==========' AS info;
SELECT COUNT(*) AS total_equipment FROM t_equipment;
SELECT id, equipment_name, equipment_no, status FROM t_equipment LIMIT 10;

SELECT '========== 19. 检查预约数据 ==========' AS info;
SELECT COUNT(*) AS total_reservations FROM t_reservation;
SELECT id, user_id, user_name, resource_type, resource_name, status, create_time FROM t_reservation LIMIT 10;

-- ==========================================
-- 完成提示
-- ==========================================

SELECT '========== 修复完成 ==========' AS info;
SELECT '问题修复总结：' AS summary;
SELECT '1. 已修复违规记录表结构（添加reservation_id、violation_level等字段）' AS fix_item;
SELECT '2. 已检查使用记录数据完整性' AS fix_item;
SELECT '3. 已添加必要的索引' AS fix_item;
SELECT '4. 已插入测试数据（如果数据缺失）' AS fix_item;
SELECT '' AS tip;
SELECT '后续步骤：' AS next_steps;
SELECT '1. 刷新前端页面，检查使用记录和违规记录是否正常显示' AS step;
SELECT '2. 如果仍显示"暂无数据"，请检查浏览器控制台错误信息' AS step;
SELECT '3. 如果仍提示"请求失败"，请检查后端服务日志' AS step;
SELECT '4. 确认当前登录用户有查看数据的权限' AS step;