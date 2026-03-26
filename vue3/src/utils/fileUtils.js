/**
 * 文件路径处理工具
 */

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
  
  // Vue3项目使用代理模式，直接返回路径即可
  return path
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
    fullUrl: getFullFileUrl(file[fieldName])
  }))
}
