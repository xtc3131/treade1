/**
 * 图片处理工具
 */

/**
 * 压缩图片
 * @param {string} src - 图片临时路径
 * @param {number} quality - 压缩质量 0-100，默认80
 * @returns {Promise<string>} 压缩后的图片路径
 */
export function compressImage(src, quality = 80) {
  return new Promise((resolve, reject) => {
    // #ifdef APP-PLUS || MP-WEIXIN
    uni.compressImage({
      src,
      quality,
      success: (res) => {
        console.log('图片压缩成功:', res.tempFilePath)
        resolve(res.tempFilePath)
      },
      fail: (err) => {
        console.warn('图片压缩失败，使用原图:', err)
        // 压缩失败时返回原图
        resolve(src)
      }
    })
    // #endif
    
    // #ifdef H5
    // H5端使用canvas压缩
    compressImageH5(src, quality)
      .then(resolve)
      .catch(() => resolve(src))
    // #endif
  })
}

/**
 * H5端图片压缩
 * @param {string} src - 图片路径
 * @param {number} quality - 压缩质量
 * @returns {Promise<string>}
 */
function compressImageH5(src, quality) {
  return new Promise((resolve, reject) => {
    const img = new Image()
    img.crossOrigin = 'anonymous'
    img.onload = () => {
      const canvas = document.createElement('canvas')
      const ctx = canvas.getContext('2d')
      
      // 计算压缩后的尺寸
      let width = img.width
      let height = img.height
      const maxSize = 1920
      
      if (width > maxSize || height > maxSize) {
        if (width > height) {
          height = Math.round(height * maxSize / width)
          width = maxSize
        } else {
          width = Math.round(width * maxSize / height)
          height = maxSize
        }
      }
      
      canvas.width = width
      canvas.height = height
      ctx.drawImage(img, 0, 0, width, height)
      
      // 转换为base64
      const dataUrl = canvas.toDataURL('image/jpeg', quality / 100)
      resolve(dataUrl)
    }
    img.onerror = reject
    img.src = src
  })
}

/**
 * 选择并压缩图片
 * @param {object} options - { count: 1, sourceType: ['album', 'camera'] }
 * @returns {Promise<string[]>} 压缩后的图片路径数组
 */
export function chooseAndCompressImages(options = {}) {
  const { count = 1, sourceType = ['album', 'camera'] } = options
  
  return new Promise((resolve, reject) => {
    uni.chooseImage({
      count,
      sourceType,
      success: async (res) => {
        const compressedPaths = []
        for (const tempPath of res.tempFilePaths) {
          const compressed = await compressImage(tempPath, 80)
          compressedPaths.push(compressed)
        }
        resolve(compressedPaths)
      },
      fail: (err) => {
        if (err.errMsg && err.errMsg.includes('cancel')) {
          // 用户取消选择
          resolve([])
        } else {
          reject(err)
        }
      }
    })
  })
}
