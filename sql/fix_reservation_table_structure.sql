-- 修复 t_reservation 表结构，添加缺失字段
-- 执行前请先备份数据

-- 1. 添加删除标记字段
ALTER TABLE t_reservation ADD COLUMN IF NOT EXISTS del_flag CHAR(1) DEFAULT '0' COMMENT '删除标记（0-未删除，1-已删除）';

-- 2. 添加超时相关字段
ALTER TABLE t_reservation ADD COLUMN IF NOT EXISTS is_overtime CHAR(1) DEFAULT '0' COMMENT '是否超时（0否 1是）';
ALTER TABLE t_reservation ADD COLUMN IF NOT EXISTS overtime_minutes INT DEFAULT 0 COMMENT '超时时间（分钟）';

-- 3. 添加安全确认相关字段
ALTER TABLE t_reservation ADD COLUMN IF NOT EXISTS safety_confirm_time DATETIME DEFAULT NULL COMMENT '安全须知确认时间';

-- 4. 添加取消相关字段
ALTER TABLE t_reservation ADD COLUMN IF NOT EXISTS cancel_reason VARCHAR(500) DEFAULT NULL COMMENT '取消原因';
ALTER TABLE t_reservation ADD COLUMN IF NOT EXISTS cancel_time DATETIME DEFAULT NULL COMMENT '取消时间';
ALTER TABLE t_reservation ADD COLUMN IF NOT EXISTS cancelled_by VARCHAR(50) DEFAULT NULL COMMENT '取消人';
ALTER TABLE t_reservation ADD COLUMN IF NOT EXISTS cancelled_by_id BIGINT DEFAULT NULL COMMENT '取消人ID';

-- 5. 添加提醒相关字段
ALTER TABLE t_reservation ADD COLUMN IF NOT EXISTS reminder_sent TINYINT DEFAULT 0 COMMENT '是否已发送提醒（0否 1是）';

-- 验证表结构
DESC t_reservation;

-- 查看表创建语句
SHOW CREATE TABLE t_reservation;