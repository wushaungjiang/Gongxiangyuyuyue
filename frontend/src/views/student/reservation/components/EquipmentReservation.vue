<template>
  <div class="equipment-reservation">
    <!-- 搜索区域 -->
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="设备名称">
          <el-input v-model="searchForm.name" placeholder="请输入设备名称" clearable />
        </el-form-item>
        <el-form-item label="设备分类">
          <el-select v-model="searchForm.categoryId" placeholder="请选择分类" clearable>
            <el-option v-for="cat in categoryList" :key="cat.id" :label="cat.name" :value="cat.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="设备状态">
          <el-select v-model="searchForm.status" placeholder="请选择" clearable>
            <el-option label="可用" value="AVAILABLE" />
            <el-option label="使用中" value="IN_USE" />
            <el-option label="维护中" value="MAINTENANCE" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 设备列表 -->
    <el-card class="list-card">
      <el-table :data="equipmentList" v-loading="loading" border>
        <el-table-column prop="name" label="设备名称" />
        <el-table-column prop="categoryName" label="分类" />
        <el-table-column prop="model" label="型号" />
        <el-table-column prop="location" label="位置" />
        <el-table-column prop="maxUseHours" label="最大使用时长(小时)">
          <template #default="{ row }">
            <el-tag>{{ row.maxUseHours || '无限制' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag v-if="row.status === 'AVAILABLE'" type="success">可用</el-tag>
            <el-tag v-else-if="row.status === 'IN_USE'" type="warning">使用中</el-tag>
            <el-tag v-else-if="row.status === 'MAINTENANCE'" type="danger">维护中</el-tag>
            <el-tag v-else type="info">不可用</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleViewDetail(row)">详情</el-button>
            <el-button type="success" size="small" @click="handleReserve(row)" 
                       :disabled="row.status !== 'AVAILABLE'">预约</el-button>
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

    <!-- 设备详情弹窗 -->
    <el-dialog v-model="detailDialogVisible" title="设备详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="设备名称">{{ currentEquipment?.name }}</el-descriptions-item>
        <el-descriptions-item label="设备型号">{{ currentEquipment?.model }}</el-descriptions-item>
        <el-descriptions-item label="设备分类">{{ currentEquipment?.categoryName }}</el-descriptions-item>
        <el-descriptions-item label="设备位置">{{ currentEquipment?.location }}</el-descriptions-item>
        <el-descriptions-item label="最大使用时长">{{ currentEquipment?.maxUseHours || '无限制' }}小时</el-descriptions-item>
        <el-descriptions-item label="设备状态">
          <el-tag v-if="currentEquipment?.status === 'AVAILABLE'" type="success">可用</el-tag>
          <el-tag v-else-if="currentEquipment?.status === 'IN_USE'" type="warning">使用中</el-tag>
          <el-tag v-else-if="currentEquipment?.status === 'MAINTENANCE'" type="danger">维护中</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="设备描述" :span="2">{{ currentEquipment?.description }}</el-descriptions-item>
        <el-descriptions-item label="注意事项" :span="2">{{ currentEquipment?.notice }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 预约弹窗 -->
    <el-dialog v-model="reserveDialogVisible" title="设备预约" width="500px">
      <el-alert v-if="currentEquipment?.maxUseHours" 
                :title="`该设备单次最大使用时长为${currentEquipment.maxUseHours}小时`" 
                type="warning" 
                :closable="false"
                style="margin-bottom: 20px" />
      
      <el-form :model="reserveForm" :rules="reserveRules" ref="reserveFormRef" label-width="100px">
        <el-form-item label="设备名称">
          <el-input :value="currentEquipment?.name" disabled />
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
        <el-form-item label="使用目的" prop="purpose">
          <el-input v-model="reserveForm.purpose" type="textarea" :rows="3" placeholder="请输入使用目的" />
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
import { ElMessage } from 'element-plus'
import { getEquipmentList } from '@/api/equipment'
import { getCategoryList } from '@/api/category'
import { createReservation } from '@/api/reservation'

export default {
  name: 'EquipmentReservation',
  setup() {
    const loading = ref(false)
    const submitting = ref(false)
    const equipmentList = ref([])
    const categoryList = ref([])
    const currentEquipment = ref(null)
    const detailDialogVisible = ref(false)
    const reserveDialogVisible = ref(false)
    const reserveFormRef = ref(null)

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

    const reserveForm = reactive({
      resourceId: null,
      resourceType: 'EQUIPMENT',
      reserveDate: '',
      startTime: '',
      endTime: '',
      purpose: ''
    })

    const reserveRules = {
      reserveDate: [{ required: true, message: '请选择预约日期', trigger: 'change' }],
      startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
      endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
      purpose: [{ required: true, message: '请输入使用目的', trigger: 'blur' }]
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

    const handleViewDetail = (row) => {
      currentEquipment.value = row
      detailDialogVisible.value = true
    }

    const handleReserve = (row) => {
      currentEquipment.value = row
      reserveForm.resourceId = row.id
      reserveForm.resourceType = 'EQUIPMENT'
      reserveForm.reserveDate = ''
      reserveForm.startTime = ''
      reserveForm.endTime = ''
      reserveForm.purpose = ''
      reserveDialogVisible.value = true
    }

    const disabledDate = (date) => {
      return date < new Date()
    }

    const submitReserve = async () => {
      await reserveFormRef.value.validate()
      
      // 检查使用时长限制
      if (currentEquipment.value?.maxUseHours) {
        const start = new Date(`2000-01-01 ${reserveForm.startTime}`)
        const end = new Date(`2000-01-01 ${reserveForm.endTime}`)
        const hours = (end - start) / (1000 * 60 * 60)
        if (hours > currentEquipment.value.maxUseHours) {
          ElMessage.warning(`该设备单次最大使用时长为${currentEquipment.value.maxUseHours}小时`)
          return
        }
      }
      
      submitting.value = true
      try {
        await createReservation(reserveForm)
        ElMessage.success('预约申请已提交，请等待审核')
        reserveDialogVisible.value = false
      } catch (error) {
        ElMessage.error(error.message || '预约失败')
      } finally {
        submitting.value = false
      }
    }

    onMounted(() => {
      loadData()
      loadCategoryList()
    })

    return {
      loading,
      submitting,
      equipmentList,
      categoryList,
      currentEquipment,
      detailDialogVisible,
      reserveDialogVisible,
      reserveFormRef,
      searchForm,
      pagination,
      reserveForm,
      reserveRules,
      loadData,
      handleSearch,
      handleReset,
      handleViewDetail,
      handleReserve,
      disabledDate,
      submitReserve
    }
  }
}
</script>

<style scoped>
.equipment-reservation .search-card {
  margin-bottom: 20px;
}
</style>