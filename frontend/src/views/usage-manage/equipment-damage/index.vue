<template>
  <div class="equipment-damage-report">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>设备损耗上报</span>
          <el-button type="primary" @click="handleAdd">上报损耗</el-button>
        </div>
      </template>
      
      <!-- 搜索表单 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="设备名称">
          <el-input v-model="queryParams.equipmentName" placeholder="请输入设备名称" clearable />
        </el-form-item>
        <el-form-item label="损坏程度">
          <el-select v-model="queryParams.damageLevel" placeholder="请选择损坏程度" clearable>
            <el-option label="轻微" value="MINOR" />
            <el-option label="中等" value="MODERATE" />
            <el-option label="严重" value="SEVERE" />
          </el-select>
        </el-form-item>
        <el-form-item label="处理状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
            <el-option label="待处理" value="PENDING" />
            <el-option label="处理中" value="PROCESSING" />
            <el-option label="已处理" value="RESOLVED" />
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
        <el-table-column prop="damageLevel" label="损坏程度" width="100">
          <template #default="{ row }">
            <el-tag :type="getDamageLevelType(row.damageLevel)">{{ getDamageLevelText(row.damageLevel) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="损坏描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="reporterName" label="上报人" width="100" />
        <el-table-column prop="reportTime" label="上报时间" width="160" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="图片" width="80">
          <template #default="{ row }">
            <el-button v-if="row.images" type="primary" link @click="handleViewImages(row)">查看</el-button>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">详情</el-button>
            <el-button v-if="row.status === 'PENDING'" type="primary" link @click="handleEdit(row)">编辑</el-button>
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
        <el-form-item label="损坏程度" prop="damageLevel">
          <el-radio-group v-model="form.damageLevel">
            <el-radio label="MINOR">轻微</el-radio>
            <el-radio label="MODERATE">中等</el-radio>
            <el-radio label="SEVERE">严重</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="损坏描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请详细描述设备损坏情况" />
        </el-form-item>
        <el-form-item label="上传图片">
          <el-upload
            v-model:file-list="fileList"
            action="/api/upload"
            list-type="picture-card"
            :on-success="handleUploadSuccess"
            :on-remove="handleRemove"
            accept="image/*"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">提交</el-button>
      </template>
    </el-dialog>
    
    <!-- 图片预览对话框 -->
    <el-dialog v-model="imageDialogVisible" title="损坏图片" width="800px">
      <div class="image-list">
        <el-image
          v-for="(img, index) in currentImages"
          :key="index"
          :src="img"
          :preview-src-list="currentImages"
          fit="contain"
          style="width: 200px; height: 200px; margin: 10px"
        />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import * as usageManageApi from '@/api/usageManage'
import * as equipmentApi from '@/api/equipment'
import * as userApi from '@/api/user'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const equipments = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('上报损耗')
const formRef = ref(null)
const fileList = ref([])
const imageDialogVisible = ref(false)
const currentImages = ref([])

const queryParams = reactive({
  page: 1,
  size: 10,
  equipmentName: '',
  damageLevel: '',
  status: ''
})

const form = reactive({
  id: null,
  equipmentId: null,
  damageLevel: 'MINOR',
  description: '',
  images: '',
  remark: ''
})

const rules = {
  equipmentId: [{ required: true, message: '请选择设备', trigger: 'change' }],
  damageLevel: [{ required: true, message: '请选择损坏程度', trigger: 'change' }],
  description: [{ required: true, message: '请输入损坏描述', trigger: 'blur' }]
}

onMounted(() => {
  loadEquipments()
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

const loadData = async () => {
  loading.value = true
  try {
    const res = await api.equipmentDamage.list(queryParams)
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
  queryParams.damageLevel = ''
  queryParams.status = ''
  handleSearch()
}

const handleAdd = () => {
  dialogTitle.value = '上报损耗'
  Object.assign(form, {
    id: null,
    equipmentId: null,
    damageLevel: 'MINOR',
    description: '',
    images: '',
    remark: ''
  })
  fileList.value = []
  dialogVisible.value = true
}

const handleView = (row) => {
  dialogTitle.value = '查看详情'
  Object.assign(form, row)
  if (row.images) {
    fileList.value = row.images.split(',').map((url, index) => ({
      name: `image-${index}`,
      url
    }))
  }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑损耗'
  Object.assign(form, row)
  if (row.images) {
    fileList.value = row.images.split(',').map((url, index) => ({
      name: `image-${index}`,
      url
    }))
  }
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该记录吗？', '提示', {
      type: 'warning'
    })
    await api.equipmentDamage.delete(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleViewImages = (row) => {
  currentImages.value = row.images.split(',')
  imageDialogVisible.value = true
}

const handleUploadSuccess = (response, file) => {
  if (response.code === 200) {
    const urls = form.images ? form.images.split(',') : []
    urls.push(response.data.url)
    form.images = urls.join(',')
  }
}

const handleRemove = (file) => {
  const urls = form.images ? form.images.split(',') : []
  const index = urls.findIndex(url => url === file.url || url === file.response?.data?.url)
  if (index > -1) {
    urls.splice(index, 1)
    form.images = urls.join(',')
  }
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    if (form.id) {
      await api.equipmentDamage.update(form)
      ElMessage.success('更新成功')
    } else {
      await api.equipmentDamage.create(form)
      ElMessage.success('上报成功')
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

const getDamageLevelType = (level) => {
  const map = {
    'MINOR': 'success',
    'MODERATE': 'warning',
    'SEVERE': 'danger'
  }
  return map[level] || 'info'
}

const getDamageLevelText = (level) => {
  const map = {
    'MINOR': '轻微',
    'MODERATE': '中等',
    'SEVERE': '严重'
  }
  return map[level] || level
}

const getStatusType = (status) => {
  const map = {
    'PENDING': 'warning',
    'PROCESSING': 'primary',
    'RESOLVED': 'success'
  }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = {
    'PENDING': '待处理',
    'PROCESSING': '处理中',
    'RESOLVED': '已处理'
  }
  return map[status] || status
}
</script>

<style scoped>
.equipment-damage-report {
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
.image-list {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
}
</style>