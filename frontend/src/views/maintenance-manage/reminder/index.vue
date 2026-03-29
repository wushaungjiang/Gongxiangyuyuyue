<template>
  <div class="maintenance-reminder">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>维护提醒推送</span>
          <el-button type="primary" @click="handleSendAll">批量发送提醒</el-button>
        </div>
      </template>
      
      <!-- 搜索表单 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="设备名称">
          <el-input v-model="queryParams.equipmentName" placeholder="请输入设备名称" clearable />
        </el-form-item>
        <el-form-item label="提醒状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
            <el-option label="待发送" value="PENDING" />
            <el-option label="已发送" value="SENT" />
            <el-option label="已确认" value="CONFIRMED" />
          </el-select>
        </el-form-item>
        <el-form-item label="提醒日期">
          <el-date-picker
            v-model="queryParams.reminderDate"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 数据表格 -->
      <el-table :data="tableData" v-loading="loading" border stripe @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="equipmentName" label="设备名称" width="150" />
        <el-table-column prop="planName" label="维护计划" width="150" />
        <el-table-column prop="reminderTime" label="提醒时间" width="160" />
        <el-table-column prop="reminderType" label="提醒方式" width="100">
          <template #default="{ row }">
            {{ getReminderTypeText(row.reminderType) }}
          </template>
        </el-table-column>
        <el-table-column prop="receiverName" label="接收人" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="提醒内容" min-width="200" show-overflow-tooltip />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 'PENDING'" type="primary" link @click="handleSend(row)">发送</el-button>
            <el-button v-if="row.status === 'SENT'" type="success" link @click="handleConfirm(row)">确认</el-button>
            <el-button type="primary" link @click="handleView(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <el-pagination
        v-model:current-page="queryParams.page"
        v-model:page-size="queryParams.size"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </el-card>
    
    <!-- 详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="提醒详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="设备名称">{{ currentDetail.equipmentName }}</el-descriptions-item>
        <el-descriptions-item label="维护计划">{{ currentDetail.planName }}</el-descriptions-item>
        <el-descriptions-item label="提醒时间">{{ currentDetail.reminderTime }}</el-descriptions-item>
        <el-descriptions-item label="提醒方式">{{ getReminderTypeText(currentDetail.reminderType) }}</el-descriptions-item>
        <el-descriptions-item label="接收人">{{ currentDetail.receiverName }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ getStatusText(currentDetail.status) }}</el-descriptions-item>
        <el-descriptions-item label="提醒内容" :span="2">{{ currentDetail.content }}</el-descriptions-item>
        <el-descriptions-item label="发送时间" :span="2">{{ currentDetail.sentTime || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as maintenanceManageApi from '@/api/maintenanceManage'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const selectedRows = ref([])
const detailDialogVisible = ref(false)
const currentDetail = ref({})

const queryParams = reactive({
  page: 1,
  size: 10,
  equipmentName: '',
  status: '',
  reminderDate: null
})

onMounted(() => {
  loadData()
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await api.maintenanceReminder.list(queryParams)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryParams.page = 1
  loadData()
}

const handleReset = () => {
  queryParams.equipmentName = ''
  queryParams.status = ''
  queryParams.reminderDate = null
  handleSearch()
}

const handleSelectionChange = (rows) => {
  selectedRows.value = rows
}

const handleSend = async (row) => {
  try {
    await api.maintenanceReminder.send(row.id)
    ElMessage.success('提醒发送成功')
    loadData()
  } catch (error) {
    ElMessage.error('发送失败')
  }
}

const handleSendAll = async () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请选择要发送的提醒')
    return
  }
  try {
    await ElMessageBox.confirm(`确定要发送选中的 ${selectedRows.value.length} 条提醒吗？`, '提示', {
      type: 'warning'
    })
    const ids = selectedRows.value.map(row => row.id)
    await api.maintenanceReminder.sendBatch(ids)
    ElMessage.success('批量发送成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('批量发送失败')
    }
  }
}

const handleConfirm = async (row) => {
  try {
    await api.maintenanceReminder.confirm(row.id)
    ElMessage.success('确认成功')
    loadData()
  } catch (error) {
    ElMessage.error('确认失败')
  }
}

const handleView = (row) => {
  currentDetail.value = row
  detailDialogVisible.value = true
}

const handleSizeChange = (size) => {
  queryParams.size = size
  loadData()
}

const handleCurrentChange = (page) => {
  queryParams.page = page
  loadData()
}

const getReminderTypeText = (type) => {
  const map = {
    'EMAIL': '邮件',
    'SMS': '短信',
    'SYSTEM': '系统消息',
    'WECHAT': '微信'
  }
  return map[type] || type
}

const getStatusType = (status) => {
  const map = {
    'PENDING': 'warning',
    'SENT': 'primary',
    'CONFIRMED': 'success'
  }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = {
    'PENDING': '待发送',
    'SENT': '已发送',
    'CONFIRMED': '已确认'
  }
  return map[status] || status
}
</script>

<style scoped>
.maintenance-reminder {
  padding: 0;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.search-form {
  margin-bottom: 20px;
}
.el-pagination {
  margin-top: 20px;
  justify-content: flex-end;
}
</style>