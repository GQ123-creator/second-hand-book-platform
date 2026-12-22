<template>
  <div>
    <div class="card">
      <div class="card-header">
        <div class="card-title">订单管理</div>
      </div>

      <div class="search-bar">
        <select class="form-select" v-model="statusFilter" @change="loadOrders">
          <option value="">全部状态</option>
          <option value="待确认">待确认</option>
          <option value="交易中">交易中</option>
          <option value="已完成">已完成</option>
          <option value="已取消">已取消</option>
        </select>
      </div>

      <div v-if="loading" class="loading">加载中...</div>
      <div v-else-if="orders.length === 0" class="empty">
        <div class="empty-text">暂无订单</div>
      </div>

      <div v-else class="table-wrap">
        <table class="table">
          <thead>
            <tr>
              <th>订单ID</th>
              <th>书籍</th>
              <th>售价</th>
              <th>买家</th>
              <th>买家电话</th>
              <th>卖家</th>
              <th>状态</th>
              <th>下单时间</th>
              <th>确认时间</th>
              <th>完成时间</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="o in orders" :key="o.order_id">
              <td>#{{ o.order_id }}</td>
              <td>{{ o.book_title }}</td>
              <td style="color:var(--danger);font-weight:600">¥{{ o.book_sale_price }}</td>
              <td>{{ o.buyer_name }}</td>
              <td>{{ o.buyer_phone }}</td>
              <td>{{ o.seller_name }}</td>
              <td><span :class="['tag', orderTag(o.status)]">{{ o.status }}</span></td>
              <td>{{ o.order_time }}</td>
              <td>{{ o.confirm_time || '—' }}</td>
              <td>{{ o.complete_time || '—' }}</td>
            </tr>
          </tbody>
        </table>
      </div>

      <div class="pagination" v-if="total > perPage">
        <button :disabled="page <= 1" @click="page--; loadOrders()">上一页</button>
        <button v-for="p in totalPages" :key="p" :class="{active: p === page}" @click="page = p; loadOrders()">{{ p }}</button>
        <button :disabled="page >= totalPages" @click="page++; loadOrders()">下一页</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getAdminOrders } from '../../api/order'

const orders = ref([])
const loading = ref(false)
const page = ref(1)
const perPage = 10
const total = ref(0)
const statusFilter = ref('')
const totalPages = computed(() => Math.ceil(total.value / perPage))

function orderTag(s) {
  return { '待确认': 'tag-warning', '交易中': 'tag-primary', '已完成': 'tag-success', '已取消': 'tag-info' }[s] || 'tag-info'
}

async function loadOrders() {
  loading.value = true
  try {
    const params = { page: page.value, per_page: perPage }
    if (statusFilter.value) params.status = statusFilter.value
    const res = await getAdminOrders(params)
    orders.value = res.data.list
    total.value = res.data.total
  } catch (e) { /* ignore */ }
  finally { loading.value = false }
}

onMounted(loadOrders)
</script>
