import { ref } from 'vue'
import { getUnreadCount, markMessagesRead } from '../api/message'
import { createPolling } from './usePolling'

// 全局未读消息数状态
const unreadCount = ref(0)
const sellerUnread = ref(0)
const buyerReplied = ref(0)

async function fetchUnread() {
  try {
    const res = await getUnreadCount()
    unreadCount.value = res.data.total || 0
    sellerUnread.value = res.data.seller_unread || 0
    buyerReplied.value = res.data.buyer_replied || 0
  } catch (e) { /* ignore */ }
}

// 复用通用轮询（模块级共享，行为与原实现一致）
const { startPolling, stopPolling } = createPolling(fetchUnread)

export function useUnreadMessages() {
  // 标记已读：通知后端并清空本地所有角标
  async function clearAll() {
    try {
      await markMessagesRead()
    } catch (e) { /* ignore */ }
    unreadCount.value = 0
    sellerUnread.value = 0
    buyerReplied.value = 0
  }

  // 仅买家回复角标归零（卖家已读时通常已一并处理）
  function clearBuyerReplied() {
    buyerReplied.value = 0
  }

  return {
    unreadCount,
    sellerUnread,
    buyerReplied,
    fetchUnread,
    clearUnread: clearAll,
    clearSellerUnread: clearAll,
    clearBuyerReplied,
    startPolling,
    stopPolling
  }
}
