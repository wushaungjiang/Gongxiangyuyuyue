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
                <el-tag v-if="row.resourceType === 'LAB_ROOM'" type="success" size="small">场地</el-tag>
                <el-tag v-else-if="row.resourceType === 'EQUIPMENT'" type="warning" size="small">设备</el-tag>
                <el-tag v-else-if="row.resourceType === 'CONSUMABLE'" type="info" size="small">耗材</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="resourceName" label="资源名称" />
            <el-table-column prop="useDate" label="使用日期" width="120" />
            <el-table-column label="使用时间" width="120">
              <template #default="{ row }">
                {{ row.startTime }} - {{ row.endTime }}
              </template>
            </el-table-column>
            <el-table-column prop="quantity" label="数量" width="80" />
            <el-table-column prop="purpose" label="使用目的" show-overflow-tooltip />
            <el-table-column prop="status" label="状态" width="80">
              <template #default="{ row }">
                <el-tag v-if="row.status === 'COMPLETED'" type="success">已完成</el-tag>
                <el-tag v-else-if="row.status === 'CANCELLED'" type="info">已取消</el-tag>
                <el-tag v-else-if="row.status === 'VIOLATION'" type="danger">违规</el-tag>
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
                <el-tag v-if="row.resourceType === 'LAB_ROOM'" type="success" size="small">场地</el-tag>
                <el-tag v-else-if="row.resourceType === 'EQUIPMENT'" type="warning" size="small">设备</el-tag>
                <el-tag v-else-if="row.resourceType === 'CONSUMABLE'" type="info" size="small">耗材</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="resourceName" label="资源名称" />
            <el-table-column prop="violationType" label="违规类型" width="120">
              <template #default="{ row }">
                <el-tag v-if="row.violationType === 'OVERTIME'" type="warning">超时使用</el-tag>
                <el-tag v-else-if="row.violationType === 'DAMAGE'" type="danger">设备损坏</el-tag>
                <el-tag v-else-if="row.violationType === 'WASTE'" type="warning">耗材浪费</el-tag>
                <el-tag v-else-if="row.violationType === 'OTHER'" type="info">其他</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="description" label="违规描述" show-overflow-tooltip />
            <el-table-column prop="penalty" label="处罚措施" />
            <el-table-column prop="createTime" label="记录时间" width="160" />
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
        <el-descriptions-item label="资源类型">{{ currentRecord?.resourceTypeName }}</el-descriptions-item>
        <el-descriptions-item label="资源名称">{{ currentRecord?.resourceName }}</el-descriptions-item>
        <el-descriptions-item label="使用日期">{{ currentRecord?.useDate }}</el-descriptions-item>
        <el-descriptions-item label="使用时间">{{ currentRecord?.startTime }} - {{ currentRecord?.endTime }}</el-descriptions-item>
        <el-descriptions-item label="数量">{{ currentRecord?.quantity }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ currentRecord?.statusName }}</el-descriptions-item>
        <el-descriptions-item label="使用目的" :span="2">{{ currentRecord?.purpose }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ currentRecord?.remark }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 违规详情弹窗 -->
    <el-dialog v-model="violationDialogVisible" title="违规详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="资源类型">{{ currentViolation?.resourceTypeName }}</el-descriptions-item>
        <el-descriptions-item label="资源名称">{{ currentViolation?.resourceName }}</el-descriptions-item>
        <el-descriptions-item label="违规类型">{{ currentViolation?.violationTypeName }}</el-descriptions-item>
        <el-descriptions-item label="记录时间">{{ currentViolation?.createTime }}</el-descriptions-item>
        <el-descriptions-item label="违规描述" :span="2">{{ currentViolation?.description }}</el-descriptions-item>
        <el-descriptions-item label="处罚措施" :span="2">{{ currentViolation?.penalty }}</el-descriptions-item>
        <el-descriptions-item label="处理状态">{{ currentViolation?.handleStatusName }}</el-descriptions-item>
        <el-descriptions-item label="处理结果">{{ currentViolation?.handleResult }}</el-descriptions-item>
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
          page: pagination.page,
          size: pagination.size,
          resourceType: searchForm.resourceType
        }
        if (searchForm.dateRange && searchForm.dateRange.length === 2) {
          params.startDate = searchForm.dateRange[0]
          params.endDate = searchForm.dateRange[1]
        }
        const res = await getUsageRecords(params)
        recordList.value = res.data.content
        pagination.total = res.data.totalElements
      } catch (error) {
        ElMessage.error('加载数据失败')
      } finally {
        loading.value = false
      }
    }

    const loadViolationData = async () => {
      violationLoading.value = true
      try {
        const res = await getMyViolations({
          page: violationPagination.page,
          size: violationPagination.size
        })
        violationList.value = res.data.content
        violationPagination.total = res.data.totalElements
      } catch (error) {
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
      handleViewViolation
    }
  }
}
</script>

<style scoped>
.usage-records {
  padding: 20px;
}
</style>