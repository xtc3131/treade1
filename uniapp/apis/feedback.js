/**
 * 反馈相关API
 */
import request from '@/utils/request.js'

/**
 * 提交反馈
 * @param {object} params - { type: Integer, content: String, images?: String }
 * @param {object} callbacks - { onSuccess, onError }
 * @returns {Promise}
 */
export function submitFeedback(params, callbacks = {}) {
  return request.post('/feedback/submit', params, callbacks)
}

/**
 * 获取我的反馈列表
 * @param {object} callbacks - { onSuccess, onError }
 * @returns {Promise}
 */
export function getMyFeedbackList(callbacks = {}) {
  return request.get('/feedback/my', null, callbacks)
}

/**
 * 获取反馈详情
 * @param {Long} id - 反馈ID
 * @param {object} callbacks - { onSuccess, onError }
 * @returns {Promise}
 */
export function getFeedbackDetail(id, callbacks = {}) {
  return request.get(`/feedback/detail/${id}`, null, callbacks)
}
