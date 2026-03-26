import request from '@/utils/request.js'

/**
 * 提交评价
 * @param {object} params - 评价参数
 * @param {number} params.orderId - 订单ID
 * @param {number} params.integrityScore - 诚信评分(1-5)
 * @param {number} params.descriptionScore - 描述相符(1-5)
 * @param {number} params.deliveryScore - 配送服务(1-5)
 * @param {string} [params.content] - 评价内容
 * @param {object} config - 回调配置
 * @returns {Promise}
 */
export function submitReview(params, config = {}) {
  return request.post('/review/submit', params, config)
}

/**
 * 获取订单评价
 * @param {number} orderId - 订单ID
 * @param {object} config - 回调配置
 * @returns {Promise}
 */
export function getOrderReview(orderId, config = {}) {
  return request.get(`/review/order/${orderId}`, null, config)
}

/**
 * 获取卖家评价列表
 * @param {number} sellerId - 卖家ID
 * @param {object} params - 分页参数
 * @param {number} [params.current=1] - 当前页码
 * @param {number} [params.size=10] - 每页大小
 * @param {object} config - 回调配置
 * @returns {Promise}
 */
export function getSellerReviews(sellerId, params, config = {}) {
  return request.get(`/review/seller/${sellerId}`, params, config)
}

/**
 * 获取卖家综合评分
 * @param {number} sellerId - 卖家ID
 * @param {object} config - 回调配置
 * @returns {Promise}
 */
export function getSellerScore(sellerId, config = {}) {
  return request.get(`/review/seller/${sellerId}/score`, null, config)
}

/**
 * 获取我收到的评价（作为卖家）
 * @param {object} params - 分页参数
 * @param {number} [params.current=1] - 当前页码
 * @param {number} [params.size=10] - 每页大小
 * @param {object} config - 回调配置
 * @returns {Promise}
 */
export function getReceivedReviews(params, config = {}) {
  return request.get('/review/received', params, config)
}

/**
 * 获取我发出的评价（作为买家）
 * @param {object} params - 分页参数
 * @param {number} [params.current=1] - 当前页码
 * @param {number} [params.size=10] - 每页大小
 * @param {object} config - 回调配置
 * @returns {Promise}
 */
export function getSentReviews(params, config = {}) {
  return request.get('/review/sent', params, config)
}
