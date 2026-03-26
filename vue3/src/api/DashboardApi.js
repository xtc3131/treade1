import request from "@/utils/request";

/**
 * @description 获取控制台统计数据
 * @param {object} [callbacks={}] - 回调函数对象
 * @returns {Promise}
 */
export function getDashboardStats(callbacks = {}) {
  return request.get('/dashboard/stats', null, callbacks);
}
