<template>
  <div class="relative min-h-[60vh]">
    <h2 class="text-lg font-semibold text-gray-800 mb-4">试卷管理</h2>
    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4 pb-16">
      <div
        v-for="p in papers"
        :key="p.id"
        class="bg-white rounded-xl border border-gray-200 p-5 shadow-sm hover:shadow-md transition-shadow cursor-pointer flex"
        @click="$emit('view-paper', p.id)"
      >
        <div class="flex-1 min-w-0">
          <div class="font-medium text-gray-800 truncate mb-2">{{ p.title }}</div>
          <div class="text-xs text-gray-400 mb-2">{{ p.paperType }} · {{ p.isCet4 ? '四级' : '六级' }} · {{ p.questionCount }} 题</div>
          <div class="flex flex-wrap gap-1">
            <span
              v-for="(cnt, type) in p.typeSummary"
              :key="type"
              class="text-xs bg-blue-50 text-primary px-2 py-0.5 rounded-full"
            >{{ type }}×{{ cnt }}</span>
          </div>
        </div>
        <button
          class="ml-3 self-start text-red-400 hover:text-red-600 border border-red-200 rounded-lg px-3 py-1 text-xs hover:bg-red-50"
          @click.stop="removePaper(p)"
        >删除</button>
      </div>
    </div>

    <!-- 添加按钮 -->
    <button
      class="fixed bottom-8 right-8 w-14 h-14 bg-primary text-white rounded-full shadow-lg hover:shadow-xl text-2xl flex items-center justify-center"
      @click="showCreate = true"
    >+</button>

    <!-- 创建试卷弹窗 -->
    <div v-if="showCreate" class="fixed inset-0 bg-black/40 flex items-center justify-center z-50" @click.self="showCreate = false">
      <div class="bg-white rounded-xl p-6 w-full max-w-lg shadow-xl">
        <h3 class="font-semibold mb-4">添加试卷</h3>
        <div class="space-y-4">
          <div>
            <label class="text-sm text-gray-600">试卷名称</label>
            <input v-model="createForm.title" class="w-full mt-1 border rounded-lg px-3 py-2" placeholder="如：2024年12月六级真题">
          </div>
          <div>
            <label class="text-sm text-gray-600">类型</label>
            <input v-model="createForm.paperType" class="w-full mt-1 border rounded-lg px-3 py-2" placeholder="系统卷">
          </div>
          <div>
            <label class="text-sm text-gray-600">考试级别</label>
            <select v-model="createForm.isCet4" class="w-full mt-1 border rounded-lg px-3 py-2">
              <option :value="0">六级</option>
              <option :value="1">四级</option>
            </select>
          </div>
        </div>
        <div class="flex justify-end gap-3 mt-6">
          <button class="px-4 py-2 text-gray-600" @click="showCreate = false">取消</button>
          <button class="px-4 py-2 bg-primary text-white rounded-lg" @click="handleCreate">下一步：添加题目</button>
        </div>
      </div>
    </div>

    <!-- 添加题目向导 -->
    <div v-if="wizardPaperId" class="fixed inset-0 bg-black/40 flex items-center justify-center z-50" @click.self="closeWizard">
      <div class="bg-white rounded-xl p-6 w-full max-w-2xl shadow-xl max-h-[85vh] overflow-y-auto">
        <h3 class="font-semibold mb-1">按题型添加题目</h3>
        <p class="text-xs text-gray-400 mb-4">当前题型：{{ cetTypes[wizardStep] }}（{{ wizardStep + 1 }}/{{ cetTypes.length }}）</p>
        <div class="space-y-3">
          <div>
            <label class="text-sm text-gray-600">题干 / 标题</label>
            <textarea v-model="qForm.title" class="w-full mt-1 border rounded-lg px-3 py-2 h-20" />
          </div>
          <div v-if="needsContent">
            <label class="text-sm text-gray-600">阅读材料 / 原文</label>
            <textarea v-model="qForm.content" class="w-full mt-1 border rounded-lg px-3 py-2 h-24" />
          </div>
          <div v-if="needsOptions">
            <label class="text-sm text-gray-600">选项（JSON 或 A|B|C|D 格式）</label>
            <textarea v-model="qForm.options" class="w-full mt-1 border rounded-lg px-3 py-2 h-16" />
          </div>
          <div class="grid grid-cols-2 gap-3">
            <div>
              <label class="text-sm text-gray-600">参考答案</label>
              <input v-model="qForm.answer" class="w-full mt-1 border rounded-lg px-3 py-2" />
            </div>
            <div>
              <label class="text-sm text-gray-600">满分</label>
              <input v-model.number="qForm.score" type="number" class="w-full mt-1 border rounded-lg px-3 py-2" />
            </div>
          </div>
          <div>
            <label class="text-sm text-gray-600">解析</label>
            <textarea v-model="qForm.analysis" class="w-full mt-1 border rounded-lg px-3 py-2 h-16" />
          </div>
        </div>
        <div class="flex justify-between mt-6">
          <button class="text-gray-500" @click="closeWizard">跳过并完成</button>
          <div class="flex gap-2">
            <button class="px-4 py-2 border rounded-lg" @click="addCurrentQuestion">添加本题</button>
            <button class="px-4 py-2 bg-primary text-white rounded-lg" @click="nextStep">下一题型</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { getPapers, createPaper, deletePaper, addPaperQuestion, getCetTypes, type AdminPaper } from '@/api/admin'

defineEmits<{ 'view-paper': [id: number] }>()

const papers = ref<AdminPaper[]>([])
const showCreate = ref(false)
const wizardPaperId = ref<number | null>(null)
const wizardStep = ref(0)
const cetTypes = ref<string[]>(['作文', '听力', '选词填空', '段落匹配', '仔细阅读', '翻译'])

const createForm = reactive({ title: '', paperType: '系统卷', isCet4: 0 })
const qForm = reactive({
  title: '', content: '', options: '', answer: '', analysis: '', score: 10 as number
})

const currentType = computed(() => cetTypes.value[wizardStep.value] || '作文')
const needsContent = computed(() => ['仔细阅读', '段落匹配', '选词填空', '翻译', '作文'].includes(currentType.value))
const needsOptions = computed(() => ['听力', '仔细阅读', '选词填空'].includes(currentType.value))

const defaultScores: Record<string, number> = {
  '作文': 15, '听力': 7.1, '选词填空': 3.55, '段落匹配': 7.1, '仔细阅读': 14.2, '翻译': 106.5
}

async function load() {
  const res = await getPapers()
  papers.value = res.data ?? []
}

async function removePaper(p: AdminPaper) {
  if (!confirm(`确定删除试卷「${p.title}」？`)) return
  await deletePaper(p.id)
  await load()
}

async function handleCreate() {
  if (!createForm.title.trim()) return alert('请输入试卷名称')
  const res = await createPaper({ ...createForm })
  if (res.data?.id) {
    showCreate.value = false
    wizardPaperId.value = res.data.id
    wizardStep.value = 0
    resetQForm()
    await load()
  }
}

function resetQForm() {
  const t = currentType.value
  qForm.title = ''
  qForm.content = ''
  qForm.options = ''
  qForm.answer = ''
  qForm.analysis = ''
  qForm.score = defaultScores[t] ?? 10
}

async function addCurrentQuestion() {
  if (!wizardPaperId.value) return
  await addPaperQuestion(wizardPaperId.value, {
    category: currentType.value,
    type: currentType.value,
    title: qForm.title,
    content: qForm.content,
    options: qForm.options,
    answer: qForm.answer,
    analysis: qForm.analysis,
    score: qForm.score
  })
  alert('题目已添加')
  resetQForm()
}

function nextStep() {
  if (wizardStep.value < cetTypes.value.length - 1) {
    wizardStep.value++
    resetQForm()
  } else {
    closeWizard()
  }
}

function closeWizard() {
  wizardPaperId.value = null
  createForm.title = ''
  load()
}

onMounted(async () => {
  try {
    const res = await getCetTypes()
    if (res.data?.length) cetTypes.value = res.data
  } catch (e) {}
  load()
})
</script>
