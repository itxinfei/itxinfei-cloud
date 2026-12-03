import { requestClient } from '#/api/request';

const systemPrefixUrl = import.meta.env.VITE_SYSTEM_PREFIX_URL;

export namespace SystemOrgApi {
  /** 系统部门/组织 */
  export interface SystemOrg {
    [key: string]: any;
    /** 主键 */
    id: string;
    /** 部门名称 */
    name: string;
    /** 部门编码 */
    code: string;
    /** 上级部门ID */
    parentId?: string;
    /** 联系人名字 */
    contactName?: string;
    /** 联系人邮箱 */
    contactEmail?: string;
    /** 联系人电话 */
    contactPhone?: string;
    /** 领导人姓名 */
    headName?: string;
    /** 领导人电话 */
    headPhone?: string;
    /** 领导人邮箱 */
    headEmail?: string;
    /** 机构类型 */
    type?: number | string;
    /** 排序 */
    sort?: number;
    /** 地址 */
    address?: string;
    /** 备注 */
    remark?: string;
    /** 是否有子节点 */
    hasChildren?: boolean;
    children?: SystemOrg[];
  }
}

/**
 * 懒加载获取部门列表（顶层）
 */
async function getOrgList(params?: any) {
  return requestClient.get<Array<SystemOrgApi.SystemOrg>>(`${systemPrefixUrl}/core/org/listLazy`, { params });
}

/**
 * 根据父节点懒加载获取子部门列表
 */
async function getOrgListByParent(params?: any) {
  return requestClient.get<Array<SystemOrgApi.SystemOrg>>(`${systemPrefixUrl}/core/org/listLazyByParent`, { params });
}

/**
 * 获取部门树（用于上级部门选择）
 */
async function getOrgTree(params?: any) {
  return requestClient.get<Array<SystemOrgApi.SystemOrg>>(`${systemPrefixUrl}/core/org/tree`, { params });
}

/**
 * 创建部门
 */
async function createOrg(data: Omit<SystemOrgApi.SystemOrg, 'children' | 'id'>) {
  return requestClient.post(`${systemPrefixUrl}/core/org/add`, data);
}

/**
 * 更新部门
 */
async function updateOrg(data: SystemOrgApi.SystemOrg) {
  return requestClient.put(`${systemPrefixUrl}/core/org/update`, data);
}

/**
 * 删除部门
 * @param ids 部门 ID，多个用逗号分隔
 */
async function deleteOrg(ids: string) {
  return requestClient.delete(`${systemPrefixUrl}/core/org/delete`, {
    params: { ids },
  });
}

export { createOrg, deleteOrg, getOrgList, getOrgListByParent, getOrgTree, updateOrg };
