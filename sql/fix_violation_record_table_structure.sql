-- 修复违规记录表结构
-- 作者: deqi1
-- 时间: 2024-01-01

-- 1. 检查表是否存在
SELECT '检查违规记录表是否存在...' AS step;
SELECT COUNT(*) AS table_exists FROM information_schema.tables 
WHERE table_schema = DATABASE() AND table_name = 't_violation_record';

-- 2. 备份现有数据（如果存在）
SELECT '备份现有数据...' AS step;
DROP TABLE IF EXISTS t_violation_record_backup;
CREATE TABLE t_violation_record_backup AS SELECT * FROM t_violation_record;

-- 3. 删除旧表并重新创建
DROP TABLE IF EXISTS t_violation_record;

-- 4. 创建新的违规记录表（与实体类匹配）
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

-- 5. 插入测试数据
SELECT '插入测试数据...' AS step;

-- 插入学生违规记录
INSERT INTO t_violation_record (user_id, user_name, user_type, reservation_id, reservation_type, violation_type, violation_level, description, handler_id, handler_name, penalty_type, penalty_detail, status, create_time, update_time, create_by, update_by) VALUES
(3, '张三', 'STUDENT', 1, 'VENUE', 'OVERTIME', 'MINOR', '超时使用实验室30分钟', 1, '管理员', 'WARNING', '警告一次，请遵守预约时间', 'COMPLETED', NOW(), NOW(), 'admin', 'admin'),
(3, '张三', 'STUDENT', 2, 'EQUIPMENT', 'DAMAGE', 'MODERATE', '使用显微镜时操作不当导致镜头损坏', 1, '管理员', 'SUSPEND', '暂停预约权限7天，需参加设备使用培训', 'COMPLETED', NOW(), NOW(), 'admin', 'admin'),
(4, '李四', 'STUDENT', 3, 'CONSUMABLE', 'LOSS', 'MAJOR', '丢失实验耗材试剂盒', 1, '管理员', 'BAN', '禁止使用耗材预约功能30天', 'COMPLETED', NOW(), NOW(), 'admin', 'admin'),
(5, '王五', 'STUDENT', 4, 'VENUE', 'OTHER', 'MINOR', '未按规定登记使用记录', 1, '管理员', 'WARNING', '警告一次，请遵守实验室管理规定', 'COMPLETED', NOW(), NOW(), 'admin', 'admin'),
(6, '赵六', 'TEACHER', 5, 'EQUIPMENT', 'OVERTIME', 'MINOR', '设备使用超时1小时', 1, '管理员', 'WARNING', '警告一次，请按时归还设备', 'PENDING', NOW(), NOW(), 'admin', 'admin');

-- 6. 验证数据
SELECT '验证数据...' AS step;
SELECT COUNT(*) AS total_violation_records FROM t_violation_record;
SELECT * FROM t_violation_record ORDER BY create_time DESC;

-- 7. 显示表结构
SELECT '表结构:' AS info;
DESCRIBE t_violation_record;

SELECT '修复完成！' AS result;