import axios from './axios'

/**
 * 获取资讯列表（管理员端）
 */
export function getAdminNewsList(params) {
  return axios.post('/api/admin/getNewsList', params, {
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded'
    }
  })
}

/**
 * 获取资讯详情（管理员端）
 */
export function getAdminNewsDetail(newsId) {
  return axios.post('/api/admin/getNewsDetail', { newsId }, {
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded'
    }
  })
}

/**
 * 新增资讯（管理员端）
 */
export function addAdminNews(newsData) {
  return axios.post('/api/admin/addNews', newsData, {
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded'
    }
  })
}

/**
 * 编辑资讯（管理员端）
 */
export function updateAdminNews(newsData) {
  return axios.post('/api/admin/updateNews', newsData, {
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded'
    }
  })
}

/**
 * 删除资讯（管理员端）
 */
export function deleteAdminNews(newsId) {
  return axios.post('/api/admin/deleteNews', { newsId }, {
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded'
    }
  })
}

/**
 * 上传封面图片（管理员端）
 */
export function uploadAdminNewsCoverImage(file) {
  const formData = new FormData()
  formData.append('file', file)
  return axios.post('/api/admin/uploadNewsCoverImage', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 发布资讯（管理员端）
 */
export function publishAdminNews(newsId) {
  return axios.post('/api/admin/publishNews', { newsId }, {
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded'
    }
  })
}

/**
 * 导出资讯列表（管理员端）
 */
export function exportAdminNewsList(params) {
  return axios.post('/api/admin/exportNewsList', params, {
    responseType: 'blob',
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded'
    }
  })
}

/**
 * 获取所有用户列表（用于选择发布人）
 */
export function getAllUsers() {
  return axios.post('/api/admin/getAllUsers', {}, {
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded'
    }
  })
}

/**
 * 获取资讯列表（学生端）
 */
export function getStudentNewsList(params) {
  return axios.post('/api/student/getNewsList', params, {
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded'
    }
  })
}

/**
 * 获取资讯详情（学生端）
 */
export function getStudentNewsDetail(newsId) {
  return axios.post('/api/student/getNewsDetail', { newsId }, {
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded'
    }
  })
}

/**
 * 获取资讯列表（社团长端）
 */
export function getClubManagerNewsList(params) {
  return axios.post('/api/clubManager/getNewsList', params, {
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded'
    }
  })
}

/**
 * 获取资讯详情（社团长端）
 */
export function getClubManagerNewsDetail(newsId, publisherId) {
  return axios.post('/api/clubManager/getNewsDetail', { newsId, publisherId }, {
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded'
    }
  })
}

/**
 * 新增资讯（社团长端）
 */
export function addClubManagerNews(newsData) {
  return axios.post('/api/clubManager/addNews', newsData, {
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded'
    }
  })
}

/**
 * 编辑资讯（社团长端）
 */
export function updateClubManagerNews(newsData) {
  return axios.post('/api/clubManager/updateNews', newsData, {
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded'
    }
  })
}

/**
 * 删除资讯（社团长端）
 */
export function deleteClubManagerNews(newsId, publisherId) {
  return axios.post('/api/clubManager/deleteNews', { newsId, publisherId }, {
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded'
    }
  })
}

/**
 * 上传封面图片（社团长端）
 */
export function uploadClubManagerNewsCoverImage(file) {
  const formData = new FormData()
  formData.append('file', file)
  return axios.post('/api/clubManager/uploadNewsCoverImage', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 发布资讯（社团长端）
 */
export function publishClubManagerNews(newsId, publisherId) {
  return axios.post('/api/clubManager/publishNews', { newsId, publisherId }, {
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded'
    }
  })
}

/**
 * 导出资讯列表（社团长端）
 */
export function exportClubManagerNewsList(params) {
  return axios.post('/api/clubManager/exportNewsList', params, {
    responseType: 'blob',
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded'
    }
  })
}

