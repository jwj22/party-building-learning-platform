import axios from './axios'

/**
 * 获取所有系统配置
 */
export function getSystemConfigs() {
  return axios.post('/api/admin/getSystemConfigs')
}

/**
 * 获取系统配置列表（用于管理页面）
 */
export function getSystemConfigList() {
  return axios.post('/api/admin/getSystemConfigList')
}

/**
 * 保存或更新系统配置
 */
export function saveSystemConfig(configKey, configValue, description) {
  return axios.post('/api/admin/saveSystemConfig', {}, {
    params: {
      configKey,
      configValue,
      description
    }
  })
}

/**
 * 批量保存系统配置
 */
export function batchSaveSystemConfigs(configs) {
  return axios.post('/api/admin/batchSaveSystemConfigs', configs, {
    headers: {
      'Content-Type': 'application/json'
    }
  })
}

/**
 * 删除系统配置
 */
export function deleteSystemConfig(configKey) {
  return axios.post('/api/admin/deleteSystemConfig', {}, {
    params: {
      configKey
    }
  })
}

/**
 * 上传轮播图
 */
export function uploadCarouselImage(file) {
  const formData = new FormData()
  formData.append('file', file)
  
  return axios.post('/api/admin/uploadCarouselImage', formData)
}

/**
 * 获取轮播图配置（学生端）
 */
export function getStudentCarouselImages() {
  return axios.post('/api/student/getCarouselImages')
}

/**
 * 获取轮播图配置（社团长端）
 */
export function getClubManagerCarouselImages() {
  return axios.post('/api/clubManager/getCarouselImages')
}

