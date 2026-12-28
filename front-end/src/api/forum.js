import axios from './axios'

/**
 * 获取论坛帖子列表（学生端）
 */
export function getForumPostList(params) {
  return axios.post('/api/student/getForumPostList', params)
}

/**
 * 获取帖子详情（学生端）
 */
export function getForumPostDetail(postId, studentId) {
  return axios.post('/api/student/getForumPostDetail', { postId, studentId })
}

/**
 * 发布帖子（学生端）
 */
export function publishForumPost(clubId, studentId, title, content, images, video) {
  return axios.post('/api/student/publishForumPost', { clubId, studentId, title, content, images, video })
}

/**
 * 上传论坛图片（学生端）
 */
export function uploadForumImage(file) {
  const formData = new FormData()
  formData.append('file', file)
  return axios.post('/api/student/uploadForumImage', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 上传论坛视频（学生端）
 */
export function uploadForumVideo(file) {
  const formData = new FormData()
  formData.append('file', file)
  return axios.post('/api/student/uploadForumVideo', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 回复帖子（学生端）
 */
export function replyForumPost(postId, studentId, content) {
  return axios.post('/api/student/replyForumPost', { postId, studentId, content })
}

/**
 * 点赞/取消点赞帖子（学生端）
 */
export function toggleForumPostLike(postId, studentId) {
  return axios.post('/api/student/toggleForumPostLike', { postId, studentId })
}

/**
 * 收藏/取消收藏帖子（学生端）
 */
export function toggleForumPostFavorite(postId, studentId) {
  return axios.post('/api/student/toggleForumPostFavorite', { postId, studentId })
}

/**
 * 获取论坛帖子列表（管理员端）
 */
export function getAdminForumPostList(params) {
  return axios.post('/api/admin/getForumPostList', params)
}

/**
 * 获取帖子详情（管理员端）
 */
export function getAdminForumPostDetail(postId) {
  return axios.post('/api/admin/getForumPostDetail', { postId })
}

/**
 * 新增帖子（管理员端）
 */
export function addAdminForumPost(clubId, studentId, title, content, isTop, isEssence, images, video) {
  return axios.post('/api/admin/addForumPost', { clubId, studentId, title, content, isTop, isEssence, images, video })
}

/**
 * 编辑帖子（管理员端）
 */
export function updateAdminForumPost(postId, title, content, isTop, isEssence, images, video) {
  return axios.post('/api/admin/updateForumPost', { postId, title, content, isTop, isEssence, images, video })
}

/**
 * 删除帖子（管理员端）
 */
export function deleteAdminForumPost(postId) {
  return axios.post('/api/admin/deleteForumPost', { postId })
}

/**
 * 上传论坛图片（管理员端）
 */
export function uploadAdminForumImage(file) {
  const formData = new FormData()
  formData.append('file', file)
  return axios.post('/api/admin/uploadForumImage', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 上传论坛视频（管理员端）
 */
export function uploadAdminForumVideo(file) {
  const formData = new FormData()
  formData.append('file', file)
  return axios.post('/api/admin/uploadForumVideo', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * ==================== 社团长端API ====================
 */

/**
 * 获取论坛帖子列表（社团长端）
 */
export function getClubManagerForumPostList(params) {
  return axios.post('/api/clubManager/getForumPostList', params)
}

/**
 * 获取帖子详情（社团长端）
 */
export function getClubManagerForumPostDetail(postId, presidentId) {
  return axios.post('/api/clubManager/getForumPostDetail', { postId, presidentId })
}

/**
 * 删除帖子（社团长端）
 */
export function deleteClubManagerForumPost(postId, presidentId) {
  return axios.post('/api/clubManager/deleteForumPost', { postId, presidentId })
}

/**
 * 置顶/取消置顶帖子（社团长端）
 */
export function toggleClubManagerForumPostTop(postId, presidentId) {
  return axios.post('/api/clubManager/toggleForumPostTop', { postId, presidentId })
}

/**
 * 设置/取消精华帖子（社团长端）
 */
export function toggleClubManagerForumPostEssence(postId, presidentId) {
  return axios.post('/api/clubManager/toggleForumPostEssence', { postId, presidentId })
}

/**
 * ==================== 管理员端评论管理API ====================
 */

/**
 * 获取评论列表（管理员端）
 */
export function getAdminForumReplyList(params) {
  return axios.post('/api/admin/getForumReplyList', params)
}

/**
 * 获取评论详情（管理员端）
 */
export function getAdminForumReplyDetail(replyId) {
  return axios.post('/api/admin/getForumReplyDetail', { replyId })
}

/**
 * 新增评论（管理员端）
 */
export function addAdminForumReply(postId, studentId, content) {
  return axios.post('/api/admin/addForumReply', { postId, studentId, content })
}

/**
 * 编辑评论（管理员端）
 */
export function updateAdminForumReply(replyId, content) {
  return axios.post('/api/admin/updateForumReply', { replyId, content })
}

/**
 * 删除评论（管理员端）
 */
export function deleteAdminForumReply(replyId) {
  return axios.post('/api/admin/deleteForumReply', { replyId })
}

/**
 * 导出评论列表（管理员端）
 */
export function exportAdminForumReplyList(params) {
  return axios.post('/api/admin/exportForumReplyList', {}, {
    params,
    responseType: 'blob'
  })
}

/**
 * ==================== 学生端我的评论API ====================
 */

/**
 * 获取我的评论列表（学生端）
 */
export function getMyReplyList(params) {
  return axios.post('/api/student/getMyReplyList', params)
}

/**
 * 删除我的评论（学生端）
 */
export function deleteMyReply(replyId, studentId) {
  return axios.post('/api/student/deleteMyReply', { replyId, studentId })
}

