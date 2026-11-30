<script setup lang="ts">
import { renderMarkdown, renderMermaid } from '~/composables/useMarkdown'
const props = defineProps<{ content: string }>()
const root = ref<HTMLElement | null>(null)
const html = computed(() => renderMarkdown(props.content))
const enhance = async () => { await nextTick(); if (root.value) await renderMermaid(root.value) }
onMounted(enhance)
watch(html, enhance)
const copyCode = async (event: MouseEvent) => {
  const button = (event.target as HTMLElement).closest<HTMLButtonElement>('.code-copy-btn')
  if (!button) return
  try {
    const encoded = button.closest('.code-block')?.getAttribute('data-code') || ''
    await navigator.clipboard.writeText(decodeURIComponent(encoded))
    button.textContent = '已复制'
  } catch { button.textContent = '复制失败' }
}
</script>
<template><div ref="root" class="markdown-body min-w-0" @click="copyCode" v-html="html"></div></template>
