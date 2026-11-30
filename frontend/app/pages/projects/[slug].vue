<script setup lang="ts">
import type { ApiResponse } from '~/types/api'
import { projectStages, type Project } from '~/types/project'
const route = useRoute()
definePageMeta({ key: route => route.fullPath })
const slug = computed(() => String(route.params.slug || ''))
const { data, error } = await useAsyncData(() => `project-${slug.value}`, () => $fetch<ApiResponse<Project>>(`/api/projects/${encodeURIComponent(slug.value)}`))
if (error.value || !data.value?.data) throw createError({ statusCode: error.value?.statusCode === 404 ? 404 : 503, statusMessage: error.value?.statusCode === 404 ? '项目不存在或尚未发布' : '项目暂时无法加载' })
const project = computed(() => data.value!.data)
const { data: related } = await useAsyncData(() => `project-articles-${slug.value}`, () => $fetch<ApiResponse<{ list: { id: number; title: string; summary: string }[] }>>(`/api/posts?project=${encodeURIComponent(slug.value)}&size=12`))
const tags = computed(() => (project.value.tags || '').split(/[,，、;；|｜]/).map(x => x.trim()).filter(Boolean))
const links = computed(() => [{ label: '公开代码', href: project.value.repoUrl }, { label: '在线演示', href: project.value.demoUrl }, { label: '证明材料', href: project.value.evidenceUrl }].filter(x => x.href))
useSeoMeta({ title: () => `${project.value.title} · 作品集`, description: () => project.value.summary, ogTitle: () => project.value.title, ogDescription: () => project.value.summary, ogType: 'article' })
useHead(() => ({ link: [{ rel: 'canonical', href: `https://dev.rainstorm.space/projects/${slug.value}` }] }))
</script>
<template>
  <div class="mx-auto min-w-0 max-w-5xl px-4 py-6 sm:py-10">
    <NuxtLink to="/projects" class="inline-flex min-h-11 items-center text-sm text-blue-700">← 返回作品集</NuxtLink>
    <article class="mt-3 min-w-0 rounded-2xl border border-gray-200 bg-white p-5 shadow-sm sm:p-8">
      <header class="mb-8 min-w-0 border-b border-gray-100 pb-7"><span class="rounded-full bg-emerald-50 px-3 py-1 text-xs text-emerald-800">{{ projectStages[project.projectStage] || '规划中' }}</span><h1 class="mt-4 break-words text-3xl font-bold leading-tight sm:text-4xl">{{ project.title }}</h1><p class="mt-4 break-words text-base leading-8 text-gray-600">{{ project.summary }}</p><div class="mt-4 flex flex-wrap gap-2"><span v-for="tag in tags" :key="tag" class="rounded bg-gray-100 px-3 py-1 text-xs text-gray-700">{{ tag }}</span></div><div v-if="links.length" class="mt-5 flex flex-wrap gap-3"><a v-for="link in links" :key="link.label" :href="link.href!" target="_blank" rel="noopener noreferrer" class="portfolio-button">{{ link.label }} ↗</a></div></header>
      <img v-if="project.coverImage" :src="project.coverImage" :alt="`${project.title}封面`" class="mb-8 max-h-96 w-full rounded-xl object-cover" />
      <ArticleContent :content="project.content || ''" />
    </article>
    <section v-if="related?.data?.list?.length" class="mt-8 min-w-0"><h2 class="mb-4 text-xl font-semibold">相关技术文章</h2><div class="grid min-w-0 gap-4 sm:grid-cols-2"><NuxtLink v-for="post in related.data.list" :key="post.id" :to="`/posts/${post.id}`" class="min-w-0 break-words rounded-xl border border-gray-200 bg-white p-5"><h3 class="font-semibold">{{ post.title }}</h3><p class="mt-2 text-sm leading-7 text-gray-600">{{ post.summary }}</p></NuxtLink></div></section>
  </div>
</template>
