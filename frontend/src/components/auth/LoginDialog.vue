<script setup lang="ts">
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { creatorTypeOptions, useAuthStore } from '../../stores/auth'
import type { CreatorType } from '../../api/auth'

const authStore = useAuthStore()
const mode = ref<'login' | 'register'>('login')

const form = reactive({
  username: '',
  password: '',
  nickname: '',
  creatorType: 'PERSONAL_CREATOR' as CreatorType
})

async function submit() {
  if (!form.username.trim() || !form.password.trim()) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  try {
    if (mode.value === 'login') {
      await authStore.login({ username: form.username, password: form.password })
      ElMessage.success('登录成功')
    } else {
      await authStore.register({
        username: form.username,
        password: form.password,
        nickname: form.nickname,
        creatorType: form.creatorType
      })
      ElMessage.success('注册成功')
    }
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '操作失败')
  }
}
</script>

<template>
  <el-dialog
    v-model="authStore.loginDialogVisible"
    width="420px"
    class="login-dialog"
    :title="mode === 'login' ? '登录账号' : '注册账号'"
  >
    <div class="auth-tabs">
      <button
        type="button"
        :class="{ active: mode === 'login' }"
        @click="mode = 'login'"
      >
        登录
      </button>
      <button
        type="button"
        :class="{ active: mode === 'register' }"
        @click="mode = 'register'"
      >
        注册
      </button>
    </div>

    <el-form label-position="top" @submit.prevent>
      <el-form-item label="用户名">
        <el-input v-model="form.username" maxlength="64" placeholder="请输入用户名" />
      </el-form-item>
      <el-form-item label="密码">
        <el-input
          v-model="form.password"
          type="password"
          maxlength="64"
          show-password
          placeholder="至少 6 位"
          @keydown.enter.prevent="submit"
        />
      </el-form-item>
      <template v-if="mode === 'register'">
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" maxlength="64" placeholder="展示在页面右上角" />
        </el-form-item>
        <el-form-item label="创作者身份">
          <el-select v-model="form.creatorType" class="full-width">
            <el-option
              v-for="item in creatorTypeOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
      </template>
    </el-form>

    <template #footer>
      <el-button @click="authStore.closeLoginDialog">取消</el-button>
      <el-button type="primary" :loading="authStore.loading" @click="submit">
        {{ mode === 'login' ? '登录' : '注册并登录' }}
      </el-button>
    </template>
  </el-dialog>
</template>
