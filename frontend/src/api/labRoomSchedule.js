import request from '@/utils/request'

// 获取场地开放时间列表
export const getLabRoomSchedules = (labRoomId) => {
  return request({
    url: '/api/lab-room-schedules/list',
    method: 'get',
    params: { labRoomId }
  })
}

// 创建开放时间
export const createLabRoomSchedule = (data) => {
  return request({
    url: '/api/lab-room-schedules',
    method: 'post',
    data
  })
}

// 更新开放时间
export const updateLabRoomSchedule = (id, data) => {
  return request({
    url: `/api/lab-room-schedules/${id}`,
    method: 'put',
    data
  })
}

// 删除开放时间
export const deleteLabRoomSchedule = (id) => {
  return request({
    url: `/api/lab-room-schedules/${id}`,
    method: 'delete'
  })
}

// 批量设置开放时间
export const batchCreateSchedules = (data) => {
  return request({
    url: '/api/lab-room-schedules/batch',
    method: 'post',
    data
  })
}

// 获取场地可用时间段
export const getAvailableTimeSlots = (labRoomId, date) => {
  return request({
    url: '/api/lab-room-schedules/available-slots',
    method: 'get',
    params: { labRoomId, date }
  })
}