<template>
  <view class="page-container">
    <!-- 顶部导航 -->
    <up-navbar 
      title="找回密码" 
      :safeAreaInsetTop="true"
      :placeholder="true"
      :autoBack="true"
    ></up-navbar>
    
    <!-- 表单区域 -->
    <view class="form-section">
      <!-- 头部说明 -->
      <view class="form-header">
        <view class="header-icon">
          <up-icon name="lock" size="80" color="#FF6B35"></up-icon>
        </view>
        <text class="header-title">重置密码</text>
        <text class="header-desc">请输入注册时的信息验证身份</text>
      </view>
      
      <!-- 步骤指示器 -->
      <view class="steps">
        <view class="step" :class="{ active: true }">
          <view class="step-num">1</view>
          <text class="step-text">验证身份</text>
        </view>
        <view class="step-line"></view>
        <view class="step" :class="{ active: formData.newPassword }">
          <view class="step-num">2</view>
          <text class="step-text">设置新密码</text>
        </view>
      </view>
      
      <!-- 表单卡片 -->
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
            placeholder="请输入用户名"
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
            placeholder="注册时的邮箱"
            placeholder-class="input-placeholder"
          />
        </view>
        
        <!-- 手机号 -->
        <view class="input-group">
          <view class="input-label">
            <up-icon name="phone" size="36" color="#999"></up-icon>
            <text>手机号</text>
          </view>
          <input 
            v-model="formData.phone"
            class="input-field"
            type="number"
            maxlength="11"
            placeholder="注册时的手机号"
            placeholder-class="input-placeholder"
          />
        </view>
        
        <!-- 新密码 -->
        <view class="input-group">
          <view class="input-label">
            <up-icon name="lock" size="36" color="#999"></up-icon>
            <text>新密码</text>
          </view>
          <input 
            v-model="formData.newPassword"
            class="input-field"
            type="password"
            placeholder="至少6个字符"
            placeholder-class="input-placeholder"
          />
        </view>
      </view>
      
      <!-- 提交按钮 -->
      <view 
        class="submit-btn"
        :class="{ loading: loading }"
        @click="handleReset"
      >
        <text v-if="!loading">重置密码</text>
        <view v-else class="loading-wrap">
          <up-loading-icon size="36" color="#fff"></up-loading-icon>
          <text>提交中...</text>
        </view>
      </view>
      
      <!-- 返回登录 -->
      <view class="back-row" @click="goToLogin">
        <up-icon name="arrow-left" size="28" color="#FF6B35"></up-icon>
        <text class="back-link">返回登录</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { forgetPassword } from '@/apis/user.js'

const formData = ref({
  username: '',
  email: '',
  phone: '',
  newPassword: ''
})

const loading = ref(false)

/**
 * 返回上一页
 */
const goBack = () => {
  uni.navigateBack()
}

/**
 * 验证邮箱格式
 */
const validateEmail = (email) => {
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
  return emailRegex.test(email)
}

/**
 * 验证手机号格式
 */
const validatePhone = (phone) => {
  const phoneRegex = /^1[3-9]\d{9}$/
  return phoneRegex.test(phone)
}

/**
 * 表单验证
 */
const validateForm = () => {
  if (!formData.value.username) {
    uni.showToast({ title: '请输入用户名', icon: 'none' })
    return false
  }
  if (formData.value.username.length < 3 || formData.value.username.length > 50) {
    uni.showToast({ title: '用户名长度为3-50位', icon: 'none' })
    return false
  }
  if (!formData.value.email) {
    uni.showToast({ title: '请输入邮箱', icon: 'none' })
    return false
  }
  if (!validateEmail(formData.value.email)) {
    uni.showToast({ title: '邮箱格式不正确', icon: 'none' })
    return false
  }
  if (!formData.value.phone) {
    uni.showToast({ title: '请输入手机号', icon: 'none' })
    return false
  }
  if (!validatePhone(formData.value.phone)) {
    uni.showToast({ title: '手机号格式不正确', icon: 'none' })
    return false
  }
  if (!formData.value.newPassword) {
    uni.showToast({ title: '请输入新密码', icon: 'none' })
    return false
  }
  if (formData.value.newPassword.length < 6) {
    uni.showToast({ title: '密码长度至少6位', icon: 'none' })
    return false
  }
  return true
}

/**
 * 处理重置密码
 */
const handleReset = () => {
  if (loading.value) return
  if (!validateForm()) return

  loading.value = true

  forgetPassword({
    username: formData.value.username,
    email: formData.value.email,
    phone: formData.value.phone,
    newPassword: formData.value.newPassword
  }, {
    onSuccess: () => {
      loading.value = false
      uni.showToast({ title: '密码重置成功', icon: 'success' })
      setTimeout(() => {
        uni.redirectTo({ url: '/pages/auth/login' })
      }, 1500)
    },
    onError: () => {
      loading.value = false
    }
  })
}

/**
 * 跳转登录页面
 */
const goToLogin = () => {
  uni.navigateTo({ url: '/pages/auth/login' })
}
</script>

<style lang="scss" scoped>
$primary-color: #FF6B35;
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

// 步骤指示器
.steps {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 40rpx;
}

.step {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8rpx;
  
  &.active {
    .step-num {
      background: $primary-color;
      color: #fff;
    }
    .step-text {
      color: $primary-color;
    }
  }
}

.step-num {
  width: 48rpx;
  height: 48rpx;
  border-radius: 50%;
  background: $border-color;
  color: $text-placeholder;
  font-size: 24rpx;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s;
}

.step-text {
  font-size: 24rpx;
  color: $text-placeholder;
  transition: color 0.3s;
}

.step-line {
  width: 80rpx;
  height: 4rpx;
  background: $border-color;
  margin: 0 20rpx;
  margin-bottom: 32rpx;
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

// 返回登录
.back-row {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
}

.back-link {
  font-size: 28rpx;
  color: $primary-color;
  font-weight: 500;
}
</style>
