<template>
  <div class="user-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>账户管理</span>
          <div>
            <el-button type="primary" @click="handleImport">
              <el-icon><Upload /></el-icon>
              批量导入
            </el-button>
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>
              新增账户
            </el-button>
          </div>
        </div>
      </template>

      <!-- 搜索栏 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="用户名">
          <el-input v-model="searchForm.username" placeholder="请输入用户名" clearable />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="searchForm.realName" placeholder="请输入姓名" clearable />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="searchForm.roleId" placeholder="请选择角色" clearable>
            <el-option label="学生" :value="5" />
            <el-option label="教师" :value="4" />
            <el-option label="实验室管理员" :value="3" />
            <el-option label="系统管理员" :value="2" />
            <el-option label="超级管理员" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="正常" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 用户列表 -->
      <el-table :data="userList" v-loading="loading" border stripe>
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="realName" label="姓名" width="100" />
        <el-table-column prop="userNo" label="学号/工号" width="120" />
        <el-table-column prop="roleName" label="角色" width="100">
          <template #default="{ row }">
            <el-tag :type="getRoleTag(row.roleKey)">
              {{ row.roleName }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="deptName" label="所属院系" min-width="150" />
        <el-table-column prop="phone" label="手机号" width="120" />
        <el-table-column prop="email" label="邮箱" min-width="180" />
        <el-table-column prop="verified" label="实名认证" width="100">
          <template #default="{ row }">
            <el-tag :type="row.verified ? 'success' : 'info'">
              {{ row.verified ? '已认证' : '未认证' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button 
              :type="row.status === 1 ? 'warning' : 'success'" 
              size="small" 
              @click="handleStatusChange(row)"
            >
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
            <el-button type="warning" size="small" @click="handleResetPassword(row)">重置密码</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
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
      <el-form :model="userForm" :rules="userRules" ref="userFormRef" label-width="100px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="userForm.username" placeholder="请输入用户名" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="姓名" prop="realName">
          <el-input v-model="userForm.realName" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="学号/工号" prop="userNo">
          <el-input v-model="userForm.userNo" placeholder="请输入学号/工号" />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="userForm.role" placeholder="请选择角色" style="width: 100%">
            <el-option label="学生" value="student" />
            <el-option label="教师" value="teacher" />
            <el-option label="实验室管理员" value="lab_manager" />
            <el-option label="系统管理员" value="admin" />
            <el-option label="超级管理员" value="super_admin" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属院系" prop="deptId">
          <el-select v-model="userForm.deptId" placeholder="请选择院系" style="width: 100%">
            <el-option
              v-for="dept in deptList"
              :key="dept.id"
              :label="dept.deptName"
              :value="dept.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="userForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="userForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="!isEdit">
          <el-input
            v-model="userForm.password"
            type="password"
            placeholder="请输入密码"
            show-password
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>

    <!-- 批量导入对话框 -->
    <el-dialog v-model="importDialogVisible" title="批量导入用户" width="500px">
      <el-alert
        title="导入说明"
        type="info"
        :closable="false"
        class="import-alert"
      >
        <template #default>
          <p>1. 请下载导入模板，按照模板格式填写用户信息</p>
          <p>2. 支持导入学生和教师账户</p>
          <p>3. 导入文件格式为Excel（.xlsx）</p>
        </template>
      </el-alert>
      <el-button type="primary" @click="downloadTemplate" class="download-btn">
        <el-icon><Download /></el-icon>
        下载导入模板
      </el-button>
      <el-upload
        class="upload-demo"
        drag
        action="/api/users/import"
        :on-success="handleImportSuccess"
        :on-error="handleImportError"
        accept=".xlsx"
      >
        <el-icon class="el-icon--upload"><upload-filled /></el-icon>
        <div class="el-upload__text">
          将文件拖到此处，或<em>点击上传</em>
        </div>
        <template #tip>
          <div class="el-upload__tip">
            只能上传xlsx文件，且不超过10MB
          </div>
        </template>
      </el-upload>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Upload, Download, UploadFilled } from '@element-plus/icons-vue'
import { getUserList, createUser, updateUser, deleteUser, resetPassword } from '@/api/user-manage'
import { getDepartmentList } from '@/api/system'

// 数据
const loading = ref(false)
const userList = ref([])
const deptList = ref([])
const dialogVisible = ref(false)
const importDialogVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)

// 搜索表单
const searchForm = reactive({
  username: '',
  realName: '',
  roleId: '',
  status: ''
})

// 分页
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 用户表单
const userFormRef = ref(null)
const userForm = reactive({
  id: null,
  username: '',
  realName: '',
  userNo: '',
  role: '',
  deptId: null,
  phone: '',
  email: '',
  password: ''
})

const userRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  userNo: [{ required: true, message: '请输入学号/工号', trigger: 'blur' }],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20位', trigger: 'blur' }
  ]
}

const dialogTitle = ref('新增账户')

// 方法
const loadUsers = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page - 1,  // Spring Data JPA 页码从0开始
      size: pagination.size,
      ...searchForm
    }
    const res = await getUserList(params)
    userList.value = res.data.content
    pagination.total = res.data.totalElements
  } catch (error) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const loadDepartments = async () => {
  try {
    const res = await getDepartmentList()
    deptList.value = res.data || []
  } catch (error) {
    console.error('加载院系列表失败', error)
  }
}

const handleSearch = () => {
  pagination.page = 1
  loadUsers()
}

const resetSearch = () => {
  searchForm.username = ''
  searchForm.realName = ''
  searchForm.roleId = ''
  searchForm.status = ''
  handleSearch()
}

const handleSizeChange = () => {
  pagination.page = 1
  loadUsers()
}

const handlePageChange = () => {
  loadUsers()
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增账户'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑账户'
  Object.assign(userForm, row)
  // 将roleKey赋值给role字段，用于表单回显
  userForm.role = row.roleKey
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await userFormRef.value.validate()
  submitLoading.value = true
  try {
    // 将role字段映射为roleKey
    const submitData = {
      ...userForm,
      roleKey: userForm.role
    }
    
    // 如果是编辑模式，需要根据roleKey查询roleId
    if (isEdit.value) {
      // 角色映射表：roleKey -> roleId
      const roleMap = {
        'super_admin': 1,
        'admin': 2,
        'lab_manager': 3,
        'teacher': 4,
        'student': 5
      }
      submitData.roleId = roleMap[userForm.role]
      await updateUser(userForm.id, submitData)
      ElMessage.success('修改成功')
    } else {
      await createUser(submitData)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadUsers()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '操作失败')
  } finally {
    submitLoading.value = false
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该账户吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      await deleteUser(row.id)
      ElMessage.success('删除成功')
      loadUsers()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

const handleResetPassword = (row) => {
  ElMessageBox.confirm('确定要重置该账户的密码吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      await resetPassword(row.id)
      ElMessage.success('密码已重置为默认密码：123456')
    } catch (error) {
      ElMessage.error('重置失败')
    }
  })
}

const handleStatusChange = async (row) => {
  try {
    // 切换状态：1正常 <-> 0禁用
    const newStatus = row.status === 1 ? 0 : 1
    await updateUser(row.id, { status: newStatus })
    row.status = newStatus
    ElMessage.success('状态更新成功')
  } catch (error) {
    ElMessage.error('状态更新失败')
  }
}

const handleImport = () => {
  importDialogVisible.value = true
}

const downloadTemplate = () => {
  window.location.href = '/api/users/import/template'
}

const handleImportSuccess = (response) => {
  if (response.code === 200) {
    ElMessage.success(`成功导入${response.data.success}条，失败${response.data.fail}条`)
    importDialogVisible.value = false
    loadUsers()
  } else {
    ElMessage.error(response.message || '导入失败')
  }
}

const handleImportError = () => {
  ElMessage.error('导入失败，请检查文件格式')
}

const resetForm = () => {
  userForm.id = null
  userForm.username = ''
  userForm.realName = ''
  userForm.userNo = ''
  userForm.role = ''
  userForm.deptId = null
  userForm.phone = ''
  userForm.email = ''
  userForm.password = ''
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  return new Date(dateTime).toLocaleString('zh-CN')
}

const getRoleTag = (role) => {
  const map = {
    'super_admin': 'danger',
    'admin': 'warning',
    'lab_manager': 'primary',
    'teacher': 'success',
    'student': 'info'
  }
  return map[role] || 'info'
}

// 生命周期
onMounted(() => {
  loadUsers()
  loadDepartments()
})
</script>

<style scoped>
.user-manage {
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

.import-alert {
  margin-bottom: 20px;
}

.import-alert p {
  margin: 5px 0;
}

.download-btn {
  margin-bottom: 20px;
}
</style>