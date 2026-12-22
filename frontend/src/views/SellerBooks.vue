<template>
  <div>
    <div class="card">
      <div class="card-header">
        <div class="card-title">我的书籍</div>
        <button class="btn btn-primary" @click="openPublish">+ 发布新书</button>
      </div>

      <!-- 筛选 -->
      <div class="search-bar">
        <select class="form-select" v-model="statusFilter" @change="loadBooks">
          <option value="">全部状态</option>
          <option value="pending">待审核</option>
          <option value="listed">已上架</option>
          <option value="delisted">已下架</option>
        </select>
      </div>

      <div v-if="loading" class="loading">加载中...</div>
      <div v-else-if="books.length === 0" class="empty">
        <div class="empty-text">还没有发布过书籍</div>
        <button class="btn btn-primary" style="margin-top:16px" @click="openPublish">去发布</button>
      </div>

      <div v-else class="table-wrap">
        <table class="table">
          <thead>
            <tr>
              <th>书名</th>
              <th>作者</th>
              <th>售价</th>
              <th>成色</th>
              <th>分类</th>
              <th>状态</th>
              <th>发布时间</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="b in books" :key="b.book_id">
              <td><router-link :to="`/book/${b.book_id}`" class="book-title-link">{{ b.title }}</router-link></td>
              <td>{{ b.author }}</td>
              <td style="color:var(--danger);font-weight:600">¥{{ b.sale_price }}</td>
              <td>{{ b.condition }}</td>
              <td>{{ b.category_name }}</td>
              <td>
                <span :class="['tag', statusTag(b.status)]">{{ statusText(b.status) }}</span>
              </td>
              <td>{{ b.publish_time }}</td>
              <td>
                <div class="action-bar">
                  <button class="btn btn-outline btn-sm" @click="editBook(b)">编辑</button>
                  <button class="btn btn-ghost btn-sm" @click="handleToggle(b)" v-if="b.status !== 'pending'">
                    {{ b.status === 'listed' ? '下架' : '上架' }}
                  </button>
                  <button class="btn btn-danger btn-sm" @click="handleDelete(b)">删除</button>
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

    <!-- 发布/编辑模态框 -->
    <div class="modal-overlay" v-if="showModal" @click.self="closeModal">
      <div class="modal">
        <div class="modal-header">
          <div class="modal-title">{{ isEditing ? '编辑书籍' : '发布二手书' }}</div>
          <button class="modal-close" @click="closeModal">×</button>
        </div>

        <form @submit.prevent="handleSubmit">
          <div class="form-row">
            <div class="form-group">
              <label class="form-label">书名 <span class="required">*</span></label>
              <input class="form-input" v-model="form.title" placeholder="请输入书名" />
            </div>
            <div class="form-group">
              <label class="form-label">作者 <span class="required">*</span></label>
              <input class="form-input" v-model="form.author" placeholder="请输入作者" />
            </div>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label class="form-label">原价 <span class="required">*</span></label>
              <input class="form-input" type="number" v-model="form.original_price" step="0.01" min="0.01" placeholder="请输入原价" />
            </div>
            <div class="form-group">
              <label class="form-label">售价 <span class="required">*</span></label>
              <input class="form-input" type="number" v-model="form.sale_price" step="0.01" min="0.01" placeholder="请输入售价" />
            </div>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label class="form-label">成色 <span class="required">*</span></label>
              <select class="form-select" v-model="form.condition">
                <option value="">请选择成色</option>
                <option v-for="c in conditions" :key="c" :value="c">{{ c }}</option>
              </select>
            </div>
            <div class="form-group">
              <label class="form-label">分类 <span class="required">*</span></label>
              <select class="form-select" v-model="form.category_id">
                <option value="">请选择分类</option>
                <option v-for="c in categories" :key="c.category_id" :value="c.category_id">{{ c.category_name }}</option>
              </select>
            </div>
          </div>

          <div class="form-group">
            <label class="form-label">实物图片</label>
            <div style="display:flex;align-items:center;gap:12px">
              <input type="file" accept="image/*" @change="handleUpload" ref="fileInput" style="display:none" />
              <button type="button" class="btn btn-outline" @click="$refs.fileInput.click()">选择图片</button>
              <span v-if="form.image_path" style="color:var(--success)">✓ 已选择图片</span>
              <img v-if="previewUrl" :src="previewUrl" style="height:60px;border-radius:6px" />
            </div>
          </div>

          <div class="form-group">
            <label class="form-label">详细描述</label>
            <textarea class="form-textarea" v-model="form.description" placeholder="描述书籍的详细情况，如购买时间、使用程度、有无笔记等" rows="4"></textarea>
          </div>

          <div v-if="formError" class="form-error" style="margin-bottom:16px">{{ formError }}</div>

          <div class="modal-footer">
            <button class="btn btn-ghost" type="button" @click="closeModal">取消</button>
            <button class="btn btn-primary" type="submit" :disabled="submitting">
              {{ submitting ? '提交中...' : (isEditing ? '保存' : '提交发布') }}
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, inject } from 'vue'
import { getMyBooks, updateBook, toggleBook, deleteBook, publishBook } from '../api/book'
import { getCategoryList } from '../api/category'
import { uploadImage } from '../api/upload'

const toast = inject('toast')

const books = ref([])
const loading = ref(false)
const page = ref(1)
const perPage = 10
const total = ref(0)
const statusFilter = ref('')
const totalPages = computed(() => Math.ceil(total.value / perPage))

const conditions = ['全新', '九成新', '八成新', '七成新', '六成新及以下']
const categories = ref([])

// 模态框状态
const showModal = ref(false)
const isEditing = ref(false)
const submitting = ref(false)
const formError = ref('')
const previewUrl = ref('')

const defaultForm = {
  title: '',
  author: '',
  original_price: '',
  sale_price: '',
  condition: '',
  category_id: '',
  image_path: '',
  description: ''
}
const form = ref({ ...defaultForm })

function statusText(s) {
  return { pending: '待审核', listed: '已上架', delisted: '已下架' }[s] || s
}
function statusTag(s) {
  return { pending: 'tag-warning', listed: 'tag-success', delisted: 'tag-info' }[s] || 'tag-info'
}

async function loadBooks() {
  loading.value = true
  try {
    const params = { page: page.value, per_page: perPage }
    if (statusFilter.value) params.status = statusFilter.value
    const res = await getMyBooks(params)
    books.value = res.data.list
    total.value = res.data.total
  } catch (e) { /* ignore */ }
  finally { loading.value = false }
}

async function loadCategories() {
  try {
    const res = await getCategoryList()
    categories.value = res.data
  } catch (e) { /* ignore */ }
}

function openPublish() {
  isEditing.value = false
  form.value = { ...defaultForm }
  formError.value = ''
  previewUrl.value = ''
  showModal.value = true
}

function editBook(b) {
  isEditing.value = true
  form.value = { ...b }
  formError.value = ''
  previewUrl.value = b.image_path || ''
  showModal.value = true
}

function closeModal() {
  showModal.value = false
  form.value = { ...defaultForm }
  formError.value = ''
  previewUrl.value = ''
}

async function handleUpload(e) {
  const file = e.target.files[0]
  if (!file) return

  previewUrl.value = URL.createObjectURL(file)

  try {
    const res = await uploadImage(file)
    form.value.image_path = res.data.url
    toast('图片上传成功', 'success')
  } catch (err) {
    toast(err.msg || '图片上传失败', 'error')
    previewUrl.value = ''
  }
}

async function handleSubmit() {
  formError.value = ''
  const f = form.value

  if (!f.title || !f.author || !f.condition || !f.category_id) {
    formError.value = '请填写所有必填项'
    return
  }

  if (!f.original_price || !f.sale_price || f.original_price <= 0 || f.sale_price <= 0) {
    formError.value = '请输入正确的价格'
    return
  }

  submitting.value = true
  try {
    if (isEditing.value) {
      await updateBook(f.book_id, {
        ...f,
        original_price: Number(f.original_price),
        sale_price: Number(f.sale_price),
        category_id: Number(f.category_id)
      })
      toast('修改成功', 'success')
    } else {
      await publishBook({
        ...f,
        original_price: Number(f.original_price),
        sale_price: Number(f.sale_price),
        category_id: Number(f.category_id)
      })
      toast('发布成功，等待管理员审核', 'success')
    }
    closeModal()
    loadBooks()
  } catch (e) {
    formError.value = e.msg || (isEditing.value ? '修改失败' : '发布失败')
  } finally {
    submitting.value = false
  }
}

async function handleToggle(b) {
  if (!confirm(`确定${b.status === 'listed' ? '下架' : '上架'}《${b.title}》吗？`)) return
  try {
    const res = await toggleBook(b.book_id)
    toast(res.msg, 'success')
    loadBooks()
  } catch (e) {
    toast(e.msg || '操作失败', 'error')
  }
}

async function handleDelete(b) {
  if (!confirm(`确定删除《${b.title}》吗？此操作不可恢复`)) return
  try {
    await deleteBook(b.book_id)
    toast('删除成功', 'success')
    loadBooks()
  } catch (e) {
    toast(e.msg || '删除失败', 'error')
  }
}

onMounted(() => {
  loadBooks()
  loadCategories()
})
</script>

<style scoped>
.book-title-link {
  color: var(--primary);
  text-decoration: none;
  font-weight: 500;
}
.book-title-link:hover {
  text-decoration: underline;
}
</style>
