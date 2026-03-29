<template>
  <div class="lab-room-container">
    <!-- 搜索表单 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="queryParams" inline>
        <el-form-item label="场地名称">
          <el-input
              v-model="queryParams.roomName"
              placeholder="请输入场地名称"
              clearable
              @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
            <el-option label="空闲" value="0" />
            <el-option label="占用" value="1" />
            <el-option label="维护中" value="2" />
          </el-select>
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
          <span>场地列表</span>
          <el-button type="primary" @click="handleAdd" v-if="canEdit">
            <el-icon><Plus /></el-icon>
            新增场地
          </el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="roomName" label="场地名称" min-width="150" />
        <el-table-column prop="roomCode" label="场地编号" width="120" />
        <el-table-column prop="location" label="位置" min-width="150" />
        <el-table-column prop="area" label="面积(㎡)" width="100" />
        <el-table-column prop="capacity" label="容纳人数" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status)">
              {{ getStatusName(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看</el-button>
            <el-button type="primary" link @click="handleEdit(row)" v-if="canEdit">编辑</el-button>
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
        <el-form-item label="场地名称" prop="roomName">
          <el-input v-model="form.roomName" placeholder="请输入场地名称" />
        </el-form-item>
        <el-form-item label="场地编号" prop="roomCode">
          <el-input v-model="form.roomCode" placeholder="请输入场地编号" />
        </el-form-item>
        <el-form-item label="位置" prop="location">
          <el-input v-model="form.location" placeholder="请输入位置" />
        </el-form-item>
        <el-form-item label="面积" prop="area">
          <el-input-number v-model="form.area" :min="0" placeholder="请输入面积" />
        </el-form-item>
        <el-form-item label="容纳人数" prop="capacity">
          <el-input-number v-model="form.capacity" :min="0" placeholder="请输入容纳人数" />
        </el-form-item>
        <el-form-item label="管理员" prop="managerName">
          <el-input v-model="form.managerName" placeholder="请输入管理员姓名" />
        </el-form-item>
        <el-form-item label="联系电话" prop="managerPhone">
          <el-input v-model="form.managerPhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="所属院系" prop="deptId">
          <el-select v-model="form.deptId" placeholder="请选择所属院系" style="width: 100%">
            <el-option
              v-for="dept in departmentList"
              :key="dept.id"
              :label="dept.deptName"
              :value="dept.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="场地图片" prop="imageUrl">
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
        <el-form-item label="是否跨院系" prop="isCrossDept">
          <el-switch v-model="form.isCrossDept" active-value="1" inactive-value="0" />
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

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="场地详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="场地名称">{{ detail.roomName }}</el-descriptions-item>
        <el-descriptions-item label="场地编号">{{ detail.roomCode }}</el-descriptions-item>
        <el-descriptions-item label="位置">{{ detail.location }}</el-descriptions-item>
        <el-descriptions-item label="面积">{{ detail.area }} ㎡</el-descriptions-item>
        <el-descriptions-item label="容纳人数">{{ detail.capacity }} 人</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusTag(detail.status)">{{ getStatusName(detail.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="管理员">{{ detail.managerName }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ detail.managerPhone }}</el-descriptions-item>
        <el-descriptions-item label="是否跨院系">
          {{ detail.isCrossDept === '1' ? '是' : '否' }}
        </el-descriptions-item>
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
import { getLabRoomList, getLabRoomById, createLabRoom, updateLabRoom, deleteLabRoom } from '@/api/labRoom'
import { getDepartmentList } from '@/api/system'

const userStore = useUserStore()

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const detailVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const detail = ref({})

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  roomName: '',
  status: ''
})

const form = reactive({
  id: null,
  roomName: '',
  roomCode: '',
  location: '',
  area: null,
  capacity: null,
  managerName: '',
  managerPhone: '',
  deptId: 0,
  imageUrl: '',
  isCrossDept: '0',
  remark: ''
})

const rules = {
  roomName: [{ required: true, message: '请输入场地名称', trigger: 'blur' }],
  roomCode: [{ required: true, message: '请输入场地编号', trigger: 'blur' }],
  location: [{ required: true, message: '请输入位置', trigger: 'blur' }]
}

const canEdit = computed(() => userStore.isAdmin || userStore.isTeacher)
const canDelete = computed(() => userStore.isAdmin)

// 院系列表
const departmentList = ref([])

// 加载院系列表
const loadDepartments = async () => {
  try {
    const res = await getDepartmentList()
    departmentList.value = res.data || []
  } catch (error) {
    console.error('加载院系列表失败', error)
  }
}

// 图片上传配置
const uploadUrl = ref('/api/lab-rooms/upload-image')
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

const getStatusTag = (status) => {
  const map = { '0': 'success', '1': 'warning', '2': 'danger' }
  return map[status] || ''
}

const getStatusName = (status) => {
  const map = { '0': '空闲', '1': '占用', '2': '维护中' }
  return map[status] || '未知'
}

const loadData = async () => {
  loading.value = true
  try {
    // 过滤空字符串参数
    const params = {}
    Object.keys(queryParams).forEach(key => {
      if (queryParams[key] !== '' && queryParams[key] !== null && queryParams[key] !== undefined) {
        params[key] = queryParams[key]
      }
    })
    const res = await getLabRoomList(params)
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryParams.pageNum = 1
  loadData()
}

const handleReset = () => {
  queryParams.roomName = ''
  queryParams.status = ''
  handleQuery()
}

const resetForm = () => {
  form.id = null
  form.roomName = ''
  form.roomCode = ''
  form.location = ''
  form.area = null
  form.capacity = null
  form.managerName = ''
  form.managerPhone = ''
  form.deptId = 0
  form.imageUrl = ''
  form.isCrossDept = '0'
  form.remark = ''
}

const handleAdd = () => {
  resetForm()
  dialogTitle.value = '新增场地'
  dialogVisible.value = true
}

const handleEdit = async (row) => {
  resetForm()
  dialogTitle.value = '编辑场地'
  try {
    const res = await getLabRoomById(row.id)
    Object.assign(form, res.data)
    dialogVisible.value = true
  } catch (error) {
    console.error('获取场地详情失败', error)
  }
}

const handleView = async (row) => {
  try {
    const res = await getLabRoomById(row.id)
    detail.value = res.data
    detailVisible.value = true
  } catch (error) {
    console.error('获取场地详情失败', error)
  }
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm('确定要删除该场地吗？', '提示', {
    type: 'warning'
  })
  await deleteLabRoom(row.id)
  ElMessage.success('删除成功')
  loadData()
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
      await updateLabRoom(form.id, form)
      ElMessage.success('更新成功')
    } else {
      await createLabRoom(form)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  loadData()
  loadDepartments()
})
</script>

<style lang="scss" scoped>
.lab-room-container {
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