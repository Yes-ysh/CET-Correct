import request from '@/utils/request'
import type { ApiResult } from '@/utils/request'

export interface StudyPlanItem {
  id: number
  userId: number
  weekDay: number
  title: string
  content: string
  duration: number
  status: number
  planDate: string
}

export function getWeekPlan(): Promise<ApiResult<StudyPlanItem[]>> {
  return request.get('/study-plan/week')
}

export function updatePlanStatus(id: number, status: number): Promise<ApiResult<StudyPlanItem>> {
  return request.put(`/study-plan/${id}/status`, { status })
}

export function regeneratePlan(params: {
  examType?: number
  dailyStudyTime?: number
  focus?: string
}): Promise<ApiResult<StudyPlanItem[]>> {
  return request.post('/study-plan/regenerate', params)
}
