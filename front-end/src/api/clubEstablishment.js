import axios from './axios'

/**
 * 提交社团成立申请
 */
export function submitClubEstablishmentApplication(params) {
  return axios.post('/api/student/submitClubEstablishmentApplication', params)
}

/**
 * 获取学生的社团成立申请列表
 */
export function getMyClubEstablishmentApplications(studentId) {
  return axios.post('/api/student/getMyClubEstablishmentApplications', { studentId })
}

/**
 * 获取所有社团分类列表
 */
export function getAllClubCategories() {
  return axios.post('/api/student/getAllClubCategories')
}

/**
 * 管理端：获取社团成立申请列表
 */
export function getAdminClubEstablishmentApplicationList(params) {
  return axios.post('/api/admin/getClubEstablishmentApplicationList', params)
}

/**
 * 管理端：获取社团成立申请详情
 */
export function getAdminClubEstablishmentApplicationDetail(applicationId) {
  return axios.post('/api/admin/getClubEstablishmentApplicationDetail', { applicationId })
}

/**
 * 管理端：审核通过
 */
export function approveClubEstablishmentApplication(applicationId, reviewerId) {
  return axios.post('/api/admin/approveClubEstablishmentApplication', { applicationId, reviewerId })
}

/**
 * 管理端：审核拒绝
 */
export function rejectClubEstablishmentApplication(applicationId, reviewerId, rejectReason) {
  return axios.post('/api/admin/rejectClubEstablishmentApplication', { applicationId, reviewerId, rejectReason })
}

/**
 * 管理端：导出Excel
 */
export function exportClubEstablishmentApplicationList(params) {
  return axios.post('/api/admin/exportClubEstablishmentApplicationList', {}, {
    params,
    responseType: 'blob'
  })
}

