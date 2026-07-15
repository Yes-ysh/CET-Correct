<template>
  <div>
    <h2 class="text-lg font-semibold text-gray-800 mb-4">用户管理</h2>
    <div class="bg-white rounded-xl border border-gray-200 overflow-hidden shadow-sm">
      <table class="w-full text-sm">
        <thead class="bg-gray-50 border-b border-gray-200">
          <tr>
            <th class="text-left px-4 py-3 font-medium text-gray-500">ID</th>
            <th class="text-left px-4 py-3 font-medium text-gray-500">头像</th>
            <th class="text-left px-4 py-3 font-medium text-gray-500">用户名</th>
            <th class="text-left px-4 py-3 font-medium text-gray-500">手机号</th>
            <th class="text-left px-4 py-3 font-medium text-gray-500">信息</th>
            <th class="text-left px-4 py-3 font-medium text-gray-500 w-48">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="u in users" :key="u.id" class="border-b border-gray-100 hover:bg-blue-50/30">
            <td class="px-4 py-3">{{ u.id }}</td>
            <td class="px-4 py-3">
              <img :src="u.avatar || defaultAvatar" class="w-9 h-9 rounded-full object-cover border" alt="">
            </td>
            <td class="px-4 py-3 font-medium">{{ u.username }}</td>
            <td class="px-4 py-3 text-gray-600">{{ u.phone || '-' }}</td>
            <td class="px-4 py-3 text-xs text-gray-500 leading-relaxed">
              <div v-if="u.examType">{{ u.examType }} · 目标{{ u.userTarget }} · {{ u.examTime }}</div>
              <div>作答 {{ u.answerCount }} 次 · 错题 {{ u.mistakeCount }} 道</div>
              <div v-if="u.lastActiveTime">最近活跃 {{ u.lastActiveTime }}</div>
            </td>
            <td class="px-4 py-3">
              <div class="flex flex-col gap-1">
                <button class="text-xs text-primary hover:underline text-left" @click="editAvatar(u)">修改头像</button>
                <button class="text-xs text-primary hover:underline text-left" @click="editUsername(u)">修改昵称</button>
                <button class="text-xs text-red-500 hover:underline text-left" @click="removeUser(u)">注销用户</button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-if="!users.length" class="text-center py-12 text-gray-400">暂无用户数据</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getUsers, updateUserAvatar, updateUserUsername, deleteUser, type AdminUser } from '@/api/admin'

const users = ref<AdminUser[]>([])
const defaultAvatar = 'https://picsum.photos/id/64/36/36'

async function load() {
  const res = await getUsers()
  users.value = res.data ?? []
}

async function editAvatar(u: AdminUser) {
  const url = prompt('请输入新头像 URL', u.avatar || '')
  if (!url) return
  await updateUserAvatar(u.id, url)
  await load()
}

async function editUsername(u: AdminUser) {
  const name = prompt('请输入新用户名', u.username)
  if (!name) return
  await updateUserUsername(u.id, name)
  await load()
}

async function removeUser(u: AdminUser) {
  if (!confirm(`确定注销用户「${u.username}」？此操作不可恢复。`)) return
  await deleteUser(u.id)
  await load()
}

onMounted(load)
</script>
