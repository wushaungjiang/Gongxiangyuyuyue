<template>
  <div class="announcement-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>公告通知</span>
        </div>
      </template>
      
      <!-- 置顶公告 -->
      <div v-if="topAnnouncements.length > 0" class="top-announcements">
        <div class="section-title">
          <el-icon><Star /></el-icon>
          <span>置顶公告</span>
        </div>
        <div 
          v-for="item in topAnnouncements" 
          :key="item.id" 
          class="announcement-item top"
          @click="viewAnnouncement(item)">
          <div class="title">
            <el-tag type="danger" size="small">置顶</el-tag>
            <span>{{ item.title }}</span>
          </div>
          <div class="meta">
            <span>{{ item.publishTime }}</span>
            <span>阅读：{{ item.viewCount }}</span>
          </div>
        </div>
      </div>
      
      <!-- 普通公告列表 -->
      <div class="normal-announcements">
        <div v-if="topAnnouncements.length > 0" class="section-title">
          <span>最新公告</span>
        </div>
        
        <div 
          v-for="item in announcements" 
          :key="item.id" 
          class="announcement-item"
          @click="viewAnnouncement(item)">
          <div class="title">
            <el-tag :type="getTypeTagType(item.type)" size="small">
              {{ item.typeText }}
            </el-tag>
            <span>{{ item.title }}</span>
          </div>
          <div class="meta">
            <span>{{ item.publisherName }}</span>
            <span>{{ item.publishTime }}</span>
            <span>阅读：{{ item.viewCount }}</span>
          </div>
        </div>
        
        <el-empty v-if="announcements.length === 0 && topAnnouncements.length === 0" description="暂无公告" />
      </div>
      
      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="total"
          layout="prev, pager, next"
          @current-change="loadAnnouncements"
        />
      </div>
    </el-card>
    
    <!-- 公告详情对话框 -->
    <el-dialog
      v-model="detailVisible"
      :title="currentAnnouncement?.title"
      width="60%"
      top="5vh">
      <div v-if="currentAnnouncement" class="announcement-detail">
        <div class="detail-meta">
          <el-tag :type="getTypeTagType(currentAnnouncement.type)">
            {{ currentAnnouncement.typeText }}
          </el-tag>
          <span>发布人：{{ currentAnnouncement.publisherName }}</span>
          <span>发布时间：{{ currentAnnouncement.publishTime }}</span>
          <span>阅读：{{ currentAnnouncement.viewCount }}</span>
        </div>
        <el-divider />
        <div class="detail-content" v-html="currentAnnouncement.content"></div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Star } from '@element-plus/icons-vue'
import { announcementApi } from '@/api/announcement'

const topAnnouncements = ref([])
const announcements = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const detailVisible = ref(false)
const currentAnnouncement = ref(null)

// 加载置顶公告
const loadTopAnnouncements = async () => {
  try {
    const res = await announcementApi.getTop()
    if (res.data) {
      topAnnouncements.value = res.data
    }
  } catch (error) {
    console.error('加载置顶公告失败:', error)
  }
}

// 加载公告列表
const loadAnnouncements = async () => {
  try {
    const res = await announcementApi.getPublished(currentPage.value - 1, pageSize.value)
    if (res.data) {
      announcements.value = res.data.content || []
      total.value = res.data.totalElements || 0
    }
  } catch (error) {
    ElMessage.error('加载公告失败')
  }
}

// 查看公告详情
const viewAnnouncement = async (item) => {
  try {
    const res = await announcementApi.getById(item.id)
    if (res.data) {
      currentAnnouncement.value = res.data
      detailVisible.value = true
      // 更新列表中的浏览次数
      item.viewCount = res.data.viewCount
    }
  } catch (error) {
    ElMessage.error('加载公告详情失败')
  }
}

// 获取类型标签样式
const getTypeTagType = (type) => {
  const types = {
    'NOTICE': '',
    'POLICY': 'success',
    'SAFETY': 'warning',
    'OTHER': 'info'
  }
  return types[type] || 'info'
}

onMounted(() => {
  loadTopAnnouncements()
  loadAnnouncements()
})
</script>

<style scoped>
.announcement-list {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 0;
  font-weight: bold;
  color: #409eff;
  border-bottom: 2px solid #409eff;
  margin-bottom: 10px;
}

.top-announcements {
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px dashed #dcdfe6;
}

.announcement-item {
  padding: 15px;
  border-bottom: 1px solid #ebeef5;
  cursor: pointer;
  transition: background-color 0.3s;
}

.announcement-item:hover {
  background-color: #f5f7fa;
}

.announcement-item.top {
  background-color: #fef0f0;
  border-left: 3px solid #f56c6c;
}

.announcement-item .title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 16px;
  color: #303133;
  margin-bottom: 8px;
}

.announcement-item .meta {
  display: flex;
  gap: 20px;
  font-size: 12px;
  color: #909399;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

.announcement-detail {
  padding: 10px;
}

.detail-meta {
  display: flex;
  gap: 20px;
  align-items: center;
  color: #909399;
  font-size: 14px;
}

.detail-content {
  line-height: 1.8;
  color: #303133;
}
</style>