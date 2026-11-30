<script setup lang="ts">
import { projectStages, type ProjectFields } from '~/types/project'
const props = defineProps<{ modelValue: ProjectFields; locked?: boolean }>()
const emit = defineEmits<{ 'update:modelValue': [value: ProjectFields]; template: [title: string, body: string] }>()
const update = (key: keyof ProjectFields, value: string) => emit('update:modelValue', { ...props.modelValue, [key]: value })
const templates = [
  ['Blog System', 'blog-system'], ['Ops Console 内网运维控制台', 'ops-console'], ['Homelab 基础设施', 'homelab'],
  ['Strata 本地大模型推理实验', 'strata'], ['AI 多媒体工作流', 'ai-media'], ['AI Coding 执行边界实验', 'ai-coding'], ['毕业设计', 'graduation']
]
const selectTemplate = (event: Event) => {
  const item = templates.find(t => t[1] === (event.target as HTMLSelectElement).value)
  if (!item) return
  update('projectSlug', item[1]!)
  emit('template', item[0]!, '用一句话介绍这个项目。\n\n## 背景与目标\n\n## 实现与架构\n\n## 功能展示\n\n## 结果与证据\n写明测试日期、条件和适用范围。\n\n## 个人贡献\n区分本人工作、协作和 AI 辅助。\n\n## 限制与后续\n')
}
</script>
<template>
  <fieldset class="min-w-0 rounded-2xl border border-blue-100 bg-blue-50/50 p-4 sm:p-5">
    <legend class="px-2 font-semibold text-gray-900">项目资料</legend>
    <div class="grid min-w-0 gap-4 sm:grid-cols-2">
      <label v-if="!locked" class="sm:col-span-2">使用正文模板（可选）
        <select class="portfolio-input mt-2" aria-label="项目模板" @change="selectTemplate"><option value="">选择一个项目</option><option v-for="item in templates" :key="item[1]" :value="item[1]">{{ item[0] }}</option></select>
      </label>
      <label>项目地址名称
        <input class="portfolio-input mt-2" aria-label="项目地址名称" :value="modelValue.projectSlug" :readonly="locked" placeholder="例如 ops-console" maxlength="100" @input="update('projectSlug', ($event.target as HTMLInputElement).value)" />
        <span class="mt-1 block text-xs text-gray-500">小写英文、数字和短横线；创建后保持不变。</span>
      </label>
      <label>项目进度
        <select class="portfolio-input mt-2" aria-label="项目进度" :value="modelValue.projectStage" @change="update('projectStage', ($event.target as HTMLSelectElement).value)"><option v-for="(label, key) in projectStages" :key="key" :value="key">{{ label }}</option></select>
      </label>
      <label v-for="field in ([['repoUrl','公开代码'],['demoUrl','公开演示'],['evidenceUrl','公开证明材料']] as const)" :key="field[0]" class="min-w-0 sm:col-span-2">{{ field[1] }}
        <input class="portfolio-input mt-2" type="url" :aria-label="field[1]" :value="modelValue[field[0]]" placeholder="https://…（可留空）" maxlength="500" @input="update(field[0], ($event.target as HTMLInputElement).value)" />
      </label>
    </div>
    <p class="mt-4 text-sm leading-6 text-gray-600">项目进度与草稿/发布状态分别维护。正文、截图和链接请只使用已确认可公开的材料。</p>
  </fieldset>
</template>
