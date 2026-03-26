/**
 * 聊天相关API
 */
import request from '@/utils/request.js'

/**
 * 创建或获取会话
 * @param {object} params - { targetUserId: Long, goodsId?: String }
 * @param {object} callbacks - { onSuccess, onError }
 * @returns {Promise}
 */
export function createOrGetSession(params, callbacks = {}) {
  return request.post('/chat/session/create', params, callbacks)
}

/**
 * 获取会话列表
 * @param {object} callbacks - { onSuccess, onError }
 * @returns {Promise}
 */
export function getSessionList(callbacks = {}) {
  return request.get('/chat/session/list', null, callbacks)
}

/**
 * 获取消息列表
 * @param {object} params - { sessionId: Long, current?: Long, size?: Long }
 * @param {object} callbacks - { onSuccess, onError }
 * @returns {Promise}
 */
export function getMessageList(params, callbacks = {}) {
  return request.get('/chat/message/list', params, callbacks)
}

/**
 * 发送消息
 * @param {object} params - { sessionId: Long, content: String, msgType?: Integer }
 * @param {object} callbacks - { onSuccess, onError }
 * @returns {Promise}
 */
export function sendMessage(params, callbacks = {}) {
  return request.post('/chat/message/send', params, callbacks)
}

/**
 * 标记消息已读
 * @param {Long} sessionId - 会话ID
 * @param {object} callbacks - { onSuccess, onError }
 * @returns {Promise}
 */
export function markMessagesAsRead(sessionId, callbacks = {}) {
  return request.put(`/chat/message/read?sessionId=${sessionId}`, null, callbacks)
}

/**
 * 获取未读消息总数
 * @param {object} callbacks - { onSuccess, onError }
 * @returns {Promise}
 */
export function getUnreadCount(callbacks = {}) {
  return request.get('/chat/unread/count', null, callbacks)
}
