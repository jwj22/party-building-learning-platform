import axios from './axios'

/**
 * 获取社团分类列表（分页）
 */
export function getClubCategoryList(params) {
  return axios.post('/api/admin/getClubCategoryList', params)
}

/**
 * 新增社团分类
 */
export function addClubCategory(categoryData) {
  return axios.post('/api/admin/addClubCategory', categoryData)
}

/**
 * 编辑社团分类
 */
export function updateClubCategory(categoryData) {
  return axios.post('/api/admin/updateClubCategory', categoryData)
}

/**
 * 删除社团分类
 */
export function deleteClubCategory(categoryId) {
  return axios.post('/api/admin/deleteClubCategory', { categoryId })
}

/**
 * 导出社团分类列表为Excel
 */
export function exportClubCategoryList(params) {
  return axios.post('/api/admin/exportClubCategoryList', params, {
    responseType: 'blob'
  })
}

