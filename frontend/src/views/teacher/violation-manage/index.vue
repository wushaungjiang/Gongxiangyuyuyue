<template>
  <div class="violation-manage">
    <el-card>
      <div style="margin-bottom: 20px">
        <el-button type="primary" @click="handleAdd">登记违规</el-button>
      </div>

      <!-- 搜索区域 -->
      <el-form :model="searchForm" inline style="margin-bottom: 20px">
        <el-form-item label="用户姓名">
          <el-input v-model="searchForm.userName" placeholder="请输入用户姓名" clearable />
        </el-form-item>
        <el-form-item label="违规类型">
          <el-select v-model="searchForm.violationType" placeholder="请选择" clearable>
            <el-option label="超时使用" value="OVERTIME" />
            <el-option label="损坏设备" value="DAMAGE" />
            <el-option label="违规操作" value="MISOPERATION" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 违规记录列表 -->
      <el-table :data="violationList" v-loading="loading" border>
        <el-table-column prop="userName" label="用户姓名" width="100" />
        <el-table-column prop="userType" label="用户类型" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.userType === 'STUDENT'" type="success" size="small">学生</el-tag>
            <el-tag v-else type="warning" size="small">教师</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="violationType" label="违规类型" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.violationType === 'OVERTIME'" type="warning" size="small">超时使用</el-tag>
            <el-tag v-else-if="row.violationType === 'DAMAGE'" type="danger" size="small">损坏设备</el-tag>
            <el-tag v-else-if="row.violationType === 'MISOPERATION'" type="danger" size="small">违规操作</el-tag>
            <el-tag v-else size="small">其他</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="resourceName" label="相关资源" />
        <el-table-column prop="description" label="违规描述" show-overflow-tooltip />
        <el-table-column prop="penalty" label="处罚措施" />
        <el-table-column prop="violationDate" label="违规日期" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 'PENDING'" type="warning" size="small">待处理</el-tag>
            <el-tag v-else-if="row.status === 'PROCESSING'" type="info" size="small">处理中</el-tag>
            <el-tag v-else type="success" size="small">已完成</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">处理</el-button>
            <el-button type="info" size="small" @click="handleView(row)">详情</el-button>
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
    </el-card>

    <!-- 登记违规弹窗 -->
    <el-dialog v-model="dialogVisible" title="登记违规记录" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="违规用户" prop="userId">
          <el-select v-model="form.userId" placeholder="请选择用户" filterable style="width: 100%">
            <el-option v-for="user in userList" :key="user.id" :label="`${user.name}（${user.userType === 'STUDENT' ? '学生' : '教师'}）`" :value="user.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="违规类型" prop="violationType">
          <el-select v-model="form.violationType" placeholder="请选择" style="width: 100%">
            <el-option label="超时使用" value="OVERTIME" />
            <el-option label="损坏设备" value="DAMAGE" />
            <el-option label="违规操作" value="MISOPERATION" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>
        <el-form-item label="相关资源" prop="resourceId">
          <el-input v-model="form.resourceName" placeholder="请输入相关资源名称" />
        </el-form-item>
        <el-form-item label="违规日期" prop="violationDate">
          <el-date-picker v-model="form.violationDate" type="date" placeholder="选择日期" style="width: 100%" />
        </el-form-item>
        <el-form-item label="违规描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入违规描述" />
        </el-form-item>
        <el-form-item label="处罚措施" prop="penalty">
          <el-input v-model="form.penalty" type="textarea" :rows="2" placeholder="请输入处罚措施" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>

    <!-- 处理弹窗 -->
    <el-dialog v-model="handleDialogVisible" title="处理违规" width="500px">
      <el-form :model="handleForm" :rules="handleRules" ref="handleFormRef" label-width="100px">
        <el-form-item label="违规信息">
          <el-descriptions :column="1" border>
            <el-descriptions-item label="用户">{{ currentViolation?.userName }}</el-descriptions-item>
            <el-descriptions-item label="违规类型">{{ currentViolation?.violationTypeName }}</el-descriptions-item>
            <el-descriptions-item label="违规描述">{{ currentViolation?.description }}</el-descriptions-item>
          </el-descriptions>
        </el-form-item>
        <el-form-item label="处理状态" prop="status">
          <el-select v-model="handleForm.status" placeholder="请选择" style="width: 100%">
            <el-option label="处理中" value="PROCESSING" />
            <el-option label="已完成" value="COMPLETED" />
          </el-select>
        </el-form-item>
        <el-form-item label="处理结果" prop="handleResult">
          <el-input v-model="handleForm.handleResult" type="textarea" :rows="3" placeholder="请输入处理结果" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitHandle" :loading="submittingHandle">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getViolationList, createViolation, updateViolation } from '@/api/violation'
import { getUserList } from '@/api/user'

export default {
  name: 'ViolationManage',
  setup() {
    const loading = ref(false)
    const submitting = ref(false)
    const submittingHandle = ref(false)
    const violationList = ref([])
    const userList = ref([])
    const dialogVisible = ref(false)
    const handleDialogVisible = ref(false)
    const formRef = ref(null)
    const handleFormRef = ref(null)
    const currentViolation = ref(null)

    const searchForm = reactive({
      userName: '',
      violationType: ''
    })

    const pagination = reactive({
      page: 1,
      size: 10,
      total: 0
    })

    const form = reactive({
      userId: '',
      violationType: '',
      resourceName: '',
      violationDate: '',
      description: '',
      penalty: ''
    })

    const rules = {
      userId: [{ required: true, message: '请选择违规用户', trigger: 'change' }],
      violationType: [{ required: true, message: '请选择违规类型', trigger: 'change' }],
      violationDate: [{ required: true, message: '请选择违规日期', trigger: 'change' }],
      description: [{ required: true, message: '请输入违规描述', trigger: 'blur' }]
    }

    const handleForm = reactive({
      status: 'PROCESSING',
      handleResult: ''
    })

    const handleRules = {
      status: [{ required: true, message: '请选择处理状态', trigger: 'change' }],
      handleResult: [{ required: true, message: '请输入处理结果', trigger: 'blur' }]
    }

    const loadData = async () => {
      loading.value = true
      try {
        const res = await getViolationList({
          page: pagination.page - 1,
          size: pagination.size,
          ...searchForm
        })
        violationList.value = res.data.content
        pagination.total = res.data.totalElements
      } catch (error) {
        ElMessage.error('加载数据失败')
      } finally {
        loading.value = false
      }
    }

    const loadUserList = async () => {
      try {
        const res = await getUserList({ page: 0, size: 1000 })
        userList.value = res.data.content
      } catch (error) {
        console.error('加载用户列表失败', error)
      }
    }

    const handleSearch = () => {
      pagination.page = 1
      loadData()
    }

    const handleReset = () => {
      searchForm.userName = ''
      searchForm.violationType = ''
      handleSearch()
    }

    const handleAdd = () => {
      Object.assign(form, {
        userId: '',
        violationType: '',
        resourceName: '',
        violationDate: new Date(),
        description: '',
        penalty: ''
      })
      dialogVisible.value = true
    }

    const submitForm = async () => {
      await formRef.value.validate()
      
      submitting.value = true
      try {
        await createViolation(form)
        ElMessage.success('登记成功')
        dialogVisible.value = false
        loadData()
      } catch (error) {
        ElMessage.error(error.message || '操作失败')
      } finally {
        submitting.value = false
      }
    }

    const handleEdit = (row) => {
      currentViolation.value = row
      handleForm.status = row.status === 'PENDING' ? 'PROCESSING' : row.status
      handleForm.handleResult = row.handleResult || ''
      handleDialogVisible.value = true
    }

    const submitHandle = async () => {
      await handleFormRef.value.validate()
      
      submittingHandle.value = true
      try {
        await updateViolation(currentViolation.value.id, handleForm)
        ElMessage.success('处理成功')
        handleDialogVisible.value = false
        loadData()
      } catch (error) {
        ElMessage.error(error.message || '操作失败')
      } finally {
        submittingHandle.value = false
      }
    }

    const handleView = (row) => {
      ElMessageBox.alert(row.description, '违规详情', {
        confirmButtonText: '确定'
      })
    }

    onMounted(() => {
      loadData()
      loadUserList()
    })

    return {
      loading,
      submitting,
      submittingHandle,
      violationList,
      userList,
      dialogVisible,
      handleDialogVisible,
      formRef,
      handleFormRef,
      currentViolation,
      searchForm,
      pagination,
      form,
      rules,
      handleForm,
      handleRules,
      loadData,
      handleSearch,
      handleReset,
      handleAdd,
      submitForm,
      handleEdit,
      submitHandle,
      handleView
    }
  }
}
</script>

<style scoped>
.violation-manage {
  padding: 20px;
}
</style>