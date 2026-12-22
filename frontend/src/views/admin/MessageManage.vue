<template>
  <div>
    <div class="card">
      <div class="card-header">
        <div class="card-title"> 留言管理</div>
      </div>

      <div v-if="loading" class="loading">加载中...</div>
      <div v-else-if="messages.length === 0" class="empty">
        <div class="empty-text">暂无留言</div>
      </div>

      <div v-else class="table-wrap">
        <table class="table">
          <thead>
            <tr>
              <th>ID</th>
              <th>书籍</th>
              <th>留言用户</th>
              <th>留言内容</th>
              <th>留言时间</th>
              <th>回复内容</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="m in messages" :key="m.message_id">
              <td>{{ m.message_id }}</td>
              <td>{{ m.book_title }}</td>
              <td>{{ m.user_name }}</td>
              <td style="max-width:200px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap" :title="m.content">{{ m.content }}</td>
              <td>{{ m.create_time }}</td>
              <td>{{ m.reply_content || '未回复' }}</td>
              <td>
                <button class="btn btn-danger btn-sm" @click="handleDelete(m)">删除</button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <div class="pagination" v-if="total > perPage">
        <button :disabled="page <= 1" @click="page--; loadMessages()">上一页</button>
        <button v-for="p in totalPages" :key="p" :class="{active: p === page}" @click="page = p; loadMessages()">{{ p }}</button>
        <button :disabled="page >= totalPages" @click="page++; loadMessages()">下一页</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, inject } from 'vue'
import { getAdminMessages, adminDeleteMessage } from '../../api/message'

const toast = inject('toast')

const messages = ref([])
const loading = ref(false)
const page = ref(1)
const perPage = 20
const total = ref(0)
const totalPages = computed(() => Math.ceil(total.value / perPage))

async function loadMessages() {
  loading.value = true
  try {
    const res = await getAdminMessages({ page: page.value, per_page: perPage })
    messages.value = res.data.list
    total.value = res.data.total
  } catch (e) { /* ignore */ }
  finally { loading.value = false }
}

async function handleDelete(m) {
  if (!confirm(`确定删除该留言吗？`)) return
  try {
    await adminDeleteMessage(m.message_id)
    toast('删除成功', 'success')
    loadMessages()
  } catch (e) { toast(e.msg || '删除失败', 'error') }
}

onMounted(loadMessages)
</script>
