-- 修复耗材预约表字段名
-- 将 created_at 改为 create_time，updated_at 改为 update_time

-- 先删除旧字段
ALTER TABLE t_consumable_reservation DROP COLUMN IF EXISTS created_at;
ALTER TABLE t_consumable_reservation DROP COLUMN IF EXISTS updated_at;

-- 添加新字段
ALTER TABLE t_consumable_reservation ADD COLUMN create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间';
ALTER TABLE t_consumable_reservation ADD COLUMN update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间';