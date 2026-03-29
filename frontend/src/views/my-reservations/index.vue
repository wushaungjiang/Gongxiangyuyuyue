<template>
  <div class="my-reservations">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>我的预约</span>
        </div>
      </template>

      <!-- Tab切换 -->
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="全部" name="all" />
        <el-tab-pane label="待审核" name="0" />
        <el-tab-pane label="已通过" name="1" />
        <el-tab-pane label="已驳回" name="2" />
        <el-tab-pane label="已完成" name="4" />
      </el-tabs>

      <!-- 预约类型选择 -->
      <el-radio-group v-model="reservationType" @change="handleTypeChange" class="type-group">
        <el-radio-button value="all">全部类型</el-radio-button>
        <el-radio-button value="lab">场地预约</el-radio-button>
        <el-radio-button value="equipment">设备预约</el-radio-button>
        <el-radio-button value="consumable">耗材预约</el-radio-button>
      </el-radio-group>

      <!-- 预约列表 -->
      <el-table :data="reservationList" v-loading="loading" border stripe class="reservation-table">
        <el-table-column prop="resourceName" label="资源名称" min-width="150">
          <template #default="{ row }">
            <div>
              <el-tag :type="getTypeTag(row.reservationType)" size="small" class="type-tag">
                {{ getTypeName(row.reservationType) }}
              </el-tag>
              {{ row.resourceName }}
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="reservationTime" label="预约时间" width="280">
          <template #default="{ row }">
            <div v-if="row.reservationType === 'consumable'">
              预计使用: {{ formatDateTime(row.expectedUseTime) }}
            </div>
            <div v-else>
              {{ formatDateTime(row.startTime) }} ~ {{ formatDateTime(row.endTime) }}
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" width="100">
          <template #default="{ row }">
            <span v-if="row.reservationType === 'consumable'">
              {{ row.quantity }} {{ row.unit }}
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="statusName" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ row.statusName }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === '0' || row.status === '1'"
              type="danger"
              size="small"
              @click="handleCancel(row)"
            >
              取消
            </el-button>
            <el-button type="primary" size="small" @click="handleDetail(row)">
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :page-sizes="[10, 20, 50, 100]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
        class="pagination"
      />
    </el-card>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="预约详情" width="700px">
      <el-descriptions :column="2" border v-if="currentDetail">
        <el-descriptions-item label="预约类型">
          <el-tag :type="getTypeTag(currentDetail.reservationType)">
            {{ getTypeName(currentDetail.reservationType) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="资源名称">{{ currentDetail.resourceName }}</el-descriptions-item>
        <el-descriptions-item label="预约时间" :span="2">
          <div v-if="currentDetail.reservationType === 'consumable'">
            预计使用: {{ formatDateTime(currentDetail.expectedUseTime) }}
          </div>
          <div v-else>
            {{ formatDateTime(currentDetail.startTime) }} ~ {{ formatDateTime(currentDetail.endTime) }}
          </div>
        </el-descriptions-item>
        <el-descriptions-item label="数量" v-if="currentDetail.reservationType === 'consumable'">
          {{ currentDetail.quantity }} {{ currentDetail.unit }}
        </el-descriptions-item>
        <el-descriptions-item label="预约用途" :span="2">
          {{ currentDetail.purpose || currentDetail.remark || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentDetail.status)">
            {{ currentDetail.statusName }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">
          {{ formatDateTime(currentDetail.createTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="审批人">{{ currentDetail.approverName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="审批时间">
          {{ formatDateTime(currentDetail.approvalTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="审批意见" :span="2">
          {{ currentDetail.approvalComment || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="取消原因" :span="2" v-if="currentDetail.cancelReason">
          {{ currentDetail.cancelReason }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyReservations, cancelReservation } from '@/api/reservation'
import { getMyConsumableReservations, cancelConsumableReservation } from '@/api/consumableReservation'

// 数据
const loading = ref(false)
const reservationList = ref([])

// Tab
const activeTab = ref('all')

// 预约类型
const reservationType = ref('all')

// 分页
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 详情对话框
const detailDialogVisible = ref(false)
const currentDetail = ref(null)

// 方法
const loadData = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.page,
      pageSize: pagination.size
    }
    // 只有当 status 不为空时才添加
    if (activeTab.value !== 'all') {
      params.status = activeTab.value
    }

    let results = []

    // 根据选择的类型加载不同数据
    if (reservationType.value === 'all' || reservationType.value === 'lab' || reservationType.value === 'equipment') {
      // 构建场地/设备预约查询参数
      const reservationParams = { ...params }
      if (reservationType.value === 'lab') {
        reservationParams.resourceType = '1' // 场地
      } else if (reservationType.value === 'equipment') {
        reservationParams.resourceType = '2' // 设备
      }
      const res = await getMyReservations(reservationParams)
      const data = (res.data?.list || []).map(item => ({
        ...item,
        reservationType: item.resourceType,
        resourceName: item.resourceName
      }))
      results = results.concat(data)
    }

    if (reservationType.value === 'all' || reservationType.value === 'consumable') {
      const res = await getMyConsumableReservations(params)
      const data = (res.data?.list || []).map(item => ({
        ...item,
        reservationType: 'consumable',
        resourceName: item.consumableName
      }))
      results = results.concat(data)
    }

    // 按创建时间排序
    results.sort((a, b) => {
      const timeA = a.createTime
      const timeB = b.createTime
      return new Date(timeB) - new Date(timeA)
    })
    
    // 分页处理
    pagination.total = results.length
    const start = (pagination.page - 1) * pagination.size
    const end = start + pagination.size
    reservationList.value = results.slice(start, end)
  } catch (error) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const handleTabChange = () => {
  pagination.page = 1
  loadData()
}

const handleTypeChange = () => {
  pagination.page = 1
  loadData()
}

const handleSizeChange = () => {
  pagination.page = 1
  loadData()
}

const handlePageChange = () => {
  loadData()
}

const handleCancel = (row) => {
  ElMessageBox.prompt('请输入取消原因', '取消预约', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPattern: /\S+/,
    inputErrorMessage: '请输入取消原因'
  }).then(async ({ value }) => {
    try {
      if (row.reservationType === 'consumable') {
        await cancelConsumableReservation(row.id, value)
      } else {
        await cancelReservation(row.id, value)
      }
      ElMessage.success('取消成功')
      loadData()
    } catch (error) {
      ElMessage.error(error.response?.data?.message || '取消失败')
    }
  })
}

const handleDetail = (row) => {
  currentDetail.value = row
  detailDialogVisible.value = true
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  return new Date(dateTime).toLocaleString('zh-CN')
}

const getStatusType = (status) => {
  const map = {
    '0': 'warning',
    '1': 'success',
    '2': 'danger',
    '3': 'info',
    '4': ''
  }
  return map[status] || ''
}

const getTypeName = (type) => {
  const map = {
    '1': '场地',
    '2': '设备',
    'lab': '场地',
    'equipment': '设备',
    'consumable': '耗材'
  }
  return map[type] || '未知'
}

const getTypeTag = (type) => {
  const map = {
    '1': '',
    '2': 'success',
    'lab': '',
    'equipment': 'success',
    'consumable': 'warning'
  }
  return map[type] || ''
}

// 生命周期
onMounted(() => {
  loadData()
})
</script>

<style scoped>
.my-reservations {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.type-group {
  margin-bottom: 20px;
}

.reservation-table {
  margin-top: 20px;
}

.type-tag {
  margin-right: 8px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>