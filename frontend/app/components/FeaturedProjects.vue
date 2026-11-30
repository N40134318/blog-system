<script setup lang="ts">
import type { ApiResponse } from '~/types/api'
import type { Project } from '~/types/project'
const { data } = await useAsyncData('featured-projects', () => $fetch<ApiResponse<{ list: Project[] }>>('/api/projects?size=2'))
</script>
<template>
  <section v-if="data?.data?.list?.length" class="mx-auto max-w-6xl px-4 py-8">
    <div class="mb-5 flex items-center justify-between gap-4"><h2 class="text-2xl font-semibold">精选项目</h2><NuxtLink to="/projects" class="text-sm text-blue-700">全部项目 →</NuxtLink></div>
    <div class="grid min-w-0 gap-5 md:grid-cols-2"><ProjectCard v-for="project in data.data.list" :key="project.id" :project="project" /></div>
  </section>
</template>
