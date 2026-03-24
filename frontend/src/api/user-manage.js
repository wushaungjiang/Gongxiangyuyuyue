import request from '@/utils/request'

// 用户管理相关API（管理员）

// 获取用户列表
export function getUserList(params) {
  return request({
    url: '/api/admin/users',
    method: 'get',
    params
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
export function updateUser(userId, data) {
  return request({
    url: `/api/admin/users/${userId}`,
    method: 'put',
    data
  })
}

// 删除用户
export function deleteUser(userId) {
  return request({
    url: `/api/admin/users/${userId}`,
    method: 'delete'
  })
}

// 批量删除用户
export function batchDeleteUsers(userIds) {
  return request({
    url: '/api/admin/users/batch-delete',
    method: 'post',
    data: { userIds }
  })
}

// 重置用户密码
export function resetUserPassword(userId) {
  return request({
    url: `/api/admin/users/${userId}/reset-password`,
    method: 'post'
  })
}

// 重置密码（别名）
export function resetPassword(userId) {
  return request({
    url: `/api/admin/users/${userId}/password/reset`,
    method: 'put'
  })
}

// 分配角色
export function assignRole(userId, roleIds) {
  return request({
    url: `/api/admin/users/${userId}/roles`,
    method: 'post',
    data: { roleIds }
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

// 下载导入模板
export function downloadImportTemplate() {
  return request({
    url: '/api/admin/users/import-template',
    method: 'get',
    responseType: 'blob'
  })
}

// 获取导入记录
export function getImportRecords(params) {
  return request({
    url: '/api/admin/users/import-records',
    method: 'get',
    params
  })
}

// 启用/禁用用户
export function toggleUserStatus(userId, status) {
  return request({
    url: `/api/admin/users/${userId}/status`,
    method: 'post',
    data: { status }
  })
}

// 实名认证审核
export function auditRealName(userId, data) {
  return request({
    url: `/api/admin/users/${userId}/real-name-audit`,
    method: 'post',
    data
  })
}

// 获取待审核实名认证列表
export function getPendingRealNameAudits(params) {
  return request({
    url: '/api/admin/users/pending-real-name-audits',
    method: 'get',
    params
  })
}