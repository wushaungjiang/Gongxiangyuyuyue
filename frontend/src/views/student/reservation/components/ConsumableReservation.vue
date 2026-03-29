<template>
  <div class="consumable-reservation">
    <!-- 搜索区域 -->
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="耗材名称">
          <el-input v-model="searchForm.name" placeholder="请输入耗材名称" clearable />
        </el-form-item>
        <el-form-item label="耗材分类">
          <el-select v-model="searchForm.categoryId" placeholder="请选择分类" clearable>
            <el-option v-for="cat in categoryList" :key="cat.id" :label="cat.categoryName || cat.name" :value="cat.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 耗材列表 -->
    <el-card class="list-card">
      <el-table :data="consumableList" v-loading="loading" border>
        <el-table-column prop="consumableName" label="耗材名称" />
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
        <el-table-column prop="specification" label="规格型号" />
        <el-table-column prop="unit" label="单位" />
        <el-table-column prop="stockQuantity" label="库存数量">
          <template #default="{ row }">
            <el-tag :type="row.stockQuantity > 10 ? 'success' : row.stockQuantity > 0 ? 'warning' : 'danger'">
              {{ row.stockQuantity }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button type="success" size="small" @click="handleReserve(row)" 
                       :disabled="row.stockQuantity <= 0">领用</el-button>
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

    <!-- 领用申请弹窗 -->
    <el-dialog v-model="reserveDialogVisible" title="耗材领用申请" width="500px">
      <el-alert v-if="currentConsumable?.maxReservation" 
                :title="`单次最大领用数量：${currentConsumable.maxReservation}${currentConsumable.unit}`" 
                type="info" 
                :closable="false"
                style="margin-bottom: 20px" />
      
      <el-alert v-if="currentConsumable?.dailyLimit" 
                :title="`每日最大领用数量：${currentConsumable.dailyLimit}${currentConsumable.unit}`" 
                type="warning" 
                :closable="false"
                style="margin-bottom: 20px" />
      
      <el-form :model="reserveForm" :rules="reserveRules" ref="reserveFormRef" label-width="100px">
        <el-form-item label="耗材名称">
          <el-input :value="currentConsumable?.consumableName" disabled />
        </el-form-item>
        <el-form-item label="规格">
          <el-input :value="currentConsumable?.specification" disabled />
        </el-form-item>
        <el-form-item label="当前库存">
          <el-input :value="`${currentConsumable?.stockQuantity} ${currentConsumable?.unit}`" disabled />
        </el-form-item>
        <el-form-item label="领用数量" prop="quantity">
          <el-input-number v-model="reserveForm.quantity" :min="1" :max="maxQuantity" />
          <span style="margin-left: 10px">{{ currentConsumable?.unit }}</span>
        </el-form-item>
        <el-form-item label="领用原因" prop="purpose">
          <el-input v-model="reserveForm.purpose" type="textarea" :rows="3" placeholder="请输入领用原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reserveDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReserve" :loading="submitting">提交申请</el-button>
      </template>
    </el-dialog>

    <!-- 预约记录 -->
    <el-card class="reservation-card" style="margin-top: 20px">
      <template #header>
        <span>我的领用记录</span>
      </template>
      <el-table :data="myReservations" border>
        <el-table-column prop="consumableName" label="耗材名称" />
        <el-table-column prop="quantity" label="领用数量" />
        <el-table-column prop="purpose" label="领用原因" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === '1' ? 'success' : row.status === '0' ? 'warning' : 'danger'">
              {{ reservationStatusMap[row.status] || '未知' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" />
      </el-table>
      <el-pagination
        v-model:current-page="reservationPagination.page"
        v-model:page-size="reservationPagination.size"
        :total="reservationPagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadMyReservations"
        @current-change="loadMyReservations"
      />
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getAvailableConsumablesPage } from '@/api/consumable'
import { getCategoryList } from '@/api/category'
import { createConsumableReservation, getMyConsumableReservations } from '@/api/consumableReservation'

export default {
  name: 'ConsumableReservation',
  setup() {
    const loading = ref(false)
    const submitting = ref(false)
    const consumableList = ref([])
    const categoryList = ref([])
    const currentConsumable = ref(null)
    const reserveDialogVisible = ref(false)
    const reserveFormRef = ref(null)

    const searchForm = reactive({
      name: '',
      categoryId: ''
    })

    const pagination = reactive({
      page: 1,
      size: 10,
      total: 0
    })

    const reserveForm = reactive({
      consumableId: null,
      quantity: 1,
      purpose: ''
    })

    const reserveRules = {
      quantity: [{ required: true, message: '请输入领用数量', trigger: 'blur' }],
      purpose: [{ required: true, message: '请输入领用原因', trigger: 'blur' }]
    }

    const myReservations = ref([])
    const reservationPagination = reactive({
      page: 1,
      size: 10,
      total: 0
    })
    const reservationStatusMap = {
      '0': '待审批',
      '1': '已通过',
      '2': '已驳回',
      '3': '已取消',
      '4': '已完成'
    }

    const maxQuantity = computed(() => {
      const stock = currentConsumable.value?.stockQuantity || 0
      const maxReservation = currentConsumable.value?.maxReservation || stock
      return Math.min(stock, maxReservation)
    })

    const getStockType = (row) => {
      const stock = row.stockQuantity || row.stock
      const minStock = row.warningThreshold || row.minStock
      if (stock <= 0) return 'danger'
      if (stock <= minStock) return 'warning'
      return 'success'
    }

    const loadData = async () => {
      loading.value = true
      try {
        const res = await getAvailableConsumablesPage({
          pageNum: pagination.page,
          pageSize: pagination.size,
          consumableName: searchForm.name,
          categoryId: searchForm.categoryId
        })
        const pageData = res.data || {}
        consumableList.value = (pageData.records || pageData.list || []).map(item => ({
          id: item.id,
          consumableName: item.consumableName,
          categoryName: item.categoryName,
          deptName: item.deptName,
          specification: item.specification,
          unit: item.unit,
          stockQuantity: item.stockQuantity,
          minStock: item.warningThreshold,
          maxReservation: item.maxReservation,
          dailyLimit: item.dailyLimit
        }))
        pagination.total = pageData.total || 0
      } catch (error) {
        ElMessage.error('加载数据失败')
      } finally {
        loading.value = false
      }
    }

    const loadCategoryList = async () => {
      try {
        const res = await getCategoryList({ type: '3' })
        categoryList.value = res.data || []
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
      handleSearch()
    }

    const handleReserve = (row) => {
      currentConsumable.value = row
      reserveForm.consumableId = row.id
      reserveForm.quantity = 1
      reserveForm.purpose = ''
      reserveDialogVisible.value = true
    }

    const loadMyReservations = async () => {
      try {
        const res = await getMyConsumableReservations({
          pageNum: reservationPagination.page,
          pageSize: reservationPagination.size
        })
        const pageData = res.data || {}
        myReservations.value = pageData.records || pageData.list || []
        reservationPagination.total = pageData.total || 0
      } catch (error) {
        console.error('加载预约记录失败', error)
      }
    }

    const submitReserve = async () => {
      await reserveFormRef.value.validate()
      
      // 检查领用数量限制
      if (currentConsumable.value?.maxReservation && reserveForm.quantity > currentConsumable.value.maxReservation) {
        ElMessage.warning(`单次最大领用数量为${currentConsumable.value.maxReservation}${currentConsumable.value.unit}`)
        return
      }
      
      submitting.value = true
      try {
        await createConsumableReservation(reserveForm)
        ElMessage.success('领用申请已提交，请等待审核')
        reserveDialogVisible.value = false
        loadData() // 刷新列表
        loadMyReservations() // 刷新预约记录
      } catch (error) {
        ElMessage.error(error.message || '申请失败')
      } finally {
        submitting.value = false
      }
    }

    onMounted(() => {
      loadData()
      loadCategoryList()
      loadMyReservations()
    })

    return {
      loading,
      submitting,
      consumableList,
      categoryList,
      currentConsumable,
      reserveDialogVisible,
      reserveFormRef,
      searchForm,
      pagination,
      reserveForm,
      reserveRules,
      maxQuantity,
      getStockType,
      loadData,
      handleSearch,
      handleReset,
      handleReserve,
      submitReserve,
      myReservations,
      reservationPagination,
      reservationStatusMap,
      loadMyReservations
    }
  }
}
</script>

<style scoped>
.consumable-reservation .search-card {
  margin-bottom: 20px;
}
</style>