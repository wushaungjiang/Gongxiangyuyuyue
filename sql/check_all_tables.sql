-- 检查所有问题相关的数据库表
-- 1. 检查耗材表
SELECT '耗材表 t_consumable' as check_item;
SELECT COUNT(*) as consumable_count FROM t_consumable;
SHOW COLUMNS FROM t_consumable;

-- 2. 检查耗材预约表
SELECT '耗材预约表 t_consumable_reservation' as check_item;
SELECT COUNT(*) as consumable_reservation_count FROM t_consumable_reservation;
SHOW COLUMNS FROM t_consumable_reservation;

-- 3. 检查公告表
SELECT '公告表 t_announcement' as check_item;
SELECT COUNT(*) as announcement_count FROM t_announcement;
SHOW COLUMNS FROM t_announcement;

-- 4. 检查设备表
SELECT '设备表 t_equipment' as check_item;
SELECT COUNT(*) as equipment_count FROM t_equipment WHERE del_flag = '0' OR del_flag IS NULL;
SHOW COLUMNS FROM t_equipment;

-- 5. 检查审批记录表
SELECT '审批记录表 t_approval_record' as check_item;
SELECT COUNT(*) as approval_count FROM t_approval_record;
SHOW COLUMNS FROM t_approval_record;
