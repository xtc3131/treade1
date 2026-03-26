import request from '@/utils/request.js'

/**
 * 获取启用的分类列表
 * @param {object} callbacks - { onSuccess, onError }
 */
export function getCategoryList(callbacks) {
  return request.get('/category/list', null, callbacks)
}
