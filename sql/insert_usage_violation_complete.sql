-- =====================================================
-- 使用记录和违规记录测试数据插入脚本
-- 执行时间：2026-03-26
-- 说明：为所有用户插入使用记录和违规记录测试数据
-- =====================================================

-- 1. 检查表是否存在
SELECT '检查使用记录表是否存在...' AS step;
SELECT COUNT(*) AS usage_record_table_exists 
FROM information_schema.TABLES 
WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_usage_record';

SELECT '检查违规记录表是否存在...' AS step;
SELECT COUNT(*) AS violation_record_table_exists 
FROM information_schema.TABLES 
WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_violation_record';

-- 2. 如果使用记录表不存在，创建表
CREATE TABLE IF NOT EXISTS t_usage_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    user_name VARCHAR(50) COMMENT '用户姓名',
    resource_type VARCHAR(20) NOT NULL COMMENT '资源类型：lab-场地，equipment-设备，consumable-耗材',
    resource_id BIGINT COMMENT '资源ID',
    resource_name VARCHAR(100) COMMENT '资源名称',
    start_time DATETIME COMMENT '开始时间',
    end_time DATETIME COMMENT '结束时间',
    usage_content VARCHAR(500) COMMENT '使用内容',
    status VARCHAR(20) DEFAULT 'normal' COMMENT '状态：normal-正常，violation-违规',
    del_flag CHAR(1) DEFAULT '0' COMMENT '删除标志：0-正常，1-删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_by VARCHAR(50) COMMENT '更新人',
    INDEX idx_user_id (user_id),
    INDEX idx_resource_type (resource_type),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='使用记录表';

-- 3. 如果违规记录表不存在，创建表
CREATE TABLE IF NOT EXISTS t_violation_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    user_name VARCHAR(50) COMMENT '用户姓名',
    resource_type VARCHAR(20) COMMENT '资源类型：lab-场地，equipment-设备，consumable-耗材',
    resource_id BIGINT COMMENT '资源ID',
    resource_name VARCHAR(100) COMMENT '资源名称',
    reservation_id BIGINT COMMENT '关联预约ID',
    violation_type VARCHAR(50) NOT NULL COMMENT '违规类型：damage-设备损坏，late_return-逾期归还，misuse-违规使用，safety-安全违规，other-其他',
    violation_desc VARCHAR(500) COMMENT '违规描述',
    penalty_type VARCHAR(20) COMMENT '处罚类型：warning-警告，ban-禁用，score-扣分',
    penalty_days INT COMMENT '禁用天数',
    penalty_score INT COMMENT '扣分分数',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态：PENDING-待处理，RESOLVED-已处理',
    handle_time DATETIME COMMENT '处理时间',
    handler_id BIGINT COMMENT '处理人ID',
    handler_name VARCHAR(50) COMMENT '处理人姓名',
    handle_comment VARCHAR(500) COMMENT '处理意见',
    del_flag CHAR(1) DEFAULT '0' COMMENT '删除标志：0-正常，1-删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_by VARCHAR(50) COMMENT '更新人',
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='违规记录表';

-- 4. 清空旧测试数据（可选，谨慎执行）
-- DELETE FROM t_usage_record;
-- DELETE FROM t_violation_record;

-- 5. 插入使用记录测试数据
SELECT '开始插入使用记录测试数据...' AS step;

-- 为用户1（admin）插入使用记录
INSERT INTO t_usage_record (user_id, user_name, resource_type, resource_id, resource_name, start_time, end_time, usage_content, status, create_by)
VALUES 
(1, '超级管理员', 'lab', 1, '化学实验室A101', DATE_SUB(NOW(), INTERVAL 7 DAY), DATE_SUB(NOW(), INTERVAL 7 DAY) + INTERVAL 2 HOUR, '化学实验', 'normal', 'admin'),
(1, '超级管理员', 'equipment', 1, '高效液相色谱仪', DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY) + INTERVAL 3 HOUR, '样品分析', 'normal', 'admin');

-- 为用户3（labmanager）插入使用记录
INSERT INTO t_usage_record (user_id, user_name, resource_type, resource_id, resource_name, start_time, end_time, usage_content, status, create_by)
VALUES 
(3, '实验室管理员', 'lab', 2, '物理实验室B201', DATE_SUB(NOW(), INTERVAL 6 DAY), DATE_SUB(NOW(), INTERVAL 6 DAY) + INTERVAL 4 HOUR, '物理实验', 'normal', 'admin'),
(3, '实验室管理员', 'equipment', 2, '紫外可见分光光度计', DATE_SUB(NOW(), INTERVAL 4 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY) + INTERVAL 2 HOUR, '光谱分析', 'normal', 'admin');

-- 为用户4（张老师）插入使用记录
INSERT INTO t_usage_record (user_id, user_name, resource_type, resource_id, resource_name, start_time, end_time, usage_content, status, create_by)
VALUES 
(4, '张老师', 'lab', 3, '生物实验室C301', DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY) + INTERVAL 3 HOUR, '细胞培养实验', 'normal', 'admin'),
(4, '张老师', 'consumable', 1, '一次性手套', DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY) + INTERVAL 1 HOUR, '领取实验用品', 'normal', 'admin'),
(4, '张老师', 'equipment', 3, 'PCR仪', DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY) + INTERVAL 2 HOUR, 'DNA扩增实验', 'normal', 'admin');

-- 为用户5（王同学）插入使用记录
INSERT INTO t_usage_record (user_id, user_name, resource_type, resource_id, resource_name, start_time, end_time, usage_content, status, create_by)
VALUES 
(5, '王同学', 'lab', 1, '化学实验室A101', DATE_SUB(NOW(), INTERVAL 4 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY) + INTERVAL 2 HOUR, '有机化学实验', 'normal', 'admin'),
(5, '王同学', 'equipment', 4, '电子天平', DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY) + INTERVAL 1 HOUR, '样品称量', 'normal', 'admin');

-- 为用户6（李同学）插入使用记录
INSERT INTO t_usage_record (user_id, user_name, resource_type, resource_id, resource_name, start_time, end_time, usage_content, status, create_by)
VALUES 
(6, '李同学', 'lab', 2, '物理实验室B201', DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY) + INTERVAL 3 HOUR, '光学实验', 'normal', 'admin'),
(6, '李同学', 'consumable', 2, '试剂瓶', DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY) + INTERVAL 1 HOUR, '领取实验耗材', 'normal', 'admin');

-- 为用户7（test001）插入使用记录
INSERT INTO t_usage_record (user_id, user_name, resource_type, resource_id, resource_name, start_time, end_time, usage_content, status, create_by)
VALUES 
(7, 'test001', 'lab', 3, '生物实验室C301', DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY) + INTERVAL 4 HOUR, '分子生物学实验', 'normal', 'admin');

SELECT CONCAT('已插入 ', COUNT(*), ' 条使用记录') AS result FROM t_usage_record;

-- 6. 插入违规记录测试数据
SELECT '开始插入违规记录测试数据...' AS step;

-- 为用户5（王同学）插入违规记录
INSERT INTO t_violation_record (user_id, user_name, resource_type, resource_id, resource_name, violation_type, violation_desc, penalty_type, penalty_days, penalty_score, status, create_by)
VALUES 
(5, '王同学', 'equipment', 4, '电子天平', 'damage', '使用不当导致设备损坏', 'warning', NULL, 5, 'RESOLVED', 'admin'),
(5, '王同学', 'lab', 1, '化学实验室A101', 'late_return', '逾期2小时归还实验室钥匙', 'ban', 7, NULL, 'PENDING', 'admin');

-- 为用户6（李同学）插入违规记录
INSERT INTO t_violation_record (user_id, user_name, resource_type, resource_id, resource_name, violation_type, violation_desc, penalty_type, penalty_days, penalty_score, status, create_by)
VALUES 
(6, '李同学', 'lab', 2, '物理实验室B201', 'safety', '未按规定穿戴实验服', 'warning', NULL, 3, 'RESOLVED', 'admin');

-- 为用户7（test001）插入违规记录
INSERT INTO t_violation_record (user_id, user_name, resource_type, resource_id, resource_name, violation_type, violation_desc, penalty_type, penalty_days, penalty_score, status, create_by)
VALUES 
(7, 'test001', 'consumable', 2, '试剂瓶', 'misuse', '浪费实验耗材', 'score', NULL, 10, 'PENDING', 'admin');

-- 为用户4（张老师）插入违规记录
INSERT INTO t_violation_record (user_id, user_name, resource_type, resource_id, resource_name, violation_type, violation_desc, penalty_type, penalty_days, penalty_score, status, create_by)
VALUES 
(4, '张老师', 'equipment', 3, 'PCR仪', 'other', '未按规定登记使用记录', 'warning', NULL, NULL, 'RESOLVED', 'admin');

SELECT CONCAT('已插入 ', COUNT(*), ' 条违规记录') AS result FROM t_violation_record;

-- 7. 验证数据
SELECT '========== 使用记录统计 ==========' AS title;
SELECT 
    user_id,
    user_name,
    COUNT(*) AS record_count,
    GROUP_CONCAT(DISTINCT resource_type) AS resource_types
FROM t_usage_record
WHERE del_flag = '0'
GROUP BY user_id, user_name
ORDER BY user_id;

SELECT '========== 违规记录统计 ==========' AS title;
SELECT 
    user_id,
    user_name,
    COUNT(*) AS record_count,
    GROUP_CONCAT(DISTINCT violation_type) AS violation_types,
    SUM(CASE WHEN status = 'PENDING' THEN 1 ELSE 0 END) AS pending_count,
    SUM(CASE WHEN status = 'RESOLVED' THEN 1 ELSE 0 END) AS resolved_count
FROM t_violation_record
WHERE del_flag = '0'
GROUP BY user_id, user_name
ORDER BY user_id;

SELECT '========== 数据插入完成 ==========' AS title;
SELECT '请刷新前端页面验证数据是否正常显示' AS next_step;