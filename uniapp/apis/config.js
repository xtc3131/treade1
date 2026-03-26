import request from '@/utils/request.js'

/**
 * 获取所有系统配置列表
 * @param {object} callbacks - 回调函数 { onSuccess, onError }
 * @returns {Promise}
 */
export function getAllConfigs(callbacks = {}) {
  return request.get('/config/list', null, callbacks)
}

/**
 * 根据配置键获取配置
 * @param {string} key - 配置键
 * @param {object} callbacks - 回调函数 { onSuccess, onError }
 * @returns {Promise}
 */
export function getConfigByKey(key, callbacks = {}) {
  return request.get(`/config/${key}`, null, callbacks)
}
