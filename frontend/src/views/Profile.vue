<template>
  <div>
    <div class="card" style="max-width:600px">
      <div class="card-header">
        <div class="card-title">👤 个人设置</div>
      </div>

      <!-- 基本信息 -->
      <h3 style="margin-bottom:16px;font-size:16px">基本信息</h3>
      <form @submit.prevent="handleUpdateProfile">
        <div class="form-group">
          <label class="form-label">学号/工号</label>
          <input class="form-input" :value="user?.user_no" disabled />
        </div>
        <div class="form-group">
          <label class="form-label">角色</label>
          <input class="form-input" :value="user?.role === 'admin' ? '管理员' : '普通用户（买家/卖家）'" disabled />
        </div>
        <div class="form-group">
          <label class="form-label">姓名</label>
          <input class="form-input" v-model="profileForm.user_name" />
        </div>
        <div class="form-group">
          <label class="form-label">手机号</label>
          <input class="form-input" v-model="profileForm.phone" />
        </div>
        <button class="btn btn-primary" type="submit" :disabled="loading">保存修改</button>
      </form>

      <!-- 修改密码 -->
      <h3 style="margin:32px 0 16px;font-size:16px">修改密码</h3>
      <form @submit.prevent="handleChangePassword">
        <div class="form-group">
          <label class="form-label">原密码</label>
          <input class="form-input" type="password" v-model="pwdForm.old_password" />
        </div>
        <div class="form-group">
          <label class="form-label">新密码</label>
          <input class="form-input" type="password" v-model="pwdForm.new_password" placeholder="至少6位" />
        </div>
        <div class="form-group">
          <label class="form-label">确认新密码</label>
          <input class="form-input" type="password" v-model="pwdForm.confirm_password" />
        </div>
        <button class="btn btn-primary" type="submit" :disabled="loading">修改密码</button>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, inject } from 'vue'
import { getProfile, updateProfile, changePassword } from '../api/user'
import { useAuth } from '../composables/useAuth'

const { updateUser } = useAuth()
const toast = inject('toast')

const user = ref(null)
const loading = ref(false)
const profileForm = ref({ user_name: '', phone: '' })
const pwdForm = ref({ old_password: '', new_password: '', confirm_password: '' })

async function loadProfile() {
  try {
    const res = await getProfile()
    user.value = res.data
    profileForm.value = { user_name: res.data.user_name, phone: res.data.phone }
  } catch (e) { /* ignore */ }
}

async function handleUpdateProfile() {
  loading.value = true
  try {
    const res = await updateProfile(profileForm.value)
    updateUser(res.data)
    toast('修改成功', 'success')
  } catch (e) {
    toast(e.msg || '修改失败', 'error')
  } finally {
    loading.value = false
  }
}

async function handleChangePassword() {
  if (!pwdForm.value.old_password || !pwdForm.value.new_password) {
    toast('请填写完整', 'error')
    return
  }
  if (pwdForm.value.new_password.length < 6) {
    toast('新密码至少6位', 'error')
    return
  }
  if (pwdForm.value.new_password !== pwdForm.value.confirm_password) {
    toast('两次密码不一致', 'error')
    return
  }
  loading.value = true
  try {
    await changePassword({
      old_password: pwdForm.value.old_password,
      new_password: pwdForm.value.new_password
    })
    toast('密码修改成功', 'success')
    pwdForm.value = { old_password: '', new_password: '', confirm_password: '' }
  } catch (e) {
    toast(e.msg || '修改失败', 'error')
  } finally {
    loading.value = false
  }
}

onMounted(loadProfile)
</script>
