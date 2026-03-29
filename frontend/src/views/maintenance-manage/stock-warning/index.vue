<template>
  <div class="stock-warning">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>耗材库存预警</span>
          <el-button type="primary" @click="handleRefresh">刷新数据</el-button>
        </div>
      </template>
      
      <!-- 统计卡片 -->
      <el-row :gutter="20" style="margin-bottom: 20px">
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-content">
              <div class="stat-number">{{ statistics.totalWarning }}</div>
              <div class="stat-label">预警总数</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card danger">
            <div class="stat-content">
              <div class="stat-number">{{ statistics.criticalWarning }}</div>
              <div class="stat-label">严重预警</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card warning">
            <div class="stat-content">
              <div class="stat-number">{{ statistics.normalWarning }}</div>
              <div class="stat-label">一般预警</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card success">
            <div class="stat-content">
              <div class="stat-number">{{ statistics.handledWarning }}</div>
              <div class="stat-label">已处理</div>
            </div>
          </el-card>
        </el-col>
      </el-row>
      
      <!-- 搜索表单 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="耗材名称">
          <el-input v-model="queryParams.consumableName" placeholder="请输入耗材名称" clearable />
        </el-form-item>
        <el-form-item label="预警级别">
          <el-select v-model="queryParams.warningLevel" placeholder="请选择预警级别" clearable>
            <el-option label="一般" value="NORMAL" />
            <el-option label="严重" value="CRITICAL" />
          </el-select>
        </el-form-item>
        <el-form-item label="处理状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
            <el-option label="待处理" value="PENDING" />
            <el-option label="已处理" value="HANDLED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 数据表格 -->
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="consumableName" label="耗材名称" width="150" />
        <el-table-column prop="currentStock" label="当前库存" width="100">
          <template #default="{ row }">
            <span :class="{'low-stock': row.currentStock <= row.threshold}">
              {{ row.currentStock }} {{ row.unit }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="threshold" label="预警阈值" width="100">
          <template #default="{ row }">
            {{ row.threshold }} {{ row.unit }}
          </template>
        </el-table-column>
        <el-table-column prop="warningLevel" label="预警级别" width="100">
          <template #default="{ row }">
            <el-tag :type="getWarningLevelType(row.warningLevel)">
              {{ getWarningLevelText(row.warningLevel) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="warningTime" label="预警时间" width="160" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="150" show-overflow-tooltip />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 'PENDING'" type="primary" link @click="handleRestock(row)">补货</el-button>
            <el-button v-if="row.status === 'PENDING'" type="success" link @click="handleIgnore(row)">忽略</el-button>
            <el-button type="primary" link @click="handleViewHistory(row)">历史</el-button>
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
    
    <!-- 补货对话框 -->
    <el-dialog v-model="restockDialogVisible" title="耗材补货" width="500px">
      <el-form :model="restockForm" :rules="restockRules" ref="restockFormRef" label-width="100px">
        <el-form-item label="耗材名称">
          <el-input :value="currentConsumable.consumableName" disabled />
        </el-form-item>
        <el-form-item label="当前库存">
          <el-input :value="`${currentConsumable.currentStock} ${currentConsumable.unit}`" disabled />
        </el-form-item>
        <el-form-item label="补货数量" prop="quantity">
          <el-input-number v-model="restockForm.quantity" :min="1" />
          <span style="margin-left: 10px">{{ currentConsumable.unit }}</span>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="restockForm.remark" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="restockDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitRestock">确定补货</el-button>
      </template>
    </el-dialog>
    
    <!-- 历史记录对话框 -->
    <el-dialog v-model="historyDialogVisible" title="预警历史" width="800px">
      <el-table :data="historyData" border stripe max-height="400">
        <el-table-column prop="warningTime" label="预警时间" width="160" />
        <el-table-column prop="currentStock" label="当时库存" width="100" />
        <el-table-column prop="warningLevel" label="预警级别" width="100">
          <template #default="{ row }">
            <el-tag :type="getWarningLevelType(row.warningLevel)">{{ getWarningLevelText(row.warningLevel) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="handleTime" label="处理时间" width="160" />
        <el-table-column prop="handleByName" label="处理人" width="100" />
        <el-table-column prop="remark" label="备注" min-width="150" show-overflow-tooltip />
      </el-table>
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
const restockDialogVisible = ref(false)
const historyDialogVisible = ref(false)
const restockFormRef = ref(null)
const currentConsumable = ref({})
const historyData = ref([])

const statistics = reactive({
  totalWarning: 0,
  criticalWarning: 0,
  normalWarning: 0,
  handledWarning: 0
})

const queryParams = reactive({
  page: 1,
  size: 10,
  consumableName: '',
  warningLevel: '',
  status: ''
})

const restockForm = reactive({
  quantity: 1,
  remark: ''
})

const restockRules = {
  quantity: [{ required: true, message: '请输入补货数量', trigger: 'blur' }]
}

onMounted(() => {
  loadData()
  loadStatistics()
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await api.stockWarning.list(queryParams)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const loadStatistics = async () => {
  try {
    const res = await api.stockWarning.statistics()
    Object.assign(statistics, res.data || {})
  } catch (error) {
    console.error('加载统计数据失败', error)
  }
}

const handleRefresh = () => {
  loadData()
  loadStatistics()
}

const handleSearch = () => {
  queryParams.page = 1
  loadData()
}

const handleReset = () => {
  queryParams.consumableName = ''
  queryParams.warningLevel = ''
  queryParams.status = ''
  handleSearch()
}

const handleRestock = (row) => {
  currentConsumable.value = row
  restockForm.quantity = 1
  restockForm.remark = ''
  restockDialogVisible.value = true
}

const handleSubmitRestock = async () => {
  try {
    await restockFormRef.value.validate()
    await api.stockWarning.restock({
      id: currentConsumable.value.id,
      quantity: restockForm.quantity,
      remark: restockForm.remark
    })
    ElMessage.success('补货成功')
    restockDialogVisible.value = false
    handleRefresh()
  } catch (error) {
    ElMessage.error('补货失败')
  }
}

const handleIgnore = async (row) => {
  try {
    await ElMessageBox.confirm('确定要忽略该预警吗？', '提示', {
      type: 'warning'
    })
    await api.stockWarning.ignore(row.id)
    ElMessage.success('已忽略')
    handleRefresh()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const handleViewHistory = async (row) => {
  try {
    const res = await api.stockWarning.history(row.consumableId)
    historyData.value = res.data || []
    historyDialogVisible.value = true
  } catch (error) {
    ElMessage.error('加载历史记录失败')
  }
}

const handleSizeChange = (size) => {
  queryParams.size = size
  loadData()
}

const handleCurrentChange = (page) => {
  queryParams.page = page
  loadData()
}

const getWarningLevelType = (level) => {
  const map = {
    'NORMAL': 'warning',
    'CRITICAL': 'danger'
  }
  return map[level] || 'info'
}

const getWarningLevelText = (level) => {
  const map = {
    'NORMAL': '一般',
    'CRITICAL': '严重'
  }
  return map[level] || level
}

const getStatusType = (status) => {
  const map = {
    'PENDING': 'danger',
    'HANDLED': 'success'
  }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = {
    'PENDING': '待处理',
    'HANDLED': '已处理'
  }
  return map[status] || status
}
</script>

<style scoped>
.stock-warning {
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
.stat-card {
  text-align: center;
}
.stat-content {
  padding: 10px 0;
}
.stat-number {
  font-size: 28px;
  font-weight: bold;
  color: #409EFF;
}
.stat-label {
  font-size: 14px;
  color: #666;
  margin-top: 5px;
}
.stat-card.danger .stat-number {
  color: #F56C6C;
}
.stat-card.warning .stat-number {
  color: #E6A23C;
}
.stat-card.success .stat-number {
  color: #67C23A;
}
.low-stock {
  color: #F56C6C;
  font-weight: bold;
}
</style>