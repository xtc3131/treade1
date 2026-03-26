<template>
  <view class="page-container">
    <!-- 顶部导航 -->
    <up-navbar 
      title="确认订单" 
      :safeAreaInsetTop="true"
      :placeholder="true"
      :autoBack="true"
    ></up-navbar>
    
    <scroll-view class="page-scroll" scroll-y v-if="goods">
      <!-- 商品信息卡片 -->
      <view class="goods-card">
        <image :src="goodsImage" mode="aspectFill" class="goods-img"></image>
        <view class="goods-info">
          <text class="goods-title">{{ goods.title }}</text>
          <view class="goods-price-row">
            <text class="price-symbol">¥</text>
            <text class="price-value">{{ goods.price }}</text>
          </view>
        </view>
      </view>
      
      <!-- 配送方式 -->
      <view class="section-card">
        <view class="section-header">
          <text class="section-title">配送方式</text>
        </view>
        <view class="delivery-options">
          <view 
            class="delivery-item" 
            :class="{ active: form.deliveryType === 2 }"
            @click="form.deliveryType = 2"
          >
            <view class="delivery-icon">
              <up-icon name="car" size="40" :color="form.deliveryType === 2 ? '#FF6B35' : '#999'"></up-icon>
            </view>
            <view class="delivery-info">
              <text class="delivery-name">卖家配送</text>
              <text class="delivery-fee">+¥{{ deliveryFee }}</text>
            </view>
            <view v-if="form.deliveryType === 2" class="check-icon">
              <up-icon name="checkmark-circle-fill" size="40" color="#FF6B35"></up-icon>
            </view>
          </view>
          <view 
            class="delivery-item" 
            :class="{ active: form.deliveryType === 1 }"
            @click="form.deliveryType = 1"
          >
            <view class="delivery-icon">
              <up-icon name="map" size="40" :color="form.deliveryType === 1 ? '#FF6B35' : '#999'"></up-icon>
            </view>
            <view class="delivery-info">
              <text class="delivery-name">上门自提</text>
              <text class="delivery-fee free">免费</text>
            </view>
            <view v-if="form.deliveryType === 1" class="check-icon">
              <up-icon name="checkmark-circle-fill" size="40" color="#FF6B35"></up-icon>
            </view>
          </view>
        </view>
      </view>

      <!-- 收货/自提信息 -->
      <view class="section-card">
        <view class="section-header">
          <text class="section-title">{{ form.deliveryType === 2 ? '收货信息' : '自提信息' }}</text>
        </view>
        
        <!-- 已有地址列表 -->
        <view v-if="form.deliveryType === 2 && addressList.length > 0" class="address-list">
          <view 
            v-for="addr in addressList"
            :key="addr.id"
            class="address-item"
            :class="{ active: selectedAddressId === addr.id }"
            @click="selectAddress(addr)"
          >
            <view class="addr-main">
              <view class="addr-user">
                <text class="addr-name">{{ addr.contactName }}</text>
                <text class="addr-phone">{{ addr.contactPhone }}</text>
              </view>
              <text class="addr-detail">{{ addr.address }}</text>
            </view>
            <view class="addr-check">
              <view :class="['radio-circle', selectedAddressId === addr.id && 'checked']"></view>
            </view>
          </view>
        </view>
        
        <!-- 表单填写 -->
        <view class="form-section">
          <view class="form-item">
            <text class="form-label">联系人</text>
            <input 
              class="form-input"
              v-model="form.contactName" 
              placeholder="请输入联系人姓名"
            />
          </view>
          <view class="form-item">
            <text class="form-label">联系电话</text>
            <input 
              class="form-input"
              v-model="form.contactPhone" 
              placeholder="请输入联系电话"
              type="tel"
            />
          </view>
          <view class="form-item">
            <text class="form-label">{{ form.deliveryType === 2 ? '收货地址' : '自提地点' }}</text>
            <input 
              class="form-input"
              v-model="form.address" 
              :placeholder="form.deliveryType === 2 ? '请输入收货地址' : '请输入自提地点'"
            />
          </view>
          <view class="form-item">
            <text class="form-label">约定时间</text>
            <input 
              class="form-input"
              v-model="form.deliveryTime" 
              placeholder="如：周六下午3点"
            />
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
            <text class="amount-value">¥{{ goods.price }}</text>
          </view>
          <view class="amount-row">
            <text class="amount-label">跑腿费</text>
            <text class="amount-value">¥{{ actualDeliveryFee }}</text>
          </view>
        </view>
        <view class="amount-total">
          <text class="total-label">合计</text>
          <view class="total-price">
            <text class="price-symbol">¥</text>
            <text class="price-value">{{ totalAmount }}</text>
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
      <text class="empty-text">商品不存在或已下架</text>
    </view>
    
    <!-- 底部提交栏 -->
    <view class="bottom-bar" v-if="goods">
      <view class="bar-left">
        <text class="pay-label">实付款</text>
        <view class="pay-price">
          <text class="price-symbol">¥</text>
          <text class="price-value">{{ totalAmount }}</text>
        </view>
      </view>
      <view class="submit-btn" :class="{ loading: submitting }" @click="handleSubmit">
        <up-loading-icon v-if="submitting" size="32" color="#fff"></up-loading-icon>
        <text v-else>提交订单</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getPublicGoodsDetail } from '@/apis/goods.js'
import { getAddressList } from '@/apis/address.js'
import { createOrder } from '@/apis/order.js'
import { getBaseUrl } from '@/config/site.js'

const imageBaseUrl = getBaseUrl().replace('/api', '')

const goods = ref(null)
const loading = ref(false)
const submitting = ref(false)
const goodsId = ref('')
const addressList = ref([])
const selectedAddressId = ref(null)
const deliveryFee = 5

const form = reactive({
  deliveryType: 2,
  contactName: '',
  contactPhone: '',
  address: '',
  deliveryTime: ''
})

const goBack = () => {
  uni.navigateBack()
}

const goodsImage = computed(() => {
  if (!goods.value || !goods.value.images || goods.value.images.length === 0) return ''
  const img = goods.value.images[0]
  if (img.startsWith('http')) return img
  return imageBaseUrl + img
})

const actualDeliveryFee = computed(() => {
  return form.deliveryType === 2 ? deliveryFee : 0
})

const totalAmount = computed(() => {
  if (!goods.value) return '0.00'
  return (parseFloat(goods.value.price) + actualDeliveryFee.value).toFixed(2)
})

const fetchGoodsDetail = () => {
  if (!goodsId.value) return
  
  loading.value = true
  getPublicGoodsDetail(goodsId.value, {
    onSuccess: (res) => {
      if (res.status !== 1) {
        uni.showToast({ title: '商品已下架', icon: 'none' })
        setTimeout(() => uni.navigateBack(), 1500)
        return
      }
      goods.value = res
      if (res.pickupAddress) {
        form.address = res.pickupAddress
      }
      loading.value = false
    },
    onError: () => {
      loading.value = false
    }
  })
}

const fetchAddressList = () => {
  getAddressList({
    showDefaultMsg: false,
    onSuccess: (res) => {
      addressList.value = res || []
      const defaultAddr = addressList.value.find(a => a.isDefault === 1)
      if (defaultAddr) {
        selectAddress(defaultAddr)
      }
    }
  })
}

const selectAddress = (addr) => {
  selectedAddressId.value = addr.id
  form.contactName = addr.contactName
  form.contactPhone = addr.contactPhone
  form.address = addr.address
}

const validateForm = () => {
  if (!form.contactName.trim()) {
    uni.showToast({ title: '请输入联系人', icon: 'none' })
    return false
  }
  if (!form.contactPhone.trim()) {
    uni.showToast({ title: '请输入联系电话', icon: 'none' })
    return false
  }
  if (!/^1\d{10}$/.test(form.contactPhone)) {
    uni.showToast({ title: '请输入正确的手机号', icon: 'none' })
    return false
  }
  if (!form.address.trim()) {
    uni.showToast({ title: form.deliveryType === 2 ? '请输入收货地址' : '请输入自提地点', icon: 'none' })
    return false
  }
  return true
}

const handleSubmit = () => {
  if (submitting.value) return
  if (!validateForm()) return
  
  submitting.value = true
  createOrder({
    goodsId: goodsId.value,
    deliveryType: form.deliveryType,
    address: form.address,
    contactName: form.contactName,
    contactPhone: form.contactPhone,
    deliveryTime: form.deliveryTime || ''
  }, {
    successMsg: '订单创建成功',
    onSuccess: (res) => {
      submitting.value = false
      uni.redirectTo({
        url: `/pages/order/pay?id=${res.id}`
      })
    },
    onError: () => {
      submitting.value = false
    }
  })
}

onLoad((options) => {
  const token = uni.getStorageSync('token')
  if (!token) {
    uni.showToast({ title: '请先登录', icon: 'none' })
    setTimeout(() => {
      uni.redirectTo({ url: '/pages/auth/login' })
    }, 1500)
    return
  }
  
  goodsId.value = options.id || ''
  if (!goodsId.value) {
    uni.showToast({ title: '参数错误', icon: 'none' })
    setTimeout(() => uni.navigateBack(), 1500)
    return
  }
  
  fetchGoodsDetail()
  fetchAddressList()
})
</script>

<style lang="scss" scoped>
$primary-color: #FF6B35;
$success-color: #2ECC71;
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
  padding: 24rpx;
}

// 商品卡片
.goods-card {
  display: flex;
  background: $bg-card;
  padding: 24rpx;
  border-radius: 16rpx;
  margin-bottom: 24rpx;
  box-shadow: $shadow-sm;
}

.goods-img {
  width: 180rpx;
  height: 180rpx;
  border-radius: 12rpx;
  flex-shrink: 0;
}

.goods-info {
  flex: 1;
  margin-left: 24rpx;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.goods-title {
  font-size: 28rpx;
  font-weight: 500;
  color: $text-primary;
  line-height: 1.5;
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

// 区块卡片
.section-card {
  background: $bg-card;
  border-radius: 16rpx;
  padding: 28rpx;
  margin-bottom: 24rpx;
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

// 配送方式
.delivery-options {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.delivery-item {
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

.delivery-icon {
  width: 72rpx;
  height: 72rpx;
  background: $bg-card;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20rpx;
}

.delivery-info {
  flex: 1;
}

.delivery-name {
  display: block;
  font-size: 28rpx;
  font-weight: 500;
  color: $text-primary;
  margin-bottom: 4rpx;
}

.delivery-fee {
  font-size: 24rpx;
  color: $primary-color;
  
  &.free {
    color: $success-color;
  }
}

.check-icon {
  margin-left: 16rpx;
}

// 地址列表
.address-list {
  margin-bottom: 24rpx;
}

.address-item {
  display: flex;
  align-items: center;
  padding: 20rpx;
  background: $bg-page;
  border-radius: 12rpx;
  margin-bottom: 12rpx;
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

.addr-main {
  flex: 1;
}

.addr-user {
  display: flex;
  gap: 20rpx;
  margin-bottom: 8rpx;
}

.addr-name {
  font-size: 28rpx;
  font-weight: 500;
  color: $text-primary;
}

.addr-phone {
  font-size: 28rpx;
  color: $text-secondary;
}

.addr-detail {
  font-size: 26rpx;
  color: $text-placeholder;
}

.addr-check {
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

// 表单区域
.form-section {
  border-top: 1rpx solid $border-color;
  padding-top: 20rpx;
}

.form-item {
  display: flex;
  align-items: center;
  padding: 24rpx 0;
  border-bottom: 1rpx solid $border-color;
  
  &:last-child {
    border-bottom: none;
  }
}

.form-label {
  width: 160rpx;
  font-size: 28rpx;
  color: $text-secondary;
  flex-shrink: 0;
}

.form-input {
  flex: 1;
  font-size: 28rpx;
  color: $text-primary;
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
  
  .price-symbol {
    font-size: 28rpx;
  }
  
  .price-value {
    font-size: 48rpx;
  }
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

// 底部提交栏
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

.submit-btn {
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
  
  &.loading {
    opacity: 0.8;
  }
}
</style>
