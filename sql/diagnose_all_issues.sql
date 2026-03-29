-- ============================================
-- 综合问题诊断脚本
-- 1. 检查耗材表数据
-- 2. 检查设备表数据（用于报修模块）
-- 3. 检查公告表结构
-- ============================================

-- 1. 检查耗材表是否存在且有数据
SELECT '耗材表检查' AS check_type;
SHOW TABLES LIKE 't_consumable';
SELECT COUNT(*) AS consumable_count FROM t_consumable;
SELECT * FROM t_consumable LIMIT 5;

-- 2. 检查耗材预约表结构
SELECT '耗材预约表结构' AS check_type;
DESC t_consumable_reservation;

-- 3. 检查设备表数据（用于报修）
SELECT '设备表检查' AS check_type;
SELECT COUNT(*) AS equipment_count FROM t_equipment;
SELECT id, equipment_name, status, del_flag FROM t_equipment LIMIT 5;

-- 4. 检查公告表结构
SELECT '公告表结构' AS check_type;
SHOW TABLES LIKE 't_announcement';
DESC t_announcement;

-- 5. 检查使用记录表
SELECT '使用记录表检查' AS check_type;
SHOW TABLES LIKE 't_usage_record';
SELECT COUNT(*) AS usage_record_count FROM t_usage_record;

-- 6. 检查审批记录表
SELECT '审批记录表检查' AS check_type;
SHOW TABLES LIKE 't_approval_record';
DESC t_approval_record;
SELECT record_type, COUNT(*) AS count FROM t_approval_record GROUP BY record_type;
