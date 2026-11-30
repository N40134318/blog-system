<script setup lang="ts">
const auth = useAuth()
const route = useRoute()
const menuOpen = ref(false)
const loggedIn = computed(() => !!auth.accessToken.value)
const admin = computed(() => auth.role.value === 'admin')
const navigation = computed(() => [
  { to: '/', label: '首页' }, { to: '/posts', label: '文章' }, { to: '/projects', label: '作品集' },
  { to: '/about', label: '关于' }, { to: '/categories', label: '分类' }, { to: '/tags', label: '标签' },
  ...(loggedIn.value ? [{ to: '/my-posts', label: '我的文章' }, { to: '/create-post', label: '写作' }] : []),
  ...(admin.value ? [{ to: '/dashboard', label: '后台' }] : [])
])
watch(() => route.fullPath, () => { menuOpen.value = false })
</script>
<template>
  <div class="min-h-screen min-w-0 bg-gray-100 text-gray-900">
    <a href="#main-content" class="sr-only focus:not-sr-only focus:block focus:p-3">跳到正文</a>
    <header class="sticky top-0 z-50 border-b border-gray-200 bg-white/95 backdrop-blur" @keydown.esc="menuOpen = false">
      <div class="mx-auto flex max-w-6xl items-center justify-between gap-2 px-4 py-3">
        <NuxtLink to="/" class="shrink-0 text-base font-bold sm:text-lg">Rainstorm Blog</NuxtLink>
        <nav aria-label="主导航" class="hidden min-w-0 flex-wrap items-center gap-4 text-sm text-gray-600 lg:flex"><NuxtLink v-for="item in navigation" :key="item.to" :to="item.to" class="py-2 hover:text-blue-600">{{ item.label }}</NuxtLink></nav>
        <div class="flex shrink-0 items-center gap-1 sm:gap-2">
          <button v-if="loggedIn" class="min-h-11 rounded-lg px-3 text-sm hover:bg-gray-100" @click="auth.logout()">退出</button>
          <template v-else><NuxtLink to="/login" class="inline-flex min-h-11 items-center rounded-lg px-3 text-sm hover:bg-gray-100">登录</NuxtLink><NuxtLink to="/register" class="hidden min-h-11 items-center rounded-lg bg-gray-900 px-3 text-sm text-white sm:inline-flex">注册</NuxtLink></template>
          <button type="button" aria-controls="mobile-navigation" :aria-expanded="menuOpen" class="inline-flex min-h-11 min-w-11 items-center justify-center rounded-lg border border-gray-200 px-2 text-sm lg:hidden" @click="menuOpen = !menuOpen">{{ menuOpen ? '收起' : '菜单' }}</button>
        </div>
      </div>
      <nav v-if="menuOpen" id="mobile-navigation" aria-label="手机导航" class="mx-auto grid max-h-[70dvh] max-w-6xl grid-cols-2 gap-1 overflow-y-auto border-t border-gray-100 p-3 lg:hidden"><NuxtLink v-for="item in navigation" :key="item.to" :to="item.to" class="flex min-h-11 items-center rounded-lg px-4 text-sm hover:bg-gray-100" @click="menuOpen = false">{{ item.label }}</NuxtLink><NuxtLink v-if="!loggedIn" to="/register" class="flex min-h-11 items-center rounded-lg px-4 text-sm" @click="menuOpen = false">注册</NuxtLink></nav>
    </header>
    <main id="main-content" class="min-w-0"><slot /></main>
    <footer class="mt-12 border-t border-gray-200 px-4 py-6 text-center text-sm text-gray-500">技术文章与项目实践 · Rainstorm Blog</footer>
  </div>
</template>
