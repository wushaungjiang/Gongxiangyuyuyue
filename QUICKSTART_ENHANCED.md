# 功能增强模块 - 快速开始指南

## 快速开始

### 1. 数据库升级

首先执行数据库升级脚本：

```bash
# Windows
mysql -u root -p gongxiangyuyuyue < database_upgrade_enhanced.sql

# 或手动执行 SQL 文件内容
```

### 2. 配置邮件服务（可选）

如需启用邮件通知功能，在 `application.yml` 中添加：

```yaml
spring:
  mail:
    host: smtp.qq.com
    port: 587
    username: your-email@qq.com
    password: your-auth-code
    properties:
      mail:
        smtp:
          auth: true
          starttls:
            enable: true
```

### 3. 添加依赖（如需要）

如果需要导出 Excel/PDF 功能，在 `pom.xml` 中添加：

```xml
<!-- Excel 导出 -->
<dependency>
    <groupId>org.apache.poi</groupId>
    <artifactId>poi-ooxml</artifactId>
    <version>5.2.3</version>
</dependency>
```

### 4. 重启应用

```bash
# 停止应用
# 重新启动
mvn spring-boot:run
```

### 5. 验证功能

#### 5.1 测试维护管理功能

```bash
# 创建维护计划
curl -X POST http://localhost:8080/api/maintenance-manage/plan \
  -H "Content-Type: application/json" \
  -d '{
    "equipmentId": 1,
    "planName": "定期保养",
    "planDate": "2026-04-15",
    "maintenanceType": "PREVENTIVE",
    "description": "季度例行保养"
  }'

# 查询维护计划列表
curl http://localhost:8080/api/maintenance-manage/plan/list?equipmentId=1
```

#### 5.2 测试统计功能

```bash
# 获取资源使用率分析
curl "http://localhost:8080/api/statistics/resource-usage-analysis?resourceType=EQUIPMENT&startDate=2026-01-01&endDate=2026-03-30"

# 获取预约成功率
curl "http://localhost:8080/api/statistics/reservation-success-rate?startDate=2026-01-01&endDate=2026-03-30"
```

#### 5.3 测试消息通知功能

```bash
# 发送测试通知
curl -X POST http://localhost:8080/api/notifications/send \
  -H "Content-Type: application/json" \
  -d '{
    "title": "测试通知",
    "content": "这是一条测试通知",
    "notificationType": "ANNOUNCEMENT",
    "receiverId": 1
  }'

# 获取我的通知
curl http://localhost:8080/api/notifications/my
```

## 功能清单

### ✅ 已实现功能

#### 维护管理模块
- [x] 维护计划增删改查
- [x] 维护记录录入
- [x] 设备状态更新
- [x] 维护提醒定时任务
- [x] 耗材库存预警

#### 数据统计模块
- [x] 资源使用率分析（含同比/环比）
- [x] 预约成功率统计
- [x] 设备损耗数据可视化
- [x] 报表导出框架

#### 消息通知模块
- [x] 系统通知表结构
- [x] 通知 Service 层
- [x] 通知 Controller 层
- [x] 站内信功能
- [x] 邮件通知框架

###  待开发功能

#### 前端页面
- [ ] 维护计划管理页面
- [ ] 维护记录管理页面
- [ ] 统计分析页面（使用率、成功率、设备损耗）
- [ ] 消息通知中心页面
- [ ] 报表导出页面

#### 后端完善
- [ ] PDF 导出实现
- [ ] Excel 导出详细实现
- [ ] WebSocket 实时推送
- [ ] 邮件模板优化

## API 接口速查

### 维护管理接口

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/maintenance-manage/plan | 创建维护计划 |
| PUT | /api/maintenance-manage/plan/{id} | 更新维护计划 |
| DELETE | /api/maintenance-manage/plan/{id} | 删除维护计划 |
| GET | /api/maintenance-manage/plan/list | 查询计划列表 |
| GET | /api/maintenance-manage/plan/{id} | 获取计划详情 |
| POST | /api/maintenance-manage/record | 创建维护记录 |
| GET | /api/maintenance-manage/record/list | 查询记录列表 |

### 统计接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/statistics/resource-usage-analysis | 资源使用率分析 |
| GET | /api/statistics/reservation-success-rate | 预约成功率 |
| GET | /api/statistics/equipment-damage | 设备损耗统计 |
| GET | /api/export/statistics | 导出统计报表 |

### 通知接口

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/notifications/send | 发送通知 |
| GET | /api/notifications/my | 获取我的通知 |
| PUT | /api/notifications/{id}/read | 标记为已读 |
| PUT | /api/notifications/read-all | 全部已读 |
| DELETE | /api/notifications/{id} | 删除通知 |

## 常见问题

### Q: 定时任务不执行？
A: 检查启动类是否有 `@EnableScheduling` 注解

### Q: 邮件发送失败？
A: 检查邮件配置和 SMTP 服务器连接

### Q: 统计数据为空？
A: 确保数据库中有相关的预约和使用记录

### Q: 通知接收不到？
A: 检查 receiverId 是否正确，查看数据库 t_system_notification 表

## 下一步

1. 开发前端页面
2. 完善报表导出功能
3. 集成 WebSocket 实时推送
4. 优化邮件模板
5. 添加更多统计维度

---

**更新时间**: 2026-03-30  
**版本**: v1.0
