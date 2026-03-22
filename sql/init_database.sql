-- ========================================
-- 实验室资源预约管理系统 - 数据库初始化脚本
-- 创建时间：2026-03-14
-- 作者：deqi1
-- ========================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS `lab_resource_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `lab_resource_db`;

-- ========================================
-- 1. 院系表 (t_department)
-- ========================================
DROP TABLE IF EXISTS `t_department`;
CREATE TABLE `t_department` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '院系ID',
  `dept_name` VARCHAR(100) NOT NULL COMMENT '院系名称',
  `leader` VARCHAR(50) DEFAULT NULL COMMENT '负责人',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
  `del_flag` CHAR(1) DEFAULT '0' COMMENT '删除标志（0未删除 1已删除）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='院系表';

-- ========================================
-- 2. 角色表 (t_role)
-- ========================================
DROP TABLE IF EXISTS `t_role`;
CREATE TABLE `t_role` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
  `role_key` VARCHAR(50) NOT NULL COMMENT '角色权限字符',
  `sort_order` INT DEFAULT NULL COMMENT '显示顺序',
  `status` CHAR(1) DEFAULT '0' COMMENT '角色状态（0正常 1停用）',
  `del_flag` CHAR(1) DEFAULT '0' COMMENT '删除标志（0未删除 1已删除）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_key` (`role_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- ========================================
-- 3. 用户表 (t_user)
-- ========================================
DROP TABLE IF EXISTS `t_user`;
CREATE TABLE `t_user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `user_name` VARCHAR(50) NOT NULL COMMENT '账号（学号/工号）',
  `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
  `password` VARCHAR(200) NOT NULL COMMENT '密码（加密存储）',
  `gender` CHAR(1) DEFAULT NULL COMMENT '性别（0男 1女 2未知）',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号码',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `dept_id` BIGINT DEFAULT NULL COMMENT '院系ID',
  `status` CHAR(1) DEFAULT '0' COMMENT '帐号状态（0正常 1停用）',
  `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像路径',
  `del_flag` CHAR(1) DEFAULT '0' COMMENT '删除标志（0未删除 1已删除）',
  `last_login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间',
  `id_card` VARCHAR(18) DEFAULT NULL COMMENT '身份证号',
  `auth_status` CHAR(1) DEFAULT '0' COMMENT '实名认证状态（0未认证 1待审核 2已认证 3认证失败）',
  `auth_time` DATETIME DEFAULT NULL COMMENT '实名认证时间',
  `user_type` CHAR(1) DEFAULT NULL COMMENT '学生/教师类型（1学生 2教师）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_name` (`user_name`),
  KEY `idx_dept_id` (`dept_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ========================================
-- 4. 用户角色关联表 (t_user_role)
-- ========================================
DROP TABLE IF EXISTS `t_user_role`;
CREATE TABLE `t_user_role` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `role_id` BIGINT NOT NULL COMMENT '角色ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- ========================================
-- 5. 实验室表 (t_lab_room)
-- ========================================
DROP TABLE IF EXISTS `t_lab_room`;
CREATE TABLE `t_lab_room` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '实验室ID',
  `room_name` VARCHAR(100) NOT NULL COMMENT '实验室名称',
  `room_no` VARCHAR(50) DEFAULT NULL COMMENT '实验室编号',
  `building` VARCHAR(100) DEFAULT NULL COMMENT '所在楼栋',
  `floor` INT DEFAULT NULL COMMENT '楼层',
  `capacity` INT DEFAULT NULL COMMENT '容纳人数',
  `area` DECIMAL(10,2) DEFAULT NULL COMMENT '面积（平方米）',
  `manager_id` BIGINT DEFAULT NULL COMMENT '管理员ID',
  `manager_name` VARCHAR(50) DEFAULT NULL COMMENT '管理员姓名',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
  `status` CHAR(1) DEFAULT '0' COMMENT '状态（0正常 1维护中 2已停用）',
  `open_time` TIME DEFAULT NULL COMMENT '开放时间',
  `close_time` TIME DEFAULT NULL COMMENT '关闭时间',
  `description` TEXT COMMENT '描述',
  `facilities` TEXT COMMENT '设施设备',
  `image_url` VARCHAR(255) DEFAULT NULL COMMENT '图片URL',
  `del_flag` CHAR(1) DEFAULT '0' COMMENT '删除标志（0未删除 1已删除）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_manager_id` (`manager_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实验室表';

-- ========================================
-- 6. 设备表 (t_equipment)
-- ========================================
DROP TABLE IF EXISTS `t_equipment`;
CREATE TABLE `t_equipment` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '设备ID',
  `equipment_name` VARCHAR(100) NOT NULL COMMENT '设备名称',
  `equipment_no` VARCHAR(50) DEFAULT NULL COMMENT '设备编号',
  `category` VARCHAR(50) DEFAULT NULL COMMENT '设备分类',
  `brand` VARCHAR(50) DEFAULT NULL COMMENT '品牌',
  `model` VARCHAR(100) DEFAULT NULL COMMENT '型号',
  `specification` VARCHAR(200) DEFAULT NULL COMMENT '规格参数',
  `lab_room_id` BIGINT DEFAULT NULL COMMENT '所属实验室ID',
  `lab_room_name` VARCHAR(100) DEFAULT NULL COMMENT '所属实验室名称',
  `purchase_date` DATE DEFAULT NULL COMMENT '购买日期',
  `purchase_price` DECIMAL(10,2) DEFAULT NULL COMMENT '购买价格',
  `supplier` VARCHAR(100) DEFAULT NULL COMMENT '供应商',
  `status` CHAR(1) DEFAULT '0' COMMENT '状态（0正常 1维修中 2已报废）',
  `quantity` INT DEFAULT 1 COMMENT '数量',
  `available_quantity` INT DEFAULT 1 COMMENT '可用数量',
  `image_url` VARCHAR(255) DEFAULT NULL COMMENT '图片URL',
  `description` TEXT COMMENT '设备描述',
  `del_flag` CHAR(1) DEFAULT '0' COMMENT '删除标志（0未删除 1已删除）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_lab_room_id` (`lab_room_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备表';

-- ========================================
-- 7. 耗材表 (t_consumable)
-- ========================================
DROP TABLE IF EXISTS `t_consumable`;
CREATE TABLE `t_consumable` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '耗材ID',
  `consumable_name` VARCHAR(100) NOT NULL COMMENT '耗材名称',
  `consumable_no` VARCHAR(50) DEFAULT NULL COMMENT '耗材编号',
  `category` VARCHAR(50) DEFAULT NULL COMMENT '耗材分类',
  `specification` VARCHAR(200) DEFAULT NULL COMMENT '规格型号',
  `unit` VARCHAR(20) DEFAULT NULL COMMENT '单位',
  `stock_quantity` DECIMAL(10,2) DEFAULT 0 COMMENT '库存数量',
  `warning_quantity` DECIMAL(10,2) DEFAULT 0 COMMENT '预警数量',
  `price` DECIMAL(10,2) DEFAULT NULL COMMENT '单价',
  `supplier` VARCHAR(100) DEFAULT NULL COMMENT '供应商',
  `storage_location` VARCHAR(100) DEFAULT NULL COMMENT '存放位置',
  `status` CHAR(1) DEFAULT '0' COMMENT '状态（0正常 1缺货 2停用）',
  `del_flag` CHAR(1) DEFAULT '0' COMMENT '删除标志（0未删除 1已删除）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='耗材表';

-- ========================================
-- 8. 预约表 (t_reservation)
-- ========================================
DROP TABLE IF EXISTS `t_reservation`;
CREATE TABLE `t_reservation` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '预约ID',
  `reservation_no` VARCHAR(50) DEFAULT NULL COMMENT '预约编号',
  `user_id` BIGINT NOT NULL COMMENT '预约用户ID',
  `user_name` VARCHAR(50) DEFAULT NULL COMMENT '预约用户姓名',
  `resource_type` CHAR(1) NOT NULL COMMENT '资源类型（1实验室 2设备 3耗材）',
  `resource_id` BIGINT NOT NULL COMMENT '资源ID',
  `resource_name` VARCHAR(100) DEFAULT NULL COMMENT '资源名称',
  `lab_room_id` BIGINT DEFAULT NULL COMMENT '实验室ID',
  `lab_room_name` VARCHAR(100) DEFAULT NULL COMMENT '实验室名称',
  `reservation_date` DATE NOT NULL COMMENT '预约日期',
  `start_time` TIME NOT NULL COMMENT '开始时间',
  `end_time` TIME NOT NULL COMMENT '结束时间',
  `quantity` DECIMAL(10,2) DEFAULT 1 COMMENT '预约数量',
  `purpose` TEXT COMMENT '使用目的',
  `status` CHAR(1) DEFAULT '0' COMMENT '状态（0待审批 1已通过 2已拒绝 3已完成 4已取消）',
  `approver_id` BIGINT DEFAULT NULL COMMENT '审批人ID',
  `approver_name` VARCHAR(50) DEFAULT NULL COMMENT '审批人姓名',
  `approve_time` DATETIME DEFAULT NULL COMMENT '审批时间',
  `approve_remark` VARCHAR(500) DEFAULT NULL COMMENT '审批备注',
  `check_in_time` DATETIME DEFAULT NULL COMMENT '签到时间',
  `check_out_time` DATETIME DEFAULT NULL COMMENT '签退时间',
  `del_flag` CHAR(1) DEFAULT '0' COMMENT '删除标志（0未删除 1已删除）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_resource_id` (`resource_id`),
  KEY `idx_reservation_date` (`reservation_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约表';

-- ========================================
-- 9. 设备维护计划表 (t_equipment_maintenance)
-- ========================================
DROP TABLE IF EXISTS `t_equipment_maintenance`;
CREATE TABLE `t_equipment_maintenance` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `equipment_id` BIGINT NOT NULL COMMENT '设备ID',
  `equipment_name` VARCHAR(100) DEFAULT NULL COMMENT '设备名称',
  `maintenance_type` CHAR(1) DEFAULT NULL COMMENT '维护类型（1日常保养 2定期维护 3故障维修 4校准检测）',
  `maintenance_content` VARCHAR(1000) DEFAULT NULL COMMENT '维护内容',
  `plan_date` DATE DEFAULT NULL COMMENT '计划维护日期',
  `actual_date` DATE DEFAULT NULL COMMENT '实际维护日期',
  `maintainer_id` BIGINT DEFAULT NULL COMMENT '维护人ID',
  `maintainer_name` VARCHAR(50) DEFAULT NULL COMMENT '维护人姓名',
  `result` CHAR(1) DEFAULT NULL COMMENT '维护结果（1正常 2需维修 3已维修 4报废）',
  `result_desc` VARCHAR(500) DEFAULT NULL COMMENT '维护说明',
  `status` CHAR(1) DEFAULT '0' COMMENT '状态（0待维护 1维护中 2已完成）',
  `next_maintenance_date` DATE DEFAULT NULL COMMENT '下次维护日期',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_equipment_id` (`equipment_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备维护计划表';

-- ========================================
-- 10. 耗材库存流水表 (t_consumable_stock_log)
-- ========================================
DROP TABLE IF EXISTS `t_consumable_stock_log`;
CREATE TABLE `t_consumable_stock_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `consumable_id` BIGINT NOT NULL COMMENT '耗材ID',
  `consumable_name` VARCHAR(100) DEFAULT NULL COMMENT '耗材名称',
  `operation_type` CHAR(1) DEFAULT NULL COMMENT '操作类型（1入库 2出库 3领用 4归还 5损耗）',
  `change_quantity` DECIMAL(10,2) DEFAULT NULL COMMENT '变更数量',
  `before_quantity` DECIMAL(10,2) DEFAULT NULL COMMENT '变更前库存',
  `after_quantity` DECIMAL(10,2) DEFAULT NULL COMMENT '变更后库存',
  `related_id` BIGINT DEFAULT NULL COMMENT '关联ID（预约ID、入库单ID等）',
  `operator_id` BIGINT DEFAULT NULL COMMENT '操作人ID',
  `operator_name` VARCHAR(50) DEFAULT NULL COMMENT '操作人姓名',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_consumable_id` (`consumable_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='耗材库存流水表';

-- ========================================
-- 11. 系统公告表 (t_announcement)
-- ========================================
DROP TABLE IF EXISTS `t_announcement`;
CREATE TABLE `t_announcement` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title` VARCHAR(200) NOT NULL COMMENT '公告标题',
  `content` TEXT COMMENT '公告内容',
  `type` CHAR(1) DEFAULT '0' COMMENT '公告类型（0普通公告 1重要公告 2紧急公告）',
  `status` CHAR(1) DEFAULT '0' COMMENT '状态（0草稿 1已发布 2已下线）',
  `publish_time` DATETIME DEFAULT NULL COMMENT '发布时间',
  `publisher_id` BIGINT DEFAULT NULL COMMENT '发布人ID',
  `publisher_name` VARCHAR(50) DEFAULT NULL COMMENT '发布人姓名',
  `view_count` INT DEFAULT 0 COMMENT '浏览次数',
  `is_top` TINYINT(1) DEFAULT 0 COMMENT '是否置顶',
  `priority` INT DEFAULT 0 COMMENT '优先级',
  `expire_time` DATETIME DEFAULT NULL COMMENT '过期时间',
  `del_flag` CHAR(1) DEFAULT '0' COMMENT '删除标志（0未删除 1已删除）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统公告表';
