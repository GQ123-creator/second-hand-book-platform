<template>
  <div class="dashboard">
    <div class="welcome">
      <h1>欢迎回来，管理员</h1>
      <p>这里是校园二手书平台管理后台概览</p>
    </div>

    <!-- 数据概览卡片 -->
    <div class="stat-row">
      <div class="stat-card">
        <div class="stat-body">
          <div class="stat-value">{{ stats.userTotal }}</div>
          <div class="stat-label">用户总数</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-body">
          <div class="stat-value">{{ stats.bookTotal }}</div>
          <div class="stat-label">二手书总数</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-body">
          <div class="stat-value">{{ stats.pendingCount }}</div>
          <div class="stat-label">待审核</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-body">
          <div class="stat-value">{{ stats.orderTotal }}</div>
          <div class="stat-label">订单总数</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-body">
          <div class="stat-value">{{ stats.listedBooks }}</div>
          <div class="stat-label">已上架</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-body">
          <div class="stat-value">{{ stats.completedOrders }}</div>
          <div class="stat-label">已完成交易</div>
        </div>
      </div>
    </div>

    <!-- 各分类书籍数量 -->
    <div class="section">
      <h2 class="section-title">各分类书籍数量</h2>
      <div class="card">
        <div v-if="categoryStats.length" class="table-wrap">
          <table class="table">
            <thead>
              <tr>
                <th>分类</th>
                <th>书籍数量</th>
                <th>占比</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="c in categoryStats" :key="c.name">
                <td>{{ c.name }}</td>
                <td>{{ c.count }}</td>
                <td>
                  <div style="display:flex;align-items:center;gap:8px">
                    <div class="bar-bg">
                      <div :style="{width: barWidth(c.count), height:'100%', background:'var(--primary)', borderRadius:'4px'}"></div>
                    </div>
                    <span class="bar-label">{{ percentage(c.count) }}%</span>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
        <div v-else class="empty"><div class="empty-text">暂无数据</div></div>
      </div>
    </div>

    <!-- 月度成交量 -->
    <div class="section">
      <h2 class="section-title">📈 月度成交量</h2>
      <div class="card">
        <div v-if="monthlyOrders.length" class="table-wrap">
          <table class="table">
            <thead>
              <tr>
                <th>月份</th>
                <th>成交量</th>
                <th>趋势</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="m in monthlyOrders" :key="m.month">
                <td>{{ m.month }}</td>
                <td style="font-weight:600">{{ m.count }}</td>
                <td>
                  <div style="display:flex;align-items:center;gap:8px">
                    <div class="bar-bg">
                      <div :style="{width: orderBarWidth(m.count), height:'100%', background:'var(--success)', borderRadius:'4px'}"></div>
                    </div>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
        <div v-else class="empty"><div class="empty-text">暂无数据</div></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import request from '../../api/request'

const stats = ref({
  userTotal: 0,
  bookTotal: 0,
  pendingCount: 0,
  orderTotal: 0,
  listedBooks: 0,
  completedOrders: 0
})
const categoryStats = ref([])
const monthlyOrders = ref([])

const maxCategory = computed(() => {
  return Math.max(...categoryStats.value.map(c => c.count), 1)
})

const maxOrder = computed(() => {
  return Math.max(...monthlyOrders.value.map(m => m.count), 1)
})

const totalBooks = computed(() => {
  return categoryStats.value.reduce((sum, c) => sum + c.count, 0) || 1
})

function barWidth(count) {
  return `${(count / maxCategory.value) * 100}%`
}

function orderBarWidth(count) {
  return `${(count / maxOrder.value) * 100}%`
}

function percentage(count) {
  return ((count / totalBooks.value) * 100).toFixed(1)
}

onMounted(async () => {
  try {
    // 获取用户总数
    const userRes = await request.get('/api/user/list', { params: { per_page: 1 } })
    stats.value.userTotal = userRes.data.total

    // 获取书籍统计
    const bookStatsRes = await request.get('/api/book/admin/stats')
    const overview = bookStatsRes.data.overview
    stats.value.bookTotal = overview.total_books
    stats.value.pendingCount = overview.pending_books
    stats.value.orderTotal = overview.total_orders
    stats.value.listedBooks = overview.listed_books || 0
    stats.value.completedOrders = overview.completed_orders || 0

    // 分类统计
    categoryStats.value = bookStatsRes.data.category_stats || []

    // 月度成交量
    monthlyOrders.value = bookStatsRes.data.monthly_orders || []
  } catch (e) {
    console.error('Failed to load stats:', e)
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

.card {
  background: #fff;
  border-radius: 12px;
  padding: 18px 20px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
}

.table-wrap {
  overflow-x: auto;
}

.table {
  width: 100%;
  border-collapse: collapse;
}

.table th,
.table td {
  padding: 10px 14px;
  text-align: left;
  border-bottom: 1px solid #f5f5f5;
  font-size: 14px;
}

.table th {
  font-weight: 600;
  color: #999;
  font-size: 13px;
}

.bar-bg {
  flex: 1;
  height: 8px;
  background: var(--border-light, #eee);
  border-radius: 4px;
  overflow: hidden;
}

.bar-label {
  font-size: 13px;
  color: var(--text-secondary, #999);
  min-width: 42px;
  text-align: right;
}

.empty {
  padding: 30px;
  text-align: center;
}

.empty-text {
  color: #999;
  font-size: 14px;
}

@media (max-width: 768px) {
  .stat-row {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
