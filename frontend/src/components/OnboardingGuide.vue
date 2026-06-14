<script setup lang="ts">
import { ref } from 'vue'
import { markOnboardingComplete } from '../utils/onboarding'

const emit = defineEmits<{
  close: []
}>()

const step = ref(0)

const steps = [
  {
    icon: '🎯',
    title: '选择创作场景',
    desc: '先点一个你当前需要的环节——脚本、定位、选题、拍摄… 选对场景，AI 的回答更精准。'
  },
  {
    icon: '✏️',
    title: '输入具体问题',
    desc: '越详细越好！比如「我是美妆新手，拍第一条视频的30秒脚本」—— 直接复制示例问题也行。'
  },
  {
    icon: '🚀',
    title: '一键生成方案',
    desc: '点击「生成方案」，AI 会给出诊断、可执行步骤和行动清单。不满意还能追问或换风格。'
  }
]

function next() {
  if (step.value < steps.length - 1) {
    step.value++
  } else {
    finish()
  }
}

function finish() {
  markOnboardingComplete()
  emit('close')
}
</script>

<template>
  <div class="onboarding-overlay" @click.self="finish">
    <Transition name="onboarding-slide" mode="out-in">
      <div :key="step" class="onboarding-card">
        <button class="onboarding-close" type="button" @click="finish" aria-label="关闭引导">&times;</button>

        <div class="onboarding-step-icon">{{ steps[step].icon }}</div>
        <div class="onboarding-step-badge">Step {{ step + 1 }} / {{ steps.length }}</div>
        <h2 class="onboarding-step-title">{{ steps[step].title }}</h2>
        <p class="onboarding-step-desc">{{ steps[step].desc }}</p>

        <div class="onboarding-dots">
          <span
            v-for="i in steps.length"
            :key="i"
            class="onboarding-dot"
            :class="{ active: i - 1 === step }"
          />
        </div>

        <div class="onboarding-actions">
          <button type="button" class="onboarding-skip" @click="finish">跳过</button>
          <button
            v-if="step > 0"
            type="button"
            class="onboarding-prev"
            @click="step--"
          >
            上一步
          </button>
          <button type="button" class="onboarding-next" @click="next">
            {{ step < steps.length - 1 ? '下一步' : '开始使用' }}
          </button>
        </div>
      </div>
    </Transition>
  </div>
</template>
