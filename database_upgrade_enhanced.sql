-- ============================================
-- 实验室资源预约管理系统功能增强 SQL 脚本
-- 包含：维护管理增强、数据统计增强、消息通知功能
-- ============================================

-- 1. 创建消息通知记录表 t_system_notification
CREATE TABLE IF NOT EXISTS `t_system_notification` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `title` varchar(200) NOT NULL COMMENT '通知标题',
  `content` text COMMENT '通知内容',
  `notification_type` varchar(50) NOT NULL COMMENT '通知类型 (MAINTENANCE_REMINDER 维护提醒/CONSUMABLE_WARNING 耗材预警/RESOLUTION_STATUS 预约状态/SYSTEM 系统通知)',
  `receiver_id` bigint(20) NOT NULL COMMENT '接收人 ID',
  `receiver_name` varchar(50) DEFAULT NULL COMMENT '接收人姓名',
  `sender_id` bigint(20) DEFAULT NULL COMMENT '发送人 ID (系统通知为 0)',
  `sender_name` varchar(50) DEFAULT '系统' COMMENT '发送人姓名',
  `send_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
  `read_status` varchar(1) DEFAULT '0' COMMENT '阅读状态 (0 未读 1 已读)',
  `read_time` datetime DEFAULT NULL COMMENT '阅读时间',
  `notification_channel` varchar(50) DEFAULT '站内信' COMMENT '通知渠道 (站内信/邮件/短信)',
  `send_status` varchar(1) DEFAULT '1' COMMENT '发送状态 (0 失败 1 成功)',
  `related_business_id` bigint(20) DEFAULT NULL COMMENT '关联业务 ID (如维护计划 ID、预警 ID 等)',
  `related_business_type` varchar(50) DEFAULT NULL COMMENT '关联业务类型',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_receiver_id` (`receiver_id`),
  KEY `idx_read_status` (`read_status`),
  KEY `idx_send_time` (`send_time`),
  KEY `idx_notification_type` (`notification_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统消息通知记录表';

-- 2. 为耗材库存预警表添加通知相关字段
ALTER TABLE `t_consumable_warning` 
ADD COLUMN IF NOT EXISTS `notification_sent` varchar(1) DEFAULT '0' COMMENT '是否已发送通知 (0 否 1 是)' AFTER `handle_remark`,
ADD COLUMN IF NOT EXISTS `notification_time` datetime DEFAULT NULL COMMENT '通知发送时间' AFTER `notification_sent`;

-- 3. 为维护计划表添加提醒相关字段
ALTER TABLE `t_equipment_maintenance`
ADD COLUMN IF NOT EXISTS `reminder_sent` varchar(1) DEFAULT '0' COMMENT '是否已发送提醒 (0 否 1 是)' AFTER `plan_cycle`,
ADD COLUMN IF NOT EXISTS `last_reminder_time` datetime DEFAULT NULL COMMENT '上次提醒时间' AFTER `reminder_sent`;

-- 4. 创建统计数据缓存表 t_statistics_cache (用于提高查询性能)
CREATE TABLE IF NOT EXISTS `t_statistics_cache` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `stat_type` varchar(50) NOT NULL COMMENT '统计类型 (RESOURCE_USAGE 资源使用率/RESERVATION_SUCCESS 预约成功率/EQUIPMENT_LOSS 设备损耗)',
  `stat_dimension` varchar(50) NOT NULL COMMENT '统计维度 (LAB_ROOM 场地/EQUIPMENT 设备/CONSUMABLE 耗材/DEPARTMENT 院系)',
  `dimension_id` bigint(20) DEFAULT NULL COMMENT '维度 ID (如场地 ID、设备 ID 等，按类型统计时为 NULL)',
  `dimension_name` varchar(100) DEFAULT NULL COMMENT '维度名称',
  `total_count` int(11) DEFAULT 0 COMMENT '总数量',
  `used_count` int(11) DEFAULT 0 COMMENT '使用数量',
  `success_count` int(11) DEFAULT 0 COMMENT '成功数量',
  `failure_count` int(11) DEFAULT 0 COMMENT '失败数量',
  `usage_rate` decimal(10,2) DEFAULT 0.00 COMMENT '使用率 (%)',
  `success_rate` decimal(10,2) DEFAULT 0.00 COMMENT '成功率 (%)',
  `growth_rate_yoy` decimal(10,2) DEFAULT 0.00 COMMENT '同比增长率 (%)',
  `growth_rate_mom` decimal(10,2) DEFAULT 0.00 COMMENT '环比增长率 (%)',
  `stat_date` date NOT NULL COMMENT '统计日期',
  `stat_period` varchar(20) NOT NULL COMMENT '统计周期 (DAILY/WEEKLY/MONTHLY/YEARLY)',
  `extra_data` text COMMENT '额外数据 (JSON 格式)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_type_dimension_date` (`stat_type`, `stat_dimension`, `dimension_id`, `stat_date`),
  KEY `idx_stat_type` (`stat_type`),
  KEY `idx_stat_date` (`stat_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='统计数据缓存表';

-- 5. 创建设备损耗统计表 t_equipment_loss_stats
CREATE TABLE IF NOT EXISTS `t_equipment_loss_stats` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `equipment_type` varchar(50) NOT NULL COMMENT '设备类型',
  `total_count` int(11) DEFAULT 0 COMMENT '设备总数',
  `fault_count` int(11) DEFAULT 0 COMMENT '故障次数',
  `repairing_count` int(11) DEFAULT 0 COMMENT '维修中数量',
  `scrapped_count` int(11) DEFAULT 0 COMMENT '报废数量',
  `loss_rate` decimal(10,2) DEFAULT 0.00 COMMENT '损耗率 (%)',
  `stat_date` date NOT NULL COMMENT '统计日期',
  `stat_period` varchar(20) NOT NULL COMMENT '统计周期 (MONTHLY/YEARLY)',
  `trend_data` text COMMENT '趋势数据 (JSON 格式)' COMMENT '近 12 个月的故障趋势',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_type_date` (`equipment_type`, `stat_date`),
  KEY `idx_equipment_type` (`equipment_type`),
  KEY `idx_stat_date` (`stat_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备损耗统计表';

-- 6. 插入系统通知类型字典
INSERT INTO `sys_dict` (`dict_code`, `dict_name`, `item_value`, `item_label`, `sort_order`, `remark`) 
VALUES 
('NOTIFICATION_TYPE', '通知类型', 'MAINTENANCE_REMINDER', '维护提醒', 1, '系统通知类型'),
('NOTIFICATION_TYPE', '通知类型', 'CONSUMABLE_WARNING', '耗材预警', 2, '系统通知类型'),
('NOTIFICATION_TYPE', '通知类型', 'RESERVATION_STATUS', '预约状态', 3, '系统通知类型'),
('NOTIFICATION_TYPE', '通知类型', 'SYSTEM', '系统通知', 4, '系统通知类型'),
('NOTIFICATION_CHANNEL', '通知渠道', '站内信', '站内信', 1, '通知发送渠道'),
('NOTIFICATION_CHANNEL', '通知渠道', '邮件', '邮件通知', 2, '通知发送渠道'),
('NOTIFICATION_CHANNEL', '通知渠道', '短信', '短信通知', 3, '通知发送渠道')
ON DUPLICATE KEY UPDATE `update_time` = NOW();

-- 7. 查看新增表结构
SELECT '===== 系统通知表结构 =====' AS message;
DESC t_system_notification;

SELECT '===== 统计数据缓存表结构 =====' AS message;
DESC t_statistics_cache;

SELECT '===== 设备损耗统计表结构 =====' AS message;
DESC t_equipment_loss_stats;

SELECT '===== 数据库功能增强完成 =====' AS message;
