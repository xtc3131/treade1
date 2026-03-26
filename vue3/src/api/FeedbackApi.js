import request from "@/utils/request";

/**
 * 提交反馈
 * @param {object} params - { type: number, content: string, images: string[] }
 * @param {object} callbacks - { onSuccess, onError }
 * @returns {Promise}
 */
export function submitFeedback(params, callbacks = {}) {
  return request.post('/feedback/submit', params, callbacks);
}

/**
 * 获取我的反馈列表
 * @param {object} callbacks - { onSuccess, onError }
 * @returns {Promise}
 */
export function getMyFeedbackList(callbacks = {}) {
  return request.get('/feedback/my', null, callbacks);
}

/**
 * 获取反馈详情
 * @param {number} id - 反馈ID
 * @param {object} callbacks - { onSuccess, onError }
 * @returns {Promise}
 */
export function getFeedbackDetail(id, callbacks = {}) {
  return request.get(`/feedback/detail/${id}`, null, callbacks);
}

/**
 * 分页查询反馈（管理端）
 * @param {object} params - { current, size, type, status }
 * @param {object} callbacks - { onSuccess, onError }
 * @returns {Promise}
 */
export function getFeedbackPage(params, callbacks = {}) {
  return request.get('/feedback/page', params, callbacks);
}

/**
 * 回复反馈
 * @param {object} params - { id: number, reply: string }
 * @param {object} callbacks - { onSuccess, onError }
 * @returns {Promise}
 */
export function replyFeedback(params, callbacks = {}) {
  return request.put('/feedback/reply', params, callbacks);
}
