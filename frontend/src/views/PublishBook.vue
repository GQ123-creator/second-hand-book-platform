<template>
  <div>
    <div class="card">
      <div class="card-header">
        <div class="card-title">发布二手书</div>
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

        <div v-if="error" class="form-error" style="margin-bottom:16px">{{ error }}</div>

        <div style="display:flex;gap:12px">
          <button class="btn btn-primary btn-lg" type="submit" :disabled="loading">
            {{ loading ? '提交中...' : '提交发布' }}
          </button>
          <router-link to="/seller/books" class="btn btn-ghost btn-lg">返回</router-link>
        </div>
      </form>
    </div>

    <!-- AI智能估价 -->
    <div class="card">
      <div class="card-header">
        <div class="card-title">AI智能估价</div>
        <button class="btn btn-outline btn-sm" @click="showAI = !showAI">
          {{ showAI ? '收起' : '展开' }}
        </button>
      </div>

      <div v-if="showAI">
        <!-- AI服务状态 -->
        <div v-if="aiStatus === 'checking'" class="status-card status-info">
          <span>正在检测AI服务状态...</span>
        </div>
        <div v-else-if="aiStatus === 'offline'" class="status-card status-danger">
          <span>AI服务未启动，请先启动Python AI服务</span>
        </div>
        <div v-else>
          <div class="ai-form">
            <div class="form-row">
              <div class="form-group">
                <label class="form-label">成色评分 (1-10)</label>
                <input type="range" class="form-range" v-model.number="aiForm.condition_score" min="1" max="10" step="1" />
                <div class="range-value">{{ aiForm.condition_score }} 分</div>
                <div class="form-hint">1分=严重损坏, 10分=全新未拆封</div>
              </div>
              <div class="form-group">
                <label class="form-label">使用天数</label>
                <input type="number" class="form-input" v-model.number="aiForm.days_used" min="0" max="3650" step="30" />
                <div class="form-hint">约 {{ Math.round(aiForm.days_used / 30) }} 个月</div>
              </div>
            </div>

            <div class="form-row">
              <div class="form-group">
                <label class="form-label">是否有笔记</label>
                <div class="switch-group">
                  <label class="switch-label">
                    <input type="checkbox" v-model="aiForm.has_mark" />
                    <span class="switch-text">{{ aiForm.has_mark ? '有笔记' : '无笔记' }}</span>
                  </label>
                </div>
              </div>
              <div class="form-group">
                <label class="form-label">页数</label>
                <input type="number" class="form-input" v-model.number="aiForm.page_count" min="10" max="2000" step="50" />
              </div>
            </div>

            <div class="form-group">
              <label class="form-label">版次</label>
              <input type="number" class="form-input" style="width: 150px" v-model.number="aiForm.edition" min="1" max="10" />
            </div>

            <div class="action-area">
              <button class="btn btn-primary" @click="doEstimate" :disabled="aiLoading">
                {{ aiLoading ? '估价中...' : '开始AI估价' }}
              </button>
            </div>
          </div>

          <!-- 估价结果 -->
          <div v-if="aiResult" class="result-card price-result">
            <h3 class="result-title">AI估价结果</h3>
            <div class="price-main">
              <div class="price-label">建议售价</div>
              <div class="price-value">¥{{ aiResult.estimated_price }}</div>
            </div>
            <div class="price-range">
              合理区间: ¥{{ aiResult.price_range?.min }} - ¥{{ aiResult.price_range?.max }}
            </div>
            <div class="price-details">
              <div class="detail-row">
                <span>估价:</span>
                <span>¥{{ aiResult.rf_price }}</span>
              </div>
              <div class="detail-row">
                <span>规则模型估价:</span>
                <span>¥{{ aiResult.rule_price }}</span>
              </div>
              <div class="detail-row">
                <span>所属类别:</span>
                <span>{{ aiResult.category_name }}</span>
              </div>
            </div>
            <div class="result-message">{{ aiResult.message }}</div>

            <!-- 填入表单按钮 -->
            <div class="action-area" style="margin-top: 20px;">
              <button class="btn btn-success" @click="fillForm">
                填入上方表单
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, inject } from 'vue'
import { useRouter } from 'vue-router'
import { publishBook } from '../api/book'
import { getCategoryList } from '../api/category'
import { uploadImage } from '../api/upload'
import { checkAIHealth, estimatePrice } from '../api/ai'

const router = useRouter()
const toast = inject('toast')

const conditions = ['全新', '九成新', '八成新', '七成新', '六成新及以下']
const categories = ref([])
const previewUrl = ref('')
const error = ref('')
const loading = ref(false)

const form = ref({
  title: '',
  author: '',
  original_price: '',
  sale_price: '',
  condition: '',
  category_id: '',
  image_path: '',
  description: ''
})

// AI估价相关
const showAI = ref(false)
const aiStatus = ref('checking')
const aiLoading = ref(false)
const aiResult = ref(null)
const aiForm = ref({
  original_price: 50,
  condition_score: 7,
  category_id: 0,
  days_used: 180,
  has_mark: false,
  page_count: 300,
  edition: 1,
  image_quality: 7
})

async function loadCategories() {
  try {
    const res = await getCategoryList()
    categories.value = res.data
  } catch (e) { /* ignore */ }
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
  error.value = ''
  const f = form.value

  if (!f.title || !f.author || !f.condition || !f.category_id) {
    error.value = '请填写所有必填项'
    return
  }

  if (!f.original_price || !f.sale_price || f.original_price <= 0 || f.sale_price <= 0) {
    error.value = '请输入正确的价格'
    return
  }

  loading.value = true
  try {
    await publishBook({
      ...f,
      original_price: Number(f.original_price),
      sale_price: Number(f.sale_price),
      category_id: Number(f.category_id)
    })
    toast('发布成功，等待管理员审核', 'success')
    router.push('/seller/books')
  } catch (e) {
    error.value = e.msg || '发布失败'
  } finally {
    loading.value = false
  }
}

// AI估价相关函数
const conditionScoreToText = (score) => {
  if (score >= 10) return '全新'
  if (score >= 9) return '九成新'
  if (score >= 8) return '八成新'
  if (score >= 7) return '七成新'
  return '六成新及以下'
}

const generateDescription = () => {
  const parts = []

  if (aiForm.value.days_used > 0) {
    const months = Math.round(aiForm.value.days_used / 30)
    parts.push(`已使用约${months}个月`)
  }

  parts.push(`成色: ${conditionScoreToText(aiForm.value.condition_score)}`)

  if (aiForm.value.has_mark) {
    parts.push('有笔记标注')
  } else {
    parts.push('无笔记')
  }

  if (aiForm.value.page_count > 0) {
    parts.push(`共${aiForm.value.page_count}页`)
  }

  if (aiForm.value.edition > 1) {
    parts.push(`第${aiForm.value.edition}版`)
  }

  return parts.join('，') + '。'
}

const doEstimate = async () => {
  // 使用表单中的原价
  aiForm.value.original_price = form.value.original_price || 50

  aiLoading.value = true
  try {
    const res = await estimatePrice(aiForm.value)
    if (res.code === 200) {
      aiResult.value = res.data
      toast('AI估价完成！', 'success')
    } else {
      toast(res.msg || '估价失败', 'error')
    }
  } catch (e) {
    toast('估价请求失败: ' + (e.msg || e.message || e), 'error')
  } finally {
    aiLoading.value = false
  }
}

const fillForm = () => {
  if (!aiResult.value) return

  // 填入表单
  if (!form.value.original_price && aiForm.value.original_price) {
    form.value.original_price = aiForm.value.original_price
  }
  form.value.sale_price = aiResult.value.estimated_price
  form.value.condition = conditionScoreToText(aiForm.value.condition_score)
  form.value.category_id = aiForm.value.category_id

  // 生成描述
  const desc = generateDescription()
  if (form.value.description) {
    form.value.description = form.value.description + '\n' + desc
  } else {
    form.value.description = desc
  }

  toast('已填入AI估价信息，可继续编辑', 'success')
}

const checkAIService = async () => {
  aiStatus.value = 'checking'
  try {
    const res = await checkAIHealth()
    if (res.code === 200) {
      aiStatus.value = 'online'
    } else {
      aiStatus.value = 'offline'
    }
  } catch (e) {
    aiStatus.value = 'offline'
  }
}

onMounted(() => {
  loadCategories()
  checkAIService()

  // 检查是否有AI预填数据（从AI分析页面跳转过来）
  const aiData = sessionStorage.getItem('aiPublishData')
  if (aiData) {
    try {
      const data = JSON.parse(aiData)

      if (data.original_price) form.value.original_price = data.original_price
      if (data.sale_price) form.value.sale_price = data.sale_price
      if (data.condition) form.value.condition = data.condition
      if (data.category_id) form.value.category_id = data.category_id
      if (data.description) form.value.description = data.description

      toast('已自动填入AI估价信息，可继续编辑', 'success')
      sessionStorage.removeItem('aiPublishData')
    } catch (e) {
      console.error('解析AI预填数据失败', e)
    }
  }
})
</script>

<style scoped>
.status-card {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 16px;
  border-radius: var(--radius);
  margin-bottom: 16px;
  font-size: 14px;
}

.status-info {
  background: var(--primary-light);
  color: var(--primary);
}

.status-success {
  background: #dcfce7;
  color: #16a34a;
}

.status-danger {
  background: #fee2e2;
  color: #dc2626;
}

.ai-form {
  margin-bottom: 20px;
}

.form-range {
  width: 100%;
  height: 6px;
  border-radius: 3px;
  background: var(--border);
  outline: none;
  -webkit-appearance: none;
  appearance: none;
}

.form-range::-webkit-slider-thumb {
  -webkit-appearance: none;
  width: 18px;
  height: 18px;
  border-radius: 50%;
  background: var(--primary);
  cursor: pointer;
}

.range-value {
  text-align: center;
  font-weight: 600;
  color: var(--primary);
  margin-top: 8px;
}

.switch-group {
  display: flex;
  align-items: center;
  gap: 12px;
}

.switch-label {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.switch-label input[type="checkbox"] {
  width: 18px;
  height: 18px;
  cursor: pointer;
}

.switch-text {
  font-size: 14px;
  color: var(--text);
}

.action-area {
  display: flex;
  gap: 12px;
  justify-content: center;
  margin: 20px 0;
}

.result-card {
  margin-top: 24px;
  padding: 24px;
  background: linear-gradient(135deg, #fdf6ec 0%, #fff7e6 100%);
  border-radius: var(--radius-lg);
  border: 1px solid var(--border);
}

.result-title {
  font-size: 18px;
  color: var(--text);
  margin-bottom: 16px;
}

.price-main {
  text-align: center;
  margin-bottom: 16px;
}

.price-label {
  font-size: 14px;
  color: var(--text-secondary);
  margin-bottom: 4px;
}

.price-value {
  font-size: 42px;
  font-weight: bold;
  color: var(--warning);
}

.price-range {
  text-align: center;
  color: var(--text-secondary);
  margin-bottom: 20px;
  font-size: 14px;
}

.price-details {
  background: white;
  border-radius: var(--radius);
  padding: 16px;
}

.detail-row {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  border-bottom: 1px solid var(--border-light);
  font-size: 14px;
}

.detail-row:last-child {
  border-bottom: none;
}

.result-message {
  margin-top: 16px;
  padding: 10px 16px;
  background: white;
  border-radius: var(--radius);
  color: var(--success);
  font-size: 14px;
}
</style>
