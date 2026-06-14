import { request, type ApiResponse } from './request'

export type TaskStatus = 'PENDING' | 'PROCESSING' | 'SUCCEEDED' | 'FAILED'
export type PromptScenario =
  | 'ACCOUNT_POSITIONING'
  | 'TOPIC_PLANNING'
  | 'VIDEO_SCRIPT'
  | 'TITLE_COVER'
  | 'SHOOTING_EDITING'
  | 'PUBLISH_OPERATION'
  | 'DATA_REVIEW'
  | 'AI_EFFICIENCY'

export interface AskResponse {
  id: number
  taskId: string
  question: string
  scenario: PromptScenario
  status: TaskStatus
  createdAt: string
}

export interface TaskStatusResponse {
  id: number
  taskId: string
  question: string
  scenario: PromptScenario
  status: TaskStatus
  answer: string | null
  errorMessage: string | null
  createdAt: string
  completedAt: string | null
}

export interface ConversationRecordResponse {
  id: number
  taskId: string
  question: string
  scenario: PromptScenario
  status: TaskStatus
  answer: string | null
  createdAt: string
}

export async function askQuestion(question: string, scenario: PromptScenario) {
  const response = await request.post<ApiResponse<AskResponse>>('/conversations/ask', { question, scenario })
  return response.data.data
}

export async function getTaskStatus(taskId: string) {
  const response = await request.get<ApiResponse<TaskStatusResponse>>(`/conversations/tasks/${taskId}`)
  return response.data.data
}

export async function getRecentConversations(limit = 20) {
  const response = await request.get<ApiResponse<ConversationRecordResponse[]>>('/conversations/recent', {
    params: { limit }
  })
  return response.data.data
}

export async function regenerateTask(taskId: string, target: string) {
  const resp = await request.post<ApiResponse<TaskStatusResponse>>(`/conversations/tasks/${taskId}/regenerate`, { target })
  return resp.data.data
}

export async function followUpTask(taskId: string, question: string) {
  const resp = await request.post<ApiResponse<TaskStatusResponse>>(`/conversations/tasks/${taskId}/follow-up`, { question })
  return resp.data.data
}

export async function getThreadConversations(threadId: number) {
  const resp = await request.get<ApiResponse<ConversationRecordResponse[]>>(`/conversations/threads/${threadId}`)
  return resp.data.data
}
