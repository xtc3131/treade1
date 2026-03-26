import request from "@/utils/request";

/**
 * 提交评价
 * @param {object} params - { orderId, integrityScore, descriptionScore, deliveryScore, content }
 * @param {object} callbacks - { onSuccess, onError }
 * @returns {Promise}
 */
export function submitReview(params, callbacks) {
  return request.post('/review/submit', params, callbacks);
}

/**
 * 获取订单评价
 * @param {number} orderId - 订单ID
 * @param {object} callbacks - { onSuccess, onError }
 * @returns {Promise}
 */
export function getOrderReview(orderId, callbacks) {
  return request.get(`/review/order/${orderId}`, null, callbacks);
}

/**
 * 获取卖家评价列表
 * @param {number} sellerId - 卖家ID
 * @param {object} params - { current, size }
 * @param {object} callbacks - { onSuccess, onError }
 * @returns {Promise}
 */
export function getSellerReviews(sellerId, params, callbacks) {
  return request.get(`/review/seller/${sellerId}`, params, callbacks);
}

/**
 * 获取卖家综合评分
 * @param {number} sellerId - 卖家ID
 * @param {object} callbacks - { onSuccess, onError }
 * @returns {Promise}
 */
export function getSellerScore(sellerId, callbacks) {
  return request.get(`/review/seller/${sellerId}/score`, null, callbacks);
}

/**
 * 管理端获取评价列表
 * @param {object} params - { current, size, buyerName, sellerName, minScore, maxScore, startDate, endDate }
 * @param {object} callbacks - { onSuccess, onError }
 * @returns {Promise}
 */
export function getAdminReviews(params, callbacks) {
  return request.get('/review/admin/page', params, callbacks);
}

/**
 * 获取我收到的评价（作为卖家）
 * @param {object} params - { current, size }
 * @param {object} callbacks - { onSuccess, onError }
 * @returns {Promise}
 */
export function getReceivedReviews(params, callbacks) {
  return request.get('/review/received', params, callbacks);
}

/**
 * 获取我发出的评价（作为买家）
 * @param {object} params - { current, size }
 * @param {object} callbacks - { onSuccess, onError }
 * @returns {Promise}
 */
export function getSentReviews(params, callbacks) {
  return request.get('/review/sent', params, callbacks);
}
