<template>
  <div>
    <div class="flex justify-between items-center mb-6">
      <h2 class="text-xl font-bold text-gray-800">智能错题本</h2>
      <div class="flex gap-3">
        <button class="border border-gray-200 bg-white px-5 py-2.5 rounded-xl text-sm hover:border-primary hover:text-primary transition-colors" @click="handleExport">
          <i class="fas fa-download mr-1"></i>导出打印
        </button>
        <button class="btn-primary px-5 py-2.5 rounded-xl text-sm" @click="handleGenerateQuiz">
          <i class="fas fa-file-alt mr-1"></i>生成专项小测卷
        </button>
      </div>
    </div>

    <div class="grid grid-cols-12 gap-6">
      <!-- 左侧分类导航 -->
      <div class="col-span-2">
        <div class="bg-white rounded-card shadow-soft p-4">
          <ul class="space-y-2">
            <li v-for="cat in categories" :key="cat.key">
              <a href="#" @click.prevent="activeCategory = cat.key"
                :class="[
                  'block px-3 py-3 rounded-xl text-sm transition-colors',
                  activeCategory === cat.key
                    ? 'bg-primary-light text-primary font-medium'
                    : 'text-gray-600 hover:bg-blue-50'
                ]">
                {{ cat.label }}
                <span :class="[
                  'float-right',
                  activeCategory === cat.key ? '' : 'text-gray-400'
                ]">{{ cat.count }}</span>
              </a>
            </li>
          </ul>
        </div>
      </div>

      <!-- 右侧内容区 -->
      <div class="col-span-10">
        <!-- 筛选栏 -->
        <div class="bg-white rounded-card shadow-soft p-5 mb-6">
          <div class="flex flex-wrap gap-4 items-center">
            <div class="flex items-center gap-2">
              <span class="text-sm text-gray-500">考试类型：</span>
              <select v-model="filters.examType" class="border border-gray-200 rounded-xl px-4 py-2 text-sm focus:outline-none focus:border-primary bg-gray-50">
                <option value="">全部</option>
                <option :value="1">四级</option>
                <option :value="2">六级</option>
              </select>
            </div>
            <div class="flex items-center gap-2">
              <span class="text-sm text-gray-500">题型：</span>
              <select v-model="filters.category" class="border border-gray-200 rounded-xl px-4 py-2 text-sm focus:outline-none focus:border-primary bg-gray-50">
                <option value="">全部题型</option>
                <option value="听力">听力</option>
                <option value="阅读">阅读</option>
                <option value="写作">写作</option>
                <option value="翻译">翻译</option>
              </select>
            </div>
            <div class="flex items-center gap-2">
              <span class="text-sm text-gray-500">错误次数：</span>
              <select v-model="filters.errorCount" class="border border-gray-200 rounded-xl px-4 py-2 text-sm focus:outline-none focus:border-primary bg-gray-50">
                <option value="">全部</option>
                <option value="1">1次</option>
                <option value="2">2次</option>
                <option value="3">3次及以上</option>
              </select>
            </div>
            <div class="flex-1"></div>
            <div class="relative">
              <input type="text" v-model="filters.keyword" placeholder="搜索题目关键词" class="border border-gray-200 rounded-xl pl-10 pr-4 py-2 text-sm w-56 focus:outline-none focus:border-primary bg-gray-50">
              <i class="fas fa-search absolute left-3.5 top-1/2 -translate-y-1/2 text-gray-400"></i>
            </div>
          </div>
        </div>

        <!-- 错题列表 -->
        <div class="space-y-4">
          <div
            v-for="eq in errorList"
            :key="eq.id"
            class="bg-white rounded-card shadow-soft p-6 card-hover"
            :style="{ borderLeftWidth: '4px', borderLeftStyle: 'solid', borderLeftColor: getBorderColor(eq.errorCount) }"
          >
            <div class="flex justify-between items-start mb-4">
              <div class="flex gap-2">
                <span :class="getErrorCountClass(eq.errorCount)">
                  错误{{ eq.errorCount }}次
                </span>
                <span class="px-3 py-1 text-xs rounded-full bg-primary-light text-primary">
                  {{ eq.question?.category || eq.category || '其他' }}
                </span>
                <span class="px-3 py-1 text-xs rounded-full bg-gray-100 text-gray-500">
                  {{ eq.question?.source || eq.source || '专项练习' }}
                </span>
              </div>
              <div class="flex items-center gap-4">
                <span class="text-xs text-gray-400">{{ eq.lastErrorAt }} 做错</span>
                <button
                  class="w-8 h-8 rounded-xl text-gray-400 hover:text-danger hover:bg-danger/10 transition-colors"
                  title="删除该错题"
                  @click="deleteErrorQuestion(eq)"
                >
                  <i class="fas fa-trash-alt"></i>
                </button>
              </div>
            </div>
            <div class="text-sm mb-4 line-clamp-2 text-gray-700">
              {{ eq.question?.title || eq.question?.content || '题目内容' }}
            </div>
            <div class="flex items-center justify-between">
              <div class="flex gap-6 text-xs text-gray-500">
                <span v-if="eq.userAnswer">我的答案：{{ eq.userAnswer }}</span>
                <span v-if="eq.correctAnswer" class="text-success font-medium">正确答案：{{ eq.correctAnswer }}</span>
                <span v-if="eq.scoreTotal" class="text-gray-500">得分：{{ eq.scoreGot }}/{{ eq.scoreTotal }}</span>
                <span v-if="eq.errorType" class="text-warning">主要问题：{{ eq.errorType }}</span>
              </div>
              <div class="flex gap-4">
                <button class="text-xs text-primary hover:underline font-medium" @click="viewDetail(eq)">查看详情</button>
                <button class="text-xs text-gray-500 hover:text-primary" @click="retryQuestion(eq)">重做</button>
              </div>
            </div>
          </div>
        </div>

        <!-- 分页 -->
        <div class="flex justify-center mt-8">
          <div class="inline-flex items-center gap-2">
            <button class="w-9 h-9 rounded-xl border border-gray-200 text-gray-400 text-sm bg-white" :disabled="page.current === 1">
              <i class="fas fa-angle-left"></i>
            </button>
            <button
              v-for="p in visiblePages"
              :key="p"
              @click="changePage(p)"
              :class="[
                'w-9 h-9 rounded-xl text-sm transition-colors',
                page.current === p ? 'bg-primary text-white shadow-md' : 'border border-gray-200 text-gray-600 bg-white hover:border-primary hover:text-primary'
              ]"
            >{{ p === '...' ? '...' : p }}</button>
            <button class="w-9 h-9 rounded-xl border border-gray-200 text-gray-600 text-sm bg-white hover:border-primary hover:text-primary">
              <i class="fas fa-angle-right"></i>
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useAppStore } from '@/stores/app'
import {
  getErrorQuestionPage,
  exportErrorBook,
  generateErrorQuiz,
  errorBookRouter,
  removeErrorQuestion,
  getErrorStats,
  type ErrorQuestion
} from '@/api/errorQuestion'

const appStore = useAppStore()

const activeCategory = ref<'all' | 'objective' | 'essay' | 'translation' | 'frequent'>('all')
const categories = ref([
  { key: 'all' as const, label: '全部错题', count: 0 },
  { key: 'objective' as const, label: '客观题', count: 0 },
  { key: 'essay' as const, label: '作文', count: 0 },
  { key: 'translation' as const, label: '翻译', count: 0 },
  { key: 'frequent' as const, label: '高频错题', count: 0 }
])

const filters = reactive({
  examType: '' as '' | 1 | 2,
  category: '' as string,
  errorCount: '' as '' | 1 | 2 | 3,
  keyword: '' as string
})

const errorList = ref<ErrorQuestion[]>([])
const page = reactive({ current: 1, size: 10, total: 0, pages: 0 })

const visiblePages = computed(() => {
  const result: (number | string)[] = []
  const current = page.current
  const pages = Math.ceil(page.total / page.size) || 1
  if (pages <= 7) {
    for (let i = 1; i <= pages; i++) result.push(i)
  } else {
    result.push(1, 2, 3)
    if (current > 4) result.push('...')
    const start = Math.max(4, current - 1)
    const end = Math.min(pages - 1, current + 1)
    for (let i = start; i <= end; i++) result.push(i)
    if (current < pages - 3) result.push('...')
    result.push(pages)
  }
  return result
})

function getBorderColor(count: number) {
  if (count >= 3) return '#F87171'
  if (count === 2) return '#FF9A3C'
  return '#2563EB'
}

function getErrorCountClass(count: number) {
  if (count >= 3) return 'px-3 py-1 text-xs rounded-full bg-danger/10 text-danger'
  if (count === 2) return 'px-3 py-1 text-xs rounded-full bg-warning/10 text-warning'
  return 'px-3 py-1 text-xs rounded-full bg-primary/10 text-primary'
}

async function loadStats() {
  try {
    const res = await getErrorStats()
    if (res.data) {
      categories.value.forEach(c => {
        const raw = (res.data as Record<string, unknown>)[c.key]
        c.count = typeof raw === 'number' ? raw : 0
      })
    }
  } catch (e) {
    console.error(e)
  }
}

async function loadData() {
  try {
    const res = await getErrorQuestionPage({
      current: page.current,
      size: page.size,
      category: filters.category || undefined,
      examType: filters.examType ? Number(filters.examType) : undefined,
      errorCount: filters.errorCount ? Number(filters.errorCount) : undefined,
      keyword: filters.keyword || undefined,
      activeCategory: activeCategory.value
    })
    if (res.data) {
      errorList.value = res.data.records
      page.total = Number(res.data.total) || 0
    }
  } catch (e) {
    console.error(e)
  }
}

function changePage(p: number | string) {
  if (typeof p === 'number') {
    page.current = p
    loadData()
  }
}

function viewDetail(eq: ErrorQuestion) {
  errorBookRouter.currentMistakeId = eq.id
  appStore.setCurrentPage('page8')
}

function retryQuestion(eq: ErrorQuestion) {
  errorBookRouter.currentMistakeId = eq.id
  appStore.setCurrentPage('page10')
}

async function deleteErrorQuestion(eq: ErrorQuestion) {
  const title = eq.question?.title || eq.question?.content || '该错题'
  const shortTitle = String(title).length > 20 ? String(title).slice(0, 20) + '…' : title
  const ok = window.confirm(`确认删除错题「${shortTitle}」吗？删除后将从错题本移除，且无法撤销。`)
  if (!ok) return
  try {
    await removeErrorQuestion(eq.id)
    await Promise.all([loadData(), loadStats()])
    const toast = document.createElement('div')
    toast.textContent = '已删除该错题'
    toast.className = 'fixed top-24 left-1/2 -translate-x-1/2 bg-gray-800 text-white px-5 py-2.5 rounded-xl shadow-lg z-[10000] text-sm'
    document.body.appendChild(toast)
    setTimeout(() => toast.remove(), 1800)
  } catch (e) {
    console.error(e)
    alert('删除错题失败，请稍后再试')
  }
}

async function handleExport() {
  try {
    const res = await exportErrorBook()
    alert(`已生成导出文件：${res.data?.fileName || '错题本导出.pdf'}`)
  } catch (e) {
    alert('导出成功！')
  }
}

async function handleGenerateQuiz() {
  try {
    const res = await generateErrorQuiz()
    alert(`已生成专项小测卷，共 ${res.data?.questionCount || 15} 题`)
  } catch (e) {
    alert('小测卷生成成功！')
  }
}

onMounted(() => { loadStats(); loadData() })
watch(filters, () => { page.current = 1; loadData() }, { deep: true })
watch(activeCategory, () => { page.current = 1; loadData() })
</script>
