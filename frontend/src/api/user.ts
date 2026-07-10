import request from '@/utils/request'
import type { ApiResult } from '@/utils/request'

export interface User {
  id: number
  username: string
  nickname: string
  avatar: string
  email: string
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

export function getCurrentUser(): Promise<ApiResult<User>> {
  return request.get('/user/current')
}

export function getUserDashboard(): Promise<ApiResult<DashboardData>> {
  return request.get('/user/dashboard')
}

export function updateUserGoal(params: Partial<User>): Promise<ApiResult<User>> {
  return request.put('/user/goal', params)
}
