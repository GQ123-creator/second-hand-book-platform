<template>
  <div>
    <div class="card">
      <div class="card-header">
        <div class="card-title"> 消息中心</div>
        <div class="filter-tabs">
          <button :class="['tab-btn', activeTab === 'received' && 'active']" @click="activeTab = 'received'; loadMessages()">
            收到的留言
            <span v-if="sellerUnread > 0" class="tab-badge">{{ sellerUnread }}</span>
          </button>
          <button :class="['tab-btn', activeTab === 'sent' && 'active']" @click="activeTab = 'sent'; loadMessages()">
            我的留言
            <span v-if="buyerReplied > 0" class="tab-badge">{{ buyerReplied }}</span>
          </button>
        </div>
      </div>

      <div v-if="loading" class="loading">加载中...</div>

      <!-- 收到的留言（卖家视角） -->
      <template v-else-if="activeTab === 'received'">
        <div v-if="receivedMessages.length === 0" class="empty">
          <div class="empty-text">暂无收到的留言</div>
        </div>
        <div v-else>
          <div class="message-item" v-for="m in receivedMessages" :key="m.message_id" :class="{ 'msg-unread': !m.reply_content }">
            <div class="message-header">
              <span class="message-user">{{ m.user_name }}</span>
              <span class="message-time">{{ m.create_time }}</span>
            </div>
            <div class="message-book-link">
               <router-link :to="`/book/${m.book_id}`">{{ m.book_title }}</router-link>
            </div>
            <div class="message-content">{{ m.content }}</div>
            <div v-if="m.reply_content" class="message-reply">
              <div class="message-reply-label">我的回复：</div>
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
      </template>

      <!-- 我的留言（买家视角） -->
      <template v-else-if="activeTab === 'sent'">
        <div v-if="sentMessages.length === 0" class="empty">
          <div class="empty-text">暂无留言记录</div>
        </div>
        <div v-else>
          <div class="message-item" v-for="m in sentMessages" :key="m.message_id" :class="{ 'msg-has-reply': m.reply_content }">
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
      </template>

      <div class="pagination" v-if="total > perPage">
        <button :disabled="page <= 1" @click="page--; loadMessages()">上一页</button>
        <button v-for="p in totalPages" :key="p" :class="{active: p === page}" @click="page = p; loadMessages()">{{ p }}</button>
        <button :disabled="page >= totalPages" @click="page++; loadMessages()">下一页</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, inject } from 'vue'
import { getSellerAllMessages, getMyMessages, replyMessage, getUnreadCount } from '../api/message'
import { useUnreadMessages } from '../composables/useUnreadMessages'

const toast = inject('toast')
const { sellerUnread, buyerReplied, clearSellerUnread, clearBuyerReplied } = useUnreadMessages()
const activeTab = ref('received')
const receivedMessages = ref([])
const sentMessages = ref([])
const loading = ref(false)
const page = ref(1)
const perPage = 10
const total = ref(0)
const totalPages = computed(() => Math.ceil(total.value / perPage))
const replyMap = reactive({})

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
    if (activeTab.value === 'received') {
      // 卖家视角：获取收到的留言
      const res = await getSellerAllMessages({ page: page.value, per_page: perPage })
      receivedMessages.value = res.data.list
      total.value = res.data.total
    } else {
      // 买家视角：获取自己发出的留言
      const res = await getMyMessages({ page: page.value, per_page: perPage })
      sentMessages.value = res.data.list
      total.value = res.data.total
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
    sellerUnread.value = Math.max(0, sellerUnread.value - 1)
  } catch (e) {
    toast(e.msg || '回复失败', 'error')
  }
}

onMounted(() => {
  loadMessages()
  // 用户进入消息中心后，清除侧边栏的未读角标
  clearSellerUnread()
  clearBuyerReplied()
})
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

.msg-has-reply {
  background: #f0f7ff;
  border-left: 3px solid #4f6ef7;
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

.message-book-link a,
.book-link {
  color: #4f6ef7;
  text-decoration: none;
  font-weight: 500;
}

.message-book-link a:hover,
.book-link:hover {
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
