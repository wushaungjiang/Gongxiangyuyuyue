import request from '@/utils/request'

// 获取报修列表
export function getRepairList(params) {
  return request({
    url: '/api/equipment-repair',
    method: 'get',
    params
  })
}

// 获取报修详情
export function getRepairById(id) {
  return request({
    url: `/api/equipment-repair/${id}`,
    method: 'get'
  })
}

// 提交报修申请
export function submitRepair(data) {
  return request({
    url: '/api/equipment-repair',
    method: 'post',
    data
  })
}

// 更新报修信息
export function updateRepair(id, data) {
  return request({
    url: `/api/equipment-repair/${id}`,
    method: 'put',
    data
  })
}

// 删除报修记录
export function deleteRepair(id) {
  return request({
    url: `/api/equipment-repair/${id}`,
    method: 'delete'
  })
}

// 处理报修（接单）
export function acceptRepair(id) {
  return request({
    url: `/api/equipment-repair/${id}/accept`,
    method: 'put'
  })
}

// 完成报修
export function completeRepair(id, data) {
  return request({
    url: `/api/equipment-repair/${id}/complete`,
    method: 'put',
    data
  })
}

// 取消报修
export function cancelRepair(id, reason) {
  return request({
    url: `/api/equipment-repair/${id}/cancel`,
    method: 'post',
    data: { reason }
  })
}

// 获取我的报修记录
export function getMyRepairs(params) {
  return request({
    url: '/api/equipment-repair/my',
    method: 'get',
    params
  })
}

// 获取待处理的报修列表
export function getPendingRepairs(params) {
  return request({
    url: '/equipment-repairs/pending',
    method: 'get',
    params
  })
}