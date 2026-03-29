-- =====================================================
-- 使用记录和违规记录测试数据检查和插入脚本
-- 作者：deqi1
-- 日期：2026-03-26
-- 说明：检查并插入使用记录和违规记录的测试数据
-- =====================================================

USE `lab_resource_db`;

-- ==========================================
-- 第一部分：检查表是否存在
-- ==========================================

SELECT '========== 1. 检查表是否存在 ==========' AS info;

SELECT 
    TABLE_NAME,
    TABLE_ROWS,
    TABLE_COMMENT
FROM INFORMATION_SCHEMA.TABLES
WHERE TABLE_SCHEMA = DATABASE()
AND TABLE_NAME IN ('t_usage_record', 't_violation_record');

-- ==========================================
-- 第二部分：检查使用记录数据
-- ==========================================

SELECT '========== 2. 检查使用记录数据 ==========' AS info;

SELECT COUNT(*) AS usage_record_count FROM t_usage_record;

SELECT 
    id,
    user_id,
    user_name,
    resource_type,
    resource_name,
    start_time,
    end_time,
    create_time
FROM t_usage_record
ORDER BY create_time DESC
LIMIT 10;

-- ==========================================
-- 第三部分：检查违规记录数据
-- ==========================================

SELECT '========== 3. 检查违规记录数据 ==========' AS info;

SELECT COUNT(*) AS violation_record_count FROM t_violation_record;

SELECT 
    id,
    user_id,
    user_name,
    violation_type,
    description,
    status,
    create_time
FROM t_violation_record
ORDER BY create_time DESC
LIMIT 10;

-- ==========================================
-- 第四部分：检查用户数据
-- ==========================================

SELECT '========== 4. 检查用户数据 ==========' AS info;

SELECT 
    id,
    username,
    name,
    role,
    status
FROM t_user
WHERE del_flag = '0'
ORDER BY id;

-- ==========================================
-- 第五部分：检查资源数据
-- ==========================================

SELECT '========== 5. 检查场地资源 ==========' AS info;

SELECT id, name, status FROM t_lab_room WHERE del_flag = '0' LIMIT 5;

SELECT '========== 6. 检查设备资源 ==========' AS info;

SELECT id, name, status FROM t_equipment WHERE del_flag = '0' LIMIT 5;

-- ==========================================
-- 第七部分：插入使用记录测试数据（如果不存在）
-- ==========================================

SELECT '========== 7. 插入使用记录测试数据 ==========' AS info;

-- 先删除旧的测试数据
DELETE FROM t_usage_record WHERE user_id IN (1, 3, 4, 5, 6, 7);

-- 为所有用户插入使用记录测试数据
INSERT INTO t_usage_record (user_id, user_name, resource_type, resource_id, resource_name, start_time, end_time, usage_content, create_by, create_time, remark)
VALUES
-- 用户1（admin）的使用记录
(1, '超级管理员', '1', 1, '化学实验室A101', '2026-03-20 09:00:00', '2026-03-20 12:00:00', '进行化学实验', 'admin', NOW(), '正常使用'),
(1, '超级管理员', '2', 1, '显微镜A001', '2026-03-21 14:00:00', '2026-03-21 16:00:00', '观察细胞样本', 'admin', NOW(), '正常使用'),

-- 用户3（labmanager）的使用记录
(3, '实验室管理员', '1', 2, '物理实验室B201', '2026-03-19 10:00:00', '2026-03-19 13:00:00', '物理实验', 'labmanager', NOW(), '正常使用'),
(3, '实验室管理员', '2', 2, '离心机B001', '2026-03-22 15:00:00', '2026-03-22 17:00:00', '样品分离', 'labmanager', NOW(), '正常使用'),

-- 用户4（张老师）的使用记录
(4, '张老师', '1', 3, '生物实验室C301', '2026-03-18 08:00:00', '2026-03-18 11:00:00', '生物实验', 'T2024001', NOW(), '正常使用'),
(4, '张老师', '2', 3, '培养箱C001', '2026-03-23 09:00:00', '2026-03-23 12:00:00', '细胞培养', 'T2024001', NOW(), '正常使用'),
(4, '张老师', '1', 1, '化学实验室A101', '2026-03-24 14:00:00', '2026-03-24 17:00:00', '化学实验', 'T2024001', NOW(), '正常使用'),

-- 用户5（王小明）的使用记录
(5, '王小明', '1', 2, '物理实验室B201', '2026-03-17 13:00:00', '2026-03-17 16:00:00', '物理实验', 'S2024001', NOW(), '正常使用'),
(5, '王小明', '2', 1, '显微镜A001', '2026-03-25 10:00:00', '2026-03-25 12:00:00', '观察样本', 'S2024001', NOW(), '正常使用'),

-- 用户6（李）的使用记录
(6, '李', '1', 3, '生物实验室C301', '2026-03-16 09:00:00', '2026-03-16 12:00:00', '生物实验', 'Test', NOW(), '正常使用'),

-- 用户7（test001）的使用记录
(7, 'test001', '2', 2, '离心机B001', '2026-03-15 14:00:00', '2026-03-15 16:00:00', '样品处理', 'test001', NOW(), '正常使用');

SELECT CONCAT('已插入 ', COUNT(*), ' 条使用记录') AS result FROM t_usage_record;

-- ==========================================
-- 第八部分：插入违规记录测试数据（如果不存在）
-- ==========================================

SELECT '========== 8. 插入违规记录测试数据 ==========' AS info;

-- 先删除旧的测试数据
DELETE FROM t_violation_record WHERE user_id IN (1, 3, 4, 5, 6, 7);

-- 为所有用户插入违规记录测试数据
INSERT INTO t_violation_record (
    user_id, user_name, user_type, 
    resource_type, resource_id, resource_name,
    violation_type, violation_desc,
    penalty_type, penalty_days, penalty_score, penalty_end_date,
    status, handler_id, handler_name,
    create_by, create_time, del_flag
)
VALUES
-- 用户1（admin）的违规记录
(1, '超级管理员', '2', '1', 1, '化学实验室A101', '1', '超时使用实验室，未按时归还钥匙', '1', 7, 5, DATE_ADD(CURDATE(), INTERVAL 7 DAY), '0', NULL, NULL, 'admin', NOW(), '0'),
(1, '超级管理员', '2', '2', 1, '显微镜A001', '3', '未按规定操作设备', '2', 14, 10, DATE_ADD(CURDATE(), INTERVAL 14 DAY), '1', 3, '实验室管理员', 'admin', NOW(), '0'),

-- 用户3（labmanager）的违规记录
(3, '实验室管理员', '2', '1', 2, '物理实验室B201', '2', '设备损坏，未及时报告', '2', 30, 20, DATE_ADD(CURDATE(), INTERVAL 30 DAY), '0', NULL, NULL, 'labmanager', NOW(), '0'),
(3, '实验室管理员', '2', '2', 2, '离心机B001', '1', '超时使用设备', '1', 3, 3, DATE_ADD(CURDATE(), INTERVAL 3 DAY), '1', 1, '超级管理员', 'labmanager', NOW(), '0'),

-- 用户4（张老师）的违规记录
(4, '张老师', '2', '1', 3, '生物实验室C301', '1', '超时使用实验室', '1', 5, 5, DATE_ADD(CURDATE(), INTERVAL 5 DAY), '0', NULL, NULL, 'T2024001', NOW(), '0'),
(4, '张老师', '2', '2', 3, '培养箱C001', '4', '其他违规行为', '1', 2, 2, DATE_ADD(CURDATE(), INTERVAL 2 DAY), '1', 3, '实验室管理员', 'T2024001', NOW(), '0'),
(4, '张老师', '2', '1', 1, '化学实验室A101', '3', '未按规定使用实验室', '2', 10, 8, DATE_ADD(CURDATE(), INTERVAL 10 DAY), '0', NULL, NULL, 'T2024001', NOW(), '0'),

-- 用户5（王小明）的违规记录
(5, '王小明', '1', '1', 2, '物理实验室B201', '1', '超时使用实验室', '1', 3, 3, DATE_ADD(CURDATE(), INTERVAL 3 DAY), '0', NULL, NULL, 'S2024001', NOW(), '0'),
(5, '王小明', '1', '2', 1, '显微镜A001', '2', '设备轻微损坏', '2', 15, 15, DATE_ADD(CURDATE(), INTERVAL 15 DAY), '1', 1, '超级管理员', 'S2024001', NOW(), '0'),

-- 用户6（李）的违规记录
(6, '李', '1', '1', 3, '生物实验室C301', '3', '未按规定操作', '1', 5, 5, DATE_ADD(CURDATE(), INTERVAL 5 DAY), '0', NULL, NULL, 'Test', NOW(), '0'),

-- 用户7（test001）的违规记录
(7, 'test001', '1', '2', 2, '离心机B001', '1', '超时使用', '1', 2, 2, DATE_ADD(CURDATE(), INTERVAL 2 DAY), '1', 3, '实验室管理员', 'test001', NOW(), '0');

SELECT CONCAT('已插入 ', COUNT(*), ' 条违规记录') AS result FROM t_violation_record;

-- ==========================================
-- 第九部分：验证数据
-- ==========================================

SELECT '========== 9. 验证使用记录数据 ==========' AS info;

SELECT 
    ur.id,
    ur.user_id,
    ur.user_name,
    CASE ur.resource_type
        WHEN '1' THEN '场地'
        WHEN '2' THEN '设备'
        ELSE '未知'
    END AS resource_type_name,
    ur.resource_name,
    ur.start_time,
    ur.end_time,
    ur.create_time
FROM t_usage_record ur
ORDER BY ur.create_time DESC;

SELECT '========== 10. 验证违规记录数据 ==========' AS info;

SELECT 
    vr.id,
    vr.user_id,
    vr.user_name,
    CASE vr.violation_type
        WHEN '1' THEN '超时使用'
        WHEN '2' THEN '设备损坏'
        WHEN '3' THEN '未按规定使用'
        WHEN '4' THEN '其他'
        ELSE '未知'
    END AS violation_type_name,
    vr.violation_desc,
    CASE vr.status
        WHEN '0' THEN '待处理'
        WHEN '1' THEN '已处理'
        ELSE '未知'
    END AS status_name,
    vr.create_time
FROM t_violation_record vr
ORDER BY vr.create_time DESC;

-- ==========================================
-- 第十部分：统计信息
-- ==========================================

SELECT '========== 11. 统计信息 ==========' AS info;

SELECT 
    '使用记录总数' AS item,
    COUNT(*) AS count
FROM t_usage_record

UNION ALL

SELECT 
    '违规记录总数' AS item,
    COUNT(*) AS count
FROM t_violation_record

UNION ALL

SELECT 
    '待处理违规记录' AS item,
    COUNT(*) AS count
FROM t_violation_record
WHERE status = '0'

UNION ALL

SELECT 
    '已处理违规记录' AS item,
    COUNT(*) AS count
FROM t_violation_record
WHERE status = '1';

SELECT '========== 完成 ==========' AS info;
SELECT '测试数据已成功插入！' AS message;
SELECT '请刷新前端页面查看数据' AS next_step;
