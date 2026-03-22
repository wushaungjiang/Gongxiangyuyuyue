<template>
  <div class="lab-room-manage">
    <el-card>
      <div style="margin-bottom: 20px">
        <el-button type="primary" @click="handleAdd">新增场地</el-button>
      </div>

      <!-- 搜索区域 -->
      <el-form :model="searchForm" inline style="margin-bottom: 20px">
        <el-form-item label="场地名称">
          <el-input v-model="searchForm.name" placeholder="请输入场地名称" clearable />
        </el-form-item>
        <el-form-item label="场地类型">
          <el-select v-model="searchForm.type" placeholder="请选择" clearable>
            <el-option label="实验室" value="LAB" />
            <el-option label="教室" value="CLASSROOM" />
            <el-option label="会议室" value="MEETING" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择" clearable>
            <el-option label="可用" value="AVAILABLE" />
            <el-option label="使用中" value="IN_USE" />
            <el-option label="不可用" value="UNAVAILABLE" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 场地列表 -->
      <el-table :data="labRoomList" v-loading="loading" border>
        <el-table-column prop="name" label="场地名称" />
        <el-table-column prop="type" label="类型">
          <template #default="{ row }">
            <el-tag v-if="row.type === 'LAB'" type="success">实验室</el-tag>
            <el-tag v-else-if="row.type === 'CLASSROOM'">教室</el-tag>
            <el-tag v-else-if="row.type === 'MEETING'" type="warning">会议室</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="location" label="位置" />
        <el-table-column prop="capacity" label="容纳人数" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag v-if="row.status === 'AVAILABLE'" type="success">可用</el-tag>
            <el-tag v-else-if="row.status === 'IN_USE'" type="warning">使用中</el-tag>
            <el-tag v-else type="info">不可用</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="isPublished" label="上架状态">
          <template #default="{ row }">
            <el-switch v-model="row.isPublished" @change="handlePublishChange(row)" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="success" size="small" @click="handleSchedule(row)">开放时间</el-button>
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
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑场地' : '新增场地'" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="场地名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入场地名称" />
        </el-form-item>
        <el-form-item label="场地类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择" style="width: 100%">
            <el-option label="实验室" value="LAB" />
            <el-option label="教室" value="CLASSROOM" />
            <el-option label="会议室" value="MEETING" />
          </el-select>
        </el-form-item>
        <el-form-item label="位置" prop="location">
          <el-input v-model="form.location" placeholder="请输入位置" />
        </el-form-item>
        <el-form-item label="容纳人数" prop="capacity">
          <el-input-number v-model="form.capacity" :min="1" />
        </el-form-item>
        <el-form-item label="场地描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入场地描述" />
        </el-form-item>
        <el-form-item label="设备配置" prop="equipment">
          <el-input v-model="form.equipment" type="textarea" :rows="3" placeholder="请输入设备配置" />
        </el-form-item>
        <el-form-item label="注意事项" prop="notice">
          <el-input v-model="form.notice" type="textarea" :rows="3" placeholder="请输入注意事项" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>

    <!-- 开放时间设置弹窗 -->
    <el-dialog v-model="scheduleDialogVisible" title="开放时间设置" width="800px">
      <el-button type="primary" size="small" @click="addSchedule" style="margin-bottom: 15px">添加时间段</el-button>
      <el-table :data="scheduleList" border>
        <el-table-column prop="weekDay" label="星期" width="120">
          <template #default="{ row }">
            <el-select v-model="row.weekDay" placeholder="请选择">
              <el-option v-for="(day, index) in weekDays" :key="index" :label="day" :value="index" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="150">
          <template #default="{ row }">
            <el-time-select
              v-model="row.startTime"
              :max-time="row.endTime"
              placeholder="开始时间"
              start="08:00"
              step="00:30"
              end="22:00"
            />
          </template>
        </el-table-column>
        <el-table-column prop="endTime" label="结束时间" width="150">
          <template #default="{ row }">
            <el-time-select
              v-model="row.endTime"
              :min-time="row.startTime"
              placeholder="结束时间"
              start="08:00"
              step="00:30"
              end="22:00"
            />
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-switch v-model="row.status" active-value="OPEN" inactive-value="CLOSED" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ $index }">
            <el-button type="danger" size="small" @click="removeSchedule($index)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="scheduleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveSchedule" :loading="savingSchedule">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  getLabRoomList, 
  createLabRoom, 
  updateLabRoom, 
  deleteLabRoom,
  getLabRoomSchedule,
  updateLabRoomSchedule
} from '@/api/labRoom'

export default {
  name: 'LabRoomManage',
  setup() {
    const loading = ref(false)
    const submitting = ref(false)
    const savingSchedule = ref(false)
    const labRoomList = ref([])
    const dialogVisible = ref(false)
    const scheduleDialogVisible = ref(false)
    const isEdit = ref(false)
    const formRef = ref(null)
    const currentRoomId = ref(null)

    const weekDays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']

    const searchForm = reactive({
      name: '',
      type: '',
      status: ''
    })

    const pagination = reactive({
      page: 1,
      size: 10,
      total: 0
    })

    const form = reactive({
      name: '',
      type: '',
      location: '',
      capacity: 30,
      description: '',
      equipment: '',
      notice: ''
    })

    const rules = {
      name: [{ required: true, message: '请输入场地名称', trigger: 'blur' }],
      type: [{ required: true, message: '请选择场地类型', trigger: 'change' }],
      location: [{ required: true, message: '请输入位置', trigger: 'blur' }],
      capacity: [{ required: true, message: '请输入容纳人数', trigger: 'change' }]
    }

    const scheduleList = ref([])

    const loadData = async () => {
      loading.value = true
      try {
        const res = await getLabRoomList({
          page: pagination.page,
          size: pagination.size,
          ...searchForm
        })
        labRoomList.value = res.data.content
        pagination.total = res.data.totalElements
      } catch (error) {
        ElMessage.error('加载数据失败')
      } finally {
        loading.value = false
      }
    }

    const handleSearch = () => {
      pagination.page = 1
      loadData()
    }

    const handleReset = () => {
      searchForm.name = ''
      searchForm.type = ''
      searchForm.status = ''
      handleSearch()
    }

    const handleAdd = () => {
      isEdit.value = false
      Object.assign(form, {
        name: '',
        type: '',
        location: '',
        capacity: 30,
        description: '',
        equipment: '',
        notice: ''
      })
      dialogVisible.value = true
    }

    const handleEdit = (row) => {
      isEdit.value = true
      currentRoomId.value = row.id
      Object.assign(form, row)
      dialogVisible.value = true
    }

    const submitForm = async () => {
      await formRef.value.validate()
      
      submitting.value = true
      try {
        if (isEdit.value) {
          await updateLabRoom(currentRoomId.value, form)
          ElMessage.success('更新成功')
        } else {
          await createLabRoom(form)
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
      await ElMessageBox.confirm('确定要删除该场地吗？', '提示', {
        type: 'warning'
      })
      
      try {
        await deleteLabRoom(row.id)
        ElMessage.success('删除成功')
        loadData()
      } catch (error) {
        ElMessage.error('删除失败')
      }
    }

    const handlePublishChange = async (row) => {
      try {
        await updateLabRoom(row.id, { isPublished: row.isPublished })
        ElMessage.success('更新成功')
      } catch (error) {
        row.isPublished = !row.isPublished
        ElMessage.error('更新失败')
      }
    }

    const handleSchedule = async (row) => {
      currentRoomId.value = row.id
      try {
        const res = await getLabRoomSchedule(row.id)
        scheduleList.value = res.data.length > 0 ? res.data : [createEmptySchedule()]
        scheduleDialogVisible.value = true
      } catch (error) {
        ElMessage.error('加载开放时间失败')
      }
    }

    const createEmptySchedule = () => ({
      weekDay: 1,
      startTime: '08:00',
      endTime: '18:00',
      status: 'OPEN'
    })

    const addSchedule = () => {
      scheduleList.value.push(createEmptySchedule())
    }

    const removeSchedule = (index) => {
      scheduleList.value.splice(index, 1)
    }

    const saveSchedule = async () => {
      savingSchedule.value = true
      try {
        await updateLabRoomSchedule(currentRoomId.value, scheduleList.value)
        ElMessage.success('保存成功')
        scheduleDialogVisible.value = false
      } catch (error) {
        ElMessage.error('保存失败')
      } finally {
        savingSchedule.value = false
      }
    }

    onMounted(() => {
      loadData()
    })

    return {
      loading,
      submitting,
      savingSchedule,
      labRoomList,
      dialogVisible,
      scheduleDialogVisible,
      isEdit,
      formRef,
      currentRoomId,
      weekDays,
      searchForm,
      pagination,
      form,
      rules,
      scheduleList,
      loadData,
      handleSearch,
      handleReset,
      handleAdd,
      handleEdit,
      submitForm,
      handleDelete,
      handlePublishChange,
      handleSchedule,
      addSchedule,
      removeSchedule,
      saveSchedule
    }
  }
}
</script>

<style scoped>
.lab-room-manage {
  padding: 20px;
}
</style>