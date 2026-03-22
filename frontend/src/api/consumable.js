import request from '@/utils/request'

// 获取耗材列表
export function getConsumableList(params) {
  return request({
    url: '/api/consumables',
    method: 'get',
    params
  })
}

// 获取耗材详情
export function getConsumableById(id) {
  return request({
    url: `/api/consumables/${id}`,
    method: 'get'
  })
}

// 创建耗材
export function createConsumable(data) {
  return request({
    url: '/api/consumables',
    method: 'post',
    data
  })
}

// 更新耗材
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

// 入库
export function stockIn(id, data) {
  return request({
    url: `/api/consumables/${id}/stock-in`,
    method: 'put',
    data
  })
}

// 出库
export function stockOut(id, data) {
  return request({
    url: `/api/consumables/${id}/stock-out`,
    method: 'put',
    data
  })
}

// 获取库存预警列表
export function getWarningList() {
  return request({
    url: '/api/consumables/warnings',
    method: 'get'
  })
}

// 更新库存
export function updateStock(id, data) {
  return request({
    url: `/api/consumables/${id}/stock`,
    method: 'put',
    data
  })
}