<template>
  <view class="page-container">
    <up-navbar 
      title="卖家评价" 
      :safeAreaInsetTop="true"
      :placeholder="true"
      :autoBack="true"
    ></up-navbar>

    <!-- 卖家信息和评分概览 -->
    <view class="seller-header" v-if="sellerScore">
      <view class="seller-info">
        <view class="seller-avatar">
          <up-icon name="account-fill" size="60" color="#FF6B35"></up-icon>
        </view>
        <view class="seller-detail">
          <text class="seller-name">{{ sellerName }}</text>
          <view class="total-score">
            <up-icon name="star-fill" size="32" color="#FF6B35"></up-icon>
            <text class="score-value">{{ sellerScore.totalAvg }}</text>
            <text class="review-count">{{ sellerScore.reviewCount }}条评价</text>
          </view>
        </view>
      </view>
      
      <!-- 评分详情 -->
      <view class="score-detail">
        <view class="score-item">
          <text class="score-label">诚信度</text>
          <view class="score-bar">
            <view class="bar-fill" :style="{ width: (sellerScore.integrityAvg / 5 * 100) + '%' }"></view>
          </view>
          <text class="score-num">{{ sellerScore.integrityAvg }}</text>
        </view>
        <view class="score-item">
          <text class="score-label">描述相符</text>
          <view class="score-bar">
            <view class="bar-fill" :style="{ width: (sellerScore.descriptionAvg / 5 * 100) + '%' }"></view>
          </view>
          <text class="score-num">{{ sellerScore.descriptionAvg }}</text>
        </view>
        <view class="score-item">
          <text class="score-label">配送服务</text>
          <view class="score-bar">
            <view class="bar-fill" :style="{ width: (sellerScore.deliveryAvg / 5 * 100) + '%' }"></view>
          </view>
          <text class="score-num">{{ sellerScore.deliveryAvg }}</text>
        </view>
      </view>
    </view>

    <!-- 评价列表 -->
    <scroll-view 
      class="review-list"
      scroll-y
      @scrolltolower="loadMore"
    >
      <view v-if="reviewList.length > 0">
        <view class="review-card" v-for="item in reviewList" :key="item.id">
          <!-- 用户信息 -->
          <view class="review-header">
            <view class="user-info">
              <view class="user-avatar">
                <up-icon name="account" size="36" color="#999"></up-icon>
              </view>
              <text class="user-name">{{ item.buyerNameMasked }}</text>
            </view>
            <text class="review-time">{{ formatTime(item.createTime) }}</text>
          </view>

          <!-- 评分 -->
          <view class="review-scores">
            <view class="stars">
              <up-icon 
                v-for="i in 5" 
                :key="i"
                :name="i <= Math.round(item.avgScore) ? 'star-fill' : 'star'" 
                size="28" 
                :color="i <= Math.round(item.avgScore) ? '#FF6B35' : '#ddd'"
              ></up-icon>
            </view>
            <text class="avg-score">{{ item.avgScore }}分</text>
          </view>

          <!-- 评价内容 -->
          <view class="review-content" v-if="item.content">
            <text>{{ item.content }}</text>
          </view>
          <view class="review-content empty" v-else>
            <text>该用户未填写评价内容</text>
          </view>
        </view>
      </view>

      <!-- 加载状态 -->
      <view class="loading-status">
        <up-loadmore :status="loadStatus" />
      </view>

      <!-- 空状态 -->
      <view class="empty-state" v-if="!loading && reviewList.length === 0">
        <up-empty mode="data" text="该卖家暂无评价"></up-empty>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getSellerScore, getSellerReviews } from '@/apis/review.js'

const sellerId = ref('')
const sellerName = ref('')
const sellerScore = ref(null)
const reviewList = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const hasMore = ref(true)

// 加载状态
const loadStatus = computed(() => {
  if (loading.value) return 'loading'
  if (!hasMore.value) return 'nomore'
  return 'loadmore'
})

// 格式化时间
function formatTime(time) {
  if (!time) return '-'
  const date = new Date(time)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

// 获取卖家评分
function fetchSellerScore() {
  if (!sellerId.value) return
  getSellerScore(sellerId.value, {
    showDefaultMsg: false,
    onSuccess: (res) => {
      sellerScore.value = res
    }
  })
}

// 获取评价列表
function fetchReviews() {
  if (loading.value || !sellerId.value) return
  loading.value = true

  getSellerReviews(sellerId.value, {
    current: currentPage.value,
    size: pageSize.value
  }, {
    showDefaultMsg: false,
    onSuccess: (res) => {
      const records = res.records || []
      if (currentPage.value === 1) {
        reviewList.value = records
      } else {
        reviewList.value = [...reviewList.value, ...records]
      }
      total.value = res.total || 0
      hasMore.value = reviewList.value.length < total.value
      loading.value = false
    },
    onError: () => {
      loading.value = false
    }
  })
}

// 加载更多
function loadMore() {
  if (!hasMore.value || loading.value) return
  currentPage.value++
  fetchReviews()
}

onLoad((options) => {
  sellerId.value = options.sellerId || ''
  sellerName.value = decodeURIComponent(options.sellerName || '卖家')
  fetchSellerScore()
  fetchReviews()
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

.page-container {
  min-height: 100vh;
  background: $bg-page;
}

// 卖家信息头部
.seller-header {
  background: $bg-card;
  padding: 32rpx;
  margin-bottom: 20rpx;
}

.seller-info {
  display: flex;
  align-items: center;
  gap: 20rpx;
  margin-bottom: 28rpx;
}

.seller-avatar {
  width: 88rpx;
  height: 88rpx;
  background: rgba($primary-color, 0.1);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.seller-detail {
  flex: 1;
}

.seller-name {
  display: block;
  font-size: 32rpx;
  font-weight: 600;
  color: $text-primary;
  margin-bottom: 8rpx;
}

.total-score {
  display: flex;
  align-items: center;
  gap: 8rpx;
}

.total-score .score-value {
  font-size: 36rpx;
  font-weight: 700;
  color: $primary-color;
  font-family: 'DIN', 'Helvetica Neue', sans-serif;
}

.total-score .review-count {
  font-size: 24rpx;
  color: $text-secondary;
  margin-left: 8rpx;
}

// 评分详情
.score-detail {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.score-detail .score-item {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.score-detail .score-label {
  width: 120rpx;
  font-size: 26rpx;
  color: $text-secondary;
}

.score-bar {
  flex: 1;
  height: 12rpx;
  background: #EEEEEE;
  border-radius: 6rpx;
  overflow: hidden;
}

.bar-fill {
  height: 100%;
  background: $primary-color;
  border-radius: 6rpx;
  transition: width 0.3s ease;
}

.score-detail .score-num {
  width: 60rpx;
  font-size: 28rpx;
  font-weight: 600;
  color: $primary-color;
  text-align: right;
  font-family: 'DIN', 'Helvetica Neue', sans-serif;
}

// 评价列表
.review-list {
  height: calc(100vh - 400rpx);
  padding: 0 24rpx;
}

.review-card {
  background: $bg-card;
  border-radius: 16rpx;
  padding: 24rpx;
  margin-bottom: 20rpx;
}

.review-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16rpx;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.user-avatar {
  width: 56rpx;
  height: 56rpx;
  background: $bg-page;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.user-name {
  font-size: 28rpx;
  color: $text-primary;
  font-weight: 500;
}

.review-time {
  font-size: 24rpx;
  color: $text-placeholder;
}

// 评分
.review-scores {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-bottom: 16rpx;
}

.stars {
  display: flex;
  gap: 4rpx;
}

.avg-score {
  font-size: 26rpx;
  color: $primary-color;
  font-weight: 500;
}

// 评价内容
.review-content {
  background: $bg-page;
  padding: 20rpx;
  border-radius: 12rpx;
  
  text {
    font-size: 26rpx;
    color: $text-primary;
    line-height: 1.6;
  }
  
  &.empty text {
    color: $text-placeholder;
    font-style: italic;
  }
}

// 加载状态
.loading-status {
  padding: 20rpx 0;
}

// 空状态
.empty-state {
  padding: 100rpx 0;
}
</style>
