<script setup lang="ts">
import { ref, watch, onMounted } from 'vue'
import { listItems, deleteItem, type SavedItem } from '../api/library'
import { ElMessage, ElMessageBox } from 'element-plus'

const props = defineProps<{
  activeTaskId: string
  refreshKey: number
}>()

const emit = defineEmits<{
  select: [item: SavedItem]
}>()

const items = ref<SavedItem[]>([])
const loading = ref(false)

async function fetchItems() {
  loading.value = true
  try {
    items.value = await listItems(50)
  } catch {
    /* not logged in or network error */
  } finally {
    loading.value = false
  }
}

watch(() => props.refreshKey, fetchItems)
onMounted(fetchItems)

async function handleDelete(item: SavedItem, event: MouseEvent) {
  event.stopPropagation()
  try {
    await ElMessageBox.confirm('确定删除这条收藏吗？', '删除收藏', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteItem(item.taskId, item.sectionTitle || undefined)
    items.value = items.value.filter(i => i.taskId !== item.taskId || i.sectionTitle !== item.sectionTitle)
    ElMessage.success('已删除收藏')
  } catch {
    /* cancelled */
  }
}
</script>

<template>
  <aside class="panel saved-panel">
    <div class="saved-head">
      <div class="panel-title">收藏记录</div>
      <span v-if="items.length">{{ items.length }}</span>
    </div>
    <div v-if="!loading && items.length === 0" class="empty-saved">
      <strong>暂无收藏</strong>
      <span>收藏的方案会展示在这里，方便你快速回顾。</span>
    </div>
    <div v-if="loading" class="empty-saved">
      <span>加载中…</span>
    </div>
    <button
      v-for="item in items"
      :key="item.id"
      class="saved-item"
      :class="{ active: item.taskId === activeTaskId }"
      type="button"
      @click="emit('select', item)"
    >
      <span class="saved-item-title">{{ item.title }}</span>
      <span class="saved-item-del" title="删除收藏" @click="handleDelete(item, $event)">&times;</span>
    </button>
  </aside>
</template>
