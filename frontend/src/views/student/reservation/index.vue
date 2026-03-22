<template>
  <div class="student-reservation">
    <el-tabs v-model="activeTab" @tab-click="handleTabClick">
      <!-- 场地预约 -->
      <el-tab-pane label="场地预约" name="labRoom">
        <lab-room-reservation ref="labRoomReservation" />
      </el-tab-pane>
      
      <!-- 设备预约 -->
      <el-tab-pane label="设备预约" name="equipment">
        <equipment-reservation ref="equipmentReservation" />
      </el-tab-pane>
      
      <!-- 耗材预约 -->
      <el-tab-pane label="耗材预约" name="consumable">
        <consumable-reservation ref="consumableReservation" />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script>
import LabRoomReservation from './components/LabRoomReservation.vue'
import EquipmentReservation from './components/EquipmentReservation.vue'
import ConsumableReservation from './components/ConsumableReservation.vue'

export default {
  name: 'StudentReservation',
  components: {
    LabRoomReservation,
    EquipmentReservation,
    ConsumableReservation
  },
  data() {
    return {
      activeTab: 'labRoom'
    }
  },
  methods: {
    handleTabClick(tab) {
      // 切换标签时刷新数据
      this.$nextTick(() => {
        const ref = this.$refs[tab.paneName + 'Reservation']
        if (ref && ref.loadData) {
          ref.loadData()
        }
      })
    }
  }
}
</script>

<style scoped>
.student-reservation {
  padding: 20px;
}
</style>