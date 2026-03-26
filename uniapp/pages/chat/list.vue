<template>
  <view class="page-container">
    <!-- 顶部导航 -->
    <up-navbar 
      title="消息" 
      :safeAreaInsetTop="true"
      :placeholder="true"
      :autoBack="false"
      leftIcon=""
    ></up-navbar>
    
    <!-- 会话列表 -->
    <scroll-view 
      class="session-scroll"
      scroll-y 
      refresher-enabled
      :refresher-triggered="refreshing"
      @refresherrefresh="onRefresh"
    >
      <view class="session-list" v-if="sessionList.length > 0">
        <view 
          v-for="session in sessionList" 
          :key="session.id"
          class="session-item"
          @click="goToChat(session)"
        >
          <!-- 头像 -->
          <view class="avatar-wrap">
            <image 
              v-if="getAvatarUrl(session.targetAvatar)"
              :src="getAvatarUrl(session.targetAvatar)" 
              mode="aspectFill"
              class="avatar-img"
            ></image>
            <view v-else class="avatar-placeholder">
              <up-icon name="account" size="40" color="#999"></up-icon>
            </view>
            <!-- 未读角标 -->
            <view v-if="session.unreadCount > 0" class="unread-badge">
              <text>{{ session.unreadCount > 99 ? '99+' : session.unreadCount }}</text>
            </view>
          </view>
          
          <!-- 会话信息 -->
          <view class="session-info">
            <view class="info-top">
              <text class="username">{{ session.targetUsername }}</text>
              <text class="time">{{ formatTime(session.lastTime) }}</text>
            </view>
            <view class="info-bottom">
              <view v-if="session.targetCollege" class="college-tag">
                <text>{{ session.targetCollege }}</text>
              </view>
              <text class="last-msg">{{ session.lastMessage || '暂无消息' }}</text>
            </view>
          </view>
          
          <up-icon name="arrow-right" size="28" color="#ccc"></up-icon>
        </view>
      </view>
      
      <!-- 空状态 -->
      <view v-else-if="!loading" class="empty-state">
        <up-icon name="chat" size="120" color="#ddd"></up-icon>
        <text class="empty-text">暂无消息</text>
      </view>
      
      <!-- 底部安全区 -->
      <view class="safe-bottom"></view>
    </scroll-view>
    
    <!-- 加载中 -->
    <view v-if="loading && sessionList.length === 0" class="loading-state">
      <up-loading-icon size="48" color="#FF6B35"></up-loading-icon>
      <text>加载中...</text>
    </view>
    
    <!-- 底部导航栏 -->
    <CustomTabbar />
  </view>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { onShow, onHide } from '@dcloudio/uni-app'
import { getSessionList } from '@/apis/chat.js'
import { getFullFileUrl } from '@/utils/fileUtils.js'
import CustomTabbar from '@/components/common/CustomTabbar.vue'

const sessionList = ref([])
const loading = ref(false)
const refreshing = ref(false)
let pollingTimer = null

const getAvatarUrl = (avatar) => getFullFileUrl(avatar)

const formatTime = (timeStr) => {
  if (!timeStr) return ''
  
  const date = new Date(timeStr)
  const now = new Date()
  
  if (date.toDateString() === now.toDateString()) {
    return timeStr.substring(11, 16)
  }
  
  const yesterday = new Date(now)
  yesterday.setDate(yesterday.getDate() - 1)
  if (date.toDateString() === yesterday.toDateString()) {
    return '昨天'
  }
  
  const diff = now - date
  if (diff < 7 * 24 * 60 * 60 * 1000) {
    const days = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
    return days[date.getDay()]
  }
  
  return timeStr.substring(5, 10)
}

const fetchSessionList = (showLoading = true) => {
  if (showLoading && sessionList.value.length === 0) {
    loading.value = true
  }
  
  getSessionList({
    showDefaultMsg: false,
    onSuccess: (res) => {
      sessionList.value = res || []
      loading.value = false
      refreshing.value = false
    },
    onError: () => {
      loading.value = false
      refreshing.value = false
    }
  })
}

const onRefresh = () => {
  refreshing.value = true
  fetchSessionList(false)
}

const goToChat = (session) => {
  uni.navigateTo({
    url: `/pages/chat/detail?sessionId=${session.id}&targetUsername=${encodeURIComponent(session.targetUsername)}`
  })
}

const startPolling = () => {
  stopPolling()
  pollingTimer = setInterval(() => {
    fetchSessionList(false)
  }, 5000)
}

const stopPolling = () => {
  if (pollingTimer) {
    clearInterval(pollingTimer)
    pollingTimer = null
  }
}

onShow(() => {
  fetchSessionList()
  startPolling()
})

onHide(() => { stopPolling() })
onUnmounted(() => { stopPolling() })
onMounted(() => { fetchSessionList() })
</script>

<style lang="scss" scoped>
$primary-color: #FF6B35;
$text-primary: #333333;
$text-secondary: #666666;
$text-placeholder: #999999;
$bg-page: #F8F8F8;
$bg-card: #FFFFFF;
$border-color: #EEEEEE;
$shadow-sm: 0 2rpx 12rpx rgba(0, 0, 0, 0.06);

.page-container {
  min-height: 100vh;
  background: $bg-page;
  padding-bottom: 120rpx;
}

.session-scroll {
  height: calc(100vh - 120rpx);
}

.session-list {
  padding: 24rpx;
}

.session-item {
  display: flex;
  align-items: center;
  padding: 24rpx;
  background: $bg-card;
  border-radius: 16rpx;
  margin-bottom: 16rpx;
  gap: 20rpx;
  box-shadow: $shadow-sm;
  transition: all 0.2s;
  
  &:active {
    transform: scale(0.99);
  }
}

.avatar-wrap {
  position: relative;
  flex-shrink: 0;
}

.avatar-img {
  width: 96rpx;
  height: 96rpx;
  border-radius: 50%;
}

.avatar-placeholder {
  width: 96rpx;
  height: 96rpx;
  border-radius: 50%;
  background: #F5F5F5;
  display: flex;
  align-items: center;
  justify-content: center;
}

.unread-badge {
  position: absolute;
  top: -8rpx;
  right: -8rpx;
  min-width: 36rpx;
  height: 36rpx;
  padding: 0 10rpx;
  background: #E74C3C;
  border-radius: 18rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  
  text {
    font-size: 22rpx;
    color: #fff;
    font-weight: 500;
  }
}

.session-info {
  flex: 1;
  overflow: hidden;
}

.info-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12rpx;
}

.username {
  font-size: 30rpx;
  font-weight: 500;
  color: $text-primary;
}

.time {
  font-size: 24rpx;
  color: $text-placeholder;
}

.info-bottom {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.college-tag {
  padding: 4rpx 12rpx;
  background: rgba($primary-color, 0.1);
  border-radius: 8rpx;
  flex-shrink: 0;
  
  text {
    font-size: 22rpx;
    color: $primary-color;
  }
}

.last-msg {
  font-size: 26rpx;
  color: $text-placeholder;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  flex: 1;
}

.loading-state {
  position: fixed;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 20rpx;
  
  text {
    font-size: 28rpx;
    color: $text-placeholder;
  }
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: 200rpx;
}

.empty-text {
  margin-top: 24rpx;
  font-size: 30rpx;
  color: $text-secondary;
}

.safe-bottom {
  height: env(safe-area-inset-bottom);
}
</style>
