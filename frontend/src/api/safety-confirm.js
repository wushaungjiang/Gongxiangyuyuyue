import request from '@/utils/request'

// 获取安全须知确认状态
export function getSafetyStatus() {
  return request({
    url: '/api/safety-confirmations/status',
    method: 'get'
  })
}

// 确认安全须知
export function confirmSafety(data) {
  return request({
    url: '/api/safety-confirmations',
    method: 'post',
    data
  })
}

// 获取安全须知内容
export function getSafetyContent() {
  return request({
    url: '/api/safety-confirmations/content',
    method: 'get'
  })
}

// 检查是否已确认
export function checkSafetyConfirmed(userId, reservationId) {
  return request({
    url: '/api/safety-confirmations/check',
    method: 'get',
    params: { userId, reservationId }
  })
}

// 获取确认记录
export function getSafetyConfirmation(userId, reservationId) {
  return request({
    url: '/api/safety-confirmations',
    method: 'get',
    params: { userId, reservationId }
  })
}