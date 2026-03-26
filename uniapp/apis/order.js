import request from '@/utils/request.js'

/**
 * 创建订单
 * @param {object} params - 创建订单参数
 * @param {string} params.goodsId - 商品ID
 * @param {number} params.deliveryType - 配送方式：1自提 2配送
 * @param {string} params.address - 收货/自提地址
 * @param {string} params.contactName - 联系人
 * @param {string} params.contactPhone - 联系电话
 * @param {string} [params.deliveryTime] - 约定时间
 * @param {object} config - 回调配置
 * @returns {Promise}
 */
export function createOrder(params, config = {}) {
  return request.post('/order/create', params, config)
}

/**
 * 支付订单
 * @param {number} orderId - 订单ID
 * @param {number} payType - 支付方式：1微信 2支付宝
 * @param {object} config - 回调配置
 * @returns {Promise}
 */
export function payOrder(orderId, payType, config = {}) {
  return request.post(`/order/pay/${orderId}?payType=${payType}`, null, config)
}

/**
 * 确认收货
 * @param {number} orderId - 订单ID
 * @param {object} config - 回调配置
 * @returns {Promise}
 */
export function receiveOrder(orderId, config = {}) {
  return request.post(`/order/receive/${orderId}`, null, config)
}

/**
 * 取消订单
 * @param {number} orderId - 订单ID
 * @param {object} params - 取消参数
 * @param {string} [params.cancelReason] - 取消原因
 * @param {object} config - 回调配置
 * @returns {Promise}
 */
export function cancelOrder(orderId, params = {}, config = {}) {
  return request.post(`/order/cancel/${orderId}`, params, config)
}

/**
 * 获取订单详情
 * @param {number} orderId - 订单ID
 * @param {object} config - 回调配置
 * @returns {Promise}
 */
export function getOrderDetail(orderId, config = {}) {
  return request.get(`/order/${orderId}`, null, config)
}

/**
 * 获取我的购买订单列表（分页）
 * @param {object} params - 查询参数
 * @param {number} [params.current=1] - 当前页码
 * @param {number} [params.size=10] - 每页大小
 * @param {number} [params.status] - 订单状态
 * @param {object} config - 回调配置
 * @returns {Promise}
 */
export function getBuyerOrders(params, config = {}) {
  return request.get('/order/buy/page', params, config)
}

/**
 * 获取我的出售订单列表（分页）
 * @param {object} params - 查询参数
 * @param {number} [params.current=1] - 当前页码
 * @param {number} [params.size=10] - 每页大小
 * @param {number} [params.status] - 订单状态
 * @param {object} config - 回调配置
 * @returns {Promise}
 */
export function getSellerOrders(params, config = {}) {
  return request.get('/order/sell/page', params, config)
}
