import type { Recordable } from '@vben/types';

import { requestClient } from '#/api/request';

const systemPrefixUrl = import.meta.env.VITE_SYSTEM_PREFIX_URL;

export namespace SystemParamApi {
  export interface SystemParam {
    [key: string]: any;
    id: string;
    name: string;
    code: string;
    value: string;
    note?: string;
  }
}

/**
 * 获取参数列表（分页）
 */
async function getParamList(params: Recordable<any>) {
  return requestClient.get<Array<SystemParamApi.SystemParam>>(`${systemPrefixUrl}/core/param/list`, { params });
}

/**
 * 创建参数
 */
async function createParam(data: Omit<SystemParamApi.SystemParam, 'id'>) {
  return requestClient.post(`${systemPrefixUrl}/core/param/add`, data);
}

/**
 * 更新参数
 */
async function updateParam(data: SystemParamApi.SystemParam) {
  return requestClient.put(`${systemPrefixUrl}/core/param/update`, data);
}

/**
 * 删除参数
 * @param ids 参数 ID，多个用逗号分隔
 */
async function deleteParam(ids: string) {
  return requestClient.delete(`${systemPrefixUrl}/core/param/delete`, {
    params: { ids },
  });
}

export { createParam, deleteParam, getParamList, updateParam };
