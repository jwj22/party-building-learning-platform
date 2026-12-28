import axios from './axios'

/**
 * 获取活动列表
 */
export function getActivityList(params) {
  return axios.post('/api/clubManager/getActivityList', params)
}

/**
 * 新增活动
 */
export function addActivity(activityData) {
  return axios.post('/api/clubManager/addActivity', activityData)
}

/**
 * 编辑活动
 */
export function updateActivity(activityData) {
  return axios.post('/api/clubManager/updateActivity', activityData)
}

/**
 * 删除活动
 */
export function deleteActivity(activityId) {
  return axios.post('/api/clubManager/deleteActivity', { activityId })
}

/**
 * 获取活动详情
 */
export function getActivityDetail(activityId) {
  return axios.post('/api/clubManager/getActivityDetail', { activityId })
}

/**
 * 上传活动海报
 */
export function uploadActivityPoster(file) {
  const formData = new FormData()
  formData.append('file', file)
  return axios.post('/api/clubManager/uploadActivityPoster', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 提交审核
 */
export function submitActivity(activityId) {
  return axios.post('/api/clubManager/submitActivity', { activityId })
}

/**
 * 取消活动
 */
export function cancelActivity(activityId) {
  return axios.post('/api/clubManager/cancelActivity', { activityId })
}

/**
 * 导出活动列表
 */
export function exportActivityList(params) {
  return axios.post('/api/clubManager/exportActivityList', params, {
    responseType: 'blob'
  })
}

/**
 * ==================== 管理员端活动管理API ====================
 */

/**
 * 获取活动列表（管理员端）
 */
export function getAdminActivityList(params) {
  return axios.post('/api/admin/getActivityList', params)
}

/**
 * 新增活动（管理员端）
 */
export function addAdminActivity(activityData) {
  return axios.post('/api/admin/addActivity', activityData)
}

/**
 * 编辑活动（管理员端）
 */
export function updateAdminActivity(activityData) {
  return axios.post('/api/admin/updateActivity', activityData)
}

/**
 * 删除活动（管理员端）
 */
export function deleteAdminActivity(activityId) {
  return axios.post('/api/admin/deleteActivity', { activityId })
}

/**
 * 获取活动详情（管理员端）
 */
export function getAdminActivityDetail(activityId) {
  return axios.post('/api/admin/getActivityDetail', { activityId })
}

/**
 * 上传活动海报（管理员端）
 */
export function uploadAdminActivityPoster(file) {
  const formData = new FormData()
  formData.append('file', file)
  return axios.post('/api/admin/uploadActivityPoster', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 导出活动列表（管理员端）
 */
export function exportAdminActivityList(params) {
  return axios.post('/api/admin/exportActivityList', params, {
    responseType: 'blob'
  })
}

/**
 * 审核通过活动（管理员端）
 */
export function approveAdminActivity(activityId, reviewerId) {
  return axios.post('/api/admin/approveActivity', { activityId, reviewerId })
}

/**
 * 审核拒绝活动（管理员端）
 */
export function rejectAdminActivity(activityId, reviewerId, rejectReason) {
  return axios.post('/api/admin/rejectActivity', { activityId, reviewerId, rejectReason })
}

/**
 * ==================== 学生端活动API ====================
 */

/**
 * 获取活动列表（学生端）
 */
export function getStudentActivityList(params) {
  return axios.post('/api/student/getActivityList', params)
}

/**
 * 获取活动详情（学生端）
 */
export function getStudentActivityDetail(activityId) {
  return axios.post('/api/student/getActivityDetail', { activityId })
}

/**
 * 报名参加活动（学生端）
 */
export function applyForActivity(activityId, studentId) {
  return axios.post('/api/student/applyForActivity', { activityId, studentId })
}

/**
 * 检查是否已报名活动（学生端）
 */
export function checkActivityParticipant(activityId, studentId) {
  return axios.post('/api/student/checkActivityParticipant', { activityId, studentId })
}

/**
 * 获取活动报名人数（学生端）
 */
export function getActivityParticipantCount(activityId) {
  return axios.post('/api/student/getActivityParticipantCount', { activityId })
}

