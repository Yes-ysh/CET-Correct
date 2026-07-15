import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useAdminStore } from '@/stores/admin'
import { ADMIN_TOKEN_KEY } from '@/utils/adminRequest'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/PageLogin.vue'),
    meta: { public: true }
  },
  {
    path: '/admin',
    name: 'Admin',
    component: () => import('@/layout/AdminLayout.vue'),
    meta: { requiresAdmin: true }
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
  const adminStore = useAdminStore()
  const isPublic = to.matched.some(record => record.meta.public)
  const requiresAuth = to.matched.some(record => record.meta.requiresAuth)
  const requiresAdmin = to.matched.some(record => record.meta.requiresAdmin)

  if (requiresAdmin) {
    const hasToken = adminStore.isAdminLoggedIn || !!sessionStorage.getItem(ADMIN_TOKEN_KEY)
    if (!hasToken) return next({ name: 'Login', query: { admin: '1' } })
    if (!adminStore.isAdminLoggedIn && sessionStorage.getItem(ADMIN_TOKEN_KEY)) {
      adminStore.setToken(sessionStorage.getItem(ADMIN_TOKEN_KEY)!)
    }
    return next()
  }

  if (to.name === 'Login' && userStore.isLoggedIn && !to.query.admin) {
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
