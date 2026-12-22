<template>
  <div>
    <div class="card">
      <div class="card-header">
        <div class="card-title"> 分类管理</div>
        <button class="btn btn-primary" @click="openAdd">+ 新增分类</button>
      </div>

      <div v-if="loading" class="loading">加载中...</div>
      <div v-else-if="categories.length === 0" class="empty">
        <div class="empty-text">暂无分类</div>
      </div>

      <div v-else class="table-wrap">
        <table class="table">
          <thead>
            <tr>
              <th>ID</th>
              <th>分类名称</th>
              <th>描述</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="c in categories" :key="c.category_id">
              <td>{{ c.category_id }}</td>
              <td>{{ c.category_name }}</td>
              <td>{{ c.description || '—' }}</td>
              <td>
                <div class="action-bar">
                  <button class="btn btn-outline btn-sm" @click="openEdit(c)">编辑</button>
                  <button class="btn btn-danger btn-sm" @click="handleDelete(c)">删除</button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- 新增/编辑模态框 -->
    <div class="modal-overlay" v-if="showModal" @click.self="showModal = false">
      <div class="modal">
        <div class="modal-header">
          <div class="modal-title">{{ isEdit ? '编辑分类' : '新增分类' }}</div>
          <button class="modal-close" @click="showModal = false">×</button>
        </div>
        <div class="form-group">
          <label class="form-label">分类名称 <span class="required">*</span></label>
          <input class="form-input" v-model="form.category_name" placeholder="请输入分类名称" />
        </div>
        <div class="form-group">
          <label class="form-label">描述</label>
          <textarea class="form-textarea" v-model="form.description" placeholder="请输入分类描述（选填）"></textarea>
        </div>
        <div v-if="error" class="form-error">{{ error }}</div>
        <div class="modal-footer">
          <button class="btn btn-ghost" @click="showModal = false">取消</button>
          <button class="btn btn-primary" @click="handleSubmit">{{ isEdit ? '保存' : '添加' }}</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, inject } from 'vue'
import { getCategoryList, addCategory, updateCategory, deleteCategory } from '../../api/category'

const toast = inject('toast')

const categories = ref([])
const loading = ref(false)
const showModal = ref(false)
const isEdit = ref(false)
const error = ref('')
const form = ref({ category_id: null, category_name: '', description: '' })

async function loadCategories() {
  loading.value = true
  try {
    const res = await getCategoryList()
    categories.value = res.data
  } catch (e) { /* ignore */ }
  finally { loading.value = false }
}

function openAdd() {
  isEdit.value = false
  form.value = { category_id: null, category_name: '', description: '' }
  error.value = ''
  showModal.value = true
}

function openEdit(c) {
  isEdit.value = true
  form.value = { ...c }
  error.value = ''
  showModal.value = true
}

async function handleSubmit() {
  error.value = ''
  if (!form.value.category_name.trim()) {
    error.value = '请输入分类名称'
    return
  }

  try {
    if (isEdit.value) {
      await updateCategory(form.value.category_id, form.value)
      toast('修改成功', 'success')
    } else {
      await addCategory(form.value)
      toast('添加成功', 'success')
    }
    showModal.value = false
    loadCategories()
  } catch (e) {
    error.value = e.msg || '操作失败'
  }
}

async function handleDelete(c) {
  if (!confirm(`确定删除分类"${c.category_name}"吗？`)) return
  try {
    await deleteCategory(c.category_id)
    toast('删除成功', 'success')
    loadCategories()
  } catch (e) {
    toast(e.msg || '删除失败', 'error')
  }
}

onMounted(loadCategories)
</script>
