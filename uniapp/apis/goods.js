import request from '@/utils/request.js'

/**
 * 获取公开商品列表
 * @param {object} params - { current, size, categoryId, keyword, minPrice, maxPrice }
 * @param {object} callbacks - { onSuccess, onError }
 */
export function getPublicGoodsList(params, callbacks) {
  return request.get('/goods/list', params, callbacks)
}

/**
 * 获取商品详情（公开）
 * @param {string} id - 商品ID
 * @param {object} callbacks - { onSuccess, onError }
 */
export function getPublicGoodsDetail(id, callbacks) {
  return request.get(`/goods/detail/${id}`, null, callbacks)
}

/**
 * 发布商品
 * @param {object} params - { id, categoryId, title, description, price, pickupAddress, supportDelivery }
 * @param {object} callbacks - { onSuccess, onError }
 */
export function publishGoods(params, callbacks) {
  return request.post('/goods', params, callbacks)
}

/**
 * 获取我的发布列表
 * @param {object} params - { current, size, status }
 * @param {object} callbacks - { onSuccess, onError }
 */
export function getMyGoods(params, callbacks) {
  return request.get('/goods/my', params, callbacks)
}

/**
 * 获取商品详情（需登录）
 * @param {string} id - 商品ID
 * @param {object} callbacks - { onSuccess, onError }
 */
export function getGoodsDetail(id, callbacks) {
  return request.get(`/goods/${id}`, null, callbacks)
}

/**
 * 更新商品
 * @param {string} id - 商品ID
 * @param {object} params - { categoryId, title, description, price, pickupAddress, supportDelivery }
 * @param {object} callbacks - { onSuccess, onError }
 */
export function updateGoods(id, params, callbacks) {
  return request.put(`/goods/${id}`, params, callbacks)
}

/**
 * 切换商品上下架状态
 * @param {string} id - 商品ID
 * @param {object} callbacks - { onSuccess, onError }
 */
export function toggleGoodsStatus(id, callbacks) {
  return request.put(`/goods/${id}/status`, null, callbacks)
}

/**
 * 删除商品
 * @param {string} id - 商品ID
 * @param {object} callbacks - { onSuccess, onError }
 */
export function deleteGoods(id, callbacks) {
  return request.delete(`/goods/${id}`, callbacks)
}
