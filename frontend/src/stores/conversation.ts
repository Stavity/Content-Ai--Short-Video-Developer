import { defineStore } from 'pinia'
import {
  askQuestion,
  getRecentConversations,
  getTaskStatus,
  regenerateTask,
  followUpTask,
  type ConversationRecordResponse,
  type PromptScenario,
  type TaskStatus,
  type TaskStatusResponse
} from '../api/conversation'
import { useAuthStore } from './auth'

interface ConversationState {
  question: string
  currentScenario: PromptScenario
  currentTaskId: string
  currentStatus: TaskStatus | ''
  currentAnswer: string
  error: string
  loading: boolean
  polling: boolean
  history: ConversationRecordResponse[]
}

const POLL_INTERVAL_MS = 1500
const MAX_POLL_COUNT = 80

export const useConversationStore = defineStore('conversation', {
  state: (): ConversationState => ({
    question: '',
    currentScenario: 'VIDEO_SCRIPT',
    currentTaskId: '',
    currentStatus: '',
    currentAnswer: '',
    error: '',
    loading: false,
    polling: false,
    history: []
  }),
  actions: {
    async ask(question: string, scenario: PromptScenario) {
      const authStore = useAuthStore()
      if (!authStore.isLoggedIn) {
        authStore.openLoginDialog()
        this.error = '请先登录后再生成方案'
        return
      }
      this.error = ''
      this.currentAnswer = ''
      this.currentStatus = ''
      this.currentTaskId = ''
      this.loading = true
      try {
        const accepted = await askQuestion(question, scenario)
        this.question = accepted.question
        this.currentScenario = accepted.scenario
        this.currentTaskId = accepted.taskId
        this.currentStatus = accepted.status
        await this.pollTaskStatus(accepted.taskId)
        await authStore.loadCurrentUser()
        await this.loadHistory()
      } catch (error) {
        this.error = error instanceof Error ? error.message : '提交失败'
      } finally {
        this.loading = false
      }
    },
    async pollTaskStatus(taskId: string) {
      this.polling = true
      try {
        for (let count = 0; count < MAX_POLL_COUNT; count += 1) {
          const task = await getTaskStatus(taskId)
          this.applyTask(task)
          if (task.status === 'SUCCEEDED' || task.status === 'FAILED') {
            return
          }
          await new Promise(resolve => window.setTimeout(resolve, POLL_INTERVAL_MS))
        }
        this.error = '任务处理时间较长，请稍后在历史记录中查看'
      } finally {
        this.polling = false
      }
    },
    async loadHistory() {
      const authStore = useAuthStore()
      if (!authStore.isLoggedIn) {
        this.history = []
        return
      }
      this.history = await getRecentConversations(20)
    },
    async regenerate(taskId: string, target: string) {
      const authStore = useAuthStore()
      this.loading = true
      this.error = ''
      try {
        const task = await regenerateTask(taskId, target)
        this.currentTaskId = task.taskId
        this.currentStatus = task.status
        this.currentAnswer = ''
        await this.pollTaskStatus(task.taskId)
        await authStore.loadCurrentUser()
        await this.loadHistory()
      } catch (e: any) {
        this.error = e?.message || '重新生成失败'
      } finally {
        this.loading = false
      }
    },
    async followUp(taskId: string, question: string) {
      const authStore = useAuthStore()
      this.loading = true
      this.error = ''
      try {
        const task = await followUpTask(taskId, question)
        this.currentTaskId = task.taskId
        this.currentStatus = task.status
        this.currentAnswer = ''
        await this.pollTaskStatus(task.taskId)
        await authStore.loadCurrentUser()
        await this.loadHistory()
      } catch (e: any) {
        this.error = e?.message || '追问失败'
      } finally {
        this.loading = false
      }
    },
    selectHistory(record: ConversationRecordResponse) {
      this.question = record.question
      this.currentScenario = record.scenario
      this.currentTaskId = record.taskId
      this.currentStatus = record.status
      this.currentAnswer = record.answer || ''
      this.error = record.status === 'FAILED' ? '该任务处理失败' : ''
    },
    applyTask(task: TaskStatusResponse) {
      this.question = task.question
      this.currentScenario = task.scenario
      this.currentTaskId = task.taskId
      this.currentStatus = task.status
      this.currentAnswer = task.answer || ''
      this.error = task.status === 'FAILED' ? task.errorMessage || '任务处理失败' : ''
    }
  }
})
