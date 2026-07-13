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
              <p class="mt-4 text-gray-600">正确率：<b class="text-primary">{{ totalQuestions > 0 ? (result?.correctRate ?? 0) : 0 }}%</b></p>
              <p class="mt-1 text-gray-600">用时：{{ totalQuestions > 0 ? (result?.timeUsedMinutes ?? 0) : 0 }}分钟</p>
              <p class="mt-1 text-gray-500 text-sm">评级：<span class="text-primary font-medium">{{ totalQuestions > 0 ? (result?.level ?? '未识别') : '未识别' }}</span></p>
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
          <div class="flex items-end justify-between mb-5">
            <div>
              <h2 class="text-xl font-bold">题目列表</h2>
              <p class="text-sm text-gray-500 mt-2">
                <i class="fas fa-list-ol mr-1 text-primary"></i>
                本次识别共识别到
                <b v-if="totalQuestions > 0" class="text-primary">{{ totalQuestions }}</b>
                <b v-else class="text-gray-500">无</b>
                道题目
                <template v-if="totalQuestions > 0">，按顺序排列：<span class="text-xs text-gray-400">{{ sequenceSummary }}</span></template>
              </p>
            </div>
          </div>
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
            <template v-if="filteredQuestions.length > 0">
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
                    {{ q.index }} {{ statusIcon(q.status) }}
                  </span>
                  <b class="ml-4">{{ q.title }}</b>
                  <p class="text-gray-400 text-sm mt-2 ml-8" :class="!knowledgeOf(q)?.matched ? 'italic' : ''">
                    考点：{{ displayKnowledgePoint(q) }}
                    <span v-if="knowledgeOf(q)?.matched" class="text-green-500 text-xs">(匹配度 {{ (knowledgeOf(q)!.score * 100).toFixed(0) }}%)</span>
                  </p>
                </div>
                <div class="text-right text-sm flex-shrink-0 ml-4" v-if="q.status !== 'wrong'">
                  <div class="text-gray-600">我的答案 <b>{{ q.userAnswer }}</b></div>
                  <div class="text-gray-600 mt-1">正确答案 <b class="text-green-600">{{ q.correctAnswer }}</b></div>
                </div>
                <div class="text-red-500 font-medium flex-shrink-0 flex items-center ml-4" v-else>
                  查看解析 <i class="fas fa-chevron-right ml-2 text-xs"></i>
                </div>
              </div>
            </template>
            <div v-else class="py-16 text-center text-gray-400 italic">
              <i class="fas fa-inbox text-4xl mb-4 opacity-40"></i>
              <p class="text-sm">无</p>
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
            <p v-if="questionContentAvailable(selected)" class="text-gray-600 mt-3 leading-7">{{ displayQuestionContent(selected) }}</p>
            <p v-else class="text-gray-500 italic mt-3 leading-7">暂无</p>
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
              <template v-if="knowledgeOf(selected)?.matched">
                <p class="mt-3 text-gray-700 leading-7">{{ displayKnowledgePoint(selected!) }}</p>
                <p class="mt-2 text-xs text-green-600"><i class="fas fa-check-circle mr-1"></i>已匹配数据库原题，相似度 {{ (knowledgeOf(selected)!.score * 100).toFixed(0) }}%</p>
              </template>
              <p v-else class="mt-3 italic text-gray-500 leading-7">暂无</p>
            </div>

            <div v-if="activeTab === 1" class="bg-red-50 rounded-xl p-5">
              <h3 class="font-bold text-red-500"><i class="fas fa-exclamation-triangle mr-2"></i>易错点分析</h3>
              <template v-if="knowledgeOf(selected)?.matched">
                <p class="mt-3 text-gray-700 leading-7">
                  {{ displayErrorAnalysis(selected!) }}
                </p>
              </template>
              <p v-else class="mt-3 italic text-gray-500 leading-7">暂无</p>
            </div>

            <div v-if="activeTab === 2" class="bg-green-50 rounded-xl p-5">
              <h3 class="font-bold text-green-600"><i class="fas fa-lightbulb mr-2"></i>解题逻辑</h3>
              <template v-if="knowledgeOf(selected)?.matched">
                <ol class="mt-3 space-y-2 text-gray-700 leading-7 list-decimal list-inside">
                  <li v-for="(s, i) in solutionSteps(displaySolutionLogic(selected!))" :key="i">{{ s }}</li>
                </ol>
              </template>
              <p v-else class="mt-3 italic text-gray-500 leading-7">暂无</p>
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
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useAppStore } from '@/stores/app'
import {
  correctByPhoto,
  getCorrectionResult,
  getLatestCorrectionResult,
  addQuestionToMistake,
  matchKnowledgeBatch,
  type CorrectionResult,
  type QuestionItem,
  type MatchKnowledge
} from '@/api/correction'

const router = useRouter()
const appStore = useAppStore()

const loading = ref(false)
const result = ref<CorrectionResult | null>(null)
const activeFilter = ref<'all' | 'correct' | 'wrong' | 'pending'>('all')
const activeTab = ref(0)
const selected = ref<QuestionItem | null>(null)
const knowledgeMap = ref<Record<string, MatchKnowledge>>({})
const tabs = ['考点说明', '易错点分析', '解题逻辑']
const filters = [
  { key: 'all' as const, label: '全部' },
  { key: 'correct' as const, label: '答对' },
  { key: 'wrong' as const, label: '答错' },
  { key: 'pending' as const, label: '待提升' }
]
const RADIUS = 60
const circumference = 2 * Math.PI * RADIUS

const scoreInt = computed(() => {
  if (totalQuestions.value <= 0) return 0
  return Math.round(Number(result.value?.score ?? 0))
})
const scoreOffset = computed(() => {
  if (totalQuestions.value <= 0) return Math.round(circumference)
  const total = Number(result.value?.scoreTotal ?? 100) || 100
  const ratio = Math.min(1, Math.max(0, scoreInt.value / total))
  return Math.round(circumference * (1 - ratio))
})

const filteredQuestions = computed(() => {
  const qs = result.value?.questions ?? []
  if (activeFilter.value === 'all') return qs
  return qs.filter(q => q.status === activeFilter.value)
})

const totalQuestions = computed(() => {
  const explicit = Number(result.value?.totalCount)
  if (Number.isFinite(explicit) && explicit > 0) return explicit
  const n = result.value?.questions?.length ?? 0
  return Math.max(0, Number.isFinite(n) ? n : 0)
})

const sequenceSummary = computed(() => {
  const n = totalQuestions.value
  if (n <= 0) return ''
  if (n <= 12) return Array.from({ length: n }, (_, i) => i + 1).join('、')
  return `1、2、3 … ${n}`
})

function countOf(k: string) {
  if (k === 'all') return totalQuestions.value
  const qs = result.value?.questions ?? []
  if (qs.length > 0) return qs.filter(q => q.status === k).length
  if (k === 'correct') return Number(result.value?.correctCount ?? 0) || 0
  if (k === 'wrong') return Number(result.value?.wrongCount ?? 0) || 0
  if (k === 'pending') return Number(result.value?.pendingCount ?? 0) || 0
  return 0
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

function getStem(q: QuestionItem): string {
  return (q.questionStem || q.questionContent || '').trim()
}

function knowledgeOf(q: QuestionItem | null): MatchKnowledge | undefined {
  if (!q) return undefined
  return knowledgeMap.value[getStem(q)]
}

function displayKnowledgePoint(q: QuestionItem): string {
  const k = knowledgeOf(q)
  if (!k || !k.matched) return '暂无'
  return k.knowledgePoint || '暂无'
}

function displayErrorAnalysis(q: QuestionItem): string {
  const k = knowledgeOf(q)
  if (!k || !k.matched) return '暂无'
  return k.errorAnalysis || '暂无'
}

function displaySolutionLogic(q: QuestionItem): string {
  const k = knowledgeOf(q)
  if (!k || !k.matched) return '暂无'
  return k.solutionLogic || '暂无'
}

function displayQuestionContent(q: QuestionItem | null | undefined): string {
  if (!q) return '暂无'
  const s = (q.questionContent ?? q.questionStem ?? '').trim()
  return s.length > 0 ? s : '暂无'
}

function questionContentAvailable(q: QuestionItem | null | undefined): boolean {
  return displayQuestionContent(q) !== '暂无'
}

async function refreshKnowledgeMap() {
  const qs = result.value?.questions || []
  if (!qs.length) return
  const stems = Array.from(new Set(qs.map(getStem).filter(Boolean)))
  if (!stems.length) return
  try {
    const res = await matchKnowledgeBatch(stems)
    if (res?.data) knowledgeMap.value = res.data
  } catch (e) {
    console.error('[matchKnowledgeBatch] failed:', e)
  }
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
    let loaded: CorrectionResult | null = null
    if (appStore.lastCorrection && (appStore.lastCorrection.totalCount ?? 0) > 0) {
      loaded = appStore.lastCorrection
    } else {
      const latest = await getLatestCorrectionResult()
      if (latest?.data) loaded = latest.data
    }
    if (loaded) {
      result.value = loaded
      await refreshKnowledgeMap()
      if ((loaded.questions?.length ?? 0) > 0) {
        const firstWrong = loaded.questions.find(q => q.status === 'wrong')
          ?? loaded.questions.find(q => q.status === 'pending')
          ?? loaded.questions[0]
        selectQuestion(firstWrong)
      } else {
        selected.value = null
      }
    }
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
})

watch(() => appStore.lastCorrection, async (newVal) => {
  if (newVal) {
    result.value = newVal
    await refreshKnowledgeMap()
    if ((newVal.questions?.length ?? 0) > 0) {
      const firstWrong = newVal.questions.find(q => q.status === 'wrong')
        ?? newVal.questions.find(q => q.status === 'pending')
        ?? newVal.questions[0]
      selectQuestion(firstWrong)
    }
  }
}, { immediate: false })
</script>
