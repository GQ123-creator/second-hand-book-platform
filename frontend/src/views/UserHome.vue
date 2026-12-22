<template>
  <div class="dashboard">
    <div class="welcome">
      <h1>欢迎回来，{{ userName }}</h1>
      <p>这是你的二手书交易书桌</p>
    </div>

    <!-- 数据概览卡片 -->
    <div class="stat-row">
      <div class="stat-card">
        <div class="stat-body">
          <div class="stat-value">{{ stats.activeOrders }}</div>
          <div class="stat-label">进行中订单</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-body">
          <div class="stat-value">{{ stats.listedBooks }}</div>
          <div class="stat-label">在售书籍</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-body">
          <div class="stat-value">{{ stats.pendingMessages }}</div>
          <div class="stat-label">未读消息</div>
        </div>
      </div>
    </div>

    <!-- 快捷入口 -->
    <div class="section">
      <h2 class="section-title">快捷入口</h2>
      <div class="quick-btns">
        <router-link to="/" class="quick-btn">
          <span></span> 浏览二手书
        </router-link>
        <router-link to="/seller/publish" class="quick-btn">
          发布二手书
        </router-link>
        <router-link to="/buyer/orders" class="quick-btn">
          <span></span> 我的订单
        </router-link>
      </div>
    </div>

    <!-- 最近订单 -->
    <div class="section">
      <h2 class="section-title">最近订单</h2>
      <div class="order-card">
        <div v-if="loading" class="loading-text">加载中...</div>
        <div v-else-if="orders.length === 0" class="empty-text">暂无订单记录</div>
        <table v-else class="order-table">
          <thead>
            <tr>
              <th>订单号</th>
              <th>书名</th>
              <th>金额</th>
              <th>状态</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="o in orders" :key="o.order_id">
              <td>#{{ o.order_id }}</td>
              <td>
                <router-link :to="`/book/${o.book_id}`" class="book-link">{{ o.book_title }}</router-link>
              </td>
              <td class="price">¥{{ o.book_sale_price }}</td>
              <td>
                <span :class="['status-tag', statusClass(o.status)]">{{ o.status }}</span>
              </td>
            </tr>
          </tbody>
        </table>
        <div v-if="orders.length > 0" class="view-all">
          <router-link to="/buyer/orders">查看全部订单 →</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useAuth } from '../composables/useAuth'
import request from '../api/request'

const { currentUser } = useAuth()
const userName = computed(() => currentUser.value?.user_name || '')

const stats = ref({
  activeOrders: 0,
  listedBooks: 0,
  pendingMessages: 0
})
const orders = ref([])
const loading = ref(true)

function statusClass(s) {
  return {
    '待确认': 'status-pending',
    '交易中': 'status-active',
    '已完成': 'status-done',
    '已取消': 'status-cancel'
  }[s] || ''
}

onMounted(async () => {
  try {
    // 获取进行中的订单 (买家)
    const buyRes = await request.get('/api/order/my-buy', { params: { per_page: 5 } })
    const buyOrders = buyRes.data.list || []
    stats.value.activeOrders = buyOrders.filter(o => o.status === '待确认' || o.status === '交易中').length
    orders.value = buyOrders.slice(0, 5)

    // 获取在售书籍数量
    const booksRes = await request.get('/api/book/my', { params: { status: 'listed', per_page: 1 } })
    stats.value.listedBooks = booksRes.data.total

    // 获取未回复留言
    const msgRes = await request.get('/api/message/seller/pending')
    stats.value.pendingMessages = (msgRes.data || []).length
  } catch (e) {
    console.error('Failed to load dashboard data:', e)
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.dashboard {
  max-width: 1000px;
}

.welcome {
  margin-bottom: 28px;
}

.welcome h1 {
  font-size: 26px;
  font-weight: 700;
  color: #111;
  margin: 0 0 6px;
}

.welcome p {
  font-size: 14px;
  color: #999;
  margin: 0;
}

.stat-row {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
  margin-bottom: 32px;
}

.stat-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
}

.stat-icon {
  font-size: 28px;
  width: 48px;
  height: 48px;
  background: #f5f6f8;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #111;
  line-height: 1;
}

.stat-label {
  font-size: 13px;
  color: #999;
  margin-top: 4px;
}

.section {
  margin-bottom: 28px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #111;
  margin: 0 0 14px;
}

.quick-btns {
  display: flex;
  gap: 12px;
}

.quick-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 24px;
  background: #fff;
  border-radius: 10px;
  text-decoration: none;
  color: #111;
  font-size: 14px;
  font-weight: 500;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
  transition: all 0.2s;
}

.quick-btn:hover {
  background: #111;
  color: #fff;
  transform: translateY(-1px);
}

.order-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
}

.loading-text, .empty-text {
  text-align: center;
  padding: 24px;
  color: #999;
  font-size: 14px;
}

.order-table {
  width: 100%;
  border-collapse: collapse;
}

.order-table th,
.order-table td {
  padding: 12px 16px;
  text-align: left;
  border-bottom: 1px solid #f5f5f5;
  font-size: 14px;
}

.order-table th {
  font-weight: 600;
  color: #999;
  font-size: 13px;
}

.book-link {
  color: #111;
  text-decoration: none;
  font-weight: 500;
}

.book-link:hover {
  color: #4f6ef7;
}

.price {
  color: #e53e3e;
  font-weight: 600;
}

.status-tag {
  display: inline-block;
  padding: 3px 10px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.status-pending {
  background: #fef3c7;
  color: #d97706;
}

.status-active {
  background: #e8ecff;
  color: #4f6ef7;
}

.status-done {
  background: #dcfce7;
  color: #16a34a;
}

.status-cancel {
  background: #f3f4f6;
  color: #6b7280;
}

.view-all {
  text-align: center;
  padding-top: 16px;
  margin-top: 8px;
  border-top: 1px solid #f5f5f5;
}

.view-all a {
  color: #4f6ef7;
  text-decoration: none;
  font-size: 14px;
  font-weight: 500;
}

@media (max-width: 768px) {
  .stat-row {
    grid-template-columns: 1fr;
  }
  .quick-btns {
    flex-direction: column;
  }
}
</style>
