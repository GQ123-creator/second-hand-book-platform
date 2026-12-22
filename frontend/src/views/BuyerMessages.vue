<template>
  <div>
    <div class="card">
      <div class="card-header">
        <div class="card-title"> 我的留言</div>
      </div>

      <div v-if="loading" class="loading">加载中...</div>
      <div v-else-if="messages.length === 0" class="empty">
        <div class="empty-text">暂无留言记录</div>
      </div>

      <div v-else>
        <div class="message-item" v-for="m in messages" :key="m.message_id" :class="{ 'msg-has-reply': m.reply_content }">
          <div class="message-header">
            <span>
               <router-link :to="`/book/${m.book_id}`" class="book-link">{{ m.book_title }}</router-link>
            </span>
            <span class="message-time">{{ m.create_time }}</span>
          </div>
          <div class="message-content">{{ m.content }}</div>
          <div class="message-reply" v-if="m.reply_content">
            <div class="message-reply-label">
              卖家回复
              <span class="new-badge" v-if="isNewReply(m.reply_time)">新</span>
            </div>
            {{ m.reply_content }}
            <div style="font-size:12px;color:var(--text-light);margin-top:4px">{{ m.reply_time }}</div>
          </div>
          <div v-else style="margin-top:8px;font-size:13px;color:var(--text-light)">
             卖家暂未回复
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
import { ref, computed, onMounted } from 'vue'
import { getMyMessages } from '../api/message'

const messages = ref([])
const loading = ref(false)
const page = ref(1)
const perPage = 10
const total = ref(0)
const totalPages = computed(() => Math.ceil(total.value / perPage))

// 判断回复是否为新回复（24小时内）
function isNewReply(replyTime) {
  if (!replyTime) return false
  const replyDate = new Date(replyTime)
  const now = new Date()
  const diffHours = (now - replyDate) / (1000 * 60 * 60)
  return diffHours < 24
}

async function loadMessages() {
  loading.value = true
  try {
    const res = await getMyMessages({ page: page.value, per_page: perPage })
    messages.value = res.data.list
    total.value = res.data.total
  } catch (e) { /* ignore */ }
  finally { loading.value = false }
}

onMounted(loadMessages)
</script>

<style scoped>
.message-item {
  padding: 16px;
  border-bottom: 1px solid #f5f5f5;
  transition: background 0.15s;
}

.message-item:last-child {
  border-bottom: none;
}

.msg-has-reply {
  background: #f0f7ff;
  border-left: 3px solid #4f6ef7;
}

.message-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.book-link {
  color: #4f6ef7;
  text-decoration: none;
  font-weight: 500;
  font-size: 14px;
}

.book-link:hover {
  text-decoration: underline;
}

.message-time {
  font-size: 12px;
  color: #999;
}

.message-content {
  font-size: 14px;
  color: #333;
  line-height: 1.6;
  padding: 10px 14px;
  background: #f9fafb;
  border-radius: 8px;
  margin-bottom: 10px;
}

.message-reply {
  padding: 10px 14px;
  background: #fff;
  border: 1px solid #e0e7ff;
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
  display: flex;
  align-items: center;
  gap: 6px;
}

.new-badge {
  background: #e53e3e;
  color: #fff;
  font-size: 10px;
  padding: 1px 6px;
  border-radius: 8px;
  font-weight: 600;
  animation: badge-pulse 2s ease-in-out infinite;
}

@keyframes badge-pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.7; }
}
</style>
