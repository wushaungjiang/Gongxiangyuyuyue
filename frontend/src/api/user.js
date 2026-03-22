import request from '@/utils/request'

export const userApi = {
  // 用户登录
  login(data) {
    return request({
      url: '/api/users/login',
      method: 'post',
      data
    })
  },

  // 用户注册
  register(data) {
    return request({
      url: '/api/users/register',
      method: 'post',
      data
    })
  },

  // 获取当前用户信息
  getUserInfo() {
    return request({
      url: '/api/users/info',
      method: 'get'
    })
  },

  // 更新用户信息
  updateUserInfo(data) {
    return request({
      url: '/api/users/info',
      method: 'put',
      data
    })
  },

  // 修改密码
  changePassword(data) {
    return request({
      url: '/api/users/password/change',
      method: 'post',
      data
    })
  },

  // 重置密码
  resetPassword(data) {
    return request({
      url: '/api/users/password/reset',
      method: 'post',
      data
    })
  },

  // 实名认证
  realNameAuth(data) {
    return request({
      url: '/api/users/real-name-auth',
      method: 'post',
      data
    })
  },

  // 获取用户列表
  getUserList(params) {
    return request({
      url: '/api/users/list',
      method: 'get',
      params
    })
  },

  // 删除用户
  deleteUser(id) {
    return request({
      url: `/api/users/${id}`,
      method: 'delete'
    })
  },

  // 更新用户状态
  updateUserStatus(id, status) {
    return request({
      url: `/api/users/${id}/status`,
      method: 'put',
      params: { status }
    })
  },

  // 批量导入用户
  importUsers(data) {
    return request({
      url: '/api/users/import',
      method: 'post',
      data
    })
  },

  // 导出用户
  exportUsers(params) {
    return request({
      url: '/api/users/export',
      method: 'get',
      params,
      responseType: 'blob'
    })
  },

  // 分配角色
  assignRole(userId, roleIds) {
    return request({
      url: `/api/users/${userId}/roles`,
      method: 'put',
      data: roleIds
    })
  }
}

// 兼容旧版本导出
export const login = userApi.login
export const register = userApi.register
export const getUserInfo = userApi.getUserInfo
export const updateUserInfo = userApi.updateUserInfo
export const updatePassword = userApi.changePassword
export const verifyIdentity = userApi.realNameAuth
export const resetPassword = userApi.resetPassword
export const getUserList = userApi.getUserList
export const createUser = (data) => request({
  url: '/api/users',
  method: 'post',
  data
})
export const updateUser = (id, data) => request({
  url: `/api/users/${id}`,
  method: 'put',
  data
})
export const deleteUser = userApi.deleteUser
export const updateUserStatus = userApi.updateUserStatus
