<template>
  <view class="page-container">
    <!-- 顶部导航 -->
    <up-navbar 
      title="订单详情" 
      :safeAreaInsetTop="true"
      :placeholder="true"
      :autoBack="true"
    ></up-navbar>
    
    <scroll-view class="page-scroll" scroll-y v-if="order">
      <!-- 订单状态卡片 -->
      <view class="status-card" :class="statusClass">
        <view class="status-icon-wrap">
          <up-icon :name="statusIcon" size="56" color="#fff"></up-icon>
        </view>
        <view class="status-info">
          <text class="status-text">{{ statusText }}</text>
          <text class="status-desc">{{ statusDesc }}</text>
        </view>
      </view>
      
      <!-- 商品信息 -->
      <view class="section-card">
        <view class="section-header">
          <text class="section-title">商品信息</text>
        </view>
        <view class="goods-row" @click="goGoodsDetail">
          <image :src="goodsImage" mode="aspectFill" class="goods-img"></image>
          <view class="goods-info">
            <text class="goods-title">{{ order.goodsTitle }}</text>
            <view class="goods-price-row">
              <text class="price-symbol">¥</text>
              <text class="price-value">{{ order.goodsPrice }}</text>
            </view>
          </view>
          <up-icon name="arrow-right" size="32" color="#ccc"></up-icon>
        </view>
      </view>

      <!-- 配送信息 -->
      <view class="section-card">
        <view class="section-header">
          <text class="section-title">配送信息</text>
        </view>
        <view class="info-list">
          <view class="info-row">
            <text class="info-label">配送方式</text>
            <text class="info-value">{{ order.deliveryType === 1 ? '上门自提' : '卖家配送' }}</text>
          </view>
          <view class="info-row">
            <text class="info-label">联系人</text>
            <text class="info-value">{{ order.contactName }}</text>
          </view>
          <view class="info-row">
            <text class="info-label">联系电话</text>
            <view class="info-value-action" @click="callPhone">
              <text>{{ order.contactPhone }}</text>
              <up-icon name="phone" size="32" color="#FF6B35"></up-icon>
            </view>
          </view>
          <view class="info-row">
            <text class="info-label">{{ order.deliveryType === 1 ? '自提地点' : '收货地址' }}</text>
            <text class="info-value address">{{ order.address }}</text>
          </view>
          <view class="info-row" v-if="order.deliveryTime">
            <text class="info-label">约定时间</text>
            <text class="info-value">{{ order.deliveryTime }}</text>
          </view>
        </view>
      </view>
      
      <!-- 金额明细 -->
      <view class="section-card">
        <view class="section-header">
          <text class="section-title">金额明细</text>
        </view>
        <view class="amount-list">
          <view class="amount-row">
            <text class="amount-label">商品金额</text>
            <text class="amount-value">¥{{ order.goodsPrice }}</text>
          </view>
          <view class="amount-row">
            <text class="amount-label">跑腿费</text>
            <text class="amount-value">¥{{ order.deliveryFee }}</text>
          </view>
        </view>
        <view class="amount-total">
          <text class="total-label">实付金额</text>
          <view class="total-price">
            <text class="price-symbol">¥</text>
            <text class="price-value">{{ order.totalAmount }}</text>
          </view>
        </view>
      </view>
      
      <!-- 订单信息 -->
      <view class="section-card">
        <view class="section-header">
          <text class="section-title">订单信息</text>
        </view>
        <view class="info-list">
          <view class="info-row">
            <text class="info-label">订单编号</text>
            <view class="info-value-action" @click="copyOrderNo">
              <text>{{ order.orderNo }}</text>
              <up-icon name="file-text" size="28" color="#999"></up-icon>
            </view>
          </view>
          <view class="info-row">
            <text class="info-label">创建时间</text>
            <text class="info-value">{{ formatTime(order.createTime) }}</text>
          </view>
          <view class="info-row" v-if="order.payTime">
            <text class="info-label">支付时间</text>
            <text class="info-value">{{ formatTime(order.payTime) }}</text>
          </view>
          <view class="info-row" v-if="order.receiveTime">
            <text class="info-label">收货时间</text>
            <text class="info-value">{{ formatTime(order.receiveTime) }}</text>
          </view>
          <view class="info-row" v-if="order.status === 3 && order.cancelReason">
            <text class="info-label">取消原因</text>
            <text class="info-value error">{{ order.cancelReason }}</text>
          </view>
        </view>
      </view>

      <!-- 评价信息 -->
      <view class="section-card" v-if="review">
        <view class="section-header">
          <text class="section-title">订单评价</text>
        </view>
        <view class="review-scores">
          <view class="score-item">
            <text class="score-label">诚信评分</text>
            <view class="score-stars">
              <up-icon 
                v-for="i in 5" 
                :key="i" 
                :name="i <= review.integrityScore ? 'star-fill' : 'star'" 
                size="32" 
                :color="i <= review.integrityScore ? '#FF6B35' : '#ddd'"
              ></up-icon>
            </view>
          </view>
          <view class="score-item">
            <text class="score-label">描述相符</text>
            <view class="score-stars">
              <up-icon 
                v-for="i in 5" 
                :key="i" 
                :name="i <= review.descriptionScore ? 'star-fill' : 'star'" 
                size="32" 
                :color="i <= review.descriptionScore ? '#FF6B35' : '#ddd'"
              ></up-icon>
            </view>
          </view>
          <view class="score-item">
            <text class="score-label">配送服务</text>
            <view class="score-stars">
              <up-icon 
                v-for="i in 5" 
                :key="i" 
                :name="i <= review.deliveryScore ? 'star-fill' : 'star'" 
                size="32" 
                :color="i <= review.deliveryScore ? '#FF6B35' : '#ddd'"
              ></up-icon>
            </view>
          </view>
        </view>
        <view class="review-content" v-if="review.content">
          <text>{{ review.content }}</text>
        </view>
      </view>
      
      <!-- 底部占位 -->
      <view class="bottom-placeholder"></view>
    </scroll-view>
    
    <!-- 加载中 -->
    <view v-else-if="loading" class="loading-state">
      <up-loading-icon size="48" color="#FF6B35"></up-loading-icon>
      <text>加载中...</text>
    </view>
    
    <!-- 空状态 -->
    <view v-else class="empty-state">
      <up-icon name="info-circle" size="120" color="#ddd"></up-icon>
      <text class="empty-text">订单不存在</text>
    </view>
    
    <!-- 底部操作栏 -->
    <view class="bottom-bar" v-if="order && showActions">
      <!-- 待支付 -->
      <template v-if="order.status === 0">
        <view class="action-btn secondary" @click="handleCancel">
          <text>取消订单</text>
        </view>
        <view class="action-btn primary" @click="handlePay">
          <text>去支付</text>
        </view>
      </template>
      <!-- 待收货（买家） -->
      <template v-else-if="order.status === 1 && isBuyer">
        <view class="action-btn primary" :class="{ loading: confirming }" @click="handleReceive">
          <up-loading-icon v-if="confirming" size="28" color="#fff"></up-loading-icon>
          <text v-else>确认收货</text>
        </view>
      </template>
      <!-- 已完成未评价（买家） -->
      <template v-else-if="order.status === 2 && isBuyer && !review">
        <view class="action-btn primary" @click="showReviewPopup = true">
          <text>去评价</text>
        </view>
      </template>
    </view>

    <!-- 评价弹窗 -->
    <up-popup v-model:show="showReviewPopup" mode="bottom" round="24" closeable>
      <view class="review-popup">
        <view class="popup-header">
          <text class="popup-title">订单评价</text>
        </view>
        <view class="review-form">
          <view class="rate-item">
            <text class="rate-label">诚信评分</text>
            <view class="rate-stars">
              <view 
                v-for="i in 5" 
                :key="i" 
                class="star-btn"
                @click="reviewForm.integrityScore = i"
              >
                <up-icon 
                  :name="i <= reviewForm.integrityScore ? 'star-fill' : 'star'" 
                  size="48" 
                  :color="i <= reviewForm.integrityScore ? '#FF6B35' : '#ddd'"
                ></up-icon>
              </view>
            </view>
          </view>
          <view class="rate-item">
            <text class="rate-label">描述相符</text>
            <view class="rate-stars">
              <view 
                v-for="i in 5" 
                :key="i" 
                class="star-btn"
                @click="reviewForm.descriptionScore = i"
              >
                <up-icon 
                  :name="i <= reviewForm.descriptionScore ? 'star-fill' : 'star'" 
                  size="48" 
                  :color="i <= reviewForm.descriptionScore ? '#FF6B35' : '#ddd'"
                ></up-icon>
              </view>
            </view>
          </view>
          <view class="rate-item">
            <text class="rate-label">配送服务</text>
            <view class="rate-stars">
              <view 
                v-for="i in 5" 
                :key="i" 
                class="star-btn"
                @click="reviewForm.deliveryScore = i"
              >
                <up-icon 
                  :name="i <= reviewForm.deliveryScore ? 'star-fill' : 'star'" 
                  size="48" 
                  :color="i <= reviewForm.deliveryScore ? '#FF6B35' : '#ddd'"
                ></up-icon>
              </view>
            </view>
          </view>
          <view class="content-input">
            <textarea 
              v-model="reviewForm.content" 
              placeholder="请输入评价内容（选填）"
              maxlength="200"
              placeholder-class="textarea-placeholder"
            ></textarea>
            <text class="char-count">{{ reviewForm.content.length }}/200</text>
          </view>
        </view>
        <view class="popup-footer">
          <view class="submit-btn" :class="{ loading: submittingReview }" @click="handleSubmitReview">
            <up-loading-icon v-if="submittingReview" size="28" color="#fff"></up-loading-icon>
            <text v-else>提交评价</text>
          </view>
        </view>
      </view>
    </up-popup>
  </view>
</template>


<script setup>
import { ref, reactive, computed } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import { getOrderDetail, cancelOrder, receiveOrder } from '@/apis/order.js'
import { submitReview, getOrderReview } from '@/apis/review.js'
import { getBaseUrl } from '@/config/site.js'
import { useUserStore } from '@/store/user.js'

const imageBaseUrl = getBaseUrl().replace('/api', '')
const userStore = useUserStore()

const order = ref(null)
const review = ref(null)
const loading = ref(false)
const confirming = ref(false)
const orderId = ref('')
const showReviewPopup = ref(false)
const submittingReview = ref(false)

const reviewForm = reactive({
  integrityScore: 5,
  descriptionScore: 5,
  deliveryScore: 5,
  content: ''
})

const goBack = () => {
  uni.navigateBack()
}

const formatTime = (time) => {
  if (!time) return '-'
  return time.replace('T', ' ').substring(0, 19)
}

const isBuyer = computed(() => {
  if (!order.value || !userStore.userInfo) return false
  return order.value.buyerId === userStore.userInfo.id
})

const showActions = computed(() => {
  if (!order.value) return false
  if (order.value.status === 0) return true
  if (order.value.status === 1 && isBuyer.value) return true
  if (order.value.status === 2 && isBuyer.value && !review.value) return true
  return false
})

const goodsImage = computed(() => {
  if (!order.value || !order.value.goodsImage) return ''
  const img = order.value.goodsImage
  if (img.startsWith('http')) return img
  return imageBaseUrl + img
})

const statusClass = computed(() => {
  if (!order.value) return ''
  const map = { 0: 'pending', 1: 'paid', 2: 'completed', 3: 'cancelled' }
  return map[order.value.status] || ''
})

const statusIcon = computed(() => {
  if (!order.value) return 'info-circle'
  const map = { 0: 'clock', 1: 'car', 2: 'checkmark-circle', 3: 'close-circle' }
  return map[order.value.status] || 'info-circle'
})

const statusText = computed(() => {
  if (!order.value) return ''
  const map = { 0: '待支付', 1: '待收货', 2: '已完成', 3: '已取消' }
  return map[order.value.status] || ''
})

const statusDesc = computed(() => {
  if (!order.value) return ''
  const map = { 0: '请尽快完成支付', 1: '等待与卖家完成交易', 2: '交易已完成', 3: '订单已取消' }
  return map[order.value.status] || ''
})

const fetchOrderDetail = () => {
  if (!orderId.value) return
  loading.value = true
  getOrderDetail(orderId.value, {
    onSuccess: (res) => {
      order.value = res
      loading.value = false
      if (res.status === 2) fetchReview()
    },
    onError: () => { loading.value = false }
  })
}

const fetchReview = () => {
  getOrderReview(orderId.value, {
    onSuccess: (res) => { review.value = res }
  })
}

const goGoodsDetail = () => {
  if (order.value && order.value.goodsId) {
    uni.navigateTo({ url: `/pages/goods/detail?id=${order.value.goodsId}` })
  }
}

const callPhone = () => {
  if (order.value && order.value.contactPhone) {
    uni.makePhoneCall({ phoneNumber: order.value.contactPhone })
  }
}

const copyOrderNo = () => {
  if (order.value && order.value.orderNo) {
    uni.setClipboardData({
      data: order.value.orderNo,
      success: () => { uni.showToast({ title: '已复制', icon: 'success' }) }
    })
  }
}

const handlePay = () => {
  uni.navigateTo({ url: `/pages/order/pay?id=${orderId.value}` })
}

const handleCancel = () => {
  uni.showModal({
    title: '提示',
    content: '确定要取消订单吗？',
    confirmColor: '#FF6B35',
    success: (res) => {
      if (res.confirm) {
        cancelOrder(orderId.value, {
          successMsg: '订单已取消',
          onSuccess: () => { fetchOrderDetail() }
        })
      }
    }
  })
}

const handleReceive = () => {
  uni.showModal({
    title: '确认收货',
    content: '确认已收到商品吗？',
    confirmColor: '#FF6B35',
    success: (res) => {
      if (res.confirm) {
        confirming.value = true
        receiveOrder(orderId.value, {
          successMsg: '已确认收货',
          onSuccess: () => { confirming.value = false; fetchOrderDetail() },
          onError: () => { confirming.value = false }
        })
      }
    }
  })
}

const handleSubmitReview = () => {
  if (reviewForm.integrityScore === 0 || reviewForm.descriptionScore === 0 || reviewForm.deliveryScore === 0) {
    uni.showToast({ title: '请完成评分', icon: 'none' })
    return
  }
  submittingReview.value = true
  submitReview({
    orderId: orderId.value,
    integrityScore: reviewForm.integrityScore,
    descriptionScore: reviewForm.descriptionScore,
    deliveryScore: reviewForm.deliveryScore,
    content: reviewForm.content
  }, {
    successMsg: '评价成功',
    onSuccess: () => { submittingReview.value = false; showReviewPopup.value = false; fetchReview() },
    onError: () => { submittingReview.value = false }
  })
}

onLoad((options) => {
  orderId.value = options.id || ''
  if (!orderId.value) {
    uni.showToast({ title: '参数错误', icon: 'none' })
    setTimeout(() => uni.navigateBack(), 1500)
  }
})

onShow(() => {
  if (orderId.value) fetchOrderDetail()
})
</script>


<style lang="scss" scoped>
$primary-color: #FF6B35;
$success-color: #2ECC71;
$warning-color: #F39C12;
$error-color: #E74C3C;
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

.page-scroll {
  height: 100vh;
}

// 状态卡片
.status-card {
  display: flex;
  align-items: center;
  padding: 40rpx 32rpx;
  margin: 24rpx;
  border-radius: 16rpx;
  
  &.pending { background: linear-gradient(135deg, $warning-color 0%, #FFC107 100%); }
  &.paid { background: linear-gradient(135deg, #3498DB 0%, #5DADE2 100%); }
  &.completed { background: linear-gradient(135deg, $success-color 0%, #58D68D 100%); }
  &.cancelled { background: linear-gradient(135deg, #95A5A6 0%, #BDC3C7 100%); }
}

.status-icon-wrap {
  width: 88rpx;
  height: 88rpx;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 24rpx;
}

.status-info {
  flex: 1;
}

.status-text {
  display: block;
  font-size: 36rpx;
  font-weight: 600;
  color: #fff;
  margin-bottom: 8rpx;
}

.status-desc {
  font-size: 26rpx;
  color: rgba(255, 255, 255, 0.85);
}

// 区块卡片
.section-card {
  background: $bg-card;
  border-radius: 16rpx;
  padding: 28rpx;
  margin: 0 24rpx 24rpx;
  box-shadow: $shadow-sm;
}

.section-header {
  margin-bottom: 20rpx;
}

.section-title {
  font-size: 30rpx;
  font-weight: 600;
  color: $text-primary;
}

// 商品行
.goods-row {
  display: flex;
  align-items: center;
  
  &:active { opacity: 0.8; }
}

.goods-img {
  width: 140rpx;
  height: 140rpx;
  border-radius: 12rpx;
  flex-shrink: 0;
}

.goods-info {
  flex: 1;
  margin: 0 16rpx;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  min-height: 140rpx;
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

.goods-price-row {
  display: flex;
  align-items: baseline;
}

.price-symbol {
  font-size: 26rpx;
  color: $primary-color;
  font-weight: 600;
}

.price-value {
  font-size: 40rpx;
  color: $primary-color;
  font-weight: 700;
  font-family: 'DIN', 'Helvetica Neue', sans-serif;
}

// 信息列表
.info-list {
  display: flex;
  flex-direction: column;
}

.info-row {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 16rpx 0;
  border-bottom: 1rpx solid $border-color;
  
  &:last-child { border-bottom: none; }
}

.info-label {
  font-size: 28rpx;
  color: $text-placeholder;
  flex-shrink: 0;
  width: 160rpx;
}

.info-value {
  font-size: 28rpx;
  color: $text-primary;
  flex: 1;
  text-align: right;
  
  &.address {
    line-height: 1.5;
  }
  
  &.error {
    color: $error-color;
  }
}

.info-value-action {
  display: flex;
  align-items: center;
  gap: 12rpx;
  
  text {
    font-size: 28rpx;
    color: $text-primary;
  }
  
  &:active { opacity: 0.7; }
}

// 金额明细
.amount-list {
  padding-bottom: 20rpx;
  border-bottom: 1rpx solid $border-color;
}

.amount-row {
  display: flex;
  justify-content: space-between;
  padding: 12rpx 0;
}

.amount-label {
  font-size: 28rpx;
  color: $text-secondary;
}

.amount-value {
  font-size: 28rpx;
  color: $text-primary;
}

.amount-total {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 20rpx;
}

.total-label {
  font-size: 30rpx;
  font-weight: 500;
  color: $text-primary;
}

.total-price {
  display: flex;
  align-items: baseline;
  
  .price-symbol { font-size: 28rpx; }
  .price-value { font-size: 44rpx; }
}

// 评价展示
.review-scores {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.score-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.score-label {
  font-size: 28rpx;
  color: $text-secondary;
}

.score-stars {
  display: flex;
  gap: 8rpx;
}

.review-content {
  margin-top: 20rpx;
  padding: 20rpx;
  background: $bg-page;
  border-radius: 12rpx;
  
  text {
    font-size: 28rpx;
    color: $text-secondary;
    line-height: 1.6;
  }
}

// 底部占位
.bottom-placeholder {
  height: 160rpx;
}

// 加载和空状态
.loading-state, .empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding-top: 300rpx;
  gap: 20rpx;
  
  text { font-size: 28rpx; color: $text-placeholder; }
}

.empty-text {
  margin-top: 24rpx;
  font-size: 30rpx;
  color: $text-secondary;
}

// 底部操作栏
.bottom-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 20rpx;
  padding: 20rpx 32rpx;
  padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
  background: $bg-card;
  box-shadow: 0 -4rpx 16rpx rgba(0, 0, 0, 0.06);
}

.action-btn {
  min-width: 180rpx;
  height: 76rpx;
  border-radius: 38rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
  
  text {
    font-size: 28rpx;
    font-weight: 500;
  }
  
  &.primary {
    background: $primary-color;
    text { color: #fff; }
  }
  
  &.secondary {
    background: $bg-page;
    border: 1rpx solid $border-color;
    text { color: $text-secondary; }
  }
  
  &:active {
    transform: scale(0.98);
    opacity: 0.9;
  }
  
  &.loading {
    opacity: 0.7;
  }
}

// 评价弹窗
.review-popup {
  padding: 40rpx 32rpx;
  padding-bottom: calc(40rpx + env(safe-area-inset-bottom));
}

.popup-header {
  text-align: center;
  margin-bottom: 40rpx;
}

.popup-title {
  font-size: 34rpx;
  font-weight: 600;
  color: $text-primary;
}

.review-form {
  margin-bottom: 40rpx;
}

.rate-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx 0;
  border-bottom: 1rpx solid $border-color;
  
  &:last-of-type { border-bottom: none; }
}

.rate-label {
  font-size: 30rpx;
  color: $text-primary;
}

.rate-stars {
  display: flex;
  gap: 12rpx;
}

.star-btn {
  padding: 8rpx;
  
  &:active { transform: scale(1.1); }
}

.content-input {
  margin-top: 24rpx;
  position: relative;
  
  textarea {
    width: 100%;
    height: 200rpx;
    padding: 24rpx;
    background: $bg-page;
    border-radius: 12rpx;
    font-size: 28rpx;
    color: $text-primary;
    box-sizing: border-box;
  }
  
  .textarea-placeholder {
    color: $text-placeholder;
  }
  
  .char-count {
    position: absolute;
    right: 20rpx;
    bottom: 16rpx;
    font-size: 24rpx;
    color: $text-placeholder;
  }
}

.popup-footer {
  .submit-btn {
    width: 100%;
    height: 88rpx;
    background: $primary-color;
    border-radius: 44rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    
    text {
      font-size: 32rpx;
      font-weight: 500;
      color: #fff;
    }
    
    &:active {
      opacity: 0.9;
      transform: scale(0.99);
    }
    
    &.loading { opacity: 0.7; }
  }
}
</style>
