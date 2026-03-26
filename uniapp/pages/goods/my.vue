<template>
  <view class="page-container">
    <!-- 顶部导航 -->
    <up-navbar 
      title="我的发布" 
      :safeAreaInsetTop="true"
      :placeholder="true"
      :autoBack="true"
    >
      <template #right>
        <view class="navbar-action" @click="goToPublish">
          <up-icon name="plus" size="40" color="#FF6B35"></up-icon>
        </view>
      </template>
    </up-navbar>
    
    <!-- 筛选标签 -->
    <view class="filter-section">
      <scroll-view scroll-x class="filter-scroll">
        <view class="filter-tabs">
          <view 
            v-for="tab in statusTabs" 
            :key="tab.value"
            :class="['tab-item', filterStatus === tab.value && 'active']"
            @click="handleTabChange(tab.value)"
          >
            <text>{{ tab.label }}</text>
          </view>
        </view>
      </scroll-view>
    </view>
    
    <!-- 商品列表 -->
    <scroll-view 
      class="goods-scroll" 
      scroll-y
      refresher-enabled
      :refresher-triggered="refreshing"
      @refresherrefresh="handleRefresh"
      @scrolltolower="handleLoadMore"
    >
      <!-- 骨架屏 -->
      <view v-if="loading && goodsList.length === 0" class="skeleton-list">
        <view v-for="i in 3" :key="i" class="skeleton-item">
          <view class="skeleton-image"></view>
          <view class="skeleton-content">
            <view class="skeleton-title"></view>
            <view class="skeleton-price"></view>
            <view class="skeleton-tags"></view>
          </view>
        </view>
      </view>
      
      <!-- 商品列表 -->
      <view v-else-if="goodsList.length > 0" class="goods-list">
        <view 
          v-for="item in goodsList" 
          :key="item.id" 
          class="goods-card"
          @click="handleViewDetail(item)"
        >
          <view class="card-image">
            <image 
              v-if="item.images && item.images.length > 0" 
              :src="getImageUrl(item.images[0])" 
              mode="aspectFill"
            ></image>
            <view v-else class="no-image">
              <up-icon name="photo" size="48" color="#ddd"></up-icon>
            </view>
            <!-- 状态标签 -->
            <view :class="['status-badge', getStatusClass(item.status)]">
              {{ getStatusText(item.status) }}
            </view>
          </view>

          <view class="card-content">
            <text class="goods-title">{{ item.title }}</text>
            <view class="goods-meta">
              <view class="price-row">
                <text class="price-symbol">¥</text>
                <text class="price-value">{{ item.price }}</text>
              </view>
              <view :class="['audit-tag', getAuditClass(item.auditStatus)]">
                {{ getAuditText(item.auditStatus) }}
              </view>
            </view>
            <view class="info-row">
              <text class="category">{{ item.categoryName }}</text>
              <text class="time">{{ formatTime(item.createTime) }}</text>
            </view>
          </view>
          
          <view class="card-actions">
            <view class="action-btn edit" @click.stop="handleEdit(item)">
              <up-icon name="edit-pen" size="32" color="#3498DB"></up-icon>
            </view>
            <view 
              class="action-btn toggle" 
              :class="{ disabled: item.status === 2 }"
              @click.stop="handleToggleStatus(item)"
            >
              <up-icon 
                :name="item.status === 1 ? 'eye-off' : 'eye'" 
                size="32" 
                :color="item.status === 2 ? '#ccc' : '#F39C12'"
              ></up-icon>
            </view>
            <view class="action-btn delete" @click.stop="handleDelete(item)">
              <up-icon name="trash" size="32" color="#E74C3C"></up-icon>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 空状态 -->
      <view v-else class="empty-state">
        <view class="empty-icon">
          <up-icon name="bag" size="120" color="#ddd"></up-icon>
        </view>
        <text class="empty-text">还没有发布商品</text>
        <view class="empty-btn" @click="goToPublish">
          <text>去发布</text>
        </view>
      </view>
      
      <!-- 加载更多 -->
      <view v-if="goodsList.length > 0" class="load-more">
        <text v-if="loadStatus === 'loading'" class="load-text">加载中...</text>
        <text v-else-if="loadStatus === 'nomore'" class="load-text">没有更多了</text>
      </view>
      
      <!-- 底部安全区 -->
      <view class="safe-bottom"></view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getMyGoods, toggleGoodsStatus, deleteGoods } from '@/apis/goods.js'
import { getCategoryList } from '@/apis/category.js'
import { getBaseUrl } from '@/config/site.js'

const imageBaseUrl = getBaseUrl().replace('/api', '')

const getImageUrl = (path) => {
  if (!path) return ''
  if (path.startsWith('http://') || path.startsWith('https://')) return path
  return imageBaseUrl + path
}

// 状态筛选标签
const statusTabs = [
  { label: '全部', value: null },
  { label: '在售', value: 1 },
  { label: '已下架', value: 0 },
  { label: '已售出', value: 2 }
]

// 列表数据
const goodsList = ref([])
const loading = ref(false)
const refreshing = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const filterStatus = ref(null)
const loadStatus = ref('loadmore')

// 分类数据
const categoryList = ref([])

const goToPublish = () => {
  uni.navigateTo({ url: '/pages/goods/publish' })
}

const getStatusText = (status) => {
  const map = { 0: '已下架', 1: '在售', 2: '已售出' }
  return map[status] || '未知'
}

const getStatusClass = (status) => {
  const map = { 0: 'off', 1: 'on', 2: 'sold' }
  return map[status] || ''
}

const getAuditText = (auditStatus) => {
  const map = { 0: '待审核', 1: '已通过', 2: '已拒绝' }
  return map[auditStatus] || '未知'
}

const getAuditClass = (auditStatus) => {
  const map = { 0: 'pending', 1: 'passed', 2: 'rejected' }
  return map[auditStatus] || ''
}

const formatTime = (time) => {
  if (!time) return ''
  return time.substring(0, 10)
}

const fetchGoodsList = (isRefresh = false) => {
  if (isRefresh) {
    currentPage.value = 1
    loadStatus.value = 'loadmore'
  }

  loading.value = true
  getMyGoods({
    current: currentPage.value,
    size: pageSize.value,
    status: filterStatus.value
  }, {
    showDefaultMsg: false,
    onSuccess: (res) => {
      const records = res.records || []
      if (isRefresh) {
        goodsList.value = records
      } else {
        goodsList.value = [...goodsList.value, ...records]
      }
      total.value = res.total || 0
      
      if (goodsList.value.length >= total.value) {
        loadStatus.value = 'nomore'
      } else {
        loadStatus.value = 'loadmore'
      }
      
      loading.value = false
      refreshing.value = false
    },
    onError: () => {
      loading.value = false
      refreshing.value = false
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

const handleTabChange = (value) => {
  filterStatus.value = value
  fetchGoodsList(true)
}

const handleRefresh = () => {
  refreshing.value = true
  fetchGoodsList(true)
}

const handleLoadMore = () => {
  if (loadStatus.value === 'nomore' || loading.value) return
  loadStatus.value = 'loading'
  currentPage.value++
  fetchGoodsList()
}

const handleViewDetail = (item) => {
  uni.navigateTo({ url: `/pages/goods/detail?id=${item.id}` })
}

const handleEdit = (item) => {
  uni.setStorageSync('editGoodsId', item.id)
  uni.navigateTo({ url: `/pages/goods/publish?id=${item.id}` })
}

const handleToggleStatus = (item) => {
  if (item.status === 2) return
  
  const action = item.status === 1 ? '下架' : '上架'
  uni.showModal({
    title: '提示',
    content: `确定要${action}该商品吗？`,
    confirmColor: '#FF6B35',
    success: (res) => {
      if (res.confirm) {
        toggleGoodsStatus(item.id, {
          successMsg: `${action}成功`,
          onSuccess: () => {
            fetchGoodsList(true)
          }
        })
      }
    }
  })
}

const handleDelete = (item) => {
  uni.showModal({
    title: '提示',
    content: '确定要删除该商品吗？删除后无法恢复',
    confirmColor: '#E74C3C',
    success: (res) => {
      if (res.confirm) {
        deleteGoods(item.id, {
          successMsg: '删除成功',
          onSuccess: () => {
            fetchGoodsList(true)
          }
        })
      }
    }
  })
}

onShow(() => {
  fetchGoodsList(true)
  fetchCategoryList()
})
</script>

<style lang="scss" scoped>
$primary-color: #FF6B35;
$success-color: #2ECC71;
$info-color: #3498DB;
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
  display: flex;
  flex-direction: column;
}

// 导航栏右侧按钮
.navbar-action {
  width: 72rpx;
  height: 72rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  
  &:active {
    opacity: 0.7;
  }
}

// 筛选区域
.filter-section {
  background: $bg-card;
  border-bottom: 1rpx solid $border-color;
}

.filter-scroll {
  white-space: nowrap;
}

.filter-tabs {
  display: inline-flex;
  padding: 20rpx 24rpx;
  gap: 20rpx;
}

.tab-item {
  padding: 12rpx 32rpx;
  background: $bg-page;
  border-radius: 32rpx;
  transition: all 0.2s;
  
  text {
    font-size: 26rpx;
    color: $text-secondary;
  }
  
  &.active {
    background: rgba($primary-color, 0.1);
    
    text {
      color: $primary-color;
      font-weight: 500;
    }
  }
  
  &:active {
    transform: scale(0.96);
  }
}

// 商品列表滚动区
.goods-scroll {
  flex: 1;
  padding: 24rpx;
}

// 骨架屏
.skeleton-list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.skeleton-item {
  display: flex;
  background: $bg-card;
  border-radius: 16rpx;
  padding: 20rpx;
  gap: 20rpx;
}

.skeleton-image {
  width: 200rpx;
  height: 200rpx;
  background: linear-gradient(90deg, #f0f0f0 25%, #e8e8e8 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
  border-radius: 12rpx;
}

.skeleton-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.skeleton-title {
  height: 32rpx;
  width: 80%;
  background: linear-gradient(90deg, #f0f0f0 25%, #e8e8e8 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
  border-radius: 8rpx;
}

.skeleton-price {
  height: 40rpx;
  width: 40%;
  background: linear-gradient(90deg, #f0f0f0 25%, #e8e8e8 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
  border-radius: 8rpx;
}

.skeleton-tags {
  height: 28rpx;
  width: 60%;
  background: linear-gradient(90deg, #f0f0f0 25%, #e8e8e8 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
  border-radius: 8rpx;
}

@keyframes skeleton-loading {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}

// 商品列表
.goods-list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

// 商品卡片
.goods-card {
  background: $bg-card;
  border-radius: 16rpx;
  padding: 20rpx;
  box-shadow: $shadow-sm;
  display: flex;
  gap: 20rpx;
  transition: all 0.2s;
  
  &:active {
    transform: scale(0.99);
  }
}

.card-image {
  position: relative;
  width: 200rpx;
  height: 200rpx;
  border-radius: 12rpx;
  overflow: hidden;
  flex-shrink: 0;
  
  image {
    width: 100%;
    height: 100%;
  }
  
  .no-image {
    width: 100%;
    height: 100%;
    background: $bg-page;
    display: flex;
    align-items: center;
    justify-content: center;
  }
}

.status-badge {
  position: absolute;
  top: 0;
  left: 0;
  padding: 6rpx 16rpx;
  font-size: 22rpx;
  color: #fff;
  border-radius: 0 0 12rpx 0;
  
  &.on {
    background: $success-color;
  }
  
  &.off {
    background: $warning-color;
  }
  
  &.sold {
    background: $text-placeholder;
  }
}

.card-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.goods-title {
  font-size: 28rpx;
  font-weight: 500;
  color: $text-primary;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  margin-bottom: 12rpx;
}

.goods-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12rpx;
}

.price-row {
  display: flex;
  align-items: baseline;
}

.price-symbol {
  font-size: 24rpx;
  color: $primary-color;
  font-weight: 600;
}

.price-value {
  font-size: 36rpx;
  color: $primary-color;
  font-weight: 700;
  font-family: 'DIN', 'Helvetica Neue', sans-serif;
}

.audit-tag {
  padding: 4rpx 12rpx;
  border-radius: 6rpx;
  font-size: 22rpx;
  
  &.pending {
    background: rgba($info-color, 0.1);
    color: $info-color;
  }
  
  &.passed {
    background: rgba($success-color, 0.1);
    color: $success-color;
  }
  
  &.rejected {
    background: rgba($error-color, 0.1);
    color: $error-color;
  }
}

.info-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.category {
  font-size: 24rpx;
  color: $text-placeholder;
}

.time {
  font-size: 22rpx;
  color: $text-placeholder;
}

// 操作按钮
.card-actions {
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 16rpx;
}

.action-btn {
  width: 64rpx;
  height: 64rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
  
  &.edit {
    background: rgba($info-color, 0.1);
  }
  
  &.toggle {
    background: rgba($warning-color, 0.1);
    
    &.disabled {
      background: $bg-page;
    }
  }
  
  &.delete {
    background: rgba($error-color, 0.1);
  }
  
  &:active:not(.disabled) {
    transform: scale(0.9);
  }
}

// 空状态
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: 150rpx;
}

.empty-icon {
  margin-bottom: 24rpx;
}

.empty-text {
  font-size: 28rpx;
  color: $text-secondary;
  margin-bottom: 40rpx;
}

.empty-btn {
  padding: 20rpx 60rpx;
  background: $primary-color;
  border-radius: 40rpx;
  
  text {
    font-size: 28rpx;
    color: #fff;
  }
  
  &:active {
    opacity: 0.9;
    transform: scale(0.98);
  }
}

// 加载更多
.load-more {
  padding: 30rpx 0;
  text-align: center;
}

.load-text {
  font-size: 24rpx;
  color: $text-placeholder;
}

// 底部安全区
.safe-bottom {
  height: env(safe-area-inset-bottom);
}
</style>
