<template>
  <div>
    <div class="mb-6 flex justify-between items-center">
      <h1 class="text-xl font-bold cursor-pointer hover:text-primary transition-colors" @click="goBack">
        <i class="fas fa-arrow-left mr-2 text-gray-400"></i>
        {{ result?.paperTitle || '批改结果' }}
      </h1>
      <span class="text-gray-400 text-sm">
        批改时间：{{ formatTime(result?.correctedAt) }}
      </span>
    </div>

    <div class="flex gap-6" v-if="result">
      <section class="w-[65%] space-y-6">
        <div class="bg-white rounded-3xl p-8 shadow-sm">
          <div class="flex items-center gap-12">
            <div class="relative w-36 h-36 flex-shrink-0">
              <svg class="w-full h-full -rotate-90">
                <circle cx="72" cy="72" r="60" stroke="#e5e7eb" stroke-width="12" fill="none"/>
                <circle
                  cx="72" cy="72" r="60" stroke="#2563eb" stroke-width="12"
                  stroke-linecap="round" fill="none"
                  :stroke-dasharray="circumference"
                  :stroke-dashoffset="scoreOffset"
                  style="transition: stroke-dashoffset 0.8s ease;"/>
              </svg>
              <div class="absolute inset-0 flex flex-col items-center justify-center">
                <b class="text-4xl">{{ scoreInt }}</b>
                <span class="text-sm text-gray-500">分</span>
              </div>
            </div>

            <div>
              <h2 class="text-4xl font-bold">{{ scoreInt }}分</h2>
              <p class="mt-4 text-gray-600">正确率：<b class="text-primary">{{ result.correctRate }}%</b></p>
              <p class="mt-1 text-gray-600">用时：{{ result.timeUsedMinutes }}分钟</p>
              <p class="mt-1 text-gray-500 text-sm">评级：<span class="text-primary font-medium">{{ result.level }}</span></p>
            </div>

            <div class="ml-auto flex gap-10 text-center">
              <div>
                <div class="text-green-500 text-3xl font-bold">{{ result.correctCount }}</div>
                <div class="text-green-500 text-sm mt-1"><i class="fas fa-check-circle mr-1"></i>答对题</div>
              </div>
              <div>
                <div class="text-red-500 text-3xl font-bold">{{ result.wrongCount }}</div>
                <div class="text-red-500 text-sm mt-1"><i class="fas fa-times-circle mr-1"></i>错题数</div>
              </div>
              <div>
                <div class="text-orange-400 text-3xl font-bold">{{ result.pendingCount }}</div>
                <div class="text-orange-400 text-sm mt-1"><i class="fas fa-exclamation-circle mr-1"></i>待提升</div>
              </div>
            </div>
          </div>
        </div>

        <div class="bg-white rounded-3xl p-6 shadow-sm">
          <h2 class="text-xl font-bold mb-5">题目列表</h2>
          <div class="flex gap-3 mb-5">
            <button
              v-for="f in filters"
              :key="f.key"
              @click="activeFilter = f.key"
              :class="[
                'px-5 py-2 rounded-full text-sm transition-colors',
                activeFilter === f.key ? 'bg-blue-50 text-blue-600 font-medium' : 'text-gray-500 hover:text-gray-700'
              ]"
            >
              {{ f.label }}{{ countOf(f.key) }}
            </button>
          </div>

          <div class="space-y-3 max-h-[420px] overflow-y-auto pr-2">
            <div
              v-for="q in filteredQuestions"
              :key="q.index"
              @click="selectQuestion(q)"
              :class="[
                'border rounded-xl p-5 flex justify-between cursor-pointer transition-all',
                selected?.index === q.index
                  ? 'border-primary ring-1 ring-primary shadow-md'
                  : 'hover:border-gray-300',
                q.status === 'wrong' ? 'bg-red-50/60' : ''
              ]"
            >
              <div class="min-w-0 flex-1">
                <span :class="statusColor(q.status)" class="font-medium">
                  {{ pad(q.index) }} {{ statusIcon(q.status) }}
                </span>
                <b class="ml-4">{{ q.title }}</b>
                <p class="text-gray-400 text-sm mt-2 ml-8">考点：{{ q.category }}</p>
              </div>
              <div class="text-right text-sm flex-shrink-0 ml-4" v-if="q.status !== 'wrong'">
                <div class="text-gray-600">我的答案 <b>{{ q.userAnswer }}</b></div>
                <div class="text-gray-600 mt-1">正确答案 <b class="text-green-600">{{ q.correctAnswer }}</b></div>
              </div>
              <div class="text-red-500 font-medium flex-shrink-0 flex items-center ml-4" v-else>
                查看解析 <i class="fas fa-chevron-right ml-2 text-xs"></i>
              </div>
            </div>
          </div>
        </div>
      </section>

      <section class="w-[35%] bg-white rounded-3xl p-6 shadow-sm h-fit sticky top-4">
        <div class="flex justify-between items-start mb-4">
          <h2 class="font-bold text-xl" v-if="selected">
            第{{ selected.index }}题 解析
          </h2>
          <h2 class="font-bold text-xl text-gray-300" v-else>请选择题目</h2>
          <button @click="goBack" class="text-gray-400 hover:text-gray-600 text-xl">
            <i class="fas fa-times"></i>
          </button>
        </div>

        <div v-if="selected">
          <div class="mt-4">
            <h3 class="font-bold text-gray-700">题目内容</h3>
            <p class="text-gray-600 mt-3 leading-7">{{ selected.questionContent }}</p>
          </div>

          <div class="flex gap-3 mt-5">
            <div class="bg-red-50 p-3 rounded-lg flex-1">
              我的答案：<b class="text-red-500">{{ selected.userAnswer }}</b>
            </div>
            <div class="bg-green-50 p-3 rounded-lg flex-1">
              正确答案：<b class="text-green-600">{{ selected.correctAnswer }}</b>
            </div>
          </div>

          <div class="mt-8 border-b flex gap-8 pb-3">
            <div
              v-for="(t, i) in tabs"
              :key="i"
              @click="activeTab = i"
              :class="[
                'cursor-pointer pb-3 -mb-3 border-b-2 transition-colors text-sm font-medium',
                activeTab === i ? 'border-blue-600 text-blue-600' : 'border-transparent text-gray-400 hover:text-gray-600'
              ]"
            >{{ t }}</div>
          </div>

          <div class="mt-5 space-y-5">
            <div v-if="activeTab === 0" class="bg-blue-50 rounded-xl p-5">
              <h3 class="font-bold text-blue-600"><i class="fas fa-book mr-2"></i>考点说明</h3>
              <p class="mt-3 text-gray-700 leading-7">{{ selected.knowledgePoint }}</p>
            </div>

            <div v-if="activeTab === 1" class="bg-red-50 rounded-xl p-5">
              <h3 class="font-bold text-red-500"><i class="fas fa-exclamation-triangle mr-2"></i>易错点分析</h3>
              <p class="mt-3 text-gray-700 leading-7">
                你选择{{ selected.userAnswer }}的原因：<br/>{{ selected.errorAnalysis }}
              </p>
            </div>

            <div v-if="activeTab === 2" class="bg-green-50 rounded-xl p-5">
              <h3 class="font-bold text-green-600"><i class="fas fa-lightbulb mr-2"></i>解题逻辑</h3>
              <ol class="mt-3 space-y-2 text-gray-700 leading-7 list-decimal list-inside">
                <li v-for="(s, i) in solutionSteps(selected.solutionLogic)" :key="i">{{ s }}</li>
              </ol>
            </div>
          </div>

          <div class="flex gap-4 mt-8">
            <button
              @click="addToErrorBook(selected)"
              :class="[
                'flex-1 border rounded-xl py-3 text-sm font-medium transition-colors',
                selected.addedToErrorBook
                  ? 'bg-green-50 text-green-600 border-green-200 cursor-default'
                  : 'hover:bg-gray-50 border-gray-200'
              ]"
            >
              <i v-if="selected.addedToErrorBook" class="fas fa-check-circle mr-1"></i>
              {{ selected.addedToErrorBook ? '已加入错题本' : '加入错题本' }}
            </button>
            <button class="flex-1 bg-blue-600 text-white rounded-xl py-3 text-sm font-medium hover:bg-blue-700 transition-colors"
              @click="practiceOneMore">
              <i class="fas fa-redo mr-1"></i>再练一道
            </button>
          </div>
        </div>

        <div v-else class="py-20 text-center text-gray-300">
          <i class="fas fa-mouse-pointer text-5xl mb-4 opacity-50"></i>
          <p class="text-sm">点击左侧任意题目查看详细解析</p>
        </div>
      </section>
    </div>

    <div v-if="loading" class="flex justify-center py-20 text-gray-400">
      <i class="fas fa-spinner fa-spin mr-3 text-primary text-2xl"></i>
      <span>正在加载批改结果...</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAppStore } from '@/stores/app'
import {
  correctByPhoto,
  getCorrectionResult,
  getLatestCorrectionResult,
  addQuestionToMistake,
  type CorrectionResult,
  type QuestionItem
} from '@/api/correction'

const router = useRouter()
const appStore = useAppStore()

const loading = ref(false)
const result = ref<CorrectionResult | null>(null)
const activeFilter = ref<'all' | 'correct' | 'wrong' | 'pending'>('all')
const activeTab = ref(0)
const selected = ref<QuestionItem | null>(null)
const tabs = ['考点说明', '易错点分析', '解题逻辑']
const filters = [
  { key: 'all' as const, label: '全部' },
  { key: 'correct' as const, label: '答对' },
  { key: 'wrong' as const, label: '答错' }
]
const RADIUS = 60
const circumference = 2 * Math.PI * RADIUS

const scoreInt = computed(() => Math.round(Number(result.value?.score ?? 0)))
const scoreOffset = computed(() => {
  const total = Number(result.value?.scoreTotal ?? 100) || 100
  const ratio = Math.min(1, Math.max(0, scoreInt.value / total))
  return Math.round(circumference * (1 - ratio))
})

const filteredQuestions = computed(() => {
  const qs = result.value?.questions ?? []
  if (activeFilter.value === 'all') return qs
  return qs.filter(q => q.status === activeFilter.value)
})

function countOf(k: string) {
  const qs = result.value?.questions ?? []
  if (k === 'all') return qs.length
  return qs.filter(q => q.status === k).length
}

function statusColor(s: string) {
  if (s === 'correct') return 'text-green-500'
  if (s === 'wrong') return 'text-red-500'
  return 'text-orange-400'
}

function statusIcon(s: string) {
  if (s === 'correct') return '✓'
  if (s === 'wrong') return '✕'
  return '!'
}

function pad(i: number) {
  return i < 10 ? '0' + i : String(i)
}

function solutionSteps(logic: string | undefined) {
  if (!logic) return []
  return logic.split(/\s*[①②③④⑤⑥⑦⑧⑨⑩]\s*/).filter(Boolean).map(s => s.trim())
}

function formatTime(t?: string) {
  if (!t) return '—'
  const d = new Date(t)
  if (isNaN(d.getTime())) return t
  const pad = (n: number) => n < 10 ? '0' + n : String(n)
  return `${d.getFullYear()}-${pad(d.getMonth()+1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
}

function selectQuestion(q: QuestionItem) {
  selected.value = q
  activeTab.value = 0
}

function goBack() {
  appStore.setCurrentPage('page1')
}

async function addToErrorBook(q: QuestionItem) {
  if (q.addedToErrorBook) return
  try {
    await addQuestionToMistake({
      questionId: q.questionId,
      userAnswer: q.userAnswer,
      correctAnswer: q.correctAnswer,
      errorType: q.category
    })
    q.addedToErrorBook = true
    toast('已成功加入错题本！')
  } catch (e) {
    console.error(e)
  }
}

function practiceOneMore() {
  const wrongs = (result.value?.questions ?? []).filter(q => q.status === 'wrong')
  if (wrongs.length > 1) {
    const other = wrongs.find(q => q.index !== selected.value?.index)
    if (other) selectQuestion(other)
  }
  toast('已推荐同类练习题目')
}

function toast(msg: string) {
  const el = document.createElement('div')
  el.textContent = msg
  el.className = 'fixed top-24 left-1/2 -translate-x-1/2 bg-gray-800 text-white px-5 py-2.5 rounded-xl shadow-lg z-[9999] text-sm'
  el.style.animation = 'fadein .2s'
  document.body.appendChild(el)
  setTimeout(() => {
    el.style.opacity = '0'
    el.style.transition = '.3s'
    setTimeout(() => el.remove(), 300)
  }, 1600)
}

onMounted(async () => {
  loading.value = true
  try {
    const latest = await getLatestCorrectionResult()
    if (latest?.data) {
      result.value = latest.data
      if (result.value.questions?.length) {
        const firstWrong = result.value.questions.find(q => q.status === 'wrong') ?? result.value.questions[0]
        selectQuestion(firstWrong)
      }
    }
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
})
</script>
