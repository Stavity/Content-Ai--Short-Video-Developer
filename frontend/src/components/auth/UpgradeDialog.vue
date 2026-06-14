<script setup lang="ts">
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../../stores/auth'

const authStore = useAuthStore()

async function upgrade() {
  try {
    await authStore.upgradeToPro()
    ElMessage.success('已升级为 PRO，额度 1500 次/月')
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '升级失败')
  }
}
</script>

<template>
  <el-dialog
    v-model="authStore.upgradeDialogVisible"
    width="460px"
    class="upgrade-dialog"
    title="升级 PRO"
  >
    <div class="upgrade-card">
      <div>
        <span class="price-label">Creator Pro</span>
        <strong>99 元 / 月</strong>
        <p>升级后立即获得 1500 次/月 AI 问答额度，适合连续做选题、脚本和复盘。</p>
      </div>
      <div class="quota-box">
        <b>1500</b>
        <span>次/月</span>
      </div>
    </div>
    <el-alert
      title="当前为 MVP 演示支付：点击确认后直接开通 PRO，不接真实支付渠道。"
      type="info"
      :closable="false"
      show-icon
    />

    <template #footer>
      <el-button @click="authStore.closeUpgradeDialog">取消</el-button>
      <el-button type="primary" :loading="authStore.loading" @click="upgrade">
        确认支付 99 元并开通
      </el-button>
    </template>
  </el-dialog>
</template>
