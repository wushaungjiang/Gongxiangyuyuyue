<template>
  <div class="equipment-manage">
    <el-card>
      <div style="margin-bottom: 20px">
        <el-button type="primary" @click="handleAdd">新增设备</el-button>
      </div>

      <!-- 搜索区域 -->
      <el-form :model="searchForm" inline style="margin-bottom: 20px">
        <el-form-item label="设备名称">
          <el-input v-model="searchForm.name" placeholder="请输入设备名称" clearable />
        </el-form-item>
        <el-form-item label="设备分类">
          <el-select v-model="searchForm.categoryId" placeholder="请选择" clearable>
            <el-option v-for="cat in categoryList" :key="cat.id" :label="cat.name" :value="cat.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择" clearable>
            <el-option label="可用" value="AVAILABLE" />
            <el-option label="使用中" value="IN_USE" />
            <el-option label="维护中" value="MAINTENANCE" />
            <el-option label="报废" value="SCRAPPED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 设备列表 -->
      <el-table :data="equipmentList" v-loading="loading" border>
        <el-table-column prop="name" label="设备名称" />
        <el-table-column prop="categoryName" label="分类" />
        <el-table-column prop="model" label="型号" />
        <el-table-column prop="location" label="位置" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag v-if="row.status === 'AVAILABLE'" type="success">可用</el-tag>
            <el-tag v-else-if="row.status === 'IN_USE'" type="warning">使用中</el-tag>
            <el-tag v-else-if="row.status === 'MAINTENANCE'" type="danger">维护中</el-tag>
            <el-tag v-else type="info">报废</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="maxUseHours" label="最大使用时长">
          <template #default="{ row }">
            {{ row.maxUseHours || '无限制' }}小时
          </template>
        </el-table-column>
        <el-table-column prop="nextMaintenanceDate" label="下次维护" width="120" />
        <el-table-column label="操作" width="280">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="warning" size="small" @click="handleMaintenance(row)">维护</el-button>
            <el-button type="info" size="small" @click="handleRepair(row)">报修</el-button>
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

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑设备' : '新增设备'" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
        <el-form-item label="设备名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入设备名称" />
        </el-form-item>
        <el-form-item label="设备分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择" style="width: 100%">
            <el-option v-for="cat in categoryList" :key="cat.id" :label="cat.name" :value="cat.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="设备型号" prop="model">
          <el-input v-model="form.model" placeholder="请输入设备型号" />
        </el-form-item>
        <el-form-item label="设备位置" prop="location">
          <el-input v-model="form.location" placeholder="请输入设备位置" />
        </el-form-item>
        <el-form-item label="最大使用时长" prop="maxUseHours">
          <el-input-number v-model="form.maxUseHours" :min="0" />
          <span style="margin-left: 10px">小时（0表示无限制）</span>
        </el-form-item>
        <el-form-item label="设备状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择" style="width: 100%">
            <el-option label="可用" value="AVAILABLE" />
            <el-option label="维护中" value="MAINTENANCE" />
            <el-option label="报废" value="SCRAPPED" />
          </el-select>
        </el-form-item>
        <el-form-item label="设备描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入设备描述" />
        </el-form-item>
        <el-form-item label="使用注意事项" prop="notice">
          <el-input v-model="form.notice" type="textarea" :rows="3" placeholder="请输入使用注意事项" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>

    <!-- 维护弹窗 -->
    <el-dialog v-model="maintenanceDialogVisible" title="设备维护" width="500px">
      <el-form :model="maintenanceForm" :rules="maintenanceRules" ref="maintenanceFormRef" label-width="100px">
        <el-form-item label="设备名称">
          <el-input :value="currentEquipment?.name" disabled />
        </el-form-item>
        <el-form-item label="维护类型" prop="maintenanceType">
          <el-select v-model="maintenanceForm.maintenanceType" placeholder="请选择" style="width: 100%">
            <el-option label="日常维护" value="DAILY" />
            <el-option label="定期维护" value="REGULAR" />
            <el-option label="故障维修" value="REPAIR" />
          </el-select>
        </el-form-item>
        <el-form-item label="维护日期" prop="maintenanceDate">
          <el-date-picker v-model="maintenanceForm.maintenanceDate" type="date" placeholder="选择日期" style="width: 100%" />
        </el-form-item>
        <el-form-item label="维护内容" prop="content">
          <el-input v-model="maintenanceForm.content" type="textarea" :rows="3" placeholder="请输入维护内容" />
        </el-form-item>
        <el-form-item label="下次维护日期" prop="nextMaintenanceDate">
          <el-date-picker v-model="maintenanceForm.nextMaintenanceDate" type="date" placeholder="选择日期" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="maintenanceDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitMaintenance" :loading="submittingMaintenance">确定</el-button>
      </template>
    </el-dialog>

    <!-- 报修弹窗 -->
    <el-dialog v-model="repairDialogVisible" title="设备报修" width="500px">
      <el-form :model="repairForm" :rules="repairRules" ref="repairFormRef" label-width="100px">
        <el-form-item label="设备名称">
          <el-input :value="currentEquipment?.name" disabled />
        </el-form-item>
        <el-form-item label="故障类型" prop="faultType">
          <el-select v-model="repairForm.faultType" placeholder="请选择" style="width: 100%">
            <el-option label="硬件故障" value="HARDWARE" />
            <el-option label="软件故障" value="SOFTWARE" />
            <el-option label="网络故障" value="NETWORK" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>
        <el-form-item label="故障描述" prop="description">
          <el-input v-model="repairForm.description" type="textarea" :rows="3" placeholder="请输入故障描述" />
        </el-form-item>
        <el-form-item label="紧急程度" prop="urgency">
          <el-radio-group v-model="repairForm.urgency">
            <el-radio value="LOW">低</el-radio>
            <el-radio value="MEDIUM">中</el-radio>
            <el-radio value="HIGH">高</el-radio>
            <el-radio value="URGENT">紧急</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="repairDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRepair" :loading="submittingRepair">提交报修</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  getEquipmentList, 
  createEquipment, 
  updateEquipment, 
  deleteEquipment 
} from '@/api/equipment'
import { getCategoryList } from '@/api/category'
import { createEquipmentMaintenance } from '@/api/equipment-maintenance'
import { createEquipmentRepair } from '@/api/equipment-repair'

export default {
  name: 'EquipmentManage',
  setup() {
    const loading = ref(false)
    const submitting = ref(false)
    const submittingMaintenance = ref(false)
    const submittingRepair = ref(false)
    const equipmentList = ref([])
    const categoryList = ref([])
    const dialogVisible = ref(false)
    const maintenanceDialogVisible = ref(false)
    const repairDialogVisible = ref(false)
    const isEdit = ref(false)
    const formRef = ref(null)
    const maintenanceFormRef = ref(null)
    const repairFormRef = ref(null)
    const currentEquipment = ref(null)

    const searchForm = reactive({
      name: '',
      categoryId: '',
      status: ''
    })

    const pagination = reactive({
      page: 1,
      size: 10,
      total: 0
    })

    const form = reactive({
      name: '',
      categoryId: '',
      model: '',
      location: '',
      maxUseHours: 0,
      status: 'AVAILABLE',
      description: '',
      notice: ''
    })

    const rules = {
      name: [{ required: true, message: '请输入设备名称', trigger: 'blur' }],
      categoryId: [{ required: true, message: '请选择设备分类', trigger: 'change' }],
      location: [{ required: true, message: '请输入设备位置', trigger: 'blur' }],
      status: [{ required: true, message: '请选择设备状态', trigger: 'change' }]
    }

    const maintenanceForm = reactive({
      maintenanceType: 'DAILY',
      maintenanceDate: '',
      content: '',
      nextMaintenanceDate: ''
    })

    const maintenanceRules = {
      maintenanceType: [{ required: true, message: '请选择维护类型', trigger: 'change' }],
      maintenanceDate: [{ required: true, message: '请选择维护日期', trigger: 'change' }],
      content: [{ required: true, message: '请输入维护内容', trigger: 'blur' }]
    }

    const repairForm = reactive({
      faultType: '',
      description: '',
      urgency: 'MEDIUM'
    })

    const repairRules = {
      faultType: [{ required: true, message: '请选择故障类型', trigger: 'change' }],
      description: [{ required: true, message: '请输入故障描述', trigger: 'blur' }],
      urgency: [{ required: true, message: '请选择紧急程度', trigger: 'change' }]
    }

    const loadData = async () => {
      loading.value = true
      try {
        const res = await getEquipmentList({
          page: pagination.page,
          size: pagination.size,
          ...searchForm
        })
        equipmentList.value = res.data.content
        pagination.total = res.data.totalElements
      } catch (error) {
        ElMessage.error('加载数据失败')
      } finally {
        loading.value = false
      }
    }

    const loadCategoryList = async () => {
      try {
        const res = await getCategoryList({ type: 'EQUIPMENT' })
        categoryList.value = res.data
      } catch (error) {
        console.error('加载分类失败', error)
      }
    }

    const handleSearch = () => {
      pagination.page = 1
      loadData()
    }

    const handleReset = () => {
      searchForm.name = ''
      searchForm.categoryId = ''
      searchForm.status = ''
      handleSearch()
    }

    const handleAdd = () => {
      isEdit.value = false
      Object.assign(form, {
        name: '',
        categoryId: '',
        model: '',
        location: '',
        maxUseHours: 0,
        status: 'AVAILABLE',
        description: '',
        notice: ''
      })
      dialogVisible.value = true
    }

    const handleEdit = (row) => {
      isEdit.value = true
      currentEquipment.value = row
      Object.assign(form, row)
      dialogVisible.value = true
    }

    const submitForm = async () => {
      await formRef.value.validate()
      
      submitting.value = true
      try {
        if (isEdit.value) {
          await updateEquipment(currentEquipment.value.id, form)
          ElMessage.success('更新成功')
        } else {
          await createEquipment(form)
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

    const handleDelete = async (row) => {
      await ElMessageBox.confirm('确定要删除该设备吗？', '提示', {
        type: 'warning'
      })
      
      try {
        await deleteEquipment(row.id)
        ElMessage.success('删除成功')
        loadData()
      } catch (error) {
        ElMessage.error('删除失败')
      }
    }

    const handleMaintenance = (row) => {
      currentEquipment.value = row
      Object.assign(maintenanceForm, {
        maintenanceType: 'DAILY',
        maintenanceDate: new Date(),
        content: '',
        nextMaintenanceDate: ''
      })
      maintenanceDialogVisible.value = true
    }

    const submitMaintenance = async () => {
      await maintenanceFormRef.value.validate()
      
      submittingMaintenance.value = true
      try {
        await createEquipmentMaintenance({
          equipmentId: currentEquipment.value.id,
          ...maintenanceForm
        })
        ElMessage.success('维护记录已添加')
        maintenanceDialogVisible.value = false
        loadData()
      } catch (error) {
        ElMessage.error(error.message || '操作失败')
      } finally {
        submittingMaintenance.value = false
      }
    }

    const handleRepair = (row) => {
      currentEquipment.value = row
      Object.assign(repairForm, {
        faultType: '',
        description: '',
        urgency: 'MEDIUM'
      })
      repairDialogVisible.value = true
    }

    const submitRepair = async () => {
      await repairFormRef.value.validate()
      
      submittingRepair.value = true
      try {
        await createEquipmentRepair({
          equipmentId: currentEquipment.value.id,
          ...repairForm
        })
        ElMessage.success('报修申请已提交')
        repairDialogVisible.value = false
      } catch (error) {
        ElMessage.error(error.message || '操作失败')
      } finally {
        submittingRepair.value = false
      }
    }

    onMounted(() => {
      loadData()
      loadCategoryList()
    })

    return {
      loading,
      submitting,
      submittingMaintenance,
      submittingRepair,
      equipmentList,
      categoryList,
      dialogVisible,
      maintenanceDialogVisible,
      repairDialogVisible,
      isEdit,
      formRef,
      maintenanceFormRef,
      repairFormRef,
      currentEquipment,
      searchForm,
      pagination,
      form,
      rules,
      maintenanceForm,
      maintenanceRules,
      repairForm,
      repairRules,
      loadData,
      handleSearch,
      handleReset,
      handleAdd,
      handleEdit,
      submitForm,
      handleDelete,
      handleMaintenance,
      submitMaintenance,
      handleRepair,
      submitRepair
    }
  }
}
</script>

<style scoped>
.equipment-manage {
  padding: 20px;
}
</style>