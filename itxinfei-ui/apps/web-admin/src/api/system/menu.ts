import { requestClient } from '#/api/request';

const systemPrefixUrl = import.meta.env.VITE_SYSTEM_PREFIX_URL;

export namespace SystemMenuApi {
  /** 系统菜单 */
  export interface SystemMenu {
    /**
     * 主键
     * @required (更新时必填)
     */
    id: string;

    /**
     * 客户端ID
     * @required (创建和更新时必填)
     */
    clientId: string;

    /**
     * 功能名称
     * @required (创建和更新时必填)
     */
    functionName: string;

    /**
     * 别名
     */
    alias?: string;

    /**
     * 编码
     * @required (创建和更新时必填)
     */
    code: string;

    /**
     * 父级ID
     */
    parentId?: number | string;

    /**
     * 祖级ID (层级路径)
     */
    ancestorId?: string;

    /**
     * 页面地址 (路由路径)
     */
    route?: string;

    /**
     * 页面路径 (URL路径)
     */
    url?: string;

    /**
     * 功能类型 (字典：FUNCTION_TYPE)
     * @required (创建和更新时必填)
     */
    functionType: number;

    /**
     * 打开方式 (字典：DKFS)
     */
    target?: string;

    /**
     * 是否隐藏
     */
    isHide?: boolean;

    /**
     * 图标
     */
    icon?: string;

    /**
     * 排序
     */
    sort?: number;

    /**
     * 说明
     */
    remark?: string;

    /**
     * 模块概述
     */
    moudeSummary?: string;

    /**
     * 操作说明
     */
    operateInstruction?: string;
  }
}

/**
 * 获取菜单数据列表
 */
async function getMenuList(clientId: string, params?: any) {
  return requestClient.get<Array<SystemMenuApi.SystemMenu>>(
    `${systemPrefixUrl}/core/function/listByParent/${clientId}`,
    { params },
  );
}

/**
 * 检查菜单编码是否已存在
 * @param code 菜单编码
 * @param id 菜单 ID（可选）
 */
async function isMenuCodeExists(code: string, id?: SystemMenuApi.SystemMenu['id']) {
  return requestClient.get<boolean>(`${systemPrefixUrl}/core/function/codeExists`, {
    params: { id, code },
  });
}

/**
 * 获取菜单数据列表
 */
async function treeMenuTypeByClientId(params: Record<string, any>) {
  return requestClient.get<Array<SystemMenuApi.SystemMenu>>(`${systemPrefixUrl}/core/function/treeMenuTypeByClientId`, {
    params,
  });
}

/**
 * 更新菜单
 *
 * @param id 菜单 ID
 * @param data 菜单数据
 */
async function updateMenu(data: SystemMenuApi.SystemMenu) {
  return requestClient.put(`${systemPrefixUrl}/core/function/update`, data);
}

/**
 * 创建菜单
 * @param data 菜单数据
 */
async function createMenu(data: Omit<SystemMenuApi.SystemMenu, 'id'>) {
  return requestClient.post(`${systemPrefixUrl}/core/function/add`, data);
}

/**
 * 创建菜单
 * @param id
 * @param hide
 */
async function hide(id: string, hide: boolean) {
  return requestClient.post(`${systemPrefixUrl}/core/function/hide/${id}`, {
    hide,
  });
}

/**
 * 删除菜单
 * @param ids 菜单 ID
 */
async function deleteMenu(ids: string) {
  return requestClient.delete(`${systemPrefixUrl}/core/function/delete`, {
    params: { ids },
  });
}

/**
 * 功能同步
 */
async function generate() {
  return requestClient.post(`${systemPrefixUrl}/core/function/generate`);
}

/**
 * 菜单树
 * @param clientId 客户端ID
 */
async function menuTree(clientId: string) {
  return requestClient.get(`${systemPrefixUrl}/core/function/menuTree`, {
    params: { clientId },
  });
}

/**
 * 保存菜单层级
 * @param data
 */
async function saveHierarchy(data: any) {
  return requestClient.post(`${systemPrefixUrl}/core/function/saveHierarchy`, data);
}

/**
 * 获取客户端菜单树（用于租户新增时选择默认菜单）
 */
async function clientMenuTree() {
  return requestClient.get<Array<any>>(`${systemPrefixUrl}/core/function/clientMenuTree`);
}

export {
  clientMenuTree,
  createMenu,
  deleteMenu,
  generate,
  getMenuList,
  hide,
  isMenuCodeExists,
  menuTree,
  saveHierarchy,
  treeMenuTypeByClientId,
  updateMenu,
};
