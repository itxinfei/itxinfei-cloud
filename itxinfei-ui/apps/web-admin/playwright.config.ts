import type { PlaywrightTestConfig } from '@playwright/test';

import { devices } from '@playwright/test';

/** 演示模式（VITE_DEMO_MODE=true，全部接口走 mock 适配层）开发端口 */
const DEMO_PORT = 5788;
/** 联调模式（.env.development，/api 走 vite 代理）开发端口 */
const DEV_PORT = 5777;

/**
 * web-admin E2E 配置
 *
 * 两个被测服务：
 *  - demo：演示模式，覆盖登录、动态菜单、演示数据冒烟（无需后端）
 *  - dev：联调模式，仅用于通过路由拦截验证租户/验证码字段的渲染分支（无需后端）
 *
 * 本机 Chrome 可直接复用：PLAYWRIGHT_CHANNEL=chrome pnpm test:e2e
 * 默认使用 Playwright 自带 chromium（先执行 pnpm exec playwright install chromium）。
 */
const config: PlaywrightTestConfig = {
  expect: {
    /* 首次冷启动 Vite 会做依赖预构建并自动刷新，留出足够等待时间 */
    timeout: 10_000,
  },
  /* Fail the build on CI if you accidentally left test.only in the source code. */
  forbidOnly: !!process.env.CI,
  /* Folder for test artifacts such as screenshots, videos, traces, etc. */
  outputDir: 'node_modules/.e2e/test-results/',
  projects: [
    {
      name: 'demo',
      testMatch: /demo-.*\.spec\.ts/,
      use: {
        ...devices['Desktop Chrome'],
        baseURL: `http://127.0.0.1:${DEMO_PORT}/itxinfei-cloud/demo/admin/`,
      },
    },
    {
      name: 'login-options',
      testMatch: /login-options\.spec\.ts/,
      use: {
        ...devices['Desktop Chrome'],
        baseURL: `http://127.0.0.1:${DEV_PORT}/`,
      },
    },
  ],
  /* Reporter to use. See https://playwright.dev/docs/test-reporters */
  reporter: [['list']],
  /* Retry on CI only */
  retries: process.env.CI ? 2 : 0,
  testDir: './__tests__/e2e',
  /* Maximum time one test can run for. */
  timeout: 30 * 1000,
  use: {
    /* Maximum time each action such as `click()` can take. Defaults to 0 (no limit). */
    actionTimeout: 0,
    /* 仅在有显式浏览器渠道（如本机 Chrome）时覆盖，默认用 Playwright chromium */
    ...(process.env.PLAYWRIGHT_CHANNEL ? { channel: process.env.PLAYWRIGHT_CHANNEL } : {}),
    /* CI 与无显示环境下必须 headless */
    headless: true,
    /* Collect trace when retrying the failed test. See https://playwright.dev/docs/trace-viewer */
    trace: 'retain-on-failure',
  },

  /* 演示用例跑构建产物：dev server 首次访问动态路由会触发 Vite 依赖预构建重跑（504），产物更稳定 */
  webServer: [
    {
      command: `pnpm build:demo && pnpm preview --mode demo --port ${DEMO_PORT}`,
      port: DEMO_PORT,
      reuseExistingServer: false,
      timeout: 180_000,
    },
    {
      command: `pnpm dev --port ${DEV_PORT}`,
      port: DEV_PORT,
      reuseExistingServer: !process.env.CI,
      timeout: 120_000,
    },
  ],

  /* Opt out of parallel tests on CI. */
  workers: process.env.CI ? 1 : undefined,
};

export default config;
