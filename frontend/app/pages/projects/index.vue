<script setup lang="ts">
import type { ApiResponse } from '~/types/api'
import type { Project } from '~/types/project'
const page = ref(0)
const { data, error, status, refresh } = await useAsyncData('projects', () => $fetch<ApiResponse<{ list: Project[]; totalPages: number }>>(`/api/projects?page=${page.value}&size=12`), { watch: [page] })
useSeoMeta({ title: '作品集 · Rainstorm Blog', description: '全栈开发、基础设施和本地模型实验的项目实践、实现过程与公开成果。' })
useHead({ link: [{ rel: 'canonical', href: 'https://dev.rainstorm.space/projects' }] })
</script>
<template>
  <div class="mx-auto min-w-0 max-w-6xl px-4 py-8 sm:py-12">
    <header class="mb-8"><p class="text-sm font-medium text-blue-700">Projects</p><h1 class="mt-3 text-3xl font-bold sm:text-4xl">作品集</h1><p class="mt-4 max-w-2xl text-base leading-8 text-gray-600">这里集中整理项目的目标、实现、成果与个人贡献。具体技术问题和过程记录，继续放在博客文章中。</p></header>
    <div v-if="error" role="alert" class="rounded-2xl border border-red-100 bg-white p-6"><p>暂时无法加载项目，请稍后重试。</p><button class="mt-4 min-h-11 text-blue-700" @click="refresh()">重新加载</button></div>
    <div v-else-if="status === 'pending'" class="py-8 text-gray-500">正在加载项目…</div>
    <EmptyState v-else-if="!data?.data?.list?.length" title="项目资料正在整理中" description="先看看博客中的技术文章，更多项目实践会陆续补充。" action-text="浏览文章" action-to="/posts" />
    <div v-else class="grid min-w-0 gap-5 md:grid-cols-2 xl:grid-cols-3"><ProjectCard v-for="project in data.data.list" :key="project.id" :project="project" /></div>
    <nav v-if="(data?.data?.totalPages || 0) > 1" aria-label="作品集分页" class="mt-8 flex items-center justify-between gap-3"><button :disabled="page === 0" class="portfolio-button" @click="page--">上一页</button><span>{{ page + 1 }} / {{ data?.data.totalPages }}</span><button :disabled="page + 1 >= (data?.data?.totalPages || 0)" class="portfolio-button" @click="page++">下一页</button></nav>
  </div>
</template>
