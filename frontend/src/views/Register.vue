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
        <h1>创建账号</h1>
        <p>注册后等待管理员审核即可使用</p>
      </div>

      <form class="login-form" @submit.prevent="handleRegister">
        <div class="field-row">
          <div class="field">
            <input class="field-input" v-model="form.user_no" type="text" placeholder=" " id="user_no" />
            <label class="field-label" for="user_no">学号 / 工号</label>
          </div>
          <div class="field">
            <input class="field-input" v-model="form.user_name" type="text" placeholder=" " id="user_name" />
            <label class="field-label" for="user_name">姓名</label>
          </div>
        </div>

        <div class="field">
          <input class="field-input" v-model="form.phone" type="tel" placeholder=" " id="phone" />
          <label class="field-label" for="phone">手机号</label>
        </div>

        <div class="field-row">
          <div class="field">
            <input class="field-input" v-model="form.password" type="password" placeholder=" " id="password" />
            <label class="field-label" for="password">密码</label>
          </div>
          <div class="field">
            <input class="field-input" v-model="form.confirmPassword" type="password" placeholder=" " id="confirm" />
            <label class="field-label" for="confirm">确认密码</label>
          </div>
        </div>

        <div v-if="error" class="field-error">{{ error }}</div>

        <button class="login-btn" type="submit" :disabled="loading">
          <span v-if="loading" class="spinner"></span>
          {{ loading ? '注册中' : '注 册' }}
        </button>
      </form>

      <div class="login-footer">
        已有账号？<router-link to="/login">登录</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, inject } from 'vue'
import { useRouter } from 'vue-router'
import { register } from '../api/auth'

const router = useRouter()
const toast = inject('toast')

const form = ref({
  user_no: '',
  user_name: '',
  phone: '',
  password: '',
  confirmPassword: ''
})
const error = ref('')
const loading = ref(false)

async function handleRegister() {
  error.value = ''
  const { user_no, user_name, phone, password, confirmPassword } = form.value

  if (!user_no || !user_name || !phone || !password) {
    error.value = '请填写所有必填项'
    return
  }

  if (!/^1[3-9]\d{9}$/.test(phone)) {
    error.value = '请输入正确的手机号'
    return
  }

  if (password.length < 6) {
    error.value = '密码长度不能少于6位'
    return
  }

  if (password !== confirmPassword) {
    error.value = '两次输入的密码不一致'
    return
  }

  loading.value = true
  try {
    await register({ user_no, user_name, phone, password })
    toast('注册成功，请等待管理员审核', 'success')
    router.push('/login')
  } catch (e) {
    error.value = e.msg || '注册失败'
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
  max-width: 420px;
}

.login-brand {
  text-align: center;
  margin-bottom: 36px;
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
  gap: 14px;
}

.field-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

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
  margin-top: -2px;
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

@media (max-width: 480px) {
  .field-row {
    grid-template-columns: 1fr;
  }
}
</style>
