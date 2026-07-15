<template>
  <div>
    <h2 class="text-lg font-semibold text-gray-800 mb-6">数据仪表盘</h2>
    <div class="grid grid-cols-1 md:grid-cols-3 gap-4 mb-6">
      <div class="bg-white rounded-xl border border-gray-200 p-6 shadow-sm">
        <div class="text-sm text-gray-500 mb-2">用户总数</div>
        <div class="text-3xl font-bold text-primary">{{ stats?.userCount ?? '-' }}</div>
      </div>
      <div class="bg-white rounded-xl border border-gray-200 p-6 shadow-sm">
        <div class="text-sm text-gray-500 mb-2">试卷总数</div>
        <div class="text-3xl font-bold text-green-600">{{ stats?.paperCount ?? '-' }}</div>
      </div>
      <div class="bg-white rounded-xl border border-gray-200 p-6 shadow-sm">
        <div class="text-sm text-gray-500 mb-2">累计批改题目</div>
        <div class="text-3xl font-bold text-orange-500">{{ stats?.totalCorrectionCount ?? '-' }}</div>
      </div>
    </div>
    <h3 class="text-sm font-medium text-gray-600 mb-3">各题型题目总数</h3>
    <div class="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-6 gap-3">
      <div
        v-for="(count, type) in stats?.questionTypeCounts"
        :key="type"
        class="bg-white rounded-xl border border-gray-200 p-4 text-center shadow-sm"
      >
        <div class="text-xs text-gray-500 mb-1">{{ type }}</div>
        <div class="text-2xl font-bold text-gray-800">{{ count }}</div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getDashboard, type AdminDashboard } from '@/api/admin'

const stats = ref<AdminDashboard | null>(null)

onMounted(async () => {
  try {
    const res = await getDashboard()
    stats.value = res.data ?? null
  } catch (e) {
    console.error(e)
  }
})
</script>
