<template>
  <div>
    <!-- 搜索筛选栏 -->
    <div class="card">
      <div class="search-bar">
        <input class="form-input" v-model="filters.keyword" placeholder="搜索书名/作者" @keyup.enter="loadBooks" />
        <select class="form-select" v-model="filters.category_id">
          <option value="">全部分类</option>
          <option v-for="c in categories" :key="c.category_id" :value="c.category_id">{{ c.category_name }}</option>
        </select>
        <input class="form-input" style="width:100px" v-model="filters.min_price" placeholder="最低价" type="number" />
        <span>-</span>
        <input class="form-input" style="width:100px" v-model="filters.max_price" placeholder="最高价" type="number" />
        <select class="form-select" v-model="filters.sort">
          <option value="newest">最新发布</option>
          <option value="price_asc">价格从低到高</option>
          <option value="price_desc">价格从高到低</option>
        </select>
        <button class="btn btn-primary" @click="loadBooks">搜索</button>
        <button class="btn btn-ghost" @click="resetFilters">重置</button>
      </div>
    </div>

    <!-- 书籍列表 -->
    <div v-if="loading" class="loading">加载中...</div>

    <div v-else-if="books.length === 0" class="empty">
      <div class="empty-text">暂无二手书信息</div>
    </div>

    <div v-else class="book-grid">
      <div class="book-card" v-for="book in books" :key="book.book_id" :class="{ 'book-sold': book.sold }" @click="$router.push(`/book/${book.book_id}`)">
        <div class="book-card-img">
          <img :src="getImageUrl(book.image_path)" :alt="book.title" @error="handleImageError($event, book.book_id)" />
          <div v-if="book.sold" class="sold-overlay">已售出</div>
        </div>
        <div class="book-card-body">
          <div class="book-card-title">
            {{ book.title }}
            <span v-if="book.sold" class="sold-tag">已售出</span>
          </div>
          <div class="book-card-meta">
            <span>{{ book.author }}</span>
            <span class="tag tag-primary">{{ book.category_name }}</span>
            <span class="tag tag-info">{{ book.condition }}</span>
          </div>
          <div class="book-card-price">
            <span class="price-sale">¥{{ book.sale_price }}</span>
            <span class="price-original">¥{{ book.original_price }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 分页 -->
    <div class="pagination" v-if="total > perPage">
      <button :disabled="page <= 1" @click="page--; loadBooks()">上一页</button>
      <button v-for="p in totalPages" :key="p" :class="{ active: p === page }" @click="page = p; loadBooks()">{{ p }}</button>
      <button :disabled="page >= totalPages" @click="page++; loadBooks()">下一页</button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getBookList } from '../api/book'
import { getCategoryList } from '../api/category'

const books = ref([])
const categories = ref([])
const loading = ref(false)
const page = ref(1)
const perPage = 12
const total = ref(0)

const totalPages = computed(() => Math.ceil(total.value / perPage))

const DEFAULT_IMG = '/images/books/default.svg'

function getImageUrl(path) {
  if (!path) return DEFAULT_IMG
  return path.startsWith('/') ? path : '/' + path
}

function handleImageError(event, bookId) {
  const img = event.target
  // 防止无限循环：如果已经是默认图片则不再替换
  if (img.src.endsWith(DEFAULT_IMG) || img.dataset.fallback) return
  img.dataset.fallback = '1'
  console.warn(`[图片加载失败] book_id=${bookId}, 原始URL=${img.src}, 回退到默认图片`)
  img.src = DEFAULT_IMG
}

const filters = ref({
  keyword: '',
  category_id: '',
  min_price: '',
  max_price: '',
  sort: 'newest'
})

async function loadBooks() {
  loading.value = true
  try {
    const params = { page: page.value, per_page: perPage }
    if (filters.value.keyword) params.keyword = filters.value.keyword
    if (filters.value.category_id) params.category_id = filters.value.category_id
    if (filters.value.min_price) params.min_price = filters.value.min_price
    if (filters.value.max_price) params.max_price = filters.value.max_price
    params.sort = filters.value.sort

    const res = await getBookList(params)
    books.value = res.data.list
    total.value = res.data.total
    console.log('[书籍列表] 加载成功，共', books.value.length, '本', books.value.map(b => ({id: b.book_id, image: b.image_path})))
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

async function loadCategories() {
  try {
    const res = await getCategoryList()
    categories.value = res.data
  } catch (e) { /* ignore */ }
}

function resetFilters() {
  filters.value = { keyword: '', category_id: '', min_price: '', max_price: '', sort: 'newest' }
  page.value = 1
  loadBooks()
}

onMounted(() => {
  loadCategories()
  loadBooks()
})
</script>

<style scoped>
.book-card.book-sold {
  opacity: 0.7;
}
.book-card.book-sold .book-card-img {
  position: relative;
}
.sold-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.55);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
  font-weight: 700;
  letter-spacing: 2px;
  border-radius: 8px;
}
.sold-tag {
  display: inline-block;
  background: #ef4444;
  color: #fff;
  font-size: 11px;
  padding: 1px 6px;
  border-radius: 4px;
  font-weight: 600;
  margin-left: 6px;
  vertical-align: middle;
}
</style>
