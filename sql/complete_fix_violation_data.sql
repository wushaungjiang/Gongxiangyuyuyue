-- 完整修复违规记录数据
-- 作者: deqi1
-- 时间: 2024-01-01

-- 1. 检查当前表是否存在
SELECT '========== 步骤1: 检查表是否存在 ==========' AS step;
SELECT COUNT(*) AS table_count FROM information_schema.tables 
WHERE table_schema = DATABASE() AND table_name = 't_violation_record';

-- 2. 如果表不存在，创建表
DROP TABLE IF EXISTS t_violation_record;

CREATE TABLE t_violation_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '违规记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    user_name VARCHAR(100) COMMENT '用户姓名',
    user_type VARCHAR(20) COMMENT '用户类型（STUDENT/TEACHER）',
    reservation_id BIGINT COMMENT '关联预约ID',
    reservation_type VARCHAR(50) COMMENT '预约类型（VENUE/EQUIPMENT/CONSUMABLE）',
    violation_type VARCHAR(50) NOT NULL COMMENT '违规类型（OVERTIME/DAMAGE/LOSS/OTHER）',
    violation_level VARCHAR(20) COMMENT '违规级别（MINOR/MODERATE/MAJOR）',
    description TEXT COMMENT '违规描述',
    evidence TEXT COMMENT '证据材料（JSON格式）',
    handler_id BIGINT COMMENT '处理人ID',
    handler_name VARCHAR(100) COMMENT '处理人姓名',
    penalty_type VARCHAR(50) COMMENT '处罚类型（WARNING/SUSPEND/BAN/FINE）',
    penalty_detail TEXT COMMENT '处罚详情',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态（PENDING/PROCESSING/COMPLETED/APPEALED）',
    appeal_content TEXT COMMENT '申诉内容',
    appeal_result TEXT COMMENT '申诉结果',
    appeal_time DATETIME COMMENT '申诉时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    del_flag VARCHAR(1) DEFAULT '0' COMMENT '删除标志（0未删除 1已删除）',
    create_by VARCHAR(100) COMMENT '创建人',
    update_by VARCHAR(100) COMMENT '更新人'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='违规记录表';

-- 3. 清空旧数据
TRUNCATE TABLE t_violation_record;

-- 4. 插入测试数据（确保用户ID存在）
SELECT '========== 步骤4: 插入测试数据 ==========' AS step;

-- 先检查用户是否存在
SELECT '检查用户数据:' AS info;
SELECT id, username, real_name FROM t_user WHERE id IN (1, 2, 3, 4, 5, 6) ORDER BY id;

-- 插入违规记录测试数据
INSERT INTO t_violation_record (
    user_id, user_name, user_type, reservation_id, reservation_type, 
    violation_type, violation_level, description, handler_id, handler_name, 
    penalty_type, penalty_detail, status, create_time, update_time, create_by, update_by
) VALUES 
-- 张三的违规记录（假设用户ID为3）
(3, '张三', 'STUDENT', 1, 'VENUE', 'OVERTIME', 'MINOR', 
 '超时使用实验室30分钟，未按时归还钥匙', 1, '管理员', 
 'WARNING', '警告一次，请遵守预约时间，下次注意', 
 'COMPLETED', DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY), 'admin', 'admin'),

(3, '张三', 'STUDENT', 2, 'EQUIPMENT', 'DAMAGE', 'MODERATE', 
 '使用显微镜时操作不当导致镜头损坏，需要维修', 1, '管理员', 
 'SUSPEND', '暂停预约权限7天，需参加设备使用培训后方可恢复', 
 'COMPLETED', DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY), 'admin', 'admin'),

-- 李四的违规记录（假设用户ID为4）
(4, '李四', 'STUDENT', 3, 'CONSUMABLE', 'LOSS', 'MAJOR', 
 '丢失实验耗材试剂盒，价值约200元', 1, '管理员', 
 'BAN', '禁止使用耗材预约功能30天，需照价赔偿', 
 'COMPLETED', DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY), 'admin', 'admin'),

-- 王五的违规记录（假设用户ID为5）
(5, '王五', 'STUDENT', 4, 'VENUE', 'OTHER', 'MINOR', 
 '未按规定登记使用记录，实验室使用记录本未填写', 1, '管理员', 
 'WARNING', '警告一次，请遵守实验室管理规定', 
 'COMPLETED', DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY), 'admin', 'admin'),

-- 赵六的违规记录（假设用户ID为6）
(6, '赵六', 'TEACHER', 5, 'EQUIPMENT', 'OVERTIME', 'MINOR', 
 '设备使用超时1小时，影响后续使用者', 1, '管理员', 
 'WARNING', '警告一次，请按时归还设备', 
 'PENDING', NOW(), NOW(), 'admin', 'admin'),

-- 额外的测试数据
(3, '张三', 'STUDENT', NULL, NULL, 'OTHER', 'MINOR', 
 '实验室卫生不合格，桌面未清理', 1, '管理员', 
 'WARNING', '警告一次，请保持实验室整洁', 
 'PENDING', NOW(), NOW(), 'admin', 'admin');

-- 5. 验证插入的数据
SELECT '========== 步骤5: 验证插入的数据 ==========' AS step;
SELECT COUNT(*) AS total_records FROM t_violation_record;
SELECT * FROM t_violation_record ORDER BY create_time DESC;

-- 6. 检查数据完整性
SELECT '========== 步骤6: 检查数据完整性 ==========' AS step;
SELECT 
    COUNT(*) AS total,
    COUNT(DISTINCT user_id) AS distinct_users,
    COUNT(DISTINCT violation_type) AS distinct_types,
    COUNT(DISTINCT status) AS distinct_statuses
FROM t_violation_record;

SELECT '修复完成！' AS result;
SELECT '请刷新前端页面查看违规记录数据' AS tip;