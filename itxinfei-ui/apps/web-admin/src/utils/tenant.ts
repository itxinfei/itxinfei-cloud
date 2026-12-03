import { useUserStore } from '@vben/stores';

import { getTenantConfigApi } from '#/api/core';

import { getCachedSystemConfig, getSystemConfig } from './system-config';

/**
 * 获取是否启用租户模式
 */
export async function isTenantEnabled(): Promise<boolean> {
  const cachedConfig = await getSystemConfig();
  return cachedConfig?.enableTenant ?? false;
}

/**
 * 检查是否禁用租户功能（只考虑缓存中的数据，因为能调用说明肯定已经进行了缓存）
 */
export function disabledTenant() {
  const userStore = useUserStore();
  const userInfo = userStore.userInfo;
  const userRoles = userInfo?.roles ?? [];
  const cachedSystemConfig = getCachedSystemConfig();
  const rootRoleId = cachedSystemConfig?.rootRoleId ?? 1;
  // 检查是否启用租户模式且用户角色是否包含超级管理员角色
  return !((cachedSystemConfig?.enableTenant ?? false) && userRoles.includes(String(rootRoleId)));
}

const TENANT_CONFIG_CACHE_KEY = 'itxinfei-tenant-config';

/**
 * 从缓存获取系统配置
 */
function getCachedTenantConfig(): any | null {
  try {
    const cached = localStorage.getItem(TENANT_CONFIG_CACHE_KEY);
    if (cached) {
      return JSON.parse(cached) as any;
    }
  } catch (error) {
    console.error('Failed to parse cached tenant config:', error);
  }
  return null;
}

/**
 * 将系统配置存入缓存
 */
function cacheTenantConfig(config: any): void {
  try {
    localStorage.setItem(TENANT_CONFIG_CACHE_KEY, JSON.stringify(config));
  } catch (error) {
    console.error('Failed to cache tenant config:', error);
  }
}

/**
 * 清除系统配置缓存
 */
export function clearTenantConfigCache(): void {
  localStorage.removeItem(TENANT_CONFIG_CACHE_KEY);
}

/**
 * 获取租户配置（带缓存）
 * 优先从缓存读取，缓存不存在则请求接口并缓存
 */
let tenantConfigPromise: null | Promise<any> = null;

export async function getTenantConfig(domain: string): Promise<any> {
  // 如果已经有请求在进行，直接返回该请求的 Promise
  if (tenantConfigPromise) {
    return tenantConfigPromise;
  }

  // 检查缓存
  const cachedConfig = getCachedTenantConfig();
  if (cachedConfig) {
    return cachedConfig;
  }

  // 发起请求
  tenantConfigPromise = (async () => {
    try {
      const response = await getTenantConfigApi(domain);
      if (response.status !== 200 || response.data.status !== true) {
        console.error('Tenant config data is error', response);
        return tenantConfigPromise;
      }

      // 防御性提取 config 对象，若不存在则给空对象
      const rawConfig = response.data.data?.config ?? {};

      // 尝试解析每个字段，返回新对象
      const parsedConfig: Record<string, unknown> = {};
      Object.entries(rawConfig).forEach(([key, value]) => {
        try {
          parsedConfig[key] = JSON.parse(value as string);
        } catch (error) {
          console.warn(`JSON.parse failed for key ${key}:`, error);
          parsedConfig[key] = value; // 保留原字符串
        }
      });

      // 构造新的缓存对象，避免修改原响应
      const cacheData = {
        ...response.data.data,
        config: parsedConfig,
      };

      cacheTenantConfig(cacheData);
      return cacheData;
    } finally {
      tenantConfigPromise = null;
    }
  })();

  return tenantConfigPromise;
}
