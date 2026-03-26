import request from '@/utils/request.js'

/**
 * 获取当前用户钱包余额
 * @param {object} config - 回调配置
 * @returns {Promise}
 */
export function getWalletBalance(config = {}) {
  return request.get('/wallet/balance', null, config)
}

/**
 * 分页获取钱包流水记录
 * @param {object} params - { current, size }
 * @param {object} config - 回调配置
 * @returns {Promise}
 */
export function getWalletRecordPage(params, config = {}) {
  return request.get('/wallet/record/page', params, config)
}

/**
 * 模拟充值
 * @param {object} data - { amount: 充值金额 }
 * @param {object} config - 回调配置
 * @returns {Promise}
 */
export function rechargeWallet(data, config = {}) {
  return request.post('/wallet/recharge', data, config)
}
