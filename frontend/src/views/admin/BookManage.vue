<template>
  <div>
    <div class="card">
      <div class="card-header">
        <div class="card-title"> 二手书审核与管理</div>
        <div class="audit-summary" v-if="pendingCount > 0">
          <span class="audit-badge">{{ pendingCount }} 本待审核</span>
        </div>
      </div>

      <div class="search-bar">
        <input class="form-input" v-model="filters.keyword" placeholder="搜索书名/作者" @keyup.enter="loadBooks" />
        <select class="form-select" v-model="filters.status" @change="loadBooks">
          <option value="">全部状态</option>
          <option value="pending">待审核</option>
          <option value="listed">已上架</option>
          <option value="delisted">已下架</option>
        </select>
        <button class="btn btn-primary" @click="loadBooks">搜索</button>
      </div>

      <div v-if="loading" class="loading">加载中...</div>
      <div v-else-if="books.length === 0" class="empty">
        <div class="empty-text">{{ filters.status === 'pending' ? '暂无待审核的书籍' : '暂无书籍' }}</div>
      </div>

      <div v-else class="table-wrap">
        <table class="table">
          <thead>
            <tr>
              <th>封面</th>
              <th>书名</th>
              <th>作者</th>
              <th>原价/售价</th>
              <th>成色</th>
              <th>分类</th>
              <th>卖家</th>
              <th>状态</th>
              <th>发布时间</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="b in books" :key="b.book_id" :class="{ 'row-pending': b.status === 'pending' }">
              <td>
                <div class="book-thumb">
                  <img :src="getImageUrl(b.image_path)" :alt="b.title" @error="handleImageError($event, b.book_id)" />
                </div>
              </td>
              <td>
                <router-link :to="`/book/${b.book_id}`" class="book-title-link" target="_blank">{{ b.title }}</router-link>
                <div v-if="b.description" class="book-desc-preview" :title="b.description">{{ b.description }}</div>
              </td>
              <td>{{ b.author }}</td>
              <td>
                <div class="price-cell">
                  <span class="price-original">¥{{ b.original_price }}</span>
                  <span class="price-sale">¥{{ b.sale_price }}</span>
                </div>
              </td>
              <td>{{ b.condition }}</td>
              <td><span class="category-tag">{{ b.category_name }}</span></td>
              <td>
                <div class="seller-info">
                  <span>{{ b.seller_name }}</span>
                  <span class="seller-phone" v-if="b.seller_phone">{{ b.seller_phone }}</span>
                </div>
              </td>
              <td><span :class="['tag', statusTag(b.status)]">{{ statusText(b.status) }}</span></td>
              <td>{{ b.publish_time }}</td>
              <td>
                <div class="action-bar">
                  <template v-if="b.status === 'pending'">
                    <button class="btn btn-success btn-sm" @click="handleAudit(b, 'approve')">✓ 通过</button>
                    <button class="btn btn-danger btn-sm" @click="handleAudit(b, 'reject')">✗ 拒绝</button>
                  </template>
                  <button v-if="b.status !== 'pending'" class="btn btn-danger btn-sm" @click="handleDelete(b)">删除</button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <div class="pagination" v-if="total > perPage">
        <button :disabled="page <= 1" @click="page--; loadBooks()">上一页</button>
        <button v-for="p in totalPages" :key="p" :class="{active: p === page}" @click="page = p; loadBooks()">{{ p }}</button>
        <button :disabled="page >= totalPages" @click="page++; loadBooks()">下一页</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, inject, watch } from 'vue'
import { useRoute } from 'vue-router'
import { getAdminBooks, auditBook, adminDeleteBook } from '../../api/book'

const toast = inject('toast')
const route = useRoute()

const books = ref([])
const loading = ref(false)
const page = ref(1)
const perPage = 10
const total = ref(0)
const pendingCount = ref(0)
const totalPages = computed(() => Math.ceil(total.value / perPage))
const filters = ref({ keyword: '', status: '' })

// 从管理后台首页跳转时，自动筛选待审核状态
watch(() => route.query.status, (val) => {
  if (val === 'pending') {
    filters.value.status = 'pending'
    loadBooks()
  }
}, { immediate: true })

function statusText(s) {
  return { pending: '待审核', listed: '已上架', delisted: '已下架' }[s] || s
}
function statusTag(s) {
  return { pending: 'tag-warning', listed: 'tag-success', delisted: 'tag-info' }[s] || 'tag-info'
}

const DEFAULT_IMG = '/images/books/default.svg'

function getImageUrl(path) {
  if (!path) return DEFAULT_IMG
  return path.startsWith('/') ? path : '/' + path
}

function handleImageError(event, bookId) {
  const img = event.target
  if (img.src.endsWith(DEFAULT_IMG) || img.dataset.fallback) return
  img.dataset.fallback = '1'
  console.warn(`[图片加载失败] book_id=${bookId}, 原始URL=${img.src}, 回退到默认图片`)
  img.src = DEFAULT_IMG
}

async function loadBooks() {
  loading.value = true
  try {
    const params = { page: page.value, per_page: perPage, ...filters.value }
    const res = await getAdminBooks(params)
    books.value = res.data.list
    total.value = res.data.total

    // 获取待审核数量（仅在全部状态下请求）
    if (!filters.value.status) {
      const pendingRes = await getAdminBooks({ page: 1, per_page: 1, status: 'pending' })
      pendingCount.value = pendingRes.data.total
    } else if (filters.value.status === 'pending') {
      pendingCount.value = total.value
    }
  } catch (e) { /* ignore */ }
  finally { loading.value = false }
}

async function handleAudit(b, action) {
  if (!confirm(`确定${action === 'approve' ? '审核通过' : '拒绝'}《${b.title}》？`)) return
  try {
    const res = await auditBook(b.book_id, action)
    toast(res.msg, 'success')
    loadBooks()
  } catch (e) { toast(e.msg || '操作失败', 'error') }
}

async function handleDelete(b) {
  if (!confirm(`确定删除《${b.title}》吗？此操作不可恢复`)) return
  try {
    await adminDeleteBook(b.book_id)
    toast('删除成功', 'success')
    loadBooks()
  } catch (e) { toast(e.msg || '删除失败', 'error') }
}

onMounted(() => {
  if (!route.query.status) {
    loadBooks()
  }
})
</script>

<style scoped>
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.audit-badge {
  background: #fef3c7;
  color: #d97706;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 13px;
  font-weight: 600;
}

.book-thumb {
  width: 48px;
  height: 48px;
  border-radius: 6px;
  overflow: hidden;
  background: #f5f6f8;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.book-thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.no-img {
  font-size: 11px;
  color: #bbb;
}

.book-title-link {
  color: #111;
  font-weight: 500;
  text-decoration: none;
}

.book-title-link:hover {
  color: #4f6ef7;
}

.book-desc-preview {
  font-size: 12px;
  color: #999;
  margin-top: 2px;
  max-width: 180px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.price-cell {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.price-original {
  font-size: 12px;
  color: #999;
  text-decoration: line-through;
}

.price-sale {
  color: var(--danger);
  font-weight: 600;
  font-size: 14px;
}

.category-tag {
  background: #f0f0f0;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  color: #666;
}

.seller-info {
  display: flex;
  flex-direction: column;
  gap: 1px;
}

.seller-phone {
  font-size: 11px;
  color: #999;
}

.row-pending {
  background: #fffbeb;
}

.row-pending:hover {
  background: #fef9e7 !important;
}

.empty-icon {
  font-size: 36px;
  margin-bottom: 8px;
}

.action-bar {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}
</style>
