import request from '@/utils/request'

// 获取场地列表
export function getLabRoomList(params) {
  return request({
    url: '/api/lab-rooms',
    method: 'get',
    params
  })
}

// 获取场地详情
export function getLabRoomById(id) {
  return request({
    url: `/api/lab-rooms/${id}`,
    method: 'get'
  })
}

// 创建场地
export function createLabRoom(data) {
  return request({
    url: '/api/lab-rooms',
    method: 'post',
    data
  })
}

// 更新场地
export function updateLabRoom(id, data) {
  return request({
    url: `/api/lab-rooms/${id}`,
    method: 'put',
    data
  })
}

// 删除场地
export function deleteLabRoom(id) {
  return request({
    url: `/api/lab-rooms/${id}`,
    method: 'delete'
  })
}

// 更新场地状态
export function updateLabRoomStatus(id, status) {
  return request({
    url: `/api/lab-rooms/${id}/status`,
    method: 'put',
    params: { status }
  })
}

// 获取可用场地列表
export function getAvailableLabRooms() {
  return request({
    url: '/api/lab-rooms/available',
    method: 'get'
  })
}
