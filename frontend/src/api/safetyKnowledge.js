import request from '@/utils/request'

// 获取安全须知列表
export const getSafetyKnowledgeList = (params) => {
  return request({
    url: '/api/safety-knowledge/list',
    method: 'get',
    params
  })
}

// 获取安全须知详情
export const getSafetyKnowledgeDetail = (id) => {
  return request({
    url: `/api/safety-knowledge/${id}`,
    method: 'get'
  })
}

// 创建安全须知
export const createSafetyKnowledge = (data) => {
  return request({
    url: '/api/safety-knowledge',
    method: 'post',
    data
  })
}

// 更新安全须知
export const updateSafetyKnowledge = (id, data) => {
  return request({
    url: `/api/safety-knowledge/${id}`,
    method: 'put',
    data
  })
}

// 删除安全须知
export const deleteSafetyKnowledge = (id) => {
  return request({
    url: `/api/safety-knowledge/${id}`,
    method: 'delete'
  })
}

// 确认安全须知
export const confirmSafetyKnowledge = (id) => {
  return request({
    url: `/api/safety-knowledge/${id}/confirm`,
    method: 'post'
  })
}

// 获取待确认的安全须知列表
export const getPendingSafetyKnowledge = () => {
  return request({
    url: '/safety-knowledge/pending',
    method: 'get'
  })
}

// 获取我的安全须知确认记录
export const getMySafetyConfirmations = (params) => {
  return request({
    url: '/safety-knowledge/my-confirmations',
    method: 'get',
    params
  })
}

// 检查用户是否已确认所有安全须知
export const checkAllSafetyConfirmed = () => {
  return request({
    url: '/safety-knowledge/check-all-confirmed',
    method: 'get'
  })
}