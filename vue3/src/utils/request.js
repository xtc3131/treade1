import axios from 'axios'
import { message } from 'ant-design-vue'

const instance = axios.create({
  baseURL: '/api',
  timeout: 15000
})

// 请求拦截器
instance.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
instance.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code === 200 || res.code === '200') {
      return res
    } else {
      message.error(res.msg || '请求失败')
      return Promise.reject(new Error(res.msg || '请求失败'))
    }
  },
  error => {
    if (error.response) {
      const status = error.response.status
      if (status === 401) {
        message.error('登录已过期，请重新登录')
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        window.location.href = '/login'
      } else if (status === 403) {
        message.error('没有权限访问')
      } else {
        message.error(error.response.data?.msg || '服务器错误')
      }
    } else {
      message.error('网络连接失败')
    }
    return Promise.reject(error)
  }
)

/**
 * 封装请求方法
 */
const request = {
  /**
   * GET请求
   * @param {string} url 请求地址
   * @param {object} params 请求参数
   * @param {object} callbacks 回调函数 { onSuccess, onError, successMsg, errorMsg }
   */
  get(url, params, callbacks = {}) {
    return instance.get(url, { params })
      .then(res => {
        if (callbacks.successMsg) {
          message.success(callbacks.successMsg)
        }
        if (callbacks.onSuccess) {
          callbacks.onSuccess(res.data)
        }
        return res.data
      })
      .catch(err => {
        if (callbacks.onError) {
          callbacks.onError(err)
        }
        throw err
      })
  },

  /**
   * POST请求
   * @param {string} url 请求地址
   * @param {object} data 请求数据
   * @param {object} callbacks 回调函数
   */
  post(url, data, callbacks = {}) {
    return instance.post(url, data)
      .then(res => {
        if (callbacks.successMsg) {
          message.success(callbacks.successMsg)
        }
        if (callbacks.onSuccess) {
          callbacks.onSuccess(res.data)
        }
        return res.data
      })
      .catch(err => {
        if (callbacks.onError) {
          callbacks.onError(err)
        }
        throw err
      })
  },

  /**
   * PUT请求
   * @param {string} url 请求地址
   * @param {object} data 请求数据
   * @param {object} callbacks 回调函数
   */
  put(url, data, callbacks = {}) {
    return instance.put(url, data)
      .then(res => {
        if (callbacks.successMsg) {
          message.success(callbacks.successMsg)
        }
        if (callbacks.onSuccess) {
          callbacks.onSuccess(res.data)
        }
        return res.data
      })
      .catch(err => {
        if (callbacks.onError) {
          callbacks.onError(err)
        }
        throw err
      })
  },

  /**
   * DELETE请求
   * @param {string} url 请求地址
   * @param {object} callbacks 回调函数
   */
  delete(url, callbacks = {}) {
    return instance.delete(url)
      .then(res => {
        if (callbacks.successMsg) {
          message.success(callbacks.successMsg)
        }
        if (callbacks.onSuccess) {
          callbacks.onSuccess(res.data)
        }
        return res.data
      })
      .catch(err => {
        if (callbacks.onError) {
          callbacks.onError(err)
        }
        throw err
      })
  }
}

export default request
