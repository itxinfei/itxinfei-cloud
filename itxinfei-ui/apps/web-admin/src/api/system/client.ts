import type { Recordable } from '@vben/types';

import type { SelectVO } from '#/api/type';

import { requestClient } from '#/api/request';

const systemPrefixUrl = import.meta.env.VITE_SYSTEM_PREFIX_URL;

export namespace SystemClientApi {
  export interface SystemClient {
    [key: string]: any;
    id: string;
    name: string;
    clientCode: string;
    clientSecret?: string;
    loginLimit: string;
    accessTokenValidity: number;
    refreshTokenValidity: number;
    sortNum?: number;
    note?: string;
  }
}

/**
 * 获取客户端下拉列表
 */
async function selectList() {
  return requestClient.get<Array<SelectVO>>(`${systemPrefixUrl}/core/client/selectList`);
}

/**
 * 获取客户端下拉列表
 */
async function select() {
  return requestClient.get<Array<SelectVO>>(`${systemPrefixUrl}/core/client/select`);
}

/**
 * 获取客户端列表（分页）
 */
async function getClientList(params: Recordable<any>) {
  return requestClient.get<Array<SystemClientApi.SystemClient>>(`${systemPrefixUrl}/core/client/list`, { params });
}

/**
 * 创建客户端
 */
async function createClient(data: Omit<SystemClientApi.SystemClient, 'id'>) {
  return requestClient.post(`${systemPrefixUrl}/core/client/save`, data);
}

/**
 * 更新客户端
 */
async function updateClient(data: SystemClientApi.SystemClient) {
  return requestClient.put(`${systemPrefixUrl}/core/client/save`, data);
}

/**
 * 删除客户端
 * @param ids 客户端 ID，多个用逗号分隔
 */
async function deleteClient(ids: string) {
  return requestClient.delete(`${systemPrefixUrl}/core/client/delete`, {
    params: { ids },
  });
}

export { createClient, deleteClient, getClientList, select, selectList, updateClient };
