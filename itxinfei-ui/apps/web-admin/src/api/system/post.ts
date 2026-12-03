import type { Recordable } from '@vben/types';

import { requestClient } from '#/api/request';

const userPrefixUrl = import.meta.env.VITE_USER_PREFIX_URL;

export namespace SystemPostApi {
  /** 岗位 */
  export interface SystemPost {
    [key: string]: any;
    /** 主键 */
    id: string;
    /** 岗位名称 */
    name: string;
    /** 岗位编码 */
    code: string;
    /** 岗位类型 */
    type?: number;
    /** 是否启用 */
    status?: boolean;
    /** 排序 */
    sort?: number;
    /** 岗位描述 */
    describe?: string;
    /** 上岗条件 */
    condition?: string;
    /** 岗位人数 */
    userNum?: number;
  }
}

/**
 * 获取岗位列表（分页）
 */
async function getPostList(params: Recordable<any>) {
  return requestClient.get<Array<SystemPostApi.SystemPost>>(`${userPrefixUrl}/core/post/list`, { params });
}

/**
 * 创建岗位
 */
async function createPost(data: Omit<SystemPostApi.SystemPost, 'id' | 'userNum'>) {
  return requestClient.post(`${userPrefixUrl}/core/post/add`, data);
}

/**
 * 更新岗位
 */
async function updatePost(data: SystemPostApi.SystemPost) {
  return requestClient.put(`${userPrefixUrl}/core/post/update`, data);
}

/**
 * 删除岗位
 * @param ids 岗位 ID，多个用逗号分隔
 */
async function deletePost(ids: string) {
  return requestClient.delete(`${userPrefixUrl}/core/post/delete`, {
    params: { ids },
  });
}

/**
 * 启用岗位
 * @param ids 岗位 ID，多个用逗号分隔
 */
async function enablePost(id: string, status: boolean) {
  return requestClient.post(`${userPrefixUrl}/core/post/enable/${id}`, {
    status,
  });
}

/**
 * 获取岗位下拉列表
 */
async function getPostSelect(params?: Recordable<any>) {
  return requestClient.get<Array<{ id: string; name: string }>>(`${userPrefixUrl}/core/post/select`, { params });
}

export { createPost, deletePost, enablePost, getPostList, getPostSelect, updatePost };
