import request from '@/utils/request'

// 获取设备维护记录列表
export const getMaintenanceList = (params) => {
  return request({
    url: '/api/equipment-maintenance/list',
    method: 'get',
    params
  })
}

// 创建维护记录
export const createMaintenance = (data) => {
  return request({
    url: '/api/equipment-maintenance',
    method: 'post',
    data
  })
}

// 更新维护记录
export const updateMaintenance = (id, data) => {
  return request({
    url: `/api/equipment-maintenance/${id}`,
    method: 'put',
    data
  })
}

// 删除维护记录
export const deleteMaintenance = (id) => {
  return request({
    url: `/api/equipment-maintenance/${id}`,
    method: 'delete'
  })
}

// 完成维护
export const completeMaintenance = (id, data) => {
  return request({
    url: `/api/equipment-maintenance/${id}/complete`,
    method: 'put',
    data
  })
}

// 获取待维护设备列表
export const getPendingMaintenance = () => {
  return request({
    url: '/api/equipment-maintenance/pending',
    method: 'get'
  })
}

// 获取设备维护历史
export const getMaintenanceHistory = (equipmentId) => {
  return request({
    url: `/equipment-maintenance/history/${equipmentId}`,
    method: 'get'
  })
}

// 提交设备报修
export const submitRepairRequest = (data) => {
  return request({
    url: '/equipment-maintenance/repair',
    method: 'post',
    data
  })
}

// 获取报修列表
export const getRepairList = (params) => {
  return request({
    url: '/equipment-maintenance/repair-list',
    method: 'get',
    params
  })
}

// 处理报修
export const handleRepair = (id, data) => {
  return request({
    url: `/equipment-maintenance/repair/${id}/handle`,
    method: 'put',
    data
  })
}