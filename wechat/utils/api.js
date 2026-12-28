// utils/api.js
const BASE_URL = 'http://localhost:18007/api';

/**
 * 生成上传接口所需的鉴权头（wx.uploadFile 不会复用 wx.request 的 header）
 */
function authHeader() {
  const token = wx.getStorageSync('token');
  return token ? { Authorization: 'Bearer ' + token } : {};
}

/**
 * 封装微信请求
 */
function request(url, method = 'POST', data = {}) {
  return new Promise((resolve, reject) => {
    const token = wx.getStorageSync('token');
    const header = {
      'content-type': 'application/x-www-form-urlencoded'
    };
    if (token) {
      header['Authorization'] = 'Bearer ' + token;
    }
    wx.request({
      url: `${BASE_URL}${url}`,
      method: method,
      data: data,
      header: header,    // 直接使用 header 变量
      success(res) {
        if (res.statusCode === 200) {
          resolve(res.data);
        } else {
          reject(new Error(`HTTP ${res.statusCode}`));
        }
      },
      fail(err) {
        reject(err);
      }
    });
  });
}

/**
 * 用户登录接口（微信小程序独立接口）
 */
function login(username, password) {
  return request('/wechat/login', 'POST', {
    username,
    password
  });
}

/**
 * 用户注册接口（微信小程序独立接口）
 */
function register(username, password) {
  return request('/wechat/register', 'POST', {
    username,
    password
  });
}

/**
 * GET 请求
 */
function get(url, params = {}) {
  return request(url, 'GET', params);
}

/**
 * POST 请求
 */
function post(url, data = {}) {
  return request(url, 'POST', data);
}

/**
 * 获取轮播图配置
 */
function getCarouselImages() {
  return request('/student/getCarouselImages', 'POST', {});
}

/**
 * 获取板块列表
 */
function getClubList(params) {
  return request('/student/getClubList', 'POST', params);
}

/**
 * 获取活动列表
 */
function getActivityList(params) {
  return request('/student/getActivityList', 'POST', params);
}

/**
 * 获取资讯列表
 */
function getNewsList(params) {
  return request('/student/getNewsList', 'POST', params);
}

/**
 * 获取资讯详情
 */
function getNewsDetail(newsId) {
  return request('/student/getNewsDetail', 'POST', {
    newsId: newsId
  });
}

/**
 * 获取公告列表
 */
function getAnnouncementList(params) {
  return request('/student/getAnnouncementList', 'POST', params);
}

/**
 * 获取公告详情
 */
function getAnnouncementDetail(announcementId) {
  return request('/student/getAnnouncementDetail', 'POST', {
    announcementId: announcementId
  });
}

/**
 * 获取所有板块分类列表
 */
function getAllClubCategories() {
  return request('/student/getAllClubCategories', 'POST', {});
}

/**
 * 申请加入板块
 */
function applyForClub(clubId, studentId) {
  return request('/student/applyForClub', 'POST', {
    clubId,
    studentId
  });
}

/**
 * 获取我的申请列表
 */
function getMyApplications(studentId) {
  return request('/student/getMyApplications', 'POST', {
    studentId
  });
}

/**
 * 获取板块详情
 */
function getClubDetail(clubId) {
  return request('/student/getClubDetail', 'POST', {
    clubId
  });
}

/**
 * 报名参加活动
 */
function applyForActivity(activityId, studentId) {
  return request('/student/applyForActivity', 'POST', {
    activityId,
    studentId
  });
}

/**
 * 检查是否已报名活动
 */
function checkActivityParticipant(activityId, studentId) {
  return request('/student/checkActivityParticipant', 'POST', {
    activityId,
    studentId
  });
}

/**
 * 获取活动详情
 */
function getActivityDetail(activityId) {
  return request('/student/getActivityDetail', 'POST', {
    activityId
  });
}

/**
 * 获取活动报名人数
 */
function getActivityParticipantCount(activityId) {
  return request('/student/getActivityParticipantCount', 'POST', {
    activityId
  });
}

/**
 * 修改密码
 */
function changePassword(userId, oldPassword, newPassword) {
  return request('/changePassword', 'POST', {
    userId,
    oldPassword,
    newPassword
  });
}

/**
 * 获取用户个人信息
 */
function getUserProfile(userId) {
  return request('/getUserProfile', 'POST', {
    userId
  });
}

/**
 * 更新用户个人信息
 */
function updateUserProfile(userId, profileData) {
  return request('/updateUserProfile', 'POST', {
    userId,
    realName: profileData.realName || '',
    studentId: profileData.studentId || '',
    className: profileData.className || '',
    major: profileData.major || '',
    phone: profileData.phone || '',
    email: profileData.email || '',
    avatar: profileData.avatar || '',
    bio: profileData.bio || ''
  });
}

/**
 * 上传头像
 */
function uploadAvatar(userId, filePath) {
  return new Promise(function(resolve, reject) {
    wx.uploadFile({
      url: `${BASE_URL}/uploadAvatar`,
      filePath: filePath,
      name: 'file',
      header: authHeader(),
      formData: {
        userId: userId
      },
      success: function(res) {
        try {
          var data = JSON.parse(res.data);
          resolve(data);
        } catch (e) {
          reject(new Error('解析响应失败'));
        }
      },
      fail: function(err) {
        reject(err);
      }
    });
  });
}

/**
 * 获取学生已加入的板块列表
 */
function getMyClubs(studentId) {
  return request('/student/getMyClubs', 'POST', {
    studentId
  });
}

/**
 * 退出板块
 */
function quitClub(clubId, studentId) {
  return request('/student/quitClub', 'POST', {
    clubId,
    studentId
  });
}

/**
 * 提交板块成立申请
 */
function submitClubEstablishmentApplication(params) {
  return request('/student/submitClubEstablishmentApplication', 'POST', params);
}

/**
 * 上传板块logo
 */
function uploadClubLogo(filePath) {
  return new Promise(function(resolve, reject) {
    wx.uploadFile({
      url: `${BASE_URL}/admin/uploadClubLogo`,
      filePath: filePath,
      name: 'file',
      header: authHeader(),
      formData: {},
      success: function(res) {
        try {
          var data = JSON.parse(res.data);
          resolve(data);
        } catch (e) {
          reject(new Error('解析响应失败'));
        }
      },
      fail: function(err) {
        reject(err);
      }
    });
  });
}

/**
 * 获取论坛帖子列表（学生端）
 */
function getForumPostList(params) {
  return request('/student/getForumPostList', 'POST', params);
}

/**
 * 获取帖子详情（学生端）
 */
function getForumPostDetail(postId, studentId) {
  return request('/student/getForumPostDetail', 'POST', {
    postId: postId,
    studentId: studentId
  });
}

/**
 * 发布帖子（学生端）
 */
function publishForumPost(clubId, studentId, title, content, images, video) {
  return request('/student/publishForumPost', 'POST', {
    clubId: clubId,
    studentId: studentId,
    title: title,
    content: content,
    images: images,
    video: video
  });
}

/**
 * 上传论坛图片（学生端）
 */
function uploadForumImage(filePath) {
  return new Promise(function(resolve, reject) {
    wx.uploadFile({
      url: `${BASE_URL}/student/uploadForumImage`,
      filePath: filePath,
      name: 'file',
      header: authHeader(),
      formData: {},
      success: function(res) {
        try {
          var data = JSON.parse(res.data);
          resolve(data);
        } catch (e) {
          reject(new Error('解析响应失败'));
        }
      },
      fail: function(err) {
        reject(err);
      }
    });
  });
}

/**
 * 上传论坛视频（学生端）
 */
function uploadForumVideo(filePath) {
  return new Promise(function(resolve, reject) {
    wx.uploadFile({
      url: `${BASE_URL}/student/uploadForumVideo`,
      filePath: filePath,
      name: 'file',
      header: authHeader(),
      formData: {},
      success: function(res) {
        try {
          var data = JSON.parse(res.data);
          resolve(data);
        } catch (e) {
          reject(new Error('解析响应失败'));
        }
      },
      fail: function(err) {
        reject(err);
      }
    });
  });
}

/**
 * 回复帖子（学生端）
 */
function replyForumPost(postId, studentId, content) {
  return request('/student/replyForumPost', 'POST', {
    postId: postId,
    studentId: studentId,
    content: content
  });
}

/**
 * 点赞/取消点赞帖子（学生端）
 */
function toggleForumPostLike(postId, studentId) {
  return request('/student/toggleForumPostLike', 'POST', {
    postId: postId,
    studentId: studentId
  });
}

/**
 * 收藏/取消收藏帖子（学生端）
 */
function toggleForumPostFavorite(postId, studentId) {
  return request('/student/toggleForumPostFavorite', 'POST', {
    postId: postId,
    studentId: studentId
  });
}

/**
 * 获取我的评论列表（学生端）
 */
function getMyReplyList(params) {
  return request('/student/getMyReplyList', 'POST', params);
}

/**
 * 删除我的评论（学生端）
 */
function deleteMyReply(replyId, studentId) {
  return request('/student/deleteMyReply', 'POST', {
    replyId: replyId,
    studentId: studentId
  });
}

module.exports = {
  request,
  login,
  register,
  get,
  post,
  getCarouselImages,
  getClubList,
  getActivityList,
  getNewsList,
  getNewsDetail,
  getAnnouncementList,
  getAnnouncementDetail,
  getAllClubCategories,
  applyForClub,
  getMyApplications,
  getClubDetail,
  applyForActivity,
  checkActivityParticipant,
  getActivityDetail,
  getActivityParticipantCount,
  changePassword,
  getUserProfile,
  updateUserProfile,
  uploadAvatar,
  getMyClubs,
  quitClub,
  submitClubEstablishmentApplication,
  uploadClubLogo,
  getForumPostList,
  getForumPostDetail,
  publishForumPost,
  uploadForumImage,
  uploadForumVideo,
  replyForumPost,
  toggleForumPostLike,
  toggleForumPostFavorite,
  getMyReplyList,
  deleteMyReply
};
