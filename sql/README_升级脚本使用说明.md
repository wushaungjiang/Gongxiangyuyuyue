# 数据库升级脚本使用说明

## 脚本文件说明

本目录包含三个数据库升级脚本，用于支持密码找回、数据备份和统计功能增强：

### 1. `upgrade_backup_and_password_reset.sql`（基础版本）
- **适用场景**：首次部署或确定字段不存在的情况
- **特点**：语法简单，直接执行
- **风险**：如果字段已存在会报错

### 2. `upgrade_backup_and_password_reset_safe.sql`（安全版本）⭐ 推荐
- **适用场景**：生产环境、不确定字段是否存在
- **特点**：使用存储过程自动检查字段和索引是否存在
- **优势**：可重复执行，不会报错
- **要求**：MySQL 5.0+ 支持存储过程

### 3. `upgrade_backup_and_password_reset_manual.sql`（手动版本）
- **适用场景**：不支持存储过程的数据库环境
- **特点**：提供检查SQL，需要手动判断是否执行
- **优势**：兼容性最好

## 执行步骤

### 方案一：使用安全版本脚本（推荐）

```bash
# 在MySQL客户端执行
mysql -u用户名 -p数据库名 < upgrade_backup_and_password_reset_safe.sql
```

### 方案二：使用手动版本脚本

1. **创建新表**（安全，可直接执行）
   ```sql
   -- 执行脚本中的 CREATE TABLE 语句
   ```

2. **检查字段是否存在**
   ```sql
   SELECT COLUMN_NAME 
   FROM information_schema.COLUMNS 
   WHERE TABLE_SCHEMA = DATABASE() 
     AND TABLE_NAME = 't_reservation' 
     AND COLUMN_NAME = 'resource_type';
   ```

3. **根据检查结果执行**
   - 如果查询结果为空，执行 ALTER TABLE 语句
   - 如果查询结果不为空，跳过该语句

### 方案三：使用基础版本脚本

```bash
# 仅在确定字段不存在时使用
mysql -u用户名 -p数据库名 < upgrade_backup_and_password_reset.sql
```

## 新增表结构

### t_password_reset_token（密码重置令牌表）
```sql
- id: 主键ID
- user_id: 用户ID
- token: 重置令牌
- expire_time: 过期时间
- used: 是否已使用
- create_time: 创建时间
```

### t_database_backup（数据库备份记录表）
```sql
- id: 主键ID
- file_name: 备份文件名
- file_path: 备份文件路径
- file_size: 备份文件大小
- backup_type: 备份类型（FULL/INCREMENTAL）
- status: 备份状态（SUCCESS/FAILED/IN_PROGRESS）
- description: 备份描述
- create_time: 创建时间
- create_by: 创建人ID
- update_time: 更新时间
```

## 新增字段

### t_reservation 表
- `resource_type`: 资源类型（LAB_ROOM/EQUIPMENT/CONSUMABLE）

### t_equipment 表
- `status`: 扩展状态枚举（增加 REPAIRING 维修中状态）

## 常见问题

### Q1: 执行时报错 "Duplicate column name 'resource_type'"
**原因**：字段已存在  
**解决**：使用安全版本脚本或手动版本脚本

### Q2: 执行时报错 "You have an error in your SQL syntax"
**原因**：MySQL版本不支持某些语法  
**解决**：使用手动版本脚本

### Q3: 存储过程创建失败
**原因**：数据库用户权限不足或MySQL版本过低  
**解决**：
```sql
-- 授予创建存储过程权限
GRANT CREATE ROUTINE, ALTER ROUTINE ON 数据库名.* TO '用户名'@'主机';
FLUSH PRIVILEGES;
```

### Q4: 如何验证升级是否成功？
```sql
-- 检查表是否创建成功
SHOW TABLES LIKE 't_password_reset_token';
SHOW TABLES LIKE 't_database_backup';

-- 检查字段是否添加成功
SHOW COLUMNS FROM t_reservation LIKE 'resource_type';

-- 检查索引是否创建成功
SHOW INDEX FROM t_reservation WHERE Key_name = 'idx_resource_type';
```

## 回滚方案

如果升级后出现问题，可以执行以下回滚操作：

```sql
-- 删除新增的表
DROP TABLE IF EXISTS t_password_reset_token;
DROP TABLE IF EXISTS t_database_backup;

-- 删除新增的字段（如果已添加）
ALTER TABLE t_reservation DROP COLUMN IF EXISTS resource_type;

-- 删除新增的索引（如果已创建）
ALTER TABLE t_reservation DROP INDEX IF EXISTS idx_resource_type;
ALTER TABLE t_reservation DROP INDEX IF EXISTS idx_create_time;
```

## 技术支持

如遇到其他问题，请联系开发团队并提供以下信息：
- MySQL版本号
- 错误信息截图
- 数据库表结构信息