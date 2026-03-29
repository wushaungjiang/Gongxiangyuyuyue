import request from '@/utils/request'

// 用户登录
export const login = (data) => {
  return request({
    url: '/api/users/login',
    method: 'post',
    data
  })
}

// 用户注册
export const register = (data) => {
  return request({
    url: '/api/users/register',
    method: 'post',
    data
  })
}

// 获取用户信息
export const getUserInfo = () => {
  return request({
    url: '/api/users/info',
    method: 'get'
  })
}

// 更新用户信息
export const updateUserInfo = (data) => {
  return request({
    url: '/api/users/info',
    method: 'put',
    data
  })
}

// 修改密码
export const changePassword = (data) => {
  return request({
    url: '/api/users/password',
    method: 'put',
    data
  })
}

// 实名认证
export const realNameAuth = (data) => {
  return request({
    url: '/api/users/realname',
    method: 'post',
    data
  })
}

// 退出登录
export const logout = () => {
  return request({
    url: '/api/users/logout',
    method: 'post'
  })
}

// 分配角色
export const assignRole = (userId, roleIds) => {
  return request({
    url: `/api/users/${userId}/roles`,
    method: 'put',
    data: roleIds
  })
}

// 创建用户（管理员）
export const createUser = (data) => {
  return request({
    url: '/api/admin/users',
    method: 'post',
    data
  })
}

// 更新用户（管理员）
export const updateUser = (id, data) => {
  return request({
    url: `/api/admin/users/${id}`,
    method: 'put',
    data
  })
}

// 删除用户（管理员）
export const deleteUser = (id) => {
  return request({
    url: `/api/admin/users/${id}`,
    method: 'delete'
  })
}

// 获取用户列表（管理员）
export const getUserList = (params) => {
  return request({
    url: '/api/admin/users',
    method: 'get',
    params
  })
}

// 重置密码（管理员）
export const resetPassword = (userId) => {
  return request({
    url: `/api/admin/users/${userId}/password/reset`,
    method: 'put'
  })
}

// 兼容旧版本导出
export const updatePassword = changePassword
export const verifyIdentity = realNameAuth

// 申请密码重置
export const requestPasswordRecovery = (data) => {
  return request({
    url: '/api/users/password/recovery',
    method: 'post',
    data
  })
}

// 验证重置令牌
export const validateResetToken = (token) => {
  return request({
    url: '/api/users/password/reset/validate',
    method: 'get',
    params: { token }
  })
}

// 通过令牌重置密码
export const resetPasswordByToken = (data) => {
  return request({
    url: '/api/users/password/reset-by-token',
    method: 'post',
    data
  })
}