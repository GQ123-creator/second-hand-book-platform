<template>
  <div>
    <div class="card">
      <div class="card-header">
        <div class="card-title"> 我的订单</div>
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
        <div class="empty-text">暂无订单记录</div>
      </div>

      <div v-else class="table-wrap">
        <table class="table">
          <thead>
            <tr>
              <th>订单ID</th>
              <th>书籍</th>
              <th>售价</th>
              <th>卖家</th>
              <th>联系电话</th>
              <th>状态</th>
              <th>下单时间</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="o in orders" :key="o.order_id">
              <td>#{{ o.order_id }}</td>
              <td>
                <router-link :to="`/book/${o.book_id}`" style="color:var(--primary)">{{ o.book_title }}</router-link>
              </td>
              <td style="color:var(--danger);font-weight:600">¥{{ o.book_sale_price }}</td>
              <td>{{ o.seller_name }}</td>
              <td>{{ o.seller_phone }}</td>
              <td><span :class="['tag', orderTag(o.status)]">{{ o.status }}</span></td>
              <td>{{ o.order_time }}</td>
              <td>
                <div class="action-bar">
                  <button v-if="o.status === '待确认'" class="btn btn-danger btn-sm" @click="handleCancel(o)">取消</button>
                  <button v-if="o.status === '交易中'" class="btn btn-success btn-sm" @click="handleComplete(o)">确认收货</button>
                  <span v-if="['已完成','已取消'].includes(o.status)" style="color:var(--text-light)">—</span>
                </div>
              </td>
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
import { ref, computed, onMounted, inject } from 'vue'
import { getMyBuyOrders, cancelOrder, completeOrder } from '../api/order'
import { useUnreadOrders } from '../composables/useUnreadOrders'

const toast = inject('toast')
const { clearBuyerActive } = useUnreadOrders()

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
    const res = await getMyBuyOrders(params)
    orders.value = res.data.list
    total.value = res.data.total
  } catch (e) { /* ignore */ }
  finally { loading.value = false }
}

async function handleCancel(o) {
  if (!confirm(`确定取消订单 #${o.order_id} 吗？`)) return
  try {
    await cancelOrder(o.order_id)
    toast('订单已取消', 'success')
    loadOrders()
  } catch (e) {
    toast(e.msg || '操作失败', 'error')
  }
}

async function handleComplete(o) {
  if (!confirm(`确认已收到《${o.book_title}》吗？`)) return
  try {
    await completeOrder(o.order_id)
    toast('确认收货成功，交易完成', 'success')
    loadOrders()
  } catch (e) {
    toast(e.msg || '操作失败', 'error')
  }
}

onMounted(() => {
  loadOrders()
  clearBuyerActive()
})
</script>
