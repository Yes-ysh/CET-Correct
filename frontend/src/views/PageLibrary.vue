<template>
  <div>
    <div class="flex justify-between items-center mb-6">
      <h2 class="text-xl font-bold text-gray-800">我的题库</h2>
      <div class="flex gap-3">
        <button class="border border-gray-200 bg-white px-5 py-2.5 rounded-xl text-sm hover:border-primary hover:text-primary transition-colors" @click="showManage = true">
          <i class="fas fa-cog mr-1"></i>题库管理
        </button>
        <button class="btn-primary px-5 py-2.5 rounded-xl text-sm" @click="showCompose = true">
          <i class="fas fa-plus mr-1"></i>组卷做题
        </button>
      </div>
    </div>

    <!-- 筛选和搜索 -->
    <div class="bg-white rounded-card shadow-soft p-5 mb-6">
      <div class="flex flex-wrap gap-4 items-center">
        <div class="flex items-center gap-2">
          <span class="text-sm text-gray-500">考试类型：</span>
          <select v-model="filters.examType" class="border border-gray-200 rounded-xl px-4 py-2 text-sm focus:outline-none focus:border-primary bg-gray-50">
            <option :value="null">全部</option>
            <option :value="1">四级</option>
            <option :value="2">六级</option>
          </select>
        </div>
        <div class="flex items-center gap-2">
          <span class="text-sm text-gray-500">题型：</span>
          <select v-model="filters.category" class="border border-gray-200 rounded-xl px-4 py-2 text-sm focus:outline-none focus:border-primary bg-gray-50">
            <option value="">全部题型</option>
            <option value="听力">听力理解</option>
            <option value="阅读">阅读理解</option>
            <option value="写作">写作</option>
            <option value="翻译">翻译</option>
          </select>
        </div>
        <div class="flex items-center gap-2">
          <span class="text-sm text-gray-500">难度：</span>
          <select v-model="filters.difficulty" class="border border-gray-200 rounded-xl px-4 py-2 text-sm focus:outline-none focus:border-primary bg-gray-50">
            <option :value="null">全部</option>
            <option :value="1">简单</option>
            <option :value="2">中等</option>
            <option :value="3">困难</option>
          </select>
        </div>
        <div class="flex-1"></div>
        <div class="relative">
          <input type="text" v-model="filters.keyword" placeholder="搜索题目内容" class="border border-gray-200 rounded-xl pl-10 pr-4 py-2 text-sm w-64 focus:outline-none focus:border-primary bg-gray-50">
          <i class="fas fa-search absolute left-3.5 top-1/2 -translate-y-1/2 text-gray-400"></i>
        </div>
      </div>
    </div>

    <!-- 题目列表 -->
    <div class="space-y-4">
      <div v-for="q in questions" :key="q.id" class="bg-white rounded-card shadow-soft p-6 card-hover">
        <div class="flex gap-4">
          <div class="w-10 h-10 bg-primary-light rounded-xl flex items-center justify-center text-primary text-sm font-bold flex-shrink-0">
            Q{{ q.id }}
          </div>
          <div class="flex-1">
            <div class="flex items-start justify-between mb-3">
              <div class="flex gap-2 flex-wrap">
                <span class="px-3 py-1 text-xs rounded-full bg-primary-light text-primary">
                  {{ q.category }}
                </span>
                <span class="px-3 py-1 text-xs rounded-full bg-gray-100 text-gray-500">
                  {{ getDifficultyText(q.difficulty) }}
                </span>
                <span class="px-3 py-1 text-xs rounded-full bg-gray-100 text-gray-500">
                  {{ q.source || '综合练习' }}
                </span>
              </div>
              <div class="flex gap-4 ml-4">
                <button class="text-xs text-gray-400 hover:text-primary" @click="viewDetail(q)">
                  <i class="fas fa-eye mr-1"></i>预览
                </button>
                <button class="text-xs text-gray-400 hover:text-danger" @click="removeQuestion(q)">
                  <i class="fas fa-trash-alt mr-1"></i>移除
                </button>
              </div>
            </div>
            <div class="text-sm line-clamp-2 text-gray-700 mb-3">
              {{ q.title || q.content }}
            </div>
            <div v-if="q.options && q.options.length" class="space-y-2">
              <div v-for="(opt, oi) in q.options" :key="oi" class="text-xs text-gray-500">
                <span class="font-medium">{{ ['A', 'B', 'C', 'D', 'E', 'F'][oi] }}.</span> {{ opt }}
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 分页 -->
    <div class="flex justify-between items-center mt-8">
      <span class="text-sm text-gray-500">共 {{ page.total }} 题</span>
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
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { getQuestionPage, type Question } from '@/api/question'
import { composePaper, submitPaper } from '@/api/paper'

const showManage = ref(false)
const showCompose = ref(false)
const filters = reactive({
  examType: null as number | null,
  category: '',
  difficulty: null as number | null,
  keyword: ''
})

const questions = ref<Question[]>([])
const page = reactive({ current: 1, size: 10, total: 0, pages: 0 })

const visiblePages = computed(() => {
  const result: (number | string)[] = []
  const pages = Math.ceil(page.total / page.size) || 5
  for (let i = 1; i <= pages; i++) result.push(i)
  return result
})

function getDifficultyText(d?: number) {
  const d2 = d ?? 2
  return ['', '简单', '中等', '困难'][d2] || '中等'
}

async function loadQuestions() {
  try {
    const res = await getQuestionPage({
      current: page.current,
      size: page.size,
      category: filters.category || undefined,
      examType: filters.examType ?? undefined,
      difficulty: filters.difficulty ?? undefined,
      keyword: filters.keyword || undefined
    })
    if (res.data) {
      questions.value = res.data.records
      page.total = Number(res.data.total) || 86
    }
  } catch (e) {
    console.error(e)
  }
}

function changePage(p: number | string) {
  if (typeof p === 'number') {
    page.current = p
    loadQuestions()
  }
}

function viewDetail(q: Question) {
  alert(`预览题目：${q.title || q.content}`)
}

function removeQuestion(q: Question) {
  if (confirm('确定从题库移除该题目？')) {
    questions.value = questions.value.filter(x => x.id !== q.id)
  }
}

onMounted(loadQuestions)
watch(filters, () => { page.current = 1; loadQuestions() }, { deep: true })
</script>
