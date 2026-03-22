-- 插入资源分类测试数据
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
(10, '化学试剂', '3', 3, '化学实验耗材')
ON DUPLICATE KEY UPDATE category_name = VALUES(category_name);

-- 插入实验室测试数据
INSERT INTO `t_lab_room` (`id`, `room_name`, `room_code`, `category_id`, `dept_id`, `location`, `area`, `capacity`, `status`, `is_cross_dept`, `manager_id`, `remark`, `create_time`, `update_time`) VALUES
(1, '计算机基础实验室', 'LAB001', 1, 1, '信息楼1层', 120.00, 60, '0', '0', 3, '计算机基础教学，配备投影仪1台、空调2台、电脑60台', NOW(), NOW()),
(2, '计算机网络实验室', 'LAB002', 1, 1, '信息楼2层', 100.00, 50, '0', '0', 3, '网络技术实验，配备投影仪1台、空调2台、电脑50台、路由器10台', NOW(), NOW()),
(3, '电子技术实验室', 'LAB003', 2, 2, '电子楼1层', 90.00, 45, '0', '1', NULL, '电子电路实验，配备投影仪1台、空调2台、示波器20台', NOW(), NOW())
ON DUPLICATE KEY UPDATE room_name = VALUES(room_name);

-- 插入设备测试数据
INSERT INTO `t_equipment` (`id`, `equipment_name`, `equipment_no`, `category_id`, `dept_id`, `brand`, `model`, `price`, `purchase_date`, `status`, `is_cross_dept`, `manager_id`, `image_url`, `remark`, `create_time`, `update_time`) VALUES
(1, '台式电脑', 'EQ001', 4, 1, '联想', 'ThinkCentre M920', 4500.00, '2023-01-15', '0', '0', 3, NULL, '学生用台式电脑，配置：i5-9500/8G/256G SSD', NOW(), NOW()),
(2, '投影仪', 'EQ002', 5, 1, '爱普生', 'CB-X50', 5500.00, '2023-01-15', '0', '0', 3, NULL, '教学用投影仪，XGA/3600流明', NOW(), NOW()),
(3, '路由器', 'EQ003', 6, 1, '华为', 'AR6280', 8000.00, '2023-03-20', '0', '1', 3, NULL, '网络实验路由器，企业级', NOW(), NOW()),
(4, '示波器', 'EQ004', 7, 2, '泰克', 'TBS1102B', 4500.00, '2022-09-15', '0', '1', NULL, NULL, '电子实验示波器，100MHz数字示波器', NOW(), NOW())
ON DUPLICATE KEY UPDATE equipment_name = VALUES(equipment_name);