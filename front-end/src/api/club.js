import axios from './axios'

/**
 * 获取社团列表
 */
export function getClubList(params) {
  return axios.post('/api/admin/getClubList', params)
}

/**
 * 新增社团
 */
export function addClub(clubData) {
  return axios.post('/api/admin/addClub', clubData)
}

/**
 * 编辑社团
 */
export function updateClub(clubData) {
  return axios.post('/api/admin/updateClub', clubData)
}

/**
 * 更新社团状态
 */
export function updateClubStatus(clubId, status) {
  return axios.post('/api/admin/updateClubStatus', { clubId, status })
}

/**
 * 删除社团
 */
export function deleteClub(clubId) {
  return axios.post('/api/admin/deleteClub', { clubId })
}

/**
 * 获取社团详情
 */
export function getClubDetail(clubId) {
  return axios.post('/api/admin/getClubDetail', { clubId })
}

/**
 * 上传社团logo
 */
export function uploadClubLogo(file) {
  const formData = new FormData()
  formData.append('file', file)
  return axios.post('/api/admin/uploadClubLogo', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 导出社团列表
 */
export function exportClubList(params) {
  return axios.post('/api/admin/exportClubList', params, {
    responseType: 'blob'
  })
}

/**
 * ==================== 社团长端API ====================
 */

/**
 * 获取我成立的社团列表
 */
export function getMyClubs(params) {
  return axios.post('/api/clubManager/getMyClubs', params)
}

/**
 * 获取社团详情（社团长端）
 */
export function getClubManagerClubDetail(clubId) {
  return axios.post('/api/clubManager/getClubDetail', { clubId })
}

