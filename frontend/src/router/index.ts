import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/PageLogin.vue'),
    meta: { public: true }
  },
  {
    path: '/',
    name: 'Home',
    component: () => import('@/layout/MainLayout.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/page1',
    redirect: '/'
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore()
  const isPublic = to.matched.some(record => record.meta.public)
  const requiresAuth = to.matched.some(record => record.meta.requiresAuth)

  if (to.name === 'Login' && userStore.isLoggedIn) {
    return next('/')
  }
  if (requiresAuth && !isPublic && !userStore.isLoggedIn) {
    return next({
      name: 'Login',
      query: { redirect: to.fullPath }
    })
  }
  if (requiresAuth && userStore.isLoggedIn && !userStore.user) {
    try {
      await userStore.fetchUser()
    } catch (e) {}
  }
  next()
})

export default router
