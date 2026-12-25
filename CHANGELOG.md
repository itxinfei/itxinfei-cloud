a2214fe8|2026-12-08|feat: 心飞云演示补自有登录页，首屏先落登录页- `a2214fe8` 2026-12-08 feat: 心飞云演示补自有登录页，首屏先落登录页

## v3.1.0（2026-12-25）

### 新增

- feat(analytics): 官网 canonical/og 统一为 CF Pages 根域并接入 Web Analytics
- feat(analytics): 官网接入 Cloudflare Web Analytics 双轨埋点
- feat: 接入 ui-kit 样式守卫与语义 token
- feat(demo): 演示站统一扫码门禁与登录图形验证码
- feat: 心飞云演示补自有登录页，首屏先落登录页
- feat: 演示站链接支持 ?code= 访问码自动放行（无需复制粘贴）
- feat: 演示站首屏改为登录页，未通关前不展示后台（访问码 itxinfei）
- feat: 演示站首屏统一为公众号口令登录门禁（口令 itxinfei）
- feat: 首屏按钮改为 Cloudflare 与 GitHub 两个平台演示入口
- feat: 菜单与统计卡图标统一为 lucide，演示构建剥离 carbon 全集
- feat: 演示菜单补充角色管理/存储配置/短信管理并配齐演示数据
- feat: 重构基线——心飞云供应链平台（JPower 二次开发，收拢历史起点）

### 修复

- fix: 去 Vben/mr.g/gdzWork 品牌与署名，应用名统一心飞云
- fix(analytics): 修复 GitHub Pages 云统计信标未加载
- fix(resource): FastDFS tracker 指向 88 运行环境 192.168.20.88:22122
- fix(ui): 工作台项目链接指向新仓名，移除已 404 的 itxinfei-parent
- fix: 门禁脚本与二维码改短缓存，避免改版后老访客拿旧版
- fix: 门禁 SDK 缺省按演示登录页骨架渲染，杜绝后台先渲染再盖遮罩
- fix: 演示门禁挂到构建后处理，重建不再丢
- fix(compose): ELK 栈 7.5.0 → 9.5.7，适配 ES 9 破坏性变更
- fix(compose): itxinfei-cloud 中间件镜像钉精确 tag
- fix: canonical 从 GitHub Pages 改指 Cloudflare；补无尾斜杠 301
- fix: _headers 补全缓存规则（原 2 行，构建会把 87 行覆盖成残缺版）
- fix: 官网 logo 放大到 32/36px，修复点击 logo 回首页 404（补尾斜杠）
- fix: 演示站强制先登录，登录态改会话级存储并修正重定向双重编码
- fix: 修正官网版本与死链、工程树与页脚栅格，补齐排版与无障碍细节
- fix(build): 根 POM 内联核心 BOM，解除自引用 import，修复 clone 后首次构建失败
- fix: 演示数据补齐文件/短信/字典下拉，修正文件分页接口匹配
- fix: 页脚版权年份改为动态当前年（原固定 2030）

### 性能

- perf: 门禁二维码改为内联 data URI，去掉独立图片请求并加一次失败重试
- perf: 演示站首屏预加载资源名单随新产物更新，并补上 Pages 发布脚本
- perf: 演示站首屏预载登录页资源，弱网首屏从 7.6 秒降到 5.3 秒

### 文档与维护

- docs: 官网与演示链接切换到 Cloudflare Pages
- chore: 补齐开源协作基建（CODEOWNERS / dependabot / 行为准则）
- docs(readme): 开头点明克隆后跑不起来是正常的，避免重复提问
- build: 加 .mvn/jvm.config 抑制 lombok 在 JDK25 的 Unsafe 弃用告警
- style: 清理代码中的他人署名，统一为 itxinfei
- style: 字体栈统一 Noto Sans SC 优先（web-admin 头像 SVG 重建产物）
- style: 字体栈统一 Noto Sans SC 优先，清理商业字体声明
- style: 全站字体改用免费可商用的思源黑体（Noto Sans SC），清除商业字体声明
- chore: 去 JPower/qidiangk 旧标识注释
- chore: 去上游 gdzWork/vben/qidiangk 标识，统一到心飞品牌
- chore: 统一 pnpm 12.23.0 并同步文档口径
- chore: 平台描述注释去旧代号
- chore: 前端依赖去 ^/~，钉精确版本
- docs: 清理旧代号，注释统一为 itxinfei-callcenter 现名
- chore(security): SCA 依赖版本对齐（httpcore5 5.4.3 / httpclient5 5.6.3 / commons-compress 1.28.0 / poi 6.0.0 / minio 8.6.0 / guava 33.7.2-jre / commons-io 2.22.0 / commons-beanutils 1.11.0 / commons-collections 3.2.2 / httpclient 4.5.14）+ 明文凭据改环境变量注入
- chore: .gitignore 补充 .env 本地配置忽略规则
- docs: 补 .github issue/PR 模板（+bug/feat/pr）
- docs: 按九段模板统一 README 结构并核对技术栈与合规边界
- refactor: 统一作者署名为 itxinfei
- docs: 价目表补充声明——模板参考价，非最终报价（2026-12-18）
- …… 另 47 条

### 其它

- security: knife4j basic 口令改为环境变量占位
- 演示站补齐到 3 端并统一官网页脚，官网演示矩阵同步

