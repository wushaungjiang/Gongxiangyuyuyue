<template>
  <div class="my-usage-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>我的使用记录</span>
        </div>
      </template>

      <!-- 搜索和筛选 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="资源类型">
          <el-select v-model="queryParams.resourceType" placeholder="全部类型" clearable style="width: 150px">
            <el-option label="场地" value="lab_room" />
            <el-option label="设备" value="equipment" />
            <el-option label="耗材" value="consumable" />
          </el-select>
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="queryParams.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 240px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 标签页 -->
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="历史使用" name="history">
          <el-table :data="historyList" v-loading="loading" stripe>
            <el-table-column prop="resourceName" label="资源名称" min-width="150" />
            <el-table-column prop="resourceTypeName" label="资源类型" width="100">
              <template #default="{ row }">
                <el-tag :type="getResourceTypeTag(row.resourceType)">
                  {{ row.resourceTypeName || getResourceTypeName(row.resourceType) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="使用时间" width="180">
              <template #default="{ row }">
                {{ row.startTime }} ~ {{ row.endTime }}
              </template>
            </el-table-column>
            <el-table-column prop="usageContent" label="使用内容" min-width="150" show-overflow-tooltip />
            <el-table-column prop="createTime" label="创建时间" width="160" />
          </el-table>
        </el-tab-pane>
        
        <el-tab-pane label="违规记录" name="violation">
          <el-table :data="violationList" v-loading="loading" stripe>
            <el-table-column prop="resourceName" label="资源名称" min-width="150" />
            <el-table-column prop="violationType" label="违规类型" width="120">
              <template #default="{ row }">
                <el-tag type="danger">{{ getViolationTypeName(row.violationType) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="violationDesc" label="违规描述" min-width="200" show-overflow-tooltip />
            <el-table-column label="处罚措施" width="150">
              <template #default="{ row }">
                {{ getPenaltyText(row) }}
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="记录时间" width="160" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getViolationStatusTag(row.status)">
                  {{ getViolationStatusName(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="fetchList"
        @current-change="fetchList"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getMyUsageRecords } from '@/api/usageRecord'
import { getMyViolations } from '@/api/violation'

const loading = ref(false)
const activeTab = ref('history')
const total = ref(0)
const historyList = ref([])
const violationList = ref([])

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  resourceType: '',
  dateRange: []
})

const getResourceTypeTag = (type) => {
  const map = { 'lab_room': '', 'equipment': 'success', 'consumable': 'warning' }
  return map[type] || 'info'
}

const getResourceTypeName = (type) => {
  const map = { 'lab_room': '场地', 'equipment': '设备', 'consumable': '耗材' }
  return map[type] || '未知'
}

const getUsageStatusTag = (status) => {
  const map = { 'using': 'primary', 'returned': 'success', 'overdue': 'danger' }
  return map[status] || 'info'
}

const getUsageStatusName = (status) => {
  const map = { 'using': '使用中', 'returned': '已归还', 'overdue': '已超时' }
  return map[status] || '未知'
}

const getViolationTypeName = (type) => {
  const map = {
    'damage': '设备损坏',
    'late_return': '逾期归还',
    'misuse': '违规使用',
    'safety': '安全违规',
    'other': '其他'
  }
  return map[type] || '未知'
}

const getViolationStatusTag = (status) => {
  const map = { 'PENDING': 'warning', 'RESOLVED': 'success', 'active': 'warning', 'resolved': 'success' }
  return map[status] || 'info'
}

const getViolationStatusName = (status) => {
  const map = { 'PENDING': '待处理', 'RESOLVED': '已处理', 'active': '生效中', 'resolved': '已解除' }
  return map[status] || '未知'
}

const getPenaltyText = (row) => {
  if (!row.penaltyType) return '-'
  const typeMap = { 'warning': '警告', 'ban': '禁用', 'score': '扣分' }
  let text = typeMap[row.penaltyType] || row.penaltyType
  if (row.penaltyDays) text += ` ${row.penaltyDays}天`
  if (row.penaltyScore) text += ` ${row.penaltyScore}分`
  return text
}

const fetchList = async () => {
  loading.value = true
  try {
    if (activeTab.value === 'history') {
      const res = await getMyUsageRecords(queryParams)
      historyList.value = res.data.list || []
      total.value = res.data.total || 0
    } else {
      const res = await getMyViolations(queryParams)
      violationList.value = res.data.list || []
      total.value = res.data.total || 0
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
  queryParams.dateRange = []
  queryParams.pageNum = 1
  fetchList()
}

const handleTabChange = () => {
  queryParams.pageNum = 1
  fetchList()
}

onMounted(() => {
  fetchList()
})
</script>

<style lang="scss" scoped>
.my-usage-container {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>