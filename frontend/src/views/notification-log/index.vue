<template>
  <div class="notification-log-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>通知日志管理</span>
          <el-button type="primary" @click="handleRefresh">刷新</el-button>
        </div>
      </template>

      <!-- 搜索栏 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="通知类型">
          <el-select v-model="searchForm.type" placeholder="全部" clearable style="width: 150px">
            <el-option label="库存预警" value="STOCK_WARNING" />
            <el-option label="预约提醒" value="RESERVATION_REMINDER" />
            <el-option label="审核结果" value="APPROVAL_RESULT" />
            <el-option label="设备维护" value="MAINTENANCE_REMINDER" />
            <el-option label="系统通知" value="SYSTEM" />
          </el-select>
        </el-form-item>
        <el-form-item label="通知渠道">
          <el-select v-model="searchForm.channel" placeholder="全部" clearable style="width: 120px">
            <el-option label="站内通知" value="IN_APP" />
            <el-option label="邮件" value="EMAIL" />
            <el-option label="短信" value="SMS" />
            <el-option label="WebSocket" value="WEBSOCKET" />
          </el-select>
        </el-form-item>
        <el-form-item label="发送状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width: 120px">
            <el-option label="成功" value="SUCCESS" />
            <el-option label="失败" value="FAILED" />
            <el-option label="发送中" value="SENDING" />
          </el-select>
        </el-form-item>
        <el-form-item label="接收人">
          <el-input v-model="searchForm.receiver" placeholder="请输入接收人" style="width: 150px" clearable />
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 240px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 表格 -->
      <el-table :data="tableData" border style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="type" label="通知类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getTypeTag(row.type)">{{ formatType(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="channel" label="通知渠道" width="100">
          <template #default="{ row }">
            <el-tag :type="getChannelTag(row.channel)" size="small">{{ formatChannel(row.channel) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="receiver" label="接收人" width="120" />
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status)">{{ formatStatus(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sendTime" label="发送时间" width="160" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleViewDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="通知详情" width="600px">
      <el-descriptions :column="1" border v-if="currentDetail">
        <el-descriptions-item label="通知 ID">{{ currentDetail.id }}</el-descriptions-item>
        <el-descriptions-item label="通知类型">{{ formatType(currentDetail.type) }}</el-descriptions-item>
        <el-descriptions-item label="通知渠道">{{ formatChannel(currentDetail.channel) }}</el-descriptions-item>
        <el-descriptions-item label="接收人">{{ currentDetail.receiver }}</el-descriptions-item>
        <el-descriptions-item label="标题">{{ currentDetail.title }}</el-descriptions-item>
        <el-descriptions-item label="内容" :span="2">{{ currentDetail.content }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusTag(currentDetail.status)">{{ formatStatus(currentDetail.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="发送时间">{{ currentDetail.sendTime }}</el-descriptions-item>
        <el-descriptions-item label="阅读时间">{{ currentDetail.readTime || '未读' }}</el-descriptions-item>
        <el-descriptions-item label="失败原因" v-if="currentDetail.errorMessage">
          {{ currentDetail.errorMessage }}
        </el-descriptions-item>
        <el-descriptions-item label="重试次数">{{ currentDetail.retryCount || 0 }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getNotificationLogs } from '@/api/notification'

// 数据
const loading = ref(false)
const tableData = ref([])
const detailVisible = ref(false)
const currentDetail = ref(null)

const searchForm = reactive({
  type: '',
  channel: '',
  status: '',
  receiver: ''
})

const dateRange = ref([])

const pagination = reactive({
  page: 1,
  size: 20,
  total: 0
})

// 方法
const loadData = async () => {
  loading.value = true
  try {
    const params = {
      ...searchForm,
      page: pagination.page,
      size: pagination.size
    }
    
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    
    const res = await getNotificationLogs(params)
    if (res.data) {
      tableData.value = res.data.records || []
      pagination.total = res.data.total || 0
    }
  } catch (error) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.page = 1
  loadData()
}

const handleReset = () => {
  searchForm.type = ''
  searchForm.channel = ''
  searchForm.status = ''
  searchForm.receiver = ''
  dateRange.value = []
  pagination.page = 1
  loadData()
}

const handleRefresh = () => {
  loadData()
}

const handleSizeChange = () => {
  loadData()
}

const handlePageChange = () => {
  loadData()
}

const handleViewDetail = (row) => {
  currentDetail.value = row
  detailVisible.value = true
}

const formatType = (type) => {
  const typeMap = {
    'STOCK_WARNING': '库存预警',
    'RESERVATION_REMINDER': '预约提醒',
    'APPROVAL_RESULT': '审核结果',
    'MAINTENANCE_REMINDER': '设备维护',
    'SYSTEM': '系统通知'
  }
  return typeMap[type] || type
}

const getTypeTag = (type) => {
  const tagMap = {
    'STOCK_WARNING': 'warning',
    'RESERVATION_REMINDER': 'info',
    'APPROVAL_RESULT': 'success',
    'MAINTENANCE_REMINDER': 'danger',
    'SYSTEM': ''
  }
  return tagMap[type] || ''
}

const formatChannel = (channel) => {
  const channelMap = {
    'IN_APP': '站内',
    'EMAIL': '邮件',
    'SMS': '短信',
    'WEBSOCKET': '实时推送'
  }
  return channelMap[channel] || channel
}

const getChannelTag = (channel) => {
  const tagMap = {
    'IN_APP': '',
    'EMAIL': 'success',
    'SMS': 'warning',
    'WEBSOCKET': 'danger'
  }
  return tagMap[channel] || ''
}

const formatStatus = (status) => {
  const statusMap = {
    'SUCCESS': '成功',
    'FAILED': '失败',
    'SENDING': '发送中'
  }
  return statusMap[status] || status
}

const getStatusTag = (status) => {
  const tagMap = {
    'SUCCESS': 'success',
    'FAILED': 'danger',
    'SENDING': 'warning'
  }
  return tagMap[status] || ''
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.notification-log-page {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}
</style>
