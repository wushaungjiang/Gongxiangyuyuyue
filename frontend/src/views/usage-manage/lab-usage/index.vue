<template>
  <div class="lab-usage-register">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>实验室使用登记</span>
          <el-button type="primary" @click="handleAdd">新增登记</el-button>
        </div>
      </template>
      
      <!-- 搜索表单 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="实验室">
          <el-select v-model="queryParams.labRoomId" placeholder="请选择实验室" clearable>
            <el-option v-for="item in labRooms" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="使用日期">
          <el-date-picker
            v-model="queryParams.usageDate"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="使用人">
          <el-input v-model="queryParams.userName" placeholder="请输入使用人姓名" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 数据表格 -->
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="labRoomName" label="实验室" width="150" />
        <el-table-column prop="userName" label="使用人" width="120" />
        <el-table-column prop="usageDate" label="使用日期" width="120" />
        <el-table-column prop="startTime" label="开始时间" width="100" />
        <el-table-column prop="endTime" label="结束时间" width="100" />
        <el-table-column prop="purpose" label="使用目的" min-width="200" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看</el-button>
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
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="实验室" prop="labRoomId">
          <el-select v-model="form.labRoomId" placeholder="请选择实验室">
            <el-option v-for="item in labRooms" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="使用日期" prop="usageDate">
          <el-date-picker v-model="form.usageDate" type="date" placeholder="请选择日期" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-time-picker v-model="form.startTime" placeholder="请选择开始时间" format="HH:mm" value-format="HH:mm" />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-time-picker v-model="form.endTime" placeholder="请选择结束时间" format="HH:mm" value-format="HH:mm" />
        </el-form-item>
        <el-form-item label="使用目的" prop="purpose">
          <el-input v-model="form.purpose" type="textarea" :rows="3" placeholder="请输入使用目的" />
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
import * as usageManageApi from '@/api/usageManage'
import * as labRoomApi from '@/api/labRoom'
import * as userApi from '@/api/user'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const labRooms = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('新增登记')
const formRef = ref(null)

const queryParams = reactive({
  page: 1,
  size: 10,
  labRoomId: null,
  usageDate: null,
  userName: ''
})

const form = reactive({
  id: null,
  labRoomId: null,
  usageDate: '',
  startTime: '',
  endTime: '',
  purpose: '',
  remark: ''
})

const rules = {
  labRoomId: [{ required: true, message: '请选择实验室', trigger: 'change' }],
  usageDate: [{ required: true, message: '请选择使用日期', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
  purpose: [{ required: true, message: '请输入使用目的', trigger: 'blur' }]
}

onMounted(() => {
  loadLabRooms()
  loadData()
})

const loadLabRooms = async () => {
  try {
    const res = await api.labRoom.list()
    labRooms.value = res.data || []
  } catch (error) {
    console.error('加载实验室列表失败', error)
  }
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await api.usageRecord.list(queryParams)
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
  queryParams.labRoomId = null
  queryParams.usageDate = null
  queryParams.userName = ''
  handleSearch()
}

const handleAdd = () => {
  dialogTitle.value = '新增登记'
  Object.assign(form, {
    id: null,
    labRoomId: null,
    usageDate: '',
    startTime: '',
    endTime: '',
    purpose: '',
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
  dialogTitle.value = '编辑登记'
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该记录吗？', '提示', {
      type: 'warning'
    })
    await api.usageRecord.delete(row.id)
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
      await api.usageRecord.update(form)
      ElMessage.success('更新成功')
    } else {
      await api.usageRecord.create(form)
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

const getStatusType = (status) => {
  const map = {
    'PENDING': 'warning',
    'APPROVED': 'success',
    'REJECTED': 'danger',
    'COMPLETED': 'info'
  }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = {
    'PENDING': '待确认',
    'APPROVED': '已确认',
    'REJECTED': '已拒绝',
    'COMPLETED': '已完成'
  }
  return map[status] || status
}
</script>

<style scoped>
.lab-usage-register {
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