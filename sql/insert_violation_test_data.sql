-- 插入违规记录测试数据
-- 先查询现有用户
SELECT id, user_name, real_name, user_type FROM t_user WHERE status = 1 LIMIT 5;

-- 插入测试数据
INSERT INTO t_violation_record (
    user_id,
    user_name,
    user_type,
    reservation_id,
    reservation_type,
    violation_type,
    violation_level,
    description,
    penalty_type,
    penalty_detail,
    penalty_score,
    status,
    create_time,
    update_time
) VALUES
-- 数据1：学生超时使用场地
(
    (SELECT id FROM t_user WHERE user_name = 'student1' LIMIT 1),
    'student1',
    'STUDENT',
    NULL,
    'VENUE',
    'OVERTIME',
    'MINOR',
    '在实验室A101超时使用2小时，未按时归还场地',
    'WARNING',
    '口头警告，提醒注意预约时间',
    0,
    'PENDING',
    NOW(),
    NOW()
),
-- 数据2：学生损坏设备
(
    (SELECT id FROM t_user WHERE user_name = 'student2' LIMIT 1),
    'student2',
    'STUDENT',
    NULL,
    'EQUIPMENT',
    'DAMAGE',
    'MODERATE',
    '使用显微镜时操作不当，导致设备镜头损坏',
    'SUSPEND',
    '暂停预约权限7天，需参加设备使用培训',
    5,
    'PENDING',
    NOW(),
    NOW()
),
-- 数据3：学生丢失耗材
(
    (SELECT id FROM t_user WHERE user_name = 'student3' LIMIT 1),
    'student3',
    'STUDENT',
    NULL,
    'CONSUMABLE',
    'LOSS',
    'SERIOUS',
    '领取的实验耗材未归还，丢失试剂瓶5个',
    'FINE',
    '罚款50元，暂停预约权限14天',
    10,
    'COMPLETED',
    DATE_SUB(NOW(), INTERVAL 5 DAY),
    NOW()
),
-- 数据4：教师违规
(
    (SELECT id FROM t_user WHERE user_name = 'teacher1' LIMIT 1),
    'teacher1',
    'TEACHER',
    NULL,
    'VENUE',
    'OTHER',
    'MINOR',
    '未按规定登记使用实验室',
    'WARNING',
    '提醒按规定登记',
    0,
    'PENDING',
    NOW(),
    NOW()
),
-- 数据5：学生申诉中的违规
(
    (SELECT id FROM t_user WHERE user_name = 'student1' LIMIT 1),
    'student1',
    'STUDENT',
    NULL,
    'EQUIPMENT',
    'DAMAGE',
    'MODERATE',
    '设备故障导致损坏，学生已提起申诉',
    'SUSPEND',
    '暂停预约权限3天，待申诉处理',
    3,
    'APPEALED',
    DATE_SUB(NOW(), INTERVAL 2 DAY),
    NOW()
);

-- 查询插入的数据
SELECT 
    id,
    user_name,
    user_type,
    reservation_type,
    violation_type,
    violation_level,
    penalty_type,
    status,
    create_time
FROM t_violation_record
ORDER BY create_time DESC;
