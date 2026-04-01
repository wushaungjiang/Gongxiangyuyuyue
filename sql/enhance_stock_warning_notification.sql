-- =============================================
-- 库存预警通知方式增强
-- 功能说明：
-- 1. 为耗材库存预警表添加通知状态字段
-- 2. 添加系统设置支持多种通知方式配置
-- 3. 记录每种通知方式的发送状态
-- 
-- 作者：deqi1
-- 日期：2026-03-31
-- =============================================

-- 1. 为耗材库存预警表添加通知相关字段
ALTER TABLE `t_consumable_warning` 
ADD COLUMN IF NOT EXISTS `notification_status` VARCHAR(20) DEFAULT 'PENDING' COMMENT '通知状态：PENDING-待发送，SENT-已发送，FAILED-发送失败',
ADD COLUMN IF NOT EXISTS `websocket_sent` TINYINT DEFAULT 0 COMMENT 'WebSocket 通知是否已发送：0-未发送，1-已发送',
ADD COLUMN IF NOT EXISTS `websocket_time` DATETIME DEFAULT NULL COMMENT 'WebSocket 通知发送时间',
ADD COLUMN IF NOT EXISTS `email_sent` TINYINT DEFAULT 0 COMMENT '邮件通知是否已发送：0-未发送，1-已发送',
ADD COLUMN IF NOT EXISTS `email_time` DATETIME DEFAULT NULL COMMENT '邮件通知发送时间',
ADD COLUMN IF NOT EXISTS `sms_sent` TINYINT DEFAULT 0 COMMENT '短信通知是否已发送：0-未发送，1-已发送',
ADD COLUMN IF NOT EXISTS `sms_time` DATETIME DEFAULT NULL COMMENT '短信通知发送时间';

-- 2. 为系统设置表添加库存预警通知配置
INSERT INTO `system_settings` (`setting_key`, `setting_value`, `setting_type`, `description`, `group_name`, `create_time`, `update_time`)
VALUES 
    ('stock_warning.websocket_enabled', 'true', 'BOOLEAN', '是否启用 WebSocket 实时通知', 'NOTIFICATION', NOW(), NOW()),
    ('stock_warning.email_enabled', 'true', 'BOOLEAN', '是否启用邮件通知', 'NOTIFICATION', NOW(), NOW()),
    ('stock_warning.sms_enabled', 'false', 'BOOLEAN', '是否启用短信通知', 'NOTIFICATION', NOW(), NOW()),
    ('stock_warning.notify_roles', 'ADMIN,TEACHER', 'STRING', '接收预警通知的角色列表', 'NOTIFICATION', NOW(), NOW())
ON DUPLICATE KEY UPDATE 
    `setting_value` = VALUES(`setting_value`),
    `description` = VALUES(`description`),
    `update_time` = NOW();

-- 3. 为用户表添加通知偏好字段（如果不存在）
ALTER TABLE `t_user`
ADD COLUMN IF NOT EXISTS `enable_stock_warning_email` TINYINT DEFAULT 1 COMMENT '是否接收库存预警邮件：0-不接收，1-接收',
ADD COLUMN IF NOT EXISTS `enable_stock_warning_sms` TINYINT DEFAULT 0 COMMENT '是否接收库存预警短信：0-不接收，1-接收';

-- 4. 创建通知日志表用于追踪通知发送记录
CREATE TABLE IF NOT EXISTS `t_notification_log` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键 ID',
    `notification_type` VARCHAR(20) NOT NULL COMMENT '通知类型：STOCK_WARNING, MAINTENANCE, RESERVATION 等',
    `resource_type` VARCHAR(10) COMMENT '资源类型：CONSUMABLE, EQUIPMENT 等',
    `resource_id` BIGINT COMMENT '资源 ID',
    `receiver_id` BIGINT NOT NULL COMMENT '接收人 ID',
    `receiver_name` VARCHAR(100) COMMENT '接收人姓名',
    `channel` VARCHAR(20) NOT NULL COMMENT '通知渠道：WEBSOCKET, EMAIL, SMS',
    `title` VARCHAR(200) NOT NULL COMMENT '通知标题',
    `content` TEXT NOT NULL COMMENT '通知内容',
    `status` VARCHAR(20) DEFAULT 'PENDING' COMMENT '发送状态：PENDING-待发送，SENT-已发送，FAILED-发送失败',
    `send_time` DATETIME COMMENT '发送时间',
    `error_message` TEXT COMMENT '错误信息',
    `retry_count` INT DEFAULT 0 COMMENT '重试次数',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_notification_type` (`notification_type`),
    INDEX `idx_receiver_id` (`receiver_id`),
    INDEX `idx_channel` (`channel`),
    INDEX `idx_status` (`status`),
    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知发送日志表';

-- 5. 插入初始通知模板
INSERT INTO `system_settings` (`setting_key`, `setting_value`, `setting_type`, `description`, `group_name`, `create_time`, `update_time`)
VALUES 
    ('stock_warning.websocket_template', '【库存预警】{consumableName}库存不足，当前库存：{currentStock}{unit}，预警阈值：{threshold}{unit}，请及时处理。', 'STRING', 'WebSocket 通知模板', 'NOTIFICATION_TEMPLATE', NOW(), NOW()),
    ('stock_warning.email_subject', '库存预警通知 - {consumableName}', 'STRING', '邮件通知主题模板', 'NOTIFICATION_TEMPLATE', NOW(), NOW()),
    ('stock_warning.email_template', '<html><body><h2>库存预警通知</h2><p>尊敬的管理员：</p><p>耗材 <strong>{consumableName}</strong> 库存不足，需要及时处理。</p><table border="1" cellpadding="5"><tr><td>当前库存</td><td>{currentStock}{unit}</td></tr><tr><td>预警阈值</td><td>{threshold}{unit}</td></tr><tr><td>预警级别</td><td>{warningLevel}</td></tr><tr><td>预警时间</td><td>{warningTime}</td></tr></table><p>请及时登录系统进行处理。</p><p>此邮件由系统自动发送，请勿回复。</p></body></html>', 'STRING', '邮件通知内容模板', 'NOTIFICATION_TEMPLATE', NOW(), NOW()),
    ('stock_warning.sms_template', '【实验室管理系统】库存预警：{consumableName}库存不足，当前:{currentStock}{unit}，阈值:{threshold}{unit}，请及时处理。', 'STRING', '短信通知模板', 'NOTIFICATION_TEMPLATE', NOW(), NOW())
ON DUPLICATE KEY UPDATE 
    `setting_value` = VALUES(`setting_value`),
    `description` = VALUES(`description`),
    `update_time` = NOW();

-- 完成提示
SELECT '库存预警通知方式增强 SQL 执行完成！' AS message;
