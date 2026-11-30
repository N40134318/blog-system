export type ProjectFields = {
  projectSlug: string; projectStage: string; repoUrl: string; demoUrl: string; evidenceUrl: string
}
export type Project = ProjectFields & {
  id: number; title: string; summary: string; content?: string; tags: string | null;
  coverImage: string | null; updatedAt: number | null
}
export const projectStages: Record<string, string> = {
  planning: '规划中', active: '进行中', maintained: '持续维护', completed: '已完成', paused: '已暂停'
}
export const emptyProjectFields = (): ProjectFields => ({
  projectSlug: '', projectStage: 'planning', repoUrl: '', demoUrl: '', evidenceUrl: ''
})
