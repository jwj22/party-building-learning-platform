import request from './axios'

/**
 * 获取学习统计数据
 * @param {Object} params 查询参数
 * @param {string} params.startDate 开始日期 yyyy-MM-dd
 * @param {string} params.endDate 结束日期 yyyy-MM-dd
 * @param {number} params.bankId 题库ID（可选）
 * @param {number} params.userId 学生ID（可选）
 * @param {number} params.pageNum 当前页码
 * @param {number} params.pageSize 每页条数
 */
export function getLearningStatistics(params) {
  return request.post('/api/admin/learningStatistics', params, {
    headers: { 'Content-Type': 'application/json' }
  })
}