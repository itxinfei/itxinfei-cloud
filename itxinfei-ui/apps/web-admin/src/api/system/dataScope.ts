import type { Recordable } from '@vben/types';

import { requestClient } from '#/api/request';

const systemPrefixUrl = import.meta.env.VITE_SYSTEM_PREFIX_URL;

export namespace SystemDataScopeApi {
  /** 数据权限 */
  export interface DataScope {
    [key: string]: any;
    id: string;
    /** 权限名称 */
    scopeName: string;
    /** 权限编号 */
    scopeCode: string;
    /** 权限类型 */
    scopeType: number;
    /** 权限字段 */
    scopeColumn?: string;
    /** Mapper方法 */
    scopeClass?: string;
    /** 权限值域 */
    scopeValue?: string;
    /** 所有角色都执行 (0否/1是) */
    allRole?: boolean;
    /** 关联菜单ID */
    menuId?: string;
    /** 备注 */
    remark?: string;
    params?: {
      allRole?: string;
      scopeType?: string;
    };
  }

  /** 菜单（用于主表格树形展示） */
  export interface MenuItem {
    id: string;
    functionName: string;
    code?: string;
    url?: string;
    /** 图标 */
    icon?: string;
    /** 功能类型：0=顶级菜单 1=菜单 2=按钮/接口 */
    functionType?: number;
    /** 是否有数据权限 */
    isData?: boolean;
    hasChildren?: boolean;
    parentId?: number | string;
    children?: MenuItem[];
  }
}

/**
 * 获取数据权限分页列表
 */
async function getDataScopeList(menuId: string, params: Recordable<any>) {
  return requestClient.get<Array<SystemDataScopeApi.DataScope>>(
    `${systemPrefixUrl}/core/dataScope/listPage/${menuId}`,
    { params },
  );
}

/**
 * 创建数据权限
 */
async function createDataScope(data: Recordable<any>) {
  return requestClient.post(`${systemPrefixUrl}/core/dataScope/add`, data);
}

/**
 * 更新数据权限
 */
async function updateDataScope(data: Recordable<any>) {
  return requestClient.put(`${systemPrefixUrl}/core/dataScope/update`, data);
}

/**
 * 删除数据权限
 * @param id 数据权限 ID
 */
async function deleteDataScope(id: string) {
  return requestClient.delete(`${systemPrefixUrl}/core/dataScope/delete/${id}`);
}

/**
 * 复制数据权限
 */
async function copyDataScope(id: string) {
  return requestClient.post(`${systemPrefixUrl}/core/dataScope/copy/${id}`);
}

/**
 * 获取菜单树（懒加载子节点）
 */
async function getMenuListByParent(clientId: string, params: Recordable<any> = {}) {
  return requestClient.get<Array<SystemDataScopeApi.MenuItem>>(
    `${systemPrefixUrl}/core/dataScope/listDataByParent/${clientId}`,
    { params: { functionType_eq: 1, ...params } },
  );
}

/**
 * 获取顶部菜单下拉（按客户端过滤）
 */
async function getTopMenuSelect(clientId: string) {
  return requestClient.get<Array<{ id: string; name: string }>>(`${systemPrefixUrl}/core/menu/select/${clientId}`);
}

export {
  copyDataScope,
  createDataScope,
  deleteDataScope,
  getDataScopeList,
  getMenuListByParent,
  getTopMenuSelect,
  updateDataScope,
};
