-- 诊断和修复所有模块问题
-- 执行顺序：先检查表结构，再检查数据，最后修复

-- ========================================
-- 1. 检查耗材表结构和数据
-- ========================================

-- 检查耗材表是否存在
SELECT '检查耗材表' AS step;
SHOW TABLES LIKE 't_consumable';

-- 查看耗材表结构
DESC t_consumable;

-- 检查耗材数据
SELECT COUNT(*) AS consumable_count FROM t_consumable;
SELECT * FROM t_consumable LIMIT 5;

-- ========================================
-- 2. 检查设备表结构和数据
-- ========================================

-- 检查设备表结构
SELECT '检查设备表' AS step;
DESC t_equipment;

-- 检查设备数据
SELECT COUNT(*) AS equipment_count FROM t_equipment;
SELECT id, equipment_name, status, del_flag FROM t_equipment LIMIT 5;

-- ========================================
-- 3. 检查公告表结构和数据
-- ========================================

-- 检查公告表结构
SELECT '检查公告表' AS step;
DESC t_announcement;

-- 检查公告数据
SELECT COUNT(*) AS announcement_count FROM t_announcement;
SELECT id, title, status, type, del_flag FROM t_announcement LIMIT 5;

-- ========================================
-- 4. 检查审批记录表
-- ========================================

-- 检查审批记录表结构
SELECT '检查审批记录表' AS step;
DESC t_approval_record;

-- 检查耗材相关的审批记录
SELECT COUNT(*) AS consumable_approval_count 
FROM t_approval_record 
WHERE resource_type = 'consumable';

-- 检查所有审批记录
SELECT id, resource_type, resource_id, applicant_name, status, apply_time 
FROM t_approval_record 
ORDER BY apply_time DESC 
LIMIT 10;

-- ========================================
-- 5. 修复耗材表缺失字段（如果存在）
-- ========================================

-- 添加存储过程来安全地添加字段
DELIMITER $$

DROP PROCEDURE IF EXISTS fix_consumable_table$$
CREATE PROCEDURE fix_consumable_table()
BEGIN
    -- 检查并添加 reservation_limit 字段
    IF NOT EXISTS (
        SELECT * FROM information_schema.COLUMNS 
        WHERE TABLE_SCHEMA = DATABASE() 
        AND TABLE_NAME = 't_consumable' 
        AND COLUMN_NAME = 'reservation_limit'
    ) THEN
        ALTER TABLE t_consumable 
        ADD COLUMN reservation_limit INT DEFAULT 10 COMMENT '单次预约最大数量' 
        AFTER total_stock;
    END IF;
    
    -- 检查并添加 reserved_quantity 字段
    IF NOT EXISTS (
        SELECT * FROM information_schema.COLUMNS 
        WHERE TABLE_SCHEMA = DATABASE() 
        AND TABLE_NAME = 't_consumable' 
        AND COLUMN_NAME = 'reserved_quantity'
    ) THEN
        ALTER TABLE t_consumable 
        ADD COLUMN reserved_quantity INT DEFAULT 0 COMMENT '已预约数量' 
        AFTER reservation_limit;
    END IF;
END$$

DELIMITER ;

-- 执行修复存储过程
CALL fix_consumable_table();

-- 删除临时存储过程
DROP PROCEDURE IF EXISTS fix_consumable_table;

-- ========================================
-- 6. 插入测试耗材数据（如果耗材表为空）
-- ========================================

-- 如果耗材表没有数据，插入测试数据
INSERT INTO t_consumable (name, specification, unit, total_stock, available_stock, reservation_limit, reserved_quantity, location, description, status, del_flag, create_time, update_time)
SELECT * FROM (
    SELECT '实验手套' AS name, 'M/L/XL' AS specification, '盒' AS unit, 100 AS total_stock, 80 AS available_stock, 10 AS reservation_limit, 5 AS reserved_quantity, '化学品仓库' AS location, '一次性防护手套' AS description, '0' AS status, '0' AS del_flag, NOW() AS create_time, NOW() AS update_time
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM t_consumable LIMIT 1);

INSERT INTO t_consumable (name, specification, unit, total_stock, available_stock, reservation_limit, reserved_quantity, location, description, status, del_flag, create_time, update_time)
SELECT * FROM (
    SELECT '护目镜' AS name, '标准型' AS specification, '个' AS unit, 50 AS total_stock, 45 AS available_stock, 5 AS reservation_limit, 2 AS reserved_quantity, '安全设备柜' AS location, '化学实验防护眼镜' AS description, '0' AS status, '0' AS del_flag, NOW() AS create_time, NOW() AS update_time
) AS tmp
WHERE (SELECT COUNT(*) FROM t_consumable) < 2;

INSERT INTO t_consumable (name, specification, unit, total_stock, available_stock, reservation_limit, reserved_quantity, location, description, status, del_flag, create_time, update_time)
SELECT * FROM (
    SELECT '实验服' AS name, '白色/M/L/XL' AS specification, '件' AS unit, 30 AS total_stock, 25 AS available_stock, 3 AS reservation_limit, 1 AS reserved_quantity, '防护用品柜' AS location, '白色长袖实验服' AS description, '0' AS status, '0' AS del_flag, NOW() AS create_time, NOW() AS update_time
) AS tmp
WHERE (SELECT COUNT(*) FROM t_consumable) < 3;

-- ========================================
-- 7. 插入测试公告数据（如果公告表为空）
-- ========================================

-- 如果公告表没有数据，插入测试数据
INSERT INTO t_announcement (title, content, type, status, publisher_name, view_count, is_top, priority, del_flag, create_time, update_time)
SELECT * FROM (
    SELECT '实验室开放通知' AS title, '本学期实验室正常开放，请同学们遵守实验室管理规定。' AS content, '0' AS type, '1' AS status, '管理员' AS publisher_name, 0 AS view_count, 0 AS is_top, 1 AS priority, '0' AS del_flag, NOW() AS create_time, NOW() AS update_time
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM t_announcement LIMIT 1);

-- ========================================
-- 8. 最终验证
-- ========================================

-- 验证修复结果
SELECT '验证结果' AS step;
SELECT '耗材' AS type, COUNT(*) AS count FROM t_consumable
UNION ALL
SELECT '设备' AS type, COUNT(*) AS count FROM t_equipment
UNION ALL
SELECT '公告' AS type, COUNT(*) AS count FROM t_announcement
UNION ALL
SELECT '审批记录' AS type, COUNT(*) AS count FROM t_approval_record;

-- 显示耗材表结构
SELECT '耗材表最终结构' AS info;
DESC t_consumable;

-- 显示耗材数据
SELECT '耗材数据' AS info;
SELECT id, name, specification, unit, total_stock, available_stock, reservation_limit, reserved_quantity, status FROM t_consumable;

-- 显示公告数据
SELECT '公告数据' AS info;
SELECT id, title, type, status, publisher_name, view_count FROM t_announcement;
