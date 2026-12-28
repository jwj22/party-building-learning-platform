import axios from './axios'

/**
 * 获取成员列表（社团长端）
 */
export function getMemberList(params) {
  return axios.post('/api/clubManager/getMemberList', params)
}

/**
 * 移除成员（社团长端）
 */
export function removeMember(clubId, studentId) {
  return axios.post('/api/clubManager/removeMember', { clubId, studentId })
}

/**
 * 导出成员列表（社团长端）
 */
export function exportMemberList(params) {
  return axios.post('/api/clubManager/exportMemberList', params, {
    responseType: 'blob'
  })
}

