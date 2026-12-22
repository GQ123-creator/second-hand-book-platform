<template>
  <div>
    <div class="card">
      <div class="card-header">
        <div class="card-title"> 消息中心</div>
        <div class="filter-tabs">
          <button :class="['tab-btn', filter === 'all' && 'active']" @click="filter = 'all'; loadMessages()">全部</button>
          <button :class="['tab-btn', filter === 'pending' && 'active']" @click="filter = 'pending'; loadMessages()">
            待回复
            <span v-if="pendingCount > 0" class="tab-badge">{{ pendingCount }}</span>
          </button>
        </div>
      </div>

      <div v-if="loading" class="loading">加载中...</div>
      <div v-else-if="messages.length === 0" class="empty">
        <div class="empty-text">{{ filter === 'pending' ? '暂无待回复的留言' : '暂无留言记录' }}</div>
      </div>

      <div v-else>
        <div class="message-item" v-for="m in messages" :key="m.message_id" :class="{ 'msg-unread': !m.reply_content }">
          <div class="message-header">
            <span class="message-user">{{ m.user_name }}</span>
            <span class="message-time">{{ m.create_time }}</span>
          </div>
          <div class="message-book-link">
             <router-link :to="`/book/${m.book_id}`">{{ m.book_title }}</router-link>
          </div>
          <div class="message-content">{{ m.content }}</div>
          <div v-if="m.reply_content" class="message-reply">
            <div class="message-reply-label">已回复：</div>
            {{ m.reply_content }}
            <div v-if="m.reply_time" style="font-size:12px;color:var(--text-light);margin-top:4px">{{ m.reply_time }}</div>
          </div>
          <div v-else style="margin-top:12px">
            <textarea class="form-textarea" v-model="replyMap[m.message_id]" placeholder="输入回复内容..." rows="2"></textarea>
            <button class="btn btn-primary btn-sm" style="margin-top:8px" @click="handleReply(m)" :disabled="!replyMap[m.message_id]?.trim()">
              回复
            </button>
          </div>
        </div>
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
import { getSellerAllMessages, getSellerPendingMessages, replyMessage, getUnreadCount } from '../api/message'

const toast = inject('toast')
const messages = ref([])
const loading = ref(false)
const page = ref(1)
const perPage = 10
const total = ref(0)
const totalPages = computed(() => Math.ceil(total.value / perPage))
const pendingCount = ref(0)
const filter = ref('all')
const replyMap = {}

async function loadMessages() {
  loading.value = true
  try {
    if (filter.value === 'pending') {
      // 待回复模式：获取所有未回复留言
      const res = await getSellerPendingMessages()
      messages.value = res.data
      total.value = res.data.length
      pendingCount.value = res.data.length
    } else {
      // 全部模式：分页获取
      const res = await getSellerAllMessages({ page: page.value, per_page: perPage })
      messages.value = res.data.list
      total.value = res.data.total

      // 同时获取待回复数量
      const pendingRes = await getSellerPendingMessages()
      pendingCount.value = pendingRes.data.length
    }
  } catch (e) { /* ignore */ }
  finally { loading.value = false }
}

async function handleReply(m) {
  const content = replyMap[m.message_id]
  if (!content?.trim()) return
  try {
    await replyMessage(m.message_id, { reply_content: content.trim() })
    toast('回复成功', 'success')
    m.reply_content = content.trim()
    m.reply_time = new Date().toLocaleString()
    replyMap[m.message_id] = ''
    pendingCount.value = Math.max(0, pendingCount.value - 1)
  } catch (e) {
    toast(e.msg || '回复失败', 'error')
  }
}

onMounted(loadMessages)
</script>

<style scoped>
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.filter-tabs {
  display: flex;
  gap: 4px;
  background: #f5f6f8;
  padding: 3px;
  border-radius: 8px;
}

.tab-btn {
  padding: 5px 14px;
  border: none;
  background: none;
  border-radius: 6px;
  font-size: 13px;
  color: #666;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 4px;
  transition: all 0.15s;
}

.tab-btn:hover {
  color: #111;
}

.tab-btn.active {
  background: #fff;
  color: #111;
  font-weight: 500;
  box-shadow: 0 1px 2px rgba(0,0,0,0.06);
}

.tab-badge {
  background: #e53e3e;
  color: #fff;
  font-size: 11px;
  padding: 1px 6px;
  border-radius: 10px;
  font-weight: 600;
  min-width: 18px;
  text-align: center;
}

.message-item {
  padding: 16px;
  border-bottom: 1px solid #f5f5f5;
  transition: background 0.15s;
}

.message-item:last-child {
  border-bottom: none;
}

.msg-unread {
  background: #fffbeb;
  border-left: 3px solid #f59e0b;
}

.message-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}

.message-user {
  font-weight: 600;
  color: #111;
  font-size: 14px;
}

.message-time {
  font-size: 12px;
  color: #999;
}

.message-book-link {
  font-size: 13px;
  color: #666;
  margin-bottom: 8px;
}

.message-book-link a {
  color: #4f6ef7;
  text-decoration: none;
  font-weight: 500;
}

.message-book-link a:hover {
  text-decoration: underline;
}

.message-content {
  font-size: 14px;
  color: #333;
  line-height: 1.6;
  padding: 10px 14px;
  background: #f9fafb;
  border-radius: 8px;
}

.message-reply {
  margin-top: 10px;
  padding: 10px 14px;
  background: #f0f7ff;
  border-radius: 8px;
  font-size: 14px;
  color: #333;
  line-height: 1.6;
}

.message-reply-label {
  font-size: 12px;
  color: #4f6ef7;
  font-weight: 600;
  margin-bottom: 4px;
}
</style>
