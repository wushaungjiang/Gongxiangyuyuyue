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
            <el-option label="设备损坏" value="damage" />
            <el-option label="逾期归还" value="late_return" />
            <el-option label="违规使用" value="misuse" />
            <el-option label="安全违规" value="safety" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="处理状态">
          <el-select v-model="searchForm.status" placeholder="请选择" clearable>
            <el-option label="待处理" value="PENDING" />
            <el-option label="已处理" value="RESOLVED" />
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
        <el-table-column prop="userType" label="用户类型" width="80">
          <template #default="{ row }">
            <el-tag v-if="row.userType === 'STUDENT'" type="success" size="small">学生</el-tag>
            <el-tag v-else type="warning" size="small">教师</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="violationType" label="违规类型" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.violationType === 'damage'" type="danger" size="small">设备损坏</el-tag>
            <el-tag v-else-if="row.violationType === 'late_return'" type="warning" size="small">逾期归还</el-tag>
            <el-tag v-else-if="row.violationType === 'misuse'" type="danger" size="small">违规使用</el-tag>
            <el-tag v-else-if="row.violationType === 'safety'" type="danger" size="small">安全违规</el-tag>
            <el-tag v-else size="small">其他</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="resourceName" label="相关资源" />
        <el-table-column prop="violationDesc" label="违规描述" show-overflow-tooltip />
        <el-table-column prop="createTime" label="登记时间" width="160" />
        <el-table-column prop="penaltyType" label="处罚类型" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.penaltyType === 'warning'" type="warning" size="small">警告</el-tag>
            <el-tag v-else-if="row.penaltyType === 'ban'" type="danger" size="small">禁用</el-tag>
            <el-tag v-else-if="row.penaltyType === 'score'" type="info" size="small">扣分</el-tag>
            <el-tag v-else size="small">-</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="处理状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 'PENDING'" type="warning" size="small">待处理</el-tag>
            <el-tag v-else type="success" size="small">已处理</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="登记时间" width="160" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">处理</el-button>
            <el-button type="info" size="small" @click="handleView(row)">详情</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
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
    <el-dialog v-model="dialogVisible" :title="isEdit ? '处理违规' : '登记违规'" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="违规用户" prop="userId" v-if="!isEdit">
          <el-select v-model="form.userId" placeholder="请选择用户" filterable style="width: 100%">
            <el-option v-for="user in userList" :key="user.id" :label="`${user.name}（${user.userType === 'STUDENT' ? '学生' : '教师'}）`" :value="user.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="违规类型" prop="violationType">
          <el-select v-model="form.violationType" placeholder="请选择" style="width: 100%">
            <el-option label="设备损坏" value="damage" />
            <el-option label="逾期归还" value="late_return" />
            <el-option label="违规使用" value="misuse" />
            <el-option label="安全违规" value="safety" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="资源类型" prop="resourceType">
          <el-select v-model="form.resourceType" placeholder="请选择资源类型" style="width: 100%" @change="handleResourceTypeChange">
            <el-option label="场地" value="lab" />
            <el-option label="设备" value="equipment" />
            <el-option label="耗材" value="consumable" />
          </el-select>
        </el-form-item>
        <el-form-item label="相关资源" prop="resourceId">
          <el-select 
            v-model="form.resourceId" 
            placeholder="请选择资源" 
            filterable 
            style="width: 100%" 
            :loading="loadingResources"
            @change="handleResourceChange"
          >
            <el-option 
              v-for="resource in resourceList" 
              :key="resource.id" 
              :label="resource.name || resource.roomName || resource.equipmentName || resource.consumableName" 
              :value="resource.id" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="违规日期" prop="violationDate">
          <el-date-picker v-model="form.violationDate" type="date" placeholder="选择日期" style="width: 100%" />
        </el-form-item>
        <el-form-item label="违规描述" prop="violationDesc">
          <el-input v-model="form.violationDesc" type="textarea" :rows="3" placeholder="请输入违规描述" />
        </el-form-item>
        <el-form-item label="处罚措施" prop="penalty">
          <el-input v-model="form.penalty" type="textarea" :rows="2" placeholder="请输入处罚措施" />
        </el-form-item>
        <el-form-item label="处理状态" prop="status" v-if="isEdit">
          <el-select v-model="form.status" placeholder="请选择" style="width: 100%">
            <el-option label="待处理" value="PENDING" />
            <el-option label="处理中" value="PROCESSING" />
            <el-option label="已完成" value="COMPLETED" />
          </el-select>
        </el-form-item>
        <el-form-item label="处理结果" prop="handleResult" v-if="isEdit">
          <el-input v-model="form.handleResult" type="textarea" :rows="2" placeholder="请输入处理结果" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailDialogVisible" title="违规详情" width="600px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="用户姓名">{{ currentViolation?.userName }}</el-descriptions-item>
        <el-descriptions-item label="用户类型">{{ currentViolation?.userType === 'STUDENT' ? '学生' : '教师' }}</el-descriptions-item>
        <el-descriptions-item label="违规类型">{{ currentViolation?.violationTypeName }}</el-descriptions-item>
        <el-descriptions-item label="相关资源">{{ currentViolation?.resourceName }}</el-descriptions-item>
        <el-descriptions-item label="违规日期">{{ currentViolation?.violationDate }}</el-descriptions-item>
        <el-descriptions-item label="违规描述">{{ currentViolation?.description }}</el-descriptions-item>
        <el-descriptions-item label="处罚措施">{{ currentViolation?.penalty }}</el-descriptions-item>
        <el-descriptions-item label="处理状态">{{ currentViolation?.statusName }}</el-descriptions-item>
        <el-descriptions-item label="处理结果">{{ currentViolation?.handleResult }}</el-descriptions-item>
        <el-descriptions-item label="登记时间">{{ currentViolation?.createTime }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  getViolationList, 
  createViolation, 
  updateViolation, 
  deleteViolation 
} from '@/api/violation'
import { getUserList } from '@/api/user-manage'
import { getLabRoomList } from '@/api/labRoom'
import { getEquipmentList } from '@/api/equipment'
import { listConsumables } from '@/api/consumable'

export default {
  name: 'ViolationManage',
  setup() {
    const loading = ref(false)
    const submitting = ref(false)
    const violationList = ref([])
    const userList = ref([])
    const resourceList = ref([])
    const dialogVisible = ref(false)
    const detailDialogVisible = ref(false)
    const isEdit = ref(false)
    const formRef = ref(null)
    const currentId = ref(null)
    const currentViolation = ref(null)
    const loadingResources = ref(false)

    const searchForm = reactive({
      userName: '',
      violationType: '',
      status: ''
    })

    const pagination = reactive({
      page: 1,
      size: 10,
      total: 0
    })

    const form = reactive({
      userId: '',
      resourceType: '',
      resourceId: '',
      resourceName: '',
      violationType: '',
      description: '',
      penalty: ''
    })

    const rules = {
      userId: [{ required: true, message: '请选择用户', trigger: 'change' }],
      resourceType: [{ required: true, message: '请选择资源类型', trigger: 'change' }],
      resourceId: [{ required: true, message: '请选择资源', trigger: 'change' }],
      violationType: [{ required: true, message: '请选择违规类型', trigger: 'change' }],
      description: [{ required: true, message: '请输入违规描述', trigger: 'blur' }]
    }

    const loadData = async () => {
      loading.value = true
      try {
        const res = await getViolationList({
          pageNum: pagination.page,
          pageSize: pagination.size,
          ...searchForm
        })
        console.log('违规记录API响应:', res)
        if (res.data && res.data.list) {
          violationList.value = res.data.list
          pagination.total = res.data.total
        } else if (res.data && res.data.records) {
          violationList.value = res.data.records
          pagination.total = res.data.total
        } else if (res.data && res.data.content) {
          violationList.value = res.data.content
          pagination.total = res.data.totalElements
        } else {
          violationList.value = []
          pagination.total = 0
        }
        console.log('违规记录列表:', violationList.value)
      } catch (error) {
        console.error('加载数据失败:', error)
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

    // 根据资源类型加载资源列表
    const loadResourceList = async (resourceType) => {
      if (!resourceType) {
        resourceList.value = []
        return
      }
      loadingResources.value = true
      try {
        let res
        if (resourceType === 'lab') {
          res = await getLabRoomList({ page: 0, size: 1000 })
          resourceList.value = (res.data?.content || res.data || []).map(item => ({
            id: item.id,
            name: item.roomName || item.name
          }))
        } else if (resourceType === 'equipment') {
          res = await getEquipmentList({ page: 0, size: 1000 })
          resourceList.value = (res.data?.content || res.data || []).map(item => ({
            id: item.id,
            name: item.equipmentName || item.name
          }))
        } else if (resourceType === 'consumable') {
          res = await listConsumables({ page: 0, size: 1000 })
          resourceList.value = (res.data?.content || res.data || []).map(item => ({
            id: item.id,
            name: item.consumableName || item.name
          }))
        }
      } catch (error) {
        console.error('加载资源列表失败', error)
        resourceList.value = []
      } finally {
        loadingResources.value = false
      }
    }

    // 资源类型变更处理
    const handleResourceTypeChange = () => {
      form.resourceId = ''
      form.resourceName = ''
      loadResourceList(form.resourceType)
    }

    // 资源选择变更处理
    const handleResourceChange = (resourceId) => {
      const selectedResource = resourceList.value.find(r => r.id === resourceId)
      if (selectedResource) {
        form.resourceName = selectedResource.name
      }
    }

    const handleSearch = () => {
      pagination.page = 1
      loadData()
    }

    const handleReset = () => {
      searchForm.userName = ''
      searchForm.violationType = ''
      searchForm.status = ''
      handleSearch()
    }

    const handleAdd = () => {
      isEdit.value = false
      currentId.value = null
      form.userId = ''
      form.resourceType = ''
      form.resourceId = ''
      form.resourceName = ''
      form.violationType = ''
      form.description = ''
      form.penalty = ''
      resourceList.value = []
      dialogVisible.value = true
    }

    const handleEdit = async (row) => {
      isEdit.value = true
      currentId.value = row.id
      form.userId = row.userId
      form.resourceType = row.resourceType || ''
      form.resourceId = row.resourceId || ''
      form.resourceName = row.resourceName || ''
      form.violationType = row.violationType
      form.description = row.description
      form.penalty = row.penalty || ''
      // 加载资源列表
      if (form.resourceType) {
        await loadResourceList(form.resourceType)
      }
      dialogVisible.value = true
    }

    const handleView = (row) => {
      currentViolation.value = row
      detailDialogVisible.value = true
    }

    const submitForm = async () => {
      await formRef.value.validate()
      
      submitting.value = true
      try {
        if (isEdit.value) {
          await updateViolation(currentId.value, form)
          ElMessage.success('处理成功')
        } else {
          await createViolation(form)
          ElMessage.success('登记成功')
        }
        dialogVisible.value = false
        loadData()
      } catch (error) {
        ElMessage.error(error.message || '操作失败')
      } finally {
        submitting.value = false
      }
    }

    const handleDelete = async (row) => {
      await ElMessageBox.confirm('确定要删除该违规记录吗？', '提示', {
        type: 'warning'
      })
      
      try {
        await deleteViolation(row.id)
        ElMessage.success('删除成功')
        loadData()
      } catch (error) {
        ElMessage.error('删除失败')
      }
    }

    onMounted(() => {
      loadData()
      loadUserList()
    })

    return {
      loading,
      submitting,
      violationList,
      userList,
      resourceList,
      loadingResources,
      dialogVisible,
      detailDialogVisible,
      isEdit,
      formRef,
      currentId,
      currentViolation,
      searchForm,
      pagination,
      form,
      rules,
      loadData,
      loadUserList,
      loadResourceList,
      handleResourceTypeChange,
      handleResourceChange,
      handleSearch,
      handleReset,
      handleAdd,
      handleEdit,
      handleView,
      submitForm,
      handleDelete
    }
  }
}
</script>

<style scoped>
.violation-manage {
  padding: 20px;
}
</style>