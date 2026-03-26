/**
 * 公告相关API
 */
import request from '@/utils/request.js'

/**
 * 获取已发布公告列表
 * @param {object} callbacks - { onSuccess, onError }
 * @returns {Promise}
 */
export function getNoticeList(callbacks = {}) {
  return request.get('/notice/list', null, callbacks)
}

/**
 * 获取公告详情
 * @param {Long} id - 公告ID
 * @param {object} callbacks - { onSuccess, onError }
 * @returns {Promise}
 */
export function getNoticeDetail(id, callbacks = {}) {
  return request.get(`/notice/detail/${id}`, null, callbacks)
}
