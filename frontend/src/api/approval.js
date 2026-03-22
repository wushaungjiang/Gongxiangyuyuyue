import request from '@/utils/request'

// 获取待审批列表
export function getPendingApprovals(params) {
    return request({
        url: '/api/approvals/pending',
        method: 'get',
        params
    })
}

// 审批预约
export function approveReservation(data) {
    return request({
        url: '/api/approvals',
        method: 'post',
        data
    })
}

// 批量审批
export function batchApprove(data) {
    return request({
        url: '/api/approvals/batch',
        method: 'post',
        data
    })
}

// 获取我的审批记录
export function getMyApprovals(params) {
    return request({
        url: '/api/approvals/my',
        method: 'get',
        params
    })
}

// 获取审批记录
export function getApprovalRecords(reservationId) {
    return request({
        url: `/api/approvals/records/${reservationId}`,
        method: 'get'
    })
}


// 获取预约详情
export function getReservationById(id) {
    return request({
        url: `/api/reservations/${id}`,
        method: 'get'
    })
}
