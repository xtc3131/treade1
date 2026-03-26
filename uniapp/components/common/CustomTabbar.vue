<template>
  <view class="custom-tabbar">
    <view 
      v-for="(item, index) in tabList" 
      :key="index"
      class="tabbar-item"
      :class="{ active: current === index }"
      @click="onChange(index)"
    >
      <view class="tabbar-icon" :class="{ 'icon-active': current === index }">
        <up-icon 
          :name="current === index ? item.activeIcon : item.icon" 
          :size="48"
          :color="current === index ? '#FF6B35' : '#999999'"
        ></up-icon>
      </view>
      <text class="tabbar-text">{{ item.text }}</text>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'

// Tabbar 配置
const tabList = ref([
  { text: '首页', icon: 'home', activeIcon: 'home-fill' },
  { text: '消息', icon: 'chat', activeIcon: 'chat-fill' },
  { text: '我的', icon: 'account', activeIcon: 'account-fill' }
])

const current = ref(0)

// 路由映射
const routes = [
  '/pages/index/index',
  '/pages/chat/list',
  '/pages/my/my'
]

/**
 * 页面加载时根据当前路径设置激活项
 */
onLoad(() => {
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  const route = currentPage.route
  
  if (route.includes('pages/index/index')) {
    current.value = 0
  } else if (route.includes('pages/chat/list')) {
    current.value = 1
  } else if (route.includes('pages/my/my')) {
    current.value = 2
  }
})

/**
 * Tabbar 切换事件
 */
const onChange = (index) => {
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  const currentRoute = '/' + currentPage.route
  const targetRoute = routes[index]
  
  // 如果当前已经在目标页面，不跳转
  if (currentRoute === targetRoute) {
    return
  }
  
  current.value = index
  
  uni.redirectTo({
    url: targetRoute,
    fail: () => {
      uni.reLaunch({ url: targetRoute })
    }
  })
}
</script>

<style lang="scss" scoped>
// 引入变量
$primary-color: #FF6B35;
$text-secondary: #999999;
$bg-card: #FFFFFF;
$shadow-md: 0 -4rpx 16rpx rgba(0, 0, 0, 0.06);

.custom-tabbar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  align-items: center;
  justify-content: space-around;
  height: 100rpx;
  background: $bg-card;
  box-shadow: $shadow-md;
  padding-bottom: env(safe-area-inset-bottom);
  z-index: 999;
}

.tabbar-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  flex: 1;
  height: 100%;
  transition: all 0.2s ease;
  
  &:active {
    .tabbar-icon {
      transform: scale(0.9);
    }
  }
  
  &.active {
    .tabbar-text {
      color: $primary-color;
      font-weight: 500;
    }
  }
}

.tabbar-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 56rpx;
  height: 56rpx;
  margin-bottom: 4rpx;
  transition: transform 0.2s ease;
  
  &.icon-active {
    animation: icon-bounce 0.3s ease;
  }
}

.tabbar-text {
  font-size: 22rpx;
  color: $text-secondary;
  transition: color 0.2s ease;
}

// 图标弹跳动画
@keyframes icon-bounce {
  0% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.15);
  }
  100% {
    transform: scale(1);
  }
}
</style>
