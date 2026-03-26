<template>
  <view class="page-container">
    <!-- 顶部导航 -->
    <up-navbar 
      title="注册账号" 
      :safeAreaInsetTop="true"
      :placeholder="true"
      :autoBack="true"
    ></up-navbar>
    
    <!-- 注册表单 -->
    <view class="form-section">
      <!-- 头部说明 -->
      <view class="form-header">
        <view class="header-icon">
          <up-icon name="account-fill" size="80" color="#FF6B35"></up-icon>
        </view>
        <text class="header-title">创建新账号</text>
        <text class="header-desc">加入校园二手，开启闲置交易之旅</text>
      </view>
      
      <!-- 表单内容 -->
      <view class="form-card">
        <!-- 用户名 -->
        <view class="input-group">
          <view class="input-label">
            <up-icon name="account" size="36" color="#999"></up-icon>
            <text>用户名</text>
          </view>
          <input 
            v-model="formData.username"
            class="input-field"
            placeholder="3-20个字符"
            placeholder-class="input-placeholder"
          />
        </view>
        
        <!-- 邮箱 -->
        <view class="input-group">
          <view class="input-label">
            <up-icon name="email" size="36" color="#999"></up-icon>
            <text>邮箱</text>
          </view>
          <input 
            v-model="formData.email"
            class="input-field"
            placeholder="用于找回密码"
            placeholder-class="input-placeholder"
          />
        </view>
        
        <!-- 密码 -->
        <view class="input-group">
          <view class="input-label">
            <up-icon name="lock" size="36" color="#999"></up-icon>
            <text>密码</text>
          </view>
          <input 
            v-model="formData.password"
            class="input-field"
            type="password"
            placeholder="至少6个字符"
            placeholder-class="input-placeholder"
          />
        </view>
        
        <!-- 确认密码 -->
        <view class="input-group">
          <view class="input-label">
            <up-icon name="lock" size="36" color="#999"></up-icon>
            <text>确认密码</text>
          </view>
          <input 
            v-model="formData.confirmPassword"
            class="input-field"
            type="password"
            placeholder="再次输入密码"
            placeholder-class="input-placeholder"
          />
        </view>
      </view>
      
      <!-- 注册按钮 -->
      <view 
        class="submit-btn"
        :class="{ loading: loading }"
        @click="handleRegister"
      >
        <text v-if="!loading">立即注册</text>
        <view v-else class="loading-wrap">
          <up-loading-icon size="36" color="#fff"></up-loading-icon>
          <text>注册中...</text>
        </view>
      </view>
      
      <!-- 登录入口 -->
      <view class="login-row">
        <text class="login-text">已有账号？</text>
        <text class="login-link" @click="goToLogin">立即登录</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { register } from '@/apis/user.js'

const loading = ref(false)

const formData = reactive({
  username: '',
  email: '',
  password: '',
  confirmPassword: ''
})

/**
 * 返回上一页
 */
const goBack = () => {
  uni.navigateBack()
}

/**
 * 表单验证
 */
const validateForm = () => {
  if (!formData.username) {
    uni.showToast({ title: '请输入用户名', icon: 'none' })
    return false
  }
  if (formData.username.length < 3 || formData.username.length > 20) {
    uni.showToast({ title: '用户名长度3-20个字符', icon: 'none' })
    return false
  }
  if (!formData.email) {
    uni.showToast({ title: '请输入邮箱', icon: 'none' })
    return false
  }
  const emailReg = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
  if (!emailReg.test(formData.email)) {
    uni.showToast({ title: '邮箱格式不正确', icon: 'none' })
    return false
  }
  if (!formData.password) {
    uni.showToast({ title: '请输入密码', icon: 'none' })
    return false
  }
  if (formData.password.length < 6) {
    uni.showToast({ title: '密码至少6个字符', icon: 'none' })
    return false
  }
  if (formData.password !== formData.confirmPassword) {
    uni.showToast({ title: '两次密码不一致', icon: 'none' })
    return false
  }
  return true
}

/**
 * 处理注册
 */
const handleRegister = () => {
  if (loading.value) return
  if (!validateForm()) return

  loading.value = true
  
  register({
    username: formData.username,
    email: formData.email,
    password: formData.password,
    confirmPassword: formData.confirmPassword
  }, {
    successMsg: '注册成功',
    showDefaultMsg: false,
    onSuccess: () => {
      loading.value = false
      setTimeout(() => {
        uni.redirectTo({ url: '/pages/auth/login' })
      }, 1500)
    },
    onError: (error) => {
      loading.value = false
      if (error && error.message) {
        uni.showToast({ title: error.message, icon: 'none' })
      }
    }
  })
}

/**
 * 跳转登录页
 */
const goToLogin = () => {
  uni.navigateTo({ url: '/pages/auth/login' })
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
$shadow-sm: 0 2rpx 12rpx rgba(0, 0, 0, 0.06);

.page-container {
  min-height: 100vh;
  background: $bg-page;
}

// 表单区域
.form-section {
  padding: 40rpx 32rpx;
}

// 头部说明
.form-header {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 40rpx;
}

.header-icon {
  width: 120rpx;
  height: 120rpx;
  background: rgba($primary-color, 0.1);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 20rpx;
}

.header-title {
  font-size: 36rpx;
  font-weight: 600;
  color: $text-primary;
  margin-bottom: 12rpx;
}

.header-desc {
  font-size: 26rpx;
  color: $text-secondary;
}

// 表单卡片
.form-card {
  background: $bg-card;
  border-radius: 20rpx;
  padding: 16rpx 0;
  box-shadow: $shadow-sm;
  margin-bottom: 40rpx;
}

// 输入框组
.input-group {
  display: flex;
  align-items: center;
  padding: 28rpx 32rpx;
  border-bottom: 1rpx solid $border-color;
  
  &:last-child {
    border-bottom: none;
  }
}

.input-label {
  display: flex;
  align-items: center;
  gap: 12rpx;
  width: 180rpx;
  flex-shrink: 0;
  
  text {
    font-size: 28rpx;
    color: $text-secondary;
  }
}

.input-field {
  flex: 1;
  height: 60rpx;
  font-size: 30rpx;
  color: $text-primary;
  text-align: right;
}

.input-placeholder {
  color: $text-placeholder;
}

// 提交按钮
.submit-btn {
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

// 登录入口
.login-row {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
}

.login-text {
  font-size: 28rpx;
  color: $text-secondary;
}

.login-link {
  font-size: 28rpx;
  color: $primary-color;
  font-weight: 500;
}
</style>
