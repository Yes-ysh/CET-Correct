import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getCurrentUser, type User } from '@/api/user'

export const useUserStore = defineStore('user', () => {
  const user = ref<User | null>(null)

  async function fetchUser() {
    try {
      const res = await getCurrentUser()
      user.value = res.data
    } catch (e) {
      console.error('Failed to fetch user:', e)
    }
  }

  function setUser(u: User) {
    user.value = u
  }

  return { user, fetchUser, setUser }
})
