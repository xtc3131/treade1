<template>
  <view class="page-container">
    <!-- 顶部导航 -->
    <up-navbar 
      title="反馈详情" 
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
      
      <template v-else-if="detail">
        <!-- 反馈信息卡片 -->
        <view class="detail-card">
          <view class="card-header">
            <view class="type-tag">
              <text>{{ detail.typeName }}</text>
            </view>
            <view :class="['status-tag', getStatusClass(detail.status)]">
              <text>{{ detail.statusName }}</text>
            </view>
          </view>
          
          <view class="card-section">
            <view class="section-label">反馈内容</view>
            <view class="section-content">
              <text class="content-text">{{ detail.content }}</text>
            </view>
          </view>
          
          <!-- 截图 -->
          <view v-if="imageList.length > 0" class="card-section">
            <view class="section-label">截图</view>
            <view class="image-list">
              <image 
                v-for="(img, index) in imageList" 
                :key="index"
                :src="img"
                mode="aspectFill"
                class="preview-image"
                @click="previewImage(index)"
              ></image>
            </view>
          </view>
          
          <view class="card-footer">
            <up-icon name="clock" size="24" color="#999"></up-icon>
            <text class="time-text">{{ formatTime(detail.createTime) }}</text>
          </view>
        </view>
        
        <!-- 管理员回复 -->
        <view v-if="detail.reply" class="reply-card">
          <view class="reply-header">
            <view class="reply-icon">
              <up-icon name="chat" color="#FF6B35" size="32"></up-icon>
            </view>
            <text class="reply-title">管理员回复</text>
          </view>
          <view class="reply-content">
            <text>{{ detail.reply }}</text>
          </view>
          <view class="reply-footer">
            <up-icon name="clock" size="24" color="#999"></up-icon>
            <text class="time-text">{{ formatTime(detail.replyTime) }}</text>
          </view>
        </view>
        
        <!-- 无回复提示 -->
        <view v-else class="no-reply">
          <view class="no-reply-icon">
            <up-icon name="clock" color="#999" size="48"></up-icon>
          </view>
          <text class="no-reply-text">等待管理员处理中...</text>
          <text class="no-reply-tip">我们会尽快处理您的反馈</text>
        </view>
      </template>
      
      <!-- 空状态 -->
      <view v-else class="empty-state">
        <up-icon name="info-circle" size="100" color="#ddd"></up-icon>
        <text class="empty-text">反馈不存在</text>
      </view>
      
      <!-- 底部安全区 -->
      <view class="safe-bottom"></view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getFeedbackDetail } from '@/apis/feedback.js'
import { getFullFileUrl } from '@/utils/fileUtils.js'

const feedbackId = ref(null)
const detail = ref(null)
const loading = ref(false)

const imageList = computed(() => {
  if (!detail.value || !detail.value.images) return []
  if (Array.isArray(detail.value.images)) {
    return detail.value.images.map(img => getFullFileUrl(img))
  }
  try {
    const images = JSON.parse(detail.value.images)
    return images.map(img => getFullFileUrl(img))
  } catch (e) {
    return []
  }
})

const getStatusClass = (status) => {
  const classMap = { 0: 'pending', 1: 'processing', 2: 'completed' }
  return classMap[status] || 'pending'
}

const formatTime = (timeStr) => {
  if (!timeStr) return ''
  return timeStr.substring(0, 16).replace('T', ' ')
}

const fetchDetail = () => {
  if (!feedbackId.value) return
  
  loading.value = true
  
  getFeedbackDetail(feedbackId.value, {
    onSuccess: (res) => {
      detail.value = res
      loading.value = false
    },
    onError: () => {
      loading.value = false
    }
  })
}

const previewImage = (index) => {
  uni.previewImage({
    current: index,
    urls: imageList.value
  })
}

onLoad((options) => {
  if (options.id) {
    feedbackId.value = options.id
    fetchDetail()
  }
})

onMounted(() => {
  if (feedbackId.value) {
    fetchDetail()
  }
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

// 详情卡片
.detail-card {
  margin: 24rpx;
  background: $bg-card;
  border-radius: 16rpx;
  padding: 24rpx;
  box-shadow: $shadow-sm;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24rpx;
  padding-bottom: 20rpx;
  border-bottom: 1rpx solid $border-color;
}

.type-tag {
  padding: 8rpx 20rpx;
  background: rgba($primary-color, 0.1);
  border-radius: 8rpx;
  
  text {
    font-size: 26rpx;
    color: $primary-color;
  }
}

.status-tag {
  padding: 8rpx 20rpx;
  border-radius: 8rpx;
  
  text {
    font-size: 26rpx;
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

.card-section {
  margin-bottom: 24rpx;
}

.section-label {
  font-size: 26rpx;
  color: $text-placeholder;
  margin-bottom: 12rpx;
}

.section-content {
  background: #F5F5F5;
  border-radius: 12rpx;
  padding: 20rpx;
}

.content-text {
  font-size: 28rpx;
  color: $text-primary;
  line-height: 1.6;
}

.image-list {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.preview-image {
  width: 200rpx;
  height: 200rpx;
  border-radius: 12rpx;
  background: #F0F0F0;
}

.card-footer {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding-top: 16rpx;
  border-top: 1rpx solid $border-color;
}

.time-text {
  font-size: 24rpx;
  color: $text-placeholder;
}

// 回复卡片
.reply-card {
  margin: 0 24rpx 24rpx;
  background: $bg-card;
  border-radius: 16rpx;
  padding: 24rpx;
  box-shadow: $shadow-sm;
}

.reply-header {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-bottom: 20rpx;
}

.reply-icon {
  width: 56rpx;
  height: 56rpx;
  background: rgba($primary-color, 0.1);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.reply-title {
  font-size: 30rpx;
  color: $primary-color;
  font-weight: 500;
}

.reply-content {
  background: rgba($primary-color, 0.05);
  border-radius: 12rpx;
  padding: 20rpx;
  margin-bottom: 16rpx;
  
  text {
    font-size: 28rpx;
    color: $text-primary;
    line-height: 1.6;
  }
}

.reply-footer {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 8rpx;
}

// 无回复
.no-reply {
  margin: 0 24rpx 24rpx;
  background: $bg-card;
  border-radius: 16rpx;
  padding: 60rpx 24rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  box-shadow: $shadow-sm;
}

.no-reply-icon {
  width: 100rpx;
  height: 100rpx;
  background: #F5F5F5;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 20rpx;
}

.no-reply-text {
  font-size: 30rpx;
  color: $text-secondary;
  margin-bottom: 8rpx;
}

.no-reply-tip {
  font-size: 26rpx;
  color: $text-placeholder;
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
