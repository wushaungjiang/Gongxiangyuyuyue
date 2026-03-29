import request from '@/utils/request'

// 获取使用记录列表
export function getUsageRecordList(params) {
  return request({
    url: '/api/usage-records',
    method: 'get',
    params
  })
}

// 获取使用记录列表（别名）
export function getUsageRecords(params) {
  return request({
    url: '/api/usage-records',
    method: 'get',
    params
  })
}

// 获取使用记录详情
export function getUsageRecordById(id) {
  return request({
    url: `/api/usage-records/${id}`,
    method: 'get'
  })
}

// 获取我的使用记录
export function getMyUsageRecords(params) {
  return request({
    url: '/api/usage-records/my',
    method: 'get',
    params
  })
}