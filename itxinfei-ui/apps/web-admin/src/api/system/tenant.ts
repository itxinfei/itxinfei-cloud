import type { Recordable } from '@vben/types';

import type { SelectVO } from '#/api/type';

import { requestClient } from '#/api/request';

const systemPrefixUrl = import.meta.env.VITE_SYSTEM_PREFIX_URL;

export namespace SystemTenantApi {
  /** 租户 */
  export interface SystemTenant {
    [key: string]: any;
    /** 主键 */
    id: string;
    /** 租户编码 */
    tenantCode: string;
    /** 租户名称 */
    tenantName: string;
    /** 联系人 */
    contactName: string;
    /** 联系电话 */
    contactPhone?: string;
    /** 联系地址 */
    address?: string;
    /** 账号额度，-1 表示不限制 */
    accountNumber?: number;
    /** 过期时间，空表示不限制 */
    expireTime?: string;
    /** 域名地址 */
    domain?: string;
    /** 默认菜单（功能编码列表，新增时使用） */
    functionCode?: string[];
    /** 创建时间 */
    createTime?: string;
  }

  /** 授权设置参数 */
  export interface TenantSetting {
    ids: string;
    accountNumber: number;
    expireTime?: string;
  }

  /** 租户配置项 */
  export interface TenantConfig {
    [key: string]: string;
  }
}

/**
 * 获取租户列表（分页）
 */
async function getTenantList(params: Recordable<any>) {
  return requestClient.get<Array<SystemTenantApi.SystemTenant>>(`${systemPrefixUrl}/core/tenant/list`, { params });
}

/**
 * 创建租户
 */
async function createTenant(data: Omit<SystemTenantApi.SystemTenant, 'createTime' | 'id' | 'tenantCode'>) {
  return requestClient.post(`${systemPrefixUrl}/core/tenant/add`, data);
}

/**
 * 更新租户
 */
async function updateTenant(data: SystemTenantApi.SystemTenant) {
  return requestClient.put(`${systemPrefixUrl}/core/tenant/update`, data);
}

/**
 * 删除租户
 * @param ids 租户 ID，多个用逗号分隔
 */
async function deleteTenant(ids: string) {
  return requestClient.delete(`${systemPrefixUrl}/core/tenant/delete`, {
    params: { ids },
  });
}

/**
 * 批量授权设置（账号额度 + 过期时间）
 */
async function settingTenant(data: SystemTenantApi.TenantSetting) {
  return requestClient.put(`${systemPrefixUrl}/core/tenant/setting`, data);
}

/**
 * 获取租户配置（key-val）
 */
async function getTenantConfig(id: string) {
  return requestClient.get<SystemTenantApi.TenantConfig>(`${systemPrefixUrl}/core/tenant/config/${id}`);
}

/**
 * 更新租户配置（key-val）
 */
async function updateTenantConfig(id: string, data: SystemTenantApi.TenantConfig) {
  return requestClient.put(`${systemPrefixUrl}/core/tenant/updateConfig/${id}`, data);
}

/**
 * 获取租户下拉列表
 */
async function tenantSelect() {
  return requestClient.get<Array<SelectVO>>(`${systemPrefixUrl}/core/tenant/selectors`);
}

export {
  createTenant,
  deleteTenant,
  getTenantConfig,
  getTenantList,
  settingTenant,
  tenantSelect,
  updateTenant,
  updateTenantConfig,
};
