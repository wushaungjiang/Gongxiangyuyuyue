<template>
  <div class="reservation-container">
    <!-- 搜索表单 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="queryParams" inline>
        <el-form-item label="资源类型">
          <el-select v-model="queryParams.resourceType" placeholder="请选择资源类型" clearable>
            <el-option label="场地" value="1" />
            <el-option label="设备" value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="预约状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
            <el-option label="待审批" value="0" />
            <el-option label="已通过" value="1" />
            <el-option label="已驳回" value="2" />
            <el-option label="已取消" value="3" />
            <el-option label="已完成" value="4" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>预约列表</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增预约
          </el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="resourceName" label="资源名称" min-width="150" />
        <el-table-column prop="resourceType" label="资源类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.resourceType === '1' ? '' : 'success'">
              {{ row.resourceType === '1' ? '场地' : '设备' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="userName" label="预约人" width="100" />
        <el-table-column prop="startTime" label="开始时间" width="160" />
        <el-table-column prop="endTime" label="结束时间" width="160" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status)">
              {{ getStatusName(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看</el-button>
            <el-button
                type="danger"
                link
                @click="handleCancel(row)"
                v-if="row.status === '0'"
            >
              取消
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
          class="pagination"
      />
    </el-card>

    <!-- 新增预约对话框 -->
    <el-dialog
        v-model="dialogVisible"
        title="新增预约"
        width="600px"
        @close="handleDialogClose"
    >
      <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-width="100px"
      >
        <el-form-item label="资源类型" prop="resourceType">
          <el-select v-model="form.resourceType" placeholder="请选择资源类型" @change="handleResourceTypeChange">
            <el-option label="场地" value="1" />
            <el-option label="设备" value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="资源" prop="resourceId">
          <el-select v-model="form.resourceId" placeholder="请选择资源" filterable style="width: 100%">
            <el-option
                v-for="item in resourceOptions"
                :key="item.id"
                :label="item.name"
                :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="预约时间" prop="timeRange">
          <el-date-picker
              v-model="form.timeRange"
              type="datetimerange"
              range-separator="至"
              start-placeholder="开始时间"
              end-placeholder="结束时间"
              value-format="YYYY-MM-DD HH:mm:ss"
              style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="预约原因" prop="reason">
          <el-input v-model="form.reason" type="textarea" rows="3" placeholder="请输入预约原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">提交预约</el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="预约详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="资源名称">{{ detail.resourceName }}</el-descriptions-item>
        <el-descriptions-item label="资源类型">
          {{ detail.resourceType === '1' ? '场地' : '设备' }}
        </el-descriptions-item>
        <el-descriptions-item label="预约人">{{ detail.userName }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusTag(detail.status)">{{ getStatusName(detail.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ detail.startTime }}</el-descriptions-item>
        <el-descriptions-item label="结束时间">{{ detail.endTime }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detail.createTime }}</el-descriptions-item>
        <el-descriptions-item label="预约原因" :span="2">{{ detail.reason || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getReservationList, getReservationById, submitReservation, cancelReservation } from '@/api/reservation'
import { getAvailableLabRooms } from '@/api/labRoom'
import { getEquipmentList } from '@/api/equipment'

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const detailVisible = ref(false)
const formRef = ref(null)
const detail = ref({})
const resourceOptions = ref([])

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  resourceType: '',
  status: ''
})

const form = reactive({
  resourceType: '',
  resourceId: null,
  timeRange: [],
  reason: ''
})

const rules = {
  resourceType: [{ required: true, message: '请选择资源类型', trigger: 'change' }],
  resourceId: [{ required: true, message: '请选择资源', trigger: 'change' }],
  timeRange: [{ required: true, message: '请选择预约时间', trigger: 'change' }],
  reason: [{ required: true, message: '请输入预约原因', trigger: 'blur' }]
}

const getStatusTag = (status) => {
  const map = { '0': 'warning', '1': 'success', '2': 'danger', '3': 'info', '4': '' }
  return map[status] || ''
}

const getStatusName = (status) => {
  const map = { '0': '待审批', '1': '已通过', '2': '已驳回', '3': '已取消', '4': '已完成' }
  return map[status] || '未知'
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getReservationList(queryParams)
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryParams.pageNum = 1
  loadData()
}

const handleReset = () => {
  queryParams.resourceType = ''
  queryParams.status = ''
  handleQuery()
}

const handleResourceTypeChange = async () => {
  form.resourceId = null
  resourceOptions.value = []

  if (form.resourceType === '1') {
    const res = await getAvailableLabRooms()
    resourceOptions.value = (res.data || []).map(item => ({
      id: item.id,
      name: item.roomName
    }))
  } else if (form.resourceType === '2') {
    const res = await getEquipmentList({ status: '0', pageNum: 1, pageSize: 100 })
    resourceOptions.value = (res.data?.list || []).map(item => ({
      id: item.id,
      name: item.equipName
    }))
  }
}

const handleAdd = () => {
  Object.assign(form, {
    resourceType: '',
    resourceId: null,
    timeRange: [],
    reason: ''
  })
  resourceOptions.value = []
  dialogVisible.value = true
}

const handleView = async (row) => {
  try {
    const res = await getReservationById(row.id)
    detail.value = res.data
    detailVisible.value = true
  } catch (error) {
    console.error('获取预约详情失败', error)
  }
}

const handleCancel = async (row) => {
  await ElMessageBox.confirm('确定要取消该预约吗？', '提示', {
    type: 'warning'
  })
  await cancelReservation(row.id)
  ElMessage.success('取消成功')
  loadData()
}

const handleDialogClose = () => {
  formRef.value?.resetFields()
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    const data = {
      resourceType: form.resourceType,
      resourceId: form.resourceId,
      startTime: form.timeRange[0],
      endTime: form.timeRange[1],
      reason: form.reason
    }
    await submitReservation(data)
    ElMessage.success('预约提交成功')
    dialogVisible.value = false
    loadData()
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.reservation-container {
  .search-card {
    margin-bottom: 20px;
  }

  .table-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .pagination {
      margin-top: 20px;
      justify-content: flex-end;
    }
  }
}
</style>
