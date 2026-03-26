import request from "@/utils/request";

/**
 * 业务文件上传
 * @param {File} file - 文件对象
 * @param {object} config - 上传配置 { businessType, businessId, businessField, replaceOld }
 * @param {object} callbacks - 回调函数 { onSuccess, onError }
 * @returns {Promise}
 */
export function uploadBusinessFile(file, config, callbacks = {}) {
  const formData = new FormData();
  formData.append('file', file);
  formData.append('businessType', config.businessType);
  formData.append('businessId', config.businessId);
  if (config.businessField) {
    formData.append('businessField', config.businessField);
  }
  if (config.replaceOld !== undefined) {
    formData.append('replaceOld', config.replaceOld);
  }
  return request.post('/file/upload', formData, callbacks);
}

/**
 * 获取业务文件列表
 * @param {string} businessType - 业务类型
 * @param {string} businessId - 业务ID
 * @param {object} callbacks - 回调函数 { onSuccess, onError }
 * @returns {Promise}
 */
export function getBusinessFiles(businessType, businessId, callbacks = {}) {
  return request.get(`/file/business/${businessType}/${businessId}`, null, callbacks);
}

/**
 * 根据路径删除文件
 * @param {string} filePath - 文件路径
 * @param {object} callbacks - 回调函数 { onSuccess, onError }
 * @returns {Promise}
 */
export function deleteFileByPath(filePath, callbacks = {}) {
  return request.delete(`/file/path?filePath=${encodeURIComponent(filePath)}`, callbacks);
}

/**
 * 删除文件
 * @param {number} fileId - 文件ID
 * @param {object} callbacks - 回调函数 { onSuccess, onError }
 * @returns {Promise}
 */
export function deleteFile(fileId, callbacks = {}) {
  return request.delete(`/file/${fileId}`, callbacks);
}
