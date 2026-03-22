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
            <el-option v-for="cat in categoryList" :key="cat.id" :label="cat.name" :value="cat.id" />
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
        <el-table-column prop="name" label="耗材名称" />
        <el-table-column prop="categoryName" label="分类" />
        <el-table-column prop="specification" label="规格" />
        <el-table-column prop="unit" label="单位" />
        <el-table-column prop="stock" label="库存">
          <template #default="{ row }">
            <el-tag :type="getStockType(row)">{{ row.stock }} / {{ row.minStock }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="maxReservation" label="单次限领">
          <template #default="{ row }">
            {{ row.maxReservation || '无限制' }} {{ row.unit }}
          </template>
        </el-table-column>
        <el-table-column prop="dailyLimit" label="每日限领">
          <template #default="{ row }">
            {{ row.dailyLimit || '无限制' }} {{ row.unit }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleReserve(row)" 
                       :disabled="row.stock <= 0">领用申请</el-button>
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
          <el-input :value="currentConsumable?.name" disabled />
        </el-form-item>
        <el-form-item label="规格">
          <el-input :value="currentConsumable?.specification" disabled />
        </el-form-item>
        <el-form-item label="当前库存">
          <el-input :value="`${currentConsumable?.stock} ${currentConsumable?.unit}`" disabled />
        </el-form-item>
        <el-form-item label="领用数量" prop="quantity">
          <el-input-number v-model="reserveForm.quantity" :min="1" :max="maxQuantity" />
          <span style="margin-left: 10px">{{ currentConsumable?.unit }}</span>
        </el-form-item>
        <el-form-item label="领用原因" prop="reason">
          <el-input v-model="reserveForm.reason" type="textarea" :rows="3" placeholder="请输入领用原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reserveDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReserve" :loading="submitting">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getConsumableList } from '@/api/consumable'
import { getCategoryList } from '@/api/category'
import { createConsumableReservation } from '@/api/consumableReservation'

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
      reason: ''
    })

    const reserveRules = {
      quantity: [{ required: true, message: '请输入领用数量', trigger: 'change' }],
      reason: [{ required: true, message: '请输入领用原因', trigger: 'blur' }]
    }

    const maxQuantity = computed(() => {
      if (!currentConsumable.value) return 999
      const consumable = currentConsumable.value
      let max = consumable.stock
      if (consumable.maxReservation && consumable.maxReservation < max) {
        max = consumable.maxReservation
      }
      return max
    })

    const getStockType = (row) => {
      if (row.stock <= 0) return 'danger'
      if (row.stock <= row.minStock) return 'warning'
      return 'success'
    }

    const loadData = async () => {
      loading.value = true
      try {
        const res = await getConsumableList({
          pageNum: pagination.page,
          pageSize: pagination.size,
          ...searchForm
        })
        consumableList.value = res.data.content
        pagination.total = res.data.totalElements
      } catch (error) {
        ElMessage.error('加载数据失败')
      } finally {
        loading.value = false
      }
    }

    const loadCategoryList = async () => {
      try {
        const res = await getCategoryList({ type: 'CONSUMABLE' })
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
      handleSearch()
    }

    const handleReserve = (row) => {
      currentConsumable.value = row
      reserveForm.consumableId = row.id
      reserveForm.quantity = 1
      reserveForm.reason = ''
      reserveDialogVisible.value = true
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
      } catch (error) {
        ElMessage.error(error.message || '申请失败')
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
      submitReserve
    }
  }
}
</script>

<style scoped>
.consumable-reservation .search-card {
  margin-bottom: 20px;
}
</style>