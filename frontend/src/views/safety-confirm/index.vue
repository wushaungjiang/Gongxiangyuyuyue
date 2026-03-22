<template>
  <div class="safety-confirm-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>实验安全须知确认</span>
          <el-tag v-if="hasConfirmed" type="success">已确认</el-tag>
          <el-tag v-else type="warning">待确认</el-tag>
        </div>
      </template>

      <div v-if="!hasConfirmed" class="safety-content">
        <el-alert
          title="重要提示"
          type="warning"
          description="在进行实验前，请仔细阅读以下安全须知并确认。"
          :closable="false"
          show-icon
          style="margin-bottom: 20px"
        />

        <div class="safety-rules">
          <h3>实验室安全须知</h3>
          <el-divider />
          
          <h4>一、进入实验室前</h4>
          <ul>
            <li>必须穿戴实验服，长发需扎起</li>
            <li>禁止穿拖鞋、短裤、裙子进入实验室</li>
            <li>了解实验室安全设施位置（灭火器、急救箱、洗眼器等）</li>
            <li>熟悉紧急疏散路线</li>
          </ul>

          <h4>二、实验过程中</h4>
          <ul>
            <li>严格按照操作规程进行实验</li>
            <li>使用危险化学品时必须在通风橱内操作</li>
            <li>禁止在实验室内进食、饮水、吸烟</li>
            <li>实验废液、废物按规定分类收集</li>
            <li>发现异常情况立即报告指导教师</li>
          </ul>

          <h4>三、实验结束后</h4>
          <ul>
            <li>清理实验台面，归还有序器材</li>
            <li>关闭水、电、气源</li>
            <li>清洗实验器皿，妥善处理废弃物</li>
            <li>填写实验记录，经教师确认后方可离开</li>
          </ul>

          <h4>四、应急处理</h4>
          <ul>
            <li>发生火灾：立即报警，使用灭火器扑救，迅速撤离</li>
            <li>化学品溅入眼睛：立即用洗眼器冲洗15分钟以上</li>
            <li>皮肤接触化学品：立即用大量清水冲洗</li>
            <li>发生伤害事故：立即报告并送医</li>
          </ul>

          <h4>五、违规处罚</h4>
          <ul>
            <li>违反安全规定将记入违规记录</li>
            <li>严重违规者将暂停实验室使用权限</li>
            <li>造成安全事故者将追究相关责任</li>
          </ul>
        </div>

        <el-divider />

        <el-checkbox v-model="agreed">
          我已仔细阅读并理解以上安全须知，承诺在实验过程中严格遵守
        </el-checkbox>

        <div style="margin-top: 20px">
          <el-button type="primary" :disabled="!agreed" :loading="loading" @click="handleConfirm">
            确认并同意
          </el-button>
        </div>
      </div>

      <div v-else class="confirmed-info">
        <el-result
          icon="success"
          title="已确认安全须知"
          sub-title="您可以正常使用实验室预约功能"
        >
          <template #extra>
            <el-descriptions :column="1" border>
              <el-descriptions-item label="确认时间">{{ confirmTime }}</el-descriptions-item>
              <el-descriptions-item label="有效期至">{{ expireTime }}</el-descriptions-item>
            </el-descriptions>
          </template>
        </el-result>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { confirmSafety, getSafetyStatus } from '@/api/safety-confirm'

const loading = ref(false)
const hasConfirmed = ref(false)
const agreed = ref(false)
const confirmTime = ref('')
const expireTime = ref('')

const checkStatus = async () => {
  try {
    const res = await getSafetyStatus()
    hasConfirmed.value = res.data.confirmed
    if (res.data.confirmed) {
      confirmTime.value = res.data.confirmTime
      expireTime.value = res.data.expireTime
    }
  } catch (error) {
    console.error(error)
  }
}

const handleConfirm = async () => {
  if (!agreed.value) {
    ElMessage.warning('请先勾选同意安全须知')
    return
  }
  
  loading.value = true
  try {
    await confirmSafety()
    ElMessage.success('安全须知确认成功')
    await checkStatus()
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  checkStatus()
})
</script>

<style lang="scss" scoped>
.safety-confirm-container {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .safety-content {
    max-width: 800px;
    margin: 0 auto;
  }

  .safety-rules {
    background: #f5f7fa;
    padding: 20px;
    border-radius: 8px;

    h3 {
      text-align: center;
      color: #303133;
      margin-bottom: 10px;
    }

    h4 {
      color: #409eff;
      margin: 20px 0 10px;
    }

    ul {
      padding-left: 20px;
      
      li {
        line-height: 2;
        color: #606266;
      }
    }
  }

  .confirmed-info {
    padding: 40px 0;
  }
}
</style>