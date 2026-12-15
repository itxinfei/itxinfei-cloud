/**
 * 图标全集懒加载（兜底）
 *
 * 首屏只同步注册「源码 + 后端菜单种子」用到的图标（见 icon-bundle.ts），
 * 官方图标集全集（lucide / carbon，合计约 2MB）不再阻塞首屏。
 *
 * 兜底场景：
 *  - 运营在「菜单管理」中把图标改成种子数据之外的图标；
 *  - 后端菜单配置与仓库种子数据不一致。
 * 这些图标会在浏览器空闲时通过本模块补载，内网离线环境同样可用。
 *
 * 演示构建不加载 carbon 全集（演示菜单已统一使用 lucide）。
 */
import { addCollection } from '@iconify/vue';

let loadingPromise: null | Promise<void> = null;

/**
 * 加载 lucide / carbon 全集并注册到 Iconify 内存存储。
 * 重复调用只会加载一次。
 */
export function loadFullIconSets(): Promise<void> {
  loadingPromise ??= (async () => {
    const [lucide, carbon] = await Promise.all([
      import('@iconify/json/json/lucide.json'),
      import.meta.env.VITE_DEMO_MODE ? Promise.resolve(null) : import('@iconify/json/json/carbon.json'),
    ]);
    // 注册是响应式的，晚于组件渲染也不会闪失
    addCollection(lucide.default as any);
    if (carbon) {
      addCollection(carbon.default as any);
    }
  })();

  return loadingPromise;
}

/**
 * 在浏览器空闲时补载全集，避免与首屏渲染抢占主线程。
 */
export function scheduleFullIconSets(): void {
  const run = () => {
    loadFullIconSets().catch((error) => {
      console.warn('Failed to load full icon sets:', error);
    });
  };

  if (typeof window.requestIdleCallback === 'function') {
    window.requestIdleCallback(run, { timeout: 3000 });
  } else {
    setTimeout(run, 1500);
  }
}
