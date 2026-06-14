<script setup lang="ts">
import MarkdownIt from 'markdown-it'
import { computed, ref, watch, onBeforeUnmount } from 'vue'
import {
  CircleCheck, CircleClose, CopyDocument, Loading, Timer,
  ChatDotSquare, List, ReadingLamp, Document, EditPen, Tools,
  Star, StarFilled, ChatLineSquare, Switch
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import type { TaskStatus } from '../api/conversation'
import { saveItem, deleteItem, isItemSaved } from '../api/library'
import { submitFeedback } from '../api/feedback'
import { getRecommendedDemos } from '../utils/onboarding'

const props = defineProps<{
  taskId: string
  status: TaskStatus | ''
  answer: string
  error: string
  polling: boolean
}>()

const md = new MarkdownIt({
  html: true,
  linkify: true,
  breaks: true
})

function preprocessMarkdown(text: string): string {
  // AI 经常输出全角符号，markdown-it 只认半角
  return text
    .replace(/＊＊/g, '**')  // 全角＊＊ → 半角**
    .replace(/＊/g, '*')         // 残余全角＊ → 半角*
    .replace(/＃/g, '#')         // 全角＃ → 半角#
    .replace(/－/g, '-')         // 全角－ → 半角-
    .replace(/＞/g, '>')         // 全角＞ → 半角>
}

function renderMarkdown(text: string): string {
  return md.render(preprocessMarkdown(text))
}

interface Section {
  title: string
  shortTitle: string
  content: string
  icon: object
}

function stripParentheses(text: string): string {
  return text.replace(/[（(][^）)]*[）)]/g, '').trim()
}

const sectionIconMap: Record<string, object> = {
  '诊断': ChatDotSquare,
  '分析': ChatDotSquare,
  '步骤': List,
  '执行': List,
  '建议': ReadingLamp,
  '清单': Document,
  '脚本': EditPen,
  '方案': Tools,
  '总结': Tools,
  '标题': EditPen,
  '封面': EditPen,
}

function iconForTitle(title: string): object {
  for (const [keyword, icon] of Object.entries(sectionIconMap)) {
    if (title.includes(keyword)) return icon
  }
  return ReadingLamp
}

const sections = computed(() => {
  if (!props.answer) return []
  const lines = props.answer.split('\n')
  const result: Section[] = []
  let curTitle = ''
  let curBody: string[] = []

  function flush() {
    if (curTitle || curBody.length > 0) {
      result.push({
        title: curTitle,
        shortTitle: stripParentheses(curTitle) || curTitle || '总览',
        content: curBody.join('\n'),
        icon: iconForTitle(curTitle)
      })
    }
  }

  for (const line of lines) {
    const m = line.match(/^##\s+(.+)/)
    if (m) {
      flush()
      curTitle = m[1].trim()
      curBody = []
    } else {
      curBody.push(line)
    }
  }
  flush()
  return result
})

const hasSections = computed(() => sections.value.length > 0)
const activeSectionIndex = ref(0)

watch(
  () => props.answer,
  () => {
    activeSectionIndex.value = 0
  }
)

const visibleSection = computed(() => sections.value[activeSectionIndex.value])

const renderedFull = computed(() => (props.answer ? renderMarkdown(props.answer) : ''))

const statusMeta = computed(() => {
  if (props.status === 'SUCCEEDED') return { label: '已完成', type: 'success', icon: CircleCheck }
  if (props.status === 'FAILED') return { label: '处理失败', type: 'danger', icon: CircleClose }
  if (props.status === 'PROCESSING') return { label: '生成中', type: 'warning', icon: Loading }
  if (props.status === 'PENDING') return { label: '排队中', type: 'info', icon: Timer }
  return { label: '待提问', type: 'info', icon: Timer }
})

const progressSteps = computed(() => [
  { label: '已提交', active: !!props.taskId, done: !!props.taskId },
  { label: '解析中', active: props.status === 'PENDING', done: ['PROCESSING', 'SUCCEEDED', 'FAILED'].includes(props.status) },
  { label: '生成中', active: props.status === 'PROCESSING', done: ['SUCCEEDED', 'FAILED'].includes(props.status) },
  { label: props.status === 'FAILED' ? '失败' : '完成', active: props.status === 'SUCCEEDED' || props.status === 'FAILED', done: props.status === 'SUCCEEDED' }
])

/* ===== Fake progress bar ===== */
const progress = ref(0)
let progressTimer: ReturnType<typeof setInterval> | null = null

function startProgressAnimation(from = 15) {
  stopProgressAnimation()
  progress.value = from
  progressTimer = window.setInterval(() => {
    const remaining = 90 - progress.value
    if (remaining <= 0.5) {
      progress.value = 90
      return
    }
    progress.value += Math.max(0.2, remaining * 0.055)
  }, 800)
}

function stopProgressAnimation() {
  if (progressTimer !== null) {
    clearInterval(progressTimer)
    progressTimer = null
  }
}

watch(() => props.status, (status) => {
  stopProgressAnimation()
  if (status === 'PENDING') {
    progress.value = 8
  } else if (status === 'PROCESSING') {
    startProgressAnimation(15)
  } else if (status === 'SUCCEEDED') {
    progress.value = 100
    stopProgressAnimation()
  } else if (status === 'FAILED') {
    stopProgressAnimation()
  } else {
    progress.value = 0
  }
}, { immediate: true })

watch(() => props.answer, (answer) => {
  if (!answer) {
    stopProgressAnimation()
    progress.value = 0
  }
})

onBeforeUnmount(() => {
  stopProgressAnimation()
})

const saved = ref(false)
const saving = ref(false)
const feedbackGiven = ref('')
const regenerating = ref(false)

const activeSectionTitle = computed(() => visibleSection.value?.title || '')

async function checkSaved() {
  if (!props.taskId) return
  const section = activeSectionTitle.value
  try { saved.value = await isItemSaved(props.taskId, section || undefined) } catch { /* ignore */ }
}

// taskId 或当前 tab 变化时重新检查收藏状态
watch(() => props.taskId, () => {
  saved.value = false
  feedbackGiven.value = ''
  checkSaved()
})
watch(activeSectionTitle, () => {
  if (props.taskId) checkSaved()
})

async function toggleSave() {
  if (!props.taskId || !props.answer || saving.value) return
  const section = visibleSection.value
  if (!section) return

  saving.value = true
  try {
    if (saved.value) {
      await deleteItem(props.taskId, section.title || undefined)
      saved.value = false
      emit('savedChange', false)
      ElMessage.success('已取消收藏')
    } else {
      await saveItem({
        taskId: props.taskId,
        sectionTitle: section.title || undefined,
        title: section.title || props.answer.slice(0, 80),
        content: section.content || props.answer,
        itemType: 'ANSWER'
      })
      saved.value = true
      emit('savedChange', true)
      ElMessage.success('已收藏')
    }
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '操作失败')
  } finally {
    saving.value = false
  }
}

async function giveFeedback(rating: string) {
  if (!props.taskId) return
  feedbackGiven.value = rating
  await submitFeedback(props.taskId, rating)
  ElMessage.success(rating === 'USEFUL' ? '感谢反馈！' : '收到，我们会继续优化')
}

async function handleRegenerate(target: string) {
  if (!props.taskId || regenerating.value) return
  regenerating.value = true
  emit('regenerate', props.taskId, target)
  setTimeout(() => { regenerating.value = false }, 2000)
}

async function copyAnswer() {
  if (!props.answer) return
  await navigator.clipboard.writeText(props.answer)
  ElMessage.success('已复制方案')
}

const emit = defineEmits<{
  regenerate: [taskId: string, target: string]
  followUp: [taskId: string, sectionTitle: string]
  savedChange: [saved: boolean]
  demoQuestion: [question: string, scenario: string]
}>()
</script>

<template>
  <section class="panel solution-panel">
    <!-- Header -->
    <div class="solution-header">
      <div>
        <div class="panel-title">解决方案</div>
        <!-- <div v-if="taskId" class="task-id">Task {{ taskId }}</div> -->
      </div>
      <div class="solution-actions">
        <el-button
          v-if="answer"
          :icon="CopyDocument"
          size="small"
          class="copy-btn"
          @click="copyAnswer"
        >
          复制
        </el-button>
        <el-tag :type="statusMeta.type as 'success' | 'warning' | 'info' | 'danger'">
          <el-icon class="tag-icon">
            <component :is="statusMeta.icon" />
          </el-icon>
          {{ statusMeta.label }}
        </el-tag>
      </div>
    </div>

    <!-- Progress -->
    <div v-if="taskId" class="task-progress">
      <div
        v-for="step in progressSteps"
        :key="step.label"
        class="progress-step"
        :class="{ active: step.active, done: step.done }"
      >
        <span class="step-dot"></span>
        <strong>{{ step.label }}</strong>
      </div>
    </div>

    <!-- Progress bar -->
    <div v-if="taskId" class="progress-bar-row">
      <div class="progress-bar-track">
        <div
          class="progress-bar-fill"
          :class="{
            complete: status === 'SUCCEEDED',
            failed: status === 'FAILED',
            pulsing: status === 'PROCESSING' || status === 'PENDING'
          }"
          :style="{ width: progress + '%' }"
        />
      </div>
      <span class="progress-bar-label">{{ Math.round(progress) }}%</span>
    </div>

    <!-- Error -->
    <el-alert v-if="error" :title="error" type="error" show-icon :closable="false" />

    <!-- Skeleton loading -->
    <div v-if="polling && !answer" class="solution-skeleton">
      <div class="skeleton-hint">
        <el-icon class="is-loading" :size="18"><Loading /></el-icon>
        <span>正在拆解问题</span>
        <span class="thinking-dots"><span>.</span><span>.</span><span>.</span></span>
      </div>
      <div class="skeleton-line" style="width:56%"></div>
      <div class="skeleton-line" style="width:82%"></div>
      <div class="skeleton-line" style="width:38%"></div>
      <div class="skeleton-card-ph">
        <div class="skeleton-line" style="width:44%"></div>
        <div class="skeleton-line" style="width:72%"></div>
        <div class="skeleton-line" style="width:58%"></div>
        <div class="skeleton-line" style="width:30%"></div>
      </div>
    </div>

    <!-- Answer -->
    <article v-if="answer" class="solution-content">
      <template v-if="hasSections">
        <div class="solution-tabs" role="tablist" aria-label="解决方案分段">
          <button
            v-for="(sec, i) in sections"
            :key="i"
            type="button"
            class="solution-tab"
            :class="{ active: activeSectionIndex === i }"
            role="tab"
            :aria-selected="activeSectionIndex === i"
            @click="activeSectionIndex = i"
          >
            {{ sec.shortTitle }}
          </button>
        </div>
        <div v-if="visibleSection" class="solution-section">
          <div v-if="visibleSection.title" class="section-heading">
            <el-icon class="section-icon"><component :is="visibleSection.icon" /></el-icon>
            <h3>{{ visibleSection.title }}</h3>
          </div>
          <div class="section-body" :class="{ 'section-intro': !visibleSection.title }" v-html="renderMarkdown(visibleSection.content)" />
        </div>
      </template>
      <!-- Fallback: no ## headings -->
      <div v-else class="markdown-body" v-html="renderedFull" />
    </article>

    <!-- Action bar -->
    <div v-if="answer && taskId" class="solution-actions-bar">
      <el-button
        :icon="saved ? StarFilled : Star"
        :type="saved ? 'warning' : 'default'"
        size="small"
        :loading="saving"
        @click="toggleSave"
      >
        {{ saved ? '已收藏' : '收藏' }}
      </el-button>
      <el-button
        :type="feedbackGiven === 'USEFUL' ? 'success' : 'default'"
        size="small"
        :disabled="!!feedbackGiven"
        @click="giveFeedback('USEFUL')"
      >
        👍 {{ feedbackGiven === 'USEFUL' ? '已标记' : '有用' }}
      </el-button>
      <el-button
        :type="feedbackGiven === 'USELESS' ? 'danger' : 'default'"
        size="small"
        :disabled="!!feedbackGiven"
        @click="giveFeedback('USELESS')"
      >
        👎 {{ feedbackGiven === 'USELESS' ? '已标记' : '没用' }}
      </el-button>
      <el-dropdown @command="handleRegenerate" trigger="click">
        <el-button :icon="Switch" size="small" :loading="regenerating">
          一键变体
        </el-button>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="VIDEO_SCRIPT">📹 脚本版</el-dropdown-item>
            <el-dropdown-item command="TITLE_COVER">📝 标题封面版</el-dropdown-item>
            <el-dropdown-item command="SHOOTING_EDITING">🎬 拍摄清单版</el-dropdown-item>
            <el-dropdown-item command="DATA_REVIEW">📊 复盘版</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
      <el-button :icon="ChatLineSquare" size="small" type="primary" plain @click="emit('followUp', taskId, visibleSection?.title || '')">
        继续追问
      </el-button>
    </div>

    <!-- Empty / demo -->
    <div v-else-if="!polling && !error" class="empty-state">
      <div class="empty-state-icon">
        <el-icon :size="24"><ReadingLamp /></el-icon>
      </div>
      <div>
        <strong>刚入门？点个试试 👇</strong>
        <span>选一个问题，AI 自动填充并生成方案</span>
      </div>
      <div class="demo-list">
        <button
          v-for="q in getRecommendedDemos()"
          :key="q.label"
          type="button"
          class="demo-button"
          @click="emit('demoQuestion', q.question, q.scenario)"
        >
          {{ q.label }}
        </button>
      </div>
      <div class="demo-hint">
        或在左侧选择场景 → 输入你的问题 → 点击「生成方案」
      </div>
    </div>
  </section>
</template>
