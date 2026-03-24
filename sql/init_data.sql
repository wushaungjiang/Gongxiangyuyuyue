-- 实验室资源预约管理系统 - 初始数据脚本
-- 作者：deqi1

USE `lab_resource_db`;

-- 1. 角色初始数据
INSERT INTO `t_role` (`id`, `role_name`, `role_key`, `sort_order`, `status`, `del_flag`) VALUES
(1, '超级管理员', 'super_admin', 1, '0', '0'),
(2, '系统管理员', 'admin', 2, '0', '0'),
(3, '实验室管理员', 'lab_manager', 3, '0', '0'),
(4, '教师', 'teacher', 4, '0', '0'),
(5, '学生', 'student', 5, '0', '0');

-- 2. 院系初始数据
INSERT INTO `t_department` (`id`, `dept_name`, `leader`, `phone`, `del_flag`) VALUES
(1, '计算机科学与技术学院', '张院长', '010-12345678', '0'),
(2, '电子信息工程学院', '李院长', '010-12345679', '0'),
(3, '机械工程学院', '王院长', '010-12345680', '0');

-- 3. 用户初始数据（密码均为：123456，使用BCrypt加密）
INSERT INTO `t_user` (`id`, `user_name`, `real_name`, `password`, `gender`, `phone`, `email`, `dept_id`, `status`, `user_type`, `auth_status`, `del_flag`) VALUES
(1, 'admin', '超级管理员', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3.rsQ5pPjZ5yVlWK5WAe', '0', '13800000001', 'admin@lab.edu.cn', NULL, '0', '2', '2', '0'),
(2, 'sysadmin', '系统管理员', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3.rsQ5pPjZ5yVlWK5WAe', '0', '13800000002', 'sysadmin@lab.edu.cn', NULL, '0', '2', '2', '0'),
(3, 'labmanager', '实验室管理员', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3.rsQ5pPjZ5yVlWK5WAe', '0', '13800000003', 'labmanager@lab.edu.cn', 1, '0', '2', '2', '0'),
(4, 'T2024001', '张老师', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3.rsQ5pPjZ5yVlWK5WAe', '0', '13800000005', 'zhanglaoshi@lab.edu.cn', 1, '0', '2', '2', '0'),
(5, 'S2024001', '王小明', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3.rsQ5pPjZ5yVlWK5WAe', '0', '13800000007', 'wangxiaoming@lab.edu.cn', 1, '0', '1', '2', '0');

-- 4. 用户角色关联
INSERT INTO `t_user_role` (`user_id`, `role_id`) VALUES
(1, 1), (2, 2), (3, 3), (4, 4), (5, 5);

-- 5. 资源分类初始数据
INSERT INTO `t_resource_category` (`id`, `category_name`, `resource_type`, `sort_order`, `remark`) VALUES
(1, '计算机实验室', '1', 1, '计算机相关实验室'),
(2, '电子实验室', '1', 2, '电子技术相关实验室'),
(3, '机械实验室', '1', 3, '机械工程相关实验室'),
(4, '计算机设备', '2', 1, '计算机相关设备'),
(5, '多媒体设备', '2', 2, '多媒体教学设备'),
(6, '网络设备', '2', 3, '网络相关设备'),
(7, '测试仪器', '2', 4, '测试测量仪器'),
(8, '电子元器件', '3', 1, '电子元器件耗材'),
(9, '办公用品', '3', 2, '办公耗材'),
(10, '化学试剂', '3', 3, '化学实验耗材');

-- 6. 实验室初始数据
INSERT INTO `t_lab_room` (`id`, `room_name`, `room_code`, `category_id`, `dept_id`, `location`, `area`, `capacity`, `status`, `is_cross_dept`, `manager_id`, `remark`, `create_time`, `update_time`) VALUES
(1, '计算机基础实验室', 'LAB001', 1, 1, '信息楼1层', 120.00, 60, '0', '0', 3, '计算机基础教学，配备投影仪1台、空调2台、电脑60台', NOW(), NOW()),
(2, '计算机网络实验室', 'LAB002', 1, 1, '信息楼2层', 100.00, 50, '0', '0', 3, '网络技术实验，配备投影仪1台、空调2台、电脑50台、路由器10台', NOW(), NOW()),
(3, '电子技术实验室', 'LAB003', 2, 2, '电子楼1层', 90.00, 45, '0', '1', NULL, '电子电路实验，配备投影仪1台、空调2台、示波器20台', NOW(), NOW());

-- 7. 设备初始数据
INSERT INTO `t_equipment` (`id`, `equip_name`, `equip_code`, `category_id`, `dept_id`, `brand`, `model`, `price`, `purchase_date`, `status`, `is_cross_dept`, `manager_id`, `image_url`, `remark`, `create_time`, `update_time`) VALUES
(1, '台式电脑', 'EQ001', 1, 1, '联想', 'ThinkCentre M920', 4500.00, '2023-01-15', '0', '0', 3, NULL, '学生用台式电脑，配置：i5-9500/8G/256G SSD', NOW(), NOW()),
(2, '投影仪', 'EQ002', 2, 1, '爱普生', 'CB-X50', 5500.00, '2023-01-15', '0', '0', 3, NULL, '教学用投影仪，XGA/3600流明', NOW(), NOW()),
(3, '路由器', 'EQ003', 3, 1, '华为', 'AR6280', 8000.00, '2023-03-20', '0', '1', 3, NULL, '网络实验路由器，企业级', NOW(), NOW()),
(4, '示波器', 'EQ004', 4, 2, '泰克', 'TBS1102B', 4500.00, '2022-09-15', '0', '1', NULL, NULL, '电子实验示波器，100MHz数字示波器', NOW(), NOW());

-- 7. 耗材初始数据
INSERT INTO `t_consumable` (`id`, `consumable_name`, `consumable_no`, `category`, `specification`, `unit`, `stock_quantity`, `warning_quantity`, `price`, `supplier`, `storage_location`, `status`, `del_flag`) VALUES
(1, '网线', 'CS001', '网络耗材', '超五类非屏蔽网线', '米', 500.00, 100.00, 2.50, '深圳某网络科技公司', '信息楼仓库A区', '0', '0'),
(2, 'RJ45水晶头', 'CS002', '网络耗材', '8P8C水晶头', '个', 200.00, 50.00, 0.50, '深圳某网络科技公司', '信息楼仓库A区', '0', '0'),
(3, '键盘', 'CS003', '计算机配件', 'USB有线键盘', '个', 30.00, 10.00, 45.00, '北京某电脑配件公司', '信息楼仓库A区', '0', '0'),
(4, '鼠标', 'CS004', '计算机配件', 'USB有线鼠标', '个', 30.00, 10.00, 25.00, '北京某电脑配件公司', '信息楼仓库A区', '0', '0');

-- 8. 系统公告初始数据
INSERT INTO `t_announcement` (`id`, `title`, `content`, `type`, `status`, `publish_time`, `publisher_id`, `publisher_name`, `view_count`, `is_top`, `priority`, `expire_time`, `del_flag`) VALUES
(1, '实验室预约系统正式上线公告', '各位师生：实验室资源预约管理系统已正式上线运行。本系统支持实验室、设备、耗材的在线预约和管理，欢迎广大师生使用。', '1', '1', NOW(), 1, '超级管理员', 156, 1, 100, DATE_ADD(NOW(), INTERVAL 1 YEAR), '0'),
(2, '关于规范实验室使用管理的通知', '各实验室管理员、各位师生：为进一步规范实验室使用管理，保障实验安全，请严格遵守实验室管理规定。', '1', '1', DATE_SUB(NOW(), INTERVAL 7 DAY), 2, '系统管理员', 89, 0, 90, DATE_ADD(NOW(), INTERVAL 6 MONTH), '0');

-- 9. 设备维护计划初始数据
INSERT INTO `t_equipment_maintenance` (`id`, `equipment_id`, `equipment_name`, `maintenance_type`, `maintenance_content`, `plan_date`, `actual_date`, `maintainer_id`, `maintainer_name`, `result`, `result_desc`, `status`, `next_maintenance_date`) VALUES
(1, 1, '台式电脑', '2', '定期清理灰尘、检查硬件、更新系统', DATE_ADD(NOW(), INTERVAL 30 DAY), NULL, 3, '实验室管理员', NULL, NULL, '0', DATE_ADD(NOW(), INTERVAL 90 DAY)),
(2, 2, '投影仪', '2', '清洁镜头、检查灯泡寿命、校准投影', DATE_ADD(NOW(), INTERVAL 15 DAY), NULL, 3, '实验室管理员', NULL, NULL, '0', DATE_ADD(NOW(), INTERVAL 90 DAY));

-- 10. 耗材库存流水初始数据
INSERT INTO `t_consumable_stock_log` (`id`, `consumable_id`, `consumable_name`, `operation_type`, `change_quantity`, `before_quantity`, `after_quantity`, `related_id`, `operator_id`, `operator_name`, `remark`) VALUES
(1, 1, '网线', '1', 500.00, 0.00, 500.00, NULL, 1, '超级管理员', '初始入库'),
(2, 2, 'RJ45水晶头', '1', 200.00, 0.00, 200.00, NULL, 1, '超级管理员', '初始入库'),
(3, 3, '键盘', '1', 30.00, 0.00, 30.00, NULL, 1, '超级管理员', '初始入库'),
(4, 4, '鼠标', '1', 30.00, 0.00, 30.00, NULL, 1, '超级管理员', '初始入库');