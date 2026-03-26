import request from "@/utils/request";

/**
 * @description 新增收货地址
 * @param {object} params - { contactName, contactPhone, address, isDefault }
 * @param {object} [callbacks={}] - 回调函数 { onSuccess, onError }
 * @returns {Promise}
 */
export function createAddress(params, callbacks = {}) {
  return request.post('/address', params, callbacks);
}

/**
 * @description 更新收货地址
 * @param {number} id - 地址ID
 * @param {object} params - { contactName, contactPhone, address, isDefault }
 * @param {object} [callbacks={}] - 回调函数 { onSuccess, onError }
 * @returns {Promise}
 */
export function updateAddress(id, params, callbacks = {}) {
  return request.put(`/address/${id}`, params, callbacks);
}

/**
 * @description 删除收货地址
 * @param {number} id - 地址ID
 * @param {object} [callbacks={}] - 回调函数 { onSuccess, onError }
 * @returns {Promise}
 */
export function deleteAddress(id, callbacks = {}) {
  return request.delete(`/address/${id}`, callbacks);
}

/**
 * @description 获取用户地址列表
 * @param {object} [callbacks={}] - 回调函数 { onSuccess, onError }
 * @returns {Promise}
 */
export function getAddressList(callbacks = {}) {
  return request.get('/address/list', null, callbacks);
}

/**
 * @description 设为默认地址
 * @param {number} id - 地址ID
 * @param {object} [callbacks={}] - 回调函数 { onSuccess, onError }
 * @returns {Promise}
 */
export function setDefaultAddress(id, callbacks = {}) {
  return request.put(`/address/${id}/default`, null, callbacks);
}
