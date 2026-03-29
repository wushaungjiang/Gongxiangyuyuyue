-- ============================================================
-- 关键问题修复脚本
-- 目的：修复数据库字段与实体类映射不一致的问题
-- 执行前请备份数据库
-- ============================================================

-- 1. 修复耗材预约表 (t_consumable_reservation) 字段映射问题
-- ============================================================

-- 1.1 重命名 created_at 为 create_time
ALTER TABLE t_consumable_reservation 
CHANGE COLUMN created_at create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间';

-- 1.2 重命名 updated_at 为 update_time
ALTER TABLE t_consumable_reservation 
CHANGE COLUMN updated_at update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间';

-- 1.3 添加 del_flag 字段（如果不存在）
ALTER TABLE t_consumable_reservation 
ADD COLUMN IF NOT EXISTS del_flag CHAR(1) DEFAULT '0' COMMENT '删除标记（0-未删除，1-已删除）';

-- 1.4 添加 cancelled_by 字段（如果不存在）
ALTER TABLE t_consumable_reservation 
ADD COLUMN IF NOT EXISTS cancelled_by VARCHAR(50) COMMENT '取消人';

-- 1.5 添加 cancelled_by_id 字段（如果不存在）
ALTER TABLE t_consumable_reservation 
ADD COLUMN IF NOT EXISTS cancelled_by_id BIGINT COMMENT '取消人ID';

-- 1.6 添加 reminder_sent 字段（如果不存在）
ALTER TABLE t_consumable_reservation 
ADD COLUMN IF NOT EXISTS reminder_sent TINYINT(1) DEFAULT 0 COMMENT '是否已发送提醒';

-- 2. 修复耗材表 (t_consumable) 字段映射问题
-- ============================================================

-- 2.1 重命名 created_at 为 create_time（如果存在）
ALTER TABLE t_consumable 
CHANGE COLUMN created_at create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间';

-- 2.2 重命名 updated_at 为 update_time（如果存在）
ALTER TABLE t_consumable 
CHANGE COLUMN updated_at update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间';

-- 2.3 添加 del_flag 字段（如果不存在）
ALTER TABLE t_consumable 
ADD COLUMN IF NOT EXISTS del_flag CHAR(1) DEFAULT '0' COMMENT '删除标记（0-未删除，1-已删除）';

-- 2.4 添加 consumable_code 字段（如果不存在）
ALTER TABLE t_consumable 
ADD COLUMN IF NOT EXISTS consumable_code VARCHAR(50) COMMENT '耗材编号';

-- 2.5 添加 category_id 字段（如果不存在）
ALTER TABLE t_consumable 
ADD COLUMN IF NOT EXISTS category_id BIGINT COMMENT '分类ID';

-- 2.6 添加 dept_id 字段（如果不存在）
ALTER TABLE t_consumable 
ADD COLUMN IF NOT EXISTS dept_id BIGINT COMMENT '所属院系ID';

-- 2.7 添加 specification 字段（如果不存在）
ALTER TABLE t_consumable 
ADD COLUMN IF NOT EXISTS specification VARCHAR(200) COMMENT '规格型号';

-- 2.8 添加 warning_threshold 字段（如果不存在）
ALTER TABLE t_consumable 
ADD COLUMN IF NOT EXISTS warning_threshold INT DEFAULT 0 COMMENT '库存预警阈值';

-- 2.9 添加 image_url 字段（如果不存在）
ALTER TABLE t_consumable 
ADD COLUMN IF NOT EXISTS image_url VARCHAR(500) COMMENT '耗材图片路径';

-- 2.10 添加 manager_id 字段（如果不存在）
ALTER TABLE t_consumable 
ADD COLUMN IF NOT EXISTS manager_id BIGINT COMMENT '负责人ID';

-- 3. 插入测试数据（如果不存在）
-- ============================================================

-- 3.1 插入耗材测试数据
INSERT INTO t_consumable (consumable_name, consumable_code, specification, unit, stock_quantity, warning_threshold, status, create_time, update_time, del_flag)
SELECT '试剂A', 'REAG-001', '500ml', '瓶', 100, 10, '0', NOW(), NOW(), '0'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM t_consumable WHERE consumable_name = '试剂A' AND del_flag = '0');

INSERT INTO t_consumable (consumable_name, consumable_code, specification, unit, stock_quantity, warning_threshold, status, create_time, update_time, del_flag)
SELECT '试剂B', 'REAG-002', '250ml', '瓶', 50, 5, '0', NOW(), NOW(), '0'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM t_consumable WHERE consumable_name = '试剂B' AND del_flag = '0');

INSERT INTO t_consumable (consumable_name, consumable_code, specification, unit, stock_quantity, warning_threshold, status, create_time, update_time, del_flag)
SELECT '试管', 'TUBE-001', '10ml', '支', 200, 20, '0', NOW(), NOW(), '0'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM t_consumable WHERE consumable_name = '试管' AND del_flag = '0');

-- 3.2 插入场地测试数据
INSERT INTO t_lab_room (room_name, room_code, location, capacity, status, create_time, update_time, del_flag)
SELECT '实验室A101', 'LAB-001', '教学楼A栋1楼', 30, '0', NOW(), NOW(), '0'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM t_lab_room WHERE room_name = '实验室A101' AND del_flag = '0');

INSERT INTO t_lab_room (room_name, room_code, location, capacity, status, create_time, update_time, del_flag)
SELECT '实验室B202', 'LAB-002', '教学楼B栋2楼', 40, '0', NOW(), NOW(), '0'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM t_lab_room WHERE room_name = '实验室B202' AND del_flag = '0');

-- 4. 验证修复结果
-- ============================================================

-- 4.1 查看耗材预约表结构
SELECT '========== t_consumable_reservation 表结构 ==========' AS message;
SHOW COLUMNS FROM t_consumable_reservation;

-- 4.2 查看耗材表结构
SELECT '========== t_consumable 表结构 ==========' AS message;
SHOW COLUMNS FROM t_consumable;

-- 4.3 查看场地表结构
SELECT '========== t_lab_room 表结构 ==========' AS message;
SHOW COLUMNS FROM t_lab_room;

-- 4.4 查看耗材数据
SELECT '========== 耗材数据 ==========' AS message;
SELECT id, consumable_name, consumable_code, stock_quantity, status FROM t_consumable WHERE del_flag = '0' OR del_flag IS NULL LIMIT 10;

-- 4.5 查看场地数据
SELECT '========== 场地数据 ==========' AS message;
SELECT id, room_name, room_code, capacity, status FROM t_lab_room WHERE del_flag = '0' OR del_flag IS NULL LIMIT 10;

SELECT '========== 数据库修复完成 ==========' AS message;
