import request from '@/utils/request.js'

/**
 * 根据路径删除文件
 * @param {string} filePath - 文件路径
 * @param {object} callbacks - 回调函数 { onSuccess, onError }
 * @returns {Promise}
 */
export function deleteFileByPath(filePath, callbacks = {}) {
  return request.delete(`/file/path?filePath=${encodeURIComponent(filePath)}`, callbacks)
}

/**
 * 获取业务文件列表
 * @param {string} businessType - 业务类型
 * @param {string} businessId - 业务ID
 * @param {object} callbacks - 回调函数 { onSuccess, onError }
 * @returns {Promise}
 */
export function getBusinessFiles(businessType, businessId, callbacks = {}) {
  return request.get(`/file/business/${businessType}/${businessId}`, null, callbacks)
}

/**
 * 删除文件
 * @param {number} fileId - 文件ID
 * @param {object} callbacks - 回调函数 { onSuccess, onError }
 * @returns {Promise}
 */
export function deleteFile(fileId, callbacks = {}) {
  return request.delete(`/file/${fileId}`, callbacks)
}
