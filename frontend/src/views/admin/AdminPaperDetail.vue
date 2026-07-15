<template>
  <div>
    <button class="text-sm text-primary mb-4 hover:underline" @click="$emit('back')">
      <i class="fas fa-arrow-left mr-1"></i>返回试卷列表
    </button>
    <h2 class="text-lg font-semibold text-gray-800 mb-4">试卷题目详情</h2>
    <div class="space-y-4">
      <div
        v-for="(q, idx) in questions"
        :key="q.id"
        class="bg-white rounded-xl border border-gray-200 p-5 shadow-sm"
      >
        <div class="flex items-center gap-2 mb-3">
          <span class="text-xs bg-gray-100 text-gray-600 px-2 py-1 rounded">#{{ idx + 1 }}</span>
          <span class="text-xs bg-primary/10 text-primary px-2 py-1 rounded">{{ q.category }}</span>
          <span class="text-xs text-gray-400">满分 {{ q.score }}</span>
        </div>
        <div v-if="!editingId || editingId !== q.id">
          <div class="text-sm font-medium mb-1">{{ q.title }}</div>
          <div v-if="q.content" class="text-xs text-gray-500 mb-2 whitespace-pre-wrap">{{ q.content }}</div>
          <div class="text-xs text-gray-600">答案：{{ q.answer || '-' }}</div>
          <button class="text-xs text-primary mt-2 hover:underline" @click="startEdit(q)">编辑内容</button>
        </div>
        <div v-else class="space-y-2">
          <input v-model="editForm.title" class="w-full border rounded-lg px-3 py-2 text-sm" placeholder="题干">
          <textarea v-model="editForm.content" class="w-full border rounded-lg px-3 py-2 text-sm h-20" placeholder="材料/内容" />
          <textarea v-model="editForm.options" class="w-full border rounded-lg px-3 py-2 text-sm h-16" placeholder="选项" />
          <input v-model="editForm.answer" class="w-full border rounded-lg px-3 py-2 text-sm" placeholder="答案">
          <textarea v-model="editForm.analysis" class="w-full border rounded-lg px-3 py-2 text-sm h-16" placeholder="解析" />
          <div class="flex gap-2">
            <button class="px-3 py-1 bg-primary text-white text-sm rounded-lg" @click="saveEdit(q.id!)">保存</button>
            <button class="px-3 py-1 text-gray-500 text-sm" @click="editingId = null">取消</button>
          </div>
        </div>
      </div>
      <div v-if="!questions.length" class="text-center py-12 text-gray-400">该试卷暂无题目</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watch } from 'vue'
import { getPaperQuestions, updateQuestion } from '@/api/admin'
import type { Question } from '@/api/question'

const props = defineProps<{ paperId: number }>()
defineEmits<{ back: [] }>()

const questions = ref<Question[]>([])
const editingId = ref<number | null>(null)
const editForm = reactive({ title: '', content: '', options: '', answer: '', analysis: '' })

async function load() {
  const res = await getPaperQuestions(props.paperId)
  questions.value = res.data ?? []
}

function startEdit(q: Question) {
  editingId.value = q.id!
  editForm.title = q.title || ''
  editForm.content = q.content || ''
  editForm.options = q.options || ''
  editForm.answer = q.answer || ''
  editForm.analysis = q.analysis || ''
}

async function saveEdit(id: number) {
  const original = questions.value.find(q => q.id === id)
  if (!original) return
  try {
    await updateQuestion(id, { ...original, ...editForm })
    editingId.value = null
    await load()
  } catch (e: any) {
    alert(e?.message || '保存失败')
  }
}

watch(() => props.paperId, load)
onMounted(load)
</script>
