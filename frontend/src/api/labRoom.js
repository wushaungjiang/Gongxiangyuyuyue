import request from '@/utils/request'

// 查询场地列表（分页）
export function listLabRooms(params) {
  return request({
    url: '/api/lab-rooms',
    method: 'get',
    params
  })
}

// 查询场地列表（兼容别名）
export function getLabRoomList(params) {
  return request({
    url: '/api/lab-rooms',
    method: 'get',
    params
  })
}

// 查询可用场地列表（分页，带筛选）
export function getAvailableLabRoomsPage(params) {
  return request({
    url: '/api/lab-rooms/available/page',
    method: 'get',
    params
  })
}

// 查询可用场地列表（兼容旧路径）
export function getAvailableLabRoomsList(params) {
  return request({
    url: '/api/lab-rooms/available/list',
    method: 'get',
    params
  })
}

// 查询可用场地列表（兼容别名）
export function getAvailableLabRooms(params) {
  return request({
    url: '/api/lab-rooms/available/page',
    method: 'get',
    params
  })
}

// 获取单个场地信息
export function getLabRoom(id) {
  return request({
    url: `/api/lab-rooms/${id}`,
    method: 'get'
  })
}

// 获取单个场地信息（兼容别名）
export function getLabRoomById(id) {
  return request({
    url: `/api/lab-rooms/${id}`,
    method: 'get'
  })
}

// 新增场地
export function addLabRoom(data) {
  return request({
    url: '/api/lab-rooms',
    method: 'post',
    data
  })
}

// 新增场地（兼容别名）
export function createLabRoom(data) {
  return request({
    url: '/api/lab-rooms',
    method: 'post',
    data
  })
}

// 修改场地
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

// 导出 Excel
export function exportLabRoomExcel(params) {
  return request({
    url: '/api/lab-rooms/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}