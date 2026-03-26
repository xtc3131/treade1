<template>
  <view class="page-container">
    <!-- 顶部导航 -->
    <up-navbar 
      title="平台公告" 
      :safeAreaInsetTop="true"
      :placeholder="true"
      :autoBack="true"
    ></up-navbar>
    
    <!-- 公告列表 -->
    <scroll-view 
      class="notice-scroll"
      scroll-y
      :refresher-enabled="true"
      :refresher-triggered="refreshing"
      @refresherrefresh="onRefresh"
    >
      <view class="notice-list" v-if="noticeList.length > 0">
        <view 
          v-for="item in noticeList" 
          :key="item.id" 
          class="notice-item"
          @click="goDetail(item.id)"
        >
          <view class="notice-icon">
            <up-icon name="bell" color="#FF6B35" size="40"></up-icon>
          </view>
          <view class="notice-info">
            <text class="notice-title">{{ item.title }}</text>
            <text class="notice-time">{{ formatTime(item.createTime) }}</text>
          </view>
          <up-icon name="arrow-right" color="#ccc" size="28"></up-icon>
        </view>
      </view>
      
      <!-- 空状态 -->
      <view v-else-if="!loading" class="empty-state">
        <up-icon name="bell" size="120" color="#ddd"></up-icon>
        <text class="empty-text">暂无公告</text>
      </view>
      
      <!-- 底部安全区 -->
      <view class="safe-bottom"></view>
    </scroll-view>
    
    <!-- 加载中 -->
    <view v-if="loading && noticeList.length === 0" class="loading-state">
      <up-loading-icon size="48" color="#FF6B35"></up-loading-icon>
      <text>加载中...</text>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getNoticeList } from '@/apis/notice.js'

const noticeList = ref([])
const loading = ref(false)
const refreshing = ref(false)

const formatTime = (timeStr) => {
  if (!timeStr) return ''
  
  const date = new Date(timeStr)
  const now = new Date()
  
  // 今天
  if (date.toDateString() === now.toDateString()) {
    return '今天 ' + timeStr.substring(11, 16)
  }
  
  // 昨天
  const yesterday = new Date(now)
  yesterday.setDate(yesterday.getDate() - 1)
  if (date.toDateString() === yesterday.toDateString()) {
    return '昨天 ' + timeStr.substring(11, 16)
  }
  
  // 今年
  if (date.getFullYear() === now.getFullYear()) {
    return timeStr.substring(5, 16)
  }
  
  return timeStr.substring(0, 16)
}

const fetchNoticeList = () => {
  loading.value = true
  
  getNoticeList({
    onSuccess: (res) => {
      noticeList.value = (res || []).sort((a, b) => {
        return new Date(b.createTime) - new Date(a.createTime)
      })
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
  fetchNoticeList()
}

const goDetail = (id) => {
  uni.navigateTo({
    url: `/pages/notice/detail?id=${id}`
  })
}

onMounted(() => {
  fetchNoticeList()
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

// 公告列表
.notice-scroll {
  height: 100vh;
}

.notice-list {
  padding: 24rpx;
}

.notice-item {
  display: flex;
  align-items: center;
  padding: 28rpx;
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

.notice-icon {
  width: 80rpx;
  height: 80rpx;
  background: rgba($primary-color, 0.1);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.notice-info {
  flex: 1;
  overflow: hidden;
}

.notice-title {
  display: block;
  font-size: 30rpx;
  color: $text-primary;
  font-weight: 500;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-bottom: 8rpx;
}

.notice-time {
  display: block;
  font-size: 24rpx;
  color: $text-placeholder;
}

// 加载状态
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
  height: env(safe-area-inset-bottom);
}
</style>
