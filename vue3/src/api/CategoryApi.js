import request from "@/utils/request";

/**
 * 获取启用的分类列表（用户端）
 * @param {object} callbacks - 回调函数 { onSuccess, onError }
 * @returns {Promise}
 */
export function getCategoryList(callbacks = {}) {
  return request.get('/category/list', null, callbacks);
}

/**
 * 获取所有分类列表（管理端）
 * @param {object} params - 查询参数 { current, size, name, status }
 * @param {object} callbacks - 回调函数 { onSuccess, onError }
 * @returns {Promise}
 */
export function getAdminCategoryList(params, callbacks = {}) {
  return request.get('/category/admin/list', params, callbacks);
}

/**
 * 新增分类（管理端）
 * @param {object} params - 分类信息 { name, sort }
 * @param {object} callbacks - 回调函数 { onSuccess, onError }
 * @returns {Promise}
 */
export function createCategory(params, callbacks = {}) {
  return request.post('/category/admin', params, callbacks);
}

/**
 * 更新分类（管理端）
 * @param {number} id - 分类ID
 * @param {object} params - 分类信息 { name, sort }
 * @param {object} callbacks - 回调函数 { onSuccess, onError }
 * @returns {Promise}
 */
export function updateCategory(id, params, callbacks = {}) {
  return request.put(`/category/admin/${id}`, params, callbacks);
}

/**
 * 切换分类状态（管理端）
 * @param {number} id - 分类ID
 * @param {object} callbacks - 回调函数 { onSuccess, onError }
 * @returns {Promise}
 */
export function toggleCategoryStatus(id, callbacks = {}) {
  return request.put(`/category/admin/${id}/status`, null, callbacks);
}

/**
 * 删除分类（管理端）
 * @param {number} id - 分类ID
 * @param {object} callbacks - 回调函数 { onSuccess, onError }
 * @returns {Promise}
 */
export function deleteCategory(id, callbacks = {}) {
  return request.delete(`/category/admin/${id}`, callbacks);
}
