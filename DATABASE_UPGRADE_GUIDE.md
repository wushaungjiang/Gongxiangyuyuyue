# 数据库升级执行说明

## 概述
本文档说明如何执行设备报修和维护管理模块的数据库升级脚本。

## 升级脚本文件
- `database_upgrade_repair_maintenance.sql` - 设备报修和维护管理模块的数据库升级脚本

## 执行步骤

### 1. 备份数据库
在执行任何数据库变更之前，请先备份您的数据库：

```bash
mysqldump -u root -p gongxiangyuyuyue > backup_$(date +%Y%m%d_%H%M%S).sql
```

### 2. 检查当前数据库状态
连接到数据库，检查是否已存在相关表：

```sql
USE gongxiangyuyuyue;

-- 检查设备报修表
SHOW TABLES LIKE 't_equipment_repair';

-- 检查设备维护表
SHOW TABLES LIKE 't_equipment_maintenance';

-- 检查耗材预警表
SHOW TABLES LIKE 't_consumable_warning';
```

### 3. 执行升级脚本

#### 方法一：使用 MySQL 命令行
```bash
mysql -u root -p gongxiangyuyuyue < database_upgrade_repair_maintenance.sql
```

#### 方法二：使用 MySQL Workbench
1. 打开 MySQL Workbench
2. 连接到数据库
3. 打开 `database_upgrade_repair_maintenance.sql` 文件
4. 点击"Execute"按钮执行脚本

#### 方法三：使用 Navicat
1. 打开 Navicat，连接到数据库
2. 右键点击数据库，选择"运行 SQL 文件"
3. 选择 `database_upgrade_repair_maintenance.sql` 文件
4. 点击"开始"执行

### 4. 验证升级结果

执行以下 SQL 语句验证表结构是否正确创建：

```sql
-- 验证设备报修表
DESC t_equipment_repair;

-- 验证设备维护表
DESC t_equipment_maintenance;

-- 验证耗材预警表
DESC t_consumable_warning;

-- 检查新增字段是否存在
SELECT COLUMN_NAME, DATA_TYPE, COLUMN_COMMENT 
FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_SCHEMA = 'gongxiangyuyuyue' 
  AND TABLE_NAME IN ('t_equipment_repair', 't_equipment_maintenance', 't_consumable_warning')
ORDER BY TABLE_NAME, ORDINAL_POSITION;
```

### 5. 测试数据（可选）

如果需要插入测试数据，可以执行以下 SQL：

```sql
-- 插入测试报修记录
INSERT INTO t_equipment_repair (
    equipment_id, equipment_name, fault_description, 
    urgency_level, status, create_user_id, create_user_name
) VALUES (
    1, '测试设备', '无法启动', 
    '2', '0', 1, '张三'
);

-- 插入测试维护计划
INSERT INTO t_equipment_maintenance (
    equipment_id, equipment_name, maintenance_type,
    maintenance_cycle, plan_date, maintenance_content,
    maintainer_id, maintainer_name, status
) VALUES (
    1, '测试设备', '1',
    'MONTHLY', DATE_ADD(CURDATE(), INTERVAL 7 DAY), '定期保养检查',
    1, '李四', '0'
);

-- 插入测试耗材预警
INSERT INTO t_consumable_warning (
    consumable_id, consumable_name, current_stock,
    threshold, status
) VALUES (
    1, '测试耗材', 5,
    10, '0'
);
```

## 注意事项

### 1. 执行权限
确保执行脚本的数据库用户具有以下权限：
- CREATE TABLE
- ALTER TABLE
- INSERT
- UPDATE
- DELETE

### 2. 字符集设置
确保数据库使用 UTF-8 字符集：
```sql
ALTER DATABASE gongxiangyuyuyue CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 3. 存储引擎
所有新表使用 InnoDB 存储引擎，支持事务处理。

### 4. 外键约束
脚本中未设置外键约束，应用层负责数据完整性。如需添加外键，请谨慎操作。

### 5. 回滚方案
如果升级失败，可以使用备份恢复数据库：
```bash
mysql -u root -p gongxiangyuyuyue < backup_YYYYMMDD_HHMMSS.sql
```

或者手动删除新创建的表：
```sql
DROP TABLE IF EXISTS t_equipment_repair;
DROP TABLE IF EXISTS t_equipment_maintenance;
DROP TABLE IF EXISTS t_consumable_warning;
```

### 6. 生产环境注意事项
- 在业务低峰期执行升级
- 提前通知相关人员
- 准备好回滚方案
- 执行后进行全面测试

## 常见问题

### Q1: 执行脚本报错"Table already exists"
**解决方案**：如果表已存在但需要更新结构，可以：
1. 备份现有数据
2. 删除旧表
3. 重新执行脚本
4. 恢复数据

或者手动执行 ALTER TABLE 语句添加缺失的字段。

### Q2: 字段类型不匹配
**解决方案**：检查现有表结构，手动调整字段类型以匹配新需求。

### Q3: 数据丢失
**解决方案**：立即使用备份恢复数据，分析原因后重新执行升级。

## 联系支持
如果在执行过程中遇到问题，请联系技术支持团队。
