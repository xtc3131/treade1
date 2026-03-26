import request from "@/utils/request";

/**
 * @description 获取已发布公告列表（前台）
 * @param {object} [callbacks={}] - 回调函数对象
 * @returns {Promise}
 */
export function getPublishedNoticeList(callbacks = {}) {
  return request.get('/notice/list', null, callbacks);
}

/**
 * @description 获取公告详情
 * @param {number} id - 公告ID
 * @param {object} [callbacks={}] - 回调函数对象
 * @returns {Promise}
 */
export function getNoticeDetail(id, callbacks = {}) {
  return request.get(`/notice/detail/${id}`, null, callbacks);
}

/**
 * @description 分页查询公告（管理端）
 * @param {object} params - 查询参数
 * @param {number} params.current - 当前页码
 * @param {number} params.size - 每页大小
 * @param {string} [params.title] - 标题
 * @param {number} [params.status] - 状态
 * @param {object} [callbacks={}] - 回调函数对象
 * @returns {Promise}
 */
export function getNoticePage(params, callbacks = {}) {
  return request.get('/notice/page', params, callbacks);
}

/**
 * @description 新增公告
 * @param {object} data - 公告数据
 * @param {string} data.title - 标题
 * @param {string} data.content - 内容
 * @param {object} [callbacks={}] - 回调函数对象
 * @returns {Promise}
 */
export function createNotice(data, callbacks = {}) {
  return request.post('/notice/add', data, callbacks);
}

/**
 * @description 更新公告
 * @param {object} data - 公告数据
 * @param {number} data.id - 公告ID
 * @param {string} [data.title] - 标题
 * @param {string} [data.content] - 内容
 * @param {object} [callbacks={}] - 回调函数对象
 * @returns {Promise}
 */
export function updateNotice(data, callbacks = {}) {
  return request.put('/notice/update', data, callbacks);
}

/**
 * @description 切换公告状态
 * @param {number} id - 公告ID
 * @param {object} [callbacks={}] - 回调函数对象
 * @returns {Promise}
 */
export function toggleNoticeStatus(id, callbacks = {}) {
  return request.put(`/notice/status/${id}`, null, callbacks);
}

/**
 * @description 删除公告
 * @param {number} id - 公告ID
 * @param {object} [callbacks={}] - 回调函数对象
 * @returns {Promise}
 */
export function deleteNotice(id, callbacks = {}) {
  return request.delete(`/notice/${id}`, callbacks);
}
