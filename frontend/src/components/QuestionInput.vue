<script setup lang="ts">
import { computed, ref } from 'vue'
import { Promotion } from '@element-plus/icons-vue'
import type { PromptScenario } from '../api/conversation'
import { useAuthStore } from '../stores/auth'

const props = defineProps<{
  loading: boolean
}>()

const emit = defineEmits<{
  submit: [question: string, scenario: PromptScenario]
}>()

const question = ref('')
const scenario = ref<PromptScenario>('VIDEO_SCRIPT')
const authStore = useAuthStore()
const canSubmit = computed(() => question.value.trim().length > 0 && !props.loading)

const scenarios: Array<{ value: PromptScenario; label: string }> = [
  { value: 'ACCOUNT_POSITIONING', label: '账号定位' },
  { value: 'TOPIC_PLANNING', label: '选题策划' },
  { value: 'VIDEO_SCRIPT', label: '视频脚本' },
  { value: 'TITLE_COVER', label: '标题封面' },
  { value: 'SHOOTING_EDITING', label: '拍摄剪辑' },
  { value: 'PUBLISH_OPERATION', label: '发布运营' },
  { value: 'DATA_REVIEW', label: '数据复盘' },
  { value: 'AI_EFFICIENCY', label: 'AI提效' }
]

const scenarioHints: Record<PromptScenario, string> = {
  ACCOUNT_POSITIONING: '明确人设、赛道和内容边界',
  TOPIC_PLANNING: '规划每周发什么、追什么热点',
  VIDEO_SCRIPT: '写 30 秒口播或分镜脚本',
  TITLE_COVER: '设计高点击标题和封面字',
  SHOOTING_EDITING: '镜头安排、灯光、剪辑节奏',
  PUBLISH_OPERATION: '发布前后动作、评论区互动',
  DATA_REVIEW: '分析数据、找到优化方向',
  AI_EFFICIENCY: '用 AI 加速创作全流程'
}

const examplesByScenario: Record<PromptScenario, string[]> = {
  ACCOUNT_POSITIONING: [
    '我是刚开始做小红书的护肤博主，目标用户是学生党，账号定位应该怎么定？',
    '我想做职场成长账号，但不知道人设和栏目怎么设计。',
    '我是新手探店博主，怎么做出和别人不一样的账号定位？'
  ],
  TOPIC_PLANNING: [
    '我是新手美妆博主，第一周应该发什么内容？',
    '我做学习成长账号，每周 5 条内容怎么排选题？',
    '探店账号最近没灵感，帮我设计 7 个容易拍的选题。'
  ],
  VIDEO_SCRIPT: [
    '我是新手美妆博主，第一条视频应该怎么写 30 秒脚本？',
    '探店视频怎么写脚本更容易留住人？',
    '我想拍一期学生党平价面膜测评，帮我写分镜脚本。'
  ],
  TITLE_COVER: [
    '小红书种草笔记标题怎么写？',
    '帮我给一条平价护肤视频写 10 个标题和封面字。',
    '我的标题点击率低，怎么改得更像真实种草？'
  ],
  SHOOTING_EDITING: [
    '一个人在宿舍拍护肤视频，镜头和光线怎么安排？',
    '探店视频素材很乱，剪辑节奏应该怎么做？',
    '拍口播总是不自然，帮我列拍摄清单。'
  ],
  PUBLISH_OPERATION: [
    '小红书笔记发布前要检查什么？',
    '视频发出后前 1 小时应该做什么运营动作？',
    '评论区怎么引导互动又不显得生硬？'
  ],
  DATA_REVIEW: [
    '播放量很低，怎么判断是选题问题还是内容问题？',
    '完播率低但点赞还可以，下一条视频怎么优化？',
    '我的账号发了 10 条都没起色，帮我做复盘。'
  ],
  AI_EFFICIENCY: [
    '我想用 AI 提升短视频创作效率，应该先从哪些环节开始？',
    '帮我设计一套从选题到脚本再到复盘的 AI 工作流。',
    '我是新手博主，怎么用 AI 做脚本、标题和发布计划但不显得很 AI？'
  ]
}

const profileExamples = computed(() => {
  const profile = authStore.creatorProfile
  if (!profile) {
    return examplesByScenario[scenario.value]
  }
  const base = `${profile.platform}${profile.contentNiche}账号，粉丝 ${profile.followerRange}，目标是${profile.primaryGoal}`
  const pain = profile.painPoints ? `，目前主要困难是${profile.painPoints}` : ''
  const map: Record<PromptScenario, string[]> = {
    ACCOUNT_POSITIONING: [
      `我是${base}${pain}，账号定位和人设应该怎么设计？`,
      `${profile.contentNiche}赛道在${profile.platform}怎么做出差异化定位？`,
      `我现在处于“${profile.creatorStage}”，帮我规划账号栏目和内容边界。`
    ],
    TOPIC_PLANNING: [
      `我是${base}，帮我安排未来 7 天选题。`,
      `${profile.platform}${profile.contentNiche}账号最近没灵感，给我 10 个适合现阶段的选题。`,
      `围绕${profile.primaryGoal}，我下一周应该优先拍哪些内容？`
    ],
    VIDEO_SCRIPT: [
      `我是${base}，帮我写一条 30 秒短视频脚本。`,
      `帮我写一个适合${profile.platform}的${profile.contentNiche}口播脚本，开头要能留住人。`,
      `根据我现在${profile.followerRange}粉丝阶段，写一条不尴尬的新手脚本。`
    ],
    TITLE_COVER: [
      `我是${base}，帮我写 10 个标题和封面字。`,
      `${profile.platform}${profile.contentNiche}内容点击率低，标题封面怎么改？`,
      `围绕${profile.primaryGoal}，给我设计标题、封面字和首图结构。`
    ],
    SHOOTING_EDITING: [
      `我是${base}，一个人拍摄怎么安排镜头和剪辑节奏？`,
      `${profile.contentNiche}内容素材很乱，帮我列拍摄清单和剪辑结构。`,
      `我处于“${profile.creatorStage}”，怎么用低成本拍出更专业的画面？`
    ],
    PUBLISH_OPERATION: [
      `我是${base}，发布前后应该做哪些运营动作？`,
      `${profile.platform}发布后前 1 小时怎么做互动，提高数据表现？`,
      `围绕${profile.primaryGoal}，帮我制定一套发布检查清单。`
    ],
    DATA_REVIEW: [
      `我是${base}，最近数据不好，怎么判断问题出在哪里？`,
      `${profile.platform}${profile.contentNiche}账号完播率低，下一条怎么优化？`,
      `根据我现在${profile.followerRange}粉丝阶段，帮我做一次复盘框架。`
    ],
    AI_EFFICIENCY: [
      `我是${base}${pain}，帮我设计一套 AI 提效工作流。`,
      `我做${profile.platform}${profile.contentNiche}内容，怎么用 AI 提升选题、脚本和复盘效率？`,
      `围绕${profile.primaryGoal}，给我 3 个可以直接复制使用的 AI Prompt。`
    ]
  }
  return map[scenario.value]
})

const examples = computed(() => profileExamples.value)

function submit() {
  const value = question.value.trim()
  if (!value) {
    return
  }
  emit('submit', value, scenario.value)
}

function useExample(example: string) {
  question.value = example
}
</script>

<template>
  <section class="panel input-panel">
    <div class="panel-heading">
      <div>
        <div class="panel-title">提问</div>
        <p>越具体，方案越能落到脚本、镜头和复盘动作。</p>
      </div>
    </div>
    <div class="scenario-grid" role="tablist" aria-label="内容创作场景">
      <el-tooltip
        v-for="item in scenarios"
        :key="item.value"
        :content="scenarioHints[item.value]"
        placement="top"
        :show-after="300"
      >
        <button
          class="scenario-pill"
          :class="{ active: scenario === item.value }"
          type="button"
          role="tab"
          :aria-selected="scenario === item.value"
          @click="scenario = item.value"
        >
          {{ item.label }}
        </button>
      </el-tooltip>
    </div>
    <el-input
      v-model="question"
      type="textarea"
      resize="none"
      :rows="8"
      maxlength="2000"
      show-word-limit
      placeholder="描述你现在卡住的短视频问题，例如账号定位、选题、脚本、标题、拍摄或数据复盘。"
      @keydown.ctrl.enter.prevent="submit"
    />
    <div class="input-tip">Ctrl + Enter 提交</div>
    <div class="example-list">
      <button
        v-for="example in examples"
        :key="example"
        class="example-button"
        type="button"
        @click="useExample(example)"
      >
        {{ example }}
      </button>
    </div>
    <el-button
      type="primary"
      :icon="Promotion"
      :loading="props.loading"
      :disabled="!canSubmit"
      class="submit-button"
      @click="submit"
    >
      生成方案
    </el-button>
  </section>
</template>
