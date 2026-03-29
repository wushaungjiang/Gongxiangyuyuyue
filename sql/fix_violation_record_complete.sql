-- =====================================================
-- 违规记录表完整修复脚本（幂等性）
-- 作者：deqi1
-- 日期：2026-03-26
-- 说明：此脚本将修复违规记录表结构、添加缺失字段、插入测试数据
-- 特性：支持重复执行，不会报错
-- =====================================================

USE `lab_resource_db`;

-- ==========================================
-- 第一部分：诊断当前表结构
-- ==========================================

SELECT '========== 1. 诊断违规记录表当前结构 ==========' AS info;
SELECT 
    COLUMN_NAME,
    COLUMN_TYPE,
    IS_NULLABLE,
    COLUMN_DEFAULT,
    COLUMN_COMMENT
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
AND TABLE_NAME = 't_violation_record'
ORDER BY ORDINAL_POSITION;

SELECT '========== 2. 检查违规记录表是否存在 ==========' AS info;
SET @table_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES 
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_violation_record');

SELECT IF(@table_exists > 0, '违规记录表已存在', '违规记录表不存在，将创建') AS table_status;

-- ==========================================
-- 第二部分：创建或修复违规记录表结构
-- ==========================================

SELECT '========== 3. 创建违规记录表（如果不存在） ==========' AS info;

-- 如果表不存在，创建完整的表结构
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
        del_flag VARCHAR(1) DEFAULT ''0'' COMMENT ''删除标志（0存在 1删除）'',
        INDEX idx_user_id (user_id),
        INDEX idx_status (status),
        INDEX idx_create_time (create_time)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT=''违规记录表''',
    'SELECT ''违规记录表已存在，跳过创建'' AS info'
);

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- ==========================================
-- 第三部分：添加缺失字段（幂等性）
-- ==========================================

SELECT '========== 4. 检查并添加缺失字段 ==========' AS info;

-- 检查并添加 reservation_id 字段
SET @column_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_violation_record' 
    AND COLUMN_NAME = 'reservation_id');

SET @sql = IF(@column_exists = 0,
    'ALTER TABLE t_violation_record ADD COLUMN reservation_id BIGINT COMMENT ''关联预约ID''',
    'SELECT ''字段 reservation_id 已存在'' AS info'
);

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 检查并添加 reservation_type 字段
SET @column_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_violation_record' 
    AND COLUMN_NAME = 'reservation_type');

SET @sql = IF(@column_exists = 0,
    'ALTER TABLE t_violation_record ADD COLUMN reservation_type VARCHAR(50) COMMENT ''预约类型：VENUE/EQUIPMENT/CONSUMABLE''',
    'SELECT ''字段 reservation_type 已存在'' AS info'
);

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 检查并添加 violation_level 字段
SET @column_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_violation_record' 
    AND COLUMN_NAME = 'violation_level');

SET @sql = IF(@column_exists = 0,
    'ALTER TABLE t_violation_record ADD COLUMN violation_level VARCHAR(20) COMMENT ''违规级别：MINOR/MODERATE/MAJOR''',
    'SELECT ''字段 violation_level 已存在'' AS info'
);

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 检查并添加 description 字段（关键修复）
SET @column_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_violation_record' 
    AND COLUMN_NAME = 'description');

SET @sql = IF(@column_exists = 0,
    'ALTER TABLE t_violation_record ADD COLUMN description TEXT COMMENT ''违规描述''',
    'SELECT ''字段 description 已存在'' AS info'
);

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 检查并添加 evidence 字段（关键修复）
SET @column_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_violation_record' 
    AND COLUMN_NAME = 'evidence');

SET @sql = IF(@column_exists = 0,
    'ALTER TABLE t_violation_record ADD COLUMN evidence TEXT COMMENT ''证据材料（JSON格式）''',
    'SELECT ''字段 evidence 已存在'' AS info'
);

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 检查并添加 appeal_content 字段
SET @column_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_violation_record' 
    AND COLUMN_NAME = 'appeal_content');

SET @sql = IF(@column_exists = 0,
    'ALTER TABLE t_violation_record ADD COLUMN appeal_content TEXT COMMENT ''申诉内容''',
    'SELECT ''字段 appeal_content 已存在'' AS info'
);

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 检查并添加 appeal_result 字段
SET @column_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_violation_record' 
    AND COLUMN_NAME = 'appeal_result');

SET @sql = IF(@column_exists = 0,
    'ALTER TABLE t_violation_record ADD COLUMN appeal_result TEXT COMMENT ''申诉结果''',
    'SELECT ''字段 appeal_result 已存在'' AS info'
);

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 检查并添加 appeal_time 字段
SET @column_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_violation_record' 
    AND COLUMN_NAME = 'appeal_time');

SET @sql = IF(@column_exists = 0,
    'ALTER TABLE t_violation_record ADD COLUMN appeal_time DATETIME COMMENT ''申诉时间''',
    'SELECT ''字段 appeal_time 已存在'' AS info'
);

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 检查并添加 del_flag 字段
SET @column_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_violation_record' 
    AND COLUMN_NAME = 'del_flag');

SET @sql = IF(@column_exists = 0,
    'ALTER TABLE t_violation_record ADD COLUMN del_flag VARCHAR(1) DEFAULT ''0'' COMMENT ''删除标志（0存在 1删除）''',
    'SELECT ''字段 del_flag 已存在'' AS info'
);

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SELECT '========== 5. 验证修复后的表结构 ==========' AS info;
DESCRIBE t_violation_record;

-- ==========================================
-- 第四部分：检查用户角色表结构
-- ==========================================

SELECT '========== 6. 检查用户角色表结构 ==========' AS info;

-- 检查 t_user 表是否有 role_id 字段
SET @user_role_column_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 't_user' 
    AND COLUMN_NAME = 'role_id');

SELECT IF(@user_role_column_exists > 0, 
    't_user 表存在 role_id 字段', 
    't_user 表不存在 role_id 字段，将使用 t_user_role 关联表') AS user_role_status;

-- 查看角色表数据
SELECT '========== 7. 查看角色表数据 ==========' AS info;
SELECT id, role_name, role_key, status FROM t_role ORDER BY id;

-- 查看用户角色关联表数据
SELECT '========== 8. 查看用户角色关联表数据 ==========' AS info;
SELECT 
    ur.user_id,
    u.user_name,
    u.real_name,
    ur.role_id,
    r.role_name,
    r.role_key
FROM t_user_role ur
LEFT JOIN t_user u ON ur.user_id = u.id
LEFT JOIN t_role r ON ur.role_id = r.id
ORDER BY ur.user_id
LIMIT 20;

-- ==========================================
-- 第五部分：插入测试数据（如果数据缺失）
-- ==========================================

SELECT '========== 9. 检查违规记录数据量 ==========' AS info;
SET @violation_count = (SELECT COUNT(*) FROM t_violation_record);
SELECT @violation_count AS current_violation_count;

-- 如果违规记录表为空，插入测试数据
SELECT '========== 10. 插入测试数据（如果表为空） ==========' AS info;

-- 使用临时表方式插入数据，避免重复插入
DROP TEMPORARY TABLE IF EXISTS temp_violation_data;

CREATE TEMPORARY TABLE temp_violation_data (
    user_id BIGINT,
    user_name VARCHAR(100),
    user_type VARCHAR(20),
    reservation_id BIGINT,
    reservation_type VARCHAR(50),
    violation_type VARCHAR(50),
    violation_level VARCHAR(20),
    description TEXT,
    handler_id BIGINT,
    handler_name VARCHAR(100),
    penalty_type VARCHAR(50),
    penalty_detail TEXT,
    status VARCHAR(20)
);

-- 插入测试数据到临时表
-- 数据1：学生超时使用场地
INSERT INTO temp_violation_data
SELECT 
    u.id AS user_id,
    u.real_name AS user_name,
    'STUDENT' AS user_type,
    IFNULL((SELECT id FROM t_reservation WHERE status = 3 LIMIT 1), 1) AS reservation_id,
    'VENUE' AS reservation_type,
    'OVERTIME' AS violation_type,
    'MINOR' AS violation_level,
    '超时使用实验室场地30分钟，未按时归还' AS description,
    h.id AS handler_id,
    h.real_name AS handler_name,
    'WARNING' AS penalty_type,
    '警告一次，提醒注意时间管理' AS penalty_detail,
    'COMPLETED' AS status
FROM t_user u
INNER JOIN t_user_role ur ON u.id = ur.user_id
INNER JOIN t_role r ON ur.role_id = r.id
CROSS JOIN t_user h
INNER JOIN t_user_role hr ON h.id = hr.user_id
INNER JOIN t_role hr_role ON hr.role_id = hr_role.id
WHERE r.role_key = 'student'
AND hr_role.role_key IN ('teacher', 'admin', 'lab_manager')
AND u.del_flag = '0'
AND h.del_flag = '0'
LIMIT 1;

-- 数据2：学生损坏设备
INSERT INTO temp_violation_data
SELECT 
    u.id AS user_id,
    u.real_name AS user_name,
    'STUDENT' AS user_type,
    IFNULL((SELECT id FROM t_reservation WHERE status = 3 LIMIT 1), 2) AS reservation_id,
    'EQUIPMENT' AS reservation_type,
    'DAMAGE' AS violation_type,
    'MODERATE' AS violation_level,
    '使用实验设备不当，导致设备轻微损坏' AS description,
    h.id AS handler_id,
    h.real_name AS handler_name,
    'FINE' AS penalty_type,
    '罚款200元，并参加设备使用培训' AS penalty_detail,
    'PROCESSING' AS status
FROM t_user u
INNER JOIN t_user_role ur ON u.id = ur.user_id
INNER JOIN t_role r ON ur.role_id = r.id
CROSS JOIN t_user h
INNER JOIN t_user_role hr ON h.id = hr.user_id
INNER JOIN t_role hr_role ON hr.role_id = hr_role.id
WHERE r.role_key = 'student'
AND hr_role.role_key IN ('teacher', 'admin', 'lab_manager')
AND u.del_flag = '0'
AND h.del_flag = '0'
AND u.id NOT IN (SELECT user_id FROM temp_violation_data)
LIMIT 1;

-- 数据3：学生丢失耗材
INSERT INTO temp_violation_data
SELECT 
    u.id AS user_id,
    u.real_name AS user_name,
    'STUDENT' AS user_type,
    IFNULL((SELECT id FROM t_reservation WHERE status = 3 LIMIT 1), 3) AS reservation_id,
    'CONSUMABLE' AS reservation_type,
    'LOSS' AS violation_type,
    'MINOR' AS violation_level,
    '丢失实验耗材，未按规定归还' AS description,
    h.id AS handler_id,
    h.real_name AS handler_name,
    'WARNING' AS penalty_type,
    '警告一次，需照价赔偿' AS penalty_detail,
    'PENDING' AS status
FROM t_user u
INNER JOIN t_user_role ur ON u.id = ur.user_id
INNER JOIN t_role r ON ur.role_id = r.id
CROSS JOIN t_user h
INNER JOIN t_user_role hr ON h.id = hr.user_id
INNER JOIN t_role hr_role ON hr.role_id = hr_role.id
WHERE r.role_key = 'student'
AND hr_role.role_key IN ('teacher', 'admin', 'lab_manager')
AND u.del_flag = '0'
AND h.del_flag = '0'
AND u.id NOT IN (SELECT user_id FROM temp_violation_data)
LIMIT 1;

-- 从临时表插入到正式表（仅当正式表为空时）
INSERT INTO t_violation_record (
    user_id, user_name, user_type, reservation_id, reservation_type,
    violation_type, violation_level, description, handler_id, handler_name,
    penalty_type, penalty_detail, status, create_time, update_time
)
SELECT 
    user_id, user_name, user_type, reservation_id, reservation_type,
    violation_type, violation_level, description, handler_id, handler_name,
    penalty_type, penalty_detail, status, NOW(), NOW()
FROM temp_violation_data
WHERE @violation_count = 0;

-- 清理临时表
DROP TEMPORARY TABLE IF EXISTS temp_violation_data;

-- ==========================================
-- 第六部分：添加必要的索引（幂等性）
-- ==========================================

SELECT '========== 11. 检查并添加索引 ==========' AS info;

-- 检查并添加 user_id 索引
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

-- 检查并添加 status 索引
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

-- 检查并添加 create_time 索引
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
-- 第七部分：验证修复结果
-- ==========================================

SELECT '========== 12. 验证修复结果 ==========' AS info;

-- 查看修复后的表结构
SELECT '修复后的表结构：' AS info;
SELECT 
    COLUMN_NAME,
    COLUMN_TYPE,
    IS_NULLABLE,
    COLUMN_DEFAULT,
    COLUMN_COMMENT
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
AND TABLE_NAME = 't_violation_record'
ORDER BY ORDINAL_POSITION;

-- 查看数据量
SELECT '违规记录数据量：' AS info;
SELECT COUNT(*) AS total_violation_records FROM t_violation_record;

-- 查看详细数据
SELECT '违规记录详细数据：' AS info;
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
    status,
    create_time
FROM t_violation_record 
ORDER BY create_time DESC;

-- 查看索引
SELECT '表索引信息：' AS info;
SHOW INDEX FROM t_violation_record;

-- ==========================================
-- 第八部分：检查使用记录表
-- ==========================================

SELECT '========== 13. 检查使用记录表 ==========' AS info;

-- 查看使用记录表结构
SELECT '使用记录表结构：' AS info;
DESCRIBE t_usage_record;

-- 查看使用记录数据量
SELECT '使用记录数据量：' AS info;
SELECT COUNT(*) AS total_usage_records FROM t_usage_record;

-- 查看使用记录详细数据
SELECT '使用记录详细数据：' AS info;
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

-- ==========================================
-- 完成提示
-- ==========================================

SELECT '========== 修复完成 ==========' AS info;
SELECT '修复总结：' AS summary;
SELECT '1. 已检查并创建违规记录表（如果不存在）' AS fix_item;
SELECT '2. 已添加缺失字段：reservation_id, reservation_type, violation_level, description, evidence 等' AS fix_item;
SELECT '3. 已修复用户角色查询逻辑，使用 t_user_role 关联表' AS fix_item;
SELECT '4. 已插入测试数据（如果表为空）' AS fix_item;
SELECT '5. 已添加必要的索引' AS fix_item;
SELECT '6. 脚本支持重复执行，不会报错' AS fix_item;
SELECT '' AS tip;
SELECT '后续步骤：' AS next_steps;
SELECT '1. 刷新前端页面，检查违规记录是否正常显示' AS step;
SELECT '2. 如果仍显示"暂无数据"，请检查浏览器控制台错误信息' AS step;
SELECT '3. 如果仍提示"请求失败"，请检查后端服务日志' AS step;
SELECT '4. 确认当前登录用户有查看数据的权限' AS step;
SELECT '5. 检查后端API接口是否正确查询违规记录表' AS step;
