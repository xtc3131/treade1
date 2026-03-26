<template>
  <a-layout class="backend-layout">
    <a-layout-sider
      v-model:collapsed="collapsed"
      :width="220"
      :collapsed-width="64"
      collapsible
      class="sider"
      theme="light"
    >
      <div class="sider-logo">
        <div class="logo-container">
          <img src="@/assets/logo.png" alt="校园集市" class="logo-image" />
        </div>
        <span v-if="!collapsed" class="logo-text">二手交易后台</span>
      </div>

      <a-menu
        v-model:selectedKeys="selectedKeys"
        v-model:openKeys="openKeys"
        mode="inline"
        class="sider-menu"
        @click="handleMenuClick"
      >
        <a-menu-item key="dashboard">
          <template #icon><DashboardOutlined /></template>
          <span>控制台</span>
        </a-menu-item>

        <a-sub-menu key="user-manage">
          <template #icon><UserOutlined /></template>
          <template #title>用户管理</template>
          <a-menu-item key="user-list">用户列表</a-menu-item>
          <a-menu-item key="auth-list">认证审核</a-menu-item>
        </a-sub-menu>

        <a-menu-item key="category-list">
          <template #icon><AppstoreOutlined /></template>
          <span>分类管理</span>
        </a-menu-item>

        <a-sub-menu key="goods-manage">
          <template #icon><ShoppingOutlined /></template>
          <template #title>物品管理</template>
          <a-menu-item key="goods-audit">物品审核</a-menu-item>
          <a-menu-item key="goods-list">物品列表</a-menu-item>
        </a-sub-menu>

        <a-menu-item key="order-list">
          <template #icon><ShoppingCartOutlined /></template>
          <span>订单管理</span>
        </a-menu-item>

        <a-menu-item key="review-list">
          <template #icon><StarOutlined /></template>
          <span>评价管理</span>
        </a-menu-item>

        <a-menu-item key="feedback-list">
          <template #icon><MessageOutlined /></template>
          <span>反馈管理</span>
        </a-menu-item>

        <a-menu-item key="notice-list">
          <template #icon><NotificationOutlined /></template>
          <span>公告管理</span>
        </a-menu-item>

        <a-menu-item key="sensitive-word-list">
          <template #icon><StopOutlined /></template>
          <span>敏感词管理</span>
        </a-menu-item>

        <a-menu-item key="config-list">
          <template #icon><ToolOutlined /></template>
          <span>系统配置</span>
        </a-menu-item>
      </a-menu>
    </a-layout-sider>

    <a-layout class="main-layout">
      <a-layout-header class="header">
        <div class="header-left">
          <a-breadcrumb class="breadcrumb">
            <a-breadcrumb-item><HomeOutlined /></a-breadcrumb-item>
            <a-breadcrumb-item>{{ pageTitle }}</a-breadcrumb-item>
          </a-breadcrumb>
        </div>

        <div class="header-right">
          <a-dropdown placement="bottomRight">
            <div class="user-info">
              <a-avatar :size="32" :style="{ background: 'var(--color-primary)' }">
                {{ username?.charAt(0)?.toUpperCase() }}
              </a-avatar>
              <span class="username">{{ username }}</span>
              <DownOutlined class="dropdown-icon" />
            </div>
            <template #overlay>
              <a-menu>
                <a-menu-item @click="handleLogout">
                  <LogoutOutlined />
                  <span style="margin-left: 8px;">退出登录</span>
                </a-menu-item>
              </a-menu>
            </template>
          </a-dropdown>
        </div>
      </a-layout-header>

      <a-layout-content class="content">
        <div class="content-wrapper">
          <router-view />
        </div>
      </a-layout-content>
    </a-layout>
  </a-layout>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { message } from 'ant-design-vue'
import {
  DashboardOutlined, UserOutlined, AppstoreOutlined, ShoppingOutlined,
  ShoppingCartOutlined, StarOutlined, MessageOutlined, NotificationOutlined,
  StopOutlined, ToolOutlined, SettingOutlined, HomeOutlined,
  DownOutlined, LogoutOutlined
} from '@ant-design/icons-vue'
import { useUserStore } from '@/store/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const collapsed = ref(false)
const selectedKeys = ref(['dashboard'])
const openKeys = ref([])

const username = computed(() => userStore.userInfo?.username || '管理员')

const pageTitleMap = {
  'dashboard': '控制台', 'user-list': '用户列表', 'auth-list': '认证审核',
  'category-list': '分类管理', 'goods-audit': '物品审核', 'goods-list': '物品列表',
  'order-list': '订单管理', 'review-list': '评价管理', 'feedback-list': '反馈管理',
  'notice-list': '公告管理', 'sensitive-word-list': '敏感词管理', 'config-list': '系统配置'
}

const pageTitle = computed(() => pageTitleMap[selectedKeys.value[0]] || '管理后台')

const routeMap = {
  'dashboard': '/admin', 'user-list': '/admin/user', 'auth-list': '/admin/auth',
  'category-list': '/admin/category', 'goods-audit': '/admin/goods/audit',
  'goods-list': '/admin/goods', 'order-list': '/admin/order', 'review-list': '/admin/review',
  'feedback-list': '/admin/feedback', 'notice-list': '/admin/notice',
  'sensitive-word-list': '/admin/sensitive-word', 'config-list': '/admin/config'
}

watch(() => route.path, (path) => {
  if (path.includes('/admin/user')) { selectedKeys.value = ['user-list']; openKeys.value = ['user-manage'] }
  else if (path.includes('/admin/auth')) { selectedKeys.value = ['auth-list']; openKeys.value = ['user-manage'] }
  else if (path.includes('/admin/category')) { selectedKeys.value = ['category-list'] }
  else if (path.includes('/admin/goods/audit')) { selectedKeys.value = ['goods-audit']; openKeys.value = ['goods-manage'] }
  else if (path.includes('/admin/goods')) { selectedKeys.value = ['goods-list']; openKeys.value = ['goods-manage'] }
  else if (path.includes('/admin/order')) { selectedKeys.value = ['order-list'] }
  else if (path.includes('/admin/review')) { selectedKeys.value = ['review-list'] }
  else if (path.includes('/admin/feedback')) { selectedKeys.value = ['feedback-list'] }
  else if (path.includes('/admin/notice')) { selectedKeys.value = ['notice-list'] }
  else if (path.includes('/admin/sensitive-word')) { selectedKeys.value = ['sensitive-word-list'] }
  else if (path.includes('/admin/config')) { selectedKeys.value = ['config-list'] }
  else { selectedKeys.value = ['dashboard'] }
}, { immediate: true })

function handleMenuClick({ key }) { if (routeMap[key]) router.push(routeMap[key]) }
function handleLogout() { userStore.logout(); message.success('已退出登录'); router.push('/login') }
</script>


<style scoped>
.backend-layout { min-height: 100vh; }

.sider {
  background: var(--color-bg-card) !important;
  box-shadow: var(--shadow-sm);
  position: fixed;
  left: 0; top: 0; bottom: 0;
  z-index: 100;
}

.logo-container {
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.logo-image {
  width: 30px;
  height: 30px;
  object-fit: contain;
}

.sider-logo {
  height: var(--header-height);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 var(--spacing-lg);
  border-bottom: 1px solid var(--color-border-light);
}

.logo-icon {
  width: 32px; height: 32px;
  background: var(--color-primary);
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 16px;
  flex-shrink: 0;
}

.logo-text {
  margin-left: var(--spacing-sm);
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-bold);
  color: var(--color-text-primary);
  white-space: nowrap;
}

.sider-menu {
  border-right: none !important;
  padding: var(--spacing-sm);
}

.sider-menu :deep(.ant-menu-item) {
  border-radius: var(--radius-md);
  margin-bottom: 4px;
}

.sider-menu :deep(.ant-menu-item-selected) {
  background: var(--color-primary-bg) !important;
  color: var(--color-primary);
}

.sider-menu :deep(.ant-menu-item-selected)::after { display: none; }

.sider-menu :deep(.ant-menu-submenu-title) { border-radius: var(--radius-md); }

.main-layout {
  margin-left: 220px;
  transition: margin-left 0.2s;
}

.sider.ant-layout-sider-collapsed + .main-layout { margin-left: 64px; }

.header {
  height: var(--header-height);
  background: var(--color-bg-card);
  padding: 0 var(--spacing-xl);
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: var(--shadow-xs);
  position: sticky;
  top: 0;
  z-index: 99;
}

.header-left { display: flex; align-items: center; }
.breadcrumb { font-size: var(--font-size-md); }
.header-right { display: flex; align-items: center; gap: var(--spacing-md); }
.header-btn { color: var(--color-text-secondary); }
.header-btn:hover { color: var(--color-primary); }

.user-info {
  display: flex;
  align-items: center;
  padding: var(--spacing-xs) var(--spacing-sm);
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: background var(--transition-fast);
}

.user-info:hover { background: var(--color-bg-hover); }

.username {
  margin-left: var(--spacing-sm);
  color: var(--color-text-primary);
  font-weight: var(--font-weight-medium);
}

.dropdown-icon {
  margin-left: var(--spacing-xs);
  font-size: 12px;
  color: var(--color-text-secondary);
}

.content {
  background: var(--color-bg-page);
  min-height: calc(100vh - var(--header-height));
}

.content-wrapper { padding: var(--spacing-xl); }

@media (max-width: 992px) { .main-layout { margin-left: 64px; } }
</style>
