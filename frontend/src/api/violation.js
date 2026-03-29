import request from '@/utils/request'

// 获取违规记录列表（管理员/教师）
export function getViolationList(params) {
  return request({
    url: '/api/violations/page',
    method: 'get',
    params
  })
}

// 获取违规记录详情
export function getViolationById(id) {
  return request({
    url: `/api/violations/${id}`,
    method: 'get'
  })
}

// 登记违规记录
export function createViolation(data) {
  return request({
    url: '/api/violations',
    method: 'post',
    data
  })
}

// 更新违规记录
export function updateViolation(id, data) {
  return request({
    url: `/api/violations/${id}`,
    method: 'put',
    data
  })
}

// 删除违规记录
export function deleteViolation(id) {
  return request({
    url: `/api/violations/${id}`,
    method: 'delete'
  })
}

// 处理违规记录
export function handleViolation(id, data) {
  return request({
    url: `/api/violations/${id}/handle`,
    method: 'put',
    data
  })
}

// 解除违规记录（确认处理）
export function releaseViolation(id, handleComment) {
  return request({
    url: `/api/violations/${id}/handle`,
    method: 'put',
    params: { handleResult: 'RESOLVED', handleComment }
  })
}

// 获取用户的违规记录
export function getUserViolations(userId, params) {
  return request({
    url: `/api/violations/user/${userId}`,
    method: 'get',
    params
  })
}

// 获取我的违规记录
export function getMyViolations(params) {
  return request({
    url: '/api/violations/my',
    method: 'get',
    params
  })
}