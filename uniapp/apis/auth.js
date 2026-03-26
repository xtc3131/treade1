import request from '@/utils/request.js'

/**
 * 提交校园认证申请
 * @param {object} params - { studentNo, realName, college, grade, identityType }
 * @param {object} config - 回调配置
 * @returns {Promise}
 */
export function submitAuth(params, config = {}) {
  return request.post('/auth/submit', params, config)
}

/**
 * 获取当前用户认证状态
 * @param {object} config - 回调配置
 * @returns {Promise}
 */
export function getAuthStatus(config = {}) {
  return request.get('/auth/status', null, config)
}
