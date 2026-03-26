<template>
  <div class="auth-container">
    <!-- 背景装饰 -->
    <div class="decoration-circle circle-1"></div>
    <div class="decoration-circle circle-2"></div>
    <div class="decoration-circle circle-3"></div>

    <div class="auth-card">
      <!-- Logo区域 -->
      <div class="auth-header">
        <div class="logo-container">
          <img src="@/assets/logo.png" alt="校园集市" class="logo-image" />
        </div>
        <div class="auth-title-section">
          <h1 class="system-title">校园二手集市</h1>
          <p class="system-subtitle">管理员登录系统</p>
        </div>
      </div>

      <!-- 登录表单 -->
      <a-form
          :model="formState"
          :rules="rules"
          class="auth-form"
          @finish="handleLogin"
      >
        <!-- 用户名输入框 -->
        <a-form-item name="username" class="form-item-custom">
          <div class="input-wrapper">
            <UserOutlined class="input-icon" />
            <a-input
                v-model:value="formState.username"
                placeholder="请输入管理员账号"
                size="large"
                class="custom-input"
                :bordered="false"
            />
          </div>
        </a-form-item>

        <!-- 密码输入框 -->
        <a-form-item name="password" class="form-item-custom">
          <div class="input-wrapper">
            <LockOutlined class="input-icon" />
            <a-input-password
                v-model:value="formState.password"
                placeholder="请输入管理员密码"
                size="large"
                class="custom-input password-input"
                :bordered="false"
            />
          </div>
        </a-form-item>

        <!-- 登录按钮 -->
        <a-form-item class="submit-item">
          <a-button
              type="primary"
              html-type="submit"
              :loading="loading"
              class="auth-submit-btn"
              size="large"
          >
            <template #icon>
              <LoginOutlined />
            </template>
            管理员登录
          </a-button>
        </a-form-item>

        <!-- 登录提示 -->
        <div class="login-tips">
          <InfoCircleOutlined class="tips-icon" />
          <span>仅限管理员账号登录，普通用户请使用小程序</span>
        </div>
      </a-form>

      <!-- 版权信息 -->
      <div class="copyright">
        <p>© 2026 校园二手集市 管理员系统</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import {
  UserOutlined,
  LockOutlined,
  LoginOutlined,
  InfoCircleOutlined
} from '@ant-design/icons-vue'
import { message } from 'ant-design-vue'
import { login } from '@/api/UserApi'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)

const formState = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [
    { required: true, message: '请输入管理员账号', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ]
}

function handleLogin() {
  loading.value = true
  login(formState, {
    onSuccess: (res) => {
      loading.value = false
      // 普通用户提示前往小程序
      if (res.userType !== 'ADMIN') {
        message.warning('此账号为普通用户，请前往小程序操作')
        return
      }
      userStore.setLoginInfo(res)
      message.success('管理员登录成功')
      router.push('/admin')
    },
    onError: () => {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.auth-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #FF6B35 0%, #FF8E53 100%);
  padding: 20px;
  position: relative;
  overflow: hidden;
}

/* 背景装饰圆圈 */
.decoration-circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
}

.circle-1 {
  width: 300px;
  height: 300px;
  top: -100px;
  left: -100px;
}

.circle-2 {
  width: 200px;
  height: 200px;
  bottom: -50px;
  right: -50px;
  background: rgba(255, 255, 255, 0.08);
}

.circle-3 {
  width: 150px;
  height: 150px;
  top: 50%;
  right: -75px;
  background: rgba(255, 255, 255, 0.05);
}

/* 卡片样式 */
.auth-card {
  background: white;
  border-radius: 24px;
  padding: 48px 40px;
  width: 100%;
  max-width: 420px;
  box-shadow: 0 20px 60px rgba(255, 107, 53, 0.15);
  position: relative;
  z-index: 1;
  animation: fadeInUp 0.6s ease-out;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* Logo和标题区域 */
.auth-header {
  text-align: center;
  margin-bottom: 40px;
}

.logo-container {
  width: 80px;
  height: 80px;
  margin: 0 auto 20px;
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 10px 30px rgba(255, 107, 53, 0.3);
}

.logo-image {
  width: 50px;
  height: 50px;
  object-fit: contain;
}

.system-title {
  font-size: 28px;
  font-weight: 600;
  color: #333;
  margin: 0 0 8px 0;
  background: linear-gradient(135deg, #FF6B35 0%, #FF8E53 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.system-subtitle {
  font-size: 15px;
  color: #666;
  margin: 0;
  opacity: 0.8;
}

/* 表单样式 */
.auth-form {
  margin-bottom: 32px;
}

.form-item-custom {
  margin-bottom: 24px;
}

.input-wrapper {
  position: relative;
  border: 2px solid #f0f0f0;
  border-radius: 12px;
  padding: 12px 16px;
  transition: all 0.3s ease;
  background: #fafafa;
}

.input-wrapper:hover {
  border-color: #FF8E53;
  background: white;
}

.input-wrapper:focus-within {
  border-color: #FF6B35;
  box-shadow: 0 0 0 2px rgba(255, 107, 53, 0.1);
  background: white;
}

.input-icon {
  position: absolute;
  left: 16px;
  top: 50%;
  transform: translateY(-50%);
  color: #999;
  z-index: 1;
}

.custom-input {
  padding-left: 32px;
  background: transparent;
  border: none !important;
  box-shadow: none !important;
}

.custom-input :deep(.ant-input),
.custom-input :deep(.ant-input-password) {
  background: transparent;
  border: none !important;
  box-shadow: none !important;
}

.custom-input :deep(.ant-input-affix-wrapper) {
  background: transparent;
  border: none !important;
  box-shadow: none !important;
}

.password-input :deep(.ant-input-suffix) {
  color: #999;
}

/* 提交按钮 */
.submit-item {
  margin-bottom: 24px;
}

.auth-submit-btn {
  width: 100%;
  height: 48px;
  border-radius: 12px;
  font-weight: 500;
  font-size: 16px;
  background: linear-gradient(135deg, #FF6B35 0%, #FF8E53 100%);
  border: none;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(255, 107, 53, 0.3);
}

.auth-submit-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(255, 107, 53, 0.4);
}

.auth-submit-btn:active {
  transform: translateY(0);
}

.auth-submit-btn :deep(.ant-btn-loading-icon) {
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 登录提示 */
.login-tips {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 12px 16px;
  background: rgba(255, 107, 53, 0.08);
  border-radius: 8px;
  border: 1px solid rgba(255, 107, 53, 0.2);
  margin-bottom: 8px;
}

.tips-icon {
  color: #FF6B35;
  font-size: 14px;
}

.login-tips span {
  font-size: 13px;
  color: #666;
}

/* 版权信息 */
.copyright {
  text-align: center;
  padding-top: 24px;
  border-top: 1px solid #f0f0f0;
  color: #999;
  font-size: 13px;
}

.copyright p {
  margin: 4px 0;
}

.version {
  font-size: 12px;
  opacity: 0.7;
}

/* 响应式设计 */
@media (max-width: 480px) {
  .auth-container {
    padding: 16px;
  }

  .auth-card {
    padding: 36px 24px;
    border-radius: 20px;
  }

  .logo-container {
    width: 70px;
    height: 70px;
    border-radius: 18px;
  }

  .logo-image {
    width: 45px;
    height: 45px;
  }

  .system-title {
    font-size: 24px;
  }

  .system-subtitle {
    font-size: 14px;
  }
}

/* 输入框动画效果 */
:deep(.ant-input),
:deep(.ant-input-password) {
  transition: all 0.3s ease;
}

:deep(.ant-input):focus,
:deep(.ant-input-password):focus {
  border-color: transparent !important;
  box-shadow: none !important;
}

/* 去除Ant Design默认样式干扰 */
:deep(.ant-form-item-explain-error) {
  font-size: 12px;
  margin-top: 4px;
  margin-left: 8px;
}

:deep(.ant-form-item-has-error) .input-wrapper {
  border-color: #ff4d4f;
}

:deep(.ant-form-item-has-error) .input-wrapper:hover {
  border-color: #ff4d4f;
}

:deep(.ant-form-item-has-error) .input-wrapper:focus-within {
  border-color: #ff4d4f;
  box-shadow: 0 0 0 2px rgba(255, 77, 79, 0.1);
}
</style>
