import { expect, test } from '@playwright/test';

/**
 * 演示模式登录：账号密码登录（演示环境已关闭租户与验证码）
 * 对应 .env.demo：VITE_APP_LOGIN_USER=admin / VITE_APP_LOGIN_PASSWORD=123456
 */
test.describe('演示模式 - 账号密码登录', () => {
  test('默认演示账号登录后进入分析页', async ({ page }) => {
    await page.goto('./', { waitUntil: 'domcontentloaded' });

    const loginId = page.locator(`input[name='loginId']`);
    // 首次冷启动可能触发 Vite 依赖预构建后的自动刷新
    await expect(loginId).toBeVisible({ timeout: 20_000 });
    await expect(loginId).toHaveValue('admin');
    await expect(page.locator(`input[name='passWord']`)).toBeVisible();

    // 演示环境的系统配置未启用租户、验证码为 none
    await expect(page.locator(`input[name='tenantCode']`)).toHaveCount(0);
    await expect(page.locator(`input[name='captchaCode']`)).toHaveCount(0);

    await page.getByRole('button', { name: 'login' }).click();

    await expect(page).toHaveURL(/dashboard\/analytics/, { timeout: 20_000 });
    await expect(page).toHaveTitle(/心飞云平台/);
  });
});
