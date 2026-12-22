<template>
  <div class="login-page">
    <div class="login-box">
      <div class="login-brand">
        <div class="brand-icon">
          <svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
            <path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20" />
            <path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z" />
          </svg>
        </div>
        <h1>校园二手书</h1>
        <p>登录您的账号</p>
      </div>

      <form class="login-form" @submit.prevent="handleLogin">
        <div class="field">
          <input
            class="field-input"
            v-model="form.user_no"
            type="text"
            placeholder=" "
            id="user_no"
          />
          <label class="field-label" for="user_no">学号 / 工号</label>
        </div>

        <div class="field">
          <input
            class="field-input"
            v-model="form.password"
            type="password"
            placeholder=" "
            id="password"
          />
          <label class="field-label" for="password">密码</label>
        </div>

        <div v-if="error" class="field-error">{{ error }}</div>

        <button class="login-btn" type="submit" :disabled="loading">
          <span v-if="loading" class="spinner"></span>
          {{ loading ? '登录中' : '登 录' }}
        </button>
      </form>

      <div class="login-footer">
        还没有账号？<router-link to="/register">注册</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, inject } from 'vue'
import { useRouter } from 'vue-router'
import { login } from '../api/auth'
import { useAuth } from '../composables/useAuth'

const router = useRouter()
const { setAuth } = useAuth()
const toast = inject('toast')

const form = ref({ user_no: '', password: '' })
const error = ref('')
const loading = ref(false)

async function handleLogin() {
  error.value = ''
  if (!form.value.user_no || !form.value.password) {
    error.value = '请输入账号和密码'
    return
  }

  loading.value = true
  try {
    const res = await login(form.value)
    setAuth(res.data.token, res.data.user)
    toast('登录成功', 'success')
    // 管理员跳转到管理后台，普通用户跳转到首页
    if (res.data.user.role === 'admin') {
      router.push('/admin')
    } else {
      router.push('/')
    }
  } catch (e) {
    error.value = e.msg || '登录失败'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fafafa;
  padding: 24px;
}

.login-box {
  width: 100%;
  max-width: 380px;
}

.login-brand {
  text-align: center;
  margin-bottom: 40px;
}

.brand-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 52px;
  height: 52px;
  border-radius: 14px;
  background: #111;
  color: #fff;
  margin-bottom: 20px;
}

.login-brand h1 {
  font-size: 22px;
  font-weight: 600;
  color: #111;
  letter-spacing: -0.3px;
  margin: 0 0 6px;
}

.login-brand p {
  font-size: 14px;
  color: #999;
  margin: 0;
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

/* Floating label field */
.field {
  position: relative;
}

.field-input {
  width: 100%;
  height: 52px;
  padding: 20px 16px 6px;
  border: 1px solid #e5e5e5;
  border-radius: 10px;
  font-size: 15px;
  color: #111;
  background: #fff;
  outline: none;
  transition: border-color 0.2s;
  box-sizing: border-box;
}

.field-input:focus {
  border-color: #111;
}

.field-label {
  position: absolute;
  left: 16px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 15px;
  color: #bbb;
  pointer-events: none;
  transition: all 0.15s ease;
  background: transparent;
}

.field-input:focus + .field-label,
.field-input:not(:placeholder-shown) + .field-label {
  top: 14px;
  font-size: 11px;
  color: #999;
  transform: translateY(0);
}

.field-error {
  font-size: 13px;
  color: #e53e3e;
  padding: 0 2px;
  margin-top: -4px;
}

.login-btn {
  height: 48px;
  border: none;
  border-radius: 10px;
  background: #111;
  color: #fff;
  font-size: 15px;
  font-weight: 500;
  cursor: pointer;
  transition: background 0.2s;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin-top: 4px;
}

.login-btn:hover:not(:disabled) {
  background: #333;
}

.login-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.spinner {
  width: 16px;
  height: 16px;
  border: 2px solid rgba(255,255,255,0.3);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 0.6s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.login-footer {
  text-align: center;
  margin-top: 32px;
  font-size: 14px;
  color: #999;
}

.login-footer a {
  color: #111;
  font-weight: 500;
  text-decoration: none;
  border-bottom: 1px solid #ddd;
  padding-bottom: 1px;
  transition: border-color 0.2s;
}

.login-footer a:hover {
  border-color: #111;
}
</style>
