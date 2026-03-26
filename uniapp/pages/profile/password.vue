<template>
  <view class="page-container">
    <!-- 顶部导航 -->
    <up-navbar 
      title="修改密码" 
      :safeAreaInsetTop="true"
      :placeholder="true"
      :autoBack="true"
    ></up-navbar>
    
    <!-- 内容区域 -->
    <view class="content-area">
      <!-- 表单卡片 -->
      <view class="form-card">
        <view class="form-item">
          <text class="item-label">旧密码</text>
          <view class="item-input">
            <input 
              v-model="formData.oldPassword" 
              :type="showOldPwd ? 'text' : 'password'"
              placeholder="请输入旧密码"
              class="input-field"
            />
            <view class="pwd-toggle" @click="showOldPwd = !showOldPwd">
              <up-icon :name="showOldPwd ? 'eye' : 'eye-off'" size="36" color="#999"></up-icon>
            </view>
          </view>
        </view>
        
        <view class="form-item">
          <text class="item-label">新密码</text>
          <view class="item-input">
            <input 
              v-model="formData.newPassword" 
              :type="showNewPwd ? 'text' : 'password'"
              placeholder="请输入新密码（6-20位）"
              class="input-field"
            />
            <view class="pwd-toggle" @click="showNewPwd = !showNewPwd">
              <up-icon :name="showNewPwd ? 'eye' : 'eye-off'" size="36" color="#999"></up-icon>
            </view>
          </view>
        </view>
        
        <view class="form-item">
          <text class="item-label">确认密码</text>
          <view class="item-input">
            <input 
              v-model="formData.confirmPassword" 
              :type="showConfirmPwd ? 'text' : 'password'"
              placeholder="请再次输入新密码"
              class="input-field"
            />
            <view class="pwd-toggle" @click="showConfirmPwd = !showConfirmPwd">
              <up-icon :name="showConfirmPwd ? 'eye' : 'eye-off'" size="36" color="#999"></up-icon>
            </view>
          </view>
        </view>
      </view>

      <!-- 提示信息 -->
      <view class="tips-card">
        <view class="tip-item">
          <up-icon name="info-circle" size="28" color="#F39C12"></up-icon>
          <text>密码长度为6-20位</text>
        </view>
        <view class="tip-item">
          <up-icon name="info-circle" size="28" color="#F39C12"></up-icon>
          <text>建议使用字母、数字组合</text>
        </view>
      </view>

      <!-- 提交按钮 -->
      <view class="submit-section">
        <view class="submit-btn" :class="{ loading: submitting }" @click="handleSubmit">
          <up-loading-icon v-if="submitting" size="32" color="#fff"></up-loading-icon>
          <text v-else>确认修改</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useUserStore } from '@/store/user.js'
import { updatePassword } from '@/apis/user.js'
import { safeLogout } from '@/utils/auth.js'

const userStore = useUserStore()
const submitting = ref(false)
const showOldPwd = ref(false)
const showNewPwd = ref(false)
const showConfirmPwd = ref(false)

const formData = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const handleSubmit = () => {
  if (submitting.value) return
  
  if (!formData.oldPassword) {
    uni.showToast({ title: '请输入旧密码', icon: 'none' })
    return
  }
  
  if (!formData.newPassword) {
    uni.showToast({ title: '请输入新密码', icon: 'none' })
    return
  }
  
  if (formData.newPassword.length < 6 || formData.newPassword.length > 20) {
    uni.showToast({ title: '密码长度为6-20位', icon: 'none' })
    return
  }
  
  if (formData.newPassword !== formData.confirmPassword) {
    uni.showToast({ title: '两次输入的密码不一致', icon: 'none' })
    return
  }

  submitting.value = true
  updatePassword(userStore.userId, {
    oldPassword: formData.oldPassword,
    newPassword: formData.newPassword
  }, {
    successMsg: '密码修改成功，请重新登录',
    onSuccess: () => {
      submitting.value = false
      setTimeout(() => { safeLogout() }, 1500)
    },
    onError: () => {
      submitting.value = false
    }
  })
}
</script>

<style lang="scss" scoped>
$primary-color: #FF6B35;
$warning-color: #F39C12;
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

// 表单卡片
.form-card {
  background: $bg-card;
  border-radius: 16rpx;
  overflow: hidden;
  box-shadow: $shadow-sm;
  margin-bottom: 24rpx;
}

.form-item {
  padding: 24rpx;
  border-bottom: 1rpx solid $border-color;
  
  &:last-child {
    border-bottom: none;
  }
}

.item-label {
  font-size: 28rpx;
  color: $text-secondary;
  margin-bottom: 16rpx;
  display: block;
}

.item-input {
  display: flex;
  align-items: center;
  background: #F5F5F5;
  border-radius: 12rpx;
  padding: 0 16rpx;
}

.input-field {
  flex: 1;
  height: 80rpx;
  font-size: 30rpx;
  color: $text-primary;
}

.pwd-toggle {
  width: 60rpx;
  height: 60rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

// 提示卡片
.tips-card {
  background: rgba($warning-color, 0.1);
  border-radius: 16rpx;
  padding: 24rpx;
  margin-bottom: 48rpx;
}

.tip-item {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-bottom: 16rpx;
  
  &:last-child {
    margin-bottom: 0;
  }
  
  text {
    font-size: 26rpx;
    color: $text-secondary;
  }
}

// 提交按钮
.submit-section {
  padding: 0 24rpx;
}

.submit-btn {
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
    opacity: 0.9;
  }
  
  &.loading {
    opacity: 0.7;
  }
}
</style>
