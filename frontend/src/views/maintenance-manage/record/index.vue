<template>
  <div class="maintenance-record">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>维护记录录入</span>
          <el-button type="primary" @click="handleAdd">新增记录</el-button>
        </div>
      </template>
      
      <!-- 搜索表单 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="设备名称">
          <el-input v-model="queryParams.equipmentName" placeholder="请输入设备名称" clearable />
        </el-form-item>
        <el-form-item label="维护日期">
          <el-date-picker
            v-model="queryParams.maintenanceDate"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="维护类型">
          <el-select v-model="queryParams.maintenanceType" placeholder="请选择类型" clearable>
            <el-option label="日常维护" value="DAILY" />
            <el-option label="定期维护" value="SCHEDULED" />
            <el-option label="故障维修" value="REPAIR" />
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
        <el-table-column prop="maintenanceType" label="维护类型" width="100">
          <template #default="{ row }">
            {{ getMaintenanceTypeText(row.maintenanceType) }}
          </template>
        </el-table-column>
        <el-table-column prop="maintenanceDate" label="维护日期" width="120" />
        <el-table-column prop="executorName" label="执行人" width="100" />
        <el-table-column prop="duration" label="耗时(小时)" width="100" />
        <el-table-column prop="cost" label="费用(元)" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="维护内容" min-width="200" show-overflow-tooltip />
        <el-table-column label="操作" width="180" fixed="right">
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
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="设备" prop="equipmentId">
          <el-select v-model="form.equipmentId" placeholder="请选择设备" filterable>
            <el-option v-for="item in equipments" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="维护类型" prop="maintenanceType">
          <el-radio-group v-model="form.maintenanceType">
            <el-radio label="DAILY">日常维护</el-radio>
            <el-radio label="SCHEDULED">定期维护</el-radio>
            <el-radio label="REPAIR">故障维修</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="维护日期" prop="maintenanceDate">
          <el-date-picker v-model="form.maintenanceDate" type="date" placeholder="请选择维护日期" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="执行人" prop="executorId">
          <el-select v-model="form.executorId" placeholder="请选择执行人" filterable>
            <el-option v-for="item in users" :key="item.id" :label="item.realName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="耗时(小时)">
          <el-input-number v-model="form.duration" :min="0" :precision="1" />
        </el-form-item>
        <el-form-item label="费用(元)">
          <el-input-number v-model="form.cost" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="维护内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="4" placeholder="请输入维护内容" />
        </el-form-item>
        <el-form-item label="维护结果">
          <el-input v-model="form.result" type="textarea" :rows="3" placeholder="请输入维护结果" />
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
const dialogTitle = ref('新增记录')
const formRef = ref(null)

const queryParams = reactive({
  page: 1,
  size: 10,
  equipmentName: '',
  maintenanceDate: null,
  maintenanceType: ''
})

const form = reactive({
  id: null,
  equipmentId: null,
  maintenanceType: 'DAILY',
  maintenanceDate: '',
  executorId: null,
  duration: 0,
  cost: 0,
  content: '',
  result: '',
  remark: ''
})

const rules = {
  equipmentId: [{ required: true, message: '请选择设备', trigger: 'change' }],
  maintenanceType: [{ required: true, message: '请选择维护类型', trigger: 'change' }],
  maintenanceDate: [{ required: true, message: '请选择维护日期', trigger: 'change' }],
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
    const res = await api.maintenanceRecord.list(queryParams)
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
  queryParams.maintenanceDate = null
  queryParams.maintenanceType = ''
  handleSearch()
}

const handleAdd = () => {
  dialogTitle.value = '新增记录'
  Object.assign(form, {
    id: null,
    equipmentId: null,
    maintenanceType: 'DAILY',
    maintenanceDate: '',
    executorId: null,
    duration: 0,
    cost: 0,
    content: '',
    result: '',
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
  dialogTitle.value = '编辑记录'
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该记录吗？', '提示', {
      type: 'warning'
    })
    await api.maintenanceRecord.delete(row.id)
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
      await api.maintenanceRecord.update(form)
      ElMessage.success('更新成功')
    } else {
      await api.maintenanceRecord.create(form)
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

const getMaintenanceTypeText = (type) => {
  const map = {
    'DAILY': '日常维护',
    'SCHEDULED': '定期维护',
    'REPAIR': '故障维修'
  }
  return map[type] || type
}

const getStatusType = (status) => {
  const map = {
    'PENDING': 'warning',
    'IN_PROGRESS': 'primary',
    'COMPLETED': 'success'
  }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = {
    'PENDING': '待执行',
    'IN_PROGRESS': '进行中',
    'COMPLETED': '已完成'
  }
  return map[status] || status
}
</script>

<style scoped>
.maintenance-record {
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