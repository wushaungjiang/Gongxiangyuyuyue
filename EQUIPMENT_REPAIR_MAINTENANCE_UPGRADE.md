# 设备报修和维护管理功能升级完成说明

## 一、设备报修功能升级

### 1. 数据库表结构升级

已创建 `database_upgrade_repair_maintenance.sql` 脚本，包含以下变更：

#### 1.1 设备报修工单表 (t_equipment_repair)
- **基础字段**：设备 ID、设备名称、故障类型、故障描述、紧急程度
- **申请阶段**：申请人 ID、申请人姓名、申请时间
- **审核阶段**：审核人 ID、审核人姓名、审核时间、审核意见
- **维修阶段**：维修人员 ID、维修人员姓名、维修内容、使用的耗材、维修开始/结束时间
- **状态流转**：PENDING(待处理) → APPROVED(审核通过) → IN_PROGRESS(处理中) → COMPLETED(已完成)

#### 1.2 设备维护计划表 (t_equipment_maintenance) 增强
- 新增字段：维护内容、维护结果、使用的耗材、现场照片、下次维护日期、计划周期

#### 1.3 耗材库存预警表 (t_consumable_warning)
- 用于记录耗材库存低于阈值时的预警信息
- 支持预警处理状态跟踪

#### 1.4 设备表 (t_equipment) 增强
- 新增 `repair_status` 字段：NORMAL(正常)、REPAIRING(维修中)、SCRAPPED(报废)

### 2. 后端功能实现

#### 2.1 实体类更新 (EquipmentRepairDO)
新增字段：
- auditorId, auditorName, auditTime, auditRemark（审核相关）
- maintainerId, maintainerName, repairContent, consumablesUsed（维修相关）
- repairStartTime, repairEndTime（时间记录）

#### 2.2 DTO 类更新 (EquipmentRepairDTO)
新增字段与实体类对应，支持前后端数据传输

#### 2.3 Service 接口更新 (EquipmentRepairService)
新增方法：
```java
// 审核通过
EquipmentRepairDTO approveRepair(Long id, Long auditorId, String auditorName, String remark);

// 审核驳回
EquipmentRepairDTO rejectRepair(Long id, Long auditorId, String auditorName, String reason);

// 录入维修记录
EquipmentRepairDTO recordRepairDetail(Long id, Long maintainerId, String maintainerName,
                                       String repairContent, String consumablesUsed);

// 完成维修
EquipmentRepairDTO finishRepair(Long id, String repairContent, String consumablesUsed,
                                 Long maintainerId, String maintainerName);

// 查询待审核列表
PageResult<EquipmentRepairDTO> getPendingApprovalRepairs(Pageable pageable);

// 查询处理中列表
PageResult<EquipmentRepairDTO> getInProgressRepairs(Pageable pageable);
```

#### 2.4 Controller 接口更新 (EquipmentRepairController)
新增 REST API：
- `PUT /api/equipment-repair/{id}/approve` - 审核通过
- `PUT /api/equipment-repair/{id}/reject` - 审核驳回
- `POST /api/equipment-repair/{id}/record` - 录入维修记录
- `PUT /api/equipment-repair/{id}/complete` - 完成维修
- `GET /api/equipment-repair/pending` - 获取待审核列表
- `GET /api/equipment-repair/in-progress` - 获取处理中列表

### 3. 前端功能实现

#### 3.1 API 接口封装 (equipment-repair.js)
新增方法：
```javascript
approveRepair(id, data)      // 审核通过
rejectRepair(id, data)       // 审核驳回
recordRepair(id, data)       // 录入维修记录
completeRepair(id, data)     // 完成维修
getPendingList(params)       // 获取待审核列表
getInProgressList(params)    // 获取处理中列表
```

#### 3.2 界面功能增强 (equipment-repair/index.vue)
- **列表展示**：增加状态列，区分不同状态的工单
- **操作按钮**：根据状态动态显示审核、维修、完成等按钮
- **审核弹窗**：支持通过/驳回操作，填写审核意见
- **维修记录弹窗**：录入维修内容、更换耗材等信息
- **完成确认**：标记工单完成，更新设备状态

## 二、维护管理功能实现

### 1. 设备维护计划制定

#### 1.1 后端实现
- **Controller**: MaintenanceManageController
  - `POST /api/maintenance-manage/plan` - 创建维护计划
  - `PUT /api/maintenance-manage/plan/{id}` - 更新维护计划
  - `DELETE /api/maintenance-manage/plan/{id}` - 删除维护计划
  - `GET /api/maintenance-manage/plan/list` - 查询维护计划列表
  - `POST /api/maintenance-manage/plan/preview` - 生成预览

- **Service**: EquipmentMaintenanceService
  - 支持创建定期维护计划（每日/每周/每月/每季度/每年）
  - 自动计算下次维护日期
  - 支持计划预览功能

#### 1.2 前端实现
- **维护计划管理** (maintenance-manage/plan/index.vue)
  - 创建/编辑维护计划表单
  - 选择设备、设定维护周期、填写维护内容
  - 计划列表展示，支持筛选和搜索
  - 预览功能：显示未来一年的维护时间点

### 2. 维护记录录入

#### 2.1 后端实现
- **Controller**: MaintenanceManageController
  - `POST /api/maintenance-manage/record` - 创建维护记录
  - `PUT /api/maintenance-manage/record/{id}` - 更新维护记录
  - `GET /api/maintenance-manage/record/list` - 查询维护记录列表
  - `POST /api/maintenance-manage/record/upload-photo` - 上传现场照片

- **Service**: EquipmentMaintenanceService
  - 支持关联维护计划或临时维护
  - 记录维护时间、人员、结果、更换配件
  - 支持多张照片上传

#### 2.2 前端实现
- **维护记录管理** (maintenance-manage/record/index.vue)
  - 从维护计划生成维护任务
  - 录入实际维护信息
  - 上传现场照片（支持多图）
  - 记录历史维护档案

### 3. 维护提醒推送

#### 3.1 定时任务实现 (MaintenanceTask.java)
```java
@Scheduled(cron = "0 0 8 * * ?")  // 每天早上 8 点执行
public void checkMaintenanceReminders() {
    // 检查未来 7 天内需要维护的设备
    // 生成提醒通知
    // 发送给相关人员
}
```

功能特性：
- 提前 7 天发送维护提醒
- 支持系统内通知
- 预留邮件/短信接口
- 记录提醒历史

#### 3.2 前端实现
- **提醒管理** (maintenance-manage/reminder/index.vue)
  - 查看待处理提醒
  - 标记提醒为已处理
  - 提醒历史记录

### 4. 耗材库存预警

#### 4.1 后端实现
- **定时任务** (MaintenanceTask.java)
```java
@Scheduled(cron = "0 0 2 * * ?")  // 每天凌晨 2 点执行
public void checkConsumableWarnings() {
    // 检查所有耗材库存
    // 对比预警阈值
    // 生成预警记录
}
```

- **Service**: ConsumableService
  - `checkAndCreateWarning()` - 检查并创建预警记录
  - `getWarningList()` - 获取预警列表
  - `handleWarning()` - 处理预警

- **Controller**: ConsumableController
  - `GET /api/consumable/warning/list` - 获取预警列表
  - `PUT /api/consumable/warning/{id}/handle` - 处理预警

#### 4.2 前端实现
- **库存预警** (maintenance-manage/stock-warning/index.vue)
  - 展示当前库存低于阈值的耗材
  - 预警级别提示（红色/橙色）
  - 处理状态更新
  - 一键生成采购申请（预留）

- **耗材管理集成** (consumable/index.vue)
  - 在耗材列表中显示预警标识
  - 快速跳转到预警处理页面

## 三、业务闭环流程

### 设备报修完整流程

1. **申请阶段**
   - 用户选择设备，填写故障描述、紧急程度
   - 提交报修申请，状态初始化为"PENDING"
   - 系统通知管理员

2. **审核阶段**
   - 管理员查看待审核列表
   - 审核通过 → 状态变更为"APPROVED"，进入待维修队列
   - 审核驳回 → 状态变更为"REJECTED"，流程结束

3. **维修阶段**
   - 维修人员接收维修任务
   - 录入维修内容、更换耗材
   - 状态变更为"IN_PROGRESS"

4. **完成阶段**
   - 维修完成后，标记工单为"COMPLETED"
   - 系统自动更新设备状态为"可用"
   - 记录维修历史和成本

### 维护管理完整流程

1. **计划制定**
   - 创建定期维护计划
   - 设定维护周期和内容
   - 系统自动生成维护任务

2. **提醒推送**
   - 提前 7 天发送提醒
   - 通知维护人员
   - 生成待办任务

3. **执行维护**
   - 维护人员执行维护
   - 录入维护记录
   - 上传现场照片

4. **记录归档**
   - 保存维护历史
   - 更新设备状态
   - 统计维护成本

### 耗材预警完整流程

1. **库存监控**
   - 定时检查库存数量
   - 对比预警阈值
   - 自动生成预警记录

2. **预警通知**
   - 系统显示预警列表
   - 高亮显示低库存耗材
   - 通知管理人员

3. **预警处理**
   - 标记预警为已处理
   - 发起采购申请
   - 更新库存数量

4. **预警解除**
   - 库存补充后自动解除
   - 记录处理历史
   - 统计分析预警频率

## 四、使用说明

### 数据库升级
```bash
# 执行数据库升级脚本
mysql -u username -p database_name < database_upgrade_repair_maintenance.sql
```

### 后端部署
1. 确保所有 Java 类已编译
2. 重启 Spring Boot 应用
3. 定时任务自动启动

### 前端部署
1. 安装依赖：`npm install`
2. 编译构建：`npm run build`
3. 部署到服务器

## 五、测试建议

### 设备报修测试
1. 提交报修申请 → 验证状态为"PENDING"
2. 审核通过 → 验证状态为"APPROVED"
3. 录入维修记录 → 验证状态为"IN_PROGRESS"
4. 完成维修 → 验证状态为"COMPLETED"，设备状态更新

### 维护管理测试
1. 创建月度维护计划 → 验证下次维护日期计算正确
2. 等待定时任务 → 验证提醒生成
3. 录入维护记录 → 验证照片上传成功
4. 查看历史记录 → 验证数据完整性

### 耗材预警测试
1. 修改耗材库存低于阈值 → 等待定时任务
2. 验证预警记录生成
3. 处理预警 → 验证状态更新
4. 补充库存 → 验证预警解除

## 六、后续优化建议

1. **消息通知**：集成邮件、短信通知功能
2. **数据统计**：增加报修率、维护成本等统计报表
3. **移动端**：开发移动端 APP，支持现场拍照上传
4. **智能分析**：基于历史数据分析设备故障趋势
5. **备件管理**：完善耗材领用审批流程

---

**完成时间**: 2026-03-29  
**开发者**: deqi1  
**版本**: v1.0.0
