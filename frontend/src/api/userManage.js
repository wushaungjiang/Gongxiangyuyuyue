import request from '@/utils/request'

// 获取用户列表
export function getUserList(params) {
  return request({
    url: '/api/admin/users',
    method: 'get',
    params
  })
}

// 获取用户详情
export function getUserById(id) {
  return request({
    url: `/api/admin/users/${id}`,
    method: 'get'
  })
}

// 创建用户
export function createUser(data) {
  return request({
    url: '/api/admin/users',
    method: 'post',
    data
  })
}

// 更新用户
export function updateUser(id, data) {
  return request({
    url: `/api/admin/users/${id}`,
    method: 'put',
    data
  })
}

// 删除用户
export function deleteUser(id) {
  return request({
    url: `/api/admin/users/${id}`,
    method: 'delete'
  })
}

// 批量删除用户
export function batchDeleteUsers(ids) {
  return request({
    url: '/admin/users/batch',
    method: 'delete',
    data: ids
  })
}

// 更新用户状态
export function updateUserStatus(id, status) {
  return request({
    url: `/api/admin/users/${id}/status`,
    method: 'put',
    data: { status }
  })
}

// 重置密码
export function resetPassword(id, newPassword) {
  return request({
    url: `/api/admin/users/${id}/password/reset`,
    method: 'put',
    data: { newPassword }
  })
}

// 分配角色
export function assignRole(userId, roleId) {
  return request({
    url: `/api/admin/users/${userId}/role`,
    method: 'put',
    data: { roleId }
  })
}

// 批量分配角色
export function batchAssignRole(userIds, roleId) {
  return request({
    url: '/api/admin/users/batch/role',
    method: 'put',
    data: { userIds, roleId }
  })
}

// 批量导入用户
export function importUsers(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/api/admin/users/import',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 实名认证审核
export function verifyUser(userId, approved, reason) {
  return request({
    url: `/admin/users/${userId}/verify`,
    method: 'put',
    data: { approved, reason }
  })
}

// 获取待实名认证用户列表
export function getPendingVerificationUsers(params) {
  return request({
    url: '/admin/users/pending-verification',
    method: 'get',
    params
  })
}

// 获取用户权限
export function getUserPermissions(userId) {
  return request({
    url: `/admin/users/${userId}/permissions`,
    method: 'get'
  })
}