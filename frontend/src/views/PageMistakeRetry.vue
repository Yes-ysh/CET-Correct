<template>
  <div>
    <div class="flex items-center justify-between mb-6">
      <div class="flex items-center gap-4">
        <button class="text-gray-400 hover:text-primary transition-colors" @click="goBack">
          <i class="fas fa-arrow-left text-xl"></i>
        </button>
        <div>
          <h1 class="text-xl font-bold">错题重做</h1>
        </div>
      </div>
      <div v-if="task" class="text-sm text-gray-500">
        {{ task.taskTitle }}
      </div>
    </div>

    <div v-if="task" class="space-y-6">
      <div class="bg-white rounded-3xl p-6 shadow-sm">
        <div class="flex justify-between items-center">
          <div>
            <h1 class="text-2xl font-bold">{{ task.taskTitle }}</h1>
            <p class="text-gray-400 mt-2">{{ task.taskSubtitle }}</p>
          </div>
          <div class="text-right">
            <p>第 {{ pad(task.currentIndex) }} / {{ pad(task.totalCount) }} 题</p>
            <div class="w-48 bg-gray-200 h-2 rounded-full mt-3">
              <div class="bg-blue-600 h-2 rounded-full transition-all duration-500"
                   :style="{ width: task.progress + '%' }"></div>
            </div>
          </div>
        </div>
      </div>

      <div class="grid grid-cols-[1.2fr_0.8fr] gap-6">
        <section class="bg-white rounded-3xl p-8 shadow-sm">
          <div class="flex justify-between">
            <h2 class="font-bold text-xl"><i class="fas fa-file-alt mr-2"></i>{{ task.passageTitle }}</h2>
            <span class="bg-blue-50 text-blue-600 px-3 py-1 rounded-full text-sm">
              <i class="fas fa-magic mr-1"></i>AI辅助阅读
            </span>
          </div>

          <div class="mt-6 leading-9 text-gray-700 text-lg whitespace-pre-line">
            {{ task.passageContent }}
          </div>

          <div class="mt-8 bg-blue-50 rounded-xl p-5">
            <h3 class="font-bold text-blue-600"><i class="fas fa-robot mr-2"></i>AI阅读助手</h3>
            <div class="mt-4 space-y-3">
              <div v-for="(v, i) in task.vocabHints" :key="i"
                   class="bg-white rounded-lg p-3 hover:bg-blue-100/50 transition-colors cursor-pointer">
                <b class="text-gray-800">{{ v.phrase }}</b>
                <p class="text-sm text-gray-500 mt-0.5">{{ v.meaning }}</p>
              </div>
            </div>
          </div>
        </section>

        <section class="bg-white rounded-3xl p-8 shadow-sm">
          <h2 class="font-bold text-xl">Question</h2>
          <div class="mt-6 leading-8 text-gray-800 text-base">
            {{ task.questionStem }}
          </div>

          <div class="mt-8 space-y-4">
            <label
              v-for="(opt, idx) in task.options"
              :key="idx"
              @click="selectOption(opt.charAt(0))"
              :class="[
                'block border rounded-xl p-5 cursor-pointer transition-all',
                selected === opt.charAt(0)
                  ? 'border-blue-500 bg-blue-50 shadow-md ring-1 ring-blue-200'
                  : 'hover:border-blue-500 border-gray-200 bg-white',
                submitted && opt.startsWith(task.correctAnswer + '.')
                  ? 'border-green-500 bg-green-50'
                  : '',
                submitted && selected === opt.charAt(0) && selected !== task.correctAnswer
                  ? 'border-red-500 bg-red-50'
                  : ''
              ]"
            >
              <div class="flex items-start gap-3">
                <input
                  type="radio"
                  name="answer"
                  class="mt-1 accent-blue-600"
                  :checked="selected === opt.charAt(0)"
                  disabled="submitted"
                />
                <span class="flex-1 text-gray-700 leading-7">{{ opt }}</span>
                <i v-if="submitted && opt.startsWith(task.correctAnswer + '.')"
                   class="fas fa-check-circle text-green-600 mt-1"></i>
                <i v-if="submitted && selected === opt.charAt(0) && selected !== task.correctAnswer"
                   class="fas fa-times-circle text-red-500 mt-1"></i>
              </div>
            </label>
          </div>

          <button
            v-if="!submitted"
            :disabled="!selected"
            @click="submitAnswer"
            :class="[
              'mt-10 w-full rounded-xl py-4 text-lg font-medium transition-colors',
              selected
                ? 'bg-blue-600 hover:bg-blue-700 text-white'
                : 'bg-gray-200 text-gray-400 cursor-not-allowed'
            ]"
          >
            {{ submitting ? '提交中...' : '提交答案' }}
          </button>
          <button
            v-else
            @click="goBack"
            class="mt-10 w-full bg-gray-800 hover:bg-gray-900 text-white rounded-xl py-4 text-lg font-medium transition-colors"
          >
            <i class="fas fa-list mr-2"></i>返回错题本
          </button>
        </section>
      </div>

      <div
        v-if="submitResult"
        class="bg-white rounded-3xl mt-6 p-8 shadow-sm"
        :class="submitResult.correct ? '' : ''"
      >
        <h2 class="text-xl font-bold"
            :class="submitResult.correct ? 'text-green-600' : 'text-red-500'">
          <i :class="submitResult.correct ? 'fas fa-check-circle' : 'fas fa-redo'" class="mr-2"></i>
          {{ submitResult.correct ? '🎉 回答正确！AI复盘完成' : '💡 回答错误，AI复盘完成' }}
        </h2>

        <div class="grid grid-cols-4 gap-5 mt-6">
          <div class="bg-red-50 rounded-xl p-5">
            <p class="text-sm text-gray-500 mb-1">你的答案</p>
            <h2 class="text-3xl text-red-500 font-bold">{{ selected || '—' }}</h2>
          </div>
          <div class="bg-green-50 rounded-xl p-5">
            <p class="text-sm text-gray-500 mb-1">正确答案</p>
            <h2 class="text-3xl text-green-600 font-bold">{{ task.correctAnswer }}</h2>
          </div>
          <div class="bg-blue-50 rounded-xl p-5">
            <p class="text-sm text-gray-500 mb-1">掌握度</p>
            <h2 class="text-2xl tracking-wider">{{ submitResult.masteryLevel }}</h2>
          </div>
          <div class="bg-purple-50 rounded-xl p-5">
            <p class="text-sm text-gray-500 mb-1">能力提升</p>
            <h2 class="text-3xl font-bold text-purple-600">+{{ submitResult.abilityGain }}</h2>
          </div>
        </div>

        <div class="mt-6 bg-yellow-50 rounded-xl p-5">
          <h3 class="font-bold"><i class="fas fa-lightbulb text-yellow-500 mr-2"></i>AI建议</h3>
          <p class="mt-3 leading-7 text-gray-700">
            {{ submitResult.aiSuggestion }}
          </p>
        </div>

        <div v-if="submitResult.removedFromBook"
             class="mt-4 text-sm text-green-600 bg-green-50 rounded-xl p-4 flex items-center">
          <i class="fas fa-check-circle mr-2"></i>
          本题已掌握，自动从错题本移除
        </div>

        <div class="flex gap-4 mt-6">
          <button @click="tryAgain"
                  class="flex-1 border border-gray-200 bg-white py-3 rounded-xl font-medium hover:border-primary hover:text-primary transition-colors">
            <i class="fas fa-redo mr-1"></i>再练一次
          </button>
          <button @click="nextQuestion"
                  class="flex-1 bg-blue-600 hover:bg-blue-700 text-white py-3 rounded-xl font-medium transition-colors">
            <i class="fas fa-forward mr-1"></i>下一题
          </button>
        </div>
      </div>
    </div>

    <div v-else class="flex justify-center py-20 text-gray-400">
      <i class="fas fa-spinner fa-spin mr-3 text-primary text-2xl"></i>
      <span>正在加载重做题目...</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useAppStore } from '@/stores/app'
import {
  startRetryMistake,
  submitRetryMistake,
  errorBookRouter,
  type RetryQuestion,
  type RetrySubmitResult
} from '@/api/errorQuestion'

const appStore = useAppStore()

const task = ref<RetryQuestion | null>(null)
const selected = ref<string | null>(null)
const submitted = ref(false)
const submitting = ref(false)
const submitResult = ref<RetrySubmitResult | null>(null)

function pad(n: number) {
  return n < 10 ? '0' + n : String(n)
}

function selectOption(opt: string) {
  if (submitted.value) return
  selected.value = opt
}

function goBack() {
  appStore.setCurrentPage('page3')
}

async function submitAnswer() {
  if (!task.value || !selected.value) return
  submitting.value = true
  try {
    const res = await submitRetryMistake(task.value.mistakeId, selected.value)
    if (res.data) {
      submitted.value = true
      submitResult.value = res.data
    }
  } catch (e) {
    console.error(e)
  } finally {
    submitting.value = false
  }
}

function tryAgain() {
  submitted.value = false
  submitResult.value = null
  selected.value = null
}

function nextQuestion() {
  toast('已加载下一道相似错题')
  try {
    startRetryMistake((task.value?.mistakeId || 1) + 1).then(res => {
      if (res.data) {
        task.value = res.data
        submitted.value = false
        submitResult.value = null
        selected.value = null
      }
    })
  } catch (e) {
    console.error(e)
  }
}

function toast(msg: string) {
  const el = document.createElement('div')
  el.textContent = msg
  el.className = 'fixed top-24 left-1/2 -translate-x-1/2 bg-gray-800 text-white px-5 py-2.5 rounded-xl shadow-lg z-[9999] text-sm'
  document.body.appendChild(el)
  setTimeout(() => {
    el.style.opacity = '0'
    el.style.transition = '.3s'
    setTimeout(() => el.remove(), 300)
  }, 1600)
}

onMounted(async () => {
  try {
    const id = errorBookRouter.currentMistakeId || 1
    const res = await startRetryMistake(id)
    if (res.data) task.value = res.data
  } catch (e) {
    console.error(e)
  }
})
</script>
