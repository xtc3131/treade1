import request from '@/utils/request.js'

/**
 * 新增收货地址
 * @param {object} params - { contactName, contactPhone, address, isDefault }
 * @param {object} config - 回调配置
 * @returns {Promise}
 */
export function createAddress(params, config = {}) {
  return request.post('/address', params, config)
}

/**
 * 更新收货地址
 * @param {number} id - 地址ID
 * @param {object} params - { contactName, contactPhone, address, isDefault }
 * @param {object} config - 回调配置
 * @returns {Promise}
 */
export function updateAddress(id, params, config = {}) {
  return request.put(`/address/${id}`, params, config)
}

/**
 * 删除收货地址
 * @param {number} id - 地址ID
 * @param {object} config - 回调配置
 * @returns {Promise}
 */
export function deleteAddress(id, config = {}) {
  return request.delete(`/address/${id}`, config)
}

/**
 * 获取用户地址列表
 * @param {object} config - 回调配置
 * @returns {Promise}
 */
export function getAddressList(config = {}) {
  return request.get('/address/list', null, config)
}

/**
 * 设为默认地址
 * @param {number} id - 地址ID
 * @param {object} config - 回调配置
 * @returns {Promise}
 */
export function setDefaultAddress(id, config = {}) {
  return request.put(`/address/${id}/default`, null, config)
}
