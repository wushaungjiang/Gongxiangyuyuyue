<template>
  <div class="my-reservation-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>我的预约</span>
        </div>
      </template>

      <!-- 搜索和筛选 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="资源类型">
          <el-select v-model="queryParams.resourceType" placeholder="全部类型" clearable style="width: 150px">
            <el-option label="场地" value="1" />
            <el-option label="设备" value="2" />
            <el-option label="耗材" value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部状态" clearable style="width: 150px">
            <el-option label="待审核" value="0" />
            <el-option label="已通过" value="1" />
            <el-option label="已驳回" value="2" />
            <el-option label="已完成" value="4" />
            <el-option label="已取消" value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 状态统计 -->
      <el-row :gutter="20" class="status-stats">
        <el-col :span="4">
          <div class="stat-item pending" @click="filterByStatus('pending')">
            <div class="stat-value">{{ stats.pending }}</div>
            <div class="stat-label">待审核</div>
          </div>
        </el-col>
        <el-col :span="4">
          <div class="stat-item approved" @click="filterByStatus('approved')">
            <div class="stat-value">{{ stats.approved }}</div>
            <div class="stat-label">已通过</div>
          </div>
        </el-col>
        <el-col :span="4">
          <div class="stat-item rejected" @click="filterByStatus('rejected')">
            <div class="stat-value">{{ stats.rejected }}</div>
            <div class="stat-label">已驳回</div>
          </div>
        </el-col>
        <el-col :span="4">
          <div class="stat-item completed" @click="filterByStatus('completed')">
            <div class="stat-value">{{ stats.completed }}</div>
            <div class="stat-label">已完成</div>
          </div>
        </el-col>
        <el-col :span="4">
          <div class="stat-item cancelled" @click="filterByStatus('cancelled')">
            <div class="stat-value">{{ stats.cancelled }}</div>
            <div class="stat-label">已取消</div>
          </div>
        </el-col>
      </el-row>

      <!-- 预约列表 -->
      <el-table :data="reservationList" v-loading="loading" stripe>
        <el-table-column prop="resourceName" label="资源名称" min-width="150" />
        <el-table-column prop="resourceType" label="资源类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getResourceTypeTag(row.resourceType)">
              {{ getResourceTypeName(row.resourceType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="预约时间" width="180">
          <template #default="{ row }">
            {{ row.startTime }} ~ {{ row.endTime }}
          </template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" width="80" />
        <el-table-column prop="purpose" label="用途" min-width="150" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status)">
              {{ getStatusName(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" width="160" />
        <el-table-column prop="rejectReason" label="驳回原因" min-width="150" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.rejectReason || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button 
              v-if="row.status === 'pending'" 
              type="danger" 
              link 
              @click="handleCancel(row)"
            >
              取消预约
            </el-button>
            <el-button type="primary" link @click="handleDetail(row)">
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSearch"
        @current-change="handleSearch"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="预约详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="资源名称">{{ detail.resourceName }}</el-descriptions-item>
        <el-descriptions-item label="资源类型">{{ getResourceTypeName(detail.resourceType) }}</el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ detail.startTime }}</el-descriptions-item>
        <el-descriptions-item label="结束时间">{{ detail.endTime }}</el-descriptions-item>
        <el-descriptions-item label="数量">{{ detail.quantity }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusTag(detail.status)">{{ getStatusName(detail.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="用途" :span="2">{{ detail.purpose }}</el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ detail.createTime }}</el-descriptions-item>
        <el-descriptions-item label="审核时间">{{ detail.approveTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="驳回原因" :span="2" v-if="detail.rejectReason">
          {{ detail.rejectReason }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyReservations, cancelReservation } from '@/api/reservation'

const loading = ref(false)
const detailVisible = ref(false)
const detail = ref({})
const total = ref(0)
const reservationList = ref([])

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  resourceType: '',
  status: ''
})

const stats = reactive({
  pending: 0,
  approved: 0,
  rejected: 0,
  completed: 0,
  cancelled: 0
})

const getResourceTypeTag = (type) => {
  const map = { '1': '', '2': 'success', '3': 'warning' }
  return map[type] || 'info'
}

const getResourceTypeName = (type) => {
  const map = { '1': '场地', '2': '设备', '3': '耗材' }
  return map[type] || '未知'
}

const getStatusTag = (status) => {
  const map = { '0': 'warning', '1': 'success', '2': 'danger', '3': '', '4': 'info', '5': 'info' }
  return map[status] || 'info'
}

const getStatusName = (status) => {
  const map = { '0': '待审核', '1': '已通过', '2': '已驳回', '3': '已取消', '4': '已完成', '5': '已超时' }
  return map[status] || '未知'
}

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getMyReservations(queryParams)
    reservationList.value = res.data.list || []
    total.value = res.data.total || 0
    
    // 更新统计数据
    if (res.data.stats) {
      Object.assign(stats, res.data.stats)
    } else {
      // 如果后端没有返回统计数据，从前端计算
      calculateStats(reservationList.value)
    }
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryParams.pageNum = 1
  fetchList()
}

const handleReset = () => {
  queryParams.resourceType = ''
  queryParams.status = ''
  queryParams.pageNum = 1
  fetchList()
}

const filterByStatus = (status) => {
  // 将前端状态名转换为后端状态值
  const statusMap = {
    'pending': '0',
    'approved': '1',
    'rejected': '2',
    'cancelled': '3',
    'completed': '4'
  }
  queryParams.status = statusMap[status] || ''
  queryParams.pageNum = 1
  fetchList()
}

const handleCancel = async (row) => {
  try {
    await ElMessageBox.confirm('确定要取消该预约吗？', '提示', {
      type: 'warning'
    })
    await cancelReservation(row.id)
    ElMessage.success('取消成功')
    fetchList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

// 统计各状态数量
const calculateStats = (list) => {
  stats.pending = list.filter(item => item.status === '0').length
  stats.approved = list.filter(item => item.status === '1').length
  stats.rejected = list.filter(item => item.status === '2').length
  stats.cancelled = list.filter(item => item.status === '3').length
  stats.completed = list.filter(item => item.status === '4').length
}

const handleDetail = (row) => {
  detail.value = row
  detailVisible.value = true
}

onMounted(() => {
  fetchList()
})
</script>

<style lang="scss" scoped>
.my-reservation-container {
  .status-stats {
    margin-bottom: 20px;
    
    .stat-item {
      text-align: center;
      padding: 15px;
      border-radius: 8px;
      cursor: pointer;
      transition: all 0.3s;
      
      &:hover {
        transform: translateY(-2px);
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
      }
      
      &.pending {
        background: linear-gradient(135deg, #fff7e6 0%, #ffe7ba 100%);
        .stat-value { color: #e6a23c; }
      }
      
      &.approved {
        background: linear-gradient(135deg, #e6f7e6 0%, #c2e7b0 100%);
        .stat-value { color: #67c23a; }
      }
      
      &.rejected {
        background: linear-gradient(135deg, #fef0f0 0%, #fbc4c4 100%);
        .stat-value { color: #f56c6c; }
      }
      
      &.completed {
        background: linear-gradient(135deg, #f4f4f5 0%, #e9e9eb 100%);
        .stat-value { color: #909399; }
      }
      
      &.cancelled {
        background: linear-gradient(135deg, #f5f7fa 0%, #e4e7ed 100%);
        .stat-value { color: #606266; }
      }
      
      .stat-value {
        font-size: 28px;
        font-weight: bold;
      }
      
      .stat-label {
        font-size: 14px;
        color: #606266;
        margin-top: 5px;
      }
    }
  }
}
</style>