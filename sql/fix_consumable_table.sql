-- 修复 t_consumable 表结构，使其与实体类匹配

-- 1. 重命名字段
ALTER TABLE `t_consumable` CHANGE COLUMN `consumable_no` `consumable_code` VARCHAR(50) DEFAULT NULL COMMENT '耗材编号';
ALTER TABLE `t_consumable` CHANGE COLUMN `category` `category_id` BIGINT DEFAULT NULL COMMENT '分类ID';
ALTER TABLE `t_consumable` CHANGE COLUMN `warning_quantity` `warning_threshold` INT DEFAULT 0 COMMENT '库存预警阈值';

-- 2. 删除不需要的字段
ALTER TABLE `t_consumable` DROP COLUMN IF EXISTS `price`;
ALTER TABLE `t_consumable` DROP COLUMN IF EXISTS `supplier`;
ALTER TABLE `t_consumable` DROP COLUMN IF EXISTS `storage_location`;

-- 3. 添加缺失的字段
ALTER TABLE `t_consumable` ADD COLUMN IF NOT EXISTS `dept_id` BIGINT DEFAULT NULL COMMENT '所属院系ID' AFTER `category_id`;
ALTER TABLE `t_consumable` ADD COLUMN IF NOT EXISTS `image_url` VARCHAR(500) DEFAULT NULL COMMENT '耗材图片路径' AFTER `status`;
ALTER TABLE `t_consumable` ADD COLUMN IF NOT EXISTS `manager_id` BIGINT DEFAULT NULL COMMENT '负责人ID' AFTER `image_url`;
ALTER TABLE `t_consumable` ADD COLUMN IF NOT EXISTS `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建者' AFTER `del_flag`;
ALTER TABLE `t_consumable` ADD COLUMN IF NOT EXISTS `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新者' AFTER `create_by`;
ALTER TABLE `t_consumable` ADD COLUMN IF NOT EXISTS `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注' AFTER `update_by`;

-- 4. 修改字段类型
ALTER TABLE `t_consumable` MODIFY COLUMN `stock_quantity` INT DEFAULT 0 COMMENT '库存数量';

-- 5. 添加外键约束（可选）
-- ALTER TABLE `t_consumable` ADD CONSTRAINT `fk_consumable_dept` FOREIGN KEY (`dept_id`) REFERENCES `t_department`(`id`);
-- ALTER TABLE `t_consumable` ADD CONSTRAINT `fk_consumable_category` FOREIGN KEY (`category_id`) REFERENCES `t_category`(`id`);