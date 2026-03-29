<template>
  <div class="usage-records">
    <el-card>
      <el-tabs v-model="activeTab">
        <!-- 历史使用 -->
        <el-tab-pane label="历史使用" name="history">
          <el-form :model="searchForm" inline style="margin-bottom: 20px">
            <el-form-item label="资源类型">
              <el-select v-model="searchForm.resourceType" placeholder="请选择" clearable>
                <el-option label="场地" value="LAB_ROOM" />
                <el-option label="设备" value="EQUIPMENT" />
                <el-option label="耗材" value="CONSUMABLE" />
              </el-select>
            </el-form-item>
            <el-form-item label="时间范围">
              <el-date-picker
                v-model="searchForm.dateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSearch">搜索</el-button>
              <el-button @click="handleReset">重置</el-button>
            </el-form-item>
          </el-form>

          <el-table :data="recordList" v-loading="loading" border>
            <el-table-column prop="resourceType" label="类型" width="80">
              <template #default="{ row }">
                <el-tag v-if="row.resourceType === 'lab'" type="success" size="small">场地</el-tag>
                <el-tag v-else-if="row.resourceType === 'equipment'" type="warning" size="small">设备</el-tag>
                <el-tag v-else-if="row.resourceType === 'consumable'" type="info" size="small">耗材</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="resourceName" label="资源名称" />
            <el-table-column label="使用时间" width="200">
              <template #default="{ row }">
                {{ formatDateTime(row.startTime) }} ~ {{ formatDateTime(row.endTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="usageContent" label="使用内容" show-overflow-tooltip />
            <el-table-column prop="createTime" label="创建时间" width="160">
              <template #default="{ row }">
                {{ formatDateTime(row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100">
              <template #default="{ row }">
                <el-button type="primary" size="small" @click="handleViewDetail(row)">详情</el-button>
              </template>
            </el-table-column>
          </el-table>

          <el-pagination
            v-model:current-page="pagination.page"
            v-model:page-size="pagination.size"
            :total="pagination.total"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="loadData"
            @current-change="loadData"
            style="margin-top: 20px"
          />
        </el-tab-pane>

        <!-- 违规记录 -->
        <el-tab-pane label="违规记录" name="violation">
          <el-table :data="violationList" v-loading="violationLoading" border>
            <el-table-column prop="resourceType" label="类型" width="80">
              <template #default="{ row }">
                <el-tag v-if="row.resourceType === 'lab'" type="success" size="small">场地</el-tag>
                <el-tag v-else-if="row.resourceType === 'equipment'" type="warning" size="small">设备</el-tag>
                <el-tag v-else-if="row.resourceType === 'consumable'" type="info" size="small">耗材</el-tag>
                <el-tag v-else type="info" size="small">{{ row.resourceTypeText || '未知' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="resourceName" label="资源名称" show-overflow-tooltip />
            <el-table-column prop="violationType" label="违规类型" width="100">
              <template #default="{ row }">
                <el-tag type="danger">{{ row.violationTypeText || getViolationTypeName(row.violationType) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="violationDesc" label="违规描述" show-overflow-tooltip />
            <el-table-column label="处罚措施" width="100">
              <template #default="{ row }">
                <span v-if="row.penaltyType">{{ row.penaltyTypeText || getPenaltyTypeName(row.penaltyType) }}</span>
                <span v-else>-</span>
              </template>
            </el-table-column>
            <el-table-column prop="penaltyScore" label="扣分" width="80">
              <template #default="{ row }">
                <span>{{ row.penaltyScore || '-' }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag v-if="row.status === 'PENDING'" type="warning" size="small">待处理</el-tag>
                <el-tag v-else-if="row.status === 'RESOLVED'" type="success" size="small">已处理</el-tag>
                <span v-else>{{ row.statusText || '未知' }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="记录时间" width="160">
              <template #default="{ row }">
                {{ formatDateTime(row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100">
              <template #default="{ row }">
                <el-button type="primary" size="small" @click="handleViewViolation(row)">详情</el-button>
              </template>
            </el-table-column>
          </el-table>

          <el-pagination
            v-model:current-page="violationPagination.page"
            v-model:page-size="violationPagination.size"
            :total="violationPagination.total"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="loadViolationData"
            @current-change="loadViolationData"
            style="margin-top: 20px"
          />
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 使用详情弹窗 -->
    <el-dialog v-model="detailDialogVisible" title="使用详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="资源类型">{{ currentRecord?.resourceTypeName || getTypeName(currentRecord?.resourceType) }}</el-descriptions-item>
        <el-descriptions-item label="资源名称">{{ currentRecord?.resourceName }}</el-descriptions-item>
        <el-descriptions-item label="使用时间" :span="2">{{ formatDateTime(currentRecord?.startTime) }} ~ {{ formatDateTime(currentRecord?.endTime) }}</el-descriptions-item>
        <el-descriptions-item label="使用内容" :span="2">{{ currentRecord?.usageContent }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDateTime(currentRecord?.createTime) }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 违规详情弹窗 -->
    <el-dialog v-model="violationDialogVisible" title="违规详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="资源类型">{{ currentViolation?.resourceTypeText || getResourceTypeName(currentViolation?.resourceType) }}</el-descriptions-item>
        <el-descriptions-item label="资源名称">{{ currentViolation?.resourceName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="违规类型">{{ currentViolation?.violationTypeText || getViolationTypeName(currentViolation?.violationType) }}</el-descriptions-item>
        <el-descriptions-item label="记录时间">{{ formatDateTime(currentViolation?.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="违规描述" :span="2">{{ currentViolation?.violationDesc }}</el-descriptions-item>
        <el-descriptions-item label="处罚类型">{{ currentViolation?.penaltyTypeText || '-' }}</el-descriptions-item>
        <el-descriptions-item label="扣分分数">{{ currentViolation?.penaltyScore || '-' }}</el-descriptions-item>
        <el-descriptions-item label="禁用天数">{{ currentViolation?.penaltyDays || '-' }}</el-descriptions-item>
        <el-descriptions-item label="处理状态">{{ currentViolation?.statusText || getViolationStatusName(currentViolation?.status) }}</el-descriptions-item>
        <el-descriptions-item label="处理人">{{ currentViolation?.handlerName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="处理意见" :span="2">{{ currentViolation?.handleComment || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { getUsageRecords } from '@/api/usageRecord'
import { getMyViolations } from '@/api/violation'

export default {
  name: 'UsageRecords',
  setup() {
    const activeTab = ref('history')
    const loading = ref(false)
    const violationLoading = ref(false)
    const recordList = ref([])
    const violationList = ref([])
    const detailDialogVisible = ref(false)
    const violationDialogVisible = ref(false)
    const currentRecord = ref(null)
    const currentViolation = ref(null)

    const searchForm = reactive({
      resourceType: '',
      dateRange: []
    })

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

    const loadData = async () => {
      loading.value = true
      try {
        const params = {
          pageNum: pagination.page,
          pageSize: pagination.size,
          resourceType: searchForm.resourceType
        }
        if (searchForm.dateRange && searchForm.dateRange.length === 2) {
          params.startDate = searchForm.dateRange[0]
          params.endDate = searchForm.dateRange[1]
        }
        const res = await getUsageRecords(params)
        // 后端返回的是 PageResult 对象，字段是 list 和 total
        recordList.value = res.data.list || []
        pagination.total = res.data.total || 0
      } catch (error) {
        console.error('加载数据失败:', error)
        ElMessage.error('加载数据失败')
      } finally {
        loading.value = false
      }
    }

    const loadViolationData = async () => {
      violationLoading.value = true
      try {
        const res = await getMyViolations({
          pageNum: violationPagination.page,
          pageSize: violationPagination.size
        })
        // 后端返回的是 PageResult 对象，字段是 list 和 total
        violationList.value = res.data.list || []
        violationPagination.total = res.data.total || 0
      } catch (error) {
        console.error('加载违规记录失败:', error)
        ElMessage.error('加载违规记录失败')
      } finally {
        violationLoading.value = false
      }
    }

    const handleSearch = () => {
      pagination.page = 1
      loadData()
    }

    const handleReset = () => {
      searchForm.resourceType = ''
      searchForm.dateRange = []
      handleSearch()
    }

    const handleViewDetail = (row) => {
      currentRecord.value = row
      detailDialogVisible.value = true
    }

    const handleViewViolation = (row) => {
      currentViolation.value = row
      violationDialogVisible.value = true
    }

    watch(activeTab, (val) => {
      if (val === 'violation') {
        loadViolationData()
      }
    })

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

    const getViolationTypeName = (type) => {
      const map = {
        'damage': '设备损坏',
        'late_return': '逾期归还',
        'misuse': '违规使用',
        'safety': '安全违规',
        'other': '其他'
      }
      return map[type] || type || '未知'
    }

    const getViolationStatusName = (status) => {
      const map = {
        'PENDING': '待处理',
        'RESOLVED': '已处理'
      }
      return map[status] || status || '未知'
    }

    const getPenaltyTypeName = (type) => {
      const map = {
        'warning': '警告',
        'ban': '禁用',
        'score': '扣分'
      }
      return map[type] || type || '-'
    }

    const getResourceTypeName = (type) => {
      const map = {
        'lab': '场地',
        'equipment': '设备',
        'consumable': '耗材'
      }
      return map[type] || type || '-'
    }

    const getPenaltyText = (row) => {
      if (!row) return '-'
      if (!row.penaltyType) return '-'
      return row.penaltyTypeText || getPenaltyTypeName(row.penaltyType)
    }

    onMounted(() => {
      loadData()
    })

    return {
      activeTab,
      loading,
      violationLoading,
      recordList,
      violationList,
      detailDialogVisible,
      violationDialogVisible,
      currentRecord,
      currentViolation,
      searchForm,
      pagination,
      violationPagination,
      loadData,
      loadViolationData,
      handleSearch,
      handleReset,
      handleViewDetail,
      handleViewViolation,
      formatDateTime,
      getTypeName,
      getViolationTypeName,
      getViolationStatusName,
      getPenaltyTypeName,
      getPenaltyText,
      getResourceTypeName
    }
  }
}
</script>

<style scoped>
.usage-records {
  padding: 20px;
}
</style>