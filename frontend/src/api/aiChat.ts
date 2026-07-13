import request from '@/utils/request'
import type { ApiResult } from '@/utils/request'

export interface AiChatMessage {
  id: number
  userId: number
  role: 'user' | 'assistant'
  content: string
  messageType: string
  createdAt: string
  relatedQuestionId?: number
}

export function getChatHistory(chatId?: number): Promise<ApiResult<AiChatMessage[]>> {
  return request.get('/ai-chat/history', { params: { chatId } })
}

export interface SendChatPayload {
  chatId?: number
  content: string
  messageType?: 'text' | 'image'
  imageBase64?: string
}

export function sendMessage(
  contentOrPayload: string | SendChatPayload,
  messageType: 'text' | 'image' = 'text'
): Promise<ApiResult<AiChatMessage>> {
  if (typeof contentOrPayload === 'string') {
    return request.post('/ai-chat/send', { content: contentOrPayload, messageType })
  }
  return request.post('/ai-chat/send', contentOrPayload)
}

export function sendChatImage(
  file: File,
  text?: string,
  chatId?: number
): Promise<ApiResult<AiChatMessage>> {
  const formData = new FormData()
  formData.append('file', file)
  if (text) formData.append('content', text)
  if (chatId != null) formData.append('chatId', String(chatId))
  return request.post('/ai-chat/send-image', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function clearChatHistory(chatId?: number): Promise<ApiResult<void>> {
  return request.delete('/ai-chat/clear', { params: { chatId } })
}

export function stripDataUrlPrefix(dataUrl: string): string {
  if (!dataUrl) return ''
  return dataUrl.replace(/^data:[^;]+;base64,/i, '')
}
