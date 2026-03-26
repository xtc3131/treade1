/**
 * UUID生成工具
 * 用于生成业务实体的唯一标识符
 */

/**
 * 生成UUID v4
 * @returns {string} UUID字符串
 */
export function generateUUID() {
  return 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, function(c) {
    const r = Math.random() * 16 | 0
    const v = c === 'x' ? r : (r & 0x3 | 0x8)
    return v.toString(16)
  })
}

/**
 * 为业务实体生成UUID
 * @param {string} businessType - 业务类型（用于日志）
 * @returns {string} UUID字符串
 */
export function generateBusinessUUID(businessType) {
  const uuid = generateUUID()
  // #ifdef H5
  if (import.meta.env.DEV) {
    console.log(`[UUID] 为 ${businessType} 生成UUID: ${uuid}`)
  }
  // #endif
  // #ifndef H5
  console.log(`[UUID] 为 ${businessType} 生成UUID: ${uuid}`)
  // #endif
  return uuid
}

/**
 * 验证UUID格式
 * @param {string} uuid - 待验证的UUID
 * @returns {boolean} 是否为有效UUID
 */
export function isValidUUID(uuid) {
  if (!uuid || typeof uuid !== 'string') {
    return false
  }
  const uuidRegex = /^[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$/i
  return uuidRegex.test(uuid)
}
