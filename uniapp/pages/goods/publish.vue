<template>
  <view class="page-container">
    <!-- 顶部导航 -->
    <up-navbar 
      :title="isEditMode ? '编辑商品' : '发布商品'" 
      :safeAreaInsetTop="true"
      :placeholder="true"
      :autoBack="true"
    ></up-navbar>
    
    <scroll-view class="page-scroll" scroll-y>
      <!-- 未认证提示 -->
      <view v-if="!isAuthenticated" class="auth-tip-card">
        <view class="tip-icon">
          <up-icon name="warning-fill" size="48" color="#FF6B35"></up-icon>
        </view>
        <view class="tip-content">
          <text class="tip-title">尚未完成校园认证</text>
          <text class="tip-desc">请先完成认证后再发布商品</text>
        </view>
        <view class="tip-btn" @click="goToAuth">
          <text>去认证</text>
        </view>
      </view>

      <!-- 图片上传区域 -->
      <view class="section-card">
        <view class="section-header">
          <text class="section-title required">商品图片</text>
          <text class="section-tip">{{ imageList.length }}/9</text>
        </view>
        <view class="image-upload-area">
          <view class="image-grid">
            <view 
              v-for="(img, index) in imageList" 
              :key="index" 
              class="image-item"
            >
              <image :src="img.url" mode="aspectFill" class="preview-img"></image>
              <view class="delete-btn" @click="handleRemoveImage(index)">
                <up-icon name="close" color="#fff" size="24"></up-icon>
              </view>
              <view v-if="index === 0" class="cover-tag">封面</view>
            </view>
            <view 
              v-if="imageList.length < 9 && isAuthenticated" 
              class="upload-btn"
              @click="handleChooseImage"
            >
              <up-icon name="camera-fill" color="#FF6B35" size="48"></up-icon>
              <text class="upload-text">添加图片</text>
            </view>
          </view>
        </view>
      </view>

      <!-- 基本信息 -->
      <view class="section-card">
        <view class="section-header">
          <text class="section-title">基本信息</text>
        </view>
        
        <!-- 分类选择 -->
        <view class="form-item" @click="isAuthenticated && (showCategoryPicker = true)">
          <view class="form-label">
            <text class="label-text required">商品分类</text>
          </view>
          <view class="form-value">
            <text :class="['value-text', !formData.categoryId && 'placeholder']">
              {{ selectedCategoryName || '请选择分类' }}
            </text>
            <up-icon name="arrow-right" size="28" color="#ccc"></up-icon>
          </view>
        </view>
        
        <!-- 商品标题 -->
        <view class="form-item column">
          <view class="form-label">
            <text class="label-text required">商品标题</text>
            <text class="label-count">{{ formData.title.length }}/50</text>
          </view>
          <input 
            class="form-input"
            v-model="formData.title" 
            placeholder="请输入商品标题"
            :maxlength="50"
            :disabled="!isAuthenticated"
          />
        </view>
        
        <!-- 商品描述 -->
        <view class="form-item column">
          <view class="form-label">
            <text class="label-text required">商品描述</text>
            <text class="label-count">{{ formData.description.length }}/500</text>
          </view>
          <textarea 
            class="form-textarea"
            v-model="formData.description" 
            placeholder="请详细描述商品的成色、使用情况等"
            :maxlength="500"
            :disabled="!isAuthenticated"
          />
        </view>
      </view>

      <!-- 价格信息 -->
      <view class="section-card">
        <view class="section-header">
          <text class="section-title">价格信息</text>
        </view>
        
        <view class="form-item">
          <view class="form-label">
            <text class="label-text required">出售价格</text>
          </view>
          <view class="price-input-wrap">
            <text class="price-symbol">¥</text>
            <input 
              class="price-input"
              v-model="formData.price" 
              type="digit"
              placeholder="0.00"
              :disabled="!isAuthenticated"
            />
          </view>
        </view>
      </view>

      <!-- 交易信息 -->
      <view class="section-card">
        <view class="section-header">
          <text class="section-title">交易信息</text>
        </view>
        
        <!-- 自提地点 -->
        <view class="form-item column">
          <view class="form-label">
            <text class="label-text required">自提地点</text>
          </view>
          <input 
            class="form-input"
            v-model="formData.pickupAddress" 
            placeholder="如：XX宿舍楼下、XX食堂门口"
            :disabled="!isAuthenticated"
          />
        </view>
        
        <!-- 所属学院 -->
        <view class="form-item" @click="isAuthenticated && (showCollegePicker = true)">
          <view class="form-label">
            <text class="label-text">所属学院</text>
          </view>
          <view class="form-value">
            <text :class="['value-text', !formData.college && 'placeholder']">
              {{ formData.college || '选填，方便同学院同学找到你' }}
            </text>
            <up-icon name="arrow-right" size="28" color="#ccc"></up-icon>
          </view>
        </view>
        
        <!-- 支持配送 -->
        <view class="form-item">
          <view class="form-label">
            <text class="label-text">支持配送</text>
            <text class="label-tip">开启后买家可选择配送服务</text>
          </view>
          <switch 
            :checked="supportDelivery" 
            @change="supportDelivery = $event.detail.value"
            color="#FF6B35"
            :disabled="!isAuthenticated"
          />
        </view>
      </view>
      
      <!-- 底部占位 -->
      <view class="bottom-placeholder"></view>
    </scroll-view>
    
    <!-- 底部提交栏 -->
    <view class="bottom-bar">
      <view class="submit-btn" :class="{ disabled: !isAuthenticated || submitting }" @click="handleSubmit">
        <up-loading-icon v-if="submitting" size="32" color="#fff"></up-loading-icon>
        <text v-else>{{ isEditMode ? '保存修改' : '发布商品' }}</text>
      </view>
    </view>

    <!-- 分类选择器 -->
    <up-picker 
      :show="showCategoryPicker" 
      :columns="categoryColumns"
      keyName="name"
      @confirm="handleCategoryConfirm"
      @cancel="showCategoryPicker = false"
    ></up-picker>

    <!-- 学院选择器 -->
    <up-picker 
      :show="showCollegePicker" 
      :columns="collegeColumns"
      @confirm="handleCollegeConfirm"
      @cancel="showCollegePicker = false"
    ></up-picker>
  </view>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import { useUserStore } from '@/store/user.js'
import { getCategoryList } from '@/apis/category.js'
import { publishGoods, updateGoods, getGoodsDetail } from '@/apis/goods.js'
import { getAuthStatus } from '@/apis/auth.js'
import { deleteFileByPath, getBusinessFiles } from '@/apis/file.js'
import { getBaseUrl } from '@/config/site.js'
import { generateUUID } from '@/utils/uuidGenUtils.js'

const userStore = useUserStore()

// 编辑模式
const isEditMode = ref(false)
const editGoodsId = ref('')
let lastInitId = ''

// 认证状态
const authStatus = ref(0)
const isAuthenticated = computed(() => authStatus.value === 2)

// 分类数据
const categoryList = ref([])
const categoryColumns = computed(() => [categoryList.value])
const showCategoryPicker = ref(false)

// 学院数据
const showCollegePicker = ref(false)
const collegeColumns = [['计算机学院', '电子信息学院', '机械工程学院', '经济管理学院', '外国语学院', '艺术设计学院', '理学院', '文学院', '法学院', '其他']]

// 表单数据
const formData = reactive({
  categoryId: null,
  title: '',
  description: '',
  price: '',
  pickupAddress: '',
  college: ''
})

// 支持配送
const supportDelivery = ref(false)

// 图片列表
const imageList = ref([])

// 商品ID（UUID）
const goodsId = ref('')

// 提交状态
const submitting = ref(false)

// 选中的分类名称
const selectedCategoryName = computed(() => {
  if (!formData.categoryId) return ''
  const category = categoryList.value.find(c => c.id === formData.categoryId)
  return category ? category.name : ''
})

const goBack = () => {
  const pages = getCurrentPages()
  if (pages.length > 1) {
    uni.navigateBack()
  } else {
    uni.reLaunch({ url: '/pages/index/index' })
  }
}

const fetchAuthStatus = () => {
  getAuthStatus({
    showDefaultMsg: false,
    onSuccess: (res) => {
      authStatus.value = res.authStatus || 0
    }
  })
}

const fetchCategoryList = () => {
  getCategoryList({
    showDefaultMsg: false,
    onSuccess: (res) => {
      categoryList.value = res || []
    }
  })
}

const goToAuth = () => {
  uni.navigateTo({ url: '/pages/profile/auth' })
}

const handleCategoryConfirm = (e) => {
  const selected = e.value[0]
  if (selected) {
    formData.categoryId = selected.id
  }
  showCategoryPicker.value = false
}

const handleCollegeConfirm = (e) => {
  formData.college = e.value[0]
  showCollegePicker.value = false
}

const handleChooseImage = () => {
  const remainCount = 9 - imageList.value.length
  uni.chooseImage({
    count: remainCount,
    sizeType: ['compressed'],
    sourceType: ['album', 'camera'],
    success: (res) => {
      res.tempFilePaths.forEach(path => {
        uploadImage(path)
      })
    }
  })
}

const uploadImage = (filePath) => {
  uni.showLoading({ title: '上传中...' })
  
  const baseUrl = getBaseUrl()
  uni.uploadFile({
    url: `${baseUrl}/file/upload`,
    filePath: filePath,
    name: 'file',
    formData: {
      businessType: 'GOODS_IMAGE',
      businessId: goodsId.value,
      businessField: 'images'
    },
    header: {
      'Authorization': `Bearer ${userStore.token}`
    },
    success: (uploadRes) => {
      uni.hideLoading()
      try {
        const result = JSON.parse(uploadRes.data)
        if (result.code === '200') {
          imageList.value.push({
            url: getBaseUrl().replace('/api', '') + result.data.filePath,
            filePath: result.data.filePath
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

const handleRemoveImage = (index) => {
  uni.showModal({
    title: '提示',
    content: '确定要删除这张图片吗？',
    confirmColor: '#FF6B35',
    success: (res) => {
      if (res.confirm) {
        const image = imageList.value[index]
        if (image && image.filePath) {
          deleteFileByPath(image.filePath, {
            showDefaultMsg: false,
            onSuccess: () => {
              imageList.value.splice(index, 1)
            },
            onError: () => {
              imageList.value.splice(index, 1)
            }
          })
        } else {
          imageList.value.splice(index, 1)
        }
      }
    }
  })
}

const validateForm = () => {
  if (!formData.categoryId) {
    uni.showToast({ title: '请选择商品分类', icon: 'none' })
    return false
  }
  if (!formData.title.trim()) {
    uni.showToast({ title: '请输入商品标题', icon: 'none' })
    return false
  }
  if (!formData.description.trim()) {
    uni.showToast({ title: '请输入商品描述', icon: 'none' })
    return false
  }
  if (imageList.value.length === 0) {
    uni.showToast({ title: '请至少上传一张商品图片', icon: 'none' })
    return false
  }
  if (!formData.price || parseFloat(formData.price) <= 0) {
    uni.showToast({ title: '请输入有效的价格', icon: 'none' })
    return false
  }
  if (!formData.pickupAddress.trim()) {
    uni.showToast({ title: '请输入自提地点', icon: 'none' })
    return false
  }
  return true
}

const handleSubmit = () => {
  if (!isAuthenticated.value || submitting.value) return
  if (!validateForm()) return

  submitting.value = true
  
  if (isEditMode.value) {
    const params = {
      id: editGoodsId.value,
      categoryId: formData.categoryId,
      title: formData.title.trim(),
      description: formData.description.trim(),
      price: parseFloat(formData.price),
      pickupAddress: formData.pickupAddress.trim(),
      supportDelivery: supportDelivery.value ? 1 : 0
    }

    updateGoods(editGoodsId.value, params, {
      successMsg: '修改成功',
      onSuccess: () => {
        submitting.value = false
        uni.navigateBack()
      },
      onError: () => {
        submitting.value = false
      }
    })
  } else {
    const params = {
      id: goodsId.value,
      categoryId: formData.categoryId,
      title: formData.title.trim(),
      description: formData.description.trim(),
      price: parseFloat(formData.price),
      pickupAddress: formData.pickupAddress.trim(),
      supportDelivery: supportDelivery.value ? 1 : 0,
      college: formData.college || null
    }

    publishGoods(params, {
      successMsg: '发布成功，等待审核',
      onSuccess: () => {
        submitting.value = false
        uni.redirectTo({ url: '/pages/goods/my' })
      },
      onError: () => {
        submitting.value = false
      }
    })
  }
}

const loadGoodsDetail = (id) => {
  uni.showLoading({ title: '加载中...' })
  getGoodsDetail(id, {
    showDefaultMsg: false,
    onSuccess: (res) => {
      formData.categoryId = res.categoryId
      formData.title = res.title || ''
      formData.description = res.description || ''
      formData.price = String(res.price || '')
      formData.pickupAddress = res.pickupAddress || ''
      formData.college = res.college || ''
      supportDelivery.value = res.supportDelivery === 1
      loadGoodsImages(id)
    },
    onError: () => {
      uni.hideLoading()
      uni.showToast({ title: '加载失败', icon: 'none' })
    }
  })
}

const loadGoodsImages = (id) => {
  getBusinessFiles('GOODS_IMAGE', id, {
    showDefaultMsg: false,
    onSuccess: (res) => {
      uni.hideLoading()
      if (res && Array.isArray(res)) {
        const baseUrl = getBaseUrl().replace('/api', '')
        imageList.value = res.map(file => ({
          url: baseUrl + file.filePath,
          filePath: file.filePath
        }))
      }
    },
    onError: () => {
      uni.hideLoading()
    }
  })
}

const resetToPublishMode = () => {
  isEditMode.value = false
  editGoodsId.value = ''
  lastInitId = ''
  goodsId.value = generateUUID()
  formData.categoryId = null
  formData.title = ''
  formData.description = ''
  formData.price = ''
  formData.pickupAddress = ''
  formData.college = ''
  supportDelivery.value = false
  imageList.value = []
}

onLoad((options) => {
  fetchCategoryList()
  fetchAuthStatus()
  
  let goodsIdToEdit = options && options.id ? options.id : null
  
  if (!goodsIdToEdit) {
    goodsIdToEdit = uni.getStorageSync('editGoodsId')
    if (goodsIdToEdit) {
      uni.removeStorageSync('editGoodsId')
    }
  }
  
  lastInitId = goodsIdToEdit || ''
  
  if (goodsIdToEdit) {
    isEditMode.value = true
    editGoodsId.value = goodsIdToEdit
    goodsId.value = goodsIdToEdit
    loadGoodsDetail(goodsIdToEdit)
  } else {
    resetToPublishMode()
  }
})

onShow(() => {
  fetchAuthStatus()
  fetchCategoryList()
  
  const storageEditId = uni.getStorageSync('editGoodsId')
  
  if (storageEditId) {
    uni.removeStorageSync('editGoodsId')
    if (storageEditId !== lastInitId) {
      lastInitId = storageEditId
      isEditMode.value = true
      editGoodsId.value = storageEditId
      goodsId.value = storageEditId
      loadGoodsDetail(storageEditId)
    }
    return
  }
  
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  
  let hasIdInRoute = false
  if (currentPage) {
    const fullPath = currentPage.$page ? currentPage.$page.fullPath : (currentPage.route || '')
    hasIdInRoute = fullPath && fullPath.includes('id=')
  }
  
  if (!hasIdInRoute && isEditMode.value) {
    resetToPublishMode()
  }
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

// 认证提示卡片
.auth-tip-card {
  display: flex;
  align-items: center;
  background: linear-gradient(135deg, #FFF5F0 0%, #FFFFFF 100%);
  border: 1rpx solid rgba($primary-color, 0.2);
  border-radius: 16rpx;
  padding: 24rpx;
  margin-bottom: 24rpx;
}

.tip-icon {
  margin-right: 20rpx;
}

.tip-content {
  flex: 1;
}

.tip-title {
  display: block;
  font-size: 28rpx;
  font-weight: 500;
  color: $text-primary;
  margin-bottom: 4rpx;
}

.tip-desc {
  font-size: 24rpx;
  color: $text-secondary;
}

.tip-btn {
  padding: 12rpx 28rpx;
  background: $primary-color;
  border-radius: 32rpx;
  
  text {
    font-size: 26rpx;
    color: #fff;
  }
  
  &:active {
    opacity: 0.9;
    transform: scale(0.98);
  }
}

// 卡片区块
.section-card {
  background: $bg-card;
  border-radius: 16rpx;
  padding: 28rpx;
  margin-bottom: 24rpx;
  box-shadow: $shadow-sm;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24rpx;
}

.section-title {
  font-size: 30rpx;
  font-weight: 600;
  color: $text-primary;
  
  &.required::before {
    content: '*';
    color: #E74C3C;
    margin-right: 6rpx;
  }
}

.section-tip {
  font-size: 24rpx;
  color: $text-placeholder;
}

// 图片上传区域
.image-upload-area {
  background: $bg-page;
  border-radius: 12rpx;
  padding: 20rpx;
}

.image-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.image-item {
  position: relative;
  width: 180rpx;
  height: 180rpx;
  border-radius: 12rpx;
  overflow: hidden;
}

.preview-img {
  width: 100%;
  height: 100%;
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
  
  &:active {
    background: rgba(0, 0, 0, 0.7);
  }
}

.cover-tag {
  position: absolute;
  left: 0;
  bottom: 0;
  padding: 4rpx 12rpx;
  background: $primary-color;
  font-size: 20rpx;
  color: #fff;
  border-radius: 0 8rpx 0 0;
}

.upload-btn {
  width: 180rpx;
  height: 180rpx;
  background: $bg-card;
  border: 2rpx dashed #ddd;
  border-radius: 12rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  transition: all 0.2s;
  
  &:active {
    border-color: $primary-color;
    background: rgba($primary-color, 0.05);
  }
}

.upload-text {
  font-size: 24rpx;
  color: $text-secondary;
}

// 表单项
.form-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx 0;
  border-bottom: 1rpx solid $border-color;
  
  &:last-child {
    border-bottom: none;
  }
  
  &.column {
    flex-direction: column;
    align-items: stretch;
  }
}

.form-label {
  display: flex;
  align-items: center;
  gap: 8rpx;
  margin-bottom: 0;
  
  .column & {
    margin-bottom: 16rpx;
  }
}

.label-text {
  font-size: 28rpx;
  color: $text-primary;
  
  &.required::before {
    content: '*';
    color: #E74C3C;
    margin-right: 4rpx;
  }
}

.label-count {
  font-size: 24rpx;
  color: $text-placeholder;
  margin-left: auto;
}

.label-tip {
  font-size: 22rpx;
  color: $text-placeholder;
}

.form-value {
  display: flex;
  align-items: center;
  gap: 8rpx;
}

.value-text {
  font-size: 28rpx;
  color: $text-primary;
  
  &.placeholder {
    color: $text-placeholder;
  }
}

.form-input {
  width: 100%;
  height: 80rpx;
  padding: 0 20rpx;
  background: $bg-page;
  border-radius: 12rpx;
  font-size: 28rpx;
  color: $text-primary;
}

.form-textarea {
  width: 100%;
  min-height: 200rpx;
  padding: 20rpx;
  background: $bg-page;
  border-radius: 12rpx;
  font-size: 28rpx;
  color: $text-primary;
  line-height: 1.6;
}

// 价格输入
.price-input-wrap {
  display: flex;
  align-items: center;
  background: $bg-page;
  border-radius: 12rpx;
  padding: 0 20rpx;
  height: 80rpx;
}

.price-symbol {
  font-size: 36rpx;
  font-weight: 600;
  color: $primary-color;
  margin-right: 8rpx;
}

.price-input {
  flex: 1;
  font-size: 40rpx;
  font-weight: 700;
  color: $primary-color;
  font-family: 'DIN', 'Helvetica Neue', sans-serif;
}

// 底部占位
.bottom-placeholder {
  height: 160rpx;
}

// 底部提交栏
.bottom-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 20rpx 32rpx;
  padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
  background: $bg-card;
  box-shadow: 0 -4rpx 16rpx rgba(0, 0, 0, 0.06);
}

.submit-btn {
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
  
  &.disabled {
    background: #ccc;
    
    &:active {
      opacity: 1;
      transform: none;
    }
  }
}
</style>
