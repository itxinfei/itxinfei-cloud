import type { ComponentRecordType, GenerateMenuAndRoutesOptions } from '@vben/types';

import { generateAccessible } from '@vben/access';
import { preferences } from '@vben/preferences';

import { ElMessage } from 'element-plus';

import { getAllMenusApi } from '#/api';
import { BasicLayout, IFrameView } from '#/layouts';
import { $t } from '#/locales';

const forbiddenComponent = () => import('#/views/_core/fallback/forbidden.vue');

/**
 * 规范化 glob 键名前缀，用于合并来自不同项目的 glob 结果
 */
function normalizeGlobKeys<T>(glob: Record<string, T>, fromPrefix: string, toPrefix: string): Record<string, T> {
  const result: Record<string, T> = {};
  for (const [key, value] of Object.entries(glob)) {
    result[key.replace(fromPrefix, toPrefix)] = value;
  }
  return result;
}

async function generateAccess(options: GenerateMenuAndRoutesOptions) {
  // ⭐ 合并两个项目的视图组件
  // 1. 基座项目 (web-admin) 的视图 — 使用相对路径直接访问
  const basePageMap: ComponentRecordType = import.meta.glob('../../../web-admin/src/views/**/*.vue');
  // 2. 本地项目的视图 — 可覆盖基座同路径的组件
  const localPageMap: ComponentRecordType = import.meta.glob('../views/**/*.vue');

  // 规范化基座视图键名，使其与本地视图格式一致，然后合并（本地优先）
  const normalizedBase = normalizeGlobKeys(basePageMap, '../../../web-admin/src/views/', '../views/');
  const pageMap: ComponentRecordType = { ...normalizedBase, ...localPageMap };

  const layoutMap: ComponentRecordType = {
    BasicLayout,
    IFrameView,
  };

  return await generateAccessible(preferences.app.accessMode, {
    ...options,
    fetchMenuListAsync: async () => {
      ElMessage({
        duration: 1500,
        message: `${$t('common.loadingMenu')}...`,
      });
      return convertMenus(await getAllMenusApi());
    },
    // 可以指定没有权限跳转403页面 如果 route.meta.menuVisibleWithForbidden = true跳转403页面
    forbiddenComponent,
    layoutMap,
    pageMap,
  });
}

/**
 * 将后端接口返回的菜单数据转换为 心飞云 Pro 框架所需的路由格式
 * <br />
 * <a href="https://itxinfei.github.io/itxinfei-cloud/guide/essentials/route.html">路由配置说明</a>
 * @param menus - 后端返回的菜单列表
 */
function convertMenus(menus: any[]): any[] {
  return menus.map((menu) => {
    const isExternalLink =
      typeof menu.url === 'string' && (menu.url.startsWith('http://') || menu.url.startsWith('https://'));
    const isBlank = menu.target === '_blank';
    const hasChildren = Array.isArray(menu.children) && menu.children.length > 0;

    const route: Record<string, any> = {
      // 使用 code 作为路由唯一 name，保证全局唯一
      name: menu.code,
      path: menu.url,
      component: menu.route,
      meta: {
        // 因为这里的数据都是菜单，所以直接拿code作为标识
        code: menu.code,
        hideInMenu: menu.isHide ?? false,
        order: menu.sort,
        title: menu.functionName,
        icon: menu.icon,
      },
    };

    if (hasChildren) {
      // 有子菜单 -> 使用 BasicLayout 作为布局容器，redirect 指向第一个子路由
      route.redirect = menu.children[0].url;
      route.children = convertMenus(menu.children);
    } else if (isExternalLink && isBlank) {
      // 外链 + 新窗口打开 -> meta.link + meta.openInNewWindow
      route.meta.link = menu.url;
      route.meta.openInNewWindow = true;
      // 避免与其他路由 path 冲突，使用唯一占位路径
      route.path = `/link/${menu.code}`;
    } else if (isExternalLink) {
      // 外链 + 当前窗口内嵌 -> IFrameView + meta.iframeSrc
      route.component = menu.url;
      route.meta.iframeSrc = menu.url;
    } else if (isBlank) {
      route.meta.openInNewWindow = true;
    }

    return route;
  });
}

export { generateAccess };
