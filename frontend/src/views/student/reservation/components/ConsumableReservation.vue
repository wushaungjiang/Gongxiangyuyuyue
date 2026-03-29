<template>
  <div class="consumable-reservation">
    <!-- 搜索区域 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="searchForm" inline>
        <el-form-item label="耗材名称">
          <el-input v-model="searchForm.name" placeholder="请输入耗材名称" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="所属院系">
          <el-select v-model="searchForm.deptId" placeholder="请选择院系" clearable style="width: 180px">
            <el-option v-for="dept in departmentList" :key="dept.id" :label="dept.deptName || dept.name" :value="dept.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="耗材分类">
          <el-select v-model="searchForm.categoryId" placeholder="请选择分类" clearable style="width: 180px">
            <el-option v-for="cat in categoryList" :key="cat.id" :label="cat.categoryName || cat.name" :value="cat.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 可预约资源列表 -->
    <el-card class="resource-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>可预约资源</span>
          <div class="header-actions">
            <el-tag type="info">共 {{ pagination.total }} 个可用资源</el-tag>
            <el-button type="primary" size="small" @click="loadData" :loading="loading">
              <el-icon><Refresh /></el-icon>
              刷新
            </el-button>
          </div>
        </div>
      </template>

      <div v-loading="loading" class="resource-grid">
        <el-empty v-if="!loading && consumableList.length === 0" description="暂无可预约资源" />
        
        <div v-for="item in consumableList" :key="item.id" class="resource-item">
          <el-card shadow="hover" class="resource-card-item">
            <div class="resource-image">
              <el-image 
                :src="item.imageUrl || getDefaultImage()" 
                fit="cover"
                class="resource-img"
                :preview-src-list="[item.imageUrl || getDefaultImage()]"
              >
                <template #placeholder>
                  <div class="image-placeholder">
                    <el-icon :size="40"><Box /></el-icon>
                  </div>
                </template>
              </el-image>
            </div>
            <div class="resource-info">
              <div class="resource-detail">
                <h3 class="resource-name">{{ item.consumableName }}</h3>
                <p class="resource-meta">
                  <el-tag size="small" type="info">{{ item.deptName || '公共' }}</el-tag>
                  <el-tag size="small" style="margin-left: 5px">{{ item.categoryName || '通用' }}</el-tag>
                </p>
                <p class="resource-status">
                  <span class="status-text">
                    <el-icon><Box /></el-icon>
                    库存：<el-tag :type="getStockType(item)" size="small">{{ item.stockQuantity }} {{ item.unit }}</el-tag>
                    <span v-if="item.stockQuantity <= item.minStock && item.stockQuantity > 0" class="low-stock">（库存紧张）</span>
                    <span v-if="item.stockQuantity <= 0" class="low-stock">（已缺货）</span>
                  </span>
                </p>
                <p class="resource-spec" v-if="item.specification">
                  <el-icon><Document /></el-icon>
                  规格：{{ item.specification }}
                </p>
              </div>
            </div>
            <div class="resource-action">
              <el-button type="primary" size="small" @click="handleReserve(item)" :disabled="item.stockQuantity <= 0">
                <el-icon><Plus /></el-icon>
                立即领用
              </el-button>
            </div>
          </el-card>
        </div>
      </div>
      
      <!-- 分页控件 -->
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[12, 24, 48]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
        class="pagination"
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
          <el-input :value="currentConsumable?.specification || '-'" disabled />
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

    <!-- 我的预约记录 -->
    <el-card class="my-reservations-card" shadow="never" style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <span>我的领用记录</span>
          <el-button type="primary" link @click="showMyReservations = !showMyReservations">
            {{ showMyReservations ? '隐藏' : '显示' }}
          </el-button>
        </div>
      </template>

      <div v-if="showMyReservations">
        <el-table :data="myReservations" v-loading="reservationLoading" stripe>
          <el-table-column prop="consumableName" label="耗材名称" min-width="150" />
          <el-table-column prop="quantity" label="领用数量" width="100">
            <template #default="{ row }">
              {{ row.quantity }} {{ row.unit || '个' }}
            </template>
          </el-table-column>
          <el-table-column prop="purpose" label="领用原因" min-width="150" show-overflow-tooltip />
          <el-table-column prop="status" label="审核状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.status)">
                {{ reservationStatusMap[row.status] || '未知' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="申请时间" width="160" />
        </el-table>
        
        <el-pagination
          v-model:current-page="reservationPagination.page"
          v-model:page-size="reservationPagination.size"
          :total="reservationPagination.total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadMyReservations"
          @current-change="loadMyReservations"
          class="pagination"
        />
      </div>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh, Box, Plus, Document } from '@element-plus/icons-vue'
import { getAvailableConsumablesPage } from '@/api/consumable'
import { getCategoryList } from '@/api/category'
import { getDepartmentList } from '@/api/system'
import { createConsumableReservation, getMyConsumableReservations } from '@/api/consumableReservation'

export default {
  name: 'ConsumableReservation',
  components: {
    Search,
    Refresh,
    Box,
    Plus,
    Document
  },
  setup() {
    const loading = ref(false)
    const reservationLoading = ref(false)
    const submitting = ref(false)
    const consumableList = ref([])
    const categoryList = ref([])
    const departmentList = ref([])
    const currentConsumable = ref(null)
    const reserveDialogVisible = ref(false)
    const reserveFormRef = ref(null)
    const showMyReservations = ref(true)

    const searchForm = reactive({
      name: '',
      categoryId: '',
      deptId: ''
    })

    const pagination = reactive({
      page: 1,
      size: 12,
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

    const getStockType = (item) => {
      const stock = item.stockQuantity || 0
      const minStock = item.minStock || 10
      if (stock <= 0) return 'danger'
      if (stock <= minStock) return 'warning'
      return 'success'
    }

    const getStatusType = (status) => {
      const typeMap = {
        '0': 'warning',
        '1': 'success',
        '2': 'danger',
        '3': 'info',
        '4': 'success'
      }
      return typeMap[status] || 'info'
    }

    const getDefaultImage = () => {
      return 'data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSIzMDAiIGhlaWdodD0iMjAwIiB2aWV3Qm94PSIwIDAgMzAwIDIwMCI+PHJlY3Qgd2lkdGg9IjMwMCIgaGVpZ2h0PSIyMDAiIGZpbGw9IiNlOGY0ZjgiLz48dGV4dCB4PSIxNTAiIHk9IjEwMCIgZm9udC1mYW1pbHk9IkFyaWFsIiBmb250LXNpemU9IjE2IiBmaWxsPSIjOTk5IiB0ZXh0LWFuY2hvcj0ibWlkZGxlIiBkeT0iLjNlbSI+54m55qGjPC90ZXh0Pjwvc3ZnPg=='
    }

    const loadData = async () => {
      loading.value = true
      try {
        const res = await getAvailableConsumablesPage({
          pageNum: pagination.page,
          pageSize: pagination.size,
          consumableName: searchForm.name,
          categoryId: searchForm.categoryId,
          deptId: searchForm.deptId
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
          minStock: item.warningThreshold || item.minStock || 10,
          maxReservation: item.maxReservation,
          dailyLimit: item.dailyLimit,
          imageUrl: item.imageUrl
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

    const loadDepartmentList = async () => {
      try {
        const res = await getDepartmentList()
        departmentList.value = res.data || []
      } catch (error) {
        console.error('加载院系列表失败', error)
      }
    }

    const handleSearch = () => {
      pagination.page = 1
      loadData()
    }

    const handleReset = () => {
      searchForm.name = ''
      searchForm.categoryId = ''
      searchForm.deptId = ''
      handleSearch()
    }

    const handleReserve = (item) => {
      currentConsumable.value = item
      reserveForm.consumableId = item.id
      reserveForm.quantity = 1
      reserveForm.purpose = ''
      reserveDialogVisible.value = true
    }

    const loadMyReservations = async () => {
      reservationLoading.value = true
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
      } finally {
        reservationLoading.value = false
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
        loadData() // 刷新资源列表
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
      loadDepartmentList()
      loadMyReservations()
    })

    return {
      loading,
      reservationLoading,
      submitting,
      consumableList,
      categoryList,
      departmentList,
      currentConsumable,
      reserveDialogVisible,
      reserveFormRef,
      searchForm,
      pagination,
      reserveForm,
      reserveRules,
      maxQuantity,
      myReservations,
      reservationPagination,
      reservationStatusMap,
      showMyReservations,
      getStockType,
      getStatusType,
      getDefaultImage,
      loadData,
      handleSearch,
      handleReset,
      handleReserve,
      submitReserve,
      loadMyReservations
    }
  }
}
</script>

<style lang="scss" scoped>
.consumable-reservation {
  .search-card {
    margin-bottom: 20px;
  }

  .resource-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      .header-actions {
        display: flex;
        gap: 10px;
        align-items: center;
      }
    }

    .resource-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
      gap: 20px;
      min-height: 200px;

      .resource-item {
        .resource-card-item {
          height: 100%;
          transition: all 0.3s;
          display: flex;
          flex-direction: column;

          &:hover {
            transform: translateY(-4px);
            box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
          }
          
          .resource-image {
            position: relative;
            width: 100%;
            height: 200px;
            overflow: hidden;
            border-radius: 8px 8px 0 0;
            margin: -8px -8px 0 -8px;
            
            .resource-img {
              width: 100%;
              height: 100%;
              transition: transform 0.3s;
              
              &:hover {
                transform: scale(1.05);
              }
            }
            
            .image-placeholder {
              display: flex;
              justify-content: center;
              align-items: center;
              width: 100%;
              height: 100%;
              background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
              color: white;
            }
          }

          .resource-info {
            flex: 1;
            padding: 15px 0 0 0;

            .resource-detail {
              .resource-name {
                margin: 0 0 8px 0;
                font-size: 16px;
                font-weight: 600;
                color: #333;
                overflow: hidden;
                text-overflow: ellipsis;
                white-space: nowrap;
              }

              .resource-meta {
                margin: 0 0 8px 0;
                display: flex;
                gap: 5px;
              }

              .resource-status {
                margin: 0 0 8px 0;
                font-size: 14px;
                color: #666;
                display: flex;
                align-items: center;
                gap: 8px;

                .status-text {
                  display: flex;
                  align-items: center;
                  gap: 5px;

                  .low-stock {
                    color: #f56c6c;
                    font-size: 12px;
                  }
                }
              }

              .resource-spec {
                margin: 0 0 8px 0;
                font-size: 13px;
                color: #999;
                display: flex;
                align-items: center;
                gap: 5px;
                overflow: hidden;
                text-overflow: ellipsis;
                white-space: nowrap;
              }
            }
          }

          .resource-action {
            display: flex;
            justify-content: center;
            gap: 10px;
            padding-top: 10px;
            border-top: 1px solid #eee;
          }
        }
      }
    }
    
    .pagination {
      margin-top: 20px;
      justify-content: center;
    }
  }

  .my-reservations-card {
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
}
</style>