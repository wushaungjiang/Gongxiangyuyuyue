-- ============================================
-- 预约系统功能升级 - 测试数据脚本
-- 用于测试分页、筛选、收藏、图片展示功能
-- ============================================

-- 1. 检查并创建 user_favorite 表
CREATE TABLE IF NOT EXISTS `user_favorite` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL COMMENT '用户 ID',
  `resource_type` varchar(20) NOT NULL COMMENT '资源类型：lab_room/equipment/consumable',
  `resource_id` bigint(20) NOT NULL COMMENT '资源 ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_resource` (`user_id`, `resource_type`, `resource_id`) COMMENT '唯一索引：用户不能重复收藏同一资源',
  KEY `idx_user_id` (`user_id`),
  KEY `idx_resource_type` (`resource_type`),
  KEY `idx_resource_id` (`resource_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户收藏表';

-- 2. 为现有场地添加图片（模拟数据）
UPDATE lab_room SET image_url = 'https://images.unsplash.com/photo-1562774053-701939374585?w=400&h=300&fit=crop' WHERE id = 1;
UPDATE lab_room SET image_url = 'https://images.unsplash.com/photo-1497366216548-37526070297c?w=400&h=300&fit=crop' WHERE id = 2;
UPDATE lab_room SET image_url = 'https://images.unsplash.com/photo-1497215728101-856f4ea42174?w=400&h=300&fit=crop' WHERE id = 3;
UPDATE lab_room SET image_url = 'https://images.unsplash.com/photo-1556761175-b413da4baf72?w=400&h=300&fit=crop' WHERE id = 4;
UPDATE lab_room SET image_url = 'https://images.unsplash.com/photo-1524758631624-e2822e304c36?w=400&h=300&fit=crop' WHERE id = 5;

-- 3. 为现有设备添加图片（模拟数据）
UPDATE equipment SET image_url = 'https://images.unsplash.com/photo-1581091226825-a6a2a5aee158?w=400&h=300&fit=crop' WHERE id = 1;
UPDATE equipment SET image_url = 'https://images.unsplash.com/photo-1581092795360-fd1ca04f0952?w=400&h=300&fit=crop' WHERE id = 2;
UPDATE equipment SET image_url = 'https://images.unsplash.com/photo-1531297484001-80022131f5a1?w=400&h=300&fit=crop' WHERE id = 3;
UPDATE equipment SET image_url = 'https://images.unsplash.com/photo-1580894732444-8ecded7900cd?w=400&h=300&fit=crop' WHERE id = 4;
UPDATE equipment SET image_url = 'https://images.unsplash.com/photo-1581093450021-4a7360e9a6b5?w=400&h=300&fit=crop' WHERE id = 5;

-- 4. 为现有耗材添加图片（模拟数据）
UPDATE consumable SET image_url = 'https://images.unsplash.com/photo-1585338107529-13afc5f02586?w=400&h=300&fit=crop' WHERE id = 1;
UPDATE consumable SET image_url = 'https://images.unsplash.com/photo-1583947215259-38e31be8751f?w=400&h=300&fit=crop' WHERE id = 2;
UPDATE consumable SET image_url = 'https://images.unsplash.com/photo-1616423640778-28d1b53229bd?w=400&h=300&fit=crop' WHERE id = 3;
UPDATE consumable SET image_url = 'https://images.unsplash.com/photo-1584435474760-9f5f8f6df0e4?w=400&h=300&fit=crop' WHERE id = 4;
UPDATE consumable SET image_url = 'https://images.unsplash.com/photo-1563205764-6d84f0a15ce1?w=400&h=300&fit=crop' WHERE id = 5;

-- 5. 插入测试收藏数据（假设用户 ID=1）
INSERT INTO user_favorite (user_id, resource_type, resource_id) VALUES
(1, 'lab_room', 1),
(1, 'lab_room', 3),
(1, 'equipment', 2),
(1, 'consumable', 1)
ON DUPLICATE KEY UPDATE update_time = CURRENT_TIMESTAMP;

-- 6. 查询验证

-- 6.1 查看所有场地及其图片
SELECT 
  id,
  room_name,
  department,
  type,
  capacity,
  status,
  image_url,
  CASE WHEN image_url IS NOT NULL THEN '✓' ELSE '✗' END AS has_image
FROM lab_room
ORDER BY id;

-- 6.2 查看所有设备及其图片
SELECT 
  id,
  equip_name,
  department,
  equipment_type,
  available_quantity,
  status,
  image_url,
  CASE WHEN image_url IS NOT NULL THEN '✓' ELSE '✗' END AS has_image
FROM equipment
ORDER BY id;

-- 6.3 查看所有耗材及其图片
SELECT 
  id,
  consumable_name,
  department,
  stock_quantity,
  min_stock,
  status,
  image_url,
  CASE WHEN image_url IS NOT NULL THEN '✓' ELSE '✗' END AS has_image
FROM consumable
ORDER BY id;

-- 6.4 查看用户收藏统计
SELECT 
  user_id,
  resource_type,
  COUNT(*) as favorite_count
FROM user_favorite
WHERE deleted = 0
GROUP BY user_id, resource_type;

-- 6.5 查看用户收藏的场地详情
SELECT 
  f.user_id,
  r.id as room_id,
  r.room_name,
  r.department,
  r.type,
  r.capacity,
  r.image_url
FROM user_favorite f
JOIN lab_room r ON f.resource_id = r.id AND f.resource_type = 'lab_room'
WHERE f.user_id = 1 AND f.deleted = 0;

-- 7. 性能测试 - 分页查询

-- 7.1 测试场地分页查询（第 1 页，每页 12 条）
SELECT 
  id, room_name, department, type, capacity, status, image_url
FROM lab_room
WHERE status = 0 AND deleted = false
ORDER BY create_time DESC
LIMIT 0, 12;

-- 7.2 测试场地总数统计
SELECT COUNT(*) as total
FROM lab_room
WHERE status = 0 AND deleted = false;

-- 7.3 测试带筛选的分页查询（计算机系，多媒体类型）
SELECT 
  id, room_name, department, type, capacity, status, image_url
FROM lab_room
WHERE status = 0 
  AND deleted = false
  AND department = '计算机系'
  AND type = '多媒体'
ORDER BY create_time DESC
LIMIT 0, 12;

-- 7.4 测试带关键词的分页查询
SELECT 
  id, room_name, department, type, capacity, status, image_url
FROM lab_room
WHERE status = 0 
  AND deleted = false
  AND room_name LIKE '%实验室%'
ORDER BY create_time DESC
LIMIT 0, 12;

-- 8. 创建更多测试数据（如果需要测试大数据量分页）

-- 8.1 批量插入测试场地（生成 50 个测试场地）
INSERT INTO lab_room (
  room_name, department, type, capacity, floor, building, 
  status, deleted, create_time, update_time
)
SELECT 
  CONCAT('测试场地-', n),
  ELT(FLOOR(1 + RAND() * 5), '计算机系', '物理系', '化学系', '生物系', '公共'),
  ELT(FLOOR(1 + RAND() * 4), '普通', '多媒体', '计算机房', '专业实验室'),
  FLOOR(20 + RAND() * 80),
  FLOOR(1 + RAND() * 10),
  CONCAT('实验楼', CHAR(65 + FLOOR(RAND() * 5))),
  0,
  0,
  NOW(),
  NOW()
FROM (
  SELECT @row := @row + 1 as n
  FROM information_schema.columns c1, information_schema.columns c2,
  (SELECT @row := 0) r
  LIMIT 50
) numbers
WHERE NOT EXISTS (
  SELECT 1 FROM lab_room WHERE room_name = CONCAT('测试场地-', numbers.n)
);

-- 8.2 批量插入测试设备（生成 50 个测试设备）
INSERT INTO equipment (
  equip_name, department, equipment_type, model, 
  available_quantity, total_quantity, status, deleted, 
  create_time, update_time
)
SELECT 
  CONCAT('测试设备-', n),
  ELT(FLOOR(1 + RAND() * 5), '计算机系', '物理系', '化学系', '生物系', '公共'),
  ELT(FLOOR(1 + RAND() * 4), '实验仪器', '办公设备', '电子设备', '机械设备'),
  CONCAT('Model-', FLOOR(1000 + RAND() * 9000)),
  FLOOR(1 + RAND() * 10),
  FLOOR(5 + RAND() * 20),
  0,
  0,
  NOW(),
  NOW()
FROM (
  SELECT @row := @row + 1 as n
  FROM information_schema.columns c1, information_schema.columns c2,
  (SELECT @row := 0) r
  LIMIT 50
) numbers
WHERE NOT EXISTS (
  SELECT 1 FROM equipment WHERE equip_name = CONCAT('测试设备-', numbers.n)
);

-- 8.3 批量插入测试耗材（生成 50 个测试耗材）
INSERT INTO consumable (
  consumable_name, department, specification, unit,
  stock_quantity, min_stock, max_stock, status, deleted,
  create_time, update_time
)
SELECT 
  CONCAT('测试耗材-', n),
  ELT(FLOOR(1 + RAND() * 5), '计算机系', '物理系', '化学系', '生物系', '公共'),
  CONCAT('Spec-', FLOOR(100 + RAND() * 900)),
  ELT(FLOOR(1 + RAND() * 4), '个', '盒', '瓶', '套'),
  FLOOR(10 + RAND() * 100),
  FLOOR(5 + RAND() * 20),
  FLOOR(100 + RAND() * 200),
  0,
  0,
  NOW(),
  NOW()
FROM (
  SELECT @row := @row + 1 as n
  FROM information_schema.columns c1, information_schema.columns c2,
  (SELECT @row := 0) r
  LIMIT 50
) numbers
WHERE NOT EXISTS (
  SELECT 1 FROM consumable WHERE consumable_name = CONCAT('测试耗材-', numbers.n)
);

-- 9. 验证测试数据总量
SELECT '场地总数' as category, COUNT(*) as count FROM lab_room WHERE deleted = false
UNION ALL
SELECT '可用场地', COUNT(*) FROM lab_room WHERE status = 0 AND deleted = false
UNION ALL
SELECT '设备总数', COUNT(*) FROM equipment WHERE deleted = false
UNION ALL
SELECT '可用设备', COUNT(*) FROM equipment WHERE status = 0 AND deleted = false
UNION ALL
SELECT '耗材总数', COUNT(*) FROM consumable WHERE deleted = false
UNION ALL
SELECT '可用耗材', COUNT(*) FROM consumable WHERE status = 0 AND deleted = false
UNION ALL
SELECT '收藏记录', COUNT(*) FROM user_favorite WHERE deleted = false;

-- ============================================
-- 测试完成提示
-- ============================================
SELECT '✅ 测试数据准备完成！' as message;
SELECT '请执行以下操作进行测试：' as instruction;
SELECT '1. 刷新前端页面，查看资源卡片和图片展示' as step1;
SELECT '2. 使用筛选功能，按院系、类型、关键词搜索' as step2;
SELECT '3. 点击收藏按钮，测试收藏功能' as step3;
SELECT '4. 切换页码，测试分页功能' as step4;
SELECT '5. 点击"立即预约"，测试预约流程' as step5;
