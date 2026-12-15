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

- Node.js 24.16.0（见 `.node-version` 与仓库根 `.nvmrc`）
- pnpm 11.16.0（见 `packageManager`）；仓库 `preinstall` 会拒绝 npm / yarn
- 首次安装可用 `corepack enable && corepack prepare pnpm@11.16.0 --activate`

## 本地开发

所有命令都在 `itxinfei-ui` 目录下执行，统一走根 `package.json` 的脚本入口（不要在子应用里用 `npm run dev`）：

```bash
pnpm install
pnpm dev:admin       # 管理端，http://localhost:5777
pnpm dev:custom      # 定制端
pnpm dev:play        # playground
```

接口地址改 `apps/web-admin/.env.development` 的 `VITE_GLOB_API_URL`：接单体填 `http://127.0.0.1:9999`，接网关填 `http://127.0.0.1:9000`。

## 构建与检查

```bash
pnpm build:admin     # 管理端生产构建，产物 apps/web-admin/dist
pnpm build:custom    # 定制端构建
pnpm build:demo      # 演示构建（mock 数据）
pnpm check           # 类型、依赖、循环引用、拼写检查
```

演示构建产物复制到后端仓库 `docs/demo/admin` 后随站点一起发布；`docs/` 是站点产物目录，不要在里面放配置或部署文档。

## 演示账号

- 账号 `admin`，密码 `123456`，租户 `DEMO`
- 演示模式的数据走浏览器 localStorage，不连后端，可在界面里重置
