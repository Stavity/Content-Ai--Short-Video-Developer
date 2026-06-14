import { request, type ApiResponse } from './request'

export type UserTier = 'FREE' | 'PRO'
export type CreatorType = 'PERSONAL_CREATOR' | 'STUDENT_CREATOR' | 'MERCHANT_OPERATOR' | 'AGENCY_OPERATOR'

export interface UserResponse {
  id: number
  username: string
  nickname: string
  tier: UserTier
  creatorType: CreatorType
  dailyQuota: number
  remainingQuota: number
  monthlyQuota: number
  remainingMonthlyQuota: number
  quotaResetDate: string | null
  proExpiresAt: string | null
  profileCompleted: boolean
}

export interface LoginResponse {
  token: string
  user: UserResponse
}

export interface RegisterPayload {
  username: string
  password: string
  nickname?: string
  creatorType: CreatorType
}

export interface LoginPayload {
  username: string
  password: string
}

export async function register(payload: RegisterPayload) {
  const response = await request.post<ApiResponse<LoginResponse>>('/auth/register', payload)
  return response.data.data
}

export async function login(payload: LoginPayload) {
  const response = await request.post<ApiResponse<LoginResponse>>('/auth/login', payload)
  return response.data.data
}

export async function getCurrentUser() {
  const response = await request.get<ApiResponse<UserResponse>>('/auth/me')
  return response.data.data
}

export async function upgradePro() {
  const response = await request.post<ApiResponse<UserResponse>>('/billing/upgrade-pro')
  return response.data.data
}
