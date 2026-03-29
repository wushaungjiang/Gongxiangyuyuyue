<template>
  <div class="approval-container">
    <!-- 类型选择 -->
    <el-card class="search-card" shadow="never">
      <el-tabs v-model="activeType" @tab-change="loadData">
        <el-tab-pane label="场地/设备预约审批" name="reservation"></el-tab-pane>
        <el-tab-pane label="耗材预约审批" name="consumable"></el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 搜索表单 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="queryParams" inline>
        <el-form-item>
          <el-button type="primary" @click="loadData">
            <el-icon><Search /></el-icon>
            刷新
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>{{ activeType === 'consumable' ? '待审批列表' : '待审批列表' }}</span>
          <el-button
              type="success"
              :disabled="!selectedRows.length"
              @click="handleBatchApprove('1')"
          >
            <el-icon><Check /></el-icon>
            批量通过
          </el-button>
        </div>
      </template>

      <el-table
          :data="tableData"
          v-loading="loading"
          stripe
          @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="100" v-if="activeType === 'consumable'" />
        <el-table-column prop="reservationId" label="预约ID" width="100" v-if="activeType !== 'consumable'" />
        <el-table-column :prop="activeType === 'consumable' ? 'consumableName' : 'resourceName'" :label="activeType === 'consumable' ? '耗材名称' : '资源名称'" min-width="150" />
        <el-table-column prop="userName" label="预约人" width="100" />
        <el-table-column prop="quantity" label="数量" width="80" v-if="activeType === 'consumable'" />
        <el-table-column prop="startTime" label="申请时间" width="160" v-if="activeType === 'consumable'" />
        <el-table-column prop="startTime" label="开始时间" width="160" v-if="activeType !== 'consumable'" />
        <el-table-column prop="endTime" label="结束时间" width="160" v-if="activeType !== 'consumable'" />
        <el-table-column prop="createTime" label="创建时间" width="160" v-if="activeType === 'consumable'" />
        <el-table-column prop="purpose" label="用途" min-width="150" v-if="activeType === 'consumable'" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="success" link @click="handleApprove(row, '1')">通过</el-button>
            <el-button type="danger" link @click="handleApprove(row, '2')">驳回</el-button>
            <el-button type="primary" link @click="handleView(row)">详情</el-button>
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

    <!-- 审批对话框 -->
    <el-dialog v-model="approveVisible" :title="approveTitle" width="400px">
      <el-form :model="approveForm" label-width="80px">
        <el-form-item label="审批意见">
          <el-input
              v-model="approveForm.comment"
              type="textarea"
              rows="3"
              placeholder="请输入审批意见（可选）"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="approveVisible = false">取消</el-button>
        <el-button
            :type="approveForm.status === '1' ? 'success' : 'danger'"
            :loading="approveLoading"
            @click="handleApproveSubmit"
        >
          {{ approveForm.status === '1' ? '通过' : '驳回' }}
        </el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" :title="activeType === 'consumable' ? '耗材预约详情' : '预约详情'" width="600px">
      <el-descriptions :column="2" border v-if="activeType === 'consumable'">
        <el-descriptions-item label="ID">{{ detail.id }}</el-descriptions-item>
        <el-descriptions-item label="耗材名称">{{ detail.consumableName }}</el-descriptions-item>
        <el-descriptions-item label="预约人">{{ detail.userName }}</el-descriptions-item>
        <el-descriptions-item label="数量">{{ detail.quantity }}</el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ detail.startTime }}</el-descriptions-item>
        <el-descriptions-item label="用途" :span="2">{{ detail.purpose || '-' }}</el-descriptions-item>
      </el-descriptions>
      <el-descriptions :column="2" border v-else>
        <el-descriptions-item label="预约ID">{{ detail.id }}</el-descriptions-item>
        <el-descriptions-item label="资源名称">{{ detail.resourceName }}</el-descriptions-item>
        <el-descriptions-item label="预约人">{{ detail.userName }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ detail.phone }}</el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ detail.startTime }}</el-descriptions-item>
        <el-descriptions-item label="结束时间">{{ detail.endTime }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detail.createTime }}</el-descriptions-item>
        <el-descriptions-item label="预约原因" :span="2">{{ detail.purpose || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getPendingApprovals, approveReservation, batchApprove, getReservationById } from '@/api/approval'
import { getReservationById as getReservationDetail } from '@/api/reservation'
import { getConsumablePendingApprovals, approveConsumableReservation } from '@/api/consumable'

const loading = ref(false)
const approveLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const selectedRows = ref([])
const approveVisible = ref(false)
const detailVisible = ref(false)
const detail = ref({})
const activeType = ref('reservation') // 'reservation' 或 'consumable'

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

const approveForm = reactive({
  reservationId: null,
  status: '',
  comment: ''
})

const approveTitle = computed(() => {
  return approveForm.status === '1' ? '审批通过' : '审批驳回'
})

const loadData = async () => {
  loading.value = true
  try {
    if (activeType.value === 'consumable') {
      // 加载耗材预约审批数据
      const res = await getConsumablePendingApprovals(queryParams)
      tableData.value = res.data?.list || []
      total.value = res.data?.total || 0
    } else {
      // 加载场地/设备预约审批数据
      const res = await getPendingApprovals(queryParams)
      tableData.value = res.data?.list || []
      total.value = res.data?.total || 0
    }
  } finally {
    loading.value = false
  }
}

const handleSelectionChange = (rows) => {
  selectedRows.value = rows
}

const handleApprove = (row, status) => {
  if (activeType.value === 'consumable') {
    approveForm.reservationId = row.id
    approveForm.status = status
    approveForm.comment = ''
    approveVisible.value = true
  } else {
    approveForm.reservationId = row.reservationId || row.id
    approveForm.status = status
    approveForm.comment = ''
    approveVisible.value = true
  }
}

const handleApproveSubmit = async () => {
  approveLoading.value = true
  try {
    if (activeType.value === 'consumable') {
      // 耗材预约审批
      await approveConsumableReservation({
        id: approveForm.reservationId,
        status: approveForm.status,
        comment: approveForm.comment
      })
    } else {
      // 场地/设备预约审批
      await approveReservation(approveForm)
    }
    ElMessage.success(approveForm.status === '1' ? '审批通过成功' : '审批驳回成功')
    approveVisible.value = false
    loadData()
  } finally {
    approveLoading.value = false
  }
}

const handleBatchApprove = async (status) => {
  if (!selectedRows.value.length) {
    ElMessage.warning('请选择要审批的记录')
    return
  }

  if (activeType.value === 'consumable') {
    // 耗材预约批量审批
    const ids = selectedRows.value.map(row => row.id)
    for (const id of ids) {
      await approveConsumableReservation({
        id: id,
        status: status,
        comment: ''
      })
    }
  } else {
    // 场地/设备预约批量审批
    const ids = selectedRows.value.map(row => row.reservationId || row.id)
    await batchApprove({
      reservationIds: ids,
      status: status,
      comment: ''
    })
  }
  ElMessage.success('批量审批成功')
  loadData()
}

const handleView = async (row) => {
  try {
    if (activeType.value === 'consumable') {
      // 耗材预约详情
      detail.value = {
        id: row.id,
        consumableName: row.consumableName,
        userName: row.userName,
        quantity: row.quantity,
        purpose: row.purpose,
        startTime: row.startTime,
        status: row.status
      }
    } else {
      // 场地/设备预约详情
      const res = await getReservationDetail(row.reservationId || row.id)
      detail.value = res.data
    }
    detailVisible.value = true
  } catch (error) {
    console.error('获取详情失败', error)
  }
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.approval-container {
  .search-card {
    margin-bottom: 20px;
  }

  .table-card {
    .card-header {
      display: flex;
      justify-contzent: space-between;
      align-items: center;
    }

    .pagination {
      margin-top: 20px;
      justify-content: flex-end;
    }
  }
}
</style>