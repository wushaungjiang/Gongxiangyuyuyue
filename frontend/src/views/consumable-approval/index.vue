<template>
  <div class="consumable-approval">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>耗材预约审批</span>
        </div>
      </template>

      <!-- 搜索栏 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="预约人">
          <el-input v-model="searchForm.userName" placeholder="请输入预约人姓名" clearable />
        </el-form-item>
        <el-form-item label="耗材名称">
          <el-input v-model="searchForm.consumableName" placeholder="请输入耗材名称" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="待审批" value="0" />
            <el-option label="已通过" value="1" />
            <el-option label="已驳回" value="2" />
            <el-option label="已取消" value="3" />
            <el-option label="已完成" value="4" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 预约列表 -->
      <el-table :data="reservationList" v-loading="loading" border stripe>
        <el-table-column prop="userName" label="预约人" width="100" />
        <el-table-column prop="consumableName" label="耗材名称" width="150" />
        <el-table-column prop="consumableCode" label="耗材编号" width="120" />
        <el-table-column prop="quantity" label="预约数量" width="100">
          <template #default="{ row }">
            {{ row.quantity }} {{ row.unit }}
          </template>
        </el-table-column>
        <el-table-column prop="purpose" label="预约用途" min-width="150" show-overflow-tooltip />
        <el-table-column prop="expectedUseTime" label="预计使用时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.expectedUseTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="statusName" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ row.statusName }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === '0'">
              <el-button type="success" size="small" @click="handleApprove(row, true)">
                通过
              </el-button>
              <el-button type="danger" size="small" @click="handleApprove(row, false)">
                驳回
              </el-button>
            </template>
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
    <el-dialog v-model="detailDialogVisible" title="预约详情" width="600px">
      <el-descriptions :column="2" border v-if="currentDetail">
        <el-descriptions-item label="预约人">{{ currentDetail.userName }}</el-descriptions-item>
        <el-descriptions-item label="耗材名称">{{ currentDetail.consumableName }}</el-descriptions-item>
        <el-descriptions-item label="耗材编号">{{ currentDetail.consumableCode }}</el-descriptions-item>
        <el-descriptions-item label="规格型号">{{ currentDetail.specification }}</el-descriptions-item>
        <el-descriptions-item label="预约数量">
          {{ currentDetail.quantity }} {{ currentDetail.unit }}
        </el-descriptions-item>
        <el-descriptions-item label="预约用途" :span="2">{{ currentDetail.purpose }}</el-descriptions-item>
        <el-descriptions-item label="预计使用时间">
          {{ formatDateTime(currentDetail.expectedUseTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentDetail.status)">
            {{ currentDetail.statusName }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">
          {{ formatDateTime(currentDetail.createdAt) }}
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
        <el-descriptions-item label="备注" :span="2">{{ currentDetail.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getPendingConsumableReservations,
  searchConsumableReservations,
  approveConsumableReservation
} from '@/api/consumableReservation'

// 数据
const loading = ref(false)
const reservationList = ref([])

// 搜索表单
const searchForm = reactive({
  userName: '',
  consumableName: '',
  status: '0' // 默认显示待审批
})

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
      page: pagination.page,
      size: pagination.size,
      ...searchForm
    }
    const res = searchForm.status === '0' && !searchForm.userName && !searchForm.consumableName
      ? await getPendingConsumableReservations(params)
      : await searchConsumableReservations(params)
    reservationList.value = res.data.data
    pagination.total = res.data.total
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

const resetSearch = () => {
  searchForm.userName = ''
  searchForm.consumableName = ''
  searchForm.status = '0'
  handleSearch()
}

const handleSizeChange = () => {
  pagination.page = 1
  loadData()
}

const handlePageChange = () => {
  loadData()
}

const handleApprove = (row, approved) => {
  const action = approved ? '通过' : '驳回'
  ElMessageBox.prompt(`请输入${action}意见`, `${action}预约`, {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPattern: /\S+/,
    inputErrorMessage: `请输入${action}意见`
  }).then(async ({ value }) => {
    try {
      await approveConsumableReservation(row.id, approved, value)
      ElMessage.success(`${action}成功`)
      loadData()
    } catch (error) {
      ElMessage.error(error.response?.data?.message || `${action}失败`)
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

// 生命周期
onMounted(() => {
  loadData()
})
</script>

<style scoped>
.consumable-approval {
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

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>