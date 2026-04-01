-- 设备报修表结构修复脚本
-- 执行前请备份数据

-- 1. 检查并添加缺失的字段
ALTER TABLE t_equipment_repair 
ADD COLUMN IF NOT EXISTS auditor_id BIGINT COMMENT '审核人ID',
ADD COLUMN IF NOT EXISTS auditor_name VARCHAR(50) COMMENT '审核人姓名',
ADD COLUMN IF NOT EXISTS audit_time DATETIME COMMENT '审核时间',
ADD COLUMN IF NOT EXISTS audit_remark VARCHAR(500) COMMENT '审核备注',
ADD COLUMN IF NOT EXISTS maintainer_id BIGINT COMMENT '维修人员ID',
ADD COLUMN IF NOT EXISTS maintainer_name VARCHAR(50) COMMENT '维修人员姓名',
ADD COLUMN IF NOT EXISTS repair_content TEXT COMMENT '维修内容',
ADD COLUMN IF NOT EXISTS consumables_used VARCHAR(500) COMMENT '使用耗材',
ADD COLUMN IF NOT EXISTS repair_start_time DATETIME COMMENT '维修开始时间',
ADD COLUMN IF NOT EXISTS repair_end_time DATETIME COMMENT '维修结束时间';

-- 2. 修复状态字段值（将字符串状态转换为数字）
UPDATE t_equipment_repair SET status = '0' WHERE status IN ('PENDING', 'pending', '待处理');
UPDATE t_equipment_repair SET status = '1' WHERE status IN ('PROCESSING', 'processing', '处理中', 'APPROVED', 'approved', '审核通过');
UPDATE t_equipment_repair SET status = '2' WHERE status IN ('COMPLETED', 'completed', '已完成');
UPDATE t_equipment_repair SET status = '3' WHERE status IN ('CLOSED', 'closed', '已关闭', 'CANCELLED', 'cancelled', '已取消');
UPDATE t_equipment_repair SET status = '4' WHERE status IN ('REJECTED', 'rejected', '已驳回');

-- 3. 修改状态字段默认值
ALTER TABLE t_equipment_repair MODIFY COLUMN status VARCHAR(20) DEFAULT '0' COMMENT '状态 (0 待处理/1 处理中/2 已完成/3 已关闭/4 已驳回)';

-- 4. 插入测试数据（如果表为空）
INSERT INTO t_equipment_repair (
    equipment_id, equipment_name, reporter_id, reporter_name,
    fault_type, fault_desc, urgency, status,
    create_time, update_time
)
SELECT 
    e.id, e.name, 1, '测试用户',
    'HARDWARE', '设备故障测试', 'HIGH', '0',
    NOW(), NOW()
FROM t_equipment e
WHERE e.id IS NOT NULL
LIMIT 5
ON DUPLICATE KEY UPDATE update_time = NOW();

-- 5. 查看修复结果
SELECT id, equipment_name, reporter_name, status, fault_desc, create_time 
FROM t_equipment_repair 
ORDER BY create_time DESC 
LIMIT 10;