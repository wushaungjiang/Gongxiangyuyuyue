# 功能增强模块 - 前端开发指南

## 概述

本文档为前端开发人员提供详细的功能说明、页面设计建议和组件实现指南。

## 技术栈要求

- **框架**: Vue.js 3.x（与现有项目保持一致）
- **UI 库**: Element Plus
- **图表库**: ECharts
- **HTTP 客户端**: Axios
- **状态管理**: Pinia（或 Vuex）

## 目录结构建议

```
src/
├── views/
│   ├── maintenance/              # 维护管理模块
│   │   ├── plan-manage.vue       # 维护计划管理
│   │   ├── record-manage.vue     # 维护记录管理
│   │   └── warning-list.vue      # 耗材预警列表
│   ├── statistics/               # 数据统计模块
│   │   ├── usage-analysis.vue    # 资源使用率分析
│   │   ├── success-rate.vue      # 预约成功率统计
│   │   ├── equipment-damage.vue  # 设备损耗可视化
│   │   └── report-export.vue     # 报表导出
│   └── notification/             # 消息通知模块
│       ├── notification-center.vue  # 消息通知中心
│       └── notification-list.vue    # 通知列表
├── components/
│   ├── maintenance/
│   │   ├── PlanForm.vue          # 计划表单组件
│   │   ├── RecordForm.vue        # 记录表单组件
│   │   └── WarningCard.vue       # 预警卡片组件
│   ├── statistics/
│   │   ├── UsageChart.vue        # 使用率图表
│   │   ├── SuccessRateChart.vue  # 成功率图表
│   │   └── DamageTrendChart.vue  # 损耗趋势图
│   └── notification/
│       ├── NotificationItem.vue  # 通知项组件
│       └── UnreadBadge.vue       # 未读标记组件
├── api/
│   ├── maintenance.js            # 维护管理 API
│   ├── statistics.js             # 统计 API
│   └── notification.js           # 通知 API
└── stores/
    ├── maintenance.js            # 维护管理状态
    ├── statistics.js             # 统计状态
    └── notification.js           # 通知状态
```

---

## 一、维护管理模块

### 1.1 维护计划管理页面

**路由**: `/maintenance/plan-manage`

**功能需求**:
1. 维护计划列表展示（表格）
2. 搜索筛选（设备 ID、状态、日期范围）
3. 创建维护计划（弹窗表单）
4. 编辑维护计划（弹窗表单）
5. 删除维护计划（确认对话框）
6. 查看计划详情（抽屉或弹窗）

**页面布局**:
```vue
<template>
  <div class="plan-manage">
    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="设备 ID">
          <el-input v-model="searchForm.equipmentId" placeholder="请输入设备 ID" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态">
            <el-option label="待执行" value="PENDING" />
            <el-option label="进行中" value="IN_PROGRESS" />
            <el-option label="已完成" value="COMPLETED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
        </el-form-item>
        <el-form-item label="计划日期">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 操作栏 -->
    <el-card class="toolbar-card">
      <el-button type="primary" @click="handleCreate">新增计划</el-button>
      <el-button type="success" @click="handleExport">导出</el-button>
    </el-card>

    <!-- 表格 -->
    <el-card class="table-card">
      <el-table :data="tableData" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="equipmentName" label="设备名称" />
        <el-table-column prop="planName" label="计划名称" />
        <el-table-column prop="planDate" label="计划日期" />
        <el-table-column prop="maintenanceType" label="维护类型">
          <template #default="{ row }">
            <el-tag :type="getMaintenanceTypeTag(row.maintenanceType)">
              {{ getMaintenanceTypeText(row.maintenanceType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="maintainerName" label="维护人员" />
        <el-table-column label="操作" width="250">
          <template #default="{ row }">
            <el-button size="small" @click="handleView(row)">详情</el-button>
            <el-button size="small" type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <PlanForm
      v-model:visible="formVisible"
      :form-data="formData"
      @submit="handleSubmit"
    />
  </div>
</template>
```

**API 调用示例**:
```javascript
// src/api/maintenance.js
import request from '@/utils/request'

export function getPlanList(params) {
  return request({
    url: '/api/maintenance-manage/plan/list',
    method: 'get',
    params
  })
}

export function createPlan(data) {
  return request({
    url: '/api/maintenance-manage/plan',
    method: 'post',
    data
  })
}

export function updatePlan(id, data) {
  return request({
    url: `/api/maintenance-manage/plan/${id}`,
    method: 'put',
    data
  })
}

export function deletePlan(id) {
  return request({
    url: `/api/maintenance-manage/plan/${id}`,
    method: 'delete'
  })
}
```

### 1.2 维护记录管理页面

**路由**: `/maintenance/record-manage`

**功能需求**:
1. 维护记录列表展示
2. 搜索筛选（设备、维护人员、日期范围）
3. 创建维护记录（关联维护计划）
4. 查看记录详情
5. 更新维护记录

**关键组件**:
```vue
<!-- RecordForm.vue -->
<template>
  <el-dialog
    v-model="visible"
    :title="isEdit ? '编辑维护记录' : '创建维护记录'"
    width="600px"
  >
    <el-form ref="formRef" :model="formData" :rules="rules" label-width="120px">
      <el-form-item label="维护计划" prop="planId">
        <el-select
          v-model="formData.planId"
          placeholder="请选择维护计划"
          filterable
          style="width: 100%"
        >
          <el-option
            v-for="plan in planOptions"
            :key="plan.id"
            :label="plan.planName"
            :value="plan.id"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="维护内容" prop="maintenanceContent">
        <el-input
          v-model="formData.maintenanceContent"
          type="textarea"
          :rows="3"
          placeholder="请填写维护内容"
        />
      </el-form-item>

      <el-form-item label="更换配件" prop="replacedParts">
        <el-input
          v-model="formData.replacedParts"
          placeholder="请填写更换的配件，多个用逗号分隔"
        />
      </el-form-item>

      <el-form-item label="维护结果" prop="maintenanceResult">
        <el-radio-group v-model="formData.maintenanceResult">
          <el-radio label="NORMAL">正常</el-radio>
          <el-radio label="ABNORMAL">异常</el-radio>
          <el-radio label="NEED_REPAIR">需要维修</el-radio>
        </el-radio-group>
      </el-form-item>

      <el-form-item label="开始时间" prop="startTime">
        <el-date-picker
          v-model="formData.startTime"
          type="datetime"
          placeholder="选择开始时间"
          style="width: 100%"
        />
      </el-form-item>

      <el-form-item label="结束时间" prop="endTime">
        <el-date-picker
          v-model="formData.endTime"
          type="datetime"
          placeholder="选择结束时间"
          style="width: 100%"
        />
      </el-form-item>

      <el-form-item label="备注" prop="remark">
        <el-input
          v-model="formData.remark"
          type="textarea"
          :rows="2"
          placeholder="请填写备注信息"
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" @click="handleSubmit">确定</el-button>
    </template>
  </el-dialog>
</template>
```

### 1.3 耗材预警列表页面

**路由**: `/maintenance/warning-list`

**功能需求**:
1. 预警列表展示（卡片式或表格）
2. 预警级别标识（高/中/低）
3. 处理预警（标记已补货）
4. 预警统计概览

**页面设计**:
```vue
<template>
  <div class="warning-list">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-statistic title="总预警数" :value="stats.totalWarnings" />
      </el-col>
      <el-col :span="6">
        <el-statistic title="待处理" :value="stats.pendingCount">
          <template #suffix>
            <el-tag type="warning">待处理</el-tag>
          </template>
        </el-statistic>
      </el-col>
      <el-col :span="6">
        <el-statistic title="处理中" :value="stats.processingCount">
          <template #suffix>
            <el-tag type="primary">处理中</el-tag>
          </template>
        </el-statistic>
      </el-col>
      <el-col :span="6">
        <el-statistic title="已解决" :value="stats.resolvedCount">
          <template #suffix>
            <el-tag type="success">已解决</el-tag>
          </template>
        </el-statistic>
      </el-col>
    </el-row>

    <!-- 预警列表 -->
    <el-row :gutter="20" class="warning-cards">
      <el-col
        v-for="warning in warnings"
        :key="warning.id"
        :span="8"
        :xs="24"
      >
        <WarningCard
          :warning="warning"
          @handle="handleProcess"
        />
      </el-col>
    </el-row>
  </div>
</template>
```

---

## 二、数据统计模块

### 2.1 资源使用率分析页面

**路由**: `/statistics/usage-analysis`

**功能需求**:
1. 统计维度选择（场地/设备/耗材）
2. 时间范围选择
3. 使用率趋势图（折线图）
4. 同比/环比数据展示
5. Top 资源排行榜
6. 数据表格展示

**图表实现**:
```vue
<template>
  <div class="usage-analysis">
    <!-- 筛选条件 -->
    <el-card class="filter-card">
      <el-form :inline="true" :model="filterForm">
        <el-form-item label="资源类型">
          <el-radio-group v-model="filterForm.resourceType">
            <el-radio-button label="VENUE">场地</el-radio-button>
            <el-radio-button label="EQUIPMENT">设备</el-radio-button>
            <el-radio-button label="CONSUMABLE">耗材</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="统计维度">
          <el-select v-model="filterForm.dimension">
            <el-option label="按天" value="DAY" />
            <el-option label="按周" value="WEEK" />
            <el-option label="按月" value="MONTH" />
          </el-select>
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="filterForm.dateRange"
            type="daterange"
            range-separator="至"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
          <el-button @click="handleExport">导出报表</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 统计概览 -->
    <el-row :gutter="20" class="overview-row">
      <el-col :span="6">
        <el-statistic title="平均使用率" :value="data.averageUsageRate">
          <template #suffix>%</template>
        </el-statistic>
      </el-col>
      <el-col :span="6">
        <el-statistic title="峰值使用率" :value="data.peakUsageRate">
          <template #suffix>%</template>
        </el-statistic>
      </el-col>
      <el-col :span="6">
        <el-statistic title="同比增长" :value="data.yearOverYear.growthRate">
          <template #prefix>
            <span :class="data.yearOverYear.trend === 'UP' ? 'text-up' : 'text-down'">
              {{ data.yearOverYear.trend === 'UP' ? '↑' : '↓' }}
            </span>
          </template>
          <template #suffix>%</template>
        </el-statistic>
      </el-col>
      <el-col :span="6">
        <el-statistic title="环比增长" :value="data.monthOverMonth.growthRate">
          <template #prefix>
            <span :class="data.monthOverMonth.trend === 'UP' ? 'text-up' : 'text-down'">
              {{ data.monthOverMonth.trend === 'UP' ? '↑' : '↓' }}
            </span>
          </template>
          <template #suffix>%</template>
        </el-statistic>
      </el-col>
    </el-row>

    <!-- 使用率趋势图 -->
    <el-card class="chart-card">
      <div ref="trendChartRef" style="height: 400px"></div>
    </el-card>

    <!-- Top 资源 -->
    <el-card class="top-card">
      <template #header>
        <span>Top 10 资源使用率</span>
      </template>
      <el-table :data="data.topResources" stripe>
        <el-table-column type="index" label="排名" width="60" />
        <el-table-column prop="resourceName" label="资源名称" />
        <el-table-column prop="usageRate" label="使用率">
          <template #default="{ row }">
            <el-progress :percentage="row.usageRate" :color="getProgressColor(row.usageRate)" />
          </template>
        </el-table-column>
        <el-table-column prop="usageCount" label="使用次数" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import * as echarts from 'echarts'
import { onMounted, ref, watch } from 'vue'
import { getResourceUsageAnalysis } from '@/api/statistics'

const trendChartRef = ref(null)
let trendChart = null

const initChart = () => {
  if (!trendChartRef.value) return
  trendChart = echarts.init(trendChartRef.value)
  
  const option = {
    title: { text: '资源使用率趋势' },
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      data: []
    },
    yAxis: {
      type: 'value',
      axisLabel: { formatter: '{value}%' }
    },
    series: [{
      name: '使用率',
      type: 'line',
      smooth: true,
      data: [],
      areaStyle: {}
    }]
  }
  
  trendChart.setOption(option)
}

onMounted(() => {
  initChart()
  window.addEventListener('resize', () => trendChart?.resize())
})
</script>
```

### 2.2 预约成功率统计页面

**路由**: `/statistics/success-rate`

**功能需求**:
1. 时间段选择
2. 总体成功率展示（仪表盘）
3. 按资源类型统计（饼图）
4. 按院系统计（柱状图）
5. 成功率趋势（折线图）

### 2.3 设备损耗可视化页面

**路由**: `/statistics/equipment-damage`

**功能需求**:
1. 设备损耗概览（卡片）
2. 损耗趋势图（折线图）
3. 设备类型损耗对比（柱状图）
4. 高损耗设备列表（表格）
5. 设备状态分布（饼图）

---

## 三、消息通知模块

### 3.1 消息通知中心页面

**路由**: `/notification/center`

**功能需求**:
1. 未读数量角标显示
2. 通知分类标签页（全部/预警/提醒/审批/公告）
3. 通知列表（无限滚动或分页）
4. 通知详情展示
5. 标记已读/全部已读
6. 删除通知
7. 实时推送（WebSocket）

**页面实现**:
```vue
<template>
  <div class="notification-center">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>消息通知中心</span>
          <el-button type="primary" size="small" @click="handleReadAll">
            全部已读
          </el-button>
        </div>
      </template>

      <!-- 分类标签 -->
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="全部" name="ALL">
          <template #label>
            <span>全部 ({{ stats.totalCount }})</span>
          </template>
        </el-tab-pane>
        <el-tab-pane label="预警" name="WARNING">
          <template #label>
            <el-badge :value="stats.warningCount" :hidden="stats.warningCount === 0">
              <span>预警</span>
            </el-badge>
          </template>
        </el-tab-pane>
        <el-tab-pane label="提醒" name="REMINDER">
          <template #label>
            <el-badge :value="stats.reminderCount" :hidden="stats.reminderCount === 0">
              <span>提醒</span>
            </el-badge>
          </template>
        </el-tab-pane>
        <el-tab-pane label="审批" name="APPROVAL">
          <template #label>
            <el-badge :value="stats.approvalCount" :hidden="stats.approvalCount === 0">
              <span>审批</span>
            </el-badge>
          </template>
        </el-tab-pane>
        <el-tab-pane label="公告" name="ANNOUNCEMENT">
          <template #label>
            <el-badge :value="stats.announcementCount" :hidden="stats.announcementCount === 0">
              <span>公告</span>
            </el-badge>
          </template>
        </el-tab-pane>
      </el-tabs>

      <!-- 通知列表 -->
      <div class="notification-list" v-loading="loading">
        <NotificationItem
          v-for="item in notifications"
          :key="item.id"
          :notification="item"
          @read="handleRead"
          @delete="handleDelete"
        />

        <!-- 加载更多 -->
        <div class="load-more" v-if="hasMore">
          <el-button @click="handleLoadMore" :loading="loadingMore">
            加载更多
          </el-button>
        </div>

        <!-- 空状态 -->
        <el-empty v-if="notifications.length === 0 && !loading" description="暂无通知" />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getMyNotifications, markAsRead, markAllAsRead, deleteNotification } from '@/api/notification'

const activeTab = ref('ALL')
const notifications = ref([])
const loading = ref(false)
const loadingMore = ref(false)
const hasMore = ref(true)
const pagination = ref({ page: 1, size: 20 })
const stats = ref({ totalCount: 0, warningCount: 0, reminderCount: 0, approvalCount: 0, announcementCount: 0 })

const loadNotifications = async (isLoadMore = false) => {
  if (isLoadMore) {
    loadingMore.value = true
  } else {
    loading.value = true
    pagination.value.page = 1
  }

  try {
    const res = await getMyNotifications({
      type: activeTab.value === 'ALL' ? undefined : activeTab.value,
      page: pagination.value.page,
      size: pagination.value.size
    })

    if (isLoadMore) {
      notifications.value = [...notifications.value, ...res.data.records]
    } else {
      notifications.value = res.data.records
    }

    hasMore.value = res.data.current < res.data.pages
  } finally {
    loading.value = false
    loadingMore.value = false
  }
}

const handleRead = async (id) => {
  await markAsRead(id)
  await loadNotifications()
  await loadStats()
}

const handleReadAll = async () => {
  await markAllAsRead()
  await loadNotifications()
  await loadStats()
}

const handleDelete = async (id) => {
  await deleteNotification(id)
  await loadNotifications()
}

onMounted(() => {
  loadNotifications()
  loadStats()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.notification-list {
  max-height: 600px;
  overflow-y: auto;
}

.load-more {
  text-align: center;
  padding: 20px;
}
</style>
```

### 3.2 通知项组件

```vue
<!-- NotificationItem.vue -->
<template>
  <div class="notification-item" :class="{ unread: !notification.isRead }">
    <div class="notification-icon">
      <el-icon v-if="notification.notificationType === 'WARNING'"><Warning /></el-icon>
      <el-icon v-else-if="notification.notificationType === 'REMINDER'"><Bell /></el-icon>
      <el-icon v-else-if="notification.notificationType === 'APPROVAL'"><Document /></el-icon>
      <el-icon v-else><Message /></el-icon>
    </div>

    <div class="notification-content">
      <div class="notification-header">
        <span class="notification-title">{{ notification.title }}</span>
        <span class="notification-time">{{ formatTime(notification.sendTime) }}</span>
      </div>
      <div class="notification-body">{{ notification.content }}</div>
      <div class="notification-footer">
        <span class="notification-sender">来自：{{ notification.senderName }}</span>
        <div class="notification-actions">
          <el-button
            v-if="!notification.isRead"
            type="primary"
            link
            size="small"
            @click="$emit('read', notification.id)"
          >
            标记已读
          </el-button>
          <el-button
            type="danger"
            link
            size="small"
            @click="confirmDelete"
          >
            删除
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { defineProps, defineEmits } from 'vue'
import { ElMessageBox } from 'element-plus'
import { Warning, Bell, Document, Message } from '@element-plus/icons-vue'

const props = defineProps({
  notification: {
    type: Object,
    required: true
  }
})

const emit = defineEmits(['read', 'delete'])

const confirmDelete = () => {
  ElMessageBox.confirm('确定要删除这条通知吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    emit('delete', props.notification.id)
  })
}

const formatTime = (time) => {
  // 实现时间格式化逻辑
  return time
}
</script>

<style scoped>
.notification-item {
  display: flex;
  padding: 15px;
  border-bottom: 1px solid #eee;
  transition: background-color 0.3s;
}

.notification-item:hover {
  background-color: #f5f7fa;
}

.notification-item.unread {
  background-color: #ecf5ff;
}

.notification-icon {
  font-size: 24px;
  margin-right: 15px;
  color: #409eff;
}

.notification-content {
  flex: 1;
}

.notification-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.notification-title {
  font-weight: bold;
  font-size: 15px;
}

.notification-time {
  color: #999;
  font-size: 12px;
}

.notification-body {
  color: #666;
  margin-bottom: 8px;
  line-height: 1.5;
}

.notification-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.notification-sender {
  color: #999;
  font-size: 12px;
}

.notification-actions {
  display: flex;
  gap: 10px;
}
</style>
```

---

## 四、状态管理（Pinia）

### 4.1 通知状态管理

```javascript
// src/stores/notification.js
import { defineStore } from 'pinia'
import { getUnreadCount } from '@/api/notification'

export const useNotificationStore = defineStore('notification', {
  state: () => ({
    unreadCount: 0,
    lastCheckTime: null
  }),

  getters: {
    hasUnread: (state) => state.unreadCount > 0
  },

  actions: {
    async fetchUnreadCount() {
      try {
        const res = await getUnreadCount()
        this.unreadCount = res.data.totalCount
        this.lastCheckTime = new Date()
      } catch (error) {
        console.error('获取未读数量失败:', error)
      }
    },

    resetUnreadCount() {
      this.unreadCount = 0
    },

    incrementUnreadCount() {
      this.unreadCount++
    }
  }
})
```

---

## 五、WebSocket 实时推送

```javascript
// src/utils/websocket.js
import { useNotificationStore } from '@/stores/notification'

class WebSocketClient {
  constructor() {
    this.ws = null
    this.reconnectTimer = null
    this.heartbeatTimer = null
  }

  connect(token) {
    const wsUrl = `ws://localhost:8080/ws?token=${token}`
    this.ws = new WebSocket(wsUrl)

    this.ws.onopen = () => {
      console.log('WebSocket 连接成功')
      this.startHeartbeat()
    }

    this.ws.onmessage = (event) => {
      const data = JSON.parse(event.data)
      this.handleMessage(data)
    }

    this.ws.onclose = () => {
      console.log('WebSocket 连接关闭')
      this.reconnect()
    }

    this.ws.onerror = (error) => {
      console.error('WebSocket 错误:', error)
    }
  }

  handleMessage(data) {
    if (data.type === 'NOTIFICATION') {
      const store = useNotificationStore()
      store.incrementUnreadCount()
      // 显示浏览器通知
      this.showBrowserNotification(data.payload)
    }
  }

  showBrowserNotification(payload) {
    if ('Notification' in window && Notification.permission === 'granted') {
      new Notification(payload.title, {
        body: payload.content,
        icon: '/favicon.ico'
      })
    }
  }

  startHeartbeat() {
    this.heartbeatTimer = setInterval(() => {
      if (this.ws.readyState === WebSocket.OPEN) {
        this.ws.send(JSON.stringify({ type: 'PING' }))
      }
    }, 30000)
  }

  reconnect() {
    if (this.reconnectTimer) return
    this.reconnectTimer = setTimeout(() => {
      console.log('尝试重新连接...')
      this.connect(localStorage.getItem('token'))
      this.reconnectTimer = null
    }, 5000)
  }

  disconnect() {
    if (this.heartbeatTimer) {
      clearInterval(this.heartbeatTimer)
    }
    if (this.reconnectTimer) {
      clearTimeout(this.reconnectTimer)
    }
    if (this.ws) {
      this.ws.close()
    }
  }
}

export default new WebSocketClient()
```

---

## 六、开发注意事项

### 6.1 权限控制

```javascript
// 路由守卫示例
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const role = localStorage.getItem('role')

  if (to.meta.requiresAuth && !token) {
    next('/login')
    return
  }

  if (to.meta.requiresAdmin && role !== 'ADMIN') {
    next('/403')
    return
  }

  next()
})
```

### 6.2 错误处理

```javascript
// Axios 拦截器
axios.interceptors.response.use(
  response => response,
  error => {
    if (error.response) {
      switch (error.response.status) {
        case 401:
          // 未授权，跳转登录
          break
        case 403:
          ElMessage.error('权限不足')
          break
        case 404:
          ElMessage.error('资源不存在')
          break
        case 500:
          ElMessage.error('服务器错误')
          break
      }
    }
    return Promise.reject(error)
  }
)
```

### 6.3 性能优化

1. **列表虚拟滚动**: 对于大量通知列表，使用虚拟滚动
2. **防抖节流**: 搜索框输入使用防抖
3. **图片懒加载**: 如有图片，使用懒加载
4. **组件懒加载**: 路由级别代码分割
5. **缓存策略**: 统计数据适当缓存

---

## 七、测试建议

### 7.1 单元测试

```javascript
// __tests__/notification.test.js
import { describe, it, expect, vi } from 'vitest'
import { mount } from '@vue/test-utils'
import NotificationItem from '@/components/notification/NotificationItem.vue'

describe('NotificationItem', () => {
  it('renders notification correctly', () => {
    const notification = {
      id: 1,
      title: '测试通知',
      content: '测试内容',
      isRead: false
    }
    
    const wrapper = mount(NotificationItem, {
      props: { notification }
    })

    expect(wrapper.text()).toContain('测试通知')
    expect(wrapper.classes()).toContain('unread')
  })
})
```

### 7.2 E2E 测试

使用 Cypress 或 Playwright 进行端到端测试

---

## 八、部署注意事项

1. **环境变量**: 配置 API 基础 URL
2. **跨域处理**: 开发环境配置代理
3. **静态资源**: 配置 CDN（可选）
4. **打包优化**: 启用 gzip 压缩
5. **Source Map**: 生产环境禁用

---

**文档版本**: v1.0  
**更新时间**: 2026-03-30  
**联系人**: deqi1
