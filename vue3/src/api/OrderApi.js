import request from "@/utils/request";

/**
 * 创建订单
 * @param {object} params - 创建订单参数
 * @param {string} params.goodsId - 物品ID
 * @param {number} params.deliveryType - 配送方式：1自提 2配送
 * @param {string} params.address - 收货/自提地址
 * @param {string} params.contactName - 联系人
 * @param {string} params.contactPhone - 联系电话
 * @param {string} [params.deliveryTime] - 约定时间
 * @param {object} [callbacks={}] - 回调函数
 * @returns {Promise}
 */
export function createOrder(params, callbacks = {}) {
  return request.post('/order/create', params, callbacks);
}

/**
 * 支付订单
 * @param {number} orderId - 订单ID
 * @param {number} payType - 支付方式：1微信 2支付宝
 * @param {object} [callbacks={}] - 回调函数
 * @returns {Promise}
 */
export function payOrder(orderId, payType, callbacks = {}) {
  return request.post(`/order/pay/${orderId}`, null, {
    ...callbacks,
    params: { payType }
  });
}

/**
 * 确认收货
 * @param {number} orderId - 订单ID
 * @param {object} [callbacks={}] - 回调函数
 * @returns {Promise}
 */
export function receiveOrder(orderId, callbacks = {}) {
  return request.post(`/order/receive/${orderId}`, null, callbacks);
}

/**
 * 取消订单
 * @param {number} orderId - 订单ID
 * @param {object} [params] - 取消参数
 * @param {string} [params.cancelReason] - 取消原因
 * @param {object} [callbacks={}] - 回调函数
 * @returns {Promise}
 */
export function cancelOrder(orderId, params = {}, callbacks = {}) {
  return request.post(`/order/cancel/${orderId}`, params, callbacks);
}

/**
 * 获取订单详情
 * @param {number} orderId - 订单ID
 * @param {object} [callbacks={}] - 回调函数
 * @returns {Promise}
 */
export function getOrderDetail(orderId, callbacks = {}) {
  return request.get(`/order/${orderId}`, null, callbacks);
}

/**
 * 获取我的购买订单列表
 * @param {object} params - 查询参数
 * @param {number} [params.current=1] - 当前页码
 * @param {number} [params.size=10] - 每页大小
 * @param {number} [params.status] - 订单状态
 * @param {object} [callbacks={}] - 回调函数
 * @returns {Promise}
 */
export function getBuyerOrders(params, callbacks = {}) {
  return request.get('/order/buy/page', params, callbacks);
}

/**
 * 获取我的出售订单列表
 * @param {object} params - 查询参数
 * @param {number} [params.current=1] - 当前页码
 * @param {number} [params.size=10] - 每页大小
 * @param {number} [params.status] - 订单状态
 * @param {object} [callbacks={}] - 回调函数
 * @returns {Promise}
 */
export function getSellerOrders(params, callbacks = {}) {
  return request.get('/order/sell/page', params, callbacks);
}

/**
 * 管理端获取订单列表
 * @param {object} params - 查询参数
 * @param {number} [params.current=1] - 当前页码
 * @param {number} [params.size=10] - 每页大小
 * @param {number} [params.status] - 订单状态
 * @param {number} [params.deliveryType] - 配送方式
 * @param {string} [params.keyword] - 关键词
 * @param {object} [callbacks={}] - 回调函数
 * @returns {Promise}
 */
export function getAdminOrders(params, callbacks = {}) {
  return request.get('/order/admin/page', params, callbacks);
}
