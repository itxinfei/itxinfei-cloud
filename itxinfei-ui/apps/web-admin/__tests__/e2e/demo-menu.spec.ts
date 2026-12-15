import { expect, test } from '@playwright/test';

import { demoLogin } from './common/login';

/**
 * 动态菜单：菜单树来自 mock 的 /core/function/listMenuTree，
 * 验证菜单渲染，以及由菜单树动态注册的路由可正常访问。
 */
test.describe('演示模式 - 动态菜单', () => {
  test('渲染后端菜单树并可进入用户管理', async ({ page }) => {
    await demoLogin(page);

    // 顶层菜单来自 mock 菜单树
    for (const menuName of ['工作台', '组织权限', '系统设置', '资源管理', '日志管理']) {
      await expect(page.getByText(menuName, { exact: true }).first()).toBeVisible();
    }

    // 展开「组织权限」，二级菜单随之渲染
    // 等待登录后的路由跳转与进度条结束，避免点击被加载态吞掉
    await expect(page.locator('html')).not.toHaveClass(/nprogress-busy/, { timeout: 20_000 });
    await page.getByText('组织权限', { exact: true }).first().click();
    const userMenu = page.getByRole('menuitem', { name: '用户管理' });
    await expect(userMenu).toBeVisible();
    await userMenu.click();

    // 用户列表来自 mock 数据（admin 为演示账号）
    await expect(page.getByRole('cell', { name: 'admin', exact: true }).first()).toBeVisible({ timeout: 20_000 });
    await expect(page).toHaveURL(/core\/user/);
    await expect(page.getByText('演示管理员').first()).toBeVisible();
  });
});
