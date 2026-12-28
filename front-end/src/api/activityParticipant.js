import axios from './axios'

/**
 * 社团长端：获取活动报名列表
 */
export function getClubManagerActivityParticipantList(params) {
  return axios.post('/api/clubManager/getActivityParticipantList', params)
}

/**
 * 社团长端：审批通过
 */
export function approveClubManagerActivityParticipant(participantId, reviewerId) {
  return axios.post('/api/clubManager/approveActivityParticipant', { participantId, reviewerId })
}

/**
 * 社团长端：审批拒绝
 */
export function rejectClubManagerActivityParticipant(participantId, reviewerId) {
  return axios.post('/api/clubManager/rejectActivityParticipant', { participantId, reviewerId })
}

/**
 * 管理员端：获取活动报名列表
 */
export function getAdminActivityParticipantList(params) {
  return axios.post('/api/admin/getActivityParticipantList', params)
}

/**
 * 管理员端：审批通过
 */
export function approveAdminActivityParticipant(participantId, reviewerId) {
  return axios.post('/api/admin/approveActivityParticipant', { participantId, reviewerId })
}

/**
 * 管理员端：审批拒绝
 */
export function rejectAdminActivityParticipant(participantId, reviewerId) {
  return axios.post('/api/admin/rejectActivityParticipant', { participantId, reviewerId })
}

/**
 * ==================== 学生端活动申请API ====================
 */

/**
 * 获取学生的活动申请记录
 */
export function getMyActivityParticipantList(studentId) {
  return axios.post('/api/student/getMyActivityParticipantList', { studentId })
}

