-- 统一修复所有表的字段名
-- 将 created_at 改为 create_time，updated_at 改为 update_time

-- 1. 耗材预约表
ALTER TABLE t_consumable_reservation DROP COLUMN IF EXISTS created_at;
ALTER TABLE t_consumable_reservation DROP COLUMN IF EXISTS updated_at;
ALTER TABLE t_consumable_reservation ADD COLUMN IF NOT EXISTS create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间';
ALTER TABLE t_consumable_reservation ADD COLUMN IF NOT EXISTS update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间';

-- 注意：MySQL不支持 IF NOT EXISTS 语法添加列，需要分开执行
-- 如果字段已存在会报错，可以忽略错误继续执行

-- 2. 检查其他可能存在问题的表
-- 如果有其他表也存在类似问题，请参考以下格式修复：
-- ALTER TABLE 表名 DROP COLUMN IF EXISTS created_at;
-- ALTER TABLE 表名 DROP COLUMN IF EXISTS updated_at;
-- ALTER TABLE 表名 ADD COLUMN create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间';
-- ALTER TABLE 表名 ADD COLUMN update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间';