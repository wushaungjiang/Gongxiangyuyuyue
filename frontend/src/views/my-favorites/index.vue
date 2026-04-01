<template>
  <div class="my-favorites">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>我的收藏</span>
          <el-tag type="info">共 {{ total }} 个收藏</el-tag>
        </div>
      </template>

      <!-- 筛选栏 -->
      <el-form :inline="true" :model="queryParams" class="filter-form">
        <el-form-item label="资源类型">
          <el-select v-model="queryParams.resourceType" placeholder="全部类型" clearable @change="handleQuery">
            <el-option label="设备" value="equipment" />
            <el-option label="实验室" value="lab_room" />
            <el-option label="耗材" value="consumable" />
          </el-select>
        </el-form-item>
      </el-form>

      <!-- 收藏列表 -->
      <div v-loading="loading" class="favorite-list">
        <el-empty v-if="(!favoriteList || favoriteList.length === 0) && !loading" description="暂无收藏">
          <el-button type="primary" @click="router.push('/resources')">去浏览资源</el-button>
        </el-empty>

        <el-row :gutter="20" v-else>
          <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="item in favoriteList" :key="item.id">
            <el-card class="favorite-card" shadow="hover">
              <div class="favorite-header">
                <el-tag :type="getResourceTypeTag(item.resourceType)">
                  {{ getResourceTypeText(item.resourceType) }}
                </el-tag>
                <el-button link type="danger" @click="handleRemove(item)">
                  <el-icon><Delete /></el-icon>
                  取消收藏
                </el-button>
              </div>
              
              <div class="favorite-content">
                <h3 class="resource-name">{{ item.resourceName }}</h3>
                <p class="resource-info">
                  <el-icon><Location /></el-icon>
                  {{ item.location || '暂无位置信息' }}
                </p>
                <p class="resource-info">
                  <el-icon><Calendar /></el-icon>
                  收藏时间：{{ item.createTime }}
                </p>
              </div>

              <div class="favorite-footer">
                <el-button size="small" @click="handleView(item)">查看详情</el-button>
                <el-button size="small" type="primary" @click="handleReserve(item)">立即预约</el-button>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :page-sizes="[12, 24, 48, 96]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="getList"
        @current-change="getList"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Delete, Location, Calendar } from '@element-plus/icons-vue'
import { listFavorites, removeFavorite } from '@/api/favorite'

const router = useRouter()
const loading = ref(false)
const favoriteList = ref([])
const total = ref(0)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 12,
  resourceType: ''
})

// 获取收藏列表
const getList = async () => {
  loading.value = true
  try {
    const res = await listFavorites(queryParams.resourceType, queryParams.pageNum, queryParams.pageSize)
    // 兼容不同的数据结构
    if (res.data) {
      favoriteList.value = res.data.records || res.data.list || res.data || []
      total.value = res.data.total || 0
    } else {
      favoriteList.value = []
      total.value = 0
    }
  } catch (error) {
    console.error('获取收藏列表失败:', error)
    ElMessage.error('获取收藏列表失败')
    favoriteList.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

// 查询
const handleQuery = () => {
  queryParams.pageNum = 1
  getList()
}

// 取消收藏
const handleRemove = async (item) => {
  try {
    await ElMessageBox.confirm('确定要取消收藏吗？', '提示', {
      type: 'warning'
    })
    await removeFavorite(item.resourceType, item.resourceId)
    ElMessage.success('取消收藏成功')
    getList()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('取消收藏失败')
    }
  }
}

// 查看详情
const handleView = (item) => {
  const routeMap = {
    equipment: '/equipment/detail',
    lab_room: '/lab-room/detail',
    consumable: '/consumable/detail'
  }
  router.push({
    path: routeMap[item.resourceType],
    query: { id: item.resourceId }
  })
}

// 立即预约
const handleReserve = (item) => {
  router.push({
    path: '/reservation/create',
    query: {
      resourceType: item.resourceType,
      resourceId: item.resourceId
    }
  })
}

// 获取资源类型标签
const getResourceTypeTag = (type) => {
  const tagMap = {
    equipment: 'primary',
    lab_room: 'success',
    consumable: 'warning'
  }
  return tagMap[type] || 'info'
}

// 获取资源类型文本
const getResourceTypeText = (type) => {
  const textMap = {
    equipment: '设备',
    lab_room: '实验室',
    consumable: '耗材'
  }
  return textMap[type] || '未知'
}

onMounted(() => {
  getList()
})
</script>

<style scoped>
.my-favorites {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.filter-form {
  margin-bottom: 20px;
}

.favorite-list {
  min-height: 400px;
}

.favorite-card {
  margin-bottom: 20px;
}

.favorite-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.favorite-content {
  margin-bottom: 15px;
}

.resource-name {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 10px;
  color: #303133;
}

.resource-info {
  display: flex;
  align-items: center;
  font-size: 14px;
  color: #606266;
  margin-bottom: 8px;
}

.resource-info .el-icon {
  margin-right: 5px;
}

.favorite-footer {
  display: flex;
  justify-content: space-between;
  gap: 10px;
}

.favorite-footer .el-button {
  flex: 1;
}

.el-pagination {
  margin-top: 20px;
  justify-content: flex-end;
}
</style>