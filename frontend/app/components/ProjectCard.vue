<script setup lang="ts">
import { projectStages, type Project } from '~/types/project'
defineProps<{ project: Project }>()
const tags = (value: string | null) => (value || '').split(/[,，、;；|｜]/).map(x => x.trim()).filter(Boolean).slice(0, 5)
</script>
<template>
  <article class="flex min-w-0 flex-col overflow-hidden rounded-2xl border border-gray-200 bg-white shadow-sm">
    <img v-if="project.coverImage" :src="project.coverImage" :alt="`${project.title}封面`" loading="lazy" class="aspect-video w-full object-cover" />
    <div class="flex min-w-0 flex-1 flex-col p-5 sm:p-6">
      <span class="mb-3 self-start rounded-full bg-emerald-50 px-3 py-1 text-xs text-emerald-800">{{ projectStages[project.projectStage] || '规划中' }}</span>
      <h2 class="break-words text-xl font-semibold leading-8"><NuxtLink :to="`/projects/${project.projectSlug}`" class="hover:text-blue-600">{{ project.title }}</NuxtLink></h2>
      <p class="mt-3 flex-1 break-words text-sm leading-7 text-gray-600">{{ project.summary }}</p>
      <div class="my-4 flex flex-wrap gap-2"><span v-for="tag in tags(project.tags)" :key="tag" class="rounded bg-gray-100 px-2 py-1 text-xs text-gray-700">{{ tag }}</span></div>
      <NuxtLink :to="`/projects/${project.projectSlug}`" class="inline-flex min-h-11 items-center self-start text-sm font-medium text-blue-700">查看项目 <span aria-hidden="true" class="ml-2">→</span></NuxtLink>
    </div>
  </article>
</template>
