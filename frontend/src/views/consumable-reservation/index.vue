<template>
  <div class="consumable-reservation">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>耗材预约</span>
          <el-button type="primary" @click="showReservationDialog">
            <el-icon><Plus /></el-icon>
            新建预约
          </el-button>
        </div>
      </template>

      <!-- 搜索栏 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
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
        <el-table-column prop="consumableName" label="耗材名称" width="150" />
        <el-table-column prop="consumableCode" label="耗材编号" width="120" />
        <el-table-column prop="specification" label="规格型号" width="120" />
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
        <el-table-column label="操作" width="180" fixed="right">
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

    <!-- 新建预约对话框 -->
    <el-dialog v-model="reservationDialogVisible" title="新建耗材预约" width="600px">
      <el-form :model="reservationForm" :rules="reservationRules" ref="reservationFormRef" label-width="120px">
        <el-form-item label="选择耗材" prop="consumableId">
          <el-select
            v-model="reservationForm.consumableId"
            placeholder="请选择耗材"
            filterable
            @change="handleConsumableChange"
            style="width: 100%"
          >
            <el-option
              v-for="item in consumableList"
              :key="item.id"
              :label="item.consumableName"
              :value="item.id"
            >
              <span style="float: left">{{ item.consumableName }}</span>
              <span style="float: right; color: #8492a6; font-size: 13px">
                库存: {{ item.stockQuantity }} {{ item.unit }}
              </span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="预约数量" prop="quantity">
          <el-input-number
            v-model="reservationForm.quantity"
            :min="1"
            :max="maxQuantity"
            placeholder="请输入预约数量"
            style="width: 100%"
          />
          <div class="form-tip">
            <span v-if="selectedConsumable">
              当前库存: {{ selectedConsumable.stockQuantity }} {{ selectedConsumable.unit }}
            </span>
          </div>
        </el-form-item>
        <el-form-item label="预计使用时间" prop="expectedUseTime">
          <el-date-picker
            v-model="reservationForm.expectedUseTime"
            type="datetime"
            placeholder="选择预计使用时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="预约用途" prop="purpose">
          <el-input
            v-model="reservationForm.purpose"
            type="textarea"
            :rows="3"
            placeholder="请输入预约用途"
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            v-model="reservationForm.remark"
            type="textarea"
            :rows="2"
            placeholder="请输入备注"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reservationDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReservation" :loading="submitLoading">提交</el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="预约详情" width="600px">
      <el-descriptions :column="2" border v-if="currentDetail">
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
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  getMyConsumableReservations,
  createConsumableReservation,
  cancelConsumableReservation
} from '@/api/consumableReservation'
import { getConsumableList } from '@/api/consumable'

// 数据
const loading = ref(false)
const submitLoading = ref(false)
const reservationList = ref([])
const consumableList = ref([])
const selectedConsumable = ref(null)

// 搜索表单
const searchForm = reactive({
  consumableName: '',
  status: ''
})

// 分页
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 预约对话框
const reservationDialogVisible = ref(false)
const reservationFormRef = ref(null)
const reservationForm = reactive({
  consumableId: null,
  quantity: 1,
  expectedUseTime: null,
  purpose: '',
  remark: ''
})

const reservationRules = {
  consumableId: [{ required: true, message: '请选择耗材', trigger: 'change' }],
  quantity: [{ required: true, message: '请输入预约数量', trigger: 'blur' }],
  expectedUseTime: [{ required: true, message: '请选择预计使用时间', trigger: 'change' }],
  purpose: [{ required: true, message: '请输入预约用途', trigger: 'blur' }]
}

// 详情对话框
const detailDialogVisible = ref(false)
const currentDetail = ref(null)

// 计算属性
const maxQuantity = computed(() => {
  return selectedConsumable.value ? selectedConsumable.value.stockQuantity : 999
})

// 方法
const loadData = async () => {
  loading.value = true
  try {
    // 过滤空字符串参数
    const params = {
      pageNum: pagination.page,
      pageSize: pagination.size
    }
    if (searchForm.consumableName && searchForm.consumableName.trim()) {
      params.consumableName = searchForm.consumableName.trim()
    }
    if (searchForm.status) {
      params.status = searchForm.status
    }
    const res = await getMyConsumableReservations(params)
    reservationList.value = res.data.data
    pagination.total = res.data.total
  } catch (error) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const loadConsumables = async () => {
  try {
    const res = await getConsumableList({ pageNum: 1, pageSize: 1000, status: '0' })
    consumableList.value = res.data.data
  } catch (error) {
    ElMessage.error('加载耗材列表失败')
  }
}

const handleSearch = () => {
  pagination.page = 1
  loadData()
}

const resetSearch = () => {
  searchForm.consumableName = ''
  searchForm.status = ''
  handleSearch()
}

const handleSizeChange = () => {
  pagination.page = 1
  loadData()
}

const handlePageChange = () => {
  loadData()
}

const showReservationDialog = () => {
  Object.assign(reservationForm, {
    consumableId: null,
    quantity: 1,
    expectedUseTime: null,
    purpose: '',
    remark: ''
  })
  selectedConsumable.value = null
  reservationDialogVisible.value = true
}

const handleConsumableChange = (consumableId) => {
  selectedConsumable.value = consumableList.value.find(item => item.id === consumableId)
  reservationForm.quantity = 1
}

const submitReservation = async () => {
  await reservationFormRef.value.validate()
  submitLoading.value = true
  try {
    await createConsumableReservation(reservationForm)
    ElMessage.success('预约成功')
    reservationDialogVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '预约失败')
  } finally {
    submitLoading.value = false
  }
}

const handleCancel = (row) => {
  ElMessageBox.prompt('请输入取消原因', '取消预约', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPattern: /\S+/,
    inputErrorMessage: '请输入取消原因'
  }).then(async ({ value }) => {
    try {
      await cancelConsumableReservation(row.id, value)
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

// 生命周期
onMounted(() => {
  loadData()
  loadConsumables()
})
</script>

<style scoped>
.consumable-reservation {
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

.form-tip {
  margin-top: 5px;
  font-size: 12px;
  color: #909399;
}
</style>