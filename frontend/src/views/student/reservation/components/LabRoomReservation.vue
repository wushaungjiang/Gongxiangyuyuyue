<template>
  <div class="lab-room-reservation">
    <!-- 搜索区域 -->
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="场地名称">
          <el-input v-model="searchForm.name" placeholder="请输入场地名称" clearable />
        </el-form-item>
        <el-form-item label="场地类型">
          <el-select v-model="searchForm.type" placeholder="请选择" clearable>
            <el-option v-for="cat in categoryList" :key="cat.id" :label="cat.categoryName || cat.name" :value="cat.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 场地列表 -->
    <el-card class="list-card">
      <el-table :data="labRoomList" v-loading="loading" border>
        <el-table-column prop="roomName" label="场地名称" />
        <el-table-column prop="categoryName" label="资源类型">
          <template #default="{ row }">
            {{ row.categoryName || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="deptName" label="所属院系">
          <template #default="{ row }">
            {{ row.deptName || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="location" label="位置" />
        <el-table-column prop="capacity" label="容纳人数" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag v-if="row.status === '0'" type="success">空闲</el-tag>
            <el-tag v-else-if="row.status === '1'" type="warning">占用</el-tag>
            <el-tag v-else-if="row.status === '2'" type="danger">维护中</el-tag>
            <el-tag v-else type="info">未知</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleViewSchedule(row)">查看开放时间</el-button>
            <el-button type="success" size="small" @click="handleReserve(row)" 
                       :disabled="row.status !== '0'">预约</el-button>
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
      />
    </el-card>

    <!-- 开放时间弹窗 -->
    <el-dialog v-model="scheduleDialogVisible" title="开放时间" width="600px">
      <el-table :data="scheduleList" border>
        <el-table-column prop="weekDay" label="星期">
          <template #default="{ row }">
            {{ ['周日', '周一', '周二', '周三', '周四', '周五', '周六'][row.weekDay] }}
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" />
        <el-table-column prop="endTime" label="结束时间" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag v-if="row.status === 'OPEN'" type="success">开放</el-tag>
            <el-tag v-else type="info">关闭</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 预约弹窗 -->
    <el-dialog v-model="reserveDialogVisible" title="场地预约" width="500px">
      <el-form :model="reserveForm" :rules="reserveRules" ref="reserveFormRef" label-width="100px">
        <el-form-item label="场地名称">
          <el-input :value="currentRoom?.name" disabled />
        </el-form-item>
        <el-form-item label="预约日期" prop="reserveDate">
          <el-date-picker
            v-model="reserveForm.reserveDate"
            type="date"
            placeholder="选择日期"
            :disabled-date="disabledDate"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-time-select
            v-model="reserveForm.startTime"
            :max-time="reserveForm.endTime"
            placeholder="选择开始时间"
            start="08:00"
            step="00:30"
            end="22:00"
          />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-time-select
            v-model="reserveForm.endTime"
            :min-time="reserveForm.startTime"
            placeholder="选择结束时间"
            start="08:00"
            step="00:30"
            end="22:00"
          />
        </el-form-item>
        <el-form-item label="使用目的" prop="reason">
          <el-input v-model="reserveForm.reason" type="textarea" :rows="3" placeholder="请输入使用目的" />
        </el-form-item>
        <el-form-item label="参与人数" prop="participantCount">
          <el-input-number v-model="reserveForm.participantCount" :min="1" :max="currentRoom?.capacity || 100" />
        </el-form-item>
        <el-form-item label="联系人" prop="contactPerson">
          <el-input v-model="reserveForm.contactPerson" placeholder="请输入联系人姓名" />
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="reserveForm.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reserveDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReserve" :loading="submitting">提交预约</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getLabRoomList, getLabRoomSchedule } from '@/api/labRoom'
import { createReservation } from '@/api/reservation'

export default {
  name: 'LabRoomReservation',
  setup() {
    const loading = ref(false)
    const submitting = ref(false)
    const labRoomList = ref([])
    const scheduleList = ref([])
    const currentRoom = ref(null)
    const scheduleDialogVisible = ref(false)
    const reserveDialogVisible = ref(false)
    const reserveFormRef = ref(null)

    const searchForm = reactive({
      name: '',
      type: ''
    })

    const pagination = reactive({
      page: 1,
      size: 10,
      total: 0
    })

    const reserveForm = reactive({
      resourceId: null,
      resourceType: '1', // 场地类型为1
      reserveDate: '',
      startTime: '',
      endTime: '',
      reason: '',
      participantCount: 1,
      contactPerson: '',
      contactPhone: ''
    })

    const reserveRules = {
      reserveDate: [{ required: true, message: '请选择预约日期', trigger: 'change' }],
      startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
      endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
      reason: [{ required: true, message: '请输入使用目的', trigger: 'blur' }],
      participantCount: [{ required: true, message: '请输入参与人数', trigger: 'change' }]
    }

    const loadData = async () => {
      loading.value = true
      try {
        const res = await getLabRoomList({
          page: pagination.page,
          size: pagination.size,
          ...searchForm
        })
        labRoomList.value = res.data?.records || res.data?.content || []
        pagination.total = res.data?.total || res.data?.totalElements || 0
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
      handleSearch()
    }

    const handleViewSchedule = async (row) => {
      currentRoom.value = row
      try {
        const res = await getLabRoomSchedule(row.id)
        scheduleList.value = res.data
        scheduleDialogVisible.value = true
      } catch (error) {
        ElMessage.error('加载开放时间失败')
      }
    }

    const handleReserve = (row) => {
      currentRoom.value = row
      reserveForm.resourceId = row.id
      reserveForm.resourceType = '1' // 场地类型为1
      reserveForm.reserveDate = ''
      reserveForm.startTime = ''
      reserveForm.endTime = ''
      reserveForm.reason = ''
      reserveForm.participantCount = 1
      reserveForm.contactPerson = ''
      reserveForm.contactPhone = ''
      reserveDialogVisible.value = true
    }

    const disabledDate = (date) => {
      return date < new Date()
    }

    const submitReserve = async () => {
      await reserveFormRef.value.validate()
      
      // 组合日期和时间为完整的 LocalDateTime 格式
      const submitData = {
        ...reserveForm,
        startTime: combineDateTime(reserveForm.reserveDate, reserveForm.startTime),
        endTime: combineDateTime(reserveForm.reserveDate, reserveForm.endTime)
      }
      delete submitData.reserveDate // 删除单独的日期字段
      
      submitting.value = true
      try {
        await createReservation(submitData)
        ElMessage.success('预约申请已提交，请等待审核')
        reserveDialogVisible.value = false
      } catch (error) {
        ElMessage.error(error.message || '预约失败')
      } finally {
        submitting.value = false
      }
    }

    // 组合日期和时间为 LocalDateTime 格式
    const combineDateTime = (date, time) => {
      if (!date || !time) return null
      const dateStr = typeof date === 'string' ? date : date.toISOString().split('T')[0]
      return `${dateStr}T${time}:00` // 格式: 2024-01-01T08:00:00
    }

    const loadCategoryList = async () => {
      try {
        const res = await getCategoryList({ type: '1' })
        categoryList.value = res.data || []
      } catch (error) {
        console.error('加载分类失败', error)
      }
    }

    onMounted(() => {
      loadData()
    })

    return {
      loading,
      submitting,
      labRoomList,
      scheduleList,
      currentRoom,
      scheduleDialogVisible,
      reserveDialogVisible,
      reserveFormRef,
      searchForm,
      pagination,
      reserveForm,
      reserveRules,
      loadData,
      handleSearch,
      handleReset,
      handleViewSchedule,
      handleReserve,
      disabledDate,
      submitReserve
    }
  }
}
</script>

<style scoped>
.lab-room-reservation .search-card {
  margin-bottom: 20px;
}
</style>