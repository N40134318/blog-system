<script setup lang="ts">
useSeoMeta({ title: '关于 · Rainstorm Blog', description: '关于这个博客，以及全栈开发、基础设施和本地模型实验的技术实践。' })
const directions = [
  { title: '全栈开发', text: '关注从内容、接口和数据到页面体验的完整实现过程。' },
  { title: '基础设施', text: '记录服务部署、可观测性、故障排查和可恢复的工程实践。' },
  { title: '本地模型与工作流', text: '围绕实际任务开展实验，说明环境、结果和适用边界。' }
]
</script>
<template>
  <div class="mx-auto min-w-0 max-w-5xl px-4 py-8 sm:py-12">
    <section class="rounded-2xl border border-gray-200 bg-white p-6 sm:p-10"><p class="text-sm text-blue-700">About</p><h1 class="mt-4 text-3xl font-bold sm:text-4xl">技术实践，持续记录</h1><p class="mt-5 max-w-3xl text-base leading-8 text-gray-600">这里以博客为主，记录遇到的问题、解决过程和技术选择。作品集集中展示项目的目标、实现与成果；每项实践也保留尚未完成的部分和适用边界。</p><div class="mt-6 flex flex-wrap gap-3"><NuxtLink to="/posts" class="portfolio-button !bg-gray-900 !text-white">浏览文章</NuxtLink><NuxtLink to="/projects" class="portfolio-button">查看作品集</NuxtLink></div></section>
    <section class="mt-6 grid min-w-0 gap-4 md:grid-cols-3"><article v-for="item in directions" :key="item.title" class="min-w-0 rounded-2xl border border-gray-200 bg-white p-6"><h2 class="text-lg font-semibold">{{ item.title }}</h2><p class="mt-3 text-sm leading-7 text-gray-600">{{ item.text }}</p></article></section>
  </div>
</template>
