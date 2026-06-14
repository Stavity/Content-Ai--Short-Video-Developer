<script setup lang="ts">
import type { ConversationRecordResponse } from '../api/conversation'

defineProps<{
  history: ConversationRecordResponse[]
  activeTaskId: string
}>()

const emit = defineEmits<{
  select: [record: ConversationRecordResponse]
}>()

function statusLabel(status: ConversationRecordResponse['status']) {
  const labels = {
    PENDING: '排队中',
    PROCESSING: '生成中',
    SUCCEEDED: '已完成',
    FAILED: '失败'
  }
  return labels[status]
}
</script>

<template>
  <aside class="panel history-panel">
    <div class="history-head">
      <div class="panel-title">历史记录</div>
      <span>{{ history.length }}</span>
    </div>
    <div v-if="history.length === 0" class="empty-history">
      <strong>暂无记录</strong>
      <span>提交过的问题会沉淀在这里，方便你回看和继续优化。</span>
    </div>
    <button
      v-for="record in history"
      :key="record.taskId"
      class="history-item"
      :class="{ active: record.taskId === activeTaskId }"
      type="button"
      @click="emit('select', record)"
    >
      <span class="history-status" :data-status="record.status" aria-hidden="true"></span>
      <span class="history-question">{{ record.question }}</span>
      <span class="history-meta">{{ statusLabel(record.status) }}</span>
    </button>
  </aside>
</template>
