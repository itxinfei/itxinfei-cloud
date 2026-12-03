# Itxinfei Cloud 前端

心飞系列微服务后台的前端工程，Vue 3 + TypeScript + Vite。管理端与自定义端同仓维护，演示产物发布到后端仓库的 `docs/demo/admin`，由 GitHub Pages 与 Cloudflare Pages 双平台托管。

- 在线演示：<https://itxinfei-cloud.pages.dev/itxinfei-cloud/demo/admin/>
- 官网：<https://itxinfei-cloud.pages.dev/itxinfei-cloud/>
- 后端仓库：<https://github.com/itxinfei/itxinfei-cloud>

## 目录

| 路径 | 说明 |
| --- | --- |
| `apps/web-admin` | 管理端：工作台、分析页、租户与组织权限、系统设置、日志 |
| `apps/web-custom` | 自定义端示例，按业务线派生 |
| `packages/@core` | 核心包：基础组件、偏好、表单与请求封装 |
| `packages/locales` | 多语言词条（zh-CN / en-US） |
| `packages/preferences` | 偏好与版权配置 |
| `packages/stores` | Pinia 状态 |
| `packages/styles` | 主题与 CSS token |
| `packages/utils` `types` `icons` `constants` `effects` | 工具、类型、图标、常量与副作用插件 |

## 环境

- Node.js 24.16.0（见 `.node-version`）
- pnpm 11.16.0（见 `packageManager`）

## 本地开发

```bash
npx pnpm@11.16.0 install
cd apps/web-admin
npm run dev
```

## 构建演示

```bash
cd apps/web-admin
npm run build:demo
```

产物在 `apps/web-admin/dist`，复制到后端仓库 `docs/demo/admin` 后与后端一起发布。

## 演示账号

- 账号 `admin`，密码 `123456`，租户 `DEMO`
- 演示模式的数据走浏览器 localStorage，不连后端，可在界面里重置
