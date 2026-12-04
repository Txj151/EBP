<script setup lang="ts">
import { ElButton, ElResult } from 'element-plus'
import { useRouter } from 'vue-router'

const router = useRouter()
</script>

<template>
  <div class="ebp-error-page">
    <ElResult status="404" title="404" sub-title="页面不存在或已被移除">
      <template #extra>
        <ElButton type="primary" @click="router.push('/')">返回首页</ElButton>
      </template>
    </ElResult>
  </div>
</template>

<style scoped lang="scss">
.ebp-error-page {
  display: flex;
  min-height: 100vh;
  align-items: center;
  justify-content: center;
  background: var(--ebp-color-bg-page);
}
</style>
