<template>
  <div>
    <div v-if="loading" class="loading">加载中...</div>
    <div v-else-if="!book" class="empty">
      <div class="empty-text">书籍不存在</div>
    </div>
    <template v-else>
      <div class="card">
        <div class="detail-layout">
          <div class="detail-img">
            <img :src="getImageUrl(book.image_path)" :alt="book.title" @error="handleImageError($event)" />
          </div>
          <div class="detail-info">
            <h1>{{ book.title }}</h1>
            <div class="detail-meta">
              <div class="detail-meta-item">👤 卖家：{{ book.seller_name }}</div>
              <div class="detail-meta-item">📞 {{ book.seller_phone }}</div>
              <div class="detail-meta-item"> {{ book.category_name }}</div>
              <div class="detail-meta-item"> {{ book.condition }}</div>
              <div class="detail-meta-item">🕐 {{ book.publish_time }}</div>
            </div>
            <div class="detail-price-box">
              <div class="book-card-price">
                <span class="price-sale">¥{{ book.sale_price }}</span>
                <span class="price-original">原价 ¥{{ book.original_price }}</span>
              </div>
            </div>
            <div v-if="book.sold" style="margin-top:16px">
              <span class="tag" style="background:#fee2e2;color:#dc2626;font-size:14px;padding:6px 16px;border-radius:6px;font-weight:600">已售出</span>
            </div>
            <div v-else-if="canBuy" style="margin-top:16px">
              <button class="btn btn-primary btn-lg" @click="handleBuy"> 立即购买</button>
            </div>
            <div v-if="book.seller_id === currentUserId" style="margin-top:16px">
              <span class="tag tag-warning">这是您发布的书籍</span>
            </div>
          </div>
        </div>

        <div class="detail-desc" v-if="book.description">
          <h3 style="margin-bottom:12px">详细描述</h3>
          <p>{{ book.description }}</p>
        </div>
      </div>

      <!-- 留言区 -->
      <div class="card">
        <div class="card-header">
          <div class="card-title"> 留言咨询 ({{ messageTotal }})</div>
        </div>

        <!-- 发布留言 -->
        <div style="margin-bottom:20px" v-if="currentUserId && book.seller_id !== currentUserId">
          <div class="form-group">
            <textarea class="form-textarea" v-model="newMessage" placeholder="向卖家咨询书籍情况..."></textarea>
          </div>
          <button class="btn btn-primary btn-sm" @click="handleMessage" :disabled="!newMessage.trim()">发表留言</button>
        </div>

        <!-- 卖家回复 -->
        <div v-if="currentUserId === book.seller_id && showReplyBox" style="margin-bottom:16px">
          <div class="form-group">
            <textarea class="form-textarea" v-model="replyContent" placeholder="回复留言..."></textarea>
          </div>
          <button class="btn btn-primary btn-sm" @click="handleReply">回复</button>
          <button class="btn btn-ghost btn-sm" @click="showReplyBox = false; replyingTo = null">取消</button>
        </div>

        <!-- 留言列表 -->
        <div v-if="messages.length === 0" class="empty" style="padding:30px">
          <div class="empty-text">暂无留言</div>
        </div>
        <div v-else>
          <div class="message-item" v-for="m in messages" :key="m.message_id">
            <div class="message-header">
              <span class="message-user">{{ m.user_name }}</span>
              <span class="message-time">{{ m.create_time }}</span>
            </div>
            <div class="message-content">{{ m.content }}</div>
            <div class="message-reply" v-if="m.reply_content">
              <div class="message-reply-label">卖家回复：</div>
              {{ m.reply_content }}
              <div style="font-size:12px;color:var(--text-light);margin-top:4px">{{ m.reply_time }}</div>
            </div>
            <!-- 卖家回复按钮 -->
            <div v-if="currentUserId === book.seller_id && !m.reply_content" style="margin-top:8px">
              <button class="btn btn-outline btn-sm" @click="replyingTo = m.message_id; showReplyBox = true">回复</button>
            </div>
          </div>
        </div>

        <div class="pagination" v-if="messageTotal > messagePerPage">
          <button :disabled="messagePage <= 1" @click="messagePage--; loadMessages()">上一页</button>
          <button :disabled="messagePage >= messageTotalPages" @click="messagePage++; loadMessages()">下一页</button>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getBookDetail } from '../api/book'
import { getBookMessages, addMessage, replyMessage } from '../api/message'
import { createOrder } from '../api/order'
import { useAuth } from '../composables/useAuth'

const route = useRoute()
const { currentUser } = useAuth()

const book = ref(null)
const loading = ref(true)
const messages = ref([])
const messagePage = ref(1)
const messagePerPage = 10
const messageTotal = ref(0)
const newMessage = ref('')
const replyingTo = ref(null)
const replyContent = ref('')
const showReplyBox = ref(false)

const currentUserId = computed(() => currentUser.value?.user_id)
const canBuy = computed(() => {
  return currentUserId.value && book.value && book.value.seller_id !== currentUserId.value
})
const messageTotalPages = computed(() => Math.ceil(messageTotal.value / messagePerPage))

const DEFAULT_IMG = '/images/books/default.svg'

function getImageUrl(path) {
  if (!path) return DEFAULT_IMG
  return path.startsWith('/') ? path : '/' + path
}

function handleImageError(event) {
  const img = event.target
  if (img.src.endsWith(DEFAULT_IMG) || img.dataset.fallback) return
  img.dataset.fallback = '1'
  console.warn(`[图片加载失败] 原始URL=${img.src}, 回退到默认图片`)
  img.src = DEFAULT_IMG
}

async function loadBook() {
  loading.value = true
  try {
    const res = await getBookDetail(route.params.id)
    book.value = res.data
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

async function loadMessages() {
  try {
    const res = await getBookMessages(route.params.id, {
      page: messagePage.value,
      per_page: messagePerPage
    })
    messages.value = res.data.list
    messageTotal.value = res.data.total
  } catch (e) { /* ignore */ }
}

async function handleMessage() {
  if (!newMessage.value.trim()) return
  try {
    await addMessage({ book_id: Number(route.params.id), content: newMessage.value.trim() })
    newMessage.value = ''
    messagePage.value = 1
    await loadMessages()
  } catch (e) {
    alert(e.msg || '留言失败')
  }
}

async function handleReply() {
  if (!replyContent.value.trim() || !replyingTo.value) return
  try {
    await replyMessage(replyingTo.value, { reply_content: replyContent.value.trim() })
    replyContent.value = ''
    replyingTo.value = null
    showReplyBox.value = false
    await loadMessages()
  } catch (e) {
    alert(e.msg || '回复失败')
  }
}

async function handleBuy() {
  if (!confirm(`确定要购买《${book.value.title}》吗？售价 ¥${book.value.sale_price}`)) return
  try {
    await createOrder({ book_id: book.value.book_id })
    alert('下单成功！请在买家中心查看订单')
  } catch (e) {
    alert(e.msg || '下单失败')
  }
}

onMounted(() => {
  loadBook()
  loadMessages()
})
</script>
