import request from "@/utils/request";

/**
 * 获取公开物品列表
 * @param {object} params - 查询参数 { current, size, categoryId, keyword, minPrice, maxPrice }
 * @param {object} callbacks - 回调函数 { onSuccess, onError }
 * @returns {Promise}
 */
export function getPublicGoodsList(params, callbacks = {}) {
  return request.get('/goods/list', params, callbacks);
}

/**
 * 获取公开物品详情
 * @param {string} id - 物品ID
 * @param {object} callbacks - 回调函数 { onSuccess, onError }
 * @returns {Promise}
 */
export function getPublicGoodsDetail(id, callbacks = {}) {
  return request.get(`/goods/detail/${id}`, null, callbacks);
}

/**
 * 发布物品
 * @param {object} params - 物品信息 { id, categoryId, title, description, price, pickupAddress, supportDelivery }
 * @param {object} callbacks - 回调函数 { onSuccess, onError }
 * @returns {Promise}
 */
export function publishGoods(params, callbacks = {}) {
  return request.post('/goods', params, callbacks);
}

/**
 * 获取所有启用的分类列表
 * @param {object} callbacks - 回调函数 { onSuccess, onError }
 * @returns {Promise}
 */
export function getCategoryList(callbacks = {}) {
  return request.get('/category/list', null, callbacks);
}

/**
 * 获取我的发布列表
 * @param {object} params - 查询参数 { current, size, status }
 * @param {object} callbacks - 回调函数 { onSuccess, onError }
 * @returns {Promise}
 */
export function getMyGoods(params, callbacks = {}) {
  return request.get('/goods/my', params, callbacks);
}

/**
 * 获取物品详情
 * @param {string} id - 物品ID
 * @param {object} callbacks - 回调函数 { onSuccess, onError }
 * @returns {Promise}
 */
export function getGoodsDetail(id, callbacks = {}) {
  return request.get(`/goods/${id}`, null, callbacks);
}

/**
 * 更新物品
 * @param {string} id - 物品ID
 * @param {object} params - 物品信息 { categoryId, title, description, price, pickupAddress, supportDelivery }
 * @param {object} callbacks - 回调函数 { onSuccess, onError }
 * @returns {Promise}
 */
export function updateGoods(id, params, callbacks = {}) {
  return request.put(`/goods/${id}`, params, callbacks);
}

/**
 * 切换物品上下架状态
 * @param {string} id - 物品ID
 * @param {object} callbacks - 回调函数 { onSuccess, onError }
 * @returns {Promise}
 */
export function toggleGoodsStatus(id, callbacks = {}) {
  return request.put(`/goods/${id}/status`, null, callbacks);
}

/**
 * 删除物品
 * @param {string} id - 物品ID
 * @param {object} callbacks - 回调函数 { onSuccess, onError }
 * @returns {Promise}
 */
export function deleteGoods(id, callbacks = {}) {
  return request.delete(`/goods/${id}`, callbacks);
}

// ==================== 管理端接口 ====================

/**
 * 获取待审核物品列表（管理端）
 * @param {object} params - 查询参数 { current, size, auditStatus, keyword }
 * @param {object} callbacks - 回调函数 { onSuccess, onError }
 * @returns {Promise}
 */
export function getAuditGoodsList(params, callbacks = {}) {
  return request.get('/goods/admin/audit', params, callbacks);
}

/**
 * 审核物品（管理端）
 * @param {string} id - 物品ID
 * @param {object} params - 审核参数 { approved, rejectReason }
 * @param {object} callbacks - 回调函数 { onSuccess, onError }
 * @returns {Promise}
 */
export function auditGoods(id, params, callbacks = {}) {
  return request.put(`/goods/admin/audit/${id}`, params, callbacks);
}

/**
 * 获取所有物品列表（管理端）
 * @param {object} params - 查询参数 { current, size, status, auditStatus, categoryId, keyword }
 * @param {object} callbacks - 回调函数 { onSuccess, onError }
 * @returns {Promise}
 */
export function getAdminGoodsList(params, callbacks = {}) {
  return request.get('/goods/admin/list', params, callbacks);
}

/**
 * 删除物品（管理端）
 * @param {string} id - 物品ID
 * @param {object} callbacks - 回调函数 { onSuccess, onError }
 * @returns {Promise}
 */
export function adminDeleteGoods(id, callbacks = {}) {
  return request.delete(`/goods/admin/${id}`, callbacks);
}

/**
 * 切换物品置顶状态（管理端）
 * @param {string} id - 物品ID
 * @param {object} callbacks - 回调函数 { onSuccess, onError }
 * @returns {Promise}
 */
export function toggleGoodsTop(id, callbacks = {}) {
  return request.put(`/goods/admin/${id}/top`, null, callbacks);
}
