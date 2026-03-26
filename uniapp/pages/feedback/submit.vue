<template>
  <view class="page-container">
    <!-- 顶部导航 -->
    <up-navbar 
      title="提交反馈" 
      :safeAreaInsetTop="true"
      :placeholder="true"
      :autoBack="true"
    ></up-navbar>
    
    <!-- 表单内容 -->
    <scroll-view class="form-scroll" scroll-y>
      <!-- 反馈类型 -->
      <view class="form-section">
        <view class="section-header">
          <text class="section-title">反馈类型</text>
          <text class="required">*</text>
        </view>
        <view class="type-list">
          <view 
            v-for="item in typeOptions" 
            :key="item.value"
            :class="['type-item', { active: formData.type === item.value }]"
            @click="selectType(item.value)"
          >
            <text>{{ item.label }}</text>
          </view>
        </view>
      </view>
      
      <!-- 反馈内容 -->
      <view class="form-section">
        <view class="section-header">
          <text class="section-title">反馈内容</text>
          <text class="required">*</text>
        </view>
        <view class="textarea-wrap">
          <textarea
            v-model="formData.content"
            class="content-textarea"
            placeholder="请详细描述您遇到的问题（至少10个字）"
            :maxlength="500"
            placeholder-class="placeholder-text"
          ></textarea>
          <view class="word-count">
            <text :class="{ warning: formData.content.length < 10 && formData.content.length > 0 }">
              {{ formData.content.length }}
            </text>
            <text>/500</text>
          </view>
        </view>
        <view v-if="formData.content && formData.content.length < 10" class="form-tip warning">
          还需输入 {{ 10 - formData.content.length }} 个字
        </view>
      </view>
      
      <!-- 上传截图 -->
      <view class="form-section">
        <view class="section-header">
          <text class="section-title">上传截图</text>
          <text class="optional">（可选，最多3张）</text>
        </view>
        <view class="upload-area">
          <view 
            v-for="(file, index) in fileList" 
            :key="index"
            class="upload-item"
          >
            <image :src="file.url" mode="aspectFill" class="upload-image"></image>
            <view v-if="file.status === 'uploading'" class="upload-mask">
              <up-loading-icon size="32" color="#fff"></up-loading-icon>
            </view>
            <view v-if="file.status === 'failed'" class="upload-mask failed">
              <up-icon name="close-circle" size="40" color="#fff"></up-icon>
            </view>
            <view class="delete-btn" @click="deleteImage(index)">
              <up-icon name="close" size="24" color="#fff"></up-icon>
            </view>
          </view>
          <view v-if="fileList.length < 3" class="upload-btn" @click="chooseImage">
            <up-icon name="plus" size="48" color="#ccc"></up-icon>
            <text>添加图片</text>
          </view>
        </view>
      </view>
      
      <!-- 底部占位 -->
      <view class="bottom-placeholder"></view>
    </scroll-view>
    
    <!-- 提交按钮 -->
    <view class="submit-wrap">
      <view v-if="!canSubmit" class="submit-tip">
        <text>{{ submitTip }}</text>
      </view>
      <view 
        :class="['submit-btn', { disabled: !canSubmit || submitting }]" 
        @click="handleSubmit"
      >
        <up-loading-icon v-if="submitting" size="32" color="#fff"></up-loading-icon>
        <text v-else>提交反馈</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { submitFeedback } from '@/apis/feedback.js'
import { deleteFileByPath } from '@/apis/file.js'
import { compressImage } from '@/utils/imageUtils.js'
import { getBaseUrl } from '@/config/site.js'

const typeOptions = [
  { value: 1, label: '配送问题' },
  { value: 2, label: '支付问题' },
  { value: 3, label: '认证问题' },
  { value: 4, label: '举报' },
  { value: 5, label: '其他' }
]

const formData = ref({
  type: null,
  content: ''
})

const fileList = ref([])
const submitting = ref(false)

const canSubmit = computed(() => {
  return formData.value.type && 
         formData.value.content && 
         formData.value.content.length >= 10
})

const submitTip = computed(() => {
  if (!formData.value.type) {
    return '请先选择反馈类型'
  }
  if (!formData.value.content) {
    return '请输入反馈内容'
  }
  if (formData.value.content.length < 10) {
    return `反馈内容还需 ${10 - formData.value.content.length} 个字`
  }
  return ''
})

const selectType = (value) => {
  formData.value.type = value
}

const chooseImage = () => {
  uni.chooseImage({
    count: 3 - fileList.value.length,
    sizeType: ['compressed'],
    sourceType: ['album', 'camera'],
    success: async (res) => {
      for (const tempPath of res.tempFilePaths) {
        await uploadImage(tempPath)
      }
    }
  })
}

const uploadImage = async (tempPath) => {
  const compressedUrl = await compressImage(tempPath)
  
  const tempItem = {
    url: compressedUrl,
    status: 'uploading',
    serverUrl: ''
  }
  fileList.value.push(tempItem)
  const index = fileList.value.length - 1
  
  const token = uni.getStorageSync('token')
  
  uni.uploadFile({
    url: getBaseUrl() + '/file/upload',
    filePath: compressedUrl,
    name: 'file',
    header: {
      'Authorization': `Bearer ${token}`
    },
    formData: {
      businessType: 'FEEDBACK_IMAGE',
      businessId: Date.now().toString(),
      businessField: 'images'
    },
    success: (res) => {
      const data = JSON.parse(res.data)
      if (data.code === "200") {
        fileList.value[index] = {
          url: compressedUrl,
          serverUrl: data.data.filePath,
          status: 'success'
        }
      } else {
        fileList.value[index].status = 'failed'
      }
    },
    fail: () => {
      fileList.value[index].status = 'failed'
    }
  })
}

const deleteImage = (index) => {
  const file = fileList.value[index]
  if (file && file.serverUrl) {
    deleteFileByPath(file.serverUrl, {
      showDefaultMsg: false,
      onSuccess: () => {
        fileList.value.splice(index, 1)
      },
      onError: () => {
        fileList.value.splice(index, 1)
      }
    })
  } else {
    fileList.value.splice(index, 1)
  }
}

const handleSubmit = () => {
  if (!canSubmit.value || submitting.value) return
  
  const uploading = fileList.value.some(f => f.status === 'uploading')
  if (uploading) {
    uni.showToast({ title: '图片上传中，请稍候', icon: 'none' })
    return
  }
  
  submitting.value = true
  
  const successImages = fileList.value
    .filter(f => f.status === 'success' && f.serverUrl)
    .map(f => f.serverUrl)
  
  const params = {
    type: formData.value.type,
    content: formData.value.content,
    images: successImages.length > 0 ? successImages : null
  }
  
  submitFeedback(params, {
    successMsg: '反馈提交成功',
    onSuccess: () => {
      submitting.value = false
      uni.navigateBack()
    },
    onError: () => {
      submitting.value = false
    }
  })
}
</script>

<style lang="scss" scoped>
$primary-color: #FF6B35;
$error-color: #E74C3C;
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

// 表单滚动区
.form-scroll {
  height: 100vh;
}

.form-section {
  margin: 24rpx;
  margin-bottom: 0;
  background: $bg-card;
  border-radius: 16rpx;
  padding: 24rpx;
  box-shadow: $shadow-sm;
}

.section-header {
  display: flex;
  align-items: center;
  margin-bottom: 20rpx;
}

.section-title {
  font-size: 30rpx;
  color: $text-primary;
  font-weight: 500;
}

.required {
  color: $error-color;
  margin-left: 4rpx;
}

.optional {
  font-size: 24rpx;
  color: $text-placeholder;
  margin-left: 8rpx;
}

// 类型选择
.type-list {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.type-item {
  padding: 16rpx 28rpx;
  background: #F5F5F5;
  border-radius: 8rpx;
  border: 2rpx solid transparent;
  transition: all 0.2s;
  
  text {
    font-size: 26rpx;
    color: $text-secondary;
  }
  
  &.active {
    background: rgba($primary-color, 0.1);
    border-color: $primary-color;
    
    text {
      color: $primary-color;
    }
  }
  
  &:active {
    transform: scale(0.98);
  }
}

// 文本输入
.textarea-wrap {
  background: #F5F5F5;
  border-radius: 12rpx;
  padding: 20rpx;
}

.content-textarea {
  width: 100%;
  min-height: 200rpx;
  font-size: 28rpx;
  color: $text-primary;
  line-height: 1.6;
}

.placeholder-text {
  color: $text-placeholder;
}

.word-count {
  display: flex;
  justify-content: flex-end;
  margin-top: 12rpx;
  font-size: 24rpx;
  color: $text-placeholder;
  
  .warning {
    color: $warning-color;
  }
}

.form-tip {
  font-size: 24rpx;
  color: $text-placeholder;
  margin-top: 12rpx;
  
  &.warning {
    color: $warning-color;
  }
}

// 图片上传
.upload-area {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.upload-item {
  position: relative;
  width: 200rpx;
  height: 200rpx;
  border-radius: 12rpx;
  overflow: hidden;
}

.upload-image {
  width: 100%;
  height: 100%;
}

.upload-mask {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  
  &.failed {
    background: rgba($error-color, 0.7);
  }
}

.delete-btn {
  position: absolute;
  top: 8rpx;
  right: 8rpx;
  width: 40rpx;
  height: 40rpx;
  background: rgba(0, 0, 0, 0.5);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.upload-btn {
  width: 200rpx;
  height: 200rpx;
  background: #F5F5F5;
  border-radius: 12rpx;
  border: 2rpx dashed #ddd;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  transition: all 0.2s;
  
  text {
    font-size: 24rpx;
    color: $text-placeholder;
  }
  
  &:active {
    background: #EEEEEE;
  }
}

.bottom-placeholder {
  height: calc(180rpx + env(safe-area-inset-bottom));
}

// 提交按钮
.submit-wrap {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 20rpx 32rpx;
  padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
  background: $bg-card;
  box-shadow: 0 -2rpx 12rpx rgba(0, 0, 0, 0.06);
}

.submit-tip {
  text-align: center;
  margin-bottom: 16rpx;
  
  text {
    font-size: 24rpx;
    color: $error-color;
  }
}

.submit-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 88rpx;
  background: $primary-color;
  border-radius: 44rpx;
  transition: all 0.2s;
  
  &:active {
    transform: scale(0.98);
  }
  
  &.disabled {
    background: #CCCCCC;
  }
  
  text {
    font-size: 32rpx;
    color: #fff;
    font-weight: 500;
  }
}
</style>
