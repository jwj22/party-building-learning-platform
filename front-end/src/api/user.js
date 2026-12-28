import axios from './axios'

/**
 * 用户登录API
 */
export function login(username, password, role) {
  return axios.post('/api/login', {}, {
    params: {
      username,
      password,
      role
    }
  })
}

/**
 * 用户注册API
 */
export function register(username, password) {
  return axios.post('/api/register', {}, {
    params: {
      username,
      password
    }
  })
}

/**
 * 修改密码API
 */
export function changePassword(userId, oldPassword, newPassword) {
  return axios.post('/api/changePassword', {}, {
    params: {
      userId,
      oldPassword,
      newPassword
    }
  })
}

/**
 * 获取用户个人信息API
 */
export function getUserProfile(userId) {
  return axios.post('/api/getUserProfile', {}, {
    params: {
      userId
    }
  })
}

/**
 * 上传头像API
 */
export function uploadAvatar(userId, file) {
  const formData = new FormData()
  formData.append('userId', userId)
  formData.append('file', file)
  
  return axios.post('/api/uploadAvatar', formData)
}

/**
 * 更新用户个人信息API
 */
export function updateUserProfile(userId, profileData) {
  return axios.post('/api/updateUserProfile', {}, {
    params: {
      userId,
      realName: profileData.realName || '',
      studentId: profileData.studentId || '',
      className: profileData.className || '',
      major: profileData.major || '',
      phone: profileData.phone || '',
      email: profileData.email || '',
      avatar: profileData.avatar || '',
      bio: profileData.bio || ''
    }
  })
}

/**
 * 管理端：分页查询用户列表
 */
export function getUserList(params) {
  return axios.post('/api/admin/getUserList', {}, {
    params
  })
}

/**
 * 管理端：添加用户
 */
export function addUser(userData) {
  return axios.post('/api/admin/addUser', {}, {
    params: userData
  })
}

/**
 * 管理端：编辑用户
 */
export function updateUser(userData) {
  return axios.post('/api/admin/updateUser', {}, {
    params: userData
  })
}

/**
 * 管理端：删除用户
 */
export function deleteUser(userId) {
  return axios.post('/api/admin/deleteUser', {}, {
    params: {
      userId
    }
  })
}

/**
 * 管理端：禁用/启用用户
 */
export function updateUserDisabledStatus(userId, isDisabled) {
  return axios.post('/api/admin/updateUserDisabledStatus', {}, {
    params: {
      userId,
      isDisabled
    }
  })
}

/**
 * 导出用户列表为Excel
 */
export function exportUserList(params) {
  return axios.post('/api/admin/exportUserList', {}, {
    params,
    responseType: 'blob'
  })
}

/**
 * 获取测试账号（每个身份一个）
 */
export function getTestAccounts() {
  return axios.post('/api/getTestAccounts')
}

