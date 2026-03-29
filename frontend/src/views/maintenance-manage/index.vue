<template>
  <div class="maintenance-manage-container">
    <el-tabs v-model="activeTab" type="border-card" @tab-click="handleTabClick">
      <el-tab-pane label="设备维护计划" name="plan">
        <maintenance-plan v-if="activeTab === 'plan'" />
      </el-tab-pane>
      <el-tab-pane label="维护记录录入" name="record">
        <maintenance-record v-if="activeTab === 'record'" />
      </el-tab-pane>
      <el-tab-pane label="维护提醒推送" name="reminder">
        <maintenance-reminder v-if="activeTab === 'reminder'" />
      </el-tab-pane>
      <el-tab-pane label="耗材库存预警" name="stock-warning">
        <stock-warning v-if="activeTab === 'stock-warning'" />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import MaintenancePlan from './plan/index.vue'
import MaintenanceRecord from './record/index.vue'
import MaintenanceReminder from './reminder/index.vue'
import StockWarning from './stock-warning/index.vue'

const route = useRoute()
const router = useRouter()
const activeTab = ref('plan')

onMounted(() => {
  if (route.query.tab) {
    activeTab.value = route.query.tab
  }
})

const handleTabClick = (tab) => {
  router.replace({ query: { tab: tab.paneName } })
}
</script>

<style scoped>
.maintenance-manage-container {
  padding: 20px;
}
</style>