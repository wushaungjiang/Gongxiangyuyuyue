-- 诊断和修复所有问题
-- 1. 检查耗材表数据
-- 2. 检查设备表数据
-- 3. 检查公告表结构

-- ========================================
-- 1. 检查耗材表
-- ========================================
SELECT '耗材表数据' as info;
SELECT COUNT(*) as consumable_count FROM t_consumable;
SELECT * FROM t_consumable LIMIT 10;

-- ========================================
-- 2. 检查设备表
-- ========================================
SELECT '设备表数据' as info;
SELECT COUNT(*) as equipment_count FROM t_equipment;
SELECT * FROM t_equipment LIMIT 10;

-- ========================================
-- 3. 检查公告表结构
-- ========================================
SELECT '公告表结构' as info;
DESC t_announcement;

-- ========================================
-- 4. 检查耗材预约表
-- ========================================
SELECT '耗材预约表数据' as info;
SELECT COUNT(*) as consumable_reservation_count FROM t_consumable_reservation;
SELECT * FROM t_consumable_reservation LIMIT 10;

-- ========================================
-- 5. 检查使用记录表
-- ========================================
SELECT '使用记录表数据' as info;
SELECT COUNT(*) as usage_record_count FROM t_usage_record;
SELECT * FROM t_usage_record LIMIT 10;

-- ========================================
-- 6. 检查审批记录表
-- ========================================
SELECT '审批记录表数据' as info;
SELECT COUNT(*) as approval_count FROM t_approval_record;
SELECT * FROM t_approval_record LIMIT 10;
