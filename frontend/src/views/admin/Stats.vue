<template>
  <div>
    <div v-if="loading" class="loading">加载中...</div>
    <template v-else>
      <!-- 概览统计 -->
      <div class="stat-grid">
        <div class="stat-card">
          <div class="stat-value">{{ stats.overview?.total_books || 0 }}</div>
          <div class="stat-label">总书籍数</div>
        </div>
        <div class="stat-card">
          <div class="stat-value">{{ stats.overview?.listed_books || 0 }}</div>
          <div class="stat-label">已上架</div>
        </div>
        <div class="stat-card">
          <div class="stat-value">{{ stats.overview?.pending_books || 0 }}</div>
          <div class="stat-label">待审核</div>
        </div>
        <div class="stat-card">
          <div class="stat-value">{{ stats.overview?.total_orders || 0 }}</div>
          <div class="stat-label">总订单数</div>
        </div>
        <div class="stat-card">
          <div class="stat-value">{{ stats.overview?.completed_orders || 0 }}</div>
          <div class="stat-label">已完成交易</div>
        </div>
      </div>

      <!-- 各分类书籍数量 -->
      <div class="card">
        <div class="card-header">
          <div class="card-title">各分类书籍数量</div>
        </div>
        <div v-if="stats.category_stats?.length" class="table-wrap">
          <table class="table">
            <thead>
              <tr>
                <th>分类</th>
                <th>书籍数量</th>
                <th>占比</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="c in stats.category_stats" :key="c.name">
                <td>{{ c.name }}</td>
                <td>{{ c.count }}</td>
                <td>
                  <div style="display:flex;align-items:center;gap:8px">
                    <div style="flex:1;height:8px;background:var(--border-light);border-radius:4px;overflow:hidden">
                      <div :style="{width: barWidth(c.count), height:'100%', background:'var(--primary)', borderRadius:'4px'}"></div>
                    </div>
                    <span style="font-size:13px;color:var(--text-secondary)">{{ percentage(c.count) }}%</span>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
        <div v-else class="empty" style="padding:30px"><div class="empty-text">暂无数据</div></div>
      </div>

      <!-- 月度成交量 -->
      <div class="card">
        <div class="card-header">
          <div class="card-title">📈 月度成交量</div>
        </div>
        <div v-if="stats.monthly_orders?.length" class="table-wrap">
          <table class="table">
            <thead>
              <tr>
                <th>月份</th>
                <th>成交量</th>
                <th>趋势</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="m in stats.monthly_orders" :key="m.month">
                <td>{{ m.month }}</td>
                <td style="font-weight:600">{{ m.count }}</td>
                <td>
                  <div style="display:flex;align-items:center;gap:8px">
                    <div style="flex:1;height:8px;background:var(--border-light);border-radius:4px;overflow:hidden">
                      <div :style="{width: orderBarWidth(m.count), height:'100%', background:'var(--success)', borderRadius:'4px'}"></div>
                    </div>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
        <div v-else class="empty" style="padding:30px"><div class="empty-text">暂无数据</div></div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getBookStats } from '../../api/book'

const loading = ref(false)
const stats = ref({})

const maxCategory = computed(() => {
  if (!stats.value.category_stats?.length) return 1
  return Math.max(...stats.value.category_stats.map(c => c.count), 1)
})

const maxOrder = computed(() => {
  if (!stats.value.monthly_orders?.length) return 1
  return Math.max(...stats.value.monthly_orders.map(m => m.count), 1)
})

const totalBooks = computed(() => {
  return stats.value.category_stats?.reduce((sum, c) => sum + c.count, 0) || 1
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

async function loadStats() {
  loading.value = true
  try {
    const res = await getBookStats()
    stats.value = res.data
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

onMounted(loadStats)
</script>
