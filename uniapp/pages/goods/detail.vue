<template>
  <view class="page-container">
    <!-- 顶部导航 -->
    <up-navbar 
      title="商品详情" 
      :safeAreaInsetTop="true"
      :placeholder="true"
      :autoBack="true"
    >
      <template #right>
        <view class="navbar-share" @click="handleShare">
          <up-icon name="share" size="40" color="#333"></up-icon>
        </view>
      </template>
    </up-navbar>
    
    <scroll-view class="page-scroll" scroll-y v-if="goods">
      <!-- 图片轮播 -->
      <view class="swiper-section">
        <swiper 
          class="goods-swiper" 
          :indicator-dots="false"
          :autoplay="false"
          :circular="true"
          @change="onSwiperChange"
        >
          <swiper-item v-for="(img, index) in goods.images" :key="index">
            <image :src="getImageUrl(img)" mode="aspectFill" class="swiper-image"></image>
          </swiper-item>
          <swiper-item v-if="!goods.images || goods.images.length === 0">
            <view class="no-image">
              <up-icon name="photo" size="100" color="#ddd"></up-icon>
              <text>暂无图片</text>
            </view>
          </swiper-item>
        </swiper>
        <!-- 自定义指示器 -->
        <view class="swiper-indicator" v-if="goods.images && goods.images.length > 1">
          <text>{{ currentIndex + 1 }}/{{ goods.images.length }}</text>
        </view>
      </view>
      
      <!-- 价格信息 -->
      <view class="price-section">
        <view class="price-row">
          <view class="price-main">
            <text class="price-symbol">¥</text>
            <text class="price-value">{{ goods.price }}</text>
          </view>
          <view class="view-count">
            <up-icon name="eye" size="28" color="#999"></up-icon>
            <text>{{ goods.viewCount }}次浏览</text>
          </view>
        </view>
        <text class="goods-title">{{ goods.title }}</text>
        <view class="tags-row">
          <view class="tag category">{{ goods.categoryName }}</view>
          <view v-if="goods.isTop === 1" class="tag top">置顶</view>
        </view>
      </view>
      
      <!-- 卖家信息 -->
      <view class="seller-section">
        <view class="seller-card">
          <view class="seller-avatar">
            <up-icon name="account-fill" size="60" color="#FF6B35"></up-icon>
          </view>
          <view class="seller-info">
            <view class="seller-name-row">
              <text class="seller-name">{{ goods.username }}</text>
              <view v-if="goods.authStatus === 2" class="verified-tag">
                <up-icon name="checkmark-circle-fill" size="24" color="#2ECC71"></up-icon>
                <text>已认证</text>
              </view>
            </view>
            <text class="seller-college">{{ goods.college || '未填写学院' }}</text>
          </view>
          <view v-if="canContact" class="contact-btn" @click="handleContact">
            <up-icon name="chat" size="36" color="#fff"></up-icon>
          </view>
        </view>
      </view>
      
      <!-- 商品详情 -->
      <view class="detail-section">
        <view class="section-header">
          <text class="section-title">商品详情</text>
        </view>
        <view class="detail-list">
          <view class="detail-item">
            <text class="detail-label">自提地点</text>
            <text class="detail-value">{{ goods.pickupAddress || '未填写' }}</text>
          </view>
          <view class="detail-item">
            <text class="detail-label">支持配送</text>
            <text class="detail-value">{{ goods.supportDelivery === 1 ? '支持' : '不支持' }}</text>
          </view>
          <view class="detail-item">
            <text class="detail-label">发布时间</text>
            <text class="detail-value">{{ goods.createTime }}</text>
          </view>
        </view>
      </view>
      
      <!-- 商品描述 -->
      <view class="desc-section">
        <view class="section-header">
          <text class="section-title">商品描述</text>
        </view>
        <text class="desc-content">{{ goods.description || '卖家很懒，没有填写描述~' }}</text>
      </view>
      
      <!-- 卖家评价 -->
      <view class="review-section">
        <view class="section-header" @click="showAllReviews">
          <text class="section-title">卖家评价</text>
          <view class="header-right" v-if="sellerScore && sellerScore.reviewCount > 0">
            <view class="score-badge">
              <up-icon name="star-fill" size="24" color="#FF6B35"></up-icon>
              <text class="score-value">{{ sellerScore.totalAvg }}</text>
            </view>
            <text class="review-count">{{ sellerScore.reviewCount }}条评价</text>
            <up-icon name="arrow-right" size="28" color="#999"></up-icon>
          </view>
        </view>
        
        <!-- 评分概览 -->
        <view class="score-overview" v-if="sellerScore && sellerScore.reviewCount > 0">
          <view class="score-item">
            <text class="score-label">诚信度</text>
            <text class="score-num">{{ sellerScore.integrityAvg }}</text>
          </view>
          <view class="score-item">
            <text class="score-label">描述相符</text>
            <text class="score-num">{{ sellerScore.descriptionAvg }}</text>
          </view>
          <view class="score-item">
            <text class="score-label">配送服务</text>
            <text class="score-num">{{ sellerScore.deliveryAvg }}</text>
          </view>
        </view>
        
        <!-- 评价列表预览 -->
        <view class="review-preview" v-if="reviewList.length > 0">
          <view class="review-item" v-for="item in reviewList.slice(0, 3)" :key="item.id">
            <view class="review-header">
              <text class="buyer-name">{{ item.buyerNameMasked }}</text>
              <view class="review-stars">
                <up-icon 
                  v-for="i in 5" 
                  :key="i"
                  :name="i <= Math.round(item.avgScore) ? 'star-fill' : 'star'" 
                  size="24" 
                  :color="i <= Math.round(item.avgScore) ? '#FF6B35' : '#ddd'"
                ></up-icon>
              </view>
            </view>
            <text class="review-content" v-if="item.content">{{ item.content }}</text>
            <text class="review-content empty" v-else>该用户未填写评价内容</text>
          </view>
        </view>
        
        <!-- 查看更多 -->
        <view class="view-more" v-if="sellerScore && sellerScore.reviewCount > 3" @click="showAllReviews">
          <text>查看全部{{ sellerScore.reviewCount }}条评价</text>
          <up-icon name="arrow-right" size="28" color="#FF6B35"></up-icon>
        </view>
        
        <!-- 暂无评价 -->
        <view class="no-review" v-if="!sellerScore || sellerScore.reviewCount === 0">
          <up-icon name="chat" size="80" color="#ddd"></up-icon>
          <text>该卖家暂无评价</text>
        </view>
      </view>
      
      <!-- 底部占位 -->
      <view class="bottom-placeholder"></view>
    </scroll-view>
    
    <!-- 加载中 -->
    <view v-else-if="loading" class="loading-state">
      <up-loading-icon size="48" color="#FF6B35"></up-loading-icon>
      <text>加载中...</text>
    </view>
    
    <!-- 空状态 -->
    <view v-else class="empty-state">
      <up-icon name="info-circle" size="120" color="#ddd"></up-icon>
      <text class="empty-text">商品不存在或已下架</text>
      <view class="empty-btn" @click="goBack">返回首页</view>
    </view>
    
    <!-- 底部操作栏 -->
    <view class="bottom-bar" v-if="goods">
      <view class="bar-left">
        <view class="bar-item" @click="goHome">
          <up-icon name="home" size="44" color="#666"></up-icon>
          <text>首页</text>
        </view>
        <view class="bar-item" @click="handleContact" v-if="canContact">
          <up-icon name="chat" size="44" color="#666"></up-icon>
          <text>客服</text>
        </view>
      </view>
      <view class="bar-right">
        <view 
          class="buy-btn"
          :class="{ disabled: !canBuy }"
          @click="handleBuy"
        >
          <text>{{ buyButtonText }}</text>
        </view>
      </view>
    </view>
    
    <!-- 分享弹窗 -->
    <up-popup 
      :show="showSharePopup" 
      mode="bottom" 
      :round="20"
      @close="closeSharePopup"
    >
      <view class="share-popup">
        <view class="share-header">
          <text class="share-title">分享到</text>
          <view class="share-close" @click="closeSharePopup">
            <up-icon name="close" size="40" color="#999"></up-icon>
          </view>
        </view>
        <view class="share-content">
          <view class="share-item" @click="handleCopyLink">
            <view class="share-icon copy-link">
              <up-icon name="link" size="48" color="#fff"></up-icon>
            </view>
            <text class="share-text">复制链接</text>
          </view>
          <view class="share-item" @click="handleSavePoster">
            <view class="share-icon save-poster">
              <up-icon name="photo" size="48" color="#fff"></up-icon>
            </view>
            <text class="share-text">保存图片</text>
          </view>
        </view>
        <view class="share-cancel" @click="closeSharePopup">
          <text>取消</text>
        </view>
      </view>
    </up-popup>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad, onShareAppMessage, onShareTimeline } from '@dcloudio/uni-app'
import { getPublicGoodsDetail } from '@/apis/goods.js'
import { createOrGetSession } from '@/apis/chat.js'
import { getAuthStatus } from '@/apis/auth.js'
import { getSellerScore, getSellerReviews } from '@/apis/review.js'
import { getBaseUrl, getFullFileUrl } from '@/config/site.js'

const imageBaseUrl = getBaseUrl().replace('/api', '')

const getImageUrl = (path) => {
  if (!path) return ''
  if (path.startsWith('http://') || path.startsWith('https://')) return path
  return imageBaseUrl + path
}

const goods = ref(null)
const loading = ref(false)
const goodsId = ref('')
const userAuthStatus = ref(0)
const currentIndex = ref(0)
const showSharePopup = ref(false)
const sellerScore = ref(null)
const reviewList = ref([])

const currentUserId = computed(() => {
  const userInfo = uni.getStorageSync('userInfo')
  return userInfo ? userInfo.id : null
})

const canContact = computed(() => {
  if (!goods.value) return false
  return goods.value.userId !== currentUserId.value
})

const canBuy = computed(() => {
  if (!goods.value) return false
  if (goods.value.userId === currentUserId.value) return false
  if (goods.value.status !== 1) return false
  return true
})

const buyButtonText = computed(() => {
  if (!goods.value) return '立即购买'
  if (goods.value.userId === currentUserId.value) return '这是您的商品'
  if (goods.value.status !== 1) return '商品已下架'
  return '立即购买'
})

// 获取分享图片URL
const getShareImageUrl = () => {
  if (goods.value && goods.value.images && goods.value.images.length > 0) {
    return getFullFileUrl(goods.value.images[0])
  }
  return '/static/logo.png'
}

// 获取分享标题
const getShareTitle = () => {
  if (!goods.value) return '校园二手好物推荐'
  return `¥${goods.value.price} ${goods.value.title}`
}

// 获取分享路径
const getSharePath = () => {
  return `/pages/goods/detail?id=${goodsId.value}`
}

const goBack = () => {
  const pages = getCurrentPages()
  if (pages.length > 1) {
    uni.navigateBack()
  } else {
    uni.reLaunch({ url: '/pages/index/index' })
  }
}

const goHome = () => {
  uni.reLaunch({ url: '/pages/index/index' })
}

const onSwiperChange = (e) => {
  currentIndex.value = e.detail.current
}

// 点击分享按钮
const handleShare = () => {
  // #ifdef MP-WEIXIN
  // 微信小程序：显示分享菜单提示
  uni.showToast({ 
    title: '点击右上角分享给好友', 
    icon: 'none',
    duration: 2000
  })
  // #endif
  
  // #ifndef MP-WEIXIN
  // 非微信小程序：显示自定义分享面板
  showSharePopup.value = true
  // #endif
}

// 关闭分享面板
const closeSharePopup = () => {
  showSharePopup.value = false
}

// 复制链接分享
const handleCopyLink = () => {
  const shareUrl = `${getBaseUrl().replace('/api', '')}/#/pages/goods/detail?id=${goodsId.value}`
  uni.setClipboardData({
    data: shareUrl,
    success: () => {
      uni.showToast({ title: '链接已复制', icon: 'success' })
      closeSharePopup()
    },
    fail: () => {
      uni.showToast({ title: '复制失败', icon: 'none' })
    }
  })
}

// 生成分享海报（简化版：保存商品图片）
const handleSavePoster = () => {
  if (!goods.value || !goods.value.images || goods.value.images.length === 0) {
    uni.showToast({ title: '暂无图片可保存', icon: 'none' })
    return
  }
  
  const imageUrl = getFullFileUrl(goods.value.images[0])
  
  // #ifdef H5
  // H5端：直接打开图片
  window.open(imageUrl, '_blank')
  closeSharePopup()
  // #endif
  
  // #ifndef H5
  // 小程序/App端：保存图片到相册
  uni.showLoading({ title: '保存中...' })
  uni.downloadFile({
    url: imageUrl,
    success: (res) => {
      if (res.statusCode === 200) {
        uni.saveImageToPhotosAlbum({
          filePath: res.tempFilePath,
          success: () => {
            uni.hideLoading()
            uni.showToast({ title: '已保存到相册', icon: 'success' })
            closeSharePopup()
          },
          fail: (err) => {
            uni.hideLoading()
            if (err.errMsg.includes('auth deny')) {
              uni.showModal({
                title: '提示',
                content: '需要您授权保存图片到相册',
                confirmText: '去设置',
                success: (res) => {
                  if (res.confirm) {
                    uni.openSetting()
                  }
                }
              })
            } else {
              uni.showToast({ title: '保存失败', icon: 'none' })
            }
          }
        })
      }
    },
    fail: () => {
      uni.hideLoading()
      uni.showToast({ title: '下载失败', icon: 'none' })
    }
  })
  // #endif
}

// 微信小程序分享给好友
onShareAppMessage(() => {
  return {
    title: getShareTitle(),
    path: getSharePath(),
    imageUrl: getShareImageUrl()
  }
})

// 微信小程序分享到朋友圈
onShareTimeline(() => {
  return {
    title: getShareTitle(),
    query: `id=${goodsId.value}`,
    imageUrl: getShareImageUrl()
  }
})

const fetchGoodsDetail = () => {
  if (!goodsId.value) return
  loading.value = true
  getPublicGoodsDetail(goodsId.value, {
    onSuccess: (res) => {
      goods.value = res
      loading.value = false
      // 获取卖家评分
      fetchSellerScore()
    },
    onError: () => {
      loading.value = false
    }
  })
}

const fetchAuthStatus = () => {
  const token = uni.getStorageSync('token')
  if (!token) return
  getAuthStatus({
    showDefaultMsg: false,
    onSuccess: (res) => {
      userAuthStatus.value = res.authStatus || 0
    }
  })
}

const handleContact = () => {
  if (!goods.value) return
  
  const token = uni.getStorageSync('token')
  if (!token) {
    uni.showToast({ title: '请先登录', icon: 'none' })
    setTimeout(() => {
      uni.navigateTo({ url: '/pages/auth/login' })
    }, 1500)
    return
  }
  
  if (userAuthStatus.value !== 2) {
    uni.showModal({
      title: '提示',
      content: '请先完成校园认证后才能联系卖家',
      confirmText: '去认证',
      confirmColor: '#FF6B35',
      success: (res) => {
        if (res.confirm) {
          uni.navigateTo({ url: '/pages/profile/auth' })
        }
      }
    })
    return
  }
  
  if (goods.value.userId === currentUserId.value) {
    uni.showToast({ title: '不能与自己聊天', icon: 'none' })
    return
  }
  
  createOrGetSession({
    targetUserId: goods.value.userId,
    goodsId: goodsId.value
  }, {
    onSuccess: (res) => {
      uni.navigateTo({
        url: `/pages/chat/detail?sessionId=${res.id}&targetUserId=${goods.value.userId}&targetUsername=${goods.value.username}`
      })
    },
    onError: () => {
      uni.showToast({ title: '创建会话失败', icon: 'none' })
    }
  })
}

const handleBuy = () => {
  if (!canBuy.value) return
  
  const token = uni.getStorageSync('token')
  if (!token) {
    uni.showToast({ title: '请先登录', icon: 'none' })
    setTimeout(() => {
      uni.navigateTo({ url: '/pages/auth/login' })
    }, 1500)
    return
  }
  
  uni.navigateTo({
    url: `/pages/order/confirm?id=${goodsId.value}`
  })
}

onLoad((options) => {
  goodsId.value = options.id || ''
  fetchGoodsDetail()
  fetchAuthStatus()
})

// 获取卖家评分
const fetchSellerScore = () => {
  if (!goods.value || !goods.value.userId) return
  getSellerScore(goods.value.userId, {
    showDefaultMsg: false,
    onSuccess: (res) => {
      sellerScore.value = res
      if (res && res.reviewCount > 0) {
        fetchSellerReviews()
      }
    }
  })
}

// 获取卖家评价列表
const fetchSellerReviews = () => {
  if (!goods.value || !goods.value.userId) return
  getSellerReviews(goods.value.userId, { current: 1, size: 5 }, {
    showDefaultMsg: false,
    onSuccess: (res) => {
      reviewList.value = res.records || []
    }
  })
}

// 查看全部评价
const showAllReviews = () => {
  if (!goods.value || !sellerScore.value || sellerScore.value.reviewCount === 0) return
  uni.navigateTo({
    url: `/pages/seller/reviews?sellerId=${goods.value.userId}&sellerName=${encodeURIComponent(goods.value.username)}`
  })
}
</script>

<style lang="scss" scoped>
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

.page-container {
  min-height: 100vh;
  background: $bg-page;
}

.navbar-share {
  padding: 8rpx;
}

// 页面滚动区域
.page-scroll {
  height: 100vh;
}

// 轮播图
.swiper-section {
  position: relative;
}

.goods-swiper {
  width: 100%;
  height: 750rpx;
}

.swiper-image {
  width: 100%;
  height: 100%;
}

.no-image {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: $bg-page;
  gap: 16rpx;
  
  text {
    font-size: 28rpx;
    color: $text-placeholder;
  }
}

.swiper-indicator {
  position: absolute;
  right: 24rpx;
  bottom: 24rpx;
  padding: 8rpx 20rpx;
  background: rgba(0, 0, 0, 0.5);
  border-radius: 20rpx;
  
  text {
    font-size: 24rpx;
    color: #fff;
  }
}

// 价格区域
.price-section {
  background: $bg-card;
  padding: 28rpx 32rpx;
  margin-bottom: 20rpx;
}

.price-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16rpx;
}

.price-main {
  display: flex;
  align-items: baseline;
}

.price-symbol {
  font-size: 32rpx;
  color: $primary-color;
  font-weight: 600;
}

.price-value {
  font-size: 56rpx;
  color: $primary-color;
  font-weight: 700;
  font-family: 'DIN', 'Helvetica Neue', sans-serif;
}

.view-count {
  display: flex;
  align-items: center;
  gap: 8rpx;
  
  text {
    font-size: 24rpx;
    color: $text-placeholder;
  }
}

.goods-title {
  display: block;
  font-size: 34rpx;
  font-weight: 500;
  color: $text-primary;
  line-height: 1.5;
  margin-bottom: 16rpx;
}

.tags-row {
  display: flex;
  gap: 12rpx;
}

.tag {
  padding: 6rpx 16rpx;
  border-radius: 8rpx;
  font-size: 24rpx;
  
  &.category {
    background: rgba($info-color, 0.1);
    color: $info-color;
  }
  
  &.top {
    background: rgba($primary-color, 0.1);
    color: $primary-color;
  }
}

// 卖家信息
.seller-section {
  padding: 0 32rpx;
  margin-bottom: 20rpx;
}

.seller-card {
  display: flex;
  align-items: center;
  background: $bg-card;
  padding: 24rpx;
  border-radius: 16rpx;
  box-shadow: $shadow-sm;
}

.seller-avatar {
  width: 96rpx;
  height: 96rpx;
  background: rgba($primary-color, 0.1);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20rpx;
}

.seller-info {
  flex: 1;
}

.seller-name-row {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-bottom: 8rpx;
}

.seller-name {
  font-size: 30rpx;
  font-weight: 500;
  color: $text-primary;
}

.verified-tag {
  display: flex;
  align-items: center;
  gap: 4rpx;
  
  text {
    font-size: 22rpx;
    color: $success-color;
  }
}

.seller-college {
  font-size: 26rpx;
  color: $text-secondary;
}

.contact-btn {
  width: 80rpx;
  height: 80rpx;
  background: $info-color;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  
  &:active {
    opacity: 0.9;
  }
}

// 详情区域
.detail-section {
  background: $bg-card;
  padding: 28rpx 32rpx;
  margin-bottom: 20rpx;
}

.section-header {
  margin-bottom: 20rpx;
}

.section-title {
  font-size: 30rpx;
  font-weight: 600;
  color: $text-primary;
}

.detail-list {
  background: $bg-page;
  border-radius: 12rpx;
  padding: 8rpx 24rpx;
}

.detail-item {
  display: flex;
  align-items: center;
  padding: 20rpx 0;
  border-bottom: 1rpx solid $border-color;
  
  &:last-child {
    border-bottom: none;
  }
}

.detail-label {
  width: 160rpx;
  font-size: 28rpx;
  color: $text-secondary;
}

.detail-value {
  flex: 1;
  font-size: 28rpx;
  color: $text-primary;
}

// 描述区域
.desc-section {
  background: $bg-card;
  padding: 28rpx 32rpx;
  margin-bottom: 20rpx;
}

.desc-content {
  font-size: 28rpx;
  color: $text-secondary;
  line-height: 1.8;
  white-space: pre-wrap;
}

// 卖家评价区域
.review-section {
  background: $bg-card;
  padding: 28rpx 32rpx;
  margin-bottom: 20rpx;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20rpx;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.score-badge {
  display: flex;
  align-items: center;
  gap: 4rpx;
}

.score-value {
  font-size: 28rpx;
  font-weight: 600;
  color: $primary-color;
  font-family: 'DIN', 'Helvetica Neue', sans-serif;
}

.review-count {
  font-size: 24rpx;
  color: $text-secondary;
}

// 评分概览
.score-overview {
  display: flex;
  justify-content: space-around;
  background: $bg-page;
  border-radius: 12rpx;
  padding: 24rpx 16rpx;
  margin-bottom: 24rpx;
}

.score-overview .score-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8rpx;
}

.score-overview .score-label {
  font-size: 24rpx;
  color: $text-secondary;
}

.score-overview .score-num {
  font-size: 36rpx;
  font-weight: 700;
  color: $primary-color;
  font-family: 'DIN', 'Helvetica Neue', sans-serif;
}

// 评价列表预览
.review-preview {
  margin-bottom: 16rpx;
}

.review-item {
  padding: 20rpx 0;
  border-bottom: 1rpx solid $border-color;
  
  &:last-child {
    border-bottom: none;
  }
}

.review-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12rpx;
}

.buyer-name {
  font-size: 26rpx;
  color: $text-primary;
  font-weight: 500;
}

.review-stars {
  display: flex;
  gap: 2rpx;
}

.review-item .review-content {
  font-size: 26rpx;
  color: $text-secondary;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  
  &.empty {
    color: $text-placeholder;
    font-style: italic;
  }
}

// 查看更多
.view-more {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  padding: 20rpx 0;
  
  text {
    font-size: 26rpx;
    color: $primary-color;
  }
}

// 暂无评价
.no-review {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 40rpx 0;
  gap: 16rpx;
  
  text {
    font-size: 26rpx;
    color: $text-placeholder;
  }
}

// 底部占位
.bottom-placeholder {
  height: 160rpx;
}

// 加载状态
.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding-top: 300rpx;
  gap: 20rpx;
  
  text {
    font-size: 28rpx;
    color: $text-placeholder;
  }
}

// 空状态
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding-top: 300rpx;
}

.empty-text {
  margin-top: 24rpx;
  font-size: 30rpx;
  color: $text-secondary;
}

.empty-btn {
  margin-top: 40rpx;
  padding: 20rpx 60rpx;
  background: $primary-color;
  border-radius: 40rpx;
  font-size: 28rpx;
  color: #fff;
  
  &:active {
    opacity: 0.9;
  }
}

// 底部操作栏
.bottom-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 100rpx;
  padding: 0 32rpx;
  padding-bottom: env(safe-area-inset-bottom);
  background: $bg-card;
  box-shadow: 0 -4rpx 16rpx rgba(0, 0, 0, 0.06);
}

.bar-left {
  display: flex;
  gap: 40rpx;
}

.bar-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4rpx;
  
  text {
    font-size: 22rpx;
    color: $text-secondary;
  }
  
  &:active {
    opacity: 0.8;
  }
}

.bar-right {
  flex: 1;
  display: flex;
  justify-content: flex-end;
}

.buy-btn {
  padding: 0 60rpx;
  height: 80rpx;
  background: $primary-color;
  border-radius: 40rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  
  text {
    font-size: 30rpx;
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

// 分享弹窗
.share-popup {
  background: $bg-card;
  padding-bottom: env(safe-area-inset-bottom);
}

.share-header {
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  padding: 32rpx;
  border-bottom: 1rpx solid $border-color;
}

.share-title {
  font-size: 32rpx;
  font-weight: 500;
  color: $text-primary;
}

.share-close {
  position: absolute;
  right: 32rpx;
  top: 50%;
  transform: translateY(-50%);
  padding: 10rpx;
}

.share-content {
  display: flex;
  justify-content: center;
  gap: 80rpx;
  padding: 48rpx 32rpx;
}

.share-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16rpx;
  
  &:active {
    opacity: 0.8;
  }
}

.share-icon {
  width: 100rpx;
  height: 100rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  
  &.copy-link {
    background: $info-color;
  }
  
  &.save-poster {
    background: $success-color;
  }
}

.share-text {
  font-size: 26rpx;
  color: $text-secondary;
}

.share-cancel {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100rpx;
  border-top: 1rpx solid $border-color;
  
  text {
    font-size: 30rpx;
    color: $text-secondary;
  }
  
  &:active {
    background: $bg-page;
  }
}
</style>
