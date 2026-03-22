import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login, getUserInfo } from '@/api/user'
import router from '@/router'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || '{}'))
  const roles = ref(JSON.parse(localStorage.getItem('roles') || '[]'))

  // 计算属性：判断角色
  // 管理员角色包括：super_admin（超级管理员）、admin（系统管理员）、lab_manager（实验室管理员）
  const isAdmin = computed(() => 
    roles.value.includes('super_admin') || 
    roles.value.includes('admin') || 
    roles.value.includes('lab_manager')
  )
  const isTeacher = computed(() => roles.value.includes('teacher'))
  const isStudent = computed(() => roles.value.includes('student'))
  const currentRole = computed(() => {
    if (isAdmin.value) return 'admin'
    if (isTeacher.value) return 'teacher'
    if (isStudent.value) return 'student'
    return 'student'
  })

  // 登录
  const loginAction = async (loginForm) => {
    const res = await login(loginForm)
    token.value = res.data
    localStorage.setItem('token', res.data)
    
    // 获取用户信息
    await getUserInfoAction()
    
    router.push('/dashboard')
  }

  // 获取用户信息
  const getUserInfoAction = async () => {
    const res = await getUserInfo()
    console.log('获取用户信息响应:', res)
    console.log('用户完整数据:', res.data)
    console.log('用户角色数据:', res.data.roles)
    userInfo.value = res.data
    // 从角色列表中提取角色key
    roles.value = res.data.roles ? res.data.roles.map(r => r.roleKey) : ['student']
    console.log('用户角色列表:', roles.value)
    console.log('是否管理员:', isAdmin.value)
    console.log('是否教师:', isTeacher.value)
    console.log('是否学生:', isStudent.value)
    console.log('当前角色:', currentRole.value)
    localStorage.setItem('userInfo', JSON.stringify(res.data))
    localStorage.setItem('roles', JSON.stringify(roles.value))
  }

  // 登出
  const logout = () => {
    token.value = ''
    userInfo.value = {}
    roles.value = []
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    localStorage.removeItem('roles')
    router.push('/login')
  }

  return {
    token,
    userInfo,
    roles,
    role: currentRole, // 添加 role 属性，指向 currentRole
    isAdmin,
    isTeacher,
    isStudent,
    currentRole,
    loginAction,
    getUserInfoAction,
    logout
  }
})
