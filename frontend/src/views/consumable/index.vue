<template>
  <div class="consumable-container">
    <!-- 搜索表单 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="queryParams" inline>
        <el-form-item label="耗材名称">
          <el-input
              v-model="queryParams.consumableName"
              placeholder="请输入耗材名称"
              clearable
              @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="规格型号">
          <el-input
              v-model="queryParams.specification"
              placeholder="请输入规格型号"
              clearable
              @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>耗材列表</span>
          <el-button type="primary" @click="handleAdd" v-if="canEdit">
            <el-icon><Plus /></el-icon>
            新增耗材
          </el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="consumableName" label="耗材名称" min-width="150" />
        <el-table-column prop="specification" label="规格型号" width="120" />
        <el-table-column prop="unit" label="单位" width="80" />
        <el-table-column prop="stockQuantity" label="库存数量" width="100">
          <template #default="{ row }">
            <span :class="{ 'low-stock': row.stockQuantity <= row.warningThreshold }">
              {{ row.stockQuantity }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="warningThreshold" label="预警阈值" width="100" />
        <el-table-column label="库存状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.stockQuantity <= row.warningThreshold ? 'danger' : 'success'">
              {{ row.stockQuantity <= row.warningThreshold ? '库存不足' : '正常' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看</el-button>
            <el-button type="primary" link @click="handleEdit(row)" v-if="canEdit">编辑</el-button>
            <el-button type="success" link @click="handleStock(row)" v-if="canEdit">库存</el-button>
            <el-button type="danger" link @click="handleDelete(row)" v-if="canDelete">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
          class="pagination"
      />
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
        v-model="dialogVisible"
        :title="dialogTitle"
        width="600px"
        @close="handleDialogClose"
    >
      <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-width="100px"
      >
        <el-form-item label="耗材名称" prop="consumableName">
          <el-input v-model="form.consumableName" placeholder="请输入耗材名称" />
        </el-form-item>
        <el-form-item label="规格型号" prop="specification">
          <el-input v-model="form.specification" placeholder="请输入规格型号" />
        </el-form-item>
        <el-form-item label="单位" prop="unit">
          <el-input v-model="form.unit" placeholder="请输入单位" />
        </el-form-item>
        <el-form-item label="库存数量" prop="stock">
          <el-input-number v-model="form.stock" :min="0" placeholder="请输入库存数量" style="width: 100%" />
        </el-form-item>
        <el-form-item label="预警阈值" prop="warningStock">
          <el-input-number v-model="form.warningStock" :min="0" placeholder="请输入预警阈值" style="width: 100%" />
        </el-form-item>
        <el-form-item label="所属院系" prop="deptId">
          <el-select v-model="form.deptId" placeholder="请选择所属院系" style="width: 100%">
            <el-option label="公共资源" :value="0" />
            <el-option
              v-for="dept in departmentList"
              :key="dept.id"
              :label="dept.deptName"
              :value="dept.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="耗材图片" prop="imageUrl">
          <el-upload
            class="image-uploader"
            :action="uploadUrl"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload"
            accept="image/*"
          >
            <img v-if="form.imageUrl" :src="form.imageUrl" class="uploaded-image" />
            <el-icon v-else class="upload-icon"><Plus /></el-icon>
          </el-upload>
          <div class="upload-tip">支持上传 jpg、png 格式图片，大小不超过 2MB</div>
        </el-form-item>
        <el-form-item label="存放位置" prop="location">
          <el-input v-model="form.location" placeholder="请输入存放位置" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" rows="3" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 库存调整对话框 -->
    <el-dialog v-model="stockVisible" title="库存调整" width="400px">
      <el-form :model="stockForm" label-width="100px">
        <el-form-item label="当前库存">
          <span>{{ currentStock }}</span>
        </el-form-item>
        <el-form-item label="调整数量">
          <el-input-number v-model="stockForm.quantity" placeholder="正数为增加，负数为减少" style="width: 100%" />
        </el-form-item>
        <el-form-item label="调整后库存">
          <span :class="{ 'low-stock': currentStock + stockForm.quantity <= 0 }">
            {{ currentStock + stockForm.quantity }}
          </span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="stockVisible = false">取消</el-button>
        <el-button type="primary" :loading="stockLoading" @click="handleStockSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="耗材详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="耗材名称">{{ detail.consumableName }}</el-descriptions-item>
        <el-descriptions-item label="规格型号">{{ detail.specification }}</el-descriptions-item>
        <el-descriptions-item label="单位">{{ detail.unit }}</el-descriptions-item>
        <el-descriptions-item label="库存数量">{{ detail.stock }}</el-descriptions-item>
        <el-descriptions-item label="预警阈值">{{ detail.warningStock }}</el-descriptions-item>
        <el-descriptions-item label="存放位置">{{ detail.location }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detail.createTime }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detail.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { getConsumableList, getConsumableById, createConsumable, updateConsumable, deleteConsumable, updateStock } from '@/api/consumable'
import { getDepartmentList } from '@/api/system'

const userStore = useUserStore()

const loading = ref(false)
const submitLoading = ref(false)
const stockLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const detailVisible = ref(false)
const stockVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const detail = ref({})
const currentStock = ref(0)
const currentId = ref(null)
const departmentList = ref([])

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  consumableName: '',
  specification: ''
})

const form = reactive({
  id: null,
  consumableName: '',
  specification: '',
  unit: '',
  stockQuantity: 0,
  warningThreshold: 0,
  deptId: 0,
  imageUrl: '',
  remark: ''
})

const stockForm = reactive({
  quantity: 0
})

const rules = {
  consumableName: [{ required: true, message: '请输入耗材名称', trigger: 'blur' }],
  unit: [{ required: true, message: '请输入单位', trigger: 'blur' }],
  stockQuantity: [{ required: true, message: '请输入库存数量', trigger: 'blur' }],
  warningThreshold: [{ required: true, message: '请输入预警阈值', trigger: 'blur' }],
  deptId: [{ required: true, message: '请选择所属院系', trigger: 'change' }]
}

const canEdit = computed(() => userStore.isAdmin || userStore.role === 'manager')
const canDelete = computed(() => userStore.isAdmin)

const loadDepartments = async () => {
  try {
    const res = await getDepartmentList()
    departmentList.value = res.data || []
  } catch (error) {
    console.error('加载院系列表失败:', error)
  }
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getConsumableList(queryParams)
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('加载耗材列表失败:', error)
    ElMessage.error('加载耗材列表失败')
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryParams.pageNum = 1
  loadData()
}

const handleReset = () => {
  queryParams.consumableName = ''
  queryParams.specification = ''
  handleQuery()
}

// 图片上传配置
const uploadUrl = ref('/api/consumables/upload-image')
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${localStorage.getItem('token')}`
}))

const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB!')
    return false
  }
  return true
}

const handleUploadSuccess = (response) => {
  if (response.code === 200) {
    form.imageUrl = response.data
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error(response.message || '图片上传失败')
  }
}

const resetForm = () => {
  Object.assign(form, {
    id: null,
    consumableName: '',
    consumableCode: '',
    specification: '',
    unit: '',
    stockQuantity: 0,
    warningThreshold: 0,
    deptId: 0,
    imageUrl: '',
    remark: ''
  })
}

const handleAdd = () => {
  resetForm()
  dialogTitle.value = '新增耗材'
  dialogVisible.value = true
}

const handleEdit = async (row) => {
  resetForm()
  dialogTitle.value = '编辑耗材'
  try {
    const res = await getConsumableById(row.id)
    Object.assign(form, res.data)
    dialogVisible.value = true
  } catch (error) {
    console.error('获取耗材详情失败', error)
  }
}

const handleView = async (row) => {
  try {
    const res = await getConsumableById(row.id)
    detail.value = res.data
    detailVisible.value = true
  } catch (error) {
    console.error('获取耗材详情失败', error)
  }
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm('确定要删除该耗材吗？', '提示', {
    type: 'warning'
  })
  await deleteConsumable(row.id)
  ElMessage.success('删除成功')
  loadData()
}

const handleStock = (row) => {
  currentId.value = row.id
  currentStock.value = row.stockQuantity
  stockForm.quantity = 0
  stockVisible.value = true
}

const handleStockSubmit = async () => {
  stockLoading.value = true
  try {
    await updateStock(currentId.value, stockForm.quantity)
    ElMessage.success('库存调整成功')
    stockVisible.value = false
    loadData()
  } finally {
    stockLoading.value = false
  }
}

const handleDialogClose = () => {
  formRef.value?.resetFields()
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    if (form.id) {
      await updateConsumable(form.id, form)
      ElMessage.success('更新成功')
    } else {
      await createConsumable(form)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  loadDepartments()
  loadData()
})
</script>

<style lang="scss" scoped>
.consumable-container {
  .search-card {
    margin-bottom: 20px;
  }

  .table-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .pagination {
      margin-top: 20px;
      justify-content: flex-end;
    }
  }

  .low-stock {
    color: #f56c6c;
    font-weight: bold;
  }

  .image-uploader {
    :deep(.el-upload) {
      border: 1px dashed #d9d9d9;
      border-radius: 6px;
      cursor: pointer;
      position: relative;
      overflow: hidden;
      transition: border-color 0.3s;
      width: 178px;
      height: 178px;
      display: flex;
      align-items: center;
      justify-content: center;

      &:hover {
        border-color: #409eff;
      }
    }

    .uploaded-image {
      width: 178px;
      height: 178px;
      display: block;
      object-fit: cover;
    }

    .upload-icon {
      font-size: 28px;
      color: #8c939d;
    }
  }

  .upload-tip {
    font-size: 12px;
    color: #909399;
    margin-top: 8px;
  }
}
</style>