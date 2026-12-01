const http = require('node:http');
const { spawn } = require('node:child_process');
const fs = require('node:fs');
const assert = require('node:assert/strict');
const { chromium } = require(process.env.BLOG_PLAYWRIGHT_PATH || 'playwright');
const project = { id: 9001, title: '作品集布局测试项目', summary: '用于隔离浏览器验收的虚构项目，不包含真实工程资料。', contentType: 'project', projectSlug: 'layout-test', projectStage: 'active', tags: 'Nuxt,Java,测试', coverImage: null, updatedAt: Date.now(), status: 'published', weight: 0, repoUrl: 'https://github.com/example/repo', demoUrl: null, evidenceUrl: null,
  content: '## 项目背景\n\n用于检查手机布局。\n\n## 个人贡献\n\n这是测试内容。\n\n| 指标 | 说明 |\n| --- | --- |\n| 延迟 | 示例数据 |\n\n```javascript\nconst longLine = "' + 'x'.repeat(240) + '";\n```\n\n```mermaid\nflowchart LR\n A[客户端浏览器] --> B[公开入口服务] --> C[请求处理流程] --> D[持久化存储]\n```\n\n```mermaid\ninvalid %% fixture\n```' };
const response = data => ({ code: 200, message: 'success', data });
const homeArticle = { id: 42, title: '首页服务端输出验收文章', summary: '虚构测试内容', tags: '测试', category: '示例', createdAt: Date.UTC(2026, 10, 30, 16, 30) };
let lastCreatedPost;
let homeFixtureFailure = false;
const fixtureServer = http.createServer((req, res) => {
  res.setHeader('Content-Type', 'application/json');
  const path = new URL(req.url, 'http://localhost').pathname;
  if (path === '/api/posts' && req.method === 'POST') {
    let body = '';
    req.on('data', chunk => { body += chunk; });
    req.on('end', () => {
      lastCreatedPost = JSON.parse(body);
      res.end(JSON.stringify(response({ ...lastCreatedPost, id: 9002 })));
    });
    return;
  }
  if (path === '/api/projects/layout-test') return res.end(JSON.stringify(response(project)));
  if (path === '/api/projects') return res.end(JSON.stringify(response({ list: [project], totalPages: 1, totalElements: 1 })));
  if (path === '/api/auth/me') return res.end(JSON.stringify(response({ username: 'fixture-admin', role: 'admin' })));
  if (path === '/api/posts/9001') return res.end(JSON.stringify(response(project)));
  if (path.endsWith('/comments')) return res.end(JSON.stringify(response([])));
  if (path === '/api/posts/hot') return res.end(JSON.stringify(response({ list: [], totalPages: 0, totalElements: 0, size: 6, page: 0 })));
  if (path === '/api/posts') {
    if (homeFixtureFailure) { res.statusCode = 503; return res.end(JSON.stringify({ code: 503, data: null })); }
    return res.end(JSON.stringify(response({ list: [homeArticle], totalPages: 1, totalElements: 1, size: 6, page: 0 })));
  }
  if (path === '/api/admin/posts') return res.end(JSON.stringify(response({ list: [project], totalPages: 1, totalElements: 1 })));
  res.statusCode = 404; res.end(JSON.stringify({ code: 404, message: 'fixture not found', data: null }));
});
const wait = ms => new Promise(resolve => setTimeout(resolve, ms));
(async () => {
  await new Promise(resolve => fixtureServer.listen(4300, '127.0.0.1', resolve));
  const preview = spawn(process.execPath, ['frontend/.output/server/index.mjs'], { env: { ...process.env, PORT: '3100', HOST: '127.0.0.1' }, stdio: 'inherit' });
  let browser;
  try {
    for (let i = 0; i < 60; i++) { try { if ((await fetch('http://127.0.0.1:3100/projects')).ok) break; } catch {} await wait(500); }
    const html = await (await fetch('http://127.0.0.1:3100/projects/layout-test')).text();
    assert(html.includes('用于检查手机布局'), 'Project body must be in SSR HTML');
    const homeHtml = await (await fetch('http://127.0.0.1:3100/')).text();
    assert(homeHtml.includes('首页服务端输出验收文章'), 'Home articles must be visible in SSR HTML without client JavaScript');
    assert(homeHtml.includes('2026/12/01'), 'Server must display the explicit Shanghai date across UTC midnight');
    homeFixtureFailure = true;
    const failedHomeHtml = await (await fetch('http://127.0.0.1:3100/')).text();
    assert(failedHomeHtml.includes('文章加载失败'), 'Home must show a load error instead of an empty article list');
    homeFixtureFailure = false;
    fs.mkdirSync('artifacts/portfolio-ui', { recursive: true });
    browser = await chromium.launch({ headless: true });
    const errors = [];
    for (const width of [320, 390, 768, 1440]) {
      const context = await browser.newContext({ viewport: { width, height: 900 },
        locale: width === 390 ? 'zh-CN' : 'en-US', timezoneId: width === 390 ? 'Asia/Shanghai' : 'America/Los_Angeles' });
      const page = await context.newPage(); page.on('pageerror', e => errors.push(e.message));
      page.on('console', message => { if (/hydration.*(mismatch|inconsisten)/i.test(message.text())) errors.push(message.text()); });
      for (const path of ['/', '/projects', '/projects/layout-test', '/about', '/posts']) {
        const result = await page.goto('http://127.0.0.1:3100' + path); assert(result.status() < 400, path);
        await page.waitForTimeout(600);
        if (path === '/') assert((await page.locator('body').innerText()).includes('2026/12/01'), 'Client must retain the server Shanghai date in each locale');
        if (path === '/projects/layout-test') { await page.waitForSelector('.mermaid svg'); await page.waitForSelector('.mermaid-fallback'); }
        assert(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth + 1), `${path} overflows at ${width}`);
        await page.screenshot({ path: `artifacts/portfolio-ui/${width}-${path === '/' ? 'home' : path.replaceAll('/', '-')}.png`, fullPage: true });
      }
      if (width < 1024) {
        await page.getByRole('button', { name: '菜单', exact: true }).click();
        await page.locator('#mobile-navigation').getByRole('link', { name: '作品集', exact: true }).click();
        await page.waitForURL('**/projects'); await page.locator('#mobile-navigation').waitFor({ state: 'detached' });
      }
      await context.addInitScript(() => { localStorage.setItem('accessToken', 'synthetic-browser-token'); localStorage.setItem('role', 'admin'); });
      for (const path of ['/dashboard/projects', '/create-post?type=project', '/edit-post/9001']) {
        await page.goto('http://127.0.0.1:3100' + path); await page.waitForTimeout(600);
        if (path.includes('edit-post')) await page.waitForSelector('.mermaid svg');
        await page.screenshot({ path: `artifacts/portfolio-ui/${width}-${path.split('?')[0].replaceAll('/', '-')}.png`, fullPage: true });
        assert(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth + 1), `${path} overflows at ${width}`);
        if (path.includes('create-post')) {
          await page.getByLabel('项目模板', { exact: true }).selectOption('ops-console');
          await page.getByLabel('项目地址名称', { exact: true }).waitFor();
          assert.equal(await page.getByLabel('项目地址名称', { exact: true }).inputValue(), 'ops-console');
          await page.getByRole('button', { name: '保存草稿', exact: true }).click();
          await page.waitForURL('**/dashboard/projects');
          assert.equal(lastCreatedPost.contentType, 'project');
          assert.equal(lastCreatedPost.projectSlug, 'ops-console');
          assert.equal(lastCreatedPost.status, 'draft');
        }
        await page.screenshot({ path: `artifacts/portfolio-ui/${width}-${path.split('?')[0].replaceAll('/', '-')}.png`, fullPage: true });
      }
      await context.close();
    }
    assert.deepEqual(errors, [], 'No uncaught browser errors');
    console.log('SSR, Mermaid success/fallback, mobile navigation, project templates and 8 routes passed at 320/390/768/1440px.');
  } finally { if (browser) await browser.close(); preview.kill(); fixtureServer.close(); }
})().catch(error => { console.error(error); process.exitCode = 1; fixtureServer.close(); });
