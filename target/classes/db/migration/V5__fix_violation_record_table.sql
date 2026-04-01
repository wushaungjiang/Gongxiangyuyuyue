-- V5: 修复违规记录表结构
-- 此脚本修改t_violation_record表字段，使其与实体类定义一致

-- 1. 修改字段长度以支持字符串值
ALTER TABLE t_violation_record MODIFY COLUMN resource_type VARCHAR(20) COMMENT '资源类型（lab-场地，equipment-设备，consumable-耗材）';
ALTER TABLE t_violation_record MODIFY COLUMN violation_type VARCHAR(50) NOT NULL COMMENT '违规类型（damage-设备损坏，late_return-逾期归还，misuse-违规使用，safety-安全违规，other-其他）';
ALTER TABLE t_violation_record MODIFY COLUMN penalty_type VARCHAR(20) COMMENT '处罚类型（warning-警告，ban-禁用，score-扣分）';
ALTER TABLE t_violation_record MODIFY COLUMN status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态（PENDING-待处理，RESOLVED-已处理）';

-- 2. 添加预约ID字段（如果不存在）
-- MySQL不支持IF NOT EXISTS，使用存储过程或忽略错误
-- 这里使用忽略错误的方式

-- 3. 添加处理意见字段（如果不存在）
ALTER TABLE t_violation_record ADD COLUMN IF NOT EXISTS handle_comment VARCHAR(500) COMMENT '处理意见';

-- 4. 更新现有数据的状态值（从数字转换为字符串）
UPDATE t_violation_record SET status = 'PENDING' WHERE status = '0';
UPDATE t_violation_record SET status = 'RESOLVED' WHERE status = '1';

-- 5. 更新违规类型值（从数字转换为字符串）
UPDATE t_violation_record SET violation_type = 'late_return' WHERE violation_type = '1';
UPDATE t_violation_record SET violation_type = 'damage' WHERE violation_type = '2';
UPDATE t_violation_record SET violation_type = 'misuse' WHERE violation_type = '3';
UPDATE t_violation_record SET violation_type = 'other' WHERE violation_type = '4';

-- 6. 更新处罚类型值（从数字转换为字符串）
UPDATE t_violation_record SET penalty_type = 'warning' WHERE penalty_type = '1';
UPDATE t_violation_record SET penalty_type = 'ban' WHERE penalty_type = '2';
UPDATE t_violation_record SET penalty_type = 'score' WHERE penalty_type = '3';

-- 7. 更新资源类型值（从数字转换为字符串）
UPDATE t_violation_record SET resource_type = 'lab' WHERE resource_type = '1';
UPDATE t_violation_record SET resource_type = 'equipment' WHERE resource_type = '2';
UPDATE t_violation_record SET resource_type = 'consumable' WHERE resource_type = '3';