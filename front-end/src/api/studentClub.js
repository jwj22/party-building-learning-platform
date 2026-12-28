import axios from './axios'

/**
 * 获取社团列表（仅展示正常状态的社团）
 */
export function getClubList(params) {
  return axios.post('/api/student/getClubList', params)
}

/**
 * 获取社团详情
 */
export function getClubDetail(clubId) {
  return axios.post('/api/student/getClubDetail', { clubId })
}

/**
 * 提交社团申请
 */
export function applyForClub(clubId, studentId) {
  return axios.post('/api/student/applyForClub', { clubId, studentId })
}

/**
 * 获取学生的申请列表
 */
export function getMyApplications(studentId) {
  return axios.post('/api/student/getMyApplications', { studentId })
}

/**
 * 获取学生已加入的社团列表
 */
export function getMyClubs(studentId) {
  return axios.post('/api/student/getMyClubs', { studentId })
}

/**
 * 退出社团
 */
export function quitClub(clubId, studentId) {
  return axios.post('/api/student/quitClub', { clubId, studentId })
}

