<template>
  <div class="bg-primary-light min-h-screen flex flex-col font-sans">
    <header class="login-gradient-header h-16 flex items-center justify-between px-6 text-white flex-shrink-0">
      <div class="flex items-center gap-2 text-white text-lg font-semibold">
        <i class="fas fa-graduation-cap text-xl text-white"></i>
        <span class="text-xl font-bold">提笔过四六</span>
      </div>
      <span class="text-white text-xs md:text-sm">AI智能试卷批改备考平台</span>
    </header>

    <main class="flex-1 flex items-center justify-center px-4 py-12">
      <div class="w-full max-w-md bg-white rounded-card shadow-soft p-8 card-hover">
        <div class="flex mb-8 border-b border-gray-100">
          <button
            @click="activeTab = 'login'"
            :class="[
              'flex-1 pb-4 text-lg font-medium transition-all',
              activeTab === 'login'
                ? 'text-primary border-b-2 border-primary'
                : 'text-gray-400'
            ]"
          >
            <i class="fas fa-sign-in-alt mr-2"></i>账号登录
          </button>
          <button
            @click="activeTab = 'register'"
            :class="[
              'flex-1 pb-4 text-lg font-medium transition-all',
              activeTab === 'register'
                ? 'text-primary border-b-2 border-primary'
                : 'text-gray-400'
            ]"
          >
            <i class="fas fa-user-plus mr-2"></i>新用户注册
          </button>
        </div>

        <div v-show="activeTab === 'login'" class="space-y-5">
          <div>
            <label class="block mb-2 text-sm font-medium text-gray-800">账号 / 手机号</label>
            <div class="relative">
              <i class="fas fa-user absolute left-5 top-1/2 -translate-y-1/2 text-gray-400"></i>
              <input
                v-model="loginForm.account"
                class="input-default"
                placeholder="请输入账号或绑定手机号"
                @keyup.enter="handleLogin"
              />
            </div>
          </div>
          <div>
            <label class="block mb-2 text-sm font-medium text-gray-800">登录密码</label>
            <div class="relative">
              <i class="fas fa-lock absolute left-5 top-1/2 -translate-y-1/2 text-gray-400"></i>
              <input
                v-model="loginForm.password"
                type="password"
                class="input-default"
                placeholder="请输入登录密码"
                @keyup.enter="handleLogin"
              />
            </div>
          </div>
          <div class="flex justify-between items-center text-sm text-gray-600">
            <label class="flex items-center gap-2 cursor-pointer">
              <input v-model="loginForm.remember" type="checkbox" class="accent-primary" />
              记住登录状态
            </label>
            <a href="#" class="text-primary hover:underline">忘记密码？</a>
          </div>
          <button
            class="login-btn-primary mt-2"
            :disabled="loginLoading"
            @click="handleLogin"
          >
            <i v-if="loginLoading" class="fas fa-spinner fa-spin mr-2"></i>
            {{ loginLoading ? '登录中…' : '立即登录' }}
          </button>

          <div class="relative my-6 flex items-center">
            <div class="w-full h-[1px] bg-gray-100"></div>
            <span class="absolute left-1/2 -translate-x-1/2 bg-white px-3 text-gray-400 text-sm">其他登录方式</span>
          </div>

          <button
            class="w-full rounded-btn border border-gray-200 py-3 flex items-center justify-center gap-2 hover:bg-gray-50 transition-all"
            @click="handleWechatLogin"
          >
            <i class="fab fa-weixin text-[#07c160] text-lg"></i>
            微信一键登录
          </button>
          <p class="text-center mt-6 text-sm text-gray-600">
            还没有账号？
            <span class="text-primary cursor-pointer hover:underline font-medium" @click="activeTab = 'register'">前往注册</span>
          </p>
        </div>

        <div v-show="activeTab === 'register'" class="space-y-5">
          <div>
            <label class="block mb-2 text-sm font-medium text-gray-800">设置昵称</label>
            <div class="relative">
              <i class="fas fa-tag absolute left-5 top-1/2 -translate-y-1/2 text-gray-400"></i>
              <input
                v-model="regForm.nickname"
                class="input-default"
                placeholder="输入你的平台昵称"
                @keyup.enter="handleRegister"
              />
            </div>
          </div>
          <div>
            <label class="block mb-2 text-sm font-medium text-gray-800">绑定手机号</label>
            <div class="relative">
              <i class="fas fa-mobile-alt absolute left-5 top-1/2 -translate-y-1/2 text-gray-400 text-lg"></i>
              <input
                v-model="regForm.phone"
                type="tel"
                class="input-default"
                placeholder="用于找回账号、接收通知"
                @keyup.enter="handleRegister"
              />
            </div>
          </div>
          <div>
            <label class="block mb-2 text-sm font-medium text-gray-800">设置登录密码</label>
            <div class="relative">
              <i class="fas fa-key absolute left-5 top-1/2 -translate-y-1/2 text-gray-400"></i>
              <input
                v-model="regForm.password"
                type="password"
                class="input-default"
                placeholder="8-16位字母+数字组合"
                @keyup.enter="handleRegister"
              />
            </div>
          </div>
          <div>
            <label class="block mb-2 text-sm font-medium text-gray-800">确认密码</label>
            <div class="relative">
              <i class="fas fa-key absolute left-5 top-1/2 -translate-y-1/2 text-gray-400"></i>
              <input
                v-model="regForm.confirmPassword"
                type="password"
                class="input-default"
                placeholder="再次输入密码"
                @keyup.enter="handleRegister"
              />
            </div>
          </div>
          <label class="flex items-start gap-2 text-sm text-gray-600 cursor-pointer">
            <input v-model="regForm.agreed" type="checkbox" class="mt-1 accent-primary" />
            <span>我已阅读并同意
              <a href="#" class="text-primary hover:underline">《用户服务协议》</a>
              和
              <a href="#" class="text-primary hover:underline">《隐私政策》</a>
            </span>
          </label>
          <button
            class="login-btn-primary mt-2"
            :disabled="registerLoading"
            @click="handleRegister"
          >
            <i v-if="registerLoading" class="fas fa-spinner fa-spin mr-2"></i>
            {{ registerLoading ? '注册中…' : '完成注册' }}
          </button>
          <p class="text-center mt-6 text-sm text-gray-600">
            已有账号？
            <span class="text-primary cursor-pointer hover:underline font-medium" @click="activeTab = 'login'">返回登录</span>
          </p>
        </div>
      </div>
    </main>

    <footer class="py-5 text-center text-gray-400 text-sm space-y-2">
      <p>© 2026 拍照作业台 | AI智能试卷批改备考系统</p>
      <button
        class="text-xs text-gray-400 hover:text-primary underline transition-colors"
        @click="showAdminModal = true"
      >管理端入口</button>
    </footer>

    <!-- 管理端密码弹窗 -->
    <div v-if="showAdminModal" class="fixed inset-0 bg-black/40 flex items-center justify-center z-50" @click.self="showAdminModal = false">
      <div class="bg-white rounded-xl p-6 w-full max-w-sm shadow-xl">
        <h3 class="font-semibold text-gray-800 mb-4"><i class="fas fa-shield-alt mr-2 text-primary"></i>管理端验证</h3>
        <input
          v-model="adminPassword"
          type="password"
          class="w-full border border-gray-200 rounded-lg px-4 py-3 mb-4 outline-none focus:border-primary"
          placeholder="请输入管理端密码"
          @keyup.enter="handleAdminLogin"
        />
        <div class="flex justify-end gap-3">
          <button class="px-4 py-2 text-gray-500 text-sm" @click="showAdminModal = false">取消</button>
          <button class="px-4 py-2 bg-primary text-white rounded-lg text-sm" :disabled="adminLoading" @click="handleAdminLogin">
            {{ adminLoading ? '验证中…' : '进入管理端' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useAdminStore } from '@/stores/admin'
import { login as loginApi, register as registerApi } from '@/api/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const adminStore = useAdminStore()

const activeTab = ref<'login' | 'register'>('login')
const loginLoading = ref(false)
const registerLoading = ref(false)
const showAdminModal = ref(!!route.query.admin)
const adminPassword = ref('')
const adminLoading = ref(false)

const loginForm = reactive({
  account: '',
  password: '',
  remember: true
})

const regForm = reactive({
  nickname: '',
  phone: '',
  password: '',
  confirmPassword: '',
  agreed: false
})

function showError(msg: string) {
  alert(msg)
}

async function handleLogin() {
  if (!loginForm.account.trim()) return showError('请输入账号或手机号')
  if (!loginForm.password) return showError('请输入密码')
  loginLoading.value = true
  try {
    const res = await loginApi({
      account: loginForm.account.trim(),
      password: loginForm.password,
      remember: loginForm.remember
    })
    if (res.data?.token) {
      userStore.setToken(res.data.token, loginForm.remember)
      if (res.data.user) userStore.setUser(res.data.user)
      const redirect = (route.query.redirect as string) || '/'
      await router.replace(redirect)
    } else {
      showError('登录失败，请重试')
    }
  } catch (e: any) {
    showError(e?.message || '账号或密码错误')
  } finally {
    loginLoading.value = false
  }
}

async function handleRegister() {
  if (!regForm.phone.trim()) return showError('请输入手机号')
  if (!/^1[3-9]\d{9}$/.test(regForm.phone.trim())) return showError('请输入有效的手机号')
  if (!regForm.password) return showError('请输入密码')
  if (regForm.password.length < 6 || regForm.password.length > 20) return showError('密码长度应为6-20位')
  if (regForm.password !== regForm.confirmPassword) return showError('两次输入的密码不一致')
  if (!regForm.agreed) return showError('请先阅读并同意《用户服务协议》和《隐私政策》')
  registerLoading.value = true
  try {
    const res = await registerApi({
      nickname: regForm.nickname.trim(),
      phone: regForm.phone.trim(),
      password: regForm.password,
      confirmPassword: regForm.confirmPassword,
      agreed: regForm.agreed
    })
    if (res.data) {
      alert('注册成功！请使用新账号登录')
      activeTab.value = 'login'
      loginForm.account = regForm.phone
      loginForm.password = regForm.password
    } else {
      showError('注册失败，请重试')
    }
  } catch (e: any) {
    showError(e?.message || '注册失败，该手机号可能已被注册')
  } finally {
    registerLoading.value = false
  }
}

function handleWechatLogin() {
  alert('微信登录功能开发中，请使用账号密码登录')
}

async function handleAdminLogin() {
  if (!adminPassword.value) return showError('请输入管理端密码')
  adminLoading.value = true
  try {
    const ok = await adminStore.login(adminPassword.value)
    if (ok) {
      showAdminModal.value = false
      await router.replace('/admin')
    } else {
      showError('密码错误')
    }
  } catch (e: any) {
    showError(e?.message || '管理端验证失败')
  } finally {
    adminLoading.value = false
  }
}
</script>

<style scoped>
.login-gradient-header {
  background: linear-gradient(135deg, #1D4ED8 0%, #3B82F6 100%);
}
.login-btn-primary {
  background: linear-gradient(135deg, #2563EB 0%, #3B82F6 100%);
  @apply text-white shadow-md hover:shadow-lg transition-all rounded-btn w-full py-3 font-medium;
}
.login-btn-primary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
.input-default {
  @apply w-full rounded-btn border border-gray-200 pl-14 py-3 pr-4 outline-none transition-all focus:border-primary focus:ring-2 focus:ring-primary/10;
}
</style>
