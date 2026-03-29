-- =====================================================
-- 系统功能模块重构数据库迁移脚本
-- V3__refactor_modules.sql
-- 将"使用记录模块"重构为"使用管理模块"
-- 将"设备报修模块"重构为"维护管理模块"
-- =====================================================

-- =====================================================
-- 一、使用管理模块相关表结构
-- =====================================================

-- 1. 实验室使用登记表（已存在 t_usage_record，保留）

-- 2. 设备损耗上报表（已存在 t_equipment_damage，保留）

-- 3. 耗材领用登记表
CREATE TABLE IF NOT EXISTS t_consumable_pickup (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    consumable_id BIGINT NOT NULL COMMENT '耗材ID',
    consumable_name VARCHAR(100) COMMENT '耗材名称',
    user_id BIGINT NOT NULL COMMENT '领用人ID',
    user_name VARCHAR(50) COMMENT '领用人姓名',
    quantity INT NOT NULL COMMENT '领用数量',
    purpose VARCHAR(500) COMMENT '领用用途',
    status VARCHAR(20) DEFAULT 'pending' COMMENT '状态：pending-待确认, confirmed-已确认, cancelled-已取消',
    pickup_time DATETIME COMMENT '实际领用时间',
    confirmer_id BIGINT COMMENT '确认人ID',
    confirmer_name VARCHAR(50) COMMENT '确认人姓名',
    confirm_time DATETIME COMMENT '确认时间',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    del_flag VARCHAR(1) DEFAULT '0' COMMENT '删除标志：0-未删除，1-已删除',
    INDEX idx_consumable_id (consumable_id),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='耗材领用登记表';

-- 4. 使用记录归档表
CREATE TABLE IF NOT EXISTS t_usage_archive (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    archive_batch VARCHAR(50) NOT NULL COMMENT '归档批次号',
    archive_name VARCHAR(100) COMMENT '归档名称',
    archive_type VARCHAR(20) NOT NULL COMMENT '归档类型：lab-实验室使用, equipment-设备使用, consumable-耗材使用',
    start_date DATE NOT NULL COMMENT '归档开始日期',
    end_date DATE NOT NULL COMMENT '归档结束日期',
    record_count INT DEFAULT 0 COMMENT '归档记录数',
    archive_data LONGTEXT COMMENT '归档数据（JSON格式）',
    archiver_id BIGINT COMMENT '归档人ID',
    archiver_name VARCHAR(50) COMMENT '归档人姓名',
    archive_time DATETIME COMMENT '归档时间',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    del_flag VARCHAR(1) DEFAULT '0' COMMENT '删除标志：0-未删除，1-已删除',
    INDEX idx_archive_batch (archive_batch),
    INDEX idx_archive_type (archive_type),
    INDEX idx_archive_time (archive_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='使用记录归档表';

-- =====================================================
-- 二、维护管理模块相关表结构
-- =====================================================

-- 1. 设备维护计划表（已存在 t_equipment_maintenance，保留并扩展）
-- 添加周期性维护相关字段
ALTER TABLE t_equipment_maintenance 
ADD COLUMN IF NOT EXISTS cycle_type VARCHAR(20) COMMENT '周期类型：daily-每日, weekly-每周, monthly-每月, quarterly-每季度, yearly-每年',
ADD COLUMN IF NOT EXISTS cycle_value INT COMMENT '周期值（如：每周的周几、每月的几号）',
ADD COLUMN IF NOT EXISTS reminder_days INT DEFAULT 3 COMMENT '提前提醒天数',
ADD COLUMN IF NOT EXISTS last_reminder_time DATETIME COMMENT '上次提醒时间',
ADD COLUMN IF NOT EXISTS next_plan_date DATE COMMENT '下次计划维护日期';

-- 2. 维护记录表（已存在 t_equipment_maintenance，用于记录执行情况）
-- 创建维护执行记录表
CREATE TABLE IF NOT EXISTS t_maintenance_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    plan_id BIGINT COMMENT '维护计划ID',
    equipment_id BIGINT NOT NULL COMMENT '设备ID',
    equipment_name VARCHAR(100) COMMENT '设备名称',
    maintenance_type VARCHAR(20) COMMENT '维护类型：daily-日常保养, regular-定期维护, repair-故障维修, calibration-校准检测',
    maintenance_content TEXT COMMENT '维护内容',
    plan_date DATE COMMENT '计划维护日期',
    actual_date DATE COMMENT '实际维护日期',
    maintainer_id BIGINT COMMENT '维护人ID',
    maintainer_name VARCHAR(50) COMMENT '维护人姓名',
    start_time DATETIME COMMENT '开始时间',
    end_time DATETIME COMMENT '结束时间',
    result VARCHAR(20) COMMENT '维护结果：normal-正常, need_repair-需维修, repaired-已维修, scrapped-报废',
    result_desc VARCHAR(500) COMMENT '维护说明',
    cost DECIMAL(10,2) COMMENT '维护费用',
    status VARCHAR(20) DEFAULT 'pending' COMMENT '状态：pending-待维护, in_progress-维护中, completed-已完成, cancelled-已取消',
    images VARCHAR(1000) COMMENT '维护图片（JSON数组）',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    del_flag VARCHAR(1) DEFAULT '0' COMMENT '删除标志：0-未删除，1-已删除',
    INDEX idx_plan_id (plan_id),
    INDEX idx_equipment_id (equipment_id),
    INDEX idx_status (status),
    INDEX idx_plan_date (plan_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维护记录表';

-- 3. 维护提醒表
CREATE TABLE IF NOT EXISTS t_maintenance_reminder (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    plan_id BIGINT NOT NULL COMMENT '维护计划ID',
    equipment_id BIGINT NOT NULL COMMENT '设备ID',
    equipment_name VARCHAR(100) COMMENT '设备名称',
    reminder_type VARCHAR(20) DEFAULT 'maintenance' COMMENT '提醒类型：maintenance-维护提醒, warning-库存预警',
    reminder_time DATETIME NOT NULL COMMENT '提醒时间',
    reminder_content VARCHAR(500) COMMENT '提醒内容',
    status VARCHAR(20) DEFAULT 'pending' COMMENT '状态：pending-待发送, sent-已发送, read-已读',
    send_time DATETIME COMMENT '发送时间',
    receiver_id BIGINT COMMENT '接收人ID',
    receiver_name VARCHAR(50) COMMENT '接收人姓名',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_plan_id (plan_id),
    INDEX idx_equipment_id (equipment_id),
    INDEX idx_status (status),
    INDEX idx_reminder_time (reminder_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维护提醒表';

-- 4. 耗材库存预警表（已存在 t_consumable_warning，保留并扩展）
ALTER TABLE t_consumable_warning
ADD COLUMN IF NOT EXISTS warning_level VARCHAR(20) DEFAULT 'low' COMMENT '预警级别：low-低库存, critical-严重不足',
ADD COLUMN IF NOT EXISTS status VARCHAR(20) DEFAULT 'pending' COMMENT '状态：pending-待处理, processed-已处理, ignored-已忽略',
ADD COLUMN IF NOT EXISTS handler_id BIGINT COMMENT '处理人ID',
ADD COLUMN IF NOT EXISTS handler_name VARCHAR(50) COMMENT '处理人姓名',
ADD COLUMN IF NOT EXISTS handle_time DATETIME COMMENT '处理时间',
ADD COLUMN IF NOT EXISTS handle_remark VARCHAR(500) COMMENT '处理备注';

-- =====================================================
-- 三、更新菜单配置数据
-- =====================================================

-- 插入使用管理模块菜单
INSERT INTO t_system_config (config_key, config_value, config_type, description, create_time, update_time)
VALUES 
('menu.usage_management', '使用管理', 'menu', '使用管理模块菜单', NOW(), NOW()),
('menu.usage_management.lab_usage', '实验室使用登记', 'menu', '实验室使用登记子菜单', NOW(), NOW()),
('menu.usage_management.equipment_damage', '设备损耗上报', 'menu', '设备损耗上报子菜单', NOW(), NOW()),
('menu.usage_management.consumable_pickup', '耗材领用登记', 'menu', '耗材领用登记子菜单', NOW(), NOW()),
('menu.usage_management.archive', '使用记录归档', 'menu', '使用记录归档子菜单', NOW(), NOW())
ON DUPLICATE KEY UPDATE config_value = VALUES(config_value), update_time = NOW();

-- 插入维护管理模块菜单
INSERT INTO t_system_config (config_key, config_value, config_type, description, create_time, update_time)
VALUES 
('menu.maintenance_management', '维护管理', 'menu', '维护管理模块菜单', NOW(), NOW()),
('menu.maintenance_management.plan', '维护计划制定', 'menu', '维护计划制定子菜单', NOW(), NOW()),
('menu.maintenance_management.record', '维护记录录入', 'menu', '维护记录录入子菜单', NOW(), NOW()),
('menu.maintenance_management.reminder', '维护提醒推送', 'menu', '维护提醒推送子菜单', NOW(), NOW()),
('menu.maintenance_management.stock_warning', '耗材库存预警', 'menu', '耗材库存预警子菜单', NOW(), NOW())
ON DUPLICATE KEY UPDATE config_value = VALUES(config_value), update_time = NOW();

-- =====================================================
-- 四、数据迁移
-- =====================================================

-- 将原有的设备维护记录迁移到新的维护记录表
INSERT INTO t_maintenance_record (
    plan_id, equipment_id, equipment_name, maintenance_type, maintenance_content,
    plan_date, actual_date, maintainer_id, maintainer_name, result, result_desc, status, create_time, update_time
)
SELECT 
    id as plan_id,
    equipment_id,
    equipment_name,
    CASE maintenance_type 
        WHEN '1' THEN 'daily'
        WHEN '2' THEN 'regular'
        WHEN '3' THEN 'repair'
        WHEN '4' THEN 'calibration'
        ELSE 'daily'
    END as maintenance_type,
    maintenance_content,
    plan_date,
    actual_date,
    maintainer_id,
    maintainer_name,
    CASE result
        WHEN '1' THEN 'normal'
        WHEN '2' THEN 'need_repair'
        WHEN '3' THEN 'repaired'
        WHEN '4' THEN 'scrapped'
        ELSE 'normal'
    END as result,
    result_desc,
    CASE status
        WHEN '0' THEN 'pending'
        WHEN '1' THEN 'in_progress'
        WHEN '2' THEN 'completed'
        ELSE 'pending'
    END as status,
    create_time,
    update_time
FROM t_equipment_maintenance
WHERE del_flag = '0' OR del_flag IS NULL;