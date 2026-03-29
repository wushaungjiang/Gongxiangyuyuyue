-- ==========================================
-- 使用记录和违规记录综合诊断修复脚本
-- ==========================================
-- 问题：
-- 1. 使用记录页面显示"暂无数据"，但数据库有3条数据
-- 2. 违规记录页面提示"请求失败，加载违规记录失败"
-- 3. 违规管理页面显示"暂无数据"
-- ==========================================

USE lab_resource_db;

-- ==========================================
-- 第一部分：诊断 - 使用记录表
-- ==========================================

SELECT '========== 1. 检查使用记录表是否存在 ==========' as info;
SHOW TABLES LIKE 't_usage_record';

SELECT '========== 2. 检查使用记录表结构 ==========' as info;
DESCRIBE t_usage_record;

SELECT '========== 3. 检查使用记录表数据量 ==========' as info;
SELECT COUNT(*) as total_usage_records FROM t_usage_record;

SELECT '========== 4. 查看所有使用记录数据 ==========' as info;
SELECT 
    id, 
    user_id, 
    user_name, 
    resource_type, 
    resource_id, 
    resource_name,
    start_time, 
    end_time, 
    usage_content,
    create_time,
    update_time
FROM t_usage_record 
ORDER BY create_time DESC;

SELECT '========== 5. 检查使用记录的用户ID关联 ==========' as info;
SELECT 
    ur.id as record_id,
    ur.user_id,
    ur.user_name as record_user_name,
    u.user_name as actual_user_name,
    u.real_name,
    CASE 
        WHEN u.id IS NULL THEN '用户不存在'
        WHEN ur.user_name != u.user_name THEN '用户名不匹配'
        ELSE '正常'
    END as user_status
FROM t_usage_record ur
LEFT JOIN t_user u ON ur.user_id = u.id;

SELECT '========== 6. 检查使用记录的资源ID关联 ==========' as info;
-- 检查场地资源
SELECT 
    ur.id as record_id,
    ur.resource_type,
    ur.resource_id,
    ur.resource_name as record_resource_name,
    v.venue_name as actual_venue_name,
    CASE 
        WHEN v.id IS NULL THEN '场地不存在'
        WHEN ur.resource_name != v.venue_name THEN '场地名称不匹配'
        ELSE '正常'
    END as resource_status
FROM t_usage_record ur
LEFT JOIN t_venue v ON ur.resource_id = v.id AND ur.resource_type = '1'
WHERE ur.resource_type = '1';

-- 检查设备资源
SELECT 
    ur.id as record_id,
    ur.resource_type,
    ur.resource_id,
    ur.resource_name as record_resource_name,
    e.equipment_name as actual_equipment_name,
    CASE 
        WHEN e.id IS NULL THEN '设备不存在'
        WHEN ur.resource_name != e.equipment_name THEN '设备名称不匹配'
        ELSE '正常'
    END as resource_status
FROM t_usage_record ur
LEFT JOIN t_equipment e ON ur.resource_id = e.id AND ur.resource_type = '2'
WHERE ur.resource_type = '2';

-- ==========================================
-- 第二部分：诊断 - 违规记录表
-- ==========================================

SELECT '========== 7. 检查违规记录表是否存在 ==========' as info;
SHOW TABLES LIKE 't_violation_record';

SELECT '========== 8. 检查违规记录表结构 ==========' as info;
DESCRIBE t_violation_record;

SELECT '========== 9. 检查违规记录表数据量 ==========' as info;
SELECT COUNT(*) as total_violation_records FROM t_violation_record;

SELECT '========== 10. 查看所有违规记录数据 ==========' as info;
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
    create_time,
    update_time
FROM t_violation_record 
ORDER BY create_time DESC;

SELECT '========== 11. 检查违规记录的用户ID关联 ==========' as info;
SELECT 
    vr.id as record_id,
    vr.user_id,
    vr.user_name as record_user_name,
    u.user_name as actual_user_name,
    u.real_name,
    CASE 
        WHEN u.id IS NULL THEN '用户不存在'
        WHEN vr.user_name != u.user_name THEN '用户名不匹配'
        ELSE '正常'
    END as user_status
FROM t_violation_record vr
LEFT JOIN t_user u ON vr.user_id = u.id;

SELECT '========== 12. 检查违规记录的预约ID关联 ==========' as info;
SELECT 
    vr.id as record_id,
    vr.reservation_id,
    vr.reservation_type,
    r.resource_name,
    r.status as reservation_status,
    CASE 
        WHEN r.id IS NULL THEN '预约不存在'
        ELSE '正常'
    END as reservation_status_check
FROM t_violation_record vr
LEFT JOIN t_reservation r ON vr.reservation_id = r.id;

-- ==========================================
-- 第三部分：诊断 - 字段类型和索引检查
-- ==========================================

SELECT '========== 13. 检查使用记录表索引 ==========' as info;
SHOW INDEX FROM t_usage_record;

SELECT '========== 14. 检查违规记录表索引 ==========' as info;
SHOW INDEX FROM t_violation_record;

SELECT '========== 15. 检查使用记录表字段类型 ==========' as info;
SELECT 
    COLUMN_NAME,
    COLUMN_TYPE,
    IS_NULLABLE,
    COLUMN_DEFAULT,
    COLUMN_COMMENT
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = 'lab_resource_db'
AND TABLE_NAME = 't_usage_record'
ORDER BY ORDINAL_POSITION;

SELECT '========== 16. 检查违规记录表字段类型 ==========' as info;
SELECT 
    COLUMN_NAME,
    COLUMN_TYPE,
    IS_NULLABLE,
    COLUMN_DEFAULT,
    COLUMN_COMMENT
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = 'lab_resource_db'
AND TABLE_NAME = 't_violation_record'
ORDER BY ORDINAL_POSITION;

-- ==========================================
-- 第四部分：诊断 - 检查必要字段是否存在
-- ==========================================

SELECT '========== 17. 检查使用记录表必要字段 ==========' as info;
SELECT 
    CASE 
        WHEN COUNT(*) = 17 THEN '字段完整'
        ELSE CONCAT('缺少字段，当前有 ', COUNT(*), ' 个字段，应有 17 个字段')
    END as field_check
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = 'lab_resource_db'
AND TABLE_NAME = 't_usage_record';

SELECT '========== 18. 检查违规记录表必要字段 ==========' as info;
SELECT 
    CASE 
        WHEN COUNT(*) >= 20 THEN '字段完整'
        ELSE CONCAT('可能缺少字段，当前有 ', COUNT(*), ' 个字段')
    END as field_check
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = 'lab_resource_db'
AND TABLE_NAME = 't_violation_record';

-- ==========================================
-- 第五部分：修复 - 添加缺失索引
-- ==========================================

SELECT '========== 19. 为使用记录表添加索引 ==========' as info;

-- 检查并添加user_id索引
SET @index_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS 
    WHERE TABLE_SCHEMA = 'lab_resource_db' 
    AND TABLE_NAME = 't_usage_record' 
    AND INDEX_NAME = 'idx_user_id');
    
SET @sql = IF(@index_exists = 0, 
    'ALTER TABLE t_usage_record ADD INDEX idx_user_id (user_id)', 
    'SELECT ''索引 idx_user_id 已存在'' as info');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 检查并添加resource_type索引
SET @index_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS 
    WHERE TABLE_SCHEMA = 'lab_resource_db' 
    AND TABLE_NAME = 't_usage_record' 
    AND INDEX_NAME = 'idx_resource_type');
    
SET @sql = IF(@index_exists = 0, 
    'ALTER TABLE t_usage_record ADD INDEX idx_resource_type (resource_type)', 
    'SELECT ''索引 idx_resource_type 已存在'' as info');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 检查并添加create_time索引
SET @index_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS 
    WHERE TABLE_SCHEMA = 'lab_resource_db' 
    AND TABLE_NAME = 't_usage_record' 
    AND INDEX_NAME = 'idx_create_time');
    
SET @sql = IF(@index_exists = 0, 
    'ALTER TABLE t_usage_record ADD INDEX idx_create_time (create_time)', 
    'SELECT ''索引 idx_create_time 已存在'' as info');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SELECT '========== 20. 为违规记录表添加索引 ==========' as info;

-- 检查并添加user_id索引
SET @index_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS 
    WHERE TABLE_SCHEMA = 'lab_resource_db' 
    AND TABLE_NAME = 't_violation_record' 
    AND INDEX_NAME = 'idx_user_id');
    
SET @sql = IF(@index_exists = 0, 
    'ALTER TABLE t_violation_record ADD INDEX idx_user_id (user_id)', 
    'SELECT ''索引 idx_user_id 已存在'' as info');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 检查并添加status索引
SET @index_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS 
    WHERE TABLE_SCHEMA = 'lab_resource_db' 
    AND TABLE_NAME = 't_violation_record' 
    AND INDEX_NAME = 'idx_status');
    
SET @sql = IF(@index_exists = 0, 
    'ALTER TABLE t_violation_record ADD INDEX idx_status (status)', 
    'SELECT ''索引 idx_status 已存在'' as info');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 检查并添加create_time索引
SET @index_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS 
    WHERE TABLE_SCHEMA = 'lab_resource_db' 
    AND TABLE_NAME = 't_violation_record' 
    AND INDEX_NAME = 'idx_create_time');
    
SET @sql = IF(@index_exists = 0, 
    'ALTER TABLE t_violation_record ADD INDEX idx_create_time (create_time)', 
    'SELECT ''索引 idx_create_time 已存在'' as info');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- ==========================================
-- 第六部分：修复 - 插入测试数据（如果数据缺失）
-- ==========================================

SELECT '========== 21. 检查是否需要插入使用记录测试数据 ==========' as info;

-- 检查使用记录表是否有数据
SET @usage_count = (SELECT COUNT(*) FROM t_usage_record);

-- 如果没有数据，插入测试数据
INSERT INTO t_usage_record (user_id, user_name, resource_type, resource_id, resource_name, start_time, end_time, usage_content, create_by, create_time, update_by, update_time, remark)
SELECT 
    u.id as user_id,
    u.real_name as user_name,
    '1' as resource_type,
    v.id as resource_id,
    v.venue_name as resource_name,
    DATE_SUB(NOW(), INTERVAL 2 HOUR) as start_time,
    DATE_SUB(NOW(), INTERVAL 1 HOUR) as end_time,
    '实验操作' as usage_content,
    u.user_name as create_by,
    NOW() as create_time,
    u.user_name as update_by,
    NOW() as update_time,
    '测试数据' as remark
FROM t_user u
CROSS JOIN t_venue v
WHERE u.id IN (SELECT MIN(id) FROM t_user WHERE status = 1)
AND v.id IN (SELECT MIN(id) FROM t_venue WHERE status = 1)
AND @usage_count = 0
LIMIT 3;

-- 插入设备使用记录
INSERT INTO t_usage_record (user_id, user_name, resource_type, resource_id, resource_name, start_time, end_time, usage_content, create_by, create_time, update_by, update_time, remark)
SELECT 
    u.id as user_id,
    u.real_name as user_name,
    '2' as resource_type,
    e.id as resource_id,
    e.equipment_name as resource_name,
    DATE_SUB(NOW(), INTERVAL 3 HOUR) as start_time,
    DATE_SUB(NOW(), INTERVAL 2 HOUR) as end_time,
    '设备使用测试' as usage_content,
    u.user_name as create_by,
    NOW() as create_time,
    u.user_name as update_by,
    NOW() as update_time,
    '测试数据' as remark
FROM t_user u
CROSS JOIN t_equipment e
WHERE u.id IN (SELECT MIN(id) FROM t_user WHERE status = 1)
AND e.id IN (SELECT MIN(id) FROM t_equipment WHERE status = 1)
AND @usage_count = 0
LIMIT 2;

SELECT '========== 22. 检查是否需要插入违规记录测试数据 ==========' as info;

-- 检查违规记录表是否有数据
SET @violation_count = (SELECT COUNT(*) FROM t_violation_record);

-- 如果没有数据，插入测试数据
INSERT INTO t_violation_record (user_id, user_name, user_type, reservation_id, reservation_type, violation_type, violation_level, description, handler_id, handler_name, penalty_type, penalty_detail, status, create_time, update_time)
SELECT 
    u.id as user_id,
    u.real_name as user_name,
    'STUDENT' as user_type,
    r.id as reservation_id,
    'VENUE' as reservation_type,
    'OVERTIME' as violation_type,
    'MINOR' as violation_level,
    '超时使用实验室场地30分钟' as description,
    h.id as handler_id,
    h.real_name as handler_name,
    'WARNING' as penalty_type,
    '警告一次，提醒注意时间' as penalty_detail,
    'COMPLETED' as status,
    NOW() as create_time,
    NOW() as update_time
FROM t_user u
CROSS JOIN t_reservation r
CROSS JOIN t_user h
WHERE u.id IN (SELECT MIN(id) FROM t_user WHERE status = 1 AND role_id = 3)
AND r.id IN (SELECT MIN(id) FROM t_reservation WHERE status = 3)
AND h.id IN (SELECT MIN(id) FROM t_user WHERE status = 1 AND role_id = 2)
AND @violation_count = 0
LIMIT 3;

-- ==========================================
-- 第七部分：验证修复结果
-- ==========================================

SELECT '========== 23. 验证使用记录数据 ==========' as info;
SELECT COUNT(*) as total_usage_records FROM t_usage_record;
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

SELECT '========== 24. 验证违规记录数据 ==========' as info;
SELECT COUNT(*) as total_violation_records FROM t_violation_record;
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

SELECT '========== 诊断和修复完成 ==========' as info;
SELECT '如果使用记录页面仍显示"暂无数据"，请检查：' as tip;
SELECT '1. 后端服务是否正常运行' as tip;
SELECT '2. 前端API请求路径是否正确（/api/usage-records）' as tip;
SELECT '3. 浏览器控制台是否有错误信息' as tip;
SELECT '4. 用户权限是否正确' as tip;
SELECT '' as tip;
SELECT '如果违规记录页面仍提示"请求失败"，请检查：' as tip;
SELECT '1. 后端服务是否正常运行' as tip;
SELECT '2. 前端API请求路径是否正确（/api/violation）' as tip;
SELECT '3. 浏览器控制台是否有错误信息' as tip;
SELECT '4. 用户权限是否正确（需要TEACHER或ADMIN角色）' as tip;