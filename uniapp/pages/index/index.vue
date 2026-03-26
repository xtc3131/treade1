<template>
  <view class="page-container">
    <!-- 顶部导航栏 -->
    <up-navbar 
      title="校园二手" 
      :safeAreaInsetTop="true"
      :placeholder="true"
      :autoBack="false"
      leftIcon=""
    ></up-navbar>
    
    <view class="page-content">
      <!-- 搜索栏 -->
      <view class="search-section">
        <view class="search-bar">
          <up-icon name="search" size="36" color="#999"></up-icon>
          <input 
            v-model="keyword"
            class="search-input"
            placeholder="搜索你想要的宝贝"
            placeholder-class="search-placeholder"
            @confirm="handleSearch"
          />
          <view v-if="keyword" class="search-clear" @click="clearKeyword">
            <up-icon name="close-circle-fill" size="32" color="#ccc"></up-icon>
          </view>
        </view>
        <view class="search-btn" @click="handleSearch">
          <text>搜索</text>
        </view>
      </view>
      
      <!-- 分类标签云 -->
      <scroll-view class="category-scroll" scroll-x :show-scrollbar="false">
        <view class="category-list">
          <view 
            class="category-tag"
            :class="{ active: selectedCategory === null }"
            @click="selectCategory(null)"
          >
            <text>全部</text>
          </view>
          <view 
            v-for="cat in categoryList" 
            :key="cat.id"
            class="category-tag"
            :class="{ active: selectedCategory === cat.id }"
            @click="selectCategory(cat.id)"
          >
            <text>{{ cat.name }}</text>
          </view>
        </view>
      </scroll-view>
      
      <!-- 价格筛选（可折叠） -->
      <view class="filter-section">
        <view class="filter-header" @click="toggleFilter">
          <text class="filter-title">价格筛选</text>
          <up-icon 
            :name="showFilter ? 'arrow-up' : 'arrow-down'" 
            size="28" 
            color="#999"
          ></up-icon>
        </view>
        <view v-show="showFilter" class="filter-body">
          <view class="price-range">
            <input 
              v-model="minPrice"
              type="digit"
              class="price-input"
              placeholder="最低价"
            />
            <view class="price-divider"></view>
            <input 
              v-model="maxPrice"
              type="digit"
              class="price-input"
              placeholder="最高价"
            />
          </view>
          <view class="filter-actions">
            <view class="filter-btn reset" @click="resetFilter">重置</view>
            <view class="filter-btn confirm" @click="handleSearch">确定</view>
          </view>
        </view>
      </view>
      
      <!-- 商品瀑布流 -->
      <scroll-view 
        class="goods-scroll"
        scroll-y
        :refresher-enabled="true"
        :refresher-triggered="refreshing"
        @refresherrefresh="onRefresh"
        @scrolltolower="loadMore"
      >
        <!-- 骨架屏 -->
        <view v-if="loading && goodsList.length === 0" class="goods-grid">
          <view v-for="i in 4" :key="i" class="goods-card skeleton-card">
            <view class="skeleton-image skeleton"></view>
            <view class="skeleton-content">
              <view class="skeleton-title skeleton"></view>
              <view class="skeleton-price skeleton"></view>
              <view class="skeleton-info skeleton"></view>
            </view>
          </view>
        </view>
        
        <!-- 商品列表 -->
        <view v-else-if="goodsList.length > 0" class="goods-grid">
          <view 
            v-for="item in goodsList" 
            :key="item.id" 
            class="goods-card"
            @click="goDetail(item.id)"
          >
            <!-- 商品图片 -->
            <view class="goods-image-wrap">
              <image 
                v-if="item.images && item.images.length > 0" 
                :src="getImageUrl(item.images[0])" 
                class="goods-image"
                mode="aspectFill"
                lazy-load
                @error="onImageError"
              ></image>
              <view v-else class="goods-image-empty">
                <up-icon name="photo" size="64" color="#ddd"></up-icon>
              </view>
              <!-- 置顶标签 -->
              <view v-if="item.isTop === 1" class="goods-tag top">置顶</view>
            </view>
            
            <!-- 商品信息 -->
            <view class="goods-info">
              <text class="goods-title">{{ item.title }}</text>
              <view class="goods-meta">
                <text class="goods-price">{{ item.price }}</text>
                <text class="goods-category-tag">{{ item.categoryName }}</text>
              </view>
              <view class="goods-footer">
                <view class="seller-info">
                  <up-icon name="account" size="24" color="#999"></up-icon>
                  <text class="seller-name">{{ item.username }}</text>
                </view>
                <view class="view-count">
                  <up-icon name="eye" size="24" color="#999"></up-icon>
                  <text>{{ item.viewCount }}</text>
                </view>
              </view>
            </view>
          </view>
        </view>
        
        <!-- 空状态 -->
        <view v-else class="empty-state">
          <up-icon name="search" size="120" color="#ddd"></up-icon>
          <text class="empty-text">暂无商品</text>
          <text class="empty-hint">换个关键词试试吧</text>
        </view>
        
        <!-- 加载更多 -->
        <view v-if="goodsList.length > 0" class="load-more">
          <text v-if="loadStatus === 'loading'" class="load-text">加载中...</text>
          <text v-else-if="loadStatus === 'nomore'" class="load-text">没有更多了</text>
          <text v-else class="load-text">上拉加载更多</text>
        </view>
      </scroll-view>
    </view>
    
    <!-- 悬浮发布按钮 -->
    <view class="fab-button" @click="goPublish">
      <up-icon name="plus" size="48" color="#fff"></up-icon>
    </view>
    
    <CustomTabbar />
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import CustomTabbar from '@/components/common/CustomTabbar.vue'
import { getPublicGoodsList } from '@/apis/goods.js'
import { getCategoryList } from '@/apis/category.js'
import { getNoticeList } from '@/apis/notice.js'
import { useUserStore } from '@/store/user.js'

import { getBaseUrl, getFullFileUrl } from '@/config/site.js'

const imageBaseUrl = getBaseUrl().replace('/api', '')

const getImageUrl = (path) => {
  if (!path) return ''
  if (path.startsWith('http://') || path.startsWith('https://')) return path
  return imageBaseUrl + path
}

const userStore = useUserStore()


// 列表数据
const goodsList = ref([])
const loading = ref(false)
const refreshing = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loadStatus = ref('loadmore')

// 筛选条件
const keyword = ref('')
const selectedCategory = ref(null)
const minPrice = ref('')
const maxPrice = ref('')
const showFilter = ref(false)

// 分类列表
const categoryList = ref([])

// 公告列表
const noticeList = ref([])


/**
 * 图片加载错误处理
 */
const onImageError = (e) => {
  console.log('图片加载失败:', e)
  // 可以在这里设置默认图片
  // e.target.src = '/static/images/default-goods.png'
}

/**
 * 获取商品列表
 */
const fetchGoodsList = (isRefresh = false) => {
  if (isRefresh) {
    currentPage.value = 1
    loadStatus.value = 'loadmore'
  }
  
  loading.value = true
  
  getPublicGoodsList({
    current: currentPage.value,
    size: pageSize.value,
    categoryId: selectedCategory.value,
    keyword: keyword.value || null,
    minPrice: minPrice.value || null,
    maxPrice: maxPrice.value || null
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
      
      // 调试：查看第一个商品的图片路径
      if (records.length > 0 && records[0].images && records[0].images.length > 0) {
        console.log('图片路径示例:', {
          原始路径: records[0].images[0],
          处理后路径: getImageUrl(records[0].images[0]),
          基础URL: imageBaseUrl
        })
      }
    },
    onError: () => {
      loading.value = false
      refreshing.value = false
    }
  })
}

/**
 * 获取分类列表
 */
const fetchCategoryList = () => {
  getCategoryList({
    showDefaultMsg: false,
    onSuccess: (res) => {
      categoryList.value = res || []
    }
  })
}

/**
 * 获取公告列表
 */
const fetchNoticeList = () => {
  getNoticeList({
    showDefaultMsg: false,
    onSuccess: (res) => {
      noticeList.value = (res || []).slice(0, 5)
    }
  })
}

// 清除关键词
const clearKeyword = () => {
  keyword.value = ''
}

// 搜索
const handleSearch = () => {
  fetchGoodsList(true)
}

// 选择分类
const selectCategory = (catId) => {
  selectedCategory.value = catId
  fetchGoodsList(true)
}

// 切换筛选面板
const toggleFilter = () => {
  showFilter.value = !showFilter.value
}

// 重置筛选
const resetFilter = () => {
  keyword.value = ''
  selectedCategory.value = null
  minPrice.value = ''
  maxPrice.value = ''
  fetchGoodsList(true)
}

// 下拉刷新
const onRefresh = () => {
  refreshing.value = true
  fetchGoodsList(true)
}

// 加载更多
const loadMore = () => {
  if (loadStatus.value === 'nomore' || loading.value) return
  loadStatus.value = 'loading'
  currentPage.value++
  fetchGoodsList(false)
}

// 跳转详情
const goDetail = (id) => {
  uni.navigateTo({
    url: `/pages/goods/detail?id=${id}`
  })
}

// 跳转发布
const goPublish = () => {
  if (!userStore.isLoggedIn) {
    uni.showToast({ title: '请先登录', icon: 'none' })
    setTimeout(() => {
      uni.navigateTo({ url: '/pages/auth/login' })
    }, 1000)
    return
  }
  uni.navigateTo({
    url: '/pages/goods/publish'
  })
}

// 跳转公告
const goNotice = () => {
  uni.navigateTo({
    url: '/pages/notice/list'
  })
}

onMounted(() => {
  fetchCategoryList()
  fetchNoticeList()
  fetchGoodsList(true)
})

onShow(() => {
  fetchGoodsList(true)
})
</script>



<style lang="scss" scoped>
// 颜色变量
$primary-color: #FF6B35;
$success-color: #2ECC71;
$info-color: #3498DB;
$text-primary: #333333;
$text-secondary: #666666;
$text-placeholder: #999999;
$bg-page: #F8F8F8;
$bg-card: #FFFFFF;
$border-color: #EEEEEE;
$shadow-sm: 0 2rpx 12rpx rgba(0, 0, 0, 0.06);
$shadow-md: 0 4rpx 16rpx rgba(0, 0, 0, 0.08);

.page-container {
  min-height: 100vh;
  background: $bg-page;
  padding-bottom: 140rpx;
}

.page-content {
  padding: 24rpx;
}

// 搜索栏
.search-section {
  display: flex;
  align-items: center;
  gap: 20rpx;
  margin-bottom: 24rpx;
}

.search-bar {
  flex: 1;
  display: flex;
  align-items: center;
  height: 72rpx;
  padding: 0 24rpx;
  background: $bg-card;
  border-radius: 36rpx;
  box-shadow: $shadow-sm;
}

.search-input {
  flex: 1;
  height: 100%;
  margin-left: 16rpx;
  font-size: 28rpx;
  color: $text-primary;
}

.search-placeholder {
  color: $text-placeholder;
}

.search-clear {
  padding: 8rpx;
}

.search-btn {
  padding: 16rpx 28rpx;
  background: $primary-color;
  border-radius: 36rpx;
  
  text {
    font-size: 28rpx;
    color: #fff;
    font-weight: 500;
  }
  
  &:active {
    opacity: 0.9;
    transform: scale(0.96);
  }
}

// 分类标签云
.category-scroll {
  margin-bottom: 24rpx;
  white-space: nowrap;
}

.category-list {
  display: inline-flex;
  flex-direction: row;
  align-items: center;
  gap: 16rpx;
  padding: 4rpx 0;
}

.category-tag {
  display: inline-block;
  padding: 14rpx 28rpx;
  background: $bg-card;
  border-radius: 32rpx;
  box-shadow: $shadow-sm;
  transition: all 0.2s ease;
  white-space: nowrap;
  flex-shrink: 0;
  
  text {
    font-size: 26rpx;
    color: $text-secondary;
    white-space: nowrap;
  }
  
  &.active {
    background: $primary-color;
    
    text {
      color: #fff;
      font-weight: 500;
    }
  }
  
  &:active {
    transform: scale(0.96);
  }
}

// 价格筛选
.filter-section {
  background: $bg-card;
  border-radius: 16rpx;
  margin-bottom: 24rpx;
  overflow: hidden;
  box-shadow: $shadow-sm;
}

.filter-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx;
}

.filter-title {
  font-size: 28rpx;
  color: $text-primary;
  font-weight: 500;
}

.filter-body {
  padding: 0 24rpx 24rpx;
}

.price-range {
  display: flex;
  align-items: center;
  gap: 20rpx;
  margin-bottom: 20rpx;
}

.price-input {
  flex: 1;
  height: 72rpx;
  padding: 0 20rpx;
  background: $bg-page;
  border-radius: 12rpx;
  font-size: 28rpx;
  text-align: center;
}

.price-divider {
  width: 24rpx;
  height: 2rpx;
  background: $border-color;
}

.filter-actions {
  display: flex;
  gap: 20rpx;
}

.filter-btn {
  flex: 1;
  height: 72rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 36rpx;
  font-size: 28rpx;
  
  &.reset {
    background: $bg-page;
    color: $text-secondary;
  }
  
  &.confirm {
    background: $primary-color;
    color: #fff;
  }
  
  &:active {
    opacity: 0.9;
  }
}

// 商品列表
.goods-scroll {
  height: calc(100vh - 320rpx);
}

.goods-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 20rpx;
}

.goods-card {
  width: calc(50% - 10rpx);
  background: $bg-card;
  border-radius: 16rpx;
  overflow: hidden;
  box-shadow: $shadow-sm;
  transition: transform 0.2s ease;
  
  &:active {
    transform: scale(0.98);
  }
}

.goods-image-wrap {
  position: relative;
  width: 100%;
  height: 280rpx;
  background: $bg-page;
}

.goods-image {
  width: 100%;
  height: 100%;
}

.goods-image-empty {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.goods-tag {
  position: absolute;
  top: 12rpx;
  left: 12rpx;
  padding: 6rpx 14rpx;
  border-radius: 8rpx;
  font-size: 22rpx;
  font-weight: 500;
  
  &.top {
    background: $primary-color;
    color: #fff;
  }
}

.goods-info {
  padding: 20rpx;
}

.goods-title {
  display: block;
  font-size: 28rpx;
  color: $text-primary;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-bottom: 12rpx;
}

.goods-meta {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: 12rpx;
}

.goods-price {
  font-size: 36rpx;
  font-weight: 600;
  color: $primary-color;
  font-family: 'DIN', 'Helvetica Neue', sans-serif;
  
  &::before {
    content: '¥';
    font-size: 24rpx;
    margin-right: 2rpx;
  }
}

.goods-category-tag {
  padding: 4rpx 12rpx;
  background: rgba($info-color, 0.1);
  border-radius: 6rpx;
  font-size: 22rpx;
  color: $info-color;
}

.goods-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.seller-info {
  display: flex;
  align-items: center;
  gap: 6rpx;
  
  .seller-name {
    font-size: 24rpx;
    color: $text-placeholder;
    max-width: 120rpx;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
}

.view-count {
  display: flex;
  align-items: center;
  gap: 4rpx;
  font-size: 22rpx;
  color: $text-placeholder;
}

// 骨架屏
.skeleton-card {
  .skeleton-image {
    width: 100%;
    height: 280rpx;
  }
  
  .skeleton-content {
    padding: 20rpx;
  }
  
  .skeleton-title {
    height: 32rpx;
    margin-bottom: 16rpx;
  }
  
  .skeleton-price {
    width: 50%;
    height: 40rpx;
    margin-bottom: 12rpx;
  }
  
  .skeleton-info {
    width: 80%;
    height: 24rpx;
  }
}

.skeleton {
  background: linear-gradient(90deg, #f0f0f0 25%, #e8e8e8 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
  border-radius: 8rpx;
}

@keyframes skeleton-loading {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}

// 空状态
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 120rpx 0;
}

.empty-text {
  margin-top: 24rpx;
  font-size: 32rpx;
  color: $text-secondary;
}

.empty-hint {
  margin-top: 12rpx;
  font-size: 26rpx;
  color: $text-placeholder;
}

// 加载更多
.load-more {
  padding: 32rpx 0;
  text-align: center;
}

.load-text {
  font-size: 26rpx;
  color: $text-placeholder;
}

// 悬浮发布按钮
.fab-button {
  position: fixed;
  right: 32rpx;
  bottom: 180rpx;
  width: 100rpx;
  height: 100rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: $primary-color;
  border-radius: 50%;
  box-shadow: 0 8rpx 24rpx rgba($primary-color, 0.4);
  z-index: 99;
  transition: transform 0.2s ease;
  
  &:active {
    transform: scale(0.92);
  }
}
</style>
