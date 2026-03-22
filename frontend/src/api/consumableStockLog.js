import request from '@/utils/request'

// 获取库存流水列表
export const getStockLogList = (params) => {
  return request({
    url: '/api/consumable-stock-log/list',
    method: 'get',
    params
  })
}

// 入库操作
export const stockIn = (data) => {
  return request({
    url: '/api/consumable-stock-log/stock-in',
    method: 'post',
    data
  })
}

// 出库操作
export const stockOut = (data) => {
  return request({
    url: '/api/consumable-stock-log/stock-out',
    method: 'post',
    data
  })
}

// 获取库存预警列表
export const getStockWarningList = () => {
  return request({
    url: '/api/consumable-stock-log/warning-list',
    method: 'get'
  })
}

// 获取耗材库存统计
export const getStockStatistics = (consumableId) => {
  return request({
    url: '/api/consumable-stock-log/statistics',
    method: 'get',
    params: { consumableId }
  })
}

// 获取耗材出入库记录
export const getConsumableLogs = (consumableId, params) => {
  return request({
    url: `/api/consumable-stock-log/consumable/${consumableId}`,
    method: 'get',
    params
  })
}

// 导出库存流水
export const exportStockLogs = (params) => {
  return request({
    url: '/consumable-stock-logs/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}