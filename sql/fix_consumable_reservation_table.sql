-- 修复耗材预约表缺少的字段
-- 作者: deqi1
-- 时间: 2024-01-01

-- 添加取消人字段
ALTER TABLE t_consumable_reservation ADD COLUMN IF NOT EXISTS cancelled_by VARCHAR(50) COMMENT '取消人';

-- 添加取消人ID字段
ALTER TABLE t_consumable_reservation ADD COLUMN IF NOT EXISTS cancelled_by_id BIGINT COMMENT '取消人ID';

-- 添加是否已发送提醒字段
ALTER TABLE t_consumable_reservation ADD COLUMN IF NOT EXISTS reminder_sent TINYINT(1) DEFAULT 0 COMMENT '是否已发送提醒';