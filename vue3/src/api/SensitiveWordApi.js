import request from "@/utils/request";

/**
 * 分页查询敏感词
 * @param {object} params - { current, size, keyword }
 * @param {object} callbacks - { onSuccess, onError }
 * @returns {Promise}
 */
export function getSensitiveWordPage(params, callbacks = {}) {
  return request.get('/sensitive-word/page', params, callbacks);
}

/**
 * 获取所有敏感词列表
 * @param {object} callbacks - { onSuccess, onError }
 * @returns {Promise}
 */
export function getAllSensitiveWords(callbacks = {}) {
  return request.get('/sensitive-word/list', null, callbacks);
}

/**
 * 添加敏感词
 * @param {object} params - { word }
 * @param {object} callbacks - { onSuccess, onError }
 * @returns {Promise}
 */
export function addSensitiveWord(params, callbacks = {}) {
  return request.post('/sensitive-word', params, callbacks);
}

/**
 * 批量添加敏感词
 * @param {object} params - { words: [] }
 * @param {object} callbacks - { onSuccess, onError }
 * @returns {Promise}
 */
export function batchAddSensitiveWords(params, callbacks = {}) {
  return request.post('/sensitive-word/batch', params, callbacks);
}

/**
 * 删除敏感词
 * @param {number} id - 敏感词ID
 * @param {object} callbacks - { onSuccess, onError }
 * @returns {Promise}
 */
export function deleteSensitiveWord(id, callbacks = {}) {
  return request.delete(`/sensitive-word/${id}`, callbacks);
}

/**
 * 批量删除敏感词
 * @param {array} ids - 敏感词ID数组
 * @param {object} callbacks - { onSuccess, onError }
 * @returns {Promise}
 */
export function batchDeleteSensitiveWords(ids, callbacks = {}) {
  return request.delete('/sensitive-word/batch', { data: ids, ...callbacks });
}
