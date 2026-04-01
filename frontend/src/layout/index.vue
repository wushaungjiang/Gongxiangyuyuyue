<template>
  <el-container class="layout-container">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapse ? '64px' : '220px'" class="aside">
      <div class="logo">
        <img src="@/assets/logo.png" alt="logo" />
        <span v-show="!isCollapse">实验室资源管理</span>
      </div>
      <el-menu
          :default-active="activeMenu"
          :collapse="isCollapse"
          :collapse-transition="false"
          router
          class="menu"
      >
        <!-- 公共菜单 -->
        <el-menu-item index="/dashboard">
          <el-icon><HomeFilled /></el-icon>
          <span>首页</span>
        </el-menu-item>
        
        <!-- 学生端菜单 -->
        <template v-if="userStore.currentRole === 'student'">
          <el-sub-menu index="reservation">
            <template #title>
              <el-icon><Calendar /></el-icon>
              <span>预约中心</span>
            </template>
            <el-menu-item index="/student/lab-room-reservation">场地预约</el-menu-item>
            <el-menu-item index="/student/equipment-reservation">设备预约</el-menu-item>
            <el-menu-item index="/student/consumable-reservation">耗材领用</el-menu-item>
          </el-sub-menu>
          <el-menu-item index="/student/my-reservation">
            <el-icon><User /></el-icon>
            <span>我的预约</span>
          </el-menu-item>
          <el-menu-item index="/student/usage-record">
            <el-icon><Document /></el-icon>
            <span>使用记录</span>
          </el-menu-item>
          <el-menu-item index="/student/violation">
            <el-icon><WarningFilled /></el-icon>
            <span>违规记录</span>
          </el-menu-item>
          <el-menu-item index="/student/safety-confirm">
            <el-icon><DocumentChecked /></el-icon>
            <span>安全须知</span>
          </el-menu-item>
          <el-menu-item index="/student/announcement">
            <el-icon><Bell /></el-icon>
            <span>公告通知</span>
          </el-menu-item>
        </template>
        
        <!-- 教师端菜单 -->
        <template v-if="userStore.currentRole === 'teacher'">
          <el-sub-menu index="resource-manage">
            <template #title>
              <el-icon><OfficeBuilding /></el-icon>
              <span>资源管理</span>
            </template>
            <el-menu-item index="/teacher/lab-room-manage">场地管理</el-menu-item>
            <el-menu-item index="/teacher/equipment-manage">设备管理</el-menu-item>
            <el-menu-item index="/teacher/consumable-manage">耗材管理</el-menu-item>
          </el-sub-menu>
          <el-sub-menu index="my-reservation">
            <template #title>
              <el-icon><Calendar /></el-icon>
              <span>我的预约</span>
            </template>
            <el-menu-item index="/teacher/my-reservation">预约记录</el-menu-item>
            <el-menu-item index="/teacher/lab-room-reservation">场地预约</el-menu-item>
            <el-menu-item index="/teacher/equipment-reservation">设备预约</el-menu-item>
            <el-menu-item index="/teacher/consumable-reservation">耗材领用</el-menu-item>
          </el-sub-menu>
          <el-menu-item index="/teacher/approval">
            <el-icon><Stamp /></el-icon>
            <span>预约审批</span>
          </el-menu-item>
          <el-menu-item index="/teacher/equipment-repair">
            <el-icon><Tools /></el-icon>
            <span>设备报修</span>
          </el-menu-item>
          <el-menu-item index="/teacher/usage-record">
            <el-icon><Document /></el-icon>
            <span>使用记录</span>
          </el-menu-item>
          <el-menu-item index="/teacher/violation">
            <el-icon><WarningFilled /></el-icon>
            <span>违规管理</span>
          </el-menu-item>
          <el-menu-item index="/teacher/statistics">
            <el-icon><DataAnalysis /></el-icon>
            <span>使用统计</span>
          </el-menu-item>
          <el-menu-item index="/teacher/announcement">
            <el-icon><Bell /></el-icon>
            <span>公告通知</span>
          </el-menu-item>
        </template>
        
        <!-- 管理员端菜单 -->
        <template v-if="userStore.currentRole === 'admin'">
          <el-menu-item index="/admin/user-manage">
            <el-icon><UserFilled /></el-icon>
            <span>账户管理</span>
          </el-menu-item>
          <el-sub-menu index="resource-manage">
            <template #title>
              <el-icon><OfficeBuilding /></el-icon>
              <span>资源管理</span>
            </template>
            <el-menu-item index="/admin/lab-room-manage">场地管理</el-menu-item>
            <el-menu-item index="/admin/equipment-manage">设备管理</el-menu-item>
            <el-menu-item index="/admin/consumable-manage">耗材管理</el-menu-item>
          </el-sub-menu>
          <el-menu-item index="/admin/reservation-manage">
            <el-icon><Calendar /></el-icon>
            <span>预约管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/approval">
            <el-icon><Stamp /></el-icon>
            <span>审批管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/usage-record">
            <el-icon><Document /></el-icon>
            <span>使用记录</span>
          </el-menu-item>
          <el-menu-item index="/admin/violation">
            <el-icon><WarningFilled /></el-icon>
            <span>违规管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/equipment-repair">
            <el-icon><Tools /></el-icon>
            <span>设备报修</span>
          </el-menu-item>
          <el-menu-item index="/admin/repair-record">
            <el-icon><Document /></el-icon>
            <span>维修记录</span>
          </el-menu-item>
          <el-menu-item index="/admin/statistics">
            <el-icon><DataAnalysis /></el-icon>
            <span>数据统计</span>
          </el-menu-item>
          <el-menu-item index="/admin/announcement">
            <el-icon><Bell /></el-icon>
            <span>公告管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/operation-log">
            <el-icon><List /></el-icon>
            <span>操作日志</span>
          </el-menu-item>
          <el-menu-item index="/admin/system-settings">
            <el-icon><Setting /></el-icon>
            <span>系统设置</span>
          </el-menu-item>
        </template>
        
        <!-- 个人中心（所有角色） -->
        <el-menu-item index="/student/profile" v-if="userStore.currentRole === 'student'">
          <el-icon><User /></el-icon>
          <span>个人中心</span>
        </el-menu-item>
        <el-menu-item index="/teacher/profile" v-else-if="userStore.currentRole === 'teacher'">
          <el-icon><User /></el-icon>
          <span>个人中心</span>
        </el-menu-item>
        <el-menu-item index="/admin/profile" v-else-if="userStore.currentRole === 'admin'">
          <el-icon><User /></el-icon>
          <span>个人中心</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <!-- 头部 -->
      <el-header class="header">
        <div class="left">
          <el-icon
              class="collapse-btn"
              @click="isCollapse = !isCollapse"
          >
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item>{{ currentRoute?.meta?.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" icon="UserFilled" />
              <span class="username">{{ userStore.userInfo.realName || userStore.userInfo.userName }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 主内容区 -->
      <el-main class="main">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isCollapse = ref(false)

// 组件挂载时重新获取用户信息，确保角色是最新的
onMounted(async () => {
  // 每次进入页面都重新获取用户信息，确保角色是最新的
  if (userStore.token) {
    try {
      await userStore.getUserInfoAction()
    } catch (error) {
      console.error('获取用户信息失败:', error)
    }
  }
})

const activeMenu = computed(() => route.path)
const currentRoute = computed(() => route)

// 根据角色过滤菜单
const menuRoutes = computed(() => {
  const routes = router.options.routes.find(r => r.path === '/')?.children || []
  return routes.filter(r => {
    if (!r.meta?.roles) return true
    return r.meta.roles.includes(userStore.role)
  })
})

const handleCommand = (command) => {
  if (command === 'logout') {
    userStore.logout()
  } else if (command === 'profile') {
    // 根据当前角色跳转到对应的个人中心
    if (userStore.isAdmin) {
      router.push('/admin/profile')
    } else if (userStore.isTeacher) {
      router.push('/teacher/profile')
    } else {
      router.push('/student/profile')
    }
  }
}
</script>

<style lang="scss" scoped>
.layout-container {
  height: 100vh;
}

.aside {
  background-color: #304156;
  transition: width 0.3s;

  .logo {
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    font-size: 16px;
    font-weight: bold;
    background-color: #263445;

    img {
      width: 32px;
      height: 32px;
      margin-right: 8px;
    }
  }

  .menu {
    border-right: none;
    background-color: #304156;
    height: calc(100vh - 60px);
    overflow-y: auto;

    // 自定义滚动条样式
    &::-webkit-scrollbar {
      width: 6px;
    }

    &::-webkit-scrollbar-thumb {
      background-color: rgba(255, 255, 255, 0.2);
      border-radius: 3px;
    }

    &::-webkit-scrollbar-track {
      background-color: transparent;
    }

    &:not(.el-menu--collapse) {
      width: 220px;
    }

    .el-menu-item {
      color: #bfcbd9;

      &:hover {
        background-color: #263445;
      }

      &.is-active {
        color: #409eff;
        background-color: #263445;
      }
    }
  }
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background-color: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  padding: 0 20px;

  .left {
    display: flex;
    align-items: center;

    .collapse-btn {
      font-size: 20px;
      cursor: pointer;
      margin-right: 16px;
    }
  }

  .right {
    .user-info {
      display: flex;
      align-items: center;
      cursor: pointer;

      .username {
        margin: 0 8px;
      }
    }
  }
}

.main {
  background-color: #f5f7fa;
  padding: 20px;
  overflow-y: auto;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>