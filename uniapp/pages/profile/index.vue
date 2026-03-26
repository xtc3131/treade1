<template>
  <view class="page-container">
    <!-- 顶部导航 -->
    <up-navbar 
      title="个人资料" 
      :safeAreaInsetTop="true"
      :placeholder="true"
      :autoBack="true"
    ></up-navbar>
    
    <!-- 内容区域 -->
    <view class="content-area">
      <!-- 头像区域 -->
      <view class="avatar-section" @click="handleAvatarClick">
        <view class="avatar-wrapper">
          <image 
            v-if="avatarUrl" 
            :src="avatarUrl" 
            mode="aspectFill" 
            class="avatar-img"
          ></image>
          <view v-else class="avatar-placeholder">
            <up-icon name="account" size="60" color="#999"></up-icon>
          </view>
          <view class="avatar-edit">
            <up-icon name="camera" size="24" color="#fff"></up-icon>
          </view>
        </view>
        <text class="avatar-tip">点击更换头像</text>
      </view>

      <!-- 用户信息表单 -->
      <view class="form-section">
        <view class="form-card">
          <view class="form-item" @click="false">
            <text class="item-label">用户名</text>
            <view class="item-value">
              <text>{{ userInfo.username || '-' }}</text>
            </view>
          </view>
          
          <view class="form-item" @click="showEmailPopup = true">
            <text class="item-label">邮箱</text>
            <view class="item-value">
              <text :class="{ placeholder: !formData.email }">{{ formData.email || '未设置' }}</text>
              <up-icon name="arrow-right" size="28" color="#ccc"></up-icon>
            </view>
          </view>
          
          <view class="form-item" @click="showPhonePopup = true">
            <text class="item-label">手机号</text>
            <view class="item-value">
              <text :class="{ placeholder: !formData.phone }">{{ formData.phone || '未设置' }}</text>
              <up-icon name="arrow-right" size="28" color="#ccc"></up-icon>
            </view>
          </view>
        </view>
      </view>

      <!-- 保存按钮 -->
      <view class="save-section">
        <view class="save-btn" :class="{ loading: saving }" @click="handleSave">
          <up-loading-icon v-if="saving" size="32" color="#fff"></up-loading-icon>
          <text v-else>保存修改</text>
        </view>
      </view>
    </view>

    <!-- 邮箱编辑弹窗 -->
    <up-popup v-model:show="showEmailPopup" mode="center" :round="16">
      <view class="popup-content">
        <text class="popup-title">修改邮箱</text>
        <view class="popup-input">
          <input 
            v-model="formData.email" 
            placeholder="请输入邮箱"
            type="text"
            class="input-field"
          />
        </view>
        <view class="popup-actions">
          <view class="popup-btn cancel" @click="showEmailPopup = false">
            <text>取消</text>
          </view>
          <view class="popup-btn confirm" @click="showEmailPopup = false">
            <text>确定</text>
          </view>
        </view>
      </view>
    </up-popup>

    <!-- 手机号编辑弹窗 -->
    <up-popup v-model:show="showPhonePopup" mode="center" :round="16">
      <view class="popup-content">
        <text class="popup-title">修改手机号</text>
        <view class="popup-input">
          <input 
            v-model="formData.phone" 
            placeholder="请输入手机号"
            type="number"
            maxlength="11"
            class="input-field"
          />
        </view>
        <view class="popup-actions">
          <view class="popup-btn cancel" @click="showPhonePopup = false">
            <text>取消</text>
          </view>
          <view class="popup-btn confirm" @click="showPhonePopup = false">
            <text>确定</text>
          </view>
        </view>
      </view>
    </up-popup>
  </view>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useUserStore } from '@/store/user.js'
import { getCurrentUser, updateUser, updateAvatar } from '@/apis/user.js'
import { getFullFileUrl } from '@/utils/fileUtils.js'
import { getBaseUrl } from '@/config/site.js'

const userStore = useUserStore()

const userInfo = ref({})
const formData = reactive({
  email: '',
  phone: ''
})

const showEmailPopup = ref(false)
const showPhonePopup = ref(false)
const saving = ref(false)

const avatarUrl = computed(() => getFullFileUrl(userInfo.value.avatar))

const goBack = () => { uni.navigateBack() }

const fetchUserInfo = () => {
  getCurrentUser({
    showDefaultMsg: false,
    onSuccess: (res) => {
      userInfo.value = res
      formData.email = res.email || ''
      formData.phone = res.phone || ''
    }
  })
}

const handleAvatarClick = () => {
  uni.chooseImage({
    count: 1,
    sizeType: ['compressed'],
    sourceType: ['album', 'camera'],
    success: (res) => {
      uploadAvatar(res.tempFilePaths[0])
    }
  })
}

const uploadAvatar = (filePath) => {
  uni.showLoading({ title: '上传中...' })
  
  const baseUrl = getBaseUrl()
  uni.uploadFile({
    url: `${baseUrl}/file/upload`,
    filePath: filePath,
    name: 'file',
    formData: {
      businessType: 'USER_AVATAR',
      businessId: userInfo.value.id,
      businessField: 'avatar'
    },
    header: {
      'Authorization': `Bearer ${userStore.token}`
    },
    success: (uploadRes) => {
      uni.hideLoading()
      try {
        const result = JSON.parse(uploadRes.data)
        if (result.code === '200') {
          const avatarPath = result.data.filePath
          updateAvatar(userInfo.value.id, avatarPath, {
            successMsg: '头像更新成功',
            onSuccess: () => {
              userInfo.value.avatar = avatarPath
              userStore.updateUserInfo({ avatar: avatarPath })
            }
          })
        } else {
          uni.showToast({ title: result.msg || '上传失败', icon: 'none' })
        }
      } catch (e) {
        uni.showToast({ title: '上传失败', icon: 'none' })
      }
    },
    fail: () => {
      uni.hideLoading()
      uni.showToast({ title: '上传失败', icon: 'none' })
    }
  })
}

const handleSave = () => {
  if (saving.value) return
  
  if (formData.phone && !/^1[3-9]\d{9}$/.test(formData.phone)) {
    uni.showToast({ title: '请输入正确的手机号', icon: 'none' })
    return
  }
  
  if (formData.email && !/^[\w-]+(\.[\w-]+)*@[\w-]+(\.[\w-]+)+$/.test(formData.email)) {
    uni.showToast({ title: '请输入正确的邮箱', icon: 'none' })
    return
  }

  saving.value = true
  updateUser(userInfo.value.id, {
    email: formData.email,
    phone: formData.phone
  }, {
    successMsg: '保存成功',
    onSuccess: () => {
      saving.value = false
      userStore.updateUserInfo({
        email: formData.email,
        phone: formData.phone
      })
    },
    onError: () => {
      saving.value = false
    }
  })
}

onShow(() => { fetchUserInfo() })
onMounted(() => { fetchUserInfo() })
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

.content-area {
  padding: 24rpx 24rpx 48rpx;
}

// 头像区域
.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 48rpx 0;
  background: $bg-card;
  border-radius: 16rpx;
  margin-bottom: 24rpx;
  box-shadow: $shadow-sm;
}

.avatar-wrapper {
  position: relative;
  width: 160rpx;
  height: 160rpx;
}

.avatar-img {
  width: 160rpx;
  height: 160rpx;
  border-radius: 50%;
}

.avatar-placeholder {
  width: 160rpx;
  height: 160rpx;
  border-radius: 50%;
  background: #F5F5F5;
  display: flex;
  align-items: center;
  justify-content: center;
}

.avatar-edit {
  position: absolute;
  right: 0;
  bottom: 0;
  width: 48rpx;
  height: 48rpx;
  border-radius: 50%;
  background: $primary-color;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 4rpx solid $bg-card;
}

.avatar-tip {
  margin-top: 16rpx;
  font-size: 24rpx;
  color: $text-placeholder;
}

// 表单区域
.form-section {
  margin-bottom: 48rpx;
}

.form-card {
  background: $bg-card;
  border-radius: 16rpx;
  overflow: hidden;
  box-shadow: $shadow-sm;
}

.form-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 32rpx 24rpx;
  border-bottom: 1rpx solid $border-color;
  transition: background 0.2s;
  
  &:last-child {
    border-bottom: none;
  }
  
  &:active {
    background: #FAFAFA;
  }
}

.item-label {
  font-size: 30rpx;
  color: $text-primary;
}

.item-value {
  display: flex;
  align-items: center;
  gap: 8rpx;
  
  text {
    font-size: 28rpx;
    color: $text-secondary;
    
    &.placeholder {
      color: $text-placeholder;
    }
  }
}

// 保存按钮
.save-section {
  padding: 0 24rpx;
}

.save-btn {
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

// 弹窗样式
.popup-content {
  width: 560rpx;
  padding: 40rpx;
}

.popup-title {
  font-size: 34rpx;
  font-weight: 600;
  color: $text-primary;
  text-align: center;
  margin-bottom: 32rpx;
}

.popup-input {
  margin-bottom: 32rpx;
}

.input-field {
  width: 100%;
  height: 88rpx;
  padding: 0 24rpx;
  font-size: 30rpx;
  color: $text-primary;
  background: #F5F5F5;
  border-radius: 12rpx;
  box-sizing: border-box;
}

.popup-actions {
  display: flex;
  gap: 24rpx;
}

.popup-btn {
  flex: 1;
  height: 80rpx;
  border-radius: 40rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
  
  text {
    font-size: 30rpx;
    font-weight: 500;
  }
  
  &.cancel {
    background: #F5F5F5;
    text { color: $text-secondary; }
  }
  
  &.confirm {
    background: $primary-color;
    text { color: #fff; }
  }
  
  &:active {
    transform: scale(0.96);
  }
}
</style>
