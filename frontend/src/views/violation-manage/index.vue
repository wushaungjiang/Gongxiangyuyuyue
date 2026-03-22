<template>
  <div class="violation-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>违规记录管理</span>
          <el-button type="primary" @click="handleAdd">新增违规记录</el-button>
        </div>
      </template>

      <!-- 搜索表单 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="用户姓名">
          <el-input v-model="searchForm.userName" placeholder="请输入用户姓名" clearable />
        </el-form-item>
        <el-form-item label="用户类型">
          <el-select v-model="searchForm.userType" placeholder="请选择" clearable>
            <el-option label="学生" value="STUDENT" />
            <el-option label="教师" value="TEACHER" />
          </el-select>
        </el-form-item>
        <el-form-item label="违规类型">
          <el-select v-model="searchForm.violationType" placeholder="请选择" clearable>
            <el-option label="超时使用" value="OVERTIME" />
            <el-option label="设备损坏" value="DAMAGE" />
            <el-option label="物品丢失" value="LOSS" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>
        <el-form-item label="违规级别">
          <el-select v-model="searchForm.violationLevel" placeholder="请选择" clearable>
            <el-option label="轻微" value="MINOR" />
            <el-option label="中等" value="MODERATE" />
            <el-option label="严重" value="MAJOR" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择" clearable>
            <el-option label="待处理" value="PENDING" />
            <el-option label="处理中" value="PROCESSING" />
            <el-option label="已完成" value="COMPLETED" />
            <el-option label="已申诉" value="APPEALED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 数据表格 -->
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="userName" label="用户姓名" width="120" />
        <el-table-column prop="userType" label="用户类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.userType === 'STUDENT' ? 'primary' : 'success'">
              {{ row.userType === 'STUDENT' ? '学生' : '教师' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="violationType" label="违规类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getViolationTypeTag(row.violationType)">
              {{ row.violationTypeText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="violationLevel" label="违规级别" width="100">
          <template #default="{ row }">
            <el-tag :type="getViolationLevelTag(row.violationLevel)">
              {{ row.violationLevelText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="违规描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="penaltyType" label="处罚类型" width="120">
          <template #default="{ row }">
            {{ row.penaltyTypeText || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status)">
              {{ row.statusText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看</el-button>
            <el-button type="primary" link @click="handleEdit(row)" v-if="row.status === 'PENDING'">处理</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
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
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="用户" prop="userId">
          <el-select v-model="form.userId" placeholder="请选择用户" filterable>
            <el-option v-for="user in userList" :key="user.id" :label="user.name" :value="user.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="违规类型" prop="violationType">
          <el-select v-model="form.violationType" placeholder="请选择违规类型">
            <el-option label="超时使用" value="OVERTIME" />
            <el-option label="设备损坏" value="DAMAGE" />
            <el-option label="物品丢失" value="LOSS" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>
        <el-form-item label="违规级别" prop="violationLevel">
          <el-select v-model="form.violationLevel" placeholder="请选择违规级别">
            <el-option label="轻微" value="MINOR" />
            <el-option label="中等" value="MODERATE" />
            <el-option label="严重" value="MAJOR" />
          </el-select>
        </el-form-item>
        <el-form-item label="违规描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入违规描述" />
        </el-form-item>
        <el-form-item label="关联预约ID">
          <el-input v-model="form.reservationId" placeholder="请输入关联预约ID（可选）" />
        </el-form-item>
        <el-form-item label="预约类型">
          <el-select v-model="form.reservationType" placeholder="请选择预约类型（可选）" clearable>
            <el-option label="场地预约" value="VENUE" />
            <el-option label="设备预约" value="EQUIPMENT" />
            <el-option label="耗材预约" value="CONSUMABLE" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 处理对话框 -->
    <el-dialog v-model="handleDialogVisible" title="违规处理" width="600px">
      <el-form :model="handleForm" :rules="handleRules" ref="handleFormRef" label-width="100px">
        <el-form-item label="处罚类型" prop="penaltyType">
          <el-select v-model="handleForm.penaltyType" placeholder="请选择处罚类型">
            <el-option label="警告" value="WARNING" />
            <el-option label="暂停预约权限" value="SUSPEND" />
            <el-option label="禁止使用" value="BAN" />
            <el-option label="罚款" value="FINE" />
          </el-select>
        </el-form-item>
        <el-form-item label="处罚详情" prop="penaltyDetail">
          <el-input v-model="handleForm.penaltyDetail" type="textarea" :rows="3" placeholder="请输入处罚详情" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitHandle">确定</el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="违规详情" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="用户姓名">{{ currentRecord.userName }}</el-descriptions-item>
        <el-descriptions-item label="用户类型">{{ currentRecord.userType === 'STUDENT' ? '学生' : '教师' }}</el-descriptions-item>
        <el-descriptions-item label="违规类型">{{ currentRecord.violationTypeText }}</el-descriptions-item>
        <el-descriptions-item label="违规级别">{{ currentRecord.violationLevelText }}</el-descriptions-item>
        <el-descriptions-item label="违规描述" :span="2">{{ currentRecord.description }}</el-descriptions-item>
        <el-descriptions-item label="处罚类型">{{ currentRecord.penaltyTypeText || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ currentRecord.statusText }}</el-descriptions-item>
        <el-descriptions-item label="处罚详情" :span="2">{{ currentRecord.penaltyDetail || '-' }}</el-descriptions-item>
        <el-descriptions-item label="处理人">{{ currentRecord.handlerName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentRecord.createTime }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getViolationList, createViolation, updateViolation, deleteViolation, handleViolation } from '@/api/violation'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('新增违规记录')
const handleDialogVisible = ref(false)
const detailDialogVisible = ref(false)
const currentRecord = ref({})
const formRef = ref(null)
const handleFormRef = ref(null)
const userList = ref([])

const searchForm = reactive({
  userName: '',
  userType: '',
  violationType: '',
  violationLevel: '',
  status: ''
})

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const form = reactive({
  id: null,
  userId: null,
  userName: '',
  userType: 'STUDENT',
  reservationId: null,
  reservationType: '',
  violationType: '',
  violationLevel: 'MINOR',
  description: ''
})

const handleForm = reactive({
  id: null,
  penaltyType: '',
  penaltyDetail: ''
})

const rules = {
  userId: [{ required: true, message: '请选择用户', trigger: 'change' }],
  violationType: [{ required: true, message: '请选择违规类型', trigger: 'change' }],
  violationLevel: [{ required: true, message: '请选择违规级别', trigger: 'change' }],
  description: [{ required: true, message: '请输入违规描述', trigger: 'blur' }]
}

const handleRules = {
  penaltyType: [{ required: true, message: '请选择处罚类型', trigger: 'change' }],
  penaltyDetail: [{ required: true, message: '请输入处罚详情', trigger: 'blur' }]
}

const getViolationTypeTag = (type) => {
  const map = {
    'OVERTIME': 'warning',
    'DAMAGE': 'danger',
    'LOSS': 'danger',
    'OTHER': 'info'
  }
  return map[type] || 'info'
}

const getViolationLevelTag = (level) => {
  const map = {
    'MINOR': 'info',
    'MODERATE': 'warning',
    'MAJOR': 'danger'
  }
  return map[level] || 'info'
}

const getStatusTag = (status) => {
  const map = {
    'PENDING': 'warning',
    'PROCESSING': 'primary',
    'COMPLETED': 'success',
    'APPEALED': 'info'
  }
  return map[status] || 'info'
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getViolationList({
      ...searchForm,
      page: pagination.page - 1,
      size: pagination.size
    })
    if (res.code === 200) {
      tableData.value = res.data.list || []
      pagination.total = res.data.total || 0
    }
  } catch (error) {
    ElMessage.error('获取数据失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.page = 1
  fetchData()
}

const handleReset = () => {
  Object.keys(searchForm).forEach(key => {
    searchForm[key] = ''
  })
  handleSearch()
}

const handleSizeChange = (size) => {
  pagination.size = size
  fetchData()
}

const handlePageChange = (page) => {
  pagination.page = page
  fetchData()
}

const handleAdd = () => {
  dialogTitle.value = '新增违规记录'
  Object.keys(form).forEach(key => {
    form[key] = null
  })
  form.userType = 'STUDENT'
  form.violationLevel = 'MINOR'
  dialogVisible.value = true
}

const handleEdit = (row) => {
  currentRecord.value = row
  handleForm.id = row.id
  handleForm.penaltyType = ''
  handleForm.penaltyDetail = ''
  handleDialogVisible.value = true
}

const handleView = (row) => {
  currentRecord.value = row
  detailDialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该违规记录吗？', '提示', {
      type: 'warning'
    })
    await deleteViolation(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    const api = form.id ? updateViolation : createViolation
    await api(form)
    ElMessage.success('操作成功')
    dialogVisible.value = false
    fetchData()
  } catch (error) {
    if (error !== false) {
      ElMessage.error('操作失败')
    }
  }
}

const submitHandle = async () => {
  try {
    await handleFormRef.value.validate()
    await handleViolation(handleForm.id, handleForm)
    ElMessage.success('处理成功')
    handleDialogVisible.value = false
    fetchData()
  } catch (error) {
    if (error !== false) {
      ElMessage.error('处理失败')
    }
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.violation-manage {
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

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>