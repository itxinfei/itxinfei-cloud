import type { Page } from '@playwright/test';

import { expect } from '@playwright/test';

/**
 * 演示模式登录（账号密码由 .env.demo 预填，租户/验证码已关闭）
 */
export async function demoLogin(page: Page) {
  await page.goto('./', { waitUntil: 'domcontentloaded' });

  const loginId = page.locator(`input[name='loginId']`);
  // 首次冷启动可能触发 Vite 依赖预构建后的自动刷新
  await expect(loginId).toBeVisible({ timeout: 20_000 });
  await expect(loginId).toHaveValue('admin');
  await expect(page.locator(`input[name='passWord']`)).toBeVisible();

  await page.getByRole('button', { name: 'login' }).click();
  await expect(page).toHaveURL(/dashboard\/analytics/, { timeout: 20_000 });
}
