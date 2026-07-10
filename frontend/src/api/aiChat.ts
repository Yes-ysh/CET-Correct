import request from '@/utils/request'
import type { ApiResult } from '@/utils/request'

export interface AiChatMessage {
  id: number
  userId: number
  role: 'user' | 'assistant'
  content: string
  messageType: string
  createdAt: string
}

export function getChatHistory(): Promise<ApiResult<AiChatMessage[]>> {
  return request.get('/ai-chat/history')
}

export function sendMessage(content: string, messageType = 'text'): Promise<ApiResult<AiChatMessage>> {
  return request.post('/ai-chat/send', { content, messageType })
}

export function sendChatImage(file: File): Promise<ApiResult<AiChatMessage>> {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/ai-chat/send-image', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function clearChatHistory(): Promise<ApiResult<void>> {
  return request.delete('/ai-chat/clear')
}
