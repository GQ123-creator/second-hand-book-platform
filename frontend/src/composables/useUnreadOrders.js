import { ref, computed } from 'vue'
import { getOrderUnreadCount } from '../api/order'
import { createPolling } from './usePolling'

// 全局订单待处理数状态
const sellerPending = ref(0)
const buyerActive = ref(0)

// 合并后的总待处理数
const orderTotal = computed(() => sellerPending.value + buyerActive.value)

async function fetchUnread() {
  try {
    const res = await getOrderUnreadCount()
    sellerPending.value = res.data.seller_pending || 0
    buyerActive.value = res.data.buyer_active || 0
  } catch (e) { /* ignore */ }
}

// 复用通用轮询（模块级共享，行为与原实现一致）
const { startPolling, stopPolling } = createPolling(fetchUnread)

export function useUnreadOrders() {
  function clearSellerPending() {
    sellerPending.value = 0
  }

  function clearBuyerActive() {
    buyerActive.value = 0
  }

  function clearAll() {
    sellerPending.value = 0
    buyerActive.value = 0
  }

  return {
    sellerPending,
    buyerActive,
    orderTotal,
    fetchUnread,
    clearSellerPending,
    clearBuyerActive,
    clearAll,
    startPolling,
    stopPolling
  }
}
