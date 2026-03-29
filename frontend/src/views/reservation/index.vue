<template>
  <div class="reservation-container">
    <!-- 搜索表单 -->
    <el-card class="search-card" shadow="never">
      <template #header>
        <span>{{ pageTitle }}</span>
      </template>
      <el-form :model="queryParams" inline>
        <el-form-item label="所属院系">
          <el-select v-model="queryParams.deptId" placeholder="请选择院系" clearable @change="loadResources">
            <el-option
              v-for="dept in departmentOptions"
              :key="dept.id"
              :label="dept.name || dept.deptName"
              :value="dept.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="资源类型">
          <el-select v-model="queryParams.resourceType" placeholder="请选择类型" clearable @change="loadResources">
            <el-option
              v-for="cat in resourceTypeOptions"
              :key="cat.id"
              :label="cat.categoryName || cat.name"
              :value="cat.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="queryParams.keyword" placeholder="请输入资源名称" clearable @keyup.enter="loadResources" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadResources">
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

    <!-- 可预约资源列表 -->
    <el-card class="resource-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>可预约资源</span>
          <div class="header-actions">
            <el-tag type="info">共 {{ resourceTotal }} 个可用资源</el-tag>
            <el-button type="primary" size="small" @click="loadResources" :loading="resourceLoading">
              <el-icon><Refresh /></el-icon>
              刷新
            </el-button>
          </div>
        </div>
      </template>

      <div v-loading="resourceLoading" class="resource-grid">
        <el-empty v-if="!resourceLoading && resourceList.length === 0" description="暂无可预约资源" />
        
        <div v-for="item in resourceList" :key="item.id" class="resource-item">
          <el-card shadow="hover" class="resource-card-item">
            <div class="resource-image">
              <el-image 
                :src="item.imageUrl || getDefaultResourceImage(item)" 
                fit="cover"
                class="resource-img"
                :preview-src-list="[item.imageUrl || getDefaultResourceImage(item)]"
              >
                <template #placeholder>
                  <div class="image-placeholder">
                    <el-icon :size="40"><Picture /></el-icon>
                  </div>
                </template>
              </el-image>
              <el-button 
                type="danger" 
                size="small" 
                circle 
                class="favorite-btn"
                :class="{ 'is-favorite': item.isFavorite }"
                @click="toggleItemFavorite(item, $event)"
              >
                <el-icon><Star /></el-icon>
              </el-button>
            </div>
            <div class="resource-info">
              <div class="resource-detail">
                <h3 class="resource-name">{{ item.name }}</h3>
                <p class="resource-meta">
                  <el-tag size="small" type="info">{{ item.deptName || '公共' }}</el-tag>
                  <el-tag size="small" style="margin-left: 5px">{{ item.type || item.equipmentType || '通用' }}</el-tag>
                </p>
                <p class="resource-status">
                  <span v-if="routeResourceType === 'lab_room' || routeResourceType === '1'" class="status-text">
                    <el-icon><OfficeBuilding /></el-icon>
                    容量：{{ item.capacity }} 人
                  </span>
                  <span v-else-if="routeResourceType === 'equipment' || routeResourceType === '2'" class="status-text">
                    <el-icon><Cpu /></el-icon>
                    可用数量：<el-tag type="success" size="small">{{ item.availableQuantity }}</el-tag>
                  </span>
                  <span v-else-if="routeResourceType === 'consumable' || routeResourceType === '3'" class="status-text">
                    <el-icon><Box /></el-icon>
                    库存：<el-tag type="warning" size="small">{{ item.stockQuantity }}</el-tag>
                    <span v-if="item.stockQuantity <= item.minStock" class="low-stock">（库存紧张）</span>
                  </span>
                </p>
              </div>
            </div>
            <div class="resource-action">
              <el-button type="primary" plain size="small" @click="handleViewResourceDetail(item)">
                <el-icon><Document /></el-icon>
                详情
              </el-button>
              <el-button type="primary" size="small" @click="handleReserve(item)">
                <el-icon><Plus /></el-icon>
                立即预约
              </el-button>
            </div>
          </el-card>
        </div>
      </div>
      
      <!-- 分页控件 -->
      <el-pagination
        v-model:current-page="resourcePageNum"
        v-model:page-size="resourcePageSize"
        :total="resourceTotal"
        :page-sizes="[12, 24, 48]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadResources"
        @current-change="loadResources"
        class="pagination"
      />
    </el-card>

    <!-- 我的预约记录 -->
    <el-card class="my-reservations-card" shadow="never" style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <span>我的预约记录</span>
          <el-button type="primary" link @click="showMyReservations = !showMyReservations">
            {{ showMyReservations ? '隐藏' : '显示' }}
          </el-button>
        </div>
      </template>

      <div v-if="showMyReservations">
        <el-table :data="tableData" v-loading="loading" stripe>
          <el-table-column prop="resourceName" label="资源名称" min-width="150" />
          <el-table-column prop="resourceType" label="资源类型" width="100">
            <template #default="{ row }">
              <el-tag :type="getResourceTypeTag(row.resourceType)">
                {{ getResourceTypeName(row.resourceType) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="userName" label="预约人" width="100" />
          <!-- 耗材显示数量，场地和设备显示时间 -->
          <template v-if="routeResourceType === 'consumable'">
            <el-table-column prop="quantity" label="领用数量" width="100" />
            <el-table-column prop="purpose" label="领用原因" min-width="150" />
          </template>
          <template v-else>
            <el-table-column prop="startTime" label="开始时间" width="160" />
            <el-table-column prop="endTime" label="结束时间" width="160" />
          </template>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getStatusTag(row.status)">
                {{ getStatusName(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="申请时间" width="160" />
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link @click="handleView(row)">查看</el-button>
              <el-button
                  type="danger"
                  link
                  @click="handleCancel(row)"
                  v-if="row.status === '0'"
              >
                取消
              </el-button>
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
      </div>
    </el-card>

    <!-- 新增预约对话框 -->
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
          label-width="120px"
      >
        <el-form-item label="资源类型" prop="resourceType">
          <el-select v-model="form.resourceType" placeholder="请选择资源类型" @change="handleResourceTypeChange" :disabled="isResourceTypeFixed">
            <el-option label="场地" value="1" />
            <el-option label="设备" value="2" />
            <el-option label="耗材" value="3" />
          </el-select>
        </el-form-item>
        
        <!-- 场地/设备筛选条件 -->
        <template v-if="form.resourceType && form.resourceType !== '3'">
          <el-form-item label="所属院系">
            <el-select v-model="filterDepartment" placeholder="请选择院系" clearable @change="filterResources">
              <el-option
                v-for="dept in departmentOptions"
                :key="dept"
                :label="dept"
                :value="dept"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="资源类型">
            <el-select v-model="filterType" placeholder="请选择类型" clearable @change="filterResources">
              <el-option
                v-for="type in resourceTypeOptions"
                :key="type"
                :label="type"
                :value="type"
              />
            </el-select>
          </el-form-item>
        </template>
        
        <el-form-item label="资源" prop="resourceId">
          <el-select 
            v-model="form.resourceId" 
            placeholder="请选择资源" 
            filterable 
            style="width: 100%"
            @change="handleResourceSelect"
          >
            <el-option
                v-for="item in filteredResourceOptions"
                :key="item.id"
                :label="getResourceLabel(item)"
                :value="item.id"
            />
          </el-select>
        </el-form-item>
        
        <!-- 耗材数量 -->
        <el-form-item v-if="form.resourceType === '3'" label="预约数量" prop="quantity">
          <el-input-number v-model="form.quantity" :min="1" :max="getMaxQuantity()" placeholder="请输入预约数量" style="width: 100%" />
        </el-form-item>
        
        <!-- 场地/设备时间选择 -->
        <template v-if="form.resourceType && form.resourceType !== '3'">
          <el-form-item label="预约日期" prop="appointDate">
            <el-date-picker
              v-model="form.appointDate"
              type="date"
              placeholder="选择日期"
              value-format="YYYY-MM-DD"
              :disabled-date="disabledDate"
              style="width: 100%"
              @change="loadAvailableTimeSlots"
            />
          </el-form-item>
          
          <el-form-item label="开始时段" prop="startTimeSlot" v-if="form.appointDate">
            <el-select v-model="form.startTimeSlot" placeholder="选择开始时间" @change="validateTimeRange">
              <el-option
                v-for="slot in availableTimeSlots"
                :key="slot.value"
                :label="slot.label"
                :value="slot.value"
                :disabled="slot.disabled"
              />
            </el-select>
          </el-form-item>
          
          <el-form-item label="结束时段" prop="endTimeSlot" v-if="form.startTimeSlot">
            <el-select v-model="form.endTimeSlot" placeholder="选择结束时间" @change="validateTimeRange">
              <el-option
                v-for="slot in availableTimeSlots"
                :key="slot.value"
                :label="slot.label"
                :value="slot.value"
                :disabled="slot.disabled || slot.value <= form.startTimeSlot"
              />
            </el-select>
          </el-form-item>
        </template>
        
        <!-- 耗材不需要时间选择 -->
        <el-form-item v-if="form.resourceType !== '3' && !form.appointDate" label="预约时间" prop="timeRange">
          <el-alert
            title="请先选择预约日期"
            type="info"
            :closable="false"
            show-icon
          />
        </el-form-item>
        
        <el-form-item label="预约原因" prop="reason">
          <el-input v-model="form.reason" type="textarea" rows="4" placeholder="请详细说明预约原因、用途等" />
        </el-form-item>
        
        <el-form-item label="联系人" prop="contactPerson">
          <el-input v-model="form.contactPerson" placeholder="请输入联系人姓名" />
        </el-form-item>
        
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="form.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">提交预约</el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="预约详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="资源名称">{{ detail.resourceName }}</el-descriptions-item>
        <el-descriptions-item label="资源类型">
          {{ getResourceTypeName(detail.resourceType) }}
        </el-descriptions-item>
        <el-descriptions-item label="预约人">{{ detail.userName }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusTag(detail.status)">{{ getStatusName(detail.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ detail.startTime }}</el-descriptions-item>
        <el-descriptions-item label="结束时间">{{ detail.endTime }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detail.createTime }}</el-descriptions-item>
        <el-descriptions-item label="预约原因" :span="2">{{ detail.reason || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyReservations, getReservationById, submitReservation, cancelReservation } from '@/api/reservation'
import { getAvailableLabRoomsPage } from '@/api/labRoom'
import { getAvailableEquipmentPage } from '@/api/equipment'
import { getAvailableConsumablesPage } from '@/api/consumable'
import { createConsumableReservation, getMyConsumableReservations } from '@/api/consumableReservation'
import { getCategoryList } from '@/api/category'
import { getDepartmentList } from '@/api/system'

const $route = useRoute()

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const detailVisible = ref(false)
const formRef = ref(null)
const detail = ref({})
const resourceOptions = ref([])
const showMyReservations = ref(true)

// 可预约资源相关
const resourceLoading = ref(false)
const resourceList = ref([])
const resourceTotal = ref(0)
const resourcePageNum = ref(1)
const resourcePageSize = ref(12)
const allDepartments = ref([])
const allResourceTypes = ref([])
const favoriteIds = ref(new Set())

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  deptId: null,
  resourceType: '',
  keyword: ''
})

const form = reactive({
  resourceType: '',
  resourceId: null,
  timeRange: [],
  appointDate: '',
  startTimeSlot: '',
  endTimeSlot: '',
  reason: '',
  quantity: 1,
  contactPerson: '',
  contactPhone: ''
})

// 筛选条件
const filterDepartment = ref('')
const filterType = ref('')
const departmentOptions = ref([])
const resourceTypeOptions = ref([])
const allResourceOptions = ref([])
const filteredResourceOptions = ref([])
const availableTimeSlots = ref([])

const rules = {
  resourceType: [{ required: true, message: '请选择资源类型', trigger: 'change' }],
  resourceId: [{ required: true, message: '请选择资源', trigger: 'change' }],
  appointDate: [{ required: true, message: '请选择预约日期', trigger: 'change', validator: (rule, value, callback) => {
    if (form.resourceType !== '3' && !value) {
      callback(new Error('请选择预约日期'))
    } else {
      callback()
    }
  }}],
  startTimeSlot: [{ required: true, message: '请选择开始时段', trigger: 'change' }],
  endTimeSlot: [{ required: true, message: '请选择结束时段', trigger: 'change' }],
  reason: [
    { required: true, message: '请输入预约原因', trigger: 'blur' },
    { min: 10, message: '预约原因至少 10 个字', trigger: 'blur' }
  ],
  contactPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ]
}

// 根据路由获取资源类型
const routeResourceType = computed(() => $route.meta?.resourceType || '')
const isResourceTypeFixed = computed(() => !!routeResourceType.value)

// 页面标题
const pageTitle = computed(() => {
  const typeMap = {
    'lab_room': '场地预约',
    'equipment': '设备预约',
    'consumable': '耗材预约'
  }
  return typeMap[routeResourceType.value] || '资源预约'
})

// 对话框标题
const dialogTitle = computed(() => {
  const typeMap = {
    'lab_room': '新增场地预约',
    'equipment': '新增设备预约',
    'consumable': '新增耗材预约'
  }
  return typeMap[routeResourceType.value] || '新增预约'
})

// 资源类型标签
const getResourceTypeTag = (type) => {
  const map = { '1': '', '2': 'success', '3': 'warning', 'lab_room': '', 'equipment': 'success', 'consumable': 'warning' }
  return map[type] || 'info'
}

// 资源类型名称
const getResourceTypeName = (type) => {
  const map = { '1': '场地', '2': '设备', '3': '耗材', 'lab_room': '场地', 'equipment': '设备', 'consumable': '耗材' }
  return map[type] || '未知'
}

const getStatusTag = (status) => {
  const map = { '0': 'warning', '1': 'success', '2': 'danger', '3': 'info', '4': '' }
  return map[status] || ''
}

const getStatusName = (status) => {
  const map = { '0': '待审批', '1': '已通过', '2': '已驳回', '3': '已取消', '4': '已完成' }
  return map[status] || '未知'
}

// 加载分类列表
const loadCategoryList = async () => {
  try {
    const res = await getCategoryList()
    resourceTypeOptions.value = res.data || []
  } catch (error) {
    console.error('加载分类列表失败:', error)
  }
}

// 加载院系列表
const loadDepartmentList = async () => {
  try {
    const res = await getDepartmentList()
    departmentOptions.value = res.data || []
  } catch (error) {
    console.error('加载院系列表失败:', error)
  }
}

// 加载可预约资源列表（带分页）
const loadResources = async () => {
  resourceLoading.value = true
  try {
    const currentResourceType = routeResourceType.value
    if (currentResourceType === 'lab_room' || currentResourceType === '1') {
      // 场地
      const res = await getAvailableLabRoomsPage({
        pageNum: resourcePageNum.value,
        pageSize: resourcePageSize.value,
        deptId: queryParams.deptId || null,
        categoryId: queryParams.resourceType,
        keyword: queryParams.keyword
      })
      const pageData = res.data || {}
      let resources = (pageData.records || pageData.list || []).map(item => ({
        id: item.id,
        name: item.roomName,
        department: item.deptName || '公共',
        type: item.type || '普通',
        capacity: item.capacity,
        imageUrl: item.imageUrl,
        isFavorite: favoriteIds.value.has(`lab_room_${item.id}`)
      }))
      
      resourceList.value = resources
      resourceTotal.value = pageData.total || 0
      
      // 提取院系和类型选项
      allDepartments.value = [...new Set((res.data?.records || res.data?.list || []).map(r => r.deptName || '公共'))]
      allResourceTypes.value = [...new Set((res.data?.records || res.data?.list || []).map(r => r.categoryName || '普通'))]
      
      console.log('场地资源加载完成:', resources.length, '个')
    } else if (currentResourceType === 'equipment' || currentResourceType === '2') {
      // 设备
      const res = await getAvailableEquipmentPage({
        pageNum: resourcePageNum.value,
        pageSize: resourcePageSize.value,
        deptId: queryParams.deptId || null,
        categoryId: queryParams.resourceType,
        keyword: queryParams.keyword
      })
      const pageData = res.data || {}
      let resources = (pageData.records || pageData.list || []).map(item => ({
        id: item.id,
        name: item.equipmentName,
        department: item.deptName || '公共',
        type: item.categoryName || item.category || '通用',
        availableQuantity: item.availableQuantity,
        imageUrl: item.imageUrl,
        isFavorite: favoriteIds.value.has(`equipment_${item.id}`)
      }))
      
      resourceList.value = resources
      resourceTotal.value = pageData.total || 0
      
      // 提取院系和类型选项
      allDepartments.value = [...new Set((res.data?.records || res.data?.list || []).map(r => r.deptName || '公共'))]
      allResourceTypes.value = [...new Set((res.data?.records || res.data?.list || []).map(r => r.categoryName || '通用'))]
      
      console.log('设备资源加载完成:', resources.length, '个')
    } else if (currentResourceType === 'consumable' || currentResourceType === '3') {
      // 耗材
      const res = await getAvailableConsumablesPage({
        pageNum: resourcePageNum.value,
        pageSize: resourcePageSize.value,
        deptId: queryParams.deptId || null,
        categoryId: queryParams.resourceType,
        consumableName: queryParams.keyword
      })
      const pageData = res.data || {}
      let resources = (pageData.records || pageData.list || []).map(item => ({
        id: item.id,
        name: item.consumableName,
        deptName: item.deptName || '公共',
        type: item.categoryName || '通用',
        stockQuantity: item.stockQuantity,
        minStock: item.minStock,
        imageUrl: item.imageUrl,
        isFavorite: favoriteIds.value.has(`consumable_${item.id}`)
      }))
      
      resourceList.value = resources
      resourceTotal.value = pageData.total || 0
      
      // 提取院系选项
      allDepartments.value = [...new Set((res.data?.records || res.data?.list || []).map(r => r.deptName || '公共'))]
      allResourceTypes.value = [...new Set((res.data?.records || res.data?.list || []).map(r => r.categoryName || '通用'))]
      
      console.log('耗材资源加载完成:', resources.length, '个')
    }
  } catch (error) {
    console.error('加载资源失败:', error)
    ElMessage.error('加载资源失败')
  } finally {
    resourceLoading.value = false
  }
}

// 获取默认资源图片
const getDefaultResourceImage = (item) => {
  const currentResourceType = routeResourceType.value
  if (currentResourceType === 'lab_room' || currentResourceType === '1') {
    return 'https://via.placeholder.com/400x300?text=Lab+Room'
  } else if (currentResourceType === 'equipment' || currentResourceType === '2') {
    return 'https://via.placeholder.com/400x300?text=Equipment'
  } else if (currentResourceType === 'consumable' || currentResourceType === '3') {
    return 'https://via.placeholder.com/400x300?text=Consumable'
  }
  return 'https://via.placeholder.com/400x300?text=Resource'
}

// 切换收藏状态
const toggleItemFavorite = async (item, event) => {
  event.stopPropagation()
  try {
    const currentResourceType = routeResourceType.value
    const resourceTypeMap = { 'lab_room': 'lab_room', 'equipment': 'equipment', 'consumable': 'consumable', '1': 'lab_room', '2': 'equipment', '3': 'consumable' }
    const type = resourceTypeMap[currentResourceType]
    await toggleFavorite(type, item.id)
    
    // 更新本地状态
    const key = `${type}_${item.id}`
    if (favoriteIds.value.has(key)) {
      favoriteIds.value.delete(key)
      item.isFavorite = false
      ElMessage.success('已取消收藏')
    } else {
      favoriteIds.value.add(key)
      item.isFavorite = true
      ElMessage.success('已加入收藏')
    }
  } catch (error) {
    console.error('收藏操作失败:', error)
    ElMessage.error('收藏操作失败')
  }
}

// 查看资源详情
const handleViewResourceDetail = (item) => {
  const currentResourceType = routeResourceType.value
  ElMessageBox.alert(
    `<div style="text-align: left;">
      <p><strong>名称：</strong>${item.name}</p>
      <p><strong>所属院系：</strong>${item.deptName || '公共'}</p>
      <p><strong>类型：</strong>${item.type || item.equipmentType || '通用'}</p>
      ${(currentResourceType === 'lab_room' || currentResourceType === '1') ? `<p><strong>容量：</strong>${item.capacity} 人</p>` : ''}
      ${(currentResourceType === 'equipment' || currentResourceType === '2') ? `<p><strong>可用数量：</strong>${item.availableQuantity}</p>` : ''}
      ${(currentResourceType === 'consumable' || currentResourceType === '3') ? `<p><strong>库存：</strong>${item.stockQuantity}</p>` : ''}
      <p><strong>状态：</strong>${item.status === '0' ? '空闲' : item.status === '1' ? '使用中' : '维护中'}</p>
    </div>`,
    '资源详情',
    {
      dangerouslyUseHTMLString: true,
      confirmButtonText: '关闭'
    }
  )
}

// 获取资源图标
const getResourceIcon = (type) => {
  const iconMap = {
    '1': 'OfficeBuilding',
    '2': 'Cpu',
    '3': 'Box'
  }
  return iconMap[type] || 'Document'
}

// 处理预约按钮点击
const handleReserve = (resource) => {
  const currentResourceType = routeResourceType.value
  const formResourceType = currentResourceType === 'lab_room' ? '1' : currentResourceType === 'equipment' ? '2' : currentResourceType === 'consumable' ? '3' : currentResourceType
  
  Object.assign(form, {
    resourceType: formResourceType,
    resourceId: resource.id,
    timeRange: [],
    appointDate: '',
    startTimeSlot: '',
    endTimeSlot: '',
    reason: '',
    quantity: 1,
    contactPerson: '',
    contactPhone: ''
  })
  
  // 如果是耗材，直接设置数量上限
  if (formResourceType === '3') {
    form.quantity = 1
  }
  
  dialogVisible.value = true
  
  // 加载时间段（场地和设备需要）
  if (formResourceType !== '3') {
    loadAvailableTimeSlots()
  }
}

const handleQuery = () => {
  loadData()
}

const handleReset = () => {
  queryParams.deptId = null
  queryParams.resourceType = ''
  queryParams.keyword = ''
  loadResources()
}

// 加载我的预约记录
const loadData = async () => {
  loading.value = true
  try {
    const currentResourceType = routeResourceType.value
    
    let res
    if (currentResourceType === 'consumable') {
      // 耗材预约使用独立的 API
      res = await getMyConsumableReservations({
        pageNum: queryParams.pageNum,
        pageSize: queryParams.pageSize
      })
      const pageData = res.data || {}
      // 转换耗材预约数据格式以适配表格
      tableData.value = (pageData.records || pageData.list || []).map(item => ({
        id: item.id,
        resourceName: item.consumableName,
        resourceType: '3',
        userName: item.userName,
        quantity: item.quantity,
        purpose: item.purpose,
        status: item.status,
        createTime: item.createTime || item.applyTime
      }))
      total.value = pageData.total || 0
    } else {
      // 场地和设备预约
      const resourceTypeParam = currentResourceType === 'lab_room' ? '1' : currentResourceType === 'equipment' ? '2' : currentResourceType
      res = await getMyReservations({
        pageNum: queryParams.pageNum,
        pageSize: queryParams.pageSize,
        resourceType: resourceTypeParam
      })
      const pageData = res.data || {}
      tableData.value = pageData.records || pageData.list || []
      total.value = pageData.total || 0
    }
  } catch (error) {
    console.error('加载预约记录失败:', error)
    ElMessage.error('加载预约记录失败')
  } finally {
    loading.value = false
  }
}

// 处理时间范围变化（如果需要）
// watch(() => queryParams.timeRange, (newVal) => {
//   if (newVal && newVal.length === 2) {
//     queryParams.startTime = newVal[0]
//     queryParams.endTime = newVal[1]
//   } else {
//     queryParams.startTime = ''
//     queryParams.endTime = ''
//   }
// }, { deep: true })



// 禁用过去的日期
const disabledDate = (time) => {
  return time.getTime() < Date.now() - 86400000 // 不能选择今天之前的日期
}

// 加载可用时间段
const loadAvailableTimeSlots = () => {
  // 定义一天的时间段（8:00 - 22:00，每小时一个时段）
  const slots = []
  for (let i = 8; i < 22; i++) {
    const value = `${String(i).padStart(2, '0')}:00`
    const label = `${String(i).padStart(2, '0')}:00 - ${String(i + 1).padStart(2, '0')}:00`
    slots.push({
      value,
      label,
      disabled: false // TODO: 可以根据后端接口判断该时段是否已被预约
    })
  }
  availableTimeSlots.value = slots
}

// 验证时间范围
const validateTimeRange = () => {
  if (form.startTimeSlot && form.endTimeSlot) {
    const startHour = parseInt(form.startTimeSlot.split(':')[0])
    const endHour = parseInt(form.endTimeSlot.split(':')[0])
    
    if (endHour <= startHour) {
      ElMessage.warning('结束时间必须晚于开始时间')
      form.endTimeSlot = ''
    }
  }
}

const handleAdd = () => {
  const currentResourceType = routeResourceType.value
  const formResourceType = currentResourceType === 'lab_room' ? '1' : currentResourceType === 'equipment' ? '2' : currentResourceType === 'consumable' ? '3' : currentResourceType
  
  // 重置表单
  Object.assign(form, {
    resourceType: formResourceType,
    resourceId: null,
    timeRange: [],
    appointDate: '',
    startTimeSlot: '',
    endTimeSlot: '',
    reason: '',
    quantity: 1,
    contactPerson: '',
    contactPhone: ''
  })
  
  dialogVisible.value = true
  
  // 加载时间段（场地和设备需要）
  if (formResourceType !== '3') {
    loadAvailableTimeSlots()
  }
}

const handleView = async (row) => {
  try {
    const res = await getReservationById(row.id)
    detail.value = res.data
    detailVisible.value = true
  } catch (error) {
    console.error('获取预约详情失败', error)
  }
}

const handleCancel = async (row) => {
  await ElMessageBox.confirm('确定要取消该预约吗？', '提示', {
    type: 'warning'
  })
  await cancelReservation(row.id)
  ElMessage.success('取消成功')
  loadData()
}

const handleDialogClose = () => {
  formRef.value?.resetFields()
}

// 获取耗材最大可预约数量
const getMaxQuantity = () => {
  const selectedResource = resourceList.value.find(item => item.id === form.resourceId)
  return selectedResource?.stockQuantity || 999
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    if (form.resourceType === '3') {
      // 耗材预约使用独立的API
      const data = {
        consumableId: form.resourceId,
        quantity: form.quantity,
        purpose: form.reason
      }
      await createConsumableReservation(data)
    } else {
      // 场地和设备预约
      const startTime = form.appointDate + ' ' + form.startTimeSlot + ':00'
      const endTime = form.appointDate + ' ' + form.endTimeSlot + ':00'
      const data = {
        resourceType: form.resourceType,
        resourceId: form.resourceId,
        startTime: startTime,
        endTime: endTime,
        purpose: form.reason, // 后端字段名为purpose
        contactPerson: form.contactPerson,
        contactPhone: form.contactPhone
      }
      await submitReservation(data)
    }
    ElMessage.success('预约提交成功')
    dialogVisible.value = false
    loadResources()
    loadData()
  } catch (error) {
    console.error('提交预约失败:', error)
    ElMessage.error(error.message || '提交预约失败')
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  loadResources()
  loadData()
  loadCategoryList()
  loadDepartmentList()
})
</script>

<style lang="scss" scoped>
.reservation-container {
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
              background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
              color: white;
            }
            
            .favorite-btn {
              position: absolute;
              top: 10px;
              right: 10px;
              background: rgba(255, 255, 255, 0.9);
              border: none;
              color: #ccc;
              transition: all 0.3s;
              
              &:hover {
                transform: scale(1.2);
              }
              
              &.is-favorite {
                color: #f56c6c;
                background: white;
              }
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
                margin: 0 0 15px 0;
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
            }
          }

          .resource-action {
            display: flex;
            justify-content: space-between;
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