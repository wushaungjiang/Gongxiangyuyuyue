import { createRouter, createWebHistory } from 'vue-router'
import Layout from '@/layout/index.vue'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/register/index.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/password-recovery',
    name: 'PasswordRecovery',
    component: () => import('@/views/password-recovery/index.vue'),
    meta: { title: '找回密码' }
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页', icon: 'House' }
      }
    ]
  },
  // ========== 学生端路由 ==========
  {
    path: '/student',
    component: Layout,
    meta: { roles: ['student'] },
    children: [
      // 场地预约
      {
        path: 'lab-room-reservation',
        name: 'StudentLabRoomReservation',
        component: () => import('@/views/reservation/index.vue'),
        meta: { title: '场地预约', icon: 'Location', resourceType: 'lab_room' }
      },
      // 设备预约
      {
        path: 'equipment-reservation',
        name: 'StudentEquipmentReservation',
        component: () => import('@/views/reservation/index.vue'),
        meta: { title: '设备预约', icon: 'Monitor', resourceType: 'equipment' }
      },
      // 耗材预约
      {
        path: 'consumable-reservation',
        name: 'StudentConsumableReservation',
        component: () => import('@/views/reservation/index.vue'),
        meta: { title: '耗材预约', icon: 'Box', resourceType: 'consumable' }
      },
      // 我的预约
      {
        path: 'my-reservation',
        name: 'StudentMyReservation',
        component: () => import('@/views/my-reservations/index.vue'),
        meta: { title: '我的预约', icon: 'Calendar' }
      },
      // 使用管理模块
      {
        path: '/usage-manage',
        name: 'UsageManage',
        component: () => import('../views/usage-manage/index.vue'),
        meta: { title: '使用管理', requiresAuth: true, roles: ['ADMIN', 'TEACHER'] },
        children: [
          {
            path: 'lab-usage',
            name: 'LabUsageRegister',
            component: () => import('../views/usage-manage/lab-usage/index.vue'),
            meta: { title: '实验室使用登记', requiresAuth: true, roles: ['ADMIN', 'TEACHER', 'STUDENT'] }
          },
          {
            path: 'equipment-damage',
            name: 'EquipmentDamageReport',
            component: () => import('../views/usage-manage/equipment-damage/index.vue'),
            meta: { title: '设备损耗上报', requiresAuth: true, roles: ['ADMIN', 'TEACHER', 'STUDENT'] }
          },
          {
            path: 'consumable-pickup',
            name: 'ConsumablePickup',
            component: () => import('../views/usage-manage/consumable-pickup/index.vue'),
            meta: { title: '耗材领用登记', requiresAuth: true, roles: ['ADMIN', 'TEACHER', 'STUDENT'] }
          },
          {
            path: 'usage-archive',
            name: 'UsageArchive',
            component: () => import('../views/usage-manage/usage-archive/index.vue'),
            meta: { title: '使用记录归档', requiresAuth: true, roles: ['ADMIN', 'TEACHER'] }
          }
        ]
      },
      // 设备报修
      {
        path: 'equipment-repair',
        name: 'StudentEquipmentRepair',
        component: () => import('@/views/equipment-repair/index.vue'),
        meta: { title: '设备报修', icon: 'Tools' }
      },
      // 使用记录
      {
        path: 'usage-record',
        name: 'StudentUsageRecord',
        component: () => import('@/views/usage-records/index.vue'),
        meta: { title: '使用记录', icon: 'Document' }
      },
      // 违规记录
      {
        path: 'violation',
        name: 'StudentViolation',
        component: () => import('@/views/violation/index.vue'),
        meta: { title: '违规记录', icon: 'Warning' }
      },
      // 安全须知确认
      {
        path: 'safety-confirm',
        name: 'StudentSafetyConfirm',
        component: () => import('@/views/safety-confirm/index.vue'),
        meta: { title: '安全须知', icon: 'DocumentChecked' }
      },
      // 公告通知
      {
        path: 'announcement',
        name: 'StudentAnnouncement',
        component: () => import('@/views/announcement/index.vue'),
        meta: { title: '公告通知', icon: 'Bell' }
      },
      // 我的收藏
      {
        path: 'my-favorites',
        name: 'StudentMyFavorites',
        component: () => import('@/views/my-favorites/index.vue'),
        meta: { title: '我的收藏', icon: 'Star' }
      },
      // 安全须知
      {
        path: 'safety-knowledge',
        name: 'StudentSafetyKnowledge',
        component: () => import('@/views/safety-knowledge-manage/index.vue'),
        meta: { title: '安全须知', icon: 'Document' }
      },
      // 个人中心
      {
        path: 'profile',
        name: 'StudentProfile',
        component: () => import('@/views/profile-center/index.vue'),
        meta: { title: '个人中心', icon: 'User' }
      }
    ]
  },
  // ========== 教师端路由 ==========
  {
    path: '/teacher',
    component: Layout,
    meta: { roles: ['teacher'] },
    children: [
      // 场地管理
      {
        path: 'lab-room-manage',
        name: 'TeacherLabRoomManage',
        component: () => import('@/views/lab-room/index.vue'),
        meta: { title: '场地管理', icon: 'Location' }
      },
      // 场地预约（本人）
      {
        path: 'lab-room-reservation',
        name: 'TeacherLabRoomReservation',
        component: () => import('@/views/reservation/index.vue'),
        meta: { title: '场地预约', icon: 'Location', resourceType: 'lab_room' }
      },
      // 设备管理
      {
        path: 'equipment-manage',
        name: 'TeacherEquipmentManage',
        component: () => import('@/views/equipment/index.vue'),
        meta: { title: '设备管理', icon: 'Monitor' }
      },
      // 设备预约（本人）
      {
        path: 'equipment-reservation',
        name: 'TeacherEquipmentReservation',
        component: () => import('@/views/reservation/index.vue'),
        meta: { title: '设备预约', icon: 'Monitor', resourceType: 'equipment' }
      },
      // 维护管理模块
      {
        path: '/maintenance-manage',
        name: 'MaintenanceManage',
        component: () => import('../views/maintenance-manage/index.vue'),
        meta: { title: '维护管理', requiresAuth: true, roles: ['ADMIN', 'TEACHER'] },
        children: [
          {
            path: 'plan',
            name: 'MaintenancePlan',
            component: () => import('../views/maintenance-manage/plan/index.vue'),
            meta: { title: '设备维护计划', requiresAuth: true, roles: ['ADMIN', 'TEACHER'] }
          },
          {
            path: 'record',
            name: 'MaintenanceRecord',
            component: () => import('../views/maintenance-manage/record/index.vue'),
            meta: { title: '维护记录录入', requiresAuth: true, roles: ['ADMIN', 'TEACHER'] }
          },
          {
            path: 'reminder',
            name: 'MaintenanceReminder',
            component: () => import('../views/maintenance-manage/reminder/index.vue'),
            meta: { title: '维护提醒推送', requiresAuth: true, roles: ['ADMIN', 'TEACHER'] }
          },
          {
            path: 'stock-warning',
            name: 'StockWarning',
            component: () => import('../views/maintenance-manage/stock-warning/index.vue'),
            meta: { title: '耗材库存预警', requiresAuth: true, roles: ['ADMIN', 'TEACHER'] }
          }
        ]
      },
      // 耗材管理
      {
        path: 'consumable-manage',
        name: 'TeacherConsumableManage',
        component: () => import('@/views/consumable/index.vue'),
        meta: { title: '耗材管理', icon: 'Box' }
      },
      // 耗材预约（本人）
      {
        path: 'consumable-reservation',
        name: 'TeacherConsumableReservation',
        component: () => import('@/views/reservation/index.vue'),
        meta: { title: '耗材预约', icon: 'Box', resourceType: 'consumable' }
      },
      // 耗材预约审批（新增）
      {
        path: 'consumable-approval',
        name: 'TeacherConsumableApproval',
        component: () => import('@/views/consumable-approval/index.vue'),
        meta: { title: '耗材预约审批', icon: 'DocumentChecked', requiresAuth: true, roles: ['ADMIN', 'TEACHER'] }
      },
      // 预约管理（审核）
      {
        path: 'approval',
        name: 'TeacherApproval',
        component: () => import('@/views/approval/index.vue'),
        meta: { title: '预约审核', icon: 'Checked' }
      },
      // 我的预约
      {
        path: 'my-reservation',
        name: 'TeacherMyReservation',
        component: () => import('@/views/my-reservations/index.vue'),
        meta: { title: '我的预约', icon: 'Calendar' }
      },
      // 使用管理模块
      {
        path: '/usage-manage',
        name: 'UsageManage',
        component: () => import('../views/usage-manage/index.vue'),
        meta: { title: '使用管理', requiresAuth: true, roles: ['ADMIN', 'TEACHER'] },
        children: [
          {
            path: 'lab-usage',
            name: 'LabUsageRegister',
            component: () => import('../views/usage-manage/lab-usage/index.vue'),
            meta: { title: '实验室使用登记', requiresAuth: true, roles: ['ADMIN', 'TEACHER', 'STUDENT'] }
          },
          {
            path: 'equipment-damage',
            name: 'EquipmentDamageReport',
            component: () => import('../views/usage-manage/equipment-damage/index.vue'),
            meta: { title: '设备损耗上报', requiresAuth: true, roles: ['ADMIN', 'TEACHER', 'STUDENT'] }
          },
          {
            path: 'consumable-pickup',
            name: 'ConsumablePickup',
            component: () => import('../views/usage-manage/consumable-pickup/index.vue'),
            meta: { title: '耗材领用登记', requiresAuth: true, roles: ['ADMIN', 'TEACHER', 'STUDENT'] }
          },
          {
            path: 'usage-archive',
            name: 'UsageArchive',
            component: () => import('../views/usage-manage/usage-archive/index.vue'),
            meta: { title: '使用记录归档', requiresAuth: true, roles: ['ADMIN', 'TEACHER'] }
          }
        ]
      },
      // 设备报修
      {
        path: 'equipment-repair',
        name: 'TeacherEquipmentRepair',
        component: () => import('@/views/equipment-repair/index.vue'),
        meta: { title: '设备报修', icon: 'Tools' }
      },
      // 使用记录
      {
        path: 'usage-record',
        name: 'TeacherUsageRecord',
        component: () => import('@/views/usage-records/index.vue'),
        meta: { title: '使用记录', icon: 'Document' }
      },
      // 违规记录登记
      {
        path: 'violation',
        name: 'TeacherViolation',
        component: () => import('@/views/violation/index.vue'),
        meta: { title: '违规管理', icon: 'Warning' }
      },
      // 资源使用统计
      {
        path: 'statistics',
        name: 'TeacherStatistics',
        component: () => import('@/views/statistics/index.vue'),
        meta: { title: '使用统计', icon: 'DataAnalysis' }
      },
      // 公告通知
      {
        path: 'announcement',
        name: 'TeacherAnnouncement',
        component: () => import('@/views/announcement/index.vue'),
        meta: { title: '公告通知', icon: 'Bell' }
      },
      // 我的收藏
      {
        path: 'my-favorites',
        name: 'TeacherMyFavorites',
        component: () => import('@/views/my-favorites/index.vue'),
        meta: { title: '我的收藏', icon: 'Star' }
      },
      // 超时提醒
      {
        path: 'overtime-reminder',
        name: 'TeacherOvertimeReminder',
        component: () => import('@/views/overtime-reminder/index.vue'),
        meta: { title: '超时提醒', icon: 'Clock' }
      },
      // 安全须知管理
      {
        path: 'safety-knowledge',
        name: 'TeacherSafetyKnowledge',
        component: () => import('@/views/safety-knowledge-manage/index.vue'),
        meta: { title: '安全须知管理', icon: 'Document' }
      },
      // 个人中心
      {
        path: 'profile',
        name: 'TeacherProfile',
        component: () => import('@/views/profile-center/index.vue'),
        meta: { title: '个人中心', icon: 'User' }
      }
    ]
  },
  // ========== 管理员端路由 ==========
  {
    path: '/admin',
    component: Layout,
    meta: { roles: ['admin', 'super_admin', 'lab_manager'] },
    children: [
      // 账户管理
      {
        path: 'user-manage',
        name: 'AdminUserManage',
        component: () => import('@/views/user-manage/index.vue'),
        meta: { title: '账户管理', icon: 'User' }
      },
      // 场地管理
      {
        path: 'lab-room-manage',
        name: 'AdminLabRoomManage',
        component: () => import('@/views/lab-room/index.vue'),
        meta: { title: '场地管理', icon: 'Location' }
      },
      // 设备管理
      {
        path: 'equipment-manage',
        name: 'AdminEquipmentManage',
        component: () => import('@/views/equipment/index.vue'),
        meta: { title: '设备管理', icon: 'Monitor' }
      },
      // 维护管理模块
      {
        path: '/maintenance-manage',
        name: 'MaintenanceManage',
        component: () => import('../views/maintenance-manage/index.vue'),
        meta: { title: '维护管理', requiresAuth: true, roles: ['ADMIN', 'TEACHER'] },
        children: [
          {
            path: 'plan',
            name: 'MaintenancePlan',
            component: () => import('../views/maintenance-manage/plan/index.vue'),
            meta: { title: '设备维护计划', requiresAuth: true, roles: ['ADMIN', 'TEACHER'] }
          },
          {
            path: 'record',
            name: 'MaintenanceRecord',
            component: () => import('../views/maintenance-manage/record/index.vue'),
            meta: { title: '维护记录录入', requiresAuth: true, roles: ['ADMIN', 'TEACHER'] }
          },
          {
            path: 'reminder',
            name: 'MaintenanceReminder',
            component: () => import('../views/maintenance-manage/reminder/index.vue'),
            meta: { title: '维护提醒推送', requiresAuth: true, roles: ['ADMIN', 'TEACHER'] }
          },
          {
            path: 'stock-warning',
            name: 'StockWarning',
            component: () => import('../views/maintenance-manage/stock-warning/index.vue'),
            meta: { title: '耗材库存预警', requiresAuth: true, roles: ['ADMIN', 'TEACHER'] }
          }
        ]
      },
      // 耗材管理
      {
        path: 'consumable-manage',
        name: 'AdminConsumableManage',
        component: () => import('@/views/consumable/index.vue'),
        meta: { title: '耗材管理', icon: 'Box' }
      },
      // 预约管理
      {
        path: 'reservation-manage',
        name: 'AdminReservationManage',
        component: () => import('@/views/my-reservations/index.vue'),
        meta: { title: '预约管理', icon: 'Calendar' }
      },
      // 审核管理
      {
        path: 'approval',
        name: 'AdminApproval',
        component: () => import('@/views/approval/index.vue'),
        meta: { title: '审核管理', icon: 'Checked' }
      },
      // 使用管理模块
      {
        path: '/usage-manage',
        name: 'UsageManage',
        component: () => import('../views/usage-manage/index.vue'),
        meta: { title: '使用管理', requiresAuth: true, roles: ['ADMIN', 'TEACHER'] },
        children: [
          {
            path: 'lab-usage',
            name: 'LabUsageRegister',
            component: () => import('../views/usage-manage/lab-usage/index.vue'),
            meta: { title: '实验室使用登记', requiresAuth: true, roles: ['ADMIN', 'TEACHER', 'STUDENT'] }
          },
          {
            path: 'equipment-damage',
            name: 'EquipmentDamageReport',
            component: () => import('../views/usage-manage/equipment-damage/index.vue'),
            meta: { title: '设备损耗上报', requiresAuth: true, roles: ['ADMIN', 'TEACHER', 'STUDENT'] }
          },
          {
            path: 'consumable-pickup',
            name: 'ConsumablePickup',
            component: () => import('../views/usage-manage/consumable-pickup/index.vue'),
            meta: { title: '耗材领用登记', requiresAuth: true, roles: ['ADMIN', 'TEACHER', 'STUDENT'] }
          },
          {
            path: 'usage-archive',
            name: 'UsageArchive',
            component: () => import('../views/usage-manage/usage-archive/index.vue'),
            meta: { title: '使用记录归档', requiresAuth: true, roles: ['ADMIN', 'TEACHER'] }
          }
        ]
      },
      // 使用记录
      {
        path: 'usage-record',
        name: 'AdminUsageRecord',
        component: () => import('@/views/usage-records/index.vue'),
        meta: { title: '使用记录', icon: 'Document' }
      },
      // 设备报修
      {
        path: 'equipment-repair',
        name: 'AdminEquipmentRepair',
        component: () => import('@/views/equipment-repair/index.vue'),
        meta: { title: '设备报修', icon: 'Tools' }
      },
      // 维修记录管理
      {
        path: 'repair-record',
        name: 'AdminRepairRecord',
        component: () => import('@/views/repair-record/index.vue'),
        meta: { title: '维修记录', icon: 'Document' }
      },
      // 场地预约（管理员也可以预约）
      {
        path: 'lab-room-reservation',
        name: 'AdminLabRoomReservation',
        component: () => import('@/views/reservation/index.vue'),
        meta: { title: '场地预约', icon: 'Location', resourceType: 'lab_room' }
      },
      // 设备预约
      {
        path: 'equipment-reservation',
        name: 'AdminEquipmentReservation',
        component: () => import('@/views/reservation/index.vue'),
        meta: { title: '设备预约', icon: 'Monitor', resourceType: 'equipment' }
      },
      // 耗材预约
      {
        path: 'consumable-reservation',
        name: 'AdminConsumableReservation',
        component: () => import('@/views/reservation/index.vue'),
        meta: { title: '耗材预约', icon: 'Box', resourceType: 'consumable' }
      },
      // 耗材预约审批（新增）
      {
        path: 'consumable-approval',
        name: 'AdminConsumableApproval',
        component: () => import('@/views/consumable-approval/index.vue'),
        meta: { title: '耗材预约审批', icon: 'DocumentChecked', requiresAuth: true, roles: ['ADMIN'] }
      },
      // 我的预约
      {
        path: 'my-reservation',
        name: 'AdminMyReservation',
        component: () => import('@/views/my-reservations/index.vue'),
        meta: { title: '我的预约', icon: 'Calendar' }
      },
      // 违规管理
      {
        path: 'violation',
        name: 'AdminViolation',
        component: () => import('@/views/violation/index.vue'),
        meta: { title: '违规管理', icon: 'Warning' }
      },
      // 数据统计
      {
        path: 'statistics',
        name: 'AdminStatistics',
        component: () => import('@/views/statistics/index.vue'),
        meta: { title: '数据统计', icon: 'DataAnalysis' }
      },
      // 公告管理
      {
        path: 'announcement',
        name: 'AdminAnnouncement',
        component: () => import('@/views/announcement-manage/index.vue'),
        meta: { title: '公告管理', icon: 'Bell' }
      },
      // 系统设置
      {
        path: 'system-settings',
        name: 'AdminSystemSettings',
        component: () => import('@/views/system-settings-manage/index.vue'),
        meta: { title: '系统设置', icon: 'Setting' }
      },
      {
        path: 'notification-log',
        name: 'AdminNotificationLog',
        component: () => import('@/views/notification-log/index.vue'),
        meta: { title: '通知日志', icon: 'Document' }
      },
      // 操作日志
      {
        path: 'operation-log',
        name: 'AdminOperationLog',
        component: () => import('@/views/operation-log-manage/index.vue'),
        meta: { title: '操作日志', icon: 'Tickets' }
      },
      // 分类管理
      {
        path: 'category-manage',
        name: 'AdminCategoryManage',
        component: () => import('@/views/category-manage/index.vue'),
        meta: { title: '分类管理', icon: 'Grid' }
      },
      // 我的收藏
      {
        path: 'my-favorites',
        name: 'AdminMyFavorites',
        component: () => import('@/views/my-favorites/index.vue'),
        meta: { title: '我的收藏', icon: 'Star' }
      },
      // 超时提醒
      {
        path: 'overtime-reminder',
        name: 'AdminOvertimeReminder',
        component: () => import('@/views/overtime-reminder/index.vue'),
        meta: { title: '超时提醒', icon: 'Clock' }
      },
      // 数据库备份
      {
        path: 'database-backup',
        name: 'AdminDatabaseBackup',
        component: () => import('@/views/database-backup/index.vue'),
        meta: { title: '数据库备份', icon: 'Coin' }
      },
      // 安全须知管理
      {
        path: 'safety-knowledge',
        name: 'AdminSafetyKnowledge',
        component: () => import('@/views/safety-knowledge-manage/index.vue'),
        meta: { title: '安全须知管理', icon: 'Document' }
      },
      // 个人中心
      {
        path: 'profile',
        name: 'AdminProfile',
        component: () => import('@/views/profile-center/index.vue'),
        meta: { title: '个人中心', icon: 'User' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore()
  const token = localStorage.getItem('token')

  if (token && !userStore.userInfo) {
    try {
      await userStore.getUserInfoAction()
    } catch (error) {
      console.error('获取用户信息失败:', error)
      localStorage.removeItem('token')
      next('/login')
      return
    }
  }

  if (to.meta.requiresAuth && !token) {
    next('/login')
  } else if (to.path === '/login' && token) {
    next('/dashboard')
  } else {
    next()
  }
})

export default router