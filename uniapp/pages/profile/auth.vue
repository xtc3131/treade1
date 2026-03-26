<template>
  <view class="page-container">
    <!-- 顶部导航 -->
    <up-navbar 
      title="校园认证" 
      :safeAreaInsetTop="true"
      :placeholder="true"
      :autoBack="true"
    ></up-navbar>
    
    <!-- 内容区域 -->
    <view class="content-area">
      <!-- 已认证状态 -->
      <view v-if="authStatus === 2" class="status-card success">
        <view class="status-icon">
          <up-icon name="checkmark-circle-fill" size="80" color="#2ECC71"></up-icon>
        </view>
        <text class="status-title">认证已通过</text>
        
        <view class="info-card">
          <view class="info-row">
            <text class="info-label">学号/工号</text>
            <text class="info-value">{{ authInfo.studentNo }}</text>
          </view>
          <view class="info-row">
            <text class="info-label">姓名</text>
            <text class="info-value">{{ authInfo.realName }}</text>
          </view>
          <view class="info-row">
            <text class="info-label">学院</text>
            <text class="info-value">{{ authInfo.college }}</text>
          </view>
          <view class="info-row">
            <text class="info-label">年级</text>
            <text class="info-value">{{ authInfo.grade || '-' }}</text>
          </view>
          <view class="info-row">
            <text class="info-label">身份</text>
            <text class="info-value">{{ authInfo.identityType === 1 ? '学生' : '教职工' }}</text>
          </view>
        </view>
      </view>

      <!-- 待审核状态 -->
      <view v-else-if="authStatus === 1" class="status-card pending">
        <view class="status-icon">
          <up-icon name="clock-fill" size="80" color="#3498DB"></up-icon>
        </view>
        <text class="status-title">认证审核中</text>
        <text class="status-desc">您的认证申请正在审核中，请耐心等待</text>
        
        <view class="info-card">
          <view class="info-row">
            <text class="info-label">学号/工号</text>
            <text class="info-value">{{ authInfo.studentNo }}</text>
          </view>
          <view class="info-row">
            <text class="info-label">姓名</text>
            <text class="info-value">{{ authInfo.realName }}</text>
          </view>
          <view class="info-row">
            <text class="info-label">学院</text>
            <text class="info-value">{{ authInfo.college }}</text>
          </view>
          <view class="info-row">
            <text class="info-label">提交时间</text>
            <text class="info-value">{{ formatTime(authInfo.createTime) }}</text>
          </view>
        </view>
      </view>

      <!-- 认证失败状态 -->
      <view v-else-if="authStatus === 3" class="status-card failed">
        <view class="status-icon">
          <up-icon name="close-circle-fill" size="80" color="#E74C3C"></up-icon>
        </view>
        <text class="status-title">认证未通过</text>
        <text class="status-desc">{{ authInfo.rejectReason || '审核未通过，请重新提交' }}</text>
        
        <view class="retry-btn" @click="showForm = true">
          <text>重新提交</text>
        </view>
      </view>

      <!-- 未认证或重新提交表单 -->
      <view v-if="authStatus === 0 || showForm" class="form-section">
        <view class="form-header">
          <text class="form-title">提交认证申请</text>
          <text class="form-desc">请填写真实信息，以便审核</text>
        </view>

        <view class="form-card">
          <!-- 身份类型 -->
          <view class="form-item">
            <text class="item-label">身份类型</text>
            <view class="radio-group">
              <view 
                class="radio-item" 
                :class="{ active: formData.identityType === 1 }"
                @click="formData.identityType = 1"
              >
                <view class="radio-dot"></view>
                <text>学生</text>
              </view>
              <view 
                class="radio-item" 
                :class="{ active: formData.identityType === 2 }"
                @click="formData.identityType = 2"
              >
                <view class="radio-dot"></view>
                <text>教职工</text>
              </view>
            </view>
          </view>

          <!-- 学号/工号 -->
          <view class="form-item">
            <text class="item-label">学号/工号</text>
            <input 
              v-model="formData.studentNo" 
              placeholder="请输入学号或工号"
              class="input-field"
            />
          </view>

          <!-- 真实姓名 -->
          <view class="form-item">
            <text class="item-label">真实姓名</text>
            <input 
              v-model="formData.realName" 
              placeholder="请输入真实姓名"
              class="input-field"
            />
          </view>

          <!-- 学院 -->
          <view class="form-item">
            <text class="item-label">学院</text>
            <input 
              v-model="formData.college" 
              placeholder="请输入所在学院"
              class="input-field"
            />
          </view>

          <!-- 年级 -->
          <view class="form-item">
            <text class="item-label">年级（选填）</text>
            <view class="picker-field" @click="showGradePicker = true">
              <text :class="{ placeholder: !formData.grade }">
                {{ formData.grade || '请选择年级' }}
              </text>
              <up-icon name="arrow-right" size="28" color="#ccc"></up-icon>
            </view>
          </view>
        </view>

        <!-- 提交按钮 -->
        <view class="submit-section">
          <view class="submit-btn" :class="{ loading: submitting }" @click="handleSubmit">
            <up-loading-icon v-if="submitting" size="32" color="#fff"></up-loading-icon>
            <text v-else>提交认证</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 年级选择器 -->
    <up-picker 
      :show="showGradePicker" 
      :columns="gradeColumns"
      @confirm="handleGradeConfirm"
      @cancel="showGradePicker = false"
    ></up-picker>
  </view>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { submitAuth, getAuthStatus } from '@/apis/auth.js'

const submitting = ref(false)
const authStatus = ref(0)
const authInfo = ref({})
const showForm = ref(false)
const showGradePicker = ref(false)

const gradeColumns = [['2021级', '2022级', '2023级', '2024级', '2025级']]

const formData = reactive({
  identityType: 1,
  studentNo: '',
  realName: '',
  college: '',
  grade: ''
})

const formatTime = (time) => {
  if (!time) return '-'
  return time.replace('T', ' ').substring(0, 19)
}

const fetchAuthStatus = () => {
  getAuthStatus({
    showDefaultMsg: false,
    onSuccess: (res) => {
      authStatus.value = res.authStatus || 0
      authInfo.value = res
    }
  })
}

const handleGradeConfirm = (e) => {
  formData.grade = e.value[0]
  showGradePicker.value = false
}

const handleSubmit = () => {
  if (submitting.value) return
  
  if (!formData.studentNo) {
    uni.showToast({ title: '请输入学号/工号', icon: 'none' })
    return
  }
  
  if (!formData.realName) {
    uni.showToast({ title: '请输入真实姓名', icon: 'none' })
    return
  }
  
  if (!formData.college) {
    uni.showToast({ title: '请输入所在学院', icon: 'none' })
    return
  }

  submitting.value = true
  submitAuth({
    identityType: formData.identityType,
    studentNo: formData.studentNo,
    realName: formData.realName,
    college: formData.college,
    grade: formData.grade
  }, {
    successMsg: '认证申请已提交，请等待审核',
    onSuccess: () => {
      submitting.value = false
      showForm.value = false
      fetchAuthStatus()
    },
    onError: () => {
      submitting.value = false
    }
  })
}

onShow(() => { fetchAuthStatus() })
onMounted(() => { fetchAuthStatus() })
</script>

<style lang="scss" scoped>
$primary-color: #FF6B35;
$success-color: #2ECC71;
$info-color: #3498DB;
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

// 状态卡片
.status-card {
  background: $bg-card;
  border-radius: 16rpx;
  padding: 48rpx 32rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  box-shadow: $shadow-sm;
  margin-bottom: 24rpx;
}

.status-icon {
  margin-bottom: 24rpx;
}

.status-title {
  font-size: 36rpx;
  font-weight: 600;
  color: $text-primary;
  margin-bottom: 12rpx;
}

.status-desc {
  font-size: 28rpx;
  color: $text-secondary;
  text-align: center;
  margin-bottom: 24rpx;
}

// 信息卡片
.info-card {
  width: 100%;
  background: #FAFAFA;
  border-radius: 12rpx;
  padding: 24rpx;
  margin-top: 24rpx;
}

.info-row {
  display: flex;
  justify-content: space-between;
  padding: 16rpx 0;
  border-bottom: 1rpx solid $border-color;
  
  &:last-child {
    border-bottom: none;
  }
}

.info-label {
  font-size: 28rpx;
  color: $text-secondary;
}

.info-value {
  font-size: 28rpx;
  color: $text-primary;
}

// 重试按钮
.retry-btn {
  width: 100%;
  height: 80rpx;
  border-radius: 40rpx;
  background: $primary-color;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-top: 24rpx;
  transition: all 0.2s;
  
  text {
    font-size: 30rpx;
    font-weight: 500;
    color: #fff;
  }
  
  &:active {
    transform: scale(0.98);
  }
}

// 表单区域
.form-section {
  margin-top: 24rpx;
}

.form-header {
  margin-bottom: 24rpx;
}

.form-title {
  font-size: 34rpx;
  font-weight: 600;
  color: $text-primary;
  display: block;
}

.form-desc {
  font-size: 26rpx;
  color: $text-placeholder;
  margin-top: 8rpx;
  display: block;
}

.form-card {
  background: $bg-card;
  border-radius: 16rpx;
  overflow: hidden;
  box-shadow: $shadow-sm;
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

.input-field {
  width: 100%;
  height: 80rpx;
  padding: 0 24rpx;
  font-size: 30rpx;
  color: $text-primary;
  background: #F5F5F5;
  border-radius: 12rpx;
  box-sizing: border-box;
}

.picker-field {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 80rpx;
  padding: 0 24rpx;
  background: #F5F5F5;
  border-radius: 12rpx;
  
  text {
    font-size: 30rpx;
    color: $text-primary;
    
    &.placeholder {
      color: $text-placeholder;
    }
  }
}

// 单选组
.radio-group {
  display: flex;
  gap: 48rpx;
}

.radio-item {
  display: flex;
  align-items: center;
  gap: 12rpx;
  
  text {
    font-size: 30rpx;
    color: $text-primary;
  }
}

.radio-dot {
  width: 36rpx;
  height: 36rpx;
  border-radius: 50%;
  border: 2rpx solid #ddd;
  position: relative;
  transition: all 0.2s;
  
  &::after {
    content: '';
    position: absolute;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%) scale(0);
    width: 20rpx;
    height: 20rpx;
    border-radius: 50%;
    background: $primary-color;
    transition: all 0.2s;
  }
}

.radio-item.active {
  .radio-dot {
    border-color: $primary-color;
    
    &::after {
      transform: translate(-50%, -50%) scale(1);
    }
  }
}

// 提交按钮
.submit-section {
  margin-top: 48rpx;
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
