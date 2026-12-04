<script setup lang="ts">
import { computed } from 'vue'
import { RouterView } from 'vue-router'
import { ElConfigProvider } from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import enUs from 'element-plus/es/locale/lang/en'
import { useAppStore } from '@/stores/app'

const appStore = useAppStore()
const elementLocale = computed(() => (appStore.locale === 'zh-CN' ? zhCn : enUs))
</script>

<template>
  <ElConfigProvider :locale="elementLocale" size="default">
    <RouterView />
  </ElConfigProvider>
</template>
