# 问题修复指南

本文档说明如何修复系统中发现的所有问题。

## 问题列表

1. **耗材模块没有数据显示** - 数据库表结构与实体类不匹配
2. **审批管理模块没有耗材相关审批记录** - 预约表缺少 resource_type 字段
3. **设备报修模块读取不到设备数据** - 设备表结构不完整
4. **公告管理模块发布公告时报 500 错误** - 状态值不一致

## 修复步骤

### 步骤 1：执行数据库修复脚本

请在 MySQL 客户端中执行以下脚本：

```sql
-- 方式一：使用命令行
mysql -u your_username -p your_database < E:\aaaruanjian\Gongxiangyuyuyue\sql\fix_all_table_structures.sql

-- 方式二：在 MySQL Workbench 或其他 GUI 工具中
-- 打开文件 E:\aaaruanjian\Gongxiangyuyuyue\sql\fix_all_table_structures.sql
-- 然后执行整个脚本
```

**该脚本将执行以下操作：**

#### 1.1 修复耗材表 (t_consumable)
- ✅ 添加 `consumable_name` 字段（如果不存在）
- ✅ 添加 `consumable_code` 字段
- ✅ 添加 `stock_quantity` 字段
- ✅ 重命名 `name` → `consumable_name`（如果存在）
- ✅ 重命名 `total_stock` → `stock_quantity`（如果存在）
- ✅ 添加 `warning_threshold` 字段
- ✅ 添加 `max_reservation` 字段
- ✅ 添加 `daily_limit` 字段

#### 1.2 修复预约表 (t_reservation)
- ✅ 添加 `resource_type` 字段（资源类型：1 场地 2 设备 3 耗材）

#### 1.3 修复设备表 (t_equipment)
- ✅ 添加 `available_quantity` 字段
- ✅ 添加 `description` 字段
- ✅ 添加 `lab_room_id` 字段
- ✅ 添加 `lab_room_name` 字段
- ✅ 添加 `specification` 字段
- ✅ 添加 `supplier` 字段
- ✅ 添加 `purchase_price` 字段
- ✅ 添加 `category` 字段

### 步骤 2：重启后端服务

执行完 SQL 脚本后，请重启 Spring Boot 应用：

```bash
# 如果使用 IDE，点击重启按钮
# 如果使用命令行
cd E:\aaaruanjian\Gongxiangyuyuyue
mvn spring-boot:run
```

### 步骤 3：验证修复结果

#### 3.1 检查耗材模块
1. 访问耗材管理页面
2. 应该能看到耗材列表数据
3. 尝试添加新耗材，应该能成功保存

#### 3.2 检查审批管理模块
1. 访问审批管理页面
2. 查看是否有耗材相关的审批记录
3. 尝试创建耗材预约，提交后应该能在审批列表中看到

#### 3.3 检查设备报修模块
1. 访问设备报修页面
2. 点击"提交报修"
3. 设备下拉框应该能显示设备列表（不再显示 undefined）

#### 3.4 检查公告管理模块
1. 访问公告管理页面
2. 点击"发布公告"
3. 填写标题、内容等信息后保存
4. 应该不再报 500 错误
5. 公告应该能成功发布并显示在列表中

## 代码修改说明

### 已修复的文件

#### 1. AnnouncementServiceImpl.java
**修改位置：** `src/main/java/com/shiyanshiziyuan/service/impl/AnnouncementServiceImpl.java`

**修改内容：**
- 统一状态值为数字字符串："0"（草稿）、"1"（已发布）、"2"（已下线）
- 修复 `getPublishedAnnouncements` 方法中的状态查询条件
- 修复 `getStatusText` 方法中的状态文本映射

#### 2. AnnouncementRepository.java
**修改位置：** `src/main/java/com/shiyanshiziyuan/repository/AnnouncementRepository.java`

**修改内容：**
- 修复 JPQL 查询中的状态值：从 'PUBLISHED' 改为 '1'
- 修复 `findActiveAnnouncements` 查询
- 修复 `findTopAnnouncements` 查询

### 数据库修复脚本

**文件位置：** `sql/fix_all_table_structures.sql`

该脚本使用存储过程来安全地检查和修复表结构，确保：
- 只添加缺失的字段
- 只重命名存在的字段
- 不会重复执行相同的操作
- 可以多次执行而不会报错

## 常见问题

### Q1: 执行 SQL 脚本报错怎么办？
A: 请确保：
1. 使用的是 MySQL 5.7 或更高版本
2. 当前数据库用户有 ALTER TABLE 权限
3. 先执行诊断脚本查看当前表结构

### Q2: 修复后仍然看不到耗材数据
A: 可能是数据库中没有初始数据，请执行：
```sql
source E:\aaaruanjian\Gongxiangyuyuyue\sql\init_data.sql;
```

### Q3: 公告仍然报 500 错误
A: 请检查：
1. 后端日志文件 `logs/lab-resource.log`
2. 确认数据库表 `t_announcement` 中存在 status 字段
3. 确认后端服务已重启

## 技术细节

### 状态值统一规范

为了保持前后端一致性，所有状态字段统一使用数字字符串：

| 模块 | 状态字段 | 值 | 含义 |
|------|---------|----|------|
| 公告 | status | "0" | 草稿 |
|      |        | "1" | 已发布 |
|      |        | "2" | 已下线 |
| 删除标志 | del_flag | "0" | 正常 |
|          |          | "1" | 已删除 |

### 资源类型规范

预约表中的 resource_type 字段：

| 值 | 资源类型 | 对应表 |
|----|---------|--------|
| "1" | 场地 | t_lab_room |
| "2" | 设备 | t_equipment |
| "3" | 耗材 | t_consumable |

## 联系支持

如果以上步骤无法解决问题，请提供：
1. 后端日志文件：`logs/lab-resource.log`
2. 浏览器控制台错误截图
3. 执行的 SQL 语句和错误信息

---
**最后更新时间：** 2026-03-29  
**作者：** deqi1
