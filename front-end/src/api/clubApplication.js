import axios from './axios'

/**
 * 获取社团申请列表
 */
export function getClubApplicationList(params) {
  return axios.post('/api/admin/getClubApplicationList', params)
}

/**
 * 审批通过
 */
export function approveClubApplication(applicationId, reviewerId) {
  return axios.post('/api/admin/approveClubApplication', { applicationId, reviewerId })
}

/**
 * 审批拒绝
 */
export function rejectClubApplication(applicationId, reviewerId, rejectReason) {
  return axios.post('/api/admin/rejectClubApplication', { applicationId, reviewerId, rejectReason })
}

/**
 * 社团长端：获取申请列表
 */
export function getClubManagerApplicationList(params) {
  return axios.post('/api/clubManager/getClubApplicationList', params)
}

/**
 * 社团长端：审批通过
 */
export function approveClubManagerApplication(applicationId, reviewerId) {
  return axios.post('/api/clubManager/approveClubApplication', { applicationId, reviewerId })
}

/**
 * 社团长端：审批拒绝
 */
export function rejectClubManagerApplication(applicationId, reviewerId) {
  return axios.post('/api/clubManager/rejectClubApplication', { applicationId, reviewerId })
}

