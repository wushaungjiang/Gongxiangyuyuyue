-- ========================================
-- 违规记录完整诊断脚本
-- ========================================

-- 1. 检查表是否存在
SELECT 
    '检查表是否存在' as step,
    COUNT(*) as table_count
FROM information_schema.TABLES 
WHERE TABLE_SCHEMA = DATABASE() 
AND TABLE_NAME = 't_violation_record';

-- 2. 查看表结构
SHOW CREATE TABLE t_violation_record;

-- 3. 检查表中是否有数据
SELECT 
    '检查数据数量' as step,
    COUNT(*) as total_records,
    COUNT(CASE WHEN status = 'PENDING' THEN 1 END) as pending_count,
    COUNT(CASE WHEN status = 'COMPLETED' THEN 1 END) as completed_count,
    COUNT(CASE WHEN status = 'APPEALED' THEN 1 END) as appealed_count
FROM t_violation_record;

-- 4. 查看最近的违规记录
SELECT 
    id,
    user_id,
    user_name,
    user_type,
    reservation_type,
    violation_type,
    violation_level,
    penalty_type,
    status,
    create_time,
    update_time
FROM t_violation_record
ORDER BY create_time DESC
LIMIT 10;

-- 5. 检查用户表是否有数据
SELECT 
    '检查用户数据' as step,
    COUNT(*) as user_count
FROM t_user;

-- 6. 查看可用的学生用户
SELECT 
    id,
    user_name,
    real_name,
    user_type,
    status
FROM t_user
WHERE user_type = 'STUDENT' AND status = 1
LIMIT 5;

-- 7. 检查是否有预约记录（用于关联）
SELECT 
    '检查预约记录' as step,
    COUNT(*) as reservation_count
FROM t_reservation;

-- 8. 如果没有数据，插入测试数据
INSERT INTO t_violation_record (
    user_id,
    user_name,
    user_type,
    reservation_id,
    reservation_type,
    violation_type,
    violation_level,
    description,
    penalty_type,
    penalty_detail,
    penalty_score,
    status,
    create_time,
    update_time
)
SELECT 
    id as user_id,
    user_name,
    user_type,
    NULL as reservation_id,
    'VENUE' as reservation_type,
    'OVERTIME' as violation_type,
    'MINOR' as violation_level,
    '测试违规记录-超时使用场地' as description,
    'WARNING' as penalty_type,
    '测试处罚-口头警告' as penalty_detail,
    0 as penalty_score,
    'PENDING' as status,
    NOW() as create_time,
    NOW() as update_time
FROM t_user
WHERE user_type = 'STUDENT' AND status = 1
LIMIT 1;

-- 9. 再次检查数据
SELECT 
    '插入后检查' as step,
    COUNT(*) as total_records
FROM t_violation_record;

-- 10. 最终验证
SELECT 
    '最终验证' as step,
    '数据已准备好' as message,
    (SELECT COUNT(*) FROM t_violation_record) as violation_count,
    (SELECT COUNT(*) FROM t_user WHERE status = 1) as active_user_count;
