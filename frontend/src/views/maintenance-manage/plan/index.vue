<template>
  <div class="maintenance-plan">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>设备维护计划</span>
          <el-button type="primary" @click="handleAdd">新增计划</el-button>
        </div>
      </template>
      
      <!-- 搜索表单 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="设备名称">
          <el-input v-model="queryParams.equipmentName" placeholder="请输入设备名称" clearable />
        </el-form-item>
        <el-form-item label="计划状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
            <el-option label="待执行" value="PENDING" />
            <el-option label="执行中" value="ACTIVE" />
            <el-option label="已暂停" value="PAUSED" />
            <el-option label="已完成" value="COMPLETED" />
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
        <el-table-column prop="equipmentName" label="设备名称" width="150" />
        <el-table-column prop="planName" label="计划名称" width="150" />
        <el-table-column prop="cycleType" label="周期类型" width="100">
          <template #default="{ row }">
            {{ getCycleTypeText(row.cycleType) }}
          </template>
        </el-table-column>
        <el-table-column prop="nextMaintenanceTime" label="下次维护时间" width="160" />
        <el-table-column prop="executorName" label="执行人" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="150" show-overflow-tooltip />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">详情</el-button>
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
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
    
    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
        <el-form-item label="设备" prop="equipmentId">
          <el-select v-model="form.equipmentId" placeholder="请选择设备" filterable>
            <el-option v-for="item in equipments" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="计划名称" prop="planName">
          <el-input v-model="form.planName" placeholder="请输入计划名称" />
        </el-form-item>
        <el-form-item label="周期类型" prop="cycleType">
          <el-radio-group v-model="form.cycleType">
            <el-radio label="DAILY">每日</el-radio>
            <el-radio label="WEEKLY">每周</el-radio>
            <el-radio label="MONTHLY">每月</el-radio>
            <el-radio label="QUARTERLY">每季度</el-radio>
            <el-radio label="YEARLY">每年</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="开始日期" prop="startDate">
          <el-date-picker v-model="form.startDate" type="date" placeholder="请选择开始日期" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="执行人" prop="executorId">
          <el-select v-model="form.executorId" placeholder="请选择执行人" filterable>
            <el-option v-for="item in users" :key="item.id" :label="item.realName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="维护内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="4" placeholder="请输入维护内容" />
        </el-form-item>
        <el-form-item label="提前提醒天数">
          <el-input-number v-model="form.remindDays" :min="0" :max="30" />
          <span style="margin-left: 10px; color: #999;">天</span>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as maintenanceManageApi from '@/api/maintenanceManage'
import * as equipmentApi from '@/api/equipment'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const equipments = ref([])
const users = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('新增计划')
const formRef = ref(null)

const queryParams = reactive({
  page: 1,
  size: 10,
  equipmentName: '',
  status: ''
})

const form = reactive({
  id: null,
  equipmentId: null,
  planName: '',
  cycleType: 'MONTHLY',
  startDate: '',
  executorId: null,
  content: '',
  remindDays: 3,
  remark: ''
})

const rules = {
  equipmentId: [{ required: true, message: '请选择设备', trigger: 'change' }],
  planName: [{ required: true, message: '请输入计划名称', trigger: 'blur' }],
  cycleType: [{ required: true, message: '请选择周期类型', trigger: 'change' }],
  startDate: [{ required: true, message: '请选择开始日期', trigger: 'change' }],
  executorId: [{ required: true, message: '请选择执行人', trigger: 'change' }],
  content: [{ required: true, message: '请输入维护内容', trigger: 'blur' }]
}

onMounted(() => {
  loadEquipments()
  loadUsers()
  loadData()
})

const loadEquipments = async () => {
  try {
    const res = await api.equipment.list({ page: 1, size: 1000 })
    equipments.value = res.data?.records || []
  } catch (error) {
    console.error('加载设备列表失败', error)
  }
}

const loadUsers = async () => {
  try {
    const res = await api.user.list({ page: 1, size: 1000 })
    users.value = res.data?.records || []
  } catch (error) {
    console.error('加载用户列表失败', error)
  }
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await api.maintenancePlan.list(queryParams)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryParams.page = 1
  loadData()
}

const handleReset = () => {
  queryParams.equipmentName = ''
  queryParams.status = ''
  handleSearch()
}

const handleAdd = () => {
  dialogTitle.value = '新增计划'
  Object.assign(form, {
    id: null,
    equipmentId: null,
    planName: '',
    cycleType: 'MONTHLY',
    startDate: '',
    executorId: null,
    content: '',
    remindDays: 3,
    remark: ''
  })
  dialogVisible.value = true
}

const handleView = (row) => {
  dialogTitle.value = '查看详情'
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑计划'
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该计划吗？', '提示', {
      type: 'warning'
    })
    await api.maintenancePlan.delete(row.id)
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
    if (form.id) {
      await api.maintenancePlan.update(form)
      ElMessage.success('更新成功')
    } else {
      await api.maintenancePlan.create(form)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error('操作失败')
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

const getCycleTypeText = (type) => {
  const map = {
    'DAILY': '每日',
    'WEEKLY': '每周',
    'MONTHLY': '每月',
    'QUARTERLY': '每季度',
    'YEARLY': '每年'
  }
  return map[type] || type
}

const getStatusType = (status) => {
  const map = {
    'PENDING': 'warning',
    'ACTIVE': 'success',
    'PAUSED': 'info',
    'COMPLETED': 'default'
  }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = {
    'PENDING': '待执行',
    'ACTIVE': '执行中',
    'PAUSED': '已暂停',
    'COMPLETED': '已完成'
  }
  return map[status] || status
}
</script>

<style scoped>
.maintenance-plan {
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