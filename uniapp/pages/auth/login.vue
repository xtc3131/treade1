<template>
  <view class="page-container">
    <!-- 顶部导航 -->
    <up-navbar 
      title="登录" 
      :safeAreaInsetTop="true"
      :placeholder="true"
      :autoBack="false"
      leftIcon=""
    ></up-navbar>
    
    <!-- 顶部装饰 -->
    <view class="header-bg">
      <view class="header-content">
        <view class="logo-wrap">
          <up-icon name="home" size="80" color="#fff"></up-icon>
        </view>
        <text class="app-name">校园二手</text>
        <text class="app-slogan">让闲置流转，让价值延续</text>
      </view>
    </view>
    
    <!-- 登录表单卡片 -->
    <view class="form-card">
      <text class="form-title">欢迎登录</text>
      
      <!-- 用户名输入 -->
      <view class="input-group">
        <view class="input-icon">
          <up-icon name="account" size="40" color="#999"></up-icon>
        </view>
        <input 
          v-model="loginForm.username"
          class="input-field"
          placeholder="请输入用户名"
          placeholder-class="input-placeholder"
        />
      </view>
      
      <!-- 密码输入 -->
      <view class="input-group">
        <view class="input-icon">
          <up-icon name="lock" size="40" color="#999"></up-icon>
        </view>
        <input 
          v-model="loginForm.password"
          class="input-field"
          type="password"
          placeholder="请输入密码"
          placeholder-class="input-placeholder"
        />
      </view>
      
      <!-- 忘记密码 -->
      <view class="forget-row">
        <text class="forget-link" @click="goToForget">忘记密码？</text>
      </view>
      
      <!-- 登录按钮 -->
      <view 
        class="login-btn" 
        :class="{ loading: loading }"
        @click="handleLogin"
      >
        <text v-if="!loading">登 录</text>
        <view v-else class="loading-wrap">
          <up-loading-icon size="36" color="#fff"></up-loading-icon>
          <text>登录中...</text>
        </view>
      </view>
      
      <!-- 注册入口 -->
      <view class="register-row">
        <text class="register-text">还没有账号？</text>
        <text class="register-link" @click="goToRegister">立即注册</text>
      </view>
    </view>
    
    <!-- 底部装饰 -->
    <view class="footer-text">
      <text>校园二手交易平台</text>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { useUserStore } from '@/store/user.js'

const userStore = useUserStore()

const loginForm = ref({
  username: '',
  password: ''
})

const loading = ref(false)

/**
 * 跳转注册页面
 */
const goToRegister = () => {
  uni.navigateTo({ url: '/pages/auth/register' })
}

/**
 * 跳转忘记密码页面
 */
const goToForget = () => {
  uni.navigateTo({ url: '/pages/auth/forget' })
}

/**
 * 处理登录
 */
const handleLogin = async () => {
  if (loading.value) return
  
  if (!loginForm.value.username) {
    uni.showToast({ title: '请输入用户名', icon: 'none' })
    return
  }
  if (!loginForm.value.password) {
    uni.showToast({ title: '请输入密码', icon: 'none' })
    return
  }

  try {
    loading.value = true
    const res = await userStore.login({
      username: loginForm.value.username,
      password: loginForm.value.password
    })
    
    // 管理员提示前往网页端
    if (res.userInfo?.userType === 'ADMIN' || res.userType === 'ADMIN') {
      userStore.clearUserInfo()
      uni.showToast({ title: '管理员请前往网页端操作', icon: 'none', duration: 2000 })
      return
    }
    
    uni.showToast({ title: '登录成功', icon: 'success' })
    setTimeout(() => {
      uni.redirectTo({ url: '/pages/my/my' })
    }, 1500)
  } catch (error) {
    console.error('登录失败:', error)
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
$primary-color: #FF6B35;
$text-primary: #333333;
$text-secondary: #666666;
$text-placeholder: #999999;
$bg-page: #F8F8F8;
$bg-card: #FFFFFF;
$border-color: #EEEEEE;
$shadow-md: 0 4rpx 24rpx rgba(0, 0, 0, 0.08);

.page-container {
  min-height: 100vh;
  background: $bg-page;
  display: flex;
  flex-direction: column;
}

// 顶部装饰背景
.header-bg {
  background: $primary-color;
  padding: 60rpx 40rpx 120rpx;
  border-radius: 0 0 60rpx 60rpx;
}

.header-content {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.logo-wrap {
  width: 140rpx;
  height: 140rpx;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 24rpx;
}

.app-name {
  font-size: 44rpx;
  font-weight: 600;
  color: #fff;
  margin-bottom: 12rpx;
}

.app-slogan {
  font-size: 26rpx;
  color: rgba(255, 255, 255, 0.8);
}

// 表单卡片
.form-card {
  background: $bg-card;
  margin: -60rpx 32rpx 0;
  padding: 48rpx 40rpx;
  border-radius: 24rpx;
  box-shadow: $shadow-md;
}

.form-title {
  display: block;
  font-size: 40rpx;
  font-weight: 600;
  color: $text-primary;
  text-align: center;
  margin-bottom: 48rpx;
}

// 输入框组
.input-group {
  display: flex;
  align-items: center;
  height: 96rpx;
  background: $bg-page;
  border-radius: 48rpx;
  padding: 0 32rpx;
  margin-bottom: 28rpx;
}

.input-icon {
  margin-right: 20rpx;
}

.input-field {
  flex: 1;
  height: 100%;
  font-size: 30rpx;
  color: $text-primary;
}

.input-placeholder {
  color: $text-placeholder;
}

// 忘记密码
.forget-row {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 40rpx;
}

.forget-link {
  font-size: 26rpx;
  color: $primary-color;
}

// 登录按钮
.login-btn {
  height: 96rpx;
  background: $primary-color;
  border-radius: 48rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 32rpx;
  transition: transform 0.2s, opacity 0.2s;
  
  text {
    font-size: 34rpx;
    font-weight: 500;
    color: #fff;
  }
  
  &:active {
    transform: scale(0.98);
    opacity: 0.9;
  }
  
  &.loading {
    opacity: 0.8;
  }
}

.loading-wrap {
  display: flex;
  align-items: center;
  gap: 12rpx;
  
  text {
    font-size: 30rpx;
    color: #fff;
  }
}

// 注册入口
.register-row {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
}

.register-text {
  font-size: 28rpx;
  color: $text-secondary;
}

.register-link {
  font-size: 28rpx;
  color: $primary-color;
  font-weight: 500;
}

// 底部文字
.footer-text {
  flex: 1;
  display: flex;
  align-items: flex-end;
  justify-content: center;
  padding-bottom: 60rpx;
  
  text {
    font-size: 24rpx;
    color: $text-placeholder;
  }
}
</style>
