<template>
  <view class="page-container">
    <!-- 顶部导航 -->
    <up-navbar 
      title="我卖出的" 
      :safeAreaInsetTop="true"
      :placeholder="true"
      :autoBack="true"
    ></up-navbar>
    
    <!-- 状态筛选标签 -->
    <view class="tabs-container">
      <scroll-view class="tabs-scroll" scroll-x>
        <view class="tabs-inner">
          <view 
            v-for="(tab, index) in tabList" 
            :key="index"
            class="tab-item"
            :class="{ active: currentTab === index }"
            @click="handleTabChange(index)"
          >
            <text>{{ tab.name }}</text>
            <view v-if="currentTab === index" class="tab-line"></view>
          </view>
        </view>
      </scroll-view>
    </view>
    
    <!-- 订单列表 -->
    <scroll-view 
      class="order-scroll"
      scroll-y
      refresher-enabled
      :refresher-triggered="refreshing"
      @refresherrefresh="onRefresh"
      @scrolltolower="onLoadMore"
    >
      <view class="order-list" v-if="orderList.length > 0">
        <view 
          class="order-card" 
          v-for="item in orderList" 
          :key="item.id"
          @click="goDetail(item.id)"
        >
          <view class="card-header">
            <text class="order-no">订单号：{{ item.orderNo }}</text>
            <view class="status-tag" :class="getStatusClass(item.status)">
              <text>{{ getStatusText(item.status) }}</text>
            </view>
          </view>
          
          <view class="goods-row">
            <image :src="getGoodsImage(item.goodsImage)" mode="aspectFill" class="goods-img"></image>
            <view class="goods-info">
              <text class="goods-title">{{ item.goodsTitle }}</text>
              <view class="goods-meta">
                <view class="price-row">
                  <text class="price-symbol">¥</text>
                  <text class="price-value">{{ item.totalAmount }}</text>
                </view>
                <text class="order-time">{{ formatTime(item.createTime) }}</text>
              </view>
            </view>
          </view>

          <!-- 买家信息 -->
          <view class="buyer-section">
            <view class="buyer-row">
              <view class="buyer-avatar">
                <up-icon name="account" size="32" color="#999"></up-icon>
              </view>
              <view class="buyer-info">
                <text class="buyer-name">{{ item.buyerName || '匿名用户' }}</text>
                <text class="buyer-phone" v-if="item.contactPhone">{{ item.contactPhone }}</text>
              </view>
              <view class="call-btn" v-if="item.contactPhone" @click.stop="callBuyer(item.contactPhone)">
                <up-icon name="phone" size="32" color="#FF6B35"></up-icon>
              </view>
            </view>
          </view>
          
          <!-- 配送信息 -->
          <view class="delivery-section">
            <view class="delivery-tag" :class="item.deliveryType === 1 ? 'pickup' : 'delivery'">
              <text>{{ item.deliveryType === 1 ? '自提' : '配送' }}</text>
            </view>
            <text class="delivery-address">{{ item.address }}</text>
          </view>
        </view>
      </view>
      
      <!-- 空状态 -->
      <view v-else-if="!loading" class="empty-state">
        <up-icon name="order" size="120" color="#ddd"></up-icon>
        <text class="empty-text">暂无订单</text>
      </view>
      
      <!-- 加载更多 -->
      <view class="load-more" v-if="orderList.length > 0">
        <view v-if="loadStatus === 'loading'" class="load-status">
          <up-loading-icon size="32" color="#FF6B35"></up-loading-icon>
          <text>加载中...</text>
        </view>
        <text v-else-if="loadStatus === 'nomore'" class="load-status">没有更多了</text>
      </view>
      
      <!-- 底部安全区 -->
      <view class="safe-bottom"></view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import { getSellerOrders } from '@/apis/order.js'
import { getBaseUrl } from '@/config/site.js'

const imageBaseUrl = getBaseUrl().replace('/api', '')

const tabList = [
  { name: '全部' },
  { name: '待支付' },
  { name: '待收货' },
  { name: '已完成' },
  { name: '已取消' }
]

const statusMap = { 0: null, 1: 0, 2: 1, 3: 2, 4: 3 }

const currentTab = ref(0)
const orderList = ref([])
const loading = ref(false)
const refreshing = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const loadStatus = computed(() => {
  if (loading.value) return 'loading'
  if (orderList.value.length >= total.value && total.value > 0) return 'nomore'
  return 'loadmore'
})

const goBack = () => { uni.navigateBack() }

const getGoodsImage = (imagePath) => {
  if (!imagePath) return ''
  if (imagePath.startsWith('http')) return imagePath
  return imageBaseUrl + imagePath
}

const getStatusText = (status) => {
  const map = { 0: '待支付', 1: '待收货', 2: '已完成', 3: '已取消' }
  return map[status] || ''
}

const getStatusClass = (status) => {
  const map = { 0: 'pending', 1: 'shipping', 2: 'completed', 3: 'cancelled' }
  return map[status] || ''
}

const formatTime = (time) => {
  if (!time) return ''
  return time.substring(0, 16).replace('T', ' ')
}

const callBuyer = (phone) => {
  uni.makePhoneCall({ phoneNumber: phone })
}

const fetchOrders = (isRefresh = false) => {
  if (isRefresh) {
    currentPage.value = 1
    orderList.value = []
  }
  
  loading.value = true
  const status = statusMap[currentTab.value]
  
  getSellerOrders({
    current: currentPage.value,
    size: pageSize.value,
    status: status
  }, {
    onSuccess: (res) => {
      if (isRefresh) {
        orderList.value = res.records || []
      } else {
        orderList.value = [...orderList.value, ...(res.records || [])]
      }
      total.value = res.total || 0
      loading.value = false
      refreshing.value = false
    },
    onError: () => {
      loading.value = false
      refreshing.value = false
    }
  })
}

const handleTabChange = (index) => {
  currentTab.value = index
  fetchOrders(true)
}

const onRefresh = () => {
  refreshing.value = true
  fetchOrders(true)
}

const onLoadMore = () => {
  if (loading.value || orderList.value.length >= total.value) return
  currentPage.value++
  fetchOrders()
}

const goDetail = (id) => {
  uni.navigateTo({ url: `/pages/order/detail?id=${id}` })
}

onLoad((options) => {
  if (options.status !== undefined) {
    const statusIndex = Object.keys(statusMap).find(k => statusMap[k] === parseInt(options.status))
    if (statusIndex) currentTab.value = parseInt(statusIndex)
  }
})

onShow(() => { fetchOrders(true) })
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
  display: flex;
  flex-direction: column;
}



// 标签栏
.tabs-container {
  background: $bg-card;
  box-shadow: $shadow-sm;
}

.tabs-scroll {
  white-space: nowrap;
}

.tabs-inner {
  display: inline-flex;
  padding: 0 16rpx;
}

.tab-item {
  position: relative;
  padding: 24rpx 32rpx;
  font-size: 28rpx;
  color: $text-secondary;
  transition: all 0.2s;
  
  &.active {
    color: $primary-color;
    font-weight: 600;
  }
  
  &:active {
    opacity: 0.7;
  }
}

.tab-line {
  position: absolute;
  bottom: 8rpx;
  left: 50%;
  transform: translateX(-50%);
  width: 40rpx;
  height: 6rpx;
  background: $primary-color;
  border-radius: 3rpx;
}

// 订单列表
.order-scroll {
  flex: 1;
}

.order-list {
  padding: 24rpx;
}

.order-card {
  background: $bg-card;
  border-radius: 16rpx;
  padding: 24rpx;
  margin-bottom: 24rpx;
  box-shadow: $shadow-sm;
  transition: all 0.2s;
  
  &:active {
    transform: scale(0.99);
  }
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
  padding-bottom: 16rpx;
  border-bottom: 1rpx solid $border-color;
}

.order-no {
  font-size: 24rpx;
  color: $text-placeholder;
}

.status-tag {
  padding: 6rpx 16rpx;
  border-radius: 20rpx;
  font-size: 24rpx;
  
  &.pending {
    background: rgba($warning-color, 0.1);
    text { color: $warning-color; }
  }
  
  &.shipping {
    background: rgba($info-color, 0.1);
    text { color: $info-color; }
  }
  
  &.completed {
    background: rgba($success-color, 0.1);
    text { color: $success-color; }
  }
  
  &.cancelled {
    background: rgba($text-placeholder, 0.1);
    text { color: $text-placeholder; }
  }
}

// 商品行
.goods-row {
  display: flex;
}

.goods-img {
  width: 160rpx;
  height: 160rpx;
  border-radius: 12rpx;
  flex-shrink: 0;
}

.goods-info {
  flex: 1;
  margin-left: 20rpx;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.goods-title {
  font-size: 28rpx;
  font-weight: 500;
  color: $text-primary;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.goods-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.price-row {
  display: flex;
  align-items: baseline;
}

.price-symbol {
  font-size: 24rpx;
  color: $primary-color;
  font-weight: 600;
}

.price-value {
  font-size: 36rpx;
  color: $primary-color;
  font-weight: 700;
  font-family: 'DIN', 'Helvetica Neue', sans-serif;
}

.order-time {
  font-size: 24rpx;
  color: $text-placeholder;
}

// 买家信息区域
.buyer-section {
  margin-top: 20rpx;
  padding-top: 20rpx;
  border-top: 1rpx solid $border-color;
}

.buyer-row {
  display: flex;
  align-items: center;
}

.buyer-avatar {
  width: 64rpx;
  height: 64rpx;
  border-radius: 50%;
  background: #F5F5F5;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.buyer-info {
  flex: 1;
  margin-left: 16rpx;
  display: flex;
  flex-direction: column;
  gap: 4rpx;
}

.buyer-name {
  font-size: 28rpx;
  color: $text-primary;
  font-weight: 500;
}

.buyer-phone {
  font-size: 24rpx;
  color: $text-secondary;
}

.call-btn {
  width: 72rpx;
  height: 72rpx;
  border-radius: 50%;
  background: rgba($primary-color, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
  
  &:active {
    transform: scale(0.92);
    background: rgba($primary-color, 0.2);
  }
}

// 配送信息
.delivery-section {
  display: flex;
  align-items: center;
  margin-top: 16rpx;
  padding: 16rpx;
  background: #FAFAFA;
  border-radius: 12rpx;
}

.delivery-tag {
  padding: 4rpx 12rpx;
  border-radius: 8rpx;
  font-size: 22rpx;
  margin-right: 12rpx;
  flex-shrink: 0;
  
  &.pickup {
    background: rgba($info-color, 0.1);
    text { color: $info-color; }
  }
  
  &.delivery {
    background: rgba($success-color, 0.1);
    text { color: $success-color; }
  }
}

.delivery-address {
  font-size: 24rpx;
  color: $text-secondary;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

// 空状态
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding-top: 200rpx;
}

.empty-text {
  margin-top: 24rpx;
  font-size: 30rpx;
  color: $text-secondary;
}

// 加载更多
.load-more {
  padding: 32rpx 0;
  text-align: center;
}

.load-status {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  font-size: 26rpx;
  color: $text-placeholder;
}

.safe-bottom {
  height: env(safe-area-inset-bottom);
}
</style>
