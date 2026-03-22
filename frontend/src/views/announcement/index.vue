<template>
  <div class="announcement-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>公告通知</span>
        </div>
      </template>

      <!-- 公告列表 -->
      <div class="announcement-list">
        <div 
          v-for="item in announcementList" 
          :key="item.id" 
          class="announcement-item"
          @click="handleDetail(item)"
        >
          <div class="announcement-left">
            <el-tag v-if="item.isTop" type="danger" size="small">置顶</el-tag>
            <el-tag :type="getTypeTag(item.type)" size="small">{{ getTypeName(item.type) }}</el-tag>
            <span class="title">{{ item.title }}</span>
          </div>
          <div class="announcement-right">
            <span class="time">{{ item.createTime }}</span>
            <el-icon><ArrowRight /></el-icon>
          </div>
        </div>
        
        <el-empty v-if="!loading && announcementList.length === 0" description="暂无公告" />
      </div>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="fetchList"
        @current-change="fetchList"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" :title="detail.title" width="700px">
      <div class="announcement-detail">
        <div class="meta">
          <el-tag :type="getTypeTag(detail.type)">{{ getTypeName(detail.type) }}</el-tag>
          <span class="publisher">发布人：{{ detail.publisherName }}</span>
          <span class="time">发布时间：{{ detail.createTime }}</span>
        </div>
        <el-divider />
        <div class="content" v-html="detail.content"></div>
        <div class="attachments" v-if="detail.attachments && detail.attachments.length > 0">
          <el-divider />
          <h4>附件</h4>
          <div v-for="file in detail.attachments" :key="file.id" class="attachment-item">
            <el-icon><Document /></el-icon>
            <span>{{ file.name }}</span>
            <el-button type="primary" link @click="downloadFile(file)">下载</el-button>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ArrowRight, Document } from '@element-plus/icons-vue'
import { getAnnouncementList } from '@/api/announcement'

const loading = ref(false)
const detailVisible = ref(false)
const detail = ref({})
const total = ref(0)
const announcementList = ref([])

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

const getTypeTag = (type) => {
  const map = { 'notice': 'info', 'important': 'warning', 'urgent': 'danger' }
  return map[type] || 'info'
}

const getTypeName = (type) => {
  const map = { 'notice': '通知', 'important': '重要', 'urgent': '紧急' }
  return map[type] || '通知'
}

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getAnnouncementList(queryParams)
    announcementList.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

const handleDetail = (row) => {
  detail.value = row
  detailVisible.value = true
}

const downloadFile = (file) => {
  window.open(file.url, '_blank')
}

onMounted(() => {
  fetchList()
})
</script>

<style lang="scss" scoped>
.announcement-container {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .announcement-list {
    .announcement-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 15px 0;
      border-bottom: 1px solid #ebeef5;
      cursor: pointer;
      transition: background-color 0.3s;

      &:hover {
        background-color: #f5f7fa;
      }

      .announcement-left {
        display: flex;
        align-items: center;
        gap: 10px;

        .title {
          font-size: 15px;
          color: #303133;
        }
      }

      .announcement-right {
        display: flex;
        align-items: center;
        gap: 10px;
        color: #909399;

        .time {
          font-size: 14px;
        }
      }
    }
  }

  .announcement-detail {
    .meta {
      display: flex;
      align-items: center;
      gap: 20px;
      color: #909399;
      font-size: 14px;
    }

    .content {
      line-height: 1.8;
      color: #303133;
    }

    .attachments {
      .attachment-item {
        display: flex;
        align-items: center;
        gap: 10px;
        padding: 10px 0;
        border-bottom: 1px solid #ebeef5;

        &:last-child {
          border-bottom: none;
        }
      }
    }
  }
}
</style>