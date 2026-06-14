import { request, type ApiResponse } from './request'

export interface CreatorProfile {
  id: number
  platform: string
  followerRange: string
  contentNiche: string
  creatorStage: string
  primaryGoal: string
  painPoints: string
}

export type CreatorProfilePayload = Omit<CreatorProfile, 'id'>

export async function getCreatorProfile() {
  const response = await request.get<ApiResponse<CreatorProfile | null>>('/profile/me')
  return response.data.data
}

export async function saveCreatorProfile(payload: CreatorProfilePayload) {
  const response = await request.put<ApiResponse<CreatorProfile>>('/profile/me', payload)
  return response.data.data
}
