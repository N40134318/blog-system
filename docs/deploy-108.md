# 108开发站部署

更新：2026-12-01。当前网站`https://dev.rainstorm.space/`运行于1215U的非特权LXC108。

## 发布

推送main或手工运行Actions的`Deploy Dev`。GitHub负责构建`frontend/Dockerfile.108`与`backend/Dockerfile.108`，不在108上构建镜像。前端保留Nuxt开发服务，后端预先编译后用Java21 JRE启动jar。

前端专用镜像设置`BLOG_INTERNAL_API_BASE`，把同源`/api/**`和`/uploads/**`代理到108后端；常规本地开发没有该变量时保持原行为。

经已有VPS连接Secrets传输，VPS再通过1215U的OpenVPN路径到108。108的专用密钥仅能调用博客接收入口，不开放shell或转发。108运行配置与`.env.dev`留在主机，GitHub不持有数据库口令。

## 持久数据与运行位置

- 代码迁移快照：`/opt/devplatform/projects/blog-system`。
- 专用运行配置：`deploy/compose.108.json`，Compose项目名`blog108`。
- 上传：`/opt/devplatform/uploads`；MySQL/Redis使用独立卷，仅监听108回环地址。
- 对外应用：108私有地址的3001/8081，经VPS nginx原域名访问。
- Docker采用108的host网络，并保留资源限制、no-new-privileges、移除NET_RAW及外层非特权LXC。通用桥接网络的runc/AppArmor sysctl问题仍未解决，不要关闭隔离来绕过。

CI镜像包含代码和依赖；旧绑定源码目录不再是在线应用更新入口。修改业务请提交本仓库。

## 备份、健康与回退

每次部署前，108把SQL与旧配置保存到root私有的`/var/lib/blog108-deploy/releases/`，当前提交与验收时间在`/var/lib/blog108-deploy/current.json`。后端健康、前端首页和同源API均须通过；失败自动恢复前一应用配置，数据库不自动回放。涉及不兼容SQL迁移时需人工判断。

接收端只接收两份指定SHA的应用镜像，检查摘要、并发锁与磁盘余量；仅保留当前与上一版CI应用镜像，不做全局Docker清理。部署脚本由管理员在108维护，不能通过普通业务提交替换root接收入口。

旧VM前后端已停止，数据库与文件暂保留。若要回旧VM，先暂停写入、反向同步108的新数据，再恢复原上游；不要直接切回旧快照。历史`Deploy Prod`未迁到108，不要用来发布当前开发站。

本次未替用户执行登录、发文、上传等写操作；账号密码未重置，测试账号清单由用户在私人Drive文档维护。
