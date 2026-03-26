<template>
  <view class="page-container">
    <!-- 顶部导航 -->
    <up-navbar 
      title="我的" 
      :safeAreaInsetTop="true"
      :placeholder="true"
      :autoBack="false"
      leftIcon=""
    ></up-navbar>
    
    <!-- 顶部用户区域 -->
    <view class="header-section">
      <!-- 未登录状态 -->
      <view v-if="!isLoggedIn" class="guest-card" @click="goToLogin">
        <view class="guest-avatar">
          <up-icon name="account" size="80" color="#ccc"></up-icon>
        </view>
        <view class="guest-info">
          <text class="guest-title">点击登录</text>
          <text class="guest-desc">登录后享受更多服务</text>
        </view>
        <up-icon name="arrow-right" size="36" color="#999"></up-icon>
      </view>
      
      <!-- 已登录状态 -->
      <view v-else class="user-card" @click="goToProfile">
        <view class="user-avatar">
          <image v-if="avatar" :src="avatar" class="avatar-img" mode="aspectFill"></image>
          <up-icon v-else name="account-fill" size="80" color="#FF6B35"></up-icon>
        </view>
        <view class="user-info">
          <view class="user-name-row">
            <text class="user-name">{{ displayName }}</text>
            <view v-if="authStatus === 2" class="verified-badge">
              <up-icon name="checkmark-circle-fill" size="28" color="#2ECC71"></up-icon>
              <text>已认证</text>
            </view>
          </view>
          <text class="user-id">ID: {{ userId }}</text>
        </view>
        <up-icon name="arrow-right" size="36" color="#999"></up-icon>
      </view>
      
      <!-- 钱包卡片 -->
      <view v-if="isLoggedIn" class="wallet-card" @click="goToWallet">
        <view class="wallet-info">
          <text class="wallet-label">账户余额</text>
          <view class="wallet-amount">
            <text class="amount-symbol">¥</text>
            <text class="amount-value">{{ balance }}</text>
          </view>
        </view>
        <view class="wallet-actions">
          <view class="wallet-btn" @click.stop="goToWallet">
            <text>充值</text>
          </view>
        </view>
      </view>
    </view>
    
    <!-- 订单区域 -->
    <view v-if="isLoggedIn" class="order-section">
      <view class="section-header">
        <text class="section-title">我的订单</text>
      </view>
      <view class="order-grid">
        <view class="order-item" @click="goToBuyOrders">
          <view class="order-icon buy">
            <up-icon name="bag" size="48" color="#FF6B35"></up-icon>
          </view>
          <text class="order-text">我买到的</text>
        </view>
        <view class="order-item" @click="goToSellOrders">
          <view class="order-icon sell">
            <up-icon name="tags" size="48" color="#2ECC71"></up-icon>
          </view>
          <text class="order-text">我卖出的</text>
        </view>
      </view>
    </view>
    
    <!-- 快捷功能 -->
    <view v-if="isLoggedIn" class="quick-section">
      <view class="quick-grid">
        <view class="quick-item" @click="goToPublish">
          <view class="quick-icon">
            <up-icon name="plus-circle" size="44" color="#FF6B35"></up-icon>
          </view>
          <text class="quick-text">发布商品</text>
        </view>
        <view class="quick-item" @click="goToMyGoods">
          <view class="quick-icon">
            <up-icon name="grid" size="44" color="#3498DB"></up-icon>
          </view>
          <text class="quick-text">我的发布</text>
        </view>
        <view class="quick-item" @click="goToMessages">
          <view class="quick-icon">
            <up-icon name="chat" size="44" color="#9B59B6"></up-icon>
            <view v-if="unreadCount > 0" class="badge">
              {{ unreadCount > 99 ? '99+' : unreadCount }}
            </view>
          </view>
          <text class="quick-text">我的消息</text>
        </view>
        <view class="quick-item" @click="goToAuth">
          <view class="quick-icon">
            <up-icon name="checkmark-circle" size="44" color="#2ECC71"></up-icon>
          </view>
          <text class="quick-text">校园认证</text>
        </view>
        <view class="quick-item" @click="goToReviews">
          <view class="quick-icon">
            <up-icon name="star" size="44" color="#F39C12"></up-icon>
          </view>
          <text class="quick-text">我的评价</text>
        </view>
      </view>
    </view>
    
    <!-- 功能菜单 -->
    <view class="menu-section">
      <view class="menu-card">
        <view class="menu-item" @click="goToAddress" v-if="isLoggedIn">
          <view class="menu-icon">
            <up-icon name="map" size="40" color="#FF6B35"></up-icon>
          </view>
          <text class="menu-text">收货地址</text>
          <up-icon name="arrow-right" size="32" color="#ccc"></up-icon>
        </view>
        
        <view class="menu-item" @click="goToPassword" v-if="isLoggedIn">
          <view class="menu-icon">
            <up-icon name="lock" size="40" color="#3498DB"></up-icon>
          </view>
          <text class="menu-text">修改密码</text>
          <up-icon name="arrow-right" size="32" color="#ccc"></up-icon>
        </view>
        
        <view class="menu-item" @click="goToFeedback">
          <view class="menu-icon">
            <up-icon name="edit-pen" size="40" color="#9B59B6"></up-icon>
          </view>
          <text class="menu-text">意见反馈</text>
          <up-icon name="arrow-right" size="32" color="#ccc"></up-icon>
        </view>
        
        <view class="menu-item" @click="goToNotice">
          <view class="menu-icon">
            <up-icon name="bell" size="40" color="#F39C12"></up-icon>
          </view>
          <text class="menu-text">平台公告</text>
          <up-icon name="arrow-right" size="32" color="#ccc"></up-icon>
        </view>
      </view>
      
      <!-- 客服热线卡片 -->
      <view v-if="adminPhone" class="hotline-card">
        <view class="hotline-icon">
          <up-icon name="phone" size="40" color="#fff"></up-icon>
        </view>
        <view class="hotline-info">
          <text class="hotline-label">管理员值班电话</text>
          <text class="hotline-phone">{{ adminPhone }}</text>
        </view>
        <view class="hotline-action" @click="callAdmin">
          <text>拨打</text>
        </view>
      </view>
    </view>
    
    <!-- 退出登录 -->
    <view v-if="isLoggedIn" class="logout-section">
      <view class="logout-btn" @click="handleLogout">
        <text>退出登录</text>
      </view>
    </view>
    
    <CustomTabbar />
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useUserStore } from '@/store/user.js'
import { safeLogout } from '@/utils/auth.js'
import { getFullFileUrl } from '@/utils/fileUtils.js'
import { getAuthStatus } from '@/apis/auth.js'
import { getWalletBalance } from '@/apis/wallet.js'
import { getUnreadCount } from '@/apis/chat.js'
import { getConfigByKey } from '@/apis/config.js'
import CustomTabbar from '@/components/common/CustomTabbar.vue'

const userStore = useUserStore()

// 计算属性
const isLoggedIn = computed(() => userStore.isLoggedIn)
const displayName = computed(() => userStore.displayName)
const avatar = computed(() => getFullFileUrl(userStore.avatar))
const userId = computed(() => userStore.userInfo?.id || '-')

// 认证状态
const authStatus = ref(0)

// 钱包余额
const balance = ref('0.00')

// 未读消息数
const unreadCount = ref(0)

// 管理员电话
const adminPhone = ref('')

/**
 * 获取认证状态
 */
const fetchAuthStatus = () => {
  if (!isLoggedIn.value) return
  getAuthStatus({
    showDefaultMsg: false,
    onSuccess: (res) => {
      authStatus.value = res.authStatus || 0
    }
  })
}

/**
 * 获取钱包余额
 */
const fetchWalletBalance = () => {
  if (!isLoggedIn.value) return
  getWalletBalance({
    showDefaultMsg: false,
    onSuccess: (res) => {
      balance.value = res.balance ? Number(res.balance).toFixed(2) : '0.00'
    }
  })
}

/**
 * 获取未读消息数
 */
const fetchUnreadCount = () => {
  if (!isLoggedIn.value) return
  getUnreadCount({
    showDefaultMsg: false,
    onSuccess: (res) => {
      unreadCount.value = res.count || 0
    }
  })
}

/**
 * 获取管理员电话
 */
const fetchAdminPhone = () => {
  getConfigByKey('admin_phone', {
    showDefaultMsg: false,
    onSuccess: (res) => {
      adminPhone.value = res.configValue || ''
    }
  })
}

/**
 * 拨打管理员电话
 */
const callAdmin = () => {
  if (!adminPhone.value) return
  uni.makePhoneCall({
    phoneNumber: adminPhone.value,
    fail: () => {
      uni.showToast({ title: '拨打失败', icon: 'none' })
    }
  })
}

// 页面跳转
const goToLogin = () => uni.navigateTo({ url: '/pages/auth/login' })
const goToProfile = () => uni.navigateTo({ url: '/pages/profile/index' })
const goToPublish = () => uni.navigateTo({ url: '/pages/goods/publish' })
const goToMyGoods = () => uni.navigateTo({ url: '/pages/goods/my' })
const goToWallet = () => uni.navigateTo({ url: '/pages/profile/wallet' })
const goToAuth = () => uni.navigateTo({ url: '/pages/profile/auth' })
const goToReviews = () => uni.navigateTo({ url: '/pages/profile/reviews' })
const goToAddress = () => uni.navigateTo({ url: '/pages/profile/address' })
const goToPassword = () => uni.navigateTo({ url: '/pages/profile/password' })
const goToBuyOrders = () => uni.navigateTo({ url: '/pages/order/buy' })
const goToSellOrders = () => uni.navigateTo({ url: '/pages/order/sell' })
const goToMessages = () => uni.navigateTo({ url: '/pages/chat/list' })
const goToFeedback = () => uni.navigateTo({ url: '/pages/feedback/list' })
const goToNotice = () => uni.navigateTo({ url: '/pages/notice/list' })

/**
 * 退出登录
 */
const handleLogout = () => {
  uni.showModal({
    title: '提示',
    content: '确定要退出登录吗？',
    confirmColor: '#FF6B35',
    success: async (res) => {
      if (res.confirm) {
        await safeLogout()
      }
    }
  })
}

onShow(() => {
  fetchAdminPhone()
  if (isLoggedIn.value) {
    fetchAuthStatus()
    fetchWalletBalance()
    fetchUnreadCount()
  }
})

onMounted(() => {
  fetchAdminPhone()
  if (isLoggedIn.value) {
    fetchAuthStatus()
    fetchWalletBalance()
    fetchUnreadCount()
  }
})
</script>

<style lang="scss" scoped>
$primary-color: #FF6B35;
$success-color: #2ECC71;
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
  padding-bottom: 140rpx;
}

// 顶部区域
.header-section {
  background: $primary-color;
  padding: 20rpx 32rpx 80rpx;
}

// 游客卡片
.guest-card {
  display: flex;
  align-items: center;
  background: $bg-card;
  padding: 32rpx;
  border-radius: 20rpx;
  box-shadow: $shadow-sm;
}

.guest-avatar {
  width: 120rpx;
  height: 120rpx;
  background: $bg-page;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 24rpx;
}

.guest-info {
  flex: 1;
}

.guest-title {
  display: block;
  font-size: 34rpx;
  font-weight: 600;
  color: $text-primary;
  margin-bottom: 8rpx;
}

.guest-desc {
  font-size: 26rpx;
  color: $text-secondary;
}

// 用户卡片
.user-card {
  display: flex;
  align-items: center;
  background: $bg-card;
  padding: 32rpx;
  border-radius: 20rpx;
  box-shadow: $shadow-sm;
  margin-bottom: 20rpx;
}

.user-avatar {
  width: 120rpx;
  height: 120rpx;
  background: rgba($primary-color, 0.1);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 24rpx;
  overflow: hidden;
}

.avatar-img {
  width: 100%;
  height: 100%;
}

.user-info {
  flex: 1;
}

.user-name-row {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-bottom: 8rpx;
}

.user-name {
  font-size: 36rpx;
  font-weight: 600;
  color: $text-primary;
}

.verified-badge {
  display: flex;
  align-items: center;
  gap: 4rpx;
  
  text {
    font-size: 22rpx;
    color: $success-color;
  }
}

.user-id {
  font-size: 24rpx;
  color: $text-placeholder;
}

// 钱包卡片
.wallet-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: $bg-card;
  padding: 28rpx 32rpx;
  border-radius: 20rpx;
  box-shadow: $shadow-sm;
}

.wallet-info {
  .wallet-label {
    display: block;
    font-size: 24rpx;
    color: $text-secondary;
    margin-bottom: 8rpx;
  }
}

.wallet-amount {
  display: flex;
  align-items: baseline;
}

.amount-symbol {
  font-size: 28rpx;
  color: $primary-color;
  font-weight: 600;
  margin-right: 4rpx;
}

.amount-value {
  font-size: 48rpx;
  color: $primary-color;
  font-weight: 700;
  font-family: 'DIN', 'Helvetica Neue', sans-serif;
}

.wallet-actions {
  display: flex;
  gap: 16rpx;
}

.wallet-btn {
  padding: 16rpx 32rpx;
  background: $primary-color;
  border-radius: 32rpx;
  
  text {
    font-size: 26rpx;
    color: #fff;
  }
  
  &.outline {
    background: transparent;
    border: 2rpx solid $primary-color;
    
    text {
      color: $primary-color;
    }
  }
  
  &:active {
    opacity: 0.9;
  }
}

// 订单区域
.order-section {
  margin: -40rpx 32rpx 24rpx;
  background: $bg-card;
  border-radius: 20rpx;
  padding: 28rpx;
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

.order-grid {
  display: flex;
  justify-content: space-around;
}

.order-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20rpx 40rpx;
  
  &:active {
    opacity: 0.8;
  }
}

.order-icon {
  width: 88rpx;
  height: 88rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 12rpx;
  
  &.buy {
    background: rgba($primary-color, 0.1);
  }
  
  &.sell {
    background: rgba($success-color, 0.1);
  }
}

.order-text {
  font-size: 26rpx;
  color: $text-primary;
}

// 快捷功能
.quick-section {
  margin: 0 32rpx 24rpx;
  background: $bg-card;
  border-radius: 20rpx;
  padding: 28rpx 20rpx;
  box-shadow: $shadow-sm;
}

.quick-grid {
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-start;
  gap: 20rpx;
}

.quick-item {
  width: calc(20% - 16rpx);
  display: flex;
  flex-direction: column;
  align-items: center;
  
  &:active {
    opacity: 0.8;
  }
}

.quick-icon {
  position: relative;
  margin-bottom: 12rpx;
}

.badge {
  position: absolute;
  top: -8rpx;
  right: -16rpx;
  min-width: 32rpx;
  height: 32rpx;
  padding: 0 8rpx;
  background: #E74C3C;
  border-radius: 16rpx;
  font-size: 20rpx;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
}

.quick-text {
  font-size: 24rpx;
  color: $text-secondary;
}

// 菜单区域
.menu-section {
  margin: 0 32rpx 24rpx;
}

.menu-card {
  background: $bg-card;
  border-radius: 20rpx;
  overflow: hidden;
  box-shadow: $shadow-sm;
}

.menu-item {
  display: flex;
  align-items: center;
  padding: 28rpx 32rpx;
  border-bottom: 1rpx solid $border-color;
  
  &:last-child {
    border-bottom: none;
  }
  
  &:active {
    background: $bg-page;
  }
}

.menu-icon {
  width: 72rpx;
  height: 72rpx;
  background: $bg-page;
  border-radius: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 24rpx;
}

.menu-text {
  flex: 1;
  font-size: 30rpx;
  color: $text-primary;
}

// 客服热线卡片
.hotline-card {
  display: flex;
  align-items: center;
  background: linear-gradient(135deg, $primary-color 0%, #FF8F5A 100%);
  border-radius: 20rpx;
  padding: 28rpx 32rpx;
  margin-top: 24rpx;
  box-shadow: 0 4rpx 16rpx rgba($primary-color, 0.3);
}

.hotline-icon {
  width: 72rpx;
  height: 72rpx;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 24rpx;
}

.hotline-info {
  flex: 1;
}

.hotline-label {
  display: block;
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.8);
  margin-bottom: 4rpx;
}

.hotline-phone {
  display: block;
  font-size: 36rpx;
  font-weight: 600;
  color: #fff;
  font-family: 'DIN', 'Helvetica Neue', sans-serif;
}

.hotline-action {
  padding: 16rpx 32rpx;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 32rpx;
  border: 2rpx solid rgba(255, 255, 255, 0.5);
  
  text {
    font-size: 26rpx;
    color: #fff;
  }
  
  &:active {
    background: rgba(255, 255, 255, 0.3);
  }
}

// 退出登录
.logout-section {
  margin: 40rpx 32rpx;
}

.logout-btn {
  height: 88rpx;
  background: $bg-card;
  border: 2rpx solid #E74C3C;
  border-radius: 44rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  
  text {
    font-size: 30rpx;
    color: #E74C3C;
  }
  
  &:active {
    background: rgba(#E74C3C, 0.05);
  }
}
</style>
