<template>
  <view class="page-container">
    <!-- 顶部导航 -->
    <up-navbar 
      title="公告详情" 
      :safeAreaInsetTop="true"
      :placeholder="true"
      :autoBack="true"
    ></up-navbar>
    
    <!-- 内容区域 -->
    <scroll-view class="content-scroll" scroll-y>
      <!-- 加载中 -->
      <view v-if="loading" class="loading-state">
        <up-loading-icon size="48" color="#FF6B35"></up-loading-icon>
        <text>加载中...</text>
      </view>
      
      <!-- 公告内容 -->
      <view v-else-if="notice" class="notice-detail">
        <view class="notice-header">
          <view class="notice-icon">
            <up-icon name="bell" color="#FF6B35" size="48"></up-icon>
          </view>
          <text class="notice-title">{{ notice.title }}</text>
          <view class="notice-meta">
            <up-icon name="clock" size="24" color="#999"></up-icon>
            <text class="notice-time">{{ formatTime(notice.createTime) }}</text>
          </view>
        </view>
        
        <view class="notice-divider"></view>
        
        <view class="notice-content">
          <rich-text :nodes="formatContent(notice.content)"></rich-text>
        </view>
      </view>
      
      <!-- 空状态 -->
      <view v-else class="empty-state">
        <up-icon name="info-circle" size="100" color="#ddd"></up-icon>
        <text class="empty-text">公告不存在</text>
      </view>
      
      <!-- 底部安全区 -->
      <view class="safe-bottom"></view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getNoticeDetail } from '@/apis/notice.js'

const notice = ref(null)
const loading = ref(false)
const noticeId = ref(null)

const formatTime = (timeStr) => {
  if (!timeStr) return ''
  return timeStr.substring(0, 16).replace('T', ' ')
}

const formatContent = (content) => {
  if (!content) return ''
  return content.replace(/\n/g, '<br/>')
}

const fetchNoticeDetail = () => {
  if (!noticeId.value) return
  
  loading.value = true
  
  getNoticeDetail(noticeId.value, {
    onSuccess: (res) => {
      notice.value = res
      loading.value = false
    },
    onError: () => {
      loading.value = false
    }
  })
}

onLoad((options) => {
  if (options.id) {
    noticeId.value = options.id
    fetchNoticeDetail()
  }
})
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
}

// 内容滚动区
.content-scroll {
  height: 100vh;
}

// 加载状态
.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: 200rpx;
  gap: 20rpx;
  
  text {
    font-size: 28rpx;
    color: $text-placeholder;
  }
}

// 公告详情
.notice-detail {
  margin: 24rpx;
  background: $bg-card;
  border-radius: 16rpx;
  padding: 32rpx;
  box-shadow: $shadow-sm;
}

.notice-header {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}

.notice-icon {
  width: 100rpx;
  height: 100rpx;
  background: rgba($primary-color, 0.1);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 24rpx;
}

.notice-title {
  font-size: 36rpx;
  color: $text-primary;
  font-weight: 600;
  line-height: 1.4;
  margin-bottom: 16rpx;
}

.notice-meta {
  display: flex;
  align-items: center;
  gap: 8rpx;
}

.notice-time {
  font-size: 26rpx;
  color: $text-placeholder;
}

.notice-divider {
  height: 1rpx;
  background: $border-color;
  margin: 32rpx 0;
}

.notice-content {
  font-size: 30rpx;
  color: $text-primary;
  line-height: 1.8;
  word-break: break-all;
}

// 空状态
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
  height: calc(40rpx + env(safe-area-inset-bottom));
}
</style>
