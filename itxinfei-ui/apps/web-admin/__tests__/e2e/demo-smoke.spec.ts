import { expect, test } from '@playwright/test';

import { demoLogin } from './common/login';

/**
 * 演示模式冒烟：登录后核心页面可用，且所有请求都走本地 mock（不发真实网络请求）
 */
test.describe('演示模式 - 冒烟', () => {
  test('分析页渲染演示数据且不产生外部接口请求', async ({ page }) => {
    const externalRequests: string[] = [];
    page.on('request', (request) => {
      const url = request.url();
      // 演示模式所有接口应由 mock 适配层拦截，不应出现 demo.local 的真实请求
      if (url.includes('demo.local')) {
        externalRequests.push(url);
      }
    });

    await demoLogin(page);

    // 分析页卡片由页面静态配置渲染
    await expect(page.getByText('用户量', { exact: true }).first()).toBeVisible();
    await expect(page.getByText('访问量', { exact: true }).first()).toBeVisible();
    await expect(page.getByText('流量趋势').first()).toBeVisible();

    // 未跳到错误页
    await expect(page.locator('body')).not.toContainText('页面不存在');

    expect(externalRequests).toEqual([]);
  });
});
