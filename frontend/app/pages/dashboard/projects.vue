<script setup lang="ts">
import { projectStages, type Project } from '~/types/project'
definePageMeta({ middleware: 'auth', layout: 'admin' })
const api = useApi()
const posts = ref<(Project & { status: string; weight: number })[]>([])
const keyword = ref('')
const page = ref(0)
const totalPages = ref(0)
const loading = ref(true)
const errorMessage = ref('')
const busy = ref<number | null>(null)
const load = async () => {
  loading.value = true; errorMessage.value = ''
  try {
    const data = await api<{ list: typeof posts.value; totalPages: number }>(`/api/admin/posts?contentType=project&page=${page.value}&size=12&keyword=${encodeURIComponent(keyword.value)}`)
    posts.value = data.list; totalPages.value = data.totalPages
  } catch (error: any) { errorMessage.value = error.message || '项目加载失败' }
  finally { loading.value = false }
}
const publish = async (project: typeof posts.value[number]) => {
  const next = project.status === 'published' ? 'draft' : 'published'
  if (!confirm(next === 'published' ? '请确认正文、截图与链接均可公开。现在发布项目？' : '将项目撤回为草稿？')) return
  busy.value = project.id
  try { await api(`/api/posts/${project.id}/status`, { method: 'PUT', body: { status: next } }); await load() }
  catch (error: any) { errorMessage.value = error.message }
  finally { busy.value = null }
}
const remove = async (project: Project) => {
  if (!confirm(`删除项目“${project.title}”？相关技术文章会保留。`)) return
  busy.value = project.id
  try { await api(`/api/posts/${project.id}`, { method: 'DELETE' }); await load() }
  catch (error: any) { errorMessage.value = error.message }
  finally { busy.value = null }
}
onMounted(load)
</script>
<template>
  <div class="min-w-0 space-y-5">
    <header class="flex flex-col gap-4 rounded-2xl border border-gray-200 bg-white p-5 sm:flex-row sm:items-center sm:justify-between"><div class="min-w-0"><h1 class="text-2xl font-bold">项目管理</h1><p class="mt-2 text-sm leading-7 text-gray-600">维护项目正文、公开链接、进度和排序。仅已发布项目出现在作品集中。</p></div><NuxtLink to="/create-post?type=project" class="portfolio-button shrink-0 !bg-gray-900 !text-white">新建项目</NuxtLink></header>
    <form class="flex min-w-0 flex-col gap-3 sm:flex-row" @submit.prevent="page = 0; load()"><input v-model="keyword" aria-label="搜索项目" class="portfolio-input min-w-0 flex-1" placeholder="搜索项目标题或正文" /><button class="portfolio-button">搜索</button></form>
    <p v-if="errorMessage" role="alert" class="break-words rounded-xl bg-red-50 p-4 text-red-700">{{ errorMessage }}</p>
    <p v-if="loading" class="py-5 text-gray-500">正在加载…</p>
    <EmptyState v-else-if="!posts.length" title="还没有项目" description="使用现有 Markdown 编辑器整理项目，确认内容后再发布。" action-text="新建项目" action-to="/create-post?type=project" />
    <div v-else class="grid min-w-0 gap-4 lg:grid-cols-2"><article v-for="project in posts" :key="project.id" class="min-w-0 rounded-2xl border border-gray-200 bg-white p-5"><h2 class="break-words text-xl font-semibold">{{ project.title }}</h2><p class="mt-3 break-words text-sm leading-7 text-gray-600">{{ project.summary }}</p><div class="my-4 flex flex-wrap gap-2 text-xs"><span class="rounded bg-gray-100 px-3 py-1">{{ project.status === 'published' ? '已发布' : '草稿' }}</span><span class="rounded bg-blue-50 px-3 py-1">{{ projectStages[project.projectStage] }}</span><span class="rounded bg-gray-100 px-3 py-1">排序权重 {{ project.weight }}</span></div><div class="flex flex-wrap gap-2"><NuxtLink :to="`/edit-post/${project.id}`" class="portfolio-button">编辑</NuxtLink><NuxtLink :to="project.status === 'published' ? `/projects/${project.projectSlug}` : `/posts/${project.id}`" class="portfolio-button">{{ project.status === 'published' ? '查看' : '预览草稿' }}</NuxtLink><button class="portfolio-button" :disabled="busy === project.id" @click="publish(project)">{{ project.status === 'published' ? '撤回草稿' : '发布' }}</button><button class="portfolio-button !text-red-700" :disabled="busy === project.id" @click="remove(project)">删除</button></div></article></div>
    <nav v-if="totalPages > 1" class="flex items-center justify-between gap-3" aria-label="项目管理分页"><button :disabled="page === 0" class="portfolio-button" @click="page--; load()">上一页</button><span>{{ page + 1 }} / {{ totalPages }}</span><button :disabled="page + 1 >= totalPages" class="portfolio-button" @click="page++; load()">下一页</button></nav>
  </div>
</template>
