<template>
  <view class="page-container">
    <up-navbar 
      title="我的评价" 
      :safeAreaInsetTop="true"
      :placeholder="true"
      :autoBack="true"
    ></up-navbar>

    <!-- 标签页切换 -->
    <view class="tab-header">
      <view 
        class="tab-item" 
        :class="{ active: activeTab === 'received' }"
        @click="switchTab('received')"
      >
        <text>收到的评价</text>
      </view>
      <view 
        class="tab-item" 
        :class="{ active: activeTab === 'sent' }"
        @click="switchTab('sent')"
      >
        <text>发出的评价</text>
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
          <!-- 商品信息 -->
          <view class="goods-info" @click="goToGoods(item.goodsId)">
            <image 
              :src="getImageUrl(item.goodsImage)" 
              class="goods-image" 
              mode="aspectFill"
            ></image>
            <view class="goods-detail">
              <text class="goods-title">{{ item.goodsTitle || '商品已删除' }}</text>
              <text class="order-no">订单号：{{ item.orderNo }}</text>
            </view>
          </view>

          <!-- 评价信息 -->
          <view class="review-info">
            <!-- 用户信息 -->
            <view class="user-row">
              <text class="user-label">
                {{ activeTab === 'received' ? '买家' : '卖家' }}：
              </text>
              <text class="user-name">
                {{ activeTab === 'received' ? item.buyerNameMasked : item.sellerName }}
              </text>
              <text class="review-time">{{ formatTime(item.createTime) }}</text>
            </view>

            <!-- 评分展示 -->
            <view class="score-row">
              <view class="score-item">
                <text class="score-label">诚信度</text>
                <view class="stars">
                  <up-icon 
                    v-for="i in 5" 
                    :key="i"
                    :name="i <= item.integrityScore ? 'star-fill' : 'star'" 
                    size="28" 
                    :color="i <= item.integrityScore ? '#FF6B35' : '#ddd'"
                  ></up-icon>
                </view>
              </view>
              <view class="score-item">
                <text class="score-label">描述相符</text>
                <view class="stars">
                  <up-icon 
                    v-for="i in 5" 
                    :key="i"
                    :name="i <= item.descriptionScore ? 'star-fill' : 'star'" 
                    size="28" 
                    :color="i <= item.descriptionScore ? '#FF6B35' : '#ddd'"
                  ></up-icon>
                </view>
              </view>
              <view class="score-item">
                <text class="score-label">配送服务</text>
                <view class="stars">
                  <up-icon 
                    v-for="i in 5" 
                    :key="i"
                    :name="i <= item.deliveryScore ? 'star-fill' : 'star'" 
                    size="28" 
                    :color="i <= item.deliveryScore ? '#FF6B35' : '#ddd'"
                  ></up-icon>
                </view>
              </view>
            </view>

            <!-- 综合评分 -->
            <view class="avg-row">
              <text class="avg-label">综合评分</text>
              <text class="avg-score">{{ item.avgScore }}</text>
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
      </view>

      <!-- 加载状态 -->
      <view class="loading-status">
        <up-loadmore :status="loadStatus" />
      </view>

      <!-- 空状态 -->
      <view class="empty-state" v-if="!loading && reviewList.length === 0">
        <up-empty 
          mode="data" 
          :text="activeTab === 'received' ? '暂无收到的评价' : '暂无发出的评价'"
        ></up-empty>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import { getReceivedReviews, getSentReviews } from '@/apis/review.js'
import { getFullFileUrl } from '@/utils/fileUtils.js'

const activeTab = ref('received')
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

// 获取图片完整URL
function getImageUrl(path) {
  return getFullFileUrl(path)
}

// 格式化时间
function formatTime(time) {
  if (!time) return '-'
  const date = new Date(time)
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${month}-${day} ${hours}:${minutes}`
}

// 切换标签页
function switchTab(tab) {
  if (activeTab.value === tab) return
  activeTab.value = tab
  currentPage.value = 1
  reviewList.value = []
  hasMore.value = true
  fetchReviews()
}

// 获取评价列表
function fetchReviews() {
  if (loading.value) return
  loading.value = true

  const params = {
    current: currentPage.value,
    size: pageSize.value
  }

  const apiFunc = activeTab.value === 'received' ? getReceivedReviews : getSentReviews

  apiFunc(params, {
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

// 跳转商品详情
function goToGoods(goodsId) {
  if (goodsId) {
    uni.navigateTo({ url: `/pages/goods/detail?id=${goodsId}` })
  }
}

onShow(() => {
  currentPage.value = 1
  reviewList.value = []
  hasMore.value = true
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

// 标签页
.tab-header {
  display: flex;
  background: $bg-card;
  border-bottom: 1rpx solid $border-color;
}

.tab-item {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 28rpx 0;
  position: relative;
  
  text {
    font-size: 28rpx;
    color: $text-secondary;
  }
  
  &.active {
    text {
      color: $primary-color;
      font-weight: 600;
    }
    
    &::after {
      content: '';
      position: absolute;
      bottom: 0;
      left: 50%;
      transform: translateX(-50%);
      width: 80rpx;
      height: 4rpx;
      background: $primary-color;
      border-radius: 2rpx;
    }
  }
}

// 评价列表
.review-list {
  height: calc(100vh - 180rpx);
  padding: 24rpx;
}

.review-card {
  background: $bg-card;
  border-radius: 16rpx;
  padding: 24rpx;
  margin-bottom: 24rpx;
}

// 商品信息
.goods-info {
  display: flex;
  gap: 20rpx;
  padding-bottom: 20rpx;
  border-bottom: 1rpx solid $border-color;
}

.goods-image {
  width: 120rpx;
  height: 120rpx;
  border-radius: 12rpx;
  background: $bg-page;
}

.goods-detail {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.goods-title {
  font-size: 28rpx;
  color: $text-primary;
  font-weight: 500;
  margin-bottom: 8rpx;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.order-no {
  font-size: 22rpx;
  color: $text-placeholder;
}

// 评价信息
.review-info {
  padding-top: 20rpx;
}

.user-row {
  display: flex;
  align-items: center;
  margin-bottom: 16rpx;
}

.user-label {
  font-size: 24rpx;
  color: $text-secondary;
}

.user-name {
  font-size: 24rpx;
  color: $text-primary;
  font-weight: 500;
}

.review-time {
  margin-left: auto;
  font-size: 22rpx;
  color: $text-placeholder;
}

// 评分展示
.score-row {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
  margin-bottom: 16rpx;
}

.score-item {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.score-label {
  font-size: 24rpx;
  color: $text-secondary;
  width: 100rpx;
}

.stars {
  display: flex;
  gap: 4rpx;
}

// 综合评分
.avg-row {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-bottom: 16rpx;
  padding: 16rpx;
  background: rgba($primary-color, 0.05);
  border-radius: 12rpx;
}

.avg-label {
  font-size: 24rpx;
  color: $text-secondary;
}

.avg-score {
  font-size: 36rpx;
  font-weight: 700;
  color: $primary-color;
  font-family: 'DIN', 'Helvetica Neue', sans-serif;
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
