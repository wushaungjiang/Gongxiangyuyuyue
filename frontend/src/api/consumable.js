import request from '@/utils/request'

// 查询耗材列表（分页）
export function listConsumables(params) {
  return request({
    url: '/api/consumables',
    method: 'get',
    params
  })
}

// 获取可用耗材列表（分页）
export function getAvailableConsumablesPage(params) {
  return request({
    url: '/api/consumables/available/page',
    method: 'get',
    params
  })
}

// 获取可用耗材列表（兼容旧路径）
export function getAvailableConsumablesList(params) {
  return request({
    url: '/api/consumables/available/list',
    method: 'get',
    params
  })
}

// 获取可用耗材列表（兼容别名）
export function getAvailableConsumables(params) {
  return request({
    url: '/api/consumables/available/page',
    method: 'get',
    params
  })
}

// 获取单个耗材信息
export function getConsumable(id) {
  return request({
    url: `/api/consumables/${id}`,
    method: 'get'
  })
}

// 获取单个耗材信息（兼容别名）
export function getConsumableById(id) {
  return request({
    url: `/api/consumables/${id}`,
    method: 'get'
  })
}

// 新增耗材
export function createConsumable(data) {
  return request({
    url: '/api/consumables',
    method: 'post',
    data
  })
}

// 修改耗材
export function updateConsumable(id, data) {
  return request({
    url: `/api/consumables/${id}`,
    method: 'put',
    data
  })
}

// 删除耗材
export function deleteConsumable(id) {
  return request({
    url: `/api/consumables/${id}`,
    method: 'delete'
  })
}

// 更新库存
export function updateStock(id, quantity) {
  return request({
    url: `/api/consumables/${id}/stock`,
    method: 'put',
    params: { quantity }
  })
}

// 新增耗材（兼容别名）
export function addConsumable(data) {
  return request({
    url: '/api/consumables',
    method: 'post',
    data
  })
}

// 导出 Excel
export function exportConsumableExcel(params) {
  return request({
    url: '/api/consumables/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// 获取耗材预警列表（分页）
export function getWarningList(params) {
  return request({
    url: '/api/consumables/warnings/list',
    method: 'get',
    params
  })
}

// 获取耗材列表（分页）
export function getConsumableList(params) {
  return request({
    url: '/api/consumables',
    method: 'get',
    params
  })
}

/**
 * 上传耗材图片
 * @param {number} id 耗材 ID
 * @param {File} file 图片文件
 * @returns {Promise}
 */
export function uploadImage(id, file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: `/api/consumables/${id}/image`,
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// ==================== 耗材预约审批相关 API ====================

/**
 * 获取待审批的耗材预约列表
 * @param {Object} params 查询参数
 * @returns {Promise}
 */
export function getConsumablePendingApprovals(params) {
  return request({
    url: '/api/consumable-reservation/pending',
    method: 'get',
    params
  })
}

/**
 * 审批耗材预约
 * @param {Object} data 审批数据
 * @returns {Promise}
 */
export function approveConsumableReservation(data) {
  return request({
    url: `/api/consumable-reservation/${data.id}/approve`,
    method: 'put',
    params: {
      approved: data.status === '1',
      comment: data.comment
    }
  })
}