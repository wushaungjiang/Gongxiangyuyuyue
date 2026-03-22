import request from '@/utils/request'

// 获取安全须知内容
export function getSafetyGuidelines() {
  return request({
    url: '/api/safety-confirm/guidelines',
    method: 'get'
  })
}

// 确认安全须知
export function confirmSafety(data) {
  return request({
    url: '/api/safety-confirm/confirm',
    method: 'post',
    data
  })
}

// 获取用户的确认记录
export function getMyConfirmations(params) {
  return request({
    url: '/api/safety-confirm/my-confirmations',
    method: 'get',
    params
  })
}

// 检查用户是否已确认最新版安全须知
export function checkConfirmation() {
  return request({
    url: '/api/safety-confirm/check',
    method: 'get'
  })
}

// 获取确认记录列表（管理员）
export function getConfirmationList(params) {
  return request({
    url: '/api/safety-confirm/list',
    method: 'get',
    params
  })
}