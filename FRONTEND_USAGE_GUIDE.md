# 前端使用说明

## 设备报修管理

### 功能说明
设备报修模块已实现完整的业务闭环，包括申请、审核、维修记录、完成等阶段。

### 使用流程

#### 1. 提交报修申请（学生/教师）
1. 进入"设备报修"页面
2. 点击"新增报修"按钮
3. 填写报修信息：
   - 选择设备
   - 故障描述（必填）
   - 紧急程度（普通/紧急/非常紧急）
   - 联系人和联系方式
4. 提交后状态为"待处理"

#### 2. 审核报修申请（管理员）
1. 在报修列表中查看"待处理"状态的工单
2. 点击"审核"按钮
3. 选择审核结果：
   - 通过：工单状态变为"处理中"
   - 驳回：工单状态变为"已驳回"，需填写驳回原因
4. 提交审核

#### 3. 录入维修记录（维修人员）
1. 在报修列表中查看"处理中"状态的工单
2. 点击"维修记录"按钮
3. 填写维修信息：
   - 维修内容（必填）
   - 维修人员
   - 更换的耗材
   - 维修结果
4. 保存维修记录

#### 4. 完成维修工单（维修人员/管理员）
1. 在报修列表中查看"处理中"状态的工单
2. 点击"完成"按钮
3. 确认完成操作
4. 工单状态变为"已完成"，设备状态自动恢复为"可用"

### 状态流转图
```
待处理 → 审核通过 → 处理中 → 完成 → 已完成
        ↓
      审核驳回 → 已驳回
```

## 维护管理

### 功能说明
维护管理模块包含四个子模块：维护计划、维护记录、维护提醒、库存预警。

### 使用流程

#### 1. 维护计划管理
1. 进入"维护管理" > "维护计划"页面
2. 点击"新增计划"按钮
3. 填写计划信息：
   - 选择设备
   - 维护类型（定期维护/临时维护）
   - 维护周期（每月/每季度/每年）
   - 计划日期
   - 维护内容
   - 维护人员
4. 保存计划，状态为"待维护"

#### 2. 维护记录录入
1. 进入"维护管理" > "维护记录"页面
2. 点击"新增记录"按钮
3. 填写维护信息：
   - 选择设备
   - 维护时间
   - 维护人员
   - 维护内容
   - 维护结果
   - 更换配件记录
   - 上传现场照片（可选）
4. 保存记录

#### 3. 维护提醒查看
1. 进入"维护管理" > "维护提醒"页面
2. 查看即将到期的维护计划
3. 系统会提前 7 天发送提醒通知

#### 4. 库存预警处理
1. 进入"维护管理" > "库存预警"页面
2. 查看库存低于阈值的耗材列表
3. 对预警记录进行处理：
   - 标记为"已处理"
   - 补充库存后预警自动解除

### 定时任务说明
系统每天凌晨 2 点执行以下任务：
1. 检查耗材库存，自动生成预警记录
2. 检查即将到期的维护计划，发送提醒通知
3. 检查超期未完成的维护计划，生成警告日志

## API 调用说明

### 设备报修 API
```javascript
import { listRepairs, auditRepair, addMaintenanceRecord, completeRepair } from '@/api/equipment-repair'

// 获取报修列表
listRepairs(queryParams)

// 审核报修申请
auditRepair(id, { auditStatus, auditRemark })

// 录入维修记录
addMaintenanceRecord(id, { maintenanceContent, maintenancePersonnel, consumablesUsed, maintenanceResult })

// 完成维修工单
completeRepair(id)
```

### 维护管理 API
```javascript
import { 
  listMaintenancePlans, 
  createMaintenancePlan,
  listMaintenanceRecords,
  createMaintenanceRecord,
  getReminders,
  getWarnings,
  handleWarning
} from '@/api/maintenanceManage'

// 获取维护计划列表
listMaintenancePlans(queryParams)

// 创建维护计划
createMaintenancePlan(planData)

// 获取维护记录列表
listMaintenanceRecords(queryParams)

// 创建维护记录
createMaintenanceRecord(recordData)

// 获取维护提醒列表
getReminders()

// 获取库存预警列表
getWarnings(queryParams)

// 处理预警记录
handleWarning(id, status)
```

## 注意事项

1. **权限控制**：不同角色有不同的操作权限
   - 学生/教师：只能提交报修申请
   - 维修人员：可以录入维修记录、完成工单
   - 管理员：可以审核报修申请、查看所有记录

2. **状态管理**：工单状态一旦流转到下一阶段，不能回退

3. **数据完整性**：所有必填字段必须填写完整才能提交

4. **定时任务**：确保服务器定时任务正常运行，否则会影响预警和提醒功能

5. **照片上传**：维护记录支持上传现场照片，建议上传清晰的现场照片以便后续追溯
