import request from '@/utils/request'
import type { ApiResult } from '@/utils/request'

export interface User {
  id: number
  username: string
  nickname: string
  avatar: string
  email: string
  phone: string
  examType: number
  targetScore: number
  examDate: string
  dailyStudyTime: number
  studyProgress: number
  masteryLevel: number
  daysRemaining: number
}

export interface DashboardData {
  user: User
  todayProgress: number
  daysRemaining: number
  latestCorrection: {
    score: number
    correctRate: number
    correct: number
    wrong: number
  }
}

export interface LoginPayload {
  account: string
  password: string
  remember?: boolean
}

export interface RegisterPayload {
  nickname?: string
  phone: string
  username?: string
  password: string
  confirmPassword: string
  agreed: boolean
}

export interface LoginResultData {
  token: string
  expiresIn: number
  user: User
}

export function login(payload: LoginPayload): Promise<ApiResult<LoginResultData>> {
  return request.post('/auth/login', payload)
}

export function register(payload: RegisterPayload): Promise<ApiResult<User>> {
  return request.post('/auth/register', payload)
}

export function logout(): Promise<ApiResult<void>> {
  return request.post('/auth/logout')
}

export function getCurrentUser(): Promise<ApiResult<User>> {
  return request.get('/user/current')
}

export function getUserDashboard(): Promise<ApiResult<DashboardData>> {
  return request.get('/user/dashboard')
}

export function updateUserGoal(params: Partial<User>): Promise<ApiResult<User>> {
  return request.put('/user/goal', params)
}

export function updateUser(params: Partial<User>): Promise<ApiResult<User>> {
  return request.put('/user', params)
}
