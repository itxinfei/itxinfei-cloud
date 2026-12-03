import type { SystemConfig } from '#/api/core';

import { getSystemConfigApi } from '#/api/core';

const SYSTEM_CONFIG_CACHE_KEY = 'itxinfei-system-config';

/**
 * 从缓存获取系统配置
 */
export function getCachedSystemConfig(): null | SystemConfig {
  try {
    const cached = localStorage.getItem(SYSTEM_CONFIG_CACHE_KEY);
    if (cached) {
      return JSON.parse(cached) as SystemConfig;
    }
  } catch (error) {
    console.error('Failed to parse cached system config:', error);
  }
  return null;
}

/**
 * 将系统配置存入缓存
 */
function cacheSystemConfig(config: SystemConfig): void {
  try {
    localStorage.setItem(SYSTEM_CONFIG_CACHE_KEY, JSON.stringify(config));
  } catch (error) {
    console.error('Failed to cache system config:', error);
  }
}

/**
 * 清除系统配置缓存
 */
export function clearSystemConfigCache(): void {
  localStorage.removeItem(SYSTEM_CONFIG_CACHE_KEY);
}

/**
 * 获取系统配置（带缓存）
 * 优先从缓存读取，缓存不存在则请求接口并缓存
 */
let systemConfigPromise: null | Promise<SystemConfig> = null;

export async function getSystemConfig(): Promise<SystemConfig> {
  // 如果已经有请求在进行，直接返回该请求的 Promise
  if (systemConfigPromise) {
    return systemConfigPromise;
  }

  // 检查缓存
  const cachedConfig = getCachedSystemConfig();
  if (cachedConfig) {
    return cachedConfig;
  }

  // 发起请求
  systemConfigPromise = (async () => {
    try {
      const response = await getSystemConfigApi();

      if (response.status !== 200 || response.data.status !== true) {
        console.error('System config data is error', response);
        return systemConfigPromise;
      }

      cacheSystemConfig(response.data.data);
      return response.data.data;
    } finally {
      systemConfigPromise = null;
    }
  })();

  return systemConfigPromise;
}
