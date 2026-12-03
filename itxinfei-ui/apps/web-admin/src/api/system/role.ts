import type { Recordable } from '@vben/types';

import { requestClient } from '#/api/request';

const userPrefixUrl = import.meta.env.VITE_USER_PREFIX_URL;
const systemPrefixUrl = import.meta.env.VITE_SYSTEM_PREFIX_URL;

export namespace SystemRoleApi {
  export interface SystemRole {
    [key: string]: any;
    id: string;
    name: string;
    alias?: string;
    parentId?: string;
    tenantCode?: string;
    isSysRole?: number;
    sort?: number;
    remark?: string;
    permissions?: string[];
    status?: 0 | 1;
    hasChildren?: boolean;
    children?: SystemRole[];
  }

  /** 角色简洁信息（用于多选） */
  export interface RoleOption {
    id: string;
    name: string;
    children?: RoleOption[];
  }

  /** 数据权限 */
  export interface DataScope {
    id: string;
    scopeCode: string;
    scopeName: string;
    params?: {
      allRole?: string;
    };
  }
}

/**
 * 获取角色树列表（用于多选分配）
 */
async function getRoleTree(params?: Recordable<any>) {
  return requestClient.get<Array<SystemRoleApi.RoleOption>>(`${systemPrefixUrl}/core/role/tree`, { params });
}

/**
 * 获取角色树列表（主列表，树形展示）
 */
async function getRoleListTree(params?: Recordable<any>) {
  return requestClient.get<Array<SystemRoleApi.SystemRole>>(`${systemPrefixUrl}/core/role/listTree`, { params });
}

/**
 * 创建角色
 * @param data 角色数据
 */
async function createRole(data: Omit<SystemRoleApi.SystemRole, 'children' | 'id'>) {
  return requestClient.post(`${systemPrefixUrl}/core/role/add`, data);
}

/**
 * 更新角色
 * @param data 角色数据
 */
async function updateRole(data: SystemRoleApi.SystemRole) {
  return requestClient.put(`${systemPrefixUrl}/core/role/update`, data);
}

/**
 * 删除角色
 * @param ids 角色 ID，多个用逗号分隔
 */
async function deleteRole(ids: string) {
  return requestClient.delete(`${systemPrefixUrl}/core/role/deleteStatus`, {
    params: { ids },
  });
}

/**
 * 获取角色已有的顶部菜单ID列表
 */
async function getRoleTopMenuIds(roleId: string) {
  return requestClient.get<string[]>(`${systemPrefixUrl}/core/role/topMenuId/${roleId}`);
}

/**
 * 获取菜单树（支持按客户端和顶部菜单过滤）
 */
async function getMenuTreeByClient(params: { clientId: string; topMenuId?: string }) {
  return requestClient.get<any[]>(`${systemPrefixUrl}/core/function/menuTree`, {
    params,
  });
}

/**
 * 保存角色功能权限
 */
async function addRoleFunction(data: { functionIds: string[]; roleId: string; topMenuIds: string[] }) {
  return requestClient.post(`${systemPrefixUrl}/core/role/addFunction`, {
    isAutoSaveInterface: false,
    ...data,
  });
}

/**
 * 查询角色已授权的功能ID列表
 */
async function queryFunctionIdsByRole(roleIds: string) {
  return requestClient.get<string[]>(`${systemPrefixUrl}/core/function/queryUrlIdByRole`, { params: { roleIds } });
}

/**
 * 获取菜单下的按钮/接口功能树
 */
async function getFunctionTreeByMenu(params: { clientId: string; id?: string }) {
  return requestClient.get<any[]>(`${systemPrefixUrl}/core/function/treeButByMenu`, { params });
}

/**
 * 获取接口资源列表
 */
async function getInterfaceList(clientId: string) {
  return requestClient.get<any[]>(`${systemPrefixUrl}/core/function/listInterface`, { params: { clientId } });
}

/**
 * 获取顶部菜单（select下拉）
 */
async function getTopMenuSelect(clientId: string) {
  return requestClient.get<any[]>(`${systemPrefixUrl}/core/menu/select/${clientId}`);
}

/**
 * 获取客户端菜单名称列表（用于数据权限客户端选择）
 */
async function getClientMenuList() {
  return requestClient.get<any[]>(`${systemPrefixUrl}/core/menu/listName`);
}

/**
 * 根据角色ID查询已绑定的数据权限ID列表
 */
async function getDataScopeIdsByRole(roleIds: string) {
  return requestClient.get<string[]>(`${systemPrefixUrl}/core/dataScope/listIdByRoleId`, { params: { roleIds } });
}

/**
 * 根据菜单ID查询数据权限列表
 */
async function getDataScopeByMenu(menuId: string) {
  return requestClient.get<SystemRoleApi.DataScope[]>(`${systemPrefixUrl}/core/dataScope/listByMenuId/${menuId}`);
}

/**
 * 保存角色数据权限
 */
async function saveRoleDataScope(data: { dataIds: string[]; roleId: string }) {
  return requestClient.post(`${systemPrefixUrl}/core/dataScope/roleDataScope`, data);
}

/**
 * 获取角色成员列表（分页）
 */
async function getRoleUserList(params: Recordable<any>) {
  return requestClient.get<any>(`${userPrefixUrl}/core/user/listByRole`, {
    params,
  });
}

/**
 * 添加角色成员
 */
async function addRoleUser(data: { roleId: string; userIds: string[] }) {
  return requestClient.post(`${userPrefixUrl}/core/user/addRoleUser`, data);
}

/**
 * 删除角色成员
 */
async function deleteRoleUser(data: { roleId: string; userIds: string[] }) {
  return requestClient.post(`${userPrefixUrl}/core/user/deleteRoleUser`, data);
}

export {
  addRoleFunction,
  addRoleUser,
  createRole,
  deleteRole,
  deleteRoleUser,
  getClientMenuList,
  getDataScopeByMenu,
  getDataScopeIdsByRole,
  getFunctionTreeByMenu,
  getInterfaceList,
  getMenuTreeByClient,
  getRoleListTree,
  getRoleTopMenuIds,
  getRoleTree,
  getRoleUserList,
  getTopMenuSelect,
  queryFunctionIdsByRole,
  saveRoleDataScope,
  updateRole,
};
