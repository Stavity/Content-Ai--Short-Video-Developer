<script setup lang="ts">
import { reactive, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../../stores/auth'

const authStore = useAuthStore()

const form = reactive({
  platform: '小红书',
  followerRange: '0-100',
  contentNiche: '',
  creatorStage: '刚准备开始',
  primaryGoal: '涨粉',
  painPoints: ''
})

const platformOptions = ['小红书', '抖音', 'B站', '视频号', '快手']
const followerOptions = ['0-100', '100-1000', '1000-1万', '1万-10万', '10万+']
const stageOptions = ['刚准备开始', '已发过几条', '稳定更新中', '想商业化']
const goalOptions = ['涨粉', '提高播放', '提高转化', '打造人设', '接广告/变现']
const nicheOptions = ['美妆护肤', '探店本地生活', '学习成长', '职场成长', '宠物', '穿搭', '知识科普', '好物种草']

watch(
  () => authStore.creatorProfile,
  profile => {
    if (!profile) return
    form.platform = profile.platform
    form.followerRange = profile.followerRange
    form.contentNiche = profile.contentNiche
    form.creatorStage = profile.creatorStage
    form.primaryGoal = profile.primaryGoal
    form.painPoints = profile.painPoints || ''
  },
  { immediate: true }
)

async function submit() {
  if (!form.contentNiche.trim()) {
    ElMessage.warning('请填写内容赛道')
    return
  }
  try {
    await authStore.saveCreatorProfile({
      platform: form.platform,
      followerRange: form.followerRange,
      contentNiche: form.contentNiche.trim(),
      creatorStage: form.creatorStage,
      primaryGoal: form.primaryGoal,
      painPoints: form.painPoints.trim()
    })
    ElMessage.success('创作者画像已保存')
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '保存失败')
  }
}
</script>

<template>
  <el-dialog
    v-model="authStore.profileDialogVisible"
    width="560px"
    class="profile-dialog"
    title="初始化创作者画像"
    :close-on-click-modal="Boolean(authStore.creatorProfile)"
    :show-close="Boolean(authStore.creatorProfile)"
  >
    <p class="dialog-intro">填写后，AI 会按你的平台、粉丝阶段和目标推荐问题，并生成更贴合的解决方案。</p>
    <el-form label-position="top" @submit.prevent>
      <div class="profile-form-grid">
        <el-form-item label="主要平台">
          <el-select v-model="form.platform" class="full-width">
            <el-option v-for="item in platformOptions" :key="item" :label="item" :value="item" />
          </el-select>
        </el-form-item>
        <el-form-item label="当前粉丝数">
          <el-select v-model="form.followerRange" class="full-width">
            <el-option v-for="item in followerOptions" :key="item" :label="item" :value="item" />
          </el-select>
        </el-form-item>
        <el-form-item label="内容赛道">
          <el-select v-model="form.contentNiche" filterable allow-create class="full-width" placeholder="选择或输入赛道">
            <el-option v-for="item in nicheOptions" :key="item" :label="item" :value="item" />
          </el-select>
        </el-form-item>
        <el-form-item label="创作阶段">
          <el-select v-model="form.creatorStage" class="full-width">
            <el-option v-for="item in stageOptions" :key="item" :label="item" :value="item" />
          </el-select>
        </el-form-item>
        <el-form-item label="当前目标">
          <el-select v-model="form.primaryGoal" class="full-width">
            <el-option v-for="item in goalOptions" :key="item" :label="item" :value="item" />
          </el-select>
        </el-form-item>
      </div>
      <el-form-item label="主要困难">
        <el-input
          v-model="form.painPoints"
          type="textarea"
          :rows="3"
          maxlength="500"
          show-word-limit
          placeholder="例如：不知道怎么选题，标题点击率低，拍口播不自然"
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button v-if="authStore.creatorProfile" @click="authStore.closeProfileDialog">稍后修改</el-button>
      <el-button type="primary" :loading="authStore.loading" @click="submit">保存画像</el-button>
    </template>
  </el-dialog>
</template>
