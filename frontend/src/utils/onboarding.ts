import type { PromptScenario } from '../api/conversation'

const STORAGE_KEY = 'has_seen_onboarding'

export function hasSeenOnboarding(): boolean {
  try {
    return localStorage.getItem(STORAGE_KEY) === 'true'
  } catch {
    return false
  }
}

export function markOnboardingComplete() {
  try {
    localStorage.setItem(STORAGE_KEY, 'true')
  } catch { /* storage unavailable */ }
}

export interface DemoQuestion {
  question: string
  scenario: PromptScenario
  label: string
}

/** 精选 Demo 问题，每个场景一条 */
export const DEMO_QUESTIONS: DemoQuestion[] = [
  {
    question: '我是新手美妆博主，第一条视频应该怎么写 30 秒脚本？',
    scenario: 'VIDEO_SCRIPT',
    label: '📹 写第一条脚本'
  },
  {
    question: '我想做职场成长账号，但不知道人设和栏目怎么设计。',
    scenario: 'ACCOUNT_POSITIONING',
    label: '🎯 设计账号定位'
  },
  {
    question: '播放量很低，怎么判断是选题问题还是内容问题？',
    scenario: 'DATA_REVIEW',
    label: '📊 诊断数据问题'
  },
  {
    question: '我是新手探店博主，怎么做出和别人不一样的账号定位？',
    scenario: 'ACCOUNT_POSITIONING',
    label: '📍 探店账号定位'
  },
  {
    question: '帮我给一条平价护肤视频写 10 个标题和封面字。',
    scenario: 'TITLE_COVER',
    label: '✏️ 写标题封面'
  },
  {
    question: '一个人在宿舍拍护肤视频，镜头和光线怎么安排？',
    scenario: 'SHOOTING_EDITING',
    label: '🎬 拍摄技巧'
  },
]

/** 新用户空状态下推荐的前 3 条（脚本、定位、复盘） */
export function getRecommendedDemos(): DemoQuestion[] {
  return DEMO_QUESTIONS.slice(0, 3)
}
