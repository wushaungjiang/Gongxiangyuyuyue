-- ============================================
-- 设备报修和维护管理功能升级 SQL 脚本
-- ============================================

-- 1. 创建设备报修工单表 t_equipment_repair
CREATE TABLE IF NOT EXISTS `t_equipment_repair` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `equipment_id` bigint(20) NOT NULL COMMENT '设备 ID',
  `equipment_name` varchar(100) DEFAULT NULL COMMENT '设备名称',
  `fault_type` varchar(50) DEFAULT NULL COMMENT '故障类型',
  `description` text COMMENT '故障描述',
  `urgency` varchar(20) DEFAULT 'MEDIUM' COMMENT '紧急程度 (LOW/MEDIUM/HIGH/CRITICAL)',
  `status` varchar(20) DEFAULT 'PENDING' COMMENT '状态 (PENDING 待处理/APPROVED 审核通过/REJECTED 已驳回/IN_PROGRESS 处理中/COMPLETED 已完成)',
  `applicant_id` bigint(20) DEFAULT NULL COMMENT '申请人 ID',
  `applicant_name` varchar(50) DEFAULT NULL COMMENT '申请人姓名',
  `apply_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
  `auditor_id` bigint(20) DEFAULT NULL COMMENT '审核人 ID',
  `auditor_name` varchar(50) DEFAULT NULL COMMENT '审核人姓名',
  `audit_time` datetime DEFAULT NULL COMMENT '审核时间',
  `audit_remark` varchar(500) DEFAULT NULL COMMENT '审核意见',
  `maintainer_id` bigint(20) DEFAULT NULL COMMENT '维修人员 ID',
  `maintainer_name` varchar(50) DEFAULT NULL COMMENT '维修人员姓名',
  `repair_content` text COMMENT '维修内容',
  `consumables_used` varchar(500) DEFAULT NULL COMMENT '使用的耗材 (JSON 格式)',
  `repair_start_time` datetime DEFAULT NULL COMMENT '维修开始时间',
  `repair_end_time` datetime DEFAULT NULL COMMENT '维修完成时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_equipment_id` (`equipment_id`),
  KEY `idx_status` (`status`),
  KEY `idx_applicant_id` (`applicant_id`),
  KEY `idx_apply_time` (`apply_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备报修工单表';

-- 2. 修改设备维护计划表 t_equipment_maintenance
ALTER TABLE `t_equipment_maintenance` 
ADD COLUMN IF NOT EXISTS `maintenance_content` text COMMENT '维护内容' AFTER `maintenance_type`,
ADD COLUMN IF NOT EXISTS `result` varchar(500) DEFAULT NULL COMMENT '维护结果' AFTER `maintainer_name`,
ADD COLUMN IF NOT EXISTS `consumables_used` varchar(500) DEFAULT NULL COMMENT '使用的耗材 (JSON 格式)' AFTER `result`,
ADD COLUMN IF NOT EXISTS `photos` varchar(1000) DEFAULT NULL COMMENT '现场照片 (多张图片 URL，逗号分隔)' AFTER `consumables_used`,
ADD COLUMN IF NOT EXISTS `next_maintenance_date` date DEFAULT NULL COMMENT '下次维护日期' AFTER `maintenance_date`,
ADD COLUMN IF NOT EXISTS `plan_cycle` varchar(20) DEFAULT NULL COMMENT '计划周期 (DAILY/WEEKLY/MONTHLY/QUARTERLY/YEARLY)' AFTER `next_maintenance_date`;

-- 3. 创建耗材库存预警表 t_consumable_warning
CREATE TABLE IF NOT EXISTS `t_consumable_warning` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `consumable_id` bigint(20) NOT NULL COMMENT '耗材 ID',
  `consumable_name` varchar(100) DEFAULT NULL COMMENT '耗材名称',
  `current_stock` int(11) DEFAULT 0 COMMENT '当前库存',
  `threshold` int(11) DEFAULT 0 COMMENT '预警阈值',
  `warning_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '预警时间',
  `status` varchar(1) DEFAULT '0' COMMENT '处理状态 (0 未处理 1 已处理)',
  `handler_id` bigint(20) DEFAULT NULL COMMENT '处理人 ID',
  `handler_name` varchar(50) DEFAULT NULL COMMENT '处理人姓名',
  `handle_time` datetime DEFAULT NULL COMMENT '处理时间',
  `handle_remark` varchar(500) DEFAULT NULL COMMENT '处理说明',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_consumable_id` (`consumable_id`),
  KEY `idx_status` (`status`),
  KEY `idx_warning_time` (`warning_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='耗材库存预警记录表';

-- 4. 为设备表添加维修状态字段
ALTER TABLE `t_equipment` 
ADD COLUMN IF NOT EXISTS `repair_status` varchar(20) DEFAULT 'NORMAL' COMMENT '维修状态 (NORMAL 正常/REPAIRING 维修中/SCRAPPED 报废)' AFTER `status`;

-- 5. 插入基础数据 - 紧急程度字典
INSERT INTO `sys_dict` (`dict_code`, `dict_name`, `item_value`, `item_label`, `sort_order`, `remark`) 
VALUES 
('URGENCY_LEVEL', '紧急程度', 'LOW', '低', 1, '设备报修紧急程度'),
('URGENCY_LEVEL', '紧急程度', 'MEDIUM', '中', 2, '设备报修紧急程度'),
('URGENCY_LEVEL', '紧急程度', 'HIGH', '高', 3, '设备报修紧急程度'),
('URGENCY_LEVEL', '紧急程度', 'CRITICAL', '紧急', 4, '设备报修紧急程度')
ON DUPLICATE KEY UPDATE `update_time` = NOW();

-- 6. 查看表结构
SELECT '===== 设备报修表结构 =====' AS message;
DESC t_equipment_repair;

SELECT '===== 设备维护表结构 =====' AS message;
DESC t_equipment_maintenance;

SELECT '===== 耗材预警表结构 =====' AS message;
DESC t_consumable_warning;

SELECT '===== 数据库升级完成 =====' AS message;
