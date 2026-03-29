<template>
  <div class="usage-manage-container">
    <el-tabs v-model="activeTab" type="border-card" @tab-click="handleTabClick">
      <el-tab-pane label="实验室使用登记" name="lab-usage">
        <lab-usage-register v-if="activeTab === 'lab-usage'" />
      </el-tab-pane>
      <el-tab-pane label="设备损耗上报" name="equipment-damage">
        <equipment-damage-report v-if="activeTab === 'equipment-damage'" />
      </el-tab-pane>
      <el-tab-pane label="耗材领用登记" name="consumable-pickup">
        <consumable-pickup v-if="activeTab === 'consumable-pickup'" />
      </el-tab-pane>
      <el-tab-pane label="整体使用记录归档" name="usage-archive">
        <usage-archive v-if="activeTab === 'usage-archive'" />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import LabUsageRegister from './lab-usage/index.vue'
import EquipmentDamageReport from './equipment-damage/index.vue'
import ConsumablePickup from './consumable-pickup/index.vue'
import UsageArchive from './usage-archive/index.vue'

const route = useRoute()
const router = useRouter()
const activeTab = ref('lab-usage')

onMounted(() => {
  // 根据路由参数设置默认激活的标签页
  if (route.query.tab) {
    activeTab.value = route.query.tab
  }
})

const handleTabClick = (tab) => {
  // 更新路由参数
  router.replace({ query: { tab: tab.paneName } })
}
</script>

<style scoped>
.usage-manage-container {
  padding: 20px;
}
</style>