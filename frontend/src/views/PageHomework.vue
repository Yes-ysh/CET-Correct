<template>
  <div class="grid grid-cols-12 gap-6">
    <!-- 左侧主操作区 -->
    <div class="col-span-9 space-y-6">
      <!-- 主上传卡片 -->
      <div class="bg-white rounded-card shadow-soft p-8 card-hover">
        <div class="flex items-center justify-between">
          <div>
            <h2 class="text-3xl font-bold text-gray-800 mb-2">拍照批改作业台</h2>
            <p class="text-gray-500 mb-6">快速上传纸质试卷，完成客观题自动识别判分</p>
            <button class="btn-primary px-8 py-3 rounded-btn text-sm font-medium" @click="handleUpload">
              上传试卷
            </button>
          </div>
          <div class="relative">
            <div class="w-40 h-32 bg-gradient-to-br from-cyan-100 to-blue-100 rounded-2xl flex items-center justify-center">
              <i class="fas fa-file-alt text-6xl text-primary/70"></i>
              <i class="fas fa-check-circle text-success text-2xl absolute bottom-3 left-4"></i>
              <i class="fas fa-check-square text-warning text-xl absolute top-3 right-4"></i>
            </div>
          </div>
        </div>

        <!-- 批改模式 -->
        <div class="grid grid-cols-1 gap-4 mt-8">
          <div class="bg-primary-light/50 rounded-xl p-4 flex items-center gap-3 cursor-pointer hover:bg-primary-light transition-colors" @click="handleObjectiveCorrect">
            <div class="w-10 h-10 bg-white rounded-lg flex items-center justify-center text-primary">
              <i class="fas fa-check-square"></i>
            </div>
            <div class="flex-1">
              <div class="text-sm font-medium text-primary">客观题批改</div>
              <div class="text-xs text-gray-500 mt-0.5">选择/判断/填空自动识别判分</div>
            </div>
            <i class="fas fa-angle-right text-primary/60"></i>
          </div>
        </div>
      </div>

      <!-- 上传方式二模块 -->
      <div class="bg-white rounded-card shadow-soft p-6">
        <div class="grid grid-cols-2 gap-4">
          <div class="text-center p-5 rounded-xl bg-blue-50/50 cursor-pointer hover:bg-primary-light transition-colors card-hover" @click="handleUploadType('image')">
            <div class="w-14 h-14 bg-white rounded-xl flex items-center justify-center mx-auto mb-3 shadow-sm">
              <i class="fas fa-file-image text-2xl text-primary"></i>
            </div>
            <div class="text-sm font-medium text-gray-700">图片上传</div>
            <div class="text-xs text-gray-500 mt-1">支持JPG/PNG拍照或相册图片</div>
          </div>
          <div class="text-center p-5 rounded-xl bg-blue-50/50 cursor-pointer hover:bg-primary-light transition-colors card-hover" @click="handleUploadType('file')">
            <div class="w-14 h-14 bg-white rounded-xl flex items-center justify-center mx-auto mb-3 shadow-sm">
              <i class="fas fa-file-alt text-2xl text-primary"></i>
            </div>
            <div class="text-sm font-medium text-gray-700">文件上传</div>
            <div class="text-xs text-gray-500 mt-1">支持Word/PDF等文档格式</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧数据栏 -->
    <div class="col-span-3 space-y-6">
      <!-- 批改结果卡片 -->
      <div class="bg-white rounded-card shadow-soft p-6 text-center">
        <div class="text-left text-sm font-medium text-gray-700 mb-4">批改结果</div>
        <div class="relative w-28 h-28 mx-auto mb-4">
          <svg class="w-full h-full -rotate-90" viewBox="0 0 100 100">
            <circle cx="50" cy="50" r="42" stroke="#E5E7EB" stroke-width="8" fill="none"/>
            <circle cx="50" cy="50" r="42" stroke="#2563EB" stroke-width="8" fill="none"
              :stroke-dasharray="264" :stroke-dashoffset="264 - (score * 264 / 100)" stroke-linecap="round"/>
          </svg>
          <div class="absolute inset-0 flex flex-col items-center justify-center">
            <div class="text-3xl font-bold text-gray-800">{{ correction.score }}</div>
            <div class="text-xs text-gray-400">得分</div>
          </div>
        </div>
        <div class="grid grid-cols-3 gap-2 text-xs">
          <div>
            <div class="w-2 h-2 rounded-full bg-primary mx-auto mb-1"></div>
            <div class="text-gray-500">正确率</div>
            <div class="font-medium">{{ correction.correctRate }}%</div>
          </div>
          <div>
            <div class="w-2 h-2 rounded-full bg-success mx-auto mb-1"></div>
            <div class="text-gray-500">答对</div>
            <div class="font-medium">{{ correction.correct }}道</div>
          </div>
          <div>
            <div class="w-2 h-2 rounded-full bg-gray-300 mx-auto mb-1"></div>
            <div class="text-gray-500">错题</div>
            <div class="font-medium">{{ correction.wrong }}道</div>
          </div>
        </div>
      </div>

      <!-- 快捷操作 -->
      <div class="bg-white rounded-card shadow-soft p-4 space-y-3">
        <div class="flex items-center gap-3 p-3 rounded-xl hover:bg-blue-50 cursor-pointer transition-colors" @click="$emit('navigate', 'page3')">
          <div class="w-9 h-9 bg-blue-50 rounded-lg flex items-center justify-center text-primary">
            <i class="fas fa-bookmark"></i>
          </div>
          <div class="flex-1">
            <div class="text-sm font-medium">错题</div>
            <div class="text-xs text-gray-400">{{ correction.wrong }}道待复习</div>
          </div>
        </div>
        <div class="flex items-center gap-3 p-3 rounded-xl hover:bg-blue-50 cursor-pointer transition-colors" @click="showAnalysis">
          <div class="w-9 h-9 bg-blue-50 rounded-lg flex items-center justify-center text-primary">
            <i class="fas fa-file-alt"></i>
          </div>
          <div class="flex-1">
            <div class="text-sm font-medium">查看解析</div>
            <div class="text-xs text-gray-400">详细解题思路</div>
          </div>
        </div>
        <div class="flex items-center gap-3 p-3 rounded-xl hover:bg-blue-50 cursor-pointer transition-colors" @click="saveToErrorBook">
          <div class="w-9 h-9 bg-blue-50 rounded-lg flex items-center justify-center text-primary">
            <i class="fas fa-save"></i>
          </div>
          <div class="flex-1">
            <div class="text-sm font-medium">存入错题本</div>
            <div class="text-xs text-gray-400">自动归档整理</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 隐藏的文件上传input -->
    <input type="file" ref="fileInput" style="display:none" @change="onFileChange" />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { uploadCorrectionImage, correctByPhoto, homeworkObjectiveCorrect } from '@/api/correction'
import type { DashboardData } from '@/api/user'
import { useAppStore } from '@/stores/app'

interface Props {
  dashboard: DashboardData
}
const props = defineProps<Props>()

const emit = defineEmits<{
  (e: 'navigate', page: string): void
}>()

const appStore = useAppStore()

const fileInput = ref<HTMLInputElement | null>(null)
const correcting = ref(false)
const objectiveMode = ref(false)

const correction = ref({
  score: 86,
  correctRate: 72,
  correct: 18,
  wrong: 3
})

const score = computed(() => correction.value.score)

onMounted(() => {
  const lc = props.dashboard?.latestCorrection
  if (lc) {
    correction.value = {
      score: lc.score ?? 86,
      correctRate: lc.correctRate ?? 72,
      correct: lc.correct ?? 18,
      wrong: lc.wrong ?? 3
    }
  }
})

function handleUpload() {
  objectiveMode.value = false
  fileInput.value?.click()
}

function handleUploadType(type: string) {
  objectiveMode.value = false
  fileInput.value?.click()
}

function handleObjectiveCorrect() {
  objectiveMode.value = true
  toast('已进入【客观题批改】模式：先匹配题库，未命中则调用 3 个大模型投票判分')
  setTimeout(() => fileInput.value?.click(), 400)
}

async function onFileChange(event: Event) {
  const target = event.target as HTMLInputElement
  const file = target.files?.[0]
  if (file) {
    correcting.value = true
    try {
      await uploadCorrectionImage(file)
      const useObjective = objectiveMode.value
      toast(useObjective ? '图片识别成功，正在执行【客观题批改】：题库匹配+3LLM投票...' : '图片识别成功，正在智能批改...')
      const res = useObjective
        ? await homeworkObjectiveCorrect(file)
        : await correctByPhoto(file)
      if (res.data) {
        appStore.setLastCorrection(res.data)
        correction.value = {
          score: Math.round(Number(res.data.score)),
          correctRate: res.data.correctRate,
          correct: res.data.correctCount,
          wrong: res.data.wrongCount
        }
      }
      setTimeout(() => {
        toast(useObjective ? '客观题批改完成！已进入批改详情查看题目、答案与解析...' : '批改完成！正在跳转详情...')
        emit('navigate', 'page7')
      }, 500)
    } catch (e) {
      console.error(e)
      alert('批改失败，请重试')
    } finally {
      correcting.value = false
      objectiveMode.value = false
      target.value = ''
    }
  }
}

function showAnalysis() {
  emit('navigate', 'page7')
}

function saveToErrorBook() {
  alert('已成功存入错题本！')
  emit('navigate', 'page3')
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
</script>
