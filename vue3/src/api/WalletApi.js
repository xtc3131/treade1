import request from "@/utils/request";

/**
 * 获取当前用户钱包余额
 * @param {object} callbacks - 回调函数 { onSuccess, onError }
 * @returns {Promise}
 */
export function getWalletBalance(callbacks = {}) {
  return request.get('/wallet/balance', null, callbacks);
}

/**
 * 分页获取钱包流水记录
 * @param {object} params - { current, size }
 * @param {object} callbacks - 回调函数 { onSuccess, onError }
 * @returns {Promise}
 */
export function getWalletRecordPage(params, callbacks = {}) {
  return request.get('/wallet/record/page', params, callbacks);
}
