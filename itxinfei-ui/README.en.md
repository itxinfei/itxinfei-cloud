# Itxinfei Cloud Frontend

Frontend workspace for the Itxinfei Cloud microservice backend: Vue 3 + TypeScript + Vite. The admin app and the custom app live in the same repo; the demo build is published to the backend repo at `docs/demo/admin` and served by GitHub Pages and Cloudflare Pages.

- Demo: <https://itxinfei-cloud.pages.dev/itxinfei-cloud/demo/admin/>
- Website: <https://itxinfei-cloud.pages.dev/itxinfei-cloud/>
- Backend repo: <https://github.com/itxinfei/itxinfei-cloud>

## Layout

| Path | Description |
| --- | --- |
| `apps/web-admin` | Admin app: dashboard, analytics, tenant / org permissions, settings, logs |
| `apps/web-custom` | Custom app example, forked per business line |
| `packages/@core` | Core package: base components, preferences, forms, request layer |
| `packages/locales` | Locales (zh-CN / en-US) |
| `packages/preferences` | Preferences and copyright config |
| `packages/stores` | Pinia stores |
| `packages/styles` | Theme and CSS tokens |
| `packages/utils` `types` `icons` `constants` `effects` | Utilities, types, icons, constants, side-effect plugins |

## Requirements

- Node.js 24.16.0 (see `.node-version`)
- pnpm 11.16.0 (see `packageManager`)

## Development

```bash
npx pnpm@11.16.0 install
cd apps/web-admin
npm run dev
```

## Demo build

```bash
cd apps/web-admin
npm run build:demo
```

Output goes to `apps/web-admin/dist`, then copied into the backend repo at `docs/demo/admin`.

## Demo account

- Username `admin`, password `123456`, tenant `DEMO`
- Demo mode stores data in browser localStorage, no backend required; it can be reset from the UI
