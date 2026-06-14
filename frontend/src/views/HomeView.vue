<script setup lang="ts">
import { ref, computed, watch, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import QuestionInput from '../components/QuestionInput.vue'
import SolutionPanel from '../components/SolutionPanel.vue'
import HistoryList from '../components/HistoryList.vue'
import SavedList from '../components/SavedList.vue'
import OnboardingGuide from '../components/OnboardingGuide.vue'
import LoginDialog from '../components/auth/LoginDialog.vue'
import ProfileDialog from '../components/auth/ProfileDialog.vue'
import UpgradeDialog from '../components/auth/UpgradeDialog.vue'
import UserBadge from '../components/auth/UserBadge.vue'
import { useConversationStore } from '../stores/conversation'
import { useAuthStore } from '../stores/auth'
import { hasSeenOnboarding } from '../utils/onboarding'
import type { PromptScenario } from '../api/conversation'
import type { SavedItem } from '../api/library'


const store = useConversationStore()
const authStore = useAuthStore()

onMounted(async () => {
  await authStore.loadCurrentUser()
  if (authStore.isLoggedIn) {
    store.loadHistory().catch(error => {
      store.error = error instanceof Error ? error.message : '历史记录加载失败'
    })
  }
})

// 登录态变化时同步拉取历史记录
watch(() => authStore.isLoggedIn, (loggedIn) => {
  if (loggedIn) {
    store.loadHistory().catch(error => {
      store.error = error instanceof Error ? error.message : '历史记录加载失败'
    })
  }
})

/* ===== Onboarding ===== */
const showOnboarding = ref(false)

onMounted(() => {
  if (!hasSeenOnboarding()) {
    // 等 DOM 渲染完再弹引导，避免跟 loadCurrentUser 抢视觉
    setTimeout(() => { showOnboarding.value = true }, 600)
  }
})

/* ===== Demo question from empty state ===== */
function handleDemoQuestion(question: string, scenario: string) {
  store.ask(question, scenario as PromptScenario)
}

/* ===== Saved items ===== */
const savedRefreshKey = ref(0)

function selectSavedItem(item: SavedItem) {
  store.currentAnswer = item.content
  store.currentTaskId = item.taskId
  store.currentStatus = 'SUCCEEDED'
  store.question = item.title
  store.error = ''
}

/* ===== Follow-up dialog ===== */
const followUpVisible = ref(false)
const followUpTaskId = ref('')
const followUpQuestion = ref('')
const followUpSection = ref('')

const followUpSuggestions = computed<Record<PromptScenario, string[]>>(() => ({
  ACCOUNT_POSITIONING: [
    '再深入分析一下竞品',
    '帮我具体设计栏目和内容边界',
    '这个定位下最容易爆的内容类型是什么？'
  ],
  TOPIC_PLANNING: [
    '帮我把这几个选题排个优先级',
    '围绕这个方向再策划 3 期',
    '结合近期热点重新出一版'
  ],
  VIDEO_SCRIPT: [
    '帮我换个风格再写一版',
    '把脚本改成口播版更方便拍',
    '这个脚本拍摄时容易踩哪些坑？'
  ],
  TITLE_COVER: [
    '再多写 5 个不同角度的标题',
    '帮我设计封面构图和配色方案',
    '这些标题里哪个最有可能爆？'
  ],
  SHOOTING_EDITING: [
    '帮我列一份详细的拍摄清单',
    '推荐适合新手的低成本拍摄设备',
    '剪辑节奏怎么把控才不拖沓？'
  ],
  PUBLISH_OPERATION: [
    '写一份完整的发布检查清单',
    '评论区互动话术有什么建议？',
    '发布后黄金 1 小时具体怎么做？'
  ],
  DATA_REVIEW: [
    '帮我具体分析数据差的原因',
    '下一条视频怎么优化才有效？',
    '什么情况下应该果断换选题方向？'
  ],
  AI_EFFICIENCY: [
    '帮我设计完整的 AI 创作工作流',
    '推荐几个好用的 AI 创作工具',
    '怎么让 AI 写的内容不显得 AI？'
  ]
}))

function openFollowUp(taskId: string, sectionTitle = '') {
  followUpTaskId.value = taskId
  followUpSection.value = sectionTitle
  followUpQuestion.value = ''
  followUpVisible.value = true
}

function submitFollowUp() {
  const text = followUpQuestion.value.trim()
  if (!text) {
    ElMessage.warning('请输入追问内容')
    return
  }
  store.followUp(followUpTaskId.value, text)
  followUpVisible.value = false
}
</script>

<template>
  <main class="app-shell">
    <header class="app-header">
      <div>
        <span class="app-kicker">Creator AI Desk</span>
        <h1>短视频小白 AI 顾问</h1>
        <p>输入你的创作问题，获得可执行的选题、脚本和运营建议。</p>
      </div>
      <UserBadge />
    </header>

    <section class="workspace">
      <QuestionInput
        :loading="store.loading"
        @submit="store.ask"
      />
      <SolutionPanel
        :task-id="store.currentTaskId"
        :status="store.currentStatus"
        :answer="store.currentAnswer"
        :error="store.error"
        :polling="store.polling"
        @regenerate="(taskId: string, target: string) => store.regenerate(taskId, target)"
        @follow-up="(taskId: string, section: string) => openFollowUp(taskId, section)"
        @saved-change="savedRefreshKey++"
        @demo-question="handleDemoQuestion"
      />
      <div class="history-col">
        <HistoryList
          :history="store.history"
          :active-task-id="store.currentTaskId"
          @select="store.selectHistory"
        />
        <SavedList
          :active-task-id="store.currentTaskId"
          :refresh-key="savedRefreshKey"
          @select="selectSavedItem"
        />
        <div class="history-tags">
          <span>大模型驱动</span>
          <span>深度诊断</span>
          <span>实战方案</span>
        </div>
      </div>
    </section>

    <!-- Follow-up Dialog -->
    <el-dialog
      v-model="followUpVisible"
      width="580px"
      class="followup-dialog"
      title="继续追问"
    >
      <div class="followup-context">
        <span class="followup-context-label">当前问题</span>
        <p class="followup-context-text">{{ store.question }}</p>
      </div>

      <div v-if="followUpSection" class="followup-context followup-context--section">
        <span class="followup-context-label">当前查看</span>
        <p class="followup-context-text">{{ followUpSection }}</p>
      </div>

      <div v-if="followUpSuggestions[store.currentScenario]?.length" class="followup-suggestions">
        <span class="followup-suggestions-label">快速追问</span>
        <div class="followup-suggestions-list">
          <button
            v-for="s in followUpSuggestions[store.currentScenario]"
            :key="s"
            type="button"
            class="followup-chip"
            :class="{ active: followUpQuestion === s }"
            @click="followUpQuestion = s"
          >
            {{ s }}
          </button>
        </div>
      </div>

      <el-input
        v-model="followUpQuestion"
        type="textarea"
        :rows="6"
        maxlength="2000"
        show-word-limit
        placeholder="基于方案继续深入提问……"
        @keydown.ctrl.enter.prevent="submitFollowUp"
      />

      <div class="followup-tip">Ctrl + Enter 发送</div>

      <template #footer>
        <el-button @click="followUpVisible = false">取消</el-button>
        <el-button type="primary" :loading="store.loading" @click="submitFollowUp">
          发送追问
        </el-button>
      </template>
    </el-dialog>

    <OnboardingGuide v-if="showOnboarding" @close="showOnboarding = false" />
    <LoginDialog />
    <ProfileDialog />
    <UpgradeDialog />
  </main>
</template>
