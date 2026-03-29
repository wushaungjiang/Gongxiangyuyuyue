<template>
  <div class="consumable-pickup">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>耗材领用登记</span>
          <el-button type="primary" @click="handleAdd">申请领用</el-button>
        </div>
      </template>
      
      <!-- 搜索表单 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="耗材名称">
          <el-input v-model="queryParams.consumableName" placeholder="请输入耗材名称" clearable />
        </el-form-item>
        <el-form-item label="申请人">
          <el-input v-model="queryParams.applicantName" placeholder="请输入申请人姓名" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
            <el-option label="待审批" value="PENDING" />
            <el-option label="已批准" value="APPROVED" />
            <el-option label="已拒绝" value="REJECTED" />
            <el-option label="已领取" value="COLLECTED" />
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
        <el-table-column prop="quantity" label="申请数量" width="100" />
        <el-table-column prop="unit" label="单位" width="80" />
        <el-table-column prop="applicantName" label="申请人" width="100" />
        <el-table-column prop="applyTime" label="申请时间" width="160" />
        <el-table-column prop="purpose" label="用途" min-width="200" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">详情</el-button>
            <el-button v-if="row.status === 'PENDING'" type="success" link @click="handleApprove(row)">审批</el-button>
            <el-button v-if="row.status === 'APPROVED'" type="warning" link @click="handleCollect(row)">确认领取</el-button>
            <el-button v-if="row.status === 'PENDING'" type="danger" link @click="handleDelete(row)">删除</el-button>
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
    
    <!-- 新增对话框 -->
    <el-dialog v-model="dialogVisible" title="申请耗材领用" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="耗材" prop="consumableId">
          <el-select v-model="form.consumableId" placeholder="请选择耗材" filterable @change="handleConsumableChange">
            <el-option v-for="item in consumables" :key="item.id" :label="`${item.name} (库存: ${item.stock})`" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="申请数量" prop="quantity">
          <el-input-number v-model="form.quantity" :min="1" :max="maxStock" />
          <span style="margin-left: 10px; color: #999;">最大可领: {{ maxStock }}</span>
        </el-form-item>
        <el-form-item label="用途" prop="purpose">
          <el-input v-model="form.purpose" type="textarea" :rows="3" placeholder="请输入用途说明" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">提交申请</el-button>
      </template>
    </el-dialog>
    
    <!-- 审批对话框 -->
    <el-dialog v-model="approveDialogVisible" title="审批领用申请" width="500px">
      <el-form :model="approveForm" ref="approveFormRef" label-width="80px">
        <el-form-item label="审批结果">
          <el-radio-group v-model="approveForm.approved">
            <el-radio :label="true">批准</el-radio>
            <el-radio :label="false">拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审批意见">
          <el-input v-model="approveForm.comment" type="textarea" :rows="3" placeholder="请输入审批意见" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="approveDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitApprove">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as usageManageApi from '@/api/usageManage'
import * as consumableApi from '@/api/consumable'
import * as userApi from '@/api/user'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const consumables = ref([])
const dialogVisible = ref(false)
const approveDialogVisible = ref(false)
const formRef = ref(null)
const approveFormRef = ref(null)
const currentRow = ref(null)

const queryParams = reactive({
  page: 1,
  size: 10,
  consumableName: '',
  applicantName: '',
  status: ''
})

const form = reactive({
  consumableId: null,
  quantity: 1,
  purpose: '',
  remark: ''
})

const approveForm = reactive({
  approved: true,
  comment: ''
})

const rules = {
  consumableId: [{ required: true, message: '请选择耗材', trigger: 'change' }],
  quantity: [{ required: true, message: '请输入申请数量', trigger: 'blur' }],
  purpose: [{ required: true, message: '请输入用途说明', trigger: 'blur' }]
}

const maxStock = computed(() => {
  const consumable = consumables.value.find(c => c.id === form.consumableId)
  return consumable?.stock || 0
})

onMounted(() => {
  loadConsumables()
  loadData()
})

const loadConsumables = async () => {
  try {
    const res = await consumableApi.getConsumableList({ page: 1, size: 1000 })
    consumables.value = res.data?.records || []
  } catch (error) {
    console.error('加载耗材列表失败', error)
  }
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await api.consumablePickup.list(queryParams)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const handleConsumableChange = () => {
  form.quantity = 1
}

const handleSearch = () => {
  queryParams.page = 1
  loadData()
}

const handleReset = () => {
  queryParams.consumableName = ''
  queryParams.applicantName = ''
  queryParams.status = ''
  handleSearch()
}

const handleAdd = () => {
  Object.assign(form, {
    consumableId: null,
    quantity: 1,
    purpose: '',
    remark: ''
  })
  dialogVisible.value = true
}

const handleView = (row) => {
  ElMessageBox.alert(`
    <p><strong>耗材名称：</strong>${row.consumableName}</p>
    <p><strong>申请数量：</strong>${row.quantity} ${row.unit}</p>
    <p><strong>申请人：</strong>${row.applicantName}</p>
    <p><strong>申请时间：</strong>${row.applyTime}</p>
    <p><strong>用途：</strong>${row.purpose}</p>
    <p><strong>状态：</strong>${getStatusText(row.status)}</p>
    <p><strong>备注：</strong>${row.remark || '-'}</p>
  `, '领用详情', {
    dangerouslyUseHTMLString: true,
    confirmButtonText: '确定'
  })
}

const handleApprove = (row) => {
  currentRow.value = row
  approveForm.approved = true
  approveForm.comment = ''
  approveDialogVisible.value = true
}

const handleSubmitApprove = async () => {
  try {
    await api.consumablePickup.approve({
      id: currentRow.value.id,
      approved: approveForm.approved,
      comment: approveForm.comment
    })
    ElMessage.success('审批成功')
    approveDialogVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error('审批失败')
  }
}

const handleCollect = async (row) => {
  try {
    await ElMessageBox.confirm('确认该耗材已被领取？', '提示', {
      type: 'warning'
    })
    await api.consumablePickup.collect(row.id)
    ElMessage.success('确认领取成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该申请吗？', '提示', {
      type: 'warning'
    })
    await api.consumablePickup.delete(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    await api.consumablePickup.create(form)
    ElMessage.success('申请提交成功')
    dialogVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error('提交失败')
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

const getStatusType = (status) => {
  const map = {
    'PENDING': 'warning',
    'APPROVED': 'success',
    'REJECTED': 'danger',
    'COLLECTED': 'info'
  }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = {
    'PENDING': '待审批',
    'APPROVED': '已批准',
    'REJECTED': '已拒绝',
    'COLLECTED': '已领取'
  }
  return map[status] || status
}
</script>

<style scoped>
.consumable-pickup {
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
</style>