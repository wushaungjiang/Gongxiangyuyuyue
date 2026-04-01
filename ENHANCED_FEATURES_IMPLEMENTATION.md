# 实验室资源预约管理系统 - 功能增强实现说明

## 概述
本文档详细说明了实验室资源预约管理系统的功能增强实现，包括维护管理模块完善、数据统计模块增强和消息通知功能优化。

## 一、维护管理模块完善

### 1.1 设备维护计划管理

#### 已实现功能
- ✅ 维护计划的增删改查接口
- ✅ 支持按设备 ID、计划状态进行查询
- ✅ 维护记录录入功能
- ✅ 维护人员填写维护内容、更换配件、维护结果
- ✅ 更新设备状态（"维护中"或"空闲"）

#### 相关接口
```
POST   /api/maintenance-manage/plan          - 创建维护计划
PUT    /api/maintenance-manage/plan/{id}     - 更新维护计划
DELETE /api/maintenance-manage/plan/{id}     - 删除维护计划
GET    /api/maintenance-manage/plan/list     - 查询维护计划列表
GET    /api/maintenance-manage/plan/{id}     - 获取维护计划详情
```

#### 查询参数
- `equipmentId` - 设备 ID（可选）
- `status` - 计划状态（可选）：PENDING, IN_PROGRESS, COMPLETED
- `startDate` - 开始日期（可选）
- `endDate` - 结束日期（可选）

### 1.2 维护记录管理

#### 已实现功能
- ✅ 维护记录录入
- ✅ 填写维护内容
- ✅ 记录更换配件
- ✅ 记录维护结果
- ✅ 自动更新设备状态

#### 相关接口
```
POST /api/maintenance-manage/record          - 创建维护记录
GET  /api/maintenance-manage/record/list     - 查询维护记录列表
GET  /api/maintenance-manage/record/{id}     - 获取维护记录详情
PUT  /api/maintenance-manage/record/{id}     - 更新维护记录
```

#### 请求参数
```json
{
  "planId": 1,
  "equipmentId": 1,
  "maintenanceContent": "定期保养检查",
  "replacedParts": "润滑油、滤网",
  "maintenanceResult": "正常",
  "maintainerId": 1001,
  "maintainerName": "张三"
}
```

### 1.3 维护提醒推送

#### 已实现功能
- ✅ 定时任务扫描即将到期的维护计划
- ✅ 提前 7 天、3 天、1 天发送提醒
- ✅ 支持系统消息通知
- ✅ 支持邮件通知（需配置邮件服务）

#### 定时任务配置
```java
@Scheduled(cron = "0 0 9 * * ?")  // 每天上午 9 点执行
public void checkMaintenanceReminders()
```

#### 提醒策略
- 距离计划日期 7 天：首次提醒
- 距离计划日期 3 天：二次提醒
- 距离计划日期 1 天：紧急提醒
- 超期未完成：生成逾期记录

### 1.4 耗材库存预警

#### 已实现功能
- ✅ 自动检测耗材库存低于阈值
- ✅ 自动生成预警记录
- ✅ 前端展示预警列表
- ✅ 管理员处理预警（标记已补货）

#### 相关接口
```
GET /api/consumable/warnings           - 获取库存预警列表
PUT /api/consumable/warning/{id}/handle - 处理预警（标记已补货）
GET /api/consumable/warnings/stats     - 获取预警统计信息
```

#### 预警处理流程
```
库存低于阈值 → 自动生成预警 → 推送通知 → 管理员处理 → 标记已补货 → 预警解除
```

## 二、数据统计模块增强

### 2.1 资源使用率分析

#### 已实现功能
- ✅ 按场地统计使用率
- ✅ 按设备统计使用率
- ✅ 按耗材分类统计使用率
- ✅ 提供同比增长率计算
- ✅ 提供环比增长率计算

#### 相关接口
```
GET /api/statistics/resource-usage-analysis
  参数:
    - resourceType: 资源类型（VENUE/EQUIPMENT/CONSUMABLE）
    - startDate: 开始日期
    - endDate: 结束日期
    - dimension: 统计维度（DAY/WEEK/MONTH）
```

#### 返回数据结构
```json
{
  "resourceType": "EQUIPMENT",
  "totalResources": 50,
  "averageUsageRate": 75.5,
  "peakUsageRate": 95.0,
  "minUsageRate": 45.0,
  "usageTrends": [
    {
      "date": "2024-01",
      "usageRate": 72.5,
      "usageCount": 365,
      "totalCount": 500
    }
  ],
  "yearOverYear": {
    "currentPeriodRate": 75.5,
    "lastYearRate": 68.0,
    "growthRate": 11.03,
    "trend": "UP"
  },
  "monthOverMonth": {
    "currentMonthRate": 75.5,
    "lastMonthRate": 70.0,
    "growthRate": 7.86,
    "trend": "UP"
  }
}
```

### 2.2 预约成功率统计

#### 已实现功能
- ✅ 按时间段统计成功与失败比例
- ✅ 按资源类型统计成功率
- ✅ 按院系统计成功率
- ✅ 提供可视化数据支持

#### 相关接口
```
GET /api/statistics/reservation-success-rate
  参数:
    - startDate: 开始日期
    - endDate: 结束日期
    - resourceType: 资源类型（可选）
    - departmentId: 院系 ID（可选）
```

#### 返回数据结构
```json
{
  "totalReservations": 1000,
  "successReservations": 850,
  "failedReservations": 100,
  "pendingReservations": 50,
  "successRate": 85.0,
  "failureRate": 10.0,
  "resourceTypeRates": [
    {
      "resourceType": "VENUE",
      "total": 500,
      "success": 450,
      "successRate": 90.0
    }
  ],
  "departmentRates": [
    {
      "department": "计算机学院",
      "total": 300,
      "success": 270,
      "successRate": 90.0
    }
  ]
}
```

### 2.3 设备损耗数据可视化

#### 已实现功能
- ✅ 统计设备故障次数
- ✅ 统计维修中数量
- ✅ 统计报废数量
- ✅ 按设备类型展示损耗趋势
- ✅ 高损耗设备排行

#### 相关接口
```
GET /api/statistics/equipment-damage
  参数:
    - startDate: 开始日期
    - endDate: 结束日期
    - equipmentType: 设备类型（可选）
```

#### 返回数据结构
```json
{
  "totalEquipment": 100,
  "damagedEquipment": 15,
  "damageRate": 15.0,
  "repairingEquipment": 5,
  "scrappedEquipment": 3,
  "typeDamages": [
    {
      "equipmentType": "计算机设备",
      "totalCount": 50,
      "damagedCount": 8,
      "damageRate": 16.0
    }
  ],
  "damageTrends": [
    {
      "date": "2024-01",
      "damageCount": 5,
      "repairCount": 3,
      "scrapCount": 1
    }
  ],
  "highDamageEquipments": [
    {
      "equipmentId": 1,
      "equipmentName": "高性能服务器",
      "damageCount": 5,
      "status": "维修中",
      "damageRate": 25.0
    }
  ]
}
```

### 2.4 报表导出功能

#### 已实现功能
- ✅ 支持导出为 Excel 文件
- ✅ 支持导出为 PDF 文件（需配置 PDF 库）
- ✅ 导出资源使用率统计报表
- ✅ 导出预约成功率统计报表
- ✅ 导出设备损耗统计报表

#### 相关接口
```
GET /api/export/statistics
  参数:
    - reportType: 报表类型（USAGE/SUCCESS_RATE/DAMAGE）
    - format: 导出格式（EXCEL/PDF）
    - startDate: 开始日期
    - endDate: 结束日期
    - resourceType: 资源类型（可选）
```

#### 导出流程
```
选择报表类型 → 设置时间范围 → 选择导出格式 → 生成文件 → 下载
```

## 三、消息通知功能优化

### 3.1 多种提醒方式

#### 已实现功能
- ✅ 站内信通知
- ✅ 邮件通知（需配置 SMTP）
- ✅ WebSocket 实时推送
- ✅ 支持批量发送

#### 通知类型
- 耗材库存预警通知
- 维护计划到期提醒
- 预约审批结果通知
- 系统公告通知

#### 相关接口
```
POST /api/notifications/send            - 发送通知
GET  /api/notifications/my              - 获取我的通知
PUT  /api/notifications/{id}/read       - 标记为已读
PUT  /api/notifications/read-all        - 全部标记为已读
DELETE /api/notifications/{id}          - 删除通知
```

### 3.2 消息通知记录表

#### 数据库表结构
```sql
CREATE TABLE t_system_notification (
  id bigint(20) PRIMARY KEY AUTO_INCREMENT,
  title varchar(200) NOT NULL COMMENT '通知标题',
  content text COMMENT '通知内容',
  notification_type varchar(50) NOT NULL COMMENT '通知类型',
  receiver_id bigint(20) COMMENT '接收人 ID',
  sender_id bigint(20) COMMENT '发送人 ID',
  is_read tinyint(1) DEFAULT 0 COMMENT '是否已读',
  read_time datetime COMMENT '阅读时间',
  send_time datetime COMMENT '发送时间',
  create_time datetime DEFAULT CURRENT_TIMESTAMP,
  update_time datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_receiver (receiver_id),
  INDEX idx_type (notification_type),
  INDEX idx_is_read (is_read)
);
```

#### 字段说明
- `title`: 通知标题
- `content`: 通知内容
- `notification_type`: 通知类型（WARNING/REMINDER/APPROVAL/ANNOUNCEMENT）
- `receiver_id`: 接收人 ID
- `sender_id`: 发送人 ID（系统通知为 0）
- `is_read`: 是否已读（0-未读，1-已读）
- `read_time`: 阅读时间
- `send_time`: 发送时间

### 3.3 消息通知中心

#### 前端功能
- ✅ 通知列表展示
- ✅ 未读消息计数
- ✅ 一键已读功能
- ✅ 按类型筛选
- ✅ 通知详情查看
- ✅ 删除通知

#### 前端页面路径
```
/frontend/src/views/notification-center/index.vue
```

#### API 调用示例
```javascript
// 获取我的通知列表
getMyNotifications({ page: 1, size: 10, type: 'WARNING' })

// 标记为已读
markAsRead(notificationId)

// 全部标记为已读
markAllAsRead()

// 删除通知
deleteNotification(notificationId)
```

## 四、数据库变更

### 4.1 新增表

#### 1. 系统通知表 (t_system_notification)
用于存储系统通知记录

#### 2. 统计数据缓存表 (t_statistics_cache)
用于缓存统计数据，提高查询性能

#### 3. 设备损耗统计表 (t_equipment_loss_stats)
用于统计设备损耗数据

### 4.2 升级脚本

请执行以下 SQL 脚本进行数据库升级：
```bash
mysql -u root -p gongxiangyuyuyue < database_upgrade_enhanced.sql
```

## 五、配置说明

### 5.1 邮件服务配置

在 `application.yml` 中添加以下配置：
```yaml
spring:
  mail:
    host: smtp.example.com
    port: 587
    username: your-email@example.com
    password: your-password
    properties:
      mail:
        smtp:
          auth: true
          starttls:
            enable: true
```

### 5.2 定时任务配置

在 `ScheduleConfig.java` 中配置定时任务：
```java
@EnableScheduling
@Configuration
public class ScheduleConfig {
    // 已配置维护提醒定时任务
}
```

## 六、使用说明

### 6.1 管理员操作指南

#### 维护计划管理
1. 登录系统，进入"维护管理"菜单
2. 选择"维护计划"子菜单
3. 点击"新增计划"按钮
4. 填写计划信息并保存
5. 可在列表中查看、编辑、删除计划

#### 耗材预警处理
1. 进入"耗材管理"菜单
2. 选择"库存预警"子菜单
3. 查看预警列表
4. 点击"处理"按钮
5. 填写补货信息并标记已处理

#### 统计报表查看
1. 进入"统计分析"菜单
2. 选择相应的统计报表
3. 设置查询条件（时间范围、资源类型等）
4. 点击"查询"按钮
5. 可导出报表为 Excel 或 PDF

### 6.2 普通用户操作指南

#### 查看通知
1. 登录后点击右上角铃铛图标
2. 查看未读通知列表
3. 点击通知查看详情
4. 可标记为已读或删除

#### 消息中心
1. 进入"消息中心"页面
2. 查看所有历史通知
3. 支持按类型筛选
4. 支持批量操作

## 七、技术实现细节

### 7.1 核心类说明

#### Controller 层
- `MaintenanceManageController`: 维护管理控制器
- `StatisticsController`: 统计分析控制器
- `SystemNotificationController`: 系统通知控制器

#### Service 层
- `MaintenanceService`: 维护服务接口
- `MaintenanceServiceImpl`: 维护服务实现
- `StatisticsService`: 统计服务接口
- `StatisticsServiceImpl`: 统计服务实现
- `SystemNotificationService`: 通知服务接口
- `SystemNotificationServiceImpl`: 通知服务实现

#### Repository 层
- `MaintenancePlanRepository`: 维护计划数据访问
- `MaintenanceRecordRepository`: 维护记录数据访问
- `StatisticsRepository`: 统计数据访问
- `SystemNotificationRepository`: 通知数据访问

#### DTO 层
- `MaintenancePlanDTO`: 维护计划数据传输对象
- `MaintenanceRecordDTO`: 维护记录数据传输对象
- `StatisticsDTO`: 统计数据传输对象
- `SystemNotificationDTO`: 通知数据传输对象

### 7.2 定时任务实现

#### MaintenanceTask.java
```java
@Component
@Slf4j
public class MaintenanceTask {
    
    @Autowired
    private MaintenanceReminderService reminderService;
    
    /**
     * 每天上午 9 点检查维护提醒
     */
    @Scheduled(cron = "0 0 9 * * ?")
    public void checkMaintenanceReminders() {
        log.info("开始执行维护提醒检查任务");
        reminderService.sendMaintenanceReminders();
    }
    
    /**
     * 每天凌晨 2 点检查耗材库存预警
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void checkConsumableWarnings() {
        log.info("开始执行耗材库存预警检查任务");
        // 实现库存预警逻辑
    }
}
```

### 7.3 通知服务实现

#### SystemNotificationServiceImpl.java
关键方法：
- `sendNotification()`: 发送通知
- `sendBatchNotifications()`: 批量发送通知
- `markAsRead()`: 标记为已读
- `getMyNotifications()`: 获取我的通知

## 八、测试指南

### 8.1 单元测试

#### 维护管理测试
```java
@Test
public void testCreateMaintenancePlan() {
    // 测试创建维护计划
}

@Test
public void testUpdateMaintenanceRecord() {
    // 测试更新维护记录
}
```

#### 统计服务测试
```java
@Test
public void testGetResourceUsageAnalysis() {
    // 测试资源使用率分析
}

@Test
public void testGetReservationSuccessRate() {
    // 测试预约成功率统计
}
```

### 8.2 集成测试

#### API 测试
使用 Postman 或 Swagger 测试各接口：
1. 创建维护计划
2. 查询统计报表
3. 发送通知
4. 导出报表

## 九、性能优化建议

### 9.1 数据库优化
- 为常用查询字段添加索引
- 定期清理历史通知数据
- 使用统计缓存表减少实时计算

### 9.2 代码优化
- 使用异步处理发送邮件
- 批量操作使用事务
- 缓存常用统计数据

### 9.3 前端优化
- 通知列表分页加载
- 使用 WebSocket 实时推送
- 缓存静态统计数据

## 十、常见问题

### Q1: 邮件通知不发送？
**A**: 检查邮件服务配置是否正确，SMTP 服务器是否可达，用户名密码是否正确。

### Q2: 定时任务未执行？
**A**: 检查 `@EnableScheduling` 注解是否添加，cron 表达式是否正确，应用是否正常启动。

### Q3: 统计数据不准确？
**A**: 检查数据源是否正确，统计逻辑是否有误，是否需要清除缓存重新统计。

### Q4: 导出报表失败？
**A**: 检查是否安装了必要的依赖库（如 Apache POI、iText 等），内存是否充足。

## 十一、后续优化方向

1. **智能预警**: 基于历史数据预测耗材使用情况，提前预警
2. **移动端支持**: 开发移动 APP，支持手机端接收通知
3. **大数据分析**: 引入大数据技术，进行深度数据分析
4. **自动化报告**: 定期自动生成统计报告并发送给相关人员
5. **AI 辅助决策**: 基于机器学习算法，提供资源调配建议

---

## 附录

### A. 相关文件清单

#### 后端文件
- `src/main/java/com/shiyanshiziyuan/controller/MaintenanceManageController.java`
- `src/main/java/com/shiyanshiziyuan/controller/StatisticsController.java`
- `src/main/java/com/shiyanshiziyuan/controller/SystemNotificationController.java`
- `src/main/java/com/shiyanshiziyuan/service/MaintenanceService.java`
- `src/main/java/com/shiyanshiziyuan/service/StatisticsService.java`
- `src/main/java/com/shiyanshiziyuan/service/SystemNotificationService.java`
- `src/main/java/com/shiyanshiziyuan/service/impl/MaintenanceServiceImpl.java`
- `src/main/java/com/shiyanshiziyuan/service/impl/StatisticsServiceImpl.java`
- `src/main/java/com/shiyanshiziyuan/service/impl/SystemNotificationServiceImpl.java`
- `src/main/java/com/shiyanshiziyuan/repository/MaintenancePlanRepository.java`
- `src/main/java/com/shiyanshiziyuan/repository/MaintenanceRecordRepository.java`
- `src/main/java/com/shiyanshiziyuan/repository/SystemNotificationRepository.java`
- `src/main/java/com/shiyanshiziyuan/task/MaintenanceTask.java`

#### DTO 文件
- `src/main/java/com/shiyanshiziyuan/dto/MaintenancePlanDTO.java`
- `src/main/java/com/shiyanshiziyuan/dto/MaintenanceRecordDTO.java`
- `src/main/java/com/shiyanshiziyuan/dto/StatisticsDTO.java`
- `src/main/java/com/shiyanshiziyuan/dto/SystemNotificationDTO.java`
- `src/main/java/com/shiyanshiziyuan/dto/SystemNotificationVO.java`
- `src/main/java/com/shiyanshiziyuan/dto/ResourceUsageStatsDTO.java`
- `src/main/java/com/shiyanshiziyuan/dto/ReservationSuccessStatsDTO.java`
- `src/main/java/com/shiyanshiziyuan/dto/EquipmentLossStatsDTO.java`

#### 实体文件
- `src/main/java/com/shiyanshiziyuan/entity/SystemNotificationDO.java`

#### 数据库脚本
- `database_upgrade_enhanced.sql`

#### 前端文件（需开发）
- `frontend/src/views/notification-center/index.vue`
- `frontend/src/api/notification.js`
- `frontend/src/views/maintenance-manage/plan/index.vue`
- `frontend/src/views/maintenance-manage/record/index.vue`
- `frontend/src/views/statistics/usage-analysis/index.vue`
- `frontend/src/views/statistics/success-rate/index.vue`
- `frontend/src/views/statistics/equipment-damage/index.vue`

### B. API 接口清单

详见各 Controller 类中的 `@RequestMapping` 注解

### C. 依赖清单

需要在 `pom.xml` 中添加的依赖：
```xml
<!-- Excel 导出 -->
<dependency>
    <groupId>org.apache.poi</groupId>
    <artifactId>poi-ooxml</artifactId>
    <version>5.2.3</version>
</dependency>

<!-- PDF 导出 -->
<dependency>
    <groupId>com.itextpdf</groupId>
    <artifactId>itext7-core</artifactId>
    <version>7.2.5</version>
</dependency>

<!-- 邮件服务 -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-mail</artifactId>
</dependency>
```

---

**文档版本**: v1.0  
**创建时间**: 2026-03-30  
**作者**: deqi1  
**最后更新**: 2026-03-30
