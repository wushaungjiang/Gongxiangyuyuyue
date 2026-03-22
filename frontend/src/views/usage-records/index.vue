<template>
  <div class="usage-records">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>使用记录</span>
          <el-button type="primary" @click="handleExport">
            <el-icon><Download /></el-icon>
            导出
          </el-button>
        </div>
      </template>

      <!-- Tab切换 -->
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="历史使用" name="history" />
        <el-tab-pane label="违规记录" name="violation" />
      </el-tabs>

      <!-- 历史使用 -->
      <div v-show="activeTab === 'history'">
        <!-- 搜索栏 -->
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="资源名称">
            <el-input v-model="searchForm.resourceName" placeholder="请输入资源名称" clearable />
          </el-form-item>
          <el-form-item label="资源类型">
            <el-select v-model="searchForm.resourceType" placeholder="请选择类型" clearable>
              <el-option label="场地" value="lab" />
              <el-option label="设备" value="equipment" />
              <el-option label="耗材" value="consumable" />
            </el-select>
          </el-form-item>
          <el-form-item label="使用时间">
            <el-date-picker
              v-model="searchForm.dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="YYYY-MM-DD"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>

        <!-- 使用记录列表 -->
        <el-table :data="recordList" v-loading="loading" border stripe>
          <el-table-column prop="resourceName" label="资源名称" min-width="150">
            <template #default="{ row }">
              <div>
                <el-tag :type="getTypeTag(row.resourceType)" size="small" class="type-tag">
                  {{ getTypeName(row.resourceType) }}
                </el-tag>
                {{ row.resourceName }}
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="usageTime" label="使用时间" width="280">
            <template #default="{ row }">
              <div v-if="row.resourceType === 'consumable'">
                {{ formatDateTime(row.actualPickupTime) }}
              </div>
              <div v-else>
                {{ formatDateTime(row.startTime) }} ~ {{ formatDateTime(row.endTime) }}
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="quantity" label="数量" width="100">
            <template #default="{ row }">
              <span v-if="row.resourceType === 'consumable'">
                {{ row.quantity }} {{ row.unit }}
              </span>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column prop="purpose" label="使用目的" min-width="150" show-overflow-tooltip />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 'normal' ? 'success' : 'danger'">
                {{ row.status === 'normal' ? '正常' : '异常' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="创建时间" width="160">
            <template #default="{ row }">
              {{ formatDateTime(row.createdAt) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="100" fixed="right">
            <template #default="{ row }">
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
      </div>

      <!-- 违规记录 -->
      <div v-show="activeTab === 'violation'">
        <!-- 违规记录列表 -->
        <el-table :data="violationList" v-loading="violationLoading" border stripe>
          <el-table-column prop="resourceName" label="资源名称" min-width="150">
            <template #default="{ row }">
              <div>
                <el-tag :type="getTypeTag(row.resourceType)" size="small" class="type-tag">
                  {{ getTypeName(row.resourceType) }}
                </el-tag>
                {{ row.resourceName }}
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="violationType" label="违规类型" width="120">
            <template #default="{ row }">
              <el-tag type="danger">{{ row.violationTypeName }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="violationTime" label="违规时间" width="160">
            <template #default="{ row }">
              {{ formatDateTime(row.violationTime) }}
            </template>
          </el-table-column>
          <el-table-column prop="description" label="违规描述" min-width="200" show-overflow-tooltip />
          <el-table-column prop="penalty" label="处罚措施" min-width="150" show-overflow-tooltip />
          <el-table-column prop="status" label="处理状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === '0' ? 'warning' : 'success'">
                {{ row.status === '0' ? '待处理' : '已处理' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="记录时间" width="160">
            <template #default="{ row }">
              {{ formatDateTime(row.createdAt) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="100" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" size="small" @click="handleViolationDetail(row)">
                详情
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <!-- 分页 -->
        <el-pagination
          v-model:current-page="violationPagination.page"
          v-model:page-size="violationPagination.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="violationPagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleViolationSizeChange"
          @current-change="handleViolationPageChange"
          class="pagination"
        />
      </div>
    </el-card>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="使用记录详情" width="700px">
      <el-descriptions :column="2" border v-if="currentDetail">
        <el-descriptions-item label="资源类型">
          <el-tag :type="getTypeTag(currentDetail.resourceType)">
            {{ getTypeName(currentDetail.resourceType) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="资源名称">{{ currentDetail.resourceName }}</el-descriptions-item>
        <el-descriptions-item label="使用时间" :span="2">
          <div v-if="currentDetail.resourceType === 'consumable'">
            {{ formatDateTime(currentDetail.actualPickupTime) }}
          </div>
          <div v-else>
            {{ formatDateTime(currentDetail.startTime) }} ~ {{ formatDateTime(currentDetail.endTime) }}
          </div>
        </el-descriptions-item>
        <el-descriptions-item label="数量" v-if="currentDetail.resourceType === 'consumable'">
          {{ currentDetail.quantity }} {{ currentDetail.unit }}
        </el-descriptions-item>
        <el-descriptions-item label="使用目的" :span="2">
          {{ currentDetail.purpose || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="currentDetail.status === 'normal' ? 'success' : 'danger'">
            {{ currentDetail.status === 'normal' ? '正常' : '异常' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">
          {{ currentDetail.remark || '-' }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 违规详情对话框 -->
    <el-dialog v-model="violationDetailDialogVisible" title="违规记录详情" width="700px">
      <el-descriptions :column="2" border v-if="currentViolation">
        <el-descriptions-item label="资源类型">
          <el-tag :type="getTypeTag(currentViolation.resourceType)">
            {{ getTypeName(currentViolation.resourceType) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="资源名称">{{ currentViolation.resourceName }}</el-descriptions-item>
        <el-descriptions-item label="违规类型">
          <el-tag type="danger">{{ currentViolation.violationTypeName }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="违规时间">
          {{ formatDateTime(currentViolation.violationTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="违规描述" :span="2">
          {{ currentViolation.description }}
        </el-descriptions-item>
        <el-descriptions-item label="处罚措施" :span="2">
          {{ currentViolation.penalty || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="处理状态">
          <el-tag :type="currentViolation.status === '0' ? 'warning' : 'success'">
            {{ currentViolation.status === '0' ? '待处理' : '已处理' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="处理时间">
          {{ formatDateTime(currentViolation.handleTime) || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="处理人">{{ currentViolation.handlerName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="处理意见">
          {{ currentViolation.handleComment || '-' }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Download } from '@element-plus/icons-vue'
import { getUsageRecordList } from '@/api/usageRecord'
import { getMyViolations } from '@/api/violation'

// 数据
const loading = ref(false)
const violationLoading = ref(false)
const activeTab = ref('history')
const recordList = ref([])
const violationList = ref([])

// 搜索表单
const searchForm = reactive({
  resourceName: '',
  resourceType: '',
  dateRange: null
})

// 分页
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const violationPagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 详情对话框
const detailDialogVisible = ref(false)
const currentDetail = ref(null)
const violationDetailDialogVisible = ref(false)
const currentViolation = ref(null)

// 方法
const loadRecords = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.size,
      ...searchForm,
      startTime: searchForm.dateRange ? searchForm.dateRange[0] : null,
      endTime: searchForm.dateRange ? searchForm.dateRange[1] : null
    }
    const res = await getUsageRecordList(params)
    recordList.value = res.data.data
    pagination.total = res.data.total
  } catch (error) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const loadViolations = async () => {
  violationLoading.value = true
  try {
    const params = {
      page: violationPagination.page,
      size: violationPagination.size
    }
    const res = await getMyViolations(params)
    violationList.value = res.data.data
    violationPagination.total = res.data.total
  } catch (error) {
    ElMessage.error('加载违规记录失败')
  } finally {
    violationLoading.value = false
  }
}

const handleTabChange = () => {
  if (activeTab.value === 'violation') {
    loadViolations()
  }
}

const handleSearch = () => {
  pagination.page = 1
  loadRecords()
}

const resetSearch = () => {
  searchForm.resourceName = ''
  searchForm.resourceType = ''
  searchForm.dateRange = null
  handleSearch()
}

const handleSizeChange = () => {
  pagination.page = 1
  loadRecords()
}

const handlePageChange = () => {
  loadRecords()
}

const handleViolationSizeChange = () => {
  violationPagination.page = 1
  loadViolations()
}

const handleViolationPageChange = () => {
  loadViolations()
}

const handleExport = () => {
  ElMessage.info('导出功能开发中')
}

const handleDetail = (row) => {
  currentDetail.value = row
  detailDialogVisible.value = true
}

const handleViolationDetail = (row) => {
  currentViolation.value = row
  violationDetailDialogVisible.value = true
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  return new Date(dateTime).toLocaleString('zh-CN')
}

const getTypeName = (type) => {
  const map = {
    'lab': '场地',
    'equipment': '设备',
    'consumable': '耗材'
  }
  return map[type] || '未知'
}

const getTypeTag = (type) => {
  const map = {
    'lab': '',
    'equipment': 'success',
    'consumable': 'warning'
  }
  return map[type] || ''
}

// 生命周期
onMounted(() => {
  loadRecords()
})
</script>

<style scoped>
.usage-records {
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

.type-tag {
  margin-right: 8px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>