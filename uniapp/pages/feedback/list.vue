<template>
  <view class="page-container">
    <!-- 顶部导航 -->
    <up-navbar 
      title="我的反馈" 
      :safeAreaInsetTop="true"
      :placeholder="true"
      :autoBack="true"
    ></up-navbar>
    
    <!-- 反馈列表 -->
    <scroll-view 
      class="feedback-scroll"
      scroll-y
      :refresher-enabled="true"
      :refresher-triggered="refreshing"
      @refresherrefresh="onRefresh"
    >
      <view v-if="feedbackList.length > 0" class="feedback-list">
        <view 
          v-for="item in feedbackList" 
          :key="item.id" 
          class="feedback-item"
          @click="goDetail(item.id)"
        >
          <view class="feedback-header">
            <view class="type-tag">
              <text>{{ item.typeName }}</text>
            </view>
            <view :class="['status-tag', getStatusClass(item.status)]">
              <text>{{ item.statusName }}</text>
            </view>
          </view>
          <view class="feedback-content">
            <text class="content-text">{{ truncateContent(item.content) }}</text>
          </view>
          <view class="feedback-footer">
            <text class="time-text">{{ formatTime(item.createTime) }}</text>
            <up-icon name="arrow-right" color="#ccc" size="24"></up-icon>
          </view>
        </view>
      </view>
      
      <!-- 空状态 -->
      <view v-else-if="!loading" class="empty-state">
        <up-icon name="edit-pen" size="120" color="#ddd"></up-icon>
        <text class="empty-text">暂无反馈记录</text>
        <text class="empty-tip">有问题？点击下方按钮提交反馈</text>
      </view>
      
      <!-- 底部占位 -->
      <view class="bottom-placeholder"></view>
    </scroll-view>
    
    <!-- 加载中 -->
    <view v-if="loading && feedbackList.length === 0" class="loading-state">
      <up-loading-icon size="48" color="#FF6B35"></up-loading-icon>
      <text>加载中...</text>
    </view>
    
    <!-- 提交反馈按钮 -->
    <view class="submit-btn-wrap">
      <view class="submit-btn" @click="goSubmit">
        <up-icon name="edit-pen" size="36" color="#fff"></up-icon>
        <text>提交反馈</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getMyFeedbackList } from '@/apis/feedback.js'

const feedbackList = ref([])
const loading = ref(false)
const refreshing = ref(false)

const getStatusClass = (status) => {
  const classMap = { 0: 'pending', 1: 'processing', 2: 'completed' }
  return classMap[status] || 'pending'
}

const truncateContent = (content) => {
  if (!content) return ''
  return content.length > 50 ? content.substring(0, 50) + '...' : content
}

const formatTime = (timeStr) => {
  if (!timeStr) return ''
  return timeStr.substring(0, 16).replace('T', ' ')
}

const fetchFeedbackList = () => {
  loading.value = true
  
  getMyFeedbackList({
    onSuccess: (res) => {
      feedbackList.value = res || []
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
  fetchFeedbackList()
}

const goDetail = (id) => {
  uni.navigateTo({
    url: `/pages/feedback/detail?id=${id}`
  })
}

const goSubmit = () => {
  uni.navigateTo({
    url: '/pages/feedback/submit'
  })
}

onShow(() => {
  fetchFeedbackList()
})

onMounted(() => {
  fetchFeedbackList()
})
</script>

<style lang="scss" scoped>
$primary-color: #FF6B35;
$success-color: #2ECC71;
$warning-color: #F39C12;
$info-color: #3498DB;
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

// 反馈列表
.feedback-scroll {
  height: 100vh;
}

.feedback-list {
  padding: 24rpx;
  padding-bottom: 0;
}

.feedback-item {
  background: $bg-card;
  border-radius: 16rpx;
  padding: 24rpx;
  margin-bottom: 16rpx;
  box-shadow: $shadow-sm;
  transition: all 0.2s;
  
  &:active {
    transform: scale(0.99);
  }
}

.feedback-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16rpx;
}

.type-tag {
  padding: 6rpx 16rpx;
  background: rgba($primary-color, 0.1);
  border-radius: 8rpx;
  
  text {
    font-size: 24rpx;
    color: $primary-color;
  }
}

.status-tag {
  padding: 6rpx 16rpx;
  border-radius: 8rpx;
  
  text {
    font-size: 24rpx;
  }
  
  &.pending {
    background: rgba($warning-color, 0.1);
    text { color: $warning-color; }
  }
  
  &.processing {
    background: rgba($info-color, 0.1);
    text { color: $info-color; }
  }
  
  &.completed {
    background: rgba($success-color, 0.1);
    text { color: $success-color; }
  }
}

.feedback-content {
  margin-bottom: 16rpx;
}

.content-text {
  font-size: 28rpx;
  color: $text-primary;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
}

.feedback-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.time-text {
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
  padding-top: 180rpx;
}

.empty-text {
  margin-top: 24rpx;
  font-size: 30rpx;
  color: $text-secondary;
}

.empty-tip {
  margin-top: 12rpx;
  font-size: 26rpx;
  color: $text-placeholder;
}

.bottom-placeholder {
  height: calc(140rpx + env(safe-area-inset-bottom));
}

// 提交按钮
.submit-btn-wrap {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 20rpx 32rpx;
  padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
  background: $bg-card;
  box-shadow: 0 -2rpx 12rpx rgba(0, 0, 0, 0.06);
}

.submit-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  height: 88rpx;
  background: $primary-color;
  border-radius: 44rpx;
  transition: all 0.2s;
  
  &:active {
    transform: scale(0.98);
  }
  
  text {
    font-size: 32rpx;
    color: #fff;
    font-weight: 500;
  }
}
</style>
