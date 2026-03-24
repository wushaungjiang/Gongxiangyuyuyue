<template>
  <div class="user-manage">
    <el-card>
      <div style="margin-bottom: 20px">
        <el-button type="primary" @click="handleAdd">新增用户</el-button>
        <el-button type="success" @click="handleBatchImport">批量导入</el-button>
        <el-button type="warning" @click="handleBatchExport">批量导出</el-button>
      </div>

      <!-- 搜索区域 -->
      <el-form :model="searchForm" inline style="margin-bottom: 20px">
        <el-form-item label="用户名">
          <el-input v-model="searchForm.username" placeholder="请输入用户名" clearable />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="searchForm.realName" placeholder="请输入姓名" clearable />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="searchForm.role" placeholder="请选择" clearable>
            <el-option label="学生" value="1" />
            <el-option label="教师" value="2" />
            <el-option label="管理员" value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择" clearable>
            <el-option label="正常" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 用户列表 -->
      <el-table :data="userList" v-loading="loading" border>
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="name" label="姓名" />
        <el-table-column prop="userType" label="用户类型" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.userType === 'STUDENT'" type="success" size="small">学生</el-tag>
            <el-tag v-else type="warning" size="small">教师</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="studentNo" label="学号/工号" width="120" />
        <el-table-column prop="department" label="院系" />
        <el-table-column prop="phone" label="联系电话" width="120" />
        <el-table-column prop="email" label="邮箱" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag v-if="row.status === 'ACTIVE'" type="success" size="small">正常</el-tag>
            <el-tag v-else type="danger" size="small">禁用</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="isRealNameAuth" label="实名认证" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.isRealNameAuth" type="success" size="small">已认证</el-tag>
            <el-tag v-else type="info" size="small">未认证</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="warning" size="small" @click="handleResetPassword(row)">重置密码</el-button>
            <el-button :type="row.status === 'ACTIVE' ? 'danger' : 'success'" size="small" @click="handleToggleStatus(row)">
              {{ row.status === 'ACTIVE' ? '禁用' : '启用' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
        style="margin-top: 20px"
      />
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑用户' : '新增用户'" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="用户类型" prop="userType">
          <el-radio-group v-model="form.userType">
            <el-radio value="STUDENT">学生</el-radio>
            <el-radio value="TEACHER">教师</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="学号/工号" prop="studentNo">
          <el-input v-model="form.studentNo" placeholder="请输入学号/工号" />
        </el-form-item>
        <el-form-item label="院系" prop="departmentId">
          <el-select v-model="form.departmentId" placeholder="请选择院系" style="width: 100%">
            <el-option v-for="dept in departmentList" :key="dept.id" :label="dept.name" :value="dept.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="初始密码" prop="password" v-if="!isEdit">
          <el-input v-model="form.password" type="password" placeholder="请输入初始密码" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>

    <!-- 批量导入弹窗 -->
    <el-dialog v-model="importDialogVisible" title="批量导入用户" width="500px">
      <el-alert type="info" :closable="false" style="margin-bottom: 20px">
        <template #title>
          <div>
            <p>请下载模板文件，按照模板格式填写用户信息后上传</p>
            <el-button type="primary" size="small" @click="downloadTemplate">下载模板</el-button>
          </div>
        </template>
      </el-alert>
      <el-upload
        ref="uploadRef"
        :auto-upload="false"
        :limit="1"
        accept=".xlsx,.xls"
        :on-change="handleFileChange"
        drag
      >
        <el-icon style="font-size: 48px; color: #909399"><upload-filled /></el-icon>
        <div>将文件拖到此处，或<em>点击上传</em></div>
        <template #tip>
          <div style="color: #909399">只能上传 xlsx/xls 文件</div>
        </template>
      </el-upload>
      <template #footer>
        <el-button @click="importDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitImport" :loading="importing">导入</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { UploadFilled } from '@element-plus/icons-vue'
import { 
  getUserList, 
  createUser, 
  updateUser, 
  resetPassword,
  toggleUserStatus,
  batchImportUsers,
  downloadImportTemplate
} from '@/api/user-manage'
import { getDepartmentList } from '@/api/system'

export default {
  name: 'UserManage',
  components: {
    UploadFilled
  },
  setup() {
    const loading = ref(false)
    const submitting = ref(false)
    const importing = ref(false)
    const userList = ref([])
    const departmentList = ref([])
    const dialogVisible = ref(false)
    const importDialogVisible = ref(false)
    const isEdit = ref(false)
    const formRef = ref(null)
    const uploadRef = ref(null)
    const currentUserId = ref(null)
    const uploadFile = ref(null)

    const searchForm = reactive({
      username: '',
      realName: '',
      role: '',
      status: ''
    })

    const pagination = reactive({
      page: 1,
      size: 10,
      total: 0
    })

    const form = reactive({
      username: '',
      name: '',
      userType: 'STUDENT',
      studentNo: '',
      departmentId: '',
      phone: '',
      email: '',
      password: '123456'
    })

    const rules = {
      username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
      name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
      userType: [{ required: true, message: '请选择用户类型', trigger: 'change' }],
      studentNo: [{ required: true, message: '请输入学号/工号', trigger: 'blur' }],
      departmentId: [{ required: true, message: '请选择院系', trigger: 'change' }],
      password: [{ required: true, message: '请输入初始密码', trigger: 'blur' }]
    }

    const loadData = async () => {
      loading.value = true
      try {
        const res = await getUserList({
          page: pagination.page - 1,
          size: pagination.size,
          ...searchForm
        })
        userList.value = res.data.content
        pagination.total = res.data.totalElements
      } catch (error) {
        ElMessage.error('加载数据失败')
      } finally {
        loading.value = false
      }
    }

    const loadDepartmentList = async () => {
      try {
        const res = await getDepartmentList()
        departmentList.value = res.data
      } catch (error) {
        console.error('加载院系列表失败', error)
      }
    }

    const handleSearch = () => {
      pagination.page = 1
      loadData()
    }

    const handleReset = () => {
      searchForm.username = ''
      searchForm.realName = ''
      searchForm.role = ''
      searchForm.status = ''
      handleSearch()
    }

    const handleAdd = () => {
      isEdit.value = false
      Object.assign(form, {
        username: '',
        name: '',
        userType: 'STUDENT',
        studentNo: '',
        departmentId: '',
        phone: '',
        email: '',
        password: '123456'
      })
      dialogVisible.value = true
    }

    const handleEdit = (row) => {
      isEdit.value = true
      currentUserId.value = row.id
      Object.assign(form, row)
      dialogVisible.value = true
    }

    const submitForm = async () => {
      await formRef.value.validate()
      
      submitting.value = true
      try {
        if (isEdit.value) {
          await updateUser(currentUserId.value, form)
          ElMessage.success('更新成功')
        } else {
          await createUser(form)
          ElMessage.success('创建成功')
        }
        dialogVisible.value = false
        loadData()
      } catch (error) {
        ElMessage.error(error.message || '操作失败')
      } finally {
        submitting.value = false
      }
    }

    const handleResetPassword = async (row) => {
      await ElMessageBox.confirm(`确定要重置用户 ${row.name} 的密码吗？`, '提示', {
        type: 'warning'
      })
      
      try {
        await resetPassword(row.id)
        ElMessage.success('密码已重置为：123456')
      } catch (error) {
        ElMessage.error('重置密码失败')
      }
    }

    const handleToggleStatus = async (row) => {
      const action = row.status === 'ACTIVE' ? '禁用' : '启用'
      await ElMessageBox.confirm(`确定要${action}用户 ${row.name} 吗？`, '提示', {
        type: 'warning'
      })
      
      try {
        await toggleUserStatus(row.id)
        ElMessage.success(`${action}成功`)
        loadData()
      } catch (error) {
        ElMessage.error(`${action}失败`)
      }
    }

    const handleBatchImport = () => {
      uploadFile.value = null
      importDialogVisible.value = true
    }

    const downloadTemplate = () => {
      downloadImportTemplate()
    }

    const handleFileChange = (file) => {
      uploadFile.value = file.raw
    }

    const submitImport = async () => {
      if (!uploadFile.value) {
        ElMessage.warning('请选择要导入的文件')
        return
      }
      
      importing.value = true
      try {
        const formData = new FormData()
        formData.append('file', uploadFile.value)
        const res = await batchImportUsers(formData)
        ElMessage.success(`导入成功 ${res.data.successCount} 条，失败 ${res.data.failCount} 条`)
        importDialogVisible.value = false
        loadData()
      } catch (error) {
        ElMessage.error(error.message || '导入失败')
      } finally {
        importing.value = false
      }
    }

    const handleBatchExport = () => {
      ElMessage.success('导出功能开发中')
    }

    onMounted(() => {
      loadData()
      loadDepartmentList()
    })

    return {
      loading,
      submitting,
      importing,
      userList,
      departmentList,
      dialogVisible,
      importDialogVisible,
      isEdit,
      formRef,
      uploadRef,
      currentUserId,
      uploadFile,
      searchForm,
      pagination,
      form,
      rules,
      loadData,
      handleSearch,
      handleReset,
      handleAdd,
      handleEdit,
      submitForm,
      handleResetPassword,
      handleToggleStatus,
      handleBatchImport,
      downloadTemplate,
      handleFileChange,
      submitImport,
      handleBatchExport
    }
  }
}
</script>

<style scoped>
.user-manage {
  padding: 20px;
}
</style>