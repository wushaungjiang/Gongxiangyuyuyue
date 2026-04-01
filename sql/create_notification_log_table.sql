-- 增强库存预警通知功能 - 创建通知日志表
-- Author: deqi1
-- Date: 2026-03-31

CREATE TABLE IF NOT EXISTS `t_notification_log` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `notification_type` VARCHAR(20) NOT NULL COMMENT '通知类型：STOCK_WARNING, MAINTENANCE, RESERVATION 等',
  `resource_type` VARCHAR(10) DEFAULT NULL COMMENT '资源类型：CONSUMABLE, EQUIPMENT 等',
  `resource_id` BIGINT(20) DEFAULT NULL COMMENT '资源 ID',
  `receiver_id` BIGINT(20) NOT NULL COMMENT '接收人 ID',
  `receiver_name` VARCHAR(100) DEFAULT NULL COMMENT '接收人姓名',
  `channel` VARCHAR(20) NOT NULL COMMENT '通知渠道：WEBSOCKET, EMAIL, SMS',
  `title` VARCHAR(200) NOT NULL COMMENT '通知标题',
  `content` TEXT NOT NULL COMMENT '通知内容',
  `status` VARCHAR(20) NOT NULL COMMENT '发送状态：PENDING-待发送，SENT-已发送，FAILED-发送失败',
  `send_time` DATETIME DEFAULT NULL COMMENT '发送时间',
  `error_message` TEXT DEFAULT NULL COMMENT '错误信息',
  `retry_count` INT DEFAULT 0 COMMENT '重试次数',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_receiver_id` (`receiver_id`),
  KEY `idx_notification_type` (`notification_type`),
  KEY `idx_channel` (`channel`),
  KEY `idx_status` (`status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知日志表';
