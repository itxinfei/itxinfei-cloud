import type { RouteRecordRaw } from 'vue-router';

import { mergeRouteModules, traverseTreeValues } from '@vben/utils';

// ⭐ 使用 #/ 导入 — core.ts 不存在于本地时会回退到 web-admin
import { coreRoutes, fallbackNotFoundRoute } from '#/router/routes/core';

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

// ⭐ 合并两个项目的路由模块
// 1. 基座项目 (web-admin) 的路由模块 — 使用相对路径直接访问
const baseDynamicRouteFiles = import.meta.glob('../../../../web-admin/src/router/routes/modules/**/*.ts', {
  eager: true,
});
// 2. 本地项目的路由模块 — 可覆盖基座同名模块，也可新增
const localDynamicRouteFiles = import.meta.glob('./modules/**/*.ts', {
  eager: true,
});

// 规范化基座路由键名，然后合并（本地同名文件优先）
const normalizedBaseRoutes = normalizeGlobKeys(
  baseDynamicRouteFiles,
  '../../../../web-admin/src/router/routes/modules/',
  './modules/',
);
const mergedDynamicRouteFiles = {
  ...normalizedBaseRoutes,
  ...localDynamicRouteFiles,
};

/** 动态路由 */
const dynamicRoutes: RouteRecordRaw[] = mergeRouteModules(mergedDynamicRouteFiles);

const staticRoutes: RouteRecordRaw[] = [];
const externalRoutes: RouteRecordRaw[] = [];

/** 路由列表，由基本路由、外部路由和404兜底路由组成
 *  无需走权限验证（会一直显示在菜单中） */
const routes: RouteRecordRaw[] = [...coreRoutes, ...externalRoutes, fallbackNotFoundRoute];

/** 基本路由列表，这些路由不需要进入权限拦截 */
const coreRouteNames = traverseTreeValues(coreRoutes, (route) => route.name);

/** 有权限校验的路由列表，包含动态路由和静态路由 */
const accessRoutes = [...dynamicRoutes, ...staticRoutes];

// ⭐ 合并两个项目的视图组件键名（用于后端路由匹配）
const baseComponentFiles = import.meta.glob('../../../../web-admin/src/views/**/*.vue');
const localComponentFiles = import.meta.glob('../../views/**/*.vue');
const normalizedBaseComponents = normalizeGlobKeys(
  baseComponentFiles,
  '../../../../web-admin/src/views/',
  '../../views/',
);
const allComponentFiles = {
  ...normalizedBaseComponents,
  ...localComponentFiles,
};

const componentKeys: string[] = Object.keys(allComponentFiles)
  .filter((item) => !item.includes('/modules/'))
  .map((v) => {
    const path = v.replace('../../views/', '/');
    return path.endsWith('.vue') ? path.slice(0, -4) : path;
  });

export { accessRoutes, componentKeys, coreRouteNames, routes };
