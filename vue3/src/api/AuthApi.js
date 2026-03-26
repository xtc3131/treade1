import request from "@/utils/request";

/**
 * @description 提交校园认证申请
 * @param {object} params - 认证信息 { studentNo, realName, college, grade, identityType }
 * @param {object} [callbacks={}] - 回调函数 { onSuccess, onError }
 * @returns {Promise}
 */
export function submitAuth(params, callbacks = {}) {
  return request.post('/auth/submit', params, callbacks);
}

/**
 * @description 获取当前用户认证状态
 * @param {object} [callbacks={}] - 回调函数 { onSuccess, onError }
 * @returns {Promise}
 */
export function getAuthStatus(callbacks = {}) {
  return request.get('/auth/status', null, callbacks);
}

/**
 * @description 获取待审核认证列表（管理员）
 * @param {object} params - 分页参数 { current, size }
 * @param {object} [callbacks={}] - 回调函数 { onSuccess, onError }
 * @returns {Promise}
 */
export function getPendingAuthList(params, callbacks = {}) {
  return request.get('/auth/pending', params, callbacks);
}

/**
 * @description 审核认证申请（管理员）
 * @param {number} id - 认证ID
 * @param {object} params - 审核信息 { approved, rejectReason }
 * @param {object} [callbacks={}] - 回调函数 { onSuccess, onError }
 * @returns {Promise}
 */
export function reviewAuth(id, params, callbacks = {}) {
  return request.put(`/auth/review/${id}`, params, callbacks);
}
