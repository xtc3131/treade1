<template>
  <view class="page-container">
    <!-- 顶部导航 -->
    <up-navbar 
      title="订单支付" 
      :safeAreaInsetTop="true"
      :placeholder="true"
      :autoBack="true"
    ></up-navbar>
    
    <scroll-view class="page-scroll" scroll-y v-if="order">
      <!-- 支付金额展示 -->
      <view class="amount-hero">
        <text class="amount-label">支付金额</text>
        <view class="amount-display">
          <text class="currency">¥</text>
          <text class="amount-value">{{ order.totalAmount }}</text>
        </view>
        <view class="order-no-row">
          <text class="order-no">订单编号：{{ order.orderNo }}</text>
        </view>
      </view>
      
      <!-- 商品信息卡片 -->
      <view class="goods-card">
        <image :src="goodsImage" mode="aspectFill" class="goods-img"></image>
        <view class="goods-info">
          <text class="goods-title">{{ order.goodsTitle }}</text>
          <view class="goods-meta">
            <text class="meta-item">商品金额：¥{{ order.goodsPrice }}</text>
            <text class="meta-item">跑腿费：¥{{ order.deliveryFee }}</text>
          </view>
        </view>
      </view>
      
      <!-- 钱包余额卡片 -->
      <view class="wallet-card" :class="{ insufficient: isInsufficient }">
        <view class="wallet-left">
          <view class="wallet-icon">
            <up-icon name="red-packet" size="44" :color="isInsufficient ? '#E74C3C' : '#FF6B35'"></up-icon>
          </view>
          <view class="wallet-info">
            <text class="wallet-title">钱包余额</text>
            <text class="wallet-balance">¥{{ walletBalance.toFixed(2) }}</text>
          </view>
        </view>
        <view v-if="isInsufficient" class="wallet-tip">
          <up-icon name="info-circle" size="28" color="#E74C3C"></up-icon>
          <text>余额不足</text>
        </view>
        <view v-else class="wallet-check">
          <up-icon name="checkmark-circle-fill" size="40" color="#2ECC71"></up-icon>
        </view>
      </view>
      
      <!-- 余额不足提示 -->
      <view class="recharge-tip" v-if="isInsufficient" @click="goRecharge">
        <view class="tip-content">
          <up-icon name="info-circle" size="32" color="#F39C12"></up-icon>
          <text>余额不足，请先充值</text>
        </view>
        <view class="tip-action">
          <text>去充值</text>
          <up-icon name="arrow-right" size="28" color="#FF6B35"></up-icon>
        </view>
      </view>
      
      <!-- 支付方式 -->
      <view class="section-card">
        <view class="section-header">
          <text class="section-title">支付方式</text>
        </view>
        <view class="pay-options">
          <view 
            class="pay-item" 
            :class="{ active: payType === 1 }"
            @click="payType = 1"
          >
            <view class="pay-icon wechat">
              <up-icon name="weixin-fill" size="48" color="#07C160"></up-icon>
            </view>
            <view class="pay-info">
              <text class="pay-name">微信支付</text>
              <text class="pay-desc">推荐使用</text>
            </view>
            <view class="pay-check">
              <view :class="['radio-circle', payType === 1 && 'checked']"></view>
            </view>
          </view>
          <view 
            class="pay-item" 
            :class="{ active: payType === 2 }"
            @click="payType = 2"
          >
            <view class="pay-icon alipay">
              <up-icon name="zhifubao" size="48" color="#1677FF"></up-icon>
            </view>
            <view class="pay-info">
              <text class="pay-name">支付宝支付</text>
              <text class="pay-desc">安全快捷</text>
            </view>
            <view class="pay-check">
              <view :class="['radio-circle', payType === 2 && 'checked']"></view>
            </view>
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
            <text class="row-label">商品金额</text>
            <text class="row-value">¥{{ order.goodsPrice }}</text>
          </view>
          <view class="amount-row">
            <text class="row-label">跑腿费</text>
            <text class="row-value">¥{{ order.deliveryFee }}</text>
          </view>
        </view>
        <view class="amount-total">
          <text class="total-label">合计</text>
          <view class="total-price">
            <text class="price-symbol">¥</text>
            <text class="price-value">{{ order.totalAmount }}</text>
          </view>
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
    
    <!-- 底部支付栏 -->
    <view class="bottom-bar" v-if="order">
      <view class="bar-left">
        <text class="pay-label">应付</text>
        <view class="pay-price">
          <text class="price-symbol">¥</text>
          <text class="price-value">{{ order.totalAmount }}</text>
        </view>
      </view>
      <view 
        class="pay-btn" 
        :class="{ disabled: isInsufficient, loading: paying }" 
        @click="handlePay"
      >
        <up-loading-icon v-if="paying" size="32" color="#fff"></up-loading-icon>
        <text v-else>{{ isInsufficient ? '余额不足' : '确认支付' }}</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getOrderDetail, payOrder } from '@/apis/order.js'
import { getWalletBalance } from '@/apis/wallet.js'
import { getBaseUrl } from '@/config/site.js'

const imageBaseUrl = getBaseUrl().replace('/api', '')

const order = ref(null)
const loading = ref(false)
const paying = ref(false)
const orderId = ref('')
const walletBalance = ref(0)
const payType = ref(1)

const goBack = () => {
  uni.navigateBack()
}

const goodsImage = computed(() => {
  if (!order.value || !order.value.goodsImage) return ''
  const img = order.value.goodsImage
  if (img.startsWith('http')) return img
  return imageBaseUrl + img
})

const isInsufficient = computed(() => {
  if (!order.value) return false
  return walletBalance.value < parseFloat(order.value.totalAmount)
})

const fetchOrderDetail = () => {
  if (!orderId.value) return
  
  loading.value = true
  getOrderDetail(orderId.value, {
    onSuccess: (res) => {
      if (res.status !== 0) {
        uni.showToast({ title: '订单状态异常', icon: 'none' })
        setTimeout(() => {
          uni.redirectTo({ url: `/pages/order/detail?id=${orderId.value}` })
        }, 1500)
        return
      }
      order.value = res
      loading.value = false
    },
    onError: () => {
      loading.value = false
    }
  })
}

const fetchWalletBalance = () => {
  getWalletBalance({
    onSuccess: (res) => {
      walletBalance.value = res && res.balance ? parseFloat(res.balance) : 0
    }
  })
}

const goRecharge = () => {
  uni.navigateTo({ url: '/pages/profile/wallet' })
}

const handlePay = () => {
  if (isInsufficient.value || paying.value) return
  
  uni.showModal({
    title: '确认支付',
    content: `确定支付 ¥${order.value.totalAmount} 吗？`,
    confirmColor: '#FF6B35',
    success: (res) => {
      if (res.confirm) {
        doPay()
      }
    }
  })
}

const doPay = () => {
  paying.value = true
  payOrder(orderId.value, payType.value, {
    successMsg: '支付成功',
    onSuccess: () => {
      paying.value = false
      uni.redirectTo({
        url: `/pages/order/detail?id=${orderId.value}`
      })
    },
    onError: () => {
      paying.value = false
    }
  })
}

onLoad((options) => {
  orderId.value = options.id || ''
  if (!orderId.value) {
    uni.showToast({ title: '参数错误', icon: 'none' })
    setTimeout(() => uni.navigateBack(), 1500)
    return
  }
  
  fetchOrderDetail()
  fetchWalletBalance()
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

// 页面滚动区域
.page-scroll {
  height: 100vh;
}

// 支付金额展示
.amount-hero {
  background: linear-gradient(135deg, $primary-color 0%, #FF8A5C 100%);
  padding: 48rpx 32rpx;
  text-align: center;
}

.amount-label {
  font-size: 28rpx;
  color: rgba(255, 255, 255, 0.8);
}

.amount-display {
  display: flex;
  align-items: baseline;
  justify-content: center;
  margin: 16rpx 0;
}

.currency {
  font-size: 40rpx;
  color: #fff;
  font-weight: 600;
}

.amount-value {
  font-size: 72rpx;
  color: #fff;
  font-weight: 700;
  font-family: 'DIN', 'Helvetica Neue', sans-serif;
}

.order-no-row {
  margin-top: 8rpx;
}

.order-no {
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.7);
}

// 商品卡片
.goods-card {
  display: flex;
  background: $bg-card;
  margin: 24rpx;
  padding: 24rpx;
  border-radius: 16rpx;
  box-shadow: $shadow-sm;
}

.goods-img {
  width: 140rpx;
  height: 140rpx;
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
  flex-direction: column;
  gap: 4rpx;
}

.meta-item {
  font-size: 24rpx;
  color: $text-placeholder;
}

// 钱包卡片
.wallet-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: $bg-card;
  margin: 0 24rpx 24rpx;
  padding: 28rpx;
  border-radius: 16rpx;
  box-shadow: $shadow-sm;
  border: 2rpx solid transparent;
  transition: all 0.2s;
  
  &.insufficient {
    border-color: rgba($error-color, 0.3);
    background: rgba($error-color, 0.02);
  }
}

.wallet-left {
  display: flex;
  align-items: center;
}

.wallet-icon {
  width: 80rpx;
  height: 80rpx;
  background: rgba($primary-color, 0.1);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20rpx;
  
  .insufficient & {
    background: rgba($error-color, 0.1);
  }
}

.wallet-info {
  display: flex;
  flex-direction: column;
}

.wallet-title {
  font-size: 26rpx;
  color: $text-secondary;
  margin-bottom: 4rpx;
}

.wallet-balance {
  font-size: 36rpx;
  font-weight: 600;
  color: $text-primary;
  font-family: 'DIN', 'Helvetica Neue', sans-serif;
  
  .insufficient & {
    color: $error-color;
  }
}

.wallet-tip {
  display: flex;
  align-items: center;
  gap: 8rpx;
  
  text {
    font-size: 24rpx;
    color: $error-color;
  }
}

// 充值提示
.recharge-tip {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: rgba($warning-color, 0.1);
  margin: 0 24rpx 24rpx;
  padding: 24rpx;
  border-radius: 12rpx;
  
  &:active {
    opacity: 0.8;
  }
}

.tip-content {
  display: flex;
  align-items: center;
  gap: 12rpx;
  
  text {
    font-size: 26rpx;
    color: $warning-color;
  }
}

.tip-action {
  display: flex;
  align-items: center;
  gap: 4rpx;
  
  text {
    font-size: 26rpx;
    color: $primary-color;
    font-weight: 500;
  }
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
  margin-bottom: 24rpx;
}

.section-title {
  font-size: 30rpx;
  font-weight: 600;
  color: $text-primary;
}

// 支付方式
.pay-options {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.pay-item {
  display: flex;
  align-items: center;
  padding: 24rpx;
  background: $bg-page;
  border-radius: 12rpx;
  border: 2rpx solid transparent;
  transition: all 0.2s;
  
  &.active {
    border-color: $primary-color;
    background: rgba($primary-color, 0.05);
  }
  
  &:active {
    transform: scale(0.99);
  }
}

.pay-icon {
  width: 80rpx;
  height: 80rpx;
  border-radius: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20rpx;
  
  &.wechat {
    background: rgba(7, 193, 96, 0.1);
  }
  
  &.alipay {
    background: rgba(22, 119, 255, 0.1);
  }
}

.pay-info {
  flex: 1;
}

.pay-name {
  display: block;
  font-size: 28rpx;
  font-weight: 500;
  color: $text-primary;
  margin-bottom: 4rpx;
}

.pay-desc {
  font-size: 24rpx;
  color: $text-placeholder;
}

.pay-check {
  margin-left: 16rpx;
}

.radio-circle {
  width: 40rpx;
  height: 40rpx;
  border: 2rpx solid #ddd;
  border-radius: 50%;
  transition: all 0.2s;
  
  &.checked {
    border-color: $primary-color;
    background: $primary-color;
    position: relative;
    
    &::after {
      content: '';
      position: absolute;
      top: 50%;
      left: 50%;
      transform: translate(-50%, -50%);
      width: 16rpx;
      height: 16rpx;
      background: #fff;
      border-radius: 50%;
    }
  }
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

.row-label {
  font-size: 28rpx;
  color: $text-secondary;
}

.row-value {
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
}

.price-symbol {
  font-size: 28rpx;
  color: $primary-color;
  font-weight: 600;
}

.price-value {
  font-size: 44rpx;
  color: $primary-color;
  font-weight: 700;
  font-family: 'DIN', 'Helvetica Neue', sans-serif;
}

// 底部占位
.bottom-placeholder {
  height: 160rpx;
}

// 加载状态
.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding-top: 300rpx;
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
  justify-content: center;
  padding-top: 300rpx;
}

.empty-text {
  margin-top: 24rpx;
  font-size: 30rpx;
  color: $text-secondary;
}

// 底部支付栏
.bottom-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx 32rpx;
  padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
  background: $bg-card;
  box-shadow: 0 -4rpx 16rpx rgba(0, 0, 0, 0.06);
}

.bar-left {
  display: flex;
  align-items: baseline;
  gap: 8rpx;
}

.pay-label {
  font-size: 26rpx;
  color: $text-secondary;
}

.pay-price {
  display: flex;
  align-items: baseline;
  
  .price-symbol {
    font-size: 28rpx;
  }
  
  .price-value {
    font-size: 48rpx;
  }
}

.pay-btn {
  min-width: 240rpx;
  height: 88rpx;
  background: $primary-color;
  border-radius: 44rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
  
  text {
    font-size: 32rpx;
    font-weight: 500;
    color: #fff;
  }
  
  &:active {
    opacity: 0.9;
    transform: scale(0.98);
  }
  
  &.disabled {
    background: #ccc;
    
    &:active {
      transform: none;
    }
  }
  
  &.loading {
    opacity: 0.8;
  }
}
</style>
