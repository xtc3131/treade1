<template>
  <view class="page-container">
    <!-- 顶部导航 -->
    <up-navbar 
      title="收货地址" 
      :safeAreaInsetTop="true"
      :placeholder="true"
      :autoBack="true"
    ></up-navbar>
    
    <!-- 内容区域 -->
    <view class="content-area">
      <!-- 添加地址按钮 -->
      <view class="add-section">
        <view class="add-btn" @click="showAddModal">
          <up-icon name="plus" size="32" color="#FF6B35"></up-icon>
          <text>新增地址</text>
        </view>
      </view>

      <!-- 加载状态 -->
      <view v-if="loading" class="loading-section">
        <up-loading-icon size="48" color="#FF6B35"></up-loading-icon>
        <text>加载中...</text>
      </view>

      <!-- 空状态 -->
      <view v-else-if="addressList.length === 0" class="empty-section">
        <up-icon name="map" size="120" color="#ddd"></up-icon>
        <text class="empty-text">暂无收货地址</text>
      </view>

      <!-- 地址列表 -->
      <view v-else class="address-list">
        <view 
          v-for="item in addressList" 
          :key="item.id" 
          class="address-card"
        >
          <view class="card-main">
            <view class="contact-row">
              <text class="contact-name">{{ item.contactName }}</text>
              <text class="contact-phone">{{ item.contactPhone }}</text>
              <view v-if="item.isDefault === 1" class="default-tag">
                <text>默认</text>
              </view>
            </view>
            <text class="address-detail">{{ item.address }}</text>
          </view>
          
          <view class="card-actions">
            <view class="action-item" @click="handleEdit(item)">
              <up-icon name="edit-pen" size="32" color="#FF6B35"></up-icon>
              <text>编辑</text>
            </view>
            <view 
              v-if="item.isDefault !== 1" 
              class="action-item" 
              @click="handleSetDefault(item.id)"
            >
              <up-icon name="star" size="32" color="#F39C12"></up-icon>
              <text>设为默认</text>
            </view>
            <view class="action-item danger" @click="handleDelete(item.id)">
              <up-icon name="trash" size="32" color="#E74C3C"></up-icon>
              <text>删除</text>
            </view>
          </view>
        </view>
      </view>
    </view>

    <!-- 新增/编辑地址弹窗 -->
    <up-popup 
      v-model:show="modalVisible" 
      mode="bottom" 
      :round="20"
      :closeable="true"
    >
      <view class="modal-content">
        <view class="modal-header">
          <text class="modal-title">{{ isEdit ? '编辑地址' : '新增地址' }}</text>
        </view>

        <view class="form-section">
          <view class="form-item">
            <text class="item-label">联系人</text>
            <input 
              v-model="formData.contactName" 
              placeholder="请输入联系人姓名"
              class="input-field"
            />
          </view>

          <view class="form-item">
            <text class="item-label">联系电话</text>
            <input 
              v-model="formData.contactPhone" 
              placeholder="请输入联系电话"
              type="number"
              maxlength="11"
              class="input-field"
            />
          </view>

          <view class="form-item">
            <text class="item-label">详细地址</text>
            <textarea 
              v-model="formData.address" 
              placeholder="请输入详细地址"
              maxlength="200"
              class="textarea-field"
            ></textarea>
          </view>

          <view class="form-item switch-item">
            <text class="item-label">设为默认</text>
            <switch 
              :checked="formData.isDefaultChecked" 
              color="#FF6B35"
              @change="formData.isDefaultChecked = $event.detail.value"
            />
          </view>
        </view>

        <view class="modal-actions">
          <view class="modal-btn cancel" @click="handleCancel">
            <text>取消</text>
          </view>
          <view class="modal-btn confirm" :class="{ loading: submitLoading }" @click="handleSubmit">
            <up-loading-icon v-if="submitLoading" size="28" color="#fff"></up-loading-icon>
            <text v-else>保存</text>
          </view>
        </view>
      </view>
    </up-popup>
  </view>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { 
  getAddressList, 
  createAddress, 
  updateAddress, 
  deleteAddress, 
  setDefaultAddress 
} from '@/apis/address.js'

const addressList = ref([])
const loading = ref(false)
const modalVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)
const editingId = ref(null)

const formData = reactive({
  contactName: '',
  contactPhone: '',
  address: '',
  isDefaultChecked: false
})

const fetchAddressList = () => {
  loading.value = true
  getAddressList({
    showDefaultMsg: false,
    onSuccess: (res) => {
      addressList.value = res || []
      loading.value = false
    },
    onError: () => {
      loading.value = false
    }
  })
}

const showAddModal = () => {
  isEdit.value = false
  editingId.value = null
  resetForm()
  modalVisible.value = true
}

const handleEdit = (item) => {
  isEdit.value = true
  editingId.value = item.id
  formData.contactName = item.contactName
  formData.contactPhone = item.contactPhone
  formData.address = item.address
  formData.isDefaultChecked = item.isDefault === 1
  modalVisible.value = true
}

const handleSubmit = () => {
  if (submitLoading.value) return
  
  if (!formData.contactName) {
    uni.showToast({ title: '请输入联系人姓名', icon: 'none' })
    return
  }
  
  if (!formData.contactPhone || !/^1[3-9]\d{9}$/.test(formData.contactPhone)) {
    uni.showToast({ title: '请输入正确的手机号', icon: 'none' })
    return
  }
  
  if (!formData.address) {
    uni.showToast({ title: '请输入详细地址', icon: 'none' })
    return
  }

  submitLoading.value = true
  const params = {
    contactName: formData.contactName,
    contactPhone: formData.contactPhone,
    address: formData.address,
    isDefault: formData.isDefaultChecked ? 1 : 0
  }

  if (isEdit.value) {
    updateAddress(editingId.value, params, {
      successMsg: '更新成功',
      onSuccess: () => {
        submitLoading.value = false
        modalVisible.value = false
        fetchAddressList()
      },
      onError: () => {
        submitLoading.value = false
      }
    })
  } else {
    createAddress(params, {
      successMsg: '添加成功',
      onSuccess: () => {
        submitLoading.value = false
        modalVisible.value = false
        fetchAddressList()
      },
      onError: () => {
        submitLoading.value = false
      }
    })
  }
}

const handleCancel = () => {
  modalVisible.value = false
  resetForm()
}

const resetForm = () => {
  formData.contactName = ''
  formData.contactPhone = ''
  formData.address = ''
  formData.isDefaultChecked = false
}

const handleSetDefault = (id) => {
  setDefaultAddress(id, {
    successMsg: '设置成功',
    onSuccess: () => { fetchAddressList() }
  })
}

const handleDelete = (id) => {
  uni.showModal({
    title: '提示',
    content: '确定删除该地址吗？',
    confirmColor: '#FF6B35',
    success: (res) => {
      if (res.confirm) {
        deleteAddress(id, {
          successMsg: '删除成功',
          onSuccess: () => { fetchAddressList() }
        })
      }
    }
  })
}

onShow(() => { fetchAddressList() })
onMounted(() => { fetchAddressList() })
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

// 添加按钮
.add-section {
  margin-bottom: 24rpx;
}

.add-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  height: 88rpx;
  background: $bg-card;
  border-radius: 16rpx;
  border: 2rpx dashed $primary-color;
  transition: all 0.2s;
  
  text {
    font-size: 30rpx;
    font-weight: 500;
    color: $primary-color;
  }
  
  &:active {
    transform: scale(0.98);
    background: rgba($primary-color, 0.05);
  }
}

// 加载状态
.loading-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 120rpx 0;
  gap: 24rpx;
  
  text {
    font-size: 28rpx;
    color: $text-placeholder;
  }
}

// 空状态
.empty-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 120rpx 0;
}

.empty-text {
  margin-top: 24rpx;
  font-size: 30rpx;
  color: $text-secondary;
}

// 地址列表
.address-list {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.address-card {
  background: $bg-card;
  border-radius: 16rpx;
  overflow: hidden;
  box-shadow: $shadow-sm;
}

.card-main {
  padding: 24rpx;
}

.contact-row {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-bottom: 16rpx;
}

.contact-name {
  font-size: 32rpx;
  font-weight: 600;
  color: $text-primary;
}

.contact-phone {
  font-size: 28rpx;
  color: $text-secondary;
}

.default-tag {
  padding: 4rpx 12rpx;
  background: rgba($primary-color, 0.1);
  border-radius: 8rpx;
  
  text {
    font-size: 22rpx;
    color: $primary-color;
  }
}

.address-detail {
  font-size: 28rpx;
  color: $text-primary;
  line-height: 1.6;
}

.card-actions {
  display: flex;
  gap: 32rpx;
  padding: 20rpx 24rpx;
  border-top: 1rpx solid $border-color;
  background: #FAFAFA;
}

.action-item {
  display: flex;
  align-items: center;
  gap: 8rpx;
  transition: all 0.2s;
  
  text {
    font-size: 26rpx;
    color: $primary-color;
  }
  
  &.danger text {
    color: $error-color;
  }
  
  &:active {
    opacity: 0.7;
  }
}

// 弹窗样式
.modal-content {
  padding: 32rpx;
  padding-bottom: calc(32rpx + env(safe-area-inset-bottom));
  max-height: 80vh;
}

.modal-header {
  text-align: center;
  margin-bottom: 32rpx;
}

.modal-title {
  font-size: 34rpx;
  font-weight: 600;
  color: $text-primary;
}

.form-section {
  margin-bottom: 32rpx;
}

.form-item {
  margin-bottom: 24rpx;
  
  &:last-child {
    margin-bottom: 0;
  }
}

.item-label {
  font-size: 28rpx;
  color: $text-secondary;
  margin-bottom: 12rpx;
  display: block;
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

.textarea-field {
  width: 100%;
  height: 160rpx;
  padding: 20rpx 24rpx;
  font-size: 30rpx;
  color: $text-primary;
  background: #F5F5F5;
  border-radius: 12rpx;
  box-sizing: border-box;
}

.switch-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  
  .item-label {
    margin-bottom: 0;
  }
}

.modal-actions {
  display: flex;
  gap: 24rpx;
}

.modal-btn {
  flex: 1;
  height: 88rpx;
  border-radius: 44rpx;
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
    transform: scale(0.98);
  }
  
  &.loading {
    opacity: 0.7;
  }
}
</style>
