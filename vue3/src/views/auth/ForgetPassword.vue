<template>
  <div class="auth-container">
    <div class="auth-card">
      <div class="auth-logo">
        <div class="auth-logo-icon">
          <ShopOutlined />
        </div>
      </div>
      
      <h2 class="auth-title">找回密码</h2>
      <p class="auth-subtitle">输入邮箱，我们将发送重置链接</p>

      <!-- 步骤一：输入邮箱 -->
      <template v-if="step === 1">
        <a-form
          :model="formState"
          :rules="emailRules"
          class="auth-form"
          @finish="handleSendCode"
        >
          <a-form-item name="email">
            <a-input
              v-model:value="formState.email"
              placeholder="请输入注册邮箱"
              size="large"
            >
              <template #prefix>
                <MailOutlined class="input-icon" />
              </template>
            </a-input>
          </a-form-item>

          <a-form-item>
            <a-button
              type="primary"
              html-type="submit"
              :loading="loading"
              class="auth-submit-btn"
            >
              发送验证码
            </a-button>
          </a-form-item>
        </a-form>
      </template>

      <!-- 步骤二：输入验证码和新密码 -->
      <template v-if="step === 2">
        <a-form
          :model="formState"
          :rules="resetRules"
          class="auth-form"
          @finish="handleResetPassword"
        >
          <a-form-item name="code">
            <a-input
              v-model:value="formState.code"
              placeholder="请输入验证码"
              size="large"
            >
              <template #prefix>
                <SafetyOutlined class="input-icon" />
              </template>
              <template #suffix>
                <a-button 
                  type="link" 
                  :disabled="countdown > 0"
                  @click="handleSendCode"
                >
                  {{ countdown > 0 ? `${countdown}s后重发` : '重新发送' }}
                </a-button>
              </template>
            </a-input>
          </a-form-item>

          <a-form-item name="newPassword">
            <a-input-password
              v-model:value="formState.newPassword"
              placeholder="请输入新密码"
              size="large"
            >
              <template #prefix>
                <LockOutlined class="input-icon" />
              </template>
            </a-input-password>
          </a-form-item>

          <a-form-item name="confirmPassword">
            <a-input-password
              v-model:value="formState.confirmPassword"
              placeholder="请确认新密码"
              size="large"
            >
              <template #prefix>
                <LockOutlined class="input-icon" />
              </template>
            </a-input-password>
          </a-form-item>

          <a-form-item>
            <a-button
              type="primary"
              html-type="submit"
              :loading="loading"
              class="auth-submit-btn"
            >
              重置密码
            </a-button>
          </a-form-item>
        </a-form>
      </template>

      <div class="auth-links">
        <router-link to="/login">返回登录</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { MailOutlined, LockOutlined, SafetyOutlined, ShopOutlined } from '@ant-design/icons-vue'
import { message } from 'ant-design-vue'
import { sendResetCode, resetPassword } from '@/api/UserApi'

const router = useRouter()
const loading = ref(false)
const step = ref(1)
const countdown = ref(0)
let timer = null

const formState = reactive({
  email: '',
  code: '',
  newPassword: '',
  confirmPassword: ''
})

const emailRules = {
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
}

const validateConfirmPassword = async (rule, value) => {
  if (value && value !== formState.newPassword) {
    return Promise.reject('两次输入的密码不一致')
  }
  return Promise.resolve()
}

const resetRules = {
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { len: 6, message: '验证码为6位数字', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

function startCountdown() {
  countdown.value = 60
  timer = setInterval(() => {
    countdown.value--
    if (countdown.value <= 0) {
      clearInterval(timer)
    }
  }, 1000)
}

function handleSendCode() {
  if (!formState.email) {
    message.warning('请输入邮箱')
    return
  }
  
  loading.value = true
  sendResetCode({ email: formState.email }, {
    onSuccess: () => {
      loading.value = false
      message.success('验证码已发送')
      step.value = 2
      startCountdown()
    },
    onError: () => {
      loading.value = false
    }
  })
}

function handleResetPassword() {
  loading.value = true
  resetPassword({
    email: formState.email,
    code: formState.code,
    newPassword: formState.newPassword
  }, {
    onSuccess: () => {
      loading.value = false
      message.success('密码重置成功，请登录')
      router.push('/login')
    },
    onError: () => {
      loading.value = false
    }
  })
}

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped>
.input-icon {
  color: var(--color-text-placeholder);
}
</style>
