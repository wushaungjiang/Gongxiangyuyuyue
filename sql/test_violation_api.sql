-- 测试违规记录API
-- 作者: deqi1
-- 时间: 2024-01-01

-- 1. 检查表是否存在
SELECT '========== 检查表是否存在 ==========' AS step;
SELECT table_name, table_rows, data_length 
FROM information_schema.tables 
WHERE table_schema = DATABASE() AND table_name = 't_violation_record';

-- 2. 查看表结构
SELECT '========== 查看表结构 ==========' AS step;
DESCRIBE t_violation_record;

-- 3. 查看所有数据
SELECT '========== 查看所有违规记录 ==========' AS step;
SELECT * FROM t_violation_record ORDER BY create_time DESC;

-- 4. 统计数据
SELECT '========== 统计数据 ==========' AS step;
SELECT 
    COUNT(*) AS total_count,
    COUNT(CASE WHEN status = 'PENDING' THEN 1 END) AS pending_count,
    COUNT(CASE WHEN status = 'COMPLETED' THEN 1 END) AS completed_count,
    COUNT(CASE WHEN status = 'APPEALED' THEN 1 END) AS appealed_count
FROM t_violation_record;

-- 5. 按用户统计
SELECT '========== 按用户统计 ==========' AS step;
SELECT 
    user_id,
    user_name,
    COUNT(*) AS violation_count
FROM t_violation_record
GROUP BY user_id, user_name
ORDER BY violation_count DESC;

-- 6. 按违规类型统计
SELECT '========== 按违规类型统计 ==========' AS step;
SELECT 
    violation_type,
    COUNT(*) AS count
FROM t_violation_record
GROUP BY violation_type
ORDER BY count DESC;