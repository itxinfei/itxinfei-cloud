import type { RouteRecordStringComponent } from '@vben/types';

import { request, requestClient } from '#/api/request';

const systemPrefixUrl = import.meta.env.VITE_SYSTEM_PREFIX_URL;

/**
 * 获取用户所有菜单
 */
export async function getAllMenusApi() {
  return requestClient.get<RouteRecordStringComponent[]>(`${systemPrefixUrl}/core/function/listMenuTree`);
}

/**
 * 系统配置接口返回值类型
 */
export interface SystemConfig {
  anonymousRoleId: number;
  enableDemo: boolean;
  enableForgetPassword: boolean;
  enableRegister: boolean;
  enableTenant: boolean;
  languageCodeHeader: string;
  menuCodeHeader: string;
  rootRoleId: number;
  tenantCodeHeader: string;
}

/**
 * 获取系统配置信息
 */
export async function getSystemConfigApi(): Promise<any> {
  return request.get<SystemConfig>(`${systemPrefixUrl}/core/system/configure`);
}
