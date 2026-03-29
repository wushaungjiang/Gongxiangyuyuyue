-- 添加耗材预约限制字段
ALTER TABLE t_consumable ADD COLUMN IF NOT EXISTS max_reservation INT DEFAULT 10 COMMENT '单次最大领用数量';
ALTER TABLE t_consumable ADD COLUMN IF NOT EXISTS daily_limit INT DEFAULT 100 COMMENT '每日领用限制';

-- 添加预约表字段
ALTER TABLE t_reservation ADD COLUMN IF NOT EXISTS reason VARCHAR(500) COMMENT '预约原因/使用目的';
ALTER TABLE t_reservation ADD COLUMN IF NOT EXISTS participant_count INT DEFAULT 1 COMMENT '参与人数';