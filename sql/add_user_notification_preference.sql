-- 增强库存预警通知功能 - 添加用户通知偏好字段
-- Author: deqi1
-- Date: 2026-03-31

-- 在 t_user 表中添加通知偏好字段
ALTER TABLE t_user ADD COLUMN enable_stock_warning_email INT DEFAULT 1 COMMENT '是否接收库存预警邮件：0-不接收，1-接收';
ALTER TABLE t_user ADD COLUMN enable_stock_warning_sms INT DEFAULT 0 COMMENT '是否接收库存预警短信：0-不接收，1-接收';

-- 更新现有管理员和教师用户默认启用邮件通知
UPDATE t_user SET enable_stock_warning_email = 1 WHERE role IN ('ADMIN', 'TEACHER');
