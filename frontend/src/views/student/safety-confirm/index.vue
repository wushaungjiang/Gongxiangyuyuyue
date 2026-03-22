<template>
  <div class="safety-confirm">
    <el-card>
      <template #header>
        <span>实验安全须知确认</span>
      </template>

      <el-alert 
        title="重要提示" 
        type="warning" 
        description="在使用实验室资源前，请仔细阅读以下安全须知并确认。未确认安全须知可能影响您的预约申请。"
        :closable="false"
        style="margin-bottom: 20px"
      />

      <!-- 安全须知列表 -->
      <div class="safety-list">
        <el-collapse v-model="activeNames">
          <el-collapse-item 
            v-for="item in safetyList" 
            :key="item.id" 
            :title="item.title" 
            :name="item.id"
          >
            <div class="safety-content" v-html="item.content"></div>
            
            <div class="confirm-section" v-if="!item.confirmed">
              <el-checkbox v-model="item.agree">我已仔细阅读并理解以上内容</el-checkbox>
              <el-button 
                type="primary" 
                size="small" 
                :disabled="!item.agree" 
                @click="handleConfirm(item)"
                style="margin-left: 20px"
              >确认</el-button>
            </div>
            <div class="confirmed-info" v-else>
              <el-tag type="success">已确认</el-tag>
              <span style="margin-left: 10px">确认时间：{{ item.confirmTime }}</span>
            </div>
          </el-collapse-item>
        </el-collapse>
      </div>

      <!-- 确认状态统计 -->
      <el-card style="margin-top: 20px">
        <el-statistic title="确认进度" :value="confirmedCount" :total="safetyList.length">
          <template #suffix>/ {{ safetyList.length }}</template>
        </el-statistic>
        <el-progress 
          :percentage="progressPercentage" 
          :status="progressPercentage === 100 ? 'success' : ''"
          style="margin-top: 10px"
        />
      </el-card>
    </el-card>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getSafetyKnowledgeList, confirmSafetyKnowledge } from '@/api/safety-confirm'

export default {
  name: 'SafetyConfirm',
  setup() {
    const activeNames = ref([])
    const safetyList = ref([])

    const confirmedCount = computed(() => {
      return safetyList.value.filter(item => item.confirmed).length
    })

    const progressPercentage = computed(() => {
      if (safetyList.value.length === 0) return 0
      return Math.round((confirmedCount.value / safetyList.value.length) * 100)
    })

    const loadData = async () => {
      try {
        const res = await getSafetyKnowledgeList()
        safetyList.value = res.data
        // 默认展开第一个未确认的
        const firstUnconfirmed = safetyList.value.find(item => !item.confirmed)
        if (firstUnconfirmed) {
          activeNames.value = [firstUnconfirmed.id]
        }
      } catch (error) {
        ElMessage.error('加载安全须知失败')
      }
    }

    const handleConfirm = async (item) => {
      try {
        await confirmSafetyKnowledge(item.id)
        item.confirmed = true
        item.confirmTime = new Date().toLocaleString()
        ElMessage.success('确认成功')
        
        // 展开下一个未确认的
        const nextUnconfirmed = safetyList.value.find(i => !i.confirmed)
        if (nextUnconfirmed) {
          activeNames.value = [nextUnconfirmed.id]
        }
      } catch (error) {
        ElMessage.error(error.message || '确认失败')
      }
    }

    onMounted(() => {
      loadData()
    })

    return {
      activeNames,
      safetyList,
      confirmedCount,
      progressPercentage,
      handleConfirm
    }
  }
}
</script>

<style scoped>
.safety-confirm {
  padding: 20px;
}

.safety-list {
  margin-top: 20px;
}

.safety-content {
  padding: 10px;
  line-height: 1.8;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.confirm-section {
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid #ebeef5;
}

.confirmed-info {
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid #ebeef5;
}
</style>