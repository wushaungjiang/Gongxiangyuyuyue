-- 诊断违规记录数据
-- 作者: deqi1
-- 时间: 2024-01-01

-- 1. 检查表是否存在
SELECT '========== 检查违规记录表是否存在 ==========' AS step;
SELECT COUNT(*) AS table_exists FROM information_schema.tables 
WHERE table_schema = DATABASE() AND table_name = 't_violation_record';

-- 2. 检查表结构
SELECT '========== 检查表结构 ==========' AS step;
SHOW CREATE TABLE t_violation_record;

-- 3. 检查表中数据总数
SELECT '========== 检查数据总数 ==========' AS step;
SELECT COUNT(*) AS total_records FROM t_violation_record;

-- 4. 查看所有数据
SELECT '========== 查看所有违规记录 ==========' AS step;
SELECT * FROM t_violation_record ORDER BY create_time DESC;

-- 5. 检查用户数据
SELECT '========== 检查用户数据 ==========' AS step;
SELECT id, username, real_name, user_type FROM t_user WHERE id IN (3, 4, 5, 6);

-- 6. 检查字段值分布
SELECT '========== 检查违规类型分布 ==========' AS step;
SELECT violation_type, COUNT(*) as count FROM t_violation_record GROUP BY violation_type;

SELECT '========== 检查状态分布 ==========' AS step;
SELECT status, COUNT(*) as count FROM t_violation_record GROUP BY status;

SELECT '========== 检查用户类型分布 ==========' AS step;
SELECT user_type, COUNT(*) as count FROM t_violation_record GROUP BY user_type;

-- 7. 检查是否有空值
SELECT '========== 检查关键字段是否有空值 ==========' AS step;
SELECT 
    COUNT(*) AS total,
    SUM(CASE WHEN user_id IS NULL THEN 1 ELSE 0 END) AS null_user_id,
    SUM(CASE WHEN user_name IS NULL THEN 1 ELSE 0 END) AS null_user_name,
    SUM(CASE WHEN violation_type IS NULL THEN 1 ELSE 0 END) AS null_violation_type,
    SUM(CASE WHEN status IS NULL THEN 1 ELSE 0 END) AS null_status,
    SUM(CASE WHEN create_time IS NULL THEN 1 ELSE 0 END) AS null_create_time
FROM t_violation_record;

SELECT '诊断完成！' AS result;