import type { Route } from '@playwright/test';

import { expect, test } from '@playwright/test';

/** 1x1 透明 PNG，用于模拟后端验证码图片 */
const CAPTCHA_IMAGE =
  'data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg==';

const systemConfig = {
  anonymousRoleId: '0',
  enableDemo: false,
  enableForgetPassword: true,
  enableRegister: false,
  // 开启租户后登录页应出现租户输入框
  enableTenant: true,
  languageCodeHeader: 'Accept-Language',
  menuCodeHeader: 'itxinfei-menu-code',
  rootRoleId: '1',
  tenantCodeHeader: 'itxinfei-tenant-code',
};

function fulfillJson(route: Route, json: unknown) {
  return route.fulfill({ contentType: 'application/json', json });
}

/**
 * 联调模式（.env.development：VITE_APP_CAPTCHA=backend）下，
 * 通过路由拦截模拟后端配置，验证「租户 + 后端验证码」登录字段的渲染分支。
 * 全程不依赖真实后端。
 */
test.describe('联调模式 - 登录字段分支', () => {
  test.beforeEach(async ({ page }) => {
    await page.route('**/api/itxinfei-system/core/system/configure', (route) =>
      // 该接口使用不解包的 request 客户端，需返回后端原始响应体
      fulfillJson(route, { status: true, data: systemConfig, message: 'ok' }),
    );
    await page.route('**/api/itxinfei-system/core/tenant/configure*', (route) =>
      fulfillJson(route, { status: true, data: { config: {}, tenantCode: null }, message: 'ok' }),
    );
    await page.route('**/api/itxinfei-auth/auth/captcha', (route) =>
      fulfillJson(route, { code: 200, data: { key: 'e2e', image: CAPTCHA_IMAGE }, message: 'ok' }),
    );
  });

  test('启用租户与后端验证码时渲染租户、验证码输入项', async ({ page }) => {
    await page.goto('/');

    await expect(page.locator(`input[name='loginId']`)).toBeVisible();
    await expect(page.locator(`input[name='passWord']`)).toBeVisible();
    // 租户字段仅在系统配置启用租户、且域名未绑定租户时出现
    await expect(page.locator(`input[name='tenantCode']`)).toBeVisible();
    // 后端验证码字段 + 接口返回的验证码图片
    await expect(page.locator(`input[name='captchaCode']`)).toBeVisible();
    await expect(page.locator(`img[src^='data:image/png;base64']`)).toBeVisible();
    await expect(page.getByRole('button', { name: 'login' })).toBeVisible();
  });
});
