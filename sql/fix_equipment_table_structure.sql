-- 修复设备表结构，使其与实体类匹配
-- 执行前请先备份数据

-- 1. 添加缺失的字段
ALTER TABLE t_equipment 
ADD COLUMN IF NOT EXISTS quantity INT DEFAULT 1 COMMENT '数量' AFTER price,
ADD COLUMN IF NOT EXISTS available_quantity INT DEFAULT 1 COMMENT '可用数量' AFTER quantity,
ADD COLUMN IF NOT EXISTS description TEXT COMMENT '设备描述' AFTER available_quantity,
ADD COLUMN IF NOT EXISTS lab_room_id BIGINT DEFAULT NULL COMMENT '所属实验室ID' AFTER description,
ADD COLUMN IF NOT EXISTS lab_room_name VARCHAR(100) DEFAULT NULL COMMENT '所属实验室名称' AFTER lab_room_id,
ADD COLUMN IF NOT EXISTS specification VARCHAR(200) DEFAULT NULL COMMENT '规格参数' AFTER lab_room_name,
ADD COLUMN IF NOT EXISTS supplier VARCHAR(100) DEFAULT NULL COMMENT '供应商' AFTER specification,
ADD COLUMN IF NOT EXISTS purchase_price DECIMAL(10,2) DEFAULT NULL COMMENT '购买价格' AFTER supplier;

-- 2. 添加 category 字段（字符串类型）
ALTER TABLE t_equipment 
ADD COLUMN IF NOT EXISTS category VARCHAR(50) DEFAULT NULL COMMENT '设备分类' AFTER equipment_no;

-- 3. 如果原来有 category_id 数据，迁移到 category 字段（可选）
-- UPDATE t_equipment SET category = CAST(category_id AS CHAR) WHERE category_id IS NOT NULL;

-- 4. 修改 status 字段长度确保足够
ALTER TABLE t_equipment MODIFY COLUMN status CHAR(1) DEFAULT '0' COMMENT '状态（0空闲 1占用 2维护中 3已报废）';

-- 5. 添加 del_flag 字段（如果不存在）
ALTER TABLE t_equipment 
ADD COLUMN IF NOT EXISTS del_flag CHAR(1) DEFAULT '0' COMMENT '删除标志（0正常 1删除）';

-- 6. 查看表结构确认
DESC t_equipment;