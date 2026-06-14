<script setup lang="ts">
import { computed } from 'vue'
import { UserFilled } from '@element-plus/icons-vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import { useAuthStore } from '../../stores/auth'

const authStore = useAuthStore()

const tierLabel = computed(() => authStore.currentUser?.tier || 'FREE')
const quotaText = computed(() => {
  const user = authStore.currentUser
  if (!user) {
    return '登录后保存历史'
  }
  return `剩余 ${authStore.remainingQuota}/${authStore.quotaLimit}`
})

const profileLabel = computed(() => {
  const profile = authStore.creatorProfile
  if (!profile) {
    return '完善画像'
  }
  return `${profile.platform} · ${profile.followerRange}`
})

async function handleLogout() {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '退出确认', {
      confirmButtonText: '退出',
      cancelButtonText: '取消',
      type: 'warning'
    })
    authStore.logout()
    ElMessage.success('已退出登录')
    window.location.reload()
  } catch {
    /* cancelled */
  }
}
</script>

<template>
  <div class="user-badge">
    <template v-if="authStore.isLoggedIn && authStore.currentUser">
      <div class="user-avatar">
        <el-icon><UserFilled /></el-icon>
      </div>
      <div class="user-info">
        <strong>{{ authStore.currentUser.nickname || authStore.currentUser.username }}</strong>
        <span>{{ tierLabel }} · {{ quotaText }}</span>
      </div>
      <el-button size="small" text @click="authStore.openProfileDialog">{{ profileLabel }}</el-button>
      <el-button
        v-if="authStore.currentUser.tier !== 'PRO'"
        size="small"
        type="primary"
        @click="authStore.openUpgradeDialog"
      >
        升级 PRO
      </el-button>
      <el-button size="small" text @click="handleLogout">退出</el-button>
    </template>
    <template v-else>
      <span class="login-hint">登录后保存历史和额度</span>
      <el-button type="primary" size="small" @click="authStore.openLoginDialog">
        登录 / 注册
      </el-button>
    </template>
  </div>
</template>
