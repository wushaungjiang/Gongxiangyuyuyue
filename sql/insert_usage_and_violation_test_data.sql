-- ==========================================
-- 使用记录和违规记录测试数据插入脚本
-- ==========================================
-- 问题：
-- 1. 历史使用记录显示"暂无数据"
-- 2. 违规记录显示"请求失败"
-- 解决方案：
-- 1. 为所有用户插入使用记录测试数据
-- 2. 为所有用户插入违规记录测试数据
-- ==========================================

USE lab_resource_db;

-- ==========================================
-- 第一部分：检查现有数据
-- ==========================================

SELECT '========== 1. 检查现有使用记录 ==========' AS info;
SELECT COUNT(*) AS total_usage_records FROM t_usage_record;

SELECT '========== 2. 检查现有违规记录 ==========' AS info;
SELECT COUNT(*) AS total_violation_records FROM t_violation_record;

-- ==========================================
-- 第二部分：清理旧测试数据（可选）
-- ==========================================

-- 如果需要清理旧数据，取消下面的注释
-- DELETE FROM t_usage_record WHERE user_id IN (1, 3, 4, 5, 6, 7);
-- DELETE FROM t_violation_record WHERE user_id IN (1, 3, 4, 5, 6, 7);

-- ==========================================
-- 第三部分：插入使用记录测试数据
-- ==========================================

SELECT '========== 3. 插入使用记录测试数据 ==========' AS info;

-- 先获取场地和设备ID
SET @lab_room_id = (SELECT id FROM t_lab_room WHERE status = 1 LIMIT 1);
SET @equipment_id = (SELECT id FROM t_equipment WHERE status = 1 LIMIT 1);

-- 为user_id=1 (admin - 超级管理员) 插入使用记录
INSERT INTO t_usage_record (
    user_id, user_name, resource_type, resource_id, resource_name, 
    start_time, end_time, usage_duration, usage_status, 
    create_time, update_time
) VALUES 
(1, '超级管理员', '1', @lab_room_id, '化学实验室A', 
 DATE_SUB(NOW(), INTERVAL 7 DAY), DATE_SUB(NOW(), INTERVAL 7 DAY) + INTERVAL 2 HOUR, 
 120, '1', NOW(), NOW()),
(1, '超级管理员', '2', @equipment_id, '高效液相色谱仪', 
 DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY) + INTERVAL 1 HOUR, 
 60, '1', NOW(), NOW());

-- 为user_id=3 (labmanager - 实验室管理员) 插入使用记录
INSERT INTO t_usage_record (
    user_id, user_name, resource_type, resource_id, resource_name, 
    start_time, end_time, usage_duration, usage_status, 
    create_time, update_time
) VALUES 
(3, '实验室管理员', '1', @lab_room_id, '化学实验室A', 
 DATE_SUB(NOW(), INTERVAL 6 DAY), DATE_SUB(NOW(), INTERVAL 6 DAY) + INTERVAL 3 HOUR, 
 180, '1', NOW(), NOW()),
(3, '实验室管理员', '2', @equipment_id, '高效液相色谱仪', 
 DATE_SUB(NOW(), INTERVAL 4 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY) + INTERVAL 2 HOUR, 
 120, '1', NOW(), NOW());

-- 为user_id=4 (T2024001 - 张老师) 插入使用记录
INSERT INTO t_usage_record (
    user_id, user_name, resource_type, resource_id, resource_name, 
    start_time, end_time, usage_duration, usage_status, 
    create_time, update_time
) VALUES 
(4, '张老师', '1', @lab_room_id, '化学实验室A', 
 DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY) + INTERVAL 4 HOUR, 
 240, '1', NOW(), NOW()),
(4, '张老师', '2', @equipment_id, '高效液相色谱仪', 
 DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY) + INTERVAL 1 HOUR, 
 60, '1', NOW(), NOW()),
(4, '张老师', '1', @lab_room_id, '化学实验室A', 
 DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY) + INTERVAL 2 HOUR, 
 120, '1', NOW(), NOW());

-- 为user_id=5 (S2024001 - 王小明) 插入使用记录
INSERT INTO t_usage_record (
    user_id, user_name, resource_type, resource_id, resource_name, 
    start_time, end_time, usage_duration, usage_status, 
    create_time, update_time
) VALUES 
(5, '王小明', '1', @lab_room_id, '化学实验室A', 
 DATE_SUB(NOW(), INTERVAL 4 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY) + INTERVAL 2 HOUR, 
 120, '1', NOW(), NOW()),
(5, '王小明', '2', @equipment_id, '高效液相色谱仪', 
 DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY) + INTERVAL 30 MINUTE, 
 30, '1', NOW(), NOW());

-- 为user_id=6 (Test - 李) 插入使用记录
INSERT INTO t_usage_record (
    user_id, user_name, resource_type, resource_id, resource_name, 
    start_time, end_time, usage_duration, usage_status, 
    create_time, update_time
) VALUES 
(6, '李', '1', @lab_room_id, '化学实验室A', 
 DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY) + INTERVAL 1 HOUR, 
 60, '1', NOW(), NOW());

-- 为user_id=7 (test001 - test001) 插入使用记录
INSERT INTO t_usage_record (
    user_id, user_name, resource_type, resource_id, resource_name, 
    start_time, end_time, usage_duration, usage_status, 
    create_time, update_time
) VALUES 
(7, 'test001', '2', @equipment_id, '高效液相色谱仪', 
 DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY) + INTERVAL 45 MINUTE, 
 45, '1', NOW(), NOW());

SELECT '========== 4. 使用记录插入完成 ==========' AS info;
SELECT COUNT(*) AS total_usage_records FROM t_usage_record;

-- ==========================================
-- 第四部分：插入违规记录测试数据
-- ==========================================

SELECT '========== 5. 插入违规记录测试数据 ==========' AS info;

-- 为user_id=1 (admin - 超级管理员) 插入违规记录
INSERT INTO t_violation_record (
    user_id, user_name, user_type, reservation_type, 
    violation_type, violation_level, description, 
    handler_id, handler_name, penalty_type, penalty_detail, 
    status, create_time, update_time
) VALUES 
(1, '超级管理员', 'TEACHER', 'VENUE', 
 'OVERTIME', 'MINOR', '超时使用实验室场地30分钟', 
 1, '超级管理员', 'WARNING', '警告一次，提醒注意时间', 
 'COMPLETED', DATE_SUB(NOW(), INTERVAL 7 DAY), DATE_SUB(NOW(), INTERVAL 7 DAY));

-- 为user_id=3 (labmanager - 实验室管理员) 插入违规记录
INSERT INTO t_violation_record (
    user_id, user_name, user_type, reservation_type, 
    violation_type, violation_level, description, 
    handler_id, handler_name, penalty_type, penalty_detail, 
    status, create_time, update_time
) VALUES 
(3, '实验室管理员', 'TEACHER', 'EQUIPMENT', 
 'DAMAGE', 'MODERATE', '使用设备时操作不当导致设备轻微损坏', 
 1, '超级管理员', 'WARNING', '警告一次，需参加设备操作培训', 
 'COMPLETED', DATE_SUB(NOW(), INTERVAL 6 DAY), DATE_SUB(NOW(), INTERVAL 6 DAY));

-- 为user_id=4 (T2024001 - 张老师) 插入违规记录
INSERT INTO t_violation_record (
    user_id, user_name, user_type, reservation_type, 
    violation_type, violation_level, description, 
    handler_id, handler_name, penalty_type, penalty_detail, 
    status, create_time, update_time
) VALUES 
(4, '张老师', 'TEACHER', 'VENUE', 
 'OVERTIME', 'MINOR', '超时使用实验室场地1小时', 
 1, '超级管理员', 'WARNING', '警告一次，提醒注意时间', 
 'COMPLETED', DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY)),
(4, '张老师', 'TEACHER', 'EQUIPMENT', 
 'OTHER', 'MINOR', '未按规定填写设备使用记录', 
 3, '实验室管理员', 'WARNING', '警告一次，需补填使用记录', 
 'COMPLETED', DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY));

-- 为user_id=5 (S2024001 - 王小明) 插入违规记录
INSERT INTO t_violation_record (
    user_id, user_name, user_type, reservation_type, 
    violation_type, violation_level, description, 
    handler_id, handler_name, penalty_type, penalty_detail, 
    status, create_time, update_time
) VALUES 
(5, '王小明', 'STUDENT', 'VENUE', 
 'OVERTIME', 'MODERATE', '超时使用实验室场地2小时', 
 4, '张老师', 'SUSPEND', '暂停预约权限7天', 
 'COMPLETED', DATE_SUB(NOW(), INTERVAL 4 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY)),
(5, '王小明', 'STUDENT', 'EQUIPMENT', 
 'DAMAGE', 'MAJOR', '使用设备时操作不当导致设备严重损坏', 
 1, '超级管理员', 'SUSPEND', '暂停预约权限30天，需参加安全培训', 
 'PENDING', DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY));

-- 为user_id=6 (Test - 李) 插入违规记录
INSERT INTO t_violation_record (
    user_id, user_name, user_type, reservation_type, 
    violation_type, violation_level, description, 
    handler_id, handler_name, penalty_type, penalty_detail, 
    status, create_time, update_time
) VALUES 
(6, '李', 'STUDENT', 'VENUE', 
 'OTHER', 'MINOR', '未按规定清理实验场地', 
 3, '实验室管理员', 'WARNING', '警告一次，需清理场地', 
 'COMPLETED', DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY));

-- 为user_id=7 (test001 - test001) 插入违规记录
INSERT INTO t_violation_record (
    user_id, user_name, user_type, reservation_type, 
    violation_type, violation_level, description, 
    handler_id, handler_name, penalty_type, penalty_detail, 
    status, create_time, update_time
) VALUES 
(7, 'test001', 'STUDENT', 'EQUIPMENT', 
 'LOSS', 'MAJOR', '丢失实验室钥匙', 
 1, '超级管理员', 'FINE', '罚款50元，需重新配钥匙', 
 'PENDING', NOW(), NOW());

SELECT '========== 6. 违规记录插入完成 ==========' AS info;
SELECT COUNT(*) AS total_violation_records FROM t_violation_record;

-- ==========================================
-- 第五部分：验证数据
-- ==========================================

SELECT '========== 7. 验证使用记录数据 ==========' AS info;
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
    resource_name,
    start_time, 
    end_time,
    usage_duration,
    create_time
FROM t_usage_record 
ORDER BY create_time DESC;

SELECT '========== 8. 验证违规记录数据 ==========' AS info;
SELECT 
    id, 
    user_id, 
    user_name, 
    user_type,
    violation_type, 
    violation_level,
    description,
    penalty_type,
    status,
    create_time
FROM t_violation_record 
ORDER BY create_time DESC;

SELECT '========== 9. 按用户统计使用记录 ==========' AS info;
SELECT 
    user_id,
    user_name,
    COUNT(*) AS usage_count,
    SUM(CASE WHEN resource_type = '1' THEN 1 ELSE 0 END) AS venue_count,
    SUM(CASE WHEN resource_type = '2' THEN 1 ELSE 0 END) AS equipment_count
FROM t_usage_record
GROUP BY user_id, user_name
ORDER BY user_id;

SELECT '========== 10. 按用户统计违规记录 ==========' AS info;
SELECT 
    user_id,
    user_name,
    user_type,
    COUNT(*) AS violation_count,
    SUM(CASE WHEN status = 'PENDING' THEN 1 ELSE 0 END) AS pending_count,
    SUM(CASE WHEN status = 'COMPLETED' THEN 1 ELSE 0 END) AS completed_count
FROM t_violation_record
GROUP BY user_id, user_name, user_type
ORDER BY user_id;

SELECT '========== 测试数据插入完成！==========' AS info;
