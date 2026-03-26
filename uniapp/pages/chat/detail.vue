<template>
  <view class="page-container">
    <!-- 顶部导航 -->
    <up-navbar 
      :title="targetUsername" 
      :safeAreaInsetTop="true"
      :placeholder="true"
      :autoBack="true"
    ></up-navbar>
    
    <!-- 消息列表 -->
    <scroll-view 
      scroll-y 
      class="message-scroll"
      :scroll-top="scrollTop"
      :scroll-into-view="scrollIntoView"
      @scrolltoupper="loadMoreMessages"
    >
      <!-- 加载更多提示 -->
      <view v-if="hasMore" class="load-more" @click="loadMoreMessages">
        <up-loading-icon v-if="loadingMore" size="32" color="#FF6B35"></up-loading-icon>
        <text v-else class="load-more-text">上拉加载更多</text>
      </view>
      
      <!-- 消息列表 -->
      <view 
        v-for="(msg, index) in messageList" 
        :key="msg.id"
        :id="'msg-' + msg.id"
        :class="['message-item', msg.isSelf ? 'self' : 'other']"
      >
        <!-- 对方消息布局：头像在左 -->
        <view v-if="!msg.isSelf" class="msg-row other-row">
          <view class="avatar-wrap">
            <image 
              v-if="getAvatarUrl(msg.senderAvatar)"
              :src="getAvatarUrl(msg.senderAvatar)" 
              mode="aspectFill"
              class="avatar-img"
            ></image>
            <view v-else class="avatar-placeholder">
              <up-icon name="account" size="32" color="#999"></up-icon>
            </view>
          </view>
          <view class="message-content other-content">
            <view v-if="msg.msgType === 1" class="bubble other-bubble">
              <text>{{ msg.content }}</text>
            </view>
            <view v-else-if="msg.msgType === 2" class="image-bubble" @click="previewImage(msg.content)">
              <image :src="getImageUrl(msg.content)" mode="widthFix" class="msg-image" :show-menu-by-longpress="true"></image>
            </view>
            <text class="msg-time">{{ formatMsgTime(msg.createTime) }}</text>
          </view>
        </view>
        
        <!-- 自己消息布局：头像在右 -->
        <view v-else class="msg-row self-row">
          <view class="message-content self-content">
            <view v-if="msg.msgType === 1" class="bubble self-bubble">
              <text>{{ msg.content }}</text>
            </view>
            <view v-else-if="msg.msgType === 2" class="image-bubble" @click="previewImage(msg.content)">
              <image :src="getImageUrl(msg.content)" mode="widthFix" class="msg-image" :show-menu-by-longpress="true"></image>
            </view>
            <text class="msg-time">{{ formatMsgTime(msg.createTime) }}</text>
          </view>
          <view class="avatar-wrap">
            <image 
              v-if="getAvatarUrl(currentUserAvatar)"
              :src="getAvatarUrl(currentUserAvatar)" 
              mode="aspectFill"
              class="avatar-img"
            ></image>
            <view v-else class="avatar-placeholder">
              <up-icon name="account" size="32" color="#999"></up-icon>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 空状态 -->
      <view v-if="!loading && messageList.length === 0" class="empty-state">
        <up-icon name="chat" size="100" color="#ddd"></up-icon>
        <text class="empty-text">暂无消息，发送第一条消息吧</text>
      </view>
      
      <!-- 底部占位 -->
      <view class="bottom-placeholder" id="bottom-anchor"></view>
    </scroll-view>
    
    <!-- 输入区域 -->
    <view class="input-area">
      <view class="input-wrap">
        <view class="action-btn" @click="showActionSheet">
          <up-icon name="plus-circle" size="48" color="#FF6B35"></up-icon>
        </view>
        <input 
          v-model="inputContent"
          class="msg-input"
          placeholder="输入消息..."
          confirm-type="send"
          @confirm="handleSendText"
        />
        <view 
          :class="['send-btn', { disabled: !inputContent.trim() }]" 
          @click="handleSendText"
        >
          <text class="send-text">发送</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { onLoad, onShow, onHide } from '@dcloudio/uni-app'
import { getMessageList, sendMessage, markMessagesAsRead } from '@/apis/chat.js'
import { getFullFileUrl, getBaseUrl } from '@/config/site.js'
import { chooseAndCompressImages } from '@/utils/imageUtils.js'

const sessionId = ref('')
const targetUsername = ref('')
const messageList = ref([])
const inputContent = ref('')
const loading = ref(false)
const loadingMore = ref(false)
const hasMore = ref(true)
const currentPage = ref(1)
const pageSize = 20
const scrollTop = ref(0)
const scrollIntoView = ref('')
let pollingTimer = null

// 当前用户头像
const currentUserAvatar = computed(() => {
  const userInfo = uni.getStorageSync('userInfo')
  return userInfo ? userInfo.avatar : ''
})

/**
 * 获取头像URL
 */
const getAvatarUrl = (avatar) => {
  return getFullFileUrl(avatar)
}

/**
 * 获取图片URL
 */
const getImageUrl = (content) => {
  return getFullFileUrl(content)
}

/**
 * 格式化消息时间
 */
const formatMsgTime = (timeStr) => {
  if (!timeStr) return ''
  return timeStr.substring(11, 16) // HH:mm
}

/**
 * 获取消息列表
 */
const fetchMessages = (isLoadMore = false) => {
  if (!sessionId.value) return
  
  if (isLoadMore) {
    loadingMore.value = true
  } else {
    loading.value = true
  }
  
  getMessageList({
    sessionId: sessionId.value,
    current: currentPage.value,
    size: pageSize
  }, {
    showDefaultMsg: false,
    onSuccess: (res) => {
      const records = res.records || []
      
      if (isLoadMore) {
        // 加载更多，插入到列表前面
        messageList.value = [...records.reverse(), ...messageList.value]
      } else {
        // 首次加载或刷新
        messageList.value = records.reverse()
        // 滚动到底部
        nextTick(() => {
          scrollToBottom()
        })
      }
      
      hasMore.value = records.length >= pageSize
      loading.value = false
      loadingMore.value = false
    },
    onError: () => {
      loading.value = false
      loadingMore.value = false
    }
  })
}

/**
 * 加载更多消息
 */
const loadMoreMessages = () => {
  if (loadingMore.value || !hasMore.value) return
  currentPage.value++
  fetchMessages(true)
}

/**
 * 滚动到底部
 */
const scrollToBottom = () => {
  scrollIntoView.value = 'bottom-anchor'
}

/**
 * 发送文本消息
 */
const handleSendText = () => {
  const content = inputContent.value.trim()
  if (!content) return
  
  sendMessage({
    sessionId: sessionId.value,
    content,
    msgType: 1
  }, {
    showDefaultMsg: false,
    onSuccess: (res) => {
      // 添加到消息列表
      messageList.value.push(res)
      inputContent.value = ''
      nextTick(() => {
        scrollToBottom()
      })
    },
    onError: (err) => {
      uni.showToast({
        title: err.message || '发送失败',
        icon: 'none',
        duration: 3000
      })
    }
  })
}

/**
 * 显示操作菜单
 */
const showActionSheet = () => {
  uni.showActionSheet({
    itemList: ['拍照', '从相册选择'],
    success: (res) => {
      const sourceType = res.tapIndex === 0 ? ['camera'] : ['album']
      handleChooseImage(sourceType)
    }
  })
}

/**
 * 选择并发送图片
 */
const handleChooseImage = async (sourceType) => {
  try {
    const paths = await chooseAndCompressImages({ count: 1, sourceType })
    if (paths.length === 0) return
    
    uni.showLoading({ title: '发送中...' })
    
    // 上传图片
    const baseUrl = getBaseUrl()
    const token = uni.getStorageSync('token')
    
    uni.uploadFile({
      url: baseUrl + '/file/upload',
      filePath: paths[0],
      name: 'file',
      formData: {
        businessType: 'CHAT_IMAGE',
        businessId: sessionId.value,
        businessField: 'image'
      },
      header: {
        'Authorization': `Bearer ${token}`
      },
      success: (uploadRes) => {
        uni.hideLoading()
        const data = JSON.parse(uploadRes.data)
        if (data.code === '200') {
          // 发送图片消息
          sendMessage({
            sessionId: sessionId.value,
            content: data.data.filePath,
            msgType: 2
          }, {
            showDefaultMsg: false,
            onSuccess: (res) => {
              messageList.value.push(res)
              nextTick(() => {
                scrollToBottom()
              })
            }
          })
        } else {
          uni.showToast({ title: data.msg || '上传失败', icon: 'none' })
        }
      },
      fail: () => {
        uni.hideLoading()
        uni.showToast({ title: '上传失败', icon: 'none' })
      }
    })
  } catch (err) {
    console.error('选择图片失败:', err)
  }
}

/**
 * 预览图片
 */
const previewImage = (url) => {
  const imageUrl = getImageUrl(url)
  uni.previewImage({
    urls: [imageUrl],
    current: imageUrl
  })
}

/**
 * 标记消息已读
 */
const markAsRead = () => {
  if (!sessionId.value) return
  markMessagesAsRead(sessionId.value, {
    showDefaultMsg: false
  })
}

/**
 * 轮询获取新消息
 */
const pollNewMessages = () => {
  if (!sessionId.value) return
  
  getMessageList({
    sessionId: sessionId.value,
    current: 1,
    size: pageSize
  }, {
    showDefaultMsg: false,
    onSuccess: (res) => {
      const records = res.records || []
      if (records.length > 0) {
        // 检查是否有新消息
        const latestId = messageList.value.length > 0 
          ? messageList.value[messageList.value.length - 1].id 
          : 0
        const newMessages = records.filter(m => m.id > latestId)
        if (newMessages.length > 0) {
          messageList.value.push(...newMessages.reverse())
          nextTick(() => {
            scrollToBottom()
          })
          // 标记已读
          markAsRead()
        }
      }
    }
  })
}

/**
 * 启动轮询
 */
const startPolling = () => {
  stopPolling()
  pollingTimer = setInterval(() => {
    pollNewMessages()
  }, 3000) // 3秒轮询
}

/**
 * 停止轮询
 */
const stopPolling = () => {
  if (pollingTimer) {
    clearInterval(pollingTimer)
    pollingTimer = null
  }
}

// 页面加载
onLoad((options) => {
  sessionId.value = options.sessionId || ''
  targetUsername.value = decodeURIComponent(options.targetUsername || '')
})

// 页面显示
onShow(() => {
  if (sessionId.value) {
    currentPage.value = 1
    fetchMessages()
    markAsRead()
    startPolling()
  }
})

// 页面隐藏
onHide(() => {
  stopPolling()
})

// 组件卸载
onUnmounted(() => {
  stopPolling()
})
</script>

<style lang="scss" scoped>
// 颜色变量
$primary-color: #FF6B35;
$text-primary: #333333;
$text-secondary: #666666;
$text-placeholder: #999999;
$bg-page: #F5F6F8;
$bg-card: #FFFFFF;
$border-color: #EEEEEE;

.page-container {
  min-height: 100vh;
  background: $bg-page;
  display: flex;
  flex-direction: column;
}

// 消息列表
.message-scroll {
  flex: 1;
  padding: 24rpx;
  padding-bottom: calc(140rpx + env(safe-area-inset-bottom));
  box-sizing: border-box;
}

.load-more {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24rpx;
}

.load-more-text {
  font-size: 24rpx;
  color: $text-placeholder;
}

.message-item {
  margin-bottom: 32rpx;
}

.msg-row {
  display: flex;
  flex-direction: row;
  align-items: flex-start;
  gap: 16rpx;
}

.other-row {
  justify-content: flex-start;
}

.self-row {
  justify-content: flex-end;
}

// 头像
.avatar-wrap {
  flex-shrink: 0;
}

.avatar-img {
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
}

.avatar-placeholder {
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
  background: #F0F0F0;
  display: flex;
  align-items: center;
  justify-content: center;
}

// 消息内容
.message-content {
  display: flex;
  flex-direction: column;
  max-width: 65%;
  gap: 8rpx;
}

.other-content {
  align-items: flex-start;
}

.self-content {
  align-items: flex-end;
}

// 气泡
.bubble {
  padding: 20rpx 28rpx;
  border-radius: 20rpx;
  font-size: 30rpx;
  line-height: 1.5;
  word-break: break-all;
}

.other-bubble {
  background: $bg-card;
  color: $text-primary;
  border-top-left-radius: 6rpx;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.04);
}

.self-bubble {
  background: $primary-color;
  color: #FFFFFF;
  border-top-right-radius: 6rpx;
}

// 图片消息
.image-bubble {
  max-width: 400rpx;
  min-width: 200rpx;
  border-radius: 16rpx;
  overflow: hidden;
  background: $bg-card;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.04);
}

.msg-image {
  width: 400rpx;
  max-width: 100%;
  display: block;
}

.msg-time {
  font-size: 22rpx;
  color: $text-placeholder;
}

// 空状态
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: 150rpx;
}

.empty-text {
  margin-top: 24rpx;
  font-size: 28rpx;
  color: $text-placeholder;
}

.bottom-placeholder {
  height: 20rpx;
}

// 输入区域
.input-area {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: $bg-card;
  padding: 20rpx 24rpx;
  padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
  box-shadow: 0 -2rpx 8rpx rgba(0, 0, 0, 0.04);
}

.input-wrap {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.action-btn {
  flex-shrink: 0;
  width: 64rpx;
  height: 64rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
  
  &:active {
    transform: scale(0.95);
  }
}

.msg-input {
  flex: 1;
  min-width: 0;
  height: 76rpx;
  background: #F5F5F5;
  border-radius: 38rpx;
  padding: 0 28rpx;
  font-size: 30rpx;
  color: $text-primary;
}

.send-btn {
  flex-shrink: 0;
  height: 72rpx;
  padding: 0 32rpx;
  background: $primary-color;
  border-radius: 36rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
  
  &:active {
    transform: scale(0.96);
  }
  
  &.disabled {
    background: #CCCCCC;
  }
}

.send-text {
  font-size: 28rpx;
  color: #FFFFFF;
  font-weight: 500;
}
</style>
