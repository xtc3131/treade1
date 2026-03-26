/**
 * 文件路径处理工具
 */

import { getFileUrl } from '@/config/site.js'

/**
 * 获取完整的文件访问URL
 * @param {string} filePath - 文件路径（可能是相对路径或完整URL）
 * @returns {string} 完整的文件访问URL
 */
export function getFullFileUrl(filePath) {
  if (!filePath) return ''
  
  // 如果已经是完整URL，直接返回
  if (filePath.startsWith('http://') || filePath.startsWith('https://')) {
    return filePath
  }
  
  // 确保路径以 / 开头
  const path = filePath.startsWith('/') ? filePath : `/${filePath}`
  
  // 从 site.js 获取基础URL
  const baseURL = getFileUrl()
  
  // 如果baseURL为空(H5代理模式)，直接返回路径
  if (!baseURL) {
    return path
  }
  
  // 拼接完整URL
  return `${baseURL}${path}`
}

/**
 * 批量处理文件URL
 * @param {Array} files - 文件对象数组
 * @param {string} fieldName - 文件路径字段名，默认为 'filePath'
 * @returns {Array} 处理后的文件数组
 */
export function processFileUrls(files, fieldName = 'filePath') {
  if (!Array.isArray(files)) return []
  
  return files.map(file => ({
    ...file,
    [fieldName]: getFullFileUrl(file[fieldName]),
    fullUrl: getFullFileUrl(file[fieldName]) // 添加 fullUrl 字段
  }))
}

/**
 * 处理对象中的文件路径字段
 * @param {Object} obj - 对象
 * @param {Array<string>} fields - 需要处理的字段名数组，默认为 ['avatar', 'cover', 'image']
 * @returns {Object} 处理后的对象
 */
export function processObjectFileFields(obj, fields = ['avatar', 'cover', 'image']) {
  if (!obj || typeof obj !== 'object') return obj
  
  const result = { ...obj }
  
  fields.forEach(field => {
    if (result[field]) {
      result[field] = getFullFileUrl(result[field])
    }
  })
  
  return result
}

