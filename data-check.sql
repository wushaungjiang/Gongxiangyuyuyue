-- ============================================
-- 预约系统数据检查 SQL 脚本
-- 用于排查前端页面显示"可预约资源为空"的问题
-- ============================================

-- 1. 检查场地资源表 (t_lab_room)
-- ============================================
-- 查看所有场地及其状态（status: 0-空闲，1-使用中，2-维护中）
SELECT 
    id,
    room_name AS '场地名称',
    department AS '所属院系',
    type AS '场地类型',
    capacity AS '容量',
    status AS '状态 (0-空闲/1-使用中/2-维护)',
    create_time AS '创建时间'
FROM t_lab_room
ORDER BY create_time DESC;

-- 统计各状态的场地数量
SELECT 
    CASE status 
        WHEN '0' THEN '空闲'
        WHEN '1' THEN '使用中'
        WHEN '2' THEN '维护中'
        ELSE '未知'
    END AS '状态',
    COUNT(*) AS '数量'
FROM t_lab_room
GROUP BY status;


-- 2. 检查设备资源表 (t_equipment)
-- ============================================
-- 查看所有设备及其可用数量
SELECT 
    id,
    equip_name AS '设备名称',
    department AS '所属院系',
    equipment_type AS '设备类型',
    total_quantity AS '总数量',
    available_quantity AS '可用数量',
    status AS '状态 (0-空闲/1-使用中/2-维护)',
    create_time AS '创建时间'
FROM t_equipment
ORDER BY create_time DESC;

-- 统计可用数量大于 0 的设备
SELECT 
    id,
    equip_name AS '设备名称',
    department AS '所属院系',
    available_quantity AS '可用数量'
FROM t_equipment
WHERE available_quantity > 0
ORDER BY available_quantity DESC;


-- 3. 检查耗材资源表 (t_consumable)
-- ============================================
-- 查看所有耗材及其库存
SELECT 
    id,
    consumable_name AS '耗材名称',
    department AS '所属院系',
    spec AS '规格',
    stock_quantity AS '库存数量',
    min_stock AS '最低库存',
    status AS '状态 (0-正常/1-不足)',
    create_time AS '创建时间'
FROM t_consumable
ORDER BY create_time DESC;

-- 统计库存充足的耗材
SELECT 
    id,
    consumable_name AS '耗材名称',
    department AS '所属院系',
    stock_quantity AS '库存数量'
FROM t_consumable
WHERE stock_quantity > 0
ORDER BY stock_quantity DESC;


-- 4. 检查现有预约记录 (t_reservation)
-- ============================================
-- 查看所有预约记录
SELECT 
    r.id,
    r.resource_type AS '资源类型 (1-场地/2-设备/3-耗材)',
    r.resource_id AS '资源 ID',
    r.user_id AS '用户 ID',
    u.username AS '用户名',
    r.status AS '预约状态 (0-待审批/1-已通过/2-已驳回/3-已取消/4-已完成)',
    r.appoint_date AS '预约日期',
    r.start_time AS '开始时间',
    r.end_time AS '结束时间',
    r.reason AS '预约原因',
    r.create_time AS '预约时间'
FROM t_reservation r
LEFT JOIN t_user u ON r.user_id = u.id
ORDER BY r.create_time DESC;

-- 按资源类型统计预约记录
SELECT 
    CASE resource_type
        WHEN '1' THEN '场地'
        WHEN '2' THEN '设备'
        WHEN '3' THEN '耗材'
        ELSE '未知'
    END AS '资源类型',
    COUNT(*) AS '预约数量'
FROM t_reservation
GROUP BY resource_type;


-- 5. 检查管理员账户 (t_user)
-- ============================================
-- 查看 admin 用户信息
SELECT 
    id,
    username AS '用户名',
    real_name AS '真实姓名',
    role AS '角色 (admin/teacher/student)',
    department AS '所属院系',
    status AS '状态 (0-正常/1-禁用)'
FROM t_user
WHERE username = 'admin';


-- 6. 综合查询：检查每个资源的预约情况
-- ============================================
-- 场地的预约情况
SELECT 
    lr.room_name AS '场地名称',
    lr.department AS '所属院系',
    lr.status AS '场地状态',
    COUNT(r.id) AS '预约次数',
    MAX(r.appoint_date) AS '最近预约日期'
FROM t_lab_room lr
LEFT JOIN t_reservation r ON lr.id = r.resource_id AND r.resource_type = '1'
GROUP BY lr.id, lr.room_name, lr.department, lr.status
ORDER BY lr.id;

-- 设备的预约情况
SELECT 
    e.equip_name AS '设备名称',
    e.department AS '所属院系',
    e.available_quantity AS '可用数量',
    COUNT(r.id) AS '预约次数',
    MAX(r.appoint_date) AS '最近预约日期'
FROM t_equipment e
LEFT JOIN t_reservation r ON e.id = r.resource_id AND r.resource_type = '2'
GROUP BY e.id, e.equip_name, e.department, e.available_quantity
ORDER BY e.id;

-- 耗材的预约情况
SELECT 
    c.consumable_name AS '耗材名称',
    c.department AS '所属院系',
    c.stock_quantity AS '库存数量',
    SUM(r.quantity) AS '已预约数量',
    (c.stock_quantity - COALESCE(SUM(r.quantity), 0)) AS '剩余数量'
FROM t_consumable c
LEFT JOIN t_reservation r ON c.id = r.resource_id AND r.resource_type = '3' AND r.status IN ('0', '1')
GROUP BY c.id, c.consumable_name, c.department, c.stock_quantity
ORDER BY c.id;


-- 7. 快速诊断查询
-- ============================================
-- 如果以下查询返回 0，说明没有可用资源，需要添加测试数据

-- 空闲场地数量
SELECT COUNT(*) AS '空闲场地数量' FROM t_lab_room WHERE status = '0';

-- 可用设备数量（可用数量 > 0）
SELECT COUNT(*) AS '可用设备数量' FROM t_equipment WHERE available_quantity > 0;

-- 库存耗材数量（库存 > 0）
SELECT COUNT(*) AS '库存耗材数量' FROM t_consumable WHERE stock_quantity > 0;


-- 8. 插入测试数据（如果需要）
-- ============================================
-- 如果数据库中没有测试数据，可以执行以下 SQL 插入测试数据

-- 插入测试场地
INSERT INTO t_lab_room (room_name, department, type, capacity, status, create_time) VALUES
('计算机实验室 A101', '信息工程学院', '机房', 50, '0', NOW()),
('化学实验室 B202', '化学化工学院', '实验室', 30, '0', NOW()),
('物理实验室 C303', '物理学院', '实验室', 40, '0', NOW());

-- 插入测试设备
INSERT INTO t_equipment (equip_name, department, equipment_type, total_quantity, available_quantity, status, create_time) VALUES
('高性能计算机', '信息工程学院', '计算机设备', 10, 8, '0', NOW()),
('示波器', '物理学院', '测量仪器', 5, 3, '0', NOW()),
('离心机', '化学化工学院', '实验设备', 3, 2, '0', NOW());

-- 插入测试耗材
INSERT INTO t_consumable (consumable_name, department, spec, unit, stock_quantity, min_stock, status, create_time) VALUES
('A4 打印纸', '公共', '80g/包', '包', 100, 20, '0', NOW()),
('实验手套', '化学化工学院', '一次性/盒', '盒', 50, 10, '0', NOW()),
('记号笔', '公共', '红色/支', '支', 200, 50, '0', NOW());
