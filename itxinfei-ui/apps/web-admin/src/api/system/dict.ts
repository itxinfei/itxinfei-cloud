import type { Recordable } from '@vben/types';

import { requestClient } from '#/api/request';

const systemPrefixUrl = import.meta.env.VITE_SYSTEM_PREFIX_URL;

// ======================== 类型定义 ========================

export namespace SystemDictApi {
  /** 字典类型 */
  export interface DictType {
    [key: string]: any;
    /** 主键 */
    id: string;
    /** 字典类型名称 */
    dictTypeName: string;
    /** 字典类型编码 */
    dictTypeCode: string;
    /** 上级字典类型ID */
    parentId?: string;
    /** 排序 */
    sortNum?: number;
    /** 允许删除 Y/N */
    delEnabled?: boolean;
    /** 是否树形结构 0/1 */
    isTree?: boolean;
    /** 备注 */
    note?: string;
    /** 子节点 */
    children?: DictType[];
  }

  /** 字典项 */
  export interface DictItem {
    [key: string]: any;
    /** 主键 */
    id: string;
    /** 字典名称 */
    name: string;
    /** 字典编码 */
    code: string;
    /** 字典类型编码 */
    dictTypeCode?: string;
    /** 父级ID */
    parentId?: string;
    /** 父级名称 */
    parentName?: string;
    /** 所属语言 */
    locale?: string;
    /** 是否停用 */
    isStop?: boolean;
    /** 排序 */
    sortNum?: number;
    /** 备注 */
    note?: string;
    /** 是否有子项 */
    hasChildren?: boolean;
    /** 参数（含 locale、isStop 等翻译字段） */
    params?: Record<string, any>;
  }

  /** 字典下拉 */
  export interface DictSelectItem {
    label: string;
    value: number | string;
  }
}

// ======================== 字典查询（原有） ========================

/**
 * 获取字典
 * @param params - 字典查询参数对象，如 { dictTypeCode: 'DKFS' }
 */
export async function getDict(params: Record<string, any>): Promise<SystemDictApi.DictSelectItem[]> {
  return requestClient.get<any[]>(`${systemPrefixUrl}/core/dict/dictSelect`, {
    params,
  });
}

// ======================== 字典类型 ========================

/**
 * 获取字典类型树
 */
export async function getDictTypeTree() {
  return requestClient.get<SystemDictApi.DictType[]>(`${systemPrefixUrl}/core/dict/dictTypeTree`);
}

/**
 * 获取字典类型详情
 */
export async function getDictType(id: string) {
  return requestClient.get<SystemDictApi.DictType>(`${systemPrefixUrl}/core/dict/getDictType/${id}`);
}

/**
 * 新增字典类型
 */
export async function addDictType(data: Partial<SystemDictApi.DictType>) {
  return requestClient.post(`${systemPrefixUrl}/core/dict/add`, data);
}

/**
 * 更新字典类型
 */
export async function updateDictType(data: SystemDictApi.DictType) {
  return requestClient.put(`${systemPrefixUrl}/core/dict/update`, data);
}

/**
 * 删除字典类型
 * @param ids 字典类型 ID，多个用逗号分隔
 */
export async function deleteDictType(ids: string) {
  return requestClient.delete(`${systemPrefixUrl}/core/dict/deleteDictType`, {
    params: { ids },
  });
}

// ======================== 字典项 ========================

/**
 * 分页查询字典项列表
 */
export async function listDictByType(params: Recordable<any>) {
  return requestClient.get(`${systemPrefixUrl}/core/dict/listByType`, {
    params,
  });
}

/**
 * 新增/编辑字典项
 */
export async function saveDict(data: Partial<SystemDictApi.DictItem>) {
  return requestClient.post(`${systemPrefixUrl}/core/dict/saveDict`, data);
}

/**
 * 删除字典项
 * @param ids 字典项 ID，多个用逗号分隔
 */
export async function deleteDict(ids: string) {
  return requestClient.delete(`${systemPrefixUrl}/core/dict/deleteDict`, {
    params: { ids },
  });
}

/**
 * 停用字典项
 * @param id 字典项 ID 数组
 * @param isStop
 */
export async function stopDict(id: string, isStop?: boolean) {
  return requestClient.post(`${systemPrefixUrl}/core/dict/stopDict/${id}`, {
    status: isStop,
  });
}

/**
 * 获取字典子项列表（懒加载）
 */
export async function listDictChildList(parentId_eq: string) {
  return requestClient.get<SystemDictApi.DictItem[]>(`${systemPrefixUrl}/core/dict/listDictChildList`, {
    params: { parentId_eq },
  });
}
