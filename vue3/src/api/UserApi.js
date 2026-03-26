import request from '@/utils/request'

/**
 * @description 用户登录
 * @param {object} params - { username: string, password: string }
 * @param {object} callbacks - { onSuccess, onError }
 * @returns {Promise}
 */
export function login(params, callbacks = {}) {
  return request.post('/user/login', params, callbacks)
}

/**
 * @description 用户注册
 * @param {object} params - { username, password, confirmPassword, email, phone }
 * @param {object} callbacks - { onSuccess, onError }
 * @returns {Promise}
 */
export function register(params, callbacks = {}) {
  return request.post('/user/add', params, callbacks)
}

/**
 * @description 忘记密码 - 通过用户名、邮箱、手机号三要素验证后重置密码
 * @param {object} params - { username, email, phone, newPassword }
 * @param {object} callbacks - { onSuccess, onError }
 * @returns {Promise}
 */
export function forgetPassword(params, callbacks = {}) {
  return request.post('/user/forget', params, callbacks)
}

/**
 * @description 获取当前登录用户信息
 * @param {object} callbacks - { onSuccess, onError }
 * @returns {Promise}
 */
export function getCurrentUser(callbacks = {}) {
  return request.get('/user/current', null, callbacks)
}

/**
 * @description 更新用户信息
 * @param {number} userId - 用户ID
 * @param {object} params - { email, phone, avatar }
 * @param {object} callbacks - { onSuccess, onError }
 * @returns {Promise}
 */
export function updateUser(userId, params, callbacks = {}) {
  return request.put(`/user/${userId}`, params, callbacks)
}

/**
 * @description 修改用户密码
 * @param {number} userId - 用户ID
 * @param {object} params - { oldPassword, newPassword }
 * @param {object} callbacks - { onSuccess, onError }
 * @returns {Promise}
 */
export function updatePassword(userId, params, callbacks = {}) {
  return request.put(`/user/password/${userId}`, params, callbacks)
}

/**
 * @description 更新用户头像
 * @param {number} userId - 用户ID
 * @param {string} avatarPath - 头像文件路径
 * @param {object} callbacks - { onSuccess, onError }
 * @returns {Promise}
 */
export function updateAvatar(userId, avatarPath, callbacks = {}) {
  return request.put(`/user/${userId}/avatar`, { avatar: avatarPath }, callbacks)
}

/**
 * @description 分页查询用户列表（管理员）
 * @param {object} params - { username, email, userType, status, currentPage, size }
 * @param {object} callbacks - { onSuccess, onError }
 * @returns {Promise}
 */
export function getUserPage(params, callbacks = {}) {
  return request.get('/user/page', params, callbacks)
}

/**
 * @description 删除用户（管理员）
 * @param {number} userId - 用户ID
 * @param {object} callbacks - { onSuccess, onError }
 * @returns {Promise}
 */
export function deleteUser(userId, callbacks = {}) {
  return request.delete(`/user/${userId}`, callbacks)
}

/**
 * @description 更新用户状态（管理员）
 * @param {number} userId - 用户ID
 * @param {string} status - 状态值 '1'正常 '0'禁用
 * @param {object} callbacks - { onSuccess, onError }
 * @returns {Promise}
 */
export function updateUserStatus(userId, status, callbacks = {}) {
  return request.put(`/user/${userId}/status`, { status }, callbacks)
}

/**
 * @description 管理员重置用户密码
 * @param {number} userId - 用户ID
 * @param {string} newPassword - 新密码
 * @param {object} callbacks - { onSuccess, onError }
 * @returns {Promise}
 */
export function adminResetPassword(userId, newPassword, callbacks = {}) {
  return request.put(`/user/admin/reset-password/${userId}`, { newPassword }, callbacks)
}

/**
 * @description 批量删除用户（管理员）
 * @param {array} ids - 用户ID数组
 * @param {object} callbacks - { onSuccess, onError }
 * @returns {Promise}
 */
export function batchDeleteUsers(ids, callbacks = {}) {
  return request.delete('/user/batch', { data: { ids }, ...callbacks })
}
