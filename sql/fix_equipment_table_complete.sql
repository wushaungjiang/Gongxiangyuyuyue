-- 修复设备表字段名问题
-- 如果表不存在，则创建表
CREATE TABLE IF NOT EXISTS `t_equipment` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `equipment_name` varchar(100) NOT NULL COMMENT '设备名称',
  `equipment_no` varchar(50) DEFAULT NULL COMMENT '设备编号',
  `category_id` bigint DEFAULT NULL COMMENT '分类ID',
  `brand` varchar(50) DEFAULT NULL COMMENT '品牌',
  `model` varchar(50) DEFAULT NULL COMMENT '型号',
  `dept_id` bigint DEFAULT NULL COMMENT '院系ID',
  `price` decimal(10,2) DEFAULT NULL COMMENT '价格',
  `purchase_date` date DEFAULT NULL COMMENT '购置日期',
  `status` char(1) DEFAULT '0' COMMENT '状态（0正常 1维修 2报废）',
  `is_cross_dept` char(1) DEFAULT '0' COMMENT '是否可跨院系使用（0否 1是）',
  `image_url` varchar(500) DEFAULT NULL COMMENT '图片路径',
  `manager_id` bigint DEFAULT NULL COMMENT '负责人ID',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_by` bigint DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0正常 1删除）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_equipment_no` (`equipment_no`),
  KEY `idx_category_id` (`category_id`),
  KEY `idx_dept_id` (`dept_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备信息表';

-- 如果旧列名存在，则重命名列
-- 检查 equip_name 列是否存在，如果存在则重命名为 equipment_name
SET @exist_col := (SELECT COUNT(*) FROM information_schema.COLUMNS 
                   WHERE TABLE_SCHEMA = DATABASE() 
                   AND TABLE_NAME = 't_equipment' 
                   AND COLUMN_NAME = 'equip_name');

SET @sql := IF(@exist_col > 0, 
               'ALTER TABLE t_equipment CHANGE COLUMN equip_name equipment_name VARCHAR(100) NOT NULL COMMENT ''设备名称''', 
               'SELECT ''equip_name column does not exist''');

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 检查 equip_code 列是否存在，如果存在则重命名为 equipment_no
SET @exist_col := (SELECT COUNT(*) FROM information_schema.COLUMNS 
                   WHERE TABLE_SCHEMA = DATABASE() 
                   AND TABLE_NAME = 't_equipment' 
                   AND COLUMN_NAME = 'equip_code');

SET @sql := IF(@exist_col > 0, 
               'ALTER TABLE t_equipment CHANGE COLUMN equip_code equipment_no VARCHAR(50) COMMENT ''设备编号''', 
               'SELECT ''equip_code column does not exist''');

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 插入测试数据（如果表为空）
INSERT INTO t_equipment (equipment_name, equipment_no, category_id, brand, model, dept_id, price, purchase_date, status, is_cross_dept, manager_id, remark, create_time, update_time)
SELECT * FROM (
    SELECT 
        '高效液相色谱仪' as equipment_name,
        'EQ-2024-001' as equipment_no,
        1 as category_id,
        '安捷伦' as brand,
        '1260 Infinity II' as model,
        1 as dept_id,
        250000.00 as price,
        '2024-01-15' as purchase_date,
        '0' as status,
        '1' as is_cross_dept,
        2 as manager_id,
        '高效液相色谱仪，用于化学分析' as remark,
        NOW() as create_time,
        NOW() as update_time
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM t_equipment WHERE equipment_no = 'EQ-2024-001');

INSERT INTO t_equipment (equipment_name, equipment_no, category_id, brand, model, dept_id, price, purchase_date, status, is_cross_dept, manager_id, remark, create_time, update_time)
SELECT * FROM (
    SELECT 
        '紫外可见分光光度计' as equipment_name,
        'EQ-2024-002' as equipment_no,
        1 as category_id,
        '岛津' as brand,
        'UV-2600' as model,
        1 as dept_id,
        80000.00 as price,
        '2024-02-20' as purchase_date,
        '0' as status,
        '0' as is_cross_dept,
        2 as manager_id,
        '紫外可见分光光度计' as remark,
        NOW() as create_time,
        NOW() as update_time
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM t_equipment WHERE equipment_no = 'EQ-2024-002');

INSERT INTO t_equipment (equipment_name, equipment_no, category_id, brand, model, dept_id, price, purchase_date, status, is_cross_dept, manager_id, remark, create_time, update_time)
SELECT * FROM (
    SELECT 
        'PCR扩增仪' as equipment_name,
        'EQ-2024-003' as equipment_no,
        2 as category_id,
        '伯乐' as brand,
        'T100' as model,
        2 as dept_id,
        45000.00 as price,
        '2024-03-10' as purchase_date,
        '0' as status,
        '1' as is_cross_dept,
        3 as manager_id,
        'PCR扩增仪' as remark,
        NOW() as create_time,
        NOW() as update_time
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM t_equipment WHERE equipment_no = 'EQ-2024-003');

INSERT INTO t_equipment (equipment_name, equipment_no, category_id, brand, model, dept_id, price, purchase_date, status, is_cross_dept, manager_id, remark, create_time, update_time)
SELECT * FROM (
    SELECT 
        '超低温冰箱' as equipment_name,
        'EQ-2024-004' as equipment_no,
        2 as category_id,
        '海尔' as brand,
        'DW-86L388' as model,
        2 as dept_id,
        35000.00 as price,
        '2024-01-25' as purchase_date,
        '1' as status,
        '0' as is_cross_dept,
        3 as manager_id,
        '超低温冰箱，-86度' as remark,
        NOW() as create_time,
        NOW() as update_time
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM t_equipment WHERE equipment_no = 'EQ-2024-004');

INSERT INTO t_equipment (equipment_name, equipment_no, category_id, brand, model, dept_id, price, purchase_date, status, is_cross_dept, manager_id, remark, create_time, update_time)
SELECT * FROM (
    SELECT 
        '高速冷冻离心机' as equipment_name,
        'EQ-2024-005' as equipment_no,
        1 as category_id,
        '贝克曼' as brand,
        'Avanti J-26S' as model,
        1 as dept_id,
        120000.00 as price,
        '2024-02-15' as purchase_date,
        '0' as status,
        '1' as is_cross_dept,
        2 as manager_id,
        '高速冷冻离心机' as remark,
        NOW() as create_time,
        NOW() as update_time
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM t_equipment WHERE equipment_no = 'EQ-2024-005');