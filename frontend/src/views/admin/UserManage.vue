<template>
  <div>
    <div class="card">
      <div class="card-header">
        <div class="card-title"> 用户管理</div>
      </div>

      <div class="search-bar">
        <input class="form-input" v-model="filters.keyword" placeholder="搜索学号/姓名/手机号" @keyup.enter="loadUsers" />
        <select class="form-select" v-model="filters.role" @change="loadUsers">
          <option value="">全部角色</option>
          <option value="admin">管理员</option>
          <option value="user">普通用户</option>
        </select>
        <select class="form-select" v-model="filters.status" @change="loadUsers">
          <option value="">全部状态</option>
          <option value="pending">待审核</option>
          <option value="active">正常</option>
          <option value="disabled">已禁用</option>
        </select>
        <button class="btn btn-primary" @click="loadUsers">搜索</button>
      </div>

      <div v-if="loading" class="loading">加载中...</div>
      <div v-else class="table-wrap">
        <table class="table">
          <thead>
            <tr>
              <th>ID</th>
              <th>学号/工号</th>
              <th>姓名</th>
              <th>手机号</th>
              <th>角色</th>
              <th>状态</th>
              <th>注册时间</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="u in users" :key="u.user_id">
              <td>{{ u.user_id }}</td>
              <td>{{ u.user_no }}</td>
              <td>{{ u.user_name }}</td>
              <td>{{ u.phone }}</td>
              <td><span :class="['tag', u.role === 'admin' ? 'tag-danger' : 'tag-info']">{{ u.role === 'admin' ? '管理员' : '用户' }}</span></td>
              <td><span :class="['tag', statusTag(u.status)]">{{ statusText(u.status) }}</span></td>
              <td>{{ u.create_time }}</td>
              <td>
                <div class="action-bar">
                  <button v-if="u.status === 'pending'" class="btn btn-success btn-sm" @click="handleAudit(u, 'approve')">通过</button>
                  <button v-if="u.status === 'pending'" class="btn btn-danger btn-sm" @click="handleAudit(u, 'reject')">拒绝</button>
                  <button v-if="u.role !== 'admin' && u.status !== 'pending'" class="btn btn-ghost btn-sm" @click="handleToggle(u)">
                    {{ u.status === 'active' ? '禁用' : '启用' }}
                  </button>
                  <button class="btn btn-outline btn-sm" @click="handleReset(u)">重置密码</button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <div class="pagination" v-if="total > perPage">
        <button :disabled="page <= 1" @click="page--; loadUsers()">上一页</button>
        <button v-for="p in totalPages" :key="p" :class="{active: p === page}" @click="page = p; loadUsers()">{{ p }}</button>
        <button :disabled="page >= totalPages" @click="page++; loadUsers()">下一页</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, inject } from 'vue'
import { getUserList, auditUser, toggleUser, resetPassword } from '../../api/user'

const toast = inject('toast')

const users = ref([])
const loading = ref(false)
const page = ref(1)
const perPage = 10
const total = ref(0)
const totalPages = computed(() => Math.ceil(total.value / perPage))

const filters = ref({ keyword: '', role: '', status: '' })

function statusText(s) {
  return { pending: '待审核', active: '正常', disabled: '已禁用' }[s] || s
}
function statusTag(s) {
  return { pending: 'tag-warning', active: 'tag-success', disabled: 'tag-danger' }[s] || 'tag-info'
}

async function loadUsers() {
  loading.value = true
  try {
    const params = { page: page.value, per_page: perPage, ...filters.value }
    const res = await getUserList(params)
    users.value = res.data.list
    total.value = res.data.total
  } catch (e) { /* ignore */ }
  finally { loading.value = false }
}

async function handleAudit(u, action) {
  if (!confirm(`确定${action === 'approve' ? '通过' : '拒绝'}用户 ${u.user_name} 的注册申请？`)) return
  try {
    const res = await auditUser(u.user_id, action)
    toast(res.msg, 'success')
    loadUsers()
  } catch (e) { toast(e.msg || '操作失败', 'error') }
}

async function handleToggle(u) {
  if (!confirm(`确定${u.status === 'active' ? '禁用' : '启用'}用户 ${u.user_name}？`)) return
  try {
    const res = await toggleUser(u.user_id)
    toast(res.msg, 'success')
    loadUsers()
  } catch (e) { toast(e.msg || '操作失败', 'error') }
}

async function handleReset(u) {
  if (!confirm(`确定将 ${u.user_name} 的密码重置为 123456？`)) return
  try {
    const res = await resetPassword(u.user_id)
    toast(res.msg, 'success')
  } catch (e) { toast(e.msg || '操作失败', 'error') }
}

onMounted(loadUsers)
</script>
