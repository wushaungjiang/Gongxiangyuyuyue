-- ============================================
-- 预约系统功能升级 SQL 脚本
-- 包含：收藏功能表、索引优化等
-- ============================================

-- 1. 创建资源收藏表
CREATE TABLE IF NOT EXISTS `t_user_favorite` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户 ID',
  `resource_type` varchar(20) NOT NULL COMMENT '资源类型 (1:场地 2:设备 3:耗材)',
  `resource_id` bigint(20) NOT NULL COMMENT '资源 ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_resource` (`user_id`, `resource_type`, `resource_id`) COMMENT '用户对同一资源的唯一收藏',
  KEY `idx_user_id` (`user_id`),
  KEY `idx_resource_type` (`resource_type`),
  KEY `idx_resource_id` (`resource_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户资源收藏表';

-- 2. 为现有表添加图片字段（如果不存在）
-- 实验室场地表已有 image_url 字段，跳过

-- 设备表添加图片字段
ALTER TABLE `t_equipment` 
ADD COLUMN IF NOT EXISTS `image_url` varchar(500) DEFAULT NULL COMMENT '设备图片路径' AFTER `status`;

-- 耗材表添加图片字段
ALTER TABLE `t_consumable` 
ADD COLUMN IF NOT EXISTS `image_url` varchar(500) DEFAULT NULL COMMENT '耗材图片路径' AFTER `status`;

-- 3. 优化查询性能 - 添加复合索引
-- 场地表索引优化
ALTER TABLE `t_lab_room` 
ADD INDEX `idx_status_dept` (`status`, `dept_id`),
ADD INDEX `idx_status_cross` (`status`, `is_cross_dept`);

-- 设备表索引优化
ALTER TABLE `t_equipment` 
ADD INDEX `idx_status_dept` (`status`, `dept_id`);

-- 耗材表索引优化
ALTER TABLE `t_consumable` 
ADD INDEX `idx_stock_dept` (`stock_quantity`, `dept_id`);

-- 4. 插入测试数据（可选）
-- 测试收藏数据
INSERT INTO `t_user_favorite` (`user_id`, `resource_type`, `resource_id`, `create_time`) 
VALUES 
(1, '1', 1, NOW()),
(1, '2', 1, NOW()),
(2, '1', 2, NOW())
ON DUPLICATE KEY UPDATE `update_time` = NOW();

-- 5. 查看表结构
SELECT '收藏表创建完成' AS status;
SHOW TABLES LIKE 't_user_favorite';
DESC t_user_favorite;
