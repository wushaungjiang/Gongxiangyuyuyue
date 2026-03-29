-- ============================================================
-- 耗材管理数据修复脚本
-- 目的：修复数据库字段与实体类映射问题，确保数据完整性
-- 执行前请备份数据库
-- ============================================================

USE lab_resource_db;

-- 1. 修复 t_consumable 表字段映射问题
-- ============================================================

-- 1.1 确保所有必要字段存在
ALTER TABLE t_consumable
    ADD COLUMN IF NOT EXISTS consumable_code VARCHAR(50) COMMENT '耗材编号';

ALTER TABLE t_consumable
    ADD COLUMN IF NOT EXISTS category_id BIGINT COMMENT '分类ID';

ALTER TABLE t_consumable
    ADD COLUMN IF NOT EXISTS dept_id BIGINT COMMENT '所属院系ID';

ALTER TABLE t_consumable
    ADD COLUMN IF NOT EXISTS specification VARCHAR(200) COMMENT '规格型号';

ALTER TABLE t_consumable
    ADD COLUMN IF NOT EXISTS warning_threshold INT DEFAULT 0 COMMENT '库存预警阈值';

ALTER TABLE t_consumable
    ADD COLUMN IF NOT EXISTS image_url VARCHAR(500) COMMENT '耗材图片路径';

ALTER TABLE t_consumable
    ADD COLUMN IF NOT EXISTS manager_id BIGINT COMMENT '负责人ID';

-- 1.2 更新现有数据，补充缺失的 consumable_code
UPDATE t_consumable 
SET consumable_code = CONCAT('CONS-', LPAD(id, 4, '0'))
WHERE consumable_code IS NULL OR consumable_code = '';

-- 1.3 更新测试数据，设置合理的库存和预警阈值
UPDATE t_consumable 
SET stock_quantity = 100, 
    warning_threshold = 10,
    specification = '标准规格'
WHERE id IN (1, 2, 3, 4);

UPDATE t_consumable 
SET stock_quantity = 50, 
    warning_threshold = 5,
    specification = '500ml'
WHERE id = 5;

UPDATE t_consumable 
SET stock_quantity = 30, 
    warning_threshold = 3,
    specification = '250ml'
WHERE id = 6;

UPDATE t_consumable 
SET stock_quantity = 200, 
    warning_threshold = 20,
    specification = '10ml'
WHERE id = 7;

-- 2. 验证数据
-- ============================================================

-- 2.1 查看表结构
SELECT '========== t_consumable 表结构 ==========' AS message;
SHOW COLUMNS FROM t_consumable;

-- 2.2 查看耗材数据
SELECT '========== 耗材数据 ==========' AS message;
SELECT 
    id, 
    consumable_name, 
    consumable_code,
    category,
    specification,
    stock_quantity, 
    warning_threshold,
    status, 
    del_flag 
FROM t_consumable 
WHERE del_flag = '0' OR del_flag IS NULL
ORDER BY id;

-- 2.3 检查是否有库存预警
SELECT '========== 库存预警检查 ==========' AS message;
SELECT 
    id,
    consumable_name,
    stock_quantity,
    warning_threshold,
    CASE 
        WHEN stock_quantity <= warning_threshold THEN '需要补货'
        ELSE '库存充足'
    END AS stock_status
FROM t_consumable
WHERE del_flag = '0' OR del_flag IS NULL;

SELECT '========== 数据修复完成 ==========' AS message;
