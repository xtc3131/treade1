/**
 * 站点配置文件
 * Uniapp版本 - 与Vue3项目保持一致
 */

// 环境配置常量
export const API_BASE_URL_DEV = 'http://localhost:8886'
export const API_BASE_URL_PROD = 'https://api.yourdomain.com'

// 站点基本配置
export const siteConfig = {
  // 站点基本信息
  name: '校园二手交易平台',
  shortName: '校园交易',
  description: '校园二手物品交易平台，让闲置物品流转起来',
  slogan: '让校园交易更简单',
  
  // Logo配置
  logo: {
    icon: '/static/logo.png',
    text: '校园交易'
  },
  
  // 版权信息
  copyright: {
    year: new Date().getFullYear(),
    owner: '校园二手交易平台'
  }
}

/**
 * 获取API基础地址
 * 根据平台和环境返回不同的地址
 * @returns {string} API基础地址
 */
export function getBaseUrl() {
  const isDev = true // 手动切换环境：true=开发环境, false=生产环境
  
  // #ifdef H5
  // H5端使用代理
  if (isDev) {
    return '/api' // 通过 manifest.json 或 vite.config.js 配置代理
  }
  return API_BASE_URL_PROD + '/api'
  // #endif
  
  // #ifndef H5
  // 小程序/App端使用完整地址
  if (isDev) {
    return API_BASE_URL_DEV + '/api'
  }
  return API_BASE_URL_PROD + '/api'
  // #endif
}

/**
 * 获取文件访问基础地址（不含/api）
 * @returns {string} 文件基础地址
 */
export function getFileUrl() {
  const isDev = true // 手动切换环境：true=开发环境, false=生产环境
  
  // #ifdef H5
  // H5端使用代理
  if (isDev) {
    return '' // 通过 manifest.json 或 vite.config.js 配置代理
  }
  return API_BASE_URL_PROD
  // #endif
  
  // #ifndef H5
  // 小程序/App端使用完整地址
  if (isDev) {
    return API_BASE_URL_DEV
  }
  return API_BASE_URL_PROD
  // #endif
}

/**
 * 获取完整的文件URL
 * @param {string} filePath - 文件路径
 * @returns {string} 完整的文件URL
 */
export function getFullFileUrl(filePath) {
  if (!filePath) return ''
  if (filePath.startsWith('http')) return filePath
  return getFileUrl() + filePath
}

/**
 * 获取完整的版权信息
 * @returns {string} 版权信息
 */
export function getCopyright() {
  return `© ${siteConfig.copyright.year} ${siteConfig.copyright.owner}. All rights reserved.`
}

/**
 * 获取站点标题
 * @param {string} pageTitle - 页面标题
 * @returns {string} 完整标题
 */
export function getSiteTitle(pageTitle = '') {
  return pageTitle ? `${pageTitle} - ${siteConfig.name}` : siteConfig.name
}

export default siteConfig

