<template>
  <view class="page-container">
    <!-- 顶部导航 -->
    <up-navbar 
      title="我的钱包" 
      :safeAreaInsetTop="true"
      :placeholder="true"
      :autoBack="true"
    ></up-navbar>
    
    <!-- 内容区域 -->
    <view class="content-area">
      <!-- 余额卡片 -->
      <view class="balance-card">
        <view class="balance-header">
          <text class="balance-label">账户余额</text>
          <view class="balance-tip">
            <up-icon name="info-circle" size="24" color="rgba(255,255,255,0.8)"></up-icon>
            <text>模拟钱包</text>
          </view>
        </view>
        <view class="balance-amount">
          <text class="currency">¥</text>
          <text class="amount">{{ balance }}</text>
        </view>
        <view class="recharge-btn" @click="showRechargePopup = true">
          <up-icon name="plus" size="28" color="#FF6B35"></up-icon>
          <text>充值</text>
        </view>
      </view>

      <!-- 收支明细 -->
      <view class="record-section">
        <view class="section-header">
          <text class="section-title">收支明细</text>
        </view>

        <!-- 加载状态 -->
        <view v-if="loading && recordList.length === 0" class="loading-section">
          <up-loading-icon size="48" color="#FF6B35"></up-loading-icon>
          <text>加载中...</text>
        </view>

        <!-- 空状态 -->
        <view v-else-if="recordList.length === 0" class="empty-section">
          <up-icon name="list" size="100" color="#ddd"></up-icon>
          <text class="empty-text">暂无收支记录</text>
        </view>

        <!-- 记录列表 -->
        <view v-else class="record-list">
          <view 
            v-for="item in recordList" 
            :key="item.id" 
            class="record-item"
          >
            <view class="record-left">
              <view :class="['record-icon', item.type === 1 ? 'income' : 'expense']">
                <up-icon 
                  :name="item.type === 1 ? 'arrow-down' : 'arrow-up'" 
                  size="32"
                  :color="item.type === 1 ? '#2ECC71' : '#E74C3C'"
                ></up-icon>
              </view>
              <view class="record-info">
                <text class="record-remark">{{ item.remark || (item.type === 1 ? '收入' : '支出') }}</text>
                <text class="record-time">{{ formatTime(item.createTime) }}</text>
              </view>
            </view>
            <view class="record-right">
              <text :class="['record-amount', item.type === 1 ? 'income' : 'expense']">
                {{ item.type === 1 ? '+' : '-' }}¥{{ formatAmount(item.amount) }}
              </text>
            </view>
          </view>
        </view>

        <!-- 加载更多 -->
        <view v-if="recordList.length > 0" class="load-more">
          <view v-if="loadStatus === 'loading'" class="load-status">
            <up-loading-icon size="32" color="#FF6B35"></up-loading-icon>
            <text>加载中...</text>
          </view>
          <text v-else-if="loadStatus === 'nomore'" class="load-status">没有更多了</text>
          <view v-else class="load-status" @click="loadMore">
            <text>点击加载更多</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 充值弹窗 -->
    <up-popup 
      :show="showRechargePopup" 
      mode="bottom" 
      round="20"
      @close="showRechargePopup = false"
    >
      <view class="recharge-popup">
        <view class="popup-header">
          <text class="popup-title">模拟充值</text>
          <view class="popup-close" @click="showRechargePopup = false">
            <up-icon name="close" size="36" color="#999"></up-icon>
          </view>
        </view>
        
        <view class="popup-body">
          <text class="amount-label">充值金额</text>
          
          <!-- 快捷金额 -->
          <view class="quick-amounts">
            <view 
              v-for="item in quickAmounts" 
              :key="item"
              :class="['quick-item', rechargeAmount == item ? 'active' : '']"
              @click="selectQuickAmount(item)"
            >
              <text class="quick-symbol">¥</text>
              <text class="quick-value">{{ item }}</text>
            </view>
          </view>
          
          <!-- 自定义金额 -->
          <view class="custom-amount">
            <text class="currency-prefix">¥</text>
            <input 
              v-model="rechargeAmount" 
              type="digit"
              placeholder="输入其他金额"
              class="amount-input"
            />
          </view>
          
          <view class="amount-tip">
            <up-icon name="info-circle" size="24" color="#F39C12"></up-icon>
            <text>单次充值金额不超过10000元</text>
          </view>
        </view>
        
        <view class="popup-footer">
          <view 
            class="confirm-btn" 
            :class="{ disabled: !rechargeAmount || rechargeAmount <= 0, loading: recharging }"
            @click="handleRecharge"
          >
            <up-loading-icon v-if="recharging" size="32" color="#fff"></up-loading-icon>
            <text v-else>确认充值</text>
          </view>
        </view>
      </view>
    </up-popup>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { onShow, onReachBottom } from '@dcloudio/uni-app'
import { getWalletBalance, getWalletRecordPage, rechargeWallet } from '@/apis/wallet.js'

const balance = ref('0.00')
const recordList = ref([])
const loading = ref(false)
const loadStatus = ref('loadmore')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const showRechargePopup = ref(false)
const rechargeAmount = ref('')
const recharging = ref(false)
const quickAmounts = [10, 50, 100, 200, 500, 1000]

const formatTime = (time) => {
  if (!time) return '-'
  return time.replace('T', ' ').substring(0, 16)
}

const formatAmount = (amount) => {
  if (!amount) return '0.00'
  return Number(amount).toFixed(2)
}

const fetchBalance = () => {
  getWalletBalance({
    showDefaultMsg: false,
    onSuccess: (res) => {
      balance.value = res.balance ? Number(res.balance).toFixed(2) : '0.00'
    }
  })
}

const fetchRecords = (isRefresh = false) => {
  if (isRefresh) {
    currentPage.value = 1
    recordList.value = []
  }

  loading.value = true
  loadStatus.value = 'loading'

  getWalletRecordPage({
    current: currentPage.value,
    size: pageSize.value
  }, {
    showDefaultMsg: false,
    onSuccess: (res) => {
      const records = res.records || []
      if (isRefresh) {
        recordList.value = records
      } else {
        recordList.value = [...recordList.value, ...records]
      }
      total.value = res.total || 0
      loading.value = false
      loadStatus.value = recordList.value.length >= total.value ? 'nomore' : 'loadmore'
    },
    onError: () => {
      loading.value = false
      loadStatus.value = 'loadmore'
    }
  })
}

const loadMore = () => {
  if (loadStatus.value === 'nomore' || loading.value) return
  currentPage.value++
  fetchRecords()
}

const selectQuickAmount = (amount) => {
  rechargeAmount.value = amount
}

const handleRecharge = () => {
  if (recharging.value) return
  
  const amount = Number(rechargeAmount.value)
  if (!amount || amount <= 0) {
    uni.showToast({ title: '请输入有效金额', icon: 'none' })
    return
  }
  if (amount > 10000) {
    uni.showToast({ title: '单次充值不超过10000元', icon: 'none' })
    return
  }

  recharging.value = true
  rechargeWallet({ amount }, {
    successMsg: '充值成功',
    onSuccess: (res) => {
      recharging.value = false
      showRechargePopup.value = false
      rechargeAmount.value = ''
      balance.value = res.balance ? Number(res.balance).toFixed(2) : '0.00'
      fetchRecords(true)
    },
    onError: () => {
      recharging.value = false
    }
  })
}

onReachBottom(() => { loadMore() })
onShow(() => {
  fetchBalance()
  fetchRecords(true)
})
onMounted(() => {
  fetchBalance()
  fetchRecords(true)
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

.content-area {
  padding: 24rpx 24rpx 48rpx;
}

// 余额卡片
.balance-card {
  background: $primary-color;
  border-radius: 20rpx;
  padding: 40rpx;
  margin-bottom: 24rpx;
  position: relative;
  overflow: hidden;
  
  &::before {
    content: '';
    position: absolute;
    top: -50%;
    right: -20%;
    width: 300rpx;
    height: 300rpx;
    border-radius: 50%;
    background: rgba(255, 255, 255, 0.1);
  }
}

.balance-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}

.balance-label {
  font-size: 28rpx;
  color: rgba(255, 255, 255, 0.9);
}

.balance-tip {
  display: flex;
  align-items: center;
  gap: 8rpx;
  
  text {
    font-size: 24rpx;
    color: rgba(255, 255, 255, 0.8);
  }
}

.balance-amount {
  display: flex;
  align-items: baseline;
  margin-bottom: 24rpx;
}

.currency {
  font-size: 36rpx;
  color: #fff;
  margin-right: 8rpx;
}

.amount {
  font-size: 72rpx;
  font-weight: 700;
  color: #fff;
  font-family: 'DIN', 'Helvetica Neue', sans-serif;
}

.recharge-btn {
  position: absolute;
  right: 40rpx;
  top: 50%;
  transform: translateY(-50%);
  background: #fff;
  border-radius: 40rpx;
  padding: 16rpx 32rpx;
  display: flex;
  align-items: center;
  gap: 8rpx;
  transition: all 0.2s;
  
  text {
    font-size: 28rpx;
    color: $primary-color;
    font-weight: 600;
  }
  
  &:active {
    transform: translateY(-50%) scale(0.96);
  }
}

// 收支明细
.record-section {
  background: $bg-card;
  border-radius: 16rpx;
  padding: 24rpx;
  box-shadow: $shadow-sm;
}

.section-header {
  margin-bottom: 24rpx;
}

.section-title {
  font-size: 32rpx;
  font-weight: 600;
  color: $text-primary;
}

.loading-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 80rpx 0;
  gap: 20rpx;
  
  text {
    font-size: 28rpx;
    color: $text-placeholder;
  }
}

.empty-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 80rpx 0;
}

.empty-text {
  margin-top: 20rpx;
  font-size: 28rpx;
  color: $text-secondary;
}

.record-list {
  display: flex;
  flex-direction: column;
}

.record-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx 0;
  border-bottom: 1rpx solid $border-color;
  
  &:last-child {
    border-bottom: none;
  }
}

.record-left {
  display: flex;
  align-items: center;
  gap: 20rpx;
}

.record-icon {
  width: 72rpx;
  height: 72rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  
  &.income {
    background: rgba($success-color, 0.1);
  }
  
  &.expense {
    background: rgba($error-color, 0.1);
  }
}

.record-info {
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.record-remark {
  font-size: 30rpx;
  color: $text-primary;
}

.record-time {
  font-size: 24rpx;
  color: $text-placeholder;
}

.record-amount {
  font-size: 34rpx;
  font-weight: 600;
  font-family: 'DIN', 'Helvetica Neue', sans-serif;
  
  &.income {
    color: $success-color;
  }
  
  &.expense {
    color: $error-color;
  }
}

.load-more {
  padding: 24rpx 0;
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

// 充值弹窗
.recharge-popup {
  padding: 32rpx;
  padding-bottom: calc(32rpx + env(safe-area-inset-bottom));
}

.popup-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32rpx;
}

.popup-title {
  font-size: 36rpx;
  font-weight: 600;
  color: $text-primary;
}

.popup-close {
  width: 60rpx;
  height: 60rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.popup-body {
  margin-bottom: 32rpx;
}

.amount-label {
  font-size: 28rpx;
  color: $text-secondary;
  margin-bottom: 24rpx;
  display: block;
}

.quick-amounts {
  display: flex;
  flex-wrap: wrap;
  gap: 20rpx;
  margin-bottom: 32rpx;
}

.quick-item {
  width: calc(33.33% - 14rpx);
  height: 88rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #F5F5F5;
  border-radius: 12rpx;
  border: 2rpx solid transparent;
  transition: all 0.2s;
  
  &.active {
    background: rgba($primary-color, 0.1);
    border-color: $primary-color;
  }
  
  &:active {
    transform: scale(0.96);
  }
}

.quick-symbol {
  font-size: 26rpx;
  color: $text-secondary;
  margin-right: 4rpx;
  
  .active & {
    color: $primary-color;
  }
}

.quick-value {
  font-size: 32rpx;
  font-weight: 600;
  color: $text-primary;
  font-family: 'DIN', 'Helvetica Neue', sans-serif;
  
  .active & {
    color: $primary-color;
  }
}

.custom-amount {
  display: flex;
  align-items: center;
  background: #F5F5F5;
  border-radius: 12rpx;
  padding: 0 24rpx;
  margin-bottom: 20rpx;
}

.currency-prefix {
  font-size: 34rpx;
  color: $text-primary;
  margin-right: 12rpx;
}

.amount-input {
  flex: 1;
  height: 88rpx;
  font-size: 32rpx;
  color: $text-primary;
}

.amount-tip {
  display: flex;
  align-items: center;
  gap: 8rpx;
  
  text {
    font-size: 24rpx;
    color: $warning-color;
  }
}

.popup-footer {
  margin-top: 16rpx;
}

.confirm-btn {
  height: 88rpx;
  border-radius: 44rpx;
  background: $primary-color;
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
    transform: scale(0.98);
  }
  
  &.disabled {
    background: #ccc;
  }
  
  &.loading {
    opacity: 0.7;
  }
}
</style>
