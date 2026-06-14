import { defineStore } from 'pinia'
import {
  getCurrentUser,
  login,
  register,
  upgradePro,
  type CreatorType,
  type LoginPayload,
  type RegisterPayload,
  type UserResponse
} from '../api/auth'
import {
  getCreatorProfile,
  saveCreatorProfile,
  type CreatorProfile,
  type CreatorProfilePayload
} from '../api/profile'

const TOKEN_KEY = 'content_ai_token'

interface AuthState {
  token: string
  currentUser: UserResponse | null
  creatorProfile: CreatorProfile | null
  loginDialogVisible: boolean
  profileDialogVisible: boolean
  upgradeDialogVisible: boolean
  loading: boolean
}

export const useAuthStore = defineStore('auth', {
  state: (): AuthState => ({
    token: localStorage.getItem(TOKEN_KEY) || '',
    currentUser: null,
    creatorProfile: null,
    loginDialogVisible: false,
    profileDialogVisible: false,
    upgradeDialogVisible: false,
    loading: false
  }),
  getters: {
    isLoggedIn: state => Boolean(state.token && state.currentUser),
    remainingQuota: state => state.currentUser?.remainingMonthlyQuota ?? state.currentUser?.remainingQuota ?? 0,
    quotaLimit: state => state.currentUser?.monthlyQuota ?? state.currentUser?.dailyQuota ?? 0
  },
  actions: {
    openLoginDialog() {
      this.loginDialogVisible = true
    },
    closeLoginDialog() {
      this.loginDialogVisible = false
    },
    openProfileDialog() {
      this.profileDialogVisible = true
    },
    closeProfileDialog() {
      this.profileDialogVisible = false
    },
    openUpgradeDialog() {
      this.upgradeDialogVisible = true
    },
    closeUpgradeDialog() {
      this.upgradeDialogVisible = false
    },
    async login(payload: LoginPayload) {
      this.loading = true
      try {
        const result = await login(payload)
        this.applyLogin(result.token, result.user)
        await this.loadCreatorProfile()
        if (!result.user.profileCompleted) {
          this.profileDialogVisible = true
        }
        this.loginDialogVisible = false
      } finally {
        this.loading = false
      }
    },
    async register(payload: RegisterPayload) {
      this.loading = true
      try {
        const result = await register(payload)
        this.applyLogin(result.token, result.user)
        this.profileDialogVisible = true
        this.loginDialogVisible = false
      } finally {
        this.loading = false
      }
    },
    async loadCurrentUser() {
      if (!this.token) {
        return
      }
      try {
        this.currentUser = await getCurrentUser()
        await this.loadCreatorProfile()
        if (this.currentUser && !this.currentUser.profileCompleted) {
          this.profileDialogVisible = true
        }
      } catch {
        this.logout()
      }
    },
    async loadCreatorProfile() {
      if (!this.token) {
        this.creatorProfile = null
        return
      }
      this.creatorProfile = await getCreatorProfile()
    },
    async saveCreatorProfile(payload: CreatorProfilePayload) {
      this.loading = true
      try {
        this.creatorProfile = await saveCreatorProfile(payload)
        await this.loadCurrentUser()
        this.profileDialogVisible = false
      } finally {
        this.loading = false
      }
    },
    async upgradeToPro() {
      this.loading = true
      try {
        this.currentUser = await upgradePro()
        this.upgradeDialogVisible = false
      } finally {
        this.loading = false
      }
    },
    applyLogin(token: string, user: UserResponse) {
      this.token = token
      this.currentUser = user
      localStorage.setItem(TOKEN_KEY, token)
    },
    logout() {
      this.token = ''
      this.currentUser = null
      this.creatorProfile = null
      localStorage.removeItem(TOKEN_KEY)
    },
    updateUser(user: UserResponse) {
      this.currentUser = user
    }
  }
})

export const creatorTypeOptions: Array<{ value: CreatorType; label: string }> = [
  { value: 'PERSONAL_CREATOR', label: '个人博主' },
  { value: 'STUDENT_CREATOR', label: '学生党创作者' },
  { value: 'MERCHANT_OPERATOR', label: '商家内容运营' },
  { value: 'AGENCY_OPERATOR', label: '代运营 / 编导' }
]
