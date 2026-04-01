# 功能增强模块 - API 接口文档

## 基础信息

- **Base URL**: `http://localhost:8080/api`
- **认证方式**: JWT Token（在 Header 中添加 `Authorization: Bearer <token>`）
- **数据格式**: JSON
- **字符编码**: UTF-8

## 统一响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

### 响应码说明
- `200`: 成功
- `400`: 请求参数错误
- `401`: 未授权
- `403`: 禁止访问
- `404`: 资源不存在
- `500`: 服务器内部错误

---

## 一、维护管理模块

### 1.1 维护计划管理

#### 1.1.1 创建维护计划

**接口**: `POST /maintenance-manage/plan`

**请求参数**:
```json
{
  "equipmentId": 1,                    // 设备 ID（必填）
  "planName": "定期保养",               // 计划名称（必填）
  "planDate": "2026-04-15",            // 计划日期（必填，格式：yyyy-MM-dd）
  "maintenanceType": "PREVENTIVE",     // 维护类型（必填）
                                        // PREVENTIVE-预防性维护
                                        // CORRECTIVE- corrective 维护
                                        // EMERGENCY-紧急维护
  "description": "季度例行保养",         // 描述（可选）
  "maintainerId": 1001,                // 维护人员 ID（可选）
  "expectedDuration": 120              // 预计时长（分钟，可选）
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "id": 1,
    "equipmentId": 1,
    "planName": "定期保养",
    "planDate": "2026-04-15",
    "status": "PENDING",
    "createTime": "2026-03-30 10:00:00"
  }
}
```

#### 1.1.2 更新维护计划

**接口**: `PUT /maintenance-manage/plan/{id}`

**路径参数**:
- `id`: 计划 ID

**请求参数**:
```json
{
  "planName": "定期保养（更新）",
  "planDate": "2026-04-20",
  "maintenanceType": "PREVENTIVE",
  "description": "更新时间描述",
  "maintainerId": 1002,
  "expectedDuration": 180
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "更新成功",
  "data": {
    "id": 1,
    "planName": "定期保养（更新）",
    "planDate": "2026-04-20",
    "status": "PENDING"
  }
}
```

#### 1.1.3 删除维护计划

**接口**: `DELETE /maintenance-manage/plan/{id}`

**路径参数**:
- `id`: 计划 ID

**响应示例**:
```json
{
  "code": 200,
  "message": "删除成功",
  "data": null
}
```

#### 1.1.4 查询维护计划列表

**接口**: `GET /maintenance-manage/plan/list`

**查询参数**:
- `equipmentId`: 设备 ID（可选）
- `status`: 计划状态（可选）
  - `PENDING`: 待执行
  - `IN_PROGRESS`: 进行中
  - `COMPLETED`: 已完成
  - `CANCELLED`: 已取消
- `startDate`: 开始日期（可选，格式：yyyy-MM-dd）
- `endDate`: 结束日期（可选，格式：yyyy-MM-dd）
- `page`: 页码（可选，默认 1）
- `size`: 每页大小（可选，默认 10）

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 25,
    "pages": 3,
    "current": 1,
    "size": 10,
    "records": [
      {
        "id": 1,
        "equipmentId": 1,
        "equipmentName": "高性能服务器",
        "planName": "定期保养",
        "planDate": "2026-04-15",
        "maintenanceType": "PREVENTIVE",
        "status": "PENDING",
        "maintainerId": 1001,
        "maintainerName": "张三",
        "expectedDuration": 120,
        "description": "季度例行保养",
        "createTime": "2026-03-30 10:00:00"
      }
    ]
  }
}
```

#### 1.1.5 获取维护计划详情

**接口**: `GET /maintenance-manage/plan/{id}`

**路径参数**:
- `id`: 计划 ID

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "equipmentId": 1,
    "equipmentName": "高性能服务器",
    "planName": "定期保养",
    "planDate": "2026-04-15",
    "maintenanceType": "PREVENTIVE",
    "status": "PENDING",
    "maintainerId": 1001,
    "maintainerName": "张三",
    "expectedDuration": 120,
    "actualDuration": null,
    "description": "季度例行保养",
    "remark": null,
    "createTime": "2026-03-30 10:00:00",
    "updateTime": null
  }
}
```

### 1.2 维护记录管理

#### 1.2.1 创建维护记录

**接口**: `POST /maintenance-manage/record`

**请求参数**:
```json
{
  "planId": 1,                         // 关联的计划 ID（必填）
  "equipmentId": 1,                    // 设备 ID（必填）
  "maintenanceContent": "更换润滑油、清洁滤网",  // 维护内容（必填）
  "replacedParts": "润滑油、滤网",       // 更换配件（可选）
  "maintenanceResult": "正常",          // 维护结果（必填）
                                         // NORMAL-正常
                                         // ABNORMAL-异常
                                         // NEED_REPAIR-需要维修
  "maintainerId": 1001,                // 维护人员 ID（必填）
  "maintainerName": "张三",            // 维护人员姓名（必填）
  "startTime": "2026-04-15 09:00:00",  // 开始时间（可选）
  "endTime": "2026-04-15 11:00:00",    // 结束时间（可选）
  "remark": "设备运行正常"              // 备注（可选）
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "创建成功，设备状态已更新为空闲",
  "data": {
    "id": 1,
    "planId": 1,
    "equipmentId": 1,
    "maintenanceContent": "更换润滑油、清洁滤网",
    "replacedParts": "润滑油、滤网",
    "maintenanceResult": "NORMAL",
    "maintainerId": 1001,
    "maintainerName": "张三",
    "startTime": "2026-04-15 09:00:00",
    "endTime": "2026-04-15 11:00:00",
    "createTime": "2026-04-15 11:05:00"
  }
}
```

#### 1.2.2 查询维护记录列表

**接口**: `GET /maintenance-manage/record/list`

**查询参数**:
- `equipmentId`: 设备 ID（可选）
- `planId`: 计划 ID（可选）
- `maintainerId`: 维护人员 ID（可选）
- `startDate`: 开始日期（可选）
- `endDate`: 结束日期（可选）
- `page`: 页码（可选）
- `size`: 每页大小（可选）

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 50,
    "pages": 5,
    "current": 1,
    "size": 10,
    "records": [
      {
        "id": 1,
        "planId": 1,
        "equipmentId": 1,
        "equipmentName": "高性能服务器",
        "maintenanceContent": "更换润滑油、清洁滤网",
        "replacedParts": "润滑油、滤网",
        "maintenanceResult": "NORMAL",
        "maintainerId": 1001,
        "maintainerName": "张三",
        "startTime": "2026-04-15 09:00:00",
        "endTime": "2026-04-15 11:00:00",
        "actualDuration": 120,
        "remark": "设备运行正常",
        "createTime": "2026-04-15 11:05:00"
      }
    ]
  }
}
```

#### 1.2.3 获取维护记录详情

**接口**: `GET /maintenance-manage/record/{id}`

**路径参数**:
- `id`: 记录 ID

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "planId": 1,
    "equipmentId": 1,
    "equipmentName": "高性能服务器",
    "maintenanceContent": "更换润滑油、清洁滤网",
    "replacedParts": "润滑油、滤网",
    "maintenanceResult": "NORMAL",
    "maintainerId": 1001,
    "maintainerName": "张三",
    "startTime": "2026-04-15 09:00:00",
    "endTime": "2026-04-15 11:00:00",
    "actualDuration": 120,
    "remark": "设备运行正常",
    "createTime": "2026-04-15 11:05:00"
  }
}
```

#### 1.2.4 更新维护记录

**接口**: `PUT /maintenance-manage/record/{id}`

**路径参数**:
- `id`: 记录 ID

**请求参数**:
```json
{
  "maintenanceContent": "更换润滑油、清洁滤网、检查线路",
  "replacedParts": "润滑油、滤网、电源线",
  "maintenanceResult": "NORMAL",
  "remark": "更新备注信息"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "更新成功",
  "data": {
    "id": 1,
    "maintenanceContent": "更换润滑油、清洁滤网、检查线路",
    "replacedParts": "润滑油、滤网、电源线",
    "maintenanceResult": "NORMAL",
    "remark": "更新备注信息"
  }
}
```

---

## 二、数据统计模块

### 2.1 资源使用率分析

**接口**: `GET /statistics/resource-usage-analysis`

**查询参数**:
- `resourceType`: 资源类型（必填）
  - `VENUE`: 场地
  - `EQUIPMENT`: 设备
  - `CONSUMABLE`: 耗材
- `startDate`: 开始日期（必填，格式：yyyy-MM-dd）
- `endDate`: 结束日期（必填，格式：yyyy-MM-dd）
- `dimension`: 统计维度（可选）
  - `DAY`: 按天
  - `WEEK`: 按周
  - `MONTH`: 按月
- `departmentId`: 院系 ID（可选）

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "resourceType": "EQUIPMENT",
    "totalResources": 50,
    "averageUsageRate": 75.5,
    "peakUsageRate": 95.0,
    "minUsageRate": 45.0,
    "usageTrends": [
      {
        "date": "2026-01",
        "usageRate": 72.5,
        "usageCount": 365,
        "totalCount": 500
      },
      {
        "date": "2026-02",
        "usageRate": 78.0,
        "usageCount": 390,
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
    },
    "topResources": [
      {
        "resourceId": 1,
        "resourceName": "高性能服务器",
        "usageRate": 95.0,
        "usageCount": 285
      }
    ]
  }
}
```

### 2.2 预约成功率统计

**接口**: `GET /statistics/reservation-success-rate`

**查询参数**:
- `startDate`: 开始日期（必填）
- `endDate`: 结束日期（必填）
- `resourceType`: 资源类型（可选）
- `departmentId`: 院系 ID（可选）

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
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
        "failed": 40,
        "pending": 10,
        "successRate": 90.0
      },
      {
        "resourceType": "EQUIPMENT",
        "total": 500,
        "success": 400,
        "failed": 60,
        "pending": 40,
        "successRate": 80.0
      }
    ],
    "departmentRates": [
      {
        "departmentId": 1,
        "departmentName": "计算机学院",
        "total": 300,
        "success": 270,
        "failed": 20,
        "pending": 10,
        "successRate": 90.0
      }
    ],
    "trends": [
      {
        "date": "2026-01",
        "total": 320,
        "success": 270,
        "successRate": 84.4
      },
      {
        "date": "2026-02",
        "total": 340,
        "success": 290,
        "successRate": 85.3
      }
    ]
  }
}
```

### 2.3 设备损耗统计

**接口**: `GET /statistics/equipment-damage`

**查询参数**:
- `startDate`: 开始日期（必填）
- `endDate`: 结束日期（必填）
- `equipmentType`: 设备类型（可选）

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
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
        "repairingCount": 3,
        "scrappedCount": 1,
        "damageRate": 16.0
      },
      {
        "equipmentType": "实验仪器",
        "totalCount": 50,
        "damagedCount": 7,
        "repairingCount": 2,
        "scrappedCount": 2,
        "damageRate": 14.0
      }
    ],
    "damageTrends": [
      {
        "date": "2026-01",
        "damageCount": 5,
        "repairCount": 3,
        "scrapCount": 1
      },
      {
        "date": "2026-02",
        "damageCount": 6,
        "repairCount": 4,
        "scrapCount": 1
      }
    ],
    "highDamageEquipments": [
      {
        "equipmentId": 1,
        "equipmentName": "高性能服务器",
        "equipmentType": "计算机设备",
        "damageCount": 5,
        "status": "维修中",
        "lastDamageDate": "2026-03-15",
        "damageRate": 25.0
      }
    ]
  }
}
```

### 2.4 导出统计报表

**接口**: `GET /export/statistics`

**查询参数**:
- `reportType`: 报表类型（必填）
  - `USAGE`: 资源使用率报表
  - `SUCCESS_RATE`: 预约成功率报表
  - `DAMAGE`: 设备损耗报表
- `format`: 导出格式（必填）
  - `EXCEL`: Excel 格式
  - `PDF`: PDF 格式
- `startDate`: 开始日期（必填）
- `endDate`: 结束日期（必填）
- `resourceType`: 资源类型（可选）

**响应**: 文件下载

**示例**:
```
GET /export/statistics?reportType=USAGE&format=EXCEL&startDate=2026-01-01&endDate=2026-03-30
```

---

## 三、消息通知模块

### 3.1 发送通知

**接口**: `POST /notifications/send`

**请求参数**:
```json
{
  "title": "耗材库存预警",              // 标题（必填）
  "content": "耗材 A 的库存已低于预警值",  // 内容（必填）
  "notificationType": "WARNING",       // 通知类型（必填）
                                        // WARNING-预警
                                        // REMINDER-提醒
                                        // APPROVAL-审批
                                        // ANNOUNCEMENT-公告
  "receiverId": 1,                     // 接收人 ID（必填，批量发送可为空）
  "senderId": 0,                       // 发送人 ID（可选，系统通知为 0）
  "priority": "HIGH"                   // 优先级（可选）
                                        // LOW-低
                                        // MEDIUM-中
                                        // HIGH-高
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "发送成功",
  "data": {
    "id": 1,
    "title": "耗材库存预警",
    "notificationType": "WARNING",
    "receiverId": 1,
    "sendTime": "2026-03-30 10:00:00",
    "isRead": false
  }
}
```

### 3.2 获取我的通知

**接口**: `GET /notifications/my`

**查询参数**:
- `type`: 通知类型（可选）
- `isRead`: 是否已读（可选，true/false）
- `startDate`: 开始日期（可选）
- `endDate`: 结束日期（可选）
- `page`: 页码（可选）
- `size`: 每页大小（可选）

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 25,
    "pages": 3,
    "current": 1,
    "size": 10,
    "records": [
      {
        "id": 1,
        "title": "耗材库存预警",
        "content": "耗材 A 的库存已低于预警值，请及时补货",
        "notificationType": "WARNING",
        "senderId": 0,
        "senderName": "系统",
        "isRead": false,
        "sendTime": "2026-03-30 10:00:00",
        "readTime": null
      },
      {
        "id": 2,
        "title": "维护计划提醒",
        "content": "您有一个维护计划将在 3 天后到期",
        "notificationType": "REMINDER",
        "senderId": 0,
        "senderName": "系统",
        "isRead": true,
        "sendTime": "2026-03-29 09:00:00",
        "readTime": "2026-03-29 10:00:00"
      }
    ]
  }
}
```

### 3.3 标记通知为已读

**接口**: `PUT /notifications/{id}/read`

**路径参数**:
- `id`: 通知 ID

**响应示例**:
```json
{
  "code": 200,
  "message": "标记成功",
  "data": {
    "id": 1,
    "isRead": true,
    "readTime": "2026-03-30 10:30:00"
  }
}
```

### 3.4 全部标记为已读

**接口**: `PUT /notifications/read-all`

**查询参数**:
- `type`: 通知类型（可选）

**响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "updatedCount": 5
  }
}
```

### 3.5 删除通知

**接口**: `DELETE /notifications/{id}`

**路径参数**:
- `id`: 通知 ID

**响应示例**:
```json
{
  "code": 200,
  "message": "删除成功",
  "data": null
}
```

### 3.6 获取未读数量

**接口**: `GET /notifications/unread-count`

**查询参数**:
- `type`: 通知类型（可选）

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "totalCount": 5,
    "warningCount": 2,
    "reminderCount": 2,
    "approvalCount": 1,
    "announcementCount": 0
  }
}
```

---

## 四、耗材库存预警

### 4.1 获取库存预警列表

**接口**: `GET /consumable/warnings`

**查询参数**:
- `status`: 预警状态（可选）
  - `PENDING`: 待处理
  - `PROCESSING`: 处理中
  - `RESOLVED`: 已解决
- `consumableId`: 耗材 ID（可选）
- `page`: 页码（可选）
- `size`: 每页大小（可选）

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 10,
    "pages": 1,
    "current": 1,
    "size": 10,
    "records": [
      {
        "id": 1,
        "consumableId": 1,
        "consumableName": "实验试剂 A",
        "currentStock": 5,
        "warningThreshold": 10,
        "warningLevel": "HIGH",
        "status": "PENDING",
        "createTime": "2026-03-30 08:00:00",
        "handlerId": null,
        "handleTime": null,
        "handleRemark": null
      }
    ]
  }
}
```

### 4.2 处理预警

**接口**: `PUT /consumable/warning/{id}/handle`

**路径参数**:
- `id`: 预警 ID

**请求参数**:
```json
{
  "handleRemark": "已补货 50 个",
  "newStock": 55
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "处理成功",
  "data": {
    "id": 1,
    "status": "RESOLVED",
    "handleTime": "2026-03-30 11:00:00",
    "handleRemark": "已补货 50 个"
  }
}
```

### 4.3 获取预警统计

**接口**: `GET /consumable/warnings/stats`

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "totalWarnings": 10,
    "pendingCount": 5,
    "processingCount": 3,
    "resolvedCount": 2,
    "highLevelCount": 3,
    "mediumLevelCount": 4,
    "lowLevelCount": 3
  }
}
```

---

## 错误码说明

| 错误码 | 说明 |
|--------|------|
| 200 | 成功 |
| 400 | 请求参数错误 |
| 401 | 未授权，请先登录 |
| 403 | 禁止访问，权限不足 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

## 注意事项

1. **时间格式**: 所有日期时间参数均使用 `yyyy-MM-dd` 或 `yyyy-MM-dd HH:mm:ss` 格式
2. **分页参数**: 默认页码为 1，默认每页大小为 10
3. **权限控制**: 部分接口需要管理员权限
4. **并发限制**: 同一用户每秒最多请求 10 次
5. **Token 有效期**: JWT Token 有效期为 2 小时

---

**文档版本**: v1.0  
**更新时间**: 2026-03-30  
**联系人**: deqi1
