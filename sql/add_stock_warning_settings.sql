-- 增强库存预警通知功能 - 添加系统设置
-- Author: deqi1
-- Date: 2026-03-31

INSERT INTO t_system_settings (setting_key, setting_value, setting_name, description, category) VALUES
('stock_warning.websocket_enabled', 'true', 'WebSocket 通知开关', '是否启用 WebSocket 实时通知', 'STOCK_WARNING')
ON DUPLICATE KEY UPDATE setting_value = 'true';

INSERT INTO t_system_settings (setting_key, setting_value, setting_name, description, category) VALUES
('stock_warning.email_enabled', 'true', '邮件通知开关', '是否启用邮件通知', 'STOCK_WARNING')
ON DUPLICATE KEY UPDATE setting_value = 'true';

INSERT INTO t_system_settings (setting_key, setting_value, setting_name, description, category) VALUES
('stock_warning.sms_enabled', 'false', '短信通知开关', '是否启用短信通知', 'STOCK_WARNING')
ON DUPLICATE KEY UPDATE setting_value = 'false';

INSERT INTO t_system_settings (setting_key, setting_value, setting_name, description, category) VALUES
('stock_warning.notify_roles', 'ADMIN,TEACHER', '通知角色', '接收库存预警通知的角色列表，逗号分隔', 'STOCK_WARNING')
ON DUPLICATE KEY UPDATE setting_value = 'ADMIN,TEACHER';
