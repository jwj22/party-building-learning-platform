import axios from './axios'

/**
 * 获取公告列表（管理员端）
 */
export function getAdminAnnouncementList(params) {
  return axios.post('/api/admin/getAnnouncementList', params, {
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded'
    }
  })
}

/**
 * 获取公告详情（管理员端）
 */
export function getAdminAnnouncementDetail(announcementId) {
  return axios.post('/api/admin/getAnnouncementDetail', { announcementId }, {
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded'
    }
  })
}

/**
 * 新增公告（管理员端）
 */
export function addAdminAnnouncement(announcementData) {
  return axios.post('/api/admin/addAnnouncement', announcementData, {
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded'
    }
  })
}

/**
 * 编辑公告（管理员端）
 */
export function updateAdminAnnouncement(announcementData) {
  return axios.post('/api/admin/updateAnnouncement', announcementData, {
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded'
    }
  })
}

/**
 * 删除公告（管理员端）
 */
export function deleteAdminAnnouncement(announcementId) {
  return axios.post('/api/admin/deleteAnnouncement', { announcementId }, {
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded'
    }
  })
}

/**
 * 发布公告（管理员端）
 */
export function publishAdminAnnouncement(announcementId) {
  return axios.post('/api/admin/publishAnnouncement', { announcementId }, {
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded'
    }
  })
}

/**
 * 导出公告列表（管理员端）
 */
export function exportAdminAnnouncementList(params) {
  return axios.post('/api/admin/exportAnnouncementList', params, {
    responseType: 'blob',
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded'
    }
  })
}

/**
 * 上传公告图片（管理员端）
 */
export function uploadAdminAnnouncementImage(file) {
  const formData = new FormData()
  formData.append('file', file)
  return axios.post('/api/admin/uploadAnnouncementImage', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 获取公告列表（学生端）
 */
export function getStudentAnnouncementList(params) {
  return axios.post('/api/student/getAnnouncementList', params, {
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded'
    }
  })
}

/**
 * 获取公告详情（学生端）
 */
export function getStudentAnnouncementDetail(announcementId) {
  return axios.post('/api/student/getAnnouncementDetail', { announcementId }, {
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded'
    }
  })
}

